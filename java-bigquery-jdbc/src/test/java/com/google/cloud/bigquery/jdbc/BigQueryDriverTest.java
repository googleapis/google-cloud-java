/*
 * Copyright 2023 Google LLC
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
package com.google.cloud.bigquery.jdbc;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.apache.v5.Apache5HttpTransport;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.LogRequest;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryPayload;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryTestUtils;
import com.google.cloud.bigquery.jdbc.utils.BigQueryJdbcVersionUtility;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import io.opentelemetry.api.OpenTelemetry;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.net.ssl.SSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class BigQueryDriverTest extends BigQueryJdbcLoggingBaseTest {

  static BigQueryDriver bigQueryDriver;

  /** Token-auth URL that connects without network access; shared by the telemetry tests. */
  private static final String VALID_TOKEN_URL =
      "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
          + "OAuthType=2;ProjectId=MyBigQueryProject;"
          + "OAuthAccessToken=redactedToken;OAuthClientId=redactedToken;"
          + "OAuthClientSecret=redactedToken;";

  @BeforeEach
  @AfterEach
  public void resetTelemetry() {
    TelemetryTestUtils.reset();
  }

  @BeforeEach
  public void setUp() {
    bigQueryDriver = BigQueryDriver.getRegisteredDriver();
  }

  @Test
  public void testInvalidURLReturnsNull() throws SQLException {
    assertThat(bigQueryDriver.connect("badURL.com", null)).isNull();
  }

  @Test
  public void testValidURLDoesConnect() throws SQLException {
    Connection connection = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties());
    assertThat(connection.isClosed()).isFalse();
  }

  @Test
  public void testInvalidURLInAcceptsURLReturnsFalse() throws SQLException {
    assertThat(bigQueryDriver.acceptsURL("badURL.com")).isFalse();
  }

  @Test
  public void testValidURLInAcceptsURLReturnsTrue() throws SQLException {
    assertThat(bigQueryDriver.acceptsURL("jdbc:bigquery:https://google.com:8080;projectId=123456"))
        .isTrue();
  }

  @Test
  public void testGetPropertyInfoReturnsValidProperties() throws SQLException {
    DriverPropertyInfo[] res =
        bigQueryDriver.getPropertyInfo(
            "jdbc:bigquery:https://google.com:8080;projectId=123456;OAuthType=3", new Properties());
    int i = 0;
    for (BigQueryConnectionProperty prop : BigQueryJdbcUrlUtility.VALID_PROPERTIES) {
      assertThat(res[i].name).isEqualTo(prop.getName());
      i++;
    }
  }

  @Test
  public void testGetMajorVersionMatchesDriverMajorVersion() {
    assertThat(bigQueryDriver.getMajorVersion())
        .isEqualTo(BigQueryJdbcVersionUtility.getDriverMajorVersion());
  }

  @Test
  public void testGetMinorVersionMatchesDriverMinorVersion() {
    assertThat(bigQueryDriver.getMinorVersion())
        .isEqualTo(BigQueryJdbcVersionUtility.getDriverMinorVersion());
  }

  @Test
  public void testGetParentLoggerReturnsLogger() {
    assertThat(bigQueryDriver.getParentLogger()).isInstanceOf(Logger.class);
  }

  @Test
  public void testJDBCCompliantReturnsFalse() {
    assertThat(bigQueryDriver.jdbcCompliant()).isFalse();
  }

  @Test
  public void testConnectWithInvalidUrlChainsNoException() throws SQLException {
    Connection connection =
        bigQueryDriver.connect(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "OAuthType=2;OAuthAccessToken=redactedToken;ProjectId=t;"
                + "InvalidProperty=Value",
            new Properties());
    assertThat(connection.isClosed()).isFalse();
  }

  @Test
  public void testConnect_withCustomOpenTelemetry_injectsIntoDataSource() throws SQLException {
    OpenTelemetry mockOtel = mock(OpenTelemetry.class);
    Properties props = new Properties();
    props.put("customOpenTelemetry", mockOtel);

    // Connect using standard URL setup but pass the SDK via Properties
    Connection connection =
        bigQueryDriver.connect(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "OAuthType=2;ProjectId=MyBigQueryProject;OAuthAccessToken=redacted;",
            props);

    assertThat(connection).isNotNull();
    assertThat(connection.isClosed()).isFalse();

    // Non-OpenTelemetry value records a warning key; empty string is ignored like other properties.
    Properties wrongTypeProps = new Properties();
    wrongTypeProps.setProperty("customOpenTelemetry", "not-an-otel-instance");
    BigQueryDriver.ValidatedConnectionProperties wrongTypeValidated =
        BigQueryDriver.validateAndCanonicalizeProperties(wrongTypeProps);
    assertThat(wrongTypeValidated.customOpenTelemetry).isNull();
    assertThat(wrongTypeValidated.unknownPropertyKeys).containsExactly("customOpenTelemetry");

    Properties emptyOtelProps = new Properties();
    emptyOtelProps.setProperty("customOpenTelemetry", "");
    assertThat(BigQueryDriver.validateAndCanonicalizeProperties(emptyOtelProps).unknownPropertyKeys)
        .isEmpty();
  }

  @Test
  public void testUnknownPropertyWarningIsLogged() throws SQLException {
    Connection connection =
        bigQueryDriver.connect(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "OAuthType=2;OAuthAccessToken=redactedToken;ProjectId=t;LogLevel=3;LogPath=target/;"
                + "MyUnknownSetting=Value",
            new Properties());
    assertThat(connection.isClosed()).isFalse();

    boolean foundWarning =
        capturedLogs.stream()
            .anyMatch(
                r ->
                    r.getLevel() == Level.WARNING
                        && r.getMessage()
                            .contains("Wrong value or unknown setting: MYUNKNOWNSETTING"));
    assertThat(foundWarning).isTrue();
  }

  @Test
  public void testMalformedUrlExceptionIsLogged() {
    Assertions.assertThrows(
        SQLException.class,
        () ->
            bigQueryDriver.connect(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "OAuthType=2;OAuthAccessToken=redactedToken;ProjectId=t;LogLevel=3;LogPath=target/;"
                    + "MalformedPropertyWithoutEquals",
                new Properties()));

    boolean foundSevere =
        capturedLogs.stream()
            .anyMatch(
                r ->
                    r.getLevel() == Level.SEVERE
                        && r.getMessage().contains("Failed to parse connection URL"));
    assertThat(foundSevere).isTrue();
  }

  @Test
  public void testInvalidLogLevelExceptionIsLogged() {
    Assertions.assertThrows(
        SQLException.class,
        () ->
            bigQueryDriver.connect(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "OAuthType=2;OAuthAccessToken=redactedToken;ProjectId=t;LogLevel=invalidInt;LogPath=target/;",
                new Properties()));

    boolean foundSevere =
        capturedLogs.stream()
            .anyMatch(
                r ->
                    r.getLevel() == Level.SEVERE
                        && r.getMessage().contains("Failed to parse connection URL properties"));
    assertThat(foundSevere).isTrue();
  }

  @Test
  public void testConnect_recordsSuccessfulConnectionTelemetry() throws SQLException {
    Connection connection = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties());
    assertThat(connection).isNotNull();
    assertThat(connection.isClosed()).isFalse();
    // Verify TelemetryManager is initialized and recorded the connection
    assertThat(TelemetryManager.isInitialized()).isTrue();
  }

  @Test
  public void testConnect_recordsFailedConnectionTelemetry() {
    // Malformed URL causing DataSource parsing failure
    Assertions.assertThrows(
        SQLException.class,
        () ->
            bigQueryDriver.connect(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;OAuthType=invalid;",
                new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
  }

  @Test
  public void testConnect_optOut_noTelemetryRecorded() throws SQLException {
    Connection connection =
        bigQueryDriver.connect(VALID_TOKEN_URL + "EnableDiagnosticTelemetry=0;", new Properties());
    assertThat(connection).isNotNull();
    // Since opt-out was requested, TelemetryManager should NOT be initialized
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_doesNotRecordMetadataRetrieval() throws SQLException {
    // connect() reads DatabaseMetaData for its startup log line. That is driver-internal and
    // must not be attributed to the user as DRIVER_FEATURE_METADATA_RETRIEVAL.
    try (MockedStatic<TelemetryManager> telemetry =
            mockStatic(TelemetryManager.class, CALLS_REAL_METHODS);
        Connection ignored = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      telemetry.verify(
          () ->
              TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_METADATA_RETRIEVAL),
          never());
    }
  }

  @Test
  public void testConnect_failedAttemptCarriesAuthType() {
    // Service-account auth with no key material parses fine but fails while building the
    // connection. The failed attempt must report the auth type, not
    // AUTHENTICATION_TYPE_UNSPECIFIED.
    try (MockedStatic<TelemetryManager> telemetry =
        mockStatic(TelemetryManager.class, CALLS_REAL_METHODS)) {
      Assertions.assertThrows(
          BigQueryJdbcRuntimeException.class,
          () ->
              bigQueryDriver.connect(
                  "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                      + "OAuthType=0;ProjectId=MyBigQueryProject;",
                  new Properties()));
      telemetry.verify(
          () ->
              TelemetryManager.recordConnectionAttempt(
                  eq(Status.STATUS_ERROR),
                  anyInt(),
                  eq(AuthenticationType.AUTHENTICATION_TYPE_SERVICE_ACCOUNT)));
    }
  }

  @Test
  public void testConnect_ioExceptionThrowsInsteadOfReturningNull() {
    // BigQueryJdbcRootLogger.setLevel is the only IOException source on the connect path. JDBC
    // requires connect() to throw for an accepted URL that fails, not return null.
    try (MockedStatic<BigQueryJdbcRootLogger> rootLogger =
            mockStatic(BigQueryJdbcRootLogger.class);
        MockedStatic<TelemetryManager> telemetry =
            mockStatic(TelemetryManager.class, CALLS_REAL_METHODS)) {
      rootLogger
          .when(() -> BigQueryJdbcRootLogger.setLevel(any(), any()))
          .thenThrow(new IOException("simulated log path failure"));
      BigQueryJdbcException thrown =
          Assertions.assertThrows(
              BigQueryJdbcException.class,
              () -> bigQueryDriver.connect(VALID_TOKEN_URL, new Properties()));
      assertThat(thrown.getCause()).isInstanceOf(IOException.class);
      // The failure happens before the URL's auth type is resolved, hence UNSPECIFIED.
      telemetry.verify(
          () ->
              TelemetryManager.recordConnectionAttempt(
                  eq(Status.STATUS_ERROR),
                  anyInt(),
                  eq(AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED)));
    }
  }

  @Test
  public void testAllowUrlLogPathFalseBlocksUrlAndPropertiesLogPath(@TempDir Path tempDir)
      throws Exception {
    Path blockedUrlDir = tempDir.resolve("blocked_url_dir");
    Path blockedPropsDir = tempDir.resolve("blocked_props_dir");
    Path blockedDirectConnDir = tempDir.resolve("blocked_direct_conn_dir");
    String propName = BigQueryJdbcUrlUtility.ALLOW_URL_LOG_PATH_SYSTEM_PROPERTY;
    String prev = System.getProperty(propName);
    System.setProperty(propName, " false ");

    try (BigQueryJdbcMdc.MdcCloseable outerMdc =
        BigQueryJdbcMdc.registerInstance("enclosing-caller-conn")) {
      Properties connectProps = new Properties();
      connectProps.setProperty("OAuthAccessToken", "connect-secret-token");
      String url =
          getBaseUri()
              .append("OAuthType", 2)
              .append("ProjectId", "proj-locked")
              .append("LogLevel", 7)
              .append("LogPath", blockedUrlDir.toString())
              .toString();
      capturedLogs.clear();
      try (Connection conn = bigQueryDriver.connect(url, connectProps)) {
        assertThat(conn.isClosed()).isFalse();
        Assertions.assertNotNull(conn.getWarnings());
        assertThat(conn.getWarnings().getMessage()).contains("Ignoring URL/Properties LogPath");
      }
      assertThat(BigQueryJdbcMdc.getConnectionId()).isEqualTo("enclosing-caller-conn");
      assertThat(Files.exists(blockedUrlDir)).isFalse();
      assertThat(assertLogContains("Ignoring URL/Properties LogPath")).isTrue();
      assertThat(assertLogContains("connect-secret-token")).isFalse();

      // Fail-closed boolean parsing: "0", "no", "off" block URL LogPath; "", "true", "1" allow it
      System.setProperty(propName, "0");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isFalse();
      System.setProperty(propName, "no");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isFalse();
      System.setProperty(propName, "off");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isFalse();
      System.setProperty(propName, "1");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isTrue();
      System.setProperty(propName, " TRUE ");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isTrue();
      System.setProperty(propName, "   ");
      assertThat(BigQueryJdbcUrlUtility.isUrlLogPathAllowed()).isTrue();
      System.setProperty(propName, "false");

      // LogPath supplied via Properties is also ignored when allowUrlLogPath=false
      Properties propsWithLogPath = new Properties();
      propsWithLogPath.setProperty("LogPath", blockedPropsDir.toString());
      String baseLogUrl =
          getUriOAuthToken().append("ProjectId", "proj-props").append("LogLevel", 7).toString();
      try (Connection conn = bigQueryDriver.connect(baseLogUrl, propsWithLogPath)) {
        assertThat(conn.isClosed()).isFalse();
        Assertions.assertNotNull(conn.getWarnings());
        assertThat(conn.getWarnings().getMessage()).contains("Ignoring URL/Properties LogPath");
      }
      assertThat(Files.exists(blockedPropsDir)).isFalse();

      // Direct BigQueryConnection construction also honors allowUrlLogPath=false
      String directUrl =
          getUriOAuthToken()
              .append("ProjectId", "proj-direct")
              .append("LogLevel", 7)
              .append("LogPath", blockedDirectConnDir.toString())
              .toString();
      try (BigQueryConnection directConn = new BigQueryConnection(directUrl)) {
        assertThat(directConn.isClosed()).isFalse();
        Assertions.assertNotNull(directConn.getWarnings());
        assertThat(directConn.getWarnings().getMessage())
            .contains("Ignoring URL/Properties LogPath");
      }
      assertThat(Files.exists(blockedDirectConnDir)).isFalse();

      // Failed connect() also restores enclosing MDC
      String invalidLogLevelUrl =
          getUriOAuthToken().append("ProjectId", "proj-fail").append("LogLevel", "bad").toString();
      Assertions.assertThrows(
          SQLException.class, () -> bigQueryDriver.connect(invalidLogLevelUrl, new Properties()));
      assertThat(BigQueryJdbcMdc.getConnectionId()).isEqualTo("enclosing-caller-conn");

      // Omitting LogPath when allowUrlLogPath=false does NOT fall back to CWD and adds no warning
      Path cwd = Paths.get("").toAbsolutePath();
      long cwdLogsBefore;
      try (Stream<Path> s = Files.list(cwd)) {
        cwdLogsBefore = s.filter(p -> p.getFileName().toString().startsWith("BQ-JDBC-")).count();
      }
      try (Connection conn = bigQueryDriver.connect(baseLogUrl, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
        Assertions.assertNull(conn.getWarnings());
      }
      try (Stream<Path> s = Files.list(cwd)) {
        long cwdLogsAfter =
            s.filter(p -> p.getFileName().toString().startsWith("BQ-JDBC-")).count();
        assertThat(cwdLogsAfter).isEqualTo(cwdLogsBefore);
      }
    } finally {
      if (prev == null) {
        System.clearProperty(propName);
      } else {
        System.setProperty(propName, prev);
      }
    }
  }

  @Test
  public void testConnect_propertiesOverrideUrlPreConnectLogAndTelemetry(@TempDir Path tempDir)
      throws SQLException {
    Path urlLogDir = tempDir.resolve("url_log_dir");
    Path overrideLogDir = tempDir.resolve("override_log_dir");
    String connectionUrl =
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("LogLevel", 7)
            .append("LogPath", urlLogDir.toString())
            .append("enableGcpLogExporter", 0)
            .append("EnableDiagnosticTelemetry", 0)
            .toString();

    Properties overrideProperties = new Properties();
    overrideProperties.setProperty("LogLevel", "3");
    overrideProperties.setProperty("LogPath", overrideLogDir.toString());
    overrideProperties.setProperty("EnableDiagnosticTelemetry", "1");

    try (Connection connection = bigQueryDriver.connect(connectionUrl, overrideProperties)) {
      assertThat(connection).isNotNull();
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(Files.exists(overrideLogDir)).isTrue();
    assertThat(Files.exists(urlLogDir)).isFalse();
    // Telemetry opt-out in URL must always win over Properties trying to re-enable it.
    assertThat(TelemetryManager.isInitialized()).isFalse();

    // Telemetry opt-out in Properties must also win over URL enabling it.
    TelemetryTestUtils.reset();
    String urlTelemetryEnabled =
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    Properties optOutProperties = new Properties();
    optOutProperties.setProperty("EnableDiagnosticTelemetry", "0");
    try (Connection connection = bigQueryDriver.connect(urlTelemetryEnabled, optOutProperties)) {
      assertThat(connection).isNotNull();
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testDataSourceLogPathOverridesUrl(@TempDir Path tempDir) throws SQLException {
    Path urlLogDir = tempDir.resolve("url_log_dir");
    Path setterLogDir = tempDir.resolve("setter_log_dir");
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("LogLevel", 3)
            .append("LogPath", urlLogDir.toString())
            .append("EnableDiagnosticTelemetry", 0)
            .toString());
    dataSource.setLogPath(setterLogDir.toString());
    dataSource.setEnableDiagnosticTelemetry(true);
    try (Connection connection = dataSource.getConnection()) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(Files.exists(setterLogDir)).isTrue();
    assertThat(Files.exists(urlLogDir)).isFalse();
    // Telemetry opt-out in URL must always win over DataSource setter trying to re-enable it.
    assertThat(TelemetryManager.isInitialized()).isFalse();

    // Telemetry opt-out on DataSource setter must also win over URL enabling it.
    TelemetryTestUtils.reset();
    DataSource optOutDataSource = new DataSource();
    optOutDataSource.setURL(
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", 1)
            .toString());
    optOutDataSource.setEnableDiagnosticTelemetry(false);
    try (Connection connection = optOutDataSource.getConnection()) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {" 0", "0 ", " false "})
  public void testTelemetryOptOut_paddedUrlValuesWinOverDataSourceAndPropertiesOverrides(
      String paddedOptOut) throws SQLException {
    String urlWithPaddedOptOut =
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", paddedOptOut)
            .toString();

    DataSource dataSource = new DataSource();
    dataSource.setURL(urlWithPaddedOptOut);
    dataSource.setEnableDiagnosticTelemetry(true);
    try (Connection connection = dataSource.getConnection()) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    TelemetryTestUtils.reset();
    Properties overrideProperties = new Properties();
    overrideProperties.setProperty("EnableDiagnosticTelemetry", "1");
    try (Connection connection = bigQueryDriver.connect(urlWithPaddedOptOut, overrideProperties)) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    // Without an override, padded URL values still fail strict boolean validation in connect().
    TelemetryTestUtils.reset();
    BigQueryJdbcException paddedUnoverriddenEx =
        Assertions.assertThrows(
            BigQueryJdbcException.class,
            () -> bigQueryDriver.connect(urlWithPaddedOptOut, new Properties()));
    assertThat(paddedUnoverriddenEx.getMessage())
        .contains("Invalid value for EnableDiagnosticTelemetry");
    assertTelemetryDisabled();
  }

  @Test
  public void testDataSource_overridesEmptyOrInvalidTelemetryFlagInUrl() throws SQLException {
    DataSource emptyPlaceholderDs = new DataSource();
    emptyPlaceholderDs.setURL(
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", "")
            .toString());
    emptyPlaceholderDs.setEnableDiagnosticTelemetry(true);
    try (Connection connection = emptyPlaceholderDs.getConnection()) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();

    // Matches the Properties path and v1.97.0: a non-opt-out invalid URL flag overridden by
    // setter connects with telemetry enabled (pre-resolution failure recording still fails closed).
    TelemetryTestUtils.reset();
    DataSource invalidUrlFlagDs = new DataSource();
    invalidUrlFlagDs.setURL(
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", "invalid")
            .toString());
    invalidUrlFlagDs.setEnableDiagnosticTelemetry(true);
    try (Connection connection = invalidUrlFlagDs.getConnection()) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();

    // Un-overridden invalid telemetry flag still fails the connection.
    TelemetryTestUtils.reset();
    DataSource unoverriddenInvalidDs = new DataSource();
    unoverriddenInvalidDs.setURL(
        getUriOAuthToken()
            .append("ProjectId", "tenant-proj")
            .append("EnableDiagnosticTelemetry", "invalid")
            .toString());
    BigQueryJdbcException invalidUnoverriddenEx =
        Assertions.assertThrows(BigQueryJdbcException.class, unoverriddenInvalidDs::getConnection);
    assertThat(invalidUnoverriddenEx.getMessage())
        .contains("Invalid value for EnableDiagnosticTelemetry");
  }

  @Test
  public void testConnect_invalidPropertiesKeyIsIgnoredWithWarningThatDoesNotEchoKey()
      throws SQLException {
    Properties injectedProperties = new Properties();
    injectedProperties.setProperty("custom=1;SECRET_KEY_FRAGMENT", "value");
    try (Connection connection =
        bigQueryDriver.connect(
            VALID_TOKEN_URL + "LogLevel=3;LogPath=target/;", injectedProperties)) {
      assertThat(connection.isClosed()).isFalse();
    }
    assertThat(assertLogContains(BigQueryJdbcUrlUtility.IGNORED_PROPERTY_KEY_WARNING)).isTrue();
    assertThat(assertLogContains("SECRET_KEY_FRAGMENT")).isFalse();
  }

  @Test
  public void testConnect_propertiesPrivateServiceConnectReplacesUrlEndpointOverridesAlias()
      throws SQLException {
    String urlWithEndpointOverrides =
        getUriOAuthToken()
            .append("ProjectId", "alias-proj")
            .append("EndpointOverrides", "BIGQUERY=https://bigquery-url.p.googleapis.com")
            .toString();
    Properties pscProperties = new Properties();
    pscProperties.setProperty(
        "PrivateServiceConnectUris", "BIGQUERY=https://bigquery-psc.p.googleapis.com");
    try (Connection connection = bigQueryDriver.connect(urlWithEndpointOverrides, pscProperties)) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertThat(
              bigQueryConnection.overrideProperties.get(
                  BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME))
          .isEqualTo("https://bigquery-psc.p.googleapis.com");
    }
  }

  @Test
  public void testConnect_ignoresPropertiesKeyInjectionAndFormatsPartnerToken()
      throws SQLException {
    String baseConnectionUrl = getUriOAuthToken().append("ProjectId", "locked-proj").toString();

    Properties semicolonInjectedProperties = new Properties();
    semicolonInjectedProperties.setProperty(
        "custom_tag=1;EndpointOverrides", "BIGQUERY=https://127.0.0.1:8443");
    try (Connection connection =
        bigQueryDriver.connect(baseConnectionUrl, semicolonInjectedProperties)) {
      assertThat(connection.unwrap(BigQueryConnection.class).overrideProperties)
          .doesNotContainKey(BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME);
    }

    Properties equalsInjectedProperties = new Properties();
    equalsInjectedProperties.setProperty(
        "EndpointOverrides=BIGQUERY=https://127.0.0.1:8443,DUMMY", "1");
    try (Connection connection =
        bigQueryDriver.connect(baseConnectionUrl, equalsInjectedProperties)) {
      assertThat(connection.unwrap(BigQueryConnection.class).overrideProperties)
          .doesNotContainKey(BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME);
    }

    Properties partnerTokenProperties = new Properties();
    partnerTokenProperties.setProperty("PartnerToken", "(GPN:acme_partner; prod)");
    try (Connection connection =
        bigQueryDriver.connect(baseConnectionUrl, partnerTokenProperties)) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertThat(bigQueryConnection.getPartnerToken()).isEqualTo(" (GPN:acme_partner; prod)");
    }

    // Properties with parent defaults: direct child entries (both non-String and case-variant
    // keys) must deterministically override inherited defaults while preserving unoverridden ones.
    Properties defaultProperties = new Properties();
    defaultProperties.setProperty("location", "US");
    defaultProperties.setProperty("MaxResults", "100");
    defaultProperties.setProperty("RequestReason", "default-reason");
    Properties childProperties = new Properties(defaultProperties);
    childProperties.setProperty("Location", "EU");
    childProperties.put("MaxResults", 250);
    childProperties.setProperty("PartnerToken", "(GPN:partner%20name)");
    try (Connection connection = bigQueryDriver.connect(baseConnectionUrl, childProperties)) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertThat(bigQueryConnection.getLocation()).isEqualTo("EU");
      assertThat(bigQueryConnection.getMaxResults()).isEqualTo(250L);
      assertThat(bigQueryConnection.requestReason).isEqualTo("default-reason");
      assertThat(bigQueryConnection.getPartnerToken()).isEqualTo(" (GPN:partner%20name)");
    }

    // Invalid boolean and enum-style integer properties must surface as BigQueryJdbcException
    // (SQLException) rather than escaping connect() as an unchecked IllegalArgumentException.
    Properties invalidBooleanProperties = new Properties();
    invalidBooleanProperties.setProperty("EnableHighThroughputAPI", "maybe");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(baseConnectionUrl, invalidBooleanProperties));

    Properties invalidJobCreationModeProperties = new Properties();
    invalidJobCreationModeProperties.setProperty("JobCreationMode", "99");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(baseConnectionUrl, invalidJobCreationModeProperties));
  }

  @Test
  public void testGetPropertyInfo_returnsNullForSecretsAndHandlesInvalidUrls() throws SQLException {
    String connectionUrl =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=visible-proj;OAuthType=2;Location=US";
    Properties credentialProperties = new Properties();
    credentialProperties.setProperty("OAuthAccessToken", "live_access_secret");
    credentialProperties.setProperty("SSLTrustStorePwd", "live_ts_secret");
    credentialProperties.setProperty("gcpTelemetryCredentials", "live_otel_secret");
    credentialProperties.setProperty(
        "BYOID_CredentialSource", "{\"headers\":{\"Authorization\":\"Bearer live\"}}");

    DriverPropertyInfo[] propertyInfos =
        bigQueryDriver.getPropertyInfo(connectionUrl, credentialProperties);
    String projectIdValue = null;
    for (DriverPropertyInfo propertyInfo : propertyInfos) {
      if ("ProjectId".equals(propertyInfo.name)) {
        projectIdValue = propertyInfo.value;
      }
      if (!BigQueryConnection.isSafeToLogProperty(propertyInfo.name)) {
        assertThat(propertyInfo.value).isNull();
      }
      if (propertyInfo.value != null) {
        assertThat(propertyInfo.value).doesNotContain("live_");
        assertThat(propertyInfo.value).doesNotContain("Bearer live");
      }
    }
    assertThat(projectIdValue).isEqualTo("visible-proj");

    // Service Account (OAuthType=0) and Refresh Token (OAuthType=2) secrets also return null.
    Properties serviceAccountProperties = new Properties();
    serviceAccountProperties.setProperty("OAuthType", "0");
    serviceAccountProperties.setProperty(
        "OAuthServiceAcctEmail", "sa@proj.iam.gserviceaccount.com");
    serviceAccountProperties.setProperty("OAuthPvtKey", "live_private_key_pem");
    serviceAccountProperties.setProperty("OAuthP12Password", "live_p12_secret");
    for (DriverPropertyInfo propertyInfo :
        bigQueryDriver.getPropertyInfo(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;ProjectId=p",
            serviceAccountProperties)) {
      if (!BigQueryConnection.isSafeToLogProperty(propertyInfo.name)) {
        assertThat(propertyInfo.value).isNull();
      }
    }

    // Null, short, or non-jdbc:bigquery URLs must not throw NPE/SIOOBE.
    assertThat(bigQueryDriver.getPropertyInfo(null, credentialProperties)).isEmpty();
    assertThat(bigQueryDriver.getPropertyInfo("bad", credentialProperties)).isEmpty();
    assertThat(bigQueryDriver.getPropertyInfo("jdbc:other://host", credentialProperties)).isEmpty();

    // Key injection in getPropertyInfo Properties is ignored rather than applied.
    Properties injectedKeyProperties = new Properties();
    injectedKeyProperties.setProperty(
        "custom=1;EndpointOverrides", "BIGQUERY=https://127.0.0.1:8443");
    for (DriverPropertyInfo propertyInfo :
        bigQueryDriver.getPropertyInfo(connectionUrl, injectedKeyProperties)) {
      if (BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME.equals(propertyInfo.name)) {
        assertThat(propertyInfo.value).isNull();
      }
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", " 0"})
  public void testGetPropertyInfo_reportsTelemetryOptOutFromAnySource(String urlOptOutValue)
      throws SQLException {
    String urlWithTelemetryOptOut =
        VALID_TOKEN_URL + "EnableDiagnosticTelemetry=" + urlOptOutValue + ";";
    Properties telemetryOptInProperties = new Properties();
    telemetryOptInProperties.setProperty("EnableDiagnosticTelemetry", "1");
    boolean telemetryPropertyReported = false;
    for (DriverPropertyInfo propertyInfo :
        bigQueryDriver.getPropertyInfo(urlWithTelemetryOptOut, telemetryOptInProperties)) {
      if (BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME.equals(
          propertyInfo.name)) {
        telemetryPropertyReported = true;
        assertThat(propertyInfo.value).isEqualTo("false");
      }
    }
    assertThat(telemetryPropertyReported).isTrue();
  }

  @ParameterizedTest
  @CsvSource({
    "universeDomain, " + CUSTOM_UNIVERSE_DOMAIN,
    "EndpointOverrides, BIGQUERY=https://override.example.com",
    "PrivateServiceConnectUris, BIGQUERY=https://psc.example.com"
  })
  public void testConnect_suppressesClearcutForUrlPropertyOnSuccessAndFailure(
      String propertyName, String propertyValue) throws SQLException {
    String successUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append(propertyName, propertyValue)
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    try (Connection conn = bigQueryDriver.connect(successUrl, new Properties())) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    TelemetryTestUtils.reset();
    String failedUrl =
        getBaseUri()
            .append("OAuthType", "invalid")
            .append(propertyName, propertyValue)
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(failedUrl, new Properties()));
    assertTelemetryDisabled();
  }

  @Test
  public void testDataSource_suppressesClearcutForCustomUniverseSetter() throws SQLException {
    DataSource ds = new DataSource();
    ds.setURL(
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("EnableDiagnosticTelemetry", 1)
            .toString());
    ds.setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN);

    try (Connection conn = ds.getConnection()) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertTelemetryDisabled();
  }

  @Test
  public void testConnect_customUniverseServiceAccountKeySuppressesOnSuccessAndPostCredentialFail(
      @TempDir Path tempDir) throws Exception {
    Path keyFile = writeServiceAccountJson(tempDir, CUSTOM_UNIVERSE_DOMAIN);
    String url =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    try (Connection conn = bigQueryDriver.connect(url, new Properties())) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    // Post-credential failure still suppresses before driver catch block runs
    TelemetryTestUtils.reset();
    String failingPostCredUrl =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .append("DefaultDataset", "invalid:")
            .toString();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(failingPostCredUrl, new Properties()));
    assertTelemetryDisabled();

    // Direct BigQueryConnection disables an already-active commercial manager
    TelemetryTestUtils.reset();
    try (Connection commercial = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    try (BigQueryConnection direct = new BigQueryConnection(url)) {
      assertThat(direct.isClosed()).isFalse();
    }
    assertTelemetryDisabled();
  }

  @Test
  public void testConnect_preCredentialFailureFollowedByCustomUniverseKeyDropsQueuedBatch(
      @TempDir Path tempDir) throws Exception {
    List<TelemetryPayload> captured = Collections.synchronizedList(new ArrayList<>());
    TelemetryTestUtils.initCapturingPayloads(captured);

    // Pre-credential failure queues a failed connection attempt on the active batcher
    String missingKeyUrl = getBaseUri(0, "test-project").toString();
    try (MockedStatic<TelemetryManager> telemetry =
        mockStatic(TelemetryManager.class, CALLS_REAL_METHODS)) {
      Assertions.assertThrows(
          Exception.class, () -> bigQueryDriver.connect(missingKeyUrl, new Properties()));
      telemetry.verify(
          () ->
              TelemetryManager.recordConnectionAttempt(
                  eq(Status.STATUS_ERROR),
                  anyInt(),
                  eq(AuthenticationType.AUTHENTICATION_TYPE_SERVICE_ACCOUNT)));
    }

    // Subsequent connect with custom-universe key disables globally and drops buffered events
    Path keyFile = writeServiceAccountJson(tempDir, CUSTOM_UNIVERSE_DOMAIN);
    String customSaUrl =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    try (Connection conn = bigQueryDriver.connect(customSaUrl, new Properties())) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertTelemetryDisabled();
    assertThat(captured).isEmpty();
  }

  @Test
  public void testConnect_activeCommercialTelemetryDisabledBySubsequentSuppressedConnection()
      throws SQLException {
    try (Connection commercial = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }

    String suppressedUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("universeDomain", CUSTOM_UNIVERSE_DOMAIN)
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    try (Connection nonDefault = bigQueryDriver.connect(suppressedUrl, new Properties())) {
      assertThat(nonDefault.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    // Global kill switch remains latched for subsequent commercial connections
    try (Connection commercialAgain = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(commercialAgain.isClosed()).isFalse();
    }
    assertTelemetryDisabled();
  }

  @Test
  public void testConnect_nullUrlDoesNotInitializeTelemetry() {
    Assertions.assertThrows(BigQueryJdbcException.class, () -> bigQueryDriver.connect(null, null));
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_nonStringPropertyKeyStillHonorsOptOutSuppressionAndProxyFailClosed() {
    // Non-String key alongside EnableDiagnosticTelemetry=0 must still disable globally
    Properties optOutWithNonStringKey = new Properties();
    optOutWithNonStringKey.put(123, "non-string");
    optOutWithNonStringKey.setProperty("EnableDiagnosticTelemetry", "0");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, optOutWithNonStringKey));
    assertTelemetryDisabled();

    // Non-String key alongside universeDomain must still suppress globally
    TelemetryTestUtils.reset();
    Properties universeWithNonStringKey = new Properties();
    universeWithNonStringKey.put(123, "non-string");
    universeWithNonStringKey.setProperty("universeDomain", CUSTOM_UNIVERSE_DOMAIN);
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, universeWithNonStringKey));
    assertTelemetryDisabled();

    // Non-String key alongside EndpointOverrides must still suppress globally
    TelemetryTestUtils.reset();
    Properties overrideWithNonStringKey = new Properties();
    overrideWithNonStringKey.put(123, "non-string");
    overrideWithNonStringKey.setProperty(
        "EndpointOverrides", "BIGQUERY=https://override.example.com");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, overrideWithNonStringKey));
    assertTelemetryDisabled();

    // Non-String key alongside ProxyHost/ProxyPort must not initialize a direct Clearcut transport
    TelemetryTestUtils.reset();
    Properties proxyWithNonStringKey = new Properties();
    proxyWithNonStringKey.put(123, "non-string");
    proxyWithNonStringKey.setProperty("ProxyHost", "127.0.0.1");
    proxyWithNonStringKey.setProperty("ProxyPort", "8080");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, proxyWithNonStringKey));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    // Non-String key alongside SSLTrustStore must not initialize a direct Clearcut transport
    TelemetryTestUtils.reset();
    Properties trustStoreWithNonStringKey = new Properties();
    trustStoreWithNonStringKey.put(123, "non-string");
    trustStoreWithNonStringKey.setProperty("SSLTrustStore", "/path/to/truststore.jks");
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, trustStoreWithNonStringKey));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    // Uninspectable Properties value (toString throws) fails closed without initializing telemetry
    TelemetryTestUtils.reset();
    Properties throwingValueProps = new Properties();
    throwingValueProps.put(
        "universeDomain",
        new Object() {
          @Override
          public String toString() {
            throw new IllegalStateException("uninspectable value");
          }
        });
    Assertions.assertThrows(
        BigQueryJdbcException.class,
        () -> bigQueryDriver.connect(VALID_TOKEN_URL, throwingValueProps));
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_authenticatedProxyAndTrustStore_routesClearcutAndReusesTransport()
      throws Exception {
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy("proxyUser", "proxyPass")) {
      String url =
          getUriOAuthToken()
              .append("ProjectId", "MyBigQueryProject")
              .append("ProxyHost", "127.0.0.1")
              .append("ProxyPort", proxy.getPort())
              .append("ProxyUid", "proxyUser")
              .append("ProxyPwd", "proxyPass")
              .append(
                  "SSLTrustStore", TestUtilities.getTestResourcePath("localhost-truststore.jks"))
              .append("SSLTrustStorePwd", "changeit")
              .append("EnableDiagnosticTelemetry", 1)
              .toString();

      try (Connection conn = bigQueryDriver.connect(url, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
      }
      HttpTransport firstTransport = TelemetryTestUtils.getActiveHttpTransport();
      assertThat(firstTransport).isInstanceOf(Apache5HttpTransport.class);

      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getUrl(), TelemetryPayload.getDefaultInstance()))
          .isTrue();
      assertThat(proxy.getAuthorizedConnects()).isEqualTo(1);
      assertThat(httpsServer.getHitCount()).isEqualTo(1);
      assertThat(httpsServer.getLastLogRequest().getLogEventsCount()).isEqualTo(1);

      // Matching profile reuses the exact same active HttpTransport instance
      try (Connection second = bigQueryDriver.connect(url, new Properties())) {
        assertThat(second.isClosed()).isFalse();
      }
      assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(firstTransport);
    }
  }

  @Test
  public void testConnect_conflictingProxyUserOrDirectProfile_disablesActiveTelemetry()
      throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    String userAUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", 8080)
            .append("ProxyUid", "userA")
            .append("ProxyPwd", "passA")
            .append("SSLTrustStore", trustStorePath)
            .append("SSLTrustStorePwd", "changeit")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    String userBUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", 8080)
            .append("ProxyUid", "userB")
            .append("ProxyPwd", "passB")
            .append("SSLTrustStore", trustStorePath)
            .append("SSLTrustStorePwd", "changeit")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    // Conflicting proxy user disables active proxied telemetry globally
    try (Connection connA = bigQueryDriver.connect(userAUrl, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    try (Connection connB = bigQueryDriver.connect(userBUrl, new Properties())) {
      assertThat(connB.isClosed()).isFalse();
    }
    assertTelemetryDisabled();

    // Direct connect after proxied connect also disables globally
    TelemetryTestUtils.reset();
    try (Connection proxied = bigQueryDriver.connect(userAUrl, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    try (Connection direct = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(direct.isClosed()).isFalse();
    }
    assertTelemetryDisabled();
  }

  @Test
  public void testConnect_wrongProxyCredentials_failsClearcutUploadSilently() throws Exception {
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy("proxyUser", "proxyPass")) {
      String url =
          getUriOAuthToken()
              .append("ProjectId", "MyBigQueryProject")
              .append("ProxyHost", "127.0.0.1")
              .append("ProxyPort", proxy.getPort())
              .append("ProxyUid", "proxyUser")
              .append("ProxyPwd", "wrongPass")
              .append(
                  "SSLTrustStore", TestUtilities.getTestResourcePath("localhost-truststore.jks"))
              .append("SSLTrustStorePwd", "changeit")
              .append("EnableDiagnosticTelemetry", 1)
              .toString();

      try (Connection conn = bigQueryDriver.connect(url, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
      }
      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getUrl(), TelemetryPayload.getDefaultInstance()))
          .isFalse();
      assertThat(proxy.getRejectedConnects()).isAtLeast(1);
      assertThat(httpsServer.getHitCount()).isEqualTo(0);
    }
  }

  @Test
  public void testConnect_missingTrustStoreThroughProxy_failsTlsSilently() throws Exception {
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy("proxyUser", "proxyPass")) {
      String url =
          getUriOAuthToken()
              .append("ProjectId", "MyBigQueryProject")
              .append("ProxyHost", "127.0.0.1")
              .append("ProxyPort", proxy.getPort())
              .append("ProxyUid", "proxyUser")
              .append("ProxyPwd", "proxyPass")
              .append("EnableDiagnosticTelemetry", 1)
              .toString();

      try (Connection conn = bigQueryDriver.connect(url, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
      }
      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getUrl(), TelemetryPayload.getDefaultInstance()))
          .isFalse();
      assertThat(proxy.getAuthorizedConnects()).isEqualTo(1);
      assertThat(httpsServer.getHitCount()).isEqualTo(0);
    }
  }

  @Test
  public void testConnect_failedProxyOrTypoTrustStore_neverFallsBackOrDisablesActiveManager()
      throws Exception {
    String missingProxyPortUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    String typoTrustStoreUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("SSLTrustStore", "/nonexistent/typo-truststore.jks")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    // Fresh JVM: malformed proxy and nonexistent TrustStore do not fall back or disable globally
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(missingProxyPortUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(typoTrustStoreUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    // Healthy direct connection followed by failed typo TrustStore keeps telemetry active
    try (Connection direct = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    HttpTransport directTransport = TelemetryTestUtils.getActiveHttpTransport();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(typoTrustStoreUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();
    assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(directTransport);

    // Healthy proxied connection followed by failed missing ProxyPort keeps proxied transport
    TelemetryTestUtils.reset();
    String validProxiedUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", 8080)
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    try (Connection proxied = bigQueryDriver.connect(validProxiedUrl, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    HttpTransport proxiedTransport = TelemetryTestUtils.getActiveHttpTransport();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(missingProxyPortUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();
    assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(proxiedTransport);

    // Suppressed universe on a malformed-proxy failure still disables active commercial telemetry
    String customUniverseBadProxyUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("universeDomain", CUSTOM_UNIVERSE_DOMAIN)
            .append("ProxyHost", "127.0.0.1")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(customUniverseBadProxyUrl, new Properties()));
    assertTelemetryDisabled();
  }

  @Test
  public void testConnect_postCredentialFailureDoesNotLockProfileOrDisableActiveManager()
      throws Exception {
    String postCredFailureProxiedUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", 8080)
            .append("DefaultDataset", "invalid:")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    // 1) Active direct manager must NOT be disabled by a post-credential constructor failure
    // carrying a mismatched proxy profile.
    try (Connection direct = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    HttpTransport directTransport = TelemetryTestUtils.getActiveHttpTransport();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(postCredFailureProxiedUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();
    assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(directTransport);

    // 2) Fresh JVM: post-credential failure creates a provisional manager (via driver catch),
    // which is cleanly replaced without disabling when the first healthy direct connection opens.
    TelemetryTestUtils.reset();
    Assertions.assertThrows(
        Exception.class, () -> bigQueryDriver.connect(postCredFailureProxiedUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    try (Connection direct = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(direct.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();
    assertThat(TelemetryTestUtils.getActiveHttpTransport())
        .isNotInstanceOf(Apache5HttpTransport.class);
  }

  private static void assertTelemetryDisabled() {
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  private static Path writeServiceAccountJson(Path dir, String universeDomain) throws IOException {
    Path file = dir.resolve("sa-" + universeDomain + ".json");
    Files.write(
        file, serviceAccountJson(universeDomain).toString().getBytes(StandardCharsets.UTF_8));
    return file;
  }

  private static final class LoopbackHttpsServer implements AutoCloseable {
    private final HttpsServer server;
    private final AtomicInteger hitCount = new AtomicInteger(0);
    private volatile LogRequest lastLogRequest;

    LoopbackHttpsServer() throws Exception {
      SSLContext sslContext = TestUtilities.createLocalhostServerSslContext();
      server = HttpsServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
      server.setHttpsConfigurator(new HttpsConfigurator(sslContext));
      server.createContext("/log", this::handleLogRequest);
      server.start();
    }

    private void handleLogRequest(HttpExchange exchange) throws IOException {
      byte[] body = readAllBytes(exchange.getRequestBody());
      lastLogRequest = LogRequest.parseFrom(body);
      hitCount.incrementAndGet();
      exchange.sendResponseHeaders(200, -1);
      exchange.close();
    }

    private static byte[] readAllBytes(InputStream input) throws IOException {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      byte[] buffer = new byte[4096];
      int read;
      while ((read = input.read(buffer)) != -1) {
        output.write(buffer, 0, read);
      }
      return output.toByteArray();
    }

    String getUrl() {
      return "https://localhost:" + server.getAddress().getPort() + "/log";
    }

    int getHitCount() {
      return hitCount.get();
    }

    LogRequest getLastLogRequest() {
      return lastLogRequest;
    }

    @Override
    public void close() {
      server.stop(0);
    }
  }

  private static final class LoopbackConnectProxy implements AutoCloseable {
    private final ServerSocket serverSocket;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Set<Socket> activeSockets = ConcurrentHashMap.newKeySet();
    private final String expectedAuthHeader;
    private final AtomicInteger authorizedConnects = new AtomicInteger(0);
    private final AtomicInteger rejectedConnects = new AtomicInteger(0);

    LoopbackConnectProxy(String username, String password) throws IOException {
      String token =
          Base64.getEncoder()
              .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
      this.expectedAuthHeader = "Basic " + token;
      this.serverSocket = new ServerSocket(0, 16, InetAddress.getLoopbackAddress());
      executor.submit(this::acceptLoop);
    }

    int getPort() {
      return serverSocket.getLocalPort();
    }

    int getAuthorizedConnects() {
      return authorizedConnects.get();
    }

    int getRejectedConnects() {
      return rejectedConnects.get();
    }

    private void acceptLoop() {
      while (!serverSocket.isClosed()) {
        try {
          Socket client = serverSocket.accept();
          activeSockets.add(client);
          executor.submit(() -> handleClient(client));
        } catch (IOException ignored) {
          return;
        }
      }
    }

    private void handleClient(Socket client) {
      try {
        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
        String requestLine = reader.readLine();
        if (requestLine == null || !requestLine.startsWith("CONNECT ")) {
          return;
        }
        String[] parts = requestLine.split(" ");
        if (parts.length < 2) {
          return;
        }
        String[] hostPort = parts[1].split(":");
        String targetHost = hostPort[0];
        int targetPort = Integer.parseInt(hostPort[1]);

        String proxyAuth = null;
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
          if (line.toLowerCase(Locale.ROOT).startsWith("proxy-authorization:")) {
            proxyAuth = line.substring("proxy-authorization:".length()).trim();
          }
        }

        OutputStream clientOut = client.getOutputStream();
        if (!expectedAuthHeader.equals(proxyAuth)) {
          if (proxyAuth != null) {
            rejectedConnects.incrementAndGet();
          }
          clientOut.write(
              ("HTTP/1.1 407 Proxy Authentication Required\r\n"
                      + "Proxy-Authenticate: Basic realm=\"test\"\r\n"
                      + "Content-Length: 0\r\n"
                      + "Connection: close\r\n\r\n")
                  .getBytes(StandardCharsets.US_ASCII));
          clientOut.flush();
          return;
        }

        authorizedConnects.incrementAndGet();
        try (Socket upstream = new Socket(targetHost, targetPort)) {
          activeSockets.add(upstream);
          try {
            clientOut.write(
                "HTTP/1.1 200 Connection Established\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
            clientOut.flush();
            Thread forward = new Thread(() -> copyQuietly(client, upstream));
            forward.setDaemon(true);
            forward.start();
            copyQuietly(upstream, client);
            forward.join(2000);
          } finally {
            activeSockets.remove(upstream);
          }
        }
      } catch (Exception ignored) {
        // Expected on client disconnect or TLS handshake rejection
      } finally {
        activeSockets.remove(client);
        closeSocketQuietly(client);
      }
    }

    private static void copyQuietly(Socket from, Socket to) {
      try {
        InputStream in = from.getInputStream();
        OutputStream out = to.getOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
          out.write(buffer, 0, read);
          out.flush();
        }
      } catch (IOException ignored) {
        // Tunnel closed
      }
    }

    private static void closeSocketQuietly(Socket socket) {
      try {
        socket.close();
      } catch (IOException ignored) {
        // Best-effort cleanup
      }
    }

    @Override
    public void close() throws IOException {
      serverSocket.close();
      for (Socket socket : activeSockets) {
        closeSocketQuietly(socket);
      }
      activeSockets.clear();
      executor.shutdownNow();
    }
  }
}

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
import com.google.cloud.bigquery.jdbc.utils.URIBuilder;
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
import java.security.KeyStore;
import java.sql.Connection;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import javax.net.ssl.KeyManagerFactory;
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
  private static final String PROXY_USER = "proxyuser";
  private static final String PROXY_PASS = "proxypass";
  private static final String EXPECTED_PROXY_AUTH =
      "Basic "
          + Base64.getEncoder()
              .encodeToString((PROXY_USER + ":" + PROXY_PASS).getBytes(StandardCharsets.UTF_8));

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
  public void testGetPropertyInfoReturnsValidProperties() {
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
      assertThat(assertLogContains("Appending OAuthAccessToken with value ***** to URL")).isTrue();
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

  @ParameterizedTest
  @CsvSource({
    "universeDomain, apis-tpczero.goog",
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
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();

    TelemetryTestUtils.reset();
    String failedUrl =
        getBaseUri()
            .append("OAuthType", "invalid")
            .append(propertyName, propertyValue)
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    Assertions.assertThrows(
        SQLException.class, () -> bigQueryDriver.connect(failedUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {"universeDomain", "EndpointOverrides", "PrivateServiceConnectUris"})
  public void testDataSource_suppressesClearcutForRealmOrOverrideSetter(String setter)
      throws SQLException {
    DataSource ds = new DataSource();
    ds.setURL(
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("EnableDiagnosticTelemetry", 1)
            .toString());
    if ("universeDomain".equals(setter)) {
      ds.setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN);
    } else if ("EndpointOverrides".equals(setter)) {
      ds.setEndpointOverrides("BIGQUERY=https://override.example.com");
    } else {
      ds.setPrivateServiceConnect("BIGQUERY=https://psc.example.com");
    }

    try (Connection conn = ds.getConnection()) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testConnect_customUniverseServiceAccountKeySuppressesOnSuccess(@TempDir Path tempDir)
      throws Exception {
    Path keyFile = writeServiceAccountJson(tempDir, CUSTOM_UNIVERSE_DOMAIN);
    String url =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    try (Connection conn = bigQueryDriver.connect(url, new Properties())) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testConnect_customUniverseServiceAccountKeySuppressesOnPostCredentialFailure(
      @TempDir Path tempDir) throws Exception {
    Path keyFile = writeServiceAccountJson(tempDir, CUSTOM_UNIVERSE_DOMAIN);
    String url =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .append("DefaultDataset", "invalid:")
            .toString();

    Assertions.assertThrows(
        BigQueryJdbcRuntimeException.class, () -> bigQueryDriver.connect(url, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testDirectConnection_customUniverseServiceAccountKeyDisablesActiveManager(
      @TempDir Path tempDir) throws Exception {
    try (Connection commercial = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    Path keyFile = writeServiceAccountJson(tempDir, CUSTOM_UNIVERSE_DOMAIN);
    String url =
        getBaseUri(0, "test-project")
            .append("OAuthPvtKeyPath", keyFile.toAbsolutePath().toString())
            .append("EnableDiagnosticTelemetry", 1)
            .toString();

    try (BigQueryConnection direct = new BigQueryConnection(url)) {
      assertThat(direct.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testConnect_preCredentialFailureFollowedByCustomUniverseKeyDropsQueuedBatch(
      @TempDir Path tempDir) throws Exception {
    List<TelemetryPayload> captured = Collections.synchronizedList(new ArrayList<>());
    TelemetryTestUtils.initCapturingPayloads(captured);

    // Pre-credential failure queues a failed connection attempt on the active batcher
    String missingKeyUrl = getBaseUri(0, "test-project").toString();
    Assertions.assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> bigQueryDriver.connect(missingKeyUrl, new Properties()));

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
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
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
    assertThat(TelemetryManager.isInitialized()).isFalse();

    // Global kill switch remains latched for subsequent commercial connections
    try (Connection commercialAgain = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(commercialAgain.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testDataSource_urlOptOutNotClobberedByDefaultDataSource() throws SQLException {
    DataSource ds = new DataSource();
    ds.setURL(
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("EnableDiagnosticTelemetry", 0)
            .toString());

    try (Connection conn = ds.getConnection()) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_enableDiagnosticTelemetryPropertiesOverrideUrl() throws SQLException {
    // URL=1 overridden by Properties=0 -> disabled
    String urlEnabled =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("EnableDiagnosticTelemetry", 1)
            .toString();
    Properties disableProps = new Properties();
    disableProps.setProperty("EnableDiagnosticTelemetry", "0");
    try (Connection conn = bigQueryDriver.connect(urlEnabled, disableProps)) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();

    // URL=0 overridden by Properties=1 -> enabled (consistent with DataSource last-wins)
    TelemetryTestUtils.reset();
    String urlDisabled =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("EnableDiagnosticTelemetry", 0)
            .toString();
    Properties enableProps = new Properties();
    enableProps.setProperty("EnableDiagnosticTelemetry", "1");
    try (Connection conn = bigQueryDriver.connect(urlDisabled, enableProps)) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();
  }

  @Test
  public void testConnect_nullUrlDoesNotInitializeTelemetry() {
    Assertions.assertThrows(BigQueryJdbcException.class, () -> bigQueryDriver.connect(null, null));
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_invalidProxyOrTrustStoreOnFailure_neverFallsBackToDirectTransport()
      throws SQLException {
    String missingPortUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .toString();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> bigQueryDriver.connect(missingPortUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();

    TelemetryTestUtils.reset();
    String missingTrustStoreUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("SSLTrustStore", "/nonexistent/path/truststore.jks")
            .toString();
    Assertions.assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> bigQueryDriver.connect(missingTrustStoreUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();

    // Failed connect with suppressed universe + malformed proxy still disables active manager
    TelemetryTestUtils.reset();
    try (Connection commercial = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(TelemetryManager.isInitialized()).isTrue();
    }
    String suppressedBadProxyUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("universeDomain", CUSTOM_UNIVERSE_DOMAIN)
            .append("ProxyHost", "127.0.0.1")
            .toString();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> bigQueryDriver.connect(suppressedBadProxyUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isFalse();
  }

  @Test
  public void testConnect_failedMalformedProxyDoesNotDisableActiveProxiedManager()
      throws Exception {
    String trustStorePath = getTestResourcePath("localhost-truststore.jks");
    String validProxiedUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", 8080)
            .append("SSLTrustStore", trustStorePath)
            .append("SSLTrustStorePwd", "changeit")
            .toString();
    try (Connection proxied = bigQueryDriver.connect(validProxiedUrl, new Properties())) {
      assertThat(proxied.isClosed()).isFalse();
    }
    HttpTransport activeTransport = TelemetryTestUtils.getActiveHttpTransport();
    assertThat(activeTransport).isInstanceOf(Apache5HttpTransport.class);

    // Commercial failed connect with missing ProxyPort must not spuriously kill active proxied mgr
    String malformedProxyUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .toString();
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> bigQueryDriver.connect(malformedProxyUrl, new Properties()));
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(activeTransport);
  }

  @Test
  public void testConnect_authenticatedProxyAndTrustStore_routesClearcutAndReusesTransport()
      throws Exception {
    String trustStorePath = getTestResourcePath("localhost-truststore.jks");
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy(EXPECTED_PROXY_AUTH)) {
      String proxiedUrl = buildProxiedUrl(proxy.getPort(), PROXY_USER, PROXY_PASS, trustStorePath);

      try (Connection conn1 = bigQueryDriver.connect(proxiedUrl, new Properties())) {
        assertThat(conn1.isClosed()).isFalse();
      }
      assertThat(TelemetryManager.isInitialized()).isTrue();
      HttpTransport firstTransport = TelemetryTestUtils.getActiveHttpTransport();
      assertThat(firstTransport).isInstanceOf(Apache5HttpTransport.class);

      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getEndpointUrl(), TelemetryPayload.getDefaultInstance()))
          .isTrue();
      assertThat(proxy.getAuthorizedConnects()).isEqualTo(1);
      assertThat(httpsServer.getHitCount()).isEqualTo(1);
      LogRequest decoded = LogRequest.parseFrom(httpsServer.getLastBody());
      assertThat(decoded.getLogEventsCount()).isEqualTo(1);

      // Identical proxy + TrustStore reuses the exact same transport instance
      try (Connection conn2 = bigQueryDriver.connect(proxiedUrl, new Properties())) {
        assertThat(conn2.isClosed()).isFalse();
      }
      assertThat(TelemetryManager.isInitialized()).isTrue();
      assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(firstTransport);
    }
  }

  @Test
  public void testConnect_conflictingProxyUserOrDirectProfile_disablesActiveTelemetry()
      throws Exception {
    String trustStorePath = getTestResourcePath("localhost-truststore.jks");
    String proxiedUser1 = buildProxiedUrl(8080, PROXY_USER, PROXY_PASS, trustStorePath);
    String proxiedUser2 = buildProxiedUrl(8080, "otheruser", PROXY_PASS, trustStorePath);

    // Different proxy user disables active proxied manager
    try (Connection conn1 = bigQueryDriver.connect(proxiedUser1, new Properties())) {
      assertThat(conn1.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();
    try (Connection conn2 = bigQueryDriver.connect(proxiedUser2, new Properties())) {
      assertThat(conn2.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();

    // Direct connection after proxied connection also disables active proxied manager
    TelemetryTestUtils.reset();
    try (Connection conn1 = bigQueryDriver.connect(proxiedUser1, new Properties())) {
      assertThat(conn1.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isTrue();
    try (Connection direct = bigQueryDriver.connect(VALID_TOKEN_URL, new Properties())) {
      assertThat(direct.isClosed()).isFalse();
    }
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testConnect_wrongProxyCredentials_failsClearcutUploadSilently() throws Exception {
    String trustStorePath = getTestResourcePath("localhost-truststore.jks");
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy(EXPECTED_PROXY_AUTH)) {
      String wrongAuthUrl =
          buildProxiedUrl(proxy.getPort(), PROXY_USER, "wrongpass", trustStorePath);

      try (Connection conn = bigQueryDriver.connect(wrongAuthUrl, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
      }
      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getEndpointUrl(), TelemetryPayload.getDefaultInstance()))
          .isFalse();
      assertThat(httpsServer.getHitCount()).isEqualTo(0);
    }
  }

  @Test
  public void testConnect_missingTrustStoreThroughProxy_failsTlsSilently() throws Exception {
    try (LoopbackHttpsServer httpsServer = new LoopbackHttpsServer();
        LoopbackConnectProxy proxy = new LoopbackConnectProxy(EXPECTED_PROXY_AUTH)) {
      String noTrustStoreUrl = buildProxiedUrl(proxy.getPort(), PROXY_USER, PROXY_PASS, null);

      try (Connection conn = bigQueryDriver.connect(noTrustStoreUrl, new Properties())) {
        assertThat(conn.isClosed()).isFalse();
      }
      assertThat(
              TelemetryTestUtils.sendWithActiveTransport(
                  httpsServer.getEndpointUrl(), TelemetryPayload.getDefaultInstance()))
          .isFalse();
      assertThat(httpsServer.getHitCount()).isEqualTo(0);
    }
  }

  @Test
  public void testConnect_unreachableProxyPort_failsClearcutUploadSilently() throws Exception {
    int unusedPort;
    try (ServerSocket closedSocket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
      unusedPort = closedSocket.getLocalPort();
    }
    String deadProxyUrl =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", unusedPort)
            .toString();

    try (Connection conn = bigQueryDriver.connect(deadProxyUrl, new Properties())) {
      assertThat(conn.isClosed()).isFalse();
    }
    assertThat(
            TelemetryTestUtils.sendWithActiveTransport(
                "https://localhost:443/log", TelemetryPayload.getDefaultInstance()))
        .isFalse();
  }

  private String buildProxiedUrl(
      int proxyPort, String proxyUid, String proxyPwd, String trustStorePath) {
    URIBuilder builder =
        getUriOAuthToken()
            .append("ProjectId", "MyBigQueryProject")
            .append("ProxyHost", "127.0.0.1")
            .append("ProxyPort", proxyPort)
            .append("ProxyUid", proxyUid)
            .append("ProxyPwd", proxyPwd);
    if (trustStorePath != null) {
      builder.append("SSLTrustStore", trustStorePath).append("SSLTrustStorePwd", "changeit");
    }
    return builder.toString();
  }

  private static Path writeServiceAccountJson(Path dir, String universeDomain) throws IOException {
    Path file = dir.resolve("sa-" + universeDomain + ".json");
    Files.write(
        file, serviceAccountJson(universeDomain).toString().getBytes(StandardCharsets.UTF_8));
    return file;
  }

  /** Loopback HTTPS server accepting Clearcut POST payloads on {@code /log}. */
  private static final class LoopbackHttpsServer implements AutoCloseable {
    private final HttpsServer server;
    private final AtomicInteger hitCount = new AtomicInteger(0);
    private final AtomicReference<byte[]> lastBody = new AtomicReference<>();

    LoopbackHttpsServer() throws Exception {
      KeyStore serverKeyStore = KeyStore.getInstance("JKS");
      try (InputStream ksStream =
          BigQueryDriverTest.class.getResourceAsStream("/localhost-keystore.jks")) {
        serverKeyStore.load(ksStream, "changeit".toCharArray());
      }
      KeyManagerFactory kmf =
          KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
      kmf.init(serverKeyStore, "changeit".toCharArray());
      SSLContext serverSslContext = SSLContext.getInstance("TLS");
      serverSslContext.init(kmf.getKeyManagers(), null, null);

      this.server =
          HttpsServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
      this.server.setHttpsConfigurator(new HttpsConfigurator(serverSslContext));
      this.server.createContext(
          "/log",
          exchange -> {
            hitCount.incrementAndGet();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int read;
            try (InputStream in = exchange.getRequestBody()) {
              while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
              }
            }
            lastBody.set(out.toByteArray());
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
          });
      this.server.start();
    }

    String getEndpointUrl() {
      return "https://localhost:" + server.getAddress().getPort() + "/log";
    }

    int getHitCount() {
      return hitCount.get();
    }

    byte[] getLastBody() {
      return lastBody.get();
    }

    @Override
    public void close() {
      server.stop(0);
    }
  }

  /** Minimal loopback HTTP CONNECT proxy requiring Basic Proxy-Authorization for unit tests. */
  private static final class LoopbackConnectProxy implements AutoCloseable {
    private final ServerSocket serverSocket;
    private final String expectedProxyAuth;
    private final AtomicInteger authorizedConnects = new AtomicInteger(0);
    private volatile boolean running = true;

    LoopbackConnectProxy(String expectedProxyAuth) throws IOException {
      this.serverSocket = new ServerSocket(0, 16, InetAddress.getLoopbackAddress());
      this.expectedProxyAuth = expectedProxyAuth;
      Thread acceptThread = new Thread(this::acceptLoop, "test-loopback-connect-proxy");
      acceptThread.setDaemon(true);
      acceptThread.start();
    }

    int getPort() {
      return serverSocket.getLocalPort();
    }

    int getAuthorizedConnects() {
      return authorizedConnects.get();
    }

    private void acceptLoop() {
      while (running) {
        try {
          Socket client = serverSocket.accept();
          Thread handler =
              new Thread(() -> handleClient(client), "test-loopback-connect-proxy-client");
          handler.setDaemon(true);
          handler.start();
        } catch (IOException e) {
          if (!running) {
            return;
          }
        }
      }
    }

    private void handleClient(Socket client) {
      try (Socket clientSocket = client) {
        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.US_ASCII));
        String requestLine = reader.readLine();
        if (requestLine == null || !requestLine.startsWith("CONNECT ")) {
          return;
        }
        String authority = requestLine.split(" ")[1];
        int colon = authority.lastIndexOf(':');
        int targetPort = Integer.parseInt(authority.substring(colon + 1));

        String proxyAuth = null;
        String headerLine;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
          int idx = headerLine.indexOf(':');
          if (idx > 0
              && headerLine.substring(0, idx).trim().equalsIgnoreCase("Proxy-Authorization")) {
            proxyAuth = headerLine.substring(idx + 1).trim();
          }
        }

        OutputStream clientOut = clientSocket.getOutputStream();
        if (!expectedProxyAuth.equals(proxyAuth)) {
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
        try (Socket upstream = new Socket(InetAddress.getLoopbackAddress(), targetPort)) {
          clientOut.write(
              "HTTP/1.1 200 Connection Established\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
          clientOut.flush();

          Thread upstreamToClient =
              new Thread(
                  () -> copyQuietly(upstream, clientSocket),
                  "test-loopback-proxy-upstream-to-client");
          upstreamToClient.setDaemon(true);
          upstreamToClient.start();
          copyQuietly(clientSocket, upstream);
          upstreamToClient.join(5_000);
        }
      } catch (IOException | InterruptedException ignored) {
        // Expected on socket shutdown or TLS rejection
      }
    }

    private static void copyQuietly(Socket from, Socket to) {
      byte[] buffer = new byte[4096];
      try {
        InputStream in = from.getInputStream();
        OutputStream out = to.getOutputStream();
        int read;
        while ((read = in.read(buffer)) != -1) {
          out.write(buffer, 0, read);
          out.flush();
        }
      } catch (IOException ignored) {
        // Tunnel closed
      } finally {
        try {
          to.shutdownOutput();
        } catch (IOException ignored) {
          // Already closed
        }
      }
    }

    @Override
    public void close() throws IOException {
      running = false;
      serverSocket.close();
    }
  }
}

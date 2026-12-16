/*
 * Copyright 2024 Google LLC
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.gax.httpjson.HttpJsonConscryptUtils;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.io.ByteStreams;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.mockito.MockedStatic;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
public class BigQueryJdbcProxyUtilityTest {
  private static final String DISABLE_CONSCRYPT_PROPERTY =
      "com.google.api.gax.httpjson.disableConscrypt";

  private String previousDisableConscryptProperty;

  @BeforeEach
  public void setUp() {
    previousDisableConscryptProperty = System.getProperty(DISABLE_CONSCRYPT_PROPERTY);
    System.clearProperty(DISABLE_CONSCRYPT_PROPERTY);
  }

  @AfterEach
  public void tearDown() {
    if (previousDisableConscryptProperty == null) {
      System.clearProperty(DISABLE_CONSCRYPT_PROPERTY);
    } else {
      System.setProperty(DISABLE_CONSCRYPT_PROPERTY, previousDisableConscryptProperty);
    }
  }

  @Test
  public void testParsingAllProxyProperties() {
    Map<String, String> result =
        BigQueryJdbcProxyUtility.parseProxyProperties(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "ProjectId=MyBigQueryProject;OAuthType=3;"
                + "ProxyHost=34.94.167.18;"
                + "ProxyPort=3128;"
                + "ProxyUid=fahmz;"
                + "ProxyPwd=pass;",
            null);

    assertThat(result.get("ProxyHost")).isEqualTo("34.94.167.18");
    assertThat(result.get("ProxyPort")).isEqualTo("3128");
    assertThat(result.get("ProxyUid")).isEqualTo("fahmz");
    assertThat(result.get("ProxyPwd")).isEqualTo("pass");
  }

  @Test
  public void testParsingInvalidPortThrowsIllegalArgument() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=34.94.167.18;"
                    + "ProxyPort=portnumber;"
                    + "ProxyUid=fahmz;"
                    + "ProxyPwd=pass;",
                null));
  }

  @Test
  public void testMissingHostThrowsIllegalArgument() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyPort=3128;"
                    + "ProxyUid=fahmz;"
                    + "ProxyPwd=pass;",
                null));
  }

  @Test
  public void testMissingPortThrowsIllegalArgument() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=34.94.167.18;"
                    + "ProxyUid=fahmz;"
                    + "ProxyPwd=pass;",
                null));
  }

  @Test
  public void testMissingUidWithPwdThrowsIllegalArgument() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=34.94.167.18;"
                    + "ProxyPort=3128;"
                    + "ProxyPwd=pass;",
                null));
  }

  @Test
  public void testMissingPwdWithUidThrowsIllegalArgument() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=34.94.167.18;"
                    + "ProxyPort=3128;"
                    + "ProxyUid=fahmz;",
                null));
  }

  @Test
  public void testGetHttpTransportOptionsWithAuthenticatedProxy() {
    String connection_uri =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=TestProject"
            + ";OAuthType=3;"
            + "ProxyHost=34.94.167.18;"
            + "ProxyPort=3128;"
            + "ProxyUid=fahmz;"
            + "ProxyPwd=pass;";

    Map<String, String> proxyProperties =
        BigQueryJdbcProxyUtility.parseProxyProperties(connection_uri, null);
    HttpTransportOptions result =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties, null, null, null, null, null, null, "TestClass");
    assertNotNull(result);
  }

  @Test
  public void testGetHttpTransportOptionsWithNonAuthenticatedProxy() {
    String connection_uri =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=TestProject"
            + ";OAuthType=3;"
            + "ProxyHost=34.94.167.18;"
            + "ProxyPort=3128;";

    Map<String, String> proxyProperties =
        BigQueryJdbcProxyUtility.parseProxyProperties(connection_uri, null);
    HttpTransportOptions result =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties, null, null, null, null, null, null, "TestClass");
    assertNotNull(result);
  }

  @Test
  public void testGetHttpTransportOptionsWithNoProxySettingsReturnsDefaultOptions() {
    String connection_uri =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=TestProject"
            + ";OAuthType=3;";

    Map<String, String> proxyProperties =
        BigQueryJdbcProxyUtility.parseProxyProperties(connection_uri, null);
    HttpTransportOptions result =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties, null, null, null, null, null, null, "TestClass");
    assertNotNull(result);
    assertNotNull(result.getHttpTransportFactory());
  }

  @Test
  public void testBlankOrWhitespaceHostThrowsAndTrimmedHostIsStored() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=   ;"
                    + "ProxyPort=3128;",
                null));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BigQueryJdbcProxyUtility.parseProxyProperties(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=MyBigQueryProject;OAuthType=3;"
                    + "ProxyHost=proxy corp;"
                    + "ProxyPort=3128;",
                null));

    Map<String, String> trimmed =
        BigQueryJdbcProxyUtility.parseProxyProperties(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "ProjectId=MyBigQueryProject;OAuthType=3;"
                + "ProxyHost= 127.0.0.1 ;"
                + "ProxyPort=3128;",
            null);
    assertThat(trimmed.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME)).isEqualTo("127.0.0.1");
  }

  @Test
  public void testTryParseProxyProperties_validAndInvalidConfigurations() {
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(new DataSource()))
        .isEqualTo(Optional.of(Collections.emptyMap()));

    DataSource validDs = new DataSource();
    validDs.setProxyHost(" 127.0.0.1 ");
    validDs.setProxyPort("8080");
    validDs.setProxyUid("user");
    validDs.setProxyPwd("pass");
    Optional<Map<String, String>> valid = BigQueryJdbcProxyUtility.tryParseProxyProperties(validDs);
    assertThat(valid.isPresent()).isTrue();
    assertThat(valid.get()).containsEntry("ProxyHost", "127.0.0.1");
    assertThat(valid.get()).containsEntry("ProxyPort", "8080");
    assertThat(valid.get()).containsEntry("ProxyUid", "user");
    assertThat(valid.get()).containsEntry("ProxyPwd", "pass");

    DataSource blankHost = new DataSource();
    blankHost.setProxyHost("   ");
    blankHost.setProxyPort("8080");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(blankHost).isPresent()).isFalse();

    DataSource whitespaceHost = new DataSource();
    whitespaceHost.setProxyHost("proxy corp");
    whitespaceHost.setProxyPort("8080");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(whitespaceHost).isPresent())
        .isFalse();

    DataSource missingPort = new DataSource();
    missingPort.setProxyHost("127.0.0.1");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(missingPort).isPresent()).isFalse();

    DataSource badPort = new DataSource();
    badPort.setProxyHost("127.0.0.1");
    badPort.setProxyPort("99999");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(badPort).isPresent()).isFalse();

    DataSource missingPwd = new DataSource();
    missingPwd.setProxyHost("127.0.0.1");
    missingPwd.setProxyPort("8080");
    missingPwd.setProxyUid("user");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(missingPwd).isPresent()).isFalse();

    DataSource authOnly = new DataSource();
    authOnly.setProxyUid("user");
    authOnly.setProxyPwd("pass");
    assertThat(BigQueryJdbcProxyUtility.tryParseProxyProperties(authOnly).isPresent()).isFalse();
  }

  @Test
  public void testHasProxyAndHasProxyAuth() {
    assertFalse(BigQueryJdbcProxyUtility.hasProxy(Collections.emptyMap()));
    assertFalse(BigQueryJdbcProxyUtility.hasProxyAuth(Collections.emptyMap()));

    Map<String, String> hostOnly = new HashMap<>();
    hostOnly.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    assertFalse(BigQueryJdbcProxyUtility.hasProxy(hostOnly));

    Map<String, String> proxyOnly = new HashMap<>();
    proxyOnly.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    proxyOnly.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "3128");
    assertTrue(BigQueryJdbcProxyUtility.hasProxy(proxyOnly));
    assertFalse(BigQueryJdbcProxyUtility.hasProxyAuth(proxyOnly));

    Map<String, String> partialAuth = new HashMap<>(proxyOnly);
    partialAuth.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, "user");
    assertFalse(BigQueryJdbcProxyUtility.hasProxyAuth(partialAuth));

    Map<String, String> fullAuth = new HashMap<>(partialAuth);
    fullAuth.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, "pass");
    assertTrue(BigQueryJdbcProxyUtility.hasProxyAuth(fullAuth));
  }

  @Test
  public void testCreateSslConfig_defaultJdkProviderAndNullPathAndActionableError()
      throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_withpass.jks");
    BigQueryJdbcProxyUtility.SslConfig customStore =
        BigQueryJdbcProxyUtility.createSslConfig(trustStorePath, "testpassword", "JKS", null, null);
    assertNotNull(customStore.sslContext);
    assertNotNull(customStore.trustManager);
    assertThat(customStore.sslContext.getProvider().getName()).isNotEqualTo("Conscrypt");

    BigQueryJdbcProxyUtility.SslConfig defaultTrust =
        BigQueryJdbcProxyUtility.createSslConfig(null, null, null, null, null);
    assertNotNull(defaultTrust.sslContext);
    assertNotNull(defaultTrust.trustManager);

    BigQueryJdbcRuntimeException ex =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcProxyUtility.createSslConfig(
                    trustStorePath, "super-secret-wrong-pwd", "JKS", null, null));
    assertThat(ex.getMessage()).contains(trustStorePath);
    assertThat(ex.getMessage()).contains("JKS");
    assertThat(ex.getMessage()).doesNotContain("super-secret-wrong-pwd");
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_noPassword() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            trustStorePath,
            null,
            null,
            null,
            null,
            null,
            "TestClass");
    assertNotNull(options);
    assertNotNull(options.getHttpTransportFactory());
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_withCorrectPassword() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_withpass.jks");
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            trustStorePath,
            "testpassword",
            null,
            null,
            null,
            null,
            "TestClass");
    assertNotNull(options);
    assertNotNull(options.getHttpTransportFactory());
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_withIncorrectPassword()
      throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_withpass.jks");
    BigQueryJdbcRuntimeException exception =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcProxyUtility.getHttpTransportOptions(
                    Collections.<String, String>emptyMap(),
                    trustStorePath,
                    "wrongpassword",
                    null,
                    null,
                    null,
                    null,
                    "TestClass"));
    assertThat(exception.getCause()).isInstanceOf(IOException.class);
  }

  @Test
  public void testGetHttpTransportOptions_withInvalidSslTrustStorePath() {
    String invalidPath = "/path/to/nonexistent/truststore.jks";
    BigQueryJdbcRuntimeException exception =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcProxyUtility.getHttpTransportOptions(
                    Collections.<String, String>emptyMap(),
                    invalidPath,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "TestClass"));

    assertThat(exception.getCause()).isInstanceOf(FileNotFoundException.class);
  }

  @Test
  public void testGetHttpTransportOptions_withSslAndProxy() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    Map<String, String> proxyProperties = new HashMap<>();
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "proxy.example.com");
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "8080");

    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties, trustStorePath, null, null, null, null, null, "TestClass");
    assertNotNull(options);
    assertNotNull(options.getHttpTransportFactory());
  }

  @Test
  public void testGetTransportChannelProvider_withSslTrustStore_noPassword() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    TransportChannelProvider provider =
        BigQueryJdbcProxyUtility.getTransportChannelProvider(
            Collections.<String, String>emptyMap(), trustStorePath, null, null, null, "TestClass");
    assertNotNull(provider);
  }

  @Test
  public void testGetTransportChannelProvider_withSslTrustStore_withCorrectPassword()
      throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_withpass.jks");
    TransportChannelProvider provider =
        BigQueryJdbcProxyUtility.getTransportChannelProvider(
            Collections.<String, String>emptyMap(),
            trustStorePath,
            "testpassword",
            null,
            null,
            "TestClass");
    assertNotNull(provider);
  }

  @Test
  public void testGetTransportChannelProvider_withSslAndProxy() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    Map<String, String> proxyProperties = new HashMap<>();
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "proxy.example.com");
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "8080");

    TransportChannelProvider provider =
        BigQueryJdbcProxyUtility.getTransportChannelProvider(
            proxyProperties, trustStorePath, null, null, null, "TestClass");
    assertNotNull(provider);
  }

  @Test
  public void testGetTransportChannelProvider_noProxyNoSsl_returnsNull() {
    TransportChannelProvider provider =
        BigQueryJdbcProxyUtility.getTransportChannelProvider(
            Collections.<String, String>emptyMap(), null, null, null, null, "TestClass");
    assertNull(provider);
  }

  @Test
  public void testGetHttpTransportOptions_noProxyNoSsl_returnsDefaultOptions() {
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            null,
            null,
            null,
            null,
            null,
            null,
            "TestClass");
    assertNotNull(options);
    assertNotNull(options.getHttpTransportFactory());
  }

  @Test
  public void testGetHttpTransportOptions_withTimeouts_returnsOptions() {
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            null,
            null,
            null,
            null,
            10000,
            20000,
            "TestClass");
    assertNotNull(options);
    assertThat(options.getConnectTimeout()).isEqualTo(10000);
    assertThat(options.getReadTimeout()).isEqualTo(20000);
  }

  @Test
  public void testGetHttpTransportOptions_withConnectTimeoutOnly_returnsOptions() {
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            null,
            null,
            null,
            null,
            10000,
            null,
            "TestClass");
    assertNotNull(options);
    assertThat(options.getConnectTimeout()).isEqualTo(10000);
    // readTimeout defaults to HttpTransport's internal default, not asserted here.
  }

  @Test
  public void testGetHttpTransportOptions_withReadTimeoutOnly_returnsOptions() {
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            null,
            null,
            null,
            null,
            null,
            20000,
            "TestClass");
    assertNotNull(options);
    assertThat(options.getReadTimeout()).isEqualTo(20000);
    // connectTimeout defaults to HttpTransport's internal default, not asserted here.
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_withCustomType() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    HttpTransportOptions options =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
            Collections.<String, String>emptyMap(),
            trustStorePath,
            null,
            "JKS",
            null,
            null,
            null,
            "TestClass");
    assertNotNull(options);
    assertNotNull(options.getHttpTransportFactory());
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_withInvalidProvider() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    BigQueryJdbcRuntimeException exception =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcProxyUtility.getHttpTransportOptions(
                    Collections.<String, String>emptyMap(),
                    trustStorePath,
                    null,
                    "JKS",
                    "FakeProvider",
                    null,
                    null,
                    "TestClass"));
    assertThat(exception.getCause()).isInstanceOf(java.security.NoSuchProviderException.class);
  }

  @Test
  public void testGetHttpTransportOptions_withProxyAndNoTrustStore_usesConscryptTrustManager()
      throws Exception {
    SSLContext serverSslContext = TestUtilities.createLocalhostServerSslContext();

    try (ServerSocket proxyServer = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
      Thread serverThread =
          new Thread(
              () -> {
                try (Socket clientSocket = proxyServer.accept()) {
                  BufferedReader reader =
                      new BufferedReader(
                          new InputStreamReader(
                              clientSocket.getInputStream(), StandardCharsets.US_ASCII));
                  String line;
                  while ((line = reader.readLine()) != null && !line.isEmpty()) {
                    // Read HTTP CONNECT request headers
                  }
                  OutputStream out = clientSocket.getOutputStream();
                  out.write(
                      "HTTP/1.1 200 Connection Established\r\n\r\n"
                          .getBytes(StandardCharsets.US_ASCII));
                  out.flush();

                  try (SSLSocket sslSocket =
                      (SSLSocket)
                          serverSslContext
                              .getSocketFactory()
                              .createSocket(
                                  clientSocket,
                                  clientSocket.getInetAddress().getHostAddress(),
                                  clientSocket.getPort(),
                                  true)) {
                    sslSocket.setUseClientMode(false);
                    sslSocket.startHandshake();
                  }
                } catch (IOException ignored) {
                  // Expected when client rejects self-signed server cert
                }
              });
      serverThread.setDaemon(true);
      serverThread.start();

      Map<String, String> proxyProperties = new HashMap<>();
      proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
      proxyProperties.put(
          BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME,
          String.valueOf(proxyServer.getLocalPort()));

      HttpTransportOptions options =
          BigQueryJdbcProxyUtility.getHttpTransportOptions(
              proxyProperties, null, null, null, null, null, null, "TestClass");
      HttpTransport transport = options.getHttpTransportFactory().create();

      SSLHandshakeException ex =
          assertThrows(
              SSLHandshakeException.class,
              () ->
                  transport
                      .createRequestFactory()
                      .buildGetRequest(new GenericUrl("https://localhost:8443/"))
                      .execute());

      // Conscrypt's TrustManagerImpl reports "Trust anchor for certification path not found",
      // whereas falling back to JDK's SunJSSE X509TrustManagerImpl reports "PKIX path building
      // failed" (and fails TLS 1.3 handshakes with "Unknown authType: GENERIC").
      assertThat(ex.getMessage()).contains("Trust anchor for certification path not found");
    }
  }

  @Test
  public void
      testGetHttpTransportOptions_withProxyAndNoTrustStore_disabledBySystemProperty_skipsConscryptSslConfig() {
    System.setProperty(DISABLE_CONSCRYPT_PROPERTY, "true");
    Map<String, String> proxyProperties = new HashMap<>();
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "3128");

    try (MockedStatic<BigQueryJdbcProxyUtility> mocked =
        mockStatic(BigQueryJdbcProxyUtility.class, CALLS_REAL_METHODS)) {
      BigQueryJdbcProxyUtility.getHttpTransportOptions(
          proxyProperties, null, null, null, null, null, null, "TestClass");

      // With a proxy and no custom truststore, BigQueryJdbcProxyUtility normally calls
      // createSslConfig(..., conscryptProvider) to configure Conscrypt. When disabled, it must
      // skip createSslConfig(...) so Apache HttpClient keeps the JVM's default SSLContext.
      mocked.verify(
          () -> BigQueryJdbcProxyUtility.createSslConfig(any(), any(), any(), any(), any()),
          never());
    }
  }

  @Test
  public void
      testGetHttpTransportOptions_withSslTrustStore_disabledBySystemProperty_passesNullSslProvider()
          throws Exception {
    System.setProperty(DISABLE_CONSCRYPT_PROPERTY, "true");
    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");

    try (MockedStatic<BigQueryJdbcProxyUtility> mocked =
        mockStatic(BigQueryJdbcProxyUtility.class, CALLS_REAL_METHODS)) {
      BigQueryJdbcProxyUtility.getHttpTransportOptions(
          Collections.<String, String>emptyMap(),
          trustStorePath,
          "changeit",
          "JKS",
          null,
          null,
          null,
          "TestClass");

      // With a custom truststore and Conscrypt disabled, BigQueryJdbcProxyUtility still loads the
      // truststore via createSslConfig(...) but passes null for sslProvider so
      // SSLContext.getInstance("TLS") uses the JVM's default TLS provider instead of Conscrypt.
      mocked.verify(
          () ->
              BigQueryJdbcProxyUtility.createSslConfig(
                  trustStorePath,
                  "changeit",
                  "JKS",
                  /* sslTrustStoreProvider= */ null,
                  /* sslProvider= */ null));
    }
  }

  @Test
  public void testGetHttpTransportOptions_withSslTrustStore_worksWithoutConscrypt()
      throws Exception {
    SSLContext serverSslContext = TestUtilities.createLocalhostServerSslContext();

    HttpsServer server = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
    server.setHttpsConfigurator(new HttpsConfigurator(serverSslContext));
    server.createContext(
        "/",
        exchange -> {
          exchange.sendResponseHeaders(200, -1);
          exchange.close();
        });
    server.start();
    try {
      // Load the driver and HttpJsonConscryptUtils as when conscrypt-openjdk-uber is excluded.
      ClassLoader loader = new ConscryptHidingClassLoader(getClass().getClassLoader());
      Class<?> conscryptUtilsClass =
          Class.forName(HttpJsonConscryptUtils.class.getName(), true, loader);
      Method getConscryptProvider = conscryptUtilsClass.getMethod("getConscryptProvider");
      assertNull(getConscryptProvider.invoke(null));

      Class<?> utilityClass = Class.forName(BigQueryJdbcProxyUtility.class.getName(), true, loader);
      Method getHttpTransportOptions =
          utilityClass.getDeclaredMethod(
              "getHttpTransportOptions",
              Map.class,
              String.class,
              String.class,
              String.class,
              String.class,
              Integer.class,
              Integer.class,
              String.class);
      getHttpTransportOptions.setAccessible(true);
      HttpTransportOptions options =
          (HttpTransportOptions)
              getHttpTransportOptions.invoke(
                  null,
                  Collections.<String, String>emptyMap(),
                  TestUtilities.getTestResourcePath("localhost-truststore.jks"),
                  "changeit",
                  "JKS",
                  null,
                  null,
                  null,
                  "TestClass");
      HttpTransport transport = options.getHttpTransportFactory().create();

      HttpResponse response =
          transport
              .createRequestFactory()
              .buildGetRequest(
                  new GenericUrl("https://localhost:" + server.getAddress().getPort() + "/"))
              .setConnectTimeout(10_000)
              .setReadTimeout(10_000)
              .execute();
      try {
        assertThat(response.getStatusCode()).isEqualTo(200);
      } finally {
        response.disconnect();
      }
    } finally {
      server.stop(0);
    }
  }

  /**
   * Defines the driver's classes and {@link HttpJsonConscryptUtils} itself and reports Conscrypt as
   * missing, as on a classpath without conscrypt-openjdk-uber. All other classes come from the
   * parent class loader.
   */
  private static final class ConscryptHidingClassLoader extends ClassLoader {
    private static final String CONSCRYPT_UTILS_PREFIX = HttpJsonConscryptUtils.class.getName();

    ConscryptHidingClassLoader(ClassLoader parent) {
      super(parent);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
      if (name.startsWith("org.conscrypt.")) {
        throw new ClassNotFoundException(name);
      }
      if (!name.startsWith("com.google.cloud.bigquery.jdbc.")
          && !name.equals(CONSCRYPT_UTILS_PREFIX)
          && !name.startsWith(CONSCRYPT_UTILS_PREFIX + "$")) {
        return super.loadClass(name, resolve);
      }
      synchronized (getClassLoadingLock(name)) {
        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass == null) {
          try (InputStream classStream =
              getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (classStream == null) {
              throw new ClassNotFoundException(name);
            }
            byte[] classBytes = ByteStreams.toByteArray(classStream);
            loadedClass = defineClass(name, classBytes, 0, classBytes.length);
          } catch (IOException e) {
            throw new ClassNotFoundException(name, e);
          }
        }
        if (resolve) {
          resolveClass(loadedClass);
        }
        return loadedClass;
      }
    }
  }
}

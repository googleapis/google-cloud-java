/*
 * Copyright 2026 Google LLC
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
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.apache.v5.Apache5HttpTransport;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryTestUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.logging.Level;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class BigQueryJdbcDiagnosticTelemetryTest extends BigQueryJdbcLoggingBaseTest {

  private static final String DEFAULT_UNIVERSE = "googleapis.com";
  private static final String RAW_URI_PREFIX =
      "bigquery://https://www.googleapis.com/bigquery/v2:443";

  @BeforeEach
  @AfterEach
  public void resetTelemetry() {
    TelemetryTestUtils.reset();
  }

  @Test
  public void testIsSuppressed_nonDefaultUniverseAndOverridesAndPsc() {
    DataSource defaultDs = new DataSource();
    defaultDs.setUniverseDomain(DEFAULT_UNIVERSE);
    assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(defaultDs, null)).isFalse();

    DataSource customUniverseDs = new DataSource();
    customUniverseDs.setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(customUniverseDs, null)).isTrue();

    DataSource endpointOverrideDs = new DataSource();
    endpointOverrideDs.setEndpointOverrides("BIGQUERY=https://override.example.com");
    assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(endpointOverrideDs, null)).isTrue();

    DataSource pscDs = new DataSource();
    pscDs.setPrivateServiceConnect("BIGQUERY=https://psc.example.com");
    assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(pscDs, null)).isTrue();

    DataSource blankOverridesDs = new DataSource();
    blankOverridesDs.setUniverseDomain("  GOOGLEAPIS.COM  ");
    blankOverridesDs.setEndpointOverrides("   ");
    blankOverridesDs.setPrivateServiceConnect("");
    assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(blankOverridesDs, null)).isFalse();
  }

  @Test
  public void testIsSuppressed_envUniverseDomainPrecedence() {
    try (MockedStatic<BigQueryJdbcUrlUtility> urlUtil =
        mockStatic(BigQueryJdbcUrlUtility.class, CALLS_REAL_METHODS)) {
      urlUtil.when(BigQueryJdbcUrlUtility::getEnvUniverseDomain).thenReturn(CUSTOM_UNIVERSE_DOMAIN);

      // Omitted explicit universe inherits non-default env universe -> suppressed
      assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(new DataSource(), null)).isTrue();

      // Explicit googleapis.com overrides non-default env universe -> not suppressed
      DataSource explicitDefault = new DataSource();
      explicitDefault.setUniverseDomain(DEFAULT_UNIVERSE);
      assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(explicitDefault, null)).isFalse();

      // Blank/null env universe behaves as default -> not suppressed
      urlUtil.when(BigQueryJdbcUrlUtility::getEnvUniverseDomain).thenReturn(null);
      assertThat(BigQueryJdbcDiagnosticTelemetry.isSuppressed(new DataSource(), null)).isFalse();
    }
  }

  @Test
  public void testIsNonDefaultCredentialUniverse_allCredentialTypes() throws Exception {
    assertThat(BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(null)).isFalse();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(
                GoogleCredentials.create(new AccessToken("token", null))))
        .isFalse();

    ServiceAccountCredentials defaultSa = buildServiceAccountCredentials(DEFAULT_UNIVERSE);
    assertThat(BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(defaultSa)).isFalse();

    ServiceAccountCredentials customSa = buildServiceAccountCredentials(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(customSa)).isTrue();

    ComputeEngineCredentials computeCreds = ComputeEngineCredentials.create();
    assertThat(BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(computeCreds))
        .isFalse();

    ImpersonatedCredentials impersonatedFromCompute =
        ImpersonatedCredentials.newBuilder()
            .setSourceCredentials(computeCreds)
            .setTargetPrincipal("target@test-project.iam.gserviceaccount.com")
            .setScopes(Collections.singletonList("https://www.googleapis.com/auth/bigquery"))
            .build();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(impersonatedFromCompute))
        .isFalse();

    ImpersonatedCredentials impersonatedFromCustomSa =
        ImpersonatedCredentials.newBuilder()
            .setSourceCredentials(customSa)
            .setTargetPrincipal("target@test-project.iam.gserviceaccount.com")
            .setScopes(Collections.singletonList("https://www.googleapis.com/auth/bigquery"))
            .build();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(
                impersonatedFromCustomSa))
        .isTrue();

    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(
                stubCredentials(() -> null)))
        .isFalse();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(
                stubCredentials(() -> "   ")))
        .isFalse();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.isNonDefaultCredentialUniverse(
                stubCredentials(
                    () -> {
                      throw new IOException("simulated lookup error");
                    })))
        .isTrue();
  }

  @Test
  public void testComputeTransportProfileKey_differentiatesAllActiveFields() {
    Map<String, String> empty = Collections.emptyMap();

    // No proxy and no SSLTrustStore -> direct (null), even if unused SSLTrustStore* fields are set
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                empty, null, "unused-pwd", "PKCS12", "SUN"))
        .isNull();

    Map<String, String> proxyA = proxyMap("127.0.0.1", "8080", "user1", "pass1");
    Map<String, String> proxyDiffHost = proxyMap("127.0.0.2", "8080", "user1", "pass1");
    Map<String, String> proxyDiffPort = proxyMap("127.0.0.1", "8081", "user1", "pass1");
    Map<String, String> proxyDiffUid = proxyMap("127.0.0.1", "8080", "user2", "pass1");
    Map<String, String> proxyDiffPwd = proxyMap("127.0.0.1", "8080", "user1", "pass2");

    String keyA =
        BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
            proxyA, "/ts.jks", "pwd1", "JKS", "SUN");
    assertThat(keyA).isNotNull();
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyA, "/ts.jks", "pwd1", "JKS", "SUN"))
        .isEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyDiffHost, "/ts.jks", "pwd1", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyDiffPort, "/ts.jks", "pwd1", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyDiffUid, "/ts.jks", "pwd1", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyDiffPwd, "/ts.jks", "pwd1", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyA, "/other.jks", "pwd1", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyA, "/ts.jks", "pwd2", "JKS", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyA, "/ts.jks", "pwd1", "PKCS12", "SUN"))
        .isNotEqualTo(keyA);
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
                proxyA, "/ts.jks", "pwd1", "JKS", "BC"))
        .isNotEqualTo(keyA);

    // Unused SSLTrustStore* fields with proxy-only config produce the same key
    String proxyOnlyA =
        BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(
            proxyA, null, "ignored", "PKCS12", "SUN");
    String proxyOnlyB =
        BigQueryJdbcDiagnosticTelemetry.computeTransportProfileKey(proxyA, null, null, null, null);
    assertThat(proxyOnlyA).isEqualTo(proxyOnlyB);
  }

  @Test
  public void testTryParseProxyPropertiesSilently_validAndMalformedWithoutSevereLogs() {
    capturedLogs.clear();

    // No proxy configured -> empty map
    assertThat(BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(new DataSource()))
        .isEqualTo(Optional.of(Collections.emptyMap()));

    // Valid authenticated proxy
    DataSource validDs = new DataSource();
    validDs.setProxyHost("127.0.0.1");
    validDs.setProxyPort("8080");
    validDs.setProxyUid("user");
    validDs.setProxyPwd("pass");
    Optional<Map<String, String>> valid =
        BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(validDs);
    assertThat(valid.isPresent()).isTrue();
    assertThat(valid.get()).containsEntry("ProxyHost", "127.0.0.1");
    assertThat(valid.get()).containsEntry("ProxyPort", "8080");
    assertThat(valid.get()).containsEntry("ProxyUid", "user");
    assertThat(valid.get()).containsEntry("ProxyPwd", "pass");

    // Blank ProxyHost -> Optional.empty()
    DataSource blankHost = new DataSource();
    blankHost.setProxyHost("   ");
    blankHost.setProxyPort("8080");
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(blankHost).isPresent())
        .isFalse();

    // Missing ProxyPort -> Optional.empty()
    DataSource missingPort = new DataSource();
    missingPort.setProxyHost("127.0.0.1");
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(missingPort)
                .isPresent())
        .isFalse();

    // Invalid port -> Optional.empty()
    DataSource badPort = new DataSource();
    badPort.setProxyHost("127.0.0.1");
    badPort.setProxyPort("99999");
    assertThat(BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(badPort).isPresent())
        .isFalse();

    // Auth without password -> Optional.empty()
    DataSource missingPwd = new DataSource();
    missingPwd.setProxyHost("127.0.0.1");
    missingPwd.setProxyPort("8080");
    missingPwd.setProxyUid("user");
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(missingPwd).isPresent())
        .isFalse();

    // Auth without host -> Optional.empty()
    DataSource authOnly = new DataSource();
    authOnly.setProxyUid("user");
    authOnly.setProxyPwd("pass");
    assertThat(
            BigQueryJdbcDiagnosticTelemetry.tryParseProxyPropertiesSilently(authOnly).isPresent())
        .isFalse();

    boolean anySevere = capturedLogs.stream().anyMatch(r -> r.getLevel() == Level.SEVERE);
    assertThat(anySevere).isFalse();
  }

  @Test
  public void testRecordFailedConnection_rawUriWithValidProxyAndTrustStoreInitializesApache5()
      throws Exception {
    String trustStorePath = getTestResourcePath("localhost-truststore.jks");
    String rawUri =
        RAW_URI_PREFIX
            + ";OAuthType=invalid;ProxyHost=127.0.0.1;ProxyPort=8080;"
            + "SSLTrustStore="
            + trustStorePath
            + ";SSLTrustStorePwd=changeit;";

    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        rawUri, null, AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED, new RuntimeException());

    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryTestUtils.getActiveHttpTransport())
        .isInstanceOf(Apache5HttpTransport.class);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "EnableDiagnosticTelemetry=0;SSLTrustStorePwd=my%pass;",
        "universeDomain=apis-tpczero.goog;SSLTrustStorePwd=my%pass;",
        "EndpointOverrides=https://bad%escape.example.com;",
        "PrivateServiceConnectUris=https://bad%escape.example.com;",
        "universeDomain=bad%escape;",
        "EnableDiagnosticTelemetry=bad%escape;"
      })
  public void testRecordFailedConnection_rawUriMalformedPercentStillDisablesActiveManager(
      String rawSuffix) {
    assertThat(TelemetryManager.getInstance()).isNotNull();
    assertThat(TelemetryManager.isInitialized()).isTrue();

    String rawUri = RAW_URI_PREFIX + ";" + rawSuffix;
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        rawUri, null, AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED, new RuntimeException());

    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "ProxyHost=127.0.0.1;",
        "ProxyHost=   ;ProxyPort=8080;",
        "ProxyHost=127.0.0.1;ProxyPort=8080;ProxyPwd=bad%pass;",
        "SSLTrustStorePwd=bad%pass;"
      })
  public void testRecordFailedConnection_rawUriMalformedTransportSkipsInitWithoutKillingActive(
      String rawTransportSuffix) {
    // Fresh JVM: malformed raw transport never initializes a direct fallback manager
    String rawUri = RAW_URI_PREFIX + ";" + rawTransportSuffix;
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        rawUri, null, AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED, new RuntimeException());
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    // Active proxied manager: malformed raw transport leaves it intact without disabling
    HttpTransport activeProxyTransport = initActiveProxiedManager();
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        rawUri, null, AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED, new RuntimeException());
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();
    assertThat(TelemetryTestUtils.getActiveHttpTransport()).isSameInstanceAs(activeProxyTransport);
  }

  @Test
  public void testRecordFailedConnection_parsedDataSourceOptOutDisablesActiveManager() {
    initActiveProxiedManager();

    DataSource optOutMalformedProxyDs = new DataSource();
    optOutMalformedProxyDs.setEnableDiagnosticTelemetry(false);
    optOutMalformedProxyDs.setProxyHost("127.0.0.1");

    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        RAW_URI_PREFIX,
        optOutMalformedProxyDs,
        AuthenticationType.AUTHENTICATION_TYPE_TOKEN,
        new IllegalArgumentException("missing ProxyPort"));

    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  private static HttpTransport initActiveProxiedManager() {
    HttpTransport activeTransport = mock(HttpTransport.class);
    assertThat(
            TelemetryManager.getInstance(
                new Properties(), "proxy-profile", () -> activeTransport, false))
        .isNotNull();
    return activeTransport;
  }

  private static Map<String, String> proxyMap(String host, String port, String uid, String pwd) {
    Map<String, String> map = new HashMap<>();
    map.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, host);
    map.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, port);
    map.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, uid);
    map.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, pwd);
    return map;
  }

  private static ServiceAccountCredentials buildServiceAccountCredentials(String universeDomain)
      throws IOException {
    return ServiceAccountCredentials.fromStream(
        new ByteArrayInputStream(
            serviceAccountJson(universeDomain).toString().getBytes(StandardCharsets.UTF_8)));
  }

  @FunctionalInterface
  private interface UniverseSupplier {
    String get() throws IOException;
  }

  private static Credentials stubCredentials(UniverseSupplier universeSupplier) {
    return new Credentials() {
      @Override
      public String getAuthenticationType() {
        return "test";
      }

      @Override
      public Map<String, List<String>> getRequestMetadata(URI uri) {
        return Collections.emptyMap();
      }

      @Override
      public boolean hasRequestMetadata() {
        return false;
      }

      @Override
      public boolean hasRequestMetadataOnly() {
        return false;
      }

      @Override
      public void refresh() {}

      @Override
      public String getUniverseDomain() throws IOException {
        return universeSupplier.get();
      }
    };
  }
}

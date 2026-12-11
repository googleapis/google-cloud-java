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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryPayload;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryTestUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class BigQueryJdbcDiagnosticTelemetryTest extends BigQueryJdbcBaseTest {

  private static final String DEFAULT_UNIVERSE = "googleapis.com";
  private static final String RAW_URI_PREFIX =
      "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443";

  @BeforeEach
  public void resetBeforeTest() {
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

  @ParameterizedTest
  @ValueSource(
      strings = {
        "EnableDiagnosticTelemetry=0;",
        "EnableDiagnosticTelemetry=no;",
        "EnableDiagnosticTelemetry=bad%escape;",
        "universeDomain=" + CUSTOM_UNIVERSE_DOMAIN + ";",
        "universeDomain=bad%escape;",
        "EndpointOverrides=https://bad%escape.example.com;",
        "PrivateServiceConnectUris=https://bad%escape.example.com;"
      })
  public void testRecordFailedConnection_preConnectSuppressionAndInvalidOptOutDisablesActiveManager(
      String rawSuffix) {
    assertThat(TelemetryManager.getInstance()).isNotNull();
    assertThat(TelemetryManager.isInitialized()).isTrue();

    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(RAW_URI_PREFIX + ";" + rawSuffix);
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        parsedUrl,
        null,
        null,
        null,
        AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
        new RuntimeException());

    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testRecordFailedConnection_preConnectOverridesSuppressAndHonorOptOut() {
    // Properties universeDomain override suppresses before DataSource construction
    assertThat(TelemetryManager.getInstance()).isNotNull();
    BigQueryJdbcUrlUtility.ParsedConnectionUrl baseUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(RAW_URI_PREFIX + ";EnableDiagnosticTelemetry=1;");
    Properties props = new Properties();
    props.setProperty("universeDomain", CUSTOM_UNIVERSE_DOMAIN);
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        baseUrl,
        BigQueryDriver.validateAndCanonicalizeProperties(props),
        null,
        null,
        AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
        new RuntimeException());
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();

    // URL opt-out wins over Properties opt-in on pre-connect failure
    TelemetryTestUtils.reset();
    assertThat(TelemetryManager.getInstance()).isNotNull();
    BigQueryJdbcUrlUtility.ParsedConnectionUrl optOutUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(RAW_URI_PREFIX + ";EnableDiagnosticTelemetry=0;");
    Properties optInProps = new Properties();
    optInProps.setProperty("EnableDiagnosticTelemetry", "1");
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        optOutUrl,
        BigQueryDriver.validateAndCanonicalizeProperties(optInProps),
        null,
        null,
        AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
        new RuntimeException());
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();

    // DataSource override suppresses before DataSource resolution
    TelemetryTestUtils.reset();
    assertThat(TelemetryManager.getInstance()).isNotNull();
    DataSource dsOverride = new DataSource();
    dsOverride.setPrivateServiceConnect("BIGQUERY=https://psc.example.com");
    BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
        baseUrl,
        null,
        dsOverride,
        null,
        AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
        new RuntimeException());
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
  }

  @Test
  public void testRecordFailedConnection_preConnectHonorsSystemPropertyOverridePrecedence() {
    String key = "BIGQUERY_JDBC_TELEMETRY_ENABLED";
    String previous = System.getProperty(key);
    try {
      // System property true overrides connection-level opt-out on pre-connect failure,
      // matching established connections (system property > env var > connection property).
      System.setProperty(key, "true");
      BigQueryJdbcUrlUtility.ParsedConnectionUrl optOutUrl =
          BigQueryJdbcUrlUtility.parseConnectionUrl(
              RAW_URI_PREFIX + ";EnableDiagnosticTelemetry=0;");
      BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
          optOutUrl,
          null,
          null,
          null,
          AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
          new RuntimeException());
      assertThat(TelemetryManager.isInitialized()).isTrue();
      assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

      // System property false disables globally even when connection explicitly opts in.
      TelemetryTestUtils.reset();
      assertThat(TelemetryManager.getInstance()).isNotNull();
      System.setProperty(key, "false");
      BigQueryJdbcUrlUtility.ParsedConnectionUrl optInUrl =
          BigQueryJdbcUrlUtility.parseConnectionUrl(
              RAW_URI_PREFIX + ";EnableDiagnosticTelemetry=1;");
      BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
          optInUrl,
          null,
          null,
          null,
          AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
          new RuntimeException());
      assertThat(TelemetryManager.isInitialized()).isFalse();
      assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
    } finally {
      if (previous == null) {
        System.clearProperty(key);
      } else {
        System.setProperty(key, previous);
      }
    }
  }

  @Test
  public void testComputeEngineCredentials_defersUniverseCheckBlocksMismatchAndRecoversFromIo()
      throws Exception {
    // 1) Non-default GCE universe: no metadata probe on connect, zero Clearcut sends including
    // shutdown flush, and permanent global disable.
    List<TelemetryPayload> captured = Collections.synchronizedList(new ArrayList<>());
    TelemetryTestUtils.initCapturingPayloads(captured);

    ComputeEngineCredentials customUniverseGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(customUniverseGce.getUniverseDomain()).thenReturn(CUSTOM_UNIVERSE_DOMAIN);

    DataSource ds = new DataSource();
    ds.setEnableDiagnosticTelemetry(true);
    BigQueryJdbcDiagnosticTelemetry.initializeOrDisable(ds, customUniverseGce);
    verify(customUniverseGce, never()).getUniverseDomain();

    TelemetryManager.recordConnectionAttempt(
        Status.STATUS_SUCCESS,
        0,
        AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS);
    TelemetryTestUtils.flush();
    assertThat(captured).isEmpty();
    assertThat(TelemetryManager.isInitialized()).isFalse();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
    verify(customUniverseGce, times(1)).getUniverseDomain();

    // 2) Impersonated ComputeEngineCredentials with non-default universe also defers and blocks.
    TelemetryTestUtils.reset();
    captured.clear();
    TelemetryTestUtils.initCapturingPayloads(captured);
    ComputeEngineCredentials sourceGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    ImpersonatedCredentials impersonatedGce =
        mock(ImpersonatedCredentials.class, withSettings().withoutAnnotations());
    when(impersonatedGce.getSourceCredentials()).thenReturn(sourceGce);
    when(impersonatedGce.getUniverseDomain()).thenReturn(CUSTOM_UNIVERSE_DOMAIN);

    BigQueryJdbcDiagnosticTelemetry.initializeOrDisable(ds, impersonatedGce);
    verify(impersonatedGce, never()).getUniverseDomain();
    TelemetryManager.recordConnectionAttempt(
        Status.STATUS_SUCCESS,
        0,
        AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS);
    TelemetryTestUtils.flush();
    assertThat(captured).isEmpty();
    assertThat(TelemetryManager.isGloballyDisabled()).isTrue();
    verify(impersonatedGce, times(1)).getUniverseDomain();

    // 3) Transient IOException skips upload without latching or dropping buffered metrics, then
    // confirms once and flushes on recovery.
    TelemetryTestUtils.reset();
    captured.clear();
    TelemetryTestUtils.initCapturingPayloads(captured);
    ComputeEngineCredentials flakyGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(flakyGce.getUniverseDomain())
        .thenThrow(new IOException("metadata unreachable"))
        .thenReturn(DEFAULT_UNIVERSE);

    BigQueryJdbcDiagnosticTelemetry.initializeOrDisable(ds, flakyGce);
    verify(flakyGce, never()).getUniverseDomain();
    TelemetryManager.recordConnectionAttempt(
        Status.STATUS_SUCCESS,
        0,
        AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS);

    TelemetryTestUtils.flushWithoutClosing();
    assertThat(captured).isEmpty();
    assertThat(TelemetryManager.isInitialized()).isTrue();
    assertThat(TelemetryManager.isGloballyDisabled()).isFalse();

    // Metadata recovers: buffered metric is uploaded and subsequent flushes do not re-probe.
    TelemetryTestUtils.flushWithoutClosing();
    assertThat(captured).hasSize(1);
    TelemetryManager.recordConnectionAttempt(
        Status.STATUS_SUCCESS,
        0,
        AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS);
    TelemetryTestUtils.flush();
    assertThat(captured).hasSize(2);
    verify(flakyGce, times(2)).getUniverseDomain();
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

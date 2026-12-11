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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryTestUtils;
import com.google.common.collect.ImmutableMap;
import io.opentelemetry.api.OpenTelemetry;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class DataSourceTest {

  @BeforeEach
  @AfterEach
  public void resetTelemetry() {
    TelemetryTestUtils.reset();
  }

  @Test
  public void testWrapperMethods() throws SQLException {
    DataSource dataSource = new DataSource();
    assertTrue(dataSource.isWrapperFor(javax.sql.DataSource.class));
    assertTrue(dataSource.isWrapperFor(DataSource.class));
    assertFalse(dataSource.isWrapperFor(java.sql.Connection.class));
    assertFalse(dataSource.isWrapperFor(null));

    Object unwrappedDs = dataSource.unwrap(javax.sql.DataSource.class);
    assertSame(unwrappedDs, dataSource);

    Object unwrappedImpl = dataSource.unwrap(DataSource.class);
    assertSame(unwrappedImpl, dataSource);

    BigQueryJdbcException e =
        assertThrows(
            BigQueryJdbcException.class, () -> dataSource.unwrap(java.sql.Connection.class));
    assertTrue(e.getMessage().contains("Cannot unwrap to java.sql.Connection"));
  }

  @Test
  public void testMetadataFetchThreadCountValidation() {
    DataSource dataSource = new DataSource();

    // Setting positive values should succeed
    dataSource.setMetadataFetchThreadCount(1);
    assertEquals(1, dataSource.getMetadataFetchThreadCount());

    dataSource.setMetadataFetchThreadCount(5);
    assertEquals(5, dataSource.getMetadataFetchThreadCount());

    dataSource.setMetadataFetchThreadCount(null); // Should fallback to default
    assertEquals(
        BigQueryJdbcUrlUtility.DEFAULT_METADATA_FETCH_THREAD_COUNT_VALUE,
        dataSource.getMetadataFetchThreadCount());

    // Setting 0 or negative should throw BigQueryJdbcRuntimeException
    BigQueryJdbcRuntimeException ex0 =
        assertThrows(
            BigQueryJdbcRuntimeException.class, () -> dataSource.setMetadataFetchThreadCount(0));
    assertTrue(
        ex0.getMessage()
            .contains(
                "Invalid value for MetaDataFetchThreadCount. It must be greater than or equal to"
                    + " 1"));

    BigQueryJdbcRuntimeException exNeg =
        assertThrows(
            BigQueryJdbcRuntimeException.class, () -> dataSource.setMetadataFetchThreadCount(-5));
    assertTrue(
        exNeg
            .getMessage()
            .contains(
                "Invalid value for MetaDataFetchThreadCount. It must be greater than or equal to"
                    + " 1"));
  }

  @Test
  public void testUniverseDomainAndByoidTokenUriResolution() {
    try (MockedStatic<BigQueryJdbcUrlUtility> urlUtil =
        mockStatic(BigQueryJdbcUrlUtility.class, CALLS_REAL_METHODS)) {
      // 1. Neither URL/setter nor GOOGLE_CLOUD_UNIVERSE_DOMAIN is set -> null universeDomain
      urlUtil.when(BigQueryJdbcUrlUtility::getEnvUniverseDomain).thenReturn(null);
      DataSource ds = new DataSource();
      assertNull(ds.getUniverseDomain());
      assertNull(ds.resolveUniverseDomain());
      assertEquals("https://sts.googleapis.com/v1/token", ds.getByoidTokenUri());

      // 2. GOOGLE_CLOUD_UNIVERSE_DOMAIN is set, explicit universeDomain is omitted:
      // getUniverseDomain() stays null (preserving setter symmetry), resolveUniverseDomain() uses
      // env
      urlUtil
          .when(BigQueryJdbcUrlUtility::getEnvUniverseDomain)
          .thenReturn("custom-universe.example.com");
      assertNull(ds.getUniverseDomain());
      assertEquals("custom-universe.example.com", ds.resolveUniverseDomain());
      assertEquals("https://sts.googleapis.com/v1/token", ds.getByoidTokenUri());

      // 3. Explicit universeDomain takes precedence over GOOGLE_CLOUD_UNIVERSE_DOMAIN
      ds.setUniverseDomain("explicit-universe.example.com");
      assertEquals("explicit-universe.example.com", ds.getUniverseDomain());
      assertEquals("explicit-universe.example.com", ds.resolveUniverseDomain());
      assertEquals("https://sts.explicit-universe.example.com/v1/token", ds.getByoidTokenUri());

      // 4. Explicit BYOID_TokenUri takes precedence over universeDomain derivation
      ds.setByoidTokenUri("https://custom-sts.internal/v1/token");
      assertEquals("https://custom-sts.internal/v1/token", ds.getByoidTokenUri());
    }
  }

  @Test
  public void testNormalizeUniverseDomain() {
    assertNull(BigQueryJdbcUrlUtility.normalizeUniverseDomain(null));
    assertNull(BigQueryJdbcUrlUtility.normalizeUniverseDomain(""));
    assertNull(BigQueryJdbcUrlUtility.normalizeUniverseDomain("   "));
    assertEquals(
        "custom-universe.example.com",
        BigQueryJdbcUrlUtility.normalizeUniverseDomain(" custom-universe.example.com "));
    assertNull(BigQueryJdbcUrlUtility.resolveEnvUniverseDomain(null));
    assertEquals("googleapis.com", BigQueryJdbcUrlUtility.resolveEnvUniverseDomain(""));
    assertEquals("googleapis.com", BigQueryJdbcUrlUtility.resolveEnvUniverseDomain("   "));
    assertEquals(
        "custom-universe.example.com",
        BigQueryJdbcUrlUtility.resolveEnvUniverseDomain(" custom-universe.example.com "));
  }

  @Test
  public void testGetConnection_preservesSecurityBeanPropertiesAndExplicitFalseFlags()
      throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "tenant-project")
            .append("enableGcpTraceExporter", 1)
            .append("enableGcpLogExporter", 1)
            .append("useGlobalOpenTelemetry", 1)
            .append("EnableDiagnosticTelemetry", 0)
            .toString());
    dataSource.setOAuthSAImpersonationEmail("restricted@tenant-project.iam.gserviceaccount.com");
    dataSource.setOAuthSAImpersonationChain("hop1@tenant-project.iam.gserviceaccount.com");
    dataSource.setOAuthSAImpersonationScopes("https://www.googleapis.com/auth/bigquery.readonly");
    dataSource.setOAuthSAImpersonationTokenLifetime("1800");
    dataSource.setPrivateServiceConnect(
        "BIGQUERY=https://bigquery-psc.p.googleapis.com,READ_API=bigqueryread-psc.p.googleapis.com:443");
    dataSource.setGcpTelemetryProjectId("isolated-telemetry-project");
    dataSource.setGcpTelemetryCredentials("/path/to/telemetry-creds.json");
    dataSource.setEnableGcpTraceExporter(false);
    dataSource.setEnableGcpLogExporter(false);
    dataSource.setUseGlobalOpenTelemetry(false);
    dataSource.setPartnerToken("(GPN:partner_co; prod)");

    try (Connection connection = dataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertTrue(bigQueryConnection.credentials instanceof ImpersonatedCredentials);
      assertEquals(
          "restricted@tenant-project.iam.gserviceaccount.com",
          bigQueryConnection
              .getAuthProperties()
              .get(BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_EMAIL_PROPERTY_NAME));
      assertEquals(
          "hop1@tenant-project.iam.gserviceaccount.com",
          bigQueryConnection
              .getAuthProperties()
              .get(BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_CHAIN_PROPERTY_NAME));
      assertEquals(
          "https://www.googleapis.com/auth/bigquery.readonly",
          bigQueryConnection
              .getAuthProperties()
              .get(BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_SCOPES_PROPERTY_NAME));
      assertEquals(
          "1800",
          bigQueryConnection
              .getAuthProperties()
              .get(BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_TOKEN_LIFETIME_PROPERTY_NAME));
      assertEquals(
          "https://bigquery-psc.p.googleapis.com",
          bigQueryConnection.overrideProperties.get(
              BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME));
      assertEquals(
          "bigqueryread-psc.p.googleapis.com:443",
          bigQueryConnection.overrideProperties.get(
              BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME));
      assertEquals("isolated-telemetry-project", bigQueryConnection.gcpTelemetryProjectId);
      assertEquals("/path/to/telemetry-creds.json", bigQueryConnection.gcpTelemetryCredentials);
      assertFalse(bigQueryConnection.enableGcpTraceExporter);
      assertFalse(bigQueryConnection.enableGcpLogExporter);
      assertFalse(bigQueryConnection.useGlobalOpenTelemetry);
      assertEquals(" (GPN:partner_co; prod)", bigQueryConnection.getPartnerToken());
      // Unset enableDiagnosticTelemetry on DataSource must not override URL opt-out (=0).
      assertFalse(TelemetryManager.isInitialized());
    }
  }

  @Test
  public void testGetConnection_typedMapsWithDelimitersDoNotInjectSiblingKeys()
      throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken().append("ProjectId", "gateway-proj").toString());
    dataSource.setEnableSession(true);
    dataSource.setQueryProperties(
        ImmutableMap.of(
            "dataset_project_id",
            "tenant_a_proj",
            "time_zone",
            "UTC,dataset_project_id=tenant_b_proj,session_id=VICTIM_SESSION_ID"));
    dataSource.setLabels(
        ImmutableMap.of("tenant", "tenant_a", "user_note", "report,tenant=tenant_b"));

    try (Connection connection = dataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      List<ConnectionProperty> queryProperties = bigQueryConnection.getQueryProperties();
      assertEquals(2, queryProperties.size());
      assertEquals("dataset_project_id", queryProperties.get(0).getKey());
      assertEquals("tenant_a_proj", queryProperties.get(0).getValue());
      assertEquals("time_zone", queryProperties.get(1).getKey());
      assertEquals(
          "UTC,dataset_project_id=tenant_b_proj,session_id=VICTIM_SESSION_ID",
          queryProperties.get(1).getValue());
      assertNull(bigQueryConnection.getSessionInfoConnectionProperty());

      Map<String, String> labels = bigQueryConnection.getLabels();
      assertEquals(2, labels.size());
      assertEquals("tenant_a", labels.get("tenant"));
      assertEquals("report,tenant=tenant_b", labels.get("user_note"));
    }
  }

  @Test
  public void testGetConnection_privateServiceConnectSetterReplacesUrlEndpointOverridesAlias()
      throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "alias-proj")
            .append("EndpointOverrides", "BIGQUERY=https://bigquery-url.p.googleapis.com")
            .toString());
    dataSource.setPrivateServiceConnect("BIGQUERY=https://bigquery-psc.p.googleapis.com");

    try (Connection connection = dataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertEquals(
          "https://bigquery-psc.p.googleapis.com",
          bigQueryConnection.overrideProperties.get(
              BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME));
    }
  }

  @Test
  public void testApplyConfiguredFieldsTo_emptyAliasIsCopiedAsUnset() {
    DataSource dataSource = new DataSource();
    dataSource.setEndpointOverrides("");
    dataSource.setPrivateServiceConnect("BIGQUERY=https://bigquery-psc.p.googleapis.com");
    DataSource targetDataSource = new DataSource();
    targetDataSource.setEndpointOverrides("BIGQUERY=https://bigquery-url.p.googleapis.com");

    dataSource.applyConfiguredFieldsTo(targetDataSource);

    assertNull(targetDataSource.getEndpointOverrides());
    assertEquals(
        "BIGQUERY=https://bigquery-psc.p.googleapis.com",
        targetDataSource.getPrivateServiceConnect());
  }

  @Test
  public void testGetConnection_emptyStringSettersAreTreatedAsUnset() throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "empty-proj")
            .append("Location", "US")
            .toString());
    dataSource.setLogLevel("");
    dataSource.setLocation("");

    try (Connection connection = dataSource.getConnection()) {
      assertEquals("US", connection.unwrap(BigQueryConnection.class).getLocation());
    }
  }

  @Test
  public void testGetConnection_invalidUrlExceptionRedactsSecrets() {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        "bigquery://https://localhost:443;ProjectId=p;OAuthType=2;"
            + "OAuthAccessToken=SUPER_SECRET_INVALID_URL_TOKEN");

    BigQueryJdbcException invalidUrlException =
        assertThrows(BigQueryJdbcException.class, dataSource::getConnection);
    assertFalse(invalidUrlException.getMessage().contains("SUPER_SECRET_INVALID_URL_TOKEN"));
  }

  @Test
  public void testSnapshotConfiguredFields_coversEveryNonUrlDataSourceField() throws Exception {
    DataSource populatedDataSource = new DataSource();
    int populatedFieldCount = 0;
    for (Field field : DataSource.class.getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers()) || "URL".equals(field.getName())) {
        continue;
      }
      field.setAccessible(true);
      Class<?> fieldType = field.getType();
      Object sampleValue;
      if (fieldType == String.class) {
        sampleValue =
            "partnerToken".equals(field.getName())
                ? "(GPN:test_partner)"
                : "val_" + field.getName();
      } else if (fieldType == Boolean.class) {
        sampleValue = Boolean.FALSE;
      } else if (fieldType == Integer.class) {
        sampleValue = 42;
      } else if (fieldType == Long.class) {
        sampleValue = 99L;
      } else if (fieldType == Map.class) {
        sampleValue = ImmutableMap.of("k", "v");
      } else if (fieldType == OpenTelemetry.class) {
        sampleValue = OpenTelemetry.noop();
      } else {
        throw new AssertionError(
            "Unhandled DataSource field type for " + field.getName() + ": " + fieldType);
      }
      field.set(populatedDataSource, sampleValue);
      populatedFieldCount++;
    }

    DataSource copiedSnapshot = populatedDataSource.snapshotConfiguredFields();
    assertTrue(populatedFieldCount >= 80);
    for (Field field : DataSource.class.getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers()) || "URL".equals(field.getName())) {
        continue;
      }
      field.setAccessible(true);
      Object copiedFieldValue = field.get(copiedSnapshot);
      assertEquals(
          field.get(populatedDataSource),
          copiedFieldValue,
          "DataSource.applyConfiguredFieldsTo missed field: " + field.getName());
    }
    // userAgent and customOpenTelemetry have no connection-property name, so they are not logged.
    assertEquals(populatedFieldCount - 2, populatedDataSource.toMaskedLogMap().size());
  }

  @Test
  public void testGetConnection_partnerTokenOverlayParityAndNoDoubleDecode() throws SQLException {
    String urlWithPartnerToken =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "partner-proj")
            .append("PartnerToken", "(GPN:url_partner)")
            .toString();

    DataSource invalidPartnerTokenDataSource = new DataSource();
    invalidPartnerTokenDataSource.setURL(urlWithPartnerToken);
    invalidPartnerTokenDataSource.setPartnerToken("(env)");
    try (Connection connection = invalidPartnerTokenDataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertNull(bigQueryConnection.getPartnerToken());
    }

    DataSource literalPercentDataSource = new DataSource();
    literalPercentDataSource.setURL(urlWithPartnerToken);
    literalPercentDataSource.setPartnerToken("(GPN:partner%20name)");
    try (Connection connection = literalPercentDataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertEquals(" (GPN:partner%20name)", bigQueryConnection.getPartnerToken());
    }
  }

  @ParameterizedTest
  @ValueSource(longs = {-1L, -3_600_000L})
  public void testDestinationDatasetExpirationTimeRejectsNegativeValues(long invalidValue) {
    DataSource ds = new DataSource();
    BigQueryJdbcRuntimeException setterEx =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () -> ds.setDestinationDatasetExpirationTime(invalidValue));
    assertTrue(
        setterEx
            .getMessage()
            .contains(
                "Invalid value for LargeResultsDatasetExpirationTime. It must be greater than or"
                    + " equal to 0."));

    String invalidUrl =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", "project")
            .append("LargeResultsDatasetExpirationTime", invalidValue)
            .toString();
    BigQueryJdbcRuntimeException urlEx =
        assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(invalidUrl));
    assertTrue(
        urlEx
            .getMessage()
            .contains(
                "Invalid value for LargeResultsDatasetExpirationTime. It must be greater than or"
                    + " equal to 0."));

    BigQueryJdbcException driverEx =
        assertThrows(BigQueryJdbcException.class, () -> DriverManager.getConnection(invalidUrl));
    assertTrue(
        driverEx
            .getMessage()
            .contains(
                "Invalid value for LargeResultsDatasetExpirationTime. It must be greater than or"
                    + " equal to 0."));
  }

  @Test
  public void testDestinationDatasetExpirationTimeAllowsZeroForCompatibility() {
    DataSource ds = new DataSource();
    ds.setDestinationDatasetExpirationTime(0L);
    assertEquals(0L, ds.getDestinationDatasetExpirationTime());

    String zeroUrl =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", "project")
            .append("LargeResultsDatasetExpirationTime", 0L)
            .toString();
    DataSource parsed = DataSource.fromUrl(zeroUrl);
    assertEquals(0L, parsed.getDestinationDatasetExpirationTime());
  }

  @ParameterizedTest
  @ValueSource(longs = {1L, 600_000L, 3_599_999L})
  public void testDestinationDatasetExpirationTimeClampsSubHourPositiveValuesToMinimum(
      long subHourValue) {
    long expectedMin = BigQueryJdbcUrlUtility.MIN_DESTINATION_DATASET_EXPIRATION_TIME_VALUE;
    DataSource ds = new DataSource();
    ds.setDestinationDatasetExpirationTime(subHourValue);
    assertEquals(expectedMin, ds.getDestinationDatasetExpirationTime());

    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", "project")
            .append("LargeResultsDatasetExpirationTime", subHourValue)
            .toString();
    DataSource parsed = DataSource.fromUrl(url);
    assertEquals(expectedMin, parsed.getDestinationDatasetExpirationTime());
  }

  @ParameterizedTest
  @ValueSource(longs = {3_600_000L, 7_200_000L})
  public void testDestinationDatasetExpirationTimePreservesAtLeastMinimumValues(long validValue) {
    DataSource ds = new DataSource();
    ds.setDestinationDatasetExpirationTime(validValue);
    assertEquals(validValue, ds.getDestinationDatasetExpirationTime());

    String url =
        BigQueryJdbcBaseTest.getUriOAuthServiceAccount()
            .append("ProjectId", "project")
            .append("LargeResultsDatasetExpirationTime", validValue)
            .toString();
    DataSource parsed = DataSource.fromUrl(url);
    assertEquals(validValue, parsed.getDestinationDatasetExpirationTime());
  }
}

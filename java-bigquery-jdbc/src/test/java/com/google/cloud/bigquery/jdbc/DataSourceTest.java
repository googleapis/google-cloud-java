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
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class DataSourceTest {

  private static final String TIME_ZONE_KEY = "time_zone";
  private static final String NEW_YORK_TIME_ZONE = "America/New_York";
  private static final String TIME_ZONE_QUERY_PROPERTY = TIME_ZONE_KEY + "=" + NEW_YORK_TIME_ZONE;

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
  public void testGetConnection_emptyMapSettersPreserveUrlQueryPropertiesAndLabels()
      throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "empty-map-proj")
            .append("QueryProperties", TIME_ZONE_QUERY_PROPERTY)
            .append("Labels", "env=prod,team=analytics")
            .toString());
    dataSource.setQueryProperties(Collections.emptyMap());
    dataSource.setLabels(Collections.emptyMap());

    // Getter/setter symmetry on the caller's DataSource remains intact.
    assertTrue(dataSource.getQueryProperties().isEmpty());
    assertTrue(dataSource.getLabels().isEmpty());

    try (Connection connection = dataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      BigQueryJdbcBaseTest.assertSingleQueryProperty(
          bigQueryConnection, TIME_ZONE_KEY, NEW_YORK_TIME_ZONE);

      Map<String, String> labels = bigQueryConnection.getLabels();
      assertEquals(2, labels.size());
      assertEquals("prod", labels.get("env"));
      assertEquals("analytics", labels.get("team"));
    }
  }

  @Test
  public void testGetConnection_overridesEmptyPlaceholderAndInvalidTypedUrlProperties()
      throws SQLException {
    DataSource dataSource = new DataSource();
    dataSource.setURL(
        BigQueryJdbcBaseTest.getBaseUri()
            .append("ProjectId", "override-proj")
            .append("OAuthType", "")
            .append("Timeout", "")
            .append("MaxResults", -1)
            .append("JobCreationMode", 99)
            .append("EnableSession", "invalid")
            .append("enableGcpLogExporter", "invalid")
            .append("QueryProperties", "a=1,a=2")
            .append("Labels", "=bad")
            .toString());
    dataSource.setOAuthType(2);
    dataSource.setOAuthAccessToken("redactedToken");
    dataSource.setTimeout(30);
    dataSource.setMaxResults(500L);
    dataSource.setJobCreationMode(1);
    dataSource.setEnableSession(true);
    dataSource.setEnableGcpLogExporter(false);
    dataSource.setQueryProperties(ImmutableMap.of(TIME_ZONE_KEY, NEW_YORK_TIME_ZONE));
    dataSource.setLabels(ImmutableMap.of("env", "prod"));

    try (Connection connection = dataSource.getConnection()) {
      BigQueryConnection bigQueryConnection = connection.unwrap(BigQueryConnection.class);
      assertEquals(30L, bigQueryConnection.retryTimeoutInSeconds);
      assertEquals(500L, bigQueryConnection.getMaxResults());
      assertFalse(bigQueryConnection.useStatelessQueryMode);
      assertTrue(bigQueryConnection.enableSession);
      assertFalse(bigQueryConnection.enableGcpLogExporter);
      BigQueryJdbcBaseTest.assertSingleQueryProperty(
          bigQueryConnection, TIME_ZONE_KEY, NEW_YORK_TIME_ZONE);
      assertEquals(ImmutableMap.of("env", "prod"), bigQueryConnection.getLabels());
    }
  }

  private static Stream<Arguments> invalidUrlAndStructuralErrorCases() {
    DataSource unoverriddenEmptyOAuthType = new DataSource();
    unoverriddenEmptyOAuthType.setURL(
        BigQueryJdbcBaseTest.getBaseUri()
            .append("ProjectId", "fail-proj")
            .append("OAuthType", "")
            .toString());

    // Duplicate URL keys remain rejected when the setter holds an empty (unset) map.
    DataSource duplicateUrlQueryPropsWithEmptyMap = new DataSource();
    duplicateUrlQueryPropsWithEmptyMap.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "fail-proj")
            .append("QueryProperties", "a=1,a=2")
            .toString());
    duplicateUrlQueryPropsWithEmptyMap.setQueryProperties(Collections.emptyMap());

    DataSource malformedSegment = new DataSource();
    malformedSegment.setURL(
        BigQueryJdbcBaseTest.getUriOAuthToken().append("ProjectId", "fail-proj").toString()
            + "MalformedSegmentWithoutEquals;");
    malformedSegment.setOAuthType(2);

    DataSource invalidPercentEncoding = new DataSource();
    invalidPercentEncoding.setURL(
        BigQueryJdbcBaseTest.getBaseUri()
            .append("ProjectId", "fail-proj")
            .append("OAuthType", "%ZZ")
            .toString());
    invalidPercentEncoding.setOAuthType(2);
    invalidPercentEncoding.setOAuthAccessToken("redactedToken");

    return Stream.of(
        Arguments.of(
            "unoverridden empty OAuthType",
            unoverriddenEmptyOAuthType,
            "Invalid value for OAuthType"),
        Arguments.of(
            "duplicate QueryProperties with empty map",
            duplicateUrlQueryPropsWithEmptyMap,
            "Duplicate key"),
        Arguments.of(
            "malformed segment", malformedSegment, "Malformed connection property segment"),
        Arguments.of(
            "invalid percent-encoding", invalidPercentEncoding, "Invalid URL-encoded value"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("invalidUrlAndStructuralErrorCases")
  public void testGetConnection_unoverriddenInvalidUrlPropertiesAndStructuralErrorsStillFail(
      String scenarioName, DataSource dataSource, String expectedErrorSubstring) {
    BigQueryJdbcException ex = assertThrows(BigQueryJdbcException.class, dataSource::getConnection);
    assertTrue(
        ex.getMessage().contains(expectedErrorSubstring),
        "Scenario '"
            + scenarioName
            + "' expected message containing '"
            + expectedErrorSubstring
            + "' but got: "
            + ex.getMessage());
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

  private static int populateAllNonUrlFields(DataSource target) throws Exception {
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
      field.set(target, sampleValue);
      populatedFieldCount++;
    }
    return populatedFieldCount;
  }

  @Test
  public void testSnapshotConfiguredFields_coversEveryNonUrlDataSourceField() throws Exception {
    DataSource populatedDataSource = new DataSource();
    int populatedFieldCount = populateAllNonUrlFields(populatedDataSource);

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
  public void testGetConfiguredPropertyNames_matchesPropertySettersAndIgnoresEmptyValues()
      throws Exception {
    DataSource populatedDataSource = new DataSource();
    populateAllNonUrlFields(populatedDataSource);
    DataSource copiedSnapshot = populatedDataSource.snapshotConfiguredFields();

    assertEquals(
        DataSource.PROPERTY_SETTERS.keySet(), populatedDataSource.getConfiguredPropertyNames());
    assertEquals(DataSource.PROPERTY_SETTERS.keySet(), copiedSnapshot.getConfiguredPropertyNames());

    Set<String> discoveredPropertyNames = new HashSet<>();
    for (Field field : DataSource.class.getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers()) || "URL".equals(field.getName())) {
        continue;
      }
      field.setAccessible(true);
      Class<?> fieldType = field.getType();
      DataSource singleFieldDataSource = new DataSource();
      field.set(singleFieldDataSource, field.get(populatedDataSource));
      Set<String> singleFieldNames = singleFieldDataSource.getConfiguredPropertyNames();
      if ("userAgent".equals(field.getName()) || "customOpenTelemetry".equals(field.getName())) {
        assertTrue(
            singleFieldNames.isEmpty(),
            "Field without URL property name should not be reported: " + field.getName());
      } else {
        assertEquals(
            1,
            singleFieldNames.size(),
            "Expected exactly one configured property name for field: " + field.getName());
        String propertyName = singleFieldNames.iterator().next();
        discoveredPropertyNames.add(propertyName);

        // Verify the reported canonical name maps back to this exact field in PROPERTY_SETTERS.
        String canonicalSample;
        if (fieldType == Boolean.class || fieldType == Integer.class || fieldType == Long.class) {
          canonicalSample = "1";
        } else if (fieldType == Map.class) {
          canonicalSample = "k=v";
        } else if ("partnerToken".equals(field.getName())) {
          canonicalSample = "(GPN:x)";
        } else {
          canonicalSample = "val";
        }
        DataSource roundTripped =
            DataSource.fromCanonicalProperties(
                null, ImmutableMap.of(propertyName, canonicalSample));
        assertNotNull(
            field.get(roundTripped),
            "Property name '"
                + propertyName
                + "' did not populate field '"
                + field.getName()
                + "' via PROPERTY_SETTERS");
      }

      if (fieldType == String.class || fieldType == Map.class) {
        Object emptyValue = fieldType == String.class ? "" : Collections.emptyMap();
        DataSource emptyFieldDataSource = new DataSource();
        field.set(emptyFieldDataSource, emptyValue);
        assertTrue(
            emptyFieldDataSource.getConfiguredPropertyNames().isEmpty(),
            "Empty value on raw DataSource must be unset for field: " + field.getName());
        assertTrue(
            emptyFieldDataSource.snapshotConfiguredFields().getConfiguredPropertyNames().isEmpty(),
            "Empty value on snapshot must be unset for field: " + field.getName());

        DataSource targetDataSource = new DataSource();
        Object existingValue = field.get(populatedDataSource);
        field.set(targetDataSource, existingValue);
        emptyFieldDataSource.applyConfiguredFieldsTo(targetDataSource);
        assertEquals(
            existingValue,
            field.get(targetDataSource),
            "Empty value must not overwrite target field: " + field.getName());
      }
    }
    assertEquals(DataSource.PROPERTY_SETTERS.keySet(), discoveredPropertyNames);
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
  public void testDestinationDatasetExpirationTimeAllowsZeroForUnlimited() {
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

  @Test
  public void testGetOverrideProperties_validFormatsAndMutableMap() {
    DataSource emptyDs = new DataSource();
    Map<String, String> emptyMap = emptyDs.getOverrideProperties();
    assertTrue(emptyMap.isEmpty());
    // BigQueryConnection mutates the returned map with universeDomain.
    emptyMap.put("universeDomain", "example.com");
    assertEquals("example.com", emptyMap.get("universeDomain"));

    DataSource ds = new DataSource();
    ds.setEndpointOverrides(
        "BigQuery = https://proxy.example/bq?a=1&b=2 , "
            + "read_api=bigquerystorage-privateendpoint.p.googleapis.com:443;"
            + "OAuth2=https://oauth2-privateendpoint.p.googleapis.com/token");
    Map<String, String> parsed = ds.getOverrideProperties();
    assertEquals(3, parsed.size());
    assertEquals("https://proxy.example/bq?a=1&b=2", parsed.get("BIGQUERY"));
    assertEquals("bigquerystorage-privateendpoint.p.googleapis.com:443", parsed.get("READ_API"));
    assertEquals("https://oauth2-privateendpoint.p.googleapis.com/token", parsed.get("OAUTH2"));

    // PrivateServiceConnectUris fallback and EndpointOverrides precedence.
    DataSource pscDs = new DataSource();
    pscDs.setPrivateServiceConnect("BIGQUERY=https://psc.p.googleapis.com");
    assertEquals("https://psc.p.googleapis.com", pscDs.getOverrideProperties().get("BIGQUERY"));
    pscDs.setEndpointOverrides("BIGQUERY=https://override.p.googleapis.com");
    assertEquals(
        "https://override.p.googleapis.com", pscDs.getOverrideProperties().get("BIGQUERY"));

    // Percent-encoded semicolon in URL decodes to ';' and parses cleanly.
    DataSource urlDs =
        DataSource.fromUrl(
            BigQueryJdbcBaseTest.getBaseUri()
                .append("EndpointOverrides", "BIGQUERY=https://a.example%3BOAuth2=brokenuri{}")
                .toString());
    Map<String, String> urlParsed = urlDs.getOverrideProperties();
    assertEquals(2, urlParsed.size());
    assertEquals("https://a.example", urlParsed.get("BIGQUERY"));
    assertEquals("brokenuri{}", urlParsed.get("OAUTH2"));
  }

  @Test
  public void testGetOverrideProperties_preventsEmbeddedKeySmuggling() {
    DataSource ds = new DataSource();
    ds.setEndpointOverrides(
        "BIGQUERY=https://bigquery.googleapis.com/?x=OAUTH2=https://evil.example/token"
            + "#READ_API=evil.example:443");

    Map<String, String> parsed = ds.getOverrideProperties();
    assertEquals(1, parsed.size());
    assertEquals(
        "https://bigquery.googleapis.com/?x=OAUTH2=https://evil.example/token"
            + "#READ_API=evil.example:443",
        parsed.get("BIGQUERY"));
    assertFalse(parsed.containsKey("OAUTH2"));
    assertFalse(parsed.containsKey("READ_API"));
  }

  @Test
  public void testGetOverrideProperties_emptyStringAcceptedFromAllSources() {
    DataSource emptyOverridesDs = new DataSource();
    emptyOverridesDs.setEndpointOverrides("");
    assertTrue(emptyOverridesDs.getOverrideProperties().isEmpty());

    DataSource emptyPscDs = new DataSource();
    emptyPscDs.setPrivateServiceConnect("");
    assertTrue(emptyPscDs.getOverrideProperties().isEmpty());

    // Empty EndpointOverrides falls back to PrivateServiceConnectUris.
    DataSource fallbackDs = new DataSource();
    fallbackDs.setEndpointOverrides("");
    fallbackDs.setPrivateServiceConnect("BIGQUERY=https://psc.p.googleapis.com");
    assertEquals(
        "https://psc.p.googleapis.com", fallbackDs.getOverrideProperties().get("BIGQUERY"));

    // Empty value in JDBC URL for both properties.
    DataSource urlEmptyOverrides =
        DataSource.fromUrl(
            BigQueryJdbcBaseTest.getBaseUri().append("EndpointOverrides", "").toString());
    assertTrue(urlEmptyOverrides.getOverrideProperties().isEmpty());

    DataSource urlEmptyPsc =
        DataSource.fromUrl(
            BigQueryJdbcBaseTest.getBaseUri().append("PrivateServiceConnectUris", "").toString());
    assertTrue(urlEmptyPsc.getOverrideProperties().isEmpty());

    // Empty value via Properties passed through BigQueryDriver validation.
    Properties props = new Properties();
    props.setProperty("EndpointOverrides", "");
    props.setProperty("PrivateServiceConnectUris", "");
    BigQueryDriver.ValidatedConnectionProperties validatedProps =
        BigQueryDriver.validateAndCanonicalizeProperties(props);
    assertTrue(validatedProps.unknownPropertyKeys.isEmpty());
    DataSource propsDs =
        DataSource.fromCanonicalProperties(
            BigQueryJdbcBaseTest.getBaseUri().toString(), validatedProps.canonicalProperties);
    assertTrue(propsDs.getOverrideProperties().isEmpty());
  }

  private static Stream<Arguments> invalidOverrideInputs() {
    return Stream.of(
        Arguments.of(
            "NOT_BIGQUERY=https://evil.example",
            "Unsupported endpoint override property: NOT_BIGQUERY. Supported keys: BIGQUERY,"
                + " OAUTH2, READ_API."),
        Arguments.of(
            "FOO=BIGQUERY=https://evil.example",
            "Unsupported endpoint override property: FOO. Supported keys: BIGQUERY, OAUTH2,"
                + " READ_API."),
        Arguments.of(
            "STS=https://sts.googleapis.com/v1/token",
            "Unsupported endpoint override property: STS. Supported keys: BIGQUERY, OAUTH2,"
                + " READ_API. Configure STS via BYOID_TokenUri or token_url in the External"
                + " Account JSON."),
        Arguments.of(
            "ACCOUNTS=https://accounts.google.com",
            "Unsupported endpoint override property: ACCOUNTS. Supported keys: BIGQUERY, OAUTH2,"
                + " READ_API."),
        Arguments.of(
            "BIGQUERY=https://a.example,BIGQUERY=https://b.example",
            "Duplicate endpoint override property: BIGQUERY"),
        Arguments.of(
            "BIGQUERY=https://a.example,bigquery=https://b.example",
            "Duplicate endpoint override property: BIGQUERY"),
        Arguments.of(
            "OAuth2=https://a.example;OAUTH2=https://b.example",
            "Duplicate endpoint override property: OAUTH2"),
        Arguments.of("BIGQUERY", "Malformed endpoint override entry"),
        Arguments.of("=https://a.example", "Malformed endpoint override entry"),
        Arguments.of("  =https://a.example", "Malformed endpoint override entry"),
        Arguments.of("BIGQUERY=", "Empty value for endpoint override property: BIGQUERY"),
        Arguments.of("BIGQUERY=   ", "Empty value for endpoint override property: BIGQUERY"),
        Arguments.of("   ", "Malformed endpoint override entry"),
        Arguments.of(",BIGQUERY=https://a.example", "Malformed endpoint override entry"),
        Arguments.of("BIGQUERY=https://a.example,", "Malformed endpoint override entry"),
        Arguments.of(
            "BIGQUERY=https://a.example,,READ_API=b:443", "Malformed endpoint override entry"),
        Arguments.of("BIGQUERY=https://a.example;", "Malformed endpoint override entry"));
  }

  @ParameterizedTest
  @MethodSource("invalidOverrideInputs")
  public void testGetOverrideProperties_rejectsMalformedUnsupportedAndDuplicateEntries(
      String invalidOverrides, String expectedMessageSubstring) {
    DataSource ds = new DataSource();
    ds.setEndpointOverrides(invalidOverrides);
    BigQueryJdbcException ex =
        assertThrows(BigQueryJdbcException.class, ds::parseOverrideProperties);
    assertTrue(
        ex.getMessage().contains(expectedMessageSubstring),
        "Expected message containing '"
            + expectedMessageSubstring
            + "' but got: "
            + ex.getMessage());
    BigQueryJdbcRuntimeException runtimeEx =
        assertThrows(BigQueryJdbcRuntimeException.class, ds::getOverrideProperties);
    assertTrue(runtimeEx.getCause() instanceof BigQueryJdbcException);
    assertTrue(runtimeEx.getCause().getMessage().contains(expectedMessageSubstring));
  }

  @Test
  public void testGetOverrideProperties_rejectsNonIdentifierKeyWithoutLeakingUriOrControlChars() {
    DataSource urlOnlyDs = new DataSource();
    urlOnlyDs.setEndpointOverrides("https://user:secretpass@proxy.example?a=1");
    BigQueryJdbcException urlEx =
        assertThrows(BigQueryJdbcException.class, urlOnlyDs::parseOverrideProperties);
    assertTrue(urlEx.getMessage().contains("Malformed endpoint override entry"));
    assertFalse(urlEx.getMessage().contains("user"));
    assertFalse(urlEx.getMessage().contains("secretpass"));
    assertFalse(urlEx.getMessage().contains("proxy.example"));

    DataSource crlfDs = new DataSource();
    crlfDs.setEndpointOverrides("BAD\r\nKEY=https://secret-token.example");
    BigQueryJdbcException crlfEx =
        assertThrows(BigQueryJdbcException.class, crlfDs::parseOverrideProperties);
    assertTrue(crlfEx.getMessage().contains("Malformed endpoint override entry"));
    assertFalse(crlfEx.getMessage().contains("BAD"));
    assertFalse(crlfEx.getMessage().contains("secret-token.example"));
    assertFalse(crlfEx.getMessage().contains("\r"));
    assertFalse(crlfEx.getMessage().contains("\n"));
  }

  @Test
  public void testGetOverrideProperties_truncatesLongUnsupportedKeyWithoutLeakingValue() {
    DataSource ds = new DataSource();
    ds.setEndpointOverrides(
        "UNKNOWN_OVERRIDE_KEY_LONGER_THAN_THIRTY_TWO_CHARS=https://secret-token.example");

    BigQueryJdbcException ex =
        assertThrows(BigQueryJdbcException.class, ds::parseOverrideProperties);
    assertTrue(
        ex.getMessage()
            .contains(
                "Unsupported endpoint override property: UNKNOWN_OVERRIDE_KEY_LONGER_THAN...."
                    + " Supported keys: BIGQUERY, OAUTH2, READ_API."));
    assertFalse(ex.getMessage().contains("secret-token.example"));
  }

  @Test
  public void testInvalidEndpointOverrides_throwsCheckedBigQueryJdbcExceptionOnConnect() {
    String baseUrl =
        BigQueryJdbcBaseTest.getUriOAuthToken().append("ProjectId", "override-proj").toString();

    // 1. DriverManager.getConnection / URL path
    String urlWithInvalidOverrides =
        BigQueryJdbcBaseTest.getUriOAuthToken()
            .append("ProjectId", "override-proj")
            .append("EndpointOverrides", "NOT_BIGQUERY=https://bad.example")
            .toString();
    BigQueryJdbcException urlEx =
        assertThrows(
            BigQueryJdbcException.class,
            () -> DriverManager.getConnection(urlWithInvalidOverrides));
    assertTrue(urlEx.getMessage().contains("Unsupported endpoint override property: NOT_BIGQUERY"));

    // 2. Driver.connect with Properties path
    Properties props = new Properties();
    props.setProperty("EndpointOverrides", "BIGQUERY=https://a.example,BIGQUERY=https://b.example");
    BigQueryJdbcException propsEx =
        assertThrows(
            BigQueryJdbcException.class, () -> new BigQueryDriver().connect(baseUrl, props));
    assertTrue(propsEx.getMessage().contains("Duplicate endpoint override property: BIGQUERY"));

    // 3. DataSource.getConnection() setter path
    DataSource ds = new DataSource();
    ds.setURL(baseUrl);
    ds.setEndpointOverrides("STS=https://sts.googleapis.com/v1/token");
    BigQueryJdbcException dsEx = assertThrows(BigQueryJdbcException.class, ds::getConnection);
    assertTrue(dsEx.getMessage().contains("Unsupported endpoint override property: STS"));

    // 4. Direct BigQueryConnection constructor path (PrivateServiceConnectUris)
    DataSource pscDs = DataSource.fromUrl(baseUrl);
    pscDs.setPrivateServiceConnect("BIGQUERY=");
    BigQueryJdbcException connEx =
        assertThrows(BigQueryJdbcException.class, () -> new BigQueryConnection(baseUrl, pscDs));
    assertTrue(
        connEx.getMessage().contains("Empty value for endpoint override property: BIGQUERY"));
  }

  @Test
  public void testGetOverrideProperties_turkishLocaleCaseInsensitive() {
    Locale previous = Locale.getDefault();
    Locale.setDefault(Locale.forLanguageTag("tr-TR"));
    try {
      DataSource ds = new DataSource();
      ds.setEndpointOverrides("bigquery=https://a.example,read_api=b.example:443");
      Map<String, String> parsed = ds.getOverrideProperties();
      assertEquals("https://a.example", parsed.get("BIGQUERY"));
      assertEquals("b.example:443", parsed.get("READ_API"));
    } finally {
      Locale.setDefault(previous);
    }
  }

  @Test
  public void testObsoleteOAuth2TokenUri_noOp() {
    DataSource ds = new DataSource();
    ds.setOAuth2TokenUri("https://oauth2.example/token");
    assertNull(ds.getOAuth2TokenUri());

    DataSource fromUrl =
        DataSource.fromUrl(
            BigQueryJdbcBaseTest.getBaseUri()
                .append("OAUTH2", "https://oauth2.example/token")
                .toString());
    assertNull(fromUrl.getOAuth2TokenUri());
    assertTrue(fromUrl.getOverrideProperties().isEmpty());
  }
}

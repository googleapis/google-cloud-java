/*
 * Copyright 2023 Google LLC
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

package com.google.cloud.bigquery.jdbc;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryPropertyUtility;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

public class BigQueryJdbcUrlUtilityTest extends BigQueryJdbcLoggingBaseTest {

  @Test
  public void testParsePropertyWithNoDefault() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "OAuthAccessToken=RedactedToken";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "OAuthType");
    assertThat(result).isNull();
  }

  @Test
  public void testParseUrlWithUnknownProperty_no_exception() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "UnknownProperty=SomeValue";

    BigQueryJdbcUrlUtility.parseUriProperty(url, "ProjectId");
    assertThat(assertLogContains("Wrong value or unknown setting")).isTrue();
  }

  @Test
  public void testParseUrlWithTypo_no_exception() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "ProjeectId=TypoValue";

    assertDoesNotThrow(() -> BigQueryJdbcUrlUtility.parseUriProperty(url, "ProjectId"));
    assertThat(assertLogContains("Wrong value or unknown setting")).isTrue();
  }

  @Test
  public void testParsePropertyWithDefault() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "OAuthAccessToken=RedactedToken";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "OAuthType");
    assertThat(result).isNull();
  }

  @Test
  public void testParsePropertyWithValue() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "OAuthAccessToken=RedactedToken";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "ProjectId");
    assertThat(result).isEqualTo("MyBigQueryProject");
  }

  @Test
  public void testParsePropertyWithValueCaseInsensitive() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "PROJECTID=MyBigQueryProject;"
            + "OAuthAccessToken=RedactedToken";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "ProjectId");
    assertThat(result).isEqualTo("MyBigQueryProject");
  }

  @Test
  public void
      testValidateAndCanonicalizeProperties_preservesDiscretePropertiesWithoutUrlMutation() {
    Properties callerProperties = new Properties();
    callerProperties.setProperty("OAuthType", "3");

    BigQueryDriver.ValidatedConnectionProperties validatedProperties =
        BigQueryDriver.validateAndCanonicalizeProperties(callerProperties);
    assertThat(validatedProperties.canonicalProperties.get("OAuthType")).isEqualTo("3");
  }

  @Test
  public void testConnectionPropertiesFromURI() {
    String connection_uri =
        "bigquery://https://www.googleapis.com/bigquery/v2:443;PROJECTID=testProject;OAUTHTYPE=3;DEFAULTDATASET=testDataset;LOCATION=us-central1";

    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(connection_uri, "OAUTHTYPE")).isEqualTo("3");
    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(connection_uri, "LOCATION"))
        .isEqualTo("us-central1");
  }

  @Test
  public void testConnectionPropertiesFromURIMultiline() {
    String connection_uri =
        "bigquery://https://www.googleapis.com/bigquery/v2:443;OAuthPvtKey=value1\nvalue2\n;";

    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(connection_uri, "OAuthPvtKey"))
        .isEqualTo("value1\nvalue2\n");
  }

  @Test
  public void testConnectionPropertiesFromURIMultilineNoSemicolon() {
    String connection_uri =
        "bigquery://https://www.googleapis.com/bigquery/v2:443;OAuthPvtKey=value1\nvalue2";

    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(connection_uri, "OAuthPvtKey"))
        .isEqualTo("value1\nvalue2");
  }

  @Test
  public void testParseUrl_longUnknownProperty_sanitized() {
    String longKey = String.join("", Collections.nCopies(50, "a"));
    String url = "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;" + longKey + "=value";

    assertDoesNotThrow(() -> BigQueryJdbcUrlUtility.parseUrl(url));
    String message = capturedLogs.get(0).getMessage();
    assertThat(message).contains("Wrong value or unknown setting: ");
    assertThat(message).contains("...");
    assertThat(message).doesNotContain(longKey);
    assertThat(message.length()).isLessThan(100);
  }

  @Test
  public void testParsePartnerTokenProperty() {
    // Case with partner name and environment
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "PartnerToken=(GPN:partner_company; dev);ProjectId=MyBigQueryProject;";
    String expected = " (GPN:partner_company; dev)";
    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertThat(result).isEqualTo(expected);

    // Case with only partner name
    url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "PartnerToken=(GPN:another_partner);ProjectId=MyBigQueryProject;";
    expected = " (GPN:another_partner)";
    result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertThat(result).isEqualTo(expected);

    // Case when PartnerToken property is not present
    url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;";
    result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertNull(result);

    // Case when PartnerToken property is present but empty
    url = "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;PartnerToken=();";
    result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertNull(result);

    // Case when PartnerToken property is present but without partner name
    url = "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;PartnerToken=(env);";
    result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertNull(result);

    // Case with extra spaces around the values
    url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "PartnerToken= ( GPN: partner_name ; test_env ) ;";
    expected = " (GPN: partner_name ; test_env)";
    result = BigQueryJdbcUrlUtility.parseUriProperty(url, "PartnerToken");
    assertThat(result).isEqualTo(expected);
  }

  @Test
  public void
      testValidateAndCanonicalizeProperties_propertyWithSemicolon_doesNotInjectSiblingProperty() {
    Properties callerProperties = new Properties();
    String valueWithSemicolon = "value;ExtraProperty=injection";
    callerProperties.setProperty("ProjectId", valueWithSemicolon);

    BigQueryDriver.ValidatedConnectionProperties validatedProperties =
        BigQueryDriver.validateAndCanonicalizeProperties(callerProperties);

    assertThat(validatedProperties.canonicalProperties.get("ProjectId"))
        .isEqualTo(valueWithSemicolon);
    assertFalse(validatedProperties.canonicalProperties.containsKey("ExtraProperty"));
  }

  @Test
  public void testInvalidConnectionProperties() {
    String url = "jdbc:bigquery://;MaxResults=-1";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url));

    String url2 = "jdbc:bigquery://;ConnectionPoolSize=-2";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url2));

    String url3 = "jdbc:bigquery://;Timeout=-1";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url3));

    String url4 = "jdbc:bigquery://;JobTimeout=-1";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url4));

    String url5 = "jdbc:bigquery://;RetryInitialDelay=-1";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url5));

    String url6 = "jdbc:bigquery://;RetryMaxDelay=-1";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url6));

    String url7 = "jdbc:bigquery://;MaxResults=0";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url7));
  }

  @Test
  public void testInvalidSetterValues() {
    DataSource ds = new DataSource();
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setMaxResults(-1L));
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setMaxResults(0L));
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setTimeout(-1));
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setJobTimeout(-1));
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setRetryInitialDelay(-1));
    assertThrows(BigQueryJdbcRuntimeException.class, () -> ds.setRetryMaxDelay(-1));
  }

  @Test
  public void testNonNumericConnectionProperties() {
    String url = "jdbc:bigquery://;MaxResults=abc";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url));
  }

  @Test
  public void testUnrecognizedConnectionProperties() {
    // Unrecognized key-value pair should be ignored (log warning, no exception)
    String url = "jdbc:bigquery://;UnknownProperty=value";
    assertDoesNotThrow(() -> DataSource.fromUrl(url));

    // Malformed property (not key-value) should throw exception
    String url2 = "jdbc:bigquery://;MalformedProperty";
    assertThrows(BigQueryJdbcRuntimeException.class, () -> DataSource.fromUrl(url2));
  }

  @Test
  public void testParseEnableProjectDiscovery() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableProjectDiscovery=true";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "EnableProjectDiscovery");
    assertThat(result).isEqualTo("true");

    String url2 =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableProjectDiscovery=false";

    String result2 = BigQueryJdbcUrlUtility.parseUriProperty(url2, "EnableProjectDiscovery");
    assertThat(result2).isEqualTo("false");
  }

  @Test
  public void testParseDefaultDataset_singleIdentifier() {
    DatasetId datasetId = BigQueryJdbcUrlUtility.parseDefaultDataset("my_dataset");
    assertNotNull(datasetId);
    assertEquals("my_dataset", datasetId.getDataset());
    assertNull(datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_twoTierPcntNamespace() {
    DatasetId datasetId = BigQueryJdbcUrlUtility.parseDefaultDataset("my-warehouse.my_namespace");
    assertNotNull(datasetId);
    assertEquals("my-warehouse.my_namespace", datasetId.getDataset());
    assertNull(datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_colonDelimited() {
    DatasetId datasetId = BigQueryJdbcUrlUtility.parseDefaultDataset("my-project:my_dataset");
    assertNotNull(datasetId);
    assertEquals("my_dataset", datasetId.getDataset());
    assertEquals("my-project", datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_threeTierPcntNamespace() {
    DatasetId datasetId =
        BigQueryJdbcUrlUtility.parseDefaultDataset("my-project:my-warehouse.my_namespace");
    assertNotNull(datasetId);
    assertEquals("my-warehouse.my_namespace", datasetId.getDataset());
    assertEquals("my-project", datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_universeDomainProject() {
    DatasetId datasetId =
        BigQueryJdbcUrlUtility.parseDefaultDataset("custom-universe:my-project:my_dataset");
    assertNotNull(datasetId);
    assertEquals("my_dataset", datasetId.getDataset());
    assertEquals("custom-universe:my-project", datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_universeDomainProject_threeTierPcntNamespace() {
    DatasetId datasetId =
        BigQueryJdbcUrlUtility.parseDefaultDataset(
            "custom-universe:my-project:my-warehouse.my_namespace");
    assertNotNull(datasetId);
    assertEquals("my-warehouse.my_namespace", datasetId.getDataset());
    assertEquals("custom-universe:my-project", datasetId.getProject());
  }

  @Test
  public void testParseDefaultDataset_invalidFormats() {
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.parseDefaultDataset("my-project:"));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.parseDefaultDataset(":my_dataset"));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.parseDefaultDataset("custom-universe:my-project:"));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.parseDefaultDataset("   :   "));
  }

  @Test
  public void testParseEnableTimestampPicos() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableTimestampPicos=1";

    String result = BigQueryJdbcUrlUtility.parseUriProperty(url, "EnableTimestampPicos");
    assertThat(result).isEqualTo("1");

    String url2 =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableTimestampPicos=0";

    String result2 = BigQueryJdbcUrlUtility.parseUriProperty(url2, "EnableTimestampPicos");
    assertThat(result2).isEqualTo("0");
  }

  @Test
  public void testParseDiagnosticTelemetryProperties() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableDiagnosticTelemetry=0";

    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(url, "EnableDiagnosticTelemetry"))
        .isEqualTo("0");

    DataSource ds = DataSource.fromUrl(url);
    assertThat(ds.getEnableDiagnosticTelemetry()).isFalse();
    assertThat(ds.toMaskedLogMap().get("EnableDiagnosticTelemetry")).isEqualTo("false");

    String urlWithoutTelemetry =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;ProjectId=MyBigQueryProject";
    DataSource defaultDs = DataSource.fromUrl(urlWithoutTelemetry);
    assertThat(defaultDs.getEnableDiagnosticTelemetry())
        .isEqualTo(TelemetryPropertyUtility.DEFAULT_ENABLE_DIAGNOSTIC_TELEMETRY_VALUE);
  }

  @Test
  public void testEnableGraphMetadataProperties() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "EnableGraphMetadata=1";

    assertThat(BigQueryJdbcUrlUtility.parseUriProperty(url, "EnableGraphMetadata")).isEqualTo("1");

    DataSource ds = DataSource.fromUrl(url);
    assertThat(ds.getEnableGraphMetadata()).isTrue();
    assertThat(ds.toMaskedLogMap().get("EnableGraphMetadata")).isEqualTo("true");

    String urlWithoutGraph =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;ProjectId=MyBigQueryProject";
    DataSource defaultDs = DataSource.fromUrl(urlWithoutGraph);
    assertThat(defaultDs.getEnableGraphMetadata())
        .isEqualTo(BigQueryJdbcUrlUtility.DEFAULT_ENABLE_GRAPH_METADATA_VALUE);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "OAuthAccessToken",
        "OAuthRefreshToken",
        "OAuthPvtKey",
        "OAuthClientSecret",
        "OAuthP12Password",
        "ProxyPwd",
        "ProxyUid",
        "SSLTrustStorePwd",
        "gcpTelemetryCredentials",
        "BYOID_CredentialSource",
        "CustomSecretProperty"
      })
  public void testMaskPropertyValue_masksSensitiveProperties(String secretKey) {
    String rawSecret = "super-secret-value-98765";
    assertThat(BigQueryConnection.maskPropertyValue(secretKey, rawSecret)).isEqualTo("*****");
    assertThat(BigQueryConnection.maskPropertyValue("ProjectId", "visible-project"))
        .isEqualTo("visible-project");
  }

  @Test
  public void testValidateAndCanonicalizeProperties_handlesNullAndNonStringProperties() {
    assertThat(BigQueryDriver.validateAndCanonicalizeProperties(null).canonicalProperties)
        .isEmpty();
    assertThat(
            BigQueryDriver.validateAndCanonicalizeProperties(new Properties()).canonicalProperties)
        .isEmpty();

    Properties nonStringProperties = new Properties();
    nonStringProperties.put("MaxResults", 500);
    nonStringProperties.put("OAuthAccessToken", 123456);

    BigQueryDriver.ValidatedConnectionProperties validatedProperties =
        BigQueryDriver.validateAndCanonicalizeProperties(nonStringProperties);
    assertThat(validatedProperties.canonicalProperties.get("MaxResults")).isEqualTo("500");
    assertThat(validatedProperties.canonicalProperties.get("OAuthAccessToken")).isEqualTo("123456");
    assertThat(BigQueryConnection.maskPropertyValue(null, "secret")).isEqualTo("*****");
    assertThat(BigQueryConnection.maskPropertyValue("ProjectId", null)).isNull();
  }

  @Test
  public void testSanitizeControlCharactersAndCaseInsensitiveSafeProperties() {
    assertThat(BigQueryConnection.sanitizeForLog(null)).isNull();
    String cleanValue = "my-clean-project-123";
    assertThat(BigQueryConnection.sanitizeForLog(cleanValue)).isSameInstanceAs(cleanValue);
    assertThat(BigQueryConnection.sanitizeForLog("proj\r\nFORGED\t\u007f"))
        .isEqualTo("proj??FORGED??");

    // SAFE_TO_LOG_PROPERTIES is case-insensitive and strips ASCII control chars (< 0x20, 0x7F)
    assertThat(BigQueryConnection.maskPropertyValue("projectid", "proj\nline2"))
        .isEqualTo("proj?line2");
    assertThat(BigQueryConnection.maskPropertyValue("oauthaccesstoken", "tok\nen"))
        .isEqualTo("*****");

    DataSource dataSource = new DataSource();
    dataSource.setProjectId("proj\r\nFAKE_LOG_ENTRY");
    dataSource.setOAuthAccessToken("secret-val");
    Map<String, String> maskedProperties = dataSource.toMaskedLogMap();
    assertThat(maskedProperties.get("ProjectId")).isEqualTo("proj??FAKE_LOG_ENTRY");
    assertThat(maskedProperties.get("OAuthAccessToken")).isEqualTo("*****");
    for (String maskedValue : maskedProperties.values()) {
      assertThat(maskedValue).doesNotContain("\n");
      assertThat(maskedValue).doesNotContain("\r");
    }

    // Control characters inside property keys are ignored (and warned about once logging is
    // active).
    Properties controlKeyProperties = new Properties();
    controlKeyProperties.setProperty("Custom\nKey", "secret-val");
    BigQueryDriver.ValidatedConnectionProperties validatedControlKeyProperties =
        BigQueryDriver.validateAndCanonicalizeProperties(controlKeyProperties);
    assertThat(validatedControlKeyProperties.canonicalProperties).isEmpty();
    assertThat(validatedControlKeyProperties.unknownPropertyKeys).isEmpty();
    assertThat(validatedControlKeyProperties.hasIgnoredInvalidPropertyKeys).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "custom_tag=1;EndpointOverrides",
        "EndpointOverrides=BIGQUERY=https://127.0.0.1:8443,DUMMY",
        "ProjectId;OAuthType",
        "Key\r\nInject",
        "Key\tTab",
        " LeadingSpace",
        "TrailingSpace ",
        ""
      })
  public void testExtractValidPropertyKey_ignoresInvalidPropertyKeys(String invalidKey) {
    assertNull(BigQueryJdbcUrlUtility.extractValidPropertyKey(invalidKey));
    Properties invalidProperties = new Properties();
    invalidProperties.setProperty(invalidKey, "val");
    BigQueryDriver.ValidatedConnectionProperties validatedProperties =
        BigQueryDriver.validateAndCanonicalizeProperties(invalidProperties);
    assertThat(validatedProperties.canonicalProperties).isEmpty();
    assertThat(validatedProperties.hasIgnoredInvalidPropertyKeys).isTrue();
  }

  @Test
  public void testExtractValidPropertyKey_rejectsNonStringKeys() {
    assertThat(BigQueryJdbcUrlUtility.extractValidPropertyKey("ProjectId")).isEqualTo("ProjectId");
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.extractValidPropertyKey(null));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryJdbcUrlUtility.extractValidPropertyKey(42));

    Properties nonStringKeyProperties = new Properties();
    nonStringKeyProperties.put(42, "val");
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () -> BigQueryDriver.validateAndCanonicalizeProperties(nonStringKeyProperties));
  }

  @Test
  public void testParseUrl_noStaticParseCacheRetainingSecrets() {
    for (Field field : BigQueryJdbcUrlUtility.class.getDeclaredFields()) {
      assertFalse(
          "PARSE_CACHE".equals(field.getName()),
          "Static PARSE_CACHE must not exist because it retains secret-bearing URLs in heap.");
    }
  }

  @Test
  public void testParseUrl_malformedSegmentDoesNotEchoRawSecretText() {
    String secretFragment = "SECRET_PRIVATE_KEY_FRAGMENT_999";
    String connectionUrl =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=p;OAuthAccessToken=top_secret;"
            + secretFragment;

    BigQueryJdbcRuntimeException malformedSegmentException =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () -> BigQueryJdbcUrlUtility.parseUrl(connectionUrl));
    assertThat(malformedSegmentException.getMessage()).doesNotContain(secretFragment);
    assertThat(malformedSegmentException.getMessage()).doesNotContain("top_secret");
  }

  @Test
  public void testParsePropertiesMapFromValue_rejectsEmptyKeyAndExactDuplicateAndSanitizesLogs() {
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            BigQueryJdbcUrlUtility.parsePropertiesMapFromValue(
                "=orphanValue", "QueryProperties", "Test"));

    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            BigQueryJdbcUrlUtility.parsePropertiesMapFromValue(
                "dataset_project_id=tenant_a,dataset_project_id=tenant_b",
                "QueryProperties",
                "Test"));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            BigQueryJdbcUrlUtility.parsePropertiesMapFromValue(
                "dataset_project_id=tenant_a, dataset_project_id=tenant_b",
                "QueryProperties",
                "Test"));

    // Case-variant duplicates must still pass through so BigQueryConnection can raise its
    // specific case-insensitive session_id duplicate SQLException.
    Map<String, String> caseVariantProperties =
        BigQueryJdbcUrlUtility.parsePropertiesMapFromValue(
            "session_id=a,Session_Id=b", "QueryProperties", "Test");
    assertThat(caseVariantProperties).containsExactly("session_id", "a", "Session_Id", "b");

    // Malformed pairs without '=' must sanitize CR/LF before logging a warning.
    capturedLogs.clear();
    Map<String, String> parsedWithMalformedPair =
        BigQueryJdbcUrlUtility.parsePropertiesMapFromValue(
            "time_zone=UTC,bad\r\nFORGED_LOG", "QueryProperties", "Test");
    assertThat(parsedWithMalformedPair).containsExactly("time_zone", "UTC");
    assertThat(assertLogContains("bad??FORGED_LOG")).isTrue();
    for (LogRecord logRecord : capturedLogs) {
      assertThat(logRecord.getMessage()).doesNotContain("\r");
      assertThat(logRecord.getMessage()).doesNotContain("\n");
    }
  }

  @Test
  public void testParseConnectionUrl_twoPhaseLastWinsAndInvalidPercentEncodingWithoutSecretEcho() {
    String connectionUrl =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "LogLevel=7;LogPath=/tmp/first;PartnerToken=(GPN:first;a);"
            + "PartnerToken=(GPN:second;b);LogLevel=3;LogPath=/tmp/second;MalformedNoEquals";

    // Phase 1 must not throw even with a malformed segment and must apply last-wins semantics.
    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(connectionUrl);
    assertThat(parsedUrl.getPreConnectProperty("LogLevel")).isEqualTo("3");
    assertThat(parsedUrl.getPreConnectProperty("LogPath")).isEqualTo("/tmp/second");
    assertThat(parsedUrl.getPreConnectProperty("PartnerToken")).isEqualTo(" (GPN:second;b)");

    // Phase 2 must throw without echoing the malformed segment.
    BigQueryJdbcRuntimeException malformedSegmentException =
        assertThrows(BigQueryJdbcRuntimeException.class, parsedUrl::validateAndGetProperties);
    assertThat(malformedSegmentException.getMessage()).doesNotContain("MalformedNoEquals");
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            BigQueryJdbcUrlUtility.parseUrl(
                "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;   =value"));

    // Invalid percent-escape inside a secret must not throw in Phase 1 or echo the secret in
    // Phase 2.
    String invalidPercentEncodingUrl =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=p;OAuthAccessToken=secret%ZZtoken";
    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedInvalidEncodingUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(invalidPercentEncodingUrl);
    assertThat(parsedInvalidEncodingUrl.toSanitizedDisplayUrl())
        .isEqualTo("jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443");
    BigQueryJdbcRuntimeException invalidEncodingException =
        assertThrows(
            BigQueryJdbcRuntimeException.class, parsedInvalidEncodingUrl::validateAndGetProperties);
    assertThat(invalidEncodingException.getMessage()).doesNotContain("secret");
    assertThat(invalidEncodingException.getMessage()).doesNotContain("%ZZ");
  }

  @Test
  public void testSanitizeUrlForDisplay_returnsEndpointOnlyAndNormalizesPrefix() {
    assertNull(BigQueryJdbcUrlUtility.sanitizeUrlForDisplay(null));
    assertThat(BigQueryJdbcUrlUtility.sanitizeUrlForDisplay("")).isEqualTo("");
    assertThat(
            BigQueryJdbcUrlUtility.sanitizeUrlForDisplay(
                "bigquery://https://www.googleapis.com/bigquery/v2:443;"
                    + "ProjectId=p1;OAuthType=2;OAuthAccessToken=live_secret;"
                    + "ProxyPwd=proxy_secret;SSLTrustStorePwd=ts_secret;"
                    + "BYOID_CredentialSource={\"headers\":{\"Authorization\":\"Bearer x\"}};"
                    + "PartnerToken=(GPN:acme; prod);ProjectId=p2;UnknownCustom=hidden"))
        .isEqualTo("jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443");
    assertThat(
            BigQueryJdbcUrlUtility.sanitizeUrlForDisplay(
                "jdbc:bigquery://h?OAuthAccessToken=x;ProjectId=p"))
        .isEqualTo("jdbc:bigquery:");
  }

  @Test
  public void testFormatPartnerTokenHeaderValue_doesNotDoubleDecodeAndPreservesLiteralPercent() {
    assertNull(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue(null));
    assertNull(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue("(env)"));
    assertNull(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue("(GPN:a\r\nX-Evil: 1)"));
    assertThat(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue("(GPN:partner; prod)"))
        .isEqualTo(" (GPN:partner; prod)");
    // Discrete Properties/DataSource inputs are already unencoded and must preserve literal '%xx'.
    assertThat(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue("(GPN:partner%20name)"))
        .isEqualTo(" (GPN:partner%20name)");

    // URL parsing decodes percent-escapes once; re-formatting the result is idempotent.
    String encodedPartnerTokenUrl =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "PartnerToken=%28GPN%3Apartner%2520name%3Bprod%29";
    String parsedPartnerToken =
        BigQueryJdbcUrlUtility.parseConnectionUrl(encodedPartnerTokenUrl)
            .validateAndGetProperties()
            .get(BigQueryJdbcUrlUtility.PARTNER_TOKEN_PROPERTY_NAME);
    assertThat(parsedPartnerToken).isEqualTo(" (GPN:partner%20name;prod)");
    assertThat(BigQueryJdbcUrlUtility.formatPartnerTokenHeaderValue(parsedPartnerToken))
        .isEqualTo(" (GPN:partner%20name;prod)");
  }

  @Test
  public void testSafeToLogProperties_exhaustivelyClassifiesEveryKnownProperty() {
    // Explicit test-only inventory of known PROPERTY_NAME_MAP keys that must NOT be in
    // SAFE_TO_LOG_PROPERTIES (sensitive credentials).
    Set<String> expectedNonAllowlistedProperties =
        ImmutableSet.of(
            BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.OAUTH_ACCESS_TOKEN_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.OAUTH_REFRESH_TOKEN_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.OAUTH_CLIENT_SECRET_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.OAUTH_P12_PASSWORD_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PWD_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.GCP_TELEMETRY_CREDENTIALS_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.BYOID_CREDENTIAL_SOURCE_PROPERTY_NAME);

    for (String canonicalPropertyName : BigQueryJdbcUrlUtility.PROPERTY_NAME_MAP.values()) {
      boolean isAllowlisted = BigQueryConnection.isSafeToLogProperty(canonicalPropertyName);
      boolean isExpectedNonAllowlisted =
          expectedNonAllowlistedProperties.contains(canonicalPropertyName);
      assertFalse(
          isAllowlisted == isExpectedNonAllowlisted,
          "Unclassified property: " + canonicalPropertyName);
    }
    assertFalse(BigQueryConnection.isSafeToLogProperty(null));
    assertFalse(BigQueryConnection.isSafeToLogProperty("UnknownCustomSecret"));
  }

  @Test
  public void testParsedConnectionUrl_tracksInvalidPercentEncodedPropertiesCaseInsensitively() {
    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsed =
        BigQueryJdbcUrlUtility.parseConnectionUrl(
            "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
                + "ProjectId=test-proj;UNIVERSEDOMAIN=bad%escape;EndpointOverrides=valid");
    assertThat(
            parsed.hasInvalidPercentEncodedProperty(
                BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME))
        .isTrue();
    assertThat(parsed.hasInvalidPercentEncodedProperty("UNIVERSEDOMAIN")).isTrue();
    assertThat(
            parsed.hasInvalidPercentEncodedProperty(
                BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME))
        .isFalse();
    assertThat(parsed.hasInvalidPercentEncodedProperty(null)).isFalse();
  }

  @Test
  void testParseLogLevel_preservedAcrossStaticMocking() {
    assertAllLogLevels("before");
    // Mockito's inline mock maker permanently keeps BigQueryJdbcUrlUtility instrumented for the
    // rest of the JVM; assert during and after to verify its tableswitch stays intact on JDK 25+
    // regardless of Surefire test-class execution order.
    try (MockedStatic<BigQueryJdbcUrlUtility> ignored =
        mockStatic(BigQueryJdbcUrlUtility.class, CALLS_REAL_METHODS)) {
      assertAllLogLevels("during");
    }
    assertAllLogLevels("after");
  }

  private static void assertAllLogLevels(String phase) {
    assertLogLevel(phase, null, Level.OFF);
    assertLogLevel(phase, "-1", Level.OFF);
    assertLogLevel(phase, "0", Level.OFF);
    assertLogLevel(phase, "1", Level.SEVERE);
    assertLogLevel(phase, "2", Level.WARNING);
    assertLogLevel(phase, "3", Level.INFO);
    assertLogLevel(phase, "4", Level.CONFIG);
    assertLogLevel(phase, "5", Level.FINE);
    assertLogLevel(phase, "6", Level.FINER);
    assertLogLevel(phase, "7", Level.FINEST);
    assertLogLevel(phase, "8", Level.ALL);
    assertLogLevel(phase, "9", Level.OFF);
  }

  private static void assertLogLevel(String phase, String input, Level expected) {
    assertWithMessage("%s: parseLogLevel(%s)", phase, input)
        .that(BigQueryJdbcUrlUtility.parseLogLevel(input))
        .isEqualTo(expected);
  }

  @ParameterizedTest
  @ValueSource(strings = {"BIGQUERY", "READ_API", "OAUTH2", "STS"})
  public void testTopLevelOverrideKeysLogUnknownSettingWarning(String key) {
    capturedLogs.clear();
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + key
            + "=https://example.com";

    Map<String, String> parsed = assertDoesNotThrow(() -> BigQueryJdbcUrlUtility.parseUrl(url));
    assertFalse(parsed.containsKey(key));
    assertThat(assertLogContains("Wrong value or unknown setting: " + key)).isTrue();
  }

  @Test
  public void testUnescapedSemicolonInEndpointOverridesLogsWarningForSplitKey() {
    capturedLogs.clear();
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "EndpointOverrides=BIGQUERY=https://a.example;OAUTH2=https://b.example/token;";

    DataSource ds = DataSource.fromUrl(url);
    assertThat(ds.getOverrideProperties()).containsExactly("BIGQUERY", "https://a.example");
    assertThat(assertLogContains("Wrong value or unknown setting: OAUTH2")).isTrue();
  }

  @Test
  public void testTruncatePropertyKey_atAndAboveMaxLength() {
    String exact32 = "A2345678901234567890123456789012";
    assertThat(BigQueryJdbcUrlUtility.truncatePropertyKey("SHORT")).isEqualTo("SHORT");
    assertThat(BigQueryJdbcUrlUtility.truncatePropertyKey(exact32)).isEqualTo(exact32);
    assertThat(BigQueryJdbcUrlUtility.truncatePropertyKey(exact32 + "X"))
        .isEqualTo(exact32 + "...");
  }
}

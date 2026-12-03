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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryPropertyUtility;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.logging.LogRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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
  public void testAppendPropertiesToURL() {
    String url =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "ProjectId=MyBigQueryProject;"
            + "OAuthAccessToken=RedactedToken";
    Properties properties = new Properties();
    properties.setProperty("OAuthType", "3");

    String updatedUrl = BigQueryJdbcUrlUtility.appendPropertiesToURL(url, null, properties);
    assertThat(updatedUrl.contains("OAuthType=3"));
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
  public void testAppendPropertiesToURL_propertyWithSemicolon_isEscaped() throws Exception {
    String url = "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;";
    Properties properties = new Properties();
    String complexValue = "value;ExtraProperty=injection";
    properties.setProperty("ProjectId", complexValue);

    String updatedUrl = BigQueryJdbcUrlUtility.appendPropertiesToURL(url, null, properties);

    Map<String, String> parsedProperties = BigQueryJdbcUrlUtility.parseUrl(updatedUrl);

    assertThat(parsedProperties.get("ProjectId")).isEqualTo(complexValue);
    assertFalse(parsedProperties.containsKey("ExtraProperty"));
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

    Properties props = ds.createProperties();
    assertThat(props.getProperty("EnableDiagnosticTelemetry")).isEqualTo("false");

    String urlWithoutTelemetry =
        "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443;ProjectId=MyBigQueryProject";
    DataSource defaultDs = DataSource.fromUrl(urlWithoutTelemetry);
    assertThat(defaultDs.getEnableDiagnosticTelemetry())
        .isEqualTo(TelemetryPropertyUtility.DEFAULT_ENABLE_DIAGNOSTIC_TELEMETRY_VALUE);
    assertThat(defaultDs.createProperties().getProperty("EnableDiagnosticTelemetry")).isNull();

    defaultDs.setEnableDiagnosticTelemetry(true);
    assertThat(defaultDs.createProperties().getProperty("EnableDiagnosticTelemetry"))
        .isEqualTo("true");
  }

  @Test
  public void testParseLastUriPropertyWithoutValidation_returnsLastMatchingValue() {
    String uri =
        "bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "EnableDiagnosticTelemetry=1;universeDomain=googleapis.com;"
            + "enablediagnostictelemetry=0;UNIVERSEDOMAIN="
            + CUSTOM_UNIVERSE_DOMAIN;

    assertThat(
            BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
                uri, "EnableDiagnosticTelemetry"))
        .isEqualTo("0");
    assertThat(BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(uri, "universeDomain"))
        .isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(uri, "Absent"))
        .isNull();
    assertThat(BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(null, "universeDomain"))
        .isNull();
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

    Properties props = ds.createProperties();
    assertThat(props.getProperty("EnableGraphMetadata")).isEqualTo("true");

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
  public void testAppendPropertiesToURL_masksSensitivePropertiesAtFinest(String secretKey) {
    capturedLogs.clear();
    String baseUrl = "bigquery://https://www.googleapis.com/bigquery/v2:443";
    Properties props = new Properties();
    String rawSecret = "super-secret-value-98765";
    props.setProperty(secretKey, rawSecret);
    props.setProperty("ProjectId", "visible-project");

    String updated = BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "TestCaller", props);

    assertThat(updated).contains(secretKey + "=" + rawSecret);
    assertThat(assertLogContains("Appending " + secretKey + " with value ***** to URL")).isTrue();
    assertThat(assertLogContains("Appending ProjectId with value visible-project to URL")).isTrue();
    assertThat(assertLogContains(rawSecret)).isFalse();
  }

  @Test
  public void testAppendPropertiesToURL_handlesNullAndNonStringProperties() {
    String baseUrl = "bigquery://https://www.googleapis.com/bigquery/v2:443";
    assertThat(BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", null))
        .isEqualTo(baseUrl);
    assertThat(BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", new Properties()))
        .isEqualTo(baseUrl);

    Properties nonStringProps = new Properties();
    nonStringProps.put("MaxResults", 500);
    nonStringProps.put("OAuthAccessToken", 123456);
    capturedLogs.clear();

    String updated =
        BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", nonStringProps);
    assertThat(updated).contains("MaxResults=500");
    assertThat(updated).contains("OAuthAccessToken=123456");
    assertThat(assertLogContains("Appending MaxResults with value 500 to URL")).isTrue();
    assertThat(assertLogContains("Appending OAuthAccessToken with value ***** to URL")).isTrue();
    assertThat(assertLogContains("123456")).isFalse();
    assertThat(BigQueryConnection.maskPropertyValue(null, "secret")).isEqualTo("*****");
    assertThat(BigQueryConnection.maskPropertyValue("ProjectId", null)).isNull();
  }

  @Test
  public void testSanitizeControlCharactersAndCaseInsensitiveSafeProperties() {
    assertThat(BigQueryConnection.sanitizeForLog(null)).isNull();
    String clean = "my-clean-project-123";
    assertThat(BigQueryConnection.sanitizeForLog(clean)).isSameInstanceAs(clean);
    assertThat(BigQueryConnection.sanitizeForLog("proj\r\nFORGED\t\u007f"))
        .isEqualTo("proj??FORGED??");

    // SAFE_TO_LOG_PROPERTIES is case-insensitive and strips ASCII control chars (< 0x20, 0x7F)
    assertThat(BigQueryConnection.maskPropertyValue("projectid", "proj\nline2"))
        .isEqualTo("proj?line2");
    assertThat(BigQueryConnection.maskPropertyValue("oauthaccesstoken", "tok\nen"))
        .isEqualTo("*****");

    capturedLogs.clear();
    String baseUrl = "bigquery://https://www.googleapis.com/bigquery/v2:443";
    Properties props = new Properties();
    props.setProperty("ProjectId", "proj\r\nFAKE_LOG_ENTRY");
    props.setProperty("CustomUnknownKey", "secret-val");

    String updated = BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", props);

    assertThat(updated).contains("ProjectId=proj%0D%0AFAKE_LOG_ENTRY");
    assertThat(assertLogContains("Appending ProjectId with value proj??FAKE_LOG_ENTRY to URL"))
        .isTrue();
    assertThat(assertLogContains("Appending CustomUnknownKey with value ***** to URL")).isTrue();
    for (LogRecord rec : capturedLogs) {
      assertThat(rec.getMessage()).doesNotContain("\n");
      assertThat(rec.getMessage()).doesNotContain("\r");
    }

    // Control characters inside property keys are ignored with a warning that does not echo the
    // key.
    capturedLogs.clear();
    Properties controlKeyProperties = new Properties();
    controlKeyProperties.setProperty("Custom\nKey", "secret-val");
    assertThat(
            BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", controlKeyProperties))
        .isEqualTo(baseUrl);
    assertThat(assertLogContains(BigQueryJdbcUrlUtility.IGNORED_PROPERTY_KEY_WARNING)).isTrue();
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
  public void testAppendPropertiesToURL_ignoresInvalidPropertyKeys(String invalidKey) {
    String baseUrl = "bigquery://https://www.googleapis.com/bigquery/v2:443;ProjectId=locked";
    Properties invalidProperties = new Properties();
    invalidProperties.setProperty(invalidKey, "val");

    capturedLogs.clear();
    assertNull(BigQueryJdbcUrlUtility.extractValidPropertyKey(invalidKey));
    assertThat(BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", invalidProperties))
        .isEqualTo(baseUrl);
    assertThat(assertLogContains(BigQueryJdbcUrlUtility.IGNORED_PROPERTY_KEY_WARNING)).isTrue();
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
        () ->
            BigQueryJdbcUrlUtility.appendPropertiesToURL(
                "bigquery://https://www.googleapis.com/bigquery/v2:443",
                "Caller",
                nonStringKeyProperties));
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
    // SAFE_TO_LOG_PROPERTIES (sensitive credentials + internal endpoint-override sub-keys).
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
            BigQueryJdbcUrlUtility.BYOID_CREDENTIAL_SOURCE_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME,
            BigQueryJdbcUrlUtility.STS_ENDPOINT_OVERRIDE_PROPERTY_NAME);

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
}

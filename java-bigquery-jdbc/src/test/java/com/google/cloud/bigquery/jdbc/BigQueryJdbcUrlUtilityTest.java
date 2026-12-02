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
import java.util.Collections;
import java.util.Map;
import java.util.Properties;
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
  }

  @Test
  public void testDataSourceCreateProperties_serializesOverridesAndOmitsUnsetDiagnosticTelemetry() {
    DataSource ds = new DataSource();
    ds.setEndpointOverrides("BIGQUERY=https://override.example.com");
    ds.setPrivateServiceConnect("BIGQUERY=https://psc.example.com");

    Properties props = ds.createProperties();
    assertThat(props.getProperty("EnableDiagnosticTelemetry")).isNull();
    assertThat(props.getProperty("EndpointOverrides"))
        .isEqualTo("BIGQUERY=https://override.example.com");
    assertThat(props.getProperty("PrivateServiceConnectUris"))
        .isEqualTo("BIGQUERY=https://psc.example.com");

    ds.setEnableDiagnosticTelemetry(true);
    assertThat(ds.createProperties().getProperty("EnableDiagnosticTelemetry")).isEqualTo("true");
  }

  @Test
  public void testParseLastUriPropertyWithoutValidation_returnsLastMatchingValue() {
    String uri =
        "bigquery://https://www.googleapis.com/bigquery/v2:443;"
            + "EnableDiagnosticTelemetry=1;universeDomain=googleapis.com;"
            + "enablediagnostictelemetry=0;UNIVERSEDOMAIN=apis-tpczero.goog";

    assertThat(
            BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
                uri, "EnableDiagnosticTelemetry"))
        .isEqualTo("0");
    assertThat(BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(uri, "universeDomain"))
        .isEqualTo("apis-tpczero.goog");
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
    props.setProperty("Custom\nKey", "secret-val");

    String updated = BigQueryJdbcUrlUtility.appendPropertiesToURL(baseUrl, "Caller", props);

    assertThat(updated).contains("ProjectId=proj%0D%0AFAKE_LOG_ENTRY");
    assertThat(assertLogContains("Appending ProjectId with value proj??FAKE_LOG_ENTRY to URL"))
        .isTrue();
    assertThat(assertLogContains("Appending Custom?Key with value ***** to URL")).isTrue();
    for (LogRecord rec : capturedLogs) {
      assertThat(rec.getMessage()).doesNotContain("\n");
      assertThat(rec.getMessage()).doesNotContain("\r");
    }
  }
}

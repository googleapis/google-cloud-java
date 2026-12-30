/*
 * Copyright 2025 Google LLC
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

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryError;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryTestUtils;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.bigquery.jdbc.utils.URIBuilder;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import org.junit.jupiter.api.AfterEach;

public class BigQueryJdbcBaseTest {

  protected static final String CUSTOM_UNIVERSE_DOMAIN = "custom-universe.example.com";

  @AfterEach
  public void resetDiagnosticTelemetry() {
    TelemetryTestUtils.reset();
  }

  // This is a fake pkcs8 key generated specifically for unittests
  protected static final String fake_pkcs8_key =
      "-----BEGIN PRIVATE KEY-----\n"
          + //
          "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAnt6w5AMZBvOecsJ9\n"
          + //
          "4TeVz+GpAtBnTqkxWfxLJykkvb+V/3IhXr5Zw40y47RdoRly/QDFJz3Ac+nmwCSP\n"
          + //
          "8QW3GQIDAQABAkBPmdrd1COFFSnN7F9wKg65QyMQ0uUAR8v/f2cUbwwGuhwdMuGZ\n"
          + //
          "DPwgVZySxFKort7TfPru6NzbACL3EFAl9y9RAiEA7XPq5Tu+LOw4/CZFABykguBV\n"
          + //
          "8rYC+F72+GqkhvlGhZUCIQCrR2/zGIKqJSTKfQhKOteP7cx5dWrumHYNuC5InOGC\n"
          + //
          "dQIgM6bzgcntJHh+LNtmRw/z+UQzbgiJvN1re7426+VtocECIE7ejFxicviqNfDP\n"
          + //
          "9ltIES8Dj152hRDtP589qoJhSy5pAiAJot/kBQD8yFYMU1X02oi+6f8QqXxcHwZX\n"
          + //
          "2wK1Zawz/A==\n"
          + //
          "-----END PRIVATE KEY-----";

  protected static BigQuery getBigQuery(String connectionUrl) {
    try {
      Class<?> bqConnClass = Class.forName("com.google.cloud.bigquery.jdbc.BigQueryConnection");
      Connection conn = DriverManager.getConnection(connectionUrl);
      Object unwrapped = conn.unwrap(bqConnClass);
      if (unwrapped != null) {
        Method method = bqConnClass.getDeclaredMethod("getBigQuery");
        method.setAccessible(true);
        return (BigQuery) method.invoke(unwrapped);
      }
    } catch (Throwable e) {
      // ignore for some set of tests; Proxy/universe-domain tests will fail if it doesn't work.
    }
    return BigQueryOptions.getDefaultInstance().getService();
  }

  protected static URIBuilder getBaseUri() {
    return new URIBuilder(TestUtilities.getBaseConnectionUrl());
  }

  protected static URIBuilder getBaseUri(int authType) {
    return getBaseUri().append("OAuthType", authType);
  }

  protected static URIBuilder getBaseUri(int authType, String projectId) {
    return getBaseUri(authType).append("ProjectId", projectId);
  }

  protected static URIBuilder getUriOAuthServiceAccount() {
    return getBaseUri()
        .append("OAuthType", 0)
        .append("OAuthServiceAcctEmail", "service@account")
        .append("OAuthPvtKey", fake_pkcs8_key);
  }

  protected static URIBuilder getUriOAuthUserAccount() {
    return getBaseUri()
        .append("OAuthType", 1)
        .append("OAuthClientId", "client@id")
        .append("OAuthClientSecret", "client_secret");
  }

  protected static URIBuilder getUriOAuthToken() {
    return getBaseUri().append("OAuthType", 2).append("OAuthAccessToken", "RedactedToken");
  }

  protected static URIBuilder getUriOAuthApplicationDefault() {
    return getBaseUri().append("OAuthType", 3);
  }

  protected static URIBuilder getUriOAuthExternal() {
    return getBaseUri().append("OAuthType", 4).append("OAuthPvtKey", fake_pkcs8_key);
  }

  static JsonObject buildServiceAccountJson(String email, String projectId, String universeDomain) {
    JsonObject json = new JsonObject();
    json.addProperty("type", "service_account");
    json.addProperty("project_id", projectId);
    json.addProperty("private_key_id", "key-id-" + email);
    json.addProperty("private_key", fake_pkcs8_key);
    json.addProperty("client_email", email);
    json.addProperty("client_id", "123456");
    if (universeDomain != null) {
      json.addProperty("universe_domain", universeDomain);
    }
    return json;
  }

  protected static JsonObject serviceAccountJson(String universeDomain) {
    JsonObject saJson = new JsonObject();
    saJson.addProperty("type", "service_account");
    saJson.addProperty("project_id", "test-project");
    saJson.addProperty("private_key_id", "test-key-id");
    saJson.addProperty("private_key", fake_pkcs8_key);
    saJson.addProperty("client_email", "test-sa@test-project.iam.gserviceaccount.com");
    saJson.addProperty("client_id", "123456789");
    saJson.addProperty("token_uri", "https://oauth2." + universeDomain + "/token");
    saJson.addProperty("universe_domain", universeDomain);
    return saJson;
  }

  static void assertSingleQueryProperty(
      BigQueryConnection connection, String expectedKey, String expectedValue) {
    List<ConnectionProperty> queryProperties = connection.getQueryProperties();
    assertEquals(1, queryProperties.size());
    assertEquals(expectedKey, queryProperties.get(0).getKey());
    assertEquals(expectedValue, queryProperties.get(0).getValue());
  }

  static BigQueryError sessionExpiredError(String sessionId) {
    return new BigQueryError(
        "resourcesExceeded",
        null,
        "Session " + sessionId + " has expired and is no longer available.");
  }

  static BigQueryException sessionExpiredException(String sessionId) {
    BigQueryError error = sessionExpiredError(sessionId);
    return new BigQueryException(400, error.getMessage(), error);
  }
}

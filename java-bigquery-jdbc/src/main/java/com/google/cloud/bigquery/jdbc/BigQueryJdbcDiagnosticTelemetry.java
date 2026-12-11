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

import com.google.auth.Credentials;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import java.io.IOException;

/**
 * Coordinates Clearcut diagnostic telemetry eligibility and lifecycle transitions for BigQuery JDBC
 * connections.
 */
final class BigQueryJdbcDiagnosticTelemetry {

  private BigQueryJdbcDiagnosticTelemetry() {}

  /**
   * Initializes Clearcut diagnostic telemetry for an eligible connection, or permanently disables
   * it if the connection opts out or targets a non-default universe or endpoint override.
   */
  static void initializeOrDisable(DataSource ds, Credentials credentials) {
    if (TelemetryManager.isGloballyDisabled()) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          if (isSuppressed(ds, credentials)) {
            TelemetryManager.disableGlobally("non-default universe or endpoint override");
            return;
          }
          if (isComputeEngineBacked(credentials)) {
            TelemetryManager.registerDeferredUniverseCheck(
                () -> checkDeferredCredentialUniverseAllowed(credentials));
          }
          TelemetryManager.initializeForConnection(ds.getEnableDiagnosticTelemetry());
        });
  }

  /**
   * Enforces suppression and opt-out rules on failed {@link BigQueryDriver#connect} calls and
   * records a failed connection attempt when diagnostic telemetry is eligible.
   */
  static void recordFailedConnection(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides,
      DataSource resolvedDataSource,
      AuthenticationType authType,
      Throwable failure) {
    if (TelemetryManager.isGloballyDisabled()) {
      return;
    }
    if (resolvedDataSource == null
        && parsedUrl == null
        && propertiesOverrides == null
        && dataSourceOverrides == null) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          TelemetryManager manager =
              resolvedDataSource != null
                  ? initializeOrDisableForFailedDataSource(resolvedDataSource)
                  : initializeOrDisableFromPreConnect(
                      parsedUrl, propertiesOverrides, dataSourceOverrides);
          if (manager != null) {
            TelemetryManager.recordConnectionAttempt(
                Status.STATUS_ERROR, TelemetryManager.extractErrorCode(failure), authType);
          }
        });
  }

  private static TelemetryManager initializeOrDisableForFailedDataSource(DataSource ds) {
    if (isSuppressed(ds, null)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return null;
    }
    return TelemetryManager.initializeForConnection(ds.getEnableDiagnosticTelemetry());
  }

  private static TelemetryManager initializeOrDisableFromPreConnect(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides) {
    if (isSuppressedFromPreConnect(parsedUrl, propertiesOverrides, dataSourceOverrides)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return null;
    }
    Boolean explicitEnabled =
        resolvePreConnectExplicitEnabled(parsedUrl, propertiesOverrides, dataSourceOverrides);
    if (propertiesOverrides != null && propertiesOverrides.hasUninspectedProperties) {
      // Honor opt-out from inspected sources or global overrides, but fail closed without
      // initializing a transport when caller Properties could not be fully scanned.
      TelemetryManager.checkEnabledOrDisable(explicitEnabled);
      return null;
    }
    return TelemetryManager.initializeForConnection(explicitEnabled);
  }

  private static Boolean resolvePreConnectExplicitEnabled(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides) {
    if (parsedUrl != null
        && parsedUrl.hasInvalidPercentEncodedProperty(
            BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME)) {
      return Boolean.FALSE;
    }

    Boolean explicitEnabled =
        dataSourceOverrides != null
            ? dataSourceOverrides.getConfiguredEnableDiagnosticTelemetry()
            : null;
    if (Boolean.FALSE.equals(explicitEnabled)) {
      return Boolean.FALSE;
    }

    String propRaw =
        propertiesOverrides != null
            ? propertiesOverrides.canonicalProperties.get(
                BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME)
            : null;
    String urlRaw =
        parsedUrl != null
            ? parsedUrl.getPreConnectProperty(
                BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME)
            : null;

    for (String rawValue : new String[] {propRaw, urlRaw}) {
      if (!isNonBlank(rawValue)) {
        continue;
      }
      Boolean parsed = parseStrictBoolean(rawValue);
      if (parsed == null || !parsed) {
        return Boolean.FALSE;
      }
      explicitEnabled = Boolean.TRUE;
    }
    return explicitEnabled;
  }

  private static Boolean parseStrictBoolean(String rawValue) {
    String trimmed = rawValue.trim();
    if ("true".equalsIgnoreCase(trimmed) || "1".equals(trimmed)) {
      return Boolean.TRUE;
    }
    if ("false".equalsIgnoreCase(trimmed) || "0".equals(trimmed)) {
      return Boolean.FALSE;
    }
    return null;
  }

  static boolean isSuppressed(DataSource ds, Credentials credentials) {
    if (isNonBlank(ds.getEndpointOverrides()) || isNonBlank(ds.getPrivateServiceConnect())) {
      return true;
    }
    if (isNonDefaultUniverse(ds.resolveUniverseDomain())) {
      return true;
    }
    return isNonDefaultCredentialUniverse(credentials);
  }

  private static boolean isSuppressedFromPreConnect(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides) {
    if (parsedUrl != null
        && (parsedUrl.hasInvalidPercentEncodedProperty(
                BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME)
            || parsedUrl.hasInvalidPercentEncodedProperty(
                BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME)
            || parsedUrl.hasInvalidPercentEncodedProperty(
                BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME))) {
      return true;
    }

    if (hasPreConnectProperty(
            BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME,
            dataSourceOverrides != null ? dataSourceOverrides.getEndpointOverrides() : null,
            propertiesOverrides,
            parsedUrl)
        || hasPreConnectProperty(
            BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME,
            dataSourceOverrides != null ? dataSourceOverrides.getPrivateServiceConnect() : null,
            propertiesOverrides,
            parsedUrl)) {
      return true;
    }

    String rawUniverse =
        resolvePreConnectValue(
            BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME,
            dataSourceOverrides != null ? dataSourceOverrides.getUniverseDomain() : null,
            propertiesOverrides,
            parsedUrl);
    String explicitUniverse = BigQueryJdbcUrlUtility.normalizeUniverseDomain(rawUniverse);
    String resolvedUniverse =
        explicitUniverse != null ? explicitUniverse : BigQueryJdbcUrlUtility.getEnvUniverseDomain();
    return isNonDefaultUniverse(resolvedUniverse);
  }

  private static boolean hasPreConnectProperty(
      String canonicalPropertyName,
      String dataSourceOverrideValue,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl) {
    if (isNonBlank(dataSourceOverrideValue)) {
      return true;
    }
    if (propertiesOverrides != null
        && isNonBlank(propertiesOverrides.canonicalProperties.get(canonicalPropertyName))) {
      return true;
    }
    return parsedUrl != null && isNonBlank(parsedUrl.getPreConnectProperty(canonicalPropertyName));
  }

  private static String resolvePreConnectValue(
      String canonicalPropertyName,
      String dataSourceOverrideValue,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl) {
    if (isNonBlank(dataSourceOverrideValue)) {
      return dataSourceOverrideValue;
    }
    if (propertiesOverrides != null
        && isNonBlank(propertiesOverrides.canonicalProperties.get(canonicalPropertyName))) {
      return propertiesOverrides.canonicalProperties.get(canonicalPropertyName);
    }
    return parsedUrl != null ? parsedUrl.getPreConnectProperty(canonicalPropertyName) : null;
  }

  static boolean isNonDefaultCredentialUniverse(Credentials credentials) {
    if (credentials == null || isComputeEngineBacked(credentials)) {
      return false;
    }
    try {
      return isNonDefaultUniverse(credentials.getUniverseDomain());
    } catch (IOException e) {
      return true;
    }
  }

  private static Boolean checkDeferredCredentialUniverseAllowed(Credentials credentials) {
    try {
      return !isNonDefaultUniverse(credentials.getUniverseDomain());
    } catch (IOException e) {
      return null;
    }
  }

  private static boolean isComputeEngineBacked(Credentials credentials) {
    Credentials current = credentials;
    while (current instanceof ImpersonatedCredentials) {
      current = ((ImpersonatedCredentials) current).getSourceCredentials();
    }
    return current instanceof ComputeEngineCredentials;
  }

  private static boolean isNonDefaultUniverse(String universeDomain) {
    if (!isNonBlank(universeDomain)) {
      return false;
    }
    return !BigQueryJdbcUrlUtility.DEFAULT_UNIVERSE_DOMAIN_VALUE.equalsIgnoreCase(
        universeDomain.trim());
  }

  private static boolean isNonBlank(String value) {
    return value != null && !value.trim().isEmpty();
  }
}

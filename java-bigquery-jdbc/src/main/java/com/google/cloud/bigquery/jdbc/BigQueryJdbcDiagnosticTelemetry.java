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

import com.google.api.client.http.HttpTransport;
import com.google.auth.Credentials;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Coordinates Clearcut diagnostic telemetry eligibility, transport-profile isolation, and lifecycle
 * transitions for BigQuery JDBC connections.
 */
final class BigQueryJdbcDiagnosticTelemetry {

  private static final String[] PRE_CONNECT_TRANSPORT_PROPERTY_NAMES = {
    BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROPERTY_NAME
  };

  private BigQueryJdbcDiagnosticTelemetry() {}

  /**
   * Immediately enforces suppression and opt-out rules once credentials resolve without locking in
   * an established transport profile, so post-credential constructor failures still fail closed for
   * non-default credential universes without triggering transport-profile conflicts.
   */
  static void disableIfSuppressedOrOptedOut(DataSource ds, Credentials credentials) {
    if (TelemetryManager.isGloballyDisabled()) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          if (disableIfSuppressed(ds, credentials)) {
            return;
          }
          registerDeferredCheckIfNeeded(credentials);
          TelemetryManager.checkEnabledOrDisable(ds.getEnableDiagnosticTelemetry());
        });
  }

  /**
   * Initializes Clearcut diagnostic telemetry with the connection's proxy and SSL TrustStore
   * settings, or permanently disables it if the connection opts out, targets a non-default universe
   * or endpoint override, or conflicts with an established transport profile.
   */
  static void initializeOrDisable(
      DataSource ds, Map<String, String> proxyProperties, Credentials credentials) {
    if (TelemetryManager.isGloballyDisabled()) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          if (disableIfSuppressed(ds, credentials)) {
            return;
          }
          registerDeferredCheckIfNeeded(credentials);
          String profileKey =
              computeTransportProfileKey(
                  proxyProperties,
                  ds.getSSLTrustStorePath(),
                  ds.getSSLTrustStorePassword(),
                  ds.getSSLTrustStoreType(),
                  ds.getSSLTrustStoreProvider());
          TelemetryManager.initializeForConnection(
              ds.getEnableDiagnosticTelemetry(),
              profileKey,
              createTransportSupplier(profileKey, proxyProperties, ds));
        });
  }

  private static boolean disableIfSuppressed(DataSource ds, Credentials credentials) {
    if (isSuppressed(ds, credentials)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return true;
    }
    return false;
  }

  private static void registerDeferredCheckIfNeeded(Credentials credentials) {
    if (isComputeEngineBacked(credentials)) {
      TelemetryManager.registerDeferredUniverseCheck(
          () -> checkDeferredCredentialUniverseAllowed(credentials));
    }
  }

  private static Boolean checkDeferredCredentialUniverseAllowed(Credentials credentials) {
    try {
      return !isNonDefaultUniverse(credentials.getUniverseDomain());
    } catch (IOException e) {
      return null;
    }
  }

  /**
   * Enforces suppression and opt-out rules on failed {@link BigQueryDriver#connect} calls and
   * records a failed connection attempt when diagnostic telemetry is eligible and has a valid,
   * non-conflicting transport profile.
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
                  ? getOrDisableForFailedDataSource(resolvedDataSource)
                  : getOrDisableFromPreConnect(parsedUrl, propertiesOverrides, dataSourceOverrides);
          if (manager != null) {
            TelemetryManager.recordConnectionAttempt(
                Status.STATUS_ERROR, TelemetryManager.extractErrorCode(failure), authType);
          }
        });
  }

  private static TelemetryManager getOrDisableForFailedDataSource(DataSource ds) {
    if (disableIfSuppressed(ds, null)) {
      return null;
    }
    Boolean explicitEnabled = ds.getEnableDiagnosticTelemetry();
    if (!TelemetryManager.checkEnabledOrDisable(explicitEnabled)) {
      return null;
    }
    Optional<Map<String, String>> maybeProxyProperties =
        BigQueryJdbcProxyUtility.tryParseProxyProperties(ds);
    if (!maybeProxyProperties.isPresent()) {
      return null;
    }
    Map<String, String> proxyProperties = maybeProxyProperties.get();
    String profileKey =
        computeTransportProfileKey(
            proxyProperties,
            ds.getSSLTrustStorePath(),
            ds.getSSLTrustStorePassword(),
            ds.getSSLTrustStoreType(),
            ds.getSSLTrustStoreProvider());
    return TelemetryManager.getForFailedConnection(
        explicitEnabled, profileKey, createTransportSupplier(profileKey, proxyProperties, ds));
  }

  private static TelemetryManager getOrDisableFromPreConnect(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides) {
    if (isSuppressedFromPreConnect(parsedUrl, propertiesOverrides, dataSourceOverrides)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return null;
    }
    Boolean explicitEnabled =
        resolvePreConnectExplicitEnabled(parsedUrl, propertiesOverrides, dataSourceOverrides);
    if (!TelemetryManager.checkEnabledOrDisable(explicitEnabled)) {
      return null;
    }
    if ((propertiesOverrides != null && propertiesOverrides.hasUninspectedProperties)
        || hasPreConnectProxyOrTrustStore(parsedUrl, propertiesOverrides, dataSourceOverrides)) {
      return null;
    }
    return TelemetryManager.getForFailedConnection(explicitEnabled, null, null);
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

  private static Supplier<HttpTransport> createTransportSupplier(
      String profileKey, Map<String, String> proxyProperties, DataSource ds) {
    if (profileKey == null) {
      return null;
    }
    return () ->
        BigQueryJdbcProxyUtility.createCustomHttpTransport(
            proxyProperties,
            ds.getSSLTrustStorePath(),
            ds.getSSLTrustStorePassword(),
            ds.getSSLTrustStoreType(),
            ds.getSSLTrustStoreProvider(),
            BigQueryJdbcDiagnosticTelemetry.class.getName());
  }

  private static boolean hasPreConnectProxyOrTrustStore(
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl,
      BigQueryDriver.ValidatedConnectionProperties propertiesOverrides,
      DataSource dataSourceOverrides) {
    if (dataSourceOverrides != null
        && (isNonBlank(dataSourceOverrides.getProxyHost())
            || isNonBlank(dataSourceOverrides.getProxyPort())
            || isNonBlank(dataSourceOverrides.getProxyUid())
            || isNonBlank(dataSourceOverrides.getProxyPwd())
            || isNonBlank(dataSourceOverrides.getSSLTrustStorePath()))) {
      return true;
    }
    for (String property : PRE_CONNECT_TRANSPORT_PROPERTY_NAMES) {
      if (parsedUrl != null
          && (parsedUrl.hasInvalidPercentEncodedProperty(property)
              || parsedUrl.getPreConnectProperty(property) != null)) {
        return true;
      }
      if (propertiesOverrides != null
          && propertiesOverrides.canonicalProperties.get(property) != null) {
        return true;
      }
    }
    return false;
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

  static String computeTransportProfileKey(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider) {
    boolean hasProxy = BigQueryJdbcProxyUtility.hasProxy(proxyProperties);
    boolean hasSsl = sslTrustStorePath != null;
    if (!hasProxy && !hasSsl) {
      return null;
    }
    String normalizedHost =
        hasProxy
            ? BigQueryJdbcProxyUtility.normalizeProxyHost(
                proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME))
            : null;
    String normalizedPort =
        hasProxy
            ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME).trim()
            : null;
    String normalizedTrustStorePath =
        hasSsl ? BigQueryJdbcProxyUtility.normalizeTrustStorePath(sslTrustStorePath) : null;
    String normalizedTrustStoreType =
        hasSsl ? BigQueryJdbcProxyUtility.normalizeTrustStoreType(sslTrustStoreType) : null;
    String normalizedTrustStoreProvider =
        hasSsl ? BigQueryJdbcProxyUtility.normalizeTrustStoreProvider(sslTrustStoreProvider) : null;

    Hasher hasher = Hashing.sha256().newHasher();
    putLengthPrefixed(hasher, normalizedHost);
    putLengthPrefixed(hasher, normalizedPort);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME) : null);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME) : null);
    putLengthPrefixed(hasher, normalizedTrustStorePath);
    putLengthPrefixed(hasher, hasSsl ? sslTrustStorePassword : null);
    putLengthPrefixed(hasher, normalizedTrustStoreType);
    putLengthPrefixed(hasher, normalizedTrustStoreProvider);
    return hasher.hash().toString();
  }

  private static void putLengthPrefixed(Hasher hasher, String value) {
    if (value == null) {
      hasher.putInt(-1);
      return;
    }
    byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
    hasher.putInt(valueBytes.length);
    hasher.putBytes(valueBytes);
  }
}

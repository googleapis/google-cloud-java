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
import java.security.KeyStore;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Coordinates Clearcut diagnostic telemetry eligibility, transport-profile isolation, and lifecycle
 * transitions for BigQuery JDBC connections.
 */
final class BigQueryJdbcDiagnosticTelemetry {

  private static final String[] RAW_TRANSPORT_PROPERTY_NAMES = {
    BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME,
    BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROPERTY_NAME
  };

  private BigQueryJdbcDiagnosticTelemetry() {}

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
          if (isSuppressed(ds, credentials)) {
            TelemetryManager.disableGlobally("non-default universe or endpoint override");
            return;
          }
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

  /**
   * Enforces suppression and opt-out rules on failed {@link BigQueryDriver#connect} calls and
   * records a failed connection attempt when diagnostic telemetry is eligible and transport
   * configuration is valid.
   */
  static void recordFailedConnection(
      String connectionUri, DataSource ds, AuthenticationType authType, Throwable failure) {
    if (connectionUri == null || TelemetryManager.isGloballyDisabled()) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          TelemetryManager manager =
              ds != null
                  ? getOrDisableForFailedDataSource(ds)
                  : getOrDisableFromRawUri(connectionUri);
          if (manager != null) {
            TelemetryManager.recordConnectionAttempt(
                Status.STATUS_ERROR, TelemetryManager.extractErrorCode(failure), authType);
          }
        });
  }

  private static TelemetryManager getOrDisableForFailedDataSource(DataSource ds) {
    if (isSuppressed(ds, null)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return null;
    }
    Boolean explicitEnabled = ds.getEnableDiagnosticTelemetry();
    if (!explicitEnabled) {
      TelemetryManager.disableGlobally("opt-out configuration");
      return null;
    }
    Optional<Map<String, String>> parsedProxy =
        BigQueryJdbcProxyUtility.tryParseProxyProperties(ds);
    if (!parsedProxy.isPresent()) {
      return null;
    }
    Map<String, String> proxyProperties = parsedProxy.get();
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

  private static TelemetryManager getOrDisableFromRawUri(String connectionUri) {
    if (isSuppressedFromRawUri(connectionUri)) {
      TelemetryManager.disableGlobally("non-default universe or endpoint override");
      return null;
    }
    String rawEnable;
    try {
      rawEnable =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME);
    } catch (RuntimeException e) {
      TelemetryManager.disableGlobally("malformed EnableDiagnosticTelemetry value");
      return null;
    }
    Boolean explicitEnabled = null;
    if (rawEnable != null && !rawEnable.trim().isEmpty()) {
      explicitEnabled = parseStrictBoolean(rawEnable);
      if (explicitEnabled == null) {
        TelemetryManager.disableGlobally("invalid EnableDiagnosticTelemetry value");
        return null;
      }
      if (!explicitEnabled) {
        TelemetryManager.disableGlobally("opt-out configuration");
        return null;
      }
    }
    if (hasRawProxyOrTrustStore(connectionUri)) {
      return null;
    }
    return TelemetryManager.getForFailedConnection(explicitEnabled, null, null);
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

  private static boolean hasRawProxyOrTrustStore(String connectionUri) {
    try {
      for (String property : RAW_TRANSPORT_PROPERTY_NAMES) {
        if (BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(connectionUri, property)
            != null) {
          return true;
        }
      }
      return false;
    } catch (RuntimeException e) {
      return true;
    }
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

  private static boolean isSuppressedFromRawUri(String connectionUri) {
    try {
      String endpointOverrides =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME);
      if (isNonBlank(endpointOverrides)) {
        return true;
      }
      String privateServiceConnect =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME);
      if (isNonBlank(privateServiceConnect)) {
        return true;
      }
      String rawUniverse =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME);
      String explicitUniverse = BigQueryJdbcUrlUtility.normalizeUniverseDomain(rawUniverse);
      String resolvedUniverse =
          explicitUniverse != null
              ? explicitUniverse
              : BigQueryJdbcUrlUtility.getEnvUniverseDomain();
      return isNonDefaultUniverse(resolvedUniverse);
    } catch (RuntimeException e) {
      return true;
    }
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

  private static String normalizeBlankToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  static String computeTransportProfileKey(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider) {
    boolean hasProxy = proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME);
    boolean hasSsl = sslTrustStorePath != null;
    if (!hasProxy && !hasSsl) {
      return null;
    }
    String normalizedHost =
        hasProxy
            ? proxyProperties
                .get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME)
                .trim()
                .toLowerCase(Locale.ROOT)
            : null;
    String normalizedPort =
        hasProxy
            ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME).trim()
            : null;
    String normalizedTrustStoreType = null;
    String normalizedTrustStoreProvider = null;
    if (hasSsl) {
      String explicitType = normalizeBlankToNull(sslTrustStoreType);
      normalizedTrustStoreType = explicitType != null ? explicitType : KeyStore.getDefaultType();
      normalizedTrustStoreProvider = normalizeBlankToNull(sslTrustStoreProvider);
    }

    Hasher hasher = Hashing.sha256().newHasher();
    putLengthPrefixed(hasher, normalizedHost);
    putLengthPrefixed(hasher, normalizedPort);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME) : null);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME) : null);
    putLengthPrefixed(hasher, sslTrustStorePath);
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

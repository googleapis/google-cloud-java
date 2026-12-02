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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * Coordinates Clearcut diagnostic telemetry eligibility, transport-profile isolation, and lifecycle
 * transitions for BigQuery JDBC connections.
 */
final class BigQueryJdbcDiagnosticTelemetry {
  private static final Pattern VALID_PORT_PATTERN =
      Pattern.compile(BigQueryJdbcProxyUtility.validPortRegex);

  private BigQueryJdbcDiagnosticTelemetry() {}

  /**
   * Initializes Clearcut diagnostic telemetry with the connection's proxy and SSL TrustStore
   * settings, or permanently disables it if the connection opts out, targets a non-default universe
   * or endpoint override, or conflicts with an active transport profile.
   */
  static void initializeOrDisable(
      DataSource ds, Map<String, String> proxyProperties, Credentials credentials) {
    if (TelemetryManager.isGloballyDisabled()) {
      return;
    }
    TelemetryManager.runSafely(
        () -> {
          if (isSuppressed(ds, credentials)) {
            TelemetryManager.disableGlobally();
            return;
          }
          initializeWithTransport(
              buildEnableProperties(ds.getEnableDiagnosticTelemetry()),
              proxyProperties,
              ds.getSSLTrustStorePath(),
              ds.getSSLTrustStorePassword(),
              ds.getSSLTrustStoreType(),
              ds.getSSLTrustStoreProvider());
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
                  ? initializeOrDisableForFailedDataSource(ds)
                  : initializeOrDisableFromRawUri(connectionUri);
          if (manager != null) {
            TelemetryManager.recordConnectionAttempt(
                Status.STATUS_ERROR, TelemetryManager.extractErrorCode(failure), authType);
          }
        });
  }

  private static TelemetryManager initializeOrDisableForFailedDataSource(DataSource ds) {
    if (isSuppressed(ds, null)) {
      TelemetryManager.disableGlobally();
      return null;
    }
    Properties enableProps = buildEnableProperties(ds.getEnableDiagnosticTelemetry());
    if (!TelemetryManager.isConfigEnabled(enableProps)) {
      TelemetryManager.disableGlobally();
      return null;
    }
    Optional<Map<String, String>> parsedProxy = tryParseProxyPropertiesSilently(ds);
    if (!parsedProxy.isPresent()) {
      return null;
    }
    return initializeWithTransport(
        enableProps,
        parsedProxy.get(),
        ds.getSSLTrustStorePath(),
        ds.getSSLTrustStorePassword(),
        ds.getSSLTrustStoreType(),
        ds.getSSLTrustStoreProvider());
  }

  private static TelemetryManager initializeOrDisableFromRawUri(String connectionUri) {
    if (isSuppressedFromRawUri(connectionUri)) {
      TelemetryManager.disableGlobally();
      return null;
    }
    Properties enableProps = new Properties();
    try {
      String rawEnable =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME);
      if (rawEnable != null && !rawEnable.isEmpty()) {
        enableProps.setProperty(
            BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME, rawEnable);
      }
    } catch (RuntimeException e) {
      TelemetryManager.disableGlobally();
      return null;
    }
    if (!TelemetryManager.isConfigEnabled(enableProps)) {
      TelemetryManager.disableGlobally();
      return null;
    }
    Optional<Map<String, String>> parsedProxy = tryParseProxyPropertiesFromRawUri(connectionUri);
    if (!parsedProxy.isPresent()) {
      return null;
    }
    Optional<TrustStoreSettings> parsedSsl = tryParseTrustStoreFromRawUri(connectionUri);
    if (!parsedSsl.isPresent()) {
      return null;
    }
    TrustStoreSettings ssl = parsedSsl.get();
    return initializeWithTransport(
        enableProps, parsedProxy.get(), ssl.path, ssl.password, ssl.type, ssl.provider);
  }

  private static TelemetryManager initializeWithTransport(
      Properties enableProps,
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider) {
    String profileKey =
        computeTransportProfileKey(
            proxyProperties,
            sslTrustStorePath,
            sslTrustStorePassword,
            sslTrustStoreType,
            sslTrustStoreProvider);
    return TelemetryManager.getInstance(
        enableProps,
        profileKey,
        () ->
            createClearcutHttpTransport(
                proxyProperties,
                sslTrustStorePath,
                sslTrustStorePassword,
                sslTrustStoreType,
                sslTrustStoreProvider),
        profileKey != null);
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

  private static Properties buildEnableProperties(boolean enabled) {
    Properties props = new Properties();
    props.setProperty(
        BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME, String.valueOf(enabled));
    return props;
  }

  /**
   * Validates and extracts proxy properties without emitting duplicate {@code SEVERE} logs. Returns
   * {@link Optional#empty()} when the proxy configuration is incomplete or malformed.
   */
  static Optional<Map<String, String>> tryParseProxyPropertiesSilently(DataSource ds) {
    return tryParseProxyPropertiesSilently(
        ds.getProxyHost(), ds.getProxyPort(), ds.getProxyUid(), ds.getProxyPwd());
  }

  private static Optional<Map<String, String>> tryParseProxyPropertiesFromRawUri(
      String connectionUri) {
    try {
      String proxyHost =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME);
      String proxyPort =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME);
      String proxyUid =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME);
      String proxyPwd =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME);
      return tryParseProxyPropertiesSilently(proxyHost, proxyPort, proxyUid, proxyPwd);
    } catch (RuntimeException e) {
      return Optional.empty();
    }
  }

  private static Optional<Map<String, String>> tryParseProxyPropertiesSilently(
      String proxyHost, String proxyPort, String proxyUid, String proxyPwd) {
    if (proxyHost == null && proxyPort == null && proxyUid == null && proxyPwd == null) {
      return Optional.of(Collections.emptyMap());
    }
    if (proxyHost == null || proxyHost.trim().isEmpty() || proxyPort == null) {
      return Optional.empty();
    }
    if (!VALID_PORT_PATTERN.matcher(proxyPort).find()) {
      return Optional.empty();
    }
    if ((proxyUid == null) != (proxyPwd == null)) {
      return Optional.empty();
    }
    Map<String, String> map = new HashMap<>();
    map.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, proxyHost);
    map.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, proxyPort);
    if (proxyUid != null) {
      map.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, proxyUid);
      map.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, proxyPwd);
    }
    return Optional.of(map);
  }

  private static Optional<TrustStoreSettings> tryParseTrustStoreFromRawUri(String connectionUri) {
    try {
      String path =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROPERTY_NAME);
      String password =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PWD_PROPERTY_NAME);
      String type =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.SSL_TRUST_STORE_TYPE_PROPERTY_NAME);
      String provider =
          BigQueryJdbcUrlUtility.parseLastUriPropertyWithoutValidation(
              connectionUri, BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROVIDER_PROPERTY_NAME);
      return Optional.of(new TrustStoreSettings(path, password, type, provider));
    } catch (RuntimeException e) {
      return Optional.empty();
    }
  }

  private static HttpTransport createClearcutHttpTransport(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider) {
    return BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties,
            sslTrustStorePath,
            sslTrustStorePassword,
            sslTrustStoreType,
            sslTrustStoreProvider,
            null,
            null,
            BigQueryJdbcDiagnosticTelemetry.class.getName())
        .getHttpTransportFactory()
        .create();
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
    boolean hasProxy = proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME);
    boolean hasSsl = sslTrustStorePath != null;
    if (!hasProxy && !hasSsl) {
      return null;
    }
    Hasher hasher = Hashing.sha256().newHasher();
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME) : null);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME) : null);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME) : null);
    putLengthPrefixed(
        hasher,
        hasProxy ? proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME) : null);
    putLengthPrefixed(hasher, sslTrustStorePath);
    putLengthPrefixed(hasher, hasSsl ? sslTrustStorePassword : null);
    putLengthPrefixed(hasher, hasSsl ? sslTrustStoreType : null);
    putLengthPrefixed(hasher, hasSsl ? sslTrustStoreProvider : null);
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

  private static final class TrustStoreSettings {
    final String path;
    final String password;
    final String type;
    final String provider;

    TrustStoreSettings(String path, String password, String type, String provider) {
      this.path = path;
      this.password = password;
      this.type = type;
      this.provider = provider;
    }
  }
}

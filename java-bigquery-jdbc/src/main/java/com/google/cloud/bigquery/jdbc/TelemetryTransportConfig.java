/*
 * Copyright 2026 Google LLC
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

import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.ExternalAccountCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.common.annotations.VisibleForTesting;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Immutable connection-level transport, credential, and universe-domain settings shared by
 * OpenTelemetry trace export and direct Cloud Logging export.
 */
final class TelemetryTransportConfig {

  static final String CLOUD_PLATFORM_SCOPE = "https://www.googleapis.com/auth/cloud-platform";
  static final String OTLP_HOST_PREFIX = "telemetry.";
  private static final int MAX_UNIVERSE_DOMAIN_LENGTH = 253 - OTLP_HOST_PREFIX.length();
  private static final Pattern VALID_UNIVERSE_DOMAIN_PATTERN =
      Pattern.compile(
          "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?"
              + "(\\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+$");

  final String projectId;
  final String telemetryCredentials;
  final Credentials fallbackCredentials;
  final String universeDomain;
  final Map<String, String> authProperties;
  final Map<String, String> overrideProperties;
  final Map<String, String> proxyProperties;
  final String sslTrustStorePath;
  final String sslTrustStorePassword;
  final String sslTrustStoreType;
  final String sslTrustStoreProvider;
  final HttpTransportFactory httpTransportFactory;
  final TransportChannelProvider transportChannelProvider;
  final String otlpEndpointOverride;
  private final Supplier<String> defaultProjectIdSupplier;

  private TelemetryTransportConfig(Builder builder) {
    this.projectId = normalizeProjectId(builder.projectId);
    this.telemetryCredentials = builder.telemetryCredentials;
    this.fallbackCredentials = builder.fallbackCredentials;
    this.universeDomain = builder.universeDomain;
    this.authProperties = copyUnmodifiable(builder.authProperties);
    this.overrideProperties = copyUnmodifiable(builder.overrideProperties);
    this.proxyProperties = copyUnmodifiable(builder.proxyProperties);
    this.sslTrustStorePath = builder.sslTrustStorePath;
    this.sslTrustStorePassword = builder.sslTrustStorePassword;
    this.sslTrustStoreType = builder.sslTrustStoreType;
    this.sslTrustStoreProvider = builder.sslTrustStoreProvider;
    this.httpTransportFactory = builder.httpTransportFactory;
    this.transportChannelProvider = builder.transportChannelProvider;
    this.otlpEndpointOverride = builder.otlpEndpointOverride;
    this.defaultProjectIdSupplier = builder.defaultProjectIdSupplier;
  }

  private static String normalizeProjectId(String projectId) {
    if (projectId == null) {
      return null;
    }
    String trimmed = projectId.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  private static Map<String, String> copyUnmodifiable(Map<String, String> source) {
    if (source.isEmpty()) {
      return Collections.emptyMap();
    }
    return Collections.unmodifiableMap(new HashMap<>(source));
  }

  static Builder builder() {
    return new Builder();
  }

  boolean hasProxy() {
    return BigQueryJdbcProxyUtility.hasProxy(proxyProperties);
  }

  boolean hasProxyAuth() {
    return BigQueryJdbcProxyUtility.hasProxyAuth(proxyProperties);
  }

  boolean hasSslTrustStore() {
    return sslTrustStorePath != null;
  }

  String targetUniverseDomain() throws BigQueryJdbcException {
    return resolveTargetUniverseDomain(validateNormalizedUniverseDomain(universeDomain));
  }

  Credentials resolveCredentials(String requiredScope) throws BigQueryJdbcException {
    String targetUniverseDomain = targetUniverseDomain();
    Credentials credentials =
        telemetryCredentials != null
            ? resolveCredentialsFromString(
                telemetryCredentials, overrideProperties, httpTransportFactory)
            : fallbackCredentials;

    validateCredentialsUniverseDomain(credentials, targetUniverseDomain);
    return ensureTelemetryScope(credentials, requiredScope);
  }

  String resolveProjectId(Credentials credentials) {
    return resolveProjectId(credentials, defaultProjectIdSupplier);
  }

  @VisibleForTesting
  String resolveProjectId(Credentials credentials, Supplier<String> defaultProjectIdSupplier) {
    if (projectId != null) {
      return projectId;
    }
    if (credentials instanceof ServiceAccountCredentials) {
      String saProjectId =
          normalizeProjectId(((ServiceAccountCredentials) credentials).getProjectId());
      if (saProjectId != null) {
        return saProjectId;
      }
    }
    return normalizeProjectId(defaultProjectIdSupplier.get());
  }

  static String validateNormalizedUniverseDomain(String universeDomain)
      throws BigQueryJdbcException {
    String normalized = BigQueryJdbcUrlUtility.normalizeUniverseDomain(universeDomain);
    if (normalized == null) {
      return null;
    }
    String lowercased = normalized.toLowerCase(Locale.ROOT);
    if (lowercased.length() > MAX_UNIVERSE_DOMAIN_LENGTH
        || !VALID_UNIVERSE_DOMAIN_PATTERN.matcher(lowercased).matches()) {
      throw new BigQueryJdbcException("Invalid universeDomain: " + lowercased);
    }
    return lowercased;
  }

  private static String resolveTargetUniverseDomain(String validatedUniverse) {
    return validatedUniverse != null
        ? validatedUniverse
        : BigQueryJdbcUrlUtility.DEFAULT_UNIVERSE_DOMAIN_VALUE;
  }

  @VisibleForTesting
  static Credentials resolveCredentialsFromString(
      String credsString,
      Map<String, String> overrideProperties,
      HttpTransportFactory httpTransportFactory)
      throws BigQueryJdbcException {
    Map<String, String> authProperties = new HashMap<>();
    authProperties.put(
        BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME,
        BigQueryJdbcOAuthUtility.AuthType.GOOGLE_SERVICE_ACCOUNT.name());

    if (!BigQueryJdbcOAuthUtility.isFileExists(credsString)) {
      authProperties.put(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PROPERTY_NAME, credsString);
    } else {
      authProperties.put(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PATH_PROPERTY_NAME, credsString);
    }

    try {
      return BigQueryJdbcOAuthUtility.getCredentials(
          authProperties,
          overrideProperties,
          false,
          httpTransportFactory,
          TelemetryTransportConfig.class.getName());
    } catch (RuntimeException e) {
      throw new BigQueryJdbcException("Failed to resolve telemetry credentials", e);
    }
  }

  static Credentials ensureTelemetryScope(Credentials credentials, String requiredScope) {
    if (!(credentials instanceof GoogleCredentials)
        || credentials instanceof ComputeEngineCredentials) {
      return credentials;
    }
    GoogleCredentials googleCredentials = (GoogleCredentials) credentials;
    if (googleCredentials.createScopedRequired()) {
      return googleCredentials.createScoped(Collections.singletonList(requiredScope));
    }
    if (credentials instanceof ServiceAccountCredentials) {
      Collection<String> scopes = ((ServiceAccountCredentials) credentials).getScopes();
      if (!scopes.contains(requiredScope) && !scopes.contains(CLOUD_PLATFORM_SCOPE)) {
        return googleCredentials.createScoped(Collections.singletonList(requiredScope));
      }
      return credentials;
    }
    if (credentials instanceof ExternalAccountCredentials) {
      Collection<String> scopes = ((ExternalAccountCredentials) credentials).getScopes();
      if (scopes == null
          || (!scopes.contains(requiredScope) && !scopes.contains(CLOUD_PLATFORM_SCOPE))) {
        return googleCredentials.createScoped(Collections.singletonList(requiredScope));
      }
      return credentials;
    }
    if (credentials instanceof ImpersonatedCredentials) {
      Collection<String> scopes = ((ImpersonatedCredentials) credentials).toBuilder().getScopes();
      if (scopes == null
          || (!scopes.contains(requiredScope) && !scopes.contains(CLOUD_PLATFORM_SCOPE))) {
        return googleCredentials.createScoped(Collections.singletonList(requiredScope));
      }
      return credentials;
    }
    return credentials;
  }

  static boolean isComputeEngineBacked(Credentials credentials) {
    Credentials current = credentials;
    while (current instanceof ImpersonatedCredentials) {
      current = ((ImpersonatedCredentials) current).getSourceCredentials();
    }
    return current instanceof ComputeEngineCredentials;
  }

  static void validateCredentialsUniverseDomain(
      Credentials credentials, String targetUniverseDomain) throws BigQueryJdbcException {
    if (credentials == null || isComputeEngineBacked(credentials)) {
      return;
    }
    String resolvedCredentialUniverse;
    try {
      resolvedCredentialUniverse = resolveCredentialUniverseDomain(credentials);
    } catch (IOException e) {
      throw new BigQueryJdbcException("Failed to retrieve universe domain from credentials", e);
    }
    if (!targetUniverseDomain.equals(resolvedCredentialUniverse)) {
      throw new BigQueryJdbcException(
          String.format(
              "The configured universe domain (%s) does not match the universe domain found in the"
                  + " credentials (%s).",
              targetUniverseDomain, resolvedCredentialUniverse));
    }
  }

  static String resolveCredentialUniverseDomain(Credentials credentials) throws IOException {
    String credentialUniverse = credentials.getUniverseDomain();
    return (credentialUniverse != null && !credentialUniverse.trim().isEmpty())
        ? credentialUniverse.trim().toLowerCase(Locale.ROOT)
        : BigQueryJdbcUrlUtility.DEFAULT_UNIVERSE_DOMAIN_VALUE;
  }

  static final class Builder {
    private String projectId;
    private String telemetryCredentials;
    private Credentials fallbackCredentials;
    private String universeDomain;
    private Map<String, String> authProperties = Collections.emptyMap();
    private Map<String, String> overrideProperties = Collections.emptyMap();
    private Map<String, String> proxyProperties = Collections.emptyMap();
    private String sslTrustStorePath;
    private String sslTrustStorePassword;
    private String sslTrustStoreType;
    private String sslTrustStoreProvider;
    private HttpTransportFactory httpTransportFactory;
    private TransportChannelProvider transportChannelProvider;
    private String otlpEndpointOverride;
    private Supplier<String> defaultProjectIdSupplier = ServiceOptions::getDefaultProjectId;

    Builder setProjectId(String projectId) {
      this.projectId = projectId;
      return this;
    }

    Builder setTelemetryCredentials(String telemetryCredentials) {
      this.telemetryCredentials = telemetryCredentials;
      return this;
    }

    Builder setFallbackCredentials(Credentials fallbackCredentials) {
      this.fallbackCredentials = fallbackCredentials;
      return this;
    }

    Builder setUniverseDomain(String universeDomain) {
      this.universeDomain = universeDomain;
      return this;
    }

    Builder setAuthProperties(Map<String, String> authProperties) {
      this.authProperties = authProperties;
      return this;
    }

    Builder setOverrideProperties(Map<String, String> overrideProperties) {
      this.overrideProperties = overrideProperties;
      return this;
    }

    Builder setProxyProperties(Map<String, String> proxyProperties) {
      this.proxyProperties = proxyProperties;
      return this;
    }

    Builder setSslTrustStore(String path, String password, String type, String provider) {
      this.sslTrustStorePath = path;
      this.sslTrustStorePassword = password;
      this.sslTrustStoreType = type;
      this.sslTrustStoreProvider = provider;
      return this;
    }

    Builder setHttpTransportFactory(HttpTransportFactory httpTransportFactory) {
      this.httpTransportFactory = httpTransportFactory;
      return this;
    }

    Builder setTransportChannelProvider(TransportChannelProvider transportChannelProvider) {
      this.transportChannelProvider = transportChannelProvider;
      return this;
    }

    @VisibleForTesting
    Builder setOtlpEndpointOverride(String otlpEndpointOverride) {
      this.otlpEndpointOverride = otlpEndpointOverride;
      return this;
    }

    @VisibleForTesting
    Builder setDefaultProjectIdSupplier(Supplier<String> defaultProjectIdSupplier) {
      this.defaultProjectIdSupplier = defaultProjectIdSupplier;
      return this;
    }

    TelemetryTransportConfig build() {
      return new TelemetryTransportConfig(this);
    }
  }
}

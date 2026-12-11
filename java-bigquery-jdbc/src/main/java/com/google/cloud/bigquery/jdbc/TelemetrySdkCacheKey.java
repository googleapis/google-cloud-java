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

import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Cache key for driver-managed {@code OpenTelemetrySdk} instances.
 *
 * <p>Log-only SDKs ({@link #forLogOnly(String)}) configure no exporters and key solely on {@code
 * projectId}. Trace-exporting SDKs ({@link #forTrace(String, String, TelemetryTransportConfig)})
 * isolate across project, target universe domain, protocol, OAuth2 token URI override, proxy
 * host/port, TrustStore file metadata and password hash, and driver authentication settings without
 * reading key or TrustStore bytes on cache hits.
 */
final class TelemetrySdkCacheKey {

  private final String projectId;
  private final boolean enableTrace;
  private final String targetUniverseDomain;
  private final String protocol;
  private final String otlpEndpointOverride;
  private final String credentialIdentity;
  private final String oauth2TokenUriOverride;
  private final String proxyHost;
  private final String proxyPort;
  private final String trustStoreIdentity;

  private TelemetrySdkCacheKey(
      String projectId,
      boolean enableTrace,
      String targetUniverseDomain,
      String protocol,
      String otlpEndpointOverride,
      String credentialIdentity,
      String oauth2TokenUriOverride,
      String proxyHost,
      String proxyPort,
      String trustStoreIdentity) {
    this.projectId = projectId;
    this.enableTrace = enableTrace;
    this.targetUniverseDomain = targetUniverseDomain;
    this.protocol = protocol;
    this.otlpEndpointOverride = otlpEndpointOverride;
    this.credentialIdentity = credentialIdentity;
    this.oauth2TokenUriOverride = oauth2TokenUriOverride;
    this.proxyHost = proxyHost;
    this.proxyPort = proxyPort;
    this.trustStoreIdentity = trustStoreIdentity;
  }

  static TelemetrySdkCacheKey forLogOnly(String projectId) {
    return new TelemetrySdkCacheKey(
        projectId, false, null, null, null, null, null, null, null, null);
  }

  static TelemetrySdkCacheKey forTrace(
      String targetUniverseDomain, String protocol, TelemetryTransportConfig transportConfig)
      throws BigQueryJdbcException {
    String proxyHost =
        BigQueryJdbcProxyUtility.normalizeProxyHost(
            transportConfig.proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME));
    String rawProxyPort =
        transportConfig.proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME);
    String proxyPort = rawProxyPort != null ? rawProxyPort.trim() : null;
    String oauth2Override =
        transportConfig.overrideProperties.get(
            BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME);
    String credentialIdentity = computeCredentialIdentity(transportConfig);
    String trustStoreIdentity = computeTrustStoreIdentity(transportConfig);

    return new TelemetrySdkCacheKey(
        transportConfig.projectId,
        true,
        targetUniverseDomain,
        protocol,
        transportConfig.otlpEndpointOverride,
        credentialIdentity,
        oauth2Override,
        proxyHost,
        proxyPort,
        trustStoreIdentity);
  }

  private static String computeCredentialIdentity(TelemetryTransportConfig transportConfig)
      throws BigQueryJdbcException {
    if (transportConfig.telemetryCredentials != null) {
      Hasher hasher = Hashing.sha256().newHasher();
      putTaggedString(hasher, "kind", "explicit");
      if (BigQueryJdbcOAuthUtility.isFileExists(transportConfig.telemetryCredentials)) {
        putFileMetadata(hasher, "telemetry-cred-file", transportConfig.telemetryCredentials);
      } else {
        putTaggedString(hasher, "inline", transportConfig.telemetryCredentials);
      }
      return hasher.hash().toString();
    }

    if (transportConfig.authProperties.isEmpty()) {
      throw new BigQueryJdbcException(
          "authProperties must be non-empty when building a trace SDK cache key without explicit"
              + " telemetryCredentials.");
    }

    Hasher hasher = Hashing.sha256().newHasher();
    putTaggedString(hasher, "kind", "auth-config");
    TreeMap<String, String> sorted = new TreeMap<>(transportConfig.authProperties);
    hasher.putInt(sorted.size());
    for (Map.Entry<String, String> entry : sorted.entrySet()) {
      putTaggedString(hasher, entry.getKey(), entry.getValue());
    }

    String pvtKeyPath =
        transportConfig.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PATH_PROPERTY_NAME);
    if (BigQueryJdbcOAuthUtility.isFileExists(pvtKeyPath)) {
      putFileMetadata(hasher, "pvt-key-path", pvtKeyPath);
    }
    String pvtKey =
        transportConfig.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PROPERTY_NAME);
    if (BigQueryJdbcOAuthUtility.isFileExists(pvtKey)) {
      putFileMetadata(hasher, "pvt-key-file", pvtKey);
    }
    return hasher.hash().toString();
  }

  private static String computeTrustStoreIdentity(TelemetryTransportConfig transportConfig) {
    if (!transportConfig.hasSslTrustStore()) {
      return null;
    }
    Hasher hasher = Hashing.sha256().newHasher();
    if (BigQueryJdbcOAuthUtility.isFileExists(transportConfig.sslTrustStorePath)) {
      putFileMetadata(hasher, "truststore-file", transportConfig.sslTrustStorePath);
    } else {
      putTaggedString(
          hasher,
          "truststore-path",
          BigQueryJdbcProxyUtility.normalizeTrustStorePath(transportConfig.sslTrustStorePath));
    }
    putTaggedString(
        hasher,
        "truststore-type",
        BigQueryJdbcProxyUtility.normalizeTrustStoreType(transportConfig.sslTrustStoreType));
    putTaggedString(
        hasher,
        "truststore-provider",
        BigQueryJdbcProxyUtility.normalizeTrustStoreProvider(
            transportConfig.sslTrustStoreProvider));
    putTaggedString(hasher, "truststore-pwd", transportConfig.sslTrustStorePassword);
    return hasher.hash().toString();
  }

  private static void putFileMetadata(Hasher hasher, String tag, String filePath) {
    try {
      Path path = Paths.get(filePath).toRealPath();
      BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
      putTaggedString(hasher, tag, path.toString());
      hasher.putBoolean(true);
      hasher.putLong(attrs.lastModifiedTime().toMillis());
      hasher.putLong(attrs.size());
    } catch (IOException | InvalidPathException | SecurityException e) {
      putTaggedString(hasher, tag, filePath);
      hasher.putBoolean(false);
    }
  }

  private static void putTaggedString(Hasher hasher, String tag, String value) {
    byte[] tagBytes = tag.getBytes(StandardCharsets.UTF_8);
    hasher.putInt(tagBytes.length);
    hasher.putBytes(tagBytes);
    if (value == null) {
      hasher.putInt(-1);
      return;
    }
    byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
    hasher.putInt(valueBytes.length);
    hasher.putBytes(valueBytes);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TelemetrySdkCacheKey)) {
      return false;
    }
    TelemetrySdkCacheKey that = (TelemetrySdkCacheKey) o;
    return enableTrace == that.enableTrace
        && Objects.equals(projectId, that.projectId)
        && Objects.equals(targetUniverseDomain, that.targetUniverseDomain)
        && Objects.equals(protocol, that.protocol)
        && Objects.equals(otlpEndpointOverride, that.otlpEndpointOverride)
        && Objects.equals(credentialIdentity, that.credentialIdentity)
        && Objects.equals(oauth2TokenUriOverride, that.oauth2TokenUriOverride)
        && Objects.equals(proxyHost, that.proxyHost)
        && Objects.equals(proxyPort, that.proxyPort)
        && Objects.equals(trustStoreIdentity, that.trustStoreIdentity);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        projectId,
        enableTrace,
        targetUniverseDomain,
        protocol,
        otlpEndpointOverride,
        credentialIdentity,
        oauth2TokenUriOverride,
        proxyHost,
        proxyPort,
        trustStoreIdentity);
  }
}

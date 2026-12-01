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

import com.google.auth.Credentials;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.ExternalAccountCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.auth.oauth2.UserCredentials;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcOpenTelemetry.TelemetryTransportConfig;
import com.google.common.hash.Hasher;
import com.google.common.hash.Hashing;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Cache key for driver-managed {@link io.opentelemetry.sdk.OpenTelemetrySdk} instances.
 *
 * <p>Log-only SDKs ({@code enableTrace == false}) configure no exporters and key solely on {@code
 * projectId}. Trace-exporting SDKs segregate by project, universe domain, credential identity
 * (hashed immutable fields or reference identity), proxy host/port, TrustStore coordinates, and
 * OAuth2 token URI override without retaining plaintext secrets.
 */
final class TelemetrySdkCacheKey {

  private static final String GOOGLE_APPLICATION_CREDENTIALS_ENV = "GOOGLE_APPLICATION_CREDENTIALS";

  static final class CredentialIdentity {
    private final String digest;
    private final Credentials identityRef;

    private CredentialIdentity(String digest, Credentials identityRef) {
      this.digest = digest;
      this.identityRef = identityRef;
    }

    static CredentialIdentity ofDigest(String digest) {
      return new CredentialIdentity(digest, null);
    }

    static CredentialIdentity ofReference(Credentials credentials) {
      return new CredentialIdentity(null, credentials);
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      CredentialIdentity that = (CredentialIdentity) o;
      return Objects.equals(digest, that.digest) && identityRef == that.identityRef;
    }

    @Override
    public int hashCode() {
      return 31 * Objects.hashCode(digest) + System.identityHashCode(identityRef);
    }
  }

  private final String projectId;
  private final boolean enableTrace;
  private final String effectiveUniverseDomain;
  private final CredentialIdentity credentialIdentity;
  private final String proxyHost;
  private final String proxyPort;
  private final String sslTrustStorePath;
  private final String sslTrustStoreType;
  private final String sslTrustStoreProvider;
  private final String oauth2TokenUriOverride;

  private TelemetrySdkCacheKey(
      String projectId,
      boolean enableTrace,
      String effectiveUniverseDomain,
      CredentialIdentity credentialIdentity,
      String proxyHost,
      String proxyPort,
      String sslTrustStorePath,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      String oauth2TokenUriOverride) {
    this.projectId = projectId;
    this.enableTrace = enableTrace;
    this.effectiveUniverseDomain = effectiveUniverseDomain;
    this.credentialIdentity = credentialIdentity;
    this.proxyHost = proxyHost;
    this.proxyPort = proxyPort;
    this.sslTrustStorePath = sslTrustStorePath;
    this.sslTrustStoreType = sslTrustStoreType;
    this.sslTrustStoreProvider = sslTrustStoreProvider;
    this.oauth2TokenUriOverride = oauth2TokenUriOverride;
  }

  static TelemetrySdkCacheKey create(
      String projectId,
      boolean enableTrace,
      String targetUniverseDomain,
      String gcpTelemetryCredentials,
      Credentials fallbackCredentials,
      TelemetryTransportConfig transportConfig) {
    if (!enableTrace) {
      return new TelemetrySdkCacheKey(
          projectId, false, null, null, null, null, null, null, null, null);
    }

    CredentialIdentity credentialIdentity =
        computeCredentialIdentity(
            gcpTelemetryCredentials,
            fallbackCredentials,
            transportConfig.applicationDefaultCredentials);

    Map<String, String> proxyProps = transportConfig.proxyProperties;
    return new TelemetrySdkCacheKey(
        projectId,
        true,
        targetUniverseDomain,
        credentialIdentity,
        proxyProps.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME),
        proxyProps.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME),
        transportConfig.sslTrustStorePath,
        transportConfig.sslTrustStoreType,
        transportConfig.sslTrustStoreProvider,
        transportConfig.overrideProperties.get(
            BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME));
  }

  private static CredentialIdentity computeCredentialIdentity(
      String gcpTelemetryCredentials,
      Credentials fallbackCredentials,
      boolean applicationDefaultCredentials) {
    if (gcpTelemetryCredentials != null) {
      Hasher hasher = Hashing.sha256().newHasher();
      putTaggedString(hasher, "telemetry-credentials", "");
      if (BigQueryJdbcOAuthUtility.isFileExists(gcpTelemetryCredentials)) {
        putFileDigest(hasher, gcpTelemetryCredentials);
      } else {
        putTaggedString(hasher, "inline", gcpTelemetryCredentials);
      }
      return CredentialIdentity.ofDigest(hasher.hash().toString());
    }

    if (fallbackCredentials == null) {
      return null;
    }

    if (fallbackCredentials instanceof ImpersonatedCredentials) {
      ImpersonatedCredentials imp = (ImpersonatedCredentials) fallbackCredentials;
      CredentialIdentity sourceIdentity =
          computeCredentialIdentity(
              null, imp.getSourceCredentials(), applicationDefaultCredentials);
      if (sourceIdentity != null && sourceIdentity.digest != null) {
        ImpersonatedCredentials.Builder builder = imp.toBuilder();
        Hasher hasher = Hashing.sha256().newHasher();
        putTaggedString(hasher, "class", imp.getClass().getName());
        putTaggedString(hasher, "target-principal", imp.getAccount());
        putTaggedString(hasher, "quota-project", imp.getQuotaProjectId());
        if (!BigQueryJdbcOpenTelemetry.isComputeEngineBacked(imp)) {
          putUniverseDomain(hasher, imp);
        }
        putTaggedString(hasher, "source", sourceIdentity.digest);
        putOrderedStringList(hasher, builder.getDelegates());
        putStringCollection(hasher, builder.getScopes());
        hasher.putInt(builder.getLifetime());
        putTaggedString(hasher, "iam-endpoint", builder.getIamEndpointOverride());
        return CredentialIdentity.ofDigest(hasher.hash().toString());
      }
      return CredentialIdentity.ofReference(imp);
    }

    if (fallbackCredentials instanceof ComputeEngineCredentials) {
      ComputeEngineCredentials gce = (ComputeEngineCredentials) fallbackCredentials;
      Hasher hasher = Hashing.sha256().newHasher();
      putTaggedString(hasher, "class", gce.getClass().getName());
      putTaggedString(hasher, "quota-project", gce.getQuotaProjectId());
      putStringCollection(hasher, gce.getScopes());
      return CredentialIdentity.ofDigest(hasher.hash().toString());
    }

    if (fallbackCredentials instanceof ServiceAccountCredentials) {
      ServiceAccountCredentials sa = (ServiceAccountCredentials) fallbackCredentials;
      Hasher hasher = Hashing.sha256().newHasher();
      putBaseCredentialFields(hasher, sa);
      putTaggedString(hasher, "email", sa.getClientEmail());
      putTaggedString(hasher, "key-id", sa.getPrivateKeyId());
      putTaggedString(hasher, "project", sa.getProjectId());
      putTaggedString(hasher, "user", sa.getServiceAccountUser());
      putTaggedString(
          hasher,
          "token-uri",
          sa.getTokenServerUri() != null ? sa.getTokenServerUri().toString() : null);
      putStringCollection(hasher, sa.getScopes());
      putStringCollection(hasher, sa.getDefaultScopes());
      hasher.putBoolean(sa.getUseJwtAccessWithScope());
      PrivateKey privateKey = sa.getPrivateKey();
      if (privateKey != null && privateKey.getEncoded() != null) {
        byte[] keyBytes = privateKey.getEncoded();
        hasher.putInt(keyBytes.length);
        hasher.putBytes(keyBytes);
      }
      return CredentialIdentity.ofDigest(hasher.hash().toString());
    }

    if (fallbackCredentials instanceof UserCredentials) {
      UserCredentials uc = (UserCredentials) fallbackCredentials;
      if (uc.getRefreshToken() != null) {
        Hasher hasher = Hashing.sha256().newHasher();
        putBaseCredentialFields(hasher, uc);
        putTaggedString(hasher, "client-id", uc.getClientId());
        putTaggedString(hasher, "client-secret", uc.getClientSecret());
        putTaggedString(hasher, "refresh-token", uc.getRefreshToken());
        return CredentialIdentity.ofDigest(hasher.hash().toString());
      }
      return CredentialIdentity.ofReference(uc);
    }

    if (fallbackCredentials instanceof ExternalAccountCredentials
        && applicationDefaultCredentials) {
      ExternalAccountCredentials eac = (ExternalAccountCredentials) fallbackCredentials;
      Hasher hasher = Hashing.sha256().newHasher();
      putBaseCredentialFields(hasher, eac);
      putTaggedString(hasher, "audience", eac.getAudience());
      putTaggedString(hasher, "subject-token-type", eac.getSubjectTokenType());
      putTaggedString(hasher, "token-url", eac.getTokenUrl());
      putTaggedString(hasher, "impersonation-url", eac.getServiceAccountImpersonationUrl());
      putTaggedString(hasher, "client-id", eac.getClientId());
      putTaggedString(hasher, "client-secret", eac.getClientSecret());
      putTaggedString(hasher, "workforce-pool-user-project", eac.getWorkforcePoolUserProject());
      putStringCollection(hasher, eac.getScopes());
      String adcPath = System.getenv(GOOGLE_APPLICATION_CREDENTIALS_ENV);
      if (BigQueryJdbcOAuthUtility.isFileExists(adcPath)) {
        putFileDigest(hasher, adcPath);
      }
      return CredentialIdentity.ofDigest(hasher.hash().toString());
    }

    return CredentialIdentity.ofReference(fallbackCredentials);
  }

  private static void putFileDigest(Hasher hasher, String filePath) {
    putTaggedString(hasher, "path", filePath);
    try {
      byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));
      hasher.putInt(fileBytes.length);
      hasher.putBytes(fileBytes);
    } catch (IOException e) {
      putTaggedString(hasher, "unreadable", e.getClass().getName());
    }
  }

  private static void putBaseCredentialFields(Hasher hasher, GoogleCredentials credentials) {
    putTaggedString(hasher, "class", credentials.getClass().getName());
    putTaggedString(hasher, "quota-project", credentials.getQuotaProjectId());
    putUniverseDomain(hasher, credentials);
  }

  private static void putUniverseDomain(Hasher hasher, GoogleCredentials credentials) {
    try {
      putTaggedString(hasher, "universe", credentials.getUniverseDomain());
    } catch (IOException e) {
      putTaggedString(hasher, "universe-error", e.getClass().getName());
    }
  }

  private static void putTaggedString(Hasher hasher, String label, String value) {
    hasher.putInt(label.length());
    hasher.putString(label, StandardCharsets.UTF_8);
    if (value == null) {
      hasher.putInt(-1);
    } else {
      hasher.putInt(value.length());
      hasher.putString(value, StandardCharsets.UTF_8);
    }
  }

  private static void putOrderedStringList(Hasher hasher, List<String> values) {
    if (values == null) {
      hasher.putInt(-1);
      return;
    }
    hasher.putInt(values.size());
    for (String v : values) {
      putTaggedString(hasher, "item", v);
    }
  }

  private static void putStringCollection(Hasher hasher, Collection<String> values) {
    if (values == null) {
      hasher.putInt(-1);
      return;
    }
    List<String> sorted = new ArrayList<>(values);
    Collections.sort(sorted);
    hasher.putInt(sorted.size());
    for (String v : sorted) {
      putTaggedString(hasher, "item", v);
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TelemetrySdkCacheKey that = (TelemetrySdkCacheKey) o;
    return enableTrace == that.enableTrace
        && Objects.equals(projectId, that.projectId)
        && Objects.equals(effectiveUniverseDomain, that.effectiveUniverseDomain)
        && Objects.equals(credentialIdentity, that.credentialIdentity)
        && Objects.equals(proxyHost, that.proxyHost)
        && Objects.equals(proxyPort, that.proxyPort)
        && Objects.equals(sslTrustStorePath, that.sslTrustStorePath)
        && Objects.equals(sslTrustStoreType, that.sslTrustStoreType)
        && Objects.equals(sslTrustStoreProvider, that.sslTrustStoreProvider)
        && Objects.equals(oauth2TokenUriOverride, that.oauth2TokenUriOverride);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        projectId,
        enableTrace,
        effectiveUniverseDomain,
        credentialIdentity,
        proxyHost,
        proxyPort,
        sslTrustStorePath,
        sslTrustStoreType,
        sslTrustStoreProvider,
        oauth2TokenUriOverride);
  }
}

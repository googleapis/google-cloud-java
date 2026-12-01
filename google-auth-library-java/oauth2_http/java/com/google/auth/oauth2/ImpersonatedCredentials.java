/*
 * Copyright 2018, Google Inc. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *    * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *    * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *
 *    * Neither the name of Google Inc. nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.google.auth.oauth2;

import static com.google.common.base.MoreObjects.firstNonNull;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpContent;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.json.JsonHttpContent;
import com.google.api.client.json.GenericJson;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.util.GenericData;
import com.google.api.core.ObsoleteApi;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.ServiceAccountSigner;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.mtls.MtlsHttpTransportFactory;
import com.google.auth.oauth2.MetricsUtils.RequestType;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.security.KeyStore;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * ImpersonatedCredentials allowing credentials issued to a user or service account to impersonate
 * another. The source project using ImpersonatedCredentials must enable the "IAMCredentials" API.
 * Also, the target service account must grant the originating principal the "Service Account Token
 * Creator" IAM role.
 *
 * <p>Note: For mTLS Workload Identity Federation with service account impersonation, applications
 * should configure {@link IdentityPoolCredentials.Builder#setServiceAccountImpersonationUrl}
 * directly on {@link IdentityPoolCredentials}, which manages per-cycle mTLS certificate pinning and
 * 401 recovery across both STS and IAM token exchanges.
 *
 * <p>Usage:
 *
 * <pre>
 * String credPath = "/path/to/svc_account.json";
 * ServiceAccountCredentials sourceCredentials = ServiceAccountCredentials
 *     .fromStream(new FileInputStream(credPath));
 * sourceCredentials = (ServiceAccountCredentials) sourceCredentials
 *     .createScoped(Arrays.asList("https://www.googleapis.com/auth/iam"));
 *
 * ImpersonatedCredentials targetCredentials = ImpersonatedCredentials.create(sourceCredentials,
 *     "impersonated-account@project.iam.gserviceaccount.com", null,
 *     Arrays.asList("https://www.googleapis.com/auth/devstorage.read_only"), 300);
 *
 * Storage storage_service = StorageOptions.newBuilder().setProjectId("project-id")
 *    .setCredentials(targetCredentials).build().getService();
 *
 * for (Bucket b : storage_service.list().iterateAll())
 *     System.out.println(b);
 * </pre>
 */
@NullMarked
public class ImpersonatedCredentials extends GoogleCredentials
    implements ServiceAccountSigner, IdTokenProvider {

  private static final long serialVersionUID = -2133257318957488431L;
  private static final int TWELVE_HOURS_IN_SECONDS = 43200;
  private static final int DEFAULT_LIFETIME_IN_SECONDS = 3600;
  private static final String GENERATE_ACCESS_TOKEN_ACTION = ":generateAccessToken";
  private static final String SIGN_BLOB_ACTION = ":signBlob";
  private static final String GENERATE_ID_TOKEN_ACTION = ":generateIdToken";
  private volatile GoogleCredentials sourceCredentials;
  private transient volatile @Nullable AccessToken cachedStsAccessToken;
  private transient volatile @Nullable KeyStore cachedStsKeyStore;
  private final String targetPrincipal;
  private List<String> delegates;
  private final List<String> scopes;
  private final int lifetime;
  private final @Nullable String iamEndpointOverride;
  private final String transportFactoryClassName;
  private static final LoggerProvider LOGGER_PROVIDER =
      LoggerProvider.forClazz(ImpersonatedCredentials.class);

  private transient volatile HttpTransportFactory transportFactory;

  private transient @Nullable Calendar calendar;

  /**
   * @param sourceCredentials the source credential used to acquire the impersonated credentials. It
   *     should be either a user account credential or a service account credential.
   * @param targetPrincipal the service account to impersonate
   * @param delegates the chained list of delegates required to grant the final access_token. If
   *     set, the sequence of identities must have "Service Account Token Creator" capability
   *     granted to the preceding identity. For example, if set to [serviceAccountB,
   *     serviceAccountC], the sourceCredential must have the Token Creator role on serviceAccountB.
   *     serviceAccountB must have the Token Creator on serviceAccountC. Finally, C must have Token
   *     Creator on target_principal. If unset, sourceCredential must have that role on
   *     targetPrincipal.
   * @param scopes scopes to request during the authorization grant
   * @param lifetime number of seconds the delegated credential should be valid. By default this
   *     value should be at most 3600. However, you can follow <a
   *     href='https://cloud.google.com/iam/docs/creating-short-lived-service-account-credentials#sa-credentials-oauth'>these
   *     instructions</a> to set up the service account and extend the maximum lifetime to 43200 (12
   *     hours). If the given lifetime is 0, default value 3600 will be used instead when creating
   *     the credentials.
   * @param transportFactory HTTP transport factory that creates the transport used to get access
   *     tokens
   * @return new credentials
   */
  public static ImpersonatedCredentials create(
      GoogleCredentials sourceCredentials,
      String targetPrincipal,
      @Nullable List<String> delegates,
      List<String> scopes,
      int lifetime,
      HttpTransportFactory transportFactory) {
    return ImpersonatedCredentials.newBuilder()
        .setSourceCredentials(sourceCredentials)
        .setTargetPrincipal(targetPrincipal)
        .setDelegates(delegates)
        .setScopes(scopes)
        .setLifetime(lifetime)
        .setHttpTransportFactory(transportFactory)
        .build();
  }

  /**
   * @param sourceCredentials the source credential used to acquire the impersonated credentials. It
   *     should be either a user account credential or a service account credential.
   * @param targetPrincipal the service account to impersonate
   * @param delegates the chained list of delegates required to grant the final access_token. If
   *     set, the sequence of identities must have "Service Account Token Creator" capability
   *     granted to the preceding identity. For example, if set to [serviceAccountB,
   *     serviceAccountC], the sourceCredential must have the Token Creator role on serviceAccountB.
   *     serviceAccountB must have the Token Creator on serviceAccountC. Finally, C must have Token
   *     Creator on target_principal. If unset, sourceCredential must have that role on
   *     targetPrincipal.
   * @param scopes scopes to request during the authorization grant
   * @param lifetime number of seconds the delegated credential should be valid. By default this
   *     value should be at most 3600. However, you can follow <a
   *     href='https://cloud.google.com/iam/docs/creating-short-lived-service-account-credentials#sa-credentials-oauth'>these
   *     instructions</a> to set up the service account and extend the maximum lifetime to 43200 (12
   *     hours). If the given lifetime is 0, default value 3600 will be used instead when creating
   *     the credentials.
   * @param transportFactory HTTP transport factory that creates the transport used to get access
   *     tokens.
   * @param quotaProjectId the project used for quota and billing purposes on downstream requests
   *     made with the impersonated credentials. Should be null unless the caller wants to use a
   *     project different from the one that owns the impersonated credential for billing/quota
   *     purposes. Note that this does not apply to the IAM Credentials API requests used to mint
   *     tokens ({@code generateAccessToken} or {@code generateIdToken}); to specify a quota project
   *     for those calls, set the quota project ID on {@code sourceCredentials}.
   * @return new credentials
   */
  public static ImpersonatedCredentials create(
      GoogleCredentials sourceCredentials,
      String targetPrincipal,
      @Nullable List<String> delegates,
      List<String> scopes,
      int lifetime,
      HttpTransportFactory transportFactory,
      @Nullable String quotaProjectId) {
    return ImpersonatedCredentials.newBuilder()
        .setSourceCredentials(sourceCredentials)
        .setTargetPrincipal(targetPrincipal)
        .setDelegates(delegates)
        .setScopes(scopes)
        .setLifetime(lifetime)
        .setHttpTransportFactory(transportFactory)
        .setQuotaProjectId(quotaProjectId)
        .build();
  }

  /**
   * @param sourceCredentials the source credential used to acquire the impersonated credentials. It
   *     should be either a user account credential or a service account credential.
   * @param targetPrincipal the service account to impersonate
   * @param delegates the chained list of delegates required to grant the final access_token. If
   *     set, the sequence of identities must have "Service Account Token Creator" capability
   *     granted to the preceding identity. For example, if set to [serviceAccountB,
   *     serviceAccountC], the sourceCredential must have the Token Creator role on serviceAccountB.
   *     serviceAccountB must have the Token Creator on serviceAccountC. Finally, C must have Token
   *     Creator on target_principal. If unset, sourceCredential must have that role on
   *     targetPrincipal.
   * @param scopes scopes to request during the authorization grant
   * @param lifetime number of seconds the delegated credential should be valid. By default this
   *     value should be at most 3600. However, you can follow <a
   *     href='https://cloud.google.com/iam/docs/creating-short-lived-service-account-credentials#sa-credentials-oauth'>these
   *     instructions</a> to set up the service account and extend the maximum lifetime to 43200 (12
   *     hours). If the given lifetime is 0, default value 3600 will be used instead when creating
   *     the credentials.
   * @param transportFactory HTTP transport factory that creates the transport used to get access
   *     tokens.
   * @param quotaProjectId the project used for quota and billing purposes on downstream requests
   *     made with the impersonated credentials. Should be null unless the caller wants to use a
   *     project different from the one that owns the impersonated credential for billing/quota
   *     purposes. Note that this does not apply to the IAM Credentials API requests used to mint
   *     tokens ({@code generateAccessToken} or {@code generateIdToken}); to specify a quota project
   *     for those calls, set the quota project ID on {@code sourceCredentials}.
   * @param iamEndpointOverride The full IAM endpoint override with the target_principal embedded.
   *     This is useful when supporting impersonation with regional endpoints.
   * @return new credentials
   */
  public static ImpersonatedCredentials create(
      GoogleCredentials sourceCredentials,
      String targetPrincipal,
      @Nullable List<String> delegates,
      List<String> scopes,
      int lifetime,
      HttpTransportFactory transportFactory,
      @Nullable String quotaProjectId,
      @Nullable String iamEndpointOverride) {
    return ImpersonatedCredentials.newBuilder()
        .setSourceCredentials(sourceCredentials)
        .setTargetPrincipal(targetPrincipal)
        .setDelegates(delegates)
        .setScopes(scopes)
        .setLifetime(lifetime)
        .setHttpTransportFactory(transportFactory)
        .setQuotaProjectId(quotaProjectId)
        .setIamEndpointOverride(iamEndpointOverride)
        .build();
  }

  /**
   * @param sourceCredentials the source credential used to acquire the impersonated credentials. It
   *     should be either a user account credential or a service account credential.
   * @param targetPrincipal the service account to impersonate
   * @param delegates the chained list of delegates required to grant the final access_token. If
   *     set, the sequence of identities must have "Service Account Token Creator" capability
   *     granted to the preceding identity. For example, if set to [serviceAccountB,
   *     serviceAccountC], the sourceCredential must have the Token Creator role on serviceAccountB.
   *     serviceAccountB must have the Token Creator on serviceAccountC. Finally, C must have Token
   *     Creator on target_principal. If left unset, sourceCredential must have that role on
   *     targetPrincipal.
   * @param scopes scopes to request during the authorization grant
   * @param lifetime number of seconds the delegated credential should be valid. By default this
   *     value should be at most 3600. However, you can follow <a
   *     href='https://cloud.google.com/iam/docs/creating-short-lived-service-account-credentials#sa-credentials-oauth'>these
   *     instructions</a> to set up the service account and extend the maximum lifetime to 43200 (12
   *     hours).
   *     https://cloud.google.com/iam/docs/creating-short-lived-service-account-credentials#sa-credentials-oauth
   *     If the given lifetime is 0, default value 3600 will be used instead when creating the
   *     credentials.
   * @return new credentials
   */
  public static ImpersonatedCredentials create(
      GoogleCredentials sourceCredentials,
      String targetPrincipal,
      @Nullable List<String> delegates,
      List<String> scopes,
      int lifetime) {
    return ImpersonatedCredentials.newBuilder()
        .setSourceCredentials(sourceCredentials)
        .setTargetPrincipal(targetPrincipal)
        .setDelegates(delegates)
        .setScopes(scopes)
        .setLifetime(lifetime)
        .build();
  }

  static String extractTargetPrincipal(String serviceAccountImpersonationUrl) {
    // Extract the target principal.
    int startIndex = serviceAccountImpersonationUrl.lastIndexOf('/');
    int endIndex = serviceAccountImpersonationUrl.indexOf(":generateAccessToken");

    if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
      return serviceAccountImpersonationUrl.substring(startIndex + 1, endIndex);
    } else {
      throw new IllegalArgumentException(
          "Unable to determine target principal from service account impersonation URL.");
    }
  }

  /**
   * Returns the email field of the serviceAccount that is being impersonated.
   *
   * @return email address of the impersonated service account
   */
  @Override
  public String getAccount() {
    return this.targetPrincipal;
  }

  @VisibleForTesting
  @Nullable String getIamEndpointOverride() {
    return this.iamEndpointOverride;
  }

  @VisibleForTesting
  List<String> getDelegates() {
    return delegates;
  }

  @VisibleForTesting
  List<String> getScopes() {
    return scopes;
  }

  public GoogleCredentials getSourceCredentials() {
    return sourceCredentials;
  }

  int getLifetime() {
    return this.lifetime;
  }

  public void setTransportFactory(HttpTransportFactory httpTransportFactory) {
    this.transportFactory = httpTransportFactory;
  }

  /**
   * Signs the provided bytes using the private key associated with the impersonated service account
   *
   * @param toSign bytes to sign
   * @return signed bytes
   * @throws SigningException if the attempt to sign the provided bytes failed
   * @see <a
   *     href="https://cloud.google.com/iam/credentials/reference/rest/v1/projects.serviceAccounts/signBlob">Blob
   *     Signing</a>
   */
  @Override
  public byte[] sign(byte[] toSign) {
    String signBlobUrl;
    Credentials authCredentials = sourceCredentials;
    HttpTransportFactory effectiveTransportFactory = transportFactory;
    if (this.iamEndpointOverride != null) {
      try {
        signBlobUrl = getIamEndpoint(IamUtils.IAM_SIGN_BLOB_ENDPOINT_FORMAT, SIGN_BLOB_ACTION);
      } catch (IOException ex) {
        // Throwing an IOException would be a breaking change, so wrap it here.
        throw new SigningException("Failed to sign: Error obtaining IAM endpoint", ex);
      }
    } else {
      String universeDomain;
      try {
        universeDomain = getUniverseDomain();
      } catch (IOException ex) {
        // Throwing an IOException would be a breaking change, so wrap it here.
        throw new SigningException("Failed to sign: Error obtaining IAM endpoint", ex);
      }
      IamUtils.IamCallTarget target;
      try {
        target = IamUtils.resolveCallTarget(sourceCredentials, transportFactory, universeDomain);
      } catch (IOException ex) {
        throw new SigningException("Failed to sign: Error refreshing source credentials", ex);
      }
      signBlobUrl =
          String.format(
              IamUtils.IAM_SIGN_BLOB_ENDPOINT_FORMAT, target.endpointDomain, getAccount());
      authCredentials = target.credentials;
      effectiveTransportFactory = target.transportFactory;
    }
    return IamUtils.sign(
        signBlobUrl,
        authCredentials,
        effectiveTransportFactory.create(),
        toSign,
        ImmutableMap.of("delegates", this.delegates));
  }

  private String getIamEndpoint(String endpointFormat, String action) throws IOException {
    String endpointOverride = this.iamEndpointOverride;
    if (endpointOverride == null) {
      return String.format(endpointFormat, getUniverseDomain(), getAccount());
    }
    // Falling back to the universe-domain endpoint could send source credentials to the wrong host.
    if (!endpointOverride.endsWith(GENERATE_ACCESS_TOKEN_ACTION)) {
      throw new IOException(
          String.format(
              "Invalid IAM endpoint override: %s. Expected a URL ending in %s.",
              endpointOverride, GENERATE_ACCESS_TOKEN_ACTION));
    }
    return endpointOverride.substring(
            0, endpointOverride.length() - GENERATE_ACCESS_TOKEN_ACTION.length())
        + action;
  }

  /**
   * Returns credentials defined by a ImpersonatedCredential key file in JSON format from the Google
   * Developers Console.
   *
   * <p>Important: If you accept a credential configuration (credential JSON/File/Stream) from an
   * external source for authentication to Google Cloud Platform, you must validate it before
   * providing it to any Google API or library. Providing an unvalidated credential configuration to
   * Google APIs can compromise the security of your systems and data. For more information, refer
   * to {@see <a
   * href="https://cloud.google.com/docs/authentication/external/externally-sourced-credentials">documentation</a>}.
   *
   * @param credentialsStream the stream with the credential definition.
   * @return the credential defined by the credentialsStream.
   * @throws IOException if the credential cannot be created from the stream.
   */
  public static ImpersonatedCredentials fromStream(InputStream credentialsStream)
      throws IOException {
    return fromStream(credentialsStream, OAuth2Utils.HTTP_TRANSPORT_FACTORY);
  }

  /**
   * Returns credentials defined by a ImpersonatedCredential key file in JSON format from the Google
   * Developers Console.
   *
   * <p>Important: If you accept a credential configuration (credential JSON/File/Stream) from an
   * external source for authentication to Google Cloud Platform, you must validate it before
   * providing it to any Google API or library. Providing an unvalidated credential configuration to
   * Google APIs can compromise the security of your systems and data. For more information, refer
   * to {@see <a
   * href="https://cloud.google.com/docs/authentication/external/externally-sourced-credentials">documentation</a>}.
   *
   * @param credentialsStream the stream with the credential definition.
   * @param transportFactory HTTP transport factory, creates the transport used to get access
   *     tokens.
   * @return the credential defined by the credentialsStream.
   * @throws IOException if the credential cannot be created from the stream.
   */
  public static ImpersonatedCredentials fromStream(
      InputStream credentialsStream, HttpTransportFactory transportFactory) throws IOException {
    Preconditions.checkNotNull(transportFactory);
    GenericJson fileContents = parseJsonInputStream(credentialsStream);
    String fileType = extractFromJson(fileContents, "type");
    if (fileType.equals(GoogleCredentialsInfo.IMPERSONATED_CREDENTIALS.getFileType())) {
      return fromJson(fileContents, transportFactory);
    }

    throw new IOException(
        String.format(
            "Error reading credentials from stream, 'type' value '%s' not recognized."
                + " Expecting '%s'.",
            fileType, GoogleCredentialsInfo.IMPERSONATED_CREDENTIALS.getFileType()));
  }

  /**
   * Returns impersonation account credentials defined by JSON using the format generated by gCloud.
   * The source credentials in the JSON should be either user account credentials or service account
   * credentials.
   *
   * <p>Important: If you accept a credential configuration (credential JSON/File/Stream) from an
   * external source for authentication to Google Cloud Platform, you must validate it before
   * providing it to any Google API or library. Providing an unvalidated credential configuration to
   * Google APIs can compromise the security of your systems and data. For more information, refer
   * to {@link <a
   * href="https://cloud.google.com/docs/authentication/external/externally-sourced-credentials">documentation</a>}.
   *
   * @param json a map from the JSON representing the credentials
   * @param transportFactory HTTP transport factory, creates the transport used to get access tokens
   * @return the credentials defined by the JSON
   * @throws IOException if the credential cannot be created from the JSON.
   */
  @SuppressWarnings("unchecked")
  static ImpersonatedCredentials fromJson(
      Map<String, Object> json, HttpTransportFactory transportFactory) throws IOException {
    checkNotNull(json);
    checkNotNull(transportFactory);

    List<String> delegates = null;
    Map<String, Object> sourceCredentialsJson;
    String sourceCredentialsType;
    String quotaProjectId;
    String targetPrincipal;
    String serviceAccountImpersonationUrl;
    String universeDomain;
    // This applies to the scopes applied for the impersonated token and not the
    // underlying source credential. Default to empty list to keep the existing
    // behavior (when json file did not populate a scopes field).
    List<String> scopes = ImmutableList.of();
    try {
      serviceAccountImpersonationUrl = (String) json.get("service_account_impersonation_url");
      if (json.containsKey("delegates")) {
        delegates = (List<String>) json.get("delegates");
      }
      sourceCredentialsJson = (Map<String, Object>) json.get("source_credentials");
      sourceCredentialsType = (String) sourceCredentialsJson.get("type");
      quotaProjectId = (String) json.get("quota_project_id");
      universeDomain = (String) json.get("universe_domain");
      targetPrincipal = extractTargetPrincipal(serviceAccountImpersonationUrl);
      if (json.containsKey("scopes")) {
        scopes = ImmutableList.copyOf((List<String>) json.get("scopes"));
      }
    } catch (ClassCastException | NullPointerException | IllegalArgumentException e) {
      throw new CredentialFormatException("An invalid input stream was provided.", e);
    }

    GoogleCredentials sourceCredentials;
    if (GoogleCredentialsInfo.USER_CREDENTIALS.getFileType().equals(sourceCredentialsType)) {
      sourceCredentials = UserCredentials.fromJson(sourceCredentialsJson, transportFactory);
    } else if (GoogleCredentialsInfo.SERVICE_ACCOUNT_CREDENTIALS
        .getFileType()
        .equals(sourceCredentialsType)) {
      sourceCredentials =
          ServiceAccountCredentials.fromJson(sourceCredentialsJson, transportFactory);
    } else {
      throw new IOException(
          String.format(
              "A credential of type %s is not supported as source credential for impersonation.",
              sourceCredentialsType));
    }
    ImpersonatedCredentials.Builder builder = ImpersonatedCredentials.newBuilder();
    if (universeDomain != null && !universeDomain.trim().isEmpty()) {
      String sourceUniverseDomain = sourceCredentials.getUniverseDomain();
      if (!universeDomain.equals(sourceUniverseDomain)) {
        throw new IOException(
            String.format(
                "Universe domain %s in source credentials does not match %s universe domain"
                    + " set for impersonated credentials.",
                sourceUniverseDomain, universeDomain));
      }
      builder.setUniverseDomain(universeDomain);
    }
    return builder
        .setSourceCredentials(sourceCredentials)
        .setTargetPrincipal(targetPrincipal)
        .setDelegates(delegates)
        .setScopes(scopes)
        .setLifetime(DEFAULT_LIFETIME_IN_SECONDS)
        .setHttpTransportFactory(transportFactory)
        .setQuotaProjectId(quotaProjectId)
        .setIamEndpointOverride(serviceAccountImpersonationUrl)
        .build();
  }

  @Override
  public boolean createScopedRequired() {
    return this.scopes == null || this.scopes.isEmpty();
  }

  @Override
  public GoogleCredentials createScoped(Collection<String> scopes) {
    return toBuilder().setScopes(ImmutableList.copyOf(scopes)).setAccessToken(null).build();
  }

  @Override
  public CredentialTypeForMetrics getMetricsCredentialType() {
    return CredentialTypeForMetrics.IMPERSONATED_CREDENTIALS;
  }

  /**
   * This method is marked obsolete. There is no alternative to setting a custom calendar for the
   * Credential.
   *
   * <p>Clones the impersonated credentials with a new calendar.
   *
   * @param calendar the calendar that will be used by the new ImpersonatedCredentials instance when
   *     parsing the received expiration time of the refreshed access token
   * @return the cloned impersonated credentials with the given custom calendar
   */
  @ObsoleteApi("This method is obsolete and will be removed in a future release.")
  public ImpersonatedCredentials createWithCustomCalendar(Calendar calendar) {
    return toBuilder()
        .setScopes(this.scopes)
        .setLifetime(this.lifetime)
        .setDelegates(this.delegates)
        .setHttpTransportFactory(this.transportFactory)
        .setQuotaProjectId(this.quotaProjectId)
        .setIamEndpointOverride(this.iamEndpointOverride)
        .setCalendar(calendar)
        .build();
  }

  private ImpersonatedCredentials(Builder builder) throws IOException {
    super(builder);
    this.sourceCredentials = builder.getSourceCredentials();
    this.targetPrincipal = builder.getTargetPrincipal();
    this.delegates = builder.getDelegates();
    this.scopes = ImmutableList.copyOf(builder.getScopes());
    this.lifetime = builder.getLifetime();
    HttpTransportFactory builderTransportFactory = builder.getHttpTransportFactory();
    if (builderTransportFactory == null
        && this.sourceCredentials instanceof IdentityPoolCredentials
        && ((IdentityPoolCredentials) this.sourceCredentials).isMtlsConfigured()) {
      builderTransportFactory =
          ((IdentityPoolCredentials) this.sourceCredentials).getTransportFactory();
    }
    this.transportFactory =
        firstNonNull(
            builderTransportFactory,
            getFromServiceLoader(HttpTransportFactory.class, OAuth2Utils.HTTP_TRANSPORT_FACTORY));
    this.iamEndpointOverride = builder.iamEndpointOverride;
    this.transportFactoryClassName = this.transportFactory.getClass().getName();
    this.calendar = builder.getCalendar();
    if (this.delegates == null) {
      this.delegates = new ArrayList<>();
    }
    if (this.lifetime > TWELVE_HOURS_IN_SECONDS) {
      throw new IllegalStateException("lifetime must be less than or equal to 43200");
    }

    this.name = GoogleCredentialsInfo.IMPERSONATED_CREDENTIALS.getCredentialName();
    this.principal = builder.targetPrincipal;

    // Do not expect explicit universe domain, throw exception if the explicit universe domain
    // does not match the source credential.
    // Do nothing if it matches the source credential
    if (isExplicitUniverseDomain()
        && !this.sourceCredentials.getUniverseDomain().equals(builder.getUniverseDomain())) {
      throw new IllegalStateException(
          String.format(
              "Universe domain %s in source credentials "
                  + "does not match %s universe domain set for impersonated credentials.",
              this.sourceCredentials.getUniverseDomain(), builder.getUniverseDomain()));
    }
  }

  /**
   * Gets the universe domain for the credential.
   *
   * @return the universe domain from source credentials
   */
  @Override
  public String getUniverseDomain() throws IOException {
    return this.sourceCredentials.getUniverseDomain();
  }

  private ExternalAccountCredentials ensureExternalSourceScoped() {
    synchronized (this) {
      Collection<String> currentScopes =
          ((ExternalAccountCredentials) this.sourceCredentials).getScopes();
      if (currentScopes == null || !currentScopes.contains(OAuth2Utils.CLOUD_PLATFORM_SCOPE)) {
        List<String> updatedScopes =
            currentScopes != null ? new ArrayList<>(currentScopes) : new ArrayList<>();
        updatedScopes.add(OAuth2Utils.CLOUD_PLATFORM_SCOPE);
        // createScoped() copies any existing access token, which was minted without
        // CLOUD_PLATFORM_SCOPE. Clear it so refreshIfExpired() mints a correctly scoped token.
        this.sourceCredentials =
            this.sourceCredentials.createScoped(updatedScopes).toBuilder()
                .setAccessToken(null)
                .build();
      }
      return (ExternalAccountCredentials) this.sourceCredentials;
    }
  }

  /**
   * Thrown when IAM rejects a cached STS token with a 401, signaling to {@link
   * IdentityPoolCredentials} that a retry should mint a fresh STS token even if the certificate has
   * not changed.
   */
  static final class CachedStsTokenRejectedException extends IOException {
    private static final long serialVersionUID = 1L;

    CachedStsTokenRejectedException(String message, Throwable cause) {
      super(message, cause);
    }
  }

  @Override
  public AccessToken refreshAccessToken() throws IOException {
    if (this.sourceCredentials instanceof ExternalAccountCredentials) {
      ensureExternalSourceScoped();
    }
    if (this.sourceCredentials instanceof IdentityPoolCredentials) {
      IdentityPoolCredentials identityPoolSource = (IdentityPoolCredentials) this.sourceCredentials;
      if (identityPoolSource.hasMtlsProviderForImpersonation()
          && OAuth2Utils.isDefaultOrMtlsTransportFactory(this.transportFactory)) {
        return identityPoolSource.refreshImpersonatedAccessTokenWithRetry(this);
      }
    }
    return refreshAccessToken(null);
  }

  private boolean isCachedStsTokenReusable(
      ExternalAccountCredentials externalSource, @Nullable KeyStore currentKeyStore) {
    AccessToken token = this.cachedStsAccessToken;
    if (token == null) {
      return false;
    }
    Date expirationTime = token.getExpirationTime();
    if (expirationTime != null) {
      long remainingMillis = expirationTime.getTime() - externalSource.clock.currentTimeMillis();
      if (remainingMillis <= externalSource.getExpirationMargin().toMillis()) {
        return false;
      }
    }
    if (currentKeyStore == null) {
      return this.cachedStsKeyStore == null;
    }
    return this.cachedStsKeyStore != null
        && !OAuth2Utils.hasCertificateChanged(this.cachedStsKeyStore, currentKeyStore);
  }

  /**
   * Refreshes the access token using the specified transport factory for per-cycle transport
   * pinning.
   *
   * @param cycleTransportFactory the HTTP transport factory to use, or {@code null} to use this
   *     instance's configured transport factory without overriding source credential transport
   * @return the refreshed access token
   * @throws IOException if token refresh fails
   */
  AccessToken refreshAccessToken(@Nullable HttpTransportFactory cycleTransportFactory)
      throws IOException {
    KeyStore pinnedKeyStore =
        cycleTransportFactory instanceof MtlsHttpTransportFactory
            ? ((MtlsHttpTransportFactory) cycleTransportFactory).getKeyStore()
            : null;
    return refreshAccessToken(cycleTransportFactory, pinnedKeyStore);
  }

  /**
   * Refreshes the access token using the specified transport factory and pinned {@link KeyStore}
   * for per-cycle transport pinning.
   *
   * @param cycleTransportFactory the HTTP transport factory to use, or {@code null} to use this
   *     instance's configured transport factory without overriding source credential transport
   * @param pinnedKeyStore the {@link KeyStore} snapshot associated with {@code
   *     cycleTransportFactory}, or {@code null} if not using per-cycle mTLS pinning
   * @return the refreshed access token
   * @throws IOException if token refresh fails
   */
  AccessToken refreshAccessToken(
      @Nullable HttpTransportFactory cycleTransportFactory, @Nullable KeyStore pinnedKeyStore)
      throws IOException {
    if (cycleTransportFactory != null) {
      // readObject() defers the certificate load, leaving a keyless MtlsHttpTransportFactory.
      // Upgrade it to the pinned factory so sign() and idTokenWithAudience() can use mTLS.
      if (OAuth2Utils.isKeylessMtlsTransportFactory(this.transportFactory)) {
        this.transportFactory = cycleTransportFactory;
      }
    }
    HttpTransportFactory baseTransportFactory =
        firstNonNull(cycleTransportFactory, this.transportFactory);
    HttpTransportFactory effectiveTransportFactory = baseTransportFactory;
    HttpCredentialsAdapter adapter;
    // Set only when the IAM endpoint domain differs from getUniverseDomain() (mTLS) or after a
    // bound-token retry re-resolves the target.
    String iamEndpointDomain = null;
    IamUtils.IamCallTarget boundTokenTarget = null;
    String boundTokenUniverseDomain = null;
    AccessToken intermediateAccessTokenForCache = null;
    boolean usedCachedStsToken = false;
    if (this.sourceCredentials instanceof ExternalAccountCredentials) {
      ExternalAccountCredentials externalSource = ensureExternalSourceScoped();
      if (cycleTransportFactory == null || !(externalSource instanceof IdentityPoolCredentials)) {
        try {
          externalSource.refreshIfExpired();
        } catch (IOException e) {
          throw new IOException("Unable to refresh sourceCredentials", e);
        }
        adapter = new HttpCredentialsAdapter(externalSource);
      } else {
        IdentityPoolCredentials identityPoolSource = (IdentityPoolCredentials) externalSource;
        AccessToken intermediateAccessToken = null;
        synchronized (this) {
          if (isCachedStsTokenReusable(identityPoolSource, pinnedKeyStore)) {
            intermediateAccessToken = this.cachedStsAccessToken;
            usedCachedStsToken = true;
          }
        }
        if (intermediateAccessToken == null) {
          try {
            intermediateAccessToken =
                identityPoolSource.refreshAccessToken(effectiveTransportFactory, pinnedKeyStore);
          } catch (IOException e) {
            throw new IOException("Unable to refresh sourceCredentials", e);
          }
        }
        intermediateAccessTokenForCache = intermediateAccessToken;
        final AccessToken tokenToUse = intermediateAccessToken;
        GoogleCredentials authCredentials =
            new GoogleCredentials(
                GoogleCredentials.newBuilder()
                    .setQuotaProjectId(identityPoolSource.getQuotaProjectId())
                    .setUniverseDomain(identityPoolSource.getUniverseDomain())) {
              @Override
              public AccessToken refreshAccessToken() {
                return tokenToUse;
              }
            };
        adapter = new HttpCredentialsAdapter(authCredentials);
      }
    } else {
      if (this.sourceCredentials.getAccessToken() == null) {
        // Apply the `CLOUD_PLATFORM_SCOPE` to access the iamcredentials endpoint
        this.sourceCredentials =
            this.sourceCredentials.createScoped(
                Collections.singletonList(OAuth2Utils.CLOUD_PLATFORM_SCOPE));
      }

      // skip for SA with SSJ flow because it uses self-signed JWT
      // and will get refreshed at initialize request step
      // run for other source credential types or SA with GDU assert flow
      if (!(this.sourceCredentials instanceof ServiceAccountCredentials)
          || (isDefaultUniverseDomain()
              && ((ServiceAccountCredentials) this.sourceCredentials)
                  .shouldUseAssertionFlowForGdu())) {
        try {
          this.sourceCredentials.refreshIfExpired();
        } catch (IOException e) {
          throw new IOException("Unable to refresh sourceCredentials", e);
        }
      }
      adapter = new HttpCredentialsAdapter(sourceCredentials);
      if (this.iamEndpointOverride == null) {
        // A certificate-bound agent identity token must be sent over mTLS to the mTLS endpoint.
        boundTokenUniverseDomain = getUniverseDomain();
        try {
          boundTokenTarget =
              IamUtils.resolveCallTarget(
                  this.sourceCredentials, baseTransportFactory, boundTokenUniverseDomain);
        } catch (IOException e) {
          throw new IOException("Unable to refresh sourceCredentials", e);
        }
        if (boundTokenTarget.usesMtls()) {
          adapter = new HttpCredentialsAdapter(boundTokenTarget.credentials);
          effectiveTransportFactory = boundTokenTarget.transportFactory;
          iamEndpointDomain = boundTokenTarget.endpointDomain;
        }
      }
    }

    JsonObjectParser parser = new JsonObjectParser(OAuth2Utils.JSON_FACTORY);
    Map<String, Object> body =
        ImmutableMap.of(
            "delegates", this.delegates, "scope", this.scopes, "lifetime", this.lifetime + "s");

    HttpResponse response = null;
    IOException firstAttemptException = null;
    boolean disableAdapterRetry =
        (cycleTransportFactory != null
                && this.sourceCredentials instanceof ExternalAccountCredentials)
            || iamEndpointDomain != null;
    for (int attempt = 0; ; attempt++) {
      HttpTransport httpTransport = effectiveTransportFactory.create();
      HttpRequestFactory requestFactory = httpTransport.createRequestFactory();

      String endpointUrl =
          this.iamEndpointOverride != null
              ? this.iamEndpointOverride
              : String.format(
                  IamUtils.IAM_ACCESS_TOKEN_ENDPOINT_FORMAT,
                  iamEndpointDomain != null ? iamEndpointDomain : getUniverseDomain(),
                  this.targetPrincipal);

      GenericUrl url = new GenericUrl(endpointUrl);

      HttpContent requestContent = new JsonHttpContent(parser.getJsonFactory(), body);
      HttpRequest request = requestFactory.buildPostRequest(url, requestContent);
      // Disable automatic logging by google-http-java-client to prevent leakage of sensitive
      // tokens. Client Library Debug Logging via LoggingUtils is used instead.
      request.setLoggingEnabled(false);
      adapter.initialize(request);
      if (disableAdapterRetry) {
        // Disable HttpCredentialsAdapter's default 401 retry when the request uses a pinned
        // single-token credential (whose refresh() is a no-op): for ExternalAccountCredentials so
        // 401 responses propagate to IdentityPoolCredentials to re-snapshot the certificate and
        // retry the full cycle, and for bound agent-identity tokens so an outer single refresh
        // re-pairs the new token with its certificate instead of resending the rejected token
        // 10 times.
        request.setUnsuccessfulResponseHandler(null);
      }
      request.setParser(parser);
      MetricsUtils.setMetricsHeader(
          request,
          MetricsUtils.getGoogleCredentialsMetricsHeader(
              RequestType.ACCESS_TOKEN_REQUEST, getMetricsCredentialType()));

      try {
        LoggingUtils.logRequest(
            request, LOGGER_PROVIDER, "Sending request to refresh access token");
        response = request.execute();
        break;
      } catch (IOException e) {
        if (attempt == 0
            && boundTokenTarget != null
            && boundTokenTarget.usesMtls()
            && boundTokenUniverseDomain != null
            && OAuth2Utils.isUnauthorizedException(e)) {
          IamUtils.IamCallTarget retryTarget =
              IamUtils.refreshAndResolveRetryTarget(
                  this.sourceCredentials,
                  baseTransportFactory,
                  boundTokenUniverseDomain,
                  boundTokenTarget);
          if (retryTarget != null) {
            firstAttemptException = e;
            adapter = new HttpCredentialsAdapter(retryTarget.credentials);
            effectiveTransportFactory = retryTarget.transportFactory;
            iamEndpointDomain = retryTarget.endpointDomain;
            disableAdapterRetry = true;
            continue;
          }
        }
        if (cycleTransportFactory != null) {
          synchronized (this) {
            if (usedCachedStsToken
                && this.cachedStsAccessToken == intermediateAccessTokenForCache) {
              this.cachedStsAccessToken = null;
              this.cachedStsKeyStore = null;
            }
          }
          if (usedCachedStsToken && OAuth2Utils.isUnauthorizedException(e)) {
            throw new CachedStsTokenRejectedException("Error requesting access token", e);
          }
        }
        IOException error = new IOException("Error requesting access token", e);
        if (firstAttemptException != null) {
          error.addSuppressed(firstAttemptException);
        }
        throw error;
      }
    }

    if (cycleTransportFactory != null
        && !usedCachedStsToken
        && intermediateAccessTokenForCache != null) {
      synchronized (this) {
        this.cachedStsAccessToken = intermediateAccessTokenForCache;
        this.cachedStsKeyStore = pinnedKeyStore;
      }
    }

    GenericData responseData;
    try {
      LoggingUtils.logResponse(
          response, LOGGER_PROVIDER, "Received response for refresh access token");
      responseData = response.parseAs(GenericData.class);
      LoggingUtils.logResponsePayload(
          responseData, LOGGER_PROVIDER, "Response payload for access token");
    } finally {
      response.disconnect();
    }

    String accessToken =
        OAuth2Utils.validateString(responseData, "accessToken", "Expected to find an accessToken");
    String expireTime =
        OAuth2Utils.validateString(responseData, "expireTime", "Expected to find an expireTime");

    Instant expirationInstant;
    try {
      if (calendar != null) {
        // For backward compatibility, if a custom calendar is set, use its timezone
        // and convert it to an Instant
        expirationInstant =
            Instant.from(
                DateTimeFormatter.ISO_INSTANT
                    .withZone(calendar.getTimeZone().toZoneId())
                    .parse(expireTime));
      } else {
        expirationInstant = Instant.parse(expireTime);
      }
    } catch (DateTimeException e) {
      throw new IOException("Error parsing expireTime: " + expireTime, e);
    }
    return new AccessToken(accessToken, Date.from(expirationInstant));
  }

  /**
   * Returns an IdToken for the current Credential.
   *
   * <p>The {@code generateIdToken} request to the IAM Credentials API is authenticated using {@link
   * #getSourceCredentials() sourceCredentials}. To specify a quota project ({@code
   * x-goog-user-project} header) for the {@code generateIdToken} call itself, configure the quota
   * project ID on {@code sourceCredentials} rather than on this {@code ImpersonatedCredentials}
   * instance.
   *
   * @param targetAudience the audience field for the issued ID token
   * @param options credential specific options for the token. For example, an ID token for an
   *     ImpersonatedCredentials can return the email address within the token claims if
   *     "ImpersonatedCredentials.INCLUDE_EMAIL" is provided as a list option.<br>
   *     Only one option value is supported: "ImpersonatedCredentials.INCLUDE_EMAIL" If no options
   *     are set, the default excludes the "includeEmail" attribute in the API request.
   * @return IdToken object which includes the raw id_token, expiration, and audience
   * @throws IOException if the attempt to get an ID token failed
   */
  @Override
  public IdToken idTokenWithAudience(
      String targetAudience, @Nullable List<IdTokenProvider.Option> options) throws IOException {
    boolean includeEmail =
        options != null && options.contains(IdTokenProvider.Option.INCLUDE_EMAIL);
    if (this.iamEndpointOverride != null) {
      return IamUtils.getIdToken(
          getIamEndpoint(IamUtils.IAM_ID_TOKEN_ENDPOINT_FORMAT, GENERATE_ID_TOKEN_ACTION),
          sourceCredentials,
          transportFactory.create(),
          targetAudience,
          includeEmail,
          ImmutableMap.of("delegates", this.delegates),
          getMetricsCredentialType());
    }
    return IamUtils.getIdToken(
        getAccount(),
        sourceCredentials,
        transportFactory,
        targetAudience,
        includeEmail,
        ImmutableMap.of("delegates", this.delegates),
        getMetricsCredentialType(),
        getUniverseDomain());
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        sourceCredentials,
        targetPrincipal,
        delegates,
        scopes,
        lifetime,
        quotaProjectId,
        iamEndpointOverride);
  }

  /**
   * Returns a string representation of this credential.
   *
   * <p><b>Security Warning:</b> The output of this method includes the source credentials which may
   * recursively contain sensitive fields such as access tokens. Do not log this output in
   * production environments as it may expose sensitive credentials.
   */
  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("sourceCredentials", sourceCredentials)
        .add("targetPrincipal", targetPrincipal)
        .add("delegates", delegates)
        .add("scopes", scopes)
        .add("lifetime", lifetime)
        .add("transportFactoryClassName", transportFactoryClassName)
        .add("quotaProjectId", quotaProjectId)
        .add("iamEndpointOverride", iamEndpointOverride)
        .toString();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof ImpersonatedCredentials)) {
      return false;
    }
    if (!super.equals(obj)) {
      return false;
    }
    ImpersonatedCredentials other = (ImpersonatedCredentials) obj;
    return Objects.equals(this.sourceCredentials, other.sourceCredentials)
        && Objects.equals(this.targetPrincipal, other.targetPrincipal)
        && Objects.equals(this.delegates, other.delegates)
        && Objects.equals(this.scopes, other.scopes)
        && Objects.equals(this.lifetime, other.lifetime)
        && Objects.equals(this.transportFactoryClassName, other.transportFactoryClassName)
        && Objects.equals(this.quotaProjectId, other.quotaProjectId)
        && Objects.equals(this.iamEndpointOverride, other.iamEndpointOverride);
  }

  @Override
  public Builder toBuilder() {
    return new Builder(this);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static class Builder extends GoogleCredentials.Builder {

    private @Nullable GoogleCredentials sourceCredentials;
    private @Nullable String targetPrincipal;
    private @Nullable List<String> delegates;
    private @Nullable List<String> scopes;
    private int lifetime = DEFAULT_LIFETIME_IN_SECONDS;
    private @Nullable HttpTransportFactory transportFactory;
    private @Nullable String iamEndpointOverride;
    private @Nullable Calendar calendar = Calendar.getInstance();

    protected Builder() {}

    /**
     * @param sourceCredentials The source credentials to use for impersonation.
     * @param targetPrincipal The service account to impersonate.
     * @deprecated Use {@link #Builder(ImpersonatedCredentials)} instead. This constructor will be
     *     removed in a future release.
     */
    @Deprecated
    protected Builder(GoogleCredentials sourceCredentials, String targetPrincipal) {
      this.sourceCredentials = sourceCredentials;
      this.targetPrincipal = targetPrincipal;
    }

    protected Builder(ImpersonatedCredentials credentials) {
      super(credentials);
      this.sourceCredentials = credentials.sourceCredentials;
      this.targetPrincipal = credentials.targetPrincipal;
      this.delegates = credentials.delegates;
      this.scopes = credentials.scopes;
      this.lifetime = credentials.lifetime;
      this.transportFactory = credentials.transportFactory;
      this.iamEndpointOverride = credentials.iamEndpointOverride;
    }

    @CanIgnoreReturnValue
    public Builder setSourceCredentials(GoogleCredentials sourceCredentials) {
      this.sourceCredentials = sourceCredentials;
      return this;
    }

    public @Nullable GoogleCredentials getSourceCredentials() {
      return this.sourceCredentials;
    }

    @CanIgnoreReturnValue
    public Builder setTargetPrincipal(String targetPrincipal) {
      this.targetPrincipal = targetPrincipal;
      return this;
    }

    public @Nullable String getTargetPrincipal() {
      return this.targetPrincipal;
    }

    @CanIgnoreReturnValue
    public Builder setDelegates(@Nullable List<String> delegates) {
      this.delegates = delegates;
      return this;
    }

    public @Nullable List<String> getDelegates() {
      return this.delegates;
    }

    /**
     * Set the scopes to be applied on the impersonated token and not on the source credential. This
     * user configuration has precedence over the scopes listed in the source credential json file.
     *
     * @param scopes List of scopes to apply to the impersonated token
     */
    @CanIgnoreReturnValue
    public Builder setScopes(List<String> scopes) {
      Preconditions.checkNotNull(scopes, "Scopes cannot be null");
      this.scopes = scopes;
      return this;
    }

    /**
     * @return List of scopes to be applied to the impersonated token.
     */
    public @Nullable List<String> getScopes() {
      return this.scopes;
    }

    @CanIgnoreReturnValue
    public Builder setLifetime(int lifetime) {
      this.lifetime = lifetime == 0 ? DEFAULT_LIFETIME_IN_SECONDS : lifetime;
      return this;
    }

    public int getLifetime() {
      return this.lifetime;
    }

    @CanIgnoreReturnValue
    public Builder setHttpTransportFactory(@Nullable HttpTransportFactory transportFactory) {
      this.transportFactory = transportFactory;
      return this;
    }

    public @Nullable HttpTransportFactory getHttpTransportFactory() {
      return transportFactory;
    }

    /**
     * Sets the quota project ID applied to downstream API requests made with the impersonated
     * credentials (sent via the {@code x-goog-user-project} header).
     *
     * <p>Note: This quota project ID is not sent on the IAM Credentials API calls ({@code
     * generateAccessToken} or {@code generateIdToken}) used to mint tokens, because those requests
     * are authenticated using {@code sourceCredentials}. To specify a quota project for the IAM
     * Credentials API requests, set the quota project ID on {@code sourceCredentials} instead.
     *
     * @param quotaProjectId the project ID used for quota and billing purposes on downstream
     *     requests
     * @return the builder
     */
    @Override
    @CanIgnoreReturnValue
    public Builder setQuotaProjectId(@Nullable String quotaProjectId) {
      super.setQuotaProjectId(quotaProjectId);
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setIamEndpointOverride(@Nullable String iamEndpointOverride) {
      this.iamEndpointOverride = iamEndpointOverride;
      return this;
    }

    public @Nullable String getIamEndpointOverride() {
      return this.iamEndpointOverride;
    }

    /**
     * This method is marked obsolete. There is no alternative to setting a custom calendar for the
     * Credential.
     *
     * <p>Sets the calendar to be used for parsing the expiration time.
     *
     * @param calendar the calendar to use
     * @return the builder
     */
    @CanIgnoreReturnValue
    @ObsoleteApi("This method is obsolete and will be removed in a future release.")
    public Builder setCalendar(@Nullable Calendar calendar) {
      this.calendar = calendar;
      return this;
    }

    /**
     * This method is marked obsolete. There is no alternative to getting a custom calendar for the
     * Credential.
     *
     * <p>Returns the calendar to be used for parsing the expiration time.
     *
     * @return the calendar
     */
    @ObsoleteApi("This method is obsolete and will be removed in a future release.")
    public @Nullable Calendar getCalendar() {
      return this.calendar;
    }

    @Override
    public ImpersonatedCredentials build() {
      try {
        return new ImpersonatedCredentials(this);
      } catch (IOException e) {
        // throwing exception would be breaking change. catching instead.
        // this should never happen.
        throw new IllegalStateException(e);
      }
    }
  }

  private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
    input.defaultReadObject();
    transportFactory = newInstance(transportFactoryClassName);
    if (this.sourceCredentials instanceof IdentityPoolCredentials
        && OAuth2Utils.isKeylessMtlsTransportFactory(this.transportFactory)) {
      HttpTransportFactory sourceTransportFactory =
          ((IdentityPoolCredentials) this.sourceCredentials).getTransportFactory();
      if (OAuth2Utils.hasMtlsKeyStore(sourceTransportFactory)) {
        this.transportFactory = sourceTransportFactory;
      }
    }
  }
}

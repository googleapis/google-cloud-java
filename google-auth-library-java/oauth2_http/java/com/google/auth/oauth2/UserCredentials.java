/*
 * Copyright 2015, Google Inc. All rights reserved.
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

import static com.google.auth.oauth2.OAuth2Utils.JSON_FACTORY;
import static com.google.common.base.MoreObjects.firstNonNull;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.UrlEncodedContent;
import com.google.api.client.json.GenericJson;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.util.GenericData;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.MetricsUtils.RequestType;
import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** OAuth2 Credentials representing a user's identity and consent. */
@NullMarked
public class UserCredentials extends GoogleCredentials implements IdTokenProvider {

  private static final String GRANT_TYPE = "refresh_token";
  private static final String PARSE_ERROR_PREFIX = "Error parsing token refresh response. ";
  private static final long serialVersionUID = -4800758775038679176L;
  private static final LoggerProvider LOGGER_PROVIDER =
      LoggerProvider.forClazz(UserCredentials.class);

  private final String clientId;
  private final String clientSecret;
  private final @Nullable String refreshToken;
  private final URI tokenServerUri;
  private final String transportFactoryClassName;

  private transient HttpTransportFactory transportFactory;

  /**
   * Internal constructor
   *
   * @param builder A builder for {@link UserCredentials} See {@link UserCredentials.Builder}
   */
  private UserCredentials(Builder builder) {
    super(builder);
    this.clientId = Preconditions.checkNotNull(builder.clientId);
    this.clientSecret = Preconditions.checkNotNull(builder.clientSecret);
    this.refreshToken = builder.refreshToken;
    this.transportFactory =
        firstNonNull(
            builder.transportFactory,
            getFromServiceLoader(HttpTransportFactory.class, OAuth2Utils.HTTP_TRANSPORT_FACTORY));
    this.tokenServerUri =
        (builder.tokenServerUri == null) ? OAuth2Utils.TOKEN_SERVER_URI : builder.tokenServerUri;
    this.transportFactoryClassName = this.transportFactory.getClass().getName();
    if (builder.getAccount() != null) {
      this.principal = builder.getAccount();
    }

    this.name = GoogleCredentialsInfo.USER_CREDENTIALS.getCredentialName();

    Preconditions.checkState(
        builder.getAccessToken() != null || builder.refreshToken != null,
        "Either accessToken or refreshToken must not be null");
  }

  @Override
  public CredentialTypeForMetrics getMetricsCredentialType() {
    return CredentialTypeForMetrics.USER_CREDENTIALS;
  }

  /**
   * Returns user credentials defined by JSON contents using the format supported by the Cloud SDK.
   *
   * @param json a map from the JSON representing the credentials.
   * @param transportFactory HTTP transport factory, creates the transport used to get access
   *     tokens.
   * @return the credentials defined by the JSON.
   * @throws IOException if the credential cannot be created from the JSON.
   */
  static UserCredentials fromJson(Map<String, Object> json, HttpTransportFactory transportFactory)
      throws IOException {
    String clientId = (String) json.get("client_id");
    String clientSecret = (String) json.get("client_secret");
    String refreshToken = (String) json.get("refresh_token");
    String quotaProjectId = (String) json.get("quota_project_id");
    if (clientId == null || clientSecret == null || refreshToken == null) {
      throw new IOException(
          "Error reading user credential from JSON, "
              + " expecting 'client_id', 'client_secret' and 'refresh_token'.");
    }
    // currently "token_uri" is not a default field and needs to be added to json file manually
    String tokenUrl = (String) json.get("token_uri");
    URI tokenUri = (tokenUrl == null || tokenUrl.isEmpty()) ? null : URI.create(tokenUrl);
    String universeDomain = (String) json.get("universe_domain");
    if (universeDomain != null
        && !universeDomain.trim().isEmpty()
        && !Credentials.GOOGLE_DEFAULT_UNIVERSE.equals(universeDomain)) {
      throw new IOException(
          String.format(
              "UserCredentials are not supported in universes other than %s (configured"
                  + " universe_domain: %s).",
              Credentials.GOOGLE_DEFAULT_UNIVERSE, universeDomain));
    }
    String account = null;
    if (json.containsKey("account")) {
      account = (String) json.get("account");
    }
    UserCredentials.Builder builder =
        UserCredentials.newBuilder()
            .setClientId(clientId)
            .setClientSecret(clientSecret)
            .setRefreshToken(refreshToken)
            .setAccessToken(null)
            .setHttpTransportFactory(transportFactory)
            .setTokenServerUri(tokenUri)
            .setQuotaProjectId(quotaProjectId)
            .setAccount(account);
    if (universeDomain != null && !universeDomain.trim().isEmpty()) {
      builder.setUniverseDomain(universeDomain);
    }
    return builder.build();
  }

  /**
   * Returns credentials defined by a JSON file stream using the format supported by the Cloud SDK.
   *
   * @param credentialsStream the stream with the credential definition.
   * @return the credential defined by the credentialsStream.
   * @throws IOException if the credential cannot be created from the stream.
   */
  public static UserCredentials fromStream(InputStream credentialsStream) throws IOException {
    return fromStream(credentialsStream, OAuth2Utils.HTTP_TRANSPORT_FACTORY);
  }

  /**
   * Returns credentials defined by a JSON file stream using the format supported by the Cloud SDK.
   *
   * @param credentialsStream the stream with the credential definition.
   * @param transportFactory HTTP transport factory, creates the transport used to get access
   *     tokens.
   * @return the credential defined by the credentialsStream.
   * @throws IOException if the credential cannot be created from the stream.
   */
  public static UserCredentials fromStream(
      InputStream credentialsStream, HttpTransportFactory transportFactory) throws IOException {
    Preconditions.checkNotNull(transportFactory);
    GenericJson fileContents = parseJsonInputStream(credentialsStream);
    String fileType = extractFromJson(fileContents, "type");
    if (fileType.equals(GoogleCredentialsInfo.USER_CREDENTIALS.getFileType())) {
      return fromJson(fileContents, transportFactory);
    }
    throw new IOException(
        String.format(
            "Error reading credentials from stream, 'type' value '%s' not recognized."
                + " Expecting '%s'.",
            fileType, GoogleCredentialsInfo.USER_CREDENTIALS.getFileType()));
  }

  /** Refreshes the OAuth2 access token by getting a new access token from the refresh token */
  @Override
  public AccessToken refreshAccessToken() throws IOException {
    GenericData responseData = doRefreshAccessToken();
    String accessToken =
        OAuth2Utils.validateString(responseData, "access_token", PARSE_ERROR_PREFIX);
    int expiresInSeconds =
        OAuth2Utils.validateInt32(responseData, "expires_in", PARSE_ERROR_PREFIX);
    long expiresAtMilliseconds = clock.currentTimeMillis() + expiresInSeconds * 1000;
    String scopes =
        OAuth2Utils.validateOptionalString(
            responseData, OAuth2Utils.TOKEN_RESPONSE_SCOPE, PARSE_ERROR_PREFIX);
    return AccessToken.newBuilder()
        .setExpirationTime(new Date(expiresAtMilliseconds))
        .setTokenValue(accessToken)
        .setScopes(scopes)
        .build();
  }

  /**
   * Returns the OIDC ID token included in an OAuth 2.0 token refresh response.
   *
   * <p>Both {@code targetAudience} and {@code options} are ignored because <a
   * href="https://docs.cloud.google.com/docs/authentication/token-types#user-id-tokens">user ID
   * tokens</a> are always scoped to the OAuth client ID rather than a custom audience. To obtain an
   * audience-scoped ID token during local development, wrap these credentials in {@link
   * ImpersonatedCredentials} (see <a
   * href="https://docs.cloud.google.com/docs/authentication/get-id-token#impersonation">Generate an
   * ID token by impersonating a service account</a>) or configure <a
   * href="https://docs.cloud.google.com/docs/authentication/set-up-adc-local-dev-environment#sa-impersonation">ADC
   * with service account impersonation</a> ({@code gcloud auth application-default login
   * --impersonate-service-account=SERVICE_ACCOUNT_EMAIL}).
   *
   * <p>Throws {@code IllegalStateException} if this credential has no refresh token.
   *
   * @param targetAudience ignored by {@code UserCredentials}
   * @param options ignored by {@code UserCredentials}
   * @return the {@link IdToken} returned by the refresh token response
   * @throws IOException if the refresh request fails, the configured universe domain is not the
   *     default Google universe, or the token response does not include an {@code id_token}
   */
  @Override
  public IdToken idTokenWithAudience(String targetAudience, List<Option> options)
      throws IOException {
    GenericData responseData = doRefreshAccessToken();
    String idTokenKey = "id_token";
    if (responseData.containsKey(idTokenKey)) {
      String idTokenString =
          OAuth2Utils.validateString(responseData, idTokenKey, PARSE_ERROR_PREFIX);
      return IdToken.create(idTokenString);
    }

    throw new IOException(
        "UserCredentials can obtain an id token only when authenticated through"
            + " gcloud running 'gcloud auth login --update-adc' or 'gcloud auth application-default"
            + " login'. The latter form would not work for Cloud Run, but would still generate an"
            + " id token.");
  }

  /**
   * Returns client ID of the credential from the console.
   *
   * @return client ID
   */
  public final String getClientId() {
    return clientId;
  }

  /**
   * Returns client secret of the credential from the console.
   *
   * @return client secret
   */
  public final String getClientSecret() {
    return clientSecret;
  }

  /**
   * Returns the refresh token resulting from a OAuth2 consent flow.
   *
   * @return refresh token
   */
  public final @Nullable String getRefreshToken() {
    return refreshToken;
  }

  /**
   * Does refresh access token request
   *
   * @return Refresh token response data
   */
  private GenericData doRefreshAccessToken() throws IOException {
    if (refreshToken == null) {
      throw new IllegalStateException(
          "UserCredentials instance cannot refresh because there is no refresh token.");
    }
    String universeDomain = getUniverseDomain();
    if (!Credentials.GOOGLE_DEFAULT_UNIVERSE.equals(universeDomain)) {
      throw new IOException(
          String.format(
              "UserCredentials refresh is only supported in %s (configured universe domain: %s).",
              Credentials.GOOGLE_DEFAULT_UNIVERSE, universeDomain));
    }
    GenericData tokenRequest = new GenericData();
    tokenRequest.set("client_id", clientId);
    tokenRequest.set("client_secret", clientSecret);
    tokenRequest.set("refresh_token", refreshToken);
    tokenRequest.set("grant_type", GRANT_TYPE);
    UrlEncodedContent content = new UrlEncodedContent(tokenRequest);

    HttpRequestFactory requestFactory = transportFactory.create().createRequestFactory();
    HttpRequest request = requestFactory.buildPostRequest(new GenericUrl(tokenServerUri), content);

    // Disable automatic logging by google-http-java-client to prevent leakage of sensitive tokens.
    // Client Library Debug Logging via LoggingUtils is used instead.
    request.setLoggingEnabled(false);

    MetricsUtils.setMetricsHeader(
        request,
        MetricsUtils.getGoogleCredentialsMetricsHeader(
            RequestType.UNTRACKED, getMetricsCredentialType()));
    request.setParser(new JsonObjectParser(JSON_FACTORY));
    HttpResponse response;

    try {
      LoggingUtils.logRequest(request, LOGGER_PROVIDER, "Sending request to refresh access token");
      response = request.execute();
      LoggingUtils.logResponse(
          response, LOGGER_PROVIDER, "Received response for refresh access token");
    } catch (HttpResponseException re) {
      throw GoogleAuthException.createWithTokenEndpointResponseException(re);
    } catch (IOException e) {
      throw GoogleAuthException.createWithTokenEndpointIOException(e);
    }

    GenericData data = response.parseAs(GenericData.class);

    LoggingUtils.logResponsePayload(data, LOGGER_PROVIDER, "Response payload for access token");
    return data;
  }

  /**
   * Returns the instance of InputStream containing the following user credentials in JSON format: -
   * RefreshToken - ClientId - ClientSecret - ServerTokenUri
   *
   * @return user credentials stream
   */
  private InputStream getUserCredentialsStream() throws IOException {
    GenericJson json = new GenericJson();
    json.put("type", GoogleCredentialsInfo.USER_CREDENTIALS.getFileType());
    if (refreshToken != null) {
      json.put("refresh_token", refreshToken);
    }
    json.put("token_server_uri", tokenServerUri);
    json.put("client_id", clientId);
    json.put("client_secret", clientSecret);
    if (quotaProjectId != null) {
      json.put("quota_project_id", quotaProjectId);
    }
    json.setFactory(JSON_FACTORY);
    String text = json.toPrettyString();
    return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Saves the end user credentials into the given file path.
   *
   * @param filePath Path to file where to store the credentials
   * @throws IOException An error storing the credentials.
   */
  public void save(String filePath) throws IOException {
    OAuth2Utils.writeInputStreamToFile(getUserCredentialsStream(), filePath);
  }

  @Override
  public int hashCode() {
    // We include access token explicitly here for backwards compatibility.
    // For the rest of the credentials we don't include it because Credentials are
    // equivalent with different valid active tokens if main and parent fields are equal.
    return Objects.hash(
        super.hashCode(),
        getAccessToken(),
        clientId,
        clientSecret,
        refreshToken,
        tokenServerUri,
        transportFactoryClassName,
        quotaProjectId);
  }

  /**
   * Returns a string representation of this credential.
   *
   * <p><b>Security Warning:</b> The output of this method includes sensitive fields such as the
   * refresh token and request metadata containing the raw Bearer access token. Do not log this
   * output in production environments as it may expose sensitive credentials.
   */
  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("requestMetadata", getRequestMetadataInternal())
        .add("temporaryAccess", getAccessToken())
        .add("clientId", clientId)
        .add("refreshToken", refreshToken)
        .add("tokenServerUri", tokenServerUri)
        .add("transportFactoryClassName", transportFactoryClassName)
        .add("quotaProjectId", quotaProjectId)
        .toString();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof UserCredentials)) {
      return false;
    }

    UserCredentials other = (UserCredentials) obj;
    return super.equals(other)
        && Objects.equals(this.getAccessToken(), other.getAccessToken())
        && Objects.equals(this.clientId, other.clientId)
        && Objects.equals(this.clientSecret, other.clientSecret)
        && Objects.equals(this.refreshToken, other.refreshToken)
        && Objects.equals(this.tokenServerUri, other.tokenServerUri)
        && Objects.equals(this.transportFactoryClassName, other.transportFactoryClassName)
        && Objects.equals(this.quotaProjectId, other.quotaProjectId);
  }

  private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
    input.defaultReadObject();
    transportFactory = newInstance(transportFactoryClassName);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  @Override
  public Builder toBuilder() {
    return new Builder(this);
  }

  public static class Builder extends GoogleCredentials.Builder {

    private @Nullable String clientId;
    private @Nullable String clientSecret;
    private @Nullable String refreshToken;
    private @Nullable URI tokenServerUri;
    private @Nullable String account;
    private @Nullable HttpTransportFactory transportFactory;

    protected Builder() {}

    protected Builder(UserCredentials credentials) {
      super(credentials);
      this.clientId = credentials.clientId;
      this.clientSecret = credentials.clientSecret;
      this.refreshToken = credentials.refreshToken;
      this.transportFactory = credentials.transportFactory;
      this.tokenServerUri = credentials.tokenServerUri;
      this.account = credentials.principal;
    }

    @CanIgnoreReturnValue
    public Builder setClientId(String clientId) {
      this.clientId = clientId;
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setClientSecret(String clientSecret) {
      this.clientSecret = clientSecret;
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setRefreshToken(String refreshToken) {
      this.refreshToken = refreshToken;
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setTokenServerUri(@Nullable URI tokenServerUri) {
      this.tokenServerUri = tokenServerUri;
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setHttpTransportFactory(HttpTransportFactory transportFactory) {
      this.transportFactory = transportFactory;
      return this;
    }

    @CanIgnoreReturnValue
    Builder setAccount(@Nullable String account) {
      this.account = account;
      return this;
    }

    @Override
    @CanIgnoreReturnValue
    public Builder setAccessToken(@Nullable AccessToken token) {
      super.setAccessToken(token);
      return this;
    }

    @Override
    @CanIgnoreReturnValue
    public Builder setExpirationMargin(Duration expirationMargin) {
      super.setExpirationMargin(expirationMargin);
      return this;
    }

    @Override
    @CanIgnoreReturnValue
    public Builder setRefreshMargin(Duration refreshMargin) {
      super.setRefreshMargin(refreshMargin);
      return this;
    }

    @Override
    @CanIgnoreReturnValue
    public Builder setQuotaProjectId(@Nullable String quotaProjectId) {
      super.setQuotaProjectId(quotaProjectId);
      return this;
    }

    public @Nullable String getClientId() {
      return clientId;
    }

    public @Nullable String getClientSecret() {
      return clientSecret;
    }

    public @Nullable String getRefreshToken() {
      return refreshToken;
    }

    public @Nullable URI getTokenServerUri() {
      return tokenServerUri;
    }

    @Nullable String getAccount() {
      return account;
    }

    public @Nullable HttpTransportFactory getHttpTransportFactory() {
      return transportFactory;
    }

    @Override
    public UserCredentials build() {
      return new UserCredentials(this);
    }
  }
}

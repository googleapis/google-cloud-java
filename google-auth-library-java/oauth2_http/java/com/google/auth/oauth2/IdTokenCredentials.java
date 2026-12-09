/*
 * Copyright 2019, Google LLC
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
 *    * Neither the name of Google LLC nor the names of its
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

import com.google.auth.Credentials;
import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Credentials that fetch, cache, and send a Google-signed OpenID Connect (OIDC) {@link IdToken} in
 * the HTTP {@code Authorization: Bearer} header of outgoing requests (the standard header format
 * for presenting a token as-is).
 *
 * <p>Use this class to call services that verify caller identity with an ID token rather than an
 * OAuth 2.0 API access token, such as Cloud Run or Identity-Aware Proxy (IAP) (see <a
 * href="https://docs.cloud.google.com/docs/authentication/get-id-token">Get an ID token</a>). Each
 * token is issued for one target service, set as its {@code aud} (audience) claim. Only <a
 * href="https://docs.cloud.google.com/docs/authentication/token-types#sa-id-tokens">service account
 * ID tokens</a> let you choose a custom {@code targetAudience}. The providers that support this are
 * {@link ServiceAccountCredentials}, {@link ComputeEngineCredentials}, and {@link
 * ImpersonatedCredentials}.
 *
 * <p>Other credential types must temporarily act as (impersonate) a service account via {@link
 * ImpersonatedCredentials} to obtain an ID token for a custom target service (see <a
 * href="https://docs.cloud.google.com/docs/authentication/get-id-token#impersonation">Generate an
 * ID token by impersonating a service account</a>):
 *
 * <ul>
 *   <li>{@link UserCredentials} implements {@code IdTokenProvider}, but ignores {@code
 *       targetAudience} because <a
 *       href="https://docs.cloud.google.com/docs/authentication/token-types#user-id-tokens">user ID
 *       tokens</a> fix {@code aud} to the login app's OAuth client ID. For local development, wrap
 *       it in {@code ImpersonatedCredentials} or configure <a
 *       href="https://docs.cloud.google.com/docs/authentication/set-up-adc-local-dev-environment#sa-impersonation">Application
 *       Default Credentials (ADC) with service account impersonation</a>.
 *   <li>{@link ExternalAccountCredentials} (Workload and Workforce Identity Federation) only issues
 *       OAuth 2.0 access tokens (such as <a
 *       href="https://docs.cloud.google.com/docs/authentication/token-types#fed-access-tokens">federated
 *       access tokens</a>) and does not implement {@code IdTokenProvider}. Wrap it in {@code
 *       ImpersonatedCredentials} (see <a
 *       href="https://docs.cloud.google.com/iam/docs/workload-identity-federation-with-other-clouds#tokens-cloud-run-services">Tokens
 *       for Cloud Run services</a>).
 * </ul>
 *
 * <p>Like {@link OAuth2Credentials}, tokens are fetched on first use rather than at construction.
 * Calling {@link #getIdToken() getIdToken()} returns {@code null} until {@link
 * OAuth2Credentials#refreshIfExpired() refreshIfExpired()}, {@link OAuth2Credentials#refresh()
 * refresh()}, or {@link OAuth2Credentials#getRequestMetadata(java.net.URI) getRequestMetadata(URI)}
 * has fetched a token.
 *
 * <p>Usage:
 *
 * <pre>{@code
 * String credPath = "/path/to/svc_account.json";
 * String targetAudience = "https://example.com";
 * IdTokenCredentials tokenCredential;
 *
 * // Choose one of the following ways to create IdTokenCredentials:
 *
 * // 1. From Application Default Credentials (works when ADC resolves to
 * // ComputeEngineCredentials, ImpersonatedCredentials, or ServiceAccountCredentials)
 * GoogleCredentials adcCreds = GoogleCredentials.getApplicationDefault();
 * if (!(adcCreds instanceof IdTokenProvider) || adcCreds instanceof UserCredentials) {
 *   throw new IllegalStateException(
 *       "Credentials do not support ID tokens with a custom target audience.");
 * }
 *
 * tokenCredential =
 *     IdTokenCredentials.newBuilder()
 *         .setIdTokenProvider((IdTokenProvider) adcCreds)
 *         .setTargetAudience(targetAudience)
 *         .build();
 *
 * // 2. From ServiceAccountCredentials
 * ServiceAccountCredentials saCreds =
 *     ServiceAccountCredentials.fromStream(new FileInputStream(credPath));
 * tokenCredential =
 *     IdTokenCredentials.newBuilder()
 *         .setIdTokenProvider(saCreds)
 *         .setTargetAudience(targetAudience)
 *         .build();
 *
 * // 3. From ComputeEngineCredentials
 * ComputeEngineCredentials ceCreds = ComputeEngineCredentials.create();
 * tokenCredential =
 *     IdTokenCredentials.newBuilder()
 *         .setIdTokenProvider(ceCreds)
 *         .setTargetAudience(targetAudience)
 *         .setOptions(Arrays.asList(IdTokenProvider.Option.FORMAT_FULL))
 *         .build();
 *
 * // 4. From ImpersonatedCredentials (wraps ADC such as local UserCredentials or external
 * // credentials so you do not need a service account key file)
 * GoogleCredentials sourceCreds =
 *     GoogleCredentials.getApplicationDefault()
 *         .createScoped(Arrays.asList("https://www.googleapis.com/auth/cloud-platform"));
 * ImpersonatedCredentials imCreds =
 *     ImpersonatedCredentials.create(
 *         sourceCreds,
 *         "impersonated-account@project.iam.gserviceaccount.com",
 *         null, // no intermediate delegate service accounts
 *         Arrays.asList("https://www.googleapis.com/auth/cloud-platform"),
 *         300); // access token lifetime in seconds (not used for ID tokens)
 * tokenCredential =
 *     IdTokenCredentials.newBuilder()
 *         .setIdTokenProvider(imCreds)
 *         .setTargetAudience(targetAudience)
 *         .setOptions(Arrays.asList(IdTokenProvider.Option.INCLUDE_EMAIL))
 *         .build();
 *
 * // Attach the ID token automatically to outgoing HTTP requests
 * GenericUrl genericUrl = new GenericUrl("https://example.com");
 * HttpCredentialsAdapter adapter = new HttpCredentialsAdapter(tokenCredential);
 * HttpTransport transport = new NetHttpTransport();
 * HttpRequest request = transport.createRequestFactory(adapter).buildGetRequest(genericUrl);
 * HttpResponse response = request.execute();
 *
 * // Or fetch the raw ID token string directly (for example, to send with your own HTTP client)
 * tokenCredential.refreshIfExpired();
 * IdToken idToken = tokenCredential.getIdToken();
 * System.out.println(idToken.getTokenValue());
 * System.out.println(idToken.getExpirationTime());
 *
 * // Optional: decode the JWT payload locally to inspect its claims
 * JsonWebSignature jws =
 *     JsonWebSignature.parse(GsonFactory.getDefaultInstance(), idToken.getTokenValue());
 * System.out.println(jws.getPayload().getAudienceAsList());
 * System.out.println(jws.getPayload().getExpirationTimeSeconds());
 * }</pre>
 *
 * @see IdTokenProvider
 * @see IdToken
 * @see TokenVerifier
 */
@NullMarked
public class IdTokenCredentials extends OAuth2Credentials {

  private static final long serialVersionUID = -2133257318957588431L;

  private final IdTokenProvider idTokenProvider;
  private final @Nullable List<IdTokenProvider.Option> options;
  private @Nullable String targetAudience;

  private IdTokenCredentials(Builder builder) {
    this.idTokenProvider = Preconditions.checkNotNull(builder.getIdTokenProvider());

    // target audience can't be used for UserCredentials
    if (!(this.idTokenProvider instanceof UserCredentials)) {
      this.targetAudience = Preconditions.checkNotNull(builder.getTargetAudience());
    }

    this.options = builder.getOptions();
  }

  /**
   * Requests a fresh {@link IdToken} from the underlying {@link IdTokenProvider} using the
   * configured target audience and options.
   *
   * <p>Despite the method name inherited from {@link OAuth2Credentials}, this returns an {@link
   * IdToken}, not an OAuth 2.0 access token. It does not cache the returned token. Call {@link
   * OAuth2Credentials#refreshIfExpired() refreshIfExpired()} or {@link OAuth2Credentials#refresh()
   * refresh()} to update the cached token returned by {@link #getIdToken() getIdToken()}.
   *
   * @return the newly fetched {@link IdToken}
   * @throws IOException if the underlying provider fails to issue an ID token
   */
  @Override
  public AccessToken refreshAccessToken() throws IOException {
    return this.idTokenProvider.idTokenWithAudience(targetAudience, options);
  }

  /**
   * Returns the cached {@link IdToken} without triggering a refresh.
   *
   * <p>Tokens are fetched lazily. The returned token may be {@code null} before the first refresh,
   * or expired. Call {@link OAuth2Credentials#refreshIfExpired() refreshIfExpired()} (or {@link
   * OAuth2Credentials#refresh() refresh()} to force a new fetch, or {@link
   * OAuth2Credentials#getRequestMetadata(java.net.URI) getRequestMetadata(URI)}) before calling
   * this method to ensure a non-null, non-expired token.
   *
   * @return the cached {@link IdToken}, or {@code null} before the first refresh
   */
  public @Nullable IdToken getIdToken() {
    return (IdToken) getAccessToken();
  }

  /**
   * Returns the universe domain for this credential, delegating to the underlying {@link
   * IdTokenProvider} when it is a {@link Credentials} instance, or returning {@link
   * Credentials#GOOGLE_DEFAULT_UNIVERSE} otherwise.
   *
   * @return the universe domain for this credential
   * @throws IOException if retrieving the universe domain from the underlying provider fails
   */
  @Override
  public String getUniverseDomain() throws IOException {
    if (this.idTokenProvider instanceof Credentials) {
      return ((Credentials) this.idTokenProvider).getUniverseDomain();
    }
    return super.getUniverseDomain();
  }

  @Override
  public int hashCode() {
    return Objects.hash(idTokenProvider, options, targetAudience);
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this).toString();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof IdTokenCredentials)) {
      return false;
    }
    IdTokenCredentials other = (IdTokenCredentials) obj;
    return Objects.equals(this.idTokenProvider, other.idTokenProvider)
        && Objects.equals(this.targetAudience, other.targetAudience)
        && Objects.equals(this.options, other.options);
  }

  @Override
  public Builder toBuilder() {
    return new Builder()
        .setIdTokenProvider(this.idTokenProvider)
        .setTargetAudience(this.targetAudience)
        .setOptions(this.options);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  /**
   * Builder for {@link IdTokenCredentials}.
   *
   * <p>Inherited {@link OAuth2Credentials.Builder} setters ({@code setAccessToken}, {@code
   * setRefreshMargin}, and {@code setExpirationMargin}) are ignored by {@link #build() build()}.
   */
  public static class Builder extends OAuth2Credentials.Builder {

    private @Nullable IdTokenProvider idTokenProvider;
    private @Nullable String targetAudience;
    private @Nullable List<IdTokenProvider.Option> options;

    protected Builder() {}

    /**
     * Sets the provider for the ID token.
     *
     * <p>Throws {@code NullPointerException} if {@code idTokenProvider} is {@code null}.
     *
     * @param idTokenProvider the provider for the ID token, cannot be null
     * @return this builder
     */
    @CanIgnoreReturnValue
    public Builder setIdTokenProvider(IdTokenProvider idTokenProvider) {
      this.idTokenProvider = Preconditions.checkNotNull(idTokenProvider);
      return this;
    }

    /**
     * Returns the configured ID token provider, or {@code null} if not set.
     *
     * @return the ID token provider, or {@code null}
     */
    public @Nullable IdTokenProvider getIdTokenProvider() {
      return this.idTokenProvider;
    }

    /**
     * Sets the target audience ({@code aud} claim) for the ID token, such as a Cloud Run service
     * URL or an IAP OAuth 2.0 client ID.
     *
     * <p>Defaults to {@code null}. Required when {@link #build() build()} is called with any
     * provider other than {@link UserCredentials}. If set for {@code UserCredentials}, this value
     * is ignored.
     *
     * @param targetAudience the target audience (ignored by {@code UserCredentials})
     * @return this builder
     */
    @CanIgnoreReturnValue
    public Builder setTargetAudience(@Nullable String targetAudience) {
      this.targetAudience = targetAudience;
      return this;
    }

    /**
     * Returns the configured target audience, or {@code null} if not set.
     *
     * @return the target audience, or {@code null}
     */
    public @Nullable String getTargetAudience() {
      return this.targetAudience;
    }

    /**
     * Sets the provider-specific options for the ID token.
     *
     * <p>Defaults to {@code null}, which uses the provider's default behavior. Each {@link
     * IdTokenProvider} honors only its supported options and ignores others.
     *
     * @param options list of options, or {@code null} or empty if no options are needed
     * @return this builder
     */
    @CanIgnoreReturnValue
    public Builder setOptions(@Nullable List<IdTokenProvider.Option> options) {
      this.options = options;
      return this;
    }

    /**
     * Returns the configured provider options, or {@code null} if not set.
     *
     * @return the list of options, or {@code null}
     */
    public @Nullable List<IdTokenProvider.Option> getOptions() {
      return this.options;
    }

    /**
     * Builds an {@link IdTokenCredentials} instance from this builder.
     *
     * <p>Throws {@code NullPointerException} if no {@link IdTokenProvider} was set, or if no target
     * audience was set for a provider other than {@link UserCredentials}.
     *
     * @return a new {@link IdTokenCredentials} instance
     */
    @Override
    public IdTokenCredentials build() {
      return new IdTokenCredentials(this);
    }
  }
}

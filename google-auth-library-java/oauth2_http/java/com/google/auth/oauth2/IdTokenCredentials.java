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
 * IdTokenCredentials provides a Google-issued OpenID Connect (OIDC) ID token.
 *
 * <p>Use an ID token to access services that require presenting an ID token for authentication,
 * such as Cloud Functions or Cloud Run. The following credential subclasses support ID tokens:
 * {@link ServiceAccountCredentials}, {@link ComputeEngineCredentials}, and {@link
 * ImpersonatedCredentials}.
 *
 * <p>For more information, see <a
 * href="https://docs.cloud.google.com/docs/authentication/get-id-token">Get an ID token</a>.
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
 * // 1. From Application Default Credentials (as ServiceAccountCredentials)
 * // export GOOGLE_APPLICATION_CREDENTIALS=/path/to/svc.json
 * GoogleCredentials adcCreds = GoogleCredentials.getApplicationDefault();
 * if (!(adcCreds instanceof IdTokenProvider)) {
 *   throw new IllegalStateException("Credentials do not support ID tokens.");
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
 * saCreds =
 *     (ServiceAccountCredentials)
 *         saCreds.createScoped(Arrays.asList("https://www.googleapis.com/auth/cloud-platform"));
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
 * // 4. From ImpersonatedCredentials (using saCreds from option 2 as source credentials)
 * ImpersonatedCredentials imCreds =
 *     ImpersonatedCredentials.create(
 *         saCreds,
 *         "impersonated-account@project.iam.gserviceaccount.com",
 *         null,
 *         Arrays.asList("https://www.googleapis.com/auth/cloud-platform"),
 *         300);
 * tokenCredential =
 *     IdTokenCredentials.newBuilder()
 *         .setIdTokenProvider(imCreds)
 *         .setTargetAudience(targetAudience)
 *         .setOptions(Arrays.asList(IdTokenProvider.Option.INCLUDE_EMAIL))
 *         .build();
 *
 * // Use the IdTokenCredentials in an authorized transport
 * GenericUrl genericUrl = new GenericUrl("https://example.com");
 * HttpCredentialsAdapter adapter = new HttpCredentialsAdapter(tokenCredential);
 * HttpTransport transport = new NetHttpTransport();
 * HttpRequest request = transport.createRequestFactory(adapter).buildGetRequest(genericUrl);
 * HttpResponse response = request.execute();
 *
 * // Print the token value, expiration, and parsed payload claims
 * tokenCredential.refreshIfExpired();
 * IdToken idToken = tokenCredential.getIdToken();
 * System.out.println(idToken.getTokenValue());
 * System.out.println(idToken.getExpirationTime());
 * JsonWebSignature jws =
 *     JsonWebSignature.parse(GsonFactory.getDefaultInstance(), idToken.getTokenValue());
 * System.out.println(jws.getPayload().getAudienceAsList());
 * System.out.println(jws.getPayload().getExpirationTimeSeconds());
 * }</pre>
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

  @Override
  public AccessToken refreshAccessToken() throws IOException {
    return this.idTokenProvider.idTokenWithAudience(targetAudience, options);
  }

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

  public static class Builder extends OAuth2Credentials.Builder {

    private @Nullable IdTokenProvider idTokenProvider;
    private @Nullable String targetAudience;
    private @Nullable List<IdTokenProvider.Option> options;

    protected Builder() {}

    /**
     * Sets the provider for the ID token.
     *
     * @param idTokenProvider the provider for the ID token, cannot be null
     * @return the builder object
     */
    @CanIgnoreReturnValue
    public Builder setIdTokenProvider(IdTokenProvider idTokenProvider) {
      this.idTokenProvider = Preconditions.checkNotNull(idTokenProvider);
      return this;
    }

    public @Nullable IdTokenProvider getIdTokenProvider() {
      return this.idTokenProvider;
    }

    /**
     * Sets the target audience for the ID token.
     *
     * @param targetAudience the target audience, cannot be null for non-UserCredentials. If set for
     *     UserCredentials, the value will be ignored.
     * @return the builder object
     */
    @CanIgnoreReturnValue
    public Builder setTargetAudience(@Nullable String targetAudience) {
      this.targetAudience = targetAudience;
      return this;
    }

    public @Nullable String getTargetAudience() {
      return this.targetAudience;
    }

    /**
     * Sets the options for the ID token.
     *
     * @param options list of options, can be null or empty if no options are needed.
     * @return the builder object
     */
    @CanIgnoreReturnValue
    public Builder setOptions(@Nullable List<IdTokenProvider.Option> options) {
      this.options = options;
      return this;
    }

    public @Nullable List<IdTokenProvider.Option> getOptions() {
      return this.options;
    }

    @Override
    public IdTokenCredentials build() {
      return new IdTokenCredentials(this);
    }
  }
}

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

import java.io.IOException;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Interface for credentials that can issue Google-signed OpenID Connect (OIDC) {@link IdToken}
 * instances.
 *
 * <p>Most callers should wrap a provider in {@link IdTokenCredentials} to cache, refresh, and
 * attach tokens automatically rather than calling {@link #idTokenWithAudience(String, List)
 * idTokenWithAudience} directly. Built-in implementations are {@link ServiceAccountCredentials},
 * {@link ComputeEngineCredentials}, {@link ImpersonatedCredentials}, and {@link UserCredentials}
 * (which ignores {@code targetAudience}). See {@link IdTokenCredentials} and <a
 * href="https://docs.cloud.google.com/docs/authentication/get-id-token">Get an ID token</a> for
 * credential-selection details.
 *
 * @see IdTokenCredentials
 * @see IdToken
 */
@NullMarked
public interface IdTokenProvider {

  /**
   * Credential-specific options that customize the requested ID token.
   *
   * <p>Each {@link IdTokenProvider} honors only the options it supports and ignores all others:
   *
   * <ul>
   *   <li>{@link ComputeEngineCredentials}: {@link #FORMAT_FULL FORMAT_FULL}, {@link #LICENSES_TRUE
   *       LICENSES_TRUE}, and {@link #DISABLE_BOUND_ID_TOKEN DISABLE_BOUND_ID_TOKEN}
   *   <li>{@link ImpersonatedCredentials}: {@link #INCLUDE_EMAIL INCLUDE_EMAIL}
   *   <li>{@link ServiceAccountCredentials} (which includes {@code email} by default) and {@link
   *       UserCredentials}: ignore all options
   * </ul>
   */
  public enum Option {
    /**
     * Requests Compute Engine project and VM metadata claims ({@code format=full}) from the <a
     * href="https://docs.cloud.google.com/compute/docs/instances/verifying-instance-identity#request_signature">metadata
     * server instance identity endpoint</a>. Defaults to omitted ({@code format=standard}, unless
     * certificate binding is active, which automatically requests {@code format=full}). Supported
     * only by {@link ComputeEngineCredentials}.
     */
    FORMAT_FULL("formatFull"),
    /**
     * Requests VM license codes ({@code licenses=TRUE}, which also enables {@code format=full})
     * from the <a
     * href="https://docs.cloud.google.com/compute/docs/instances/verifying-instance-identity#request_signature">metadata
     * server instance identity endpoint</a>. Defaults to omitted ({@code licenses=FALSE}).
     * Supported only by {@link ComputeEngineCredentials}.
     */
    LICENSES_TRUE("licensesTrue"),
    /**
     * Requests {@code email} and {@code email_verified} claims ({@code includeEmail=true}) via the
     * IAM Credentials API's <a
     * href="https://docs.cloud.google.com/iam/docs/reference/credentials/rest/v1/projects.serviceAccounts/generateIdToken#body.request_body.FIELDS.include_email">generateIdToken</a>
     * method. Defaults to omitted ({@code includeEmail=false}). Supported only by {@link
     * ImpersonatedCredentials}.
     */
    INCLUDE_EMAIL("includeEmail"),
    /**
     * Requests an ID token that is not bound to the workload's agent identity certificate.
     *
     * <p>This option is only supported by {@link ComputeEngineCredentials}; other {@link
     * IdTokenProvider} implementations do not request bound ID tokens and ignore this option.
     *
     * <p>When an agent identity certificate is available, {@link ComputeEngineCredentials} requests
     * certificate-bound ID tokens by default. A bound ID token is only accepted by targets that
     * authenticate the caller over mutual TLS (mTLS) with the same certificate. Pass this option
     * for targets that are called over standard (non-mTLS) HTTPS, for example a Cloud Run service
     * reached through its {@code *.run.app} URL or a custom domain.
     *
     * <p>Unlike the {@code GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN=false} environment variable, which
     * globally disables certificate-bound access tokens and ID tokens across the entire process,
     * this option applies per call (or per {@link IdTokenCredentials} instance) and leaves access
     * tokens and other ID token requests bound. If this option is not set, the library decides
     * whether to bind the ID token. Currently, it is bound whenever an agent identity certificate
     * is available and token binding is not globally disabled by {@code
     * GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN=false}.
     *
     * <p>For more information, see <a
     * href="https://docs.cloud.google.com/java/getting-started/getting-started-with-google-auth-library#request-unbound-id-tokens-for-specific-targets">Request
     * unbound ID tokens for specific targets</a>.
     */
    DISABLE_BOUND_ID_TOKEN("disableBoundIdToken");

    private final String option;

    private Option(String option) {
      this.option = option;
    }

    /**
     * Returns the string identifier for this option.
     *
     * @return the option identifier
     */
    public String getOption() {
      return option;
    }
  }

  /**
   * Requests a new Google-signed OpenID Connect (OIDC) ID token for the given target audience
   * without caching.
   *
   * <p>All built-in providers except {@link UserCredentials} require a non-null {@code
   * targetAudience} and set it as the token's {@code aud} (audience) claim identifying the target
   * service. {@code UserCredentials} ignores {@code targetAudience} and sets {@code aud} to the
   * login app's OAuth client ID instead.
   *
   * @param targetAudience the single target audience string for the issued ID token (for example, a
   *     Cloud Run service URL). Multiple audiences are not supported. Ignored by {@link
   *     UserCredentials}.
   * @param options optional provider-specific options, or {@code null} to use provider defaults.
   *     Unsupported options are ignored.
   * @return the issued {@link IdToken}, including the encoded JSON Web Token (JWT) and its
   *     expiration time
   * @throws IOException if requesting or parsing the ID token fails
   */
  IdToken idTokenWithAudience(@Nullable String targetAudience, @Nullable List<Option> options)
      throws IOException;
}

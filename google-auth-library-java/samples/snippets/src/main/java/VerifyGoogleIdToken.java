/*
 * Copyright 2022 Google Inc.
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

// [START auth_cloud_verify_google_idtoken]

import com.google.api.client.json.webtoken.JsonWebToken;
import com.google.auth.oauth2.TokenVerifier;

public class VerifyGoogleIdToken {

  public static void main(String[] args) {
    // TODO(Developer): Replace the below variables before running the code.
    // The Google ID token to verify.
    String idToken = "id-token";

    // The service name for which the id token was requested.
    String targetAudience = "https://example.com";

    // To verify id tokens, get the Json Web Key endpoint (jwk).
    // OpenID Connect allows the use of a "Discovery document," a JSON document found at a
    // well-known location containing key-value pairs which provide details about the
    // OpenID Connect provider's configuration.
    // For more information on validating the jwt, see:
    // https://developers.google.com/identity/protocols/oauth2/openid-connect#validatinganidtoken
    //
    // Here, we validate Google's token using Google's OpenID Connect service (jwkUrl).
    // For more information on jwk,see:
    // https://auth0.com/docs/secure/tokens/json-web-tokens/json-web-key-sets
    String jwkUrl = "https://www.googleapis.com/oauth2/v3/certs";

    verifyGoogleIdToken(idToken, targetAudience, jwkUrl);
  }

  /**
   * Verifies a Google-signed OpenID Connect (OIDC) ID token at the receiving service.
   *
   * <p>The most common use case is protecting your own APIs (for example, behind Identity-Aware
   * Proxy). Google Cloud APIs already verify credentials on the server side, so verifying ID tokens
   * before calling Google APIs is usually unnecessary.
   *
   * <p>{@link TokenVerifier#verify(String)} checks the token signature, signing algorithm ({@code
   * RS256} or {@code ES256}), expiration ({@code exp}), and expected audience ({@code aud}).
   *
   * @param idToken the encoded Google-signed OIDC ID token (JWT string) received from the caller
   * @param audience the expected {@code aud} claim identifying your service or application (for
   *     example, your service URL or OAuth client ID). Verification fails if the token's {@code
   *     aud} claim does not match, preventing tokens issued for another service from being accepted
   * @param jwkUrl the HTTPS URL of the JSON Web Key Set (JWKS) endpoint publishing the public keys
   *     used to verify the token's signature (matched by the JWT header's {@code kid}). Passed to
   *     {@link TokenVerifier.Builder#setCertificatesLocation(String)}. Optional (may be {@code
   *     null}) for standard Google-signed tokens. When omitted or {@code null}, {@link
   *     TokenVerifier} defaults to {@code https://www.googleapis.com/oauth2/v3/certs} for {@code
   *     RS256} tokens and {@code https://www.gstatic.com/iap/verify/public_key-jwk} for {@code
   *     ES256} (IAP) tokens. Provide an explicit URL to pin a certificate endpoint or verify tokens
   *     signed with keys hosted elsewhere
   */
  public static void verifyGoogleIdToken(String idToken, String audience, String jwkUrl) {
    // Initialize the Token verifier and set the audience.
    TokenVerifier tokenVerifier =
        TokenVerifier.newBuilder()
            .setAudience(audience)
            // Optional, when verifying a Google ID token, the jwk url is set by default.
            // See:
            // https://docs.cloud.google.com/java/docs/reference/google-auth-library/latest/com.google.auth.oauth2.TokenVerifier.Builder#com_google_auth_oauth2_TokenVerifier_Builder_setCertificatesLocation_java_lang_String_
            .setCertificatesLocation(jwkUrl)
            .build();

    try {
      // Verify the token.
      JsonWebToken jsonWebToken = tokenVerifier.verify(idToken);

      // Verify that the token contains subject and email claims.
      JsonWebToken.Payload payload = jsonWebToken.getPayload();
      // Get the user id.
      String userId = payload.getSubject();
      System.out.println("User ID: " + userId);

      // Optionally, if "INCLUDE_EMAIL" was set in the token options, check if the
      // email was verified.
      if (payload.get("email") != null) {
        System.out.printf("Email verified: %s", payload.get("email"));
      }
    } catch (TokenVerifier.VerificationException e) {
      System.out.printf("Unable to verify the token: %s", e.getMessage());
    }
  }
}
// [END auth_cloud_verify_google_idtoken]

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

import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.webtoken.JsonWebSignature;
import com.google.common.base.MoreObjects;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Represents a temporary Google-signed OpenID Connect (OIDC) <a
 * href="https://docs.cloud.google.com/docs/authentication/token-types#identity-tokens">ID
 * token</a>, which is a signed JSON Web Token (JWT) proving who the caller is to a specific
 * service, such as Cloud Run or Identity-Aware Proxy (IAP).
 *
 * <p>Unlike an <a
 * href="https://docs.cloud.google.com/docs/authentication/token-types#access-tokens">OAuth 2.0
 * access token</a>, which grants permissions to call Google Cloud APIs, an ID token carries signed
 * identity fields (claims) for one target service and cannot be used to call Google Cloud APIs.
 * This class extends {@link AccessToken} only for compatibility with {@link OAuth2Credentials}.
 * {@link AccessToken#getTokenValue() getTokenValue()} returns the raw encoded JWT string, and
 * {@link AccessToken#getExpirationTime() getExpirationTime()} returns the expiration time from its
 * {@code exp} claim. Other JWT claims are not exposed directly on this class. Pass {@code
 * getTokenValue()} to {@code JsonWebSignature.parse(JsonFactory, String)} to inspect claims on a
 * token you requested.
 *
 * <p>To obtain an ID token from Google for outgoing requests, use {@link IdTokenCredentials} or an
 * {@link IdTokenProvider}. The {@link #create(String) create} factory methods only parse an
 * existing JWT string without verifying its signature, audience, issuer, or expiration. On incoming
 * server requests, validate the token with {@link TokenVerifier} before trusting its claims (such
 * as {@code email} or the caller ID in {@code sub}).
 *
 * @see IdTokenCredentials
 * @see TokenVerifier
 */
@NullMarked
public class IdToken extends AccessToken implements Serializable {

  private static final long serialVersionUID = -8514239465808977353L;

  private transient JsonWebSignature jsonWebSignature;

  /**
   * @param tokenValue String representation of the ID token.
   * @param jsonWebSignature JsonWebSignature as object
   */
  private IdToken(String tokenValue, JsonWebSignature jsonWebSignature) {
    super(tokenValue, new Date(jsonWebSignature.getPayload().getExpirationTimeSeconds() * 1000));
    this.jsonWebSignature = jsonWebSignature;
  }

  /**
   * Parses an encoded JSON Web Token (JWT) string into an {@link IdToken} using the default JSON
   * factory.
   *
   * <p>Does not verify the token's signature or claims. Use {@link TokenVerifier} on incoming
   * tokens. Throws {@code IllegalArgumentException} if {@code tokenValue} is structurally malformed
   * (for example, does not have three dot-separated JWT segments, lacks a signing algorithm ({@code
   * alg}) header, or has empty or non-object header or payload JSON), and {@code
   * NullPointerException} if {@code tokenValue} is {@code null} or the payload lacks an expiration
   * time ({@code exp}) claim.
   *
   * @param tokenValue the encoded JWT string
   * @return the parsed {@link IdToken}
   * @throws IOException if parsing the JWT JSON fails
   */
  public static IdToken create(String tokenValue) throws IOException {
    return create(tokenValue, OAuth2Utils.JSON_FACTORY);
  }

  /**
   * Parses an encoded JSON Web Token (JWT) string into an {@link IdToken} using the specified
   * {@link JsonFactory}.
   *
   * <p>Does not verify the token's signature or claims. Use {@link TokenVerifier} on incoming
   * tokens. Throws {@code IllegalArgumentException} if {@code tokenValue} is structurally malformed
   * (for example, does not have three dot-separated JWT segments, lacks a signing algorithm ({@code
   * alg}) header, or has empty or non-object header or payload JSON), and {@code
   * NullPointerException} if either argument is {@code null} or the payload lacks an expiration
   * time ({@code exp}) claim.
   *
   * @param tokenValue the encoded JWT string
   * @param jsonFactory the {@link JsonFactory} used to parse the JWT
   * @return the parsed {@link IdToken}
   * @throws IOException if parsing the JWT JSON fails
   */
  public static IdToken create(String tokenValue, JsonFactory jsonFactory) throws IOException {
    return new IdToken(tokenValue, JsonWebSignature.parse(jsonFactory, tokenValue));
  }

  /**
   * The JsonWebSignature as object
   *
   * @return returns com.google.api.client.json.webtoken.JsonWebSignature
   */
  JsonWebSignature getJsonWebSignature() {
    return jsonWebSignature;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        super.getTokenValue(), jsonWebSignature.getHeader(), jsonWebSignature.getPayload());
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("tokenValue", super.getTokenValue())
        .add("JsonWebSignature", jsonWebSignature)
        .toString();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof IdToken)) {
      return false;
    }
    IdToken other = (IdToken) obj;
    return Objects.equals(super.getTokenValue(), other.getTokenValue())
        && Objects.equals(this.jsonWebSignature.getHeader(), other.jsonWebSignature.getHeader())
        && Objects.equals(this.jsonWebSignature.getPayload(), other.jsonWebSignature.getPayload());
  }

  private void writeObject(ObjectOutputStream oos) throws IOException {
    oos.writeObject(this.getTokenValue());
  }

  private void readObject(ObjectInputStream ois) throws ClassNotFoundException, IOException {
    String signature = (String) ois.readObject();
    this.jsonWebSignature = JsonWebSignature.parse(OAuth2Utils.JSON_FACTORY, signature);
  }
}

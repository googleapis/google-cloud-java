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

import com.google.common.base.MoreObjects;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/** Represents a temporary OAuth2 access token and its expiration information. */
@NullMarked
public class AccessToken implements Serializable {

  private static final long serialVersionUID = -8514239465808977353L;

  private final String tokenValue;
  private final @Nullable Long expirationTimeMillis;
  private final List<String> scopes;

  /**
   * Creates an {@code AccessToken} with the given raw token string and optional expiration time.
   *
   * <p>Passing {@code null} for {@code expirationTime} indicates that the expiration time is
   * unknown or managed externally. {@link OAuth2Credentials} treats tokens with a {@code null}
   * expiration time as non-expiring and will not automatically refresh them on {@link
   * OAuth2Credentials#refreshIfExpired()} or {@link
   * OAuth2Credentials#getRequestMetadata(java.net.URI)}.
   *
   * @param tokenValue string representation of the access token
   * @param expirationTime time when the access token will expire, or {@code null} if unknown
   */
  public AccessToken(String tokenValue, @Nullable Date expirationTime) {
    this.tokenValue = tokenValue;
    this.expirationTimeMillis = (expirationTime == null) ? null : expirationTime.getTime();
    this.scopes = new ArrayList<>();
  }

  private AccessToken(Builder builder) {
    this.tokenValue = builder.getTokenValue();
    Date expirationTime = builder.getExpirationTime();
    this.expirationTimeMillis = (expirationTime == null) ? null : expirationTime.getTime();
    this.scopes = builder.getScopes();
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  /**
   * Scopes from the access token response. Not all credentials provide scopes in response and as
   * per https://datatracker.ietf.org/doc/html/rfc6749#section-5.1 it is optional in the response.
   *
   * @return List of scopes
   */
  public List<String> getScopes() {
    return scopes;
  }

  /**
   * String representation of the access token.
   *
   * @return The raw access token string value.
   */
  public String getTokenValue() {
    return tokenValue;
  }

  /**
   * Returns a copy of the time when this access token will expire, or {@code null} if no expiration
   * time was set.
   *
   * <p>When this method returns {@code null}, {@link OAuth2Credentials} treats the token as fresh
   * and does not trigger automatic expiration-based refreshes. Call {@link
   * OAuth2Credentials#refresh()} explicitly if a new token is needed.
   *
   * @return a defensive copy of the expiration {@link Date}, or {@code null} if none is set
   */
  public @Nullable Date getExpirationTime() {
    if (expirationTimeMillis == null) {
      return null;
    }
    return new Date(expirationTimeMillis);
  }

  @Nullable Long getExpirationTimeMillis() {
    return expirationTimeMillis;
  }

  @Override
  public int hashCode() {
    return Objects.hash(tokenValue, expirationTimeMillis, scopes);
  }

  /**
   * Returns a string representation of this access token, including the raw token value.
   *
   * <p><b>Security Warning:</b> The output of this method includes the raw, unmasked access token
   * value. Do not log this output in production environments as it may expose sensitive
   * credentials.
   */
  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("tokenValue", tokenValue)
        .add("expirationTimeMillis", expirationTimeMillis)
        .add("scopes", scopes)
        .toString();
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (!(obj instanceof AccessToken)) {
      return false;
    }
    AccessToken other = (AccessToken) obj;
    return Objects.equals(this.tokenValue, other.tokenValue)
        && Objects.equals(this.expirationTimeMillis, other.expirationTimeMillis)
        && Objects.equals(this.scopes, other.scopes);
  }

  public static class Builder {
    private @Nullable String tokenValue;
    private @Nullable Date expirationTime;
    private List<String> scopes = new ArrayList<>();

    protected Builder() {}

    protected Builder(AccessToken accessToken) {
      this.tokenValue = accessToken.getTokenValue();
      this.expirationTime = accessToken.getExpirationTime();
      this.scopes = accessToken.getScopes();
    }

    public @Nullable String getTokenValue() {
      return this.tokenValue;
    }

    public List<String> getScopes() {
      return this.scopes;
    }

    public @Nullable Date getExpirationTime() {
      return this.expirationTime;
    }

    @CanIgnoreReturnValue
    public Builder setTokenValue(@Nullable String tokenValue) {
      this.tokenValue = tokenValue;
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setScopes(@Nullable String scopes) {
      if (scopes != null && scopes.trim().length() > 0) {
        this.scopes = Arrays.asList(scopes.split(" "));
      }
      return this;
    }

    @CanIgnoreReturnValue
    public Builder setScopes(@Nullable List<String> scopes) {
      if (scopes == null) {
        this.scopes = new ArrayList<>();
      } else {
        this.scopes = scopes;
      }

      return this;
    }

    /**
     * Sets the time when the access token will expire, or {@code null} if unknown (which disables
     * automatic expiration-based refreshes in {@link OAuth2Credentials}).
     *
     * @param expirationTime the expiration time, or {@code null}
     * @return this builder
     */
    @CanIgnoreReturnValue
    public Builder setExpirationTime(@Nullable Date expirationTime) {
      this.expirationTime = expirationTime;
      return this;
    }

    public AccessToken build() {
      return new AccessToken(this);
    }
  }
}

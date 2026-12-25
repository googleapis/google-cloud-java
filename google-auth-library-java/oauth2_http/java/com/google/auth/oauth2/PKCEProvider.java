/*
 * Copyright 2023, Google Inc. All rights reserved.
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

import org.jspecify.annotations.NullMarked;

/**
 * Provider of Proof Key for Code Exchange (PKCE) parameters ({@code code_verifier}, {@code
 * code_challenge}, and {@code code_challenge_method}) for OAuth 2.0 authorization flows as defined
 * in <a href="https://datatracker.ietf.org/doc/html/rfc7636">RFC 7636</a>.
 */
@NullMarked
public interface PKCEProvider {
  /**
   * Get the code_challenge parameter used in PKCE.
   *
   * @return The code_challenge String.
   */
  String getCodeChallenge();

  /**
   * Get the code_challenge_method parameter used in PKCE.
   *
   * <p>Currently possible values are: S256,plain
   *
   * @return The code_challenge_method String.
   */
  String getCodeChallengeMethod();

  /**
   * Get the code_verifier parameter used in PKCE.
   *
   * @return The code_verifier String.
   */
  String getCodeVerifier();
}

/*
 * Copyright 2026 Google LLC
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

class HttpRedirectHandlingTest {

  private static final int[] REDIRECT_STATUS_CODES = {301, 302, 303, 307, 308};
  private static final String REDIRECT_TARGET =
      "https://target.example/redirected?token=location-secret";

  @FunctionalInterface
  private interface RedirectCheck {
    void run(int statusCode) throws Exception;
  }

  private static Stream<DynamicTest> forEachRedirectStatus(RedirectCheck check) {
    return IntStream.of(REDIRECT_STATUS_CODES)
        .mapToObj(
            statusCode ->
                DynamicTest.dynamicTest("status " + statusCode, () -> check.run(statusCode)));
  }

  private static final class RedirectingTransport extends MockHttpTransport {
    final List<String> requestedUrls = new ArrayList<>();
    private final int statusCode;

    RedirectingTransport(int statusCode) {
      this.statusCode = statusCode;
    }

    @Override
    public LowLevelHttpRequest buildRequest(String method, String url) {
      requestedUrls.add(url);
      return new MockLowLevelHttpRequest(url) {
        @Override
        public LowLevelHttpResponse execute() {
          MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
          if (REDIRECT_TARGET.equals(url)) {
            response.setStatusCode(200);
            response.setContentType("application/json");
            response.setContent("{\"access_token\":\"redirected\",\"expires_in\":60}");
          } else {
            response.setStatusCode(statusCode);
            response.setContentType("application/json");
            response.setContent("{}");
            response.addHeader("Location", REDIRECT_TARGET);
          }
          return response;
        }
      };
    }
  }

  @TestFactory
  Stream<DynamicTest> userCredentials_doesNotFollowRedirectsOrLeakSecrets() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          String tokenUrl = "https://oauth2.example/token";
          UserCredentials credentials =
              UserCredentials.newBuilder()
                  .setClientId("client-id")
                  .setClientSecret("super-client-secret")
                  .setRefreshToken("super-refresh-token")
                  .setTokenServerUri(URI.create(tokenUrl))
                  .setHttpTransportFactory(() -> transport)
                  .build();

          IOException thrown = assertThrows(IOException.class, credentials::refreshAccessToken);
          assertEquals(Collections.singletonList(tokenUrl), transport.requestedUrls);
          assertDoesNotContain(thrown.getMessage(), REDIRECT_TARGET);
          assertDoesNotContain(thrown.getMessage(), "super-client-secret");
          assertDoesNotContain(thrown.getMessage(), "super-refresh-token");
        });
  }

  @TestFactory
  Stream<DynamicTest> stsRequestHandler_doesNotFollowRedirectsOrLeakSecrets() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          String stsUrl = "https://sts.example/v1/token";
          StsTokenExchangeRequest request =
              StsTokenExchangeRequest.newBuilder("super-subject-token", "urn:ietf:params:oauth:jwt")
                  .build();
          StsRequestHandler handler =
              StsRequestHandler.newBuilder(stsUrl, request, transport.createRequestFactory())
                  .build();

          OAuthException thrown = assertThrows(OAuthException.class, handler::exchangeToken);
          assertEquals(Collections.singletonList(stsUrl), transport.requestedUrls);
          assertDoesNotContain(thrown.getMessage(), REDIRECT_TARGET);
          assertDoesNotContain(thrown.getMessage(), "super-subject-token");
        });
  }

  @TestFactory
  Stream<DynamicTest> computeEnginePing_doesNotFollowOrRetryRedirects() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          DefaultCredentialsProvider provider =
              new DefaultCredentialsProvider() {
                @Override
                String getEnv(String name) {
                  if ("GCE_METADATA_HOST".equals(name)) {
                    return "metadata.example";
                  }
                  return null;
                }

                @Override
                String getOsName() {
                  return "other";
                }
              };

          assertFalse(ComputeEngineCredentials.isOnGce(() -> transport, provider));
          assertEquals(
              Collections.singletonList("http://metadata.example"), transport.requestedUrls);
        });
  }

  @TestFactory
  Stream<DynamicTest> tokenVerifierPublicKeyLoader_doesNotFollowOrRetryRedirects() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          String jwksUrl = "https://certs.example/jwks";
          TokenVerifier.PublicKeyLoader loader = new TokenVerifier.PublicKeyLoader(() -> transport);

          HttpResponseException thrown =
              assertThrows(HttpResponseException.class, () -> loader.load(jwksUrl));
          assertEquals(statusCode, thrown.getStatusCode());
          assertEquals(Collections.singletonList(jwksUrl), transport.requestedUrls);
        });
  }

  @TestFactory
  Stream<DynamicTest> externalAccountAuthorizedUser_doesNotFollowRedirectsOrLeakSecrets() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          String tokenUrl = "https://eaau.example/token";
          ExternalAccountAuthorizedUserCredentials credentials =
              ExternalAccountAuthorizedUserCredentials.newBuilder()
                  .setClientId("client-id")
                  .setClientSecret("super-eaau-secret")
                  .setRefreshToken("super-eaau-refresh")
                  .setTokenUrl(tokenUrl)
                  .setHttpTransportFactory(() -> transport)
                  .build();

          IOException thrown = assertThrows(IOException.class, credentials::refreshAccessToken);
          assertEquals(Collections.singletonList(tokenUrl), transport.requestedUrls);
          assertDoesNotContain(thrown.getMessage(), REDIRECT_TARGET);
          assertDoesNotContain(thrown.getMessage(), "super-eaau-secret");
          assertDoesNotContain(thrown.getMessage(), "super-eaau-refresh");
        });
  }

  @TestFactory
  Stream<DynamicTest> urlSubjectTokenSupplier_doesNotFollowRedirects() {
    return forEachRedirectStatus(
        statusCode -> {
          RedirectingTransport transport = new RedirectingTransport(statusCode);
          String sourceUrl = "https://byoid.example/token";
          Map<String, Object> sourceMap = new HashMap<>();
          sourceMap.put("url", sourceUrl);
          IdentityPoolCredentialSource source = new IdentityPoolCredentialSource(sourceMap);
          UrlIdentityPoolSubjectTokenSupplier supplier =
              new UrlIdentityPoolSubjectTokenSupplier(source, () -> transport);
          ExternalAccountSupplierContext context =
              ExternalAccountSupplierContext.newBuilder()
                  .setAudience("aud")
                  .setSubjectTokenType("urn:ietf:params:oauth:token-type:jwt")
                  .build();

          assertThrows(IOException.class, () -> supplier.getSubjectToken(context));
          assertEquals(Collections.singletonList(sourceUrl), transport.requestedUrls);
        });
  }

  private static void assertDoesNotContain(String actual, String forbidden) {
    if (actual != null) {
      assertFalse(actual.contains(forbidden), "Expected message not to contain: " + forbidden);
    }
  }
}

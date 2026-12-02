/*
 * Copyright 2021 Google LLC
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

import static com.google.auth.Credentials.GOOGLE_DEFAULT_UNIVERSE;
import static com.google.auth.oauth2.OAuth2Utils.TOKEN_EXCHANGE_URL_FORMAT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.http.HttpStatusCodes;
import com.google.api.client.http.HttpTransport;
import com.google.auth.TestUtils;
import com.google.auth.http.HttpTransportFactory;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/** Tests for {@link DownscopedCredentials}. */
class DownscopedCredentialsTest extends BaseSerializationTest {

  private static final String SA_PRIVATE_KEY_PKCS8 =
      "-----BEGIN PRIVATE KEY-----\n"
          + "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBALX0PQoe1igW12i"
          + "kv1bN/r9lN749y2ijmbc/mFHPyS3hNTyOCjDvBbXYbDhQJzWVUikh4mvGBA07qTj79Xc3yBDfKP2IeyYQIFe0t0"
          + "zkd7R9Zdn98Y2rIQC47aAbDfubtkU1U72t4zL11kHvoa0/RuFZjncvlr42X7be7lYh4p3NAgMBAAECgYASk5wDw"
          + "4Az2ZkmeuN6Fk/y9H+Lcb2pskJIXjrL533vrDWGOC48LrsThMQPv8cxBky8HFSEklPpkfTF95tpD43iVwJRB/Gr"
          + "CtGTw65IfJ4/tI09h6zGc4yqvIo1cHX/LQ+SxKLGyir/dQM925rGt/VojxY5ryJR7GLbCzxPnJm/oQJBANwOCO6"
          + "D2hy1LQYJhXh7O+RLtA/tSnT1xyMQsGT+uUCMiKS2bSKx2wxo9k7h3OegNJIu1q6nZ6AbxDK8H3+d0dUCQQDTrP"
          + "SXagBxzp8PecbaCHjzNRSQE2in81qYnrAFNB4o3DpHyMMY6s5ALLeHKscEWnqP8Ur6X4PvzZecCWU9BKAZAkAut"
          + "LPknAuxSCsUOvUfS1i87ex77Ot+w6POp34pEX+UWb+u5iFn2cQacDTHLV1LtE80L8jVLSbrbrlH43H0DjU5AkEA"
          + "gidhycxS86dxpEljnOMCw8CKoUBd5I880IUahEiUltk7OLJYS/Ts1wbn3kPOVX3wyJs8WBDtBkFrDHW2ezth2QJ"
          + "ADj3e1YhMVdjJW5jqwlD/VNddGjgzyunmiZg0uOXsHXbytYmsA545S8KRQFaJKFXYYFo2kOjqOiC1T2cAzMDjCQ"
          + "==\n-----END PRIVATE KEY-----\n";

  private static final CredentialAccessBoundary CREDENTIAL_ACCESS_BOUNDARY =
      CredentialAccessBoundary.newBuilder()
          .addRule(
              CredentialAccessBoundary.AccessBoundaryRule.newBuilder()
                  .setAvailableResource("//storage.googleapis.com/projects/_/buckets/bucket")
                  .addAvailablePermission("inRole:roles/storage.objectViewer")
                  .build())
          .build();

  static class MockStsTransportFactory implements HttpTransportFactory {

    MockStsTransport transport = new MockStsTransport();

    @Override
    public HttpTransport create() {
      return transport;
    }
  }

  public static class StatefulMockStsTransportFactory implements HttpTransportFactory {

    private static MockStsTransport transport = new MockStsTransport();

    public StatefulMockStsTransportFactory() {}

    @Override
    public HttpTransport create() {
      return transport;
    }
  }

  @Test
  void refreshAccessToken_reserialized_success() throws Exception {
    StatefulMockStsTransportFactory.transport = new MockStsTransport();
    StatefulMockStsTransportFactory transportFactory = new StatefulMockStsTransportFactory();

    // Set token expiration to 1 hour (3_600_000 ms) in the future so that
    // sourceCredential.refreshIfExpired() considers the source token valid and
    // does not attempt an external network call to refresh the source credential.
    long oneHourInMillis = TimeUnit.HOURS.toMillis(1);
    AccessToken sourceAccessToken =
        new AccessToken(
            "sourceAccessToken", new Date(System.currentTimeMillis() + oneHourInMillis));
    GoogleCredentials sourceCredentials =
        ((ServiceAccountCredentials) getServiceAccountSourceCredentials(/* canRefresh= */ true))
            .toBuilder().setAccessToken(sourceAccessToken).build();

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .build();

    // Verify deserialization succeeds and reconstructs the transient HTTP transport factory
    // so that subsequent token refreshes do not throw a NullPointerException.
    DownscopedCredentials deserialized = serializeAndDeserialize(downscopedCredentials);
    assertNotNull(deserialized.getTransportFactory());
    assertEquals(downscopedCredentials, deserialized);
    assertEquals(downscopedCredentials.hashCode(), deserialized.hashCode());

    // In-memory mock transport responds with a valid token exchange without network calls.
    AccessToken accessToken = deserialized.refreshAccessToken();
    assertEquals(
        StatefulMockStsTransportFactory.transport.getAccessToken(), accessToken.getTokenValue());
  }

  @Test
  void refreshAccessToken() throws IOException {
    MockStsTransportFactory transportFactory = new MockStsTransportFactory();

    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ true);

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .build();

    AccessToken accessToken = downscopedCredentials.refreshAccessToken();

    assertEquals(transportFactory.transport.getAccessToken(), accessToken.getTokenValue());

    // Validate CAB specific params.
    Map<String, String> query =
        TestUtils.parseQuery(transportFactory.transport.getRequest().getContentAsString());
    assertNotNull(query.get("options"));
    assertEquals(CREDENTIAL_ACCESS_BOUNDARY.toJson(), query.get("options"));
    assertEquals(
        "urn:ietf:params:oauth:token-type:access_token", query.get("requested_token_type"));

    // Verify domain.
    String url = transportFactory.transport.getRequest().getUrl();
    assertEquals(url, String.format(TOKEN_EXCHANGE_URL_FORMAT, GOOGLE_DEFAULT_UNIVERSE));
  }

  @Test
  void refreshAccessToken_withCustomUniverseDomain() throws IOException {
    MockStsTransportFactory transportFactory = new MockStsTransportFactory();
    String universeDomain = "foobar";
    GoogleCredentials sourceCredentials = getCustomUniverseSourceCredentials(universeDomain);

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .setUniverseDomain(universeDomain)
            .build();

    AccessToken accessToken = downscopedCredentials.refreshAccessToken();

    assertEquals(transportFactory.transport.getAccessToken(), accessToken.getTokenValue());

    // Validate CAB specific params.
    Map<String, String> query =
        TestUtils.parseQuery(transportFactory.transport.getRequest().getContentAsString());
    assertNotNull(query.get("options"));
    assertEquals(CREDENTIAL_ACCESS_BOUNDARY.toJson(), query.get("options"));
    assertEquals(
        "urn:ietf:params:oauth:token-type:access_token", query.get("requested_token_type"));

    // Verify domain.
    String url = transportFactory.transport.getRequest().getUrl();
    assertEquals(String.format(TOKEN_EXCHANGE_URL_FORMAT, universeDomain), url);
  }

  @Test
  void refreshAccessToken_impersonatedNonDefaultUniverseServiceAccount_succeeds()
      throws IOException {
    String universeDomain = "example.com";
    String targetPrincipal = "target@example.iam.gserviceaccount.com";
    MockTokenServerTransportFactory tokenTransportFactory = new MockTokenServerTransportFactory();
    MockStsTransportFactory stsTransportFactory = new MockStsTransportFactory();

    MockIAMCredentialsServiceTransportFactory iamTransportFactory =
        new MockIAMCredentialsServiceTransportFactory(universeDomain);
    iamTransportFactory.getTransport().setTargetPrincipal(targetPrincipal);
    iamTransportFactory.getTransport().setAccessToken("impersonated-access-token");
    iamTransportFactory
        .getTransport()
        .setExpireTime(Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS).toString());
    iamTransportFactory.getTransport().addStatusCodeAndMessage(HttpStatusCodes.STATUS_CODE_OK, "");

    GoogleCredentials sourceSa =
        getServiceAccountSourceCredentials(tokenTransportFactory).toBuilder()
            .setUniverseDomain(universeDomain)
            .build();
    ImpersonatedCredentials impersonatedCredentials =
        ImpersonatedCredentials.newBuilder()
            .setSourceCredentials(sourceSa)
            .setTargetPrincipal(targetPrincipal)
            .setScopes(Collections.singletonList(OAuth2Utils.CLOUD_PLATFORM_SCOPE))
            .setHttpTransportFactory(iamTransportFactory)
            .build();

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(impersonatedCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(stsTransportFactory)
            .setUniverseDomain(universeDomain)
            .build();

    AccessToken accessToken = downscopedCredentials.refreshAccessToken();

    assertEquals(stsTransportFactory.transport.getAccessToken(), accessToken.getTokenValue());
    assertEquals(
        String.format(TOKEN_EXCHANGE_URL_FORMAT, universeDomain),
        stsTransportFactory.transport.getRequest().getUrl());
    Map<String, String> stsQuery =
        TestUtils.parseQuery(stsTransportFactory.transport.getRequest().getContentAsString());
    assertEquals("impersonated-access-token", stsQuery.get("subject_token"));
    assertNotNull(iamTransportFactory.getTransport().getRequest());
    assertTrue(
        iamTransportFactory
            .getTransport()
            .getRequest()
            .getUrl()
            .startsWith("https://iamcredentials." + universeDomain + "/"));
    assertEquals(0, tokenTransportFactory.transport.buildRequestCount);
    assertNull(tokenTransportFactory.transport.getRequest());
  }

  @Test
  void builder_omittedUniverseDomain_inheritsSourceUniverseDomain() throws IOException {
    MockStsTransportFactory transportFactory = new MockStsTransportFactory();
    String universeDomain = "example.com";
    GoogleCredentials sourceCredentials = getCustomUniverseSourceCredentials(universeDomain);

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .build();

    assertEquals(universeDomain, downscopedCredentials.getUniverseDomain());

    downscopedCredentials.refreshAccessToken();
    assertEquals(
        String.format(TOKEN_EXCHANGE_URL_FORMAT, universeDomain),
        transportFactory.transport.getRequest().getUrl());
  }

  @Test
  void builder_whitespaceUniverseDomain_inheritsSourceUniverseDomain() throws IOException {
    GoogleCredentials defaultSourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ true);
    DownscopedCredentials defaultCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(defaultSourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setUniverseDomain("   ")
            .build();
    assertEquals(GOOGLE_DEFAULT_UNIVERSE, defaultCredentials.getUniverseDomain());

    String customUniverseDomain = "example.com";
    GoogleCredentials customSourceCredentials =
        getCustomUniverseSourceCredentials(customUniverseDomain);
    DownscopedCredentials customCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(customSourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setUniverseDomain("   ")
            .build();
    assertEquals(customUniverseDomain, customCredentials.getUniverseDomain());
  }

  @Test
  void builder_explicitDefaultUniverseWithNonDefaultSource_throws() {
    GoogleCredentials sourceCredentials = getCustomUniverseSourceCredentials("example.com");

    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setUniverseDomain(GOOGLE_DEFAULT_UNIVERSE);
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, builder::build);
    assertEquals(
        "The downscoped credential's universe domain must be the same as the source credential.",
        e.getMessage());
  }

  @Test
  void builder_nonDefaultUniverseServiceAccount_throws() throws IOException {
    MockTokenServerTransportFactory tokenTransportFactory = new MockTokenServerTransportFactory();
    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(tokenTransportFactory).toBuilder()
            .setUniverseDomain("example.com")
            .build();

    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setUniverseDomain("example.com");

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, builder::build);
    assertTrue(error.getMessage().contains("ServiceAccountCredentials"));
    assertTrue(error.getMessage().contains("ImpersonatedCredentials"));

    // Omitting setUniverseDomain() inherits the source universe domain and hits the same guard.
    DownscopedCredentials.Builder inheritedBuilder =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY);

    IllegalArgumentException inheritedError =
        assertThrows(IllegalArgumentException.class, inheritedBuilder::build);
    assertTrue(inheritedError.getMessage().contains("ServiceAccountCredentials"));
    assertTrue(inheritedError.getMessage().contains("ImpersonatedCredentials"));
    assertEquals(0, tokenTransportFactory.transport.buildRequestCount);
    assertNull(tokenTransportFactory.transport.getRequest());
  }

  @Test
  void builder_nonDefaultUniverseUserCredentials_throws() {
    MockTokenServerTransportFactory tokenTransportFactory = new MockTokenServerTransportFactory();
    tokenTransportFactory.transport.addClient("test-client-id", "test-client-secret");
    tokenTransportFactory.transport.addRefreshToken("test-refresh-token", "test-access-token");

    AccessToken cachedToken =
        new AccessToken(
            "cached-access-token",
            new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));
    GoogleCredentials sourceCredentials =
        UserCredentials.newBuilder()
            .setClientId("test-client-id")
            .setClientSecret("test-client-secret")
            .setRefreshToken("test-refresh-token")
            .setAccessToken(cachedToken)
            .setHttpTransportFactory(tokenTransportFactory)
            .setUniverseDomain("example.com")
            .build();

    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setUniverseDomain("example.com");

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, builder::build);
    assertTrue(error.getMessage().contains("UserCredentials"));
    assertTrue(error.getMessage().contains("example.com"));

    // Omitting setUniverseDomain() inherits the source universe domain and hits the same guard.
    DownscopedCredentials.Builder inheritedBuilder =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY);

    IllegalArgumentException inheritedError =
        assertThrows(IllegalArgumentException.class, inheritedBuilder::build);
    assertTrue(inheritedError.getMessage().contains("UserCredentials"));
    assertTrue(inheritedError.getMessage().contains("example.com"));
    assertEquals(0, tokenTransportFactory.transport.buildRequestCount);
    assertNull(tokenTransportFactory.transport.getRequest());
  }

  @Test
  void refreshAccessToken_wrappedNonDefaultUniverseServiceAccount_failsClosed() throws IOException {
    MockStsTransportFactory stsTransportFactory = new MockStsTransportFactory();
    MockTokenServerTransportFactory tokenTransportFactory = new MockTokenServerTransportFactory();
    String universeDomain = "example.com";
    GoogleCredentials delegate =
        getServiceAccountSourceCredentials(tokenTransportFactory).toBuilder()
            .setUniverseDomain(universeDomain)
            .build();
    GoogleCredentials wrapped =
        new GoogleCredentials(GoogleCredentials.newBuilder().setUniverseDomain(universeDomain)) {
          @Override
          public AccessToken refreshAccessToken() throws IOException {
            return delegate.refreshAccessToken();
          }
        };

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(wrapped)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(stsTransportFactory)
            .setUniverseDomain(universeDomain)
            .build();

    IOException error = assertThrows(IOException.class, downscopedCredentials::refreshAccessToken);
    assertEquals("Unable to refresh the provided source credential.", error.getMessage());
    assertNotNull(error.getCause());
    assertTrue(error.getCause().getMessage().contains(universeDomain));
    assertEquals(0, tokenTransportFactory.transport.buildRequestCount);
    assertNull(tokenTransportFactory.transport.getRequest());
    assertEquals(0, stsTransportFactory.transport.getRequestCount());
  }

  @Test
  void refreshAccessToken_wrappedNonDefaultUniverseUserCredentials_failsClosed() {
    MockStsTransportFactory stsTransportFactory = new MockStsTransportFactory();
    MockTokenServerTransportFactory tokenTransportFactory = new MockTokenServerTransportFactory();
    tokenTransportFactory.transport.addClient("test-client-id", "test-client-secret");
    tokenTransportFactory.transport.addRefreshToken("test-refresh-token", "test-access-token");

    GoogleCredentials delegate =
        UserCredentials.newBuilder()
            .setClientId("test-client-id")
            .setClientSecret("test-client-secret")
            .setRefreshToken("test-refresh-token")
            .setHttpTransportFactory(tokenTransportFactory)
            .setUniverseDomain("example.com")
            .build();
    GoogleCredentials wrapped =
        new GoogleCredentials(GoogleCredentials.newBuilder().setUniverseDomain("example.com")) {
          @Override
          public AccessToken refreshAccessToken() throws IOException {
            return delegate.refreshAccessToken();
          }
        };

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(wrapped)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(stsTransportFactory)
            .setUniverseDomain("example.com")
            .build();

    IOException error = assertThrows(IOException.class, downscopedCredentials::refreshAccessToken);
    assertEquals("Unable to refresh the provided source credential.", error.getMessage());
    assertNotNull(error.getCause());
    assertTrue(error.getCause().getMessage().contains("example.com"));
    assertEquals(0, tokenTransportFactory.transport.buildRequestCount);
    assertNull(tokenTransportFactory.transport.getRequest());
    assertEquals(0, stsTransportFactory.transport.getRequestCount());
  }

  @Test
  void refreshAccessToken_userCredentials_expectExpiresInCopied() throws IOException {
    // STS only returns expires_in if the source access token belongs to a service account.
    // For other source credential types, we can copy the source credentials expiration as
    // the generated downscoped token will always have the same expiration time as the source
    // credentials.

    MockStsTransportFactory transportFactory = new MockStsTransportFactory();
    transportFactory.transport.setReturnExpiresIn(false);

    GoogleCredentials sourceCredentials = getUserSourceCredentials();

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .build();

    AccessToken accessToken = downscopedCredentials.refreshAccessToken();

    assertEquals(transportFactory.transport.getAccessToken(), accessToken.getTokenValue());

    // Validate that the expires_in has been copied from the source credential.
    assertEquals(
        sourceCredentials.getAccessToken().getExpirationTime(), accessToken.getExpirationTime());
  }

  @Test
  void refreshAccessToken_cantRefreshSourceCredentials_throws() throws IOException {
    MockStsTransportFactory transportFactory = new MockStsTransportFactory();

    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ false);

    DownscopedCredentials downscopedCredentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setHttpTransportFactory(transportFactory)
            .build();

    IOException e = assertThrows(IOException.class, downscopedCredentials::refreshAccessToken);
    assertEquals("Unable to refresh the provided source credential.", e.getMessage());
  }

  @Test
  void builder_noSourceCredential_throws() {
    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY);
    assertThrows(NullPointerException.class, builder::build);
  }

  @Test
  void builder_noCredentialAccessBoundary_throws() throws IOException {
    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setSourceCredential(getServiceAccountSourceCredentials(/* canRefresh= */ true));
    assertThrows(NullPointerException.class, builder::build);
  }

  @Test
  void builder_noTransport_defaults() throws IOException {
    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ true);
    DownscopedCredentials credentials =
        DownscopedCredentials.newBuilder()
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .build();

    GoogleCredentials scopedSourceCredentials =
        sourceCredentials.createScoped(OAuth2Utils.CLOUD_PLATFORM_SCOPE);
    assertEquals(scopedSourceCredentials, credentials.getSourceCredentials());
    assertEquals(CREDENTIAL_ACCESS_BOUNDARY, credentials.getCredentialAccessBoundary());
    assertEquals(OAuth2Utils.HTTP_TRANSPORT_FACTORY, credentials.getTransportFactory());
  }

  @Test
  void builder_noUniverseDomain_defaults() throws IOException {
    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ true);
    DownscopedCredentials credentials =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .build();

    GoogleCredentials scopedSourceCredentials =
        sourceCredentials.createScoped(OAuth2Utils.CLOUD_PLATFORM_SCOPE);
    assertEquals(OAuth2Utils.HTTP_TRANSPORT_FACTORY, credentials.getTransportFactory());
    assertEquals(scopedSourceCredentials, credentials.getSourceCredentials());
    assertEquals(CREDENTIAL_ACCESS_BOUNDARY, credentials.getCredentialAccessBoundary());
    assertEquals(GOOGLE_DEFAULT_UNIVERSE, credentials.getUniverseDomain());
  }

  @Test
  void builder_universeDomainMismatch_throws() throws IOException {
    GoogleCredentials sourceCredentials =
        getServiceAccountSourceCredentials(/* canRefresh= */ true);

    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY)
            .setUniverseDomain("differentUniverseDomain");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, builder::build);
    assertEquals(
        "The downscoped credential's universe domain must be the same as the source credential.",
        e.getMessage());
  }

  @Test
  void builder_sourceUniverseDomainUnavailable_throws() {
    GoogleCredentials sourceCredentials = new MockSourceCredentialWithoutUniverseDomain();

    DownscopedCredentials.Builder builder =
        DownscopedCredentials.newBuilder()
            .setHttpTransportFactory(OAuth2Utils.HTTP_TRANSPORT_FACTORY)
            .setSourceCredential(sourceCredentials)
            .setCredentialAccessBoundary(CREDENTIAL_ACCESS_BOUNDARY);
    IllegalStateException e = assertThrows(IllegalStateException.class, builder::build);
    assertEquals(
        "Error occurred when attempting to retrieve source credential universe domain.",
        e.getMessage());
  }

  private static GoogleCredentials getServiceAccountSourceCredentials(boolean canRefresh)
      throws IOException {
    MockTokenServerTransportFactory transportFactory = new MockTokenServerTransportFactory();
    if (!canRefresh) {
      transportFactory.transport.setError(new IOException());
    }
    return getServiceAccountSourceCredentials(transportFactory);
  }

  private static GoogleCredentials getServiceAccountSourceCredentials(
      MockTokenServerTransportFactory transportFactory) throws IOException {
    String email = "service-account@google.com";

    ServiceAccountCredentials sourceCredentials =
        ServiceAccountCredentials.newBuilder()
            .setClientEmail(email)
            .setPrivateKey(OAuth2Utils.privateKeyFromPkcs8(SA_PRIVATE_KEY_PKCS8))
            .setPrivateKeyId("privateKeyId")
            .setProjectId("projectId")
            .setHttpTransportFactory(transportFactory)
            .build();

    transportFactory.transport.addServiceAccount(email, "accessToken");

    return sourceCredentials.createScoped(OAuth2Utils.CLOUD_PLATFORM_SCOPE);
  }

  private static GoogleCredentials getCustomUniverseSourceCredentials(String universeDomain) {
    return new GoogleCredentials(GoogleCredentials.newBuilder().setUniverseDomain(universeDomain)) {
      @Override
      public AccessToken refreshAccessToken() {
        return new AccessToken(
            "customUniverseAccessToken",
            new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));
      }
    };
  }

  private static GoogleCredentials getUserSourceCredentials() {
    MockTokenServerTransportFactory transportFactory = new MockTokenServerTransportFactory();
    transportFactory.transport.addClient("clientId", "clientSecret");
    transportFactory.transport.addRefreshToken("refreshToken", "accessToken");
    AccessToken accessToken = new AccessToken("accessToken", new Date());
    return UserCredentials.newBuilder()
        .setClientId("clientId")
        .setClientSecret("clientSecret")
        .setRefreshToken("refreshToken")
        .setAccessToken(accessToken)
        .setHttpTransportFactory(transportFactory)
        .build();
  }

  static class MockSourceCredentialWithoutUniverseDomain extends GoogleCredentials {
    @Override
    public String getUniverseDomain() throws IOException {
      throw new IOException();
    }
  }
}

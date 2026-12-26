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

import static com.google.auth.oauth2.ComputeEngineCredentials.METADATA_RESPONSE_EMPTY_CONTENT_ERROR_MESSAGE;
import static com.google.auth.oauth2.ImpersonatedCredentialsTest.SA_CLIENT_EMAIL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.http.HttpStatusCodes;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.json.GenericJson;
import com.google.api.client.json.webtoken.JsonWebToken.Payload;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.client.util.ArrayMap;
import com.google.api.client.util.Clock;
import com.google.auth.Credentials;
import com.google.auth.ServiceAccountSigner.SigningException;
import com.google.auth.TestUtils;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.DefaultCredentialsProviderTest.MockRequestCountingTransportFactory;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Test case for {@link ComputeEngineCredentials}. */
class ComputeEngineCredentialsTest extends BaseSerializationTest {

  private static final URI CALL_URI = URI.create("http://googleapis.com/testapi/v1/foo");

  private TestEnvironmentProvider envProvider;
  @TempDir private Path tempDir;

  @BeforeEach
  void setUp() throws IOException {
    envProvider = new TestEnvironmentProvider();
    // Inject our test environment provider into AgentIdentityUtils
    AgentIdentityUtils.setEnvironmentProvider(envProvider);

    // Speed up polling in tests by using a no-op sleep service
    AgentIdentityUtils.setTimeService(millis -> {});
    // Opt out of bound tokens by default in tests to avoid polling delays
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "false");
  }

  @AfterEach
  void tearDown() {
    // Reset the mocks
    AgentIdentityUtils.resetForTest();
  }

  private static final String TOKEN_URL =
      "http://metadata.google.internal/computeMetadata/v1/instance/service-accounts/default/token";

  // Id Token which includes basic default claims
  public static final String STANDARD_ID_TOKEN =
      "eyJhbGciOiJSUzI1NiIsImtpZCI6ImRmMzc1ODkwOGI3OTIyO"
          + "TNhZDk3N2EwYjk5MWQ5OGE3N2Y0ZWVlY2QiLCJ0eXAiOiJKV1QifQ.eyJhdWQiOiJodHRwczovL2Zvby5iYXIiL"
          + "CJhenAiOiIxMDIxMDE1NTA4MzQyMDA3MDg1NjgiLCJleHAiOjE1NjQ0NzUwNTEsImlhdCI6MTU2NDQ3MTQ1MSwi"
          + "aXNzIjoiaHR0cHM6Ly9hY2NvdW50cy5nb29nbGUuY29tIiwic3ViIjoiMTAyMTAxNTUwODM0MjAwNzA4NTY4In0"
          + ".redacted";

  // Id Token which includes GCE extended claims
  public static final String FULL_ID_TOKEN =
      "eyJhbGciOiJSUzI1NiIsImtpZCI6ImRmMzc1ODkwOGI3OTIyOTNh"
          + "ZDk3N2EwYjk5MWQ5OGE3N2Y0ZWVlY2QiLCJ0eXAiOiJKV1QifQ.eyJhdWQiOiJodHRwczovL2Zvby5iYXIiLCJhe"
          + "nAiOiIxMTIxNzkwNjI3MjAzOTEzMDU4ODUiLCJlbWFpbCI6IjEwNzEyODQxODQ0MzYtY29tcHV0ZUBkZXZlbG9wZ"
          + "XIuZ3NlcnZpY2VhY2NvdW50LmNvbSIsImVtYWlsX3ZlcmlmaWVkIjp0cnVlLCJleHAiOjE1NjQ1MTk0OTYsImdvb"
          + "2dsZSI6eyJjb21wdXRlX2VuZ2luZSI6eyJpbnN0YW5jZV9jcmVhdGlvbl90aW1lc3RhbXAiOjE1NjMyMzA5MDcsI"
          + "mluc3RhbmNlX2lkIjoiMzQ5Nzk3NDM5MzQ0MTE3OTI0MyIsImluc3RhbmNlX25hbWUiOiJpYW0iLCJwcm9qZWN0X"
          + "2lkIjoibWluZXJhbC1taW51dGlhLTgyMCIsInByb2plY3RfbnVtYmVyIjoxMDcxMjg0MTg0NDM2LCJ6b25lIjoid"
          + "XMtY2VudHJhbDEtYSJ9fSwiaWF0IjoxNTY0NTE1ODk2LCJpc3MiOiJodHRwczovL2FjY291bnRzLmdvb2dsZS5jb"
          + "20iLCJzdWIiOiIxMTIxNzkwNjI3MjAzOTEzMDU4ODUifQ.redacted";

  // Id Token which includes GCE extended claims and any VM License data (if applicable)
  public static final String FULL_ID_TOKEN_WITH_LICENSES =
      "eyJhbGciOiJSUzI1NiIsImtpZCI6ImRmMzc1ODkwOG"
          + "I3OTIyOTNhZDk3N2EwYjk5MWQ5OGE3N2Y0ZWVlY2QiLCJ0eXAiOiJKV1QifQ.ew0KICAiYXVkIjogImh0dHBzOi8"
          + "vZm9vLmJhciIsDQogICJhenAiOiAiMTEyMTc5MDYyNzIwMzkxMzA1ODg1IiwNCiAgImVtYWlsIjogIjEyMzQ1Ni1"
          + "jb21wdXRlQGRldmVsb3Blci5nc2VydmljZWFjY291bnQuY29tIiwNCiAgImVtYWlsX3ZlcmlmaWVkIjogdHJ1ZSw"
          + "NCiAgImV4cCI6IDE1NjQ1MTk0OTYsDQogICJnb29nbGUiOiB7DQogICAgImNvbXB1dGVfZW5naW5lIjogew0KICA"
          + "gICAgImluc3RhbmNlX2NyZWF0aW9uX3RpbWVzdGFtcCI6IDE1NjMyMzA5MDcsDQogICAgICAiaW5zdGFuY2VfaWQ"
          + "iOiAiMzQ5Nzk3NDM5MzQ0MTE3OTI0MyIsDQogICAgICAiaW5zdGFuY2VfbmFtZSI6ICJpYW0iLA0KICAgICAgImx"
          + "pY2Vuc2VfaWQiOiBbDQogICAgICAgICIxMDAxMDAwIiwNCiAgICAgICAgIjEwMDEwMDEiLA0KICAgICAgICAiMTA"
          + "wMTAwOCINCiAgICAgIF0sDQogICAgICAicHJvamVjdF9pZCI6ICJmb28tYmFyLTgyMCIsDQogICAgICAicHJvamV"
          + "jdF9udW1iZXIiOiAxMDcxMjg0MTg0NDM2LA0KICAgICAgInpvbmUiOiAidXMtY2VudHJhbDEtYSINCiAgICB9DQo"
          + "gIH0sDQogICJpYXQiOiAxNTY0NTE1ODk2LA0KICAiaXNzIjogImh0dHBzOi8vYWNjb3VudHMuZ29vZ2xlLmNvbSI"
          + "sDQogICJzdWIiOiAiMTEyMTc5MDYyNzIwMzkxMzA1ODg1Ig0KfQ.redacted";
  private static final String ACCESS_TOKEN = "1/MkSJoj1xsli0AccessToken_NKPY2";
  private static final List<String> SCOPES = Arrays.asList("foo", "bar");
  private static final String ACCESS_TOKEN_WITH_SCOPES = "1/MkSJoj1xsli0AccessTokenScoped_NKPY2";
  private static final Map<String, String> SCOPE_TO_ACCESS_TOKEN_MAP =
      Stream.of(
              new String[][] {
                {"default", ACCESS_TOKEN},
                {SCOPES.toString().replaceAll("\\s", ""), ACCESS_TOKEN_WITH_SCOPES},
              })
          .collect(Collectors.toMap(data -> data[0], data -> data[1]));

  @Test
  void buildTokenUrlWithScopes_null_scopes() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setScopes(null).build();
    Collection<String> scopes = credentials.getScopes();
    String tokenUrlWithScopes = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL, tokenUrlWithScopes);
    assertTrue(scopes.isEmpty());
  }

  @Test
  void buildTokenUrlWithScopes_empty_scopes() {
    ComputeEngineCredentials.Builder builder =
        ComputeEngineCredentials.newBuilder().setScopes(Collections.<String>emptyList());
    ComputeEngineCredentials credentials = builder.build();
    Collection<String> scopes = credentials.getScopes();
    String tokenUrlWithScopes = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL, tokenUrlWithScopes);
    assertTrue(scopes.isEmpty());
    assertTrue(builder.getScopes().isEmpty());
  }

  @Test
  void buildTokenUrlWithScopes_single_scope() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setScopes(Collections.singletonList("foo")).build();
    String tokenUrlWithScopes = credentials.createTokenUrlWithScopes();
    Collection<String> scopes = credentials.getScopes();

    assertEquals(TOKEN_URL + "?scopes=foo", tokenUrlWithScopes);
    assertEquals(1, scopes.size());
    assertEquals("foo", scopes.toArray()[0]);
  }

  @Test
  void buildTokenUrlWithScopes_multiple_scopes() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setScopes(Arrays.asList(null, "foo", "", "bar"))
            .build();
    Collection<String> scopes = credentials.getScopes();
    String tokenUrlWithScopes = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?scopes=foo,bar", tokenUrlWithScopes);
    assertEquals(2, scopes.size());
    assertEquals("foo", scopes.toArray()[0]);
    assertEquals("bar", scopes.toArray()[1]);
  }

  @Test
  void buildTokenUrlWithScopes_defaultScopes() {
    ComputeEngineCredentials credentials = ComputeEngineCredentials.newBuilder().build();
    credentials =
        (ComputeEngineCredentials)
            credentials.createScoped(null, Arrays.asList(null, "foo", "", "bar"));
    Collection<String> scopes = credentials.getScopes();
    String tokenUrlWithScopes = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?scopes=foo,bar", tokenUrlWithScopes);
    assertEquals(2, scopes.size());
    assertEquals("foo", scopes.toArray()[0]);
    assertEquals("bar", scopes.toArray()[1]);
  }

  @Test
  void buildTokenUrl_nullTransport() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(null)
            .setBindingEnforcement(ComputeEngineCredentials.BindingEnforcement.ON)
            .build();
    String tokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?binding-enforcement=on", tokenUrl);
  }

  @Test
  void buildTokenUrl_nullBindingEnforcement() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.MTLS)
            .setBindingEnforcement(null)
            .build();
    String tokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?transport=mtls", tokenUrl);
  }

  @Test
  void buildTokenUrl_nullTransport_nullBindingEnforcement() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(null)
            .setBindingEnforcement(null)
            .build();
    String softBoundTokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL, softBoundTokenUrl);
  }

  @Test
  void buildTokenUrl_mtls_transport() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.MTLS)
            .build();
    String tokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?transport=mtls", tokenUrl);
  }

  @Test
  void buildTokenUrl_iam_enforcement() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setBindingEnforcement(ComputeEngineCredentials.BindingEnforcement.IAM_POLICY)
            .build();
    String tokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?binding-enforcement=iam-policy", tokenUrl);
  }

  @Test
  void buildTokenUrlSoftMtlsBound_mtls_transport_iam_enforcement() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.MTLS)
            .setBindingEnforcement(ComputeEngineCredentials.BindingEnforcement.IAM_POLICY)
            .build();
    String softBoundTokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?transport=mtls&binding-enforcement=iam-policy", softBoundTokenUrl);
  }

  @Test
  void buildTokenUrl_always_enforced() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setBindingEnforcement(ComputeEngineCredentials.BindingEnforcement.ON)
            .build();
    String tokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?binding-enforcement=on", tokenUrl);
  }

  @Test
  void buildTokenUrlHardMtlsBound_mtls_transport_always_enforced() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.MTLS)
            .setBindingEnforcement(ComputeEngineCredentials.BindingEnforcement.ON)
            .build();
    String hardBoundTokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?transport=mtls&binding-enforcement=on", hardBoundTokenUrl);
  }

  @Test
  void buildTokenUrlHardDirectPathBound_alts_transport() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.ALTS)
            .build();
    String hardBoundTokenUrl = credentials.createTokenUrlWithScopes();

    assertEquals(TOKEN_URL + "?transport=alts", hardBoundTokenUrl);
  }

  @Test
  void buildScoped_scopesPresent() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setScopes(null).build();
    ComputeEngineCredentials scopedCredentials =
        (ComputeEngineCredentials) credentials.createScoped(Collections.singletonList("foo"));
    Collection<String> scopes = scopedCredentials.getScopes();

    assertEquals(1, scopes.size());
    assertEquals("foo", scopes.toArray()[0]);
  }

  @Test
  void buildScoped_correctMargins() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setScopes(null).build();
    ComputeEngineCredentials scopedCredentials =
        (ComputeEngineCredentials) credentials.createScoped(Collections.singletonList("foo"));

    assertEquals(
        ComputeEngineCredentials.COMPUTE_EXPIRATION_MARGIN,
        scopedCredentials.getExpirationMargin());
    assertEquals(
        ComputeEngineCredentials.COMPUTE_REFRESH_MARGIN, scopedCredentials.getRefreshMargin());
  }

  @Test
  void buildScoped_explicitUniverse() throws IOException {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setScopes(null)
            .setUniverseDomain("some-universe")
            .build();
    ComputeEngineCredentials scopedCredentials =
        (ComputeEngineCredentials) credentials.createScoped(Collections.singletonList("foo"));

    assertEquals("some-universe", scopedCredentials.getUniverseDomain());
    assertTrue(scopedCredentials.isExplicitUniverseDomain());
  }

  @Test
  void createScoped_defaultScopes() {
    GoogleCredentials credentials =
        ComputeEngineCredentials.create().createScoped(null, Collections.singletonList("foo"));
    Collection<String> scopes = ((ComputeEngineCredentials) credentials).getScopes();

    assertEquals(1, scopes.size());
    assertEquals("foo", scopes.toArray()[0]);
  }

  @Test
  void buildScoped_quotaProjectId() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setScopes(null)
            .setQuotaProjectId("some-project-id")
            .build();
    ComputeEngineCredentials scopedCredentials =
        (ComputeEngineCredentials) credentials.createScoped(Collections.singletonList("foo"));

    assertEquals("some-project-id", scopedCredentials.getQuotaProjectId());
  }

  @Test
  void buildDefaultScoped_explicitUniverse() throws IOException {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setScopes(null)
            .setUniverseDomain("some-universe")
            .build();
    ComputeEngineCredentials scopedCredentials =
        (ComputeEngineCredentials) credentials.createScoped(null, Collections.singletonList("foo"));

    assertEquals("some-universe", scopedCredentials.getUniverseDomain());
    assertTrue(scopedCredentials.isExplicitUniverseDomain());
  }

  @Test
  void create_scoped_correctMargins() {
    GoogleCredentials credentials =
        ComputeEngineCredentials.create().createScoped(null, Collections.singletonList("foo"));

    assertEquals(
        ComputeEngineCredentials.COMPUTE_EXPIRATION_MARGIN, credentials.getExpirationMargin());
    assertEquals(ComputeEngineCredentials.COMPUTE_REFRESH_MARGIN, credentials.getRefreshMargin());
  }

  @Test
  void getRequestMetadata_hasAccessToken() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    Map<String, List<String>> metadata = credentials.getRequestMetadata(CALL_URI);

    TestUtils.assertContainsBearerToken(metadata, ACCESS_TOKEN);
    // verify metrics header added and other header intact
    Map<String, List<String>> requestHeaders = transportFactory.transport.getRequest().getHeaders();
    com.google.auth.oauth2.TestUtils.validateMetricsHeader(requestHeaders, "at", "mds");
    assertTrue(requestHeaders.containsKey("metadata-flavor"));
    assertTrue(requestHeaders.get("metadata-flavor").contains("Google"));
  }

  @Test
  void getRequestMetadata_shouldInvalidateAccessTokenWhenScoped_newAccessTokenFromRefresh()
      throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail("SA_CLIENT_EMAIL");
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    Map<String, List<String>> metadata = credentials.getRequestMetadata(CALL_URI);

    TestUtils.assertContainsBearerToken(metadata, ACCESS_TOKEN);

    assertNotNull(credentials.getAccessToken());
    ComputeEngineCredentials scopedCredentialCopy =
        (ComputeEngineCredentials) credentials.createScoped(SCOPES);
    assertNull(scopedCredentialCopy.getAccessToken());
    Map<String, List<String>> metadataForCopiedCredentials =
        scopedCredentialCopy.getRequestMetadata(CALL_URI);
    TestUtils.assertContainsBearerToken(metadataForCopiedCredentials, ACCESS_TOKEN_WITH_SCOPES);
    TestUtils.assertNotContainsBearerToken(metadataForCopiedCredentials, ACCESS_TOKEN);
  }

  @Test
  void getRequestMetadata_multipleCalls_usesCachedToken() throws IOException {
    final AtomicInteger requestCount = new AtomicInteger(0);
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport =
        new MockMetadataServerTransport(SCOPE_TO_ACCESS_TOKEN_MAP) {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (url.startsWith(ComputeEngineCredentials.getTokenServerEncodedUrl())) {
              requestCount.incrementAndGet();
            }
            return super.buildRequest(method, url);
          }
        };
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    Map<String, List<String>> metadata = credentials.getRequestMetadata(CALL_URI);
    TestUtils.assertContainsBearerToken(metadata, ACCESS_TOKEN);
    assertEquals(1, requestCount.get());

    Map<String, List<String>> metadata2 = credentials.getRequestMetadata(CALL_URI);
    TestUtils.assertContainsBearerToken(metadata2, ACCESS_TOKEN);
    assertEquals(1, requestCount.get());
  }

  @Test
  void getRequestMetadata_missingServiceAccount_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND);
    transportFactory.transport.setServiceAccountEmail("SA_CLIENT_EMAIL");
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException exception =
        assertThrows(IOException.class, () -> credentials.getRequestMetadata(CALL_URI));
    String message = exception.getMessage();
    assertTrue(message.contains(Integer.toString(HttpStatusCodes.STATUS_CODE_NOT_FOUND)));
    // Message should mention scopes are missing on the VM.
    assertTrue(message.contains("scope"));
  }

  @Test
  void getRequestMetadata_serverError_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_SERVER_ERROR);
    transportFactory.transport.setServiceAccountEmail("SA_CLIENT_EMAIL");
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException exception =
        assertThrows(IOException.class, () -> credentials.getRequestMetadata(CALL_URI));
    String message = exception.getMessage();
    assertTrue(message.contains(Integer.toString(HttpStatusCodes.STATUS_CODE_SERVER_ERROR)));
    assertTrue(message.contains("Unexpected"));
  }

  @Test
  void equals_true() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    ComputeEngineCredentials explicitUniverseCredentials =
        ComputeEngineCredentials.newBuilder()
            .setUniverseDomain(Credentials.GOOGLE_DEFAULT_UNIVERSE)
            .setHttpTransportFactory(transportFactory)
            .build();
    ComputeEngineCredentials otherCredentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    assertEquals(Credentials.GOOGLE_DEFAULT_UNIVERSE, otherCredentials.getUniverseDomain());
    assertNotEquals(explicitUniverseCredentials, otherCredentials);
    assertNotEquals(otherCredentials, explicitUniverseCredentials);
    ComputeEngineCredentials otherExplicitUniverseCredentials =
        ComputeEngineCredentials.newBuilder()
            .setUniverseDomain(Credentials.GOOGLE_DEFAULT_UNIVERSE)
            .setHttpTransportFactory(transportFactory)
            .build();
    assertEquals(explicitUniverseCredentials, otherExplicitUniverseCredentials);
    assertEquals(otherExplicitUniverseCredentials, explicitUniverseCredentials);
  }

  @Test
  void equals_false_transportFactory() {
    MockHttpTransportFactory httpTransportFactory = new MockHttpTransportFactory();
    MockMetadataServerTransportFactory serverTransportFactory =
        new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(serverTransportFactory)
            .build();
    ComputeEngineCredentials otherCredentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(httpTransportFactory).build();
    assertNotEquals(credentials, otherCredentials);
    assertNotEquals(otherCredentials, credentials);
  }

  @Test
  void toString_explicit_containsFields() {
    MockMetadataServerTransportFactory serverTransportFactory =
        new MockMetadataServerTransportFactory();
    String expectedToString =
        String.format(
            "ComputeEngineCredentials{quotaProjectId=%s, universeDomain=%s,"
                + " isExplicitUniverseDomain=%s, transportFactoryClassName=%s, scopes=%s}",
            "some-project",
            "some-domain",
            true,
            MockMetadataServerTransportFactory.class.getName(),
            "[some scope]");
    GoogleCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(serverTransportFactory)
            .setQuotaProjectId("some-project")
            .setUniverseDomain("some-domain")
            .build();
    credentials = credentials.createScoped("some scope");
    assertEquals(expectedToString, credentials.toString());
  }

  @Test
  void hashCode_equals() {
    MockMetadataServerTransportFactory serverTransportFactory =
        new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(serverTransportFactory)
            .build();
    ComputeEngineCredentials otherCredentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(serverTransportFactory)
            .build();
    assertEquals(credentials.hashCode(), otherCredentials.hashCode());
  }

  @Test
  void toBuilder() {
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(new MockMetadataServerTransportFactory())
            .setQuotaProjectId("quota-project")
            .build();

    ComputeEngineCredentials secondCredentials = credentials.toBuilder().build();

    assertEquals(credentials, secondCredentials);
  }

  @Test
  void serialize() throws IOException, ClassNotFoundException {
    MockMetadataServerTransportFactory serverTransportFactory =
        new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(serverTransportFactory)
            .build();
    GoogleCredentials deserializedCredentials = serializeAndDeserialize(credentials);
    assertEquals(credentials, deserializedCredentials);
    assertEquals(credentials.hashCode(), deserializedCredentials.hashCode());
    assertEquals(credentials.toString(), deserializedCredentials.toString());
    assertSame(Clock.SYSTEM, deserializedCredentials.clock);
    credentials = ComputeEngineCredentials.newBuilder().build();
    deserializedCredentials = serializeAndDeserialize(credentials);
    assertEquals(credentials, deserializedCredentials);
    assertEquals(credentials.hashCode(), deserializedCredentials.hashCode());
    assertEquals(credentials.toString(), deserializedCredentials.toString());
    assertSame(Clock.SYSTEM, deserializedCredentials.clock);
  }

  @Test
  void getAccount_sameAs() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    assertEquals(defaultAccountEmail, credentials.getAccount());

    // metric headers are not supported for getAccount()
    Map<String, List<String>> headers = transportFactory.transport.getRequest().getHeaders();
    assertFalse(headers.containsKey(MetricsUtils.API_CLIENT_HEADER));
  }

  @Test
  void getAccount_missing_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (isGetDefaultServiceAccountsUrl(url)) {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND)
                      .setContent("");
                }
              };
            }
            return super.buildRequest(method, url);
          }
        };
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    RuntimeException exception = assertThrows(RuntimeException.class, credentials::getAccount);
    assertEquals("Failed to get service account", exception.getMessage());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getMessage().contains("404"));
  }

  @Test
  void getAccount_emptyContent_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (isGetDefaultServiceAccountsUrl(url)) {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(HttpStatusCodes.STATUS_CODE_OK);
                }
              };
            }
            return super.buildRequest(method, url);
          }
        };
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    RuntimeException exception = assertThrows(RuntimeException.class, credentials::getAccount);
    assertEquals("Failed to get service account", exception.getMessage());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getMessage().contains("Empty content"));
  }

  @Test
  void sign_sameAs() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";
    byte[] expectedSignature = {0xD, 0xE, 0xA, 0xD};

    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);
    transportFactory.transport.setSignature(expectedSignature);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    assertArrayEquals(expectedSignature, credentials.sign(expectedSignature));
  }

  @Test
  void sign_getUniverseException() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    String defaultAccountEmail = "mail@mail.com";
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    transportFactory.transport.setStatusCode(501);
    assertThrows(IOException.class, credentials::getUniverseDomain);

    byte[] expectedSignature = {0xD, 0xE, 0xA, 0xD};
    SigningException signingException =
        assertThrows(SigningException.class, () -> credentials.sign(expectedSignature));
    assertEquals("Failed to sign: Error obtaining universe domain", signingException.getMessage());
  }

  @Test
  void sign_getAccountFails() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    byte[] expectedSignature = {0xD, 0xE, 0xA, 0xD};

    transportFactory.transport.setSignature(expectedSignature);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    SigningException exception =
        assertThrows(SigningException.class, () -> credentials.sign(expectedSignature));
    assertNotNull(exception.getMessage());
    assertNotNull(exception.getCause());
  }

  @Test
  void sign_accessDenied_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (isSignRequestUrl(url)) {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(HttpStatusCodes.STATUS_CODE_FORBIDDEN)
                      .setContent(TestUtils.errorJson("Sign Error"));
                }
              };
            }
            return super.buildRequest(method, url);
          }
        };

    transportFactory.transport.setAccessToken(ACCESS_TOKEN);
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    byte[] bytes = {0xD, 0xE, 0xA, 0xD};

    SigningException exception =
        assertThrows(SigningException.class, () -> credentials.sign(bytes));
    assertEquals("Failed to sign the provided bytes", exception.getMessage());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getMessage().contains("403"));
  }

  @Test
  void sign_serverError_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (isSignRequestUrl(url)) {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(HttpStatusCodes.STATUS_CODE_SERVER_ERROR)
                      .setContent(TestUtils.errorJson("Sign Error"));
                }
              };
            }
            return super.buildRequest(method, url);
          }
        };

    transportFactory.transport.setAccessToken(ACCESS_TOKEN);
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    byte[] bytes = {0xD, 0xE, 0xA, 0xD};

    SigningException exception =
        assertThrows(SigningException.class, () -> credentials.sign(bytes));
    assertEquals("Failed to sign the provided bytes", exception.getMessage());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getMessage().contains("500"));
  }

  @Test
  void refresh_503_retryable_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(HttpStatusCodes.STATUS_CODE_SERVICE_UNAVAILABLE)
                    .setContent(TestUtils.errorJson("Some error"));
              }
            };
          }
        };

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    IOException exception = assertThrows(IOException.class, credentials::refreshAccessToken);
    assertTrue(exception.getCause().getMessage().contains("503"));
    assertInstanceOf(GoogleAuthException.class, exception);
    assertTrue(((GoogleAuthException) exception).isRetryable());
  }

  @Test
  void refresh_non503_ioexception_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    final Queue<Integer> responseSequence = new ArrayDeque<>();
    IntStream.rangeClosed(400, 600).forEach(responseSequence::add);

    while (!responseSequence.isEmpty()) {
      if (responseSequence.peek() == 503) {
        responseSequence.poll();
        continue;
      }

      transportFactory.transport =
          new MockMetadataServerTransport() {
            @Override
            public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(responseSequence.poll())
                      .setContent(TestUtils.errorJson("Some error"));
                }
              };
            }
          };

      ComputeEngineCredentials credentials =
          ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

      IOException exception = assertThrows(IOException.class, credentials::refreshAccessToken);
      assertFalse(exception instanceof GoogleAuthException);
    }
  }

  @Test
  void getUniverseDomain_fromMetadata() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(HttpStatusCodes.STATUS_CODE_OK)
                    .setContent("some-universe.xyz");
              }
            };
          }
        };

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String universeDomain = credentials.getUniverseDomain();
    assertEquals("some-universe.xyz", universeDomain);
    assertFalse(credentials.isExplicitUniverseDomain());
  }

  @Test
  void getUniverseDomain_fromMetadata_emptyBecomesDefault() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(HttpStatusCodes.STATUS_CODE_OK)
                    .setContent("");
              }
            };
          }
        };

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String universeDomain = credentials.getUniverseDomain();
    assertEquals(Credentials.GOOGLE_DEFAULT_UNIVERSE, universeDomain);
    assertFalse(credentials.isExplicitUniverseDomain());
  }

  @Test
  void getUniverseDomain_fromMetadata_404_default() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND)
                    .setContent("some content");
              }
            };
          }
        };

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String universeDomain = credentials.getUniverseDomain();
    assertEquals(Credentials.GOOGLE_DEFAULT_UNIVERSE, universeDomain);
    assertFalse(credentials.isExplicitUniverseDomain());
  }

  @Test
  void getUniverseDomain_explicitSet_NoMdsCall() throws IOException {
    MockRequestCountingTransportFactory transportFactory =
        new MockRequestCountingTransportFactory();

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(transportFactory)
            .setUniverseDomain("explicit.universe")
            .build();

    String universeDomain = credentials.getUniverseDomain();
    assertEquals("explicit.universe", universeDomain);
    assertTrue(credentials.isExplicitUniverseDomain());
    assertEquals(0, transportFactory.transport.getRequestCount());
  }

  @Test
  void getUniverseDomain_explicitGduSet_NoMdsCall() throws IOException {
    MockRequestCountingTransportFactory transportFactory =
        new MockRequestCountingTransportFactory();

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(transportFactory)
            .setUniverseDomain(Credentials.GOOGLE_DEFAULT_UNIVERSE)
            .build();

    String universeDomain = credentials.getUniverseDomain();
    assertEquals(Credentials.GOOGLE_DEFAULT_UNIVERSE, universeDomain);
    assertTrue(credentials.isExplicitUniverseDomain());
    assertEquals(0, transportFactory.transport.getRequestCount());
  }

  @Test
  void getUniverseDomain_fromMetadata_non404error_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    for (int status = 400; status < 600; status++) {
      // 404 should not throw and tested separately
      if (status == 404) {
        continue;
      }
      transportFactory.transport.setStatusCode(status);
      GoogleAuthException ex =
          assertThrows(GoogleAuthException.class, credentials::getUniverseDomain);
      assertTrue(ex.isRetryable());
    }
  }

  @Test
  void sign_emptyContent_throws() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    String defaultAccountEmail = "mail@mail.com";

    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            if (isSignRequestUrl(url)) {
              return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() {
                  return new MockLowLevelHttpResponse()
                      .setStatusCode(HttpStatusCodes.STATUS_CODE_OK);
                }
              };
            }
            return super.buildRequest(method, url);
          }
        };

    transportFactory.transport.setAccessToken(ACCESS_TOKEN);
    transportFactory.transport.setServiceAccountEmail(defaultAccountEmail);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    byte[] bytes = {0xD, 0xE, 0xA, 0xD};

    SigningException exception =
        assertThrows(SigningException.class, () -> credentials.sign(bytes));
    assertEquals("Failed to sign the provided bytes", exception.getMessage());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getMessage().contains("Empty content"));
  }

  @Test
  void idTokenWithAudience_sameAs() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setIdToken(STANDARD_ID_TOKEN);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String targetAudience = "https://foo.bar";
    IdTokenCredentials tokenCredential =
        IdTokenCredentials.newBuilder()
            .setIdTokenProvider(credentials)
            .setTargetAudience(targetAudience)
            .build();
    tokenCredential.refresh();
    assertEquals(STANDARD_ID_TOKEN, tokenCredential.getAccessToken().getTokenValue());
    assertEquals(STANDARD_ID_TOKEN, tokenCredential.getIdToken().getTokenValue());
    assertEquals(
        targetAudience,
        (String) tokenCredential.getIdToken().getJsonWebSignature().getPayload().getAudience());
  }

  @Test
  void idTokenWithAudience_standard() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String targetAudience = "https://foo.bar";
    IdTokenCredentials tokenCredential =
        IdTokenCredentials.newBuilder()
            .setIdTokenProvider(credentials)
            .setTargetAudience(targetAudience)
            .build();
    tokenCredential.refresh();
    assertEquals(STANDARD_ID_TOKEN, tokenCredential.getAccessToken().getTokenValue());
    assertEquals(STANDARD_ID_TOKEN, tokenCredential.getIdToken().getTokenValue());
    assertNull(tokenCredential.getIdToken().getJsonWebSignature().getPayload().get("google"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void idTokenWithAudience_full() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String targetAudience = "https://foo.bar";
    IdTokenCredentials tokenCredential =
        IdTokenCredentials.newBuilder()
            .setIdTokenProvider(credentials)
            .setTargetAudience(targetAudience)
            .setOptions(Collections.singletonList(IdTokenProvider.Option.FORMAT_FULL))
            .build();
    tokenCredential.refresh();
    Payload p = tokenCredential.getIdToken().getJsonWebSignature().getPayload();
    assertTrue(p.containsKey("google"), "Full ID Token format not provided");
    ArrayMap<String, ArrayMap<String, ?>> googleClaim =
        (ArrayMap<String, ArrayMap<String, ?>>) p.get("google");
    assertTrue(googleClaim.containsKey("compute_engine"));

    // verify metrics header
    Map<String, List<String>> requestHeaders = transportFactory.transport.getRequest().getHeaders();
    com.google.auth.oauth2.TestUtils.validateMetricsHeader(requestHeaders, "it", "mds");
  }

  @Test
  @SuppressWarnings("unchecked")
  void idTokenWithAudience_licenses() throws IOException {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    String targetAudience = "https://foo.bar";
    IdTokenCredentials tokenCredential =
        IdTokenCredentials.newBuilder()
            .setIdTokenProvider(credentials)
            .setTargetAudience(targetAudience)
            .setOptions(
                Arrays.asList(
                    IdTokenProvider.Option.FORMAT_FULL, IdTokenProvider.Option.LICENSES_TRUE))
            .build();
    tokenCredential.refresh();
    Payload p = tokenCredential.getIdToken().getJsonWebSignature().getPayload();
    assertTrue(p.containsKey("google"), "Full ID Token format not provided");
    ArrayMap<String, ArrayMap<String, ?>> googleClaim =
        (ArrayMap<String, ArrayMap<String, ?>>) p.get("google");
    assertTrue(googleClaim.containsKey("compute_engine"));
    ArrayMap<String, ?> computeEngineClaim =
        (ArrayMap<String, ?>) googleClaim.get("compute_engine");
    assertTrue(computeEngineClaim.containsKey("license_id"));
  }

  @Test
  void idTokenWithAudience_404StatusCode() {
    int statusCode = HttpStatusCodes.STATUS_CODE_NOT_FOUND;
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException exception =
        assertThrows(IOException.class, () -> credentials.idTokenWithAudience("Audience", null));
    assertEquals(
        String.format(
            "Error code %s trying to get identity token from"
                + " Compute Engine metadata. This may be because the virtual machine instance"
                + " does not have permission scopes specified.",
            statusCode),
        exception.getMessage());
  }

  @Test
  void idTokenWithAudience_emptyContent() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setEmptyContent(true);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException exception =
        assertThrows(IOException.class, () -> credentials.idTokenWithAudience("Audience", null));
    assertEquals(METADATA_RESPONSE_EMPTY_CONTENT_ERROR_MESSAGE, exception.getMessage());
  }

  @Test
  void idTokenWithAudience_503StatusCode() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_SERVICE_UNAVAILABLE);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    assertThrows(
        GoogleAuthException.class, () -> credentials.idTokenWithAudience("Audience", null));
  }

  @Test
  void getProjectId_metadataServerSuccess() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport =
        new MockMetadataServerTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                return new MockLowLevelHttpResponse()
                    .setStatusCode(HttpStatusCodes.STATUS_CODE_OK)
                    .setContent("some-project-id");
              }
            };
          }
        };

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    String projectId = credentials.getProjectId();
    assertEquals("some-project-id", projectId);
  }

  @Test
  void getProjectId_metadataServerFailure_404StatusCode() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_SERVICE_UNAVAILABLE);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    assertNull(credentials.getProjectId());
  }

  @Test
  void getProjectId_metadataServerFailure_otherStatusCode() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_UNAUTHORIZED);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    assertNull(credentials.getProjectId());
  }

  @Test
  void getProjectId_explicitSet_noMDsCall() {
    MockRequestCountingTransportFactory transportFactory =
        new MockRequestCountingTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    credentials.setProjectId("explicit.project_id");

    assertEquals("explicit.project_id", credentials.getProjectId());
    assertEquals(0, transportFactory.transport.getRequestCount());
  }

  @Test
  void isOnGce_clientError_doesNotRetry_returnsFalseOnUnknownOs() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND);
    DefaultCredentialsProvider provider =
        new DefaultCredentialsProvider() {
          @Override
          String getEnv(String name) {
            if (DefaultCredentialsProvider.NO_GCE_CHECK_ENV_VAR.equals(name)) {
              return "false";
            }
            return super.getEnv(name);
          }

          @Override
          String getOsName() {
            return "Unknown";
          }
        };
    boolean isOnGce = ComputeEngineCredentials.isOnGce(transportFactory, provider);
    assertFalse(isOnGce);
    assertEquals(1, transportFactory.transport.getRequestCount());
  }

  @Test
  void isOnGce_clientError_doesNotRetry_returnsTrueOnLinuxGce() {
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_FORBIDDEN);
    DefaultCredentialsProvider provider =
        new DefaultCredentialsProvider() {
          @Override
          String getEnv(String name) {
            if (DefaultCredentialsProvider.NO_GCE_CHECK_ENV_VAR.equals(name)) {
              return "false";
            }
            return super.getEnv(name);
          }

          @Override
          String getOsName() {
            return "linux";
          }

          @Override
          InputStream readStream(File file) throws FileNotFoundException {
            return new ByteArrayInputStream(
                "Google Compute Engine".getBytes(StandardCharsets.UTF_8));
          }
        };
    boolean isOnGce = ComputeEngineCredentials.isOnGce(transportFactory, provider);
    assertTrue(isOnGce);
    assertEquals(1, transportFactory.transport.getRequestCount());
  }

  @Test
  void refreshAccessToken_agentConfigMissingFile_throws() throws IOException {
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    envProvider.setEnv(
        AgentIdentityUtils.GOOGLE_API_CERTIFICATE_CONFIG,
        tempDir.resolve("missing_config.json").toAbsolutePath().toString());
    AgentIdentityUtils.setWellKnownDir(tempDir.toAbsolutePath().toString() + "/");
    AgentIdentityUtils.setTimeService(millis -> {});
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException e = assertThrows(IOException.class, credentials::refreshAccessToken);
    assertTrue(
        e.getMessage()
            .contains(
                "Unable to find Agent Identity certificate config or file for bound token request"
                    + " after multiple retries."));
  }

  private void setupCertAndKeyConfig() throws IOException {
    Path certSource = null;
    try {
      certSource =
          Paths.get(
              ComputeEngineCredentialsTest.class
                  .getResource("/agent/agent_spiffe_cert.pem")
                  .toURI());
    } catch (URISyntaxException e) {
      throw new IOException("Failed to load test resource", e);
    }
    Path certTarget = tempDir.resolve("certificates.pem");
    Files.copy(certSource, certTarget, StandardCopyOption.REPLACE_EXISTING);

    Path keySource = null;
    try {
      keySource =
          Paths.get(
              ComputeEngineCredentialsTest.class
                  .getResource("/agent/agent_spiffe_key.pem")
                  .toURI());
    } catch (URISyntaxException e) {
      throw new IOException("Failed to load test resource", e);
    }
    Path keyTarget = tempDir.resolve("private_key.pem");
    Files.copy(keySource, keyTarget, StandardCopyOption.REPLACE_EXISTING);

    Path configPath = tempDir.resolve("config.json");
    Map<String, Object> workload = new HashMap<>();
    workload.put("cert_path", certTarget.toAbsolutePath().toString());
    workload.put("key_path", keyTarget.toAbsolutePath().toString());

    Map<String, Object> certConfigs = new HashMap<>();
    certConfigs.put("workload", workload);

    Map<String, Object> config = new HashMap<>();
    config.put("cert_configs", certConfigs);

    String configContent = OAuth2Utils.JSON_FACTORY.toString(config);
    Files.write(configPath, configContent.getBytes(StandardCharsets.UTF_8));
    envProvider.setEnv("GOOGLE_API_CERTIFICATE_CONFIG", configPath.toAbsolutePath().toString());
  }

  @Test
  void refreshAccessToken_withValidCertAndKey_requestsBoundToken() throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(
        AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true"); // Enable bound token
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder()
            .setHttpTransportFactory(transportFactory)
            .setScopes(SCOPES)
            .build();
    AccessToken token = credentials.refreshAccessToken();

    assertNotNull(token);
    MockLowLevelHttpRequest request = transportFactory.transport.getRequest();
    assertEquals("POST", transportFactory.transport.getRequestMethod());
    assertEquals("application/json", request.getContentType());
    assertTrue(request.getUrl().contains("scopes=foo,bar"));
    String body = request.getContentAsString();
    GenericJson bodyJson = OAuth2Utils.JSON_FACTORY.fromString(body, GenericJson.class);
    String expectedCert =
        new String(Files.readAllBytes(tempDir.resolve("certificates.pem")), StandardCharsets.UTF_8)
            .trim();
    assertEquals(expectedCert, ((String) bodyJson.get("certificate_chain")).trim());
  }

  @Test
  void refreshAccessToken_withValidCertAndKey_returnsTokenWithBoundCertificateAndKey()
      throws Exception {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    AccessToken token = credentials.refreshAccessToken();

    assertTrue(token instanceof BoundAccessToken);
    AgentIdentityUtils.CertInfo certInfo = ((BoundAccessToken) token).getCertInfo();
    X509Certificate expectedLeaf;
    try (InputStream in = Files.newInputStream(tempDir.resolve("certificates.pem"))) {
      expectedLeaf =
          (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
    }
    assertEquals(expectedLeaf, certInfo.getCertificate());
    KeyStore keyStore = certInfo.getKeyStore();
    assertNotNull(keyStore);
    String alias = keyStore.aliases().nextElement();
    assertTrue(keyStore.isKeyEntry(alias));
    // MtlsHttpTransportFactory unlocks the key with an empty password.
    assertNotNull(keyStore.getKey(alias, new char[0]));
    assertEquals(expectedLeaf, keyStore.getCertificateChain(alias)[0]);
  }

  @Test
  void refreshAccessToken_extraCertificatesInChain_retainsValidAndSkipsUnparsableAndDuplicates()
      throws Exception {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    Path certPath = tempDir.resolve("certificates.pem");
    CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
    X509Certificate expectedLeaf;
    try (InputStream in = Files.newInputStream(certPath)) {
      expectedLeaf = (X509Certificate) certificateFactory.generateCertificate(in);
    }
    Path extraCertPath =
        Paths.get(
            ComputeEngineCredentialsTest.class
                .getResource("/x509_intermediate_certificate.pem")
                .toURI());
    X509Certificate expectedExtra;
    try (InputStream in = Files.newInputStream(extraCertPath)) {
      expectedExtra = (X509Certificate) certificateFactory.generateCertificate(in);
    }
    String leafPem = new String(Files.readAllBytes(certPath), StandardCharsets.UTF_8).trim();
    String extraPem = new String(Files.readAllBytes(extraCertPath), StandardCharsets.UTF_8).trim();
    String chainPem =
        leafPem
            + "\n"
            + leafPem
            + "\n-----BEGIN CERTIFICATE----------END CERTIFICATE-----\n"
            + extraPem
            + "\n-----BEGIN CERTIFICATE-----\nbm90IGEgY2VydGlmaWNhdGU=\n-----END CERTIFICATE-----\n";
    Files.write(certPath, chainPem.getBytes(StandardCharsets.UTF_8));
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    AccessToken token = credentials.refreshAccessToken();

    assertTrue(token instanceof BoundAccessToken);
    KeyStore keyStore = ((BoundAccessToken) token).getCertInfo().getKeyStore();
    assertNotNull(keyStore);
    String alias = keyStore.aliases().nextElement();
    Certificate[] chain = keyStore.getCertificateChain(alias);
    assertEquals(2, chain.length);
    assertEquals(expectedLeaf, chain[0]);
    assertEquals(expectedExtra, chain[1]);
  }

  @Test
  void refreshAccessToken_boundTokensOptedOut_returnsPlainAccessToken() throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "false");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    AccessToken token = credentials.refreshAccessToken();

    assertFalse(token instanceof BoundAccessToken);
    assertEquals("GET", transportFactory.transport.getRequestMethod());
  }

  @Test
  void boundAccessToken_serializesAsPlainAccessToken() throws Exception {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    AccessToken token = credentials.refreshAccessToken();
    assertTrue(token instanceof BoundAccessToken);

    AccessToken deserialized = serializeAndDeserialize(token);

    assertEquals(AccessToken.class, deserialized.getClass());
    assertEquals(token.getTokenValue(), deserialized.getTokenValue());
    // Serialized as expired, so deserialized credentials mint a new bound token on first use.
    assertEquals(new Date(0), deserialized.getExpirationTime());
  }

  @Test
  void deserializedCredentialsWithBoundToken_mintNewBoundTokenOnFirstUse() throws Exception {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    credentials.refresh();
    assertTrue(credentials.getAccessToken() instanceof BoundAccessToken);

    ComputeEngineCredentials deserialized = serializeAndDeserialize(credentials);
    assertFalse(deserialized.getAccessToken() instanceof BoundAccessToken);

    deserialized.getRequestMetadata(CALL_URI);

    assertTrue(deserialized.getAccessToken() instanceof BoundAccessToken);
  }

  @Test
  void idTokenWithAudience_withValidCertAndKey_requestsBoundToken() throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(
        AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true"); // Enable bound token
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    transportFactory.transport.setIdToken(STANDARD_ID_TOKEN);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IdToken token = credentials.idTokenWithAudience("https://foo.bar", null);

    assertNotNull(token);
    MockLowLevelHttpRequest request = transportFactory.transport.getRequest();
    assertEquals("POST", transportFactory.transport.getRequestMethod());
    assertEquals("application/json", request.getContentType());
    assertTrue(request.getUrl().contains("audience=https://foo.bar"));
    assertTrue(request.getUrl().contains("format=full"));
    String body = request.getContentAsString();
    GenericJson bodyJson = OAuth2Utils.JSON_FACTORY.fromString(body, GenericJson.class);
    String expectedCert =
        new String(Files.readAllBytes(tempDir.resolve("certificates.pem")), StandardCharsets.UTF_8)
            .trim();
    assertEquals(expectedCert, ((String) bodyJson.get("certificate_chain")).trim());
  }

  @Test
  void idTokenWithAudience_disableBoundIdToken_requestsUnboundToken() throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    transportFactory.transport.setIdToken(STANDARD_ID_TOKEN);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IdToken token =
        credentials.idTokenWithAudience(
            "https://foo.bar", Arrays.asList(IdTokenProvider.Option.DISABLE_BOUND_ID_TOKEN));

    assertNotNull(token);
    MockLowLevelHttpRequest request = transportFactory.transport.getRequest();
    assertEquals("GET", transportFactory.transport.getRequestMethod());
    assertTrue(request.getUrl().contains("audience=https://foo.bar"));
    assertFalse(request.getUrl().contains("format=full"));
    assertNull(request.getStreamingContent());
  }

  @Test
  void idTokenWithAudience_disableBoundIdTokenWithFormatFull_requestsUnboundFullToken()
      throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    transportFactory.transport.setIdToken(FULL_ID_TOKEN);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    credentials.idTokenWithAudience(
        "https://foo.bar",
        Arrays.asList(
            IdTokenProvider.Option.FORMAT_FULL, IdTokenProvider.Option.DISABLE_BOUND_ID_TOKEN));

    MockLowLevelHttpRequest request = transportFactory.transport.getRequest();
    assertEquals("GET", transportFactory.transport.getRequestMethod());
    assertTrue(request.getUrl().contains("format=full"));
    assertNull(request.getStreamingContent());
  }

  @Test
  void idTokenWithAudience_disableBoundIdToken_skipsCertificateLookup() throws IOException {
    // The certificate config points to a missing file, which fails a bound token request. With
    // DISABLE_BOUND_ID_TOKEN the certificate is never looked up, so the unbound request succeeds.
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    envProvider.setEnv(
        AgentIdentityUtils.GOOGLE_API_CERTIFICATE_CONFIG,
        tempDir.resolve("missing_config.json").toAbsolutePath().toString());
    AgentIdentityUtils.setWellKnownDir(tempDir.toAbsolutePath().toString() + "/");
    AgentIdentityUtils.setTimeService(millis -> {});
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    transportFactory.transport.setIdToken(STANDARD_ID_TOKEN);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    assertThrows(IOException.class, () -> credentials.idTokenWithAudience("https://foo.bar", null));

    IdToken token =
        credentials.idTokenWithAudience(
            "https://foo.bar", Arrays.asList(IdTokenProvider.Option.DISABLE_BOUND_ID_TOKEN));
    assertNotNull(token);
    assertEquals("GET", transportFactory.transport.getRequestMethod());
  }

  @Test
  void idTokenCredentials_withDisableBoundIdTokenOption_requestsUnboundToken() throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setServiceAccountEmail(SA_CLIENT_EMAIL);
    transportFactory.transport.setIdToken(STANDARD_ID_TOKEN);
    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();

    IdTokenCredentials idTokenCredentials =
        IdTokenCredentials.newBuilder()
            .setIdTokenProvider(credentials)
            .setTargetAudience("https://foo.bar")
            .setOptions(Arrays.asList(IdTokenProvider.Option.DISABLE_BOUND_ID_TOKEN))
            .build();
    idTokenCredentials.refresh();

    MockLowLevelHttpRequest request = transportFactory.transport.getRequest();
    assertEquals("GET", transportFactory.transport.getRequestMethod());
    assertTrue(request.getUrl().contains("audience=https://foo.bar"));
    assertNull(request.getStreamingContent());
  }

  @Test
  void refreshAccessToken_boundToken404_throwsEndpointDoesNotSupportBoundTokensMessage()
      throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException e = assertThrows(IOException.class, credentials::refreshAccessToken);
    assertTrue(e.getMessage().contains("does not support bound tokens"));
  }

  @Test
  void idTokenWithAudience_boundToken404_throwsEndpointDoesNotSupportBoundTokensMessage()
      throws IOException {
    setupCertAndKeyConfig();
    envProvider.setEnv(AgentIdentityUtils.GOOGLE_API_ENABLE_RUNTIME_BOUND_TOKEN, "true");
    MockMetadataServerTransportFactory transportFactory = new MockMetadataServerTransportFactory();
    transportFactory.transport.setStatusCode(HttpStatusCodes.STATUS_CODE_NOT_FOUND);

    ComputeEngineCredentials credentials =
        ComputeEngineCredentials.newBuilder().setHttpTransportFactory(transportFactory).build();
    IOException e =
        assertThrows(
            IOException.class, () -> credentials.idTokenWithAudience("https://foo.bar", null));
    assertTrue(e.getMessage().contains("does not support bound tokens"));
  }

  static class MockMetadataServerTransportFactory implements HttpTransportFactory {

    MockMetadataServerTransport transport =
        new MockMetadataServerTransport(SCOPE_TO_ACCESS_TOKEN_MAP);

    @Override
    public HttpTransport create() {
      return transport;
    }
  }
}

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.dns.spi.v1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.gax.rpc.UnauthenticatedException;
import com.google.api.services.dns.Dns;
import com.google.api.services.dns.model.Project;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.dns.DnsException;
import com.google.cloud.dns.DnsOptions;
import com.google.cloud.http.HttpTransportOptions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.junit.Test;

public class HttpDnsRpcTest {

  private static final String PROJECT_ID = "test-project";
  private static final String CUSTOM_UNIVERSE = "example.com";
  private static final String OTHER_UNIVERSE = "other.example.com";
  private static final String CUSTOM_HOST = "https://custom.example.com/";

  private static GoogleCredentials credentialsForUniverse(String universeDomain) {
    return GoogleCredentials.newBuilder()
        .setAccessToken(
            new AccessToken("test-token", new Date(System.currentTimeMillis() + 3600_000L)))
        .setUniverseDomain(universeDomain)
        .build();
  }

  private static MockHttpTransport capturingTransport(
      final List<String> capturedUrls, final String contentType, final String responseBody) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest(url) {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            capturedUrls.add(getUrl());
            return new MockLowLevelHttpResponse()
                .setStatusCode(200)
                .setContentType(contentType)
                .setContent(responseBody);
          }
        };
      }
    };
  }

  private static HttpTransportOptions transportOptions(MockHttpTransport transport) {
    return HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build();
  }

  private static DnsOptions.Builder baseOptionsBuilder(
      MockHttpTransport transport, GoogleCredentials credentials) {
    return DnsOptions.newBuilder()
        .setProjectId(PROJECT_ID)
        .setCredentials(credentials)
        .setTransportOptions(transportOptions(transport));
  }

  @Test
  public void defaultUniverse_usesDefaultEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "application/json", "{\"kind\":\"dns#project\",\"id\":\"test-project\"}");
    DnsOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();

    assertFalse(options.hasExplicitHost());
    assertEquals(Dns.DEFAULT_BASE_URL, options.getHost());

    Project project = new HttpDnsRpc(options).getProject(Collections.emptyMap());
    assertEquals(PROJECT_ID, project.getId());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith("https://dns.googleapis.com/"));
  }

  @Test
  public void customUniverse_usesUniverseEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "application/json", "{\"kind\":\"dns#project\",\"id\":\"test-project\"}");
    DnsOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    assertFalse(options.hasExplicitHost());

    Project project = new HttpDnsRpc(options).getProject(Collections.emptyMap());
    assertEquals(PROJECT_ID, project.getId());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith("https://dns." + CUSTOM_UNIVERSE + "/"));
  }

  @Test
  public void toBuilder_setUniverseDomain_updatesEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "application/json", "{\"kind\":\"dns#project\",\"id\":\"test-project\"}");
    DnsOptions defaultOptions =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();
    DnsOptions updatedOptions =
        defaultOptions.toBuilder()
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setCredentials(credentialsForUniverse(CUSTOM_UNIVERSE))
            .build();

    assertFalse(updatedOptions.hasExplicitHost());

    new HttpDnsRpc(updatedOptions).getProject(Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith("https://dns." + CUSTOM_UNIVERSE + "/"));
  }

  @Test
  public void explicitHost_overridesUniverseDomainAndSurvivesToBuilder() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "application/json", "{\"kind\":\"dns#project\",\"id\":\"test-project\"}");
    DnsOptions explicitHostOptions =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setHost(CUSTOM_HOST)
            .build();

    assertTrue(explicitHostOptions.hasExplicitHost());
    new HttpDnsRpc(explicitHostOptions).getProject(Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith(CUSTOM_HOST));

    DnsOptions rebuiltOptions =
        explicitHostOptions.toBuilder()
            .setUniverseDomain(OTHER_UNIVERSE)
            .setCredentials(credentialsForUniverse(OTHER_UNIVERSE))
            .build();
    assertTrue(rebuiltOptions.hasExplicitHost());
    new HttpDnsRpc(rebuiltOptions).getProject(Collections.emptyMap());
    assertEquals(2, capturedUrls.size());
    assertTrue(capturedUrls.get(1).startsWith(CUSTOM_HOST));
  }

  @Test
  public void customUniverse_batchRequestUsesUniverseEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "multipart/mixed; boundary=batch_boundary", "--batch_boundary--\r\n");
    DnsOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    HttpDnsRpc rpc = new HttpDnsRpc(options);
    RpcBatch batch = rpc.createBatch();
    batch.addGetProject(
        new RpcBatch.Callback<Project>() {
          @Override
          public void onSuccess(Project response) {}

          @Override
          public void onFailure(GoogleJsonError error) {}
        },
        Collections.emptyMap());
    batch.submit();

    assertEquals(1, capturedUrls.size());
    assertEquals("https://dns." + CUSTOM_UNIVERSE + "/batch", capturedUrls.get(0));
  }

  @Test
  public void mismatchedUniverseDomain_throwsWithoutSendingRequest() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport =
        capturingTransport(
            capturedUrls, "application/json", "{\"kind\":\"dns#project\",\"id\":\"test-project\"}");
    DnsOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    try {
      new HttpDnsRpc(options).getProject(Collections.emptyMap());
      fail("Expected UnauthenticatedException on universe domain mismatch");
    } catch (UnauthenticatedException expected) {
      assertTrue(expected.getMessage().contains(CUSTOM_UNIVERSE));
    }
    assertTrue(capturedUrls.isEmpty());

    try {
      options.getService().getProject();
      fail("Expected DnsException wrapping UnauthenticatedException");
    } catch (DnsException expected) {
      assertTrue(expected.getCause() instanceof UnauthenticatedException);
    }
    assertTrue(capturedUrls.isEmpty());
  }

  @Test
  public void emptyUniverseDomain_throwsIllegalArgumentException() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls, "application/json", "{}");
    DnsOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain("")
            .build();

    try {
      new HttpDnsRpc(options);
      fail("Expected IllegalArgumentException for empty universe domain");
    } catch (IllegalArgumentException expected) {
      assertEquals("The universe domain cannot be empty", expected.getMessage());
    }
    assertTrue(capturedUrls.isEmpty());
  }
}

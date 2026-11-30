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

package com.google.cloud.resourcemanager.spi.v1beta1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.gax.rpc.UnauthenticatedException;
import com.google.api.services.cloudresourcemanager.model.Project;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.resourcemanager.ResourceManagerException;
import com.google.cloud.resourcemanager.ResourceManagerOptions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.junit.Test;

@SuppressWarnings("deprecation")
public class HttpResourceManagerRpcTest {

  private static final String PROJECT_ID = "test-project";
  private static final String CUSTOM_UNIVERSE = "example.com";
  private static final String OTHER_UNIVERSE = "other.example.com";
  private static final String CUSTOM_HOST = "https://custom.example.com/";
  private static final String PROJECT_JSON = "{\"projectId\":\"test-project\"}";

  private static GoogleCredentials credentialsForUniverse(String universeDomain) {
    return GoogleCredentials.newBuilder()
        .setAccessToken(
            new AccessToken("test-token", new Date(System.currentTimeMillis() + 3600_000L)))
        .setUniverseDomain(universeDomain)
        .build();
  }

  private static MockHttpTransport capturingTransport(final List<String> capturedUrls) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest(url) {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            capturedUrls.add(getUrl());
            return new MockLowLevelHttpResponse()
                .setStatusCode(200)
                .setContentType("application/json")
                .setContent(PROJECT_JSON);
          }
        };
      }
    };
  }

  private static ResourceManagerOptions.Builder baseOptionsBuilder(
      MockHttpTransport transport, GoogleCredentials credentials) {
    return ResourceManagerOptions.newBuilder()
        .setCredentials(credentials)
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build());
  }

  @Test
  public void defaultUniverse_usesDefaultEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();

    assertFalse(options.hasExplicitHost());
    assertEquals("https://cloudresourcemanager.googleapis.com", options.getHost());

    Project project = new HttpResourceManagerRpc(options).get(PROJECT_ID, Collections.emptyMap());
    assertEquals(PROJECT_ID, project.getProjectId());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith("https://cloudresourcemanager.googleapis.com/"));
  }

  @Test
  public void customUniverse_usesUniverseEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    assertFalse(options.hasExplicitHost());

    Project project = new HttpResourceManagerRpc(options).get(PROJECT_ID, Collections.emptyMap());
    assertEquals(PROJECT_ID, project.getProjectId());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls.get(0).startsWith("https://cloudresourcemanager." + CUSTOM_UNIVERSE + "/"));
  }

  @Test
  public void toBuilder_setUniverseDomain_updatesEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions defaultOptions =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();
    ResourceManagerOptions updatedOptions =
        defaultOptions.toBuilder()
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setCredentials(credentialsForUniverse(CUSTOM_UNIVERSE))
            .build();

    assertFalse(updatedOptions.hasExplicitHost());

    new HttpResourceManagerRpc(updatedOptions).get(PROJECT_ID, Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls.get(0).startsWith("https://cloudresourcemanager." + CUSTOM_UNIVERSE + "/"));
  }

  @Test
  public void explicitHost_overridesUniverseDomainAndSurvivesToBuilder() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions explicitHostOptions =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setHost(CUSTOM_HOST)
            .build();

    assertTrue(explicitHostOptions.hasExplicitHost());
    new HttpResourceManagerRpc(explicitHostOptions).get(PROJECT_ID, Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith(CUSTOM_HOST));

    ResourceManagerOptions rebuiltOptions =
        explicitHostOptions.toBuilder()
            .setUniverseDomain(OTHER_UNIVERSE)
            .setCredentials(credentialsForUniverse(OTHER_UNIVERSE))
            .build();
    assertTrue(rebuiltOptions.hasExplicitHost());
    new HttpResourceManagerRpc(rebuiltOptions).get(PROJECT_ID, Collections.emptyMap());
    assertEquals(2, capturedUrls.size());
    assertTrue(capturedUrls.get(1).startsWith(CUSTOM_HOST));
  }

  @Test
  public void mismatchedUniverseDomain_throwsWithoutSendingRequest() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    try {
      new HttpResourceManagerRpc(options).get(PROJECT_ID, Collections.emptyMap());
      fail("Expected UnauthenticatedException on universe domain mismatch");
    } catch (UnauthenticatedException expected) {
      assertTrue(expected.getMessage().contains(CUSTOM_UNIVERSE));
    }
    assertTrue(capturedUrls.isEmpty());

    try {
      options.getService().get(PROJECT_ID);
      fail("Expected ResourceManagerException wrapping UnauthenticatedException");
    } catch (ResourceManagerException expected) {
      assertTrue(expected.getCause() instanceof UnauthenticatedException);
    }
    assertTrue(capturedUrls.isEmpty());
  }

  @Test
  public void emptyUniverseDomain_throwsIllegalArgumentException() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain("")
            .build();

    try {
      new HttpResourceManagerRpc(options);
      fail("Expected IllegalArgumentException for empty universe domain");
    } catch (IllegalArgumentException expected) {
      assertEquals("The universe domain cannot be empty", expected.getMessage());
    }
    assertTrue(capturedUrls.isEmpty());
  }
}

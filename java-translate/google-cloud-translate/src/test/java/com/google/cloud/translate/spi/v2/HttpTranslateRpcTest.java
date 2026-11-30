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

package com.google.cloud.translate.spi.v2;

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
import com.google.api.services.translate.model.LanguagesResource;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.translate.TranslateException;
import com.google.cloud.translate.TranslateOptions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.junit.Test;

public class HttpTranslateRpcTest {

  private static final String CUSTOM_UNIVERSE = "example.com";
  private static final String OTHER_UNIVERSE = "other.example.com";
  private static final String CUSTOM_HOST = "https://custom.example.com/";
  private static final String LANGUAGES_JSON =
      "{\"data\":{\"languages\":[{\"language\":\"en\",\"name\":\"English\"}]}}";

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
                .setContent(LANGUAGES_JSON);
          }
        };
      }
    };
  }

  private static TranslateOptions.Builder baseOptionsBuilder(
      MockHttpTransport transport, Credentials credentials) {
    return TranslateOptions.newBuilder()
        .setCredentials(credentials)
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build());
  }

  @Test
  public void defaultUniverse_usesDefaultEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();

    assertFalse(options.hasExplicitHost());
    assertEquals("https://translation.googleapis.com", options.getHost());

    List<LanguagesResource> languages =
        new HttpTranslateRpc(options).listSupportedLanguages(Collections.emptyMap());
    assertEquals(1, languages.size());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls.get(0).startsWith("https://translation.googleapis.com/language/translate/"));
  }

  @Test
  public void customUniverse_usesUniverseEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    assertFalse(options.hasExplicitHost());

    List<LanguagesResource> languages =
        new HttpTranslateRpc(options).listSupportedLanguages(Collections.emptyMap());
    assertEquals(1, languages.size());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls
            .get(0)
            .startsWith("https://translation." + CUSTOM_UNIVERSE + "/language/translate/"));
  }

  @Test
  public void toBuilder_setUniverseDomain_updatesEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions defaultOptions =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com")).build();
    TranslateOptions updatedOptions =
        defaultOptions.toBuilder()
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setCredentials(credentialsForUniverse(CUSTOM_UNIVERSE))
            .build();

    assertFalse(updatedOptions.hasExplicitHost());

    new HttpTranslateRpc(updatedOptions).listSupportedLanguages(Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls
            .get(0)
            .startsWith("https://translation." + CUSTOM_UNIVERSE + "/language/translate/"));
  }

  @Test
  public void explicitHost_overridesUniverseDomainAndSurvivesToBuilder() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions explicitHostOptions =
        baseOptionsBuilder(transport, credentialsForUniverse(CUSTOM_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setHost(CUSTOM_HOST)
            .build();

    assertTrue(explicitHostOptions.hasExplicitHost());
    new HttpTranslateRpc(explicitHostOptions).listSupportedLanguages(Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(capturedUrls.get(0).startsWith(CUSTOM_HOST));

    TranslateOptions rebuiltOptions =
        explicitHostOptions.toBuilder()
            .setUniverseDomain(OTHER_UNIVERSE)
            .setCredentials(credentialsForUniverse(OTHER_UNIVERSE))
            .build();
    assertTrue(rebuiltOptions.hasExplicitHost());
    new HttpTranslateRpc(rebuiltOptions).listSupportedLanguages(Collections.emptyMap());
    assertEquals(2, capturedUrls.size());
    assertTrue(capturedUrls.get(1).startsWith(CUSTOM_HOST));
  }

  @Test
  public void customUniverse_withApiKeyCredentials_usesUniverseEndpoint() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions options =
        baseOptionsBuilder(transport, ApiKeyCredentials.create("test-api-key"))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    new HttpTranslateRpc(options).listSupportedLanguages(Collections.emptyMap());
    assertEquals(1, capturedUrls.size());
    assertTrue(
        capturedUrls
            .get(0)
            .startsWith("https://translation." + CUSTOM_UNIVERSE + "/language/translate/"));
  }

  @Test
  public void mismatchedUniverseDomain_throwsWithoutSendingRequest() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();

    try {
      new HttpTranslateRpc(options).listSupportedLanguages(Collections.emptyMap());
      fail("Expected UnauthenticatedException on universe domain mismatch");
    } catch (UnauthenticatedException expected) {
      assertTrue(expected.getMessage().contains(CUSTOM_UNIVERSE));
    }
    assertTrue(capturedUrls.isEmpty());

    try {
      options.getService().listSupportedLanguages();
      fail("Expected TranslateException wrapping UnauthenticatedException");
    } catch (TranslateException expected) {
      assertTrue(expected.getCause() instanceof UnauthenticatedException);
    }
    assertTrue(capturedUrls.isEmpty());
  }

  @Test
  public void emptyUniverseDomain_throwsIllegalArgumentException() {
    List<String> capturedUrls = new ArrayList<>();
    MockHttpTransport transport = capturingTransport(capturedUrls);
    TranslateOptions options =
        baseOptionsBuilder(transport, credentialsForUniverse("googleapis.com"))
            .setUniverseDomain("")
            .build();

    try {
      new HttpTranslateRpc(options);
      fail("Expected IllegalArgumentException for empty universe domain");
    } catch (IllegalArgumentException expected) {
      assertEquals("The universe domain cannot be empty", expected.getMessage());
    }
    assertTrue(capturedUrls.isEmpty());
  }
}

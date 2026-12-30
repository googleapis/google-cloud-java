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

import com.google.api.client.json.Json;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.resourcemanager.ResourceManagerOptions;
import java.util.Collections;
import org.junit.Test;

public class HttpResourceManagerRpcTest {

  @Test
  public void request_defaultUniverseDomain_targetsGoogleapisHost() {
    MockHttpTransport transport = mockTransport();
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, GoogleCredentials.create(new AccessToken("test-token", null)))
            .build();
    HttpResourceManagerRpc rpc = new HttpResourceManagerRpc(options);

    rpc.get("test-project", Collections.emptyMap());

    assertEquals(
        "https://cloudresourcemanager.googleapis.com/v1/projects/test-project",
        transport.getLowLevelHttpRequest().getUrl());
  }

  @Test
  public void request_explicitUniverseDomain_targetsConfiguredUniverseHost() {
    MockHttpTransport transport = mockTransport();
    GoogleCredentials credentials =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("test-token", null))
            .setUniverseDomain("custom.example.com")
            .build();
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, credentials).setUniverseDomain("custom.example.com").build();
    HttpResourceManagerRpc rpc = new HttpResourceManagerRpc(options);

    rpc.get("test-project", Collections.emptyMap());

    assertEquals(
        "https://cloudresourcemanager.custom.example.com/v1/projects/test-project",
        transport.getLowLevelHttpRequest().getUrl());
  }

  @Test
  public void request_explicitCustomHost_targetsCustomHost() {
    MockHttpTransport transport = mockTransport();
    ResourceManagerOptions options =
        baseOptionsBuilder(transport, GoogleCredentials.create(new AccessToken("test-token", null)))
            .setHost("https://override.example.com")
            .build();
    HttpResourceManagerRpc rpc = new HttpResourceManagerRpc(options);

    rpc.get("test-project", Collections.emptyMap());

    assertEquals(
        "https://override.example.com/v1/projects/test-project",
        transport.getLowLevelHttpRequest().getUrl());
  }

  private static MockHttpTransport mockTransport() {
    return new MockHttpTransport.Builder()
        .setLowLevelHttpResponse(
            new MockLowLevelHttpResponse().setContentType(Json.MEDIA_TYPE).setContent("{}"))
        .build();
  }

  private static ResourceManagerOptions.Builder baseOptionsBuilder(
      MockHttpTransport transport, GoogleCredentials credentials) {
    return ResourceManagerOptions.newBuilder()
        .setCredentials(credentials)
        .setRetrySettings(ServiceOptions.getNoRetrySettings())
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build());
  }
}

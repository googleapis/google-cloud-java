/*
 * Copyright 2017 Google LLC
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

package com.google.cloud.dns;

import static org.junit.Assert.assertEquals;

import com.google.cloud.NoCredentials;
import com.google.cloud.TransportOptions;
import org.easymock.EasyMock;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

public class DnsOptionsTest {

  @Rule public ExpectedException thrown = ExpectedException.none();

  @Test
  public void testInvalidTransport() {
    thrown.expect(IllegalArgumentException.class);
    DnsOptions.newBuilder()
        .setTransportOptions(EasyMock.<TransportOptions>createMock(TransportOptions.class));
  }

  @Test
  public void build_defaultConfiguration_usesDefaultGoogleapisHost() {
    DnsOptions options =
        DnsOptions.newBuilder()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();

    assertEquals("https://dns.googleapis.com/", options.getHost());
  }

  @Test
  public void build_explicitUniverseDomain_resolvesHostFromUniverseDomain() {
    DnsOptions options =
        DnsOptions.newBuilder()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setUniverseDomain("custom.example.com")
            .build();

    assertEquals("https://dns.custom.example.com/", options.getHost());
  }

  @Test
  public void toBuilder_defaultHost_recomputesHostForNewUniverseDomain() {
    DnsOptions original =
        DnsOptions.newBuilder()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .build();

    DnsOptions rebuilt = original.toBuilder().setUniverseDomain("custom.example.com").build();

    assertEquals("https://dns.custom.example.com/", rebuilt.getHost());
  }
}

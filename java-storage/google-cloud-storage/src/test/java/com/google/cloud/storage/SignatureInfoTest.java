/*
 * Copyright 2015 Google LLC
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

package com.google.cloud.storage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.storage.SignatureInfo.Builder;
import com.google.common.hash.Hashing;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class SignatureInfoTest {

  private static final String RESOURCE = "/bucketName/blobName";

  @Test(expected = IllegalArgumentException.class)
  public void requireHttpVerb() {

    new SignatureInfo.Builder(null, 0L, URI.create(RESOURCE)).build();
  }

  @Test(expected = IllegalArgumentException.class)
  public void requireResource() {

    new SignatureInfo.Builder(HttpMethod.GET, 0L, null).build();
  }

  @Test
  public void constructUnsignedPayload() {

    Builder builder =
        new SignatureInfo.Builder(HttpMethod.PUT, 0L, URI.create(RESOURCE))
            .setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V2);

    String unsignedPayload = builder.build().constructUnsignedPayload();

    assertEquals("PUT\n\n\n0\n" + RESOURCE, unsignedPayload);
  }

  @Test
  public void constructUnsignedPayloadWithExtensionHeaders() {

    Builder builder =
        new SignatureInfo.Builder(HttpMethod.PUT, 0L, URI.create(RESOURCE))
            .setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V2);

    Map<String, String> extensionHeaders = new HashMap<>();
    extensionHeaders.put("x-goog-acl", "public-read");
    extensionHeaders.put("x-goog-meta-owner", "myself");

    builder.setCanonicalizedExtensionHeaders(extensionHeaders);

    String unsignedPayload = builder.build().constructUnsignedPayload();

    String rawPayload = "PUT\n\n\n0\nx-goog-acl:public-read\nx-goog-meta-owner:myself\n" + RESOURCE;

    assertEquals(rawPayload, unsignedPayload);
  }

  @Test
  public void constructV4UnsignedPayload() {
    Builder builder = new SignatureInfo.Builder(HttpMethod.PUT, 10L, URI.create(RESOURCE));

    builder.setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V4);
    builder.setAccountEmail("me@google.com");
    builder.setTimestamp(1000000000000L);

    String unsignedPayload = builder.build().constructUnsignedPayload();

    assertTrue(
        unsignedPayload.startsWith(
            "GOOG4-RSA-SHA256\n" + "20010909T014640Z\n" + "20010909/auto/storage/goog4_request\n"));
  }

  @Test
  public void constructV4QueryString() {
    Builder builder = new SignatureInfo.Builder(HttpMethod.PUT, 10L, URI.create(RESOURCE));

    builder.setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V4);
    builder.setAccountEmail("me@google.com");
    builder.setTimestamp(1000000000000L);

    String queryString = builder.build().constructV4QueryString();
    assertEquals(
        "X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Credential=me%40google.com%2F20010909%2F"
            + "auto%2Fstorage%2Fgoog4_request&X-Goog-Date=20010909T014640Z&X-Goog-Expires=10&X-Goog-SignedHeaders=host",
        queryString);
  }

  @Test
  public void constructV4UnsignedPayloadWithContentSha256Header() {
    Builder builder = new SignatureInfo.Builder(HttpMethod.PUT, 10L, URI.create(RESOURCE));
    builder.setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V4);
    builder.setAccountEmail("me@google.com");
    builder.setTimestamp(1000000000000L);

    Map<String, String> extensionHeaders = new HashMap<>();
    // Add the header with a lowercase key, which triggers the bug.
    String contentSha256 = "sha256";
    extensionHeaders.put("X-goog-content-sha256", contentSha256);
    builder.setCanonicalizedExtensionHeaders(extensionHeaders);

    // This is the payload hash that SHOULD be generated
    String correctCanonicalRequest =
        "PUT\n"
            + "/bucketName/blobName\n"
            + "X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Credential=me%40google.com%2F20010909%2Fauto%2Fstorage%2Fgoog4_request&X-Goog-Date=20010909T014640Z&X-Goog-Expires=10&X-Goog-SignedHeaders=host%3Bx-goog-content-sha256\n"
            + "host:storage.googleapis.com\n"
            + "x-goog-content-sha256:"
            + contentSha256
            + "\n"
            + "\n"
            + "host;x-goog-content-sha256\n"
            + contentSha256;
    String expectedPayloadHash =
        Hashing.sha256().hashString(correctCanonicalRequest, StandardCharsets.UTF_8).toString();

    String unsignedPayload = builder.build().constructUnsignedPayload();
    String[] parts = unsignedPayload.split("\n");
    String generatedPayloadHash = parts[parts.length - 1];

    assertEquals(expectedPayloadHash, generatedPayloadHash);
  }

  @Test
  public void defaultSignatureVersionUsesV4() {
    SignatureInfo defaultInfo =
        new SignatureInfo.Builder(HttpMethod.PUT, 604800L, URI.create(RESOURCE))
            .setAccountEmail("me@google.com")
            .setTimestamp(1000000000000L)
            .build();
    SignatureInfo explicitV4Info =
        new SignatureInfo.Builder(HttpMethod.PUT, 604800L, URI.create(RESOURCE))
            .setSignatureVersion(Storage.SignUrlOption.SignatureVersion.V4)
            .setAccountEmail("me@google.com")
            .setTimestamp(1000000000000L)
            .build();

    assertEquals(Storage.SignUrlOption.SignatureVersion.V4, defaultInfo.getSignatureVersion());
    assertEquals(
        explicitV4Info.constructUnsignedPayload(), defaultInfo.constructUnsignedPayload());
    assertEquals(explicitV4Info.constructV4QueryString(), defaultInfo.constructV4QueryString());
    assertEquals(
        "storage.googleapis.com", defaultInfo.getCanonicalizedExtensionHeaders().get("host"));

    SignatureInfo copiedInfo = new SignatureInfo.Builder(defaultInfo).build();
    assertEquals(Storage.SignUrlOption.SignatureVersion.V4, copiedInfo.getSignatureVersion());
    assertEquals(explicitV4Info.constructUnsignedPayload(), copiedInfo.constructUnsignedPayload());
  }

  @Test
  public void defaultSignatureVersionRequiresAccountEmail() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new SignatureInfo.Builder(HttpMethod.GET, 10L, URI.create(RESOURCE))
                    .setTimestamp(1000000000000L)
                    .build());
    assertTrue(thrown.getMessage().contains("Account email"));
  }

  @Test
  public void defaultSignatureVersionRequiresPositiveTimestamp() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new SignatureInfo.Builder(HttpMethod.GET, 10L, URI.create(RESOURCE))
                    .setAccountEmail("me@google.com")
                    .build());
    assertTrue(thrown.getMessage().contains("Timestamp"));
  }

  @Test
  public void defaultSignatureVersionRejectsExpirationOverSevenDays() {
    IllegalArgumentException thrown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new SignatureInfo.Builder(HttpMethod.GET, 604801L, URI.create(RESOURCE))
                    .setAccountEmail("me@google.com")
                    .setTimestamp(1000000000000L)
                    .build());
    assertTrue(thrown.getMessage().contains("7 days"));
  }

  @Test
  public void v4PreservesMixedCaseHostHeaderWithoutAppendingDefaultHost() {
    Map<String, String> extensionHeaders = new HashMap<>();
    extensionHeaders.put("Host", "custom.example.com");

    SignatureInfo defaultInfo =
        new SignatureInfo.Builder(HttpMethod.GET, 10L, URI.create(RESOURCE))
            .setAccountEmail("me@google.com")
            .setTimestamp(1000000000000L)
            .setCanonicalizedExtensionHeaders(extensionHeaders)
            .build();

    assertEquals(1, defaultInfo.getCanonicalizedExtensionHeaders().size());
    assertEquals("custom.example.com", defaultInfo.getCanonicalizedExtensionHeaders().get("Host"));

    String expectedCanonicalRequest =
        "GET\n"
            + RESOURCE
            + "\n"
            + "X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Credential=me%40google.com%2F20010909%2Fauto%2Fstorage%2Fgoog4_request&X-Goog-Date=20010909T014640Z&X-Goog-Expires=10&X-Goog-SignedHeaders=host\n"
            + "host:custom.example.com\n"
            + "\n"
            + "host\n"
            + "UNSIGNED-PAYLOAD";
    String expectedPayloadHash =
        Hashing.sha256().hashString(expectedCanonicalRequest, StandardCharsets.UTF_8).toString();

    String[] parts = defaultInfo.constructUnsignedPayload().split("\n");
    assertEquals(expectedPayloadHash, parts[parts.length - 1]);
  }
}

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

package com.google.cloud.bigquery.spi.v2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.services.bigquery.model.Job;
import com.google.cloud.NoCredentials;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class HttpBigQueryRpcUploadRedirectTest {

  private static final String ENDPOINT = "https://bigquery.googleapis.com";
  private static final String SAME_ORIGIN_UPLOAD_URL =
      "https://bigquery.googleapis.com/upload/bigquery/v2/projects/test-project/jobs?upload_id=abc";
  private static final byte[] PAYLOAD = "payload".getBytes(StandardCharsets.UTF_8);

  private static final class StubTransport extends MockHttpTransport {
    final List<String> requestedUrls = new ArrayList<>();
    private final int statusCode;
    private final String locationHeader;

    StubTransport(int statusCode, String locationHeader) {
      this.statusCode = statusCode;
      this.locationHeader = locationHeader;
    }

    @Override
    public LowLevelHttpRequest buildRequest(String method, String url) {
      requestedUrls.add(url);
      return new MockLowLevelHttpRequest(url) {
        @Override
        public LowLevelHttpResponse execute() {
          MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
          response.setStatusCode(statusCode);
          if (locationHeader != null) {
            response.addHeader("Location", locationHeader);
          }
          return response;
        }
      };
    }
  }

  private static HttpBigQueryRpc createRpc(StubTransport transport) {
    BigQueryOptions options =
        BigQueryOptions.newBuilder()
            .setProjectId("test-project")
            .setHost(ENDPOINT)
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(
                BigQueryOptions.getDefaultHttpTransportOptions().toBuilder()
                    .setHttpTransportFactory(() -> transport)
                    .build())
            .build();
    return new HttpBigQueryRpc(options);
  }

  private static void assertRejectsLocation(String badLocation) {
    StubTransport transport = new StubTransport(200, badLocation);
    BigQueryException ex =
        assertThrows(BigQueryException.class, () -> createRpc(transport).open(new Job()));
    assertFalse(ex.isRetryable());
    assertFalse(ex.getMessage().contains("secret"));
    assertFalse(ex.getMessage().contains(badLocation));
    assertEquals(1, transport.requestedUrls.size());
  }

  @Test
  void open_allowsSameOriginLocationWithNormalizedDefaultPort() {
    String uploadUrl =
        "https://BIGQUERY.GOOGLEAPIS.COM:443/upload/bigquery/v2/projects/p/jobs?upload_id=abc";
    StubTransport transport = new StubTransport(200, uploadUrl);
    assertEquals(uploadUrl, createRpc(transport).open(new Job()));
  }

  @Test
  void open_rejectsDifferentHostWithoutLeakingUri() {
    assertRejectsLocation("https://other.example/upload?token=secret");
  }

  @Test
  void open_rejectsDifferentPortWithoutLeakingUri() {
    assertRejectsLocation("https://bigquery.googleapis.com:8443/upload?token=secret");
  }

  @Test
  void open_rejectsHttpsToHttpDowngradeWithoutLeakingUri() {
    assertRejectsLocation("http://bigquery.googleapis.com:443/upload?token=secret");
  }

  @Test
  void open_rejectsUserInfoWithoutLeakingUri() {
    assertRejectsLocation("https://user:pass@bigquery.googleapis.com/upload?token=secret");
  }

  @Test
  void open_rejectsUnsupportedSchemeWithoutLeakingUri() {
    assertRejectsLocation("file:///etc/passwd?token=secret");
  }

  @Test
  void open_rejectsRelativeLocationWithoutLeakingUri() {
    assertRejectsLocation("/upload/relative?token=secret");
  }

  @Test
  void open_rejectsMalformedLocationWithoutLeakingUri() {
    assertRejectsLocation("https://bigquery.googleapis.com/bad uri?token=secret");
  }

  @Test
  void open_rejectsMissingLocationHeader() {
    StubTransport transport = new StubTransport(200, null);
    BigQueryException ex =
        assertThrows(BigQueryException.class, () -> createRpc(transport).open(new Job()));
    assertFalse(ex.isRetryable());
  }

  @Test
  void open_doesNotFollowRedirects() {
    StubTransport transport = new StubTransport(302, "https://target.example/redirected");
    BigQueryException ex =
        assertThrows(BigQueryException.class, () -> createRpc(transport).open(new Job()));
    assertEquals(302, ex.getCode());
    assertFalse(ex.isRetryable());
    assertEquals(1, transport.requestedUrls.size());
  }

  @Test
  void write_rejectsCrossOriginUploadIdWithoutSendingRequest() {
    StubTransport transport = new StubTransport(200, null);
    String badUploadId = "https://other.example/upload?token=secret";
    BigQueryException ex =
        assertThrows(
            BigQueryException.class,
            () -> createRpc(transport).write(badUploadId, PAYLOAD, 0, 0, PAYLOAD.length, true));
    assertFalse(ex.isRetryable());
    assertFalse(ex.getMessage().contains("secret"));
    assertFalse(ex.getMessage().contains(badUploadId));
    assertTrue(transport.requestedUrls.isEmpty());
  }

  @Test
  void write_finalChunkDoesNotFollowRedirects() {
    StubTransport transport = new StubTransport(302, "https://target.example/redirected");
    BigQueryException ex =
        assertThrows(
            BigQueryException.class,
            () ->
                createRpc(transport)
                    .write(SAME_ORIGIN_UPLOAD_URL, PAYLOAD, 0, 0, PAYLOAD.length, true));
    assertEquals(302, ex.getCode());
    assertFalse(ex.isRetryable());
    assertEquals(Collections.singletonList(SAME_ORIGIN_UPLOAD_URL), transport.requestedUrls);
  }

  @Test
  void write_nonFinal308WithLocationDoesNotFollowRedirect() {
    StubTransport transport = new StubTransport(308, "https://target.example/redirected");
    assertNull(
        createRpc(transport).write(SAME_ORIGIN_UPLOAD_URL, PAYLOAD, 0, 0, PAYLOAD.length, false));
    assertEquals(Collections.singletonList(SAME_ORIGIN_UPLOAD_URL), transport.requestedUrls);
  }
}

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

package com.google.cloud.storage.spi.v1;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.cloud.NoCredentials;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.StorageOptions;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class ResumableSessionUriTest {

  private HttpServer primaryServer;
  private HttpServer targetServer;
  private final AtomicInteger primaryHits = new AtomicInteger();
  private final AtomicInteger targetHits = new AtomicInteger();
  private volatile int responseCode;
  private volatile String responseLocation;

  @Before
  public void setUp() throws Exception {
    primaryServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    primaryServer.createContext(
        "/",
        exchange -> {
          primaryHits.incrementAndGet();
          drainRequestBody(exchange);
          if (responseLocation != null) {
            exchange.getResponseHeaders().set("Location", responseLocation);
          }
          exchange.sendResponseHeaders(responseCode, -1);
          exchange.close();
        });
    primaryServer.start();

    targetServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    targetServer.createContext(
        "/",
        exchange -> {
          targetHits.incrementAndGet();
          drainRequestBody(exchange);
          byte[] json =
              "{\"bucket\":\"example-bucket\",\"name\":\"example-object\"}"
                  .getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().set("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, json.length);
          try (OutputStream out = exchange.getResponseBody()) {
            out.write(json);
          }
          exchange.close();
        });
    targetServer.start();
  }

  @After
  public void tearDown() {
    if (primaryServer != null) {
      primaryServer.stop(0);
    }
    if (targetServer != null) {
      targetServer.stop(0);
    }
  }

  private String primaryBaseUrl() {
    return "http://127.0.0.1:" + primaryServer.getAddress().getPort();
  }

  private String targetUploadUrl() {
    return "http://127.0.0.1:"
        + targetServer.getAddress().getPort()
        + "/upload/storage/v1/b/example-bucket/o?upload_id=example-session";
  }

  private void assertSessionUriRejected(StorageException ex) {
    assertThat(ex.getReason()).isEqualTo("invalid");
    assertThat(ex.isRetryable()).isFalse();
    assertThat(ex.getMessage()).isEqualTo(ResumableSessionUriValidator.INVALID_LOCATION_MESSAGE);
    assertThat(primaryHits.get()).isEqualTo(1);
    assertThat(targetHits.get()).isEqualTo(0);
  }

  private static void writeAndClose(WriteChannel writer) throws IOException {
    try (WriteChannel w = writer) {
      w.write(ByteBuffer.wrap("example".getBytes(StandardCharsets.UTF_8)));
    }
  }

  @Test
  public void acceptsMatchingOrigins() {
    String[][] validPairs = {
      {
        "https://storage.googleapis.com/upload/storage/v1/b/example-bucket/o?upload_id=abc",
        "https://storage.googleapis.com/"
      },
      {
        "HTTPS://STORAGE.GOOGLEAPIS.COM/upload/storage/v1/b/example-bucket/o",
        "https://storage.googleapis.com/"
      },
      {"https://storage.googleapis.com:443/upload/session", "https://storage.googleapis.com/"},
      {"https://storage.googleapis.com/upload/session", "https://storage.googleapis.com:443/"},
      {"http://localhost:80/upload/session", "http://localhost/"},
      {
        "http://127.0.0.1:4443/upload/storage/v1/b/example-bucket/o?upload_id=abc",
        "http://127.0.0.1:4443/"
      },
      {"http://fake_gcs:4443/upload/session", "http://fake_gcs:4443/"}
    };
    for (String[] pair : validPairs) {
      ResumableSessionUriValidator.validate(pair[0], pair[1]);
    }
  }

  @Test
  public void rejectsInvalidOrMismatchedOrigins() {
    String expected = "https://storage.googleapis.com/";
    List<String> rejected =
        Arrays.asList(
            null,
            "",
            "   ",
            "/upload/session",
            "not a url",
            "http://storage.googleapis.com/upload/session",
            "ftp://storage.googleapis.com/upload/session",
            "https://other.example.com/upload/session",
            "https://sub.storage.googleapis.com/upload/session",
            "https://storage.googleapis.com:8443/upload/session",
            "https://user@storage.googleapis.com/upload/session");
    for (String candidate : rejected) {
      StorageException ex =
          assertThrows(
              String.valueOf(candidate),
              StorageException.class,
              () -> ResumableSessionUriValidator.validate(candidate, expected));
      assertThat(ex.getCode()).isEqualTo(0);
      assertThat(ex.getReason()).isEqualTo("invalid");
      assertThat(ex.isRetryable()).isFalse();
      assertThat(ex.getMessage()).isEqualTo(ResumableSessionUriValidator.INVALID_LOCATION_MESSAGE);
    }
  }

  @Test
  public void validateForSignedUrlHandlesVirtualHostedAndPathStyleOrigins() {
    String endpoint = "https://storage.googleapis.com/";
    String virtualHostedSignedUrl =
        "https://example-bucket.storage.googleapis.com/example-object?X-Goog-Signature=abc";
    String pathStyleSignedUrl =
        "https://storage.googleapis.com/example-bucket/example-object?X-Goog-Signature=abc";
    String bucketBoundSignedUrl = "https://cdn.example.com/example-object?X-Goog-Signature=abc";

    String[][] acceptedCases = {
      {
        "https://storage.googleapis.com/example-bucket/example-object?upload_id=u1",
        virtualHostedSignedUrl
      },
      {
        "https://example-bucket.storage.googleapis.com/example-object?upload_id=u2",
        virtualHostedSignedUrl
      },
      {
        "https://storage.googleapis.com/example-bucket/example-object?upload_id=u3",
        pathStyleSignedUrl
      },
      {"https://cdn.example.com/example-object?upload_id=u4", bucketBoundSignedUrl},
      {
        "https://storage.googleapis.com/example-bucket/example-object?upload_id=u5",
        bucketBoundSignedUrl
      }
    };
    for (String[] pair : acceptedCases) {
      ResumableSessionUriValidator.validateForSignedUrl(pair[0], pair[1], endpoint);
    }

    List<String> rejectedForVirtualHosted =
        Arrays.asList(
            "http://storage.googleapis.com/example-bucket/example-object?upload_id=u",
            "https://other-bucket.storage.googleapis.com/example-object?upload_id=u",
            "https://other.example.com/upload/session");
    for (String candidate : rejectedForVirtualHosted) {
      StorageException ex =
          assertThrows(
              candidate,
              StorageException.class,
              () ->
                  ResumableSessionUriValidator.validateForSignedUrl(
                      candidate, virtualHostedSignedUrl, endpoint));
      assertThat(ex.getReason()).isEqualTo("invalid");
      assertThat(ex.isRetryable()).isFalse();
    }

    StorageException pathSubdomainEx =
        assertThrows(
            StorageException.class,
            () ->
                ResumableSessionUriValidator.validateForSignedUrl(
                    "https://example-bucket.storage.googleapis.com/example-object?upload_id=u",
                    pathStyleSignedUrl,
                    endpoint));
    assertThat(pathSubdomainEx.getReason()).isEqualTo("invalid");
  }

  @Test
  public void validateForSignedUrlKeepsHttpsSchemeOfSignedUrl() {
    String httpEndpoint = "http://localhost:9000/";
    ResumableSessionUriValidator.validateForSignedUrl(
        "http://localhost:9000/upload/session",
        "http://localhost:9000/example-bucket/example-object?X-Goog-Signature=abc",
        httpEndpoint);

    StorageException ex =
        assertThrows(
            StorageException.class,
            () ->
                ResumableSessionUriValidator.validateForSignedUrl(
                    "http://localhost:9000/upload/session",
                    "https://storage.googleapis.com/example-bucket/example-object?X-Goog-Signature=abc",
                    httpEndpoint));
    assertThat(ex.getReason()).isEqualTo("invalid");
    assertThat(ex.isRetryable()).isFalse();
  }

  @Test
  public void openRejectsMismatchedLocationOn200() throws Exception {
    responseCode = 200;
    responseLocation = targetUploadUrl();
    try (Storage storage = newStorage(primaryBaseUrl())) {
      BlobInfo blobInfo = BlobInfo.newBuilder("example-bucket", "example-object").build();
      StorageException ex =
          assertThrows(StorageException.class, () -> writeAndClose(storage.writer(blobInfo)));
      assertSessionUriRejected(ex);
    }
  }

  @Test
  public void openSignedUrlRejectsMismatchedLocationOn201() throws Exception {
    responseCode = 201;
    responseLocation = targetUploadUrl();
    URL signedUrl =
        new URL(
            primaryBaseUrl()
                + "/example-bucket/example-object"
                + "?GoogleAccessId=example@example.com&Expires=123456&Signature=example");
    try (Storage storage = newStorage(primaryBaseUrl())) {
      StorageException ex =
          assertThrows(StorageException.class, () -> writeAndClose(storage.writer(signedUrl)));
      assertSessionUriRejected(ex);
    }
  }

  private static Storage newStorage(String baseUrl) {
    return StorageOptions.http()
        .setHost(baseUrl)
        .setProjectId("example-project")
        .setCredentials(NoCredentials.getInstance())
        .build()
        .getService();
  }

  private static void drainRequestBody(HttpExchange exchange) throws IOException {
    try (InputStream in = exchange.getRequestBody()) {
      byte[] buf = new byte[1024];
      while (in.read(buf) != -1) {
        // drain
      }
    }
  }
}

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

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.WriteChannel;
import com.google.cloud.storage.spi.v1.HttpStorageRpc;
import com.google.common.collect.ImmutableMap;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class Resumable308HandlingTest {

  private static final int CHUNK_SIZE = 256 * 1024;

  private HttpServer server;
  private HttpServer targetServer;
  private final AtomicInteger targetHits = new AtomicInteger();
  private final AtomicReference<HttpHandler> handlerRef = new AtomicReference<>();
  private HttpStorageRpc rpc;
  private HttpClientContext clientContext;

  @Before
  public void setUp() throws Exception {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          drainRequestBody(exchange);
          handlerRef.get().handle(exchange);
        });
    server.start();
    targetServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    targetServer.createContext(
        "/",
        exchange -> {
          targetHits.incrementAndGet();
          drainRequestBody(exchange);
          sendObjectJson(exchange, 0);
        });
    targetServer.start();
    rpc = (HttpStorageRpc) newOptions(baseUrl()).getStorageRpcV1();
    clientContext = HttpClientContext.from(rpc);
  }

  @After
  public void tearDown() {
    if (server != null) {
      server.stop(0);
    }
    if (targetServer != null) {
      targetServer.stop(0);
    }
  }

  private String baseUrl() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  private static String relativeUploadPath() {
    return "/upload/storage/v1/b/example-bucket/o?upload_id=example-session";
  }

  private String uploadUrl() {
    return baseUrl() + relativeUploadPath();
  }

  private String targetUploadUrl() {
    return "http://127.0.0.1:"
        + targetServer.getAddress().getPort()
        + "/upload/storage/v1/b/example-bucket/o?upload_id=example-session";
  }

  private static void sendObjectJson(HttpExchange exchange, long size) throws IOException {
    byte[] json =
        ("{\"bucket\":\"example-bucket\",\"name\":\"example-object\",\"size\":\"" + size + "\"}")
            .getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.sendResponseHeaders(200, json.length);
    try (OutputStream out = exchange.getResponseBody()) {
      out.write(json);
    }
    exchange.close();
  }

  private static JsonResumableWrite newWrite(String uploadId) {
    return JsonResumableWrite.of(
        new StorageObject().setBucket("example-bucket").setName("example-object"),
        ImmutableMap.of(),
        uploadId,
        0,
        Hasher.noop(),
        Hasher.noop().initialValue());
  }

  private static HttpStorageOptions newOptions(String baseUrl) {
    return StorageOptions.http()
        .setHost(baseUrl)
        .setProjectId("example-project")
        .setCredentials(NoCredentials.getInstance())
        .build();
  }

  private void assertNonRetryable308(StorageException e) {
    assertThat(e.getCode()).isEqualTo(308);
    assertThat(e.getReason()).isEqualTo("invalid");
    assertThat(e.isRetryable()).isFalse();
    assertThat(String.valueOf(e.getMessage())).doesNotContain(targetUploadUrl());
    assertThat(targetHits.get()).isEqualTo(0);
  }

  @Test(timeout = 5000)
  public void multiChunkUploadCompletesWithSameOriginLocationOn308() throws Exception {
    String sessionUrl = uploadUrl();
    AtomicInteger putCount = new AtomicInteger();
    handlerRef.set(
        exchange -> {
          if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Location", sessionUrl);
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
          }
          putCount.incrementAndGet();
          String contentRange = exchange.getRequestHeaders().getFirst("Content-Range");
          if (contentRange.endsWith("/*")) {
            String end =
                contentRange.substring(contentRange.indexOf('-') + 1, contentRange.indexOf('/'));
            exchange
                .getResponseHeaders()
                .set("Location", putCount.get() == 1 ? sessionUrl : relativeUploadPath());
            exchange.getResponseHeaders().set("Range", "bytes=0-" + end);
            exchange.sendResponseHeaders(308, -1);
            exchange.close();
          } else {
            sendObjectJson(
                exchange, Long.parseLong(contentRange.substring(contentRange.indexOf('/') + 1)));
          }
        });

    try (Storage storage = newOptions(baseUrl()).getService()) {
      BlobInfo blobInfo = BlobInfo.newBuilder("example-bucket", "example-object").build();
      try (WriteChannel writer = storage.writer(blobInfo)) {
        writer.setChunkSize(CHUNK_SIZE);
        writer.write(ByteBuffer.allocate(CHUNK_SIZE * 2 + 1));
      }
      assertThat(putCount.get()).isEqualTo(3);
      assertThat(targetHits.get()).isEqualTo(0);
    }
  }

  @Test
  public void chunkPutRejectsMismatchedLocation308() {
    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Location", targetUploadUrl());
          exchange.getResponseHeaders().set("Range", "bytes=0-262143");
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });

    JsonResumableSessionPutTask task =
        new JsonResumableSessionPutTask(
            clientContext,
            newWrite(uploadUrl()),
            RewindableContent.of(ByteBuffer.allocate(CHUNK_SIZE)),
            HttpContentRange.of(ByteRangeSpec.explicit(0L, (long) CHUNK_SIZE)));
    StorageException ex = assertThrows(StorageException.class, task::call);
    assertNonRetryable308(ex);
  }

  @Test(timeout = 5000)
  public void chunkPutFailsFastOnZeroProgress308() throws Exception {
    String sessionUrl = uploadUrl();
    AtomicInteger putCount = new AtomicInteger();
    handlerRef.set(
        exchange -> {
          if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Location", sessionUrl);
            exchange.sendResponseHeaders(200, -1);
          } else {
            putCount.incrementAndGet();
            exchange.getResponseHeaders().set("Range", "bytes=0-262143");
            exchange.sendResponseHeaders(308, -1);
          }
          exchange.close();
        });

    try (Storage storage = newOptions(baseUrl()).getService()) {
      BlobInfo blobInfo = BlobInfo.newBuilder("example-bucket", "example-object").build();
      WriteChannel writer = storage.writer(blobInfo);
      writer.setChunkSize(CHUNK_SIZE);
      IOException ioEx =
          assertThrows(IOException.class, () -> writer.write(ByteBuffer.allocate(CHUNK_SIZE * 2)));
      assertThat(ioEx.getCause()).isInstanceOf(StorageException.class);
      assertNonRetryable308((StorageException) ioEx.getCause());
      assertThat(putCount.get()).isEqualTo(2);
    }
  }

  @Test
  public void chunkPutFailsFastOnMissingRange308() {
    handlerRef.set(
        exchange -> {
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });

    JsonResumableSessionPutTask chunkTask =
        new JsonResumableSessionPutTask(
            clientContext,
            newWrite(uploadUrl()),
            RewindableContent.of(ByteBuffer.allocate(CHUNK_SIZE)),
            HttpContentRange.of(ByteRangeSpec.explicit(0L, (long) CHUNK_SIZE)));
    assertNonRetryable308(assertThrows(StorageException.class, chunkTask::call));

    JsonResumableSessionPutTask finalizeTask =
        new JsonResumableSessionPutTask(
            clientContext,
            newWrite(uploadUrl()),
            RewindableContent.empty(),
            HttpContentRange.of(CHUNK_SIZE));
    assertNonRetryable308(assertThrows(StorageException.class, finalizeTask::call));
  }

  @Test
  public void statusQueryRejectsMismatchedLocation308() {
    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Location", targetUploadUrl());
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });

    JsonResumableSessionQueryTask queryTask =
        new JsonResumableSessionQueryTask(clientContext, newWrite(uploadUrl()));
    assertNonRetryable308(assertThrows(StorageException.class, queryTask::call));

    assertNonRetryable308(
        assertThrows(StorageException.class, () -> rpc.getCurrentUploadOffset(uploadUrl())));
  }

  @Test
  public void writeWithResponseRejectsInvalid308() {
    byte[] payload = new byte[CHUNK_SIZE];
    long destOffset = CHUNK_SIZE;

    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Location", targetUploadUrl());
          exchange.getResponseHeaders().set("Range", "bytes=0-524287");
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });
    assertNonRetryable308(
        assertThrows(
            StorageException.class,
            () -> rpc.writeWithResponse(uploadUrl(), payload, 0, destOffset, CHUNK_SIZE, false)));

    handlerRef.set(
        exchange -> {
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });
    assertNonRetryable308(
        assertThrows(
            StorageException.class,
            () -> rpc.writeWithResponse(uploadUrl(), payload, 0, destOffset, CHUNK_SIZE, false)));

    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Range", "bytes=0-262143");
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });
    assertNonRetryable308(
        assertThrows(
            StorageException.class,
            () -> rpc.writeWithResponse(uploadUrl(), payload, 0, destOffset, CHUNK_SIZE, false)));

    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Range", "bytes=0-786431");
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });
    assertNonRetryable308(
        assertThrows(
            StorageException.class,
            () -> rpc.writeWithResponse(uploadUrl(), payload, 0, destOffset, CHUNK_SIZE, false)));
  }

  @Test
  public void statusQueryRejectsMalformedRange308() {
    handlerRef.set(
        exchange -> {
          exchange.getResponseHeaders().set("Range", "bytes=example");
          exchange.sendResponseHeaders(308, -1);
          exchange.close();
        });

    JsonResumableSessionQueryTask queryTask =
        new JsonResumableSessionQueryTask(clientContext, newWrite(uploadUrl()));
    assertNonRetryable308(assertThrows(StorageException.class, queryTask::call));

    assertNonRetryable308(
        assertThrows(StorageException.class, () -> rpc.getCurrentUploadOffset(uploadUrl())));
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

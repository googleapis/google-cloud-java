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

package com.google.cloud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class MetadataConfigTest {
  private static final int[] REDIRECT_STATUS_CODES = {301, 302, 303, 307, 308};

  private HttpServer originServer;
  private HttpServer targetServer;

  @BeforeEach
  void setUp() throws IOException {
    originServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    targetServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    originServer.start();
    targetServer.start();
  }

  @AfterEach
  void tearDown() {
    if (originServer != null) {
      originServer.stop(0);
    }
    if (targetServer != null) {
      targetServer.stop(0);
    }
  }

  @TestFactory
  Stream<DynamicTest> getAttribute_doesNotFollowRedirects() {
    String originBaseUrl = "http://127.0.0.1:" + originServer.getAddress().getPort() + "/";
    String targetBaseUrl = "http://127.0.0.1:" + targetServer.getAddress().getPort() + "/";
    return IntStream.of(REDIRECT_STATUS_CODES)
        .mapToObj(
            statusCode ->
                DynamicTest.dynamicTest(
                    "status " + statusCode,
                    () -> {
                      String attribute = "project/project-id-" + statusCode;
                      String targetPath = "/redirected-" + statusCode;
                      AtomicInteger originHits = new AtomicInteger();
                      AtomicInteger targetHits = new AtomicInteger();

                      originServer.createContext(
                          "/" + attribute,
                          exchange -> {
                            originHits.incrementAndGet();
                            exchange
                                .getResponseHeaders()
                                .set("Location", targetBaseUrl + targetPath.substring(1));
                            exchange.sendResponseHeaders(statusCode, -1);
                            exchange.close();
                          });
                      targetServer.createContext(
                          targetPath,
                          exchange -> {
                            targetHits.incrementAndGet();
                            byte[] body = "redirected-project".getBytes(StandardCharsets.UTF_8);
                            exchange.sendResponseHeaders(200, body.length);
                            try (OutputStream out = exchange.getResponseBody()) {
                              out.write(body);
                            }
                          });

                      assertNull(MetadataConfig.getAttribute(originBaseUrl, attribute));
                      assertEquals(1, originHits.get());
                      assertEquals(0, targetHits.get());
                    }));
  }

  @Test
  void getAttribute_returnsValueOnOk() {
    originServer.createContext(
        "/project/project-id",
        exchange -> {
          byte[] body = "my-project".getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(200, body.length);
          try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
          }
        });
    String baseUrl = "http://127.0.0.1:" + originServer.getAddress().getPort() + "/";
    assertEquals("my-project", MetadataConfig.getAttribute(baseUrl, "project/project-id"));
  }
}

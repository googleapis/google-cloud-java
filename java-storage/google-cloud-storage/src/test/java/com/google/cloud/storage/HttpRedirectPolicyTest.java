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
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertThrows;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.multipartupload.model.CreateMultipartUploadRequest;
import com.google.cloud.storage.spi.v1.HttpStorageRpc;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.collect.ImmutableMap;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Enclosed.class)
public final class HttpRedirectPolicyTest {

  private static final class RedirectServerFixture implements AutoCloseable {
    final HttpServer primaryServer;
    final HttpServer secondaryServer;
    final AtomicInteger primaryHits = new AtomicInteger();
    final AtomicInteger secondaryHits = new AtomicInteger();
    final AtomicReference<HttpHandler> primaryHandler = new AtomicReference<>();

    RedirectServerFixture() throws IOException {
      primaryServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      primaryServer.createContext(
          "/",
          exchange -> {
            primaryHits.incrementAndGet();
            drainRequestBody(exchange);
            HttpHandler delegate = primaryHandler.get();
            if (delegate != null) {
              delegate.handle(exchange);
            } else {
              exchange.sendResponseHeaders(500, -1);
              exchange.close();
            }
          });
      primaryServer.start();

      secondaryServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      secondaryServer.createContext(
          "/",
          exchange -> {
            secondaryHits.incrementAndGet();
            drainRequestBody(exchange);
            byte[] json =
                "{\"bucket\":\"example-bucket\",\"name\":\"example-object\"}".getBytes(UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.length);
            try (OutputStream out = exchange.getResponseBody()) {
              out.write(json);
            }
            exchange.close();
          });
      secondaryServer.start();
    }

    String primaryBaseUrl() {
      return "http://127.0.0.1:" + primaryServer.getAddress().getPort();
    }

    String secondaryUrl() {
      return "http://127.0.0.1:" + secondaryServer.getAddress().getPort() + "/redirected";
    }

    void respondWithRedirect(int statusCode) {
      String location = secondaryUrl();
      primaryHandler.set(
          exchange -> {
            exchange.getResponseHeaders().set("Location", location);
            exchange.sendResponseHeaders(statusCode, -1);
            exchange.close();
          });
    }

    @Override
    public void close() {
      primaryServer.stop(0);
      secondaryServer.stop(0);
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

  private static HttpStorageOptions newOptions(String baseUrl) {
    return StorageOptions.http()
        .setHost(baseUrl)
        .setProjectId("example-project")
        .setCredentials(NoCredentials.getInstance())
        .build();
  }

  private static void assertRedirectNotFollowed(
      RedirectServerFixture fixture, Exception ex, int expectedCode) {
    if (ex instanceof StorageException) {
      assertThat(((StorageException) ex).getCode()).isEqualTo(expectedCode);
    } else {
      assertThat(((HttpResponseException) ex).getStatusCode()).isEqualTo(expectedCode);
    }
    assertThat(String.valueOf(ex.getMessage())).doesNotContain(fixture.secondaryUrl());
    assertThat(fixture.primaryHits.get()).isEqualTo(1);
    assertThat(fixture.secondaryHits.get()).isEqualTo(0);
  }

  private static HttpRequestFactory redirectFollowingRequestFactory(
      AtomicReference<Boolean> followRedirectsAtExecute) {
    return new NetHttpTransport()
        .createRequestFactory(
            request -> {
              request.setFollowRedirects(true);
              request.setInterceptor(
                  executing -> followRedirectsAtExecute.set(executing.getFollowRedirects()));
            });
  }

  private static JsonResumableWrite resumableWrite(RedirectServerFixture fixture) {
    return JsonResumableWrite.of(
        new StorageObject(),
        ImmutableMap.of(),
        fixture.primaryBaseUrl() + "/upload/example-upload-id",
        0);
  }

  @RunWith(Parameterized.class)
  public static final class RedirectStatusTests {
    private final int statusCode;
    private RedirectServerFixture fixture;
    private Storage storage;

    public RedirectStatusTests(int statusCode) {
      this.statusCode = statusCode;
    }

    @Parameters(name = "status={0}")
    public static Collection<Object[]> data() {
      return Arrays.asList(new Object[][] {{301}, {302}, {303}, {307}, {308}});
    }

    @Before
    public void setUp() throws Exception {
      fixture = new RedirectServerFixture();
      fixture.respondWithRedirect(statusCode);
      storage = newOptions(fixture.primaryBaseUrl()).getService();
    }

    @After
    public void tearDown() throws Exception {
      if (storage != null) {
        storage.close();
      }
      if (fixture != null) {
        fixture.close();
      }
    }

    @Test
    public void readAllBytesDoesNotFollowRedirects() {
      StorageException ex =
          assertThrows(
              StorageException.class,
              () -> storage.readAllBytes("example-bucket", "example-object"));
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void signedUrlResumableStartDoesNotFollowRedirects() throws Exception {
      URL signedUrl =
          new URL(
              fixture.primaryBaseUrl()
                  + "/example-bucket/example-object"
                  + "?GoogleAccessId=example@example.com&Expires=123456&Signature=example");
      StorageException ex = assertThrows(StorageException.class, () -> storage.writer(signedUrl));
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void batchDoesNotFollowRedirects() {
      StorageBatch batch = storage.batch();
      batch.get("example-bucket", "example-object");
      StorageException ex = assertThrows(StorageException.class, batch::submit);
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void createDoesNotFollowRedirects() {
      BlobInfo info = BlobInfo.newBuilder("example-bucket", "example-object").build();
      StorageException ex =
          assertThrows(
              StorageException.class, () -> storage.create(info, "example".getBytes(UTF_8)));
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void writerStartDoesNotFollowRedirects() {
      BlobInfo info = BlobInfo.newBuilder("example-bucket", "example-object").build();
      StorageException ex =
          assertThrows(
              StorageException.class,
              () -> {
                try (WriteChannel writer = storage.writer(info)) {
                  writer.write(ByteBuffer.wrap("example".getBytes(UTF_8)));
                }
              });
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void copyDoesNotFollowRedirects() {
      Storage.CopyRequest request =
          Storage.CopyRequest.newBuilder()
              .setSource(BlobId.of("example-bucket", "example-source"))
              .setTarget(BlobId.of("example-bucket", "example-object"))
              .build();
      StorageException ex =
          assertThrows(StorageException.class, () -> storage.copy(request).getResult());
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }

    @Test
    public void multipartUploadDoesNotFollowRedirects() {
      MultipartUploadClient client =
          MultipartUploadClient.create(
              MultipartUploadSettings.of(newOptions(fixture.primaryBaseUrl())));
      CreateMultipartUploadRequest request =
          CreateMultipartUploadRequest.builder()
              .bucket("example-bucket")
              .key("example-object")
              .build();
      StorageException ex =
          assertThrows(StorageException.class, () -> client.createMultipartUpload(request));
      assertRedirectNotFollowed(fixture, ex, statusCode);
    }
  }

  public static final class PolicyBehaviorTests {
    private RedirectServerFixture fixture;

    @Before
    public void setUp() throws Exception {
      fixture = new RedirectServerFixture();
    }

    @After
    public void tearDown() {
      if (fixture != null) {
        fixture.close();
      }
    }

    @Test
    public void readPreservesNotModifiedStatus() throws Exception {
      fixture.respondWithRedirect(304);
      try (Storage storage = newOptions(fixture.primaryBaseUrl()).getService()) {
        StorageException ex =
            assertThrows(
                StorageException.class,
                () -> storage.readAllBytes("example-bucket", "example-object"));
        assertRedirectNotFollowed(fixture, ex, 304);
      }
    }

    @Test
    public void overflowBatchDoesNotFollowRedirects() throws Exception {
      String location = fixture.secondaryUrl();
      AtomicInteger batchCall = new AtomicInteger();
      fixture.primaryHandler.set(
          exchange -> {
            int call = batchCall.incrementAndGet();
            if (call == 1) {
              byte[] body = buildBatchSuccessBody(100);
              exchange
                  .getResponseHeaders()
                  .set("Content-Type", "multipart/mixed; boundary=batch_b");
              exchange.sendResponseHeaders(200, body.length);
              try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
              }
            } else {
              exchange.getResponseHeaders().set("Location", location);
              exchange.sendResponseHeaders(302, -1);
            }
            exchange.close();
          });

      try (Storage storage = newOptions(fixture.primaryBaseUrl()).getService()) {
        StorageBatch batch = storage.batch();
        for (int i = 0; i < 101; i++) {
          batch.get("example-bucket", "example-object-" + i);
        }
        StorageException ex = assertThrows(StorageException.class, batch::submit);
        assertThat(ex.getCode()).isEqualTo(302);
        assertThat(fixture.primaryHits.get()).isEqualTo(2);
        assertThat(fixture.secondaryHits.get()).isEqualTo(0);
      }
    }

    @Test
    public void appliesRedirectPolicyAfterCustomTransportInitializer() throws Exception {
      fixture.respondWithRedirect(302);
      HttpTransportOptions customTransport =
          HttpTransportOptions.newBuilder().setHttpTransportFactory(NetHttpTransport::new).build();
      HttpTransportOptions redirectEnablingTransport =
          new HttpTransportOptions(customTransport.toBuilder()) {
            @Override
            public HttpRequestInitializer getHttpRequestInitializer(ServiceOptions<?, ?> options) {
              HttpRequestInitializer delegate = super.getHttpRequestInitializer(options);
              return request -> {
                delegate.initialize(request);
                request.setFollowRedirects(true);
              };
            }
          };

      try (Storage storage =
          StorageOptions.http()
              .setHost(fixture.primaryBaseUrl())
              .setProjectId("example-project")
              .setCredentials(NoCredentials.getInstance())
              .setTransportOptions(redirectEnablingTransport)
              .build()
              .getService()) {
        StorageException ex =
            assertThrows(
                StorageException.class,
                () -> storage.readAllBytes("example-bucket", "example-object"));
        assertRedirectNotFollowed(fixture, ex, 302);
      }
    }

    @Test
    public void signedUrlFallbackContextDoesNotFollowRedirects() throws Exception {
      fixture.respondWithRedirect(302);
      HttpStorageRpc realRpc =
          (HttpStorageRpc) newOptions(fixture.primaryBaseUrl()).getStorageRpcV1();
      StorageRpc proxyRpc =
          (StorageRpc)
              Proxy.newProxyInstance(
                  StorageRpc.class.getClassLoader(),
                  new Class<?>[] {StorageRpc.class},
                  (proxy, method, args) -> method.invoke(realRpc, args));

      HttpClientContext context = HttpClientContext.forSignedUrl(proxyRpc);
      HttpRequest request =
          context
              .getRequestFactory()
              .buildGetRequest(new GenericUrl(fixture.primaryBaseUrl() + "/signed"));
      HttpResponseException ex = assertThrows(HttpResponseException.class, request::execute);
      assertRedirectNotFollowed(fixture, ex, 302);
    }

    @Test
    public void resumablePutTaskWithCustomRequestFactoryDoesNotFollowRedirects() {
      fixture.respondWithRedirect(302);
      AtomicReference<Boolean> followRedirectsAtExecute = new AtomicReference<>();
      HttpClientContext context =
          HttpClientContext.of(
              redirectFollowingRequestFactory(followRedirectsAtExecute),
              new JsonObjectParser(GsonFactory.getDefaultInstance()));
      JsonResumableSessionPutTask task =
          new JsonResumableSessionPutTask(
              context,
              resumableWrite(fixture),
              RewindableContent.empty(),
              HttpContentRange.of(ByteRangeSpec.explicitClosed(0L, 0L), 0));
      StorageException ex = assertThrows(StorageException.class, task::call);
      assertThat(followRedirectsAtExecute.get()).isFalse();
      assertRedirectNotFollowed(fixture, ex, 302);
    }

    @Test
    public void resumableQueryTaskWithCustomRequestFactoryDoesNotFollowRedirects() {
      fixture.respondWithRedirect(302);
      AtomicReference<Boolean> followRedirectsAtExecute = new AtomicReference<>();
      HttpClientContext context =
          HttpClientContext.of(
              redirectFollowingRequestFactory(followRedirectsAtExecute),
              new JsonObjectParser(GsonFactory.getDefaultInstance()));
      JsonResumableSessionQueryTask task =
          new JsonResumableSessionQueryTask(context, resumableWrite(fixture));
      StorageException ex = assertThrows(StorageException.class, task::call);
      assertThat(followRedirectsAtExecute.get()).isFalse();
      assertRedirectNotFollowed(fixture, ex, 302);
    }

    @Test
    public void multipartRequestManagerWithCustomRequestFactoryDoesNotFollowRedirects() {
      fixture.respondWithRedirect(302);
      AtomicReference<Boolean> followRedirectsAtExecute = new AtomicReference<>();
      MultipartUploadHttpRequestManager manager =
          new MultipartUploadHttpRequestManager(
              redirectFollowingRequestFactory(followRedirectsAtExecute),
              new XmlObjectParser(new XmlMapper()),
              FixedHeaderProvider.create(ImmutableMap.of()),
              URI.create(fixture.primaryBaseUrl() + "/"));
      CreateMultipartUploadRequest request =
          CreateMultipartUploadRequest.builder()
              .bucket("example-bucket")
              .key("example-object")
              .build();
      HttpResponseException ex =
          assertThrows(
              HttpResponseException.class, () -> manager.sendCreateMultipartUploadRequest(request));
      assertThat(followRedirectsAtExecute.get()).isFalse();
      assertRedirectNotFollowed(fixture, ex, 302);
    }

    private static byte[] buildBatchSuccessBody(int parts) {
      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < parts; i++) {
        sb.append("--batch_b\r\n");
        sb.append("Content-Type: application/http\r\n\r\n");
        sb.append("HTTP/1.1 200 OK\r\n");
        sb.append("Content-Type: application/json\r\n\r\n");
        sb.append("{\"bucket\":\"example-bucket\",\"name\":\"example-object-")
            .append(i)
            .append("\"}\r\n");
      }
      sb.append("--batch_b--\r\n");
      return sb.toString().getBytes(UTF_8);
    }
  }
}

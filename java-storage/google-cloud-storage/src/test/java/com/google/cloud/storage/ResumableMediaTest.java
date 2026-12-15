/*
 * Copyright 2021 Google LLC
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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assume.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.services.storage.model.StorageObject;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.RestorableState;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.Retrying.RetrierWithAlg;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.collect.ImmutableMap;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Assert;
import org.junit.Test;

public final class ResumableMediaTest {
  private static final String SIGNED_URL_INVALID =
      "http://localhost/test-bucket/test1.txt?GoogAccessId=testClient-test@test.com&Expires=1553839761&Signature=MJUBXAZ7";
  private static final String SIGNED_URL_VALID =
      "http://localhost/test-bucket/test1.txt?GoogleAccessId=testClient-test@test.com&Expires=1553839761&Signature=MJUBXAZ7";
  private static final String SIGNED_URL_V4_VALID =
      "http://localhost/test-bucket/test1.txt?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Credential=c&X-Goog-Date=20260101T000000Z&X-Goog-Expires=60&X-Goog-SignedHeaders=host&X-Goog-Signature=MJUBXAZ7";

  @Test
  public void startUploadForSignedUrl_expectStorageException_whenUrlInvalid() throws Exception {
    try {
      ResumableMedia.startUploadForSignedUrl(
              HttpStorageOptions.newBuilder().build(),
              new URL(SIGNED_URL_INVALID),
              RetrierWithAlg.attemptOnce())
          .get();
      Assert.fail();
    } catch (StorageException ex) {
      assertNotNull(ex.getMessage());
    }
  }

  @Test
  public void startUploadForSignedUrl_whenUrlValid() throws Exception {
    StorageRpc rpc = mock(StorageRpc.class);
    HttpStorageOptions options =
        HttpStorageOptions.newBuilder().setServiceRpcFactory(opts -> rpc).build();

    URL url = new URL(SIGNED_URL_VALID);
    when(rpc.open(url.toString())).thenReturn("upload-id");

    Supplier<String> uploadIdSupplier =
        ResumableMedia.startUploadForSignedUrl(options, url, RetrierWithAlg.attemptOnce());
    assertThat(uploadIdSupplier.get()).isEqualTo("upload-id");
  }

  @Test
  public void jsonResumableWriteToStringFormatsOptions() {
    StorageObject object =
        new StorageObject().setBucket("example-bucket").setName("example-object");
    Map<StorageRpc.Option, Object> options =
        ImmutableMap.of(
            StorageRpc.Option.CUSTOMER_SUPPLIED_KEY, "example-option-value",
            StorageRpc.Option.USER_PROJECT, "example-project");
    JsonResumableWrite write = JsonResumableWrite.of(object, options, "upload-id", 0);

    String formatted = write.toString();

    assertThat(formatted).doesNotContain("example-option-value");
    assertThat(formatted)
        .contains("options={CUSTOMER_SUPPLIED_KEY=<omitted>, USER_PROJECT=example-project}");
  }

  @Test
  public void jsonResumableWriteToStringHandlesNullOptions() {
    JsonResumableWrite write = JsonResumableWrite.of("https://example.com/upload", "upload-id", 0);

    assertThat(write.toString()).contains("options=null");
  }

  @Test
  public void writerUrl_requestsDoNotIncludeCredentials() throws Exception {
    RecordingTransport transport = new RecordingTransport();
    try (WriteChannel writer = newStorage(transport).writer(new URL(SIGNED_URL_VALID))) {
      writer.write(ByteBuffer.wrap(new byte[10]));
    }

    assertThat(transport.methods).containsExactly("POST", "PUT").inOrder();
    assertSignedUrlHeaders(transport);
  }

  @Test
  public void writerUrl_v4_requestsDoNotIncludeCredentials() throws Exception {
    RecordingTransport transport = new RecordingTransport();
    try (WriteChannel writer = newStorage(transport).writer(new URL(SIGNED_URL_V4_VALID))) {
      writer.write(ByteBuffer.wrap(new byte[10]));
    }

    assertThat(transport.methods).containsExactly("POST", "PUT").inOrder();
    assertSignedUrlHeaders(transport);
  }

  @Test
  public void writerUrl_restoredWriterRequestsDoNotIncludeCredentials() throws Exception {
    RecordingTransport transport = new RecordingTransport();
    RestorableState<WriteChannel> state =
        newStorage(transport).writer(new URL(SIGNED_URL_VALID)).capture();
    try (WriteChannel writer = state.restore()) {
      writer.write(ByteBuffer.wrap(new byte[10]));
    }

    assertThat(transport.methods).containsExactly("POST", "PUT").inOrder();
    assertSignedUrlHeaders(transport);
  }

  @Test
  public void writerUrl_stripsHeaderProviderQuotaProject() throws Exception {
    // A quota project read from the ADC file would collide with the X-Goog-User-Project header
    // configured below and fail client construction.
    assumeTrue(System.getenv("GOOGLE_APPLICATION_CREDENTIALS") == null);
    RecordingTransport transport = new RecordingTransport();
    Storage storage =
        HttpStorageOptions.newBuilder()
            .setProjectId("p")
            .setHost("http://localhost")
            .setHeaderProvider(
                FixedHeaderProvider.create(
                    "x-custom", "v", "Authorization", "Bearer user", "X-Goog-User-Project", "up"))
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .build()
            .getService();
    try (WriteChannel writer = storage.writer(new URL(SIGNED_URL_VALID))) {
      writer.write(ByteBuffer.wrap(new byte[10]));
    }
    assertSignedUrlHeaders(transport);
  }

  @Test
  public void writerBlobInfo_requestsIncludeClientHeaders() throws Exception {
    RecordingTransport transport = new RecordingTransport();
    try (WriteChannel writer =
        newStorage(transport).writer(BlobInfo.newBuilder("b", "o").build())) {
      writer.write(ByteBuffer.wrap(new byte[10]));
    }

    assertThat(transport.methods).containsExactly("POST", "PUT").inOrder();
    for (Map<String, List<String>> headers : transport.headers) {
      assertThat(headers).containsKey("authorization");
      assertThat(headers).containsKey("x-goog-user-project");
      assertThat(headers).containsKey("x-custom");
    }
  }

  private static Storage newStorage(RecordingTransport transport) {
    return HttpStorageOptions.newBuilder()
        .setProjectId("p")
        .setHost("http://localhost")
        .setQuotaProjectId("q")
        .setHeaderProvider(
            FixedHeaderProvider.create("x-custom", "v", "Authorization", "Bearer user"))
        .setCredentials(
            GoogleCredentials.create(
                new AccessToken("t", new Date(System.currentTimeMillis() + 3_600_000))))
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
        .build()
        .getService();
  }

  private static void assertSignedUrlHeaders(RecordingTransport transport) {
    for (Map<String, List<String>> headers : transport.headers) {
      assertThat(headers).doesNotContainKey("authorization");
      assertThat(headers).doesNotContainKey("x-goog-user-project");
      assertThat(headers).containsKey("x-custom");
    }
  }

  private static final class RecordingTransport extends HttpTransport {
    private final List<String> methods = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, List<String>>> headers =
        Collections.synchronizedList(new ArrayList<>());

    @Override
    protected LowLevelHttpRequest buildRequest(String method, String url) {
      return new MockLowLevelHttpRequest(url) {
        @Override
        public MockLowLevelHttpResponse execute() {
          methods.add(method);
          headers.add(getHeaders());
          if (method.equals("POST")) {
            return new MockLowLevelHttpResponse()
                .setStatusCode(url.contains("Signature=") ? 201 : 200)
                .addHeader("Location", "http://localhost/upload?upload_id=u");
          }
          return new MockLowLevelHttpResponse()
              .addHeader("Content-Type", "application/json; charset=UTF-8")
              .setContent("{\"bucket\":\"b\",\"name\":\"o\",\"size\":\"10\"}");
        }
      };
    }
  }
}

/*
 * Copyright 2018 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.google.api.gax.httpjson;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.EmptyContent;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.gax.tracing.ApiTracer;
import com.google.api.pathtemplate.PathTemplate;
import com.google.common.truth.Truth;
import com.google.longrunning.ListOperationsRequest;
import com.google.protobuf.Empty;
import com.google.protobuf.Field;
import com.google.protobuf.util.JsonFormat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.mockito.Mockito;

class HttpRequestRunnableTest {
  private static Field requestMessage;
  private static final String ENDPOINT = "https://www.googleapis.com/animals/v1/projects";
  private static HttpRequestFormatter<Field> requestFormatter;
  private static HttpResponseParser<Empty> responseParser;

  @SuppressWarnings("unchecked")
  @BeforeAll
  public static void setUp() {
    requestMessage =
        Field.newBuilder()
            .setName("feline")
            .setNumber(2)
            .setDefaultValue("bird")
            .setJsonName("mouse")
            .setTypeUrl("small")
            .build();

    requestFormatter =
        ProtoMessageRequestFormatter.<Field>newBuilder()
            .setPath(
                "/name/{name=*}",
                request -> {
                  Map<String, String> fields = new HashMap<>();
                  ProtoRestSerializer<ListOperationsRequest> serializer =
                      ProtoRestSerializer.create();
                  serializer.putPathParam(fields, "name", request.getName());
                  return fields;
                })
            .setQueryParamsExtractor(
                request -> {
                  Map<String, List<String>> fields = new LinkedHashMap<>();
                  ProtoRestSerializer<ListOperationsRequest> serializer =
                      ProtoRestSerializer.create();

                  serializer.putQueryParam(
                      fields,
                      "food",
                      Arrays.asList(request.getDefaultValue(), request.getJsonName()));
                  serializer.putQueryParam(fields, "size", request.getTypeUrl());
                  return fields;
                })
            .setRequestBodyExtractor(request -> null)
            .build();

    responseParser = mock(HttpResponseParser.class, Mockito.withSettings().withoutAnnotations());
  }

  @Test
  void testRequestUrl() throws IOException {
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod(null)
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            ENDPOINT,
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent()).isInstanceOf(EmptyContent.class);
    String expectedUrl = ENDPOINT + "/name/feline" + "?food=bird&food=mouse&size=small";
    Truth.assertThat(httpRequest.getUrl().toString()).isEqualTo(expectedUrl);
  }

  @Test
  void testApiTracerRequestUrlResolved() throws IOException {
    ApiTracer tracer = Mockito.mock(ApiTracer.class, Mockito.withSettings().withoutAnnotations());
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod(null)
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            ENDPOINT,
            HttpJsonCallOptions.newBuilder().setTracer(tracer).build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    httpRequestRunnable.createHttpRequest();
    String expectedUrl = ENDPOINT + "/name/feline" + "?food=bird&food=mouse&size=small";
    Mockito.verify(tracer).requestUrlResolved(expectedUrl);
  }

  @Test
  void testRequestUrlUnnormalized() throws IOException {
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod("PUT")
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            "www.googleapis.com/animals/v1/projects",
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent()).isInstanceOf(EmptyContent.class);
    String expectedUrl =
        "https://www.googleapis.com/animals/v1/projects/name/feline?food=bird&food=mouse&size=small";
    Truth.assertThat(httpRequest.getUrl().toString()).isEqualTo(expectedUrl);
    Truth.assertThat(httpRequest.getRequestMethod()).isEqualTo("PUT");
    Truth.assertThat(httpRequest.getHeaders().get("X-HTTP-Method-Override")).isNull();
  }

  @Test
  void testRequestUrlUnnormalizedPatch() throws IOException {
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod("PATCH")
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            "www.googleapis.com/animals/v1/projects",
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent()).isInstanceOf(EmptyContent.class);
    String expectedUrl =
        "https://www.googleapis.com/animals/v1/projects/name/feline?food=bird&food=mouse&size=small";
    Truth.assertThat(httpRequest.getUrl().toString()).isEqualTo(expectedUrl);
    Truth.assertThat(httpRequest.getRequestMethod()).isEqualTo("POST");
    Truth.assertThat(httpRequest.getHeaders().get("X-HTTP-Method-Override")).isEqualTo("PATCH");
  }

  /*
  We use a separate RequestFormatter because formatting the body requests is what sets the charset to be UTF-8.
  The other tests above do not have a set a body request and instead send an EmptyContent (null Type/ CharSet)
  */
  @Test
  void testUnicodeValuesInBody() throws IOException {
    HttpRequestFormatter<Field> bodyRequestFormatter =
        ProtoMessageRequestFormatter.<Field>newBuilder()
            .setPath(
                "/name/{name=*}",
                request -> {
                  Map<String, String> fields = new HashMap<>();
                  ProtoRestSerializer<Field> serializer = ProtoRestSerializer.create();
                  serializer.putPathParam(fields, "name", request.getName());
                  return fields;
                })
            .setQueryParamsExtractor(request -> new HashMap<>())
            .setRequestBodyExtractor(
                request ->
                    ProtoRestSerializer.create().toBody("*", request.toBuilder().build(), true))
            .build();

    Field bodyRequestMessage =
        Field.newBuilder()
            .setName("feline ☺ → ←")
            .setNumber(2)
            .setDefaultValue("bird ☺ → ←")
            .setJsonName("mouse ☺ → ←")
            .setTypeUrl("small ☺ → ←")
            .build();

    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod("PUT")
            .setRequestFormatter(bodyRequestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            bodyRequestMessage,
            methodDescriptor,
            "www.googleapis.com/animals/v1/projects",
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent().getType())
        .isEqualTo("application/json; charset=utf-8");
    try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
      // writeTo() uses the Charset when writing to the stream
      httpRequest.getContent().writeTo(byteArrayOutputStream);
      String output = byteArrayOutputStream.toString(StandardCharsets.UTF_8.name());
      Field.Builder expectedBuilder = Field.newBuilder();
      JsonFormat.parser().merge(output, expectedBuilder);
      Field result = expectedBuilder.build();
      Truth.assertThat(result).isEqualTo(bodyRequestMessage);
    }
  }

  @Test
  void testUpdateRunnableTimeout_shouldNotUpdate() throws IOException {
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod("POST")
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            "www.googleapis.com/animals/v1/projects",
            HttpJsonCallOptions.newBuilder()
                .setTimeoutDuration(java.time.Duration.ofMillis(5000L))
                .build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getReadTimeout()).isEqualTo(20000L);
    Truth.assertThat(httpRequest.getConnectTimeout()).isEqualTo(20000L);
  }

  @Test
  void testUpdateRunnableTimeout_shouldUpdate() throws IOException {
    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("house.cat.get")
            .setHttpMethod("POST")
            .setRequestFormatter(requestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            "www.googleapis.com/animals/v1/projects",
            HttpJsonCallOptions.newBuilder()
                .setTimeoutDuration(java.time.Duration.ofMillis(30000L))
                .build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            (result) -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getReadTimeout()).isEqualTo(30000L);
    Truth.assertThat(httpRequest.getConnectTimeout()).isEqualTo(30000L);
  }

  @Test
  void testResumableUploadChunkRequestFormatter() throws IOException {
    byte[] rawPayload = "binary \0 raw \1 payload".getBytes(StandardCharsets.UTF_8);
    ResumableUploadChunkRequestFormatter<Field> binaryRequestFormatter =
        new ResumableUploadChunkRequestFormatter<Field>() {
          @Override
          public Map<String, List<String>> getQueryParamNames(Field apiMessage) {
            return Collections.emptyMap();
          }

          @Override
          public byte[] getBinaryRequestBody(Field apiMessage) {
            return rawPayload;
          }

          @Override
          public String getPath(Field apiMessage) {
            return "/upload";
          }

          @Override
          public PathTemplate getPathTemplate() {
            return PathTemplate.create("{+path}");
          }
        };

    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("upload.binary")
            .setHttpMethod("POST")
            .setRequestFormatter(binaryRequestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            ENDPOINT,
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            result -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent()).isInstanceOf(ByteArrayContent.class);
    Truth.assertThat(httpRequest.getContent().getType()).isEqualTo("application/octet-stream");
    Truth.assertThat(httpRequest.getContent().getLength()).isEqualTo(rawPayload.length);
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      httpRequest.getContent().writeTo(out);
      Truth.assertThat(out.toByteArray()).isEqualTo(rawPayload);
    }
    assertThrows(
        UnsupportedOperationException.class,
        () -> binaryRequestFormatter.getRequestBody(requestMessage));
  }

  @Test
  void testResumableUploadChunkRequestFormatter_emptyPayload() throws IOException {
    ResumableUploadChunkRequestFormatter<Field> emptyRequestFormatter =
        new ResumableUploadChunkRequestFormatter<Field>() {
          @Override
          public Map<String, List<String>> getQueryParamNames(Field apiMessage) {
            return Collections.emptyMap();
          }

          @Override
          public byte[] getBinaryRequestBody(Field apiMessage) {
            return new byte[0];
          }

          @Override
          public String getPath(Field apiMessage) {
            return "/upload";
          }

          @Override
          public PathTemplate getPathTemplate() {
            return PathTemplate.create("{+path}");
          }
        };

    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("upload.empty")
            .setHttpMethod("POST")
            .setRequestFormatter(emptyRequestFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            ENDPOINT,
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            result -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getContent()).isInstanceOf(EmptyContent.class);
  }

  @Test
  void testAbsoluteUrlSupport() throws IOException {
    String absoluteUrl = "https://custom-upload-host.googleapis.com/upload/session/123?sid=abc";
    HttpRequestFormatter<Field> absoluteUrlFormatter =
        new HttpRequestFormatter<Field>() {
          @Override
          public Map<String, List<String>> getQueryParamNames(Field apiMessage) {
            return Collections.emptyMap();
          }

          @Override
          public String getRequestBody(Field apiMessage) {
            return "";
          }

          @Override
          public String getPath(Field apiMessage) {
            return absoluteUrl;
          }

          @Override
          public PathTemplate getPathTemplate() {
            return PathTemplate.create("{+path}");
          }
        };

    ApiMethodDescriptor<Field, Empty> methodDescriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("upload.absolute")
            .setHttpMethod("POST")
            .setRequestFormatter(absoluteUrlFormatter)
            .setResponseParser(responseParser)
            .build();

    HttpRequestRunnable<Field, Empty> httpRequestRunnable =
        new HttpRequestRunnable<>(
            requestMessage,
            methodDescriptor,
            ENDPOINT,
            HttpJsonCallOptions.newBuilder().build(),
            new MockHttpTransport(),
            HttpJsonMetadata.newBuilder().build(),
            result -> {});

    HttpRequest httpRequest = httpRequestRunnable.createHttpRequest();
    Truth.assertThat(httpRequest.getUrl().build()).isEqualTo(absoluteUrl);
  }

  private static final int[] REDIRECT_STATUS_CODES = {301, 302, 303, 307, 308};
  private static final String REDIRECT_ORIGIN = "https://origin.example";
  private static final String REDIRECT_TARGET = "https://target.example/redirected?secret=token";

  private static final class RedirectingTransport extends MockHttpTransport {
    final List<String> requestedUrls = new ArrayList<>();
    private final int statusCode;

    RedirectingTransport(int statusCode) {
      this.statusCode = statusCode;
    }

    @Override
    public LowLevelHttpRequest buildRequest(String method, String url) {
      requestedUrls.add(url);
      return new MockLowLevelHttpRequest(url) {
        @Override
        public LowLevelHttpResponse execute() {
          MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
          response.setStatusCode(statusCode);
          response.setContentType("application/json");
          response.setContent("{}");
          response.addHeader("Location", REDIRECT_TARGET);
          return response;
        }
      };
    }
  }

  private static HttpRequestRunnable.RunnableResult executeRedirectRequest(
      String method, String body, RedirectingTransport transport) {
    HttpRequestFormatter<Field> formatter =
        ProtoMessageRequestFormatter.<Field>newBuilder()
            .setPath("/v1/item", request -> Collections.emptyMap())
            .setQueryParamsExtractor(request -> Collections.emptyMap())
            .setRequestBodyExtractor(request -> body)
            .build();
    HttpResponseParser<Empty> parser =
        ProtoMessageResponseParser.<Empty>newBuilder()
            .setDefaultInstance(Empty.getDefaultInstance())
            .build();
    ApiMethodDescriptor<Field, Empty> descriptor =
        ApiMethodDescriptor.<Field, Empty>newBuilder()
            .setFullMethodName("test.Service.Call")
            .setHttpMethod(method)
            .setRequestFormatter(formatter)
            .setResponseParser(parser)
            .build();
    AtomicReference<HttpRequestRunnable.RunnableResult> resultRef = new AtomicReference<>();
    new HttpRequestRunnable<>(
            Field.newBuilder().setName("a").build(),
            descriptor,
            REDIRECT_ORIGIN,
            HttpJsonCallOptions.newBuilder().build(),
            transport,
            HttpJsonMetadata.newBuilder().build(),
            resultRef::set)
        .run();
    return resultRef.get();
  }

  @TestFactory
  Stream<DynamicTest> run_getDoesNotFollowRedirects() {
    return IntStream.of(REDIRECT_STATUS_CODES)
        .mapToObj(
            statusCode ->
                DynamicTest.dynamicTest(
                    "status " + statusCode,
                    () -> {
                      RedirectingTransport transport = new RedirectingTransport(statusCode);
                      HttpRequestRunnable.RunnableResult result =
                          executeRedirectRequest("GET", "", transport);

                      Truth.assertThat(result.getStatusCode()).isEqualTo(statusCode);
                      Truth.assertThat(transport.requestedUrls)
                          .containsExactly(REDIRECT_ORIGIN + "/v1/item");
                      Truth.assertThat(result.getTrailers().getException().getMessage())
                          .doesNotContain(REDIRECT_TARGET);
                    }));
  }

  @TestFactory
  Stream<DynamicTest> run_postDoesNotFollowRedirects() {
    return IntStream.of(REDIRECT_STATUS_CODES)
        .mapToObj(
            statusCode ->
                DynamicTest.dynamicTest(
                    "status " + statusCode,
                    () -> {
                      RedirectingTransport transport = new RedirectingTransport(statusCode);
                      HttpRequestRunnable.RunnableResult result =
                          executeRedirectRequest("POST", "{\"name\":\"a\"}", transport);

                      Truth.assertThat(result.getStatusCode()).isEqualTo(statusCode);
                      Truth.assertThat(transport.requestedUrls)
                          .containsExactly(REDIRECT_ORIGIN + "/v1/item");
                    }));
  }
}

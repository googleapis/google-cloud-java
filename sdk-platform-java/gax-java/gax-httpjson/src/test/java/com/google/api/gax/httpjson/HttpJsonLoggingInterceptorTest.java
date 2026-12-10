/*
 * Copyright 2025 Google LLC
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.google.api.gax.httpjson.ApiMethodDescriptor.MethodType;
import com.google.api.gax.logging.LoggingUtils;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class HttpJsonLoggingInterceptorTest {

  private ManagedHttpJsonChannel channel;
  private HttpJsonClientCall<String, Integer> call;

  @SuppressWarnings("unchecked")
  private static final ApiMethodDescriptor<String, Integer> method =
      ApiMethodDescriptor.newBuilder()
          .setType(MethodType.UNARY)
          .setRequestFormatter(
              mock(HttpRequestFormatter.class, Mockito.withSettings().withoutAnnotations()))
          .setRequestFormatter(
              mock(HttpRequestFormatter.class, Mockito.withSettings().withoutAnnotations()))
          .setFullMethodName("FakeClient/fake-method")
          .setResponseParser(
              mock(HttpResponseParser.class, Mockito.withSettings().withoutAnnotations()))
          .build();

  // Uses withoutAnnotations() because JSpecify @NullMarked fails under Mockito on Java 8.
  @SuppressWarnings("unchecked")
  @BeforeEach
  void setUp() {
    channel = mock(ManagedHttpJsonChannel.class, Mockito.withSettings().withoutAnnotations());
    call = mock(HttpJsonClientCall.class, Mockito.withSettings().withoutAnnotations());
  }

  // Uses EnabledIf instead of JUnit Assumptions to avoid org.opentest4j on Bazel classpath.
  static boolean isLoggingDisabled() {
    return !LoggingUtils.isLoggingEnabled();
  }

  @Test
  @EnabledIf(value = "isLoggingDisabled", disabledReason = "GOOGLE_SDK_JAVA_LOGGING is set")
  void testInterceptor_loggingDisabled_doesNotCopyRequestHeaders() {
    @SuppressWarnings("unchecked")
    Map<String, Object> requestHeadersMap = mock(Map.class);
    HttpJsonMetadata requestHeaders =
        HttpJsonMetadata.newBuilder().setHeaders(requestHeadersMap).build();

    newInterceptedCall().start(new HttpJsonClientCall.Listener<Integer>() {}, requestHeaders);

    verifyNoInteractions(requestHeadersMap);
  }

  @Test
  @EnabledIf(value = "isLoggingDisabled", disabledReason = "GOOGLE_SDK_JAVA_LOGGING is set")
  void testInterceptor_loggingDisabled_doesNotCopyResponseHeaders() {
    @SuppressWarnings("unchecked")
    Map<String, Object> responseHeadersMap = mock(Map.class);
    HttpJsonMetadata responseHeaders =
        HttpJsonMetadata.newBuilder().setHeaders(responseHeadersMap).build();

    HttpJsonClientCall.Listener<Integer> listener =
        startInterceptedCall(new HttpJsonClientCall.Listener<Integer>() {});
    listener.onHeaders(responseHeaders);

    verifyNoInteractions(responseHeadersMap);
  }

  @Test
  @EnabledIf(value = "isLoggingDisabled", disabledReason = "GOOGLE_SDK_JAVA_LOGGING is set")
  void testInterceptor_loggingDisabled_forwardsOnClose() {
    @SuppressWarnings("unchecked")
    HttpJsonClientCall.Listener<Integer> downstreamListener =
        mock(HttpJsonClientCall.Listener.class, Mockito.withSettings().withoutAnnotations());
    HttpJsonMetadata trailers = HttpJsonMetadata.newBuilder().build();

    HttpJsonClientCall.Listener<Integer> listener = startInterceptedCall(downstreamListener);
    listener.onClose(200, trailers);

    verify(downstreamListener).onClose(200, trailers);
  }

  private HttpJsonClientCall<String, Integer> newInterceptedCall() {
    when(channel.newCall(eq(method), any(HttpJsonCallOptions.class))).thenReturn(call);
    return new ManagedHttpJsonInterceptorChannel(channel, new HttpJsonLoggingInterceptor())
        .newCall(method, HttpJsonCallOptions.newBuilder().build());
  }

  private HttpJsonClientCall.Listener<Integer> startInterceptedCall(
      HttpJsonClientCall.Listener<Integer> downstreamListener) {
    @SuppressWarnings("unchecked")
    ArgumentCaptor<HttpJsonClientCall.Listener<Integer>> listenerCaptor =
        ArgumentCaptor.forClass(HttpJsonClientCall.Listener.class);
    newInterceptedCall().start(downstreamListener, HttpJsonMetadata.newBuilder().build());
    verify(call).start(listenerCaptor.capture(), any(HttpJsonMetadata.class));
    return listenerCaptor.getValue();
  }
}

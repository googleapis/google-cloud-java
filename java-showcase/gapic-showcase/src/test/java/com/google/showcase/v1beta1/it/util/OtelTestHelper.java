/*
 * Copyright 2026 Google LLC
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

package com.google.showcase.v1beta1.it.util;

import static com.google.common.truth.Truth.assertThat;

import com.google.api.gax.tracing.ObservabilityAttributes;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.data.SpanData;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.awaitility.Awaitility;

/**
 * Shared OpenTelemetry constants, attribute keys, and span-collection helpers for GAPIC Showcase
 * integration tests.
 */
public final class OtelTestHelper {
  public static final String SHOWCASE_SERVER_ADDRESS = "localhost";
  public static final long SHOWCASE_SERVER_PORT = 7469L;
  public static final String SHOWCASE_SERVICE_NAME = "showcase";
  public static final String SHOWCASE_URL_DOMAIN = "showcase.googleapis.com";
  public static final String SHOWCASE_REPO = "googleapis/google-cloud-java";
  public static final String SHOWCASE_INSTRUMENTATION_SCOPE = "com.google.cloud:gapic-showcase";

  public static final AttributeKey<String> RPC_SYSTEM_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.RPC_SYSTEM_NAME_ATTRIBUTE);
  public static final AttributeKey<String> RPC_METHOD_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.GRPC_RPC_METHOD_ATTRIBUTE);
  public static final AttributeKey<String> RPC_RESPONSE_STATUS_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.RPC_RESPONSE_STATUS_ATTRIBUTE);
  public static final AttributeKey<String> SERVER_ADDRESS_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.SERVER_ADDRESS_ATTRIBUTE);
  public static final AttributeKey<Long> SERVER_PORT_KEY =
      AttributeKey.longKey(ObservabilityAttributes.SERVER_PORT_ATTRIBUTE);
  public static final AttributeKey<String> URL_DOMAIN_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.URL_DOMAIN_ATTRIBUTE);
  public static final AttributeKey<String> GCP_CLIENT_SERVICE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.GCP_CLIENT_SERVICE_ATTRIBUTE);
  public static final AttributeKey<String> GCP_CLIENT_REPO_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.REPO_ATTRIBUTE);
  public static final AttributeKey<Long> HTTP_RESPONSE_STATUS_KEY =
      AttributeKey.longKey(ObservabilityAttributes.HTTP_RESPONSE_STATUS_ATTRIBUTE);
  public static final AttributeKey<String> HTTP_URL_TEMPLATE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.HTTP_URL_TEMPLATE_ATTRIBUTE);
  public static final AttributeKey<String> STATUS_MESSAGE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.STATUS_MESSAGE_ATTRIBUTE);
  public static final AttributeKey<String> ERROR_TYPE_KEY =
      AttributeKey.stringKey(ObservabilityAttributes.ERROR_TYPE_ATTRIBUTE);
  public static final AttributeKey<Long> HTTP_RESEND_COUNT_KEY =
      AttributeKey.longKey(ObservabilityAttributes.HTTP_RESEND_COUNT_ATTRIBUTE);
  public static final AttributeKey<Long> GRPC_RESEND_COUNT_KEY =
      AttributeKey.longKey(ObservabilityAttributes.GRPC_RESEND_COUNT_ATTRIBUTE);

  /**
   * Default upper-bound Awaitility timeout for waiting on asynchronous observability events (such
   * as exported spans or log entries) in Showcase integration tests.
   */
  public static final Duration DEFAULT_WAIT_TIMEOUT = Duration.ofSeconds(5);

  private OtelTestHelper() {}

  /**
   * Waits until the in-memory span exporter records at least {@code minSpans} completed spans.
   *
   * @param spanExporter the in-memory span exporter to poll
   * @param minSpans the minimum number of spans expected
   * @return the list of completed {@link SpanData} items
   */
  public static List<SpanData> waitAndCollectSpans(
      InMemorySpanExporter spanExporter, int minSpans) {
    Awaitility.await()
        .atMost(DEFAULT_WAIT_TIMEOUT)
        .until(() -> spanExporter.getFinishedSpanItems().size() >= minSpans);
    return spanExporter.getFinishedSpanItems();
  }

  /**
   * Finds and asserts that there is exactly one T3 {@link SpanKind#INTERNAL} span.
   *
   * @param spans the collected spans
   * @return the single T3 {@link SpanData}
   */
  public static SpanData findSingleT3Span(List<SpanData> spans) {
    List<SpanData> t3Spans =
        spans.stream().filter(s -> s.getKind() == SpanKind.INTERNAL).collect(Collectors.toList());
    assertThat(t3Spans).hasSize(1);
    return t3Spans.get(0);
  }

  /**
   * Finds and asserts that there is exactly one T3 {@link SpanKind#INTERNAL} span, excluding the
   * caller APP span.
   *
   * @param spans the collected spans
   * @param excludedAppSpan the enclosing caller APP span to exclude
   * @return the single T3 {@link SpanData}
   */
  public static SpanData findSingleT3Span(List<SpanData> spans, Span excludedAppSpan) {
    String excludedSpanId = excludedAppSpan.getSpanContext().getSpanId();
    List<SpanData> t3Spans =
        spans.stream()
            .filter(s -> s.getKind() == SpanKind.INTERNAL && !s.getSpanId().equals(excludedSpanId))
            .collect(Collectors.toList());
    assertThat(t3Spans).hasSize(1);
    return t3Spans.get(0);
  }

  /**
   * Finds T4 {@link SpanKind#CLIENT} spans sorted by start timestamp and asserts the expected size.
   *
   * @param spans the collected spans
   * @param expectedSize expected number of T4 spans
   * @return sorted list of T4 {@link SpanData}
   */
  public static List<SpanData> findSortedT4Spans(List<SpanData> spans, int expectedSize) {
    List<SpanData> t4Spans =
        spans.stream()
            .filter(s -> s.getKind() == SpanKind.CLIENT)
            .sorted(Comparator.comparingLong(SpanData::getStartEpochNanos))
            .collect(Collectors.toList());
    assertThat(t4Spans).hasSize(expectedSize);
    return t4Spans;
  }
}

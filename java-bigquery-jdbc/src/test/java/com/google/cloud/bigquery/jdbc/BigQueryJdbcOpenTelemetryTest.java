/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcOpenTelemetry.TelemetryTransportConfig;
import com.google.cloud.logging.Logging;
import com.google.gson.JsonObject;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class BigQueryJdbcOpenTelemetryTest {

  private static final String CUSTOM_UNIVERSE = "custom-universe.example.com";
  private static final String OTHER_UNIVERSE = "other-universe.example.com";
  private static final TelemetryTransportConfig EMPTY_TRANSPORT =
      TelemetryTransportConfig.builder().build();

  @AfterEach
  public void tearDown() {
    System.clearProperty("otel.exporter.otlp.protocol");
  }

  private static JsonObject buildServiceAccountJson(String email, String universeDomain) {
    return BigQueryJdbcBaseTest.buildServiceAccountJson(email, "test-project", universeDomain);
  }

  private static ServiceAccountCredentials buildServiceAccountCredentials(
      String email, String universeDomain) {
    return (ServiceAccountCredentials)
        BigQueryJdbcOpenTelemetry.resolveCredentialsFromString(
            buildServiceAccountJson(email, universeDomain).toString(), null, null);
  }

  private static void exportSingleSpanAndFlush(OpenTelemetry otel, String spanName) {
    Tracer tracer = BigQueryJdbcOpenTelemetry.getTracer(otel);
    Span span = tracer.spanBuilder(spanName).startSpan();
    span.end();
    ((OpenTelemetrySdk) otel).getSdkTracerProvider().forceFlush().join(10, TimeUnit.SECONDS);
  }

  private static Map<String, String> proxyProperties(int port) {
    Map<String, String> props = new HashMap<>();
    props.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    props.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, String.valueOf(port));
    return props;
  }

  private static final class CapturingConnectProxy implements AutoCloseable {
    private final ServerSocket serverSocket;
    private final AtomicReference<String> capturedTarget = new AtomicReference<>();
    private final CountDownLatch connectLatch = new CountDownLatch(1);

    CapturingConnectProxy() throws IOException {
      this.serverSocket = new ServerSocket(0, 4, InetAddress.getLoopbackAddress());
      Thread acceptThread =
          new Thread(
              () -> {
                while (!serverSocket.isClosed()) {
                  try (Socket client = serverSocket.accept()) {
                    BufferedReader reader =
                        new BufferedReader(
                            new InputStreamReader(
                                client.getInputStream(), StandardCharsets.US_ASCII));
                    String requestLine = reader.readLine();
                    if (requestLine != null && requestLine.startsWith("CONNECT ")) {
                      capturedTarget.set(requestLine.split(" ")[1]);
                      connectLatch.countDown();
                    }
                    OutputStream out = client.getOutputStream();
                    out.write(
                        "HTTP/1.1 502 Bad Gateway\r\nContent-Length: 0\r\n\r\n"
                            .getBytes(StandardCharsets.US_ASCII));
                    out.flush();
                  } catch (IOException ignored) {
                    break;
                  }
                }
              },
              "test-capturing-proxy");
      acceptThread.setDaemon(true);
      acceptThread.start();
    }

    int getPort() {
      return serverSocket.getLocalPort();
    }

    String awaitTarget() throws InterruptedException {
      assertTrue(connectLatch.await(5, TimeUnit.SECONDS), "Expected CONNECT request via proxy");
      return capturedTarget.get();
    }

    @Override
    public void close() throws IOException {
      serverSocket.close();
    }
  }

  @Test
  public void testGetOpenTelemetry_withCustomSdk_returnsCustom() {
    OpenTelemetry mockCustomOtel = mock(OpenTelemetry.class);

    OpenTelemetry result =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, false, mockCustomOtel, null, null, null, EMPTY_TRANSPORT);

    assertThat(result).isSameInstanceAs(mockCustomOtel);
  }

  @Test
  public void testGetOpenTelemetry_withCustomSdkAndFlags_returnsCustom() {
    OpenTelemetry mockCustomOtel = mock(OpenTelemetry.class);

    OpenTelemetry result =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, true, mockCustomOtel, null, null, null, EMPTY_TRANSPORT);

    assertThat(result).isSameInstanceAs(mockCustomOtel);
  }

  @Test
  public void testGetOpenTelemetry_noFlags_returnsNoop() {
    OpenTelemetry result =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, false, null, null, null, null, EMPTY_TRANSPORT);

    assertThat(result).isSameInstanceAs(OpenTelemetry.noop());
  }

  @Test
  public void testGetTracer_respectsScopeName() {
    Tracer result = BigQueryJdbcOpenTelemetry.getTracer(OpenTelemetry.noop());

    assertThat(result).isNotNull();
  }

  @Test
  public void testGetOpenTelemetry_cachesSdkInstances() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);
    try {
      assertThat(result1).isSameInstanceAs(result2);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(result1);
      BigQueryJdbcOpenTelemetry.releaseSdk(result2);
    }
  }

  @Test
  public void testGetOpenTelemetry_createsNewInstanceForDifferentKey() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project2", null, EMPTY_TRANSPORT);
    try {
      assertThat(result1).isNotSameInstanceAs(result2);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(result1);
      BigQueryJdbcOpenTelemetry.releaseSdk(result2);
    }
  }

  @Test
  public void testGetOpenTelemetry_createsNewInstanceForDifferentTraceFlag() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, true, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "project1", null, EMPTY_TRANSPORT);
    try {
      assertThat(result1).isNotSameInstanceAs(result2);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(result1);
      BigQueryJdbcOpenTelemetry.releaseSdk(result2);
    }
  }

  @Test
  public void testGetOpenTelemetry_ignoresEnableLogFlagInCacheKey() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, true, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);
    try {
      assertThat(result1).isSameInstanceAs(result2);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(result1);
      BigQueryJdbcOpenTelemetry.releaseSdk(result2);
    }
  }

  @Test
  public void testGetOpenTelemetry_withUseGlobalOTel_returnsGlobal() {
    OpenTelemetry result =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            true, false, false, null, null, null, null, EMPTY_TRANSPORT);

    assertThat(result).isSameInstanceAs(GlobalOpenTelemetry.get());
  }

  @Test
  public void testCreateLoggingClient_propagatesUniverseDomain() throws Exception {
    GoogleCredentials customCreds =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("test-token", null))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();
    try (Logging logging =
        BigQueryJdbcOpenTelemetry.createLoggingClient(
            true, null, null, "test-project", customCreds, null, CUSTOM_UNIVERSE)) {
      assertThat(logging).isNotNull();
      assertThat(logging.getOptions().getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE);
    }

    GoogleCredentials defaultCreds =
        GoogleCredentials.newBuilder().setAccessToken(new AccessToken("test-token", null)).build();
    try (Logging defaultLogging =
        BigQueryJdbcOpenTelemetry.createLoggingClient(
            true, null, null, "test-project", defaultCreds, null, null)) {
      assertThat(defaultLogging).isNotNull();
      assertThat(defaultLogging.getOptions().getUniverseDomain()).isNull();
    }
  }

  @Test
  public void testGetOpenTelemetry_rejectsInvalidUniverseDomainHost() {
    StringBuilder overLengthDomain = new StringBuilder("a");
    for (int i = 0; i < 61; i++) {
      overLengthDomain.append(".abcd");
    }
    for (String invalid :
        new String[] {
          "evil.com/path",
          "user@evil.com",
          "host:8080",
          "bad host.com",
          "singlelabel",
          "-bad.example.com",
          "bad..example.com",
          overLengthDomain.toString()
        }) {
      TelemetryTransportConfig invalidConfig =
          TelemetryTransportConfig.builder().setUniverseDomain(invalid).build();
      assertThrows(
          BigQueryJdbcRuntimeException.class,
          () ->
              BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                  false, true, false, null, null, "invalid-universe-proj", null, invalidConfig),
          "Expected invalid universeDomain to be rejected: " + invalid);
    }
  }

  @Test
  public void testGetOpenTelemetry_dialsUniverseDomainOtlpHostThroughProxy() throws Exception {
    System.setProperty("otel.exporter.otlp.protocol", "http/protobuf");
    try (CapturingConnectProxy proxy = new CapturingConnectProxy()) {
      GoogleCredentials customCreds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("custom-token", null))
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .setProxyProperties(proxyProperties(proxy.getPort()))
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "universe-proj", customCreds, config);
      try {
        exportSingleSpanAndFlush(otel, "universe-span");
        assertEquals("telemetry." + CUSTOM_UNIVERSE + ":443", proxy.awaitTarget());
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(otel);
      }
    }
  }

  @Test
  public void testGetOpenTelemetry_rejectsMismatchedCredentialsWithoutRequestMetadata()
      throws Exception {
    // Case 1: Omitted universeDomain defaults to googleapis.com, rejecting custom-universe creds.
    GoogleCredentials customUniverseCreds =
        spy(
            GoogleCredentials.newBuilder()
                .setAccessToken(new AccessToken("custom-token", null))
                .setUniverseDomain(CUSTOM_UNIVERSE)
                .build());
    BigQueryJdbcRuntimeException ex1 =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false,
                    true,
                    false,
                    null,
                    null,
                    "mismatch-proj-1",
                    customUniverseCreds,
                    EMPTY_TRANSPORT));
    assertThat(ex1.getMessage()).contains("googleapis.com");
    assertThat(ex1.getMessage()).contains(CUSTOM_UNIVERSE);
    verify(customUniverseCreds, never()).getRequestMetadata();

    // Case 2: Explicit universeDomain rejects credentials from another universe.
    GoogleCredentials defaultCreds =
        spy(
            GoogleCredentials.newBuilder()
                .setAccessToken(new AccessToken("default-token", null))
                .build());
    TelemetryTransportConfig customConfig =
        TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build();
    BigQueryJdbcRuntimeException ex2 =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false, true, false, null, null, "mismatch-proj-2", defaultCreds, customConfig));
    assertThat(ex2.getMessage()).contains(CUSTOM_UNIVERSE);
    assertThat(ex2.getMessage()).contains("googleapis.com");
    verify(defaultCreds, never()).getRequestMetadata();

    // Case 3: ImpersonatedCredentials wrapping a non-GCE credential with mismatched universe fails.
    ServiceAccountCredentials saOther =
        buildServiceAccountCredentials("sa@other.iam.gserviceaccount.com", OTHER_UNIVERSE);
    ImpersonatedCredentials impersonatedNonGce =
        ImpersonatedCredentials.create(
            saOther,
            "target@other.iam.gserviceaccount.com",
            null,
            Collections.singletonList("https://www.googleapis.com/auth/cloud-platform"),
            3600);
    BigQueryJdbcRuntimeException ex3 =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false,
                    true,
                    false,
                    null,
                    null,
                    "mismatch-proj-3",
                    impersonatedNonGce,
                    customConfig));
    assertThat(ex3.getMessage()).contains(CUSTOM_UNIVERSE);
    assertThat(ex3.getMessage()).contains(OTHER_UNIVERSE);

    // Case 4: IOException from credentials.getUniverseDomain() is wrapped clearly.
    Credentials ioFailingCreds = mock(Credentials.class);
    when(ioFailingCreds.getUniverseDomain()).thenThrow(new IOException("metadata io failure"));
    BigQueryJdbcRuntimeException ex4 =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false,
                    true,
                    false,
                    null,
                    null,
                    "mismatch-proj-4",
                    ioFailingCreds,
                    EMPTY_TRANSPORT));
    assertThat(ex4.getMessage()).contains("Failed to retrieve universe domain");
  }

  @Test
  public void testGetOpenTelemetry_skipsMetadataServerCallForComputeEngineCredentials()
      throws Exception {
    ComputeEngineCredentials gceCreds = spy(ComputeEngineCredentials.create());
    TelemetryTransportConfig customUniverseConfig =
        TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build();

    OpenTelemetry otel1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "gce-proj", gceCreds, customUniverseConfig);
    OpenTelemetry otel2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "gce-proj", gceCreds, customUniverseConfig);
    try {
      assertThat(otel1).isSameInstanceAs(otel2);
      verify(gceCreds, never()).getUniverseDomain();
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(otel1);
      BigQueryJdbcOpenTelemetry.releaseSdk(otel2);
    }
  }

  @Test
  public void testGetOpenTelemetry_skipsMetadataServerCallForImpersonatedComputeEngineCredentials()
      throws Exception {
    ComputeEngineCredentials sourceGce = spy(ComputeEngineCredentials.create());
    ImpersonatedCredentials impersonatedGce =
        ImpersonatedCredentials.create(
            sourceGce,
            "target@test.iam.gserviceaccount.com",
            null,
            Collections.singletonList("https://www.googleapis.com/auth/cloud-platform"),
            3600);
    TelemetryTransportConfig customUniverseConfig =
        TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build();

    OpenTelemetry otel =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "impersonated-gce-proj",
            impersonatedGce,
            customUniverseConfig);
    try {
      assertThat(otel).isInstanceOf(OpenTelemetrySdk.class);
      verify(sourceGce, never()).getUniverseDomain();
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(otel);
    }
  }

  @Test
  public void testResolveTelemetryCredentials_preservesPreScopedServiceAccountScopes() {
    ServiceAccountCredentials preScoped =
        (ServiceAccountCredentials)
            buildServiceAccountCredentials("pre@test.iam.gserviceaccount.com", null)
                .createScoped(
                    Collections.singletonList("https://www.googleapis.com/auth/bigquery"));

    Credentials resolved =
        BigQueryJdbcOpenTelemetry.resolveTelemetryCredentials(
            null,
            preScoped,
            EMPTY_TRANSPORT,
            "googleapis.com",
            "https://www.googleapis.com/auth/cloud-platform");
    assertThat(resolved).isSameInstanceAs(preScoped);
    assertThat(((ServiceAccountCredentials) resolved).getScopes())
        .containsExactly("https://www.googleapis.com/auth/bigquery");
  }

  @Test
  public void testResolveCredentialsFromString_propagatesOverridesAndTransportFactory()
      throws Exception {
    String customTokenUri = "https://oauth2.custom.internal/token";
    Map<String, String> overrides = new HashMap<>();
    overrides.put(BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME, customTokenUri);
    overrides.put(BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME, CUSTOM_UNIVERSE);

    HttpTransportFactory factory =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
                Collections.emptyMap(), null, null, null, null, null, null, "Test")
            .getHttpTransportFactory();

    // JSON with explicit universe_domain preserves its own universe_domain (#15211)
    String customUniverseJson =
        buildServiceAccountJson("sa@test.iam.gserviceaccount.com", OTHER_UNIVERSE).toString();
    Credentials resolved =
        BigQueryJdbcOpenTelemetry.resolveCredentialsFromString(
            customUniverseJson, overrides, factory);
    assertThat(resolved).isInstanceOf(ServiceAccountCredentials.class);
    ServiceAccountCredentials sa = (ServiceAccountCredentials) resolved;
    assertEquals(URI.create(customTokenUri), sa.getTokenServerUri());
    assertEquals(OTHER_UNIVERSE, sa.getUniverseDomain());
    assertThat(sa.toBuilder().getHttpTransportFactory()).isSameInstanceAs(factory);

    // JSON without universe_domain defaults to googleapis.com (not overwritten by override)
    String gduJson = buildServiceAccountJson("sa@test.iam.gserviceaccount.com", null).toString();
    Credentials resolvedDefault =
        BigQueryJdbcOpenTelemetry.resolveCredentialsFromString(gduJson, overrides, factory);
    assertThat(resolvedDefault).isInstanceOf(ServiceAccountCredentials.class);
    ServiceAccountCredentials saDefault = (ServiceAccountCredentials) resolvedDefault;
    assertEquals(URI.create(customTokenUri), saDefault.getTokenServerUri());
    assertEquals("googleapis.com", saDefault.getUniverseDomain());
    assertThat(saDefault.toBuilder().getHttpTransportFactory()).isSameInstanceAs(factory);
  }

  @Test
  public void testCustomizeSpanExporter_returnsNonOtlpExporterUnchanged() {
    SpanExporter nonOtlpExporter = mock(SpanExporter.class);
    SpanExporter result =
        BigQueryJdbcOpenTelemetry.customizeSpanExporter(nonOtlpExporter, "test-proj", null, null);
    assertThat(result).isSameInstanceAs(nonOtlpExporter);
    verify(nonOtlpExporter, never()).shutdown();
  }
}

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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.MonitoredResource;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.ExternalAccountCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.IdentityPoolCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerInterceptors;
import io.grpc.ServerServiceDefinition;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.ServerCalls;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.security.KeyStore;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class BigQueryJdbcOpenTelemetryTest {

  private static final String TPC_UNIVERSE = "apis-tpczero.goog";
  private static final String TRUSTSTORE_PASSWORD = "changeit";
  private static final String GCE_PROJECT = "tpc-gce-proj";
  private static final String PROTOCOL_SYSPROP = "otel.exporter.otlp.protocol";
  private static final Map<String, String> DEFAULT_AUTH_PROPS =
      Collections.singletonMap(
          BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME,
          BigQueryJdbcOAuthUtility.AuthType.APPLICATION_DEFAULT_CREDENTIALS.name());

  @TempDir Path tempDir;

  @BeforeEach
  public void setUp() {
    GlobalOpenTelemetry.resetForTest();
    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
  }

  @AfterEach
  public void tearDown() {
    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
    GlobalOpenTelemetry.resetForTest();
  }

  private static TelemetryTransportConfig.Builder traceConfigBuilder(
      String projectId, Credentials fallbackCredentials) {
    return TelemetryTransportConfig.builder()
        .setProjectId(projectId)
        .setAuthProperties(DEFAULT_AUTH_PROPS)
        .setFallbackCredentials(fallbackCredentials);
  }

  @Test
  public void testGetOpenTelemetry_precedenceAndNoop() throws Exception {
    TelemetryTransportConfig emptyConfig =
        TelemetryTransportConfig.builder().setProjectId("proj-1").build();
    OpenTelemetry customOtel = mock(OpenTelemetry.class);
    assertSame(
        customOtel,
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(true, true, true, customOtel, emptyConfig));
    assertSame(
        GlobalOpenTelemetry.get(),
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(true, true, true, null, emptyConfig));
    assertSame(
        OpenTelemetry.noop(),
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, false, null, emptyConfig));
  }

  @Test
  public void testGetTracer() {
    OpenTelemetry mockOtel = mock(OpenTelemetry.class);
    Tracer mockTracer = mock(Tracer.class);
    when(mockOtel.getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME))
        .thenReturn(mockTracer);
    assertSame(mockTracer, BigQueryJdbcOpenTelemetry.getTracer(mockOtel));
  }

  @Test
  public void testValidateNormalizedUniverseDomain_acceptsValidAndRejectsInvalid()
      throws Exception {
    assertEquals(
        TPC_UNIVERSE,
        TelemetryTransportConfig.validateNormalizedUniverseDomain("  " + TPC_UNIVERSE + "  "));
    assertEquals(
        TPC_UNIVERSE,
        TelemetryTransportConfig.validateNormalizedUniverseDomain("APIS-TPCZERO.GOOG"));
    assertEquals(
        "googleapis.com",
        TelemetryTransportConfig.validateNormalizedUniverseDomain("GoogleAPIs.com"));
    assertEquals(
        "googleapis.com", TelemetryTransportConfig.builder().build().targetUniverseDomain());

    // Mixed-case credential universe domain matches lowercased target universe domain.
    Credentials mixedCaseCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(mixedCaseCreds.getUniverseDomain()).thenReturn("  APIS-TPCZERO.GOOG ");
    assertEquals(
        TPC_UNIVERSE, TelemetryTransportConfig.resolveCredentialUniverseDomain(mixedCaseCreds));
    TelemetryTransportConfig.validateCredentialsUniverseDomain(mixedCaseCreds, TPC_UNIVERSE);

    String[] invalidDomains = {
      "localhost",
      "bad:443",
      "evil.com/path",
      "evil.com?x=1",
      "evil.com#frag",
      "user@evil.com",
      "-leading.com",
      "trailing-.com",
      "a..b.com",
      repeatLabel('a', 60)
          + "."
          + repeatLabel('b', 60)
          + "."
          + repeatLabel('c', 60)
          + "."
          + repeatLabel('d', 65)
    };
    for (String bad : invalidDomains) {
      assertThrows(
          BigQueryJdbcException.class,
          () -> TelemetryTransportConfig.validateNormalizedUniverseDomain(bad),
          "Expected rejection for universeDomain: " + bad);
    }
  }

  private static String repeatLabel(char c, int count) {
    StringBuilder sb = new StringBuilder(count);
    for (int i = 0; i < count; i++) {
      sb.append(c);
    }
    return sb.toString();
  }

  @Test
  public void testResolveOtlpProtocol_precedenceAcrossProxySysPropAndEnv() {
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(true, () -> "grpc", () -> "grpc"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "http/protobuf", () -> "grpc"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "grpc", () -> "http/protobuf"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> null, () -> " http/protobuf "));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "  ", () -> "http/protobuf"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> null, () -> null));

    Logger rootLogger = BigQueryJdbcRootLogger.getRootLogger();
    Level originalLevel = rootLogger.getLevel();
    List<LogRecord> capturedWarnings = Collections.synchronizedList(new ArrayList<>());
    Handler captureHandler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getLevel().intValue() >= Level.WARNING.intValue()
                && record.getMessage() != null
                && record.getMessage().contains("Unsupported OTLP protocol")) {
              capturedWarnings.add(record);
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    rootLogger.setLevel(Level.WARNING);
    rootLogger.addHandler(captureHandler);
    try {
      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> null, () -> null));
      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "grpc", () -> null));
      assertThat(capturedWarnings).isEmpty();

      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "http/json", () -> null));
      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(false, () -> "http/json", () -> null));
      assertThat(capturedWarnings).hasSize(1);
      assertThat(capturedWarnings.get(0).getMessage()).contains("http/json");
    } finally {
      rootLogger.removeHandler(captureHandler);
      rootLogger.setLevel(originalLevel);
    }
  }

  @Test
  public void testBuildSpanExporter_targetsValidatedUniverseDomain() {
    SpanExporter grpcExporter =
        BigQueryJdbcOpenTelemetry.buildSpanExporter(
            BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
            "apis-tpczero.goog",
            null,
            "tpc-proj",
            null,
            null,
            null);
    try {
      assertThat(grpcExporter).isInstanceOf(OtlpGrpcSpanExporter.class);
      assertThat(grpcExporter.toString()).contains("https://telemetry.apis-tpczero.goog:443");
    } finally {
      grpcExporter.shutdown().join(5, TimeUnit.SECONDS);
    }

    SpanExporter httpExporter =
        BigQueryJdbcOpenTelemetry.buildSpanExporter(
            BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
            "apis-tpczero.goog",
            null,
            "tpc-proj",
            null,
            null,
            null);
    try {
      assertThat(httpExporter).isInstanceOf(OtlpHttpSpanExporter.class);
      assertThat(httpExporter.toString())
          .contains("https://telemetry.apis-tpczero.goog:443/v1/traces");
    } finally {
      httpExporter.shutdown().join(5, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testGetOpenTelemetry_rejectsMismatchedOrUnreadableCredentialsUniverseDomain()
      throws Exception {
    Credentials mockedCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(mockedCreds.getUniverseDomain()).thenReturn("apis-tpczero.goog");

    BigQueryJdbcException defaultUniverseEx =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false, true, false, null, traceConfigBuilder("proj-1", mockedCreds).build()));
    assertThat(defaultUniverseEx.getMessage()).contains("googleapis.com");
    assertThat(defaultUniverseEx.getMessage()).contains("apis-tpczero.goog");
    verify(mockedCreds, never()).getRequestMetadata();

    BigQueryJdbcException customUniverseEx =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false,
                    true,
                    false,
                    null,
                    traceConfigBuilder("proj-1", mockedCreds)
                        .setUniverseDomain("other-universe.goog")
                        .build()));
    assertThat(customUniverseEx.getMessage()).contains("other-universe.goog");
    assertThat(customUniverseEx.getMessage()).contains("apis-tpczero.goog");
    verify(mockedCreds, never()).getRequestMetadata();

    Credentials ioFailureCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(ioFailureCreds.getUniverseDomain()).thenThrow(new IOException("metadata unreachable"));
    BigQueryJdbcException ioEx =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false,
                    true,
                    false,
                    null,
                    traceConfigBuilder("proj-1", ioFailureCreds).build()));
    assertThat(ioEx.getMessage()).contains("Failed to retrieve universe domain");
    assertThat(ioEx.getCause()).isInstanceOf(IOException.class);
  }

  @Test
  public void testGetOpenTelemetry_invalidTraceTrustStoreThrowsCheckedSqlException() {
    TelemetryTransportConfig badTrustStore =
        traceConfigBuilder("proj-bad-ts", TestUtilities.createTokenCredentials("tok"))
            .setSslTrustStore("/nonexistent/truststore.jks", "pwd", "JKS", null)
            .build();
    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false, true, false, null, badTrustStore));
    assertThat(ex.getMessage()).contains("Failed to configure SSL TrustStore");
  }

  private static final class CapturedTraceHeaders {
    final String authorization;
    final String userProject;
    final String extraHeader;

    CapturedTraceHeaders(String authorization, String userProject, String extraHeader) {
      this.authorization = authorization;
      this.userProject = userProject;
      this.extraHeader = extraHeader;
    }
  }

  private static final class CapturingTraceServer implements AutoCloseable {
    private final HttpsServer server;
    private final BlockingQueue<CapturedTraceHeaders> received = new LinkedBlockingQueue<>();
    private final AtomicInteger hitCount = new AtomicInteger(0);

    CapturingTraceServer() throws Exception {
      this(null);
    }

    CapturingTraceServer(String extraHeaderName) throws Exception {
      this.server = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
      this.server.setHttpsConfigurator(
          new HttpsConfigurator(TestUtilities.createLocalhostServerSslContext()));
      this.server.createContext(
          "/v1/traces",
          exchange -> {
            hitCount.incrementAndGet();
            String extraValue =
                extraHeaderName != null
                    ? exchange.getRequestHeaders().getFirst(extraHeaderName)
                    : null;
            received.add(
                new CapturedTraceHeaders(
                    exchange.getRequestHeaders().getFirst("Authorization"),
                    exchange.getRequestHeaders().getFirst("x-goog-user-project"),
                    extraValue));
            exchange.sendResponseHeaders(200, 0);
            try (OutputStream out = exchange.getResponseBody()) {
              out.write(new byte[0]);
            }
          });
      this.server.start();
    }

    String endpointUrl() {
      return "https://localhost:" + server.getAddress().getPort() + "/v1/traces";
    }

    int getHitCount() {
      return hitCount.get();
    }

    CapturedTraceHeaders takeRequest() throws InterruptedException {
      CapturedTraceHeaders headers = received.poll(10, TimeUnit.SECONDS);
      assertNotNull(headers, "Expected OTLP trace export request to reach test server");
      return headers;
    }

    @Override
    public void close() {
      server.stop(0);
    }
  }

  private static void exportOneSpan(OpenTelemetry sdk, String spanName) {
    BigQueryJdbcOpenTelemetry.getTracer(sdk).spanBuilder(spanName).startSpan().end();
    ((OpenTelemetrySdk) sdk).getSdkTracerProvider().forceFlush().join(10, TimeUnit.SECONDS);
  }

  private static TelemetryTransportConfig gceTraceConfig(
      Credentials credentials, CapturingTraceServer traceServer) throws Exception {
    return gceTraceConfig(credentials, DEFAULT_AUTH_PROPS, traceServer);
  }

  private static TelemetryTransportConfig gceTraceConfig(
      Credentials credentials, Map<String, String> authProperties, CapturingTraceServer traceServer)
      throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    return TelemetryTransportConfig.builder()
        .setProjectId(GCE_PROJECT)
        .setFallbackCredentials(credentials)
        .setAuthProperties(authProperties)
        .setUniverseDomain(TPC_UNIVERSE)
        .setSslTrustStore(trustStorePath, TRUSTSTORE_PASSWORD, "JKS", null)
        .setOtlpEndpointOverride(traceServer.endpointUrl())
        .build();
  }

  @Test
  public void testComputeEngineCredentials_defersUniverseCheckAndLatchesMismatch()
      throws Exception {
    ComputeEngineCredentials mismatchedGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(mismatchedGce.getUniverseDomain()).thenReturn("googleapis.com");

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config = gceTraceConfig(mismatchedGce, traceServer);

      // Connect must NOT probe GCE metadata server.
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      verify(mismatchedGce, never()).getUniverseDomain();

      try {
        exportOneSpan(sdk, "gce-mismatch-1");
        exportOneSpan(sdk, "gce-mismatch-2");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }

      assertEquals(
          0,
          traceServer.getHitCount(),
          "Span payloads must not be transmitted on deferred universe mismatch");
      verify(mismatchedGce, times(1)).getUniverseDomain();
      verify(mismatchedGce, never()).getRequestMetadata();
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testComputeEngineCredentials_retriesTransientUniverseIoExceptionAndRecovers()
      throws Exception {
    ComputeEngineCredentials flakyGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(flakyGce.getUniverseDomain())
        .thenThrow(new IOException("transient metadata outage"))
        .thenReturn(TPC_UNIVERSE);
    when(flakyGce.getRequestMetadata())
        .thenReturn(
            Collections.singletonMap(
                "Authorization", Collections.singletonList("Bearer gce-recovered-token")));

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config = gceTraceConfig(flakyGce, traceServer);

      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      verify(flakyGce, never()).getUniverseDomain();

      try {
        // Batch 1: transient IOException aborts export without sending spans or latching failure.
        exportOneSpan(sdk, "gce-io-fail");
        assertEquals(0, traceServer.getHitCount());
        verify(flakyGce, never()).getRequestMetadata();

        // Batch 2: metadata recovers, latches valid universe, and exports with auth headers.
        exportOneSpan(sdk, "gce-io-recover");
        CapturedTraceHeaders second = traceServer.takeRequest();
        assertEquals("Bearer gce-recovered-token", second.authorization);
        assertEquals(GCE_PROJECT, second.userProject);

        // Batch 3: reuses latched valid universe without another getUniverseDomain() call.
        exportOneSpan(sdk, "gce-io-memoized");
        CapturedTraceHeaders third = traceServer.takeRequest();
        assertEquals("Bearer gce-recovered-token", third.authorization);
        assertEquals(GCE_PROJECT, third.userProject);
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }

      assertEquals(2, traceServer.getHitCount());
      verify(flakyGce, times(2)).getUniverseDomain();
      verify(flakyGce, times(2)).getRequestMetadata();
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testComputeEngineCredentials_matchingUniverseMemoizesAndAttachesHeaders()
      throws Exception {
    ComputeEngineCredentials matchingGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    when(matchingGce.getUniverseDomain()).thenReturn(TPC_UNIVERSE);
    when(matchingGce.getRequestMetadata())
        .thenReturn(
            Collections.singletonMap(
                "Authorization", Collections.singletonList("Bearer gce-ok-token")));

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config = gceTraceConfig(matchingGce, traceServer);

      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      verify(matchingGce, never()).getUniverseDomain();

      try {
        exportOneSpan(sdk, "gce-ok-1");
        CapturedTraceHeaders first = traceServer.takeRequest();
        assertEquals("Bearer gce-ok-token", first.authorization);
        assertEquals(GCE_PROJECT, first.userProject);

        exportOneSpan(sdk, "gce-ok-2");
        CapturedTraceHeaders second = traceServer.takeRequest();
        assertEquals("Bearer gce-ok-token", second.authorization);
        assertEquals(GCE_PROJECT, second.userProject);
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }

      verify(matchingGce, times(1)).getUniverseDomain();
      verify(matchingGce, times(2)).getRequestMetadata();
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testImpersonatedComputeEngineCredentials_defersUniverseCheckToExporter()
      throws Exception {
    ImpersonatedCredentials realImpersonatedGce =
        ImpersonatedCredentials.create(
            ComputeEngineCredentials.create(),
            "target@tpc-gce.iam.gserviceaccount.com",
            null,
            Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE),
            3600);
    assertTrue(TelemetryTransportConfig.isComputeEngineBacked(realImpersonatedGce));

    ComputeEngineCredentials sourceGce =
        mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations());
    ImpersonatedCredentials impersonatedGce =
        mock(ImpersonatedCredentials.class, withSettings().withoutAnnotations());
    when(impersonatedGce.getSourceCredentials()).thenReturn(sourceGce);
    when(impersonatedGce.getUniverseDomain()).thenReturn("googleapis.com");
    when(impersonatedGce.toBuilder())
        .thenReturn(
            ImpersonatedCredentials.newBuilder()
                .setScopes(
                    Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE)));

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config = gceTraceConfig(impersonatedGce, traceServer);

      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      verify(impersonatedGce, never()).getUniverseDomain();
      verify(sourceGce, never()).getUniverseDomain();

      try {
        exportOneSpan(sdk, "gce-impersonated-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }

      assertEquals(0, traceServer.getHitCount());
      verify(impersonatedGce, times(1)).getUniverseDomain();
      verify(impersonatedGce, never()).getRequestMetadata();
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testTraceAuthGate_skipsExportOnTokenRefreshFailureOrEmptyMetadataAndRecovers()
      throws Exception {
    Credentials flakyCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(flakyCreds.getUniverseDomain()).thenReturn(TPC_UNIVERSE);
    when(flakyCreds.getRequestMetadata())
        .thenThrow(new IOException("token refresh failed"))
        .thenReturn(Collections.emptyMap())
        .thenReturn(null)
        .thenReturn(
            Collections.singletonMap(
                "Authorization", Collections.singletonList("Bearer recovered-token")));

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config = gceTraceConfig(flakyCreds, traceServer);
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      try {
        exportOneSpan(sdk, "token-fail-1");
        exportOneSpan(sdk, "empty-metadata-2");
        exportOneSpan(sdk, "null-metadata-3");
        assertEquals(
            0,
            traceServer.getHitCount(),
            "Span payloads must not be transmitted when auth header lookup fails or returns empty");

        exportOneSpan(sdk, "token-recover-4");
        CapturedTraceHeaders fourth = traceServer.takeRequest();
        assertEquals("Bearer recovered-token", fourth.authorization);
        assertEquals(GCE_PROJECT, fourth.userProject);
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }
      assertEquals(1, traceServer.getHitCount());
      verify(flakyCreds, times(4)).getRequestMetadata();
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testEnsureTelemetryScope_derivesWhenNarrowedAndPreservesSufficientOrPassthrough()
      throws Exception {
    // Non-GoogleCredentials and raw AccessToken pass through unchanged.
    Credentials nonGoogleCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    assertSame(
        nonGoogleCreds,
        TelemetryTransportConfig.ensureTelemetryScope(
            nonGoogleCreds, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));

    GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("raw-token");
    assertSame(
        tokenCreds,
        TelemetryTransportConfig.ensureTelemetryScope(
            tokenCreds, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));

    ComputeEngineCredentials gceCreds = ComputeEngineCredentials.create();
    assertSame(
        gceCreds,
        TelemetryTransportConfig.ensureTelemetryScope(
            gceCreds, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));

    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@proj.iam.gserviceaccount.com", "proj", null)
            .toString();
    ServiceAccountCredentials baseSa =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saJson, Collections.emptyMap(), null);

    // Already cloud-platform scoped SA returns same instance.
    ServiceAccountCredentials alreadyScopedSa =
        (ServiceAccountCredentials)
            baseSa.createScoped(
                Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));
    assertSame(
        alreadyScopedSa,
        TelemetryTransportConfig.ensureTelemetryScope(
            alreadyScopedSa, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));

    // BigQuery-only scoped SA derives cloud-platform scope.
    ServiceAccountCredentials driveScopedSa =
        (ServiceAccountCredentials)
            baseSa.createScoped(
                Collections.singletonList("https://www.googleapis.com/auth/bigquery"));
    ServiceAccountCredentials derivedSa =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.ensureTelemetryScope(
                driveScopedSa, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
    assertThat(derivedSa.getScopes())
        .containsExactly(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);

    // Impersonated credentials derive telemetry scope unless already configured with sufficient
    // scope (detected via ImpersonatedCredentials.toBuilder().getScopes(), covering ADC-loaded
    // impersonated credentials as well).
    ImpersonatedCredentials gceImpersonated =
        ImpersonatedCredentials.create(
            gceCreds,
            "target@tpc-proj.iam.gserviceaccount.com",
            null,
            Collections.singletonList("https://www.googleapis.com/auth/bigquery"),
            3600);
    Credentials derivedImpersonated =
        TelemetryTransportConfig.ensureTelemetryScope(
            gceImpersonated, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
    assertThat(derivedImpersonated).isInstanceOf(ImpersonatedCredentials.class);
    assertNotSame(gceImpersonated, derivedImpersonated);
    ImpersonatedCredentials alreadyScopedImpersonated =
        ImpersonatedCredentials.create(
            gceCreds,
            "target@proj.iam.gserviceaccount.com",
            null,
            Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE),
            3600);
    assertSame(
        alreadyScopedImpersonated,
        TelemetryTransportConfig.ensureTelemetryScope(
            alreadyScopedImpersonated, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));

    // ExternalAccountCredentials: already cloud-platform returns same; narrowed derives scope.
    Path subjectTokenFile = tempDir.resolve("subject-token.txt");
    Files.write(subjectTokenFile, "dummy-token".getBytes(StandardCharsets.UTF_8));
    String wifJson =
        "{\"type\":\"external_account\","
            + "\"audience\":\"//iam.googleapis.com/projects/1/locations/global/workloadIdentityPools/p/providers/pr\","
            + "\"subject_token_type\":\"urn:ietf:params:oauth:token-type:jwt\","
            + "\"token_url\":\"https://sts.googleapis.com/v1/token\","
            + "\"credential_source\":{\"file\":\""
            + subjectTokenFile.toAbsolutePath().toString().replace("\\", "\\\\")
            + "\"}"
            + "}";
    IdentityPoolCredentials baseWif =
        (IdentityPoolCredentials)
            ExternalAccountCredentials.fromStream(
                new ByteArrayInputStream(wifJson.getBytes(StandardCharsets.UTF_8)));
    IdentityPoolCredentials alreadyScopedWif =
        (IdentityPoolCredentials)
            baseWif.createScoped(
                Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));
    assertSame(
        alreadyScopedWif,
        TelemetryTransportConfig.ensureTelemetryScope(
            alreadyScopedWif, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));
    IdentityPoolCredentials bqScopedWif =
        (IdentityPoolCredentials)
            baseWif.createScoped(
                Collections.singletonList("https://www.googleapis.com/auth/bigquery"));
    IdentityPoolCredentials derivedWif =
        (IdentityPoolCredentials)
            TelemetryTransportConfig.ensureTelemetryScope(
                bqScopedWif, TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
    assertThat(derivedWif.getScopes())
        .containsExactly(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
  }

  @Test
  public void testResolveCredentialsFromString_fileInlineOverridesAndMalformedJsonWrapping()
      throws Exception {
    String saJsonWithUniverse =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@tpc-proj.iam.gserviceaccount.com", "tpc-proj", "apis-tpczero.goog")
            .toString();
    HttpTransportFactory transportFactory =
        mock(HttpTransportFactory.class, withSettings().withoutAnnotations());
    Map<String, String> overrides = new HashMap<>();
    overrides.put("OAUTH2", "https://oauth2.custom.test/token");
    overrides.put("universeDomain", "override-ignored-for-json.goog");

    ServiceAccountCredentials inlineCreds =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saJsonWithUniverse, overrides, transportFactory);
    assertEquals(URI.create("https://oauth2.custom.test/token"), inlineCreds.getTokenServerUri());
    assertEquals("apis-tpczero.goog", inlineCreds.getUniverseDomain());

    Path saFile = tempDir.resolve("sa-creds.json");
    Files.write(saFile, saJsonWithUniverse.getBytes(StandardCharsets.UTF_8));
    ServiceAccountCredentials fileCreds =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saFile.toString(), overrides, transportFactory);
    assertEquals("sa@tpc-proj.iam.gserviceaccount.com", fileCreds.getClientEmail());
    assertEquals("apis-tpczero.goog", fileCreds.getUniverseDomain());

    // Malformed strings, non-object JSON arrays, and wrong-typed fields must all wrap in
    // BigQueryJdbcException (SQLException), never escape as unchecked RuntimeException.
    String[] malformedInputs = {
      "not-valid-json", "[1,2,3]", "{\"type\":\"service_account\",\"client_id\":123}"
    };
    for (String badInput : malformedInputs) {
      assertThrows(
          BigQueryJdbcException.class,
          () ->
              TelemetryTransportConfig.resolveCredentialsFromString(
                  badInput, Collections.emptyMap(), null),
          "Expected BigQueryJdbcException for malformed credentials: " + badInput);
    }
  }

  @Test
  public void testProgrammaticSdk_ignoresAmbientOtelEndpointHeadersAndExporterOverrides()
      throws Exception {
    AtomicInteger ambientServerHits = new AtomicInteger(0);
    HttpsServer ambientServer = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
    ambientServer.setHttpsConfigurator(
        new HttpsConfigurator(TestUtilities.createLocalhostServerSslContext()));
    ambientServer.createContext(
        "/",
        exchange -> {
          ambientServerHits.incrementAndGet();
          exchange.sendResponseHeaders(200, -1);
          exchange.close();
        });
    ambientServer.start();

    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("google-bearer-secret");

    System.setProperty(
        "otel.exporter.otlp.endpoint",
        "https://localhost:" + ambientServer.getAddress().getPort() + "/ambient");
    System.setProperty(
        "otel.exporter.otlp.traces.endpoint",
        "https://localhost:" + ambientServer.getAddress().getPort() + "/ambient/v1/traces");
    System.setProperty("otel.exporter.otlp.headers", "x-vendor-api-key=honeycomb-secret");
    System.setProperty("otel.exporter.otlp.traces.headers", "x-vendor-api-key=honeycomb-secret");
    System.setProperty("otel.traces.exporter", "otlp");
    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer driverServer = new CapturingTraceServer("x-vendor-api-key")) {
      TelemetryTransportConfig traceConfig =
          traceConfigBuilder("proj-ambient", tokenCreds)
              .setSslTrustStore(trustStorePath, TRUSTSTORE_PASSWORD, "JKS", null)
              .setOtlpEndpointOverride(driverServer.endpointUrl())
              .build();
      OpenTelemetry traceSdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, traceConfig);
      try {
        exportOneSpan(traceSdk, "s1");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(traceSdk);
      }

      CapturedTraceHeaders captured = driverServer.takeRequest();
      assertEquals("Bearer google-bearer-secret", captured.authorization);
      assertThat(captured.extraHeader).isNull();
      assertEquals(0, ambientServerHits.get(), "Ambient OTel endpoint must never receive tokens");

      OpenTelemetry logOnlySdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false,
              false,
              true,
              null,
              TelemetryTransportConfig.builder().setProjectId("proj-log-only").build());
      try {
        exportOneSpan(logOnlySdk, "s2");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(logOnlySdk);
      }
      assertEquals(0, ambientServerHits.get(), "Log-only SDK must not export to ambient collector");
      assertEquals(1, driverServer.getHitCount());
    } finally {
      System.clearProperty("otel.exporter.otlp.endpoint");
      System.clearProperty("otel.exporter.otlp.traces.endpoint");
      System.clearProperty("otel.exporter.otlp.headers");
      System.clearProperty("otel.exporter.otlp.traces.headers");
      System.clearProperty("otel.traces.exporter");
      System.clearProperty(PROTOCOL_SYSPROP);
      ambientServer.stop(0);
    }
  }

  @Test
  public void testTraceExport_unauthenticatedProxyForcesHttpAndHonorsTrustStore() throws Exception {
    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("proxied-trace-token");

    System.setProperty(PROTOCOL_SYSPROP, "grpc");
    try (CapturingTraceServer traceServer = new CapturingTraceServer();
        TestUtilities.LoopbackConnectProxy proxy =
            new TestUtilities.LoopbackConnectProxy(null, null)) {
      Map<String, String> proxyProps = new HashMap<>();
      proxyProps.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
      proxyProps.put(
          BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, String.valueOf(proxy.getPort()));

      TelemetryTransportConfig noTrustStoreConfig =
          traceConfigBuilder("proj-proxy", tokenCreds)
              .setProxyProperties(proxyProps)
              .setOtlpEndpointOverride(traceServer.endpointUrl())
              .build();
      OpenTelemetry untrustedSdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, noTrustStoreConfig);
      try {
        exportOneSpan(untrustedSdk, "untrusted");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(untrustedSdk);
      }
      assertEquals(0, traceServer.getHitCount(), "untrusted export must not reach the server");

      TelemetryTransportConfig trustedConfig =
          traceConfigBuilder("proj-proxy", tokenCreds)
              .setProxyProperties(proxyProps)
              .setSslTrustStore(trustStorePath, TRUSTSTORE_PASSWORD, "JKS", null)
              .setOtlpEndpointOverride(traceServer.endpointUrl())
              .build();
      OpenTelemetry trustedSdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, trustedConfig);
      try {
        exportOneSpan(trustedSdk, "trusted");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(trustedSdk);
      }

      CapturedTraceHeaders captured = traceServer.takeRequest();
      assertTrue(proxy.getConnectCount() > 0, "Trace exporter must connect through HTTP proxy");
      assertEquals("Bearer proxied-trace-token", captured.authorization);
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  public void testTraceExport_grpcHonorsSslTrustStore() throws Exception {
    AtomicReference<String> receivedAuth = new AtomicReference<>();
    CountDownLatch receivedLatch = new CountDownLatch(1);

    MethodDescriptor.Marshaller<byte[]> rawMarshaller =
        new MethodDescriptor.Marshaller<byte[]>() {
          @Override
          public InputStream stream(byte[] value) {
            return new ByteArrayInputStream(value);
          }

          @Override
          public byte[] parse(InputStream stream) {
            return new byte[0];
          }
        };

    MethodDescriptor<byte[], byte[]> exportMethod =
        MethodDescriptor.<byte[], byte[]>newBuilder()
            .setType(MethodDescriptor.MethodType.UNARY)
            .setFullMethodName("opentelemetry.proto.collector.trace.v1.TraceService/Export")
            .setRequestMarshaller(rawMarshaller)
            .setResponseMarshaller(rawMarshaller)
            .build();

    ServerServiceDefinition otlpService =
        ServerServiceDefinition.builder("opentelemetry.proto.collector.trace.v1.TraceService")
            .addMethod(
                exportMethod,
                ServerCalls.asyncUnaryCall(
                    (req, resp) -> {
                      receivedLatch.countDown();
                      resp.onNext(new byte[0]);
                      resp.onCompleted();
                    }))
            .build();

    Server grpcServer =
        NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
            .sslContext(TestUtilities.createLocalhostGrpcServerSslContext())
            .addService(
                ServerInterceptors.intercept(
                    otlpService,
                    TestUtilities.createAuthorizationCapturingInterceptor(receivedAuth)))
            .build()
            .start();

    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("grpc-trace-token");
    try {
      TelemetryTransportConfig grpcConfig =
          traceConfigBuilder("proj-grpc", tokenCreds)
              .setSslTrustStore(trustStorePath, TRUSTSTORE_PASSWORD, "JKS", null)
              .setOtlpEndpointOverride("https://localhost:" + grpcServer.getPort())
              .build();
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, grpcConfig);
      try {
        exportOneSpan(sdk, "grpc-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }

      assertTrue(receivedLatch.await(10, TimeUnit.SECONDS), "gRPC trace export should succeed");
      assertEquals("Bearer grpc-trace-token", receivedAuth.get());
    } finally {
      grpcServer.shutdownNow();
      grpcServer.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testAuthenticatedProxy_rejectsTraceExporterButAllowsLogOnly() throws Exception {
    Map<String, String> authProxyProps = new HashMap<>();
    authProxyProps.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    authProxyProps.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "3128");
    authProxyProps.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, "user");
    authProxyProps.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, "pass");

    TelemetryTransportConfig config =
        TelemetryTransportConfig.builder()
            .setProjectId("proj-1")
            .setAuthProperties(DEFAULT_AUTH_PROPS)
            .setProxyProperties(authProxyProps)
            .build();

    BigQueryJdbcException ex =
        assertThrows(
            BigQueryJdbcException.class,
            () -> BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config));
    assertThat(ex.getMessage()).contains("authenticated HTTP proxies");
    assertThat(ex.getMessage()).contains("useGlobalOpenTelemetry=true");
    assertThat(ex.getMessage()).contains("setCustomOpenTelemetry");

    OpenTelemetry logOnlySdk =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, true, null, config);
    try {
      assertNotNull(logOnlySdk);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(logOnlySdk);
    }
  }

  @Test
  public void testCacheKey_isolatesAllTraceDimensionsAndRejectsEmptyAuthProperties()
      throws Exception {
    Map<String, String> authA = new HashMap<>();
    authA.put(BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME, "GOOGLE_SERVICE_ACCOUNT");
    authA.put(
        BigQueryJdbcUrlUtility.OAUTH_SA_EMAIL_PROPERTY_NAME, "a@proj.iam.gserviceaccount.com");
    Map<String, String> authB = new HashMap<>(authA);
    authB.put(
        BigQueryJdbcUrlUtility.OAUTH_SA_EMAIL_PROPERTY_NAME, "b@proj.iam.gserviceaccount.com");

    Map<String, String> proxy1 = new HashMap<>();
    proxy1.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    proxy1.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "3128");
    Map<String, String> proxy2 = new HashMap<>();
    proxy2.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    proxy2.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "8080");

    TelemetryTransportConfig configA =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .build();
    TelemetryTransportConfig configSameA =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .build();
    TelemetryTransportConfig configB =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authB)
            .build();
    TelemetryTransportConfig configOtherUniverse =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("apis-tpczero.goog")
            .setAuthProperties(authA)
            .build();
    TelemetryTransportConfig configOauthOverride =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .setOverrideProperties(Collections.singletonMap("OAUTH2", "https://custom/token"))
            .build();
    TelemetryTransportConfig configProxy1 =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .setProxyProperties(proxy1)
            .build();
    TelemetryTransportConfig configProxy2 =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .setProxyProperties(proxy2)
            .build();
    TelemetryTransportConfig configTrustStore1 =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .setSslTrustStore("/nonexistent/store-a.jks", "pwd-1", "JKS", null)
            .build();
    TelemetryTransportConfig configTrustStoreWrongPwd =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setUniverseDomain("googleapis.com")
            .setAuthProperties(authA)
            .setSslTrustStore("/nonexistent/store-a.jks", "pwd-2", "JKS", null)
            .build();

    TelemetrySdkCacheKey keyA = TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configA);
    TelemetrySdkCacheKey keySameA =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configSameA);
    TelemetrySdkCacheKey keyHttp =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "http/protobuf", configA);
    TelemetrySdkCacheKey keyB = TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configB);
    TelemetrySdkCacheKey keyOtherUniverse =
        TelemetrySdkCacheKey.forTrace("apis-tpczero.goog", "grpc", configOtherUniverse);
    TelemetrySdkCacheKey keyOauthOverride =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configOauthOverride);
    TelemetrySdkCacheKey keyProxy1 =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "http/protobuf", configProxy1);
    TelemetrySdkCacheKey keyProxy2 =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "http/protobuf", configProxy2);
    TelemetrySdkCacheKey keyTrustStore1 =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configTrustStore1);
    TelemetrySdkCacheKey keyTrustStoreWrongPwd =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", configTrustStoreWrongPwd);
    TelemetrySdkCacheKey logOnly = TelemetrySdkCacheKey.forLogOnly("proj");
    TelemetrySdkCacheKey logOnlyOtherProj = TelemetrySdkCacheKey.forLogOnly("proj-2");

    assertEquals(keyA, keySameA);
    assertEquals(keyA.hashCode(), keySameA.hashCode());
    assertNotEquals(keyA, keyHttp);
    assertNotEquals(keyA, keyB);
    assertNotEquals(keyA, keyOtherUniverse);
    assertNotEquals(keyA, keyOauthOverride);
    assertNotEquals(keyProxy1, keyProxy2);
    assertNotEquals(keyA, keyTrustStore1);
    assertNotEquals(keyTrustStore1, keyTrustStoreWrongPwd);
    assertNotEquals(keyA, logOnly);
    assertNotEquals(logOnly, logOnlyOtherProj);

    // Normalized proxy host/port casing and TrustStore type/provider produce equal cache keys.
    Map<String, String> proxyUpper = new HashMap<>();
    proxyUpper.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "  PROXY.EXAMPLE.COM ");
    proxyUpper.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, " 3128 ");
    Map<String, String> proxyLower = new HashMap<>();
    proxyLower.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "proxy.example.com");
    proxyLower.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, "3128");
    TelemetrySdkCacheKey keyNormalizedA =
        TelemetrySdkCacheKey.forTrace(
            "googleapis.com",
            "http/protobuf",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setAuthProperties(authA)
                .setProxyProperties(proxyUpper)
                .setSslTrustStore("/nonexistent/store-a.jks", "pwd-1", "   ", " ")
                .build());
    TelemetrySdkCacheKey keyNormalizedB =
        TelemetrySdkCacheKey.forTrace(
            "googleapis.com",
            "http/protobuf",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setAuthProperties(authA)
                .setProxyProperties(proxyLower)
                .setSslTrustStore(
                    "/nonexistent/store-a.jks",
                    "pwd-1",
                    KeyStore.getDefaultType().toUpperCase(Locale.ROOT),
                    null)
                .build());
    assertEquals(keyNormalizedA, keyNormalizedB);

    TelemetryTransportConfig emptyAuthConfig =
        TelemetryTransportConfig.builder().setProjectId("proj").build();
    assertThrows(
        BigQueryJdbcException.class,
        () -> TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", emptyAuthConfig));
  }

  @Test
  public void testCacheKey_detectsKeyAuthAndTrustStoreFileRotation() throws Exception {
    // 1) Explicit telemetryCredentials file rotation
    Path keyFile = tempDir.resolve("sa-key.json");
    Files.write(keyFile, "initial-key-content".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(keyFile, FileTime.fromMillis(1_700_000_000_000L));
    TelemetryTransportConfig explicitFileConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setTelemetryCredentials(keyFile.toString())
            .build();
    TelemetrySdkCacheKey beforeExplicitRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", explicitFileConfig);
    Files.write(keyFile, "rotated-key-content-v2".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(keyFile, FileTime.fromMillis(1_700_000_060_000L));
    TelemetrySdkCacheKey afterExplicitRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", explicitFileConfig);
    assertNotEquals(beforeExplicitRotate, afterExplicitRotate);

    // 2) authProperties OAuthPvtKeyPath file rotation
    Path authKeyFile = tempDir.resolve("auth-sa-key.json");
    Files.write(authKeyFile, "auth-v1".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(authKeyFile, FileTime.fromMillis(1_700_000_000_000L));
    Map<String, String> saAuth = new HashMap<>();
    saAuth.put(BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME, "GOOGLE_SERVICE_ACCOUNT");
    saAuth.put(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PATH_PROPERTY_NAME, authKeyFile.toString());
    TelemetryTransportConfig authFileConfig =
        TelemetryTransportConfig.builder().setProjectId("proj").setAuthProperties(saAuth).build();
    TelemetrySdkCacheKey beforeAuthRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", authFileConfig);
    Files.write(authKeyFile, "auth-v2-longer".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(authKeyFile, FileTime.fromMillis(1_700_000_060_000L));
    TelemetrySdkCacheKey afterAuthRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", authFileConfig);
    assertNotEquals(beforeAuthRotate, afterAuthRotate);

    // 3) Symlink resolution deduplicates aliases and detects symlink target rotation
    Path targetV1 = tempDir.resolve("sa-target-v1.json");
    Path targetV2 = tempDir.resolve("sa-target-v2.json");
    Files.write(targetV1, "same-len-v1".getBytes(StandardCharsets.UTF_8));
    Files.write(targetV2, "same-len-v2".getBytes(StandardCharsets.UTF_8));
    FileTime fixedTime = FileTime.fromMillis(1_700_000_000_000L);
    Files.setLastModifiedTime(targetV1, fixedTime);
    Files.setLastModifiedTime(targetV2, fixedTime);
    Path symlink = tempDir.resolve("sa-current.json");
    boolean symlinkSupported = true;
    try {
      Files.createSymbolicLink(symlink, targetV1);
    } catch (UnsupportedOperationException | IOException e) {
      symlinkSupported = false;
    }
    Assumptions.assumeTrue(symlinkSupported, "Filesystem does not permit symbolic links");

    TelemetrySdkCacheKey directTargetKey =
        TelemetrySdkCacheKey.forTrace(
            "googleapis.com",
            "grpc",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setTelemetryCredentials(targetV1.toString())
                .build());
    TelemetrySdkCacheKey symlinkKeyV1 =
        TelemetrySdkCacheKey.forTrace(
            "googleapis.com",
            "grpc",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setTelemetryCredentials(symlink.toString())
                .build());
    assertEquals(directTargetKey, symlinkKeyV1);

    Files.delete(symlink);
    Files.createSymbolicLink(symlink, targetV2);
    TelemetrySdkCacheKey symlinkKeyV2 =
        TelemetrySdkCacheKey.forTrace(
            "googleapis.com",
            "grpc",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setTelemetryCredentials(symlink.toString())
                .build());
    assertNotEquals(symlinkKeyV1, symlinkKeyV2);

    // 4) TrustStore file rotation
    Path trustStoreFile = tempDir.resolve("truststore.jks");
    Files.write(trustStoreFile, "ts-v1".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(trustStoreFile, FileTime.fromMillis(1_700_000_000_000L));
    TelemetryTransportConfig tsConfig =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setAuthProperties(DEFAULT_AUTH_PROPS)
            .setSslTrustStore(trustStoreFile.toString(), TRUSTSTORE_PASSWORD, "JKS", null)
            .build();
    TelemetrySdkCacheKey beforeTsRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", tsConfig);
    Files.write(trustStoreFile, "ts-v2-rotated".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(trustStoreFile, FileTime.fromMillis(1_700_000_060_000L));
    TelemetrySdkCacheKey afterTsRotate =
        TelemetrySdkCacheKey.forTrace("googleapis.com", "grpc", tsConfig);
    assertNotEquals(beforeTsRotate, afterTsRotate);
  }

  @Test
  public void testSdkCache_isolatesPrincipalsAndTraceFlagSharesLogFlagAndCleansUp()
      throws Exception {
    String saJsonA =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa-a@proj.iam.gserviceaccount.com", "proj", null)
            .toString();
    String saJsonB =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa-b@proj.iam.gserviceaccount.com", "proj", null)
            .toString();

    TelemetryTransportConfig configA =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setTelemetryCredentials(saJsonA)
            .build();
    TelemetryTransportConfig configB =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setTelemetryCredentials(saJsonB)
            .build();

    OpenTelemetry sdkA1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, configA);
    // enableGcpLogExporter does not change the trace SDK cache key.
    OpenTelemetry sdkA2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, true, null, configA);
    OpenTelemetry sdkB =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, configB);
    OpenTelemetry logOnly =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, true, null, configA);

    assertSame(sdkA1, sdkA2);
    assertNotSame(sdkA1, sdkB);
    assertNotSame(sdkA1, logOnly);
    assertEquals(3, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    BigQueryJdbcOpenTelemetry.releaseSdk(sdkA1);
    assertEquals(3, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
    BigQueryJdbcOpenTelemetry.releaseSdk(sdkA2);
    assertEquals(2, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
    assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
  }

  @Test
  public void testTraceExport_resolvesProjectIdFromServiceAccountWhenOmitted() throws Exception {
    String saJson =
        BigQueryJdbcBaseTest.buildServiceAccountJson(
                "sa@sa-derived-proj.iam.gserviceaccount.com", "sa-derived-proj", null)
            .toString();
    ServiceAccountCredentials baseSa =
        (ServiceAccountCredentials)
            TelemetryTransportConfig.resolveCredentialsFromString(
                saJson, Collections.emptyMap(), null);
    ServiceAccountCredentials scopedSa =
        (ServiceAccountCredentials)
            baseSa.createScoped(
                Collections.singletonList(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE));
    ServiceAccountCredentials spySa = spy(scopedSa);
    doReturn(
            Collections.singletonMap(
                "Authorization", Collections.singletonList("Bearer sa-project-token")))
        .when(spySa)
        .getRequestMetadata();

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      TelemetryTransportConfig config =
          traceConfigBuilder(null, spySa)
              .setSslTrustStore(trustStorePath, TRUSTSTORE_PASSWORD, "JKS", null)
              .setOtlpEndpointOverride(traceServer.endpointUrl())
              .build();
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      try {
        exportOneSpan(sdk, "sa-project-span");
        CapturedTraceHeaders captured = traceServer.takeRequest();
        assertEquals("Bearer sa-project-token", captured.authorization);
        assertEquals("sa-derived-proj", captured.userProject);
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }
    } finally {
      System.clearProperty(PROTOCOL_SYSPROP);
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testShutdownAllSdks_closesActiveGcpLogWritersAndClearsConnectionConfigs()
      throws Exception {
    TelemetryTransportConfig logOnlyConfig =
        TelemetryTransportConfig.builder().setProjectId("shutdown-proj").build();
    OpenTelemetry sdk =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, true, null, logOnlyConfig);
    assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable1 =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    LoggingClient client1 = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(client1.writeLogEntriesCallable()).thenReturn(callable1);

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> callable2 =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    LoggingClient client2 = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(client2.writeLogEntriesCallable()).thenReturn(callable2);

    MonitoredResource resource =
        MonitoredResource.newBuilder()
            .setType("global")
            .putLabels("project_id", "shutdown-proj")
            .build();
    GcpLogWriter writer1 = new GcpLogWriter(client1, "shutdown-proj", resource, 5_000L);
    GcpLogWriter writer2 = new GcpLogWriter(client2, "shutdown-proj", resource, 5_000L);

    BigQueryJdbcOpenTelemetry.registerConnection("shutdown-conn-1", sdk, writer1, true);
    BigQueryJdbcOpenTelemetry.registerConnection("shutdown-conn-2", sdk, writer2, true);

    BigQueryJdbcOpenTelemetry.shutdownAllSdks();

    assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
    assertNull(BigQueryJdbcOpenTelemetry.getConnectionConfig("shutdown-conn-1"));
    assertNull(BigQueryJdbcOpenTelemetry.getConnectionConfig("shutdown-conn-2"));
    assertTrue(BigQueryJdbcOpenTelemetry.getRegisteredConfigs().isEmpty());
    verify(client1, times(1)).close();
    verify(client2, times(1)).close();
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testUnregisterReapedConnections_zeroTimeoutAbortsStuckWriterAndReleasesSdk()
      throws Exception {
    TelemetryTransportConfig logOnlyConfig =
        TelemetryTransportConfig.builder().setProjectId("reap-proj").build();
    OpenTelemetry sdk =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, false, true, null, logOnlyConfig);
    assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    UnaryCallable<WriteLogEntriesRequest, WriteLogEntriesResponse> stuckCallable =
        mock(UnaryCallable.class, withSettings().withoutAnnotations());
    when(stuckCallable.futureCall(any())).thenReturn(SettableApiFuture.create());
    LoggingClient stuckClient = mock(LoggingClient.class, withSettings().withoutAnnotations());
    when(stuckClient.writeLogEntriesCallable()).thenReturn(stuckCallable);

    MonitoredResource resource =
        MonitoredResource.newBuilder()
            .setType("global")
            .putLabels("project_id", "reap-proj")
            .build();
    GcpLogWriter stuckWriter = new GcpLogWriter(stuckClient, "reap-proj", resource, 5_000L);
    stuckWriter.write(
        "reap-log", LogSeverity.INFO, Instant.now(), "stuck", null, null, false, "reap-conn-1");
    BigQueryJdbcOpenTelemetry.registerConnection("reap-conn-1", sdk, stuckWriter, true);

    long startNanos = System.nanoTime();
    BigQueryJdbcOpenTelemetry.unregisterReapedConnections(
        Collections.singletonList("reap-conn-1"), 0L);
    long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

    assertTrue(
        elapsedMillis < 1_000L,
        "Zero-timeout reap cleanup must not block waiting for stuck writes; elapsed="
            + elapsedMillis
            + "ms");
    assertNull(BigQueryJdbcOpenTelemetry.getConnectionConfig("reap-conn-1"));
    assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
    verify(stuckClient, times(1)).shutdownNow();
    verify(stuckClient, never()).close();
  }

  @Test
  public void testUnregisterReapedConnections_zeroTimeoutDoesNotBlockOnStalledTraceSdkShutdown()
      throws Exception {
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    try (ServerSocket blackholeProxy =
        new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))) {
      Thread acceptor =
          new Thread(
              () -> {
                while (!blackholeProxy.isClosed()) {
                  try {
                    acceptedSockets.add(blackholeProxy.accept());
                  } catch (IOException ignored) {
                    break;
                  }
                }
              },
              "test-blackhole-proxy");
      acceptor.setDaemon(true);
      acceptor.start();

      Map<String, String> proxyProps = new HashMap<>();
      proxyProps.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
      proxyProps.put(
          BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME,
          String.valueOf(blackholeProxy.getLocalPort()));
      TelemetryTransportConfig traceConfig =
          traceConfigBuilder("reap-trace-proj", TestUtilities.createTokenCredentials("tok"))
              .setProxyProperties(proxyProps)
              .build();
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, true, null, traceConfig);
      assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
      // Emit a span so BatchSpanProcessor attempts an OTLP HTTP export through the silent proxy.
      sdk.getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME)
          .spanBuilder("stalled-reap-span")
          .startSpan()
          .end();

      BigQueryJdbcOpenTelemetry.registerConnection("reap-trace-conn", sdk, null, false);

      long startNanos = System.nanoTime();
      BigQueryJdbcOpenTelemetry.unregisterReapedConnections(
          Collections.singletonList("reap-trace-conn"), 0L);
      long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

      assertTrue(
          elapsedMillis < 2_000L,
          "Zero-timeout reap cleanup must not block waiting on stalled trace SDK shutdown;"
              + " elapsed="
              + elapsedMillis
              + "ms");
      assertNull(BigQueryJdbcOpenTelemetry.getConnectionConfig("reap-trace-conn"));
      assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
    } finally {
      synchronized (acceptedSockets) {
        for (Socket socket : acceptedSockets) {
          try {
            socket.close();
          } catch (IOException ignored) {
          }
        }
      }
    }
  }
}

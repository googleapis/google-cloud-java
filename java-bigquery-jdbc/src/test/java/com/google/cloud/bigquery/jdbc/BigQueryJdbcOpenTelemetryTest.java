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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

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
import com.sun.net.httpserver.HttpServer;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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
  public void testResolveOtlpProtocol_precedenceAcrossSysPropAndEnv() {
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "http/protobuf", () -> "grpc"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "grpc", () -> "http/protobuf"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> null, () -> " http/protobuf "));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "  ", () -> "http/protobuf"));
    assertEquals(
        BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
        BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> null, () -> null));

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
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> null, () -> null));
      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "grpc", () -> null));
      assertThat(capturedWarnings).isEmpty();

      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "http/json", () -> null));
      // Repeated calls with an unsupported protocol warn only once to avoid per-connection noise.
      assertEquals(
          BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC,
          BigQueryJdbcOpenTelemetry.resolveOtlpProtocol(() -> "http/json", () -> null));
      assertThat(capturedWarnings).hasSize(1);
      assertThat(capturedWarnings.get(0).getMessage()).contains("http/json");
    } finally {
      rootLogger.removeHandler(captureHandler);
      rootLogger.setLevel(originalLevel);
    }
  }

  @Test
  public void testBuildSpanExporter_targetsDefaultTelemetryEndpoint() {
    SpanExporter grpcExporter =
        BigQueryJdbcOpenTelemetry.buildSpanExporter(
            BigQueryJdbcOpenTelemetry.PROTOCOL_GRPC, null, "proj-1", null, null);
    try {
      assertThat(grpcExporter).isInstanceOf(OtlpGrpcSpanExporter.class);
      assertThat(grpcExporter.toString()).contains("https://telemetry.googleapis.com:443");
    } finally {
      grpcExporter.shutdown().join(5, TimeUnit.SECONDS);
    }

    SpanExporter httpExporter =
        BigQueryJdbcOpenTelemetry.buildSpanExporter(
            BigQueryJdbcOpenTelemetry.PROTOCOL_HTTP_PROTOBUF, null, "proj-1", null, null);
    try {
      assertThat(httpExporter).isInstanceOf(OtlpHttpSpanExporter.class);
      assertThat(httpExporter.toString())
          .contains("https://telemetry.googleapis.com:443/v1/traces");
    } finally {
      httpExporter.shutdown().join(5, TimeUnit.SECONDS);
    }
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
    private final HttpServer server;
    private final BlockingQueue<CapturedTraceHeaders> received = new LinkedBlockingQueue<>();
    private final AtomicInteger hitCount = new AtomicInteger(0);

    CapturingTraceServer() throws IOException {
      this(null);
    }

    CapturingTraceServer(String extraHeaderName) throws IOException {
      this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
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
      return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/traces";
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

  @Test
  public void testTraceAuthHeaderSupplier_skipsHeadersAndContinuesWhenTokenRefreshThrows()
      throws Exception {
    Credentials failingCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(failingCreds.getRequestMetadata()).thenThrow(new IOException("token refresh failed"));

    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer traceServer = new CapturingTraceServer()) {
      TelemetryTransportConfig config =
          traceConfigBuilder("proj-token-fail", failingCreds)
              .setOtlpEndpointOverride(traceServer.endpointUrl())
              .build();
      OpenTelemetry sdk =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(false, true, false, null, config);
      try {
        exportOneSpan(sdk, "token-fail-1");
        CapturedTraceHeaders first = traceServer.takeRequest();
        assertThat(first.authorization).isNull();
        assertThat(first.userProject).isNull();

        exportOneSpan(sdk, "token-fail-2");
        CapturedTraceHeaders second = traceServer.takeRequest();
        assertThat(second.authorization).isNull();
        assertThat(second.userProject).isNull();
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(sdk);
      }
      verify(failingCreds, times(2)).getRequestMetadata();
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
            "target@proj.iam.gserviceaccount.com",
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
    HttpServer ambientServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    ambientServer.createContext(
        "/",
        exchange -> {
          ambientServerHits.incrementAndGet();
          exchange.sendResponseHeaders(200, -1);
          exchange.close();
        });
    ambientServer.start();

    GoogleCredentials tokenCreds = TestUtilities.createTokenCredentials("google-bearer-secret");

    System.setProperty(
        "otel.exporter.otlp.endpoint",
        "http://127.0.0.1:" + ambientServer.getAddress().getPort() + "/ambient");
    System.setProperty(
        "otel.exporter.otlp.traces.endpoint",
        "http://127.0.0.1:" + ambientServer.getAddress().getPort() + "/ambient/v1/traces");
    System.setProperty("otel.exporter.otlp.headers", "x-vendor-api-key=honeycomb-secret");
    System.setProperty("otel.exporter.otlp.traces.headers", "x-vendor-api-key=honeycomb-secret");
    System.setProperty("otel.traces.exporter", "otlp");
    System.setProperty(PROTOCOL_SYSPROP, "http/protobuf");
    try (CapturingTraceServer driverServer = new CapturingTraceServer("x-vendor-api-key")) {
      TelemetryTransportConfig traceConfig =
          traceConfigBuilder("proj-ambient", tokenCreds)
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
  public void testCacheKey_isolatesTraceDimensionsAndRejectsEmptyAuthProperties() throws Exception {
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
        TelemetryTransportConfig.builder().setProjectId("proj").setAuthProperties(authA).build();
    TelemetryTransportConfig configSameA =
        TelemetryTransportConfig.builder().setProjectId("proj").setAuthProperties(authA).build();
    TelemetryTransportConfig configB =
        TelemetryTransportConfig.builder().setProjectId("proj").setAuthProperties(authB).build();
    TelemetryTransportConfig configOauthOverride =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setAuthProperties(authA)
            .setOverrideProperties(Collections.singletonMap("OAUTH2", "https://custom/token"))
            .build();
    TelemetryTransportConfig configProxy1 =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setAuthProperties(authA)
            .setProxyProperties(proxy1)
            .build();
    TelemetryTransportConfig configProxy2 =
        TelemetryTransportConfig.builder()
            .setProjectId("proj")
            .setAuthProperties(authA)
            .setProxyProperties(proxy2)
            .build();

    TelemetrySdkCacheKey keyA = TelemetrySdkCacheKey.forTrace("grpc", configA);
    TelemetrySdkCacheKey keySameA = TelemetrySdkCacheKey.forTrace("grpc", configSameA);
    TelemetrySdkCacheKey keyHttp = TelemetrySdkCacheKey.forTrace("http/protobuf", configA);
    TelemetrySdkCacheKey keyB = TelemetrySdkCacheKey.forTrace("grpc", configB);
    TelemetrySdkCacheKey keyOauthOverride =
        TelemetrySdkCacheKey.forTrace("grpc", configOauthOverride);
    TelemetrySdkCacheKey keyProxy1 = TelemetrySdkCacheKey.forTrace("http/protobuf", configProxy1);
    TelemetrySdkCacheKey keyProxy2 = TelemetrySdkCacheKey.forTrace("http/protobuf", configProxy2);
    TelemetrySdkCacheKey logOnly = TelemetrySdkCacheKey.forLogOnly("proj");
    TelemetrySdkCacheKey logOnlyOtherProj = TelemetrySdkCacheKey.forLogOnly("proj-2");

    assertEquals(keyA, keySameA);
    assertEquals(keyA.hashCode(), keySameA.hashCode());
    assertNotEquals(keyA, keyHttp);
    assertNotEquals(keyA, keyB);
    assertNotEquals(keyA, keyOauthOverride);
    assertNotEquals(keyProxy1, keyProxy2);
    assertNotEquals(keyA, logOnly);
    assertNotEquals(logOnly, logOnlyOtherProj);

    TelemetryTransportConfig emptyAuthConfig =
        TelemetryTransportConfig.builder().setProjectId("proj").build();
    assertThrows(
        BigQueryJdbcException.class, () -> TelemetrySdkCacheKey.forTrace("grpc", emptyAuthConfig));
  }

  @Test
  public void testCacheKey_detectsKeyAndAuthFileRotation() throws Exception {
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
        TelemetrySdkCacheKey.forTrace("grpc", explicitFileConfig);
    Files.write(keyFile, "rotated-key-content-v2".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(keyFile, FileTime.fromMillis(1_700_000_060_000L));
    TelemetrySdkCacheKey afterExplicitRotate =
        TelemetrySdkCacheKey.forTrace("grpc", explicitFileConfig);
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
    TelemetrySdkCacheKey beforeAuthRotate = TelemetrySdkCacheKey.forTrace("grpc", authFileConfig);
    Files.write(authKeyFile, "auth-v2-longer".getBytes(StandardCharsets.UTF_8));
    Files.setLastModifiedTime(authKeyFile, FileTime.fromMillis(1_700_000_060_000L));
    TelemetrySdkCacheKey afterAuthRotate = TelemetrySdkCacheKey.forTrace("grpc", authFileConfig);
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
            "grpc",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setTelemetryCredentials(targetV1.toString())
                .build());
    TelemetrySdkCacheKey symlinkKeyV1 =
        TelemetrySdkCacheKey.forTrace(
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
            "grpc",
            TelemetryTransportConfig.builder()
                .setProjectId("proj")
                .setTelemetryCredentials(symlink.toString())
                .build());
    assertNotEquals(symlinkKeyV1, symlinkKeyV2);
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
}

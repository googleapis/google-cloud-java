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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.MonitoredResource;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.IdentityPoolCredentialSource;
import com.google.auth.oauth2.IdentityPoolCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.auth.oauth2.UserCredentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcOpenTelemetry.TelemetryTransportConfig;
import com.google.cloud.bigquery.jdbc.utils.TestUtilities;
import com.google.common.io.ByteStreams;
import com.google.gson.JsonObject;
import com.google.logging.type.LogSeverity;
import com.google.logging.v2.LogEntry;
import com.google.logging.v2.WriteLogEntriesRequest;
import com.google.logging.v2.WriteLogEntriesResponse;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.ServerServiceDefinition;
import io.grpc.netty.shaded.io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContextBuilder;
import io.grpc.stub.ServerCalls;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.ReadWriteSpan;
import io.opentelemetry.sdk.trace.ReadableSpan;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class BigQueryJdbcOpenTelemetryTest {

  private static final String CUSTOM_UNIVERSE = "custom-universe.example.com";
  private static final String OTHER_UNIVERSE = "other-universe.example.com";
  private static final TelemetryTransportConfig EMPTY_TRANSPORT =
      TelemetryTransportConfig.builder().build();

  @BeforeEach
  public void setUp() {
    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
  }

  @AfterEach
  public void tearDown() {
    System.clearProperty("otel.traces.exporter");
    System.clearProperty("otel.exporter.otlp.endpoint");
    System.clearProperty("otel.exporter.otlp.traces.endpoint");
    System.clearProperty("otel.exporter.otlp.protocol");
    System.clearProperty("otel.exporter.otlp.traces.protocol");
    System.clearProperty("otel.exporter.otlp.headers");
    System.clearProperty("otel.exporter.otlp.compression");
    BigQueryJdbcOpenTelemetry.shutdownAllSdks();
  }

  private static MonitoredResource testMonitoredResource(String projectId) {
    return MonitoredResource.newBuilder()
        .setType("global")
        .putLabels("project_id", projectId)
        .build();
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

  private static Map<String, String> proxyProperties(int port, String proxyUid, String proxyPwd) {
    Map<String, String> props = new HashMap<>();
    props.put(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, "127.0.0.1");
    props.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, String.valueOf(port));
    if (proxyUid != null) {
      props.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, proxyUid);
    }
    if (proxyPwd != null) {
      props.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, proxyPwd);
    }
    return props;
  }

  private static String basicAuthHeader(String user, String password) {
    return "Basic "
        + Base64.getEncoder()
            .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
  }

  private static IdentityPoolCredentials buildIdentityPoolCredentials(String tokenFilePath) {
    Map<String, Object> sourceMap = new HashMap<>();
    sourceMap.put("file", tokenFilePath);
    IdentityPoolCredentialSource source = new IdentityPoolCredentialSource(sourceMap);
    return IdentityPoolCredentials.newBuilder()
        .setAudience(
            "//iam.googleapis.com/projects/123/locations/global/workloadIdentityPools/p/providers/id")
        .setSubjectTokenType("urn:ietf:params:oauth:token-type:jwt")
        .setTokenUrl("https://sts.googleapis.com/v1/token")
        .setCredentialSource(source)
        .build();
  }

  private static HttpsServer startLocalhostHttpsServer(
      SSLContext serverSslContext, String path, HttpHandler handler) throws IOException {
    HttpsServer server = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
    server.setHttpsConfigurator(new HttpsConfigurator(serverSslContext));
    server.createContext(path, handler);
    server.start();
    return server;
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

  private static <ReqT, RespT> Server startLocalhostTlsGrpcServer(
      String serviceName,
      String fullMethodName,
      Function<byte[], ReqT> requestParser,
      Function<RespT, byte[]> responseSerializer,
      Function<ReqT, RespT> handler,
      ServerInterceptor interceptor)
      throws Exception {
    MethodDescriptor<ReqT, RespT> method =
        MethodDescriptor.<ReqT, RespT>newBuilder()
            .setType(MethodDescriptor.MethodType.UNARY)
            .setFullMethodName(fullMethodName)
            .setRequestMarshaller(
                new MethodDescriptor.Marshaller<ReqT>() {
                  @Override
                  public InputStream stream(ReqT value) {
                    throw new UnsupportedOperationException("Server does not serialize requests");
                  }

                  @Override
                  public ReqT parse(InputStream stream) {
                    try {
                      return requestParser.apply(ByteStreams.toByteArray(stream));
                    } catch (IOException e) {
                      throw new RuntimeException(e);
                    }
                  }
                })
            .setResponseMarshaller(
                new MethodDescriptor.Marshaller<RespT>() {
                  @Override
                  public InputStream stream(RespT value) {
                    return new ByteArrayInputStream(responseSerializer.apply(value));
                  }

                  @Override
                  public RespT parse(InputStream stream) {
                    throw new UnsupportedOperationException("Server does not parse responses");
                  }
                })
            .build();

    ServerServiceDefinition serviceDefinition =
        ServerServiceDefinition.builder(serviceName)
            .addMethod(
                method,
                ServerCalls.asyncUnaryCall(
                    (request, responseObserver) -> {
                      responseObserver.onNext(handler.apply(request));
                      responseObserver.onCompleted();
                    }))
            .build();

    KeyManagerFactory kmf = TestUtilities.loadLocalhostKeyManagerFactory();
    return NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
        .sslContext(GrpcSslContexts.configure(SslContextBuilder.forServer(kmf)).build())
        .addService(
            interceptor != null
                ? ServerInterceptors.intercept(serviceDefinition, interceptor)
                : serviceDefinition)
        .build()
        .start();
  }

  private static Thread startConnectProxyThread(
      ServerSocket proxyServer,
      String expectedBasicAuth,
      int targetPort,
      AtomicInteger proxyAuthCount) {
    Thread proxyThread =
        new Thread(
            () -> {
              while (!proxyServer.isClosed()) {
                try {
                  Socket clientSocket = proxyServer.accept();
                  handleConnectTunnel(clientSocket, expectedBasicAuth, targetPort, proxyAuthCount);
                } catch (IOException ignored) {
                  break;
                }
              }
            });
    proxyThread.setDaemon(true);
    proxyThread.start();
    return proxyThread;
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

    assertThat(result1).isSameInstanceAs(result2);
  }

  @Test
  public void testGetOpenTelemetry_createsNewInstanceForDifferentKey() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project2", null, EMPTY_TRANSPORT);

    assertThat(result1).isNotSameInstanceAs(result2);
  }

  @Test
  public void testGetOpenTelemetry_createsNewInstanceForDifferentTraceFlag() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, true, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "project1", null, EMPTY_TRANSPORT);

    assertThat(result1).isNotSameInstanceAs(result2);
  }

  @Test
  public void testGetOpenTelemetry_ignoresEnableLogFlagInCacheKey() {
    OpenTelemetry result1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, true, null, null, "project1", null, EMPTY_TRANSPORT);
    OpenTelemetry result2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "project1", null, EMPTY_TRANSPORT);

    assertThat(result1).isSameInstanceAs(result2);
  }

  @Test
  public void testGetOpenTelemetry_withUseGlobalOTel_returnsGlobal() {
    OpenTelemetry result =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            true, false, false, null, null, null, null, EMPTY_TRANSPORT);

    assertThat(result).isSameInstanceAs(GlobalOpenTelemetry.get());
  }

  @Test
  public void testCreateGcpLogWriter_propagatesUniverseDomain() throws Exception {
    GoogleCredentials customCreds =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("test-token", null))
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .build();
    TelemetryTransportConfig customConfig =
        TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build();
    try (GcpLogWriter writer =
        GcpLogWriter.create(
            null,
            "test-project",
            customCreds,
            null,
            customConfig,
            BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
            500L)) {
      assertThat(writer).isNotNull();
      assertThat(writer.getLoggingClient().getSettings().getUniverseDomain())
          .isEqualTo(CUSTOM_UNIVERSE);
    }

    GoogleCredentials defaultCreds =
        GoogleCredentials.newBuilder().setAccessToken(new AccessToken("test-token", null)).build();
    try (GcpLogWriter defaultWriter =
        GcpLogWriter.create(
            null,
            "test-project",
            defaultCreds,
            null,
            EMPTY_TRANSPORT,
            BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
            500L)) {
      assertThat(defaultWriter).isNotNull();
      assertThat(defaultWriter.getLoggingClient().getSettings().getUniverseDomain())
          .isEqualTo("googleapis.com");
    }
  }

  @Test
  public void testCreateGcpLogWriter_rejectsInvalidUniverseDomainAndMismatchedCredentials() {
    TelemetryTransportConfig invalidUniverseConfig =
        TelemetryTransportConfig.builder().setUniverseDomain("bad/host").build();
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            GcpLogWriter.create(
                null,
                "test-project",
                null,
                null,
                invalidUniverseConfig,
                BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
                500L));

    GoogleCredentials otherUniverseCreds =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("token", null))
            .setUniverseDomain(OTHER_UNIVERSE)
            .build();
    TelemetryTransportConfig customUniverseConfig =
        TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build();
    BigQueryJdbcRuntimeException mismatchEx =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                GcpLogWriter.create(
                    null,
                    "test-project",
                    otherUniverseCreds,
                    null,
                    customUniverseConfig,
                    BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
                    500L));
    assertThat(mismatchEx.getMessage()).contains(CUSTOM_UNIVERSE);
    assertThat(mismatchEx.getMessage()).contains(OTHER_UNIVERSE);

    // Omitted universeDomain defaults to googleapis.com and rejects custom-universe JSON creds.
    String customSaJson =
        buildServiceAccountJson("log@test.iam.gserviceaccount.com", CUSTOM_UNIVERSE).toString();
    BigQueryJdbcRuntimeException omittedMismatch =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                GcpLogWriter.create(
                    customSaJson,
                    "test-project",
                    null,
                    null,
                    EMPTY_TRANSPORT,
                    BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
                    500L));
    assertThat(omittedMismatch.getMessage()).contains("googleapis.com");
    assertThat(omittedMismatch.getMessage()).contains(CUSTOM_UNIVERSE);
  }

  @Test
  public void testCreateGcpLogWriter_resolvesCredentialsStringWithOverridesAndTransportFactory()
      throws Exception {
    String customTokenUri = "https://oauth2.custom.internal/token";
    Map<String, String> overrides = new HashMap<>();
    overrides.put(BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME, customTokenUri);
    HttpTransportFactory factory =
        BigQueryJdbcProxyUtility.getHttpTransportOptions(
                Collections.emptyMap(), null, null, null, null, null, null, "Test")
            .getHttpTransportFactory();

    String customSaJson =
        buildServiceAccountJson("log@test.iam.gserviceaccount.com", CUSTOM_UNIVERSE).toString();
    TelemetryTransportConfig config =
        TelemetryTransportConfig.builder()
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setOverrideProperties(overrides)
            .setHttpTransportFactory(factory)
            .build();

    try (GcpLogWriter writer =
        GcpLogWriter.create(
            customSaJson,
            null,
            null,
            null,
            config,
            BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
            500L)) {
      assertThat(writer).isNotNull();
      Credentials resolvedCreds =
          writer.getLoggingClient().getSettings().getCredentialsProvider().getCredentials();
      assertThat(resolvedCreds).isInstanceOf(ServiceAccountCredentials.class);
      ServiceAccountCredentials sa = (ServiceAccountCredentials) resolvedCreds;
      assertThat(sa.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE);
      assertThat(sa.getTokenServerUri()).isEqualTo(URI.create(customTokenUri));
      assertThat(sa.getScopes()).contains(GcpLogWriter.LOGGING_WRITE_SCOPE);
      assertThat(sa.toBuilder().getHttpTransportFactory()).isSameInstanceAs(factory);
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
                  false, true, false, null, null, "test-project", null, invalidConfig),
          "Expected invalid universeDomain to be rejected: " + invalid);
    }
  }

  @Test
  public void testGetOpenTelemetry_dialsUniverseDomainOtlpHostThroughProxy() throws Exception {
    try (CapturingConnectProxy proxy = new CapturingConnectProxy()) {
      GoogleCredentials customCreds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("custom-token", null))
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .setProxyProperties(proxyProperties(proxy.getPort(), null, null))
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "test-project", customCreds, config);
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
                    "test-project",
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
                    false, true, false, null, null, "test-project", defaultCreds, customConfig));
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
                    "test-project",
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
                    "test-project",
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
            false, true, false, null, null, "test-project", gceCreds, customUniverseConfig);
    OpenTelemetry otel2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "test-project", gceCreds, customUniverseConfig);
    try {
      assertThat(otel1).isSameInstanceAs(otel2);
      verify(gceCreds, never()).getUniverseDomain();
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(otel1);
      BigQueryJdbcOpenTelemetry.releaseSdk(otel2);
    }
  }

  @Test
  public void testTelemetry_skipsMetadataServerCallForImpersonatedComputeEngineCredentials()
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
            false, true, false, null, null, "test-project", impersonatedGce, customUniverseConfig);
    try (GcpLogWriter writer =
        GcpLogWriter.create(
            null,
            "test-project",
            impersonatedGce,
            null,
            customUniverseConfig,
            BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
            500L)) {
      assertThat(otel).isInstanceOf(OpenTelemetrySdk.class);
      assertThat(writer).isNotNull();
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
  public void testGetOpenTelemetry_routesThroughUnauthenticatedProxyAndTrustStore()
      throws Exception {
    SSLContext serverSslContext = TestUtilities.createLocalhostServerSslContext();
    AtomicInteger receivedSpans = new AtomicInteger(0);
    AtomicReference<String> receivedAuthHeader = new AtomicReference<>();
    AtomicReference<String> receivedProjectHeader = new AtomicReference<>();

    HttpsServer otlpServer =
        startLocalhostHttpsServer(
            serverSslContext,
            "/v1/traces",
            exchange -> {
              receivedAuthHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
              receivedProjectHeader.set(
                  exchange.getRequestHeaders().getFirst("x-goog-user-project"));
              ByteStreams.toByteArray(exchange.getRequestBody());
              receivedSpans.incrementAndGet();
              exchange.sendResponseHeaders(200, 0);
              exchange.close();
            });

    AtomicInteger proxyConnectCount = new AtomicInteger(0);

    try (ServerSocket proxyServer = new ServerSocket(0, 4, InetAddress.getLoopbackAddress())) {
      startConnectProxyThread(
          proxyServer, null, otlpServer.getAddress().getPort(), proxyConnectCount);

      System.setProperty(
          "otel.exporter.otlp.endpoint", "https://localhost:" + otlpServer.getAddress().getPort());
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");

      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("proxied-bearer-token", null))
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProxyProperties(proxyProperties(proxyServer.getLocalPort(), null, null))
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proxy-proj", creds, config);
      try {
        exportSingleSpanAndFlush(otel, "proxied-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(otel);
      }

      assertTrue(proxyConnectCount.get() >= 1, "Expected proxied tunnel for OTLP export");
      assertEquals(1, receivedSpans.get(), "Expected OTLP trace batch through proxy");
      assertEquals("Bearer proxied-bearer-token", receivedAuthHeader.get());
      assertEquals("proxy-proj", receivedProjectHeader.get());
    } finally {
      otlpServer.stop(0);
    }
  }

  @Test
  public void testGetOpenTelemetry_rejectsAuthenticatedProxyWhenTraceExporterEnabled() {
    GoogleCredentials creds =
        GoogleCredentials.newBuilder()
            .setAccessToken(new AccessToken("auth-proxy-token", null))
            .build();
    TelemetryTransportConfig fullAuthProxyConfig =
        TelemetryTransportConfig.builder()
            .setProxyProperties(proxyProperties(3128, "proxy-user", "proxy-pass"))
            .build();

    BigQueryJdbcRuntimeException ex =
        assertThrows(
            BigQueryJdbcRuntimeException.class,
            () ->
                BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                    false, true, false, null, null, "proxy-proj", creds, fullAuthProxyConfig));
    assertThat(ex.getMessage()).contains("ProxyUid/ProxyPwd");
    assertThat(ex.getMessage()).contains("setCustomOpenTelemetry");
    assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

    // Log-only mode (enableGcpTraceExporter=false) is unaffected by authenticated proxies.
    OpenTelemetry logOnlyOtel =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "proxy-proj", creds, fullAuthProxyConfig);
    try {
      assertThat(logOnlyOtel).isInstanceOf(OpenTelemetrySdk.class);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(logOnlyOtel);
    }

    // Caller-supplied OpenTelemetry skips built-in exporter configuration.
    OpenTelemetry customOtel = mock(OpenTelemetry.class);
    assertThat(
            BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                false, true, false, customOtel, null, "proxy-proj", creds, fullAuthProxyConfig))
        .isSameInstanceAs(customOtel);
  }

  @Test
  public void testGetOpenTelemetry_proxyForcesHttpWhilePreservingOtelHeadersAndCompression()
      throws Exception {
    SSLContext serverSslContext = TestUtilities.createLocalhostServerSslContext();
    AtomicInteger receivedSpans = new AtomicInteger(0);
    AtomicReference<String> receivedCustomHeader = new AtomicReference<>();
    AtomicReference<String> receivedAuthHeader = new AtomicReference<>();
    AtomicReference<String> receivedContentEncoding = new AtomicReference<>();
    AtomicInteger decompressedPayloadSize = new AtomicInteger(0);

    HttpsServer otlpServer =
        startLocalhostHttpsServer(
            serverSslContext,
            "/v1/traces",
            exchange -> {
              receivedCustomHeader.set(exchange.getRequestHeaders().getFirst("x-otel-custom"));
              receivedAuthHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
              receivedContentEncoding.set(
                  exchange.getRequestHeaders().getFirst("Content-Encoding"));
              try (GZIPInputStream gzipIn = new GZIPInputStream(exchange.getRequestBody())) {
                decompressedPayloadSize.set(ByteStreams.toByteArray(gzipIn).length);
              }
              receivedSpans.incrementAndGet();
              exchange.sendResponseHeaders(200, 0);
              exchange.close();
            });

    AtomicInteger proxyConnectCount = new AtomicInteger(0);

    try (ServerSocket proxyServer = new ServerSocket(0, 4, InetAddress.getLoopbackAddress())) {
      startConnectProxyThread(
          proxyServer, null, otlpServer.getAddress().getPort(), proxyConnectCount);

      // Explicitly force grpc via system property along with custom OTLP headers and gzip.
      System.setProperty("otel.exporter.otlp.protocol", "grpc");
      System.setProperty(
          "otel.exporter.otlp.endpoint", "https://localhost:" + otlpServer.getAddress().getPort());
      System.setProperty("otel.exporter.otlp.headers", "x-otel-custom=preserved-value");
      System.setProperty("otel.exporter.otlp.compression", "gzip");

      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("gzip-token", null))
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setProxyProperties(proxyProperties(proxyServer.getLocalPort(), null, null))
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "gzip-proj", creds, config);
      try {
        exportSingleSpanAndFlush(otel, "gzip-proxied-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(otel);
      }

      assertTrue(proxyConnectCount.get() >= 1);
      assertEquals(1, receivedSpans.get());
      assertEquals("preserved-value", receivedCustomHeader.get());
      assertEquals("Bearer gzip-token", receivedAuthHeader.get());
      assertEquals("gzip", receivedContentEncoding.get());
      assertTrue(decompressedPayloadSize.get() > 0);
    } finally {
      otlpServer.stop(0);
    }
  }

  @Test
  public void testCustomizeSpanExporter_returnsNonOtlpExporterUnchanged() {
    SpanExporter nonOtlpExporter = mock(SpanExporter.class);
    SpanExporter result =
        BigQueryJdbcOpenTelemetry.customizeSpanExporter(
            nonOtlpExporter, "test-proj", null, null, null);
    assertThat(result).isSameInstanceAs(nonOtlpExporter);
    verify(nonOtlpExporter, never()).shutdown();
  }

  @Test
  public void testGetOpenTelemetry_appliesCustomTrustStoreWithoutProxyOverHttp() throws Exception {
    SSLContext serverSslContext = TestUtilities.createLocalhostServerSslContext();
    AtomicInteger receivedSpans = new AtomicInteger(0);
    HttpsServer otlpServer =
        startLocalhostHttpsServer(
            serverSslContext,
            "/v1/traces",
            exchange -> {
              ByteStreams.toByteArray(exchange.getRequestBody());
              receivedSpans.incrementAndGet();
              exchange.sendResponseHeaders(200, 0);
              exchange.close();
            });
    try {
      System.setProperty("otel.exporter.otlp.protocol", "http/protobuf");
      System.setProperty(
          "otel.exporter.otlp.endpoint", "https://localhost:" + otlpServer.getAddress().getPort());
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("direct-http-token", null))
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "direct-http-proj", creds, config);
      try {
        exportSingleSpanAndFlush(otel, "direct-http-tls-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(otel);
      }
      assertEquals(1, receivedSpans.get(), "Expected direct TLS HTTP export using TrustStore");
    } finally {
      otlpServer.stop(0);
    }
  }

  @Test
  public void testGetOpenTelemetry_appliesCustomTrustStoreWithoutProxyOverGrpc() throws Exception {
    AtomicInteger receivedGrpcExports = new AtomicInteger(0);
    AtomicReference<String> receivedAuthHeader = new AtomicReference<>();
    Metadata.Key<String> authKey =
        Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);
    ServerInterceptor authInterceptor =
        new ServerInterceptor() {
          @Override
          public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
              ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
            receivedAuthHeader.set(headers.get(authKey));
            return next.startCall(call, headers);
          }
        };

    Server grpcServer =
        startLocalhostTlsGrpcServer(
            "opentelemetry.proto.collector.trace.v1.TraceService",
            "opentelemetry.proto.collector.trace.v1.TraceService/Export",
            bytes -> bytes,
            bytes -> bytes,
            req -> {
              receivedGrpcExports.incrementAndGet();
              return new byte[0];
            },
            authInterceptor);

    try {
      System.setProperty("otel.exporter.otlp.protocol", "grpc");
      System.setProperty(
          "otel.exporter.otlp.endpoint", "https://localhost:" + grpcServer.getPort());
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("direct-grpc-token", null))
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .build();

      OpenTelemetry otel =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "direct-grpc-proj", creds, config);
      try {
        exportSingleSpanAndFlush(otel, "direct-grpc-tls-span");
      } finally {
        BigQueryJdbcOpenTelemetry.releaseSdk(otel);
      }

      assertEquals(
          1, receivedGrpcExports.get(), "Expected direct TLS gRPC export using TrustStore");
      assertEquals("Bearer direct-grpc-token", receivedAuthHeader.get());
    } finally {
      grpcServer.shutdownNow();
    }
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
  public void testCreateGcpLogWriter_usesConfiguredTransportChannelProvider() throws Exception {
    AtomicInteger receivedWriteRequests = new AtomicInteger(0);
    AtomicReference<WriteLogEntriesRequest> capturedRequest = new AtomicReference<>();
    AtomicReference<String> receivedGrpcAuthHeader = new AtomicReference<>();
    AtomicReference<String> receivedCustomHeader = new AtomicReference<>();
    Metadata.Key<String> authMetadataKey =
        Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);
    Metadata.Key<String> customMetadataKey =
        Metadata.Key.of("x-driver-test", Metadata.ASCII_STRING_MARSHALLER);
    ServerInterceptor headerCapturingInterceptor =
        new ServerInterceptor() {
          @Override
          public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
              ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
            receivedGrpcAuthHeader.set(headers.get(authMetadataKey));
            receivedCustomHeader.set(headers.get(customMetadataKey));
            return next.startCall(call, headers);
          }
        };

    Server grpcServer =
        startLocalhostTlsGrpcServer(
            "google.logging.v2.LoggingServiceV2",
            "google.logging.v2.LoggingServiceV2/WriteLogEntries",
            bytes -> {
              try {
                return WriteLogEntriesRequest.parseFrom(bytes);
              } catch (IOException e) {
                throw new RuntimeException(e);
              }
            },
            WriteLogEntriesResponse::toByteArray,
            request -> {
              capturedRequest.set(request);
              receivedWriteRequests.incrementAndGet();
              return WriteLogEntriesResponse.getDefaultInstance();
            },
            headerCapturingInterceptor);

    String expectedBasicAuth = basicAuthHeader("log-proxy-user", "log-proxy-pass");
    AtomicInteger proxyAuthCount = new AtomicInteger(0);

    try (ServerSocket proxyServer = new ServerSocket(0, 4, InetAddress.getLoopbackAddress())) {
      startConnectProxyThread(proxyServer, expectedBasicAuth, grpcServer.getPort(), proxyAuthCount);

      Map<String, String> proxyProps =
          proxyProperties(proxyServer.getLocalPort(), "log-proxy-user", "log-proxy-pass");
      String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");
      TransportChannelProvider baseProvider =
          BigQueryJdbcProxyUtility.getTransportChannelProvider(
              proxyProps, trustStorePath, "changeit", "JKS", null, "LoggingTest");
      TransportChannelProvider localhostEndpointProvider =
          ((InstantiatingGrpcChannelProvider) baseProvider)
              .toBuilder().setEndpoint("localhost:" + grpcServer.getPort()).build();

      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("logging-token", null))
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .build();
      TelemetryTransportConfig transportConfig =
          TelemetryTransportConfig.builder()
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .setProxyProperties(proxyProps)
              .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
              .setTransportChannelProvider(localhostEndpointProvider)
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(
              null,
              "logging-project",
              creds,
              FixedHeaderProvider.create("x-driver-test", "header-ok"),
              transportConfig,
              BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
              5_000L)) {
        assertThat(writer.getLoggingClient().getSettings().getUniverseDomain())
            .isEqualTo(CUSTOM_UNIVERSE);
        writer.write(
            "test-log",
            LogSeverity.INFO,
            Instant.ofEpochSecond(1700000000L, 123000000),
            "test-log-message",
            "0123456789abcdef0123456789abcdef",
            "0123456789abcdef",
            "conn-123");
        writer.flush();
      }

      assertTrue(proxyAuthCount.get() >= 1, "Expected authenticated proxy tunnel for Logging gRPC");
      assertEquals(1, receivedWriteRequests.get(), "Expected Logging RPC over configured channel");
      assertEquals("Bearer logging-token", receivedGrpcAuthHeader.get());
      assertEquals("header-ok", receivedCustomHeader.get());

      WriteLogEntriesRequest sent = capturedRequest.get();
      assertTrue(sent.getPartialSuccess());
      assertEquals(1, sent.getEntriesCount());
      LogEntry entry = sent.getEntries(0);
      assertEquals("projects/logging-project/logs/test-log", entry.getLogName());
      assertFalse(entry.getResource().getType().isEmpty());
      assertEquals("logging-project", entry.getResource().getLabelsMap().get("project_id"));
      assertEquals(LogSeverity.INFO, entry.getSeverity());
      assertEquals("test-log-message", entry.getTextPayload());
      assertEquals(
          "projects/logging-project/traces/0123456789abcdef0123456789abcdef", entry.getTrace());
      assertEquals("0123456789abcdef", entry.getSpanId());
      assertEquals("conn-123", entry.getLabelsMap().get("jdbc.connection_id"));
    } finally {
      grpcServer.shutdownNow();
    }
  }

  @Test
  public void testCreateGcpLogWriter_targetsUniverseDomainEndpointWithoutOverride()
      throws Exception {
    try (CapturingConnectProxy proxy = new CapturingConnectProxy()) {
      Map<String, String> proxyProps = proxyProperties(proxy.getPort(), null, null);
      TransportChannelProvider provider =
          BigQueryJdbcProxyUtility.getTransportChannelProvider(
              proxyProps, null, null, null, null, "UniverseEndpointTest");
      GoogleCredentials creds =
          GoogleCredentials.newBuilder()
              .setAccessToken(new AccessToken("logging-token", null))
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .build();
      TelemetryTransportConfig config =
          TelemetryTransportConfig.builder()
              .setUniverseDomain(CUSTOM_UNIVERSE)
              .setProxyProperties(proxyProps)
              .setTransportChannelProvider(provider)
              .build();

      try (GcpLogWriter writer =
          GcpLogWriter.create(
              null,
              "logging-project",
              creds,
              null,
              config,
              BigQueryJdbcOpenTelemetryTest::testMonitoredResource,
              200L)) {
        writer.write(
            "test-log", LogSeverity.INFO, Instant.now(), "universe-check", null, null, "conn-u");
        assertEquals("logging." + CUSTOM_UNIVERSE + ":443", proxy.awaitTarget());
      }
    }
  }

  @Test
  public void testSdkCacheKey_differentiatesUniverseProxyTrustStoreAndOAuthOverride()
      throws Exception {
    ServiceAccountCredentials saDefault =
        buildServiceAccountCredentials("sa@test.iam.gserviceaccount.com", null);
    ServiceAccountCredentials saCustom =
        buildServiceAccountCredentials("sa@test.iam.gserviceaccount.com", CUSTOM_UNIVERSE);

    OpenTelemetry otelDefault =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", saDefault, EMPTY_TRANSPORT);
    OpenTelemetry otelCustomUniverse =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "proj",
            saCustom,
            TelemetryTransportConfig.builder().setUniverseDomain(CUSTOM_UNIVERSE).build());
    assertThat(otelCustomUniverse).isNotSameInstanceAs(otelDefault);

    String trustStore1 = TestUtilities.getTestResourcePath("localhost-truststore.jks");
    String trustStore2 = TestUtilities.getTestResourcePath("test_truststore_nopass.jks");
    OpenTelemetry otelProxy1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "proj",
            saDefault,
            TelemetryTransportConfig.builder()
                .setProxyProperties(proxyProperties(3128, null, null))
                .setSslTrustStore(trustStore1, "changeit", "JKS", null)
                .build());
    OpenTelemetry otelProxy2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "proj",
            saDefault,
            TelemetryTransportConfig.builder()
                .setProxyProperties(proxyProperties(3129, null, null))
                .setSslTrustStore(trustStore1, "changeit", "JKS", null)
                .build());
    OpenTelemetry otelOtherTrustStore =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "proj",
            saDefault,
            TelemetryTransportConfig.builder()
                .setProxyProperties(proxyProperties(3128, null, null))
                .setSslTrustStore(trustStore2, null, "JKS", null)
                .build());
    assertThat(otelProxy1).isNotSameInstanceAs(otelDefault);
    assertThat(otelProxy1).isNotSameInstanceAs(otelProxy2);
    assertThat(otelOtherTrustStore).isNotSameInstanceAs(otelProxy1);

    Map<String, String> oauthOverride =
        Collections.singletonMap(
            BigQueryJdbcUrlUtility.OAUTH2_TOKEN_URI_PROPERTY_NAME,
            "https://oauth2.custom.internal/token");
    OpenTelemetry otelOauthOverride =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false,
            true,
            false,
            null,
            null,
            "proj",
            saDefault,
            TelemetryTransportConfig.builder().setOverrideProperties(oauthOverride).build());
    assertThat(otelOauthOverride).isNotSameInstanceAs(otelDefault);
  }

  @Test
  public void testSdkCacheKey_isolatesAndSharesCredentialsWithoutStoringPlaintext(
      @TempDir Path tempDir) throws Exception {
    ServiceAccountCredentials sa1 =
        buildServiceAccountCredentials("sa1@test.iam.gserviceaccount.com", null);
    ServiceAccountCredentials sa1Copy =
        buildServiceAccountCredentials("sa1@test.iam.gserviceaccount.com", null);
    ServiceAccountCredentials sa2 =
        buildServiceAccountCredentials("sa2@test.iam.gserviceaccount.com", null);
    ServiceAccountCredentials sa1DefaultScope =
        sa1.toBuilder()
            .setScopes(
                Collections.emptyList(),
                Collections.singletonList("https://www.googleapis.com/auth/bigquery"))
            .build();

    OpenTelemetry otelSa1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", sa1, EMPTY_TRANSPORT);
    OpenTelemetry otelSa1Copy =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", sa1Copy, EMPTY_TRANSPORT);
    OpenTelemetry otelSa2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", sa2, EMPTY_TRANSPORT);
    OpenTelemetry otelSa1DefaultScope =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", sa1DefaultScope, EMPTY_TRANSPORT);
    assertThat(otelSa1).isSameInstanceAs(otelSa1Copy);
    assertThat(otelSa1).isNotSameInstanceAs(otelSa2);
    assertThat(otelSa1).isNotSameInstanceAs(otelSa1DefaultScope);

    // UserCredentials with refresh token share across access-token refreshes.
    UserCredentials ucBeforeRefresh =
        UserCredentials.newBuilder()
            .setClientId("client-id")
            .setClientSecret("super-secret-client-secret")
            .setRefreshToken("super-secret-refresh-token")
            .setAccessToken(
                new AccessToken("token-v1", new Date(System.currentTimeMillis() + 60_000)))
            .build();
    UserCredentials ucAfterRefresh =
        UserCredentials.newBuilder()
            .setClientId("client-id")
            .setClientSecret("super-secret-client-secret")
            .setRefreshToken("super-secret-refresh-token")
            .setAccessToken(
                new AccessToken("token-v2", new Date(System.currentTimeMillis() + 120_000)))
            .build();
    OpenTelemetry otelUc1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", ucBeforeRefresh, EMPTY_TRANSPORT);
    OpenTelemetry otelUc2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", ucAfterRefresh, EMPTY_TRANSPORT);
    assertThat(otelUc1).isSameInstanceAs(otelUc2);

    // gcpTelemetryCredentials file path: content change produces distinct cache key.
    Path credFile = tempDir.resolve("sa.json");
    Files.write(
        credFile,
        buildServiceAccountJson("file1@test.iam.gserviceaccount.com", null)
            .toString()
            .getBytes(StandardCharsets.UTF_8));
    OpenTelemetry otelFile1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, credFile.toString(), "proj", null, EMPTY_TRANSPORT);
    Files.write(
        credFile,
        buildServiceAccountJson("file2@test.iam.gserviceaccount.com", null)
            .toString()
            .getBytes(StandardCharsets.UTF_8));
    OpenTelemetry otelFile2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, credFile.toString(), "proj", null, EMPTY_TRANSPORT);
    assertThat(otelFile1).isNotSameInstanceAs(otelFile2);

    // Unreadable credential path (directory) still computes key cleanly and fails in resolver.
    Path unreadableDir = Files.createDirectory(tempDir.resolve("unreadable-cred-dir"));
    assertThrows(
        BigQueryJdbcRuntimeException.class,
        () ->
            BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                false, true, false, null, unreadableDir.toString(), "proj", null, EMPTY_TRANSPORT));

    // Recursively inspect TelemetrySdkCacheKey and nested CredentialIdentity fields:
    // verify zero plaintext secrets are retained anywhere.
    for (TelemetrySdkCacheKey key : BigQueryJdbcOpenTelemetry.getSdkCacheKeysForTest()) {
      assertNoPlaintextSecrets(
          key,
          Arrays.asList(
              "BEGIN PRIVATE KEY",
              "super-secret-client-secret",
              "super-secret-refresh-token",
              "changeit"));
    }
  }

  private static void assertNoPlaintextSecrets(Object obj, List<String> forbidden)
      throws IllegalAccessException {
    for (Field field : obj.getClass().getDeclaredFields()) {
      field.setAccessible(true);
      Object val = field.get(obj);
      if (val instanceof String) {
        String str = (String) val;
        for (String secret : forbidden) {
          assertFalse(str.contains(secret), "Plaintext secret found in " + field.getName());
        }
      } else if (val instanceof TelemetrySdkCacheKey.CredentialIdentity) {
        assertNoPlaintextSecrets(val, forbidden);
      }
    }
  }

  @Test
  public void testSdkCacheKey_sharesImpersonatedAndAdcExternalCredentialsAcrossConnections() {
    ServiceAccountCredentials sa =
        buildServiceAccountCredentials("source@test.iam.gserviceaccount.com", null);
    List<String> delegatesAB =
        Arrays.asList(
            "delegateA@test.iam.gserviceaccount.com", "delegateB@test.iam.gserviceaccount.com");
    List<String> delegatesBA =
        Arrays.asList(
            "delegateB@test.iam.gserviceaccount.com", "delegateA@test.iam.gserviceaccount.com");
    List<String> bqScope = Collections.singletonList("https://www.googleapis.com/auth/bigquery");
    List<String> bqAndDriveScopes =
        Arrays.asList(
            "https://www.googleapis.com/auth/bigquery", "https://www.googleapis.com/auth/drive");

    // Identical ImpersonatedCredentials share one SDK even without JDBC impersonation properties
    // (covers ADC-originated impersonated_service_account as well as JDBC impersonation).
    ImpersonatedCredentials imp1a =
        ImpersonatedCredentials.newBuilder()
            .setSourceCredentials(sa)
            .setTargetPrincipal("target1@test.iam.gserviceaccount.com")
            .setDelegates(delegatesAB)
            .setScopes(bqScope)
            .setLifetime(3600)
            .setIamEndpointOverride(
                "https://iamcredentials.custom.internal/v1/projects/-/serviceAccounts/target1:generateAccessToken")
            .build();
    ImpersonatedCredentials imp1b =
        ImpersonatedCredentials.newBuilder()
            .setSourceCredentials(
                buildServiceAccountCredentials("source@test.iam.gserviceaccount.com", null))
            .setTargetPrincipal("target1@test.iam.gserviceaccount.com")
            .setDelegates(delegatesAB)
            .setScopes(bqScope)
            .setLifetime(3600)
            .setIamEndpointOverride(
                "https://iamcredentials.custom.internal/v1/projects/-/serviceAccounts/target1:generateAccessToken")
            .build();
    ImpersonatedCredentials impDiffTarget =
        imp1a.toBuilder().setTargetPrincipal("target2@test.iam.gserviceaccount.com").build();
    ImpersonatedCredentials impDiffDelegateOrder =
        imp1a.toBuilder().setDelegates(delegatesBA).build();
    ImpersonatedCredentials impDiffScopes = imp1a.toBuilder().setScopes(bqAndDriveScopes).build();
    ImpersonatedCredentials impDiffLifetime = imp1a.toBuilder().setLifetime(1800).build();
    ImpersonatedCredentials impDiffIamEndpoint =
        imp1a.toBuilder().setIamEndpointOverride(null).build();

    OpenTelemetry otelImp1a =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", imp1a, EMPTY_TRANSPORT);
    OpenTelemetry otelImp1b =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", imp1b, EMPTY_TRANSPORT);
    assertThat(otelImp1a).isSameInstanceAs(otelImp1b);
    for (ImpersonatedCredentials variant :
        Arrays.asList(
            impDiffTarget,
            impDiffDelegateOrder,
            impDiffScopes,
            impDiffLifetime,
            impDiffIamEndpoint)) {
      OpenTelemetry otelVariant =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proj", variant, EMPTY_TRANSPORT);
      assertThat(otelImp1a).isNotSameInstanceAs(otelVariant);
    }

    // Nested ImpersonatedCredentials hash each layer's own fields accurately.
    ImpersonatedCredentials nestedA1 =
        ImpersonatedCredentials.create(
            imp1a, "outer@test.iam.gserviceaccount.com", null, bqScope, 3600);
    ImpersonatedCredentials nestedA2 =
        ImpersonatedCredentials.create(
            imp1b, "outer@test.iam.gserviceaccount.com", null, bqScope, 3600);
    ImpersonatedCredentials nestedDiffInner =
        ImpersonatedCredentials.create(
            impDiffLifetime, "outer@test.iam.gserviceaccount.com", null, bqScope, 3600);
    OpenTelemetry otelNestedA1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", nestedA1, EMPTY_TRANSPORT);
    OpenTelemetry otelNestedA2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", nestedA2, EMPTY_TRANSPORT);
    OpenTelemetry otelNestedDiffInner =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", nestedDiffInner, EMPTY_TRANSPORT);
    assertThat(otelNestedA1).isSameInstanceAs(otelNestedA2);
    assertThat(otelNestedA1).isNotSameInstanceAs(otelNestedDiffInner);

    // Direct ExternalAccountCredentials without ADC flag use reference identity.
    IdentityPoolCredentials eac1 = buildIdentityPoolCredentials("/tmp/tenant-a-token.jwt");
    IdentityPoolCredentials eac2 = buildIdentityPoolCredentials("/tmp/tenant-b-token.jwt");
    OpenTelemetry otelEac1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", eac1, EMPTY_TRANSPORT);
    OpenTelemetry otelEac1Same =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", eac1, EMPTY_TRANSPORT);
    OpenTelemetry otelEac2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", eac2, EMPTY_TRANSPORT);
    assertThat(otelEac1).isSameInstanceAs(otelEac1Same);
    assertThat(otelEac1).isNotSameInstanceAs(otelEac2);

    // ImpersonatedCredentials wrapping a non-digest source falls back to reference identity.
    ImpersonatedCredentials impRef1 =
        ImpersonatedCredentials.create(
            eac1, "outer@test.iam.gserviceaccount.com", null, bqScope, 3600);
    ImpersonatedCredentials impRef2 =
        ImpersonatedCredentials.create(
            eac2, "outer@test.iam.gserviceaccount.com", null, bqScope, 3600);
    OpenTelemetry otelImpRef1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", impRef1, EMPTY_TRANSPORT);
    OpenTelemetry otelImpRef1Same =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", impRef1, EMPTY_TRANSPORT);
    OpenTelemetry otelImpRef2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", impRef2, EMPTY_TRANSPORT);
    assertThat(otelImpRef1).isSameInstanceAs(otelImpRef1Same);
    assertThat(otelImpRef1).isNotSameInstanceAs(otelImpRef2);

    // ADC ExternalAccountCredentials created via createScoped share one SDK across copies
    // with identical scopes and isolate different scopes.
    TelemetryTransportConfig adcConfig =
        TelemetryTransportConfig.builder().setApplicationDefaultCredentials(true).build();
    IdentityPoolCredentials baseAdc = buildIdentityPoolCredentials("/tmp/shared-adc.jwt");
    GoogleCredentials adcDriveCopy1 = baseAdc.createScoped(bqAndDriveScopes);
    GoogleCredentials adcDriveCopy2 = baseAdc.createScoped(bqAndDriveScopes);
    GoogleCredentials adcBqOnly = baseAdc.createScoped(bqScope);
    assertThat(adcDriveCopy1).isNotSameInstanceAs(adcDriveCopy2);

    OpenTelemetry otelAdc1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", adcDriveCopy1, adcConfig);
    OpenTelemetry otelAdc2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", adcDriveCopy2, adcConfig);
    OpenTelemetry otelAdcBqOnly =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, true, false, null, null, "proj", adcBqOnly, adcConfig);
    assertThat(otelAdc1).isSameInstanceAs(otelAdc2);
    assertThat(otelAdc1).isNotSameInstanceAs(otelAdcBqOnly);
  }

  @Test
  public void testSdkCacheKey_logOnlySharesAcrossTransportAndCredentials() throws Exception {
    ServiceAccountCredentials sa1 =
        buildServiceAccountCredentials("log1@test.iam.gserviceaccount.com", null);
    ServiceAccountCredentials sa2 =
        buildServiceAccountCredentials("log2@test.iam.gserviceaccount.com", CUSTOM_UNIVERSE);
    String trustStorePath = TestUtilities.getTestResourcePath("localhost-truststore.jks");

    TelemetryTransportConfig configA =
        TelemetryTransportConfig.builder()
            .setProxyProperties(proxyProperties(3128, "u1", "p1"))
            .setSslTrustStore(trustStorePath, "changeit", "JKS", null)
            .build();
    TelemetryTransportConfig configB =
        TelemetryTransportConfig.builder()
            .setUniverseDomain(CUSTOM_UNIVERSE)
            .setProxyProperties(proxyProperties(3129, "u2", "p2"))
            .build();

    OpenTelemetry logOnly1 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "proj", sa1, configA);
    OpenTelemetry logOnly2 =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "proj", sa2, configB);
    OpenTelemetry logOnlyOtherProject =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "other-proj", sa1, configA);

    assertThat(logOnly1).isSameInstanceAs(logOnly2);
    assertThat(logOnly1).isNotSameInstanceAs(logOnlyOtherProject);
  }

  @Test
  public void testReleaseSdk_andShutdownAllSdks_closeDriverSdksWithoutClosingCustomSdk()
      throws Exception {
    // Point the OTLP exporter at a local loopback server so flush-on-close never hits external
    // networks while exercising the real SdkTracerProvider shutdown lifecycle.
    HttpServer localOtlpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    localOtlpServer.createContext(
        "/v1/traces",
        exchange -> {
          ByteStreams.toByteArray(exchange.getRequestBody());
          exchange.sendResponseHeaders(200, 0);
          exchange.close();
        });
    localOtlpServer.start();
    try {
      System.setProperty("otel.exporter.otlp.protocol", "http/protobuf");
      System.setProperty(
          "otel.exporter.otlp.endpoint",
          "http://127.0.0.1:" + localOtlpServer.getAddress().getPort());
      ServiceAccountCredentials sa =
          buildServiceAccountCredentials("close@test.iam.gserviceaccount.com", null);
      OpenTelemetry driverOtel1 =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proj-close", sa, EMPTY_TRANSPORT);
      OpenTelemetry driverOtel2 =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proj-close", sa, EMPTY_TRANSPORT);
      assertThat(driverOtel1).isSameInstanceAs(driverOtel2);
      assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());

      // Releasing first reference keeps SDK cached and active.
      BigQueryJdbcOpenTelemetry.releaseSdk(driverOtel1);
      assertEquals(1, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
      Span activeSpan =
          BigQueryJdbcOpenTelemetry.getTracer(driverOtel1).spanBuilder("still-open").startSpan();
      assertTrue(activeSpan.getSpanContext().isValid());
      activeSpan.end();

      // Releasing final reference evicts SDK from cache and shuts down its tracer provider.
      BigQueryJdbcOpenTelemetry.releaseSdk(driverOtel2);
      assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
      Span afterCloseSpan =
          BigQueryJdbcOpenTelemetry.getTracer(driverOtel1).spanBuilder("after-close").startSpan();
      assertFalse(
          afterCloseSpan.getSpanContext().isValid(),
          "Driver-created OpenTelemetrySdk must be shut down after final releaseSdk");
      afterCloseSpan.end();

      // shutdownAllSdks drains multiple cached SDKs concurrently and empties the cache.
      OpenTelemetry sdkA =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proj-shutdown-a", sa, EMPTY_TRANSPORT);
      OpenTelemetry sdkB =
          BigQueryJdbcOpenTelemetry.getOpenTelemetry(
              false, true, false, null, null, "proj-shutdown-b", sa, EMPTY_TRANSPORT);
      assertEquals(2, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
      BigQueryJdbcOpenTelemetry.shutdownAllSdks();
      assertEquals(0, BigQueryJdbcOpenTelemetry.getSdkCacheSizeForTest());
      Span afterHookA =
          BigQueryJdbcOpenTelemetry.getTracer(sdkA).spanBuilder("after-hook-a").startSpan();
      Span afterHookB =
          BigQueryJdbcOpenTelemetry.getTracer(sdkB).spanBuilder("after-hook-b").startSpan();
      assertFalse(afterHookA.getSpanContext().isValid());
      assertFalse(afterHookB.getSpanContext().isValid());
      afterHookA.end();
      afterHookB.end();
    } finally {
      localOtlpServer.stop(0);
    }

    // Caller-supplied OpenTelemetrySdk must never be closed by releaseSdk.
    AtomicInteger customProcessorShutdownCount = new AtomicInteger(0);
    SpanProcessor trackingProcessor =
        new SpanProcessor() {
          @Override
          public void onStart(Context parentContext, ReadWriteSpan span) {}

          @Override
          public boolean isStartRequired() {
            return false;
          }

          @Override
          public void onEnd(ReadableSpan span) {}

          @Override
          public boolean isEndRequired() {
            return false;
          }

          @Override
          public CompletableResultCode shutdown() {
            customProcessorShutdownCount.incrementAndGet();
            return CompletableResultCode.ofSuccess();
          }
        };
    OpenTelemetrySdk customSdk =
        OpenTelemetrySdk.builder()
            .setTracerProvider(
                SdkTracerProvider.builder().addSpanProcessor(trackingProcessor).build())
            .build();
    try {
      BigQueryJdbcOpenTelemetry.releaseSdk(customSdk);
      assertEquals(
          0,
          customProcessorShutdownCount.get(),
          "releaseSdk must not shut down caller-supplied OpenTelemetrySdk");
      Span customSpan =
          BigQueryJdbcOpenTelemetry.getTracer(customSdk)
              .spanBuilder("custom-still-open")
              .startSpan();
      assertTrue(customSpan.getSpanContext().isValid());
      customSpan.end();
    } finally {
      customSdk.close();
    }
    assertEquals(1, customProcessorShutdownCount.get());
  }

  private static void handleConnectTunnel(
      Socket clientSocket, String expectedBasicAuth, int targetPort, AtomicInteger proxyAuthCount) {
    Thread tunnelThread =
        new Thread(
            () -> {
              try (Socket client = clientSocket) {
                BufferedReader reader =
                    new BufferedReader(
                        new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
                OutputStream clientOut = client.getOutputStream();

                boolean authenticated = false;
                while (true) {
                  String requestLine = reader.readLine();
                  if (requestLine == null) {
                    return;
                  }
                  String proxyAuth = null;
                  String line;
                  while ((line = reader.readLine()) != null && !line.isEmpty()) {
                    if (line.regionMatches(true, 0, "Proxy-Authorization:", 0, 20)) {
                      proxyAuth = line.substring(20).trim();
                    }
                  }
                  if (expectedBasicAuth == null || expectedBasicAuth.equals(proxyAuth)) {
                    authenticated = true;
                    break;
                  }
                  clientOut.write(
                      ("HTTP/1.1 407 Proxy Authentication Required\r\n"
                              + "Proxy-Authenticate: Basic realm=\"test\"\r\n"
                              + "Content-Length: 0\r\n\r\n")
                          .getBytes(StandardCharsets.US_ASCII));
                  clientOut.flush();
                }

                if (!authenticated) {
                  return;
                }
                proxyAuthCount.incrementAndGet();
                try (Socket upstream = new Socket("127.0.0.1", targetPort)) {
                  clientOut.write(
                      "HTTP/1.1 200 Connection Established\r\n\r\n"
                          .getBytes(StandardCharsets.US_ASCII));
                  clientOut.flush();

                  Thread c2u = new Thread(() -> pipeQuietly(client, upstream), "test-proxy-c2u");
                  c2u.setDaemon(true);
                  c2u.start();
                  pipeQuietly(upstream, client);
                  c2u.join(2000);
                }
              } catch (Exception ignored) {
                // Tunnel closed
              }
            });
    tunnelThread.setDaemon(true);
    tunnelThread.start();
  }

  private static void pipeQuietly(Socket from, Socket to) {
    try {
      InputStream in = from.getInputStream();
      OutputStream out = to.getOutputStream();
      byte[] buf = new byte[4096];
      int read;
      while ((read = in.read(buf)) != -1) {
        out.write(buf, 0, read);
        out.flush();
      }
      to.shutdownOutput();
    } catch (IOException ignored) {
      // Expected on close
    }
  }
}

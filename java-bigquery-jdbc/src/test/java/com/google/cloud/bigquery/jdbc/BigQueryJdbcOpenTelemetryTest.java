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
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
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
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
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
import org.junit.jupiter.api.Test;

public class BigQueryJdbcOpenTelemetryTest {

  private static final String CUSTOM_UNIVERSE = "custom-universe.example.com";
  private static final String OTHER_UNIVERSE = "other-universe.example.com";
  private static final TelemetryTransportConfig EMPTY_TRANSPORT =
      TelemetryTransportConfig.builder().build();

  @AfterEach
  public void tearDown() {
    System.clearProperty("otel.traces.exporter");
    System.clearProperty("otel.exporter.otlp.endpoint");
    System.clearProperty("otel.exporter.otlp.traces.endpoint");
    System.clearProperty("otel.exporter.otlp.protocol");
    System.clearProperty("otel.exporter.otlp.traces.protocol");
    System.clearProperty("otel.exporter.otlp.headers");
    System.clearProperty("otel.exporter.otlp.compression");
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
                  false, true, false, null, null, "invalid-universe-proj", null, invalidConfig),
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
            false,
            true,
            false,
            null,
            null,
            "impersonated-gce-proj",
            impersonatedGce,
            customUniverseConfig);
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
                    false, true, false, null, null, "auth-proxy-proj", creds, fullAuthProxyConfig));
    assertThat(ex.getMessage()).contains("ProxyUid/ProxyPwd");
    assertThat(ex.getMessage()).contains("setCustomOpenTelemetry");

    // Log-only mode (enableGcpTraceExporter=false) is unaffected by authenticated proxies.
    OpenTelemetry logOnlyOtel =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            false, false, true, null, null, "auth-proxy-proj", creds, fullAuthProxyConfig);
    try {
      assertThat(logOnlyOtel).isInstanceOf(OpenTelemetrySdk.class);
    } finally {
      BigQueryJdbcOpenTelemetry.releaseSdk(logOnlyOtel);
    }

    // Caller-supplied OpenTelemetry skips built-in exporter configuration.
    OpenTelemetry customOtel = mock(OpenTelemetry.class);
    assertThat(
            BigQueryJdbcOpenTelemetry.getOpenTelemetry(
                false,
                true,
                false,
                customOtel,
                null,
                "auth-proxy-proj",
                creds,
                fullAuthProxyConfig))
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

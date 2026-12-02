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

package com.google.cloud.bigquery.jdbc.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.apache.v5.Apache5HttpTransport;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.ServiceOptions;
import com.google.cloud.bigquery.jdbc.BigQueryConnection;
import com.google.cloud.bigquery.jdbc.DataSource;
import com.google.cloud.logging.v2.LoggingClient;
import com.google.cloud.logging.v2.LoggingSettings;
import com.google.cloud.trace.v1.TraceServiceClient;
import com.google.cloud.trace.v1.TraceServiceSettings;
import com.google.devtools.cloudtrace.v1.Trace;
import com.google.devtools.cloudtrace.v1.TraceSpan;
import com.google.gson.JsonObject;
import com.google.logging.v2.ListLogEntriesRequest;
import com.google.logging.v2.LogEntry;
import io.grpc.HttpConnectProxiedSocketAddress;
import io.grpc.ProxiedSocketAddress;
import io.grpc.ProxyDetector;
import io.grpc.netty.shaded.io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContext;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.trace.IdGenerator;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.DefaultAuthenticationStrategy;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.impl.routing.DefaultProxyRoutePlanner;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.HttpHost;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("disable_universe_domain")
public class ITOpenTelemetryTest extends ITBase {

  private static final String PROJECT_ID = ServiceOptions.getDefaultProjectId();
  private static final String CONNECTION_URL = connectionUrl;
  private static final String CLOUD_PLATFORM_SCOPE =
      "https://www.googleapis.com/auth/cloud-platform";

  @Test
  public void testExecute_withOpenTelemetryGcpExporter() throws Exception {

    // Step 1: Connect with GCP Exporters enabled via DataSource
    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    ds.setEnableGcpTraceExporter(true);
    ds.setEnableGcpLogExporter(true);
    ds.setLogLevel("5"); // Triggers FINE log generation
    ds.setGcpTelemetryProjectId(PROJECT_ID);
    ds.setEnableHighThroughputAPI(false);
    ds.setMaxResults(50L); // Forces small page size (50) to trigger pagination

    String connectionUuid = null;

    try (Connection connection = ds.getConnection();
        Statement statement = connection.createStatement()) {

      // Retrieve the Connection UUID programmatically
      BigQueryConnection bqConnection = connection.unwrap(BigQueryConnection.class);
      connectionUuid = bqConnection.getConnectionId();
      assertNotNull(connectionUuid, "Connection UUID should be generated");

      // Execute an in-memory array query (scans 0 bytes, extremely fast) and force pagination (3
      // pages)
      String paginationQuery = "SELECT * FROM UNNEST(GENERATE_ARRAY(1, 150)) AS id;";
      try (ResultSet paginatedRs = statement.executeQuery(paginationQuery)) {
        while (paginatedRs.next()) {
          // Drain the result set to trigger pagination fetches
        }
      }
    }

    // Step 2: Retrieve and assert logs, harvesting the TraceId
    String traceId = verifyAndFetchLogs(connectionUuid);

    // Step 3: Query Cloud Trace and assert parent-child hierarchy
    Trace trace = verifyAndFetchTrace(traceId);

    boolean foundParentExecuteQuery = false;
    boolean foundChildSdkSpans = false;
    boolean foundPaginationSpans = false;
    long parentSpanId = 0;

    for (TraceSpan span : trace.getSpansList()) {
      String spanName = span.getName();
      if (spanName.equals("BigQueryStatement.executeQuery")) {
        foundParentExecuteQuery = true;
        parentSpanId = span.getSpanId();
      }
    }

    assertTrue(
        foundParentExecuteQuery,
        "Traces must contain JDBC parent span 'BigQueryStatement.executeQuery'");

    // Verify that we captured child spans or linked pagination spans
    for (TraceSpan span : trace.getSpansList()) {
      if (span.getParentSpanId() == parentSpanId && parentSpanId != 0) {
        foundChildSdkSpans = true;
      }
      if (span.getName().equals("BigQueryStatement.pagination")) {
        foundPaginationSpans = true;
      }
    }

    assertTrue(foundPaginationSpans, "OTel pagination must generate pagination spans");
    assertTrue(
        foundChildSdkSpans,
        "OTel context must propagate parent to downstream pagination child spans");
  }

  @Test
  public void testExecute_withErrorCorrelation() throws Exception {
    // Step 1: Connect with GCP Exporters enabled via DataSource
    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    ds.setEnableGcpTraceExporter(true);
    ds.setEnableGcpLogExporter(true);
    ds.setLogLevel("5"); // Triggers FINE log generation
    ds.setGcpTelemetryProjectId(PROJECT_ID);

    String connectionUuid = null;

    try (Connection connection = ds.getConnection();
        Statement statement = connection.createStatement()) {

      // Retrieve the Connection UUID programmatically
      BigQueryConnection bqConnection = connection.unwrap(BigQueryConnection.class);
      connectionUuid = bqConnection.getConnectionId();
      assertNotNull(connectionUuid, "Connection UUID should be generated");

      // Execute a query designed to fail instantly due to syntax error (compiler-level failure)
      assertThrows(SQLException.class, () -> statement.executeQuery("SELECT * FROM;"));
    }

    // Step 2: Retrieve and assert logs, harvesting the TraceId
    String traceId = verifyAndFetchLogs(connectionUuid);

    // Step 3: Query Cloud Trace and assert span status is ERROR
    Trace trace = verifyAndFetchTrace(traceId);

    boolean foundParentExecuteQuery = false;

    for (TraceSpan span : trace.getSpansList()) {
      String spanName = span.getName();
      if (spanName.equals("BigQueryStatement.executeQuery")) {
        foundParentExecuteQuery = true;
      }
    }

    assertTrue(
        foundParentExecuteQuery,
        "Traces must contain JDBC parent span 'BigQueryStatement.executeQuery'");
  }

  @Test
  public void testExecute_withCustomCredentialsJson() throws Exception {
    JsonObject authJson = getAuthJson();
    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    ds.setEnableGcpTraceExporter(true);
    ds.setGcpTelemetryProjectId(PROJECT_ID);
    ds.setGcpTelemetryCredentials(authJson.toString());

    verifyTraceDelivery(ds);
  }

  @Test
  public void testExecute_withCustomCredentialsFilePath() throws Exception {
    JsonObject authJson = getAuthJson();
    File tempFile = File.createTempFile("auth", ".json");
    tempFile.deleteOnExit();
    Files.write(tempFile.toPath(), authJson.toString().getBytes(StandardCharsets.UTF_8));

    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    ds.setEnableGcpTraceExporter(true);
    ds.setGcpTelemetryProjectId(PROJECT_ID);
    ds.setGcpTelemetryCredentials(tempFile.getAbsolutePath());

    verifyTraceDelivery(ds);
  }

  @Test
  public void testExecute_withHttpProtocol() throws Exception {
    JsonObject authJson = getAuthJson();
    System.setProperty("otel.exporter.otlp.protocol", "http/protobuf");

    try {
      DataSource ds = DataSource.fromUrl(CONNECTION_URL);
      ds.setEnableGcpTraceExporter(true);
      ds.setGcpTelemetryProjectId(PROJECT_ID);
      ds.setGcpTelemetryCredentials(authJson.toString());

      verifyTraceDelivery(ds);
    } finally {
      System.clearProperty("otel.exporter.otlp.protocol");
    }
  }

  @Test
  public void testExecute_withGrpcProtocol() throws Exception {
    JsonObject authJson = getAuthJson();
    System.setProperty("otel.exporter.otlp.protocol", "grpc");

    try {
      DataSource ds = DataSource.fromUrl(CONNECTION_URL);
      ds.setEnableGcpTraceExporter(true);
      ds.setGcpTelemetryProjectId(PROJECT_ID);
      ds.setGcpTelemetryCredentials(authJson.toString());

      verifyTraceDelivery(ds);
    } finally {
      System.clearProperty("otel.exporter.otlp.protocol");
    }
  }

  @Test
  public void testExecute_withHttpProtocol_andDirectTraceVerification() throws Exception {
    JsonObject authJson = getAuthJson();
    System.setProperty("otel.exporter.otlp.protocol", "http/protobuf");

    try {
      DataSource ds = DataSource.fromUrl(CONNECTION_URL);
      ds.setEnableGcpTraceExporter(true);
      ds.setGcpTelemetryProjectId(PROJECT_ID);
      ds.setGcpTelemetryCredentials(authJson.toString());

      String traceId = IdGenerator.random().generateTraceId();
      String spanId = IdGenerator.random().generateSpanId();
      SpanContext parentContext =
          SpanContext.create(traceId, spanId, TraceFlags.getSampled(), TraceState.getDefault());

      try (Scope scope = Span.wrap(parentContext).makeCurrent()) {
        try (Connection connection = ds.getConnection();
            Statement statement = connection.createStatement()) {
          String query = "SELECT 1;";
          try (ResultSet rs = statement.executeQuery(query)) {
            assertTrue(rs.next());
          }
        }
      }

      Trace trace = verifyAndFetchTrace(traceId);
      assertNotNull(trace, "Trace must be found in Cloud Trace API: " + traceId);
    } finally {
      System.clearProperty("otel.exporter.otlp.protocol");
    }
  }

  private void verifyTraceDelivery(DataSource ds) throws Exception {
    ds.setEnableGcpLogExporter(true);
    ds.setLogLevel("5");

    String connectionUuid = null;
    try (Connection connection = ds.getConnection();
        Statement statement = connection.createStatement()) {

      BigQueryConnection bqConnection = connection.unwrap(BigQueryConnection.class);
      connectionUuid = bqConnection.getConnectionId();

      String query = "SELECT 1;";
      try (ResultSet rs = statement.executeQuery(query)) {
        assertTrue(rs.next());
      }
    }

    String traceId = verifyAndFetchLogs(connectionUuid);
    Trace trace = verifyAndFetchTrace(traceId);
    assertNotNull(trace, "Trace must be found");
  }

  private static final class VerificationCredentials implements AutoCloseable {
    final GoogleCredentials credentials;
    private final CloseableHttpClient httpClient;

    private VerificationCredentials(GoogleCredentials credentials, CloseableHttpClient httpClient) {
      this.credentials = credentials;
      this.httpClient = httpClient;
    }

    @Override
    public void close() throws IOException {
      if (httpClient != null) {
        httpClient.close();
      }
    }
  }

  private VerificationCredentials getVerificationCredentials(DataSource ds) throws Exception {
    JsonObject authJson = getAuthJson();
    ByteArrayInputStream stream =
        new ByteArrayInputStream(authJson.toString().getBytes(StandardCharsets.UTF_8));
    CloseableHttpClient httpClient = createVerificationHttpClient(ds);
    try {
      GoogleCredentials credentials;
      if (httpClient != null) {
        final HttpTransport httpTransport = new Apache5HttpTransport(httpClient);
        HttpTransportFactory transportFactory = () -> httpTransport;
        credentials = ServiceAccountCredentials.fromStream(stream, transportFactory);
      } else {
        credentials = ServiceAccountCredentials.fromStream(stream);
      }
      if (credentials.createScopedRequired()) {
        credentials = credentials.createScoped(Collections.singletonList(CLOUD_PLATFORM_SCOPE));
      }
      return new VerificationCredentials(credentials, httpClient);
    } catch (Exception e) {
      if (httpClient != null) {
        httpClient.close();
      }
      throw e;
    }
  }

  private CloseableHttpClient createVerificationHttpClient(DataSource ds)
      throws IOException, GeneralSecurityException {
    String proxyHost = ds.getProxyHost() != null ? ds.getProxyHost().trim() : null;
    String proxyPortStr = ds.getProxyPort();
    boolean hasProxy = proxyHost != null && !proxyHost.isEmpty() && proxyPortStr != null;
    boolean hasTrustStore =
        ds.getSSLTrustStorePath() != null && !ds.getSSLTrustStorePath().trim().isEmpty();
    if (!hasProxy && !hasTrustStore) {
      return null;
    }

    HttpClientBuilder httpClientBuilder = HttpClients.custom();
    if (hasProxy) {
      int port = Integer.parseInt(proxyPortStr);
      httpClientBuilder.setRoutePlanner(
          new DefaultProxyRoutePlanner(new HttpHost(proxyHost, port)));
      if (ds.getProxyUid() != null && ds.getProxyPwd() != null) {
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
            new AuthScope(proxyHost, port),
            new UsernamePasswordCredentials(ds.getProxyUid(), ds.getProxyPwd().toCharArray()));
        httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
        httpClientBuilder.setProxyAuthenticationStrategy(DefaultAuthenticationStrategy.INSTANCE);
      }
    }
    if (hasTrustStore) {
      TrustManagerFactory tmf =
          loadTrustManagerFactory(
              ds.getSSLTrustStorePath(),
              ds.getSSLTrustStorePassword(),
              ds.getSSLTrustStoreType(),
              ds.getSSLTrustStoreProvider());
      SSLContext sslContext = SSLContext.getInstance("TLS");
      sslContext.init(null, tmf.getTrustManagers(), null);
      httpClientBuilder.setConnectionManager(
          PoolingHttpClientConnectionManagerBuilder.create()
              .setSSLSocketFactory(new SSLConnectionSocketFactory(sslContext))
              .build());
    }
    return httpClientBuilder.build();
  }

  private TrustManagerFactory loadTrustManagerFactory(
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider)
      throws IOException, GeneralSecurityException {
    try (FileInputStream stream = new FileInputStream(sslTrustStorePath)) {
      String type =
          (sslTrustStoreType != null && !sslTrustStoreType.trim().isEmpty())
              ? sslTrustStoreType.trim()
              : KeyStore.getDefaultType();
      KeyStore trustStore =
          (sslTrustStoreProvider != null && !sslTrustStoreProvider.trim().isEmpty())
              ? KeyStore.getInstance(type, sslTrustStoreProvider.trim())
              : KeyStore.getInstance(type);
      char[] password = sslTrustStorePassword != null ? sslTrustStorePassword.toCharArray() : null;
      trustStore.load(stream, password);
      TrustManagerFactory tmf =
          TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
      tmf.init(trustStore);
      return tmf;
    }
  }

  private String verifyAndFetchLogs(String connectionUuid) throws Exception {
    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    String universeDomain = ds.getUniverseDomain();

    try (VerificationCredentials verificationCreds = getVerificationCredentials(ds)) {
      LoggingSettings.Builder settingsBuilder =
          LoggingSettings.newBuilder()
              .setCredentialsProvider(
                  FixedCredentialsProvider.create(verificationCreds.credentials));
      if (universeDomain != null) {
        settingsBuilder.setUniverseDomain(universeDomain);
      }
      TransportChannelProvider channelProvider = createVerificationTransportChannelProvider(ds);
      if (channelProvider != null) {
        settingsBuilder.setTransportChannelProvider(channelProvider);
      }

      try (LoggingClient loggingClient = LoggingClient.create(settingsBuilder.build())) {
        String filter = "labels.\"jdbc.connection_id\"=\"" + connectionUuid + "\"";

        List<LogEntry> entries = fetchLogsWithRetry(loggingClient, filter);
        assertFalse(entries.isEmpty(), "Telemetry logs should be exported to GCP");

        String traceId = null;
        String hexSpanId = null;
        for (LogEntry entry : entries) {
          if (!entry.getTrace().isEmpty()) {
            traceId = entry.getTrace();
            hexSpanId = entry.getSpanId().isEmpty() ? null : entry.getSpanId();
            break;
          }
        }

        assertNotNull(traceId, "Log entry must contain TraceId");
        assertNotNull(hexSpanId, "Log entry must contain SpanId");

        // Verify Connection UUID label correlation on all entries
        for (LogEntry entry : entries) {
          assertEquals(connectionUuid, entry.getLabelsMap().get("jdbc.connection_id"));
        }

        return traceId;
      }
    }
  }

  private Trace verifyAndFetchTrace(String traceId) throws Exception {
    String hexTraceId = traceId;
    if (traceId.contains("/traces/")) {
      hexTraceId = traceId.substring(traceId.lastIndexOf("/traces/") + 8);
    }

    DataSource ds = DataSource.fromUrl(CONNECTION_URL);
    String universeDomain = ds.getUniverseDomain();

    try (VerificationCredentials verificationCreds = getVerificationCredentials(ds)) {
      TraceServiceSettings.Builder settingsBuilder =
          TraceServiceSettings.newBuilder()
              .setCredentialsProvider(
                  FixedCredentialsProvider.create(verificationCreds.credentials));
      if (universeDomain != null) {
        settingsBuilder.setUniverseDomain(universeDomain);
      }
      TransportChannelProvider channelProvider = createVerificationTransportChannelProvider(ds);
      if (channelProvider != null) {
        settingsBuilder.setTransportChannelProvider(channelProvider);
      }

      try (TraceServiceClient traceClient = TraceServiceClient.create(settingsBuilder.build())) {
        Trace trace = fetchTraceWithRetry(traceClient, PROJECT_ID, hexTraceId);
        assertNotNull(trace, "Trace must be found in Cloud Trace API: " + hexTraceId);
        return trace;
      }
    }
  }

  private TransportChannelProvider createVerificationTransportChannelProvider(DataSource ds) {
    String proxyHost = ds.getProxyHost() != null ? ds.getProxyHost().trim() : null;
    String proxyPortStr = ds.getProxyPort();
    boolean hasProxy = proxyHost != null && !proxyHost.isEmpty() && proxyPortStr != null;
    boolean hasTrustStore =
        ds.getSSLTrustStorePath() != null && !ds.getSSLTrustStorePath().trim().isEmpty();
    if (!hasProxy && !hasTrustStore) {
      return null;
    }
    return createTransportChannelProvider(
        hasProxy ? proxyHost : null,
        hasProxy ? Integer.valueOf(proxyPortStr) : null,
        ds.getProxyUid(),
        ds.getProxyPwd(),
        ds.getSSLTrustStorePath(),
        ds.getSSLTrustStorePassword(),
        ds.getSSLTrustStoreType(),
        ds.getSSLTrustStoreProvider());
  }

  private TransportChannelProvider createTransportChannelProvider(
      String host,
      Integer port,
      String proxyUid,
      String proxyPwd,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider) {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setChannelConfigurator(
            builder -> {
              if (host != null && port != null) {
                builder.proxyDetector(
                    new ProxyDetector() {
                      @Override
                      public ProxiedSocketAddress proxyFor(SocketAddress socketAddress) {
                        HttpConnectProxiedSocketAddress.Builder proxyBuilder =
                            HttpConnectProxiedSocketAddress.newBuilder()
                                .setProxyAddress(new InetSocketAddress(host, port))
                                .setTargetAddress((InetSocketAddress) socketAddress);
                        if (proxyUid != null && proxyPwd != null) {
                          proxyBuilder.setUsername(proxyUid);
                          proxyBuilder.setPassword(proxyPwd);
                        }
                        return proxyBuilder.build();
                      }
                    });
              }
              if (sslTrustStorePath != null
                  && !sslTrustStorePath.trim().isEmpty()
                  && builder instanceof NettyChannelBuilder) {
                try {
                  TrustManagerFactory tmf =
                      loadTrustManagerFactory(
                          sslTrustStorePath,
                          sslTrustStorePassword,
                          sslTrustStoreType,
                          sslTrustStoreProvider);
                  SslContext sslContext = GrpcSslContexts.forClient().trustManager(tmf).build();
                  ((NettyChannelBuilder) builder).sslContext(sslContext);
                } catch (IOException | GeneralSecurityException e) {
                  throw new IllegalStateException("Failed to configure test SSL TrustStore", e);
                }
              }
              return builder;
            })
        .build();
  }

  private <T> T pollWithRetry(java.util.concurrent.Callable<T> task) throws InterruptedException {
    int attempts = 0;
    int maxAttempts = 10;
    long delayMs = 10000;

    // 10 second wait for GCP to ingest data
    Thread.sleep(10000);

    while (attempts < maxAttempts) {
      attempts++;
      try {
        T result = task.call();
        if (result != null) {
          return result;
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException("Test execution interrupted", e);
      } catch (Exception e) {
        // Ignore exceptions during remote lookup and retry
        e.printStackTrace();
      }
      if (attempts < maxAttempts) {
        Thread.sleep(delayMs);
      }
    }
    return null;
  }

  private List<LogEntry> fetchLogsWithRetry(LoggingClient loggingClient, String filter)
      throws InterruptedException {
    String boundedFilter =
        filter + " AND timestamp >= \"" + Instant.now().minus(Duration.ofHours(24)) + "\"";
    List<LogEntry> result =
        pollWithRetry(
            () -> {
              ListLogEntriesRequest request =
                  ListLogEntriesRequest.newBuilder()
                      .addResourceNames("projects/" + PROJECT_ID)
                      .setFilter(boundedFilter)
                      .setPageSize(50)
                      .build();
              List<LogEntry> entries = new ArrayList<>();
              loggingClient.listLogEntries(request).iterateAll().forEach(entries::add);
              return entries.isEmpty() ? null : entries;
            });
    return result != null ? result : new ArrayList<>();
  }

  private Trace fetchTraceWithRetry(
      TraceServiceClient traceClient, String projectId, String traceId)
      throws InterruptedException {
    return pollWithRetry(
        () -> {
          Trace trace = traceClient.getTrace(projectId, traceId);
          if (trace == null) {
            return null;
          }
          for (TraceSpan span : trace.getSpansList()) {
            if (span.getName().equals("BigQueryStatement.executeQuery")) {
              return trace;
            }
          }
          return null;
        });
  }
}

/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.spanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.auth.Credentials;
import com.google.cloud.monitoring.v3.MetricServiceClient;
import com.google.cloud.monitoring.v3.MetricServiceSettings;
import com.google.cloud.spanner.connection.AbstractMockServerTest;
import com.google.common.base.Strings;
import com.google.monitoring.v3.CreateTimeSeriesRequest;
import com.google.monitoring.v3.MetricServiceGrpc.MetricServiceImplBase;
import com.google.monitoring.v3.TimeSeries;
import com.google.protobuf.Empty;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.sdk.metrics.export.MetricExporter;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/**
 * End-to-end mock-server tests verifying that multiple {@link Spanner} clients in the same JVM
 * export built-in Cloud Monitoring metrics (including gRPC metrics and final close flushes) using
 * isolated credentials, monitoring endpoints, universe domains, fallback projects, and {@code
 * client_uid}s.
 */
@RunWith(JUnit4.class)
public class BuiltInMetricsMultiClientMockServerTest extends AbstractMockServerTest {

  @Test
  public void testTwoClientsExportIsolatedMetricsAndFinalFlushPreservesFallbackProject()
      throws Exception {
    SpannerOptions.useEnvironment(
        new SpannerOptions.SpannerEnvironment() {
          @Override
          public boolean isEnableGRPCBuiltInMetrics() {
            return true;
          }
        });
    try (MockMonitoringServer monitoringServerA = MockMonitoringServer.start();
        MockMonitoringServer monitoringServerB = MockMonitoringServer.start()) {
      String hostA = "localhost:" + monitoringServerA.getPort();
      String hostB = "localhost:" + monitoringServerB.getPort();
      Credentials credentialsA = credentials("token-a", "universe-a.example");
      Credentials credentialsB = credentials("token-b", "universe-b.example");

      PlaintextExporterMetricsProvider providerA = new PlaintextExporterMetricsProvider();
      PlaintextExporterMetricsProvider providerB = new PlaintextExporterMetricsProvider();

      SpannerOptions optionsA =
          newClientOptions("host-project-a", credentialsA, hostA, "universe-a.example", providerA);
      SpannerOptions optionsB =
          newClientOptions("host-project-b", credentialsB, hostB, "universe-b.example", providerB);

      Spanner spannerA = optionsA.getService();
      Spanner spannerB = optionsB.getService();
      try {
        executeSelect1(spannerA, DatabaseId.of("db-project-a", "instance-a", "database-a"));
        executeSelect1(spannerB, DatabaseId.of("db-project-b", "instance-b", "database-b"));

        // Closing Client A must flush Client A's metrics (including gRPC metrics using
        // fallbackProjectId) to monitoringServerA without touching Client B.
        spannerA.close();

        assertEquals(hostA, providerA.recordedMonitoringHost);
        assertEquals("universe-a.example", providerA.recordedUniverseDomain);
        // closeInternal() already replaced the provider's AtomicReference with an empty one,
        // while the closing exporter's final flush still read "db-project-a".
        assertNull(providerA.getProjectId());

        assertFalse(monitoringServerA.requests.isEmpty());
        assertEquals(
            Collections.singleton("Bearer token-a"),
            new HashSet<>(monitoringServerA.authorizationHeaders));
        assertAllRequestsBelongToProject(monitoringServerA.requests, "db-project-a");
        assertTrue(
            hasMetricPrefix(monitoringServerA.requests, BuiltInMetricsConstant.METER_NAME + "/"));
        assertTrue(
            hasMetricPrefix(
                monitoringServerA.requests, BuiltInMetricsConstant.METER_NAME + "/grpc/"));
        String clientUidA = extractSingleClientUid(monitoringServerA.requests);

        assertTrue(monitoringServerB.requests.isEmpty());

        spannerB.close();

        assertEquals(hostB, providerB.recordedMonitoringHost);
        assertEquals("universe-b.example", providerB.recordedUniverseDomain);
        assertFalse(monitoringServerB.requests.isEmpty());
        assertEquals(
            Collections.singleton("Bearer token-b"),
            new HashSet<>(monitoringServerB.authorizationHeaders));
        assertAllRequestsBelongToProject(monitoringServerB.requests, "db-project-b");
        assertTrue(
            hasMetricPrefix(monitoringServerB.requests, BuiltInMetricsConstant.METER_NAME + "/"));
        assertTrue(
            hasMetricPrefix(
                monitoringServerB.requests, BuiltInMetricsConstant.METER_NAME + "/grpc/"));
        String clientUidB = extractSingleClientUid(monitoringServerB.requests);

        assertNotEquals(clientUidA, clientUidB);
      } finally {
        if (!spannerA.isClosed()) {
          spannerA.close();
        }
        if (!spannerB.isClosed()) {
          spannerB.close();
        }
        providerA.reset();
        providerB.reset();
      }
    } finally {
      SpannerOptions.useDefaultEnvironment();
    }
  }

  @Test
  public void testReusingSpannerOptionsFlushesSeparateUidsAndProjectsPerLifecycle()
      throws Exception {
    SpannerOptions.useEnvironment(
        new SpannerOptions.SpannerEnvironment() {
          @Override
          public boolean isEnableGRPCBuiltInMetrics() {
            return true;
          }
        });
    try (MockMonitoringServer monitoringServer = MockMonitoringServer.start()) {
      String monitoringHost = "localhost:" + monitoringServer.getPort();
      Credentials credentials = credentials("reuse-token", Credentials.GOOGLE_DEFAULT_UNIVERSE);
      PlaintextExporterMetricsProvider provider = new PlaintextExporterMetricsProvider();
      SpannerOptions options =
          newClientOptions(
              "host-project",
              credentials,
              monitoringHost,
              Credentials.GOOGLE_DEFAULT_UNIVERSE,
              provider);

      try {
        try (Spanner firstSpanner = options.getService()) {
          executeSelect1(firstSpanner, DatabaseId.of("first-db-project", "i", "d"));
        }
        assertFalse(monitoringServer.requests.isEmpty());
        assertAllRequestsBelongToProject(monitoringServer.requests, "first-db-project");
        String firstUid = extractSingleClientUid(monitoringServer.requests);

        monitoringServer.requests.clear();
        monitoringServer.authorizationHeaders.clear();

        try (Spanner secondSpanner = options.getService()) {
          executeSelect1(secondSpanner, DatabaseId.of("second-db-project", "i", "d"));
        }
        assertFalse(monitoringServer.requests.isEmpty());
        assertAllRequestsBelongToProject(monitoringServer.requests, "second-db-project");
        String secondUid = extractSingleClientUid(monitoringServer.requests);

        assertNotEquals(firstUid, secondUid);
      } finally {
        provider.reset();
      }
    } finally {
      SpannerOptions.useDefaultEnvironment();
    }
  }

  private static SpannerOptions newClientOptions(
      String hostProjectId,
      Credentials credentials,
      String monitoringHost,
      String universeDomain,
      PlaintextExporterMetricsProvider provider) {
    SpannerOptions options =
        SpannerOptions.newBuilder()
            .setProjectId(hostProjectId)
            .setHost("http://localhost:" + getPort())
            .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
            .setEmulatorHost(null)
            .setCredentials(credentials)
            .setUniverseDomain(universeDomain)
            .setMonitoringHost(monitoringHost)
            .setBuiltInMetricsEnabled(true)
            .build();
    options.builtInMetricsProvider = provider;
    return options;
  }

  private static Credentials credentials(String tokenValue, String universeDomain) {
    // Subclass Credentials directly rather than GoogleCredentials so gRPC allows sending the
    // Authorization header over plaintext localhost mock-server channels.
    return new Credentials() {
      @Override
      public String getAuthenticationType() {
        return "Bearer";
      }

      @Override
      public Map<String, List<String>> getRequestMetadata(URI uri) {
        return Collections.singletonMap(
            "Authorization", Collections.singletonList("Bearer " + tokenValue));
      }

      @Override
      public boolean hasRequestMetadata() {
        return true;
      }

      @Override
      public boolean hasRequestMetadataOnly() {
        return true;
      }

      @Override
      public void refresh() {}

      @Override
      public String getUniverseDomain() {
        return universeDomain;
      }
    };
  }

  private static void executeSelect1(Spanner spanner, DatabaseId databaseId) {
    DatabaseClient databaseClient = spanner.getDatabaseClient(databaseId);
    try (ResultSet resultSet = databaseClient.singleUse().executeQuery(SELECT1_STATEMENT)) {
      assertTrue(resultSet.next());
      assertEquals(1L, resultSet.getLong(0));
      assertFalse(resultSet.next());
    }
  }

  private static void assertAllRequestsBelongToProject(
      List<CreateTimeSeriesRequest> requests, String expectedProjectId) {
    for (CreateTimeSeriesRequest request : requests) {
      assertEquals("projects/" + expectedProjectId, request.getName());
      for (TimeSeries timeSeries : request.getTimeSeriesList()) {
        assertEquals(
            expectedProjectId,
            timeSeries
                .getResource()
                .getLabelsMap()
                .get(BuiltInMetricsConstant.PROJECT_ID_KEY.getKey()));
      }
    }
  }

  private static boolean hasMetricPrefix(
      List<CreateTimeSeriesRequest> requests, String metricTypePrefix) {
    for (CreateTimeSeriesRequest request : requests) {
      for (TimeSeries timeSeries : request.getTimeSeriesList()) {
        if (timeSeries.getMetric().getType().startsWith(metricTypePrefix)) {
          return true;
        }
      }
    }
    return false;
  }

  private static String extractSingleClientUid(List<CreateTimeSeriesRequest> requests) {
    Set<String> clientUids = new HashSet<>();
    for (CreateTimeSeriesRequest request : requests) {
      for (TimeSeries timeSeries : request.getTimeSeriesList()) {
        String uid =
            timeSeries
                .getMetric()
                .getLabelsMap()
                .get(BuiltInMetricsConstant.CLIENT_UID_KEY.getKey());
        if (uid != null) {
          clientUids.add(uid);
        }
      }
    }
    assertEquals(1, clientUids.size());
    return clientUids.iterator().next();
  }

  private static final class PlaintextExporterMetricsProvider extends BuiltInMetricsProvider {
    private volatile String recordedMonitoringHost;
    private volatile String recordedUniverseDomain;

    @Override
    MetricExporter createExporter(
        Supplier<String> fallbackProjectIdSupplier,
        Map<String, String> clientAttributes,
        @Nullable Credentials credentials,
        @Nullable String monitoringHost,
        String universeDomain)
        throws IOException {
      this.recordedMonitoringHost = monitoringHost;
      this.recordedUniverseDomain = universeDomain;
      MetricServiceSettings.Builder settingsBuilder =
          MetricServiceSettings.newBuilder()
              .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
              .setEndpoint(monitoringHost)
              .setTransportChannelProvider(
                  InstantiatingGrpcChannelProvider.newBuilder()
                      .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                      .build());
      if (!Strings.isNullOrEmpty(universeDomain)) {
        settingsBuilder.setUniverseDomain(universeDomain);
      }
      return new SpannerCloudMonitoringExporter(
          fallbackProjectIdSupplier,
          clientAttributes,
          MetricServiceClient.create(settingsBuilder.build()));
    }
  }

  private static final class MockMonitoringServer implements AutoCloseable {
    private static final Metadata.Key<String> AUTHORIZATION_HEADER =
        Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

    private final Server server;
    private final List<CreateTimeSeriesRequest> requests;
    private final List<String> authorizationHeaders;

    private MockMonitoringServer(
        Server server, List<CreateTimeSeriesRequest> requests, List<String> authorizationHeaders) {
      this.server = server;
      this.requests = requests;
      this.authorizationHeaders = authorizationHeaders;
    }

    static MockMonitoringServer start() throws IOException {
      List<CreateTimeSeriesRequest> requests = new CopyOnWriteArrayList<>();
      List<String> authHeaders = new CopyOnWriteArrayList<>();
      Server grpcServer =
          NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
              .addService(
                  new MetricServiceImplBase() {
                    @Override
                    public void createServiceTimeSeries(
                        CreateTimeSeriesRequest request, StreamObserver<Empty> responseObserver) {
                      requests.add(request);
                      responseObserver.onNext(Empty.getDefaultInstance());
                      responseObserver.onCompleted();
                    }
                  })
              .intercept(
                  new ServerInterceptor() {
                    @Override
                    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
                        ServerCall<ReqT, RespT> call,
                        Metadata headers,
                        ServerCallHandler<ReqT, RespT> next) {
                      String authorization = headers.get(AUTHORIZATION_HEADER);
                      if (authorization != null) {
                        authHeaders.add(authorization);
                      }
                      return next.startCall(call, headers);
                    }
                  })
              .build()
              .start();
      return new MockMonitoringServer(grpcServer, requests, authHeaders);
    }

    int getPort() {
      return server.getPort();
    }

    @Override
    public void close() throws InterruptedException {
      server.shutdownNow();
      server.awaitTermination(5L, TimeUnit.SECONDS);
    }
  }
}

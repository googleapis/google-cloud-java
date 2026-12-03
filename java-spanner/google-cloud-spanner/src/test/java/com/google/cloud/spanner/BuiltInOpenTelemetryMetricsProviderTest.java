/*
 * Copyright 2024 Google LLC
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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.metrics.InstrumentType;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.AggregationTemporality;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.metrics.export.MetricExporter;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.annotation.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class BuiltInOpenTelemetryMetricsProviderTest {

  private static final String GCP_CHECK_TIMEOUT_PROPERTY =
      "spanner.check_is_running_on_gcp_timeout";

  private static final String VALID_GCE_RESPONSE =
      "HTTP/1.1 200 OK\r\n"
          + "Metadata-Flavor: Google\r\n"
          + "Content-Length: 10\r\n\r\n"
          + "my-project";

  private String previousGcpCheckTimeout;
  private String previousGcpMetadataUrl;

  @Before
  public void setUp() {
    previousGcpCheckTimeout = System.getProperty(GCP_CHECK_TIMEOUT_PROPERTY);
    previousGcpMetadataUrl = BuiltInMetricsProvider.gcpMetadataProjectIdUrl;
  }

  @After
  public void tearDown() {
    BuiltInMetricsProvider.gcpMetadataProjectIdUrl = previousGcpMetadataUrl;
    if (previousGcpCheckTimeout == null) {
      System.clearProperty(GCP_CHECK_TIMEOUT_PROPERTY);
    } else {
      System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, previousGcpCheckTimeout);
    }
  }

  @Test
  public void testGenerateClientHashWithSimpleUid() {
    String clientUid = "testClient";
    verifyHash(BuiltInMetricsProvider.generateClientHash(clientUid));
  }

  @Test
  public void testGenerateClientHashWithEmptyUid() {
    String clientUid = "";
    verifyHash(BuiltInMetricsProvider.generateClientHash(clientUid));
  }

  @Test
  public void testGenerateClientHashWithNullUid() {
    String clientUid = null;
    verifyHash(BuiltInMetricsProvider.generateClientHash(clientUid));
  }

  @Test
  public void testGenerateClientHashWithLongUid() {
    String clientUid = "aVeryLongUniqueClientIdentifierThatIsUnusuallyLong";
    verifyHash(BuiltInMetricsProvider.generateClientHash(clientUid));
  }

  @Test
  public void testGenerateClientHashWithSpecialCharacters() {
    String clientUid = "273d60f2-5604-42f1-b687-f5f1b975fd07@2316645@test#";
    verifyHash(BuiltInMetricsProvider.generateClientHash(clientUid));
  }

  @Test
  public void testApiTracerFactoryDoesNotSetBuiltInMetricsProject() {
    SpannerOptions options = newTestOptions();
    try {
      options.getApiTracerFactory(/* isAdminClient= */ false, /* isEmulatorEnabled= */ false);

      assertNull(options.builtInMetricsProvider.getProjectId());
    } finally {
      options.builtInMetricsProvider.reset();
    }
  }

  @Test
  public void testBuiltInOpenTelemetryDoesNotSetMetricsProject() {
    SpannerOptions options = newTestOptions();
    try {
      options.getBuiltInOpenTelemetry();

      assertNull(options.builtInMetricsProvider.getProjectId());
    } finally {
      options.builtInMetricsProvider.reset();
    }
  }

  @Test
  public void testInitializeBuiltInMetricsUsesDatabaseProject() {
    SpannerOptions options = newTestOptions();
    try {
      options.initializeBuiltInMetrics(DatabaseId.of("database-project", "i", "d"));
      options.initializeBuiltInMetrics(DatabaseId.of("other-project", "i", "d"));

      assertEquals("database-project", options.builtInMetricsProvider.getProjectId());
    } finally {
      options.builtInMetricsProvider.reset();
    }
  }

  @Test
  public void testDifferentCredentialsUseIsolatedExporters() throws Exception {
    Credentials credsA =
        OAuth2Credentials.create(new AccessToken("token-a", new Date(Long.MAX_VALUE)));
    Credentials credsB =
        OAuth2Credentials.create(new AccessToken("token-b", new Date(Long.MAX_VALUE)));
    SpannerOptions optionsA = newTestOptionsBuilder().setCredentials(credsA).build();
    SpannerOptions optionsB = newTestOptionsBuilder().setCredentials(credsB).build();
    assertNotSame(optionsA.builtInMetricsProvider, optionsB.builtInMetricsProvider);

    CapturingBuiltInMetricsProvider providerA = new CapturingBuiltInMetricsProvider();
    CapturingBuiltInMetricsProvider providerB = new CapturingBuiltInMetricsProvider();
    optionsA.builtInMetricsProvider = providerA;
    optionsB.builtInMetricsProvider = providerB;
    try {
      OpenTelemetry otelA = optionsA.getBuiltInOpenTelemetry();
      OpenTelemetry otelB = optionsB.getBuiltInOpenTelemetry();
      assertNotNull(otelA);
      assertNotNull(otelB);
      assertNotSame(otelA, otelB);

      assertEquals(1, providerA.createdExporters.size());
      assertEquals(1, providerB.createdExporters.size());
      assertSame(
          credsA,
          providerA
              .createdExporters
              .get(0)
              .getMetricServiceClient()
              .getSettings()
              .getCredentialsProvider()
              .getCredentials());
      assertSame(
          credsB,
          providerB
              .createdExporters
              .get(0)
              .getMetricServiceClient()
              .getSettings()
              .getCredentialsProvider()
              .getCredentials());
    } finally {
      providerA.reset();
      providerB.reset();
    }
  }

  @Test
  public void testDifferentMonitoringHostsUseIsolatedExporters() {
    SpannerOptions optionsA =
        newTestOptionsBuilder().setMonitoringHost("monitoring-a.example:443").build();
    SpannerOptions optionsB =
        newTestOptionsBuilder().setMonitoringHost("monitoring-b.example:443").build();
    assertNotSame(optionsA.builtInMetricsProvider, optionsB.builtInMetricsProvider);

    CapturingBuiltInMetricsProvider providerA = new CapturingBuiltInMetricsProvider();
    CapturingBuiltInMetricsProvider providerB = new CapturingBuiltInMetricsProvider();
    optionsA.builtInMetricsProvider = providerA;
    optionsB.builtInMetricsProvider = providerB;
    try {
      assertNotNull(optionsA.getBuiltInOpenTelemetry());
      assertNotNull(optionsB.getBuiltInOpenTelemetry());

      assertEquals(
          "monitoring-a.example:443",
          providerA.createdExporters.get(0).getMetricServiceClient().getSettings().getEndpoint());
      assertEquals(
          "monitoring-b.example:443",
          providerB.createdExporters.get(0).getMetricServiceClient().getSettings().getEndpoint());
    } finally {
      providerA.reset();
      providerB.reset();
    }
  }

  @Test
  public void testDifferentUniverseDomainsUseIsolatedExporters() {
    SpannerOptions optionsA =
        newTestOptionsBuilder().setUniverseDomain("universe-a.example").build();
    SpannerOptions optionsB =
        newTestOptionsBuilder().setUniverseDomain("universe-b.example").build();
    assertNotSame(optionsA.builtInMetricsProvider, optionsB.builtInMetricsProvider);

    CapturingBuiltInMetricsProvider providerA = new CapturingBuiltInMetricsProvider();
    CapturingBuiltInMetricsProvider providerB = new CapturingBuiltInMetricsProvider();
    optionsA.builtInMetricsProvider = providerA;
    optionsB.builtInMetricsProvider = providerB;
    try {
      assertNotNull(optionsA.getBuiltInOpenTelemetry());
      assertNotNull(optionsB.getBuiltInOpenTelemetry());

      assertEquals(
          "universe-a.example",
          providerA
              .createdExporters
              .get(0)
              .getMetricServiceClient()
              .getSettings()
              .getUniverseDomain());
      assertEquals(
          "monitoring.universe-a.example:443",
          providerA.createdExporters.get(0).getMetricServiceClient().getSettings().getEndpoint());
      assertEquals(
          "universe-b.example",
          providerB
              .createdExporters
              .get(0)
              .getMetricServiceClient()
              .getSettings()
              .getUniverseDomain());
      assertEquals(
          "monitoring.universe-b.example:443",
          providerB.createdExporters.get(0).getMetricServiceClient().getSettings().getEndpoint());
    } finally {
      providerA.reset();
      providerB.reset();
    }
  }

  @Test
  public void testDifferentClientsHaveIsolatedFallbackProjectAndClientUid() {
    SpannerOptions optionsA = newTestOptions();
    SpannerOptions optionsB = newTestOptions();
    try {
      optionsA.initializeBuiltInMetrics(DatabaseId.of("project-a", "i", "d"));
      optionsB.initializeBuiltInMetrics(DatabaseId.of("project-b", "i", "d"));

      assertEquals("project-a", optionsA.builtInMetricsProvider.getProjectId());
      assertEquals("project-b", optionsB.builtInMetricsProvider.getProjectId());

      String uidA =
          optionsA
              .builtInMetricsProvider
              .createClientAttributes()
              .get(BuiltInMetricsConstant.CLIENT_UID_KEY.getKey());
      String uidB =
          optionsB
              .builtInMetricsProvider
              .createClientAttributes()
              .get(BuiltInMetricsConstant.CLIENT_UID_KEY.getKey());
      assertNotNull(uidA);
      assertNotNull(uidB);
      assertNotEquals(uidA, uidB);
      assertEquals(
          BuiltInMetricsProvider.generateClientHash(uidA),
          optionsA
              .builtInMetricsProvider
              .createResourceAttributes("project-a")
              .get(BuiltInMetricsConstant.CLIENT_HASH_KEY));
      assertEquals(
          BuiltInMetricsProvider.generateClientHash(uidB),
          optionsB
              .builtInMetricsProvider
              .createResourceAttributes("project-b")
              .get(BuiltInMetricsConstant.CLIENT_HASH_KEY));
    } finally {
      optionsA.builtInMetricsProvider.reset();
      optionsB.builtInMetricsProvider.reset();
    }
  }

  @Test
  public void testSpannerCloseShutsDownOnlyClosedClientsExporterAndIsIdempotent() {
    SpannerOptions optionsA = newTestOptions();
    SpannerOptions optionsB = newTestOptions();
    CapturingBuiltInMetricsProvider providerA = new CapturingBuiltInMetricsProvider();
    CapturingBuiltInMetricsProvider providerB = new CapturingBuiltInMetricsProvider();
    optionsA.builtInMetricsProvider = providerA;
    optionsB.builtInMetricsProvider = providerB;
    SpannerImpl spannerA = new SpannerImpl(mock(SpannerRpc.class), optionsA);
    SpannerImpl spannerB = new SpannerImpl(mock(SpannerRpc.class), optionsB);
    try {
      assertNotNull(optionsA.getBuiltInOpenTelemetry());
      assertNotNull(optionsB.getBuiltInOpenTelemetry());
      SpannerCloudMonitoringExporter exporterA = providerA.createdExporters.get(0);
      SpannerCloudMonitoringExporter exporterB = providerB.createdExporters.get(0);
      assertTrue(providerA.hasShutdownHook());
      assertTrue(providerB.hasShutdownHook());
      assertFalse(exporterA.getMetricServiceClient().isShutdown());
      assertFalse(exporterB.getMetricServiceClient().isShutdown());

      spannerA.close();

      assertTrue(exporterA.getMetricServiceClient().isShutdown());
      assertFalse(providerA.hasShutdownHook());
      assertNull(providerA.getOpenTelemetry());
      assertFalse(exporterB.getMetricServiceClient().isShutdown());
      assertTrue(providerB.hasShutdownHook());
      assertNotNull(providerB.getOpenTelemetry());

      // Closing the provider again is idempotent.
      providerA.close();
      assertFalse(providerA.hasShutdownHook());
    } finally {
      if (!spannerB.isClosed()) {
        spannerB.close();
      }
      providerA.reset();
      providerB.reset();
    }
    assertTrue(providerB.createdExporters.get(0).getMetricServiceClient().isShutdown());
    assertFalse(providerB.hasShutdownHook());
  }

  @Test
  public void testReuseSpannerOptionsAfterCloseCreatesFreshOpenTelemetry() {
    SpannerOptions options = newTestOptions();
    CapturingBuiltInMetricsProvider provider = new CapturingBuiltInMetricsProvider();
    options.builtInMetricsProvider = provider;
    try {
      options.initializeBuiltInMetrics(DatabaseId.of("project-first", "i", "d"));
      String firstUid =
          provider.createClientAttributes().get(BuiltInMetricsConstant.CLIENT_UID_KEY.getKey());
      OpenTelemetry firstOtel = options.getBuiltInOpenTelemetry();
      assertNotNull(firstOtel);
      SpannerCloudMonitoringExporter firstExporter = provider.createdExporters.get(0);

      new SpannerImpl(mock(SpannerRpc.class), options).close();

      assertTrue(firstExporter.getMetricServiceClient().isShutdown());
      assertNull(provider.getProjectId());
      assertFalse(provider.hasShutdownHook());

      options.initializeBuiltInMetrics(DatabaseId.of("project-second", "i", "d"));
      String secondUid =
          provider.createClientAttributes().get(BuiltInMetricsConstant.CLIENT_UID_KEY.getKey());
      OpenTelemetry secondOtel = options.getBuiltInOpenTelemetry();
      assertNotNull(secondOtel);
      assertNotSame(firstOtel, secondOtel);
      assertNotEquals(firstUid, secondUid);
      assertEquals("project-second", provider.getProjectId());
      assertTrue(provider.hasShutdownHook());
      assertFalse(provider.createdExporters.get(1).getMetricServiceClient().isShutdown());
    } finally {
      provider.reset();
    }
  }

  @Test
  public void testToBuilderCreatesIsolatedBuiltInMetricsProvider() {
    SpannerOptions optionsA = newTestOptions();
    SpannerOptions optionsB = optionsA.toBuilder().build();
    try {
      assertNotSame(optionsA.builtInMetricsProvider, optionsB.builtInMetricsProvider);
      optionsA.initializeBuiltInMetrics(DatabaseId.of("project-a", "i", "d"));
      assertEquals("project-a", optionsA.builtInMetricsProvider.getProjectId());
      assertNull(optionsB.builtInMetricsProvider.getProjectId());
    } finally {
      optionsA.builtInMetricsProvider.reset();
      optionsB.builtInMetricsProvider.reset();
    }
  }

  @Test
  public void testConcurrentCloseWaitsForInLockCreationAndShutsDownCreatedProvider()
      throws Exception {
    CountDownLatch exporterEntered = new CountDownLatch(1);
    CountDownLatch allowExporterFinish = new CountDownLatch(1);
    List<SpannerCloudMonitoringExporter> createdExporters = new ArrayList<>();
    BuiltInMetricsProvider provider =
        new BuiltInMetricsProvider() {
          @Override
          MetricExporter createExporter(
              Supplier<String> fallbackProjectIdSupplier,
              Map<String, String> clientAttributes,
              @Nullable Credentials credentials,
              @Nullable String monitoringHost,
              String universeDomain)
              throws IOException {
            if (createdExporters.isEmpty()) {
              exporterEntered.countDown();
              try {
                assertTrue(allowExporterFinish.await(5L, TimeUnit.SECONDS));
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException(e);
              }
            }
            SpannerCloudMonitoringExporter exporter =
                (SpannerCloudMonitoringExporter)
                    super.createExporter(
                        fallbackProjectIdSupplier,
                        clientAttributes,
                        credentials,
                        monitoringHost,
                        universeDomain);
            createdExporters.add(exporter);
            return exporter;
          }
        };

    Credentials creds =
        OAuth2Credentials.create(new AccessToken("token", new Date(Long.MAX_VALUE)));
    AtomicReference<OpenTelemetry> createdOtel = new AtomicReference<>();
    Thread creator =
        new Thread(
            () ->
                createdOtel.set(
                    provider.getOrCreateOpenTelemetry("p", creds, null, "googleapis.com")));
    Thread closer = new Thread(provider::close);
    try {
      creator.start();
      assertTrue(exporterEntered.await(5L, TimeUnit.SECONDS));
      closer.start();
      long waitStart = System.nanoTime();
      while (closer.getState() != Thread.State.BLOCKED
          && TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - waitStart) < 5L) {
        Thread.yield();
      }
      assertEquals(Thread.State.BLOCKED, closer.getState());
      allowExporterFinish.countDown();
      creator.join(5000L);
      closer.join(5000L);
      assertFalse(creator.isAlive());
      assertFalse(closer.isAlive());
      assertNotNull(createdOtel.get());
      assertEquals(1, createdExporters.size());
      assertTrue(createdExporters.get(0).getMetricServiceClient().isShutdown());
      assertFalse(provider.hasShutdownHook());
      assertNull(provider.getOpenTelemetry());

      OpenTelemetry reopened =
          provider.getOrCreateOpenTelemetry("p", creds, null, "googleapis.com");
      assertNotNull(reopened);
      assertNotSame(createdOtel.get(), reopened);
      assertTrue(provider.hasShutdownHook());
      assertFalse(createdExporters.get(1).getMetricServiceClient().isShutdown());
    } finally {
      allowExporterFinish.countDown();
      provider.reset();
    }
  }

  @Test
  public void testEnableGrpcMetricsNoOpsWhenExporterCreationThrowsIOException() {
    BuiltInMetricsProvider provider =
        new BuiltInMetricsProvider() {
          @Override
          MetricExporter createExporter(
              Supplier<String> fallbackProjectIdSupplier,
              Map<String, String> clientAttributes,
              @Nullable Credentials credentials,
              @Nullable String monitoringHost,
              String universeDomain)
              throws IOException {
            throw new IOException("simulated exporter failure");
          }
        };
    InstantiatingGrpcChannelProvider.Builder channelProviderBuilder =
        InstantiatingGrpcChannelProvider.newBuilder();
    Credentials creds =
        OAuth2Credentials.create(new AccessToken("token", new Date(Long.MAX_VALUE)));

    provider.enableGrpcMetrics(channelProviderBuilder, "p", creds, null, "googleapis.com");
    assertNull(channelProviderBuilder.getChannelConfigurator());
    assertNull(provider.getOpenTelemetry());
    assertFalse(provider.hasShutdownHook());

    provider.enableGrpcMetrics(channelProviderBuilder, null);
    assertNull(channelProviderBuilder.getChannelConfigurator());
  }

  @Test
  public void testInjectedOpenTelemetrySurvivesCloseAndClosesOnReset() {
    BuiltInMetricsProvider provider = new BuiltInMetricsProvider();
    InMemoryMetricReader reader = InMemoryMetricReader.create();
    OpenTelemetrySdk injected =
        OpenTelemetrySdk.builder()
            .setMeterProvider(SdkMeterProvider.builder().registerMetricReader(reader).build())
            .build();
    try {
      provider.setOpenTelemetry(injected);
      injected.getMeter("test-meter").counterBuilder("test_counter").build().add(1L);

      provider.close();

      assertNull(provider.getOpenTelemetry());
      assertFalse(reader.collectAllMetrics().isEmpty());

      provider.setOpenTelemetry(injected);
      provider.reset();

      assertNull(provider.getOpenTelemetry());
      assertTrue(reader.collectAllMetrics().isEmpty());
    } finally {
      injected.close();
    }
  }

  @Test
  public void testBoundedSpannerCloseReturnsWithinTimeoutWhenExporterBlocks() throws Exception {
    CountDownLatch exportInvoked = new CountDownLatch(1);
    CompletableResultCode blockingExportResult = new CompletableResultCode();
    CompletableResultCode blockingShutdownResult = new CompletableResultCode();
    MetricExporter blockingExporter =
        new MetricExporter() {
          @Override
          public CompletableResultCode export(Collection<MetricData> metrics) {
            exportInvoked.countDown();
            return blockingExportResult;
          }

          @Override
          public CompletableResultCode flush() {
            return CompletableResultCode.ofSuccess();
          }

          @Override
          public CompletableResultCode shutdown() {
            return blockingShutdownResult;
          }

          @Override
          public AggregationTemporality getAggregationTemporality(InstrumentType instrumentType) {
            return AggregationTemporality.CUMULATIVE;
          }
        };

    SpannerOptions options = newTestOptions();
    BuiltInMetricsProvider provider =
        new BuiltInMetricsProvider() {
          @Override
          MetricExporter createExporter(
              Supplier<String> fallbackProjectIdSupplier,
              Map<String, String> clientAttributes,
              @Nullable Credentials credentials,
              @Nullable String monitoringHost,
              String universeDomain) {
            return blockingExporter;
          }
        };
    options.builtInMetricsProvider = provider;
    SpannerImpl spanner = new SpannerImpl(mock(SpannerRpc.class), options);
    try {
      OpenTelemetry otel = options.getBuiltInOpenTelemetry();
      assertNotNull(otel);
      assertTrue(provider.hasShutdownHook());
      // Record a point so PeriodicMetricReader.shutdown() must invoke export(...) on final flush.
      otel.getMeter(BuiltInMetricsConstant.METER_NAME)
          .counterBuilder("test_counter")
          .build()
          .add(1L);

      long startNanos = System.nanoTime();
      spanner.close(200L, TimeUnit.MILLISECONDS);
      long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

      assertTrue(
          "Expected final flush export to be invoked", exportInvoked.await(2L, TimeUnit.SECONDS));
      assertTrue(
          "Expected bounded close to return within 2s, took " + elapsedMillis + "ms",
          elapsedMillis < 2000L);
      assertFalse(provider.hasShutdownHook());
      assertNull(provider.getOpenTelemetry());
    } finally {
      blockingExportResult.succeed();
      blockingShutdownResult.succeed();
      provider.reset();
    }
  }

  @Test
  public void testConcurrentDetectClientLocationWaitsForFirstResolution() throws Exception {
    BuiltInMetricsProvider.resetLocationForTesting();
    CountDownLatch resolverEntered = new CountDownLatch(1);
    CountDownLatch allowResolve = new CountDownLatch(1);
    CountDownLatch secondThreadStarted = new CountDownLatch(1);
    AtomicInteger resolutionCalls = new AtomicInteger();
    AtomicReference<String> firstResult = new AtomicReference<>();
    AtomicReference<String> secondResult = new AtomicReference<>();

    Thread firstThread =
        new Thread(
            () ->
                firstResult.set(
                    BuiltInMetricsProvider.detectClientLocation(
                        () -> {
                          resolutionCalls.incrementAndGet();
                          resolverEntered.countDown();
                          try {
                            assertTrue(allowResolve.await(5L, TimeUnit.SECONDS));
                          } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                          }
                          return "us-central1";
                        })));
    Thread secondThread =
        new Thread(
            () -> {
              secondThreadStarted.countDown();
              secondResult.set(
                  BuiltInMetricsProvider.detectClientLocation(() -> "unexpected-fallback"));
            });
    try {
      firstThread.start();
      assertTrue(resolverEntered.await(5L, TimeUnit.SECONDS));

      secondThread.start();
      assertTrue(secondThreadStarted.await(5L, TimeUnit.SECONDS));
      long waitStartNanos = System.nanoTime();
      while (secondThread.getState() != Thread.State.BLOCKED
          && TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - waitStartNanos) < 5L) {
        Thread.yield();
      }
      assertEquals(Thread.State.BLOCKED, secondThread.getState());

      allowResolve.countDown();
      firstThread.join(5000L);
      secondThread.join(5000L);
      assertFalse(firstThread.isAlive());
      assertFalse(secondThread.isAlive());

      assertEquals(1, resolutionCalls.get());
      assertEquals("us-central1", firstResult.get());
      assertEquals("us-central1", secondResult.get());
    } finally {
      allowResolve.countDown();
      BuiltInMetricsProvider.resetLocationForTesting();
    }
  }

  @Test
  public void testQuickCheckTimesOutWhenMetadataServerHangsBeforeHeaders() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "200");
    CountDownLatch accepted = new CountDownLatch(1);
    CountDownLatch releaseServer = new CountDownLatch(1);
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newFixedThreadPool(2);
    ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    Future<Boolean> probeFuture = null;
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
      Future<Integer> serverNextRead =
          executor.submit(
              () -> {
                Socket socket = serverSocket.accept();
                acceptedSockets.add(socket);
                socket.setSoTimeout(2000);
                readHttpRequestHeaders(socket);
                accepted.countDown();
                releaseServer.await(5, TimeUnit.SECONDS);
                return readDisconnectIndicator(socket);
              });

      probeFuture = executor.submit(BuiltInMetricsProvider::quickCheckIsRunningOnGcp);
      assertTrue(accepted.await(3, TimeUnit.SECONDS));
      // Bound strictly below the 5000 ms default so hardcoding 5000 fails this test.
      assertFalse(probeFuture.get(3, TimeUnit.SECONDS));
      releaseServer.countDown();
      assertEquals(Integer.valueOf(-1), serverNextRead.get(3, TimeUnit.SECONDS));
    } finally {
      releaseServer.countDown();
      closeQuietly(acceptedSockets, serverSocket);
      if (probeFuture != null) {
        try {
          probeFuture.get(3, TimeUnit.SECONDS);
        } catch (Exception ignore) {
          // Probe exited after server sockets were closed.
        }
      }
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckTimesOutWhenMetadataServerStallsBeforeBody() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "200");
    CountDownLatch headersSent = new CountDownLatch(1);
    CountDownLatch releaseServer = new CountDownLatch(1);
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newFixedThreadPool(2);
    ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    Future<Boolean> probeFuture = null;
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
      executor.submit(
          () -> {
            Socket socket = serverSocket.accept();
            acceptedSockets.add(socket);
            socket.setSoTimeout(2000);
            readHttpRequestHeaders(socket);
            OutputStream out = socket.getOutputStream();
            out.write(
                ("HTTP/1.1 200 OK\r\n"
                        + "Metadata-Flavor: Google\r\n"
                        + "Content-Length: 10\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            headersSent.countDown();
            releaseServer.await(5, TimeUnit.SECONDS);
            return null;
          });

      probeFuture = executor.submit(BuiltInMetricsProvider::quickCheckIsRunningOnGcp);
      assertTrue(headersSent.await(3, TimeUnit.SECONDS));
      assertFalse(probeFuture.get(3, TimeUnit.SECONDS));
    } finally {
      releaseServer.countDown();
      closeQuietly(acceptedSockets, serverSocket);
      if (probeFuture != null) {
        try {
          probeFuture.get(3, TimeUnit.SECONDS);
        } catch (Exception ignore) {
          // Probe exited after server sockets were closed.
        }
      }
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckDisconnectsOnNonGoogle200Response() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newSingleThreadExecutor();
    ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
      Future<Integer> serverNextRead =
          executor.submit(
              () -> {
                Socket socket = serverSocket.accept();
                acceptedSockets.add(socket);
                socket.setSoTimeout(2000);
                readHttpRequestHeaders(socket);
                OutputStream out = socket.getOutputStream();
                out.write(
                    ("HTTP/1.1 200 OK\r\nContent-Length: 4\r\n\r\ntest")
                        .getBytes(StandardCharsets.US_ASCII));
                out.flush();
                return readDisconnectIndicator(socket);
              });

      assertFalse(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
      // disconnect() in finally tears down the non-drained socket immediately (EOF or TCP RST).
      assertEquals(Integer.valueOf(-1), serverNextRead.get(3, TimeUnit.SECONDS));
    } finally {
      closeQuietly(acceptedSockets, serverSocket);
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckBypassesConfiguredProxy() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    AtomicInteger httpProxySelectorCalls = new AtomicInteger(0);
    AtomicInteger proxyHits = new AtomicInteger(0);
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newFixedThreadPool(2);
    ServerSocket metadataServer = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    ServerSocket proxyServer = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    ProxySelector previousProxySelector = ProxySelector.getDefault();
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(metadataServer);
      ProxySelector.setDefault(
          new ProxySelector() {
            @Override
            public List<Proxy> select(URI uri) {
              // Scope to HTTP/HTTPS lookups for metadataServer so JDK 8's SocksSocketImpl
              // socket:// lookups and unrelated JVM threads do not pollute the assertion.
              if (uri != null
                  && ("http".equalsIgnoreCase(uri.getScheme())
                      || "https".equalsIgnoreCase(uri.getScheme()))
                  && uri.getPort() == metadataServer.getLocalPort()) {
                httpProxySelectorCalls.incrementAndGet();
                return Collections.singletonList(
                    new Proxy(
                        Proxy.Type.HTTP,
                        new InetSocketAddress(
                            InetAddress.getLoopbackAddress(), proxyServer.getLocalPort())));
              }
              return Collections.singletonList(Proxy.NO_PROXY);
            }

            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {}
          });
      executor.submit(
          () -> {
            try {
              Socket socket = proxyServer.accept();
              acceptedSockets.add(socket);
              proxyHits.incrementAndGet();
              socket.close();
            } catch (IOException ignore) {
              // Expected when proxyServer is closed in finally without receiving a connection.
            }
            return null;
          });
      executor.submit(
          () -> {
            Socket socket = metadataServer.accept();
            acceptedSockets.add(socket);
            socket.setSoTimeout(2000);
            readHttpRequestHeaders(socket);
            OutputStream out = socket.getOutputStream();
            out.write(VALID_GCE_RESPONSE.getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return null;
          });

      assertTrue(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
      assertEquals(0, httpProxySelectorCalls.get());
      assertEquals(0, proxyHits.get());
    } finally {
      ProxySelector.setDefault(previousProxySelector);
      closeQuietly(acceptedSockets, metadataServer, proxyServer);
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckDoesNotFollowRedirects() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    AtomicInteger targetHits = new AtomicInteger(0);
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newFixedThreadPool(2);
    ServerSocket targetServer = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    ServerSocket redirectServer = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    try {
      String targetUrl = loopbackUrl(targetServer);
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(redirectServer);

      executor.submit(
          () -> {
            Socket socket = targetServer.accept();
            acceptedSockets.add(socket);
            targetHits.incrementAndGet();
            socket.setSoTimeout(2000);
            readHttpRequestHeaders(socket);
            OutputStream out = socket.getOutputStream();
            out.write(VALID_GCE_RESPONSE.getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return null;
          });
      Future<List<String>> redirectHeaders =
          serveOnce(
              executor,
              redirectServer,
              acceptedSockets,
              "HTTP/1.1 302 Found\r\nLocation: " + targetUrl + "\r\nContent-Length: 0\r\n\r\n");

      assertFalse(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
      assertFalse(redirectHeaders.get(3, TimeUnit.SECONDS).isEmpty());
      assertEquals(0, targetHits.get());
    } finally {
      closeQuietly(acceptedSockets, redirectServer, targetServer);
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckReturnsTrueForValidGceMetadataResponse() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newSingleThreadExecutor();
    ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
      Future<List<String>> requestHeaders =
          serveOnce(executor, serverSocket, acceptedSockets, VALID_GCE_RESPONSE);

      assertTrue(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
      List<String> headers = requestHeaders.get(3, TimeUnit.SECONDS);
      assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Metadata-Flavor: Google")));
    } finally {
      closeQuietly(acceptedSockets, serverSocket);
      shutdownExecutor(executor);
    }
  }

  @Test
  public void testQuickCheckReturnsFalseForEmptyOrLeadingNewlineBody() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    String[] bodies = new String[] {"", "\n", "\r\n"};
    for (String body : bodies) {
      List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
      ExecutorService executor = Executors.newSingleThreadExecutor();
      ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
      try {
        BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
        String response =
            "HTTP/1.1 200 OK\r\n"
                + "Metadata-Flavor: Google\r\n"
                + "Content-Length: "
                + body.length()
                + "\r\n\r\n"
                + body;
        Future<List<String>> serverFuture =
            serveOnce(executor, serverSocket, acceptedSockets, response);

        assertFalse(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
        serverFuture.get(3, TimeUnit.SECONDS);
      } finally {
        closeQuietly(acceptedSockets, serverSocket);
        shutdownExecutor(executor);
      }
    }
  }

  @Test
  public void testQuickCheckReturnsFalseForNon200WrongHeaderOrMalformedUrl() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "500");
    String[] responses =
        new String[] {
          "HTTP/1.1 500 Internal Server Error\r\nContent-Length: 0\r\n\r\n",
          "HTTP/1.1 200 OK\r\nMetadata-Flavor: Other\r\nContent-Length: 10\r\n\r\nmy-project"
        };
    for (String response : responses) {
      List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
      ExecutorService executor = Executors.newSingleThreadExecutor();
      ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
      try {
        BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
        Future<List<String>> serverFuture =
            serveOnce(executor, serverSocket, acceptedSockets, response);

        assertFalse(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
        serverFuture.get(3, TimeUnit.SECONDS);
      } finally {
        closeQuietly(acceptedSockets, serverSocket);
        shutdownExecutor(executor);
      }
    }

    BuiltInMetricsProvider.gcpMetadataProjectIdUrl = "not-a-valid-url";
    assertFalse(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
  }

  @Test
  public void testParseGcpCheckTimeoutMsHandlesAllStates() {
    Logger logger = Logger.getLogger(BuiltInMetricsProvider.class.getName());
    List<LogRecord> warnings = new CopyOnWriteArrayList<>();
    Handler captureHandler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
              warnings.add(record);
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    logger.addHandler(captureHandler);
    try {
      System.clearProperty(GCP_CHECK_TIMEOUT_PROPERTY);
      assertEquals(5000, BuiltInMetricsProvider.parseGcpCheckTimeoutMs());
      assertTrue(warnings.isEmpty());

      System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "250");
      assertEquals(250, BuiltInMetricsProvider.parseGcpCheckTimeoutMs());
      assertTrue(warnings.isEmpty());

      System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, " 250 ");
      assertEquals(250, BuiltInMetricsProvider.parseGcpCheckTimeoutMs());
      assertTrue(warnings.isEmpty());

      String[] invalidValues = new String[] {"", "   ", "abc", "999999999999", "0", "-1"};
      for (String invalid : invalidValues) {
        warnings.clear();
        System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, invalid);
        assertEquals(5000, BuiltInMetricsProvider.parseGcpCheckTimeoutMs());
        assertEquals(1, warnings.size());
        assertEquals(Level.WARNING, warnings.get(0).getLevel());
      }
    } finally {
      logger.removeHandler(captureHandler);
    }
  }

  @Test
  public void testQuickCheckFallsBackToDefaultOnNonPositiveTimeout() throws Exception {
    String[] nonPositiveValues = new String[] {"-1", "0"};
    for (String value : nonPositiveValues) {
      System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, value);
      List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
      ExecutorService executor = Executors.newSingleThreadExecutor();
      ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
      try {
        BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
        Future<List<String>> serverFuture =
            serveOnce(executor, serverSocket, acceptedSockets, VALID_GCE_RESPONSE);

        assertTrue(BuiltInMetricsProvider.quickCheckIsRunningOnGcp());
        serverFuture.get(3, TimeUnit.SECONDS);
      } finally {
        closeQuietly(acceptedSockets, serverSocket);
        shutdownExecutor(executor);
      }
    }
  }

  @Test
  public void testGetOrCreateOpenTelemetryReleasesMonitorWhenMetadataProbeHangs() throws Exception {
    System.setProperty(GCP_CHECK_TIMEOUT_PROPERTY, "200");
    BuiltInMetricsProvider.resetLocationForTesting();
    CountDownLatch accepted = new CountDownLatch(1);
    CountDownLatch releaseServer = new CountDownLatch(1);
    List<Socket> acceptedSockets = Collections.synchronizedList(new ArrayList<>());
    ExecutorService executor = Executors.newFixedThreadPool(4);
    ServerSocket serverSocket = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
    // Pin built-in metrics enabled so SPANNER_DISABLE_BUILTIN_METRICS in env cannot skip probing.
    SpannerOptions options = newTestOptions().toBuilder().setBuiltInMetricsEnabled(true).build();
    Future<OpenTelemetry> initFuture = null;
    try {
      BuiltInMetricsProvider.gcpMetadataProjectIdUrl = loopbackUrl(serverSocket);
      executor.submit(
          () -> {
            Socket socket = serverSocket.accept();
            acceptedSockets.add(socket);
            socket.setSoTimeout(2000);
            readHttpRequestHeaders(socket);
            accepted.countDown();
            releaseServer.await(5, TimeUnit.SECONDS);
            return null;
          });

      initFuture = executor.submit(options::getBuiltInOpenTelemetry);
      assertTrue(accepted.await(3, TimeUnit.SECONDS));

      // Contend on both the per-client provider lock and the JVM-wide LOCATION_LOCK held by
      // Thread 1 while the probe stalls.
      Future<OpenTelemetry> providerLockFuture =
          executor.submit(() -> options.builtInMetricsProvider.getOpenTelemetry());
      Future<String> locationLockFuture =
          executor.submit(() -> BuiltInMetricsProvider.detectClientLocation());

      OpenTelemetry openTelemetry = initFuture.get(3, TimeUnit.SECONDS);
      assertNotNull(openTelemetry);
      assertSame(openTelemetry, providerLockFuture.get(3, TimeUnit.SECONDS));
      assertEquals("global", locationLockFuture.get(3, TimeUnit.SECONDS));
    } finally {
      releaseServer.countDown();
      closeQuietly(acceptedSockets, serverSocket);
      if (initFuture != null) {
        try {
          initFuture.get(3, TimeUnit.SECONDS);
        } catch (Exception ignore) {
          // Ensure Thread 1 releases provider and location locks before teardown.
        }
      }
      shutdownExecutor(executor);
      options.builtInMetricsProvider.reset();
      BuiltInMetricsProvider.resetLocationForTesting();
    }
  }

  private static String loopbackUrl(ServerSocket serverSocket) {
    // Match the bound address: getLoopbackAddress() is ::1 when IPv6 addresses are preferred.
    InetAddress address = serverSocket.getInetAddress();
    String host = address.getHostAddress();
    if (address instanceof Inet6Address) {
      host = "[" + host + "]";
    }
    return "http://"
        + host
        + ":"
        + serverSocket.getLocalPort()
        + "/computeMetadata/v1/project/project-id";
  }

  private static Future<List<String>> serveOnce(
      ExecutorService executor,
      ServerSocket serverSocket,
      List<Socket> acceptedSockets,
      String response) {
    return executor.submit(
        () -> {
          Socket socket = serverSocket.accept();
          acceptedSockets.add(socket);
          socket.setSoTimeout(2000);
          List<String> headers = readHttpRequestHeaders(socket);
          OutputStream out = socket.getOutputStream();
          out.write(response.getBytes(StandardCharsets.US_ASCII));
          out.flush();
          return headers;
        });
  }

  private static List<String> readHttpRequestHeaders(Socket socket) throws IOException {
    BufferedReader reader =
        new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
    List<String> lines = new ArrayList<>();
    String line;
    while ((line = reader.readLine()) != null && !line.isEmpty()) {
      lines.add(line);
    }
    return lines;
  }

  /**
   * Reads from a server-side socket to verify the client tore down the connection, returning {@code
   * -1} on clean EOF or TCP reset ({@link IOException}) and {@code -2} on {@link
   * SocketTimeoutException} when the client left the socket open.
   */
  private static int readDisconnectIndicator(Socket socket) {
    try {
      return socket.getInputStream().read();
    } catch (SocketTimeoutException stillOpen) {
      // Client kept the socket open past the server read timeout.
      return -2;
    } catch (IOException connectionReset) {
      // A connection reset (TCP RST when closing with unread body bytes) also proves disconnect.
      return -1;
    }
  }

  private static void closeQuietly(List<Socket> acceptedSockets, ServerSocket... serverSockets) {
    for (ServerSocket serverSocket : serverSockets) {
      try {
        serverSocket.close();
      } catch (IOException ignore) {
        // ignore
      }
    }
    synchronized (acceptedSockets) {
      for (Socket socket : acceptedSockets) {
        try {
          socket.close();
        } catch (IOException ignore) {
          // ignore
        }
      }
    }
  }

  private static void shutdownExecutor(ExecutorService executor) throws InterruptedException {
    executor.shutdownNow();
    assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
  }

  private void verifyHash(String hash) {
    // Check if the hash length is 6
    assertEquals(hash.length(), 6);
    // Check if the hash is in the range [000000, 0003ff]
    long hashValue = Long.parseLong(hash, 16); // Convert hash from hex to decimal
    assertTrue(hashValue >= 0 && hashValue <= 0x3FF);
  }

  private SpannerOptions newTestOptions() {
    return newTestOptionsBuilder().build();
  }

  private SpannerOptions.Builder newTestOptionsBuilder() {
    return SpannerOptions.newBuilder()
        .setProjectId("host-project")
        // The builder picks up SPANNER_EMULATOR_HOST from the environment, and building with an
        // emulator host replaces the credentials below with NoCredentials. Built-in metrics are
        // disabled for a client without credentials, so leave the emulator out of these tests.
        .setEmulatorHost(null)
        .setCredentials(
            OAuth2Credentials.create(new AccessToken("test-token", new Date(Long.MAX_VALUE))));
  }

  private static final class CapturingBuiltInMetricsProvider extends BuiltInMetricsProvider {
    private final List<SpannerCloudMonitoringExporter> createdExporters = new ArrayList<>();

    @Override
    MetricExporter createExporter(
        Supplier<String> fallbackProjectIdSupplier,
        Map<String, String> clientAttributes,
        @Nullable Credentials credentials,
        @Nullable String monitoringHost,
        String universeDomain)
        throws IOException {
      SpannerCloudMonitoringExporter exporter =
          (SpannerCloudMonitoringExporter)
              super.createExporter(
                  fallbackProjectIdSupplier,
                  clientAttributes,
                  credentials,
                  monitoringHost,
                  universeDomain);
      createdExporters.add(exporter);
      return exporter;
    }
  }
}

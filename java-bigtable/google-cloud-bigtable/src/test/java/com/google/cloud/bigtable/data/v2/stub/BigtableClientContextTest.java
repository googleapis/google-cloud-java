/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigtable.data.v2.stub;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.json.webtoken.JsonWebSignature;
import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.FixedExecutorProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.ChannelPoolSettings;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.api.gax.rpc.UnauthenticatedException;
import com.google.api.gax.rpc.UnavailableException;
import com.google.api.gax.tracing.ApiTracer;
import com.google.api.gax.tracing.ApiTracerFactory.OperationType;
import com.google.api.gax.tracing.SpanName;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.Retryable;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.auth.oauth2.ServiceAccountJwtAccessCredentials;
import com.google.bigtable.v2.BigtableGrpc;
import com.google.bigtable.v2.ClientConfiguration;
import com.google.bigtable.v2.GetClientConfigurationRequest;
import com.google.bigtable.v2.PingAndWarmRequest;
import com.google.bigtable.v2.PingAndWarmResponse;
import com.google.cloud.bigtable.data.v2.BigtableDataSettings;
import com.google.cloud.bigtable.data.v2.FakeServiceBuilder;
import com.google.cloud.bigtable.data.v2.internal.JwtCredentialsWithAudience;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableAttemptLatency;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.TableOperationLatency;
import com.google.cloud.bigtable.data.v2.stub.BigtableClientContext.BuiltinOtelFactory;
import com.google.cloud.bigtable.data.v2.stub.BigtableClientContext.EndpointStatus;
import com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings.DirectPathConfig;
import com.google.cloud.bigtable.data.v2.stub.metrics.CustomOpenTelemetryMetricsProvider;
import com.google.common.truth.Correspondence;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.stub.StreamObserver;
import io.opencensus.stats.Stats;
import io.opencensus.tags.Tags;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BigtableClientContextTest {

  private static final URI MONITORING_URI =
      URI.create("https://monitoring.googleapis.com/google.monitoring.v3.MetricService");
  private static final URI BIGTABLE_DATA_URI =
      URI.create("https://bigtable.googleapis.com/google.bigtable.v2.Bigtable");
  private static final Correspondence<MetricData, String> METRIC_DATA_NAME =
      Correspondence.transforming(MetricData::getName, "metric data name");

  private ScheduledExecutorService executor;
  private List<CapturedOtelCall> capturedOtelCalls;
  private BuiltinOtelFactory capturingOtelFactory;
  private Logger contextLogger;
  private Level originalLogLevel;
  private boolean originalUseParentHandlers;
  private CapturingLogHandler logHandler;

  private static final class CapturedOtelCall {
    @Nullable final Credentials credentials;
    @Nullable final String metricsEndpoint;
    final String universeDomain;

    CapturedOtelCall(
        @Nullable Credentials credentials,
        @Nullable String metricsEndpoint,
        String universeDomain) {
      this.credentials = credentials;
      this.metricsEndpoint = metricsEndpoint;
      this.universeDomain = universeDomain;
    }
  }

  private static final class CapturingLogHandler extends Handler {
    final List<LogRecord> records = new ArrayList<>();

    @Override
    public void publish(LogRecord record) {
      records.add(record);
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}

    List<LogRecord> recordsAtLevel(Level level) {
      return records.stream().filter(r -> r.getLevel().equals(level)).collect(Collectors.toList());
    }
  }

  @BeforeEach
  void setUp() {
    executor = Executors.newSingleThreadScheduledExecutor();
    capturedOtelCalls = new ArrayList<>();
    capturingOtelFactory =
        (metricRegistry, clientInfo, defaultCredentials, metricsEndpoint, universeDomain, exec) -> {
          capturedOtelCalls.add(
              new CapturedOtelCall(defaultCredentials, metricsEndpoint, universeDomain));
          return null;
        };
    contextLogger = Logger.getLogger(BigtableClientContext.class.getName());
    originalLogLevel = contextLogger.getLevel();
    originalUseParentHandlers = contextLogger.getUseParentHandlers();
    contextLogger.setLevel(Level.ALL);
    contextLogger.setUseParentHandlers(false);
    logHandler = new CapturingLogHandler();
    contextLogger.addHandler(logHandler);
  }

  @AfterEach
  void tearDown() {
    contextLogger.removeHandler(logHandler);
    contextLogger.setUseParentHandlers(originalUseParentHandlers);
    contextLogger.setLevel(originalLogLevel);
    executor.shutdownNow();
  }

  @Test
  void testServiceAccountJwtCredentialsNotPatchedForMetrics() throws Exception {
    ServiceAccountJwtAccessCredentials jwtCreds = createServiceAccountJwtCredentials();
    CredentialsProvider credentialsProvider =
        mock(CredentialsProvider.class, withSettings().withoutAnnotations());
    when(credentialsProvider.getCredentials()).thenReturn(jwtCreds);

    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder().setCredentialsProvider(credentialsProvider).build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      verify(credentialsProvider, times(1)).getCredentials();
      assertThat(capturedOtelCalls).hasSize(1);

      Credentials metricsCredentials = capturedOtelCalls.get(0).credentials;
      assertThat(metricsCredentials).isSameInstanceAs(jwtCreds);
      assertThat(metricsCredentials).isNotInstanceOf(JwtCredentialsWithAudience.class);
      Map<String, List<String>> metricsAuthHeaders =
          metricsCredentials.getRequestMetadata(MONITORING_URI);
      assertThat(extractJwtAudience(metricsAuthHeaders)).isEqualTo(MONITORING_URI.toString());

      Credentials dataCredentials = ctx.getClientContext().getCredentials();
      assertThat(dataCredentials).isInstanceOf(JwtCredentialsWithAudience.class);
      Map<String, List<String>> dataAuthHeaders =
          dataCredentials.getRequestMetadata(BIGTABLE_DATA_URI);
      assertThat(extractJwtAudience(dataAuthHeaders)).isEqualTo("https://bigtable.googleapis.com/");
    } finally {
      ctx.close();
    }
  }

  @Test
  void testServiceAccountJwtCredentialsUseUniverseDomainForDefaultAudience() throws Exception {
    ServiceAccountJwtAccessCredentials jwtCreds = createServiceAccountJwtCredentials("s3nsapis.fr");
    CredentialsProvider credentialsProvider =
        mock(CredentialsProvider.class, withSettings().withoutAnnotations());
    when(credentialsProvider.getCredentials()).thenReturn(jwtCreds);

    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setUniverseDomain("s3nsapis.fr")
            .setCredentialsProvider(credentialsProvider)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      Credentials dataCredentials = ctx.getClientContext().getCredentials();
      assertThat(dataCredentials).isInstanceOf(JwtCredentialsWithAudience.class);
      Map<String, List<String>> dataAuthHeaders =
          dataCredentials.getRequestMetadata(
              URI.create("https://bigtable.s3nsapis.fr/google.bigtable.v2.Bigtable"));
      assertThat(extractJwtAudience(dataAuthHeaders)).isEqualTo("https://bigtable.s3nsapis.fr/");
    } finally {
      ctx.close();
    }
  }

  @Test
  void testCustomJwtAudienceAppliedOnlyToDataCredentials() throws Exception {
    ServiceAccountJwtAccessCredentials jwtCreds = createServiceAccountJwtCredentials();
    CredentialsProvider credentialsProvider =
        mock(CredentialsProvider.class, withSettings().withoutAnnotations());
    when(credentialsProvider.getCredentials()).thenReturn(jwtCreds);

    String customAudience = "https://test-bigtable.sandbox.googleapis.com/";
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(credentialsProvider)
            .setJwtAudience(customAudience)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      verify(credentialsProvider, times(1)).getCredentials();
      assertThat(capturedOtelCalls).hasSize(1);

      Credentials metricsCredentials = capturedOtelCalls.get(0).credentials;
      assertThat(metricsCredentials).isSameInstanceAs(jwtCreds);
      assertThat(metricsCredentials).isNotInstanceOf(JwtCredentialsWithAudience.class);
      Map<String, List<String>> metricsAuthHeaders =
          metricsCredentials.getRequestMetadata(MONITORING_URI);
      assertThat(extractJwtAudience(metricsAuthHeaders)).isEqualTo(MONITORING_URI.toString());

      Credentials dataCredentials = ctx.getClientContext().getCredentials();
      assertThat(dataCredentials).isInstanceOf(JwtCredentialsWithAudience.class);
      Map<String, List<String>> dataAuthHeaders =
          dataCredentials.getRequestMetadata(BIGTABLE_DATA_URI);
      assertThat(extractJwtAudience(dataAuthHeaders)).isEqualTo(customAudience);
    } finally {
      ctx.close();
    }
  }

  @Test
  void testNonJwtCredentialsSharedWithoutWrapping() throws Exception {
    Credentials nonJwtCreds = createMockCredentials();
    CredentialsProvider credentialsProvider =
        mock(CredentialsProvider.class, withSettings().withoutAnnotations());
    when(credentialsProvider.getCredentials()).thenReturn(nonJwtCreds);

    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder().setCredentialsProvider(credentialsProvider).build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      verify(credentialsProvider, times(1)).getCredentials();
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).credentials).isSameInstanceAs(nonJwtCreds);
      assertThat(ctx.getClientContext().getCredentials()).isSameInstanceAs(nonJwtCreds);
    } finally {
      ctx.close();
    }
  }

  @Test
  void testNoCredentialsProviderWithoutMetricsEndpointDisablesBuiltinMetrics() throws Exception {
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder().setCredentialsProvider(NoCredentialsProvider.create()).build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      assertThat(ctx.getClientContext().getCredentials()).isNull();
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
      assertThat(logHandler.recordsAtLevel(Level.FINE)).isNotEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testNoCredentialsProviderWithExplicitMetricsEndpointPassesNullCredentials()
      throws Exception {
    String monitoringEndpoint = "monitoring.example.com:443";
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setMetricsEndpoint(monitoringEndpoint)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).credentials).isNull();
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isEqualTo(monitoringEndpoint);
      assertThat(capturedOtelCalls.get(0).universeDomain)
          .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(ctx.getClientContext().getCredentials()).isNull();
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testNoCredentialsProviderWithBlankMetricsEndpointDisablesBuiltinMetrics() throws Exception {
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setMetricsEndpoint("   ")
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  @SuppressWarnings("deprecation")
  void testNoCredentialsProviderWithLegacyMetricsCredentialsEnablesBuiltinMetrics()
      throws Exception {
    Credentials legacyCreds = createMockCredentials();
    BigtableDataSettings.enableBuiltinMetrics(legacyCreds);
    try {
      EnhancedBigtableStubSettings settings =
          baseSettingsBuilder().setCredentialsProvider(NoCredentialsProvider.create()).build();

      BigtableClientContext ctx =
          BigtableClientContext.create(
              settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
      try {
        assertThat(capturedOtelCalls).hasSize(1);
        assertThat(capturedOtelCalls.get(0).credentials).isNull();
        assertThat(capturedOtelCalls.get(0).metricsEndpoint).isNull();
        assertThat(capturedOtelCalls.get(0).universeDomain)
            .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
        assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
      } finally {
        ctx.close();
      }
    } finally {
      BigtableDataSettings.enableBuiltinMetrics(null);
    }
  }

  @Test
  void testInvalidJwtAudienceThrows() {
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .setJwtAudience("not a valid uri")
            .build();

    IllegalStateException ex =
        assertThrows(
            IllegalStateException.class,
            () ->
                BigtableClientContext.create(
                    settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory));
    assertThat(ex).hasMessageThat().contains("invalid JWT audience");
    assertThat(ex).hasCauseThat().isInstanceOf(URISyntaxException.class);
    assertThat(capturedOtelCalls).isEmpty();
  }

  @Test
  void testDefaultGduEndpointEnablesBuiltinMetrics() throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).credentials).isSameInstanceAs(creds);
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isNull();
      assertThat(capturedOtelCalls.get(0).universeDomain)
          .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "bigtable.googleapis.com:443",
        "bigtable.googleapis.com",
        "BIGTABLE.GOOGLEAPIS.COM:443",
        "bigtable.mtls.googleapis.com:443",
        "bigtable.mtls.googleapis.com",
        "batch-bigtable.googleapis.com:443",
        "BATCH-BIGTABLE.GOOGLEAPIS.COM:443",
        "custom-bigtable.googleapis.com:443",
        "custom-bigtable.sub.googleapis.com:443"
      })
  void testAllowedGduEndpointsEnableBuiltinMetrics(String endpoint) throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint(endpoint)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).universeDomain)
          .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testStandardTpcUniverseDomainEnablesBuiltinMetrics() throws Exception {
    Credentials creds = createMockCredentials("s3nsapis.fr");
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setUniverseDomain("s3nsapis.fr")
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).credentials).isSameInstanceAs(creds);
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isNull();
      assertThat(capturedOtelCalls.get(0).universeDomain).isEqualTo("s3nsapis.fr");
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testTpcEndpointOnlyWithDefaultUniverseDisablesBuiltinMetricsAndWarns() throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      String msg = warnings.get(0).getMessage();
      assertThat(msg).contains("bigtable.s3nsapis.fr:443");
      assertThat(msg).contains(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(msg).contains("setUniverseDomain");
      assertThat(msg).contains("GOOGLE_CLOUD_UNIVERSE_DOMAIN");
      assertThat(msg).contains("setMetricsEndpoint");
    } finally {
      ctx.close();
    }
  }

  @Test
  void testInstantiatingGrpcChannelProviderCustomEndpointDisablesBuiltinMetrics() throws Exception {
    Credentials creds = createMockCredentials();
    InstantiatingGrpcChannelProvider channelProvider =
        InstantiatingGrpcChannelProvider.newBuilder()
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .setChannelPoolSettings(ChannelPoolSettings.staticallySized(1))
            .build();

    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setTransportChannelProvider(channelProvider)
            .setDirectPathConfig(DirectPathConfig.FORCED_OFF)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      assertThat(warnings.get(0).getMessage()).contains("bigtable.s3nsapis.fr:443");
    } finally {
      ctx.close();
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "bigtable.us-central1.rep.googleapis.com:443",
        "bigtable.us-central1.rep.mtls.googleapis.com:443",
        "bigtable.us-central1.mtls.rep.googleapis.com:443",
        "bigtable-mypsc.p.googleapis.com:443",
        "bigtable-mypsc.p.mtls.googleapis.com:443",
        "bigtable-mypsc.mtls.p.googleapis.com:443",
        "private.googleapis.com:443",
        "private.mtls.googleapis.com:443",
        "restricted.googleapis.com:443",
        "restricted.mtls.googleapis.com:443"
      })
  void testUnsupportedInUniverseEndpointsDisableBuiltinMetricsWithTargetedWarning(String endpoint)
      throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint(endpoint)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      String msg = warnings.get(0).getMessage();
      assertThat(msg).contains(endpoint);
      assertThat(msg).contains("setMetricsEndpoint");
      assertThat(msg).doesNotContain("setUniverseDomain");
      assertThat(msg).doesNotContain("GOOGLE_CLOUD_UNIVERSE_DOMAIN");
    } finally {
      ctx.close();
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "googleapis.com:443",
        ".googleapis.com:443",
        "mtls.googleapis.com:443",
        "bigtable.googleapis.com.:443",
        "localhost:8086",
        "bigtable.googleapis.com:8443",
        "https://bigtable.googleapis.com:443",
        "bigtable.googleapis.com:443/path",
        "user@bigtable.googleapis.com:443",
        "bigtable.googleapis.com:443 ",
        "bigtable.googleapis.com:notaport",
        "[bigtable.googleapis.com]:443",
        "bigtable.googleapis.com:"
      })
  void testNonStandardAndMalformedEndpointsDisableBuiltinMetrics(String endpoint) throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint(endpoint)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      String msg = warnings.get(0).getMessage();
      assertThat(msg).contains(endpoint);
      assertThat(msg).contains("not in universe domain");
      assertThat(msg).contains("setUniverseDomain");
      assertThat(msg).contains("GOOGLE_CLOUD_UNIVERSE_DOMAIN");
      assertThat(msg).contains("setMetricsEndpoint");
    } finally {
      ctx.close();
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "batch-bigtable.googleapis.com:443",
        "bigtable.mtls.googleapis.com:443",
        "bigtable.googleapis.com:443"
      })
  void testNonGduUniverseRejectsGduEndpointsWithOutsideUniverseWarning(String endpoint)
      throws Exception {
    Credentials creds = createMockCredentials("s3nsapis.fr");
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setUniverseDomain("s3nsapis.fr")
            .setEndpoint(endpoint)
            .setMtlsEndpoint(null)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      String msg = warnings.get(0).getMessage();
      assertThat(msg).contains(endpoint);
      assertThat(msg).contains("not in universe domain 's3nsapis.fr'");
      assertThat(msg).contains("setUniverseDomain");
      assertThat(msg).contains("GOOGLE_CLOUD_UNIVERSE_DOMAIN");
      assertThat(msg).contains("setMetricsEndpoint");
    } finally {
      ctx.close();
    }
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "bigtable.us-central1.rep.s3nsapis.fr:443",
        "bigtable.us-central1.rep.mtls.s3nsapis.fr:443",
        "bigtable-mypsc.p.s3nsapis.fr:443",
        "bigtable-mypsc.p.mtls.s3nsapis.fr:443",
        "private.s3nsapis.fr:443",
        "private.mtls.s3nsapis.fr:443",
        "restricted.s3nsapis.fr:443",
        "restricted.mtls.s3nsapis.fr:443"
      })
  void testNonGduUniverseRejectsUnsupportedInUniverseEndpointsWithTargetedWarning(String endpoint)
      throws Exception {
    Credentials creds = createMockCredentials("s3nsapis.fr");
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setUniverseDomain("s3nsapis.fr")
            .setEndpoint(endpoint)
            .setMtlsEndpoint(null)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      List<LogRecord> warnings = logHandler.recordsAtLevel(Level.WARNING);
      assertThat(warnings).hasSize(1);
      String msg = warnings.get(0).getMessage();
      assertThat(msg).contains(endpoint);
      assertThat(msg).contains("setMetricsEndpoint");
      assertThat(msg).doesNotContain("setUniverseDomain");
      assertThat(msg).doesNotContain("GOOGLE_CLOUD_UNIVERSE_DOMAIN");
    } finally {
      ctx.close();
    }
  }

  @Test
  void testCustomEndpointWithExplicitMetricsEndpointEnablesBuiltinMetrics() throws Exception {
    Credentials creds = createMockCredentials();
    String monitoringEndpoint = "monitoring.s3nsapis.fr:443";
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .setMetricsEndpoint(monitoringEndpoint)
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).credentials).isSameInstanceAs(creds);
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isEqualTo(monitoringEndpoint);
      assertThat(capturedOtelCalls.get(0).universeDomain)
          .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testCustomEndpointWithBlankMetricsEndpointDisablesBuiltinMetrics() throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .setMetricsEndpoint("   ")
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).hasSize(1);
    } finally {
      ctx.close();
    }
  }

  @Test
  void testDisableInternalMetricsOverridesExplicitMetricsEndpoint() throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setMetricsEndpoint("monitoring.s3nsapis.fr:443")
            .disableInternalMetrics()
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
      assertThat(logHandler.recordsAtLevel(Level.WARNING)).isEmpty();
    } finally {
      ctx.close();
    }
  }

  @Test
  void testToBuilderReevaluatesEndpointGuard() throws Exception {
    Credentials creds = createMockCredentials();
    EnhancedBigtableStubSettings customEndpointSettings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .build();

    BigtableClientContext disabledCtx =
        BigtableClientContext.create(
            customEndpointSettings,
            Tags.getTagger(),
            Stats.getStatsRecorder(),
            capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
    } finally {
      disabledCtx.close();
    }

    // Re-evaluating with explicit metricsEndpoint enables built-in metrics.
    capturedOtelCalls.clear();
    EnhancedBigtableStubSettings explicitMetricsSettings =
        customEndpointSettings.toBuilder().setMetricsEndpoint("monitoring.s3nsapis.fr:443").build();
    BigtableClientContext explicitMetricsCtx =
        BigtableClientContext.create(
            explicitMetricsSettings,
            Tags.getTagger(),
            Stats.getStatsRecorder(),
            capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).universeDomain)
          .isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isEqualTo("monitoring.s3nsapis.fr:443");
    } finally {
      explicitMetricsCtx.close();
    }

    // Re-evaluating from custom channel-provider endpoint by setting matching universeDomain
    // enables built-in metrics.
    capturedOtelCalls.clear();
    InstantiatingGrpcChannelProvider tpcChannelProvider =
        InstantiatingGrpcChannelProvider.newBuilder()
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .setChannelPoolSettings(ChannelPoolSettings.staticallySized(1))
            .build();
    EnhancedBigtableStubSettings channelProviderCustomSettings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setTransportChannelProvider(tpcChannelProvider)
            .setDirectPathConfig(DirectPathConfig.FORCED_OFF)
            .build();
    BigtableClientContext channelDisabledCtx =
        BigtableClientContext.create(
            channelProviderCustomSettings,
            Tags.getTagger(),
            Stats.getStatsRecorder(),
            capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();
    } finally {
      channelDisabledCtx.close();
    }

    capturedOtelCalls.clear();
    Credentials tpcCreds = createMockCredentials("s3nsapis.fr");
    EnhancedBigtableStubSettings tpcSettings =
        channelProviderCustomSettings.toBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(tpcCreds))
            .setUniverseDomain("s3nsapis.fr")
            .build();
    BigtableClientContext tpcCtx =
        BigtableClientContext.create(
            tpcSettings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).universeDomain).isEqualTo("s3nsapis.fr");
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isNull();
    } finally {
      tpcCtx.close();
    }

    // Re-evaluating from custom endpoint back to standard TPC via setUniverseDomain enables
    // built-in metrics.
    capturedOtelCalls.clear();
    EnhancedBigtableStubSettings clearedToTpcSettings =
        customEndpointSettings.toBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(tpcCreds))
            .setEndpoint(null)
            .setMtlsEndpoint(null)
            .setUniverseDomain("s3nsapis.fr")
            .build();
    BigtableClientContext clearedToTpcCtx =
        BigtableClientContext.create(
            clearedToTpcSettings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).hasSize(1);
      assertThat(capturedOtelCalls.get(0).universeDomain).isEqualTo("s3nsapis.fr");
      assertThat(capturedOtelCalls.get(0).metricsEndpoint).isNull();
    } finally {
      clearedToTpcCtx.close();
    }
  }

  @Test
  void testCustomEndpointDoesNotDisableCustomOpenTelemetryMetricsProvider() throws Exception {
    Credentials creds = createMockCredentials();
    InMemoryMetricReader userReader = InMemoryMetricReader.create();
    OpenTelemetrySdk userOtel =
        OpenTelemetrySdk.builder()
            .setMeterProvider(SdkMeterProvider.builder().registerMetricReader(userReader).build())
            .build();

    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder()
            .setCredentialsProvider(FixedCredentialsProvider.create(creds))
            .setEndpoint("bigtable.s3nsapis.fr:443")
            .setMetricsProvider(CustomOpenTelemetryMetricsProvider.create(userOtel))
            .build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedOtelCalls).isEmpty();

      // Verify classic GAX tracer path still records to userOtel when built-in metrics are
      // disabled.
      ApiTracer classicTracer =
          ctx.getClientContext()
              .getTracerFactory()
              .newTracer(null, SpanName.of("Bigtable", "MutateRow"), OperationType.Unary);
      classicTracer.attemptStarted(null, 0);
      classicTracer.attemptSucceeded();
      classicTracer.operationSucceeded();

      assertThat(userReader.collectAllMetrics())
          .comparingElementsUsing(METRIC_DATA_NAME)
          .containsAtLeast(TableAttemptLatency.NAME, TableOperationLatency.NAME);
    } finally {
      ctx.close();
      userOtel.close();
    }
  }

  @Test
  void testClassifyEndpointEdgeCases() {
    assertThat(BigtableClientContext.classifyEndpoint(null, "googleapis.com"))
        .isEqualTo(EndpointStatus.OUTSIDE_UNIVERSE);
    assertThat(BigtableClientContext.classifyEndpoint("", "googleapis.com"))
        .isEqualTo(EndpointStatus.OUTSIDE_UNIVERSE);
    assertThat(BigtableClientContext.classifyEndpoint("   ", "googleapis.com"))
        .isEqualTo(EndpointStatus.OUTSIDE_UNIVERSE);
    assertThat(BigtableClientContext.classifyEndpoint("bigtable.googleapis.com:443", null))
        .isEqualTo(EndpointStatus.OUTSIDE_UNIVERSE);
    assertThat(BigtableClientContext.classifyEndpoint("bigtable.googleapis.com:443", " "))
        .isEqualTo(EndpointStatus.OUTSIDE_UNIVERSE);
    assertThat(BigtableClientContext.classifyEndpoint("BIGTABLE.S3NSAPIS.FR:443", "S3NSAPIS.FR"))
        .isEqualTo(EndpointStatus.SUPPORTED);
    assertThat(
            BigtableClientContext.classifyEndpoint(
                "custom-bigtable.s3nsapis.fr:443", "s3nsapis.fr"))
        .isEqualTo(EndpointStatus.SUPPORTED);
    assertThat(
            BigtableClientContext.classifyEndpoint(
                "bigtable.us-central1.rep.googleapis.com:443", "googleapis.com"))
        .isEqualTo(EndpointStatus.UNSUPPORTED_IN_UNIVERSE);
  }

  private static class RetryableIOException extends IOException implements Retryable {
    RetryableIOException(String message) {
      super(message);
    }

    @Override
    public boolean isRetryable() {
      return true;
    }

    @Override
    public int getRetryCount() {
      return 1;
    }
  }

  @Test
  @SuppressWarnings("deprecation")
  void testMismatchedUniverseDomainFailsBeforeStartupRpcs() throws Exception {
    AtomicInteger pingAndWarmCount = new AtomicInteger();
    AtomicInteger getClientConfigCount = new AtomicInteger();
    Server server =
        FakeServiceBuilder.create(
                new BigtableGrpc.BigtableImplBase() {
                  @Override
                  public void pingAndWarm(
                      PingAndWarmRequest request,
                      StreamObserver<PingAndWarmResponse> responseObserver) {
                    pingAndWarmCount.incrementAndGet();
                    responseObserver.onNext(PingAndWarmResponse.getDefaultInstance());
                    responseObserver.onCompleted();
                  }

                  @Override
                  public void getClientConfiguration(
                      GetClientConfigurationRequest request,
                      StreamObserver<ClientConfiguration> responseObserver) {
                    getClientConfigCount.incrementAndGet();
                    responseObserver.onNext(ClientConfiguration.getDefaultInstance());
                    responseObserver.onCompleted();
                  }
                })
            .start();

    try {
      AtomicInteger metadataFetchCount = new AtomicInteger();
      Credentials tpcCreds =
          new OAuth2Credentials(new AccessToken("fake-tpc-token", null)) {
            @Override
            public String getUniverseDomain() {
              return "s3nsapis.fr";
            }

            @Override
            public Map<String, List<String>> getRequestMetadata(URI uri) throws IOException {
              metadataFetchCount.incrementAndGet();
              return super.getRequestMetadata(uri);
            }
          };

      EnhancedBigtableStubSettings settings =
          EnhancedBigtableStubSettings.newBuilder()
              .setProjectId("fake-project")
              .setInstanceId("fake-instance")
              .setAppProfileId("fake-app-profile")
              .setEndpoint("localhost:" + server.getPort())
              .setCredentialsProvider(FixedCredentialsProvider.create(tpcCreds))
              .setTransportChannelProvider(
                  InstantiatingGrpcChannelProvider.newBuilder()
                      .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                      .build())
              .setBackgroundExecutorProvider(FixedExecutorProvider.create(executor))
              .setRefreshingChannel(true)
              .setSessionsEnabled(true)
              .build();

      UnauthenticatedException ex =
          assertThrows(
              UnauthenticatedException.class,
              () ->
                  BigtableClientContext.create(
                      settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory));
      assertThat(ex).hasMessageThat().contains("googleapis.com");
      assertThat(ex).hasMessageThat().contains("s3nsapis.fr");
      assertThat(pingAndWarmCount.get()).isEqualTo(0);
      assertThat(getClientConfigCount.get()).isEqualTo(0);
      assertThat(metadataFetchCount.get()).isEqualTo(0);
      assertThat(capturedOtelCalls).isEmpty();
    } finally {
      server.shutdownNow();
    }
  }

  @Test
  @SuppressWarnings("deprecation")
  void testMatchingUniverseDomainAllowsStartupRpcs() throws Exception {
    AtomicInteger pingAndWarmCount = new AtomicInteger();
    AtomicInteger getClientConfigCount = new AtomicInteger();
    Server server =
        FakeServiceBuilder.create(
                new BigtableGrpc.BigtableImplBase() {
                  @Override
                  public void pingAndWarm(
                      PingAndWarmRequest request,
                      StreamObserver<PingAndWarmResponse> responseObserver) {
                    pingAndWarmCount.incrementAndGet();
                    responseObserver.onNext(PingAndWarmResponse.getDefaultInstance());
                    responseObserver.onCompleted();
                  }

                  @Override
                  public void getClientConfiguration(
                      GetClientConfigurationRequest request,
                      StreamObserver<ClientConfiguration> responseObserver) {
                    getClientConfigCount.incrementAndGet();
                    responseObserver.onNext(ClientConfiguration.getDefaultInstance());
                    responseObserver.onCompleted();
                  }
                })
            .start();

    try {
      Credentials tpcCreds =
          new OAuth2Credentials(new AccessToken("fake-tpc-token", null)) {
            @Override
            public String getUniverseDomain() {
              return "s3nsapis.fr";
            }
          };

      EnhancedBigtableStubSettings settings =
          EnhancedBigtableStubSettings.newBuilder()
              .setProjectId("fake-project")
              .setInstanceId("fake-instance")
              .setAppProfileId("fake-app-profile")
              .setUniverseDomain("s3nsapis.fr")
              .setEndpoint("localhost:" + server.getPort())
              .setMtlsEndpoint(null)
              .setCredentialsProvider(FixedCredentialsProvider.create(tpcCreds))
              .setTransportChannelProvider(
                  InstantiatingGrpcChannelProvider.newBuilder()
                      .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
                      .build())
              .setBackgroundExecutorProvider(FixedExecutorProvider.create(executor))
              .setRefreshingChannel(true)
              .setSessionsEnabled(true)
              .build();

      BigtableClientContext ctx =
          BigtableClientContext.create(
              settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
      try {
        assertThat(pingAndWarmCount.get()).isGreaterThan(0);
        assertThat(getClientConfigCount.get()).isGreaterThan(0);
      } finally {
        ctx.close();
      }
    } finally {
      server.shutdownNow();
    }
  }

  @Test
  void testValidateUniverseDomain_nullCredentialsNonGduThrows() {
    assertThrows(
        UnauthenticatedException.class,
        () -> BigtableClientContext.validateUniverseDomain("s3nsapis.fr", null));
  }

  @Test
  void testValidateUniverseDomain_gdchAndComputeEngineSkipValidation() throws IOException {
    BigtableClientContext.validateUniverseDomain(
        "s3nsapis.fr", mock(GdchCredentials.class, withSettings().withoutAnnotations()));
    BigtableClientContext.validateUniverseDomain(
        "s3nsapis.fr", mock(ComputeEngineCredentials.class, withSettings().withoutAnnotations()));
  }

  @Test
  void testValidateUniverseDomain_ioExceptionMapsToUnavailableOrUnauthenticated()
      throws IOException {
    Credentials retryableCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(retryableCreds.getUniverseDomain()).thenThrow(new RetryableIOException("transient"));
    assertThrows(
        UnavailableException.class,
        () ->
            BigtableClientContext.validateUniverseDomain(
                Credentials.GOOGLE_DEFAULT_UNIVERSE, retryableCreds));

    Credentials fatalCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(fatalCreds.getUniverseDomain()).thenThrow(new IOException("fatal"));
    assertThrows(
        UnauthenticatedException.class,
        () ->
            BigtableClientContext.validateUniverseDomain(
                Credentials.GOOGLE_DEFAULT_UNIVERSE, fatalCreds));
  }

  @SuppressWarnings("deprecation")
  private EnhancedBigtableStubSettings.Builder baseSettingsBuilder() {
    ManagedChannel managedChannel = mock(ManagedChannel.class, withSettings().withoutAnnotations());
    return EnhancedBigtableStubSettings.newBuilder()
        .setProjectId("fake-project")
        .setInstanceId("fake-instance")
        .setAppProfileId("fake-app-profile")
        .setTransportChannelProvider(
            FixedTransportChannelProvider.create(GrpcTransportChannel.create(managedChannel)))
        .setBackgroundExecutorProvider(FixedExecutorProvider.create(executor))
        .setRefreshingChannel(false)
        .setSessionsEnabled(false);
  }

  private static Credentials createMockCredentials() throws IOException {
    return createMockCredentials(Credentials.GOOGLE_DEFAULT_UNIVERSE);
  }

  private static Credentials createMockCredentials(String universeDomain) throws IOException {
    Credentials creds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(creds.getMetricsCredentialType()).thenReturn(CredentialTypeForMetrics.DO_NOT_SEND);
    when(creds.getUniverseDomain()).thenReturn(universeDomain);
    return creds;
  }

  private static ServiceAccountJwtAccessCredentials createServiceAccountJwtCredentials()
      throws NoSuchAlgorithmException {
    return createServiceAccountJwtCredentials(Credentials.GOOGLE_DEFAULT_UNIVERSE);
  }

  private static ServiceAccountJwtAccessCredentials createServiceAccountJwtCredentials(
      String universeDomain) throws NoSuchAlgorithmException {
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    KeyPair keyPair = keyGen.genKeyPair();
    return ServiceAccountJwtAccessCredentials.newBuilder()
        .setClientId("fake-client-id")
        .setClientEmail("fake@example.com")
        .setPrivateKey(keyPair.getPrivate())
        .setPrivateKeyId("fake-private-key-id")
        .setUniverseDomain(universeDomain)
        .build();
  }

  private static Object extractJwtAudience(Map<String, List<String>> requestMetadata)
      throws IOException {
    List<String> authHeaders = requestMetadata.get("Authorization");
    assertThat(authHeaders).isNotNull();
    assertThat(authHeaders).hasSize(1);
    String authValue = authHeaders.get(0);
    String bearerPrefix = "Bearer ";
    assertThat(authValue).startsWith(bearerPrefix);
    String jwt = authValue.substring(bearerPrefix.length());
    JsonWebSignature parsed = JsonWebSignature.parse(GsonFactory.getDefaultInstance(), jwt);
    return parsed.getPayload().getAudience();
  }
}

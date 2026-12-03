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
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.api.gax.rpc.UnauthenticatedException;
import com.google.api.gax.rpc.UnavailableException;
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
import com.google.cloud.bigtable.data.v2.FakeServiceBuilder;
import com.google.cloud.bigtable.data.v2.internal.JwtCredentialsWithAudience;
import com.google.cloud.bigtable.data.v2.stub.BigtableClientContext.BuiltinOtelFactory;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.stub.StreamObserver;
import io.opencensus.stats.Stats;
import io.opencensus.tags.Tags;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigtableClientContextTest {

  private static final URI MONITORING_URI =
      URI.create("https://monitoring.googleapis.com/google.monitoring.v3.MetricService");
  private static final URI BIGTABLE_DATA_URI =
      URI.create("https://bigtable.googleapis.com/google.bigtable.v2.Bigtable");

  private ScheduledExecutorService executor;
  private List<Credentials> capturedMetricsCredentials;
  private BuiltinOtelFactory capturingOtelFactory;

  @BeforeEach
  void setUp() {
    executor = Executors.newSingleThreadScheduledExecutor();
    capturedMetricsCredentials = new ArrayList<>();
    capturingOtelFactory =
        (metricRegistry, clientInfo, defaultCredentials, metricsEndpoint, universeDomain, exec) -> {
          capturedMetricsCredentials.add(defaultCredentials);
          return null;
        };
  }

  @AfterEach
  void tearDown() {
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
      assertThat(capturedMetricsCredentials).hasSize(1);

      Credentials metricsCredentials = capturedMetricsCredentials.get(0);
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
      assertThat(capturedMetricsCredentials).hasSize(1);

      Credentials metricsCredentials = capturedMetricsCredentials.get(0);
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
    Credentials nonJwtCreds = mock(Credentials.class, withSettings().withoutAnnotations());
    when(nonJwtCreds.getMetricsCredentialType()).thenReturn(CredentialTypeForMetrics.DO_NOT_SEND);
    when(nonJwtCreds.getUniverseDomain()).thenReturn(Credentials.GOOGLE_DEFAULT_UNIVERSE);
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
      assertThat(capturedMetricsCredentials).hasSize(1);
      assertThat(capturedMetricsCredentials.get(0)).isSameInstanceAs(nonJwtCreds);
      assertThat(ctx.getClientContext().getCredentials()).isSameInstanceAs(nonJwtCreds);
    } finally {
      ctx.close();
    }
  }

  @Test
  void testNullCredentials() throws Exception {
    EnhancedBigtableStubSettings settings =
        baseSettingsBuilder().setCredentialsProvider(NoCredentialsProvider.create()).build();

    BigtableClientContext ctx =
        BigtableClientContext.create(
            settings, Tags.getTagger(), Stats.getStatsRecorder(), capturingOtelFactory);
    try {
      assertThat(capturedMetricsCredentials).containsExactly((Credentials) null);
      assertThat(ctx.getClientContext().getCredentials()).isNull();
    } finally {
      ctx.close();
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
    assertThat(capturedMetricsCredentials).isEmpty();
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
      assertThat(capturedMetricsCredentials).isEmpty();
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

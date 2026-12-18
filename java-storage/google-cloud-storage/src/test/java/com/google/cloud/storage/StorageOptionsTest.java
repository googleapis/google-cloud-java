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

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertThrows;

import com.google.api.gax.rpc.EndpointContext;
import com.google.auth.Credentials;
import com.google.auth.ServiceAccountSigner;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.Storage.SignUrlOption;
import com.google.common.collect.ImmutableMap;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Test;

public final class StorageOptionsTest {

  @FunctionalInterface
  private interface BuilderConsumer {
    void accept(StorageOptions.Builder builder) throws Exception;
  }

  private static void forEachTransport(BuilderConsumer consumer) throws Exception {
    consumer.accept(HttpStorageOptions.http());
    consumer.accept(GrpcStorageOptions.grpc());
  }

  @After
  public void tearDown() {
    StorageMetricsConfig.resetResolversForTesting();
    StorageOptions.resetEnvResolverForTesting();
  }

  @Test
  public void defaultState_metricsDisabled() throws Exception {
    forEachTransport(
        builder -> {
          StorageOptions options = builder.build();
          assertThat(options.isEnableOtelMetrics()).isFalse();
          assertThat(options.isEnableOtelDebugMetrics()).isFalse();
          assertThat(options.getMeterProvider()).isNull();
          assertThat(options.getMetricInterval()).isEqualTo(Duration.ofSeconds(60));
        });
  }

  @Test
  public void builder_explicitEnabling() throws Exception {
    MeterProvider mockMeterProvider = SdkMeterProvider.builder().build();
    Duration interval = Duration.ofSeconds(30);

    forEachTransport(
        builder -> {
          StorageOptions options =
              builder
                  .setEnableOtelMetrics(true)
                  .setEnableOtelDebugMetrics(true)
                  .setMeterProvider(mockMeterProvider)
                  .setMetricInterval(interval)
                  .build();
          assertThat(options.isEnableOtelMetrics()).isTrue();
          assertThat(options.isEnableOtelDebugMetrics()).isTrue();
          assertThat(options.getMeterProvider()).isSameInstanceAs(mockMeterProvider);
          assertThat(options.getMetricInterval()).isEqualTo(interval);

          StorageOptions rebuilt = options.toBuilder().build();
          assertThat(rebuilt.isEnableOtelMetrics()).isTrue();
          assertThat(rebuilt.isEnableOtelDebugMetrics()).isTrue();
          assertThat(rebuilt.getMeterProvider()).isSameInstanceAs(mockMeterProvider);
          assertThat(rebuilt.getMetricInterval()).isEqualTo(interval);
        });
  }

  @Test
  public void precedence_builderTakesPrecedenceOverEnv() throws Exception {
    Map<String, String> env = new HashMap<>();
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "true");
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_DEBUG_METRICS, "true");
    StorageMetricsConfig.setEnvResolverForTesting(env::get);

    forEachTransport(
        builder -> {
          StorageOptions disabled =
              builder.setEnableOtelMetrics(false).setEnableOtelDebugMetrics(false).build();
          assertThat(disabled.isEnableOtelMetrics()).isFalse();
          assertThat(disabled.isEnableOtelDebugMetrics()).isFalse();
        });

    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "false");
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_DEBUG_METRICS, "false");

    forEachTransport(
        builder -> {
          StorageOptions enabled =
              builder.setEnableOtelMetrics(true).setEnableOtelDebugMetrics(true).build();
          assertThat(enabled.isEnableOtelMetrics()).isTrue();
          assertThat(enabled.isEnableOtelDebugMetrics()).isTrue();
        });
  }

  @Test
  public void precedence_builderTakesPrecedenceOverDefaultWhenEnvUnset() throws Exception {
    Map<String, String> env = new HashMap<>();
    StorageMetricsConfig.setEnvResolverForTesting(env::get);

    forEachTransport(
        builder -> {
          StorageOptions enabled =
              builder.setEnableOtelMetrics(true).setEnableOtelDebugMetrics(true).build();
          assertThat(enabled.isEnableOtelMetrics()).isTrue();
          assertThat(enabled.isEnableOtelDebugMetrics()).isTrue();
        });

    forEachTransport(
        builder -> {
          StorageOptions disabled =
              builder.setEnableOtelMetrics(false).setEnableOtelDebugMetrics(false).build();
          assertThat(disabled.isEnableOtelMetrics()).isFalse();
          assertThat(disabled.isEnableOtelDebugMetrics()).isFalse();
        });
  }

  @Test
  public void debugMetricsGatedOnBaseMetrics_builder() throws Exception {
    forEachTransport(
        builder -> {
          StorageOptions debugOnly =
              builder.setEnableOtelMetrics(false).setEnableOtelDebugMetrics(true).build();
          assertThat(debugOnly.isEnableOtelMetrics()).isFalse();
          assertThat(debugOnly.isEnableOtelDebugMetrics()).isFalse();
        });

    forEachTransport(
        builder -> {
          StorageOptions both =
              builder.setEnableOtelMetrics(true).setEnableOtelDebugMetrics(true).build();
          assertThat(both.isEnableOtelMetrics()).isTrue();
          assertThat(both.isEnableOtelDebugMetrics()).isTrue();
        });
  }

  @Test
  public void debugMetricsGatedOnBaseMetrics_env() throws Exception {
    Map<String, String> env = new HashMap<>();
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_DEBUG_METRICS, "true");
    StorageMetricsConfig.setEnvResolverForTesting(env::get);

    // Base metrics unset (defaults to false) -> debug metrics should evaluate to false
    forEachTransport(
        builder -> {
          StorageOptions envDebugOnly = builder.build();
          assertThat(envDebugOnly.isEnableOtelMetrics()).isFalse();
          assertThat(envDebugOnly.isEnableOtelDebugMetrics()).isFalse();
        });

    // Base metrics explicitly false in env -> debug metrics should evaluate to false
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "false");
    forEachTransport(
        builder -> {
          StorageOptions envExplicitFalse = builder.build();
          assertThat(envExplicitFalse.isEnableOtelMetrics()).isFalse();
          assertThat(envExplicitFalse.isEnableOtelDebugMetrics()).isFalse();
        });

    // Base metrics enabled in env -> debug metrics should evaluate to true
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "true");
    forEachTransport(
        builder -> {
          StorageOptions envBoth = builder.build();
          assertThat(envBoth.isEnableOtelMetrics()).isTrue();
          assertThat(envBoth.isEnableOtelDebugMetrics()).isTrue();
        });
  }

  @Test
  public void permissiveBooleanParsing_trueValues() {
    String[] trueValues = {"1", "t", "T", "true", "TRUE", "True", "  true  "};
    for (String val : trueValues) {
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.parseBooleanValue(val, "TEST_VAR"))
          .isTrue();
      Map<String, String> env = new HashMap<>();
      env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, val);
      // When builderSetting is null, env var is parsed and respected
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, null))
          .isTrue();
      // When builderSetting is provided, builder takes precedence over env var
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, false))
          .isFalse();
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, true))
          .isTrue();
    }
  }

  @Test
  public void permissiveBooleanParsing_falseValues() {
    String[] falseValues = {"0", "f", "F", "false", "FALSE", "False", "  false  "};
    for (String val : falseValues) {
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.parseBooleanValue(val, "TEST_VAR"))
          .isFalse();
      Map<String, String> env = new HashMap<>();
      env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, val);
      // When builderSetting is null, env var is parsed and respected
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, null))
          .isFalse();
      // When builderSetting is provided, builder takes precedence over env var
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, true))
          .isTrue();
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, false))
          .isFalse();
    }
  }

  @Test
  public void permissiveBooleanParsing_invalidValuesFallback() {
    String[] invalidValues = {"invalid", "2", "yes", "no", "enabled", ""};
    for (String val : invalidValues) {
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.parseBooleanValue(val, "TEST_VAR"))
          .isNull();
      Map<String, String> env = new HashMap<>();
      env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, val);
      // Unrecognized values fall back to builder setting if provided
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, true))
          .isTrue();
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, false))
          .isFalse();
      // When builder setting is null, falls back to default false
      assertWithMessage("Failed for input value: '%s'", val)
          .that(StorageMetricsConfig.isEnableOtelMetrics(env::get, null))
          .isFalse();
    }
  }

  @Test
  public void permissiveBooleanParsing_nullHandled() {
    Map<String, String> emptyEnv = new HashMap<>();
    assertThat(StorageMetricsConfig.isEnableOtelMetrics(emptyEnv::get, null)).isFalse();
    assertThat(StorageMetricsConfig.parseBooleanValue(null, "TEST_VAR")).isNull();
  }

  @Test
  public void toBuilder_doesNotBakeInEnvironmentVariable() throws Exception {
    Map<String, String> env = new HashMap<>();

    forEachTransport(
        builder -> {
          env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "true");
          env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_DEBUG_METRICS, "true");
          StorageMetricsConfig.setEnvResolverForTesting(env::get);

          StorageOptions options = builder.build();
          assertThat(options.isEnableOtelMetrics()).isTrue();
          assertThat(options.isEnableOtelDebugMetrics()).isTrue();

          // Clear environment variable and rebuild
          env.clear();
          StorageOptions rebuilt = options.toBuilder().build();
          assertThat(rebuilt.isEnableOtelMetrics()).isFalse();
          assertThat(rebuilt.isEnableOtelDebugMetrics()).isFalse();
        });
  }

  @Test
  public void environmentVariableJava() throws Exception {
    Map<String, String> env = new HashMap<>();
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_METRICS_JAVA, "true");
    env.put(StorageMetricsConfig.ENV_ENABLE_OTEL_DEBUG_METRICS, "true");
    StorageMetricsConfig.setEnvResolverForTesting(env::get);

    forEachTransport(
        builder -> {
          StorageOptions options = builder.build();
          assertThat(options.isEnableOtelMetrics()).isTrue();
          assertThat(options.isEnableOtelDebugMetrics()).isTrue();
        });
  }

  @Test
  public void setMetricInterval_rejectsNullZeroOrNegative() throws Exception {
    forEachTransport(
        builder -> {
          assertThrows(
              IllegalArgumentException.class,
              () -> builder.setMetricInterval(Duration.ofSeconds(-1)));
          assertThrows(
              IllegalArgumentException.class, () -> builder.setMetricInterval(Duration.ZERO));
          assertThrows(IllegalArgumentException.class, () -> builder.setMetricInterval(null));
        });
  }

  @Test
  public void setMetricInterval_rejectsSubSixtySecondsWithoutCustomProvider() throws Exception {
    // Reject intervals < 60s when meterProvider == null (SDK-owned Cloud Monitoring exporter)
    forEachTransport(
        builder -> {
          assertThrows(
              IllegalArgumentException.class,
              () -> builder.setMetricInterval(Duration.ofSeconds(59)).build());
          assertThrows(
              IllegalArgumentException.class,
              () -> builder.setMetricInterval(Duration.ofSeconds(30)).build());
        });
  }

  @Test
  public void setMetricInterval_acceptsSixtySecondsOrGreaterWithDefaultProvider() throws Exception {
    forEachTransport(
        builder -> {
          StorageOptions options = builder.setMetricInterval(Duration.ofSeconds(60)).build();
          assertThat(options.getMetricInterval()).isEqualTo(Duration.ofSeconds(60));
        });
  }

  @Test
  public void setMetricInterval_acceptsSubSixtySecondsWithCustomMeterProvider() throws Exception {
    MeterProvider customMeterProvider = SdkMeterProvider.builder().build();

    forEachTransport(
        builder -> {
          StorageOptions customOptions =
              builder
                  .setMeterProvider(customMeterProvider)
                  .setMetricInterval(Duration.ofSeconds(30))
                  .build();
          assertThat(customOptions.getMetricInterval()).isEqualTo(Duration.ofSeconds(30));
        });
  }

  @Test
  public void setMetricInterval_acceptsSubSixtySecondsWithCustomOpenTelemetry() throws Exception {
    OpenTelemetry customOtel = OpenTelemetry.noop();

    forEachTransport(
        builder -> {
          StorageOptions customOptionsOtel =
              builder
                  .setOpenTelemetry(customOtel)
                  .setMetricInterval(Duration.ofSeconds(30))
                  .build();
          assertThat(customOptionsOtel.getMetricInterval()).isEqualTo(Duration.ofSeconds(30));
        });
  }

  @Test
  public void serializationRoundTrip_customMeterProviderDoesNotCarryOver() throws Exception {
    MeterProvider customMeterProvider = SdkMeterProvider.builder().build();

    forEachTransport(
        builder -> {
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setMeterProvider(customMeterProvider).build();

          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(options);
          }

          StorageOptions deserialized;
          try (ObjectInputStream ois =
              new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (StorageOptions) ois.readObject();
          }

          assertThat(deserialized).isNotNull();
          assertThat(deserialized.isEnableOtelMetrics()).isTrue();
          // Transient meterProvider does not carry over; returns null
          assertThat(deserialized.getMeterProvider()).isNull();
        });
  }

  @Test
  public void serializationRoundTrip_customMeterProviderWithSub60sInterval_clampsToSixtySeconds()
      throws Exception {
    MeterProvider customMeterProvider = SdkMeterProvider.builder().build();

    forEachTransport(
        builder -> {
          StorageOptions options =
              builder
                  .setMeterProvider(customMeterProvider)
                  .setMetricInterval(Duration.ofSeconds(30))
                  .build();
          assertThat(options.getMetricInterval()).isEqualTo(Duration.ofSeconds(30));

          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(options);
          }

          StorageOptions deserialized;
          try (ObjectInputStream ois =
              new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (StorageOptions) ois.readObject();
          }

          assertThat(deserialized).isNotNull();
          assertThat(deserialized.getMeterProvider()).isNull();
          assertThat(deserialized.getMetricInterval()).isEqualTo(Duration.ofSeconds(60));
        });
  }

  @Test
  public void deserializationWithNullMetricInterval_defaultsToSixtySeconds() throws Exception {
    Field builderField = StorageOptions.Builder.class.getDeclaredField("metricInterval");
    builderField.setAccessible(true);

    forEachTransport(
        builder -> {
          StorageOptions defaultOptions = builder.build();
          builderField.set(builder, null);
          StorageOptions optionsWithNullInterval = builder.build();

          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(optionsWithNullInterval);
          }

          StorageOptions deserialized;
          try (ObjectInputStream ois =
              new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = (StorageOptions) ois.readObject();
          }

          assertThat(deserialized).isNotNull();
          // Verify NPE guard defaults to 60 seconds
          assertThat(deserialized.getMetricInterval()).isEqualTo(Duration.ofSeconds(60));
          // Verify equals and hashCode match a default instance
          assertThat(deserialized).isEqualTo(defaultOptions);
          assertThat(defaultOptions).isEqualTo(deserialized);
          assertThat(deserialized.hashCode()).isEqualTo(defaultOptions.hashCode());
        });
  }

  @Test
  public void meterProvider_usedWhenExplicitlySet() throws Exception {
    MeterProvider customMeterProvider = SdkMeterProvider.builder().build();
    forEachTransport(
        builder -> {
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setMeterProvider(customMeterProvider).build();
          StorageClientMetrics metrics = options.getStorageClientMetrics();
          assertThat(metrics).isNotNull();
        });
  }

  @Test
  public void customOpenTelemetry_meterProviderUsedWhenConfigured() throws Exception {
    SdkMeterProvider sdkMeterProvider = SdkMeterProvider.builder().build();
    OpenTelemetry customOtel =
        OpenTelemetrySdk.builder().setMeterProvider(sdkMeterProvider).build();
    forEachTransport(
        builder -> {
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setOpenTelemetry(customOtel).build();
          assertThat(options.isCustomOpenTelemetryConfigured()).isTrue();
          StorageClientMetrics metrics = options.getStorageClientMetrics();
          assertThat(metrics).isNotNull();
        });
  }

  @Test
  public void getStorageClientMetrics_initializedOnceWhenMetricsAreNotExported() throws Exception {
    forEachTransport(
        builder -> {
          AtomicInteger universeDomainRequests = new AtomicInteger();
          Credentials credentials =
              new GoogleCredentials() {
                @Override
                public String getUniverseDomain() {
                  universeDomainRequests.incrementAndGet();
                  return "another-universe.com";
                }
              };
          StorageOptions options =
              builder
                  .setProjectId("project")
                  .setCredentials(credentials)
                  .setEnableOtelMetrics(true)
                  .build();

          assertThat(options.getStorageClientMetrics()).isNull();
          assertThat(options.getStorageClientMetrics()).isNull();
          assertThat(universeDomainRequests.get()).isEqualTo(1);
        });
  }

  @Test
  public void closeStorageClientMetrics_cleansUpMetricsAndClosesSdkOwnedProvider()
      throws Exception {
    Field metricsField = StorageOptions.class.getDeclaredField("storageClientMetrics");
    metricsField.setAccessible(true);

    forEachTransport(
        builder -> {
          StorageClientMetricsTest.TestMetricReader reader =
              new StorageClientMetricsTest.TestMetricReader();
          SdkMeterProvider mockOwnedProvider =
              SdkMeterProvider.builder().registerMetricReader(reader).build();
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setMeterProvider(mockOwnedProvider).build();
          StorageClientMetrics metrics =
              StorageClientMetrics.create(mockOwnedProvider, mockOwnedProvider, true, false);
          metricsField.set(options, metrics);

          options.closeStorageClientMetrics();

          assertThat(options.getStorageClientMetrics()).isNull();
          assertThat(reader.shutdownCalled.get()).isTrue();
        });
  }

  @Test
  public void closeStorageClientMetrics_doesNotFailOnUserSuppliedMeterProvider() throws Exception {
    forEachTransport(
        builder -> {
          StorageClientMetricsTest.TestMetricReader reader =
              new StorageClientMetricsTest.TestMetricReader();
          MeterProvider userProvider =
              SdkMeterProvider.builder().registerMetricReader(reader).build();
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setMeterProvider(userProvider).build();
          assertThat(options.getStorageClientMetrics()).isNotNull();

          options.closeStorageClientMetrics();

          assertThat(options.getStorageClientMetrics()).isNull();
          assertThat(reader.shutdownCalled.get()).isFalse();
        });
  }

  @Test
  public void releaseStorageClientMetrics_closesOwnedProviderAndAllowsReinitialization()
      throws Exception {
    Field metricsField = StorageOptions.class.getDeclaredField("storageClientMetrics");
    metricsField.setAccessible(true);

    forEachTransport(
        builder -> {
          StorageClientMetricsTest.TestMetricReader reader =
              new StorageClientMetricsTest.TestMetricReader();
          SdkMeterProvider mockOwnedProvider =
              SdkMeterProvider.builder().registerMetricReader(reader).build();
          StorageOptions options =
              builder.setEnableOtelMetrics(true).setMeterProvider(mockOwnedProvider).build();
          assertThat(options.acquireStorageClientMetrics()).isNotNull();
          StorageClientMetrics metrics =
              StorageClientMetrics.create(
                  mockOwnedProvider,
                  mockOwnedProvider,
                  /* enableOtelMetrics= */ true,
                  /* enableOtelDebugMetrics= */ true);
          metricsField.set(options, metrics);
          assertThat(options.hasInitializedStorageClientMetrics()).isTrue();

          options.releaseStorageClientMetrics(metrics);

          assertThat(reader.shutdownCalled.get()).isTrue();
          assertThat(options.hasInitializedStorageClientMetrics()).isFalse();
          // Unlike closeStorageClientMetrics(), release allows subsequent re-initialization.
          StorageClientMetrics reinitialized = options.getStorageClientMetrics();
          assertThat(reinitialized).isNotNull();
          assertThat(reinitialized).isNotSameInstanceAs(metrics);
          assertThat(options.hasInitializedStorageClientMetrics()).isTrue();
        });
  }

  @Test
  public void releaseStorageClientMetrics_keepsMetricsReturnedByGetStorageClientMetrics()
      throws Exception {
    forEachTransport(
        builder -> {
          StorageOptions options =
              builder
                  .setEnableOtelMetrics(true)
                  .setMeterProvider(SdkMeterProvider.builder().build())
                  .build();
          StorageClientMetrics acquired = options.acquireStorageClientMetrics();
          assertThat(options.getStorageClientMetrics()).isSameInstanceAs(acquired);

          options.releaseStorageClientMetrics(acquired);

          assertThat(options.hasInitializedStorageClientMetrics()).isTrue();
        });
  }

  @Test
  public void resolvesDefaultHostFromConfiguredUniverseDomain() throws Exception {
    Map<String, String> env = new HashMap<>();
    env.put(EndpointContext.GOOGLE_CLOUD_UNIVERSE_DOMAIN, "custom.example.com");
    StorageOptions.setEnvResolverForTesting(env::get);

    HttpStorageOptions httpOptions = StorageOptions.http().setProjectId("test-proj").build();
    assertThat(httpOptions.getUniverseDomain()).isNull();
    assertThat(httpOptions.getHost()).isEqualTo("https://storage.custom.example.com/");
    assertThat(httpOptions.resolveUniverseDomain()).isEqualTo("custom.example.com");

    forEachTransport(
        builder -> {
          IllegalArgumentException explicitEmptyError =
              assertThrows(
                  IllegalArgumentException.class,
                  () ->
                      builder
                          .setProjectId("test-proj")
                          .setHost("http://localhost:8080")
                          .setUniverseDomain("")
                          .build());
          assertThat(explicitEmptyError)
              .hasMessageThat()
              .isEqualTo("The universe domain cannot be empty");
        });

    HttpStorageOptions rebuiltDefaultHttp =
        httpOptions.toBuilder().setUniverseDomain("other.example.com").build();
    assertThat(rebuiltDefaultHttp.getHost()).isEqualTo("https://storage.other.example.com/");

    HttpStorageOptions explicitHttp =
        StorageOptions.http()
            .setProjectId("test-proj")
            .setUniverseDomain("explicit.example.com")
            .build();
    assertThat(explicitHttp.getHost()).isEqualTo("https://storage.explicit.example.com/");

    HttpStorageOptions clearedHostHttp =
        StorageOptions.http()
            .setProjectId("test-proj")
            .setHost("http://localhost:8080")
            .setHost(null)
            .build();
    assertThat(clearedHostHttp.getHost()).isEqualTo("https://storage.custom.example.com/");

    HttpStorageOptions serviceDefaultHostHttp =
        StorageOptions.http()
            .setProjectId("test-proj")
            .setHost("https://www.googleapis.com")
            .build();
    assertThat(serviceDefaultHostHttp.getHost()).isEqualTo("https://storage.custom.example.com/");

    AtomicReference<byte[]> signedPayload = new AtomicReference<>();
    ServiceAccountSigner signer =
        new ServiceAccountSigner() {
          @Override
          public String getAccount() {
            return "signer@test-proj.iam.gserviceaccount.com";
          }

          @Override
          public byte[] sign(byte[] toSign) {
            signedPayload.set(toSign);
            return new byte[] {1};
          }
        };
    TestApiClock clock = TestApiClock.of(TimeUnit.SECONDS.toNanos(1_700_000_000L), ns -> ns);
    Storage storage =
        StorageOptions.http()
            .setProjectId("test-proj")
            .setCredentials(NoCredentials.getInstance())
            .setClock(clock)
            .build()
            .getService();
    URL signedUrl =
        storage.signUrl(
            BlobInfo.newBuilder("my-bucket", "my-obj.txt").build(),
            900,
            TimeUnit.SECONDS,
            SignUrlOption.withV4Signature(),
            SignUrlOption.signWith(signer));
    String expectedPayload =
        new SignatureInfo.Builder(HttpMethod.GET, 900, URI.create("/my-bucket/my-obj.txt"))
            .setSignatureVersion(SignUrlOption.SignatureVersion.V4)
            .setAccountEmail(signer.getAccount())
            .setTimestamp(clock.millisTime())
            .setCanonicalizedExtensionHeaders(ImmutableMap.of("host", "storage.custom.example.com"))
            .build()
            .constructUnsignedPayload();
    assertThat(signedUrl.getHost()).isEqualTo("storage.custom.example.com");
    assertThat(new String(signedPayload.get(), UTF_8)).isEqualTo(expectedPayload);

    storage.signUrl(
        BlobInfo.newBuilder("my-bucket", "my-obj.txt").build(),
        900,
        TimeUnit.SECONDS,
        SignUrlOption.withV4Signature(),
        SignUrlOption.signWith(signer),
        SignUrlOption.withExtHeaders(ImmutableMap.of("host", "custom-host.example.com")));
    String expectedExtHeaderPayload =
        new SignatureInfo.Builder(HttpMethod.GET, 900, URI.create("/my-bucket/my-obj.txt"))
            .setSignatureVersion(SignUrlOption.SignatureVersion.V4)
            .setAccountEmail(signer.getAccount())
            .setTimestamp(clock.millisTime())
            .setCanonicalizedExtensionHeaders(ImmutableMap.of("host", "custom-host.example.com"))
            .build()
            .constructUnsignedPayload();
    assertThat(new String(signedPayload.get(), UTF_8)).isEqualTo(expectedExtHeaderPayload);

    env.put(EndpointContext.GOOGLE_CLOUD_UNIVERSE_DOMAIN, "");
    forEachTransport(
        builder -> {
          IllegalArgumentException emptyUniverseError =
              assertThrows(
                  IllegalArgumentException.class, () -> builder.setProjectId("test-proj").build());
          assertThat(emptyUniverseError)
              .hasMessageThat()
              .isEqualTo("The universe domain cannot be empty");
        });
    forEachTransport(
        builder -> {
          IllegalArgumentException emptyUniverseCustomHostError =
              assertThrows(
                  IllegalArgumentException.class,
                  () -> builder.setProjectId("test-proj").setHost("http://localhost:8080").build());
          assertThat(emptyUniverseCustomHostError)
              .hasMessageThat()
              .isEqualTo("The universe domain cannot be empty");
        });
  }
}

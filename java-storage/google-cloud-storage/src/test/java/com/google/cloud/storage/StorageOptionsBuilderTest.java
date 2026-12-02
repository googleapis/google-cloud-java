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

package com.google.cloud.storage;

import static com.google.cloud.storage.TestUtils.assertAll;
import static com.google.common.truth.Truth.assertThat;

import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.ParallelCompositeUploadBlobWriteSessionConfig.BufferAllocationStrategy;
import com.google.cloud.storage.ParallelCompositeUploadBlobWriteSessionConfig.ExecutorSupplier;
import com.google.cloud.storage.ParallelCompositeUploadBlobWriteSessionConfig.PartNamingStrategy;
import com.google.common.collect.ImmutableMap;
import com.google.storage.v2.StorageSettings;
import java.util.Map;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

public final class StorageOptionsBuilderTest {

  private MyStorageRetryStrategy storageRetryStrategy;
  private BlobWriteSessionConfig bwsc;

  @Before
  public void setUp() throws Exception {
    storageRetryStrategy = new MyStorageRetryStrategy();
    bwsc =
        BlobWriteSessionConfigs.parallelCompositeUpload()
            .withBufferAllocationStrategy(BufferAllocationStrategy.simple(256 * 1024))
            .withPartNamingStrategy(PartNamingStrategy.prefix("blahblahblah"))
            .withExecutorSupplier(ExecutorSupplier.fixedPool(2));
  }

  @Test
  public void http() throws Exception {
    HttpStorageOptions base =
        HttpStorageOptions.http()
            .setStorageRetryStrategy(storageRetryStrategy)
            .setBlobWriteSessionConfig(bwsc)
            .build();

    HttpStorageOptions rebuilt = base.toBuilder().build();
    assertAll(
        () -> assertThat(rebuilt).isEqualTo(base),
        () -> assertThat(rebuilt.hashCode()).isEqualTo(base.hashCode()));
  }

  @Test
  public void grpc() throws Exception {
    GrpcStorageOptions base =
        GrpcStorageOptions.grpc()
            .setStorageRetryStrategy(storageRetryStrategy)
            .setBlobWriteSessionConfig(bwsc)
            .build();

    GrpcStorageOptions rebuilt = base.toBuilder().build();
    assertAll(
        () -> assertThat(rebuilt).isEqualTo(base),
        () -> assertThat(rebuilt.hashCode()).isEqualTo(base.hashCode()));
  }

  @Test
  public void grpc_attemptDirectPathXdsOverInterconnect() throws Exception {
    Credentials credentials = GoogleCredentials.create(new AccessToken("token", null));
    GrpcStorageOptions options =
        GrpcStorageOptions.grpc()
            .setCredentials(credentials)
            .setAttemptDirectPathXdsOverInterconnect(true)
            .build();

    GrpcStorageOptions rebuilt = options.toBuilder().build();
    assertAll(
        () -> assertThat(rebuilt).isEqualTo(options),
        () -> assertThat(rebuilt.hashCode()).isEqualTo(options.hashCode()));

    StorageSettings settings = options.getStorageSettings();
    assertThat(settings.getEndpoint()).isEqualTo("storage.googleapis.com:443");

    TransportChannelProvider tcp = settings.getTransportChannelProvider();
    assertThat(tcp).isInstanceOf(InstantiatingGrpcChannelProvider.class);
    // ClientContext attaches the settings' credentials to the channel provider when the client is
    // created; DirectPath over Interconnect requires them.
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider)
            tcp.withCredentials(settings.getCredentialsProvider().getCredentials());

    assertThat(provider.getEndpoint()).isEqualTo("storage.googleapis.com:443");
    assertThat(provider.isDirectPathXdsEnabled()).isTrue();
    if (Boolean.parseBoolean(System.getenv("GOOGLE_CLOUD_DISABLE_DIRECT_PATH"))) {
      assertThat(provider.canUseDirectPath()).isFalse();
    } else {
      assertThat(provider.canUseDirectPath()).isTrue();
    }
  }

  @Test
  public void grpc_attemptDirectPathXdsOverInterconnect_noCredentials_fallsBackToCloudPath()
      throws Exception {
    GrpcStorageOptions options =
        GrpcStorageOptions.grpc()
            .setCredentials(NoCredentials.getInstance())
            .setAttemptDirectPathXdsOverInterconnect(true)
            .build();
    StorageSettings settings = options.getStorageSettings();

    // NoCredentials resolves to no credentials, so ClientContext leaves the channel provider
    // without any, and the channel uses CloudPath.
    assertThat(settings.getCredentialsProvider().getCredentials()).isNull();
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider) settings.getTransportChannelProvider();
    assertThat(provider.isDirectPathXdsEnabled()).isTrue();
    assertThat(provider.canUseDirectPath()).isFalse();
  }

  @Test
  public void grpc_fallbackFromDirectPathXdsOverInterconnect_nonGduUniverse() throws Exception {
    // Valid credentials, so only the non-GDU endpoint keeps the channel off DirectPath.
    Credentials credentials = GoogleCredentials.create(new AccessToken("token", null));
    GrpcStorageOptions options =
        GrpcStorageOptions.grpc()
            .setHost("https://storage.my-universe.com")
            .setAttemptDirectPathXdsOverInterconnect(true)
            .setCredentials(credentials)
            .build();
    StorageSettings settings = options.getStorageSettings();
    assertThat(settings.getEndpoint()).isEqualTo("storage.my-universe.com:443");

    TransportChannelProvider tcp = settings.getTransportChannelProvider();
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider)
            tcp.withCredentials(settings.getCredentialsProvider().getCredentials());
    assertThat(provider.getEndpoint()).isEqualTo("storage.my-universe.com:443");
    assertThat(provider.isDirectPathXdsEnabled()).isTrue();
    assertThat(provider.canUseDirectPath()).isFalse();
  }

  @Test
  public void http_toBuilderSetUniverseDomain_resolvesDefaultHost() throws Exception {
    HttpStorageOptions base = newHttpBuilder().build();

    HttpStorageOptions actual = base.toBuilder().setUniverseDomain("example.com").build();
    assertAll(
        () -> assertThat(base.getHost()).isEqualTo("https://storage.googleapis.com/"),
        () -> assertThat(actual.getHost()).isEqualTo("https://storage.example.com/"),
        () -> assertThat(actual.getUniverseDomain()).isEqualTo("example.com"));
  }

  @Test
  public void http_setHost_isUsedWithUniverseDomain() throws Exception {
    HttpStorageOptions customHost =
        newHttpBuilder().setHost("http://localhost:9000").setUniverseDomain("example.com").build();
    HttpStorageOptions apiaryHost =
        newHttpBuilder()
            .setHost("https://www.googleapis.com")
            .setUniverseDomain("example.com")
            .build();
    assertAll(
        () -> assertThat(customHost.getHost()).isEqualTo("http://localhost:9000"),
        () -> assertThat(apiaryHost.getHost()).isEqualTo("https://storage.example.com/"));
  }

  @Test
  public void http_toBuilder_keepsHostFromOptions() throws Exception {
    HttpStorageOptions base = newHttpBuilder().setHost("http://localhost:9000").build();

    HttpStorageOptions rebuilt = base.toBuilder().build();
    HttpStorageOptions withUniverseDomain =
        base.toBuilder().setUniverseDomain("example.com").build();
    assertAll(
        () -> assertThat(rebuilt.getHost()).isEqualTo("http://localhost:9000"),
        () -> assertThat(withUniverseDomain.getHost()).isEqualTo("http://localhost:9000"));
  }

  @Test
  public void useJwtAccessWithScope_defaultsToFalse() {
    HttpStorageOptions httpOptions = HttpStorageOptions.http().build();
    GrpcStorageOptions grpcOptions = GrpcStorageOptions.grpc().build();

    assertThat(httpOptions.getUseJwtAccessWithScope()).isFalse();
    assertThat(grpcOptions.getUseJwtAccessWithScope()).isFalse();
  }

  @Test
  public void universeDomainFromEnvironment_resolvesHostAndEndpoint() throws Exception {
    Map<String, String> parsed =
        TestUtils.runMainInForkedJvm(
            UniverseDomainEnvProbe.class,
            ImmutableMap.of("GOOGLE_CLOUD_UNIVERSE_DOMAIN", "example.com"),
            "example");

    assertThat(parsed.get("httpHost")).isEqualTo("https://storage.example.com/");
    assertThat(parsed.get("httpHasExplicitHost")).isEqualTo("false");
    assertThat(parsed.get("httpUniverseDomain")).isEqualTo("null");
    assertThat(parsed.get("httpResolvedUniverseDomain")).isEqualTo("example.com");
    assertThat(parsed.get("httpRebuiltHost")).isEqualTo("https://storage.example.com/");
    assertThat(parsed.get("httpToBuilderExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com/");
    assertThat(parsed.get("httpReusableFirstHost")).isEqualTo("https://storage.example.com/");
    assertThat(parsed.get("httpReusableExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com/");
    assertThat(parsed.get("httpExplicitHost")).isEqualTo("https://custom.example.com/");
    assertThat(parsed.get("httpExplicitHasExplicitHost")).isEqualTo("true");

    assertThat(parsed.get("grpcHost")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("grpcHasExplicitHost")).isEqualTo("false");
    assertThat(parsed.get("grpcUniverseDomain")).isEqualTo("null");
    assertThat(parsed.get("grpcResolvedUniverseDomain")).isEqualTo("example.com");
    assertThat(parsed.get("grpcRebuiltHost")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("grpcSettingsEndpoint")).isEqualTo("storage.example.com:443");
    assertThat(parsed.get("grpcProviderEndpoint")).isEqualTo("storage.example.com:443");
    assertThat(parsed.get("grpcToBuilderExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com");
    assertThat(parsed.get("grpcReusableFirstHost")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("grpcReusableExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com");
    assertThat(parsed.get("grpcExplicitHostAndUniverseHost"))
        .isEqualTo("https://custom.example.com");
    assertThat(parsed.get("grpcExplicitHost")).isEqualTo("https://custom.example.com");
    assertThat(parsed.get("grpcExplicitHasExplicitHost")).isEqualTo("true");
    assertThat(parsed.get("grpcExplicitHostEndpoint")).isEqualTo("custom.example.com:443");
    assertThat(parsed.get("grpcExplicitHostToBuilderUniverseHost"))
        .isEqualTo("https://custom.example.com");
  }

  @Test
  public void grpc_emptyUniverseDomainFromEnvironment_throwsIllegalArgumentException()
      throws Exception {
    Map<String, String> parsed =
        TestUtils.runMainInForkedJvm(
            UniverseDomainEnvProbe.class,
            ImmutableMap.of("GOOGLE_CLOUD_UNIVERSE_DOMAIN", ""),
            "empty");
    assertThat(parsed.get("grpcEmptyError")).isEqualTo("The universe domain cannot be empty");
  }

  @Test
  public void http_toBuilder_setUniverseDomain_reresolvesDefaultHost() {
    Assume.assumeTrue(System.getenv("GOOGLE_CLOUD_UNIVERSE_DOMAIN") == null);

    HttpStorageOptions defaults = HttpStorageOptions.getDefaultInstance();
    assertThat(defaults.hasExplicitHost()).isFalse();
    assertThat(defaults.toBuilder().setUniverseDomain("explicit.example.com").build().getHost())
        .isEqualTo("https://storage.explicit.example.com/");

    HttpStorageOptions.Builder reusable = HttpStorageOptions.http();
    assertThat(reusable.build().getHost()).isEqualTo("https://storage.googleapis.com/");
    assertThat(reusable.setUniverseDomain("explicit.example.com").build().getHost())
        .isEqualTo("https://storage.explicit.example.com/");

    HttpStorageOptions normalizedDefault =
        HttpStorageOptions.http().setHost("https://www.googleapis.com").build();
    assertThat(normalizedDefault.getHost()).isEqualTo("https://storage.googleapis.com/");
    assertThat(normalizedDefault.hasExplicitHost()).isFalse();
    assertThat(normalizedDefault).isEqualTo(defaults);

    HttpStorageOptions explicitDefaultHost =
        HttpStorageOptions.http().setHost("https://storage.googleapis.com/").build();
    assertThat(explicitDefaultHost.hasExplicitHost()).isTrue();
    assertThat(explicitDefaultHost).isEqualTo(defaults);
    assertThat(explicitDefaultHost.hashCode()).isEqualTo(defaults.hashCode());
    assertThat(
            explicitDefaultHost.toBuilder()
                .setUniverseDomain("explicit.example.com")
                .build()
                .getHost())
        .isEqualTo("https://storage.googleapis.com/");
  }

  @Test
  public void grpc_toBuilder_setUniverseDomain_reresolvesDefaultHost() {
    Assume.assumeTrue(System.getenv("GOOGLE_CLOUD_UNIVERSE_DOMAIN") == null);

    GrpcStorageOptions defaults =
        StorageOptions.grpc().setCredentials(NoCredentials.getInstance()).build();
    assertThat(defaults.hasExplicitHost()).isFalse();
    assertThat(defaults.toBuilder().setUniverseDomain("explicit.example.com").build().getHost())
        .isEqualTo("https://storage.explicit.example.com");

    GrpcStorageOptions normalizedDefault =
        StorageOptions.grpc()
            .setCredentials(NoCredentials.getInstance())
            .setHost("https://www.googleapis.com")
            .build();
    assertThat(normalizedDefault.getHost()).isEqualTo("https://storage.googleapis.com");
    assertThat(normalizedDefault.hasExplicitHost()).isFalse();
    assertThat(normalizedDefault).isEqualTo(defaults);

    GrpcStorageOptions explicitDefaultHost =
        StorageOptions.grpc()
            .setCredentials(NoCredentials.getInstance())
            .setHost("https://storage.googleapis.com")
            .build();
    assertThat(explicitDefaultHost.hasExplicitHost()).isTrue();
    assertThat(explicitDefaultHost).isEqualTo(defaults);
    assertThat(explicitDefaultHost.hashCode()).isEqualTo(defaults.hashCode());
    assertThat(
            explicitDefaultHost.toBuilder()
                .setUniverseDomain("explicit.example.com")
                .build()
                .getHost())
        .isEqualTo("https://storage.googleapis.com");
  }

  private static HttpStorageOptions.Builder newHttpBuilder() {
    return HttpStorageOptions.newBuilder()
        .setProjectId("p")
        .setCredentials(NoCredentials.getInstance());
  }

  private static class MyStorageRetryStrategy implements StorageRetryStrategy {

    @Override
    public ResultRetryAlgorithm<?> getIdempotentHandler() {
      return null;
    }

    @Override
    public ResultRetryAlgorithm<?> getNonidempotentHandler() {
      return null;
    }
  }

  public static final class UniverseDomainEnvProbe {
    private static void emit(String key, Object value) {
      System.out.println(TestUtils.FORKED_JVM_PROBE_PREFIX + key + "=" + value);
    }

    public static void main(String[] args) throws Exception {
      String mode = args[0];
      if ("example".equals(mode)) {
        HttpStorageOptions httpEnvOptions = StorageOptions.http().build();
        HttpStorageOptions.Builder httpReusableBuilder = StorageOptions.http();
        HttpStorageOptions httpExplicitHostOptions =
            StorageOptions.http().setHost("https://custom.example.com/").build();
        emit("httpHost", httpEnvOptions.getHost());
        emit("httpHasExplicitHost", httpEnvOptions.hasExplicitHost());
        emit("httpUniverseDomain", httpEnvOptions.getUniverseDomain());
        emit("httpResolvedUniverseDomain", httpEnvOptions.resolveUniverseDomain());
        emit("httpRebuiltHost", httpEnvOptions.toBuilder().build().getHost());
        emit(
            "httpToBuilderExplicitUniverseHost",
            httpEnvOptions.toBuilder().setUniverseDomain("explicit.example.com").build().getHost());
        emit("httpReusableFirstHost", httpReusableBuilder.build().getHost());
        emit(
            "httpReusableExplicitUniverseHost",
            httpReusableBuilder.setUniverseDomain("explicit.example.com").build().getHost());
        emit("httpExplicitHost", httpExplicitHostOptions.getHost());
        emit("httpExplicitHasExplicitHost", httpExplicitHostOptions.hasExplicitHost());

        GrpcStorageOptions grpcEnvOptions =
            StorageOptions.grpc()
                .setCredentials(NoCredentials.getInstance())
                .setProjectId("test-project")
                .setEnableGrpcClientMetrics(true)
                .build();
        StorageSettings grpcEnvSettings = grpcEnvOptions.getStorageSettings();
        InstantiatingGrpcChannelProvider grpcEnvProvider =
            (InstantiatingGrpcChannelProvider) grpcEnvSettings.getTransportChannelProvider();
        GrpcStorageOptions.Builder grpcReusableBuilder =
            StorageOptions.grpc().setCredentials(NoCredentials.getInstance());
        GrpcStorageOptions grpcExplicitHostAndUniverseOptions =
            StorageOptions.grpc()
                .setCredentials(NoCredentials.getInstance())
                .setHost("https://custom.example.com")
                .setUniverseDomain("explicit.example.com")
                .build();
        GrpcStorageOptions grpcExplicitHostOptions =
            StorageOptions.grpc()
                .setCredentials(NoCredentials.getInstance())
                .setHost("https://custom.example.com")
                .build();
        emit("grpcHost", grpcEnvOptions.getHost());
        emit("grpcHasExplicitHost", grpcEnvOptions.hasExplicitHost());
        emit("grpcUniverseDomain", grpcEnvOptions.getUniverseDomain());
        emit("grpcResolvedUniverseDomain", grpcEnvOptions.resolveUniverseDomain());
        emit("grpcRebuiltHost", grpcEnvOptions.toBuilder().build().getHost());
        emit("grpcSettingsEndpoint", grpcEnvSettings.getEndpoint());
        emit("grpcProviderEndpoint", grpcEnvProvider.getEndpoint());
        emit(
            "grpcToBuilderExplicitUniverseHost",
            grpcEnvOptions.toBuilder().setUniverseDomain("explicit.example.com").build().getHost());
        emit("grpcReusableFirstHost", grpcReusableBuilder.build().getHost());
        emit(
            "grpcReusableExplicitUniverseHost",
            grpcReusableBuilder.setUniverseDomain("explicit.example.com").build().getHost());
        emit("grpcExplicitHostAndUniverseHost", grpcExplicitHostAndUniverseOptions.getHost());
        emit("grpcExplicitHost", grpcExplicitHostOptions.getHost());
        emit("grpcExplicitHasExplicitHost", grpcExplicitHostOptions.hasExplicitHost());
        emit(
            "grpcExplicitHostEndpoint", grpcExplicitHostOptions.getStorageSettings().getEndpoint());
        emit(
            "grpcExplicitHostToBuilderUniverseHost",
            grpcExplicitHostOptions.toBuilder()
                .setUniverseDomain("explicit.example.com")
                .build()
                .getHost());
      } else if ("empty".equals(mode)) {
        try {
          StorageOptions.grpc().setCredentials(NoCredentials.getInstance()).build();
          throw new AssertionError("Expected IllegalArgumentException for grpc()");
        } catch (IllegalArgumentException expected) {
          emit("grpcEmptyError", expected.getMessage());
        }
      } else {
        throw new IllegalArgumentException("Unknown mode: " + mode);
      }
    }
  }
}

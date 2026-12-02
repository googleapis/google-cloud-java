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
import com.google.storage.v2.StorageSettings;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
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
  public void useJwtAccessWithScope_defaultsToFalse() {
    HttpStorageOptions httpOptions = HttpStorageOptions.http().build();
    GrpcStorageOptions grpcOptions = GrpcStorageOptions.grpc().build();

    assertThat(httpOptions.getUseJwtAccessWithScope()).isFalse();
    assertThat(grpcOptions.getUseJwtAccessWithScope()).isFalse();
  }

  public static final class UniverseDomainEnvProbe {
    public static void main(String[] args) throws Exception {
      String mode = args[0];
      if ("http".equals(mode)) {
        HttpStorageOptions envOptions = StorageOptions.http().build();
        System.out.println("host=" + envOptions.getHost());
        System.out.println("universeDomain=" + envOptions.getUniverseDomain());
        System.out.println("resolvedUniverseDomain=" + envOptions.resolveUniverseDomain());
      } else if ("grpc".equals(mode)) {
        GrpcStorageOptions envOptions =
            StorageOptions.grpc().setCredentials(NoCredentials.getInstance()).build();
        StorageSettings envSettings = envOptions.getStorageSettings();
        InstantiatingGrpcChannelProvider envProvider =
            (InstantiatingGrpcChannelProvider) envSettings.getTransportChannelProvider();
        GrpcStorageOptions.Builder reusableBuilder =
            StorageOptions.grpc().setCredentials(NoCredentials.getInstance());
        System.out.println("host=" + envOptions.getHost());
        System.out.println("universeDomain=" + envOptions.getUniverseDomain());
        System.out.println("resolvedUniverseDomain=" + envOptions.resolveUniverseDomain());
        System.out.println("rebuiltHost=" + envOptions.toBuilder().build().getHost());
        System.out.println("settingsEndpoint=" + envSettings.getEndpoint());
        System.out.println("providerEndpoint=" + envProvider.getEndpoint());
        System.out.println(
            "toBuilderExplicitUniverseHost="
                + envOptions.toBuilder()
                    .setUniverseDomain("explicit.example.com")
                    .build()
                    .getHost());
        System.out.println("reusableFirstHost=" + reusableBuilder.build().getHost());
        System.out.println(
            "reusableExplicitUniverseHost="
                + reusableBuilder.setUniverseDomain("explicit.example.com").build().getHost());
      } else if ("empty".equals(mode)) {
        try {
          StorageOptions.http().build();
          throw new AssertionError("Expected IllegalArgumentException for http()");
        } catch (IllegalArgumentException expected) {
          System.out.println("httpEmptyError=" + expected.getMessage());
        }
        try {
          StorageOptions.grpc().setCredentials(NoCredentials.getInstance()).build();
          throw new AssertionError("Expected IllegalArgumentException for grpc()");
        } catch (IllegalArgumentException expected) {
          System.out.println("grpcEmptyError=" + expected.getMessage());
        }
      } else {
        throw new IllegalArgumentException("Unknown mode: " + mode);
      }
    }
  }

  private static Map<String, String> runUniverseDomainEnvProbe(
      String mode, String universeDomainEnv) throws Exception {
    boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    File javaExe =
        new File(new File(System.getProperty("java.home"), "bin"), isWindows ? "java.exe" : "java");
    Assume.assumeTrue("Java executable not found for subprocess test", javaExe.isFile());

    ProcessBuilder processBuilder =
        new ProcessBuilder(
            javaExe.getAbsolutePath(),
            "-cp",
            System.getProperty("java.class.path"),
            UniverseDomainEnvProbe.class.getName(),
            mode);
    processBuilder.environment().put("GOOGLE_CLOUD_UNIVERSE_DOMAIN", universeDomainEnv);
    processBuilder.redirectErrorStream(true);

    Process process = processBuilder.start();
    List<String> outputLines = Collections.synchronizedList(new ArrayList<>());
    Thread drainThread =
        new Thread(
            () -> {
              try (BufferedReader reader =
                  new BufferedReader(
                      new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                  outputLines.add(line);
                }
              } catch (IOException ignore) {
                // Stream closed on process termination.
              }
            },
            "storage-universe-domain-probe-drain");
    drainThread.start();

    boolean exited;
    try {
      exited = process.waitFor(30, TimeUnit.SECONDS);
    } finally {
      if (process.isAlive()) {
        process.destroyForcibly();
      }
    }
    drainThread.join(TimeUnit.SECONDS.toMillis(5));
    assertThat(drainThread.isAlive()).isFalse();
    assertThat(exited).isTrue();
    assertThat(process.exitValue()).isEqualTo(0);

    Map<String, String> parsed = new HashMap<>();
    synchronized (outputLines) {
      for (String line : outputLines) {
        int idx = line.indexOf('=');
        if (idx > 0) {
          parsed.put(line.substring(0, idx), line.substring(idx + 1));
        }
      }
    }
    return parsed;
  }

  @Test
  public void http_universeDomainFromEnvironment_resolvesHost() throws Exception {
    Map<String, String> parsed = runUniverseDomainEnvProbe("http", "example.com");
    assertThat(parsed.get("host")).isEqualTo("https://storage.example.com/");
    assertThat(parsed.get("universeDomain")).isEqualTo("null");
    assertThat(parsed.get("resolvedUniverseDomain")).isEqualTo("example.com");
  }

  @Test
  public void grpc_universeDomainFromEnvironment_resolvesHostAndEndpoint() throws Exception {
    Map<String, String> parsed = runUniverseDomainEnvProbe("grpc", "example.com");
    assertThat(parsed.get("host")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("universeDomain")).isEqualTo("null");
    assertThat(parsed.get("resolvedUniverseDomain")).isEqualTo("example.com");
    assertThat(parsed.get("rebuiltHost")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("settingsEndpoint")).isEqualTo("storage.example.com:443");
    assertThat(parsed.get("providerEndpoint")).isEqualTo("storage.example.com:443");
    assertThat(parsed.get("toBuilderExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com");
    assertThat(parsed.get("reusableFirstHost")).isEqualTo("https://storage.example.com");
    assertThat(parsed.get("reusableExplicitUniverseHost"))
        .isEqualTo("https://storage.explicit.example.com");

    GrpcStorageOptions explicitHostAndUniverseOptions =
        StorageOptions.grpc()
            .setCredentials(NoCredentials.getInstance())
            .setHost("https://custom.example.com")
            .setUniverseDomain("explicit.example.com")
            .build();
    assertThat(explicitHostAndUniverseOptions.getHost()).isEqualTo("https://custom.example.com");

    GrpcStorageOptions explicitHostOptions =
        StorageOptions.grpc()
            .setCredentials(NoCredentials.getInstance())
            .setHost("https://custom.example.com")
            .build();
    assertThat(explicitHostOptions.getHost()).isEqualTo("https://custom.example.com");
    assertThat(explicitHostOptions.getStorageSettings().getEndpoint())
        .isEqualTo("custom.example.com:443");
    assertThat(
            explicitHostOptions.toBuilder()
                .setUniverseDomain("explicit.example.com")
                .build()
                .getHost())
        .isEqualTo("https://custom.example.com");

    assertThat(
            GrpcStorageOptions.getDefaultInstance().toBuilder()
                .setUniverseDomain("explicit.example.com")
                .build()
                .getHost())
        .isEqualTo("https://storage.explicit.example.com");
  }

  @Test
  public void emptyUniverseDomainFromEnvironment_throwsIllegalArgumentException() throws Exception {
    Map<String, String> parsed = runUniverseDomainEnvProbe("empty", "");
    assertThat(parsed.get("httpEmptyError")).isEqualTo("The universe domain cannot be empty");
    assertThat(parsed.get("grpcEmptyError")).isEqualTo("The universe domain cannot be empty");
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
}

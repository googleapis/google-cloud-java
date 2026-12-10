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
import static org.junit.Assume.assumeFalse;

import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.GrpcChannelTelemetry.TransportType;
import com.google.storage.v2.StorageSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class GrpcChannelTelemetryTest {

  private CapturingLogHandler logHandler;
  private Level previousLevel;
  private boolean previousUseParentHandlers;

  @Before
  public void setUp() {
    logHandler = new CapturingLogHandler();
    previousLevel = GrpcChannelTelemetry.LOG.getLevel();
    previousUseParentHandlers = GrpcChannelTelemetry.LOG.getUseParentHandlers();
    GrpcChannelTelemetry.LOG.setLevel(Level.ALL);
    GrpcChannelTelemetry.LOG.setUseParentHandlers(false);
    GrpcChannelTelemetry.LOG.addHandler(logHandler);
  }

  @After
  public void tearDown() {
    GrpcChannelTelemetry.LOG.removeHandler(logHandler);
    GrpcChannelTelemetry.LOG.setLevel(previousLevel);
    GrpcChannelTelemetry.LOG.setUseParentHandlers(previousUseParentHandlers);
  }

  @Test
  public void detectTransportType_allCases() {
    Object[][] cases = {
      {null, TransportType.CLOUD_PATH},
      {"", TransportType.CLOUD_PATH},
      {"storage.googleapis.com:443", TransportType.CLOUD_PATH},
      {"https://storage.googleapis.com", TransportType.CLOUD_PATH},
      {"google-c2p:///storage.googleapis.com", TransportType.DIRECT_PATH},
      {"google-c2p-experimental:///storage.googleapis.com", TransportType.DIRECT_PATH},
      {
        "google-c2p:///storage-direct.googleapis.com?force-xds",
        TransportType.DIRECT_PATH_INTERCONNECT
      },
      {
        "google-c2p:///storage-direct.googleapis.com?foo=1&force-xds=true",
        TransportType.DIRECT_PATH_INTERCONNECT
      },
      {
        "google-c2p-experimental:///storage-direct.googleapis.com?force-xds",
        TransportType.DIRECT_PATH_INTERCONNECT
      },
      {"google-c2p:///storage.googleapis.com?other=force-xds", TransportType.DIRECT_PATH},
      {"google-c2p:///storage.googleapis.com#force-xds", TransportType.DIRECT_PATH},
      {
        "google-c2p:///storage-direct.googleapis.com?force-xds#section",
        TransportType.DIRECT_PATH_INTERCONNECT
      },
      {"google-c2p:///storage.googleapis.com#frag?force-xds=1", TransportType.DIRECT_PATH}
    };
    for (Object[] c : cases) {
      String endpoint = (String) c[0];
      TransportType expected = (TransportType) c[1];
      assertWithMessage("endpoint=%s", endpoint)
          .that(GrpcChannelTelemetry.detectTransportType(endpoint))
          .isEqualTo(expected);
    }
  }

  @Test
  public void extractHost_extractsNormalizedServerAddress() {
    String[][] cases = {
      {"google-c2p:///storage-direct.googleapis.com?force-xds", "storage-direct.googleapis.com"},
      {
        "google-c2p-experimental:///storage-preprod-direct.sandbox.googleapis.com:443?force-xds",
        "storage-preprod-direct.sandbox.googleapis.com"
      },
      {"google-c2p:///storage.googleapis.com/path", "storage.googleapis.com"},
      {"google-c2p:///storage.googleapis.com#frag", "storage.googleapis.com"},
      {"storage-direct.googleapis.com:443", "storage-direct.googleapis.com"},
      {"storage-direct.googleapis.com", "storage-direct.googleapis.com"},
      {null, ""},
      {"", ""}
    };
    for (String[] c : cases) {
      assertWithMessage("input=%s", c[0])
          .that(GrpcChannelTelemetry.extractHost(c[0]))
          .isEqualTo(c[1]);
    }
  }

  @Test
  public void isDirectPathInterconnectHost_matchesDirectHostsOnly() {
    Object[][] cases = {
      {"storage-direct.googleapis.com", true},
      {"storage-direct.googleapis.com:443", true},
      {"storage-preprod-direct.sandbox.googleapis.com", true},
      {"storage-preprod-direct.sandbox.googleapis.com:443", true},
      {"storage.googleapis.com", false},
      {"custom.example.com", false},
      {null, false}
    };
    for (Object[] c : cases) {
      String host = (String) c[0];
      boolean expected = (Boolean) c[1];
      assertWithMessage("host=%s", host)
          .that(GrpcChannelTelemetry.isDirectPathInterconnectHost(host))
          .isEqualTo(expected);
    }
  }

  @Test
  public void logChannelConfiguration_validConfigurations_logExpectedLevel() {
    Object[][] cases = {
      {"storage.googleapis.com:443", false, Level.CONFIG, "CloudPath", "storage.googleapis.com"},
      {
        "google-c2p:///storage.googleapis.com",
        false,
        Level.CONFIG,
        "DirectPath",
        "storage.googleapis.com"
      },
      {
        "google-c2p:///storage-direct.googleapis.com?force-xds",
        true,
        Level.INFO,
        "DirectPathInterconnect",
        "storage-direct.googleapis.com"
      },
      {
        "google-c2p:///storage-direct.googleapis.com?force-xds",
        false,
        Level.INFO,
        "DirectPathInterconnect",
        "storage-direct.googleapis.com"
      },
      {
        "google-c2p:///storage-preprod-direct.sandbox.googleapis.com?force-xds",
        true,
        Level.INFO,
        "DirectPathInterconnect",
        "storage-preprod-direct.sandbox.googleapis.com"
      }
    };
    for (int i = 0; i < cases.length; i++) {
      String endpoint = (String) cases[i][0];
      boolean interconnectEnabled = (Boolean) cases[i][1];
      Level expectedLevel = (Level) cases[i][2];
      String expectedTransport = (String) cases[i][3];
      String expectedAuthority = (String) cases[i][4];
      GrpcChannelTelemetry.logChannelConfiguration(endpoint, interconnectEnabled, true);
      LogRecord record = logHandler.records.get(i);
      assertWithMessage(endpoint).that(record.getLevel()).isEqualTo(expectedLevel);
      assertWithMessage(endpoint)
          .that(record.getMessage())
          .contains("Configured gRPC transport. requested_transport_type=" + expectedTransport);
      assertWithMessage(endpoint)
          .that(record.getMessage())
          .contains("authority=" + expectedAuthority);
    }
    assertThat(logHandler.records).hasSize(cases.length);
  }

  @Test
  public void logChannelConfiguration_unsupportedGrpcForceXds_logsWarning() {
    GrpcChannelTelemetry.logChannelConfiguration(
        "google-c2p:///storage-direct.googleapis.com?force-xds", true, false);
    assertSingleRecord(
        Level.WARNING,
        "DirectPath over Interconnect requires a gRPC version supporting force-xds",
        "requested_transport_type=DirectPathInterconnect",
        "endpoint=google-c2p:///storage-direct.googleapis.com?force-xds");
  }

  @Test
  public void logChannelConfiguration_interconnectOverridden_logsOverrideWarning() {
    Object[][] cases = {
      {"storage.googleapis.com:443", false, "CloudPath"},
      {"storage.googleapis.com:443", true, "CloudPath"},
      {"google-c2p:///storage.googleapis.com", true, "DirectPath"}
    };
    for (Object[] c : cases) {
      logHandler.records.clear();
      String endpoint = (String) c[0];
      boolean grpcSupportsForceXds = (Boolean) c[1];
      String expectedTransport = (String) c[2];
      GrpcChannelTelemetry.logChannelConfiguration(endpoint, true, grpcSupportsForceXds);
      assertSingleRecord(
          "endpoint=" + endpoint + ", forceXds=" + grpcSupportsForceXds,
          Level.WARNING,
          "DirectPath over Interconnect is enabled, but the effective endpoint does not request"
              + " it.",
          "requested_transport_type=" + expectedTransport,
          "endpoint=" + endpoint);
    }
  }

  @Test
  public void logChannelConfiguration_nonDirectAuthorityWithForceXds_logsWarning() {
    GrpcChannelTelemetry.logChannelConfiguration(
        "google-c2p:///storage.googleapis.com?force-xds", true, true);
    assertSingleRecord(
        Level.WARNING,
        "DirectPath over Interconnect is active, but the channel authority is not a DirectPath"
            + " over Interconnect host");
  }

  @Test
  public void isDirectPathInterconnectEnabled_envPrecedence() {
    Object[][] cases = {
      {false, "true", true},
      {false, " TRUE ", true},
      {true, "false", false},
      {true, " FALSE ", false},
      {true, "invalid", true},
      {false, "invalid", false},
      {true, null, true}
    };
    for (Object[] c : cases) {
      boolean builderOption = (Boolean) c[0];
      String envValue = (String) c[1];
      boolean expected = (Boolean) c[2];
      assertWithMessage("builder=%s, env=%s", builderOption, envValue)
          .that(GrpcChannelTelemetry.isDirectPathInterconnectEnabled(builderOption, envValue))
          .isEqualTo(expected);
    }
  }

  @Test
  public void grpcStorageOptions_attemptDirectPathFalse_overridesDirectPathOverInterconnect()
      throws Exception {
    GrpcStorageOptions options =
        StorageOptions.grpc()
            .setAttemptDirectPath(false)
            .setAttemptDirectPathXdsOverInterconnect(true)
            .setCredentials(GoogleCredentials.create(new AccessToken("fake-token", null)))
            .build();

    StorageSettings settings = options.getStorageSettings();
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider)
            settings.getTransportChannelProvider().withCredentials(options.getCredentials());

    assertThat(provider.canUseDirectPath()).isFalse();
    assertThat(GrpcChannelTelemetry.resolveEffectiveTarget(provider, true))
        .isEqualTo("storage.googleapis.com:443");
    assertSingleRecord(
        Level.WARNING,
        "DirectPath over Interconnect is enabled, but the effective endpoint does not request it.",
        "requested_transport_type=CloudPath",
        "endpoint=storage.googleapis.com:443");
  }

  @Test
  public void grpcStorageOptions_directPathOverInterconnect_resolvesProdDirectTarget()
      throws Exception {
    assertDirectPathOverInterconnectTarget(
        null, "google-c2p:///storage-direct.googleapis.com?force-xds");
  }

  @Test
  public void grpcStorageOptions_directPathOverInterconnect_resolvesPreprodDirectTarget()
      throws Exception {
    assertDirectPathOverInterconnectTarget(
        "https://storage-preprod.sandbox.googleapis.com",
        "google-c2p:///storage-preprod-direct.sandbox.googleapis.com?force-xds");
  }

  @Test
  public void grpcStorageOptions_directPathOverInterconnect_doesNotDoubleRewriteDirectHost()
      throws Exception {
    assertDirectPathOverInterconnectTarget(
        "https://storage-direct.googleapis.com",
        "google-c2p:///storage-direct.googleapis.com?force-xds");
  }

  @Test
  public void grpcStorageOptions_noCredentials_fallsBackToCloudPath() throws Exception {
    assumeDirectPathNotDisabledByEnv();
    GrpcStorageOptions options =
        StorageOptions.grpc()
            .setAttemptDirectPathXdsOverInterconnect(true)
            .setCredentials(NoCredentials.getInstance())
            .build();
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider)
            options.getStorageSettings().getTransportChannelProvider();
    assertThat(GrpcChannelTelemetry.resolveEffectiveTarget(provider, true))
        .isEqualTo("storage.googleapis.com:443");
    assertSingleRecord(
        Level.WARNING,
        "DirectPath over Interconnect is enabled, but the effective endpoint does not request it.",
        "requested_transport_type=CloudPath",
        "endpoint=storage.googleapis.com:443");
  }

  @Test
  public void grpcForceXdsIsSupported_returnsTrue() {
    assertThat(GrpcChannelTelemetry.grpcForceXdsIsSupported()).isTrue();
  }

  private void assertDirectPathOverInterconnectTarget(
      @Nullable String host, String expectedEndpoint) throws Exception {
    assumeDirectPathNotDisabledByEnv();
    GrpcStorageOptions.Builder builder =
        StorageOptions.grpc()
            .setAttemptDirectPathXdsOverInterconnect(true)
            .setCredentials(GoogleCredentials.create(new AccessToken("fake-token", null)));
    if (host != null) {
      builder.setHost(host);
    }
    GrpcStorageOptions options = builder.build();
    InstantiatingGrpcChannelProvider provider =
        (InstantiatingGrpcChannelProvider)
            options
                .getStorageSettings()
                .getTransportChannelProvider()
                .withCredentials(options.getCredentials());
    assertThat(GrpcChannelTelemetry.resolveEffectiveTarget(provider, true))
        .isEqualTo(expectedEndpoint);
    assertSingleRecord(
        Level.INFO,
        "Configured gRPC transport.",
        "requested_transport_type=DirectPathInterconnect",
        "endpoint=" + expectedEndpoint);
  }

  private void assertSingleRecord(Level expectedLevel, String... expectedFragments) {
    assertSingleRecord("logRecord", expectedLevel, expectedFragments);
  }

  private void assertSingleRecord(
      String context, Level expectedLevel, String... expectedFragments) {
    assertWithMessage(context).that(logHandler.records).hasSize(1);
    LogRecord record = logHandler.records.get(0);
    assertWithMessage(context).that(record.getLevel()).isEqualTo(expectedLevel);
    for (String fragment : expectedFragments) {
      assertWithMessage(context).that(record.getMessage()).contains(fragment);
    }
  }

  private static void assumeDirectPathNotDisabledByEnv() {
    assumeFalse(Boolean.parseBoolean(System.getenv("GOOGLE_CLOUD_DISABLE_DIRECT_PATH")));
  }

  private static final class CapturingLogHandler extends Handler {
    private final List<LogRecord> records = new ArrayList<>();

    @Override
    public void publish(LogRecord record) {
      records.add(record);
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}
  }
}

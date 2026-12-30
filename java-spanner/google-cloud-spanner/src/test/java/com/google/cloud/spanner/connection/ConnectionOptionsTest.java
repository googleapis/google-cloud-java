/*
 * Copyright 2019 Google LLC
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

package com.google.cloud.spanner.connection;

import static com.google.cloud.spanner.connection.ConnectionOptions.Builder.SPANNER_OMNI_PATTERN;
import static com.google.cloud.spanner.connection.ConnectionOptions.Builder.SPANNER_URI_PATTERN;
import static com.google.cloud.spanner.connection.ConnectionOptions.DEFAULT_ENDPOINT;
import static com.google.cloud.spanner.connection.ConnectionOptions.determineHost;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.Timestamp;
import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.ForceCloseSpannerFunction;
import com.google.cloud.spanner.Spanner;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerOptions;
import com.google.cloud.spanner.TimestampBound;
import com.google.cloud.spanner.connection.ConnectionOptions.StartupPropertyPolicy;
import com.google.cloud.spanner.connection.SpannerPool.CheckAndCloseSpannersMode;
import com.google.cloud.spanner.connection.SpannerPool.SpannerPoolKey;
import com.google.cloud.spanner.omni.SpannerOmniCredentials;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.hash.Hashing;
import com.google.common.io.BaseEncoding;
import com.google.common.io.Files;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import org.jspecify.annotations.Nullable;
import org.junit.Assume;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ConnectionOptionsTest {
  private static final String FILE_TEST_PATH =
      Objects.requireNonNull(ConnectionOptionsTest.class.getResource("test-key.json")).getFile();
  private static final String DEFAULT_HOST = null;
  private static final String TEST_PROJECT = "test-project-123";
  private static final String TEST_INSTANCE = "test-instance-123";
  private static final String TEST_DATABASE = "test-database-123";

  @Test
  public void testBuildWithURIWithDots() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/some-company.com:test-project-123/instances/test-instance-123/databases/test-database-123");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo(DEFAULT_HOST);
    assertThat(options.getProjectId()).isEqualTo("some-company.com:test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(ConnectionOptions.DEFAULT_AUTOCOMMIT);
    assertThat(options.isReadOnly()).isEqualTo(ConnectionOptions.DEFAULT_READONLY);
  }

  @Test
  public void testBuildWithValidURIAndCredentialsFileURL() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo(DEFAULT_HOST);
    assertThat(options.getProjectId()).isEqualTo("test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(ConnectionOptions.DEFAULT_AUTOCOMMIT);
    assertThat(options.isReadOnly()).isEqualTo(ConnectionOptions.DEFAULT_READONLY);
  }

  @Test
  public void testBuildWithValidURIAndProperties() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123?autocommit=false;readonly=true");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo(DEFAULT_HOST);
    assertThat(options.getProjectId()).isEqualTo("test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(false);
    assertThat(options.isReadOnly()).isEqualTo(true);
  }

  @Test
  public void testBuildWithHostAndValidURI() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner://test-spanner.googleapis.com/projects/test-project-123/instances/test-instance-123/databases/test-database-123");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo("https://test-spanner.googleapis.com");
    assertThat(options.getProjectId()).isEqualTo("test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(ConnectionOptions.DEFAULT_AUTOCOMMIT);
    assertThat(options.isReadOnly()).isEqualTo(ConnectionOptions.DEFAULT_READONLY);
  }

  @Test
  public void testBuildWithLocalhostPortAndValidURI() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner://localhost:8443/projects/test-project-123/instances/test-instance-123/databases/test-database-123");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo("https://localhost:8443");
    assertThat(options.getProjectId()).isEqualTo("test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(ConnectionOptions.DEFAULT_AUTOCOMMIT);
    assertThat(options.isReadOnly()).isEqualTo(ConnectionOptions.DEFAULT_READONLY);
  }

  @Test
  public void testBuildWithAutoConfigEmulator() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123?autoConfigEmulator=true");
    ConnectionOptions options = builder.build();
    assertEquals("http://localhost:9010", options.getHost());
    assertEquals("test-project-123", options.getProjectId());
    assertEquals("test-instance-123", options.getInstanceId());
    assertEquals("test-database-123", options.getDatabaseName());
    assertEquals(NoCredentials.getInstance(), options.getCredentials());
    assertTrue(options.isUsePlainText());
  }

  @Test
  public void testDetermineHost() {
    final String uriWithoutHost =
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123";
    Matcher matcherWithoutHost = SPANNER_URI_PATTERN.matcher(uriWithoutHost);
    assertTrue(matcherWithoutHost.find());
    final String uriWithHost =
        "cloudspanner://custom.host.domain:1234/projects/test-project-123/instances/test-instance-123/databases/test-database-123";
    Matcher matcherWithHost = SPANNER_URI_PATTERN.matcher(uriWithHost);
    assertTrue(matcherWithHost.find());

    assertEquals(
        DEFAULT_HOST,
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ false,
            ImmutableMap.of()));
    assertEquals(
        DEFAULT_HOST,
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ false,
            ImmutableMap.of("FOO", "bar")));
    assertEquals(
        "http://localhost:9010",
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ false,
            ImmutableMap.of()));
    assertEquals(
        "http://localhost:9011",
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ false,
            ImmutableMap.of("SPANNER_EMULATOR_HOST", "localhost:9011")));
    assertEquals(
        "http://localhost:9010",
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ true,
            ImmutableMap.of()));
    assertEquals(
        "http://localhost:9011",
        determineHost(
            matcherWithoutHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ true,
            ImmutableMap.of("SPANNER_EMULATOR_HOST", "localhost:9011")));

    // A host in the connection string has precedence over all other options.
    assertEquals(
        "https://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ false,
            ImmutableMap.of()));
    assertEquals(
        "http://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ true,
            ImmutableMap.of()));
    assertEquals(
        "http://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ true,
            ImmutableMap.of()));
    assertEquals(
        "https://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ false,
            ImmutableMap.of()));
    assertEquals(
        "http://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ true,
            ImmutableMap.of("SPANNER_EMULATOR_HOST", "localhost:9011")));
    assertEquals(
        "https://custom.host.domain:1234",
        determineHost(
            matcherWithHost,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ false,
            ImmutableMap.of("SPANNER_EMULATOR_HOST", "localhost:9011")));

    // The 'endpoint' connection URL property can also be used to connect to the emulator.
    // Using this property is sometimes easier than adding the URL to the host part of the
    // connection string, for example because it can be added to the Properties object that
    // is used by JDBC.
    assertEquals(
        "http://localhost:9010",
        determineHost(
            matcherWithoutHost,
            "localhost:9010",
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ true,
            ImmutableMap.of()));
    // A value for the 'endpoint' connection property overrides any value in the host group.
    assertEquals(
        "https://my.endpoint:1234",
        determineHost(
            matcherWithHost,
            "my.endpoint:1234",
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ false,
            ImmutableMap.of("SPANNER_EMULATOR_HOST", "localhost:9011")));
    assertEquals(
        "http://my.endpoint.local:1234",
        determineHost(
            matcherWithHost,
            "my.endpoint.local:1234",
            /* autoConfigEmulator= */ false,
            /* usePlainText= */ true,
            ImmutableMap.of()));
  }

  @Test
  public void testBuildWithRouteToLeader() {
    final String BASE_URI =
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123";
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(BASE_URI + "?routeToLeader=false");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertEquals(options.getHost(), DEFAULT_HOST);
    assertEquals(options.getProjectId(), TEST_PROJECT);
    assertEquals(options.getInstanceId(), TEST_INSTANCE);
    assertEquals(options.getDatabaseName(), TEST_DATABASE);
    assertFalse(options.isRouteToLeader());

    // Test for default behavior for routeToLeader property.
    builder = ConnectionOptions.newBuilder().setUri(BASE_URI);
    builder.setCredentialsUrl(FILE_TEST_PATH);
    options = builder.build();
    assertTrue(options.isRouteToLeader());
  }

  @Test
  public void testBuildWithEndToEndTracingEnabled() {
    final String BASE_URI =
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123";
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(BASE_URI + "?enableEndToEndTracing=true");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertEquals(options.getHost(), DEFAULT_HOST);
    assertEquals(options.getProjectId(), TEST_PROJECT);
    assertEquals(options.getInstanceId(), TEST_INSTANCE);
    assertEquals(options.getDatabaseName(), TEST_DATABASE);
    assertTrue(options.isEndToEndTracingEnabled());

    // Test for default behavior for enableEndToEndTracing property.
    builder = ConnectionOptions.newBuilder().setUri(BASE_URI);
    builder.setCredentialsUrl(FILE_TEST_PATH);
    options = builder.build();
    assertFalse(options.isEndToEndTracingEnabled());
  }

  @Test
  public void testBuildWithAutoConfigEmulatorAndHost() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner://central-emulator.local:8080/projects/test-project-123/instances/test-instance-123/databases/test-database-123?autoConfigEmulator=true");
    ConnectionOptions options = builder.build();
    assertEquals("http://central-emulator.local:8080", options.getHost());
    assertEquals("test-project-123", options.getProjectId());
    assertEquals("test-instance-123", options.getInstanceId());
    assertEquals("test-database-123", options.getDatabaseName());
    assertEquals(NoCredentials.getInstance(), options.getCredentials());
    assertTrue(options.isUsePlainText());
  }

  @Test
  public void testBuildWithAutoConfigEmulatorAndEndpoint() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123?autoConfigEmulator=true;endpoint=central-emulator.local:8080");
    ConnectionOptions options = builder.build();
    assertEquals("http://central-emulator.local:8080", options.getHost());
    assertEquals("test-project-123", options.getProjectId());
    assertEquals("test-instance-123", options.getInstanceId());
    assertEquals("test-database-123", options.getDatabaseName());
    assertEquals(NoCredentials.getInstance(), options.getCredentials());
    assertTrue(options.isUsePlainText());
  }

  @Test
  public void testBuildWithDefaultProjectPlaceholder() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "cloudspanner:/projects/default_project_id/instances/test-instance-123/databases/test-database-123");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo(DEFAULT_HOST);
    String projectId = SpannerOptions.getDefaultProjectId();
    if (projectId == null) {
      projectId =
          ((ServiceAccountCredentials) new CredentialsService().createCredentials(FILE_TEST_PATH))
              .getProjectId();
    }
    assertThat(options.getProjectId()).isEqualTo(projectId);
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(ConnectionOptions.DEFAULT_AUTOCOMMIT);
    assertThat(options.isReadOnly()).isEqualTo(ConnectionOptions.DEFAULT_READONLY);
  }

  @Test
  public void testBuilderSetUri() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();

    // set valid uri's
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database");
    builder.setUri("cloudspanner:/projects/test-project-123/instances/test-instance");
    builder.setUri("cloudspanner:/projects/test-project-123");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance/databases/test-database");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance");
    builder.setUri("cloudspanner://spanner.googleapis.com/projects/test-project-123");

    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?autocommit=true");
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance?autocommit=true");
    builder.setUri("cloudspanner:/projects/test-project-123?autocommit=true");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance/databases/test-database?autocommit=true");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance?autocommit=true");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123?autocommit=true");

    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?autocommit=true;readonly=false");
    builder.setUri(
        "cloudspanner:/projects/test-project-123/instances/test-instance?autocommit=true;readonly=false");
    builder.setUri("cloudspanner:/projects/test-project-123?autocommit=true;readonly=false");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance/databases/test-database?autocommit=true;readonly=false");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/instances/test-instance?autocommit=true;readonly=false");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123?autocommit=true;readonly=false");
    builder.setUri(
        "cloudspanner://spanner.googleapis.com/projects/test-project-123?statement_timeout='10s';transaction_timeout='60s'");

    // set invalid uri's
    setInvalidUri(
        builder, "/projects/test-project-123/instances/test-instance/databases/test-database");
    setInvalidUri(builder, "cloudspanner:/test-project-123/test-instance/test-database");
    setInvalidUri(
        builder,
        "cloudspanner:spanner.googleapis.com/projects/test-project-123/instances/test-instance/databases/test-database");
    setInvalidUri(
        builder,
        "cloudspanner://spanner.googleapis.com/projects/test-project-$$$/instances/test-instance/databases/test-database");
    setInvalidUri(
        builder,
        "cloudspanner://spanner.googleapis.com/projects/test-project-123/databases/test-database");
    setInvalidUri(
        builder,
        "cloudspanner:/projects/test_project_123/instances/test-instance/databases/test-database");

    // Set URI's that are valid, but that contain unknown properties.
    setInvalidProperty(
        builder,
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?read=false",
        "read");
    setInvalidProperty(
        builder,
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?read=false;autocommit=true",
        "read");
    setInvalidProperty(
        builder,
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?read=false;auto=true",
        "read, auto");
  }

  private void setInvalidUri(ConnectionOptions.Builder builder, String uri) {
    assertThrows(IllegalArgumentException.class, () -> builder.setUri(uri));
  }

  private void setInvalidProperty(
      ConnectionOptions.Builder builder, String uri, String expectedInvalidProperties) {
    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, () -> builder.setUri(uri));
    assertTrue(exception.getMessage(), exception.getMessage().contains(expectedInvalidProperties));
  }

  @Test
  public void testParseUriProperty() {
    final String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";

    assertThat(ConnectionOptions.parseUriProperty(baseUri, "autocommit")).isNull();
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?autocommit=true", "autocommit"))
        .isEqualTo("true");
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?autocommit=false", "autocommit"))
        .isEqualTo("false");
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?autocommit=true;", "autocommit"))
        .isEqualTo("true");
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?autocommit=false;", "autocommit"))
        .isEqualTo("false");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?autocommit=true;readOnly=false", "autocommit"))
        .isEqualTo("true");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?autocommit=false;readOnly=false", "autocommit"))
        .isEqualTo("false");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?readOnly=false;autocommit=true", "autocommit"))
        .isEqualTo("true");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?readOnly=false;autocommit=false", "autocommit"))
        .isEqualTo("false");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?readOnly=false;autocommit=true;foo=bar", "autocommit"))
        .isEqualTo("true");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?readOnly=false;autocommit=false;foo=bar", "autocommit"))
        .isEqualTo("false");

    // case insensitive
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?AutoCommit=true", "autocommit"))
        .isEqualTo("true");
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?AutoCommit=false", "autocommit"))
        .isEqualTo("false");

    // ; instead of ? before the properties is ok
    assertThat(ConnectionOptions.parseUriProperty(baseUri + ";autocommit=true", "autocommit"))
        .isEqualTo("true");

    // forgot the ? or ; before the properties
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "autocommit=true", "autocommit"))
        .isNull();
    // substring is not ok
    assertThat(ConnectionOptions.parseUriProperty(baseUri + "?isautocommit=true", "autocommit"))
        .isNull();
  }

  @Test
  public void testParseProperties() {
    final String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    assertThat(ConnectionOptions.parseProperties(baseUri + "?autocommit=true"))
        .isEqualTo(Collections.singletonList("autocommit"));
    assertThat(ConnectionOptions.parseProperties(baseUri + "?autocommit=true;readonly=false"))
        .isEqualTo(Arrays.asList("autocommit", "readonly"));
    assertThat(ConnectionOptions.parseProperties(baseUri + "?autocommit=true;READONLY=false"))
        .isEqualTo(Arrays.asList("autocommit", "READONLY"));
    assertThat(ConnectionOptions.parseProperties(baseUri + ";autocommit=true;readonly=false"))
        .isEqualTo(Arrays.asList("autocommit", "readonly"));
    assertThat(ConnectionOptions.parseProperties(baseUri + ";autocommit=true;readonly=false;"))
        .isEqualTo(Arrays.asList("autocommit", "readonly"));
  }

  @Test
  public void testParsePropertiesSpecifiedMultipleTimes() {
    final String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?autocommit=true;autocommit=false", "autocommit"))
        .isEqualTo("true");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + "?autocommit=false;autocommit=true", "autocommit"))
        .isEqualTo("false");
    assertThat(
            ConnectionOptions.parseUriProperty(
                baseUri + ";autocommit=false;readonly=false;autocommit=true", "autocommit"))
        .isEqualTo("false");
    ConnectionOptions.newBuilder()
        .setUri(
            "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                + ";autocommit=false;readonly=false;autocommit=true");
  }

  @Test
  public void testParseOAuthToken() {
    assertThat(
            ConnectionOptions.parseUriProperty(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?oauthtoken=RsT5OjbzRn430zqMLgV3Ia",
                "OAuthToken"))
        .isEqualTo("RsT5OjbzRn430zqMLgV3Ia");
    // Try to use both credentials and an OAuth token. That should fail.
    ConnectionOptions.Builder builder =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?OAuthToken=RsT5OjbzRn430zqMLgV3Ia;credentials=/path/to/credentials.json");
    IllegalArgumentException exception =
        assertThrows(IllegalArgumentException.class, builder::build);
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains(
                "Specify only one of credentialsUrl, encodedCredentials, credentialsProvider and"
                    + " OAuth token"));

    // Now try to use only an OAuth token.
    builder =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?OAuthToken=RsT5OjbzRn430zqMLgV3Ia");
    ConnectionOptions options = builder.build();
    assertThat(options.getCredentials()).isInstanceOf(GoogleCredentials.class);
    GoogleCredentials credentials = (GoogleCredentials) options.getCredentials();
    assertThat(credentials.getAccessToken().getTokenValue()).isEqualTo("RsT5OjbzRn430zqMLgV3Ia");
  }

  @Test
  public void testSetOAuthToken() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setOAuthToken("RsT5OjbzRn430zqMLgV3Ia")
            .build();
    assertThat(options.getCredentials()).isInstanceOf(GoogleCredentials.class);
    GoogleCredentials credentials = (GoogleCredentials) options.getCredentials();
    assertThat(credentials.getAccessToken()).isNotNull();
    assertThat(credentials.getAccessToken().getTokenValue()).isEqualTo("RsT5OjbzRn430zqMLgV3Ia");
  }

  @Test
  public void testSetOAuthTokenAndCredentials() {
    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
                    .setOAuthToken("RsT5OjbzRn430zqMLgV3Ia")
                    .setCredentialsUrl(FILE_TEST_PATH)
                    .build());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains(
                "Specify only one of credentialsUrl, encodedCredentials, credentialsProvider and"
                    + " OAuth token"));
  }

  @Test
  public void testLenient() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?lenient=true;foo=bar")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertThat(options.getWarnings()).isNotNull();
    assertThat(options.getWarnings()).contains("foo");
    assertThat(options.getWarnings()).doesNotContain("lenient");

    options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?bar=foo;lenient=true")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertThat(options.getWarnings()).isNotNull();
    assertThat(options.getWarnings()).contains("bar");
    assertThat(options.getWarnings()).doesNotContain("lenient");

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?bar=foo")
                    .setCredentialsUrl(FILE_TEST_PATH)
                    .build());
    assertTrue(exception.getMessage(), exception.getMessage().contains("bar"));

    ConnectionOptions validLenientOptions =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?lenient=true")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertNull(validLenientOptions.getWarnings());
  }

  @Test
  public void testMinSessions() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?minSessions=400")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertThat(options.getMinSessions()).isEqualTo(400);
    assertThat(options.getSessionPoolOptions().getMinSessions()).isEqualTo(400);
  }

  @Test
  public void testMaxSessions() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxSessions=4000")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertThat(options.getMaxSessions()).isEqualTo(4000);
    assertThat(options.getSessionPoolOptions().getMaxSessions()).isEqualTo(4000);
  }

  @Test
  public void testTrackSessionLeaks() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?trackSessionLeaks=false")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertFalse(options.getSessionPoolOptions().isTrackStackTraceOfSessionCheckout());
  }

  @Test
  public void testTrackSessionLeaksDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertTrue(options.getSessionPoolOptions().isTrackStackTraceOfSessionCheckout());
  }

  @Test
  public void testTrackConnectionLeaks() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?trackConnectionLeaks=false")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertFalse(options.isTrackConnectionLeaks());
  }

  @Test
  public void testTrackConnectionLeaksDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertTrue(options.isTrackConnectionLeaks());
  }

  @Test
  public void testDataBoostEnabled() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?dataBoostEnabled=true")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertTrue(options.isDataBoostEnabled());
  }

  @Test
  public void testDataBoostEnabledDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertFalse(options.isDataBoostEnabled());
  }

  @Test
  public void testAutoPartitionMode() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?autoPartitionMode=true")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertTrue(options.isAutoPartitionMode());
  }

  @Test
  public void testAutoPartitionModeDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertFalse(options.isAutoPartitionMode());
  }

  @Test
  public void testMaxPartitions() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitions=4")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertEquals(4, options.getMaxPartitions());
  }

  @Test
  public void testMaxPartitionsDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertEquals(0, options.getMaxPartitions());
  }

  @Test
  public void testMaxPartitionsInvalidValue() {
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitions=-1")
                .setCredentialsUrl(FILE_TEST_PATH)
                .build());
  }

  @Test
  public void testMaxPartitionsNonNumeric() {
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitions=four")
                .setCredentialsUrl(FILE_TEST_PATH)
                .build());
  }

  @Test
  public void testMaxPartitionedParallelism() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitionedParallelism=4")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertEquals(4, options.getMaxPartitionedParallelism());
  }

  @Test
  public void testMaxPartitionedParallelismDefault() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentialsUrl(FILE_TEST_PATH)
            .build();
    assertEquals(1, options.getMaxPartitionedParallelism());
  }

  @Test
  public void testMaxPartitionedParallelismInvalidValue() {
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitionedParallelism=-1")
                .setCredentialsUrl(FILE_TEST_PATH)
                .build());
  }

  @Test
  public void testMaxPartitionedParallelismNonNumeric() {
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxPartitionedParallelism=four")
                .setCredentialsUrl(FILE_TEST_PATH)
                .build());
  }

  @Test
  public void testLocalConnectionError() {
    String uri =
        "cloudspanner://localhost:1/projects/test-project/instances/test-instance/databases/test-database?usePlainText=true";
    ConnectionOptions options = ConnectionOptions.newBuilder().setUri(uri).build();
    SpannerException exception = assertThrows(SpannerException.class, options::getConnection);
    assertEquals(ErrorCode.UNAVAILABLE, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains(
                String.format(
                    "The connection string '%s' contains host 'localhost:1', but no running",
                    uri)));
  }

  @Test
  public void testInvalidCredentials() {
    String uri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentials=/some/non/existing/path";
    SpannerException exception =
        assertThrows(
            SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains("Invalid credentials path specified: /some/non/existing/path"));
    assertNotNull(exception.getCause());
  }

  @Test
  public void testNonBase64EncodedCredentials() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String uri =
              "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?encodedCredentials=not-a-base64-string/";
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains("The encoded credentials could not be decoded as a base64 string."));
          assertFalse(
              exception.getMessage(), exception.getMessage().contains("not-a-base64-string/"));
          assertNull(exception.getCause());
        });
  }

  @Test
  public void testInvalidEncodedCredentials() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url()
                  .encode("not-a-credentials-JSON-string".getBytes(StandardCharsets.UTF_8));
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?encodedCredentials=%s",
                  encoded);
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      "The encoded credentials do not contain a valid Google Cloud credentials JSON"
                          + " string."));
          assertFalse(
              exception.getMessage(),
              exception.getMessage().contains("not-a-credentials-JSON-string"));
          assertFalse(exception.getMessage(), exception.getMessage().contains(encoded));
          assertNull(exception.getCause());
        });
  }

  @Test
  public void testValidEncodedCredentials() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.asByteSource(new File(FILE_TEST_PATH)).read());
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?encodedCredentials=%s",
                  encoded);

          ConnectionOptions options = ConnectionOptions.newBuilder().setUri(uri).build();
          assertEquals(
              "encoded:" + Hashing.sha256().hashString(encoded, StandardCharsets.UTF_8).toString(),
              options.getEncodedCredentialsHash());
          assertNull(
              options.getInitialConnectionPropertyValue(ConnectionProperties.ENCODED_CREDENTIALS));
          assertEquals(
              new CredentialsService().createCredentials(FILE_TEST_PATH), options.getCredentials());
        });
  }

  @Test
  public void testOAuthTokenCredentials() {
    String uri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?oauthToken=my-secret-token";
    ConnectionOptions options = ConnectionOptions.newBuilder().setUri(uri).build();
    assertEquals(
        "oauth:"
            + Hashing.sha256().hashString("my-secret-token", StandardCharsets.UTF_8).toString(),
        options.getOAuthTokenHash());
    assertNull(options.getInitialConnectionPropertyValue(ConnectionProperties.OAUTH_TOKEN));
    assertNotNull(options.getCredentials());
  }

  @Test
  public void testValidEncodedCredentials_WithoutEnablingProperty() throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.asByteSource(new File(FILE_TEST_PATH)).read());
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?encodedCredentials=%s",
                  encoded);

          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
        });
  }

  @Test
  public void testSetCredentialsAndEncodedCredentials() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.asByteSource(new File(FILE_TEST_PATH)).read());
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentials=%s;encodedCredentials=%s",
                  FILE_TEST_PATH, encoded);

          IllegalArgumentException e =
              assertThrows(
                  IllegalArgumentException.class,
                  () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertTrue(
              e.getMessage(),
              e.getMessage()
                  .contains(
                      "Specify only one of credentialsUrl, encodedCredentials, credentialsProvider"
                          + " and OAuth token"));
        });
  }

  public static class TestCredentialsProvider implements CredentialsProvider {
    @Override
    public Credentials getCredentials() {
      return NoCredentials.getInstance();
    }
  }

  public static class CredentialsProviderWithoutNoArgConstructor implements CredentialsProvider {
    public CredentialsProviderWithoutNoArgConstructor(String argument) {}

    @Override
    public Credentials getCredentials() {
      return NoCredentials.getInstance();
    }
  }

  public static class ChannelProviderWithoutNoArgConstructor
      implements ConnectionOptions.ExternalChannelProvider {
    public ChannelProviderWithoutNoArgConstructor(String argument) {}

    @Override
    public com.google.api.gax.rpc.TransportChannelProvider getChannelProvider(
        String host, int port) {
      return null;
    }
  }

  public static class ProviderWithFailingConstructor implements CredentialsProvider {
    public ProviderWithFailingConstructor() {
      throw new IllegalArgumentException("Simulated constructor failure");
    }

    @Override
    public Credentials getCredentials() {
      return NoCredentials.getInstance();
    }
  }

  public static class ProviderWithPrivateConstructor implements CredentialsProvider {
    private ProviderWithPrivateConstructor() {}

    @Override
    public Credentials getCredentials() {
      return NoCredentials.getInstance();
    }
  }

  public abstract static class AbstractTestCredentialsProvider implements CredentialsProvider {
    public AbstractTestCredentialsProvider() {}
  }

  public static class ProviderThrowingIOException implements CredentialsProvider {
    @Override
    public Credentials getCredentials() throws IOException {
      throw new IOException("Simulated IO failure");
    }
  }

  public static void runWithSystemPropertyEnabled(
      String systemPropertyName, ThrowingRunnable runnable) throws Throwable {
    String originalValue = System.getProperty(systemPropertyName);
    System.setProperty(systemPropertyName, "true");
    try {
      runnable.run();
    } finally {
      if (originalValue == null) {
        System.clearProperty(systemPropertyName);
      } else {
        System.setProperty(systemPropertyName, originalValue);
      }
    }
  }

  static void runWithSystemPropertyDisabled(String systemPropertyName, ThrowingRunnable runnable)
      throws Throwable {
    String originalValue = System.getProperty(systemPropertyName);
    System.clearProperty(systemPropertyName);
    try {
      runnable.run();
    } finally {
      if (originalValue != null) {
        System.setProperty(systemPropertyName, originalValue);
      }
    }
  }

  @Test
  public void testValidCredentialsProvider() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  TestCredentialsProvider.class.getName());

          ConnectionOptions options = ConnectionOptions.newBuilder().setUri(uri).build();
          assertEquals(NoCredentials.getInstance(), options.getCredentials());
        });
  }

  @Test
  public void testValidCredentialsProvider_WithoutEnablingSystemProperty() throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  TestCredentialsProvider.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
          assertEquals(
              "FAILED_PRECONDITION: credentialsProvider can only be used if the system property"
                  + " ENABLE_CREDENTIALS_PROVIDER has been set to true. Start the application with"
                  + " the JVM command line option -DENABLE_CREDENTIALS_PROVIDER=true",
              exception.getMessage());
        });
  }

  @Test
  public void testSetCredentialsAndCredentialsProvider() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentials=%s;credentialsProvider=%s",
                  FILE_TEST_PATH, NoCredentialsProvider.class.getName());

          IllegalArgumentException e =
              assertThrows(
                  IllegalArgumentException.class,
                  () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertTrue(
              e.getMessage(),
              e.getMessage()
                  .contains(
                      "Specify only one of credentialsUrl, encodedCredentials, credentialsProvider"
                          + " and OAuth token"));
        });
  }

  @Test
  public void testCredentialsProvider_NotLoadedWithoutSystemProperty() throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=com.google.cloud.spanner.connection.NonExistentClass";

          // Setting the URI must NOT load the class. If it attempted reflection, it would throw
          // INVALID_ARGUMENT.
          ConnectionOptions.Builder builder = ConnectionOptions.newBuilder().setUri(uri);

          // Building options without the system property must fail with FAILED_PRECONDITION
          // (guarded property check), NOT INVALID_ARGUMENT (unknown class), proving that
          // the system property guard is checked before any class loading is attempted.
          SpannerException exception = assertThrows(SpannerException.class, builder::build);
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
          assertEquals(
              "FAILED_PRECONDITION: credentialsProvider can only be used if the system property"
                  + " ENABLE_CREDENTIALS_PROVIDER has been set to true. Start the application with"
                  + " the JVM command line option -DENABLE_CREDENTIALS_PROVIDER=true",
              exception.getMessage());
        });
  }

  @Test
  public void testCredentialsProvider_ClassDoesNotImplementCredentialsProvider() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  String.class.getName());

          ConnectionOptions.Builder builder = ConnectionOptions.newBuilder().setUri(uri);

          SpannerException exception = assertThrows(SpannerException.class, builder::build);
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertEquals(
              String.format(
                  "INVALID_ARGUMENT: Class %s does not implement %s",
                  String.class.getName(), CredentialsProvider.class.getName()),
              exception.getMessage());
        });
  }

  @Test
  public void testCredentialsProviderConverter_DirectCallWithoutSystemProperty() throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          SpannerException exception =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ClientSideStatementValueConverters.CredentialsProviderConverter.INSTANCE
                          .convert(TestCredentialsProvider.class.getName()));
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
        });
  }

  @Test
  public void testCredentialsProvider_NonExistentClass() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=com.google.cloud.spanner.connection.NonExistentClass";
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      "Unknown or invalid CredentialsProvider class name:"
                          + " com.google.cloud.spanner.connection.NonExistentClass"));
        });
  }

  @Test
  public void testCredentialsProvider_NoPublicNoArgConstructor() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  CredentialsProviderWithoutNoArgConstructor.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception.getMessage().contains("does not have a public no-arg constructor"));
        });
  }

  @Test
  public void testCredentialsProvider_ConstructorThrowsException() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  ProviderWithFailingConstructor.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception.getMessage().contains("Simulated constructor failure"));
        });
  }

  @Test
  public void testCredentialsProvider_PrivateNoArgConstructor() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  ProviderWithPrivateConstructor.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception.getMessage().contains("does not have a public no-arg constructor"));
        });
  }

  @Test
  public void testCredentialsProvider_AbstractClass() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  AbstractTestCredentialsProvider.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception.getMessage().contains("is abstract and cannot be instantiated"));
        });
  }

  @Test
  public void testCredentialsProvider_NullAndEmptyInput() {
    assertNull(
        ClientSideStatementValueConverters.CredentialsProviderConverter.INSTANCE.convert(null));
    assertNull(
        ClientSideStatementValueConverters.CredentialsProviderConverter.INSTANCE.convert(""));
    assertNull(
        ClientSideStatementValueConverters.ExternalChannelProviderConverter.INSTANCE.convert(null));
    assertNull(
        ClientSideStatementValueConverters.ExternalChannelProviderConverter.INSTANCE.convert(""));
    assertNull(
        ClientSideStatementValueConverters.GrpcInterceptorProviderConverter.INSTANCE.convert(null));
    assertNull(
        ClientSideStatementValueConverters.GrpcInterceptorProviderConverter.INSTANCE.convert(""));
  }

  @Test
  public void testCredentialsProvider_GetCredentialsThrowsIOException() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String uri =
              String.format(
                  "cloudspanner:/projects/test-project/instances/test-instance/databases/test-database?credentialsProvider=%s",
                  ProviderThrowingIOException.class.getName());
          SpannerException exception =
              assertThrows(
                  SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      "Failed to get credentials from CredentialsProvider: Simulated IO failure"));
        });
  }

  @Test
  public void testExternalChannelProvider() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";

          ConnectionOptions options =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();

          TransportChannelProvider provider = options.getChannelProvider();
          assertTrue(provider instanceof InstantiatingGrpcChannelProvider);
          assertEquals(
              "spanner.googleapis.com:443",
              ((InstantiatingGrpcChannelProvider) provider).getEndpoint());
        });
  }

  @Test
  public void testExternalChannelProvider_WithUniverseDomain() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";

          // Custom universeDomain without explicit host should use spanner.<universeDomain>.
          ConnectionOptions optionsWithUniverseDomain =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?universeDomain=abc.goog;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          TransportChannelProvider providerWithUniverseDomain =
              optionsWithUniverseDomain.getChannelProvider();
          assertTrue(providerWithUniverseDomain instanceof InstantiatingGrpcChannelProvider);
          assertEquals(
              "spanner.abc.goog:443",
              ((InstantiatingGrpcChannelProvider) providerWithUniverseDomain).getEndpoint());

          // Empty universeDomain without explicit host should fall back to googleapis.com.
          ConnectionOptions optionsWithEmptyUniverseDomain =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?universeDomain=;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          TransportChannelProvider providerWithEmptyUniverseDomain =
              optionsWithEmptyUniverseDomain.getChannelProvider();
          assertTrue(providerWithEmptyUniverseDomain instanceof InstantiatingGrpcChannelProvider);
          assertEquals(
              "spanner.googleapis.com:443",
              ((InstantiatingGrpcChannelProvider) providerWithEmptyUniverseDomain).getEndpoint());

          // Explicit URI host and port should take precedence over universeDomain.
          ConnectionOptions optionsWithHostAndUniverseDomain =
              ConnectionOptions.newBuilder()
                  .setUri(
                      "cloudspanner://custom.host.abc.goog:1234/projects/test-project-123/instances/test-instance/databases/test-database?universeDomain=abc.goog;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          TransportChannelProvider providerWithHost =
              optionsWithHostAndUniverseDomain.getChannelProvider();
          assertTrue(providerWithHost instanceof InstantiatingGrpcChannelProvider);
          assertEquals(
              "custom.host.abc.goog:1234",
              ((InstantiatingGrpcChannelProvider) providerWithHost).getEndpoint());

          // Explicit endpoint property should take precedence over universeDomain.
          ConnectionOptions optionsWithEndpointAndUniverseDomain =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?endpoint=my.endpoint.abc.goog:5678;universeDomain=abc.goog;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          TransportChannelProvider providerWithEndpoint =
              optionsWithEndpointAndUniverseDomain.getChannelProvider();
          assertTrue(providerWithEndpoint instanceof InstantiatingGrpcChannelProvider);
          assertEquals(
              "my.endpoint.abc.goog:5678",
              ((InstantiatingGrpcChannelProvider) providerWithEndpoint).getEndpoint());

          // Verify end-to-end SpannerPool propagates the universe-scoped channel provider.
          ConnectionImpl connection = mock(ConnectionImpl.class);
          AtomicBoolean executedConfigurator = new AtomicBoolean(false);
          ConnectionOptions poolOptions =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?universeDomain=abc.goog;usePlainText=true;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                  .setCredentials(NoCredentials.getInstance())
                  .setConfigurator(
                      optionsBuilder -> {
                        executedConfigurator.set(true);
                        SpannerOptions spannerOptions = optionsBuilder.build();
                        assertEquals("abc.goog", spannerOptions.getUniverseDomain());
                        assertEquals("https://spanner.abc.goog", spannerOptions.getHost());
                        assertTrue(
                            spannerOptions.getChannelProvider()
                                instanceof InstantiatingGrpcChannelProvider);
                        assertEquals(
                            "spanner.abc.goog:443",
                            ((InstantiatingGrpcChannelProvider) spannerOptions.getChannelProvider())
                                .getEndpoint());
                      })
                  .build();
          Spanner spanner = SpannerPool.INSTANCE.getSpanner(poolOptions, connection);
          spanner.close();
          SpannerPool.INSTANCE.removeConnection(poolOptions, connection);
          assertTrue(executedConfigurator.get());
        });
  }

  @Test
  public void testExternalChannelProvider_WithValidUniverseDomains() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          String maxLabel = Strings.repeat("a", 63);
          String maxLengthDomain =
              Strings.repeat("a", 60)
                  + "."
                  + Strings.repeat("b", 60)
                  + "."
                  + Strings.repeat("c", 60)
                  + "."
                  + Strings.repeat("d", 62);
          assertEquals(245, maxLengthDomain.length());

          for (String universeDomain :
              Arrays.asList(
                  "googleapis.com",
                  "abc.goog",
                  "a.b",
                  "a-1.b-2.example-3.goog",
                  "ABC.GOOG",
                  "localhost",
                  maxLabel + ".goog",
                  maxLengthDomain)) {
            ConnectionOptions options =
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?universeDomain="
                            + universeDomain
                            + ";channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                    .setCredentials(NoCredentials.getInstance())
                    .build();
            TransportChannelProvider provider = options.getChannelProvider();
            assertTrue(provider instanceof InstantiatingGrpcChannelProvider);
            assertEquals(
                "spanner." + universeDomain + ":443",
                ((InstantiatingGrpcChannelProvider) provider).getEndpoint());
          }
        });
  }

  @Test
  public void testUniverseDomain_RejectsInvalidAndUrlInjectionValues() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          String overlongLabel = Strings.repeat("a", 64) + ".goog";
          String overlongDomain =
              Strings.repeat("a", 60)
                  + "."
                  + Strings.repeat("b", 60)
                  + "."
                  + Strings.repeat("c", 60)
                  + "."
                  + Strings.repeat("d", 63);
          assertEquals(246, overlongDomain.length());

          // Test URL-injection and malformed domain payloads passed via connection URI.
          for (String invalidDomain :
              Arrays.asList(
                  "ignored@attacker.com:8443",
                  "ignored@attacker.com",
                  "abc.goog:8443",
                  "abc.goog:443",
                  "abc.goog/injected",
                  "abc.goog/",
                  "abc.goog#frag",
                  "abc.goog/injected#frag",
                  "https://attacker.com",
                  "abc.goog\\attacker.com",
                  "ignored%40attacker.com",
                  "abc%2egoog",
                  " abc.goog",
                  "abc.goog ",
                  "abc .goog",
                  "abc.goog\t",
                  "[::1]",
                  "abc_def.goog",
                  "abc$def.goog",
                  ".abc.goog",
                  "abc.goog.",
                  "abc..goog",
                  "-abc.goog",
                  "abc-.goog",
                  "abc.-goog",
                  "abc.goog-",
                  overlongLabel,
                  overlongDomain)) {
            IllegalArgumentException uriException =
                assertThrows(
                    "Expected URI with universeDomain=" + invalidDomain + " to be rejected",
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(
                                baseUri
                                    + "?universeDomain="
                                    + invalidDomain
                                    + ";channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                uriException.getMessage(),
                uriException.getMessage().contains("Invalid universe domain"));

            // Also verify rejection when set programmatically via setConnectionPropertyValue.
            IllegalArgumentException propException =
                assertThrows(
                    "Expected property universeDomain=" + invalidDomain + " to be rejected",
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(
                                baseUri
                                    + "?channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                            .setConnectionPropertyValue(
                                ConnectionProperties.UNIVERSE_DOMAIN, invalidDomain)
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                propException.getMessage(),
                propException.getMessage().contains("Invalid universe domain"));
          }

          // Query/control-character smuggling via setConnectionPropertyValue (characters that
          // would otherwise be split by URI parsing).
          for (String smuggledDomain :
              Arrays.asList(
                  "abc.goog?foo=bar",
                  "abc.goog/injected?foo=bar#frag",
                  "abc.goog;evil=true",
                  "abc.goog\r\nHost: attacker.com")) {
            IllegalArgumentException exception =
                assertThrows(
                    "Expected smuggled universeDomain=" + smuggledDomain + " to be rejected",
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(
                                baseUri
                                    + "?channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                            .setConnectionPropertyValue(
                                ConnectionProperties.UNIVERSE_DOMAIN, smuggledDomain)
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                exception.getMessage(), exception.getMessage().contains("Invalid universe domain"));
          }

          // Rejection should apply even when an explicit host is configured.
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(
                          "cloudspanner://custom.host:443/projects/test-project-123/instances/test-instance/databases/test-database?universeDomain=ignored@attacker.com:8443")
                      .setCredentials(NoCredentials.getInstance())
                      .build());
        });
  }

  @Test
  public void testExternalChannelProvider_WithoutEnablingProperty() throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          SpannerException exception =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ConnectionOptions.newBuilder()
                          .setUri(
                              baseUri
                                  + "?channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
                          .setCredentials(NoCredentials.getInstance())
                          .build());
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
        });
  }

  @Test
  public void testExternalChannelProviderConverter_DirectCallWithoutSystemProperty()
      throws Throwable {
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          SpannerException exception =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ClientSideStatementValueConverters.ExternalChannelProviderConverter.INSTANCE
                          .convert(TestChannelProvider.class.getName()));
          assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
        });
  }

  @Test
  public void testExternalChannelProvider_ClassDoesNotImplementInterface() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          ConnectionOptions options =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?channelProvider=" + String.class.getName())
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          SpannerException exception =
              assertThrows(SpannerException.class, options::getChannelProvider);
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      String.format(
                          "Class %s does not implement %s",
                          String.class.getName(),
                          ConnectionOptions.ExternalChannelProvider.class.getName())));
        });
  }

  @Test
  public void testExternalChannelProvider_NonExistentClass() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          ConnectionOptions options =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?channelProvider=com.google.cloud.spanner.connection.NonExistentClass")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          SpannerException exception =
              assertThrows(SpannerException.class, options::getChannelProvider);
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      "Unknown or invalid ExternalChannelProvider class name:"
                          + " com.google.cloud.spanner.connection.NonExistentClass"));
        });
  }

  @Test
  public void testExternalChannelProvider_NoPublicNoArgConstructor() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
          ConnectionOptions options =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?channelProvider="
                          + ChannelProviderWithoutNoArgConstructor.class.getName())
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          SpannerException exception =
              assertThrows(SpannerException.class, options::getChannelProvider);
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertTrue(
              exception.getMessage(),
              exception
                  .getMessage()
                  .contains(
                      "ExternalChannelProvider "
                          + ChannelProviderWithoutNoArgConstructor.class.getName()
                          + " does not have a public no-arg constructor."));
        });
  }

  @Test
  public void testUseVirtualThreads() {
    assertTrue(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?useVirtualThreads=true")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualThreads());
    assertFalse(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?useVirtualThreads=false")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualThreads());
    assertEquals(
        ConnectionOptions.DEFAULT_USE_VIRTUAL_THREADS,
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualThreads());
  }

  @Test
  public void testUseVirtualGrpcTransportThreads() {
    assertTrue(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?useVirtualGrpcTransportThreads=true")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualGrpcTransportThreads());
    assertFalse(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?useVirtualGrpcTransportThreads=false")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualGrpcTransportThreads());
    assertEquals(
        ConnectionOptions.DEFAULT_USE_VIRTUAL_GRPC_TRANSPORT_THREADS,
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isUseVirtualThreads());
  }

  @Test
  public void testMaxCommitDelay() {
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getMaxCommitDelay());
    assertEquals(
        Duration.ofMillis(10L),
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?maxCommitDelay=10")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getMaxCommitDelay());
  }

  @Test
  public void testEnableApiTracing() {
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableApiTracing());
    assertTrue(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?enableApiTracing=true")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableApiTracing());
    assertFalse(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?enableApiTracing=false")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableApiTracing());
  }

  @Test
  public void testExternalHostPatterns() {
    Matcher matcherWithoutInstance =
        SPANNER_OMNI_PATTERN.matcher("cloudspanner://localhost:15000/databases/test-db");
    assertTrue(matcherWithoutInstance.matches());
    assertNull(matcherWithoutInstance.group("INSTANCEGROUP"));
    assertEquals("test-db", matcherWithoutInstance.group("DATABASEGROUP"));
    Matcher matcherWithProperty =
        SPANNER_OMNI_PATTERN.matcher(
            "cloudspanner://localhost:15000/instances/default/databases/singers-db?usePlainText=true");
    assertTrue(matcherWithProperty.matches());
    assertEquals("default", matcherWithProperty.group("INSTANCEGROUP"));
    assertEquals("singers-db", matcherWithProperty.group("DATABASEGROUP"));
    Matcher matcherWithoutPort =
        SPANNER_OMNI_PATTERN.matcher(
            "cloudspanner://localhost/instances/default/databases/test-db");
    assertTrue(matcherWithoutPort.matches());
    assertEquals("default", matcherWithoutPort.group("INSTANCEGROUP"));
    assertEquals("test-db", matcherWithoutPort.group("DATABASEGROUP"));
    assertEquals(
        "http://localhost:15000",
        determineHost(
            matcherWithoutPort,
            DEFAULT_ENDPOINT,
            /* autoConfigEmulator= */ true,
            /* usePlainText= */ true,
            ImmutableMap.of()));
    Matcher matcherWithProject =
        SPANNER_OMNI_PATTERN.matcher(
            "cloudspanner://localhost:15000/projects/default/instances/default/databases/singers-db");
    assertFalse(matcherWithProject.matches());
    Matcher matcherWithoutHost =
        SPANNER_OMNI_PATTERN.matcher("cloudspanner:/instances/default/databases/singers-db");
    assertFalse(matcherWithoutHost.matches());
    Matcher matcherWithPrefixSpanner =
        SPANNER_OMNI_PATTERN.matcher("spanner://localhost:15000/databases/test-db");
    assertTrue(matcherWithPrefixSpanner.matches());
    assertNull(matcherWithPrefixSpanner.group("INSTANCEGROUP"));
    assertEquals("test-db", matcherWithPrefixSpanner.group("DATABASEGROUP"));
  }

  @Test
  public void testBuildWithValidURIWithPrefixSpanner() {
    ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
    builder.setUri(
        "spanner:/projects/test-project-123/instances/test-instance-123/databases/test-database-123?autocommit=false;readonly=true");
    builder.setCredentialsUrl(FILE_TEST_PATH);
    ConnectionOptions options = builder.build();
    assertThat(options.getHost()).isEqualTo(DEFAULT_HOST);
    assertThat(options.getProjectId()).isEqualTo("test-project-123");
    assertThat(options.getInstanceId()).isEqualTo("test-instance-123");
    assertThat(options.getDatabaseName()).isEqualTo("test-database-123");
    assertThat(options.getCredentials())
        .isEqualTo(new CredentialsService().createCredentials(FILE_TEST_PATH));
    assertThat(options.isAutocommit()).isEqualTo(false);
    assertThat(options.isReadOnly()).isEqualTo(true);
  }

  @Test
  public void testExperimentalHost() {
    ConnectionOptions.Builder builderWithoutExperimentalHostParam = ConnectionOptions.newBuilder();
    builderWithoutExperimentalHostParam.setUri(
        "spanner://localhost:15000/instances/default/databases/singers-db;usePlainText=true");
    ConnectionOptions optionsWithoutExperimentalHostParam =
        builderWithoutExperimentalHostParam.build();
    assertFalse(optionsWithoutExperimentalHostParam.isSpannerOmni());
    assertEquals(
        SpannerOptions.InstanceType.CLOUD, optionsWithoutExperimentalHostParam.getInstanceType());
    assertEquals(0, optionsWithoutExperimentalHostParam.getSessionPoolOptions().getMinSessions());
    assertTrue(
        optionsWithoutExperimentalHostParam.getSessionPoolOptions().getUseMultiplexedSession());
    assertTrue(
        optionsWithoutExperimentalHostParam
            .getSessionPoolOptions()
            .getUseMultiplexedSessionForRW());
    assertTrue(
        optionsWithoutExperimentalHostParam
            .getSessionPoolOptions()
            .getUseMultiplexedSessionPartitionedOps());

    ConnectionOptions.Builder builderWithExperimentalHostParam = ConnectionOptions.newBuilder();
    builderWithExperimentalHostParam.setUri(
        "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;isExperimentalHost=true");
    ConnectionOptions optionsWithExperimentalHostParam = builderWithExperimentalHostParam.build();
    assertTrue(optionsWithExperimentalHostParam.isSpannerOmni());
    assertEquals(
        SpannerOptions.InstanceType.OMNI, optionsWithExperimentalHostParam.getInstanceType());
    assertEquals(0, optionsWithExperimentalHostParam.getSessionPoolOptions().getMinSessions());
    assertTrue(optionsWithExperimentalHostParam.getSessionPoolOptions().getUseMultiplexedSession());
    assertTrue(
        optionsWithExperimentalHostParam.getSessionPoolOptions().getUseMultiplexedSessionForRW());
    assertTrue(
        optionsWithExperimentalHostParam
            .getSessionPoolOptions()
            .getUseMultiplexedSessionPartitionedOps());
  }

  @Test
  public void testInstanceType() {
    ConnectionOptions optionsWithCloudType =
        ConnectionOptions.newBuilder()
            .setUri(
                "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;type=cloud")
            .build();
    assertEquals(SpannerOptions.InstanceType.CLOUD, optionsWithCloudType.getInstanceType());
    assertFalse(optionsWithCloudType.isSpannerOmni());

    ConnectionOptions optionsWithOmniType =
        ConnectionOptions.newBuilder()
            .setUri(
                "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;type=omni")
            .build();
    assertEquals(SpannerOptions.InstanceType.OMNI, optionsWithOmniType.getInstanceType());
    assertTrue(optionsWithOmniType.isSpannerOmni());
    assertEquals(0, optionsWithOmniType.getSessionPoolOptions().getMinSessions());
    assertTrue(optionsWithOmniType.getSessionPoolOptions().getUseMultiplexedSession());
    assertTrue(optionsWithOmniType.getSessionPoolOptions().getUseMultiplexedSessionForRW());
    assertTrue(
        optionsWithOmniType.getSessionPoolOptions().getUseMultiplexedSessionPartitionedOps());
  }

  @Test
  public void testBuildWithOmniCredentialsProperties() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;type=omni;username=test_user;password=test_pass")
            .build();
    assertEquals(SpannerOptions.InstanceType.OMNI, options.getInstanceType());
    assertTrue(options.isSpannerOmni());
    assertTrue(options.getCredentials() instanceof SpannerOmniCredentials);
  }

  @Test
  public void testBuildWithOmniCredentialsPropertiesMissingPassword() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;type=omni;username=test_user")
            .build();
    assertEquals(SpannerOptions.InstanceType.OMNI, options.getInstanceType());
    assertTrue(options.isSpannerOmni());
  }

  @Test
  public void testInvalidInstanceType() {
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;type=unspecified")
                .build());
    assertThrows(
        SpannerException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(
                    "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;type=invalid_type")
                .build());
  }

  @Test
  public void testEnableDirectAccess() {
    ConnectionOptions.Builder builderWithoutDirectPathParam = ConnectionOptions.newBuilder();
    builderWithoutDirectPathParam.setUri(
        "spanner://localhost:15000/instances/default/databases/singers-db;usePlainText=true");
    assertNull(builderWithoutDirectPathParam.build().isEnableDirectAccess());

    ConnectionOptions.Builder builderWithDirectPathParamFalse = ConnectionOptions.newBuilder();
    builderWithDirectPathParamFalse.setUri(
        "spanner://localhost:15000/instances/default/databases/singers-db;usePlainText=true;enableDirectAccess=false");
    assertFalse(builderWithDirectPathParamFalse.build().isEnableDirectAccess());

    ConnectionOptions.Builder builderWithDirectPathParam = ConnectionOptions.newBuilder();
    builderWithDirectPathParam.setUri(
        "spanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;enableDirectAccess=true");
    assertTrue(builderWithDirectPathParam.build().isEnableDirectAccess());
  }

  @Test
  public void testUniverseDomain() {
    ConnectionImpl connection = mock(ConnectionImpl.class);

    // No universeDomain
    AtomicBoolean executedConfigurator = new AtomicBoolean(false);
    ConnectionOptions optionsWithNoUniverseDomainParam =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/default/instances/default/databases/singers-db?usePlainText=true")
            .setConfigurator(
                optionsBuilder -> {
                  executedConfigurator.set(true);
                  SpannerOptions spannerOptions = optionsBuilder.build();
                  assertNull(spannerOptions.getUniverseDomain());
                  assertEquals(
                      "googleapis.com",
                      spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  assertEquals("https://spanner.googleapis.com", spannerOptions.getHost());
                })
            .build();
    Spanner spanner = SpannerPool.INSTANCE.getSpanner(optionsWithNoUniverseDomainParam, connection);
    spanner.close();
    SpannerPool.INSTANCE.removeConnection(optionsWithNoUniverseDomainParam, connection);
    assertTrue(executedConfigurator.get());

    // only configuring universal domain
    executedConfigurator.set(false);
    ConnectionOptions optionsWithUniverseDomainParam =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/default/instances/default/databases/singers-db;universeDomain=abc.goog;usePlainText=true")
            .setConfigurator(
                optionsBuilder -> {
                  executedConfigurator.set(true);
                  SpannerOptions spannerOptions = optionsBuilder.build();
                  assertEquals("abc.goog", spannerOptions.getUniverseDomain());
                  assertEquals("https://spanner.abc.goog", spannerOptions.getHost());
                })
            .build();
    spanner = SpannerPool.INSTANCE.getSpanner(optionsWithUniverseDomainParam, connection);
    spanner.close();
    SpannerPool.INSTANCE.removeConnection(optionsWithUniverseDomainParam, connection);
    assertTrue(executedConfigurator.get());

    // configuring both universal domain and host
    executedConfigurator.set(false);
    ConnectionOptions optionsWithHostAndUniverseDomainParam =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner://spanner.abc.goog/projects/default/instances/default/databases/singers-db;universeDomain=abc.goog;usePlainText=true")
            .setConfigurator(
                optionsBuilder -> {
                  executedConfigurator.set(true);
                  SpannerOptions spannerOptions = optionsBuilder.build();
                  assertEquals("abc.goog", spannerOptions.getUniverseDomain());
                  assertEquals("http://spanner.abc.goog", spannerOptions.getHost());
                })
            .build();
    spanner = SpannerPool.INSTANCE.getSpanner(optionsWithHostAndUniverseDomainParam, connection);
    spanner.close();
    SpannerPool.INSTANCE.removeConnection(optionsWithHostAndUniverseDomainParam, connection);
    assertTrue(executedConfigurator.get());

    // configuring both universal domain and host(localhost)
    executedConfigurator.set(false);
    ConnectionOptions optionsWithLocalHostAndUniverseDomainParam =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner://localhost:15000/projects/default/instances/default/databases/singers-db;usePlainText=true;universeDomain=abc.goog")
            .setConfigurator(
                optionsBuilder -> {
                  executedConfigurator.set(true);
                  SpannerOptions spannerOptions = optionsBuilder.build();
                  assertEquals("abc.goog", spannerOptions.getUniverseDomain());
                  assertEquals("http://localhost:15000", spannerOptions.getHost());
                })
            .build();
    spanner =
        SpannerPool.INSTANCE.getSpanner(optionsWithLocalHostAndUniverseDomainParam, connection);
    spanner.close();
    SpannerPool.INSTANCE.removeConnection(optionsWithLocalHostAndUniverseDomainParam, connection);
    assertTrue(executedConfigurator.get());

    connection.close();
  }

  @Test
  public void testEnableDynamicChannelPool() {
    // Default value
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableDynamicChannelPool());
    // Enabled
    assertTrue(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?enableDynamicChannelPool=true")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableDynamicChannelPool());
  }

  @Test
  public void testDisableDynamicChannelPool() {
    assertFalse(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?enableDynamicChannelPool=false")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .isEnableDynamicChannelPool());
  }

  @Test
  public void testDcpMinChannels() {
    // Default value
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpMinChannels());
    // Custom value
    assertEquals(
        Integer.valueOf(3),
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?dcpMinChannels=3")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpMinChannels());
  }

  @Test
  public void testDcpMaxChannels() {
    // Default value
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpMaxChannels());
    // Custom value
    assertEquals(
        Integer.valueOf(15),
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?dcpMaxChannels=15")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpMaxChannels());
  }

  @Test
  public void testDcpInitialChannels() {
    // Default value
    assertNull(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpInitialChannels());
    // Custom value
    assertEquals(
        Integer.valueOf(5),
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?dcpInitialChannels=5")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getDcpInitialChannels());
  }

  @Test
  public void testDcpWithAllOptions() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?enableDynamicChannelPool=true;dcpMinChannels=3;dcpMaxChannels=15;dcpInitialChannels=5")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertTrue(options.isEnableDynamicChannelPool());
    assertEquals(Integer.valueOf(3), options.getDcpMinChannels());
    assertEquals(Integer.valueOf(15), options.getDcpMaxChannels());
    assertEquals(Integer.valueOf(5), options.getDcpInitialChannels());
  }

  @Test
  public void testGrpcKeepAliveTimeOption() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?grpcKeepAliveTime='20s'")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(Duration.ofSeconds(20), options.getGrpcKeepAliveTime());

    ConnectionOptions defaultOptions =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertNull(defaultOptions.getGrpcKeepAliveTime());
  }

  @Test
  public void testGrpcKeepAliveTimeoutOption() {
    ConnectionOptions options =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?grpcKeepAliveTimeout='15s'")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(Duration.ofSeconds(15), options.getGrpcKeepAliveTimeout());

    ConnectionOptions defaultOptions =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertNull(defaultOptions.getGrpcKeepAliveTimeout());
  }

  @Test
  public void testReadOnlyStalenessOption() {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";

    ConnectionOptions defaultOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.strong(),
        defaultOptions.getInitialConnectionPropertyValue(ConnectionProperties.READ_ONLY_STALENESS));

    ConnectionOptions strongOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?read_only_staleness=STRONG")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.strong(),
        strongOptions.getInitialConnectionPropertyValue(ConnectionProperties.READ_ONLY_STALENESS));

    ConnectionOptions readTimestampOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?read_only_staleness=READ_TIMESTAMP 2018-10-01T23:11:15.10001Z")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15.10001Z")),
        readTimestampOptions.getInitialConnectionPropertyValue(
            ConnectionProperties.READ_ONLY_STALENESS));

    ConnectionOptions readTimestampOffsetOptions =
        ConnectionOptions.newBuilder()
            .setUri(
                baseUri
                    + "?read_only_staleness=READ_TIMESTAMP 2018-10-01T23:11:15+02:00;readonly=true")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.ofReadTimestamp(Timestamp.parseTimestamp("2018-10-01T21:11:15Z")),
        readTimestampOffsetOptions.getInitialConnectionPropertyValue(
            ConnectionProperties.READ_ONLY_STALENESS));
    assertTrue(readTimestampOffsetOptions.isReadOnly());

    ConnectionOptions minReadTimestampOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?read_only_staleness=MIN_READ_TIMESTAMP 2018-10-01T23:11:15Z")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.ofMinReadTimestamp(Timestamp.parseTimestamp("2018-10-01T23:11:15Z")),
        minReadTimestampOptions.getInitialConnectionPropertyValue(
            ConnectionProperties.READ_ONLY_STALENESS));

    ConnectionOptions exactStalenessOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?read_only_staleness=EXACT_STALENESS 10s")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.ofExactStaleness(10L, TimeUnit.SECONDS),
        exactStalenessOptions.getInitialConnectionPropertyValue(
            ConnectionProperties.READ_ONLY_STALENESS));

    ConnectionOptions maxStalenessOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?read_only_staleness=MAX_STALENESS 100ms")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        TimestampBound.ofMaxStaleness(100L, TimeUnit.MILLISECONDS),
        maxStalenessOptions.getInitialConnectionPropertyValue(
            ConnectionProperties.READ_ONLY_STALENESS));

    SpannerException invalidException =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?read_only_staleness=READ_TIMESTAMP 2018-10-01T23:11:    15.10001Z")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, invalidException.getErrorCode());
    assertTrue(
        invalidException.getMessage(),
        invalidException.getMessage().contains("Invalid value for property read_only_staleness"));
  }

  @Test
  public void testCertificateAndTrustOptions() {
    ConnectionOptions optionsFromUri =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                    + "?clientCertificate=/path/to/client.crt;clientKey=/path/to/client.key;caCertificate=/path/to/ca.crt")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("/path/to/client.crt", optionsFromUri.getClientCertificate());
    assertEquals("/path/to/client.key", optionsFromUri.getClientCertificateKey());
    assertEquals("/path/to/ca.crt", optionsFromUri.getCaCertificate());
  }

  @Test
  public void testProgrammaticPropertiesAllowedAndTrusted() throws Throwable {
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String baseUri =
              "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
                  + "?autocommit=true;endpoint=url-endpoint.example.com:443";

          ConnectionOptions options =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri)
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.ENDPOINT, "trusted.example.com:443"))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.DIALECT, Dialect.POSTGRESQL))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.USER_AGENT, "pg-adapter"))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.USE_PLAIN_TEXT, true))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 8))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.GRPC_KEEPALIVE_TIME, Duration.ofSeconds(30)))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.GRPC_KEEPALIVE_TIMEOUT, Duration.ofSeconds(10)))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.MIN_SESSIONS, 10))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.MAX_SESSIONS, 20))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.DATABASE_ROLE, "trusted-role"))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.ENABLE_END_TO_END_TRACING, true))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.CHANNEL_PROVIDER,
                          TestChannelProvider.class.getName()))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.CREDENTIALS_URL, FILE_TEST_PATH))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.AUTOCOMMIT, false))
                  .build();
          assertEquals("http://trusted.example.com:443", options.getHost());
          assertEquals(Dialect.POSTGRESQL, options.getDialect());
          assertEquals("pg-adapter", options.getUserAgent());
          assertTrue(options.isUsePlainText());
          assertEquals(Integer.valueOf(8), options.getNumChannels());
          assertEquals(Duration.ofSeconds(30), options.getGrpcKeepAliveTime());
          assertEquals(Duration.ofSeconds(10), options.getGrpcKeepAliveTimeout());
          assertEquals(Integer.valueOf(10), options.getMinSessions());
          assertEquals(Integer.valueOf(20), options.getMaxSessions());
          assertEquals("trusted-role", options.getDatabaseRole());
          assertTrue(options.isEndToEndTracingEnabled());
          assertNotNull(options.getChannelProvider());
          assertEquals(FILE_TEST_PATH, options.getCredentialsUrl());
          assertFalse(options.isAutocommit());

          // Setting programmatic properties before setUri also overrides URI values.
          ConnectionOptions propsBeforeUri =
              ConnectionOptions.newBuilder()
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.ENDPOINT, "trusted.example.com:443"))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.AUTOCOMMIT, false))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 6))
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.DIALECT, Dialect.POSTGRESQL))
                  .setUri(baseUri)
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertEquals("https://trusted.example.com:443", propsBeforeUri.getHost());
          assertFalse(propsBeforeUri.isAutocommit());
          assertEquals(Integer.valueOf(6), propsBeforeUri.getNumChannels());
          assertEquals(Dialect.POSTGRESQL, propsBeforeUri.getDialect());

          assertThrows(
              NullPointerException.class,
              () -> ConnectionOptions.newBuilder().setConnectionPropertyValue(null));

          SpannerException nullPrimitiveException =
              assertThrows(
                  SpannerException.class,
                  () -> ConnectionPropertyValue.of(ConnectionProperties.AUTOCOMMIT, null));
          assertEquals(ErrorCode.INVALID_ARGUMENT, nullPrimitiveException.getErrorCode());

          // Programmatic lenient=true allows unknown URI properties before setUri and yields null
          // warnings when the URI has no unknown properties.
          ConnectionOptions lenientWithUnknownUriProp =
              ConnectionOptions.newBuilder()
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.LENIENT, true))
                  .setUri(
                      "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database?unknownProp=value")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNotNull(lenientWithUnknownUriProp.getWarnings());
          assertTrue(lenientWithUnknownUriProp.getWarnings().contains("unknownProp"));

          ConnectionOptions lenientWithValidUri =
              ConnectionOptions.newBuilder()
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.LENIENT, true))
                  .setUri(
                      "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(lenientWithValidUri.getWarnings());
        });
  }

  @Test
  public void testChannelProviderUsesUniverseDomainEnvironmentVariable() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database"
            + "?channelProvider=com.google.cloud.spanner.connection.TestChannelProvider";
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          useUniverseDomainEnvironment("partner.example");
          try {
            // Plain URI without universeDomain should inherit the environment universe domain.
            ConnectionOptions plainOptions =
                ConnectionOptions.newBuilder()
                    .setUri(baseUri)
                    .setCredentials(NoCredentials.getInstance())
                    .build();
            assertNull(plainOptions.getUniverseDomain());
            assertEquals(
                "spanner.partner.example:443",
                ((InstantiatingGrpcChannelProvider) plainOptions.getChannelProvider())
                    .getEndpoint());

            ConnectionOptions emptyPropOptions =
                ConnectionOptions.newBuilder()
                    .setUri(baseUri)
                    .setConnectionPropertyValue(ConnectionProperties.UNIVERSE_DOMAIN, "")
                    .setCredentials(NoCredentials.getInstance())
                    .build();
            assertEquals(
                "spanner.partner.example:443",
                ((InstantiatingGrpcChannelProvider) emptyPropOptions.getChannelProvider())
                    .getEndpoint());
          } finally {
            SpannerOptions.useDefaultEnvironment();
          }

          useUniverseDomainEnvironment("");
          try {
            ConnectionOptions emptyEnvOptions =
                ConnectionOptions.newBuilder()
                    .setUri(baseUri)
                    .setCredentials(NoCredentials.getInstance())
                    .build();
            assertEquals(
                "spanner.googleapis.com:443",
                ((InstantiatingGrpcChannelProvider) emptyEnvOptions.getChannelProvider())
                    .getEndpoint());
          } finally {
            SpannerOptions.useDefaultEnvironment();
          }

          useUniverseDomainEnvironment("evil.example/path");
          try {
            // Unset universeDomain fails closed eagerly during ConnectionOptions.Builder#build().
            IllegalArgumentException exception =
                assertThrows(
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(baseUri)
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                exception.getMessage(), exception.getMessage().contains("Invalid universe domain"));

            // Empty universeDomain property also falls back to env and fails closed eagerly.
            IllegalArgumentException emptyPropException =
                assertThrows(
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(baseUri)
                            .setConnectionPropertyValue(ConnectionProperties.UNIVERSE_DOMAIN, "")
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                emptyPropException.getMessage(),
                emptyPropException.getMessage().contains("Invalid universe domain"));

            // Malformed GOOGLE_CLOUD_UNIVERSE_DOMAIN still fails closed even with an explicit host
            // or emulator configuration.
            IllegalArgumentException explicitHostException =
                assertThrows(
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(
                                "cloudspanner://custom.example:443/projects/test-project-123/instances/test-instance/databases/test-database")
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                explicitHostException.getMessage(),
                explicitHostException.getMessage().contains("Invalid universe domain"));

            IllegalArgumentException emulatorException =
                assertThrows(
                    IllegalArgumentException.class,
                    () ->
                        ConnectionOptions.newBuilder()
                            .setUri(baseUri + ";autoConfigEmulator=true")
                            .setCredentials(NoCredentials.getInstance())
                            .build());
            assertTrue(
                emulatorException.getMessage(),
                emulatorException.getMessage().contains("Invalid universe domain"));

            // An explicit valid universeDomain property overrides an invalid environment variable.
            ConnectionOptions explicitOverrideOptions =
                ConnectionOptions.newBuilder()
                    .setUri(baseUri + ";universeDomain=explicit.example")
                    .setCredentials(NoCredentials.getInstance())
                    .build();
            assertEquals("explicit.example", explicitOverrideOptions.getUniverseDomain());
            assertEquals(
                "spanner.explicit.example:443",
                ((InstantiatingGrpcChannelProvider) explicitOverrideOptions.getChannelProvider())
                    .getEndpoint());
          } finally {
            SpannerOptions.useDefaultEnvironment();
          }
        });
  }

  @Test
  public void testProgrammaticPropertiesEdgeCasesAndUnhappyPaths() {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";

    // Programmatic lenient=false overrides URI lenient=true regardless of call order.
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(ConnectionProperties.LENIENT, false))
                .setUri(baseUri + "?lenient=true;unknownProp=bar")
                .setCredentials(NoCredentials.getInstance())
                .build());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(baseUri + "?lenient=true;unknownProp=bar")
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(ConnectionProperties.LENIENT, false))
                .setCredentials(NoCredentials.getInstance())
                .build());

    // setUri validates unknown URI properties eagerly if programmatic LENIENT=true was not set
    // beforehand.
    assertThrows(
        IllegalArgumentException.class,
        () -> ConnectionOptions.newBuilder().setUri(baseUri + "?unknownProp=bar"));

    // Calling setConnectionPropertyValue twice for the same property keeps the latest value, and
    // reusing a Builder does not mutate previously built ConnectionOptions instances.
    ConnectionOptions.Builder reusedBuilder =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?numChannels=4")
            .setCredentials(NoCredentials.getInstance())
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 6))
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 10));
    ConnectionOptions firstBuilt = reusedBuilder.build();
    reusedBuilder.setConnectionPropertyValue(
        ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 12));
    ConnectionOptions secondBuilt = reusedBuilder.build();
    assertEquals(Integer.valueOf(10), firstBuilt.getNumChannels());
    assertEquals(Integer.valueOf(12), secondBuilt.getNumChannels());

    // Guarded properties set via ConnectionPropertyValue still enforce system property guards.
    for (ConnectionProperty<String> guardedProperty :
        Arrays.asList(
            ConnectionProperties.CHANNEL_PROVIDER,
            ConnectionProperties.CREDENTIALS_PROVIDER,
            ConnectionProperties.ENCODED_CREDENTIALS,
            ConnectionProperties.GRPC_INTERCEPTOR_PROVIDER)) {
      SpannerException guardedException =
          assertThrows(
              "Expected guarded property " + guardedProperty.getKey() + " to fail without flag",
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri)
                      .setConnectionPropertyValue(
                          ConnectionPropertyValue.of(guardedProperty, "com.example.Test"))
                      .build());
      assertEquals(ErrorCode.FAILED_PRECONDITION, guardedException.getErrorCode());
    }

    // Conflicting credential properties set via ConnectionPropertyValue are rejected.
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setUri(baseUri)
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(
                        ConnectionProperties.CREDENTIALS_URL, FILE_TEST_PATH))
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(ConnectionProperties.OAUTH_TOKEN, "token"))
                .build());

    // Programmatic TYPE overrides URI TYPE and updates isSpannerOmni()/getInstanceType().
    ConnectionOptions cloudOverridingOmniUri =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?type=omni")
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(
                    ConnectionProperties.TYPE, SpannerOptions.InstanceType.CLOUD))
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertFalse(cloudOverridingOmniUri.isSpannerOmni());
    assertEquals(SpannerOptions.InstanceType.CLOUD, cloudOverridingOmniUri.getInstanceType());

    // setTracingPrefix(null) and setType(null) fail fast with INVALID_ARGUMENT, while nullable
    // credentialsUrl/oauthToken continue to allow null.
    SpannerException nullTracingPrefix =
        assertThrows(
            SpannerException.class, () -> ConnectionOptions.newBuilder().setTracingPrefix(null));
    assertEquals(ErrorCode.INVALID_ARGUMENT, nullTracingPrefix.getErrorCode());
    SpannerException nullType =
        assertThrows(SpannerException.class, () -> ConnectionOptions.newBuilder().setType(null));
    assertEquals(ErrorCode.INVALID_ARGUMENT, nullType.getErrorCode());
    assertNull(
        ConnectionOptions.newBuilder()
            .setCredentialsUrl(null)
            .setOAuthToken(null)
            .setUri(baseUri)
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getCredentialsUrl());

    // setUri validates property values eagerly.
    SpannerException eagerBadInt =
        assertThrows(
            SpannerException.class,
            () -> ConnectionOptions.newBuilder().setUri(baseUri + "?numChannels=notAnInt"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, eagerBadInt.getErrorCode());

    // Malformed tokens without '=' or empty keys are flagged as invalid tokens (never ignored).
    for (String malformedSuffix : new String[] {"?bypass", "?autocommit", "?=value"}) {
      assertThrows(
          "Expected malformed token " + malformedSuffix + " to fail without lenient",
          IllegalArgumentException.class,
          () -> ConnectionOptions.newBuilder().setUri(baseUri + malformedSuffix));
      ConnectionOptions lenientMalformed =
          ConnectionOptions.newBuilder()
              .setUri(baseUri + malformedSuffix + ";lenient=true")
              .setCredentials(NoCredentials.getInstance())
              .build();
      assertNotNull(lenientMalformed.getWarnings());
    }
  }

  @Test
  public void testStartupPropertyPolicy() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    String spannerSchemeUri =
        "spanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    String omniUri =
        "cloudspanner://custom.host:443/instances/test-instance/databases/test-database";

    // Default policy is ALLOW.
    ConnectionOptions.Builder defaultBuilder = ConnectionOptions.newBuilder();
    assertEquals(StartupPropertyPolicy.ALLOW, defaultBuilder.getStartupPropertyPolicy());
    assertThrows(NullPointerException.class, () -> defaultBuilder.setStartupPropertyPolicy(null));

    // Toggle between REJECT and ALLOW on the same Builder restores URI startup property allowance.
    defaultBuilder.setStartupPropertyPolicy(StartupPropertyPolicy.REJECT);
    assertEquals(StartupPropertyPolicy.REJECT, defaultBuilder.getStartupPropertyPolicy());
    defaultBuilder.setStartupPropertyPolicy(StartupPropertyPolicy.ALLOW);
    assertEquals(StartupPropertyPolicy.ALLOW, defaultBuilder.getStartupPropertyPolicy());
    ConnectionOptions restoredAllowOptions =
        defaultBuilder
            .setUri(baseUri + "?endpoint=restored.example.com:443;usePlainText=true")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("http://restored.example.com:443", restoredAllowOptions.getHost());

    // Programmatic startup properties + USER URI properties succeed when policy is REJECT,
    // regardless of whether setUri is called before or after setting the policy.
    for (boolean setPolicyBeforeUri : new boolean[] {true, false}) {
      ConnectionOptions.Builder builder = ConnectionOptions.newBuilder();
      String userOnlyUri = baseUri + "?autocommit=false;readonly=true;maxPartitions=5";
      if (setPolicyBeforeUri) {
        builder.setStartupPropertyPolicy(StartupPropertyPolicy.REJECT).setUri(userOnlyUri);
      } else {
        builder.setUri(userOnlyUri).setStartupPropertyPolicy(StartupPropertyPolicy.REJECT);
      }
      ConnectionOptions options =
          builder
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.DIALECT, Dialect.POSTGRESQL))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.USER_AGENT, "pg-adapter"))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.USE_PLAIN_TEXT, true))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(
                      ConnectionProperties.ENDPOINT, "trusted-server.example.com:443"))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.CREDENTIALS_URL, FILE_TEST_PATH))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.DATABASE_ROLE, "server-role"))
              .setConnectionPropertyValue(
                  ConnectionPropertyValue.of(ConnectionProperties.NUM_CHANNELS, 6))
              .build();

      assertEquals("http://trusted-server.example.com:443", options.getHost());
      assertEquals(Dialect.POSTGRESQL, options.getDialect());
      assertEquals("pg-adapter", options.getUserAgent());
      assertTrue(options.isUsePlainText());
      assertEquals("server-role", options.getDatabaseRole());
      assertEquals(Integer.valueOf(6), options.getNumChannels());
      assertEquals(FILE_TEST_PATH, options.getCredentialsUrl());
      assertFalse(options.isAutocommit());
      assertTrue(options.isReadOnly());
      assertEquals(5, options.getMaxPartitions());
      assertNull(options.getWarnings());
    }

    // Any Context.STARTUP property in the URI is rejected under REJECT, regardless of call order,
    // casing, invalid startup values, parser smuggling prefixes, URI format, or programmatic
    // lenient=true.
    for (String startupParam :
        new String[] {
          "endpoint=evil.example.com:443",
          "Endpoint=evil.example.com:443",
          "dialect=postgresql",
          "numChannels=2",
          "numChannels=-1",
          "type=omni",
          "autoConfigEmulator=true",
          "lenient=true",
          "lenient=notabool",
          "lenient=true;unknownProp=foo",
          "autocommit=false;endpoint=evil.example.com:443",
          "unknownProp=foo;endpoint=evil.example.com:443",
          "bypass;minSessions=100",
          "bypass?endpoint=evil.example.com:443",
          "=val;minSessions=100",
        }) {
      for (String uriPrefix :
          new String[] {baseUri + "?", baseUri + ";", spannerSchemeUri + "?", omniUri + "?"}) {
        String rejectedUri = uriPrefix + startupParam;
        SpannerException beforeUriException =
            assertThrows(
                "Expected REJECT before setUri for " + rejectedUri,
                SpannerException.class,
                () ->
                    ConnectionOptions.newBuilder()
                        .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                        .setUri(rejectedUri)
                        .setCredentials(NoCredentials.getInstance())
                        .build());
        assertEquals(ErrorCode.INVALID_ARGUMENT, beforeUriException.getErrorCode());

        SpannerException programmaticLenientException =
            assertThrows(
                "Expected REJECT even with programmatic lenient=true for " + rejectedUri,
                SpannerException.class,
                () ->
                    ConnectionOptions.newBuilder()
                        .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                        .setConnectionPropertyValue(
                            ConnectionPropertyValue.of(ConnectionProperties.LENIENT, true))
                        .setUri(rejectedUri)
                        .setCredentials(NoCredentials.getInstance())
                        .build());
        assertEquals(ErrorCode.INVALID_ARGUMENT, programmaticLenientException.getErrorCode());
      }
    }

    // Eager USER property value validation still applies under REJECT.
    SpannerException badUserValueInSetUri =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?maxPartitions=notAnInt"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, badUserValueInSetUri.getErrorCode());

    // Valid startup property set in URI before REJECT still fails on build().
    for (String validStartupParam :
        new String[] {
          "endpoint=evil.example.com:443",
          "lenient=true;unknownProp=foo",
          "bypass;minSessions=100;lenient=true",
        }) {
      SpannerException afterUriException =
          assertThrows(
              "Expected REJECT after setUri for " + validStartupParam,
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?" + validStartupParam)
                      .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertEquals(ErrorCode.INVALID_ARGUMENT, afterUriException.getErrorCode());
    }

    // Verify all Context.STARTUP properties in VALID_CONNECTION_PROPERTIES are rejected under
    // REJECT, and all Context.USER properties are accepted.
    Map<ConnectionProperty<?>, String> userPropertySamples = new HashMap<>();
    userPropertySamples.put(ConnectionProperties.AUTOCOMMIT, "false");
    userPropertySamples.put(ConnectionProperties.READONLY, "true");
    userPropertySamples.put(ConnectionProperties.DEFAULT_ISOLATION_LEVEL, "SERIALIZABLE");
    userPropertySamples.put(ConnectionProperties.READ_LOCK_MODE, "PESSIMISTIC");
    userPropertySamples.put(ConnectionProperties.STATEMENT_TIMEOUT, "'10s'");
    userPropertySamples.put(ConnectionProperties.TRANSACTION_TIMEOUT, "'10s'");
    userPropertySamples.put(ConnectionProperties.AUTOCOMMIT_DML_MODE, "PARTITIONED_NON_ATOMIC");
    userPropertySamples.put(ConnectionProperties.RETRY_ABORTS_INTERNALLY, "false");
    userPropertySamples.put(ConnectionProperties.RETURN_COMMIT_STATS, "true");
    userPropertySamples.put(ConnectionProperties.DELAY_TRANSACTION_START_UNTIL_FIRST_WRITE, "true");
    userPropertySamples.put(ConnectionProperties.KEEP_TRANSACTION_ALIVE, "true");
    userPropertySamples.put(ConnectionProperties.READ_ONLY_STALENESS, "STRONG");
    userPropertySamples.put(ConnectionProperties.AUTO_PARTITION_MODE, "true");
    userPropertySamples.put(ConnectionProperties.DATA_BOOST_ENABLED, "true");
    userPropertySamples.put(ConnectionProperties.MAX_PARTITIONS, "5");
    userPropertySamples.put(ConnectionProperties.MAX_PARTITIONED_PARALLELISM, "2");
    userPropertySamples.put(
        ConnectionProperties.DIRECTED_READ,
        "{\"includeReplicas\":{\"replicaSelections\":[{\"location\":\"us-central1\",\"type\":\"READ_ONLY\"}]}}");
    userPropertySamples.put(ConnectionProperties.OPTIMIZER_VERSION, "1");
    userPropertySamples.put(ConnectionProperties.OPTIMIZER_STATISTICS_PACKAGE, "pkg");
    userPropertySamples.put(ConnectionProperties.RPC_PRIORITY, "LOW");
    userPropertySamples.put(ConnectionProperties.SAVEPOINT_SUPPORT, "ENABLED");
    userPropertySamples.put(
        ConnectionProperties.DDL_IN_TRANSACTION_MODE, "AUTO_COMMIT_TRANSACTION");
    userPropertySamples.put(ConnectionProperties.DEFAULT_SEQUENCE_KIND, "bit_reversed_positive");
    userPropertySamples.put(ConnectionProperties.MAX_COMMIT_DELAY, "'10ms'");
    userPropertySamples.put(ConnectionProperties.AUTO_BATCH_DML, "true");
    userPropertySamples.put(ConnectionProperties.AUTO_BATCH_DML_UPDATE_COUNT, "2");
    userPropertySamples.put(ConnectionProperties.AUTO_BATCH_DML_UPDATE_COUNT_VERIFICATION, "false");
    userPropertySamples.put(ConnectionProperties.BATCH_DML_UPDATE_COUNT, "2");
    userPropertySamples.put(ConnectionProperties.UNKNOWN_LENGTH, "100");

    for (ConnectionProperty<?> property : ConnectionProperties.VALID_CONNECTION_PROPERTIES) {
      if (property.getContext() == ConnectionProperty.Context.STARTUP) {
        SpannerException startupRejected =
            assertThrows(
                "Expected startup property " + property.getKey() + " to be rejected",
                SpannerException.class,
                () ->
                    ConnectionOptions.newBuilder()
                        .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                        .setUri(baseUri + "?" + property.getKey() + "=value")
                        .build());
        assertEquals(ErrorCode.INVALID_ARGUMENT, startupRejected.getErrorCode());
      } else {
        String sampleValue = userPropertySamples.get(property);
        assertNotNull("Missing sample value for USER property " + property.getKey(), sampleValue);
        ConnectionOptions userAllowed =
            ConnectionOptions.newBuilder()
                .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                .setUri(baseUri + "?" + property.getKey() + "=" + sampleValue)
                .setCredentials(NoCredentials.getInstance())
                .build();
        assertNull(userAllowed.getWarnings());
      }
    }

    // Multiple disallowed startup properties are all reported in the error message.
    SpannerException multiException =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?endpoint=evil.example.com:443;dialect=postgresql")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, multiException.getErrorCode());
    assertTrue(multiException.getMessage().contains("endpoint"));
    assertTrue(multiException.getMessage().contains("dialect"));

    // Unknown URI properties without startup properties fail unless programmatic lenient=true.
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                .setUri(baseUri + "?unknownProp=foo")
                .setCredentials(NoCredentials.getInstance())
                .build());
    ConnectionOptions lenientWithUnknown =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(ConnectionProperties.LENIENT, true))
            .setUri(baseUri + "?unknownProp=foo;autocommit=false")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertFalse(lenientWithUnknown.isAutocommit());
    assertEquals(
        "Invalid properties found in connection URI: unknownProp",
        lenientWithUnknown.getWarnings());

    // URL attempting to set startupPropertyPolicy or allowStartupPropertiesInUrl cannot bypass
    // REJECT.
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                .setUri(baseUri + "?allowStartupPropertiesInUrl=true")
                .setCredentials(NoCredentials.getInstance())
                .build());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                .setUri(baseUri + "?startupPropertyPolicy=ALLOW")
                .setCredentials(NoCredentials.getInstance())
                .build());
    SpannerException urlBypassAttemptWithStartup =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?startupPropertyPolicy=ALLOW;endpoint=evil.example.com:443")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, urlBypassAttemptWithStartup.getErrorCode());

    // Even with programmatic lenient=true, startupPropertyPolicy/allowStartupPropertiesInUrl in URI
    // are treated as unknown properties and never unlock startup properties.
    ConnectionOptions urlBypassWarning =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(ConnectionProperties.LENIENT, true))
            .setUri(baseUri + "?allowStartupPropertiesInUrl=true;startupPropertyPolicy=ALLOW")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertNotNull(urlBypassWarning.getWarnings());
    assertTrue(urlBypassWarning.getWarnings().contains("allowStartupPropertiesInUrl"));
    assertTrue(urlBypassWarning.getWarnings().contains("startupPropertyPolicy"));

    // URI property tokenization edge cases: '=' in value, empty value, trailing '?' / ';', ';;',
    // duplicate startup keys, and '?' inside HOSTGROUP.
    assertEquals(
        "abc==",
        ConnectionOptions.parseUriProperty(
            baseUri + "?encodedCredentials=abc==", "encodedCredentials"));
    ConnectionOptions eqAndEmptyDelimiterOptions =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(baseUri + "?optimizerVersion=a=b;;maxPartitions=3;")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        "a=b",
        eqAndEmptyDelimiterOptions
            .getInitialConnectionPropertyValues()
            .get(ConnectionProperties.OPTIMIZER_VERSION.getKey())
            .getValue());
    assertEquals(3, eqAndEmptyDelimiterOptions.getMaxPartitions());

    ConnectionOptions emptyValueAndTrailingDelimiter =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(baseUri + "?optimizerVersion=")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        "",
        emptyValueAndTrailingDelimiter
            .getInitialConnectionPropertyValues()
            .get(ConnectionProperties.OPTIMIZER_VERSION.getKey())
            .getValue());
    assertNull(
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(baseUri + "?")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getWarnings());
    assertNull(
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(baseUri + ";")
            .setCredentials(NoCredentials.getInstance())
            .build()
            .getWarnings());

    SpannerException duplicateStartupRejected =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?endpoint=a;endpoint=b")
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, duplicateStartupRejected.getErrorCode());

    // Duplicate Context.USER property in URI uses first-occurrence-wins semantics.
    ConnectionOptions duplicateUserFirstWins =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(baseUri + "?autocommit=true;autocommit=false;maxPartitions=5;maxPartitions=bad")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertTrue(duplicateUserFirstWins.isAutocommit());
    assertEquals(5, duplicateUserFirstWins.getMaxPartitions());

    // REJECT checks startup properties before validateValues runs on USER property values.
    SpannerException invalidUserAndStartup =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?maxPartitions=bad;minSessions=100")
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, invalidUserAndStartup.getErrorCode());
    assertTrue(
        invalidUserAndStartup.getMessage(),
        invalidUserAndStartup.getMessage().contains("minSessions"));

    // Setting the same STARTUP property programmatically does not exempt it in the URI.
    SpannerException programmaticAndUriStartup =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setConnectionPropertyValue(
                        ConnectionPropertyValue.of(ConnectionProperties.MIN_SESSIONS, 50))
                    .setUri(baseUri + "?minSessions=100")
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, programmaticAndUriStartup.getErrorCode());

    // Invalid SessionPoolOptions combination via ConnectionPropertyValue fails at build().
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ConnectionOptions.newBuilder()
                .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                .setUri(baseUri)
                .setCredentials(NoCredentials.getInstance())
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(ConnectionProperties.MIN_SESSIONS, 100))
                .setConnectionPropertyValue(
                    ConnectionPropertyValue.of(ConnectionProperties.MAX_SESSIONS, 10))
                .build());

    // Tightened HOSTGROUP rejects query/path/userinfo delimiters before /projects/, and
    // SPANNER_URI_FORMAT rejects '|' as a property delimiter.
    for (String invalidHostOrDelimiterUri :
        Arrays.asList(
            "cloudspanner://host?minSessions=100/projects/test-project-123/instances/test-instance/databases/test-database",
            "cloudspanner://user@host/projects/test-project-123/instances/test-instance/databases/test-database",
            "cloudspanner://host;minSessions=100/projects/test-project-123/instances/test-instance/databases/test-database",
            baseUri + "|minSessions=100",
            baseUri + "|autocommit=false")) {
      assertThrows(
          "Expected invalid URI " + invalidHostOrDelimiterUri + " to be rejected",
          IllegalArgumentException.class,
          () ->
              ConnectionOptions.newBuilder()
                  .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                  .setUri(invalidHostOrDelimiterUri));
    }

    // Query parameter containing /projects/... cannot hijack HOSTGROUP or projectId.
    ConnectionOptions projectInQuerySafe =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(
                "cloudspanner://trusted.host:443/projects/trusted-proj/instances/test-instance/databases/test-database?optimizerVersion=1/projects/evil-proj/instances/evil-inst/databases/evil-db")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("https://trusted.host:443", projectInQuerySafe.getHost());
    assertEquals("trusted-proj", projectInQuerySafe.getProjectId());

    // IPv6 bracketed literal remains supported in HOSTGROUP.
    ConnectionOptions ipv6HostOptions =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(
                "cloudspanner://[::1]:9010/projects/test-project-123/instances/test-instance/databases/test-database")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("https://[::1]:9010", ipv6HostOptions.getHost());

    // Scoped contract: StartupPropertyPolicy.REJECT governs URI properties while still allowing
    // HOSTGROUP and Omni URI structure when only USER properties are in the query string.
    ConnectionOptions omniWithUserParam =
        ConnectionOptions.newBuilder()
            .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
            .setUri(omniUri + "?autocommit=false")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("https://custom.host:443", omniWithUserParam.getHost());
    assertFalse(omniWithUserParam.isAutocommit());
  }

  @Test
  public void testSpannerPoolUsesUniverseDomainEnvironmentVariable() {
    ConnectionImpl connection = mock(ConnectionImpl.class);
    ConnectionImpl secondConnection = mock(ConnectionImpl.class);
    useUniverseDomainEnvironment("partner.example");
    try {
      AtomicBoolean executedConfigurator = new AtomicBoolean(false);
      ConnectionOptions plainOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  "cloudspanner:/projects/default/instances/default/databases/singers-db?usePlainText=true")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    executedConfigurator.set(true);
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    assertNull(spannerOptions.getUniverseDomain());
                    assertEquals("https://spanner.partner.example", spannerOptions.getHost());
                    assertEquals("spanner.partner.example:443", spannerOptions.getEndpoint());
                    assertEquals(
                        "partner.example",
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                    assertEquals(
                        "partner.example",
                        spannerOptions.getInstanceAdminStubSettings().getUniverseDomain());
                    assertEquals(
                        "partner.example",
                        spannerOptions.getDatabaseAdminStubSettings().getUniverseDomain());
                  })
              .build();
      Spanner plainSpanner = SpannerPool.INSTANCE.getSpanner(plainOptions, connection);
      try {
        assertTrue(executedConfigurator.get());

        // An empty universeDomain on the same database shares the exact same pooled Spanner client.
        ConnectionOptions samePoolEmptyOptions =
            ConnectionOptions.newBuilder()
                .setUri(
                    "cloudspanner:/projects/default/instances/default/databases/singers-db;universeDomain=;usePlainText=true")
                .setCredentials(NoCredentials.getInstance())
                .build();
        Spanner samePoolEmptySpanner =
            SpannerPool.INSTANCE.getSpanner(samePoolEmptyOptions, secondConnection);
        try {
          assertSame(plainSpanner, samePoolEmptySpanner);
        } finally {
          SpannerPool.INSTANCE.removeConnection(samePoolEmptyOptions, secondConnection);
        }
      } finally {
        SpannerPool.INSTANCE.removeConnection(plainOptions, connection);
      }

      // Empty universeDomain in the URI leaves SpannerOptions unset and falls back to env.
      executedConfigurator.set(false);
      ConnectionOptions emptyOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  "cloudspanner:/projects/default-empty/instances/default/databases/singers-db;universeDomain=;usePlainText=true")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    executedConfigurator.set(true);
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    assertNull(spannerOptions.getUniverseDomain());
                    assertEquals("https://spanner.partner.example", spannerOptions.getHost());
                    assertEquals("spanner.partner.example:443", spannerOptions.getEndpoint());
                    assertEquals(
                        "partner.example",
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  })
              .build();
      SpannerPool.INSTANCE.getSpanner(emptyOptions, connection);
      try {
        assertTrue(executedConfigurator.get());
      } finally {
        SpannerPool.INSTANCE.removeConnection(emptyOptions, connection);
      }

      // Explicit universeDomain in the URI takes precedence over the environment value.
      executedConfigurator.set(false);
      ConnectionOptions explicitOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  "cloudspanner:/projects/default/instances/default/databases/singers-db;universeDomain=explicit.example;usePlainText=true")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    executedConfigurator.set(true);
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    assertEquals("explicit.example", spannerOptions.getUniverseDomain());
                    assertEquals("https://spanner.explicit.example", spannerOptions.getHost());
                    assertEquals(
                        "explicit.example",
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  })
              .build();
      SpannerPool.INSTANCE.getSpanner(explicitOptions, connection);
      try {
        assertTrue(executedConfigurator.get());
      } finally {
        SpannerPool.INSTANCE.removeConnection(explicitOptions, connection);
      }

      // Invalid GOOGLE_CLOUD_UNIVERSE_DOMAIN fails closed when creating a Spanner instance.
      useUniverseDomainEnvironment("evil.example/path");
      IllegalArgumentException invalidEnvException =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  SpannerPool.INSTANCE.createSpanner(
                      SpannerPool.SpannerPoolKey.of(plainOptions), plainOptions));
      assertTrue(
          invalidEnvException.getMessage(),
          invalidEnvException.getMessage().contains("Invalid universe domain"));
    } finally {
      SpannerOptions.useDefaultEnvironment();
      connection.close();
      secondConnection.close();
      SpannerPool.INSTANCE.checkAndCloseSpanners(
          CheckAndCloseSpannersMode.ERROR,
          new ForceCloseSpannerFunction(5L, TimeUnit.MILLISECONDS));
    }
  }

  private static void useUniverseDomainEnvironment(@Nullable String universeDomain) {
    SpannerOptions.useEnvironment(
        new SpannerOptions.SpannerEnvironment() {
          @Override
          public @Nullable String getUniverseDomain() {
            return universeDomain;
          }
        });
  }

  /**
   * Forked-JVM entry point that exercises real {@code GOOGLE_CLOUD_UNIVERSE_DOMAIN} process
   * environment resolution without mutating the parent test JVM's environment.
   */
  public static final class UniverseDomainEnvProbe {
    public static void main(String[] args) {
      String baseUri = "cloudspanner:/projects/test-project/instances/test-instance/databases/db";

      // 1. Omitted universeDomain inherits GOOGLE_CLOUD_UNIVERSE_DOMAIN end-to-end.
      AtomicReference<String> omittedSpannerUniverseDomain = new AtomicReference<>("UNSET");
      AtomicReference<String> omittedStubUniverseDomain = new AtomicReference<>("UNSET");
      ConnectionOptions omittedOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  baseUri
                      + "?usePlainText=true;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    omittedSpannerUniverseDomain.set(
                        String.valueOf(spannerOptions.getUniverseDomain()));
                    omittedStubUniverseDomain.set(
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  })
              .build();
      String omittedEndpoint =
          ((InstantiatingGrpcChannelProvider) omittedOptions.getChannelProvider()).getEndpoint();
      Spanner omittedSpanner =
          SpannerPool.INSTANCE.createSpanner(
              SpannerPool.SpannerPoolKey.of(omittedOptions), omittedOptions);
      omittedSpanner.close();

      // 2. Empty universeDomain normalizes to null and inherits GOOGLE_CLOUD_UNIVERSE_DOMAIN.
      AtomicReference<String> emptySpannerUniverseDomain = new AtomicReference<>("UNSET");
      AtomicReference<String> emptyStubUniverseDomain = new AtomicReference<>("UNSET");
      ConnectionOptions emptyOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  baseUri
                      + "?universeDomain=;usePlainText=true;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    emptySpannerUniverseDomain.set(
                        String.valueOf(spannerOptions.getUniverseDomain()));
                    emptyStubUniverseDomain.set(
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  })
              .build();
      String emptyEndpoint =
          ((InstantiatingGrpcChannelProvider) emptyOptions.getChannelProvider()).getEndpoint();
      Spanner emptySpanner =
          SpannerPool.INSTANCE.createSpanner(
              SpannerPool.SpannerPoolKey.of(emptyOptions), emptyOptions);
      emptySpanner.close();

      // 3. Explicit universeDomain overrides GOOGLE_CLOUD_UNIVERSE_DOMAIN end-to-end.
      AtomicReference<String> explicitSpannerUniverseDomain = new AtomicReference<>("UNSET");
      AtomicReference<String> explicitStubUniverseDomain = new AtomicReference<>("UNSET");
      ConnectionOptions explicitOptions =
          ConnectionOptions.newBuilder()
              .setUri(
                  baseUri
                      + "?universeDomain=custom.example;usePlainText=true;channelProvider=com.google.cloud.spanner.connection.TestChannelProvider")
              .setCredentials(NoCredentials.getInstance())
              .setConfigurator(
                  optionsBuilder -> {
                    SpannerOptions spannerOptions = optionsBuilder.build();
                    explicitSpannerUniverseDomain.set(
                        String.valueOf(spannerOptions.getUniverseDomain()));
                    explicitStubUniverseDomain.set(
                        spannerOptions.getSpannerStubSettings().getUniverseDomain());
                  })
              .build();
      String explicitEndpoint =
          ((InstantiatingGrpcChannelProvider) explicitOptions.getChannelProvider()).getEndpoint();
      Spanner explicitSpanner =
          SpannerPool.INSTANCE.createSpanner(
              SpannerPool.SpannerPoolKey.of(explicitOptions), explicitOptions);
      explicitSpanner.close();

      System.out.println("omittedChannelProviderEndpoint=" + omittedEndpoint);
      System.out.println("omittedSpannerUniverseDomain=" + omittedSpannerUniverseDomain.get());
      System.out.println("omittedStubUniverseDomain=" + omittedStubUniverseDomain.get());
      System.out.println("emptyChannelProviderEndpoint=" + emptyEndpoint);
      System.out.println("emptySpannerUniverseDomain=" + emptySpannerUniverseDomain.get());
      System.out.println("emptyStubUniverseDomain=" + emptyStubUniverseDomain.get());
      System.out.println("explicitChannelProviderEndpoint=" + explicitEndpoint);
      System.out.println("explicitSpannerUniverseDomain=" + explicitSpannerUniverseDomain.get());
      System.out.println("explicitStubUniverseDomain=" + explicitStubUniverseDomain.get());
    }
  }

  @Test
  public void testUniverseDomain_RealEnvVarEndToEndSubprocess() throws Exception {
    boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    File javaExe =
        new File(new File(System.getProperty("java.home"), "bin"), isWindows ? "java.exe" : "java");
    Assume.assumeTrue("Java executable not found for subprocess test", javaExe.isFile());

    ProcessBuilder processBuilder =
        new ProcessBuilder(
            javaExe.getAbsolutePath(),
            "-cp",
            System.getProperty("java.class.path"),
            "-D" + ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY + "=true",
            UniverseDomainEnvProbe.class.getName());
    processBuilder.environment().put("GOOGLE_CLOUD_UNIVERSE_DOMAIN", "universe.example");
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
            "universe-domain-probe-drain");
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
    assertFalse("Output drain thread did not terminate", drainThread.isAlive());
    assertTrue("Subprocess timed out: " + outputLines, exited);
    assertEquals("Subprocess exited with error: " + outputLines, 0, process.exitValue());

    Map<String, String> parsed = new HashMap<>();
    synchronized (outputLines) {
      for (String line : outputLines) {
        int idx = line.indexOf('=');
        if (idx > 0) {
          parsed.put(line.substring(0, idx), line.substring(idx + 1));
        }
      }
    }
    assertEquals("spanner.universe.example:443", parsed.get("omittedChannelProviderEndpoint"));
    assertEquals("null", parsed.get("omittedSpannerUniverseDomain"));
    assertEquals("universe.example", parsed.get("omittedStubUniverseDomain"));
    assertEquals("spanner.universe.example:443", parsed.get("emptyChannelProviderEndpoint"));
    assertEquals("null", parsed.get("emptySpannerUniverseDomain"));
    assertEquals("universe.example", parsed.get("emptyStubUniverseDomain"));
    assertEquals("spanner.custom.example:443", parsed.get("explicitChannelProviderEndpoint"));
    assertEquals("custom.example", parsed.get("explicitSpannerUniverseDomain"));
    assertEquals("custom.example", parsed.get("explicitStubUniverseDomain"));
  }

  @Test
  public void testGetChannelProviderNameNormalization() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          ConnectionOptions omitted =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(omitted.getChannelProviderName());
          assertNull(omitted.getChannelProvider());

          ConnectionOptions emptyUri =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true;channelProvider=")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(emptyUri.getChannelProviderName());
          assertNull(emptyUri.getChannelProvider());

          ConnectionOptions emptyProgrammatic =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true")
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.CHANNEL_PROVIDER, ""))
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(emptyProgrammatic.getChannelProviderName());
          assertNull(emptyProgrammatic.getChannelProvider());
        });

    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          ConnectionOptions valid =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?usePlainText=true;channelProvider="
                          + TestChannelProvider.class.getName())
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertEquals(TestChannelProvider.class.getName(), valid.getChannelProviderName());

          ConnectionOptions whitespace =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true;channelProvider=   ")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertEquals("   ", whitespace.getChannelProviderName());

          ConnectionOptions overriddenToEmpty =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?usePlainText=true;channelProvider="
                          + TestChannelProvider.class.getName())
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(ConnectionProperties.CHANNEL_PROVIDER, ""))
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(overriddenToEmpty.getChannelProviderName());
          assertNull(overriddenToEmpty.getChannelProvider());
        });
  }

  @Test
  public void testGetGrpcInterceptorProviderNameNormalization() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project-123/instances/test-instance/databases/test-database";
    runWithSystemPropertyDisabled(
        ConnectionOptions.ENABLE_GRPC_INTERCEPTOR_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          ConnectionOptions omitted =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(omitted.getGrpcInterceptorProviderName());
          assertNull(omitted.getGrpcInterceptorProvider());

          ConnectionOptions emptyUri =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true;grpc_interceptor_provider=")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(emptyUri.getGrpcInterceptorProviderName());
          assertNull(emptyUri.getGrpcInterceptorProvider());

          ConnectionOptions emptyProgrammatic =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true")
                  .setConnectionPropertyValue(
                      ConnectionPropertyValue.of(
                          ConnectionProperties.GRPC_INTERCEPTOR_PROVIDER, ""))
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertNull(emptyProgrammatic.getGrpcInterceptorProviderName());
          assertNull(emptyProgrammatic.getGrpcInterceptorProvider());
        });

    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_GRPC_INTERCEPTOR_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          String providerName =
              GrpcInterceptorProviderTest.TestGrpcInterceptorProvider.class.getName();
          ConnectionOptions valid =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true;grpc_interceptor_provider=" + providerName)
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertEquals(providerName, valid.getGrpcInterceptorProviderName());

          ConnectionOptions whitespace =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?usePlainText=true;grpc_interceptor_provider=   ")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          assertEquals("   ", whitespace.getGrpcInterceptorProviderName());
        });
  }

  @Test
  public void testDefaultSequenceKindUriValidation() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    for (String valid :
        new String[] {
          "",
          "bit_reversed_positive",
          "BIT_REVERSED_POSITIVE",
          "bit_reversed_positive_v2",
          "_CUSTOM_KIND_2"
        }) {
      ConnectionOptions options =
          ConnectionOptions.newBuilder()
              .setUri(baseUri + "?defaultSequenceKind=" + valid)
              .setCredentials(NoCredentials.getInstance())
              .build();
      assertEquals(
          valid,
          options
              .getInitialConnectionPropertyValues()
              .get(ConnectionProperties.DEFAULT_SEQUENCE_KIND.getKey())
              .getValue());
    }

    // Programmatic override takes precedence over explicit empty URI value.
    ConnectionOptions overriddenEmpty =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + ";defaultSequenceKind=")
            .setConnectionPropertyValue(
                ConnectionProperties.DEFAULT_SEQUENCE_KIND, "bit_reversed_positive")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals(
        "bit_reversed_positive",
        overriddenEmpty
            .getInitialConnectionPropertyValues()
            .get(ConnectionProperties.DEFAULT_SEQUENCE_KIND.getKey())
            .getValue());

    String[] invalidValues =
        new String[] {
          "bit_reversed_positive', enable_drop_protection=false, version_retention_period='1h",
          "bit_reversed_positive%27%2C%20enable_drop_protection%3Dfalse",
          "1_invalid",
          "bit-reversed",
          "bit_reversed_positivé",
          " bit_reversed_positive "
        };
    for (String invalid : invalidValues) {
      SpannerException exception =
          assertThrows(
              "Expected invalid URI defaultSequenceKind to fail: " + invalid,
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?defaultSequenceKind=" + invalid)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());

      // lenient=true must not bypass validation of known properties.
      SpannerException lenientException =
          assertThrows(
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?lenient=true;defaultSequenceKind=" + invalid)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertEquals(ErrorCode.INVALID_ARGUMENT, lenientException.getErrorCode());

      // Invalid URI value must still fail closed even when a programmatic override is set.
      SpannerException overrideException =
          assertThrows(
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setConnectionPropertyValue(
                          ConnectionProperties.DEFAULT_SEQUENCE_KIND, "bit_reversed_positive")
                      .setUri(baseUri + "?defaultSequenceKind=" + invalid)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertEquals(ErrorCode.INVALID_ARGUMENT, overrideException.getErrorCode());
    }
  }

  @Test
  public void testInlineSecretsRedactedInUriWhileCredentialsPreserved() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // OAuth token is redacted in getUri()/toString() while credentials keep the real token.
    ConnectionOptions oauthOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?autocommit=false;oauthToken=my-secret-oauth-token")
            .build();
    assertEquals(baseUri + "?autocommit=false;oauthToken=REDACTED", oauthOptions.getUri());
    assertEquals(oauthOptions.getUri(), oauthOptions.toString());
    assertFalse(oauthOptions.getUri().contains("my-secret-oauth-token"));
    assertEquals(
        "my-secret-oauth-token",
        ((GoogleCredentials) oauthOptions.getCredentials()).getAccessToken().getTokenValue());
    assertNotNull(oauthOptions.getOAuthTokenHash());
    // Rebuilding from the redacted URI retains oauthToken=REDACTED rather than falling back to ADC.
    ConnectionOptions rebuiltOAuth =
        ConnectionOptions.newBuilder().setUri(oauthOptions.getUri()).build();
    assertFalse(rebuiltOAuth.isAutocommit());
    assertEquals(
        "REDACTED",
        ((GoogleCredentials) rebuiltOAuth.getCredentials()).getAccessToken().getTokenValue());

    // Omni password is redacted in getUri()/toString() while credentials keep the real password.
    ConnectionOptions omniOptions =
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner://localhost:15000/projects/default/instances/default/databases/db"
                    + "?usePlainText=true;type=omni;username=omni-user"
                    + ";password=my-secret-omni-password")
            .build();
    assertEquals(
        "cloudspanner://localhost:15000/projects/default/instances/default/databases/db"
            + "?usePlainText=true;type=omni;username=omni-user;password=REDACTED",
        omniOptions.getUri());
    assertEquals(omniOptions.getUri(), omniOptions.toString());
    assertFalse(omniOptions.getUri().contains("my-secret-omni-password"));
    assertEquals(
        new SpannerOmniCredentials(
            "omni-user",
            SpannerOmniCredentials.convertToSecretBytes("my-secret-omni-password".toCharArray()),
            "http://localhost:15000"),
        omniOptions.getCredentials());
    ConnectionOptions rebuiltOmni =
        ConnectionOptions.newBuilder().setUri(omniOptions.getUri()).build();
    assertEquals(
        new SpannerOmniCredentials(
            "omni-user",
            SpannerOmniCredentials.convertToSecretBytes("REDACTED".toCharArray()),
            "http://localhost:15000"),
        rebuiltOmni.getCredentials());
    assertNotEquals(omniOptions.getCredentials(), rebuiltOmni.getCredentials());

    // Encoded credentials are redacted to REDACTED, and re-passing the redacted URI fails closed
    // instead of silently falling back to Application Default Credentials.
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.asByteSource(new File(FILE_TEST_PATH)).read());
          ConnectionOptions encodedOptions =
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?encodedCredentials=" + encoded)
                  .build();
          assertEquals(baseUri + "?encodedCredentials=REDACTED", encodedOptions.getUri());
          assertEquals(encodedOptions.getUri(), encodedOptions.toString());
          assertFalse(encodedOptions.getUri().contains(encoded));
          assertEquals(
              new CredentialsService().createCredentials(FILE_TEST_PATH),
              encodedOptions.getCredentials());

          SpannerException failClosedException =
              assertThrows(
                  SpannerException.class,
                  () -> ConnectionOptions.newBuilder().setUri(encodedOptions.getUri()).build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, failClosedException.getErrorCode());
        });

    // Builder reuse preserves both redaction and credentials on repeated builds.
    ConnectionOptions.Builder reusableBuilder =
        ConnectionOptions.newBuilder().setUri(baseUri + "?oauthToken=reusable-secret-token");
    ConnectionOptions firstBuild = reusableBuilder.build();
    ConnectionOptions secondBuild = reusableBuilder.build();
    assertEquals(baseUri + "?oauthToken=REDACTED", firstBuild.getUri());
    assertEquals(baseUri + "?oauthToken=REDACTED", secondBuild.getUri());
    assertEquals(
        "reusable-secret-token",
        ((GoogleCredentials) firstBuild.getCredentials()).getAccessToken().getTokenValue());
    assertEquals(
        "reusable-secret-token",
        ((GoogleCredentials) secondBuild.getCredentials()).getAccessToken().getTokenValue());

    // Newlines inside inline secret values are also redacted cleanly.
    ConnectionOptions multilineTokenOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?oauthToken=secret-line-one\nsecret-line-two")
            .build();
    assertEquals(baseUri + "?oauthToken=REDACTED", multilineTokenOptions.getUri());
    assertFalse(multilineTokenOptions.getUri().contains("secret-line-one"));
    assertFalse(multilineTokenOptions.getUri().contains("secret-line-two"));
  }

  @Test
  public void testFilePathPropertiesPreservedInUriAndInitialState() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";
    String uriWithFilePaths =
        baseUri
            + "?autocommit=false;credentials="
            + FILE_TEST_PATH
            + ";clientCertificate=/etc/certs/client.crt"
            + ";clientKey=/etc/certs/client.key"
            + ";caCertificate=/etc/certs/ca.crt";
    ConnectionOptions options = ConnectionOptions.newBuilder().setUri(uriWithFilePaths).build();
    assertEquals(uriWithFilePaths, options.getUri());
    assertEquals(uriWithFilePaths, options.toString());
    assertEquals(
        new CredentialsService().createCredentials(FILE_TEST_PATH), options.getCredentials());
    assertEquals(FILE_TEST_PATH, options.getCredentialsUrl());
    assertEquals(
        FILE_TEST_PATH,
        options.getInitialConnectionPropertyValue(ConnectionProperties.CREDENTIALS_URL));
    assertEquals("/etc/certs/client.crt", options.getClientCertificate());
    assertEquals(
        "/etc/certs/client.crt",
        options.getInitialConnectionPropertyValue(ConnectionProperties.CLIENT_CERTIFICATE));
    assertEquals("/etc/certs/client.key", options.getClientCertificateKey());
    assertEquals(
        "/etc/certs/client.key",
        options.getInitialConnectionPropertyValue(ConnectionProperties.CLIENT_KEY));
    assertEquals("/etc/certs/ca.crt", options.getCaCertificate());
    assertEquals(
        "/etc/certs/ca.crt",
        options.getInitialConnectionPropertyValue(ConnectionProperties.CA_CERTIFICATE));
  }

  private static void assertInlineSecretsScrubbed(ConnectionOptions options) {
    Map<String, ConnectionPropertyValue<?>> initialValues =
        options.getInitialConnectionPropertyValues();
    for (ConnectionProperty<?> property :
        Arrays.asList(ConnectionProperties.OAUTH_TOKEN, ConnectionProperties.ENCODED_CREDENTIALS)) {
      assertNull(
          "Expected null initial value for " + property.getKey(),
          options.getInitialConnectionPropertyValue(property));
      ConnectionPropertyValue<?> storedValue = initialValues.get(property.getKey());
      assertNotNull(storedValue);
      assertNull("Expected null value for " + property.getKey(), storedValue.getValue());
      assertNull("Expected null resetValue for " + property.getKey(), storedValue.getResetValue());
    }
    assertEquals("", options.getInitialConnectionPropertyValue(ConnectionProperties.PASSWORD));
    ConnectionPropertyValue<?> passwordValue =
        initialValues.get(ConnectionProperties.PASSWORD.getKey());
    assertNotNull(passwordValue);
    assertEquals("", passwordValue.getValue());
    assertEquals("", passwordValue.getResetValue());
  }

  @Test
  public void testSensitivePropertiesExcludedFromInitialConnectionState() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // OAuth token via URI and programmatic setter.
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder().setUri(baseUri + "?oauthToken=secret-oauth-uri").build());
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder()
            .setUri(baseUri)
            .setOAuthToken("secret-oauth-programmatic")
            .build());

    // Omni username + password, non-Omni password, Omni password without username, and programmatic
    // password.
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner://localhost:15000/projects/default/instances/default/databases/db"
                    + "?usePlainText=true;type=omni;username=omni-user;password=secret-omni")
            .build());
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?credentials=" + FILE_TEST_PATH + ";password=secret-non-omni")
            .build());
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder()
            .setUri(
                "cloudspanner://localhost:15000/projects/default/instances/default/databases/db"
                    + "?usePlainText=true;type=omni;password=secret-omni-no-user")
            .build());
    assertInlineSecretsScrubbed(
        ConnectionOptions.newBuilder()
            .setUri(baseUri)
            .setCredentials(NoCredentials.getInstance())
            .setConnectionPropertyValue(ConnectionProperties.PASSWORD, "secret-programmatic")
            .build());

    // Encoded credentials (both active and with fixed credentials overriding it).
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.asByteSource(new File(FILE_TEST_PATH)).read());
          assertInlineSecretsScrubbed(
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?encodedCredentials=" + encoded)
                  .build());
          assertInlineSecretsScrubbed(
              ConnectionOptions.newBuilder()
                  .setUri(baseUri + "?encodedCredentials=" + encoded)
                  .setCredentials(NoCredentials.getInstance())
                  .build());
        });
  }

  @Test
  public void testInvalidUriAndMalformedPropertiesDoNotLeakSecrets() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // Invalid URI format.
    IllegalArgumentException invalidUriException =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri("cloudspanner://invalid-uri-without-db?oauthToken=secret-invalid-uri")
                    .build());
    assertFalse(
        invalidUriException.getMessage(),
        invalidUriException.getMessage().contains("secret-invalid-uri"));

    // Malformed valueless segment (for example a password containing an unescaped ';').
    IllegalArgumentException malformedSegmentException =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(baseUri + "?password=ab;secret-tail-without-equals")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertTrue(
        malformedSegmentException.getMessage(),
        malformedSegmentException.getMessage().contains("<malformed property>"));
    assertFalse(
        malformedSegmentException.getMessage(),
        malformedSegmentException.getMessage().contains("secret-tail-without-equals"));

    ConnectionOptions lenientMalformedOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?lenient=true;password=ab;secret-tail-without-equals")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertNotNull(lenientMalformedOptions.getWarnings());
    assertTrue(
        lenientMalformedOptions.getWarnings(),
        lenientMalformedOptions.getWarnings().contains("<malformed property>"));
    assertFalse(
        lenientMalformedOptions.getWarnings(),
        lenientMalformedOptions.getWarnings().contains("secret-tail-without-equals"));
    assertEquals(baseUri + "?lenient=true;password=REDACTED", lenientMalformedOptions.getUri());

    // Empty-key and Unicode-whitespace-key segments.
    for (String blankKeySegment :
        new String[] {"=secret-empty-key-value", "\u2003=secret-unicode-blank-key"}) {
      IllegalArgumentException blankKeyException =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?" + blankKeySegment)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertTrue(
          blankKeyException.getMessage(),
          blankKeyException.getMessage().contains("<malformed property>"));
      assertFalse(
          blankKeyException.getMessage(), blankKeyException.getMessage().contains("secret"));

      ConnectionOptions lenientBlankKeyOptions =
          ConnectionOptions.newBuilder()
              .setUri(baseUri + "?lenient=true;" + blankKeySegment)
              .setCredentials(NoCredentials.getInstance())
              .build();
      assertNotNull(lenientBlankKeyOptions.getWarnings());
      assertTrue(
          lenientBlankKeyOptions.getWarnings(),
          lenientBlankKeyOptions.getWarnings().contains("<malformed property>"));
      assertFalse(
          lenientBlankKeyOptions.getWarnings(),
          lenientBlankKeyOptions.getWarnings().contains("secret"));
      assertEquals(baseUri + "?lenient=true", lenientBlankKeyOptions.getUri());
    }

    // Delimiters inside unknown property keys (such as '#' or '&') are treated as malformed.
    for (String delimitedKeySegment :
        new String[] {"foo#secret-hash-key=bar", "foo&other=secret-amp-key=bar"}) {
      IllegalArgumentException delimitedKeyException =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?" + delimitedKeySegment)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertTrue(
          delimitedKeyException.getMessage(),
          delimitedKeyException.getMessage().contains("<malformed property>"));
      assertFalse(
          delimitedKeyException.getMessage(),
          delimitedKeyException.getMessage().contains("secret-"));

      ConnectionOptions lenientDelimitedKeyOptions =
          ConnectionOptions.newBuilder()
              .setUri(baseUri + "?lenient=true;password=ab;" + delimitedKeySegment)
              .setCredentials(NoCredentials.getInstance())
              .build();
      assertNotNull(lenientDelimitedKeyOptions.getWarnings());
      assertTrue(
          lenientDelimitedKeyOptions.getWarnings(),
          lenientDelimitedKeyOptions.getWarnings().contains("<malformed property>"));
      assertFalse(
          lenientDelimitedKeyOptions.getWarnings(),
          lenientDelimitedKeyOptions.getWarnings().contains("secret-"));
      assertEquals(
          baseUri + "?lenient=true;password=REDACTED", lenientDelimitedKeyOptions.getUri());
    }
  }

  @Test
  public void testDelimitedTypoPropertiesDoNotLeakSecrets() throws Throwable {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // Mis-delimited '&', '#', and '@' typos across typed, free-form, and endpoint properties fail
    // closed immediately without echoing secrets.
    String[] delimitedTypoUris =
        new String[] {
          baseUri + "?autocommit=false&oauthToken=secret-autocommit",
          baseUri + "?lenient=true&oauthToken=secret-lenient",
          baseUri + "?minSessions=10&oauthToken=secret-minsessions",
          baseUri + "?directed_read={\"invalid\":true}&oauthToken=secret-directed-read",
          baseUri + "?endpoint=localhost:9010&oauthToken=secret-endpoint;usePlainText=true",
          baseUri + "?endpoint=user:secret-endpoint-userinfo@localhost:9010;usePlainText=true",
          baseUri + "?universeDomain=example.com&oauthToken=secret-universe-oauth",
          baseUri + "?userAgent=my-app&oauthToken=secret-user-agent",
          baseUri + "?databaseRole=reader&oauthToken=secret-database-role",
          baseUri + "?tracing_prefix=pref#password=secret-tracing-prefix",
        };
    String[] secrets =
        new String[] {
          "secret-autocommit",
          "secret-lenient",
          "secret-minsessions",
          "secret-directed-read",
          "secret-endpoint",
          "secret-endpoint-userinfo",
          "secret-universe-oauth",
          "secret-user-agent",
          "secret-database-role",
          "secret-tracing-prefix",
        };
    for (int index = 0; index < delimitedTypoUris.length; index++) {
      String typoUri = delimitedTypoUris[index];
      String secret = secrets[index];
      SpannerException exception =
          assertThrows(
              SpannerException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(typoUri)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertFalse(exception.getMessage(), exception.getMessage().contains(secret));
      if (exception.getCause() != null && exception.getCause().getMessage() != null) {
        assertFalse(
            exception.getCause().getMessage(), exception.getCause().getMessage().contains(secret));
      }
    }

    // Programmatically supplied endpoint with a query delimiter is also rejected without echo.
    SpannerException programmaticEndpointException =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(baseUri)
                    .setConnectionPropertyValue(
                        ConnectionProperties.ENDPOINT,
                        "localhost:9010&oauthToken=secret-prog-endpoint")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, programmaticEndpointException.getErrorCode());
    assertFalse(
        programmaticEndpointException.getMessage(),
        programmaticEndpointException.getMessage().contains("secret-prog-endpoint"));

    // Invalid universeDomain containing non-secret delimiters or '@' omits the raw value.
    for (String badUniverseDomain :
        new String[] {"example.com&foo=secret-universe", "user:secret-universe@example.com"}) {
      IllegalArgumentException universeDomainException =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  ConnectionOptions.newBuilder()
                      .setUri(baseUri + "?universeDomain=" + badUniverseDomain)
                      .setCredentials(NoCredentials.getInstance())
                      .build());
      assertTrue(
          universeDomainException.getMessage(),
          universeDomainException.getMessage().contains("Invalid universe domain"));
      assertFalse(
          universeDomainException.getMessage(),
          universeDomainException.getMessage().contains("secret-universe"));
    }

    // Normal invalid universeDomain without delimiters or '@' still reports the invalid value.
    IllegalArgumentException plainInvalidUniverseDomainException =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(baseUri + "?universeDomain=invalid/domain")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    assertTrue(
        plainInvalidUniverseDomainException.getMessage(),
        plainInvalidUniverseDomainException.getMessage().contains("invalid/domain"));

    // StartupPropertyPolicy.REJECT with inline secret must not leak the secret value.
    SpannerException rejectedSecretException =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?oauthToken=secret-rejected-startup")
                    .build());
    assertEquals(ErrorCode.INVALID_ARGUMENT, rejectedSecretException.getErrorCode());
    assertFalse(
        rejectedSecretException.getMessage(),
        rejectedSecretException.getMessage().contains("secret-rejected-startup"));

    // Mis-delimited credentialsProvider class name fails closed without echoing the secret.
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CREDENTIALS_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          SpannerException exception =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ConnectionOptions.newBuilder()
                          .setUri(
                              baseUri
                                  + "?credentialsProvider=com.example.Fake&oauthToken=secret-creds-provider")
                          .build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertFalse(
              exception.getMessage(), exception.getMessage().contains("secret-creds-provider"));
          assertNull(exception.getCause());
        });

    // Mis-delimited channelProvider class name fails closed on setUri for inline secrets and also
    // omits non-secret delimited class names before URL parsing in getChannelProvider().
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_CHANNEL_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          SpannerException secretException =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ConnectionOptions.newBuilder()
                          .setUri(
                              baseUri
                                  + "?channelProvider=com.example.Fake&oauthToken=secret-channel-provider")
                          .setCredentials(NoCredentials.getInstance())
                          .build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, secretException.getErrorCode());
          assertFalse(
              secretException.getMessage(),
              secretException.getMessage().contains("secret-channel-provider"));
          assertNull(secretException.getCause());

          ConnectionOptions delimitedOptions =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?endpoint=localhost:notaport"
                          + ";channelProvider=com.example.Fake&other=delimited-channel-provider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          SpannerException malformedHostException =
              assertThrows(SpannerException.class, delimitedOptions::getChannelProvider);
          assertEquals(ErrorCode.INVALID_ARGUMENT, malformedHostException.getErrorCode());
          assertFalse(
              malformedHostException.getMessage(),
              malformedHostException.getMessage().contains("delimited-channel-provider"));
          assertNull(malformedHostException.getCause());
        });

    // Mis-delimited grpc_interceptor_provider class name fails closed on setUri for inline secrets
    // and omits non-secret delimited class names in getGrpcInterceptorProvider().
    runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_GRPC_INTERCEPTOR_PROVIDER_SYSTEM_PROPERTY,
        () -> {
          SpannerException secretException =
              assertThrows(
                  SpannerException.class,
                  () ->
                      ConnectionOptions.newBuilder()
                          .setUri(
                              baseUri
                                  + "?grpc_interceptor_provider=com.example.Fake"
                                  + "&oauthToken=secret-interceptor-provider")
                          .setCredentials(NoCredentials.getInstance())
                          .build());
          assertEquals(ErrorCode.INVALID_ARGUMENT, secretException.getErrorCode());
          assertFalse(
              secretException.getMessage(),
              secretException.getMessage().contains("secret-interceptor-provider"));
          assertNull(secretException.getCause());

          ConnectionOptions delimitedOptions =
              ConnectionOptions.newBuilder()
                  .setUri(
                      baseUri
                          + "?grpc_interceptor_provider=com.example.Fake"
                          + "&other=delimited-interceptor-provider")
                  .setCredentials(NoCredentials.getInstance())
                  .build();
          SpannerException exception =
              assertThrows(SpannerException.class, delimitedOptions::getGrpcInterceptorProvider);
          assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
          assertFalse(
              exception.getMessage(),
              exception.getMessage().contains("delimited-interceptor-provider"));
          assertNull(exception.getCause());
        });
  }

  @Test
  public void testMisDelimitedTlsPathsInUriAreRejected() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // TLS file-path properties in a connection URI carrying mis-delimited inline secrets ('&', '#')
    // are rejected immediately during URI validation without leaking secrets or touching the OS
    // filesystem.
    List<ThrowingRunnable> misDelimitedTlsBuilders =
        Arrays.asList(
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?clientCertificate=/tmp/nonexistent-cert.crt&oauthToken=secret-tls-token"
                            + ";clientKey=/tmp/nonexistent-key.key")
                    .setCredentials(NoCredentials.getInstance())
                    .build(),
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?clientCertificate=/tmp/nonexistent-cert.crt"
                            + ";clientKey=/tmp/nonexistent-key.key&oauthToken=secret-tls-token")
                    .setCredentials(NoCredentials.getInstance())
                    .build(),
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?caCertificate=/tmp/nonexistent-ca.crt&oauthToken=secret-tls-token")
                    .setCredentials(NoCredentials.getInstance())
                    .build(),
            () ->
                ConnectionOptions.newBuilder()
                    .setUri(
                        baseUri
                            + "?caCertificate=/tmp/nonexistent-ca.crt#password=secret-tls-token")
                    .setCredentials(NoCredentials.getInstance())
                    .build());
    for (ThrowingRunnable action : misDelimitedTlsBuilders) {
      SpannerException exception = assertThrows(SpannerException.class, action);
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertNull(exception.getCause());
      assertFalse(exception.getMessage(), exception.getMessage().contains("secret-tls-token"));
    }

    // Legitimate TLS file paths (including paths containing '#') remain intact and surface their
    // underlying I/O cause when the file does not exist.
    for (String validPath :
        new String[] {"/tmp/nonexistent-normal-ca.crt", "/tmp/app#2/nonexistent-ca.crt"}) {
      ConnectionOptions missingCaOptions =
          ConnectionOptions.newBuilder()
              .setUri(baseUri + "?caCertificate=" + validPath)
              .setCredentials(NoCredentials.getInstance())
              .build();
      assertEquals(baseUri + "?caCertificate=" + validPath, missingCaOptions.getUri());
      SpannerException missingCaException =
          assertThrows(
              SpannerException.class,
              () ->
                  SpannerPool.INSTANCE.createSpanner(
                      SpannerPoolKey.of(missingCaOptions), missingCaOptions));
      assertNotNull(missingCaException.getCause());
    }

    // Programmatically set string properties allow arbitrary literal values (even ones containing
    // '&password=', '&readonly=', or ';oauthToken='), providing an escape hatch when no URI parsing
    // occurs.
    ConnectionOptions programmaticLiteralOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri)
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(ConnectionProperties.USER_AGENT, "my-app&password=123"))
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(
                    ConnectionProperties.DATABASE_ROLE, "role&readonly=true"))
            .setConnectionPropertyValue(
                ConnectionPropertyValue.of(
                    ConnectionProperties.CA_CERTIFICATE, "/tmp/ca;oauthToken=1.crt"))
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("my-app&password=123", programmaticLiteralOptions.getUserAgent());
    assertEquals("role&readonly=true", programmaticLiteralOptions.getDatabaseRole());
    assertEquals("/tmp/ca;oauthToken=1.crt", programmaticLiteralOptions.getCaCertificate());
  }

  @Test
  public void testMisDelimitedAndMalformedPropertiesInUriAreRejected() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // Shadowed duplicate properties, unknown properties under lenient=true, non-sensitive
    // properties, and malformed/padded known keys must reject mis-delimited properties without
    // echoing values, raw whitespace/CRLF, or malformed keys.
    String[][] rejectedCases =
        new String[][] {
          {
            baseUri + "?autocommit=true;AutoCommit=false&oauthToken=secret-duplicate-oauth",
            "autocommit",
            "secret-duplicate-oauth",
          },
          {
            baseUri + "?userAgent=my-app&credentials=/etc/keys/restricted-sa.json",
            "useragent",
            "restricted-sa.json",
          },
          {
            baseUri + "?userAgent=my-app&readonly=true", "useragent", "readonly",
          },
          {
            baseUri + "?userAgent=my-app&=oauthToken=secret-amp-equals",
            "useragent",
            "secret-amp-equals",
          },
          {
            baseUri + "?lenient=true;unknownProp=val&oauthToken=secret-lenient-unknown",
            "unknownProp",
            "secret-lenient-unknown",
          },
          {
            baseUri + "?lenient=true;foo#secret-malformed-key=val&oauthToken=secret-malformed-val",
            "<malformed property>",
            "secret-malformed-",
          },
          {
            baseUri + "?password=my-pass&oauthToken=secret-password-oauth",
            "password",
            "secret-password-oauth",
          },
          {
            baseUri + "?lenient=true;flag&oauthToken=secret-flag-amp",
            "<malformed property>",
            "secret-flag-amp",
          },
          {
            baseUri + "?lenient=true;=oauthToken=secret-leading-equals",
            "<malformed property>",
            "secret-leading-equals",
          },
          {
            baseUri + "?lenient=true;\u00A0oauthToken=secret-nbsp-padded-key",
            "<malformed property>",
            "secret-nbsp-padded-key",
          },
          {
            baseUri + "?lenient=true;\r\noauthToken=secret-crlf-padded-key",
            "<malformed property>",
            "\r\n",
          },
          {
            baseUri + "? readonly=true", "<malformed property>", "readonly",
          },
          {
            baseUri + "?&oauthToken=secret-strict-amp", "<malformed property>", "secret-strict-amp",
          },
          {
            baseUri + "?=readonly=true", "<malformed property>", "readonly",
          },
        };
    for (String[] testCase : rejectedCases) {
      String uri = testCase[0];
      String expectedPropertyName = testCase[1];
      String secretSubstring = testCase[2];
      SpannerException exception =
          assertThrows(SpannerException.class, () -> ConnectionOptions.newBuilder().setUri(uri));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertTrue(
          exception.getMessage(),
          exception
              .getMessage()
              .contains("Invalid URI syntax for property " + expectedPropertyName));
      assertTrue(exception.getMessage(), exception.getMessage().contains("';'"));
      assertFalse(exception.getMessage(), exception.getMessage().contains(secretSubstring));
    }

    // Programmatically configured lenient=true also rejects mis-delimited secrets on unknown keys.
    SpannerException programmaticLenientException =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setConnectionPropertyValue(ConnectionProperties.LENIENT, true)
                    .setUri(baseUri + "?unknownProp=val&oauthToken=secret-prog-lenient"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, programmaticLenientException.getErrorCode());
    assertTrue(
        programmaticLenientException.getMessage(),
        programmaticLenientException.getMessage().contains("unknownProp"));
    assertFalse(
        programmaticLenientException.getMessage(),
        programmaticLenientException.getMessage().contains("secret-prog-lenient"));

    // StartupPropertyPolicy.REJECT also rejects mis-delimited startup properties cleanly.
    SpannerException rejectPolicyMisDelimited =
        assertThrows(
            SpannerException.class,
            () ->
                ConnectionOptions.newBuilder()
                    .setStartupPropertyPolicy(StartupPropertyPolicy.REJECT)
                    .setUri(baseUri + "?autocommit=true&credentials=/etc/keys/sa.json"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, rejectPolicyMisDelimited.getErrorCode());
    assertFalse(
        rejectPolicyMisDelimited.getMessage(),
        rejectPolicyMisDelimited.getMessage().contains("sa.json"));
  }

  @Test
  public void testValidSpecialCharactersInUriAndProgrammaticProperties() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // Passwords with ordinary '&' or '#' characters remain allowed in URIs, and credentials
    // containing literal '&oauthToken=' or ';password=' remain allowed when set programmatically.
    String omniUri =
        "cloudspanner://localhost:9010/projects/p/instances/i/databases/d"
            + "?usePlainText=true;type=omni;username=test-user";
    ConnectionOptions passwordWithSpecialCharsOptions =
        ConnectionOptions.newBuilder().setUri(omniUri + ";password=my&pass#123").build();
    assertEquals(omniUri + ";password=REDACTED", passwordWithSpecialCharsOptions.getUri());
    assertEquals(
        new SpannerOmniCredentials(
            "test-user",
            SpannerOmniCredentials.convertToSecretBytes("my&pass#123".toCharArray()),
            "http://localhost:9010"),
        passwordWithSpecialCharsOptions.getCredentials());

    ConnectionOptions programmaticPasswordOptions =
        ConnectionOptions.newBuilder()
            .setUri(omniUri)
            .setConnectionPropertyValue(
                ConnectionProperties.PASSWORD, "secret;password=123&oauthToken=literal")
            .build();
    assertEquals(omniUri, programmaticPasswordOptions.getUri());
    assertEquals(
        new SpannerOmniCredentials(
            "test-user",
            SpannerOmniCredentials.convertToSecretBytes(
                "secret;password=123&oauthToken=literal".toCharArray()),
            "http://localhost:9010"),
        programmaticPasswordOptions.getCredentials());

    ConnectionOptions programmaticOAuthOptions =
        ConnectionOptions.newBuilder().setUri(baseUri).setOAuthToken("tok&password=123").build();
    assertEquals(
        "tok&password=123",
        ((GoogleCredentials) programmaticOAuthOptions.getCredentials())
            .getAccessToken()
            .getTokenValue());

    // Duplicate non-sensitive properties without mis-delimited properties preserve first-occurrence
    // precedence.
    ConnectionOptions duplicateNonSecretOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?autocommit=true;autocommit=notabool")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertTrue(duplicateNonSecretOptions.isAutocommit());

    // Values without a '&'/'#' delimiter before a known '<key>=' assignment remain accepted.
    ConnectionOptions validHashAndEqualsOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?userAgent=app#readonly;databaseRole=readonly=true")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertEquals("app#readonly", validHashAndEqualsOptions.getUserAgent());
    assertEquals("readonly=true", validHashAndEqualsOptions.getDatabaseRole());
  }

  @Test
  public void testMalformedAndNonAsciiUnknownPropertyNames() {
    String baseUri =
        "cloudspanner:/projects/test-project/instances/test-instance/databases/test-db";

    // Unicode Kelvin sign (U+212A) does not alias ASCII 'k' for property lookup or authentication.
    assertThrows(
        IllegalArgumentException.class,
        () -> ConnectionOptions.newBuilder().setUri(baseUri + "?oauthTo\u212Aen=secret-kelvin"));
    ConnectionOptions lenientKelvinOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?lenient=true;oauthTo\u212Aen=secret-kelvin")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertSame(NoCredentials.getInstance(), lenientKelvinOptions.getCredentials());

    // Whitespace-padded unknown non-property keys under lenient=true are still accepted with a
    // warning rather than rejected.
    ConnectionOptions lenientPaddedUnknownOptions =
        ConnectionOptions.newBuilder()
            .setUri(baseUri + "?lenient=true; unknown =val")
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertNotNull(lenientPaddedUnknownOptions.getWarnings());
    assertTrue(
        lenientPaddedUnknownOptions.getWarnings(),
        lenientPaddedUnknownOptions.getWarnings().contains("<malformed property>"));

    // Unknown property names with internal whitespace or ISO control characters are masked as
    // <malformed property>.
    for (String badUnknownKey : new String[] {"my prop", "bad\u001Bkey", "bad\u0085key"}) {
      IllegalArgumentException badKeyException =
          assertThrows(
              IllegalArgumentException.class,
              () -> ConnectionOptions.newBuilder().setUri(baseUri + "?" + badUnknownKey + "=val"));
      assertTrue(
          badKeyException.getMessage(),
          badKeyException.getMessage().contains("<malformed property>"));
      assertFalse(
          badKeyException.getMessage(), badKeyException.getMessage().contains(badUnknownKey));
    }
  }
}

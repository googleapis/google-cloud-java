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

package com.google.cloud.datastore;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.api.gax.grpc.ChannelPoolSettings;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.api.gax.rpc.TransportChannel;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.TransportOptions;
import com.google.cloud.datastore.spi.DatastoreRpcFactory;
import com.google.cloud.datastore.spi.v1.DatastoreRpc;
import com.google.cloud.datastore.v1.DatastoreSettings;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.collect.ImmutableList;
import com.google.datastore.v1.client.DatastoreFactory;
import java.util.Arrays;
import org.easymock.EasyMock;
import org.junit.Before;
import org.junit.Test;

public class DatastoreOptionsTest {

  private static final String PROJECT_ID = "project-id";
  private static final String DATABASE_ID = "database-id";
  private static final int PORT = 8080;
  private static final int DEFAULT_MAX_CHANNEL_COUNT = 200;
  private DatastoreRpcFactory datastoreRpcFactory;
  private DatastoreRpc datastoreRpc;
  private DatastoreOptions.Builder options;

  @Before
  public void setUp() {
    datastoreRpcFactory = EasyMock.createMock(DatastoreRpcFactory.class);
    datastoreRpc = EasyMock.createMock(DatastoreRpc.class);
    options =
        DatastoreOptions.newBuilder()
            .setServiceRpcFactory(datastoreRpcFactory)
            .setProjectId(PROJECT_ID)
            .setDatabaseId(DATABASE_ID)
            .setCredentials(NoCredentials.getInstance())
            .setHost("http://localhost:" + PORT);

    EasyMock.expect(datastoreRpcFactory.create(EasyMock.anyObject(DatastoreOptions.class)))
        .andReturn(datastoreRpc)
        .anyTimes();
    EasyMock.replay(datastoreRpcFactory, datastoreRpc);
  }

  @Test
  public void testProjectId() {
    assertEquals(PROJECT_ID, options.build().getProjectId());
  }

  @Test
  public void testDatabaseId() {
    assertEquals(DATABASE_ID, options.build().getDatabaseId());
  }

  @Test
  public void testHost() {
    assertEquals("http://localhost:" + PORT, options.build().getHost());
  }

  @Test
  public void testOpenTelemetryOptionsDefault() {
    DatastoreOpenTelemetryOptions o1 = DatastoreOpenTelemetryOptions.newBuilder().build();
    assertFalse(o1.isMetricsEnabled());
    assertFalse(o1.isTracingEnabled());
    assertFalse(o1.isEnabled());
  }

  @Test
  public void testOpenTelemetryOptionsEnabled() {
    options.setOpenTelemetryOptions(
        DatastoreOpenTelemetryOptions.newBuilder()
            .setTracingEnabled(true)
            .setMetricsEnabled(true)
            .build());
    assertTrue(options.build().getOpenTelemetryOptions().isEnabled());
    assertTrue(options.build().getOpenTelemetryOptions().isTracingEnabled());
    assertTrue(options.build().getOpenTelemetryOptions().isMetricsEnabled());
  }

  @Test
  public void testOpenTelemetryOptionsDisabled() {
    options.setOpenTelemetryOptions(
        DatastoreOpenTelemetryOptions.newBuilder()
            .setTracingEnabled(false)
            .setMetricsEnabled(false)
            .build());
    assertFalse(options.build().getOpenTelemetryOptions().isEnabled());
    assertFalse(options.build().getOpenTelemetryOptions().isTracingEnabled());
    assertFalse(options.build().getOpenTelemetryOptions().isMetricsEnabled());
  }

  @Test
  public void testOpenTelemetryTracingEnabled() {
    DatastoreOpenTelemetryOptions o1 =
        DatastoreOpenTelemetryOptions.newBuilder().setTracingEnabled(false).build();
    assertFalse(o1.isTracingEnabled());
    assertFalse(o1.isEnabled());

    DatastoreOpenTelemetryOptions o2 =
        DatastoreOpenTelemetryOptions.newBuilder().setTracingEnabled(true).build();
    assertTrue(o2.isTracingEnabled());
    assertTrue(o2.isEnabled());
  }

  @Test
  public void testOpenTelemetryMetricsEnabled() {
    DatastoreOpenTelemetryOptions o1 =
        DatastoreOpenTelemetryOptions.newBuilder().setMetricsEnabled(false).build();
    assertFalse(o1.isMetricsEnabled());
    assertFalse(o1.isEnabled());

    DatastoreOpenTelemetryOptions o2 =
        DatastoreOpenTelemetryOptions.newBuilder().setMetricsEnabled(true).build();
    assertTrue(o2.isMetricsEnabled());
    assertTrue(o2.isEnabled());
  }

  @Test
  public void testTelemetrySignalsMixedEnabled() {
    DatastoreOpenTelemetryOptions o1 =
        DatastoreOpenTelemetryOptions.newBuilder()
            .setTracingEnabled(true)
            .setMetricsEnabled(false)
            .build();
    assertTrue(o1.isTracingEnabled());
    assertFalse(o1.isMetricsEnabled());
    assertTrue(o1.isEnabled());

    DatastoreOpenTelemetryOptions o2 =
        DatastoreOpenTelemetryOptions.newBuilder()
            .setTracingEnabled(false)
            .setMetricsEnabled(true)
            .build();
    assertFalse(o2.isTracingEnabled());
    assertTrue(o2.isMetricsEnabled());
    assertTrue(o2.isEnabled());
  }

  @Test
  public void testOpenTelemetryMetricsAndCloudMonitoringMixed() {
    DatastoreOpenTelemetryOptions o1 =
        DatastoreOpenTelemetryOptions.newBuilder()
            .setMetricsEnabled(true)
            .setExportBuiltinMetricsToGoogleCloudMonitoring(false)
            .build();
    assertTrue(o1.isMetricsEnabled());
    assertFalse(o1.isExportBuiltinMetricsToGoogleCloudMonitoring());
    assertTrue(o1.isEnabled());

    DatastoreOpenTelemetryOptions o2 =
        DatastoreOpenTelemetryOptions.newBuilder()
            .setMetricsEnabled(false)
            .setExportBuiltinMetricsToGoogleCloudMonitoring(true)
            .build();
    assertFalse(o2.isMetricsEnabled());
    assertTrue(o2.isExportBuiltinMetricsToGoogleCloudMonitoring());
    assertFalse(o2.isEnabled());
  }

  @Test
  public void testOpenTelemetryOptionsDefaultInstance() {
    DatastoreOpenTelemetryOptions telemetryOptions =
        DatastoreOpenTelemetryOptions.newBuilder().build();
    assertThat(telemetryOptions.getOpenTelemetry())
        .isSameInstanceAs(io.opentelemetry.api.OpenTelemetry.noop());
  }

  @Test
  public void testOpenTelemetryOptionsSetNullThrowsNPE() {
    try {
      DatastoreOpenTelemetryOptions.newBuilder().setOpenTelemetry(null);
      fail("Expected NullPointerException");
    } catch (NullPointerException e) {
      assertThat(e.getMessage()).isEqualTo("OpenTelemetry instance cannot be null");
    }
  }

  @Test
  public void testNamespace() {
    assertTrue(options.build().getNamespace().isEmpty());
    assertEquals("ns1", options.setNamespace("ns1").build().getNamespace());
  }

  @Test
  public void testRequestTags() {
    assertTrue(options.build().getRequestTags().isEmpty());
    assertThat(options.setRequestTags(Arrays.asList("tag1", "tag2")).build().getRequestTags())
        .containsExactly("tag1", "tag2")
        .inOrder();
    assertThat(options.setRequestTags(ImmutableList.of("tag3")).build().getRequestTags())
        .containsExactly("tag3");
    assertThat(options.setRequestTags(Arrays.asList("tag4")).build().getRequestTags())
        .containsExactly("tag4");
  }

  @Test
  public void testDatastore() {
    assertSame(datastoreRpc, options.build().getRpc());
  }

  @Test
  public void testGrpcDefaultChannelConfigurations() {
    DatastoreOptions datastoreOptions =
        DatastoreOptions.newBuilder()
            .setServiceRpcFactory(datastoreRpcFactory)
            .setProjectId(PROJECT_ID)
            .setDatabaseId(DATABASE_ID)
            .setCredentials(NoCredentials.getInstance())
            .setHost("http://localhost:" + PORT)
            .build();
    ChannelPoolSettings channelPoolSettings =
        ((InstantiatingGrpcChannelProvider) datastoreOptions.getTransportChannelProvider())
            .getChannelPoolSettings();
    assertEquals(DatastoreOptions.INIT_CHANNEL_COUNT, channelPoolSettings.getInitialChannelCount());
    assertEquals(DatastoreOptions.MIN_CHANNEL_COUNT, channelPoolSettings.getMinChannelCount());
    assertEquals(DEFAULT_MAX_CHANNEL_COUNT, channelPoolSettings.getMaxChannelCount());
    assertEquals(
        DatastoreOptions.CHANNEL_POOL_MIN_RPCS_PER_CHANNEL,
        channelPoolSettings.getMinRpcsPerChannel());
    assertEquals(
        DatastoreOptions.CHANNEL_POOL_MAX_RPCS_PER_CHANNEL,
        channelPoolSettings.getMaxRpcsPerChannel());
  }

  @Test
  public void testCustomChannelAndCredentials() {
    InstantiatingGrpcChannelProvider channelProvider =
        DatastoreSettings.defaultGrpcTransportProviderBuilder()
            .setChannelPoolSettings(
                ChannelPoolSettings.builder()
                    .setInitialChannelCount(10)
                    .setMaxChannelCount(20)
                    .build())
            .build();
    DatastoreOptions datastoreOptions =
        DatastoreOptions.newBuilder()
            .setServiceRpcFactory(datastoreRpcFactory)
            .setProjectId(PROJECT_ID)
            .setDatabaseId(DATABASE_ID)
            .setChannelProvider(channelProvider)
            .setCredentials(NoCredentials.getInstance())
            .setHost("http://localhost:" + PORT)
            .build();
    assertEquals(datastoreOptions.getTransportChannelProvider(), channelProvider);
  }

  @Test
  public void testCustomFixedChannelProvider() {
    TransportChannel transportChannel = EasyMock.createMock(TransportChannel.class);
    EasyMock.expect(transportChannel.getTransportName())
        .andReturn(GrpcTransportChannel.getGrpcTransportName())
        .anyTimes();
    EasyMock.replay(transportChannel);
    TransportChannelProvider channelProvider =
        FixedTransportChannelProvider.create(transportChannel);

    DatastoreOptions datastoreOptions =
        DatastoreOptions.newBuilder()
            .setServiceRpcFactory(datastoreRpcFactory)
            .setProjectId(PROJECT_ID)
            .setDatabaseId(DATABASE_ID)
            .setChannelProvider(channelProvider)
            .setCredentials(NoCredentials.getInstance())
            .setHost("http://localhost:" + PORT)
            .build();
    assertEquals(datastoreOptions.getTransportChannelProvider(), channelProvider);
  }

  @Test
  public void testNonGrpcChannelProviderThrows() {
    TransportChannel transportChannel = EasyMock.createMock(TransportChannel.class);
    EasyMock.expect(transportChannel.getTransportName()).andReturn("httpjson").anyTimes();
    EasyMock.replay(transportChannel);
    TransportChannelProvider channelProvider =
        FixedTransportChannelProvider.create(transportChannel);

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                DatastoreOptions.newBuilder()
                    .setProjectId(PROJECT_ID)
                    .setChannelProvider(channelProvider)
                    .build());
    assertTrue(exception.getMessage().contains("Only GRPC channels are allowed for Datastore."));
  }

  @Test
  public void testToBuilderWithHttpTransportOptions() {
    DatastoreOptions httpOptions =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .build();
    DatastoreOptions copy = httpOptions.toBuilder().build();
    assertEquals(httpOptions, copy);
  }

  @Test
  public void testTransport() {
    // default grpc transport
    assertThat(options.build().getTransportOptions()).isInstanceOf(GrpcTransportOptions.class);
    DatastoreOptions grpcTransportOptions =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(grpcTransportOptions.getTransportOptions()).isInstanceOf(GrpcTransportOptions.class);
    assertThat(grpcTransportOptions.getTransportChannelProvider())
        .isInstanceOf(InstantiatingGrpcChannelProvider.class);

    // custom http transport
    DatastoreOptions httpTransportOptions =
        DatastoreOptions.newBuilder()
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(httpTransportOptions.getTransportOptions()).isInstanceOf(HttpTransportOptions.class);
  }

  @Test
  public void testHostWithGrpcAndHttp() {
    DatastoreOptions grpcTransportOptions =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(grpcTransportOptions.getHost()).isEqualTo(DatastoreSettings.getDefaultEndpoint());

    String customHost = "http://localhost:" + PORT;
    DatastoreOptions grpcTransportOptionsCustomHost =
        DatastoreOptions.newBuilder()
            .setHost(customHost)
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(grpcTransportOptionsCustomHost.getHost()).isEqualTo(customHost);

    DatastoreOptions httpJsonTransportOptions =
        DatastoreOptions.newBuilder()
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(httpJsonTransportOptions.getHost()).isEqualTo(DatastoreFactory.DEFAULT_HOST);

    DatastoreOptions httpTransportOptionsCustomHost =
        DatastoreOptions.newBuilder()
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .setHost(customHost)
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(httpTransportOptionsCustomHost.getHost()).isEqualTo(customHost);
  }

  @Test
  public void testToBuilder() {
    DatastoreOptions original = options.setNamespace("ns1").build();
    DatastoreOptions copy = original.toBuilder().build();
    assertEquals(original.getProjectId(), copy.getProjectId());
    assertEquals(original.getNamespace(), copy.getNamespace());
    assertEquals(original.getDatabaseId(), copy.getDatabaseId());
    assertEquals(original.getHost(), copy.getHost());
    assertEquals(original.getRetrySettings(), copy.getRetrySettings());
    assertEquals(original.getCredentials(), copy.getCredentials());
    assertEquals(original, copy);
    assertEquals(original.hashCode(), copy.hashCode());

    DatastoreOptions newOptions = options.setDatabaseId("new-database-id").build();
    assertNotEquals(original, newOptions);
    assertNotEquals(original.hashCode(), newOptions.hashCode());
  }

  @Test
  public void builtInMetricsExport_isDisabledByDefault() {
    DatastoreOptions defaultOptions =
        DatastoreOptions.newBuilder().setProjectId(PROJECT_ID).build();
    assertThat(
            defaultOptions
                .getOpenTelemetryOptions()
                .isExportBuiltinMetricsToGoogleCloudMonitoring())
        .isFalse();
  }

  @Test
  public void testGrpcDefaultChannelProviderDefersEndpointToGax() {
    DatastoreOptions defaultOptions =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    InstantiatingGrpcChannelProvider channelProvider =
        (InstantiatingGrpcChannelProvider) defaultOptions.getTransportChannelProvider();
    assertTrue(channelProvider.needsEndpoint());
    assertThat(channelProvider.getEndpoint()).isNull();

    String customHost = "custom-datastore.example.com:443";
    DatastoreOptions customHostOptions =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .setHost(customHost)
            .build();
    InstantiatingGrpcChannelProvider customChannelProvider =
        (InstantiatingGrpcChannelProvider) customHostOptions.getTransportChannelProvider();
    assertFalse(customChannelProvider.needsEndpoint());
    assertEquals(customHost, customChannelProvider.getEndpoint());
  }

  @Test
  public void testToBuilder_grpcToHttpResetsDefaultHost() {
    DatastoreOptions grpcDefault =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .build();
    assertThat(grpcDefault.getHost()).isEqualTo(DatastoreSettings.getDefaultEndpoint());

    DatastoreOptions switchedToHttp =
        grpcDefault.toBuilder()
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .setUniverseDomain("custom.example.com")
            .build();
    assertThat(switchedToHttp.getTransportOptions()).isInstanceOf(HttpTransportOptions.class);
    assertThat(switchedToHttp.getHost()).isEqualTo(DatastoreFactory.DEFAULT_HOST);
    assertThat(switchedToHttp.getTransportChannelProvider()).isNull();
    assertThat(switchedToHttp.getUniverseDomain()).isEqualTo("custom.example.com");
  }

  @Test
  public void testToBuilder_httpToGrpcResetsDefaultHost() {
    DatastoreOptions httpDefault =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .build();
    assertThat(httpDefault.getHost()).isEqualTo(DatastoreFactory.DEFAULT_HOST);

    DatastoreOptions switchedToGrpc =
        httpDefault.toBuilder()
            .setTransportOptions((TransportOptions) GrpcTransportOptions.newBuilder().build())
            .setUniverseDomain("custom.example.com")
            .build();
    assertThat(switchedToGrpc.getTransportOptions()).isInstanceOf(GrpcTransportOptions.class);
    assertThat(switchedToGrpc.getHost()).isEqualTo(DatastoreSettings.getDefaultEndpoint());
    InstantiatingGrpcChannelProvider channelProvider =
        (InstantiatingGrpcChannelProvider) switchedToGrpc.getTransportChannelProvider();
    assertTrue(channelProvider.needsEndpoint());
    assertThat(channelProvider.getEndpoint()).isNull();
  }

  @Test
  public void testToBuilder_customHostPreservedAcrossTransportSwitch() {
    String customHost = "custom-datastore.example.com:443";
    DatastoreOptions grpcCustom =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .setHost(customHost)
            .build();

    DatastoreOptions switchedToHttp =
        grpcCustom.toBuilder()
            .setTransportOptions(HttpTransportOptions.newBuilder().build())
            .build();
    assertThat(switchedToHttp.getHost()).isEqualTo(customHost);
  }

  @Test
  public void testToBuilder_customGrpcHostRebuildsSynthesizedChannelProvider() {
    DatastoreOptions initial =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .setHost("old-datastore.example.com:443")
            .build();
    assertEquals(
        "old-datastore.example.com:443",
        ((InstantiatingGrpcChannelProvider) initial.getTransportChannelProvider()).getEndpoint());

    DatastoreOptions updatedHost =
        initial.toBuilder().setHost("new-datastore.example.com:443").build();
    assertEquals(
        "new-datastore.example.com:443",
        ((InstantiatingGrpcChannelProvider) updatedHost.getTransportChannelProvider())
            .getEndpoint());

    DatastoreOptions clearedToNull =
        initial.toBuilder().setHost(null).setUniverseDomain("custom.example.com").build();
    InstantiatingGrpcChannelProvider clearedNullProvider =
        (InstantiatingGrpcChannelProvider) clearedToNull.getTransportChannelProvider();
    assertTrue(clearedNullProvider.needsEndpoint());
    assertThat(clearedNullProvider.getEndpoint()).isNull();

    DatastoreOptions clearedToDefault =
        initial.toBuilder()
            .setHost(DatastoreSettings.getDefaultEndpoint())
            .setUniverseDomain("custom.example.com")
            .build();
    InstantiatingGrpcChannelProvider clearedDefaultProvider =
        (InstantiatingGrpcChannelProvider) clearedToDefault.getTransportChannelProvider();
    assertTrue(clearedDefaultProvider.needsEndpoint());
    assertThat(clearedDefaultProvider.getEndpoint()).isNull();
  }

  @Test
  public void testToBuilder_explicitChannelProviderPreservedAndClearable() {
    TransportChannel transportChannel = EasyMock.createMock(TransportChannel.class);
    EasyMock.expect(transportChannel.getTransportName())
        .andReturn(GrpcTransportChannel.getGrpcTransportName())
        .anyTimes();
    EasyMock.replay(transportChannel);
    TransportChannelProvider explicitProvider =
        FixedTransportChannelProvider.create(transportChannel);

    DatastoreOptions withExplicit =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(NoCredentials.getInstance())
            .setChannelProvider(explicitProvider)
            .build();

    DatastoreOptions clonedWithHost =
        withExplicit.toBuilder()
            .setHost("new-datastore.example.com:443")
            .setUniverseDomain("custom.example.com")
            .build();
    assertEquals(explicitProvider, clonedWithHost.getTransportChannelProvider());

    DatastoreOptions clearedProvider =
        withExplicit.toBuilder()
            .setChannelProvider(null)
            .setHost("new-datastore.example.com:443")
            .build();
    assertThat(clearedProvider.getTransportChannelProvider())
        .isInstanceOf(InstantiatingGrpcChannelProvider.class);
    assertEquals(
        "new-datastore.example.com:443",
        ((InstantiatingGrpcChannelProvider) clearedProvider.getTransportChannelProvider())
            .getEndpoint());
  }
}

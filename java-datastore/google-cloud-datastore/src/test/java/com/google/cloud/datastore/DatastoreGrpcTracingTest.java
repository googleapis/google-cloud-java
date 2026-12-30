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

package com.google.cloud.datastore;

import static com.google.cloud.datastore.telemetry.TraceUtil.SPAN_NAME_BEGIN_TRANSACTION;
import static com.google.cloud.datastore.telemetry.TraceUtil.SPAN_NAME_LOOKUP;
import static com.google.cloud.datastore.telemetry.TraceUtil.SPAN_NAME_TRANSACTION_COMMIT;
import static com.google.cloud.datastore.telemetry.TraceUtil.SPAN_NAME_TRANSACTION_LOOKUP;
import static com.google.cloud.datastore.telemetry.TraceUtil.SPAN_NAME_TRANSACTION_RUN;
import static com.google.common.truth.Truth.assertThat;
import static org.awaitility.Awaitility.await;

import com.google.api.core.ApiFunction;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.auth.Credentials;
import com.google.cloud.TransportOptions;
import com.google.cloud.datastore.telemetry.EnabledTraceUtil;
import com.google.cloud.datastore.v1.MockDatastore;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.datastore.v1.BeginTransactionResponse;
import com.google.datastore.v1.CommitResponse;
import com.google.datastore.v1.LookupResponse;
import com.google.protobuf.ByteString;
import com.google.testing.junit.testparameterinjector.TestParameter;
import com.google.testing.junit.testparameterinjector.TestParameterInjector;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.OpenTelemetrySdkBuilder;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Hermetic unit tests verifying Datastore gRPC OpenTelemetry tracing and span linkage. */
@RunWith(TestParameterInjector.class)
public class DatastoreGrpcTracingTest {

  private static final String PROJECT_ID = "test-project";
  private static final String GRPC_SERVICE_PREFIX = "google.datastore.v1.Datastore/";
  private static final String GRPC_SPAN_LOOKUP = GRPC_SERVICE_PREFIX + "Lookup";
  private static final String GRPC_SPAN_BEGIN_TRANSACTION =
      GRPC_SERVICE_PREFIX + "BeginTransaction";
  private static final String GRPC_SPAN_COMMIT = GRPC_SERVICE_PREFIX + "Commit";

  @TestParameter boolean useGlobalOpenTelemetrySDK;

  private InMemorySpanExporter inMemorySpanExporter;
  private OpenTelemetrySdk openTelemetrySdk;
  private MockDatastore mockDatastore;
  private String serverName;
  private Server server;
  private ManagedChannel managedChannel;
  private Datastore datastore;

  /** Minimal Credentials stub that avoids triggering emulator mode in {@link DatastoreUtils}. */
  private static final class FakeCredentials extends Credentials {
    @Override
    public String getAuthenticationType() {
      return "Fake";
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) {
      return Collections.emptyMap();
    }

    @Override
    public boolean hasRequestMetadata() {
      return false;
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return true;
    }

    @Override
    public void refresh() {}
  }

  /** Sets up the OpenTelemetry SDK and an in-process mock Datastore gRPC server. */
  @Before
  public void setUp() throws IOException {
    GlobalOpenTelemetry.resetForTest();
    inMemorySpanExporter = InMemorySpanExporter.create();
    OpenTelemetrySdkBuilder sdkBuilder =
        OpenTelemetrySdk.builder()
            .setTracerProvider(
                SdkTracerProvider.builder()
                    .addSpanProcessor(SimpleSpanProcessor.create(inMemorySpanExporter))
                    .setSampler(Sampler.alwaysOn())
                    .build());
    openTelemetrySdk =
        useGlobalOpenTelemetrySDK ? sdkBuilder.buildAndRegisterGlobal() : sdkBuilder.build();

    mockDatastore = new MockDatastore();
    serverName = "datastore-grpc-tracing-test-" + UUID.randomUUID();
    server =
        InProcessServerBuilder.forName(serverName)
            .directExecutor()
            .addService(mockDatastore.getServiceDefinition())
            .build()
            .start();
  }

  /** Shuts down the Datastore client, in-process gRPC channel/server, and OpenTelemetry SDK. */
  @After
  public void tearDown() throws Exception {
    try {
      if (datastore != null) {
        datastore.close();
      }
    } finally {
      if (managedChannel != null) {
        managedChannel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
      }
      if (server != null) {
        server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
      }
      if (openTelemetrySdk != null) {
        openTelemetrySdk.getSdkTracerProvider().shutdown().join(5, TimeUnit.SECONDS);
      }
      GlobalOpenTelemetry.resetForTest();
    }
  }

  /** Returns a tracer from either the global or explicit OpenTelemetry SDK. */
  private Tracer getTestTracer() {
    return useGlobalOpenTelemetrySDK
        ? GlobalOpenTelemetry.getTracer(DatastoreGrpcTracingTest.class.getName())
        : openTelemetrySdk.getTracer(DatastoreGrpcTracingTest.class.getName());
  }

  /** Builds {@link DatastoreOpenTelemetryOptions} for the current test parameterization. */
  private DatastoreOpenTelemetryOptions buildOtelOptions(boolean tracingEnabled) {
    DatastoreOpenTelemetryOptions.Builder builder =
        DatastoreOpenTelemetryOptions.newBuilder().setTracingEnabled(tracingEnabled);
    if (!useGlobalOpenTelemetrySDK) {
      builder.setOpenTelemetry(openTelemetrySdk);
    }
    return builder.build();
  }

  /** Builds default gRPC {@link DatastoreOptions} without a custom channel provider. */
  private DatastoreOptions buildDefaultGrpcOptions(boolean tracingEnabled) {
    return DatastoreOptions.newBuilder()
        .setProjectId(PROJECT_ID)
        .setCredentials(new FakeCredentials())
        .setTransportOptions((TransportOptions) GrpcTransportOptions.newBuilder().build())
        .setOpenTelemetryOptions(buildOtelOptions(tracingEnabled))
        .build();
  }

  /**
   * Creates a gRPC {@link Datastore} client connected to the in-process mock server using the
   * channel configurator wired by {@link DatastoreOptions}.
   */
  @SuppressWarnings("unchecked")
  private Datastore createInProcessGrpcDatastore(boolean tracingEnabled) {
    DatastoreOptions defaultGrpcOptions = buildDefaultGrpcOptions(tracingEnabled);
    InstantiatingGrpcChannelProvider defaultProvider =
        (InstantiatingGrpcChannelProvider) defaultGrpcOptions.getTransportChannelProvider();
    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> channelConfigurator =
        defaultProvider.toBuilder().getChannelConfigurator();

    ManagedChannelBuilder<?> channelBuilder =
        InProcessChannelBuilder.forName(serverName).directExecutor().usePlaintext();
    if (channelConfigurator != null) {
      channelBuilder = channelConfigurator.apply(channelBuilder);
    }
    managedChannel = channelBuilder.build();

    DatastoreOptions options =
        DatastoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeCredentials())
            .setTransportOptions((TransportOptions) GrpcTransportOptions.newBuilder().build())
            .setChannelProvider(
                FixedTransportChannelProvider.create(GrpcTransportChannel.create(managedChannel)))
            .setOpenTelemetryOptions(buildOtelOptions(tracingEnabled))
            .build();
    return options.getService();
  }

  /** Waits until at least {@code expectedCount} spans are exported and indexes them by name. */
  private Map<String, SpanData> awaitSpansByName(int expectedCount) {
    await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () -> {
              openTelemetrySdk.getSdkTracerProvider().forceFlush().join(1, TimeUnit.SECONDS);
              return inMemorySpanExporter.getFinishedSpanItems().size() >= expectedCount;
            });
    List<SpanData> spans = inMemorySpanExporter.getFinishedSpanItems();
    assertThat(spans).hasSize(expectedCount);
    Map<String, SpanData> spansByName = new HashMap<>();
    for (SpanData span : spans) {
      spansByName.put(span.getName(), span);
    }
    return spansByName;
  }

  /** Asserts that {@code child} is a direct child of {@code parent} in the same trace. */
  private static void assertParentChild(SpanData parent, SpanData child) {
    assertThat(parent).isNotNull();
    assertThat(child).isNotNull();
    assertThat(child.getTraceId()).isEqualTo(parent.getTraceId());
    assertThat(child.getParentSpanId()).isEqualTo(parent.getSpanId());
  }

  /**
   * Verifies that gRPC {@link DatastoreOptions} attaches the OTel channel configurator only when
   * enabled.
   */
  @Test
  public void grpcTransportWiresOpenTelemetryChannelConfigurator() {
    DatastoreOptions enabledOptions = buildDefaultGrpcOptions(/* tracingEnabled= */ true);
    assertThat(enabledOptions.getTransportChannelProvider())
        .isInstanceOf(InstantiatingGrpcChannelProvider.class);
    InstantiatingGrpcChannelProvider enabledProvider =
        (InstantiatingGrpcChannelProvider) enabledOptions.getTransportChannelProvider();
    assertThat(enabledProvider.toBuilder().getChannelConfigurator())
        .isInstanceOf(EnabledTraceUtil.OpenTelemetryGrpcChannelConfigurator.class);

    DatastoreOptions disabledOptions = buildDefaultGrpcOptions(/* tracingEnabled= */ false);
    assertThat(disabledOptions.getTransportChannelProvider())
        .isInstanceOf(InstantiatingGrpcChannelProvider.class);
    InstantiatingGrpcChannelProvider disabledProvider =
        (InstantiatingGrpcChannelProvider) disabledOptions.getTransportChannelProvider();
    assertThat(disabledProvider.toBuilder().getChannelConfigurator()).isNull();
  }

  /**
   * Verifies that a gRPC lookup emits a gRPC child span linked under Lookup and the caller root
   * span.
   */
  @Test
  public void grpcLookupEmitsChildSpanLinkedToCallerAndDatastoreSpan() {
    datastore = createInProcessGrpcDatastore(/* tracingEnabled= */ true);
    mockDatastore.addResponse(LookupResponse.getDefaultInstance());

    Key key = datastore.newKeyFactory().setKind("kind1").newKey("key1");
    String callerRootSpanName = "caller-root-grpc-lookup";
    Span callerRootSpan = getTestTracer().spanBuilder(callerRootSpanName).startSpan();
    try (Scope ignored = callerRootSpan.makeCurrent()) {
      assertThat(datastore.get(key)).isNull();
    } finally {
      callerRootSpan.end();
    }

    Map<String, SpanData> spans = awaitSpansByName(3);
    SpanData callerSpan = spans.get(callerRootSpanName);
    SpanData lookupSpan = spans.get(SPAN_NAME_LOOKUP);
    SpanData grpcLookupSpan = spans.get(GRPC_SPAN_LOOKUP);

    assertParentChild(callerSpan, lookupSpan);
    assertParentChild(lookupSpan, grpcLookupSpan);
  }

  /**
   * Verifies that gRPC transaction RPCs emit gRPC child spans linked under the transaction
   * hierarchy.
   */
  @Test
  public void grpcTransactionEmitsChildSpansLinkedToCallerAndTransactionSpans() {
    datastore = createInProcessGrpcDatastore(/* tracingEnabled= */ true);
    mockDatastore.addResponse(
        BeginTransactionResponse.newBuilder()
            .setTransaction(ByteString.copyFromUtf8("tx-1"))
            .build());
    mockDatastore.addResponse(LookupResponse.getDefaultInstance());
    mockDatastore.addResponse(CommitResponse.getDefaultInstance());

    Key key = datastore.newKeyFactory().setKind("kind1").newKey("key1");
    String callerRootSpanName = "caller-root-grpc-transaction";
    Span callerRootSpan = getTestTracer().spanBuilder(callerRootSpanName).startSpan();
    try (Scope ignored = callerRootSpan.makeCurrent()) {
      datastore.runInTransaction(
          transaction -> {
            assertThat(transaction.get(key)).isNull();
            return null;
          });
    } finally {
      callerRootSpan.end();
    }

    Map<String, SpanData> spans = awaitSpansByName(8);
    SpanData callerSpan = spans.get(callerRootSpanName);
    SpanData txRunSpan = spans.get(SPAN_NAME_TRANSACTION_RUN);
    SpanData txBeginSpan = spans.get(SPAN_NAME_BEGIN_TRANSACTION);
    SpanData txLookupSpan = spans.get(SPAN_NAME_TRANSACTION_LOOKUP);
    SpanData txCommitSpan = spans.get(SPAN_NAME_TRANSACTION_COMMIT);
    SpanData grpcBeginSpan = spans.get(GRPC_SPAN_BEGIN_TRANSACTION);
    SpanData grpcLookupSpan = spans.get(GRPC_SPAN_LOOKUP);
    SpanData grpcCommitSpan = spans.get(GRPC_SPAN_COMMIT);

    assertParentChild(callerSpan, txRunSpan);
    assertParentChild(txRunSpan, txBeginSpan);
    assertParentChild(txRunSpan, txLookupSpan);
    assertParentChild(txRunSpan, txCommitSpan);
    assertParentChild(txBeginSpan, grpcBeginSpan);
    assertParentChild(txLookupSpan, grpcLookupSpan);
    assertParentChild(txCommitSpan, grpcCommitSpan);
  }

  /** Verifies that no Datastore or gRPC spans are emitted when tracing is disabled. */
  @Test
  public void grpcTracingDisabledEmitsNoSpans() {
    datastore = createInProcessGrpcDatastore(/* tracingEnabled= */ false);
    mockDatastore.addResponse(LookupResponse.getDefaultInstance());

    Key key = datastore.newKeyFactory().setKind("kind1").newKey("key1");
    assertThat(datastore.get(key)).isNull();

    openTelemetrySdk.getSdkTracerProvider().forceFlush().join(1, TimeUnit.SECONDS);
    assertThat(inMemorySpanExporter.getFinishedSpanItems()).isEmpty();
  }
}

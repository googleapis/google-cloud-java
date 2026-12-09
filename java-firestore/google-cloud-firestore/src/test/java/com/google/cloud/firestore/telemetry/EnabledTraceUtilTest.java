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
package com.google.cloud.firestore.telemetry;

import static com.google.common.truth.Truth.assertThat;

import com.google.cloud.firestore.FirestoreOpenTelemetryOptions;
import com.google.cloud.firestore.FirestoreOptions;
import io.grpc.CallOptions;
import io.grpc.ClientCall;
import io.grpc.ManagedChannel;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerServiceDefinition;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.TracerProvider;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.EventData;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;

public class EnabledTraceUtilTest {
  @Before
  public void setUp() {
    GlobalOpenTelemetry.resetForTest();
  }

  EnabledTraceUtil defaultEnabledTraceUtil() {
    return new EnabledTraceUtil(FirestoreOptions.getDefaultInstance());
  }

  FirestoreOptions.Builder getBaseOptions() {
    return FirestoreOptions.newBuilder().setProjectId("test-project").setDatabaseId("(default)");
  }

  @Test
  public void usesOpenTelemetryFromOptions() {
    OpenTelemetrySdk myOpenTelemetrySdk = OpenTelemetrySdk.builder().build();
    FirestoreOptions firestoreOptions =
        getBaseOptions()
            .setOpenTelemetryOptions(
                FirestoreOpenTelemetryOptions.newBuilder()
                    .setOpenTelemetry(myOpenTelemetrySdk)
                    .build())
            .build();
    EnabledTraceUtil traceUtil = new EnabledTraceUtil(firestoreOptions);
    assertThat(traceUtil.getOpenTelemetry()).isSameInstanceAs(myOpenTelemetrySdk);
  }

  @Test
  public void usesGlobalOpenTelemetryIfOpenTelemetryInstanceNotProvided() {
    OpenTelemetrySdk.builder().buildAndRegisterGlobal();
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    assertThat(traceUtil.getOpenTelemetry()).isSameInstanceAs(GlobalOpenTelemetry.get());
  }

  @Test
  public void usesOpenTelemetryFromOptionsEvenIfGlobalOpenTelemetryExists() {
    // Register a GlobalOpenTelemetry.
    OpenTelemetrySdk.builder().buildAndRegisterGlobal();

    // Pass in a *different* OpenTelemetry instance to Firestore to use.
    OpenTelemetrySdk myOpenTelemetrySdk = OpenTelemetrySdk.builder().build();
    FirestoreOptions firestoreOptions =
        getBaseOptions()
            .setOpenTelemetryOptions(
                FirestoreOpenTelemetryOptions.newBuilder()
                    .setOpenTelemetry(myOpenTelemetrySdk)
                    .build())
            .build();
    EnabledTraceUtil traceUtil = new EnabledTraceUtil(firestoreOptions);

    // Assert Firestore uses the custom one, not the global one.
    assertThat(traceUtil.getOpenTelemetry()).isSameInstanceAs(myOpenTelemetrySdk);
    assertThat(traceUtil.getOpenTelemetry()).isNotSameInstanceAs(GlobalOpenTelemetry.get());
  }

  @Test
  public void defaultOptionsDoesNotRegisterGrpcChannelConfigurator() {
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    assertThat(traceUtil.getOpenTelemetry().getTracerProvider())
        .isSameInstanceAs(TracerProvider.noop());
    assertThat(traceUtil.getChannelConfigurator()).isNull();
  }

  @Test
  public void globalOpenTelemetryRegistersGrpcChannelConfigurator() {
    OpenTelemetrySdk.builder().buildAndRegisterGlobal();
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    assertThat(traceUtil.getChannelConfigurator()).isNotNull();
  }

  @Test
  public void openTelemetryInstanceRegistersGrpcChannelConfigurator() {
    OpenTelemetrySdk myOpenTelemetrySdk = OpenTelemetrySdk.builder().build();
    FirestoreOptions firestoreOptions =
        getBaseOptions()
            .setOpenTelemetryOptions(
                FirestoreOpenTelemetryOptions.newBuilder()
                    .setOpenTelemetry(myOpenTelemetrySdk)
                    .build())
            .build();
    EnabledTraceUtil traceUtil = new EnabledTraceUtil(firestoreOptions);
    assertThat(traceUtil.getChannelConfigurator()).isNotNull();
  }

  @Test
  public void usesEnabledContext() {
    assertThat(defaultEnabledTraceUtil().currentContext() instanceof EnabledTraceUtil.Context)
        .isTrue();
  }

  @Test
  public void usesEnabledSpan() {
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    assertThat(traceUtil.currentSpan() instanceof EnabledTraceUtil.Span).isTrue();
    assertThat(traceUtil.startSpan("foo") instanceof EnabledTraceUtil.Span).isTrue();
    assertThat(
            traceUtil.startSpan("foo", traceUtil.currentContext()) instanceof EnabledTraceUtil.Span)
        .isTrue();
  }

  @Test
  public void usesEnabledScope() {
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    assertThat(traceUtil.currentContext().makeCurrent() instanceof EnabledTraceUtil.Scope).isTrue();
    assertThat(traceUtil.currentSpan().makeCurrent() instanceof EnabledTraceUtil.Scope).isTrue();
  }

  @Test
  public void durationString() {
    EnabledTraceUtil traceUtil = defaultEnabledTraceUtil();
    Duration duration = Duration.ofSeconds(2, 9);
    assertThat(traceUtil.durationString(duration)).isEqualTo("2.000000009s");

    duration = Duration.ofSeconds(3, 98);
    assertThat(traceUtil.durationString(duration)).isEqualTo("3.000000098s");

    duration = Duration.ofSeconds(4, 987);
    assertThat(traceUtil.durationString(duration)).isEqualTo("4.000000987s");

    duration = Duration.ofSeconds(5, 9876);
    assertThat(traceUtil.durationString(duration)).isEqualTo("5.000009876s");

    duration = Duration.ofSeconds(6, 98765);
    assertThat(traceUtil.durationString(duration)).isEqualTo("6.000098765s");

    duration = Duration.ofSeconds(7, 987654);
    assertThat(traceUtil.durationString(duration)).isEqualTo("7.000987654s");

    duration = Duration.ofSeconds(8, 9876543);
    assertThat(traceUtil.durationString(duration)).isEqualTo("8.009876543s");

    duration = Duration.ofSeconds(9, 98765432);
    assertThat(traceUtil.durationString(duration)).isEqualTo("9.098765432s");

    duration = Duration.ofSeconds(10, 987654321);
    assertThat(traceUtil.durationString(duration)).isEqualTo("10.987654321s");

    duration = Duration.ofSeconds(1, 0);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.0s");

    duration = Duration.ofSeconds(1, 1);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.000000001s");

    duration = Duration.ofSeconds(1, 10);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.00000001s");

    duration = Duration.ofSeconds(1, 100);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.0000001s");

    duration = Duration.ofSeconds(1, 1_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.000001s");

    duration = Duration.ofSeconds(1, 10_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.00001s");

    duration = Duration.ofSeconds(1, 100_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.0001s");

    duration = Duration.ofSeconds(1, 1_000_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.001s");

    duration = Duration.ofSeconds(1, 10_000_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.01s");

    duration = Duration.ofSeconds(1, 100_000_000);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.1s");

    duration = Duration.ofSeconds(1, 100_000_001);
    assertThat(traceUtil.durationString(duration)).isEqualTo("1.100000001s");
  }

  @Test
  public void grpcChannelConfiguratorPreservesClientSpanInOnMessageWithoutOuterSpan()
      throws Exception {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    EnabledTraceUtil traceUtil = createEnabledTraceUtil(spanExporter);
    MethodDescriptor<String, String> method = batchGetDocumentsMethod();
    List<Boolean> spanValidAfterEachOnMessage = new ArrayList<>();
    String serverName = InProcessServerBuilder.generateName();
    Server server =
        startInProcessStreamingServer(
            serverName,
            method,
            serverCall -> {
              serverCall.sendMessage("response-1");
              spanValidAfterEachOnMessage.add(Span.current().getSpanContext().isValid());
              serverCall.sendMessage("response-2");
              spanValidAfterEachOnMessage.add(Span.current().getSpanContext().isValid());
              serverCall.close(Status.OK, new Metadata());
            });
    ManagedChannel channel =
        traceUtil
            .getChannelConfigurator()
            .apply(InProcessChannelBuilder.forName(serverName).directExecutor())
            .build();

    try {
      assertThat(Span.current().getSpanContext().isValid()).isFalse();
      AtomicReference<Status> closedStatus = new AtomicReference<>();
      ClientCall<String, String> call = channel.newCall(method, CallOptions.DEFAULT);
      call.start(
          new ClientCall.Listener<String>() {
            int messageCount = 0;

            @Override
            public void onMessage(String message) {
              messageCount++;
              if (messageCount == 1) {
                traceUtil.currentSpan().addEvent("BatchGetDocuments: First response received");
              } else {
                traceUtil
                    .currentSpan()
                    .addEvent("BatchGetDocuments: Completed with " + messageCount + " responses.");
              }
            }

            @Override
            public void onClose(Status status, Metadata trailers) {
              closedStatus.set(status);
            }
          },
          new Metadata());
      call.request(2);
      call.sendMessage("request");
      call.halfClose();

      assertThat(Span.current().getSpanContext().isValid()).isFalse();
      assertThat(spanValidAfterEachOnMessage).containsExactly(false, false);
      assertThat(closedStatus.get().isOk()).isTrue();
    } finally {
      channel.shutdownNow();
      server.shutdownNow();
    }

    List<SpanData> spans = spanExporter.getFinishedSpanItems();
    assertThat(spans).hasSize(1);
    assertThat(spans.get(0).getName()).isEqualTo("google.firestore.v1.Firestore/BatchGetDocuments");
    List<String> eventNames =
        spans.get(0).getEvents().stream().map(EventData::getName).collect(Collectors.toList());
    assertThat(eventNames)
        .containsAtLeast(
            "BatchGetDocuments: First response received",
            "BatchGetDocuments: Completed with 2 responses.");
  }

  @Test
  public void grpcChannelConfiguratorRestoresOuterSpanAfterOnMessage() throws Exception {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
    EnabledTraceUtil traceUtil = createEnabledTraceUtil(spanExporter);
    MethodDescriptor<String, String> method = batchGetDocumentsMethod();
    List<String> spanIdAfterEachOnMessage = new ArrayList<>();
    String serverName = InProcessServerBuilder.generateName();
    Server server =
        startInProcessStreamingServer(
            serverName,
            method,
            serverCall -> {
              serverCall.sendMessage("response-1");
              spanIdAfterEachOnMessage.add(Span.current().getSpanContext().getSpanId());
              serverCall.sendMessage("response-2");
              spanIdAfterEachOnMessage.add(Span.current().getSpanContext().getSpanId());
            });
    ManagedChannel channel =
        traceUtil
            .getChannelConfigurator()
            .apply(InProcessChannelBuilder.forName(serverName).directExecutor())
            .build();

    TraceUtil.Span outerSpan = traceUtil.startSpan("DocumentReference.Get");
    String outerSpanId;
    try (TraceUtil.Scope ignored = outerSpan.makeCurrent()) {
      outerSpanId = Span.current().getSpanContext().getSpanId();
      AtomicReference<Status> closedStatus = new AtomicReference<>();
      AtomicReference<String> spanIdInOnClose = new AtomicReference<>();
      ClientCall<String, String> call = channel.newCall(method, CallOptions.DEFAULT);
      call.start(
          new ClientCall.Listener<String>() {
            int messageCount = 0;

            @Override
            public void onMessage(String message) {
              messageCount++;
              if (messageCount == 1) {
                traceUtil.currentSpan().addEvent("BatchGetDocuments: First response received");
              } else {
                throw new RuntimeException("simulated onMessage failure");
              }
            }

            @Override
            public void onClose(Status status, Metadata trailers) {
              closedStatus.set(status);
              spanIdInOnClose.set(Span.current().getSpanContext().getSpanId());
            }
          },
          new Metadata());
      call.request(2);
      call.sendMessage("request");
      call.halfClose();

      assertThat(Span.current().getSpanContext().getSpanId()).isEqualTo(outerSpanId);
      assertThat(spanIdAfterEachOnMessage).containsExactly(outerSpanId, outerSpanId);
      assertThat(closedStatus.get().getCode()).isEqualTo(Status.Code.CANCELLED);
      assertThat(closedStatus.get().getCause())
          .hasMessageThat()
          .isEqualTo("simulated onMessage failure");
      assertThat(spanIdInOnClose.get()).isEqualTo(outerSpanId);
    } finally {
      outerSpan.end();
      channel.shutdownNow();
      server.shutdownNow();
    }

    List<SpanData> spans = spanExporter.getFinishedSpanItems();
    assertThat(spans).hasSize(2);
    SpanData grpcSpan =
        spans.stream()
            .filter(s -> s.getName().equals("google.firestore.v1.Firestore/BatchGetDocuments"))
            .findFirst()
            .orElseThrow(AssertionError::new);
    assertThat(grpcSpan.getParentSpanId()).isEqualTo(outerSpanId);
    List<String> eventNames =
        grpcSpan.getEvents().stream().map(EventData::getName).collect(Collectors.toList());
    assertThat(eventNames).contains("BatchGetDocuments: First response received");
  }

  /** Creates an {@link EnabledTraceUtil} backed by the given {@link InMemorySpanExporter}. */
  private EnabledTraceUtil createEnabledTraceUtil(InMemorySpanExporter spanExporter) {
    OpenTelemetrySdk openTelemetrySdk =
        OpenTelemetrySdk.builder()
            .setTracerProvider(
                SdkTracerProvider.builder()
                    .addSpanProcessor(SimpleSpanProcessor.create(spanExporter))
                    .build())
            .build();
    FirestoreOptions firestoreOptions =
        getBaseOptions()
            .setOpenTelemetryOptions(
                FirestoreOpenTelemetryOptions.newBuilder()
                    .setOpenTelemetry(openTelemetrySdk)
                    .build())
            .build();
    return new EnabledTraceUtil(firestoreOptions);
  }

  /** Starts an in-process gRPC server invoking {@code onHalfClose} when the client half-closes. */
  private static Server startInProcessStreamingServer(
      String serverName,
      MethodDescriptor<String, String> method,
      Consumer<ServerCall<String, String>> onHalfClose)
      throws Exception {
    ServerServiceDefinition serviceDefinition =
        ServerServiceDefinition.builder("google.firestore.v1.Firestore")
            .addMethod(
                method,
                (serverCall, headers) -> {
                  serverCall.sendHeaders(new Metadata());
                  serverCall.request(1);
                  return new ServerCall.Listener<String>() {
                    @Override
                    public void onHalfClose() {
                      onHalfClose.accept(serverCall);
                    }
                  };
                })
            .build();
    return InProcessServerBuilder.forName(serverName)
        .directExecutor()
        .addService(serviceDefinition)
        .build()
        .start();
  }

  /** Builds a minimal server-streaming {@link MethodDescriptor} for {@code BatchGetDocuments}. */
  private static MethodDescriptor<String, String> batchGetDocumentsMethod() {
    MethodDescriptor.Marshaller<String> stringMarshaller =
        new MethodDescriptor.Marshaller<String>() {
          @Override
          public InputStream stream(String value) {
            return new ByteArrayInputStream(new byte[0]);
          }

          @Override
          public String parse(InputStream stream) {
            return "";
          }
        };
    return MethodDescriptor.<String, String>newBuilder()
        .setType(MethodDescriptor.MethodType.SERVER_STREAMING)
        .setFullMethodName("google.firestore.v1.Firestore/BatchGetDocuments")
        .setRequestMarshaller(stringMarshaller)
        .setResponseMarshaller(stringMarshaller)
        .build();
  }
}

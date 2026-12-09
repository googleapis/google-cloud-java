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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.cloud.firestore.FirestoreOpenTelemetryOptions;
import com.google.cloud.firestore.FirestoreOptions;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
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
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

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
  public void grpcChannelConfiguratorPreservesClientSpanInOnMessageWithoutOuterSpan() {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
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
    EnabledTraceUtil traceUtil = new EnabledTraceUtil(firestoreOptions);

    ClientInterceptor interceptor = captureChannelInterceptor(traceUtil);
    AtomicReference<ClientCall.Listener<String>> serverListener = new AtomicReference<>();
    Channel fakeChannel = createFakeChannel(serverListener);

    ClientCall<String, String> call =
        interceptor.interceptCall(batchGetDocumentsMethod(), CallOptions.DEFAULT, fakeChannel);
    call.start(
        new ClientCall.Listener<String>() {
          @Override
          public void onMessage(String message) {
            traceUtil.currentSpan().addEvent("BatchGetDocuments: First response received");
          }
        },
        new Metadata());

    serverListener.get().onMessage("response");
    serverListener.get().onClose(Status.OK, new Metadata());

    List<SpanData> spans = spanExporter.getFinishedSpanItems();
    assertThat(spans).hasSize(1);
    assertThat(spans.get(0).getName()).isEqualTo("google.firestore.v1.Firestore/BatchGetDocuments");
    List<String> eventNames =
        spans.get(0).getEvents().stream().map(EventData::getName).collect(Collectors.toList());
    assertThat(eventNames).contains("BatchGetDocuments: First response received");
  }

  @Test
  public void grpcChannelConfiguratorRestoresOuterSpanAfterOnMessage() {
    InMemorySpanExporter spanExporter = InMemorySpanExporter.create();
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
    EnabledTraceUtil traceUtil = new EnabledTraceUtil(firestoreOptions);

    ClientInterceptor interceptor = captureChannelInterceptor(traceUtil);
    AtomicReference<ClientCall.Listener<String>> serverListener = new AtomicReference<>();
    Channel fakeChannel = createFakeChannel(serverListener);

    TraceUtil.Span outerSpan = traceUtil.startSpan("DocumentReference.Get");
    String outerSpanId;
    try (TraceUtil.Scope ignored = outerSpan.makeCurrent()) {
      outerSpanId = Span.current().getSpanContext().getSpanId();
      ClientCall<String, String> call =
          interceptor.interceptCall(batchGetDocumentsMethod(), CallOptions.DEFAULT, fakeChannel);
      call.start(
          new ClientCall.Listener<String>() {
            @Override
            public void onMessage(String message) {
              traceUtil.currentSpan().addEvent("BatchGetDocuments: First response received");
            }
          },
          new Metadata());

      serverListener.get().onMessage("response");
      assertThat(Span.current().getSpanContext().getSpanId()).isEqualTo(outerSpanId);
      serverListener.get().onClose(Status.OK, new Metadata());
    } finally {
      outerSpan.end();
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

  /** Captures the gRPC {@link ClientInterceptor} registered by {@link EnabledTraceUtil}. */
  @SuppressWarnings({"rawtypes", "unchecked"})
  private static ClientInterceptor captureChannelInterceptor(EnabledTraceUtil traceUtil) {
    ManagedChannelBuilder channelBuilder = mock(ManagedChannelBuilder.class);
    when(channelBuilder.intercept(any(ClientInterceptor[].class))).thenReturn(channelBuilder);
    traceUtil.getChannelConfigurator().apply(channelBuilder);
    ArgumentCaptor<ClientInterceptor> captor = ArgumentCaptor.forClass(ClientInterceptor.class);
    verify(channelBuilder).intercept(captor.capture());
    return captor.getValue();
  }

  /** Creates a fake gRPC {@link Channel} that records the listener passed to {@code start}. */
  private static Channel createFakeChannel(
      AtomicReference<ClientCall.Listener<String>> serverListener) {
    return new Channel() {
      @Override
      @SuppressWarnings("unchecked")
      public <RequestT, ResponseT> ClientCall<RequestT, ResponseT> newCall(
          MethodDescriptor<RequestT, ResponseT> methodDescriptor, CallOptions callOptions) {
        return new ClientCall<RequestT, ResponseT>() {
          @Override
          public void start(Listener<ResponseT> responseListener, Metadata headers) {
            serverListener.set((Listener<String>) responseListener);
          }

          @Override
          public void request(int numMessages) {}

          @Override
          public void cancel(String message, Throwable cause) {}

          @Override
          public void halfClose() {}

          @Override
          public void sendMessage(RequestT message) {}
        };
      }

      @Override
      public String authority() {
        return "firestore.googleapis.com:443";
      }
    };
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

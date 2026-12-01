# Observability in Google Cloud Java Client Libraries

This guide explains how to enable and configure observability (tracing, metrics, and structured logging) in Google Cloud Java client libraries using OpenTelemetry and SLF4J.

---

## 1. Overview

Google Cloud Java client libraries built on [GAX (Google API Extensions)](https://github.com/googleapis/google-cloud-java/tree/main/sdk-platform-java/gax-java) provide built-in observability support:

- **Tracing**: Powered by [OpenTelemetry](https://opentelemetry.io/). When enabled, client calls generate spans representing both high-level logical client operations and individual RPC attempts.
- **Metrics**: Powered by OpenTelemetry (`gcp.client.request.duration` and related client signals). When combined with tracing via `CompositeTracerFactory`, metric histogram points attach exemplars referencing the active operation span.
- **Structured Logging**: Client libraries emit structured diagnostic and actionable error logs using [SLF4J](https://www.slf4j.org/) when `GOOGLE_SDK_JAVA_LOGGING=true` is set. When OpenTelemetry tracing is active, logs correlate with the active trace and span IDs.

---

## 2. Distributed Tracing with OpenTelemetry

### 2.1 Dependencies

Add the OpenTelemetry SDK and exporter dependencies to your project (or import `com.google.cloud:libraries-bom` to manage compatible versions).

#### Maven

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.opentelemetry</groupId>
      <artifactId>opentelemetry-bom</artifactId>
      <version>1.44.1</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <!-- OpenTelemetry SDK -->
  <dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
  </dependency>
  <!-- Google Cloud Trace Exporter (optional, for Cloud Trace) -->
  <dependency>
    <groupId>com.google.cloud.opentelemetry</groupId>
    <artifactId>exporter-trace</artifactId>
    <version>0.33.0</version>
  </dependency>
</dependencies>
```

### 2.2 Initializing and Enabling OpenTelemetry Tracing

Tracing is disabled by default (`BaseApiTracerFactory`). To enable OpenTelemetry tracing on a client, initialize an `OpenTelemetrySdk` and register an `OpenTelemetryTracingFactory` on the client's stub settings:

```java
import com.google.api.gax.tracing.OpenTelemetryTracingFactory;
import com.google.cloud.opentelemetry.trace.TraceExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import java.io.IOException;

public static OpenTelemetrySdk initializeOpenTelemetry() throws IOException {
  SdkTracerProvider tracerProvider =
      SdkTracerProvider.builder()
          .addSpanProcessor(
              BatchSpanProcessor.builder(TraceExporter.createWithDefaultConfiguration()).build())
          .build();

  return OpenTelemetrySdk.builder()
      .setTracerProvider(tracerProvider)
      .buildAndRegisterGlobal();
}

// Configure tracing on a generated client
OpenTelemetryTracingFactory tracingFactory = new OpenTelemetryTracingFactory(openTelemetrySdk);
MyServiceSettings.Builder settingsBuilder = MyServiceSettings.newBuilder();
settingsBuilder.getStubSettingsBuilder().setTracerFactory(tracingFactory);
MyServiceSettings settings = settingsBuilder.build();
```

### 2.3 Combining Tracing and Metrics (Exemplar Correlation)

To emit both OpenTelemetry spans and client-level metrics (`gcp.client.request.duration`) with trace exemplars, combine `OpenTelemetryTracingFactory` and `OpenTelemetryMetricsFactory` using `CompositeTracerFactory`:

```java
import com.google.api.gax.tracing.CompositeTracerFactory;
import com.google.api.gax.tracing.OpenTelemetryMetricsFactory;
import com.google.api.gax.tracing.OpenTelemetryTracingFactory;
import java.util.Arrays;

CompositeTracerFactory compositeTracerFactory =
    new CompositeTracerFactory(
        Arrays.asList(
            new OpenTelemetryTracingFactory(openTelemetrySdk),
            new OpenTelemetryMetricsFactory(openTelemetrySdk)));

MyServiceSettings.Builder settingsBuilder = MyServiceSettings.newBuilder();
settingsBuilder.getStubSettingsBuilder().setTracerFactory(compositeTracerFactory);
MyServiceSettings settings = settingsBuilder.build();
```

### 2.4 Span Hierarchy

When tracing is enabled, GAX instruments client calls with a two-level span hierarchy:

1. **Operation Span (`SpanKind.INTERNAL`)**: Represents the logical client call from invocation until the final response or failure, spanning across any retries and parented under the caller's active application span (if present).
1. **Attempt Span (`SpanKind.CLIENT`)**: Represents each individual network RPC attempt (gRPC or HTTP/JSON). When retries occur, each attempt produces its own child span parented under the operation span.

---

## 3. Structured Logging and Trace Correlation

### 3.1 Enabling Structured Logging

GAX structured and actionable error logging is opt-in. Set the `GOOGLE_SDK_JAVA_LOGGING` environment variable to `true` before starting the JVM:

```bash
export GOOGLE_SDK_JAVA_LOGGING=true
```

### 3.2 SLF4J Binding

GAX and Google Cloud Java libraries log through SLF4J. Include an SLF4J implementation such as Logback:

```xml
<dependency>
  <groupId>ch.qos.logback</groupId>
  <artifactId>logback-classic</artifactId>
  <version>1.5.16</version>
</dependency>
```

### 3.3 Correlating Logs with Cloud Trace

Google Cloud Java client libraries support two complementary ways to correlate logs with Cloud Trace:

1. **Automatic Context Extraction in Cloud Logging**: When writing logs via `google-cloud-logging` (including the Google Cloud Logging Logback appender), the library inspects the active thread's OpenTelemetry context (`Span.current()`). When a valid span is active, `trace`, `spanId`, and `traceSampled` are automatically populated on the `LogEntry`.
1. **SLF4J Mapped Diagnostic Context (MDC) Propagation**: To include `trace_id` and `span_id` in formatted log output (such as console or file layouts via `%X{trace_id}`), propagate OpenTelemetry context to SLF4J MDC using either:
   - The [OpenTelemetry Javaagent](https://opentelemetry.io/docs/zero-code/java/agent/), which automatically instruments logging frameworks.
   - The Logback MDC instrumentation dependency:

     ```xml
     <dependency>
       <groupId>io.opentelemetry.instrumentation</groupId>
       <artifactId>opentelemetry-logback-mdc-1.0</artifactId>
       <version>2.10.0-alpha</version>
     </dependency>
     ```

---

## 4. Disabling or Customizing Tracing

Client tracing is disabled by default unless an `OpenTelemetryTracingFactory` is configured. To explicitly disable tracing on a client builder, pass `NoopApiTracerFactory.getInstance()`:

```java
import com.google.api.gax.tracing.NoopApiTracerFactory;

MyServiceSettings.Builder settingsBuilder = MyServiceSettings.newBuilder();
settingsBuilder.getStubSettingsBuilder().setTracerFactory(NoopApiTracerFactory.getInstance());
MyServiceSettings settings = settingsBuilder.build();
```

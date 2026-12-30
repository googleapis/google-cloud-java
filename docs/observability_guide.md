# Observability in Google Cloud Java Client Libraries

This guide explains how to enable and configure observability (tracing, metrics, and structured logging) in Google Cloud Java client libraries using OpenTelemetry and SLF4J.

---

## 1. Overview

Application-level logs can tell you when your code called a Google Cloud client, but not what happened inside the SDK (such as automatic retries, backoff delays, or individual gRPC/HTTP failures). Google Cloud Java client libraries built on [GAX (Google API Extensions)](https://github.com/googleapis/google-cloud-java/tree/main/sdk-platform-java/gax-java) provide built-in observability into each Google Cloud RPC:

- **Tracing**: Powered by [OpenTelemetry](https://opentelemetry.io/). When enabled, each client call produces one outer span for the overall call (spanning all retries, referred to as an *operation*) and a child span for each individual gRPC or HTTP request sent over the wire (each *attempt*). For example, a call that fails once and succeeds on retry produces 1 operation span with 2 child attempt spans.
- **Metrics**: Powered by OpenTelemetry (`gcp.client.request.duration` and related client signals). When combined with tracing via `CompositeTracerFactory`, metric histogram points attach exemplars referencing the active operation span.
- **Structured Logging**: Client libraries emit structured diagnostic and actionable error logs using [SLF4J](https://www.slf4j.org/) when `GOOGLE_SDK_JAVA_LOGGING=true` is set. When OpenTelemetry tracing is active, logs correlate with the active trace and span IDs.

---

## 2. Technical Considerations

Before enabling observability, review the following scope and operational considerations:

- **Library Scope**: This guide applies to GAX-based GAPIC client libraries. Handwritten or veneer libraries (such as Spanner, Bigtable, Storage, Pub/Sub, and Firestore) may provide additional or client-specific OpenTelemetry configuration in their respective READMEs.
- **Performance and Overhead**: Recording spans and metrics adds modest per-RPC CPU and memory overhead. In high-throughput production services, use asynchronous batching (`BatchSpanProcessor`) and [OpenTelemetry Sampling](https://opentelemetry.io/docs/concepts/sampling/) to bound overhead.
- **Sensitive Data**: Traces and logs may contain resource names, URLs, or error messages. Review [OpenTelemetry Handling Sensitive Data](https://opentelemetry.io/docs/security/handling-sensitive-data/) before exporting telemetry.
- **Cost**: Exporting telemetry to Google Cloud backends may incur usage costs beyond free tiers. For cost details, see the [Google Cloud Observability pricing page](https://cloud.google.com/stackdriver/pricing).

---

## 3. Dependency Management

### 3.1 Using `libraries-bom` (Recommended)

If your project imports [`com.google.cloud:libraries-bom`](https://central.sonatype.com/artifact/com.google.cloud/libraries-bom), it already manages a compatible version of `opentelemetry-bom` transitively. You do not need to pin OpenTelemetry artifact versions separately — add `opentelemetry-sdk` and the standard OTLP exporter (`opentelemetry-exporter-otlp`) without `<version>` tags:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>com.google.cloud</groupId>
      <artifactId>libraries-bom</artifactId>
      <version>{{LIBRARIES_BOM_VERSION}}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
  </dependency>
  <dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-exporter-otlp</artifactId>
  </dependency>
</dependencies>
```

### 3.2 Managing OpenTelemetry Directly

If you do not use `libraries-bom`, import [`io.opentelemetry:opentelemetry-bom`](https://central.sonatype.com/artifact/io.opentelemetry/opentelemetry-bom) in `<dependencyManagement>` and replace `{{OTEL_LATEST_VERSION}}` with the latest release from Maven Central:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.opentelemetry</groupId>
      <artifactId>opentelemetry-bom</artifactId>
      <version>{{OTEL_LATEST_VERSION}}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
  </dependency>
  <dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-exporter-otlp</artifactId>
  </dependency>
</dependencies>
```

> [!NOTE]
> We recommend [OTLP (`opentelemetry-exporter-otlp`)](https://opentelemetry.io/docs/specs/otlp/) over legacy vendor-specific exporters (such as `exporter-trace`) because OTLP is the standard OpenTelemetry export protocol supported by Google Cloud's OTLP endpoint and the OpenTelemetry Collector.

---

## 4. Distributed Tracing with OpenTelemetry

### 4.1 Initializing and Enabling Tracing

Tracing is disabled by default (`BaseApiTracerFactory`). To enable OpenTelemetry tracing on a client, initialize an `OpenTelemetrySdk` with an OTLP span exporter and register an `OpenTelemetryTracingFactory` on the client's stub settings:

```java
import com.google.api.gax.tracing.OpenTelemetryTracingFactory;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;

public static OpenTelemetrySdk initializeOpenTelemetryTracing() {
  SdkTracerProvider tracerProvider =
      SdkTracerProvider.builder()
          .addSpanProcessor(
              BatchSpanProcessor.builder(OtlpGrpcSpanExporter.builder().build()).build())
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

### 4.2 Span Hierarchy

When tracing is enabled, GAX instruments client calls with a two-level span hierarchy:

1. **Operation Span (`SpanKind.INTERNAL`)**: Represents the logical client call from invocation until the final response or failure, spanning across any retries and parented under the caller's active application span (if present).
1. **Attempt Span (`SpanKind.CLIENT`)**: Represents each individual network RPC attempt (gRPC or HTTP/JSON). When retries occur, each attempt produces its own child span parented under the operation span.

---

## 5. Metrics with OpenTelemetry

### 5.1 Enabling Metrics

To emit client-level metrics (such as `gcp.client.request.duration`), configure an `SdkMeterProvider` with an OTLP metric exporter and register an `OpenTelemetryMetricsFactory` on the client's stub settings:

```java
import com.google.api.gax.tracing.OpenTelemetryMetricsFactory;
import io.opentelemetry.exporter.otlp.metrics.OtlpGrpcMetricExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;

public static OpenTelemetrySdk initializeOpenTelemetryMetrics() {
  SdkMeterProvider meterProvider =
      SdkMeterProvider.builder()
          .registerMetricReader(
              PeriodicMetricReader.builder(OtlpGrpcMetricExporter.builder().build()).build())
          .build();

  return OpenTelemetrySdk.builder()
      .setMeterProvider(meterProvider)
      .buildAndRegisterGlobal();
}

// Configure metrics on a generated client
OpenTelemetryMetricsFactory metricsFactory = new OpenTelemetryMetricsFactory(openTelemetrySdk);
MyServiceSettings.Builder settingsBuilder = MyServiceSettings.newBuilder();
settingsBuilder.getStubSettingsBuilder().setTracerFactory(metricsFactory);
MyServiceSettings settings = settingsBuilder.build();
```

### 5.2 Combining Tracing and Metrics (Exemplar Correlation)

Metrics provide always-on aggregate signals (such as latency distributions and error rates for dashboards and alerting), while traces provide detailed per-request breakdowns (retries, backoff, and individual wire attempts). Combining both via `CompositeTracerFactory` attaches **trace exemplars** (`trace_id` and `span_id`) to metric histogram buckets, letting you jump directly from a latency spike or error anomaly on a chart into a representative trace for that outlier.

Configure both `SdkTracerProvider` and `SdkMeterProvider` on your `OpenTelemetrySdk` and combine `OpenTelemetryTracingFactory` and `OpenTelemetryMetricsFactory`:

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

---

## 6. Structured Logging and Trace Correlation

### 6.1 Enabling Structured Logging

GAX structured and actionable error logging is opt-in. Set the `GOOGLE_SDK_JAVA_LOGGING` environment variable to `true` before starting the JVM:

```bash
export GOOGLE_SDK_JAVA_LOGGING=true
```

### 6.2 SLF4J Binding

GAX and Google Cloud Java libraries log through SLF4J. Include an SLF4J implementation such as [`ch.qos.logback:logback-classic`](https://central.sonatype.com/artifact/ch.qos.logback/logback-classic):

```xml
<dependency>
  <groupId>ch.qos.logback</groupId>
  <artifactId>logback-classic</artifactId>
  <version>{{LOGBACK_VERSION}}</version>
</dependency>
```

### 6.3 Correlating Logs with Traces

Log correlation works with any OpenTelemetry-compatible trace backend (such as Cloud Trace, Jaeger, or Grafana Tempo) because `trace_id` and `span_id` are read from the standard OpenTelemetry context:

1. **SLF4J Mapped Diagnostic Context (MDC) Propagation (Any Trace Backend)**: To include `trace_id` and `span_id` in formatted log output (such as console or file layouts via `%X{trace_id}`), propagate OpenTelemetry context to SLF4J MDC using either:
   - The [OpenTelemetry Javaagent](https://opentelemetry.io/docs/zero-code/java/agent/), which automatically instruments logging frameworks.
   - The [`opentelemetry-logback-mdc-1.0`](https://central.sonatype.com/artifact/io.opentelemetry.instrumentation/opentelemetry-logback-mdc-1.0) dependency:

     ```xml
     <dependency>
       <groupId>io.opentelemetry.instrumentation</groupId>
       <artifactId>opentelemetry-logback-mdc-1.0</artifactId>
       <version>{{OTEL_INSTRUMENTATION_VERSION}}</version>
     </dependency>
     ```
1. **Automatic Context Extraction in Cloud Logging (Google Cloud)**: When writing logs via `google-cloud-logging` (including the Google Cloud Logging Logback appender), the library automatically inspects the active thread's OpenTelemetry context (`Span.current()`). When a valid span is active, `trace`, `spanId`, and `traceSampled` are populated on the `LogEntry` for correlation with Cloud Trace.

---

## 7. Viewing Telemetry in Google Cloud

To send OTLP telemetry to Google Cloud and inspect it in the Google Cloud Console:

- **Enable APIs and OTLP Ingestion**: Enable the Telemetry API (`telemetry.googleapis.com`) and configure authentication following the [Google Cloud Telemetry (OTLP) API overview](https://cloud.google.com/stackdriver/docs/reference/telemetry/overview) and [OpenTelemetry instrumentation guide](https://cloud.google.com/stackdriver/docs/instrumentation/overview).
- **Cloud Trace**: Inspect operation and per-attempt span waterfalls in [Cloud Trace Explorer](https://cloud.google.com/trace/docs/finding-traces).
- **Cloud Monitoring**: Chart `gcp.client.request.duration` and click through trace exemplars in [Metrics Explorer](https://cloud.google.com/monitoring/charts/metrics-explorer).
- **Cloud Logging**: View structured actionable error logs correlated with trace IDs in [Logs Explorer](https://cloud.google.com/logging/docs/view/logs-explorer-interface).

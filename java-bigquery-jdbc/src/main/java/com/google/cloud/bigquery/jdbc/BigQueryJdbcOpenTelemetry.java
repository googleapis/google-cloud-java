/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import com.google.auth.Credentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.common.annotations.VisibleForTesting;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.baggage.propagation.W3CBaggagePropagator;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporterBuilder;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporterBuilder;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.common.export.ProxyOptions;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SdkTracerProviderBuilder;
import io.opentelemetry.sdk.trace.SpanLimits;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Handler;
import java.util.logging.Logger;

class BigQueryJdbcOpenTelemetry {

  static final String INSTRUMENTATION_SCOPE_NAME = "com.google.cloud.bigquery.jdbc";
  static final String BIGQUERY_NAMESPACE = "com.google.cloud.bigquery";
  public static final String CONNECTION_ID_BAGGAGE_KEY = "jdbc.connection_id";
  public static final String DB_SYSTEM_KEY = "db.system";
  public static final String DB_SYSTEM_VALUE = "bigquery";
  public static final String DB_CONNECTION_ID_KEY = "db.connection_id";
  public static final String DB_APPLICATION_KEY = "db.application";
  public static final String DEFAULT_APPLICATION_NAME = "Google-BigQuery-JDBC-Driver";
  public static final String DB_STATEMENT_KEY = "db.statement";
  public static final String DB_STATEMENT_COUNT_KEY = "db.statement.count";
  public static final String DB_BATCH_STATEMENTS_KEY = "db.batch.statements";

  private static final String OTEL_EXPORTER_OTLP_PROTOCOL_PROPERTY = "otel.exporter.otlp.protocol";
  private static final String OTEL_EXPORTER_OTLP_PROTOCOL_ENV = "OTEL_EXPORTER_OTLP_PROTOCOL";
  static final String PROTOCOL_GRPC = "grpc";
  static final String PROTOCOL_HTTP_PROTOBUF = "http/protobuf";
  private static final String OTLP_GRPC_ENDPOINT_FORMAT =
      "https://" + TelemetryTransportConfig.OTLP_HOST_PREFIX + "%s:443";
  private static final String OTLP_HTTP_ENDPOINT_FORMAT = OTLP_GRPC_ENDPOINT_FORMAT + "/v1/traces";
  private static final int DEFAULT_ATTRIBUTE_LENGTH_LIMIT = 32768;
  private static final long SHUTDOWN_TIMEOUT_SECONDS = 10L;
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryJdbcOpenTelemetry.class.getName());

  private static final class CachedSdk {
    final OpenTelemetrySdk sdk;
    final AtomicInteger refCount = new AtomicInteger(1);

    CachedSdk(OpenTelemetrySdk sdk) {
      this.sdk = sdk;
    }
  }

  private static final ConcurrentHashMap<TelemetrySdkCacheKey, CachedSdk> sdkCache =
      new ConcurrentHashMap<>();

  static class TelemetryConfig {
    final OpenTelemetry openTelemetry;
    final GcpLogWriter gcpLogWriter;
    final boolean useDirectGcpLogging;

    TelemetryConfig(
        OpenTelemetry openTelemetry, GcpLogWriter gcpLogWriter, Boolean useDirectGcpLogging) {
      this.openTelemetry = openTelemetry;
      this.gcpLogWriter = gcpLogWriter;
      this.useDirectGcpLogging = useDirectGcpLogging != null ? useDirectGcpLogging : false;
    }
  }

  private static final ConcurrentHashMap<String, TelemetryConfig> connectionConfigs =
      new ConcurrentHashMap<>();

  private static final AtomicBoolean shutdownHookRegistered = new AtomicBoolean(false);
  private static final AtomicBoolean unrecognizedProtocolWarningLogged = new AtomicBoolean(false);

  private BigQueryJdbcOpenTelemetry() {}

  static {
    ensureGlobalHandlerAttached();
  }

  private static void ensureShutdownHookRegistered() {
    if (!shutdownHookRegistered.compareAndSet(false, true)) {
      return;
    }
    try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.withContext(null)) {
      Runtime.getRuntime()
          .addShutdownHook(
              new Thread(
                  BigQueryJdbcOpenTelemetry::shutdownAllSdks, "bigquery-jdbc-otel-shutdown"));
    } catch (IllegalStateException | SecurityException e) {
      // JVM is already shutting down or runtime policy prohibits shutdown hooks.
      LOG.fine("Unable to register OpenTelemetry shutdown hook: %s", e.getMessage());
    }
  }

  @VisibleForTesting
  static void shutdownAllSdks() {
    try (BigQueryJdbcMdc.MdcCloseable ignored = BigQueryJdbcMdc.withContext(null)) {
      unrecognizedProtocolWarningLogged.set(false);
      long deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(SHUTDOWN_TIMEOUT_SECONDS);
      List<CompletableResultCode> shutdownResults = new ArrayList<>();
      for (TelemetrySdkCacheKey cacheKey : new ArrayList<>(sdkCache.keySet())) {
        CachedSdk removed = sdkCache.remove(cacheKey);
        if (removed != null) {
          shutdownResults.add(removed.sdk.shutdown());
        }
      }

      List<GcpLogWriter> activeWriters = new ArrayList<>();
      for (String connectionId : new ArrayList<>(connectionConfigs.keySet())) {
        TelemetryConfig removed = connectionConfigs.remove(connectionId);
        if (removed != null && removed.gcpLogWriter != null) {
          activeWriters.add(removed.gcpLogWriter);
        }
      }
      if (!activeWriters.isEmpty()) {
        long logBudgetMillis =
            Math.min(
                GcpLogWriter.DEFAULT_FLUSH_TIMEOUT_MILLIS,
                Math.max(0L, TimeUnit.NANOSECONDS.toMillis(deadlineNanos - System.nanoTime())));
        GcpLogWriter.closeAll(activeWriters, logBudgetMillis);
      }

      if (shutdownResults.isEmpty()) {
        return;
      }
      long remainingMillis =
          Math.max(0L, TimeUnit.NANOSECONDS.toMillis(deadlineNanos - System.nanoTime()));
      CompletableResultCode combined =
          CompletableResultCode.ofAll(shutdownResults).join(remainingMillis, TimeUnit.MILLISECONDS);
      if (!combined.isSuccess()) {
        LOG.warning("OpenTelemetry SDK shutdown did not complete cleanly.");
      }
    }
  }

  @VisibleForTesting
  static int getSdkCacheSizeForTest() {
    return sdkCache.size();
  }

  public static synchronized void ensureGlobalHandlerAttached() {
    Logger logger = Logger.getLogger(BIGQUERY_NAMESPACE);
    boolean present = false;
    for (Handler h : logger.getHandlers()) {
      if (h instanceof OpenTelemetryJulHandler) {
        present = true;
        break;
      }
    }
    if (!present) {
      logger.addHandler(new OpenTelemetryJulHandler());
    }
  }

  public static void registerConnection(
      String connectionId,
      OpenTelemetry openTelemetry,
      GcpLogWriter gcpLogWriter,
      Boolean useDirectGcpLogging) {
    connectionConfigs.put(
        connectionId, new TelemetryConfig(openTelemetry, gcpLogWriter, useDirectGcpLogging));
    if (gcpLogWriter != null) {
      ensureShutdownHookRegistered();
    }
  }

  public static void unregisterConnection(String connectionId) {
    TelemetryConfig config = connectionConfigs.remove(connectionId);
    if (config != null && config.gcpLogWriter != null) {
      config.gcpLogWriter.close();
    }
  }

  static void unregisterReapedConnections(
      Collection<String> connectionIds, long flushTimeoutMillis) {
    if (connectionIds == null || connectionIds.isEmpty()) {
      return;
    }
    long boundedTimeoutMillis = Math.max(0L, flushTimeoutMillis);
    long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(boundedTimeoutMillis);
    List<GcpLogWriter> writersToClose = new ArrayList<>();
    List<OpenTelemetrySdk> sdksToShutdown = new ArrayList<>();
    for (String connectionId : connectionIds) {
      TelemetryConfig config = connectionConfigs.remove(connectionId);
      if (config != null) {
        if (config.gcpLogWriter != null) {
          writersToClose.add(config.gcpLogWriter);
        }
        OpenTelemetrySdk evicted = evictSdkIfUnreferenced(config.openTelemetry);
        if (evicted != null) {
          sdksToShutdown.add(evicted);
        }
      }
    }

    List<CompletableResultCode> shutdownResults = new ArrayList<>(sdksToShutdown.size());
    for (OpenTelemetrySdk sdk : sdksToShutdown) {
      try {
        shutdownResults.add(sdk.shutdown());
      } catch (Exception e) {
        LOG.warning("Failed to initiate OpenTelemetry SDK shutdown: %s", e.getMessage());
      }
    }

    GcpLogWriter.closeAll(writersToClose, boundedTimeoutMillis);

    if (boundedTimeoutMillis > 0L && !shutdownResults.isEmpty()) {
      long remainingMillis =
          Math.max(0L, TimeUnit.NANOSECONDS.toMillis(deadlineNanos - System.nanoTime()));
      CompletableResultCode combined =
          CompletableResultCode.ofAll(shutdownResults).join(remainingMillis, TimeUnit.MILLISECONDS);
      if (!combined.isSuccess()) {
        LOG.warning("OpenTelemetry SDK shutdown did not complete cleanly.");
      }
    }
  }

  public static void releaseSdk(OpenTelemetry openTelemetry) {
    OpenTelemetrySdk evicted = evictSdkIfUnreferenced(openTelemetry);
    if (evicted != null) {
      closeSdkQuietly(evicted);
    }
  }

  private static OpenTelemetrySdk evictSdkIfUnreferenced(OpenTelemetry openTelemetry) {
    if (openTelemetry == null || openTelemetry == OpenTelemetry.noop()) {
      return null;
    }

    AtomicBoolean shouldClose = new AtomicBoolean(false);
    for (Map.Entry<TelemetrySdkCacheKey, CachedSdk> entry : sdkCache.entrySet()) {
      if (entry.getValue().sdk == openTelemetry) {
        sdkCache.computeIfPresent(
            entry.getKey(),
            (k, cachedSdk) -> {
              if (cachedSdk.sdk != openTelemetry) {
                return cachedSdk;
              }
              if (cachedSdk.refCount.decrementAndGet() <= 0) {
                shouldClose.set(true);
                return null;
              }
              return cachedSdk;
            });
        break;
      }
    }

    if (shouldClose.get() && openTelemetry instanceof OpenTelemetrySdk) {
      return (OpenTelemetrySdk) openTelemetry;
    }
    return null;
  }

  private static void closeSdkQuietly(OpenTelemetrySdk sdk) {
    try {
      sdk.close();
    } catch (Exception e) {
      // Swallow exceptions so that telemetry shutdown failures (e.g. flush timeouts)
      // do not propagate and disrupt the core BigQueryConnection.close() logic.
      LOG.warning("Failed to close OpenTelemetry SDK: %s", e.getMessage());
    }
  }

  public static TelemetryConfig getConnectionConfig(String connectionId) {
    return connectionConfigs.get(connectionId);
  }

  public static Collection<TelemetryConfig> getRegisteredConfigs() {
    return connectionConfigs.values();
  }

  /**
   * Gates OTLP trace exports and supplies Google auth and user-project headers.
   *
   * <p>For Compute Engine-backed credentials (whose universe validation is deferred from connect
   * time to avoid metadata probes on the connect path), validates the credential universe lazily on
   * the exporter thread before any span payload is sent. On a universe mismatch, transient metadata
   * {@link IOException}, or token-refresh failure, {@link #resolveHeadersForExport()} returns
   * {@code null} so {@link AuthGatingSpanExporter} aborts the batch before invoking the delegate
   * exporter. Universe validation results are memoized once obtained; transient {@link IOException}
   * failures are not latched so subsequent batches can recover.
   */
  private static final class TraceAuthGate implements Supplier<Map<String, String>> {
    private final Credentials credentials;
    private final String projectId;
    private final String targetUniverseDomain;
    private final boolean deferUniverseCheck;
    private volatile Boolean deferredUniverseValid;
    private final AtomicBoolean ioWarningLogged = new AtomicBoolean(false);
    private final ThreadLocal<Map<String, String>> activeBatchHeaders = new ThreadLocal<>();

    private TraceAuthGate(Credentials credentials, String projectId, String targetUniverseDomain) {
      this.credentials = credentials;
      this.projectId = projectId;
      this.targetUniverseDomain = targetUniverseDomain;
      this.deferUniverseCheck = TelemetryTransportConfig.isComputeEngineBacked(credentials);
    }

    Map<String, String> resolveHeadersForExport() {
      if (deferUniverseCheck && !validateDeferredUniverseOnce()) {
        return null;
      }
      try {
        Map<String, List<String>> metadata = credentials.getRequestMetadata();
        Map<String, String> headers = new HashMap<>();
        if (metadata != null) {
          metadata.forEach(
              (headerKey, headerValues) -> {
                if (headerValues != null && !headerValues.isEmpty()) {
                  headers.put(headerKey, headerValues.get(0));
                }
              });
        }
        if (headers.isEmpty()) {
          LOG.warning(
              "Credentials returned no auth headers; skipping OpenTelemetry trace export batch");
          return null;
        }
        if (projectId != null) {
          headers.put("x-goog-user-project", projectId);
          headers.put("x-goog-request-params", "project=" + projectId);
          headers.put("x-goog-request-reason", "bigquery-jdbc");
        }
        return headers;
      } catch (Exception e) {
        // Abort batch export cleanly without sending span payloads or disrupting JDBC execution.
        LOG.warning(e, "Failed to get auth headers; skipping OpenTelemetry trace export batch");
        return null;
      }
    }

    void setActiveBatchHeaders(Map<String, String> headers) {
      activeBatchHeaders.set(headers);
    }

    void clearActiveBatchHeaders() {
      activeBatchHeaders.remove();
    }

    @Override
    public Map<String, String> get() {
      Map<String, String> precomputed = activeBatchHeaders.get();
      if (precomputed != null) {
        return precomputed;
      }
      Map<String, String> resolved = resolveHeadersForExport();
      if (resolved == null) {
        throw new BigQueryJdbcRuntimeException(
            "Aborted OpenTelemetry trace export because credentials or universe validation"
                + " failed.");
      }
      return resolved;
    }

    private boolean validateDeferredUniverseOnce() {
      Boolean cached = deferredUniverseValid;
      if (cached != null) {
        return cached;
      }
      synchronized (this) {
        if (deferredUniverseValid != null) {
          return deferredUniverseValid;
        }
        try {
          String resolvedCredentialUniverse =
              TelemetryTransportConfig.resolveCredentialUniverseDomain(credentials);
          if (targetUniverseDomain.equals(resolvedCredentialUniverse)) {
            deferredUniverseValid = Boolean.TRUE;
            return true;
          }
          deferredUniverseValid = Boolean.FALSE;
          LOG.warning(
              "Skipping OpenTelemetry trace export because the configured universe domain (%s)"
                  + " does not match the credential universe domain (%s).",
              targetUniverseDomain, resolvedCredentialUniverse);
          return false;
        } catch (IOException e) {
          if (ioWarningLogged.compareAndSet(false, true)) {
            LOG.warning(
                "Skipping OpenTelemetry trace export because credential universe domain lookup"
                    + " failed (will retry on next export): %s",
                e.getMessage());
          }
          return false;
        }
      }
    }
  }

  /**
   * Delegating {@link SpanExporter} that verifies deferred credential universe matching and auth
   * header availability before invoking the underlying OTLP exporter, preventing unauthenticated or
   * cross-universe span payloads from leaving the JVM.
   */
  private static final class AuthGatingSpanExporter implements SpanExporter {
    private final SpanExporter delegate;
    private final TraceAuthGate authGate;

    private AuthGatingSpanExporter(SpanExporter delegate, TraceAuthGate authGate) {
      this.delegate = delegate;
      this.authGate = authGate;
    }

    @Override
    public CompletableResultCode export(Collection<SpanData> spans) {
      Map<String, String> headers = authGate.resolveHeadersForExport();
      if (headers == null) {
        return CompletableResultCode.ofFailure();
      }
      authGate.setActiveBatchHeaders(headers);
      try {
        return delegate.export(spans);
      } finally {
        authGate.clearActiveBatchHeaders();
      }
    }

    @Override
    public CompletableResultCode flush() {
      return delegate.flush();
    }

    @Override
    public CompletableResultCode shutdown() {
      return delegate.shutdown();
    }

    @Override
    public void close() {
      delegate.close();
    }
  }

  /**
   * Initializes or returns the OpenTelemetry instance for a connection. Prefers {@code
   * customOpenTelemetry} or {@code GlobalOpenTelemetry} when configured; otherwise builds and
   * caches a driver-owned programmatic {@link OpenTelemetrySdk} isolated from ambient {@code
   * OTEL_*} endpoint, header, sampler, and exporter settings.
   */
  static OpenTelemetry getOpenTelemetry(
      boolean useGlobalOpenTelemetry,
      boolean enableGcpTraceExporter,
      boolean enableGcpLogExporter,
      OpenTelemetry customOpenTelemetry,
      TelemetryTransportConfig transportConfig)
      throws BigQueryJdbcException {

    if (customOpenTelemetry != null) {
      return customOpenTelemetry;
    }

    if (useGlobalOpenTelemetry) {
      return GlobalOpenTelemetry.get();
    }

    if (!enableGcpTraceExporter && !enableGcpLogExporter) {
      return OpenTelemetry.noop();
    }

    if (enableGcpTraceExporter && transportConfig.hasProxy() && transportConfig.hasProxyAuth()) {
      throw new BigQueryJdbcException(
          "Built-in GCP OpenTelemetry trace exporter does not support authenticated HTTP proxies"
              + " (ProxyUid/ProxyPwd). Disable enableGcpTraceExporter, set"
              + " useGlobalOpenTelemetry=true, or provide a custom OpenTelemetry instance via"
              + " DataSource.setCustomOpenTelemetry(...).");
    }

    String targetUniverseDomain = null;
    String protocol = null;
    TelemetrySdkCacheKey key;
    if (enableGcpTraceExporter) {
      targetUniverseDomain = transportConfig.targetUniverseDomain();
      protocol = resolveOtlpProtocol(transportConfig.hasProxy());
      key = TelemetrySdkCacheKey.forTrace(targetUniverseDomain, protocol, transportConfig);
    } else {
      key = TelemetrySdkCacheKey.forLogOnly(transportConfig.projectId);
    }

    CachedSdk fastCheck = sdkCache.get(key);
    if (fastCheck != null) {
      CachedSdk result =
          sdkCache.computeIfPresent(
              key,
              (k, cachedSdk) -> {
                cachedSdk.refCount.incrementAndGet();
                return cachedSdk;
              });
      if (result != null) {
        return result.sdk;
      }
    }

    OpenTelemetrySdk newSdk =
        buildOpenTelemetrySdk(
            enableGcpTraceExporter, transportConfig, targetUniverseDomain, protocol);
    ensureShutdownHookRegistered();

    CachedSdk computed =
        sdkCache.compute(
            key,
            (k, existingSdk) -> {
              if (existingSdk != null) {
                existingSdk.refCount.incrementAndGet();
                return existingSdk;
              }
              return new CachedSdk(newSdk);
            });

    if (computed.sdk != newSdk) {
      closeSdkQuietly(newSdk);
    }
    return computed.sdk;
  }

  private static OpenTelemetrySdk buildOpenTelemetrySdk(
      boolean enableGcpTraceExporter,
      TelemetryTransportConfig transportConfig,
      String targetUniverseDomain,
      String protocol)
      throws BigQueryJdbcException {

    Credentials resolvedExporterCredentials = null;
    String effectiveProjectId = transportConfig.projectId;
    if (enableGcpTraceExporter) {
      resolvedExporterCredentials =
          transportConfig.resolveCredentials(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
      effectiveProjectId = transportConfig.resolveProjectId(resolvedExporterCredentials);
    }

    Resource resource = Resource.getDefault();
    if (effectiveProjectId != null) {
      resource =
          resource.merge(Resource.builder().put("gcp.project_id", effectiveProjectId).build());
    }

    SdkTracerProviderBuilder tracerProviderBuilder =
        SdkTracerProvider.builder()
            .setResource(resource)
            .setSpanLimits(
                SpanLimits.builder()
                    .setMaxAttributeValueLength(DEFAULT_ATTRIBUTE_LENGTH_LIMIT)
                    .build());

    if (enableGcpTraceExporter) {
      ProxyOptions proxyOptions =
          transportConfig.hasProxy() ? createProxyOptions(transportConfig.proxyProperties) : null;
      BigQueryJdbcProxyUtility.SslConfig sslConfig =
          transportConfig.hasSslTrustStore() ? createTraceSslConfig(transportConfig) : null;

      SpanExporter spanExporter =
          buildSpanExporter(
              protocol,
              targetUniverseDomain,
              transportConfig.otlpEndpointOverride,
              effectiveProjectId,
              resolvedExporterCredentials,
              proxyOptions,
              sslConfig);
      tracerProviderBuilder.addSpanProcessor(BatchSpanProcessor.builder(spanExporter).build());
    }

    return OpenTelemetrySdk.builder()
        .setTracerProvider(tracerProviderBuilder.build())
        .setPropagators(
            ContextPropagators.create(
                TextMapPropagator.composite(
                    W3CTraceContextPropagator.getInstance(), W3CBaggagePropagator.getInstance())))
        .build();
  }

  private static BigQueryJdbcProxyUtility.SslConfig createTraceSslConfig(
      TelemetryTransportConfig transportConfig) throws BigQueryJdbcException {
    try {
      return BigQueryJdbcProxyUtility.createSslConfig(
          transportConfig.sslTrustStorePath,
          transportConfig.sslTrustStorePassword,
          transportConfig.sslTrustStoreType,
          transportConfig.sslTrustStoreProvider,
          null);
    } catch (BigQueryJdbcRuntimeException e) {
      throw new BigQueryJdbcException(e.getMessage(), e);
    }
  }

  static String resolveOtlpProtocol(boolean hasProxy) {
    return resolveOtlpProtocol(
        hasProxy,
        () -> getSystemPropertySafely(OTEL_EXPORTER_OTLP_PROTOCOL_PROPERTY),
        () -> getEnvSafely(OTEL_EXPORTER_OTLP_PROTOCOL_ENV));
  }

  private static String getSystemPropertySafely(String key) {
    try {
      return System.getProperty(key);
    } catch (SecurityException e) {
      return null;
    }
  }

  private static String getEnvSafely(String key) {
    try {
      return System.getenv(key);
    } catch (SecurityException e) {
      return null;
    }
  }

  @VisibleForTesting
  static String resolveOtlpProtocol(
      boolean hasProxy, Supplier<String> sysPropSupplier, Supplier<String> envSupplier) {
    if (hasProxy) {
      return PROTOCOL_HTTP_PROTOBUF;
    }
    String configuredProtocol = sysPropSupplier.get();
    if (configuredProtocol == null || configuredProtocol.trim().isEmpty()) {
      configuredProtocol = envSupplier.get();
    }
    if (configuredProtocol != null) {
      String trimmed = configuredProtocol.trim();
      if (PROTOCOL_HTTP_PROTOBUF.equalsIgnoreCase(trimmed)) {
        return PROTOCOL_HTTP_PROTOBUF;
      }
      if (!trimmed.isEmpty()
          && !PROTOCOL_GRPC.equalsIgnoreCase(trimmed)
          && unrecognizedProtocolWarningLogged.compareAndSet(false, true)) {
        LOG.warning("Unsupported OTLP protocol '%s'; defaulting to '%s'.", trimmed, PROTOCOL_GRPC);
      }
    }
    return PROTOCOL_GRPC;
  }

  @VisibleForTesting
  static SpanExporter buildSpanExporter(
      String protocol,
      String targetUniverseDomain,
      String endpointOverride,
      String projectId,
      Credentials credentials,
      ProxyOptions proxyOptions,
      BigQueryJdbcProxyUtility.SslConfig sslConfig) {
    TraceAuthGate authGate =
        credentials != null
            ? new TraceAuthGate(credentials, projectId, targetUniverseDomain)
            : null;

    SpanExporter exporter;
    if (PROTOCOL_HTTP_PROTOBUF.equals(protocol)) {
      String endpoint =
          endpointOverride != null
              ? endpointOverride
              : String.format(OTLP_HTTP_ENDPOINT_FORMAT, targetUniverseDomain);
      LOG.fine(
          "Building OpenTelemetry trace exporter: protocol=%s endpoint=%s proxy=%s trustStore=%s",
          protocol, endpoint, proxyOptions != null, sslConfig != null);
      OtlpHttpSpanExporterBuilder httpBuilder =
          OtlpHttpSpanExporter.builder().setEndpoint(endpoint);
      if (authGate != null) {
        httpBuilder.setHeaders(authGate);
      }
      if (proxyOptions != null) {
        httpBuilder.setProxy(proxyOptions);
      }
      if (sslConfig != null) {
        httpBuilder.setSslContext(sslConfig.sslContext, sslConfig.trustManager);
      }
      exporter = httpBuilder.build();
    } else {
      String endpoint =
          endpointOverride != null
              ? endpointOverride
              : String.format(OTLP_GRPC_ENDPOINT_FORMAT, targetUniverseDomain);
      LOG.fine(
          "Building OpenTelemetry trace exporter: protocol=%s endpoint=%s proxy=%s trustStore=%s",
          protocol, endpoint, false, sslConfig != null);
      OtlpGrpcSpanExporterBuilder grpcBuilder =
          OtlpGrpcSpanExporter.builder().setEndpoint(endpoint);
      if (authGate != null) {
        grpcBuilder.setHeaders(authGate);
      }
      if (sslConfig != null) {
        grpcBuilder.setSslContext(sslConfig.sslContext, sslConfig.trustManager);
      }
      exporter = grpcBuilder.build();
    }
    return authGate != null ? new AuthGatingSpanExporter(exporter, authGate) : exporter;
  }

  private static ProxyOptions createProxyOptions(Map<String, String> proxyProperties) {
    String host = proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME);
    int port =
        Integer.parseInt(proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME));
    return ProxyOptions.create(InetSocketAddress.createUnresolved(host, port));
  }

  /** Gets a Tracer for the JDBC driver instrumentation scope. */
  public static Tracer getTracer(OpenTelemetry openTelemetry) {
    return openTelemetry.getTracer(INSTRUMENTATION_SCOPE_NAME);
  }

  public static <T> T withTracing(
      String spanName, BigQueryConnection connection, String sql, Callable<T> operation)
      throws SQLException {

    Tracer tracer = connection.getTracer();
    Span span = tracer.spanBuilder(spanName).setSpanKind(SpanKind.CLIENT).startSpan();

    span.setAttribute(DB_SYSTEM_KEY, DB_SYSTEM_VALUE);
    span.setAttribute(DB_CONNECTION_ID_KEY, connection.getConnectionId());

    String appName = connection.getPartnerToken();
    if (appName == null || appName.isEmpty()) {
      appName = DEFAULT_APPLICATION_NAME;
    }
    span.setAttribute(DB_APPLICATION_KEY, appName);

    if (sql != null) {
      span.setAttribute(DB_STATEMENT_KEY, sql);
    }

    Baggage updatedBaggage =
        Baggage.fromContext(Context.current()).toBuilder()
            .put(CONNECTION_ID_BAGGAGE_KEY, connection.getConnectionId())
            .build();

    // Create full context with new span and updated baggage
    Context fullContext = Context.current().with(span).with(updatedBaggage);

    try (Scope scope = fullContext.makeCurrent()) {
      return operation.call();
    } catch (Exception ex) {
      span.recordException(ex);
      span.setStatus(StatusCode.ERROR, ex.getMessage());

      if (ex instanceof SQLException) {
        throw (SQLException) ex;
      }
      if (ex instanceof RuntimeException) {
        throw (RuntimeException) ex;
      }
      if (ex instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      throw new BigQueryJdbcException(ex);
    } finally {
      span.end();
    }
  }
}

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

import com.google.api.gax.rpc.HeaderProvider;
import com.google.auth.Credentials;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.logging.Logging;
import com.google.cloud.logging.LoggingOptions;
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
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
    final Logging loggingClient;
    final boolean useDirectGcpLogging;

    TelemetryConfig(
        OpenTelemetry openTelemetry, Logging loggingClient, Boolean useDirectGcpLogging) {
      this.openTelemetry = openTelemetry;
      this.loggingClient = loggingClient;
      this.useDirectGcpLogging = useDirectGcpLogging != null ? useDirectGcpLogging : false;
    }
  }

  private static final ConcurrentHashMap<String, TelemetryConfig> connectionConfigs =
      new ConcurrentHashMap<>();

  private static final AtomicBoolean shutdownHookRegistered = new AtomicBoolean(false);

  private BigQueryJdbcOpenTelemetry() {}

  static {
    ensureGlobalHandlerAttached();
  }

  private static void ensureShutdownHookRegistered() {
    if (!shutdownHookRegistered.compareAndSet(false, true)) {
      return;
    }
    try {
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
    List<CompletableResultCode> shutdownResults = new ArrayList<>();
    for (TelemetrySdkCacheKey cacheKey : new ArrayList<>(sdkCache.keySet())) {
      CachedSdk removed = sdkCache.remove(cacheKey);
      if (removed != null) {
        shutdownResults.add(removed.sdk.shutdown());
      }
    }
    if (shutdownResults.isEmpty()) {
      return;
    }
    CompletableResultCode combined =
        CompletableResultCode.ofAll(shutdownResults)
            .join(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    if (!combined.isSuccess()) {
      LOG.warning("OpenTelemetry SDK shutdown did not complete cleanly.");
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
      Logging loggingClient,
      Boolean useDirectGcpLogging) {
    connectionConfigs.put(
        connectionId, new TelemetryConfig(openTelemetry, loggingClient, useDirectGcpLogging));
  }

  public static void unregisterConnection(String connectionId) {
    TelemetryConfig config = connectionConfigs.remove(connectionId);
    if (config != null && config.loggingClient != null) {
      try {
        config.loggingClient.close();
      } catch (Exception e) {
        LOG.warning("Failed to close Logging client during unregister: %s", e.getMessage());
      }
    }
  }

  public static Logging createLoggingClient(
      boolean enableGcpLogExporter,
      OpenTelemetry customOpenTelemetry,
      String effectiveCredentials,
      String effectiveProjectId,
      Credentials fallbackCredentials,
      HeaderProvider headerProvider,
      String universeDomain) {

    if (!enableGcpLogExporter || customOpenTelemetry != null) {
      return null;
    }

    try {
      Credentials credentials;
      if (effectiveCredentials != null) {
        credentials =
            TelemetryTransportConfig.resolveCredentialsFromString(
                effectiveCredentials, Collections.emptyMap(), null);
      } else {
        credentials = fallbackCredentials;
      }

      LoggingOptions.Builder loggingOptionsBuilder =
          LoggingOptions.newBuilder().setProjectId(effectiveProjectId);
      if (credentials != null) {
        loggingOptionsBuilder.setCredentials(credentials);
      }
      if (headerProvider != null) {
        loggingOptionsBuilder.setHeaderProvider(headerProvider);
      }
      if (universeDomain != null) {
        loggingOptionsBuilder.setUniverseDomain(universeDomain);
      }
      return loggingOptionsBuilder.build().getService();
    } catch (Exception e) {
      throw new BigQueryJdbcRuntimeException("Failed to initialize Logging client", e);
    }
  }

  public static void releaseSdk(OpenTelemetry openTelemetry) {
    if (openTelemetry == null || openTelemetry == OpenTelemetry.noop()) {
      return;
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
      closeSdkQuietly((OpenTelemetrySdk) openTelemetry);
    }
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
   * Supplies Google auth and user-project headers for OTLP trace export. For Compute Engine-backed
   * credentials (whose universe validation is deferred from connect time to avoid metadata probes
   * on the connect path), validates the credential universe lazily on the exporter thread before
   * attaching any Authorization header. The result is memoized once a universe response is
   * obtained; transient {@link IOException} failures are not latched so subsequent export batches
   * can recover.
   */
  private static final class TraceAuthHeaderSupplier implements Supplier<Map<String, String>> {
    private final Credentials credentials;
    private final String projectId;
    private final String targetUniverseDomain;
    private final boolean deferUniverseCheck;
    private volatile Boolean deferredUniverseValid;
    private final AtomicBoolean ioWarningLogged = new AtomicBoolean(false);

    private TraceAuthHeaderSupplier(
        Credentials credentials, String projectId, String targetUniverseDomain) {
      this.credentials = credentials;
      this.projectId = projectId;
      this.targetUniverseDomain = targetUniverseDomain;
      this.deferUniverseCheck = TelemetryTransportConfig.isComputeEngineBacked(credentials);
    }

    @Override
    public Map<String, String> get() {
      if (deferUniverseCheck && !validateDeferredUniverseOnce()) {
        return Collections.emptyMap();
      }
      try {
        Map<String, List<String>> metadata = credentials.getRequestMetadata();
        Map<String, String> headers = new HashMap<>();
        metadata.forEach(
            (headerKey, headerValues) -> {
              if (!headerValues.isEmpty()) {
                headers.put(headerKey, headerValues.get(0));
              }
            });
        if (projectId != null) {
          headers.put("x-goog-user-project", projectId);
          headers.put("x-goog-request-params", "project=" + projectId);
          headers.put("x-goog-request-reason", "bigquery-jdbc");
        }
        return headers;
      } catch (Exception e) {
        // Log the warning and return an empty map so any dynamic refresh failure fails cleanly
        // without attaching credentials or disrupting JDBC execution.
        LOG.warning(e, "Failed to get auth headers");
        return Collections.emptyMap();
      }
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
              "Skipping OpenTelemetry trace auth headers because the configured universe domain"
                  + " (%s) does not match the credential universe domain (%s).",
              targetUniverseDomain, resolvedCredentialUniverse);
          return false;
        } catch (IOException e) {
          if (ioWarningLogged.compareAndSet(false, true)) {
            LOG.warning(
                "Skipping OpenTelemetry trace auth headers because credential universe domain"
                    + " lookup failed (will retry on next export): %s",
                e.getMessage());
          }
          return false;
        }
      }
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

    Resource resource = Resource.getDefault();
    if (transportConfig.projectId != null) {
      resource =
          resource.merge(
              Resource.builder().put("gcp.project_id", transportConfig.projectId).build());
    }

    SdkTracerProviderBuilder tracerProviderBuilder =
        SdkTracerProvider.builder()
            .setResource(resource)
            .setSpanLimits(
                SpanLimits.builder()
                    .setMaxAttributeValueLength(DEFAULT_ATTRIBUTE_LENGTH_LIMIT)
                    .build());

    if (enableGcpTraceExporter) {
      Credentials resolvedExporterCredentials =
          transportConfig.resolveCredentials(TelemetryTransportConfig.CLOUD_PLATFORM_SCOPE);
      ProxyOptions proxyOptions =
          transportConfig.hasProxy() ? createProxyOptions(transportConfig.proxyProperties) : null;
      BigQueryJdbcProxyUtility.SslConfig sslConfig =
          transportConfig.hasSslTrustStore() ? createTraceSslConfig(transportConfig) : null;

      SpanExporter spanExporter =
          buildSpanExporter(
              protocol,
              targetUniverseDomain,
              transportConfig.otlpEndpointOverride,
              transportConfig.projectId,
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
        () -> System.getProperty(OTEL_EXPORTER_OTLP_PROTOCOL_PROPERTY),
        () -> System.getenv(OTEL_EXPORTER_OTLP_PROTOCOL_ENV));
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
    if (configuredProtocol != null
        && PROTOCOL_HTTP_PROTOBUF.equalsIgnoreCase(configuredProtocol.trim())) {
      return PROTOCOL_HTTP_PROTOBUF;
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
    Supplier<Map<String, String>> headersSupplier =
        credentials != null
            ? new TraceAuthHeaderSupplier(credentials, projectId, targetUniverseDomain)
            : null;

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
      if (headersSupplier != null) {
        httpBuilder.setHeaders(headersSupplier);
      }
      if (proxyOptions != null) {
        httpBuilder.setProxy(proxyOptions);
      }
      if (sslConfig != null) {
        httpBuilder.setSslContext(sslConfig.sslContext, sslConfig.trustManager);
      }
      return httpBuilder.build();
    }

    String endpoint =
        endpointOverride != null
            ? endpointOverride
            : String.format(OTLP_GRPC_ENDPOINT_FORMAT, targetUniverseDomain);
    LOG.fine(
        "Building OpenTelemetry trace exporter: protocol=%s endpoint=%s proxy=%s trustStore=%s",
        protocol, endpoint, false, sslConfig != null);
    OtlpGrpcSpanExporterBuilder grpcBuilder = OtlpGrpcSpanExporter.builder().setEndpoint(endpoint);
    if (headersSupplier != null) {
      grpcBuilder.setHeaders(headersSupplier);
    }
    if (sslConfig != null) {
      grpcBuilder.setSslContext(sslConfig.sslContext, sslConfig.trustManager);
    }
    return grpcBuilder.build();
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

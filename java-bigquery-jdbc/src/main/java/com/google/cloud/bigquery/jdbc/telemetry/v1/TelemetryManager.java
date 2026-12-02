/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc.telemetry.v1;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.core.InternalApi;
import com.google.api.gax.rpc.ApiException;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcCustomLogger;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe singleton hub managing the lifecycle of {@link TelemetryBatcher} for client-side
 * diagnostic and usage telemetry in the BigQuery JDBC driver.
 *
 * <p>All telemetry operations are wrapped in exception safeguards so that failures in metric
 * collection or batch dispatching never impact standard JDBC functionality.
 */
public final class TelemetryManager implements AutoCloseable {
  private static final Logger logger =
      new BigQueryJdbcCustomLogger(TelemetryManager.class.getName());

  private static volatile TelemetryManager instance;
  private static volatile boolean globallyDisabled = false;
  private static final AtomicBoolean SHUTDOWN_HOOK_REGISTERED = new AtomicBoolean(false);

  private final TelemetryBatcher batcher;
  private final String transportProfileKey;

  private TelemetryManager(TelemetryBatcher batcher, String transportProfileKey) {
    this.batcher = batcher;
    this.transportProfileKey = transportProfileKey;
  }

  /**
   * Returns the active {@link TelemetryManager} instance, or initializes a default instance if none
   * is active and diagnostic telemetry is enabled.
   */
  public static TelemetryManager getInstance() {
    return getInstance(null);
  }

  /**
   * Returns the active {@link TelemetryManager} instance or initializes a default instance using
   * the given opt-out properties.
   */
  public static TelemetryManager getInstance(Properties properties) {
    if (globallyDisabled) {
      return null;
    }
    TelemetryConfiguration preliminaryConfig =
        TelemetryConfiguration.builder().resolveProperties(properties).build();
    if (!preliminaryConfig.isEnabled()) {
      disableGlobally();
      return null;
    }
    TelemetryManager localRef = instance;
    if (localRef != null) {
      return localRef;
    }
    return initializeInstance(preliminaryConfig, null, null, true, false);
  }

  /**
   * Initializes or returns the shared {@link TelemetryManager} instance using a connection's
   * opt-out properties and transport profile.
   *
   * <p>Diagnostic telemetry is permanently disabled for the JVM if the resolved configuration
   * disables it or if an active instance was initialized with a different proxy or SSL TrustStore
   * transport profile.
   */
  @InternalApi
  public static TelemetryManager getInstance(
      Properties properties,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier,
      boolean ownsHttpTransport) {
    if (globallyDisabled) {
      return null;
    }

    TelemetryConfiguration preliminaryConfig =
        TelemetryConfiguration.builder().resolveProperties(properties).build();
    if (!preliminaryConfig.isEnabled()) {
      disableGlobally();
      return null;
    }

    TelemetryManager localRef = instance;
    if (localRef != null) {
      if (Objects.equals(localRef.transportProfileKey, transportProfileKey)) {
        return localRef;
      }
      disableGlobally();
      return null;
    }

    return initializeInstance(
        preliminaryConfig, transportProfileKey, httpTransportSupplier, ownsHttpTransport, true);
  }

  private static TelemetryManager initializeInstance(
      TelemetryConfiguration preliminaryConfig,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier,
      boolean ownsHttpTransport,
      boolean enforceProfileMatch) {
    TelemetryManager conflictingToClose = null;
    synchronized (TelemetryManager.class) {
      if (globallyDisabled) {
        return null;
      }
      TelemetryManager localRef = instance;
      if (localRef != null) {
        if (!enforceProfileMatch
            || Objects.equals(localRef.transportProfileKey, transportProfileKey)) {
          return localRef;
        }
        globallyDisabled = true;
        instance = null;
        conflictingToClose = localRef;
      } else {
        TelemetryManager created =
            createManager(
                preliminaryConfig, transportProfileKey, httpTransportSupplier, ownsHttpTransport);
        if (created == null) {
          return null;
        }
        // Registered before the instance is published so that a non-null instance always implies a
        // registered shutdown hook.
        registerShutdownHook();
        instance = created;
        return created;
      }
    }
    closeQuietly(conflictingToClose, false);
    return null;
  }

  private static TelemetryManager createManager(
      TelemetryConfiguration preliminaryConfig,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier,
      boolean ownsHttpTransport) {
    HttpTransport httpTransport;
    boolean transportOwned;
    if (httpTransportSupplier != null) {
      try {
        httpTransport = httpTransportSupplier.get();
      } catch (Throwable t) {
        logger.log(Level.FINE, "Failed to initialize Clearcut HTTP transport", t);
        return null;
      }
      if (httpTransport == null) {
        return null;
      }
      transportOwned = ownsHttpTransport;
    } else {
      httpTransport = new NetHttpTransport();
      transportOwned = true;
    }

    TelemetryConfiguration config =
        preliminaryConfig.toBuilder()
            .setDriverEnvironment(DriverEnvironmentDetector.build())
            .build();
    ClearcutTransport transport = new ClearcutTransport(httpTransport, transportOwned, config);
    TelemetryBatcher batcher = new TelemetryBatcher(config, transport);
    return new TelemetryManager(batcher, transportProfileKey);
  }

  /** Returns {@code true} if diagnostic telemetry has been permanently disabled for this JVM. */
  @InternalApi
  public static boolean isGloballyDisabled() {
    return globallyDisabled;
  }

  /** Evaluates whether Clearcut diagnostic telemetry is enabled for the given properties. */
  @InternalApi
  public static boolean isConfigEnabled(Properties properties) {
    return TelemetryConfiguration.builder().resolveProperties(properties).build().isEnabled();
  }

  /**
   * Permanently disables diagnostic telemetry for this JVM and closes any active instance without
   * flushing buffered metrics.
   */
  @InternalApi
  public static void disableGlobally() {
    TelemetryManager localRef;
    synchronized (TelemetryManager.class) {
      globallyDisabled = true;
      localRef = instance;
      instance = null;
    }
    closeQuietly(localRef, false);
  }

  /** Package-private lifecycle initialisation method for explicit configuration or unit testing. */
  static synchronized void init(TelemetryConfiguration config, ClearcutTransport transport) {
    closeInstance();
    if (globallyDisabled || config == null || !config.isEnabled() || transport == null) {
      return;
    }
    instance = new TelemetryManager(new TelemetryBatcher(config, transport), null);
  }

  /**
   * Returns the underlying {@link TelemetryBatcher} managed by this instance, or {@code null} if
   * telemetry is closed or uninitialized.
   */
  TelemetryBatcher getBatcher() {
    return batcher;
  }

  /**
   * Returns the {@link TelemetryBatcher} of the active instance, or {@code null} if telemetry is
   * closed or uninitialized.
   */
  private static TelemetryBatcher activeBatcher() {
    TelemetryManager localRef = instance;
    return localRef == null ? null : localRef.getBatcher();
  }

  /**
   * Executes a telemetry logging operation safely inside an exception-isolated block. Guaranteed to
   * catch all {@link Throwable} exceptions to protect JDBC driver operations.
   */
  public static void runSafely(Runnable action) {
    if (action == null) {
      return;
    }
    try {
      action.run();
    } catch (Throwable t) {
      logger.log(Level.FINE, "Diagnostic telemetry operation encountered non-fatal error", t);
    }
  }

  /** Helper to check if an active instance is present and initialized. */
  public static boolean isInitialized() {
    return instance != null;
  }

  /** Flushes pending buffered metrics and shuts down the shared instance. */
  public static void closeInstance() {
    TelemetryManager localRef;
    synchronized (TelemetryManager.class) {
      localRef = instance;
      instance = null;
    }
    closeQuietly(localRef, true);
  }

  private static void closeQuietly(TelemetryManager manager, boolean flush) {
    if (manager == null) {
      return;
    }
    try {
      manager.batcher.close(flush);
    } catch (Throwable t) {
      logger.log(Level.FINE, "Error closing TelemetryManager instance", t);
    }
  }

  @Override
  public void close() {
    batcher.close();
  }

  // Package-private test helpers
  static TelemetryManager getActiveInstanceForTest() {
    return instance;
  }

  static void closeInstanceWithoutFlushForTest() {
    TelemetryManager localRef;
    synchronized (TelemetryManager.class) {
      localRef = instance;
      instance = null;
    }
    closeQuietly(localRef, false);
  }

  static synchronized void resetGlobalDisableForTest() {
    globallyDisabled = false;
  }

  public static StatementType toStatementType(QueryStatistics.StatementType bqStatementType) {
    if (bqStatementType == null) {
      return StatementType.STATEMENT_TYPE_UNSPECIFIED;
    }

    EnumValueDescriptor desc =
        StatementType.getDescriptor().findValueByName("STATEMENT_TYPE_" + bqStatementType.name());

    return desc != null ? StatementType.valueOf(desc) : StatementType.STATEMENT_TYPE_OTHER;
  }

  public static AuthenticationType toAuthenticationType(int oauthType) {
    switch (oauthType) {
      case 0:
        return AuthenticationType.AUTHENTICATION_TYPE_SERVICE_ACCOUNT;
      case 1:
        return AuthenticationType.AUTHENTICATION_TYPE_USER_AUTHENTICATION;
      case 2:
        return AuthenticationType.AUTHENTICATION_TYPE_TOKEN;
      case 3:
        return AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS;
      case 4:
        return AuthenticationType.AUTHENTICATION_TYPE_EXTERNAL;
      default:
        return AuthenticationType.AUTHENTICATION_TYPE_CUSTOM;
    }
  }

  public static void recordConnectionAttempt(
      Status status, int errorCode, AuthenticationType authType) {
    runSafely(
        () -> {
          TelemetryBatcher activeBatcher = activeBatcher();
          if (activeBatcher == null) {
            return;
          }
          activeBatcher.offer(
              ConnectionAttempt.newBuilder()
                  .setStatus(status)
                  .setErrorCode(errorCode)
                  .setAuthType(authType)
                  .build());
        });
  }

  public static void recordStatementExecution(
      StatementExecution.Builder statementExecutionBuilder, long durationMs) {
    if (statementExecutionBuilder == null) {
      return;
    }
    runSafely(
        () -> {
          TelemetryBatcher activeBatcher = activeBatcher();
          if (activeBatcher == null) {
            return;
          }
          activeBatcher.offer(statementExecutionBuilder.build(), durationMs);
        });
  }

  public static void recordFeatureUsage(DriverFeature feature, String customFeatureName) {
    runSafely(
        () -> {
          TelemetryBatcher activeBatcher = activeBatcher();
          if (activeBatcher == null) {
            return;
          }
          activeBatcher.offer(
              FeatureUsage.newBuilder()
                  .setDriverFeature(feature)
                  .setCustomFeatureName(customFeatureName == null ? "" : customFeatureName)
                  .build());
        });
  }

  public static void recordFeatureUsage(DriverFeature feature) {
    recordFeatureUsage(feature, null);
  }

  public static void recordError(int errorCode, String errorSqlState, String methodName) {
    runSafely(
        () -> {
          TelemetryBatcher activeBatcher = activeBatcher();
          if (activeBatcher == null) {
            return;
          }
          activeBatcher.offer(
              ErrorMetric.newBuilder()
                  .setErrorCode(errorCode)
                  // This value is not actively populated, defaults to 0.
                  .setErrorXdbcCode(0)
                  .setErrorSqlState(errorSqlState == null ? "" : errorSqlState)
                  .setMethodName(methodName == null ? "" : methodName)
                  .build());
        });
  }

  /**
   * Extracts the numeric error code from the throwable chain. Traverses causes to unpack
   * BigQueryException (HTTP status codes) or SQLException error codes. Returns 1000 as the fallback
   * driver error code.
   */
  public static int extractErrorCode(Throwable t) {
    int depth = 0;
    while (t != null && depth++ < 20) {
      if (t instanceof BigQueryException) {
        int code = ((BigQueryException) t).getCode();
        if (code != 0) {
          return code;
        }
      }
      if (t instanceof SQLException) {
        int code = ((SQLException) t).getErrorCode();
        if (code != 0) {
          return code;
        }
      }
      if (t instanceof ApiException) {
        ApiException apiEx = (ApiException) t;
        if (apiEx.getStatusCode() != null && apiEx.getStatusCode().getCode() != null) {
          int code = apiEx.getStatusCode().getCode().getHttpStatusCode();
          if (code != 0) {
            return code;
          }
        }
      }
      t = t.getCause();
    }
    return 1000;
  }

  /**
   * Extracts the SQLState from the throwable chain. SQLStates are five-character strings.
   *
   * <p>Returns empty String when no SQLState is present.
   */
  public static String extractSqlState(Throwable t) {
    int depth = 0;
    while (t != null && depth++ < 20) {
      if (t instanceof SQLException) {
        String sqlState = ((SQLException) t).getSQLState();
        if (sqlState != null && !sqlState.isEmpty()) {
          return sqlState;
        }
      }
      t = t.getCause();
    }
    return "";
  }

  /** Registers the JVM shutdown hook that flushes pending telemetry at most once per JVM. */
  private static void registerShutdownHook() {
    if (!SHUTDOWN_HOOK_REGISTERED.compareAndSet(false, true)) {
      return;
    }
    try {
      Runtime.getRuntime()
          .addShutdownHook(
              new Thread(
                  TelemetryManager::closeInstanceOnShutdown,
                  "bigquery-jdbc-telemetry-shutdown-hook"));
    } catch (IllegalStateException e) {
      SHUTDOWN_HOOK_REGISTERED.set(false);
    } catch (SecurityException e) {
      SHUTDOWN_HOOK_REGISTERED.set(false);
      logger.warning("SecurityManager prevented registering telemetry shutdown hook");
    }
  }

  /** Shutdown-hook body: flushes and closes the shared instance without propagating failures. */
  private static void closeInstanceOnShutdown() {
    try {
      closeInstance();
    } catch (Throwable t) {
      logger.warning("Error closing TelemetryManager during JVM shutdown");
    }
  }
}

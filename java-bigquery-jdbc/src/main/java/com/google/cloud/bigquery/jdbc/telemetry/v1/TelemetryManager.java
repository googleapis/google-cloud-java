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
import com.google.common.annotations.VisibleForTesting;
import com.google.protobuf.Descriptors.EnumValueDescriptor;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Level;

/**
 * Thread-safe singleton hub managing the lifecycle of {@link TelemetryBatcher} for client-side
 * diagnostic and usage telemetry in the BigQuery JDBC driver.
 *
 * <p>All telemetry operations are wrapped in exception safeguards so that failures in metric
 * collection or batch dispatching never impact standard JDBC functionality.
 */
public final class TelemetryManager implements AutoCloseable {
  private static final BigQueryJdbcCustomLogger logger =
      new BigQueryJdbcCustomLogger(TelemetryManager.class.getName());

  private static volatile TelemetryManager instance;
  private static volatile boolean globallyDisabled = false;
  private static volatile Supplier<Boolean> pendingDeferredUniverseCheck;
  private static volatile boolean deferredUniverseConfirmed = false;
  private static final AtomicBoolean SHUTDOWN_HOOK_REGISTERED = new AtomicBoolean(false);

  private final TelemetryBatcher batcher;
  private final String transportProfileKey;
  private volatile boolean provisional;

  private TelemetryManager(
      TelemetryBatcher batcher, String transportProfileKey, boolean provisional) {
    this.batcher = batcher;
    this.transportProfileKey = transportProfileKey;
    this.provisional = provisional;
  }

  /**
   * Returns the active {@link TelemetryManager} instance, or initializes a provisional default
   * instance if none is active and diagnostic telemetry is enabled.
   */
  @InternalApi
  public static TelemetryManager getInstance() {
    return getInstance(null);
  }

  /**
   * Returns the active {@link TelemetryManager} instance or initializes a provisional default
   * instance using the given opt-out properties.
   *
   * <p>Instances created through this legacy entry point are marked provisional so a subsequent
   * established connection with a proxy or custom SSL TrustStore cleanly replaces them without
   * triggering a transport-profile conflict.
   */
  @InternalApi
  public static TelemetryManager getInstance(Properties properties) {
    if (globallyDisabled) {
      return null;
    }
    TelemetryConfiguration preliminaryConfig =
        resolveEnabledConfigOrDisable(
            TelemetryConfiguration.builder().resolveProperties(properties).build());
    if (preliminaryConfig == null) {
      return null;
    }

    TelemetryManager localRef = instance;
    if (localRef != null) {
      return localRef;
    }

    TelemetryManager candidate = createManager(preliminaryConfig, null, null, true);
    return installProvisionalCandidate(candidate, null, false);
  }

  /**
   * Initializes or returns the shared {@link TelemetryManager} instance for an established
   * connection using its typed opt-out flag and transport profile.
   *
   * <p>Diagnostic telemetry is permanently disabled for the JVM if the resolved configuration
   * disables it or if an established active instance was initialized with a different proxy or SSL
   * TrustStore transport profile. A provisional instance created by an earlier failed connection or
   * legacy {@link #getInstance()} call with a different profile is replaced without flushing.
   */
  @InternalApi
  public static TelemetryManager initializeForConnection(
      Boolean enabledOverride,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier) {
    if (globallyDisabled) {
      return null;
    }
    TelemetryConfiguration preliminaryConfig =
        resolveEnabledConfigOrDisable(
            TelemetryConfiguration.builder().resolveEnabled(enabledOverride).build());
    if (preliminaryConfig == null) {
      return null;
    }

    while (true) {
      TelemetryManager localRef = instance;
      if (localRef == null) {
        break;
      }
      if (Objects.equals(localRef.transportProfileKey, transportProfileKey)) {
        if (!localRef.provisional) {
          return localRef;
        }
        synchronized (TelemetryManager.class) {
          if (globallyDisabled) {
            return null;
          }
          if (instance == localRef) {
            localRef.provisional = false;
            return localRef;
          }
        }
        continue;
      }
      if (!localRef.provisional) {
        disableGlobally("conflicting transport profile");
        return null;
      }
      break;
    }

    TelemetryManager candidate =
        createManager(preliminaryConfig, transportProfileKey, httpTransportSupplier, false);
    return installEstablishedCandidate(candidate, transportProfileKey);
  }

  /**
   * Evaluates effective telemetry enablement ({@code system property > environment variable >
   * connection override}) and permanently disables diagnostic telemetry for this JVM when disabled.
   *
   * @return {@code true} if diagnostic telemetry remains enabled, {@code false} if disabled
   */
  @InternalApi
  public static boolean checkEnabledOrDisable(Boolean enabledOverride) {
    if (globallyDisabled) {
      return false;
    }
    return resolveEnabledConfigOrDisable(
            TelemetryConfiguration.builder().resolveEnabled(enabledOverride).build())
        != null;
  }

  /**
   * Returns an active {@link TelemetryManager} matching the failed connection's transport profile,
   * or creates a provisional instance if none exists yet.
   *
   * <p>Opt-out disables telemetry globally. A transport-profile mismatch on a failed connection
   * skips recording without disabling an active manager.
   */
  @InternalApi
  public static TelemetryManager getForFailedConnection(
      Boolean enabledOverride,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier) {
    if (globallyDisabled) {
      return null;
    }
    TelemetryConfiguration preliminaryConfig =
        resolveEnabledConfigOrDisable(
            TelemetryConfiguration.builder().resolveEnabled(enabledOverride).build());
    if (preliminaryConfig == null) {
      return null;
    }

    TelemetryManager localRef = instance;
    if (localRef != null) {
      return Objects.equals(localRef.transportProfileKey, transportProfileKey) ? localRef : null;
    }

    TelemetryManager candidate =
        createManager(preliminaryConfig, transportProfileKey, httpTransportSupplier, true);
    return installProvisionalCandidate(candidate, transportProfileKey, true);
  }

  private static TelemetryConfiguration resolveEnabledConfigOrDisable(
      TelemetryConfiguration preliminaryConfig) {
    if (!preliminaryConfig.isEnabled()) {
      disableGlobally("opt-out configuration");
      return null;
    }
    return preliminaryConfig;
  }

  private static TelemetryManager installProvisionalCandidate(
      TelemetryManager candidate, String transportProfileKey, boolean requireProfileMatch) {
    if (candidate == null) {
      return null;
    }
    TelemetryManager active;
    boolean closeCandidate = false;
    synchronized (TelemetryManager.class) {
      if (globallyDisabled) {
        active = null;
        closeCandidate = true;
      } else if (instance == null) {
        // Registered before the instance is published so that a non-null instance always implies a
        // registered shutdown hook.
        registerShutdownHook();
        instance = candidate;
        active = candidate;
      } else {
        closeCandidate = true;
        active =
            (!requireProfileMatch
                    || Objects.equals(instance.transportProfileKey, transportProfileKey))
                ? instance
                : null;
      }
    }
    if (closeCandidate) {
      closeQuietly(candidate, false);
    }
    return active;
  }

  private static TelemetryManager installEstablishedCandidate(
      TelemetryManager candidate, String transportProfileKey) {
    if (candidate == null) {
      return null;
    }
    TelemetryManager active;
    TelemetryManager toCloseFirst = null;
    TelemetryManager toCloseSecond = null;
    boolean newlyDisabledConflict = false;
    synchronized (TelemetryManager.class) {
      if (globallyDisabled) {
        active = null;
        toCloseFirst = candidate;
      } else if (instance == null) {
        registerShutdownHook();
        instance = candidate;
        active = candidate;
      } else if (Objects.equals(instance.transportProfileKey, transportProfileKey)) {
        instance.provisional = false;
        active = instance;
        toCloseFirst = candidate;
      } else if (instance.provisional) {
        toCloseFirst = instance;
        registerShutdownHook();
        instance = candidate;
        active = candidate;
      } else {
        newlyDisabledConflict = true;
        globallyDisabled = true;
        toCloseFirst = instance;
        toCloseSecond = candidate;
        instance = null;
        active = null;
      }
    }
    if (newlyDisabledConflict) {
      logger.fine(() -> "Diagnostic telemetry disabled globally: conflicting transport profile");
    }
    closeQuietly(toCloseFirst, false);
    closeQuietly(toCloseSecond, false);
    return active;
  }

  private static TelemetryManager createManager(
      TelemetryConfiguration preliminaryConfig,
      String transportProfileKey,
      Supplier<HttpTransport> httpTransportSupplier,
      boolean provisional) {
    HttpTransport httpTransport;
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
    } else {
      httpTransport = new NetHttpTransport();
    }

    try {
      TelemetryConfiguration config =
          preliminaryConfig.toBuilder()
              .setDriverEnvironment(DriverEnvironmentDetector.build())
              .build();
      ClearcutTransport transport = new ClearcutTransport(httpTransport, config);
      TelemetryBatcher batcher = new TelemetryBatcher(config, transport);
      return new TelemetryManager(batcher, transportProfileKey, provisional);
    } catch (Throwable t) {
      logger.log(Level.FINE, "Failed to initialize TelemetryManager", t);
      shutdownTransportQuietly(httpTransport);
      return null;
    }
  }

  private static void shutdownTransportQuietly(HttpTransport httpTransport) {
    try {
      httpTransport.shutdown();
    } catch (Throwable t) {
      logger.log(Level.FINE, "Error shutting down Clearcut HTTP transport", t);
    }
  }

  /**
   * Registers a deferred credential-universe check (used for Compute Engine-backed credentials so
   * connection startup avoids metadata probes) that runs on the telemetry batcher thread before any
   * Clearcut upload.
   *
   * <p>The supplier must return {@link Boolean#TRUE} if the credential belongs to the default
   * universe, {@link Boolean#FALSE} if it belongs to a non-default universe (triggering permanent
   * global disable), or {@code null} on transient lookup error (skipping the upload without
   * latching).
   */
  @InternalApi
  public static void registerDeferredUniverseCheck(Supplier<Boolean> universeAllowedCheck) {
    if (globallyDisabled || deferredUniverseConfirmed || universeAllowedCheck == null) {
      return;
    }
    synchronized (TelemetryManager.class) {
      if (!globallyDisabled && !deferredUniverseConfirmed && pendingDeferredUniverseCheck == null) {
        pendingDeferredUniverseCheck = universeAllowedCheck;
      }
    }
  }

  /**
   * Evaluates any pending deferred credential-universe check before Clearcut transport dispatch.
   * Returns {@link Boolean#TRUE} if sending is allowed, {@link Boolean#FALSE} if telemetry was
   * permanently disabled due to a non-default universe, or {@code null} on transient lookup error.
   */
  static Boolean evaluateDeferredUniverseCheck() {
    Supplier<Boolean> check = pendingDeferredUniverseCheck;
    if (check == null) {
      return Boolean.TRUE;
    }
    Boolean allowed;
    try {
      allowed = check.get();
    } catch (Throwable t) {
      logger.log(Level.FINE, "Deferred credential universe check failed", t);
      return null;
    }
    if (Boolean.TRUE.equals(allowed)) {
      synchronized (TelemetryManager.class) {
        if (pendingDeferredUniverseCheck == check) {
          deferredUniverseConfirmed = true;
          pendingDeferredUniverseCheck = null;
        }
      }
      return Boolean.TRUE;
    }
    if (Boolean.FALSE.equals(allowed)) {
      synchronized (TelemetryManager.class) {
        if (pendingDeferredUniverseCheck == check) {
          pendingDeferredUniverseCheck = null;
        }
      }
      disableGlobally("non-default credential universe");
      return Boolean.FALSE;
    }
    return null;
  }

  /** Returns {@code true} if diagnostic telemetry has been permanently disabled for this JVM. */
  @InternalApi
  public static boolean isGloballyDisabled() {
    return globallyDisabled;
  }

  /**
   * Permanently disables diagnostic telemetry for this JVM and closes any active instance without
   * flushing buffered metrics.
   */
  @InternalApi
  public static void disableGlobally(String reason) {
    TelemetryManager localRef;
    boolean newlyDisabled;
    synchronized (TelemetryManager.class) {
      newlyDisabled = !globallyDisabled;
      globallyDisabled = true;
      pendingDeferredUniverseCheck = null;
      localRef = instance;
      instance = null;
    }
    if (newlyDisabled && reason != null) {
      logger.fine(() -> "Diagnostic telemetry disabled globally: " + reason);
    }
    closeQuietly(localRef, false);
  }

  /** Package-private lifecycle initialisation method for explicit configuration or unit testing. */
  static void init(TelemetryConfiguration config, ClearcutTransport transport) {
    closeInstance();
    if (globallyDisabled || config == null || !config.isEnabled() || transport == null) {
      return;
    }
    TelemetryManager candidate =
        new TelemetryManager(new TelemetryBatcher(config, transport), null, false);
    TelemetryManager toClose;
    boolean flushOld;
    synchronized (TelemetryManager.class) {
      if (globallyDisabled) {
        toClose = candidate;
        flushOld = false;
      } else {
        toClose = instance;
        instance = candidate;
        flushOld = true;
      }
    }
    closeQuietly(toClose, flushOld);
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

  @VisibleForTesting
  static TelemetryManager getActiveInstanceForTest() {
    return instance;
  }

  @VisibleForTesting
  static void flushActiveForTest() {
    TelemetryBatcher batcher = activeBatcher();
    if (batcher != null) {
      batcher.flush();
    }
  }

  // Package-private test helper to reset the global kill switch between test runs
  @VisibleForTesting
  static synchronized void resetGlobalDisableForTest() {
    globallyDisabled = false;
    deferredUniverseConfirmed = false;
    pendingDeferredUniverseCheck = null;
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

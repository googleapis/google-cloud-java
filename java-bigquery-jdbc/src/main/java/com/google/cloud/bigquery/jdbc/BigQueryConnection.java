/*
 * Copyright 2023 Google LLC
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

import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.Credentials;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.RetryOption;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryError;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.ConnectionProperty;
import com.google.cloud.bigquery.DataFormatOptions;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatus;
import com.google.cloud.bigquery.Project;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryJobConfiguration.JobCreationMode;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.storage.v1.BigQueryReadClient;
import com.google.cloud.bigquery.storage.v1.BigQueryReadSettings;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteSettings;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedSet;
import io.grpc.ManagedChannelBuilder;
import io.grpc.opentelemetry.GrpcOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

/**
 * An implementation of {@link java.sql.Connection} for establishing a connection with BigQuery and
 * executing SQL statements
 *
 * @see BigQueryStatement
 */
public class BigQueryConnection extends BigQueryNoOpsConnection {

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryConnection.class.getName());
  String connectionClassName = this.toString();
  private final String connectionId;
  private static final String DEFAULT_JDBC_TOKEN_VALUE = "Google-BigQuery-JDBC-Driver";
  private static final String DEFAULT_VERSION = "0.0.0";
  // Canonical spelling of the BigQuery session_id connection property key.
  static final String SESSION_ID_KEY = "session_id";
  private static final String SESSION_EXPIRED_REASON = "resourcesExceeded";
  private static final String SESSION_NOT_FOUND_REASON = "notFound";
  private static final Set<String> SAFE_TO_LOG_PROPERTIES =
      ImmutableSortedSet.orderedBy(String.CASE_INSENSITIVE_ORDER)
          .add(
              BigQueryJdbcUrlUtility.PROJECT_ID_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.DEFAULT_DATASET_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LOCATION_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_HTAPI_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.UNSUPPORTED_HTAPI_FALLBACK_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.HTAPI_MIN_TABLE_SIZE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.HTAPI_ACTIVATION_RATIO_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.KMS_KEY_NAME_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.QUERY_PROPERTIES_NAME,
              BigQueryJdbcUrlUtility.ENABLE_SESSION_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_TIMESTAMP_PICOS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LOG_LEVEL_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LOG_PATH_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_ACCESS_TOKEN_READONLY_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.USE_QUERY_CACHE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.QUERY_DIALECT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ALLOW_LARGE_RESULTS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LARGE_RESULTS_TABLE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LARGE_RESULTS_DATASET_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.DESTINATION_DATASET_EXPIRATION_TIME_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.JOB_CREATION_MODE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.MAX_RESULTS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.PARTNER_TOKEN_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.METADATA_FETCH_THREAD_COUNT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.RETRY_TIMEOUT_IN_SECS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.JOB_TIMEOUT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.RETRY_INITIAL_DELAY_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.RETRY_MAX_DELAY_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ADDITIONAL_PROJECTS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.CONNECTION_POOL_SIZE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LISTENER_POOL_SIZE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_WRITE_API_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.SWA_APPEND_ROW_COUNT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.SWA_ACTIVATION_ROW_COUNT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.FILTER_TABLES_ON_DEFAULT_DATASET_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_PROJECT_DISCOVERY_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.REQUEST_GOOGLE_DRIVE_SCOPE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.SSL_TRUST_STORE_TYPE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.SSL_TRUST_STORE_PROVIDER_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.MAX_BYTES_BILLED_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.LABELS_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.REQUEST_REASON_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.HTTP_CONNECT_TIMEOUT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.HTTP_READ_TIMEOUT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.BYOID_AUDIENCE_URI_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.BYOID_POOL_USER_PROJECT_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.BYOID_SA_IMPERSONATION_URI_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.BYOID_SUBJECT_TOKEN_TYPE_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.BYOID_TOKEN_URI_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_EMAIL_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_CHAIN_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_SCOPES_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_SA_IMPERSONATION_TOKEN_LIFETIME_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_SA_EMAIL_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PATH_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.OAUTH_CLIENT_ID_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.GCP_TELEMETRY_PROJECT_ID_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_GCP_TRACE_EXPORTER_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_GCP_LOG_EXPORTER_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.USE_GLOBAL_OTEL_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ENABLE_GRAPH_METADATA_PROPERTY_NAME)
          .build();
  private HeaderProvider headerProvider;
  BigQueryReadClient bigQueryReadClient = null;
  BigQueryWriteClient bigQueryWriteClient = null;
  BigQuery bigQuery;
  String connectionUrl;
  Set<Statement> openStatements;
  volatile boolean autoCommit;
  int transactionIsolation;
  final List<SQLWarning> sqlWarnings;
  String catalog;
  String gcpTelemetryCredentials;
  String gcpTelemetryProjectId;
  int holdability = ResultSet.CLOSE_CURSORS_AT_COMMIT;
  long retryTimeoutInSeconds;
  Duration retryTimeoutDuration;
  long retryInitialDelayInSeconds;
  Duration retryInitialDelayDuration;
  long retryMaxDelayInSeconds;
  Duration retryMaxDelayDuration;
  // transactionStarted is false by default.
  // when autocommit is false transaction starts and session is initialized.
  volatile boolean transactionStarted;
  volatile boolean isClosed;
  private volatile boolean closeInitiated = false;
  private final Object closeStateLock = new Object();
  private final Object lifecycleLock = new Object();
  DatasetId defaultDataset;
  String location;
  boolean enableHighThroughputAPI;
  int highThroughputMinTableSize;
  int highThroughputActivationRatio;
  boolean enableSession;
  boolean enableTimestampPicos;
  boolean enableProjectDiscovery;
  private List<String> discoveredProjectsCache;
  boolean unsupportedHTAPIFallback;
  boolean useQueryCache;
  String queryDialect;
  int metadataFetchThreadCount;
  boolean allowLargeResults;
  String destinationTable;
  String destinationDataset;
  long destinationDatasetExpirationTime;
  String kmsKeyName;
  String universeDomain;
  Map<String, String> authProperties;
  Map<String, String> overrideProperties;
  Map<String, String> proxyProperties;
  Credentials credentials;
  boolean useStatelessQueryMode;
  int numBufferedRows;
  HttpTransportOptions httpTransportOptions;
  TransportChannelProvider transportChannelProvider;
  long maxResults;
  long jobTimeoutInSeconds;
  boolean enableWriteAPI;
  int writeAPIActivationRowCount;
  int writeAPIAppendRowCount;
  int requestGoogleDriveScope;
  String additionalProjects;
  boolean filterTablesOnDefaultDataset;
  String sslTrustStorePath;
  String sslTrustStorePassword;
  String sslTrustStoreType;
  String sslTrustStoreProvider;
  long maxBytesBilled;
  Map<String, String> labels;
  Integer httpConnectTimeout;
  Integer httpReadTimeout;
  String requestReason;
  Long connectionPoolSize;
  Long listenerPoolSize;
  String partnerToken;
  boolean enableGcpTraceExporter;
  boolean enableGcpLogExporter;
  OpenTelemetry customOpenTelemetry;
  boolean useGlobalOpenTelemetry;
  boolean enableGraphMetadata;
  private OpenTelemetry openTelemetry;
  private Context otelContext;
  Tracer tracer =
      OpenTelemetry.noop().getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME);

  private volatile DatabaseMetaData databaseMetaData;
  private final Object metaDataLock = new Object();

  // A Connection may be used from several threads; compareAndSet keeps the adoption signal at
  // exactly one record per connection without a lock.
  private final AtomicBoolean metadataRetrievalRecorded = new AtomicBoolean();
  Boolean reqGoogleDriveScope;
  private final Properties clientInfo = new Properties();
  private boolean isReadOnlyTokenUsed = false;
  private final ExecutorService metadataExecutor;
  private final ExecutorService queryExecutor;
  private final SessionState initialSessionState;

  /**
   * All session-scoped state, published as a single immutable snapshot.
   *
   * <p>Never null; starts out as an empty, session-less state.
   */
  private final AtomicReference<SessionState> sessionState =
      new AtomicReference<>(new SessionState(null, Collections.emptyList(), false));

  static String sanitizeForLog(String value) {
    if (value == null) {
      return null;
    }
    StringBuilder sb = null;
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      if (c < 0x20 || c == 0x7F) {
        if (sb == null) {
          sb = new StringBuilder(value.length()).append(value, 0, i);
        }
        sb.append('?');
      } else if (sb != null) {
        sb.append(c);
      }
    }
    return sb == null ? value : sb.toString();
  }

  /**
   * Returns whether {@code propertyName} is in the fail-closed {@link #SAFE_TO_LOG_PROPERTIES}
   * allowlist. Any unknown or sensitive property returns {@code false}.
   */
  static boolean isSafeToLogProperty(String propertyName) {
    return propertyName != null && SAFE_TO_LOG_PROPERTIES.contains(propertyName);
  }

  static String maskPropertyValue(String key, Object value) {
    if (value == null) {
      return null;
    }
    if (!isSafeToLogProperty(key)) {
      return "*****";
    }
    return sanitizeForLog(String.valueOf(value));
  }

  BigQueryConnection(String url) throws SQLException {
    this(url, DataSource.fromUrl(url));
  }

  BigQueryConnection(String url, DataSource ds) throws SQLException {
    this.connectionId = UUID.randomUUID().toString();
    Baggage baggage =
        Baggage.builder()
            .put(BigQueryJdbcOpenTelemetry.CONNECTION_ID_BAGGAGE_KEY, this.connectionId)
            .build();
    this.otelContext = Context.current().with(baggage);
    String rawLogLevel = ds.getLogLevel();
    if (rawLogLevel == null) {
      rawLogLevel = System.getenv(BigQueryJdbcUrlUtility.LOG_LEVEL_ENV_VAR);
    }
    String connLogPath =
        BigQueryJdbcUrlUtility.resolveEffectiveLogPath(
            ds.getLogPath(),
            System.getenv(BigQueryJdbcUrlUtility.LOG_PATH_ENV_VAR),
            rawLogLevel != null && !ds.getEnableGcpLogExporter());
    BigQueryJdbcRootLogger.registerConnection(this.connectionId, rawLogLevel, connLogPath);
    boolean initialized = false;
    ExecutorService createdQueryExecutor = null;
    ExecutorService createdMetadataExecutor = null;
    try (BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(this.connectionId)) {
      // DatabaseMetaData.getURL() exposes only the connection endpoint, never connection
      // properties, whether the connection came from Driver, DataSource, or the constructor.
      this.connectionUrl = BigQueryJdbcUrlUtility.sanitizeUrlForDisplay(url);
      if (LOG.isLoggable(Level.CONFIG)) {
        LOG.config("Connection properties: %s", ds.toMaskedLogMap().toString());
      }
      this.openStatements = ConcurrentHashMap.newKeySet();
      this.autoCommit = true;
      this.sqlWarnings = new CopyOnWriteArrayList<>();
      if (ds.getLogPath() != null && !BigQueryJdbcUrlUtility.isUrlLogPathAllowed()) {
        this.sqlWarnings.add(
            new SQLWarning(
                String.format(
                    "Ignoring URL/Properties %s because system property %s is false.",
                    BigQueryJdbcUrlUtility.LOG_PATH_PROPERTY_NAME,
                    BigQueryJdbcUrlUtility.ALLOW_URL_LOG_PATH_SYSTEM_PROPERTY)));
      }
      this.transactionStarted = false;
      this.isClosed = false;

      this.labels = ds.getLabels() != null ? ds.getLabels() : new java.util.HashMap<>();
      this.maxBytesBilled = ds.getMaximumBytesBilled();
      this.gcpTelemetryCredentials = ds.getGcpTelemetryCredentials();
      this.gcpTelemetryProjectId = ds.getGcpTelemetryProjectId();
      this.retryTimeoutInSeconds = ds.getTimeout();
      this.retryTimeoutDuration = Duration.ofMillis(retryTimeoutInSeconds * 1000L);
      this.retryInitialDelayInSeconds = ds.getRetryInitialDelay();
      this.retryInitialDelayDuration = Duration.ofMillis(retryInitialDelayInSeconds * 1000L);
      this.retryMaxDelayInSeconds = ds.getRetryMaxDelay();
      this.retryMaxDelayDuration = Duration.ofMillis(retryMaxDelayInSeconds * 1000L);
      this.jobTimeoutInSeconds = ds.getJobTimeout();
      this.authProperties =
          BigQueryJdbcOAuthUtility.parseOAuthProperties(ds, this.connectionClassName);
      this.isReadOnlyTokenUsed = checkIsReadOnlyTokenUsed(this.authProperties);
      this.catalog = ds.getProjectId();
      this.universeDomain = ds.resolveUniverseDomain();

      this.overrideProperties = ds.parseOverrideProperties();
      // Only record an explicit URL/DataSource universeDomain in overrideProperties for non-JSON
      // credentials; JSON credentials always keep their own parsed universe_domain.
      String explicitUniverseDomain = ds.getUniverseDomain();
      if (explicitUniverseDomain != null) {
        this.overrideProperties.put(
            BigQueryJdbcUrlUtility.UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME, explicitUniverseDomain);
      }

      this.reqGoogleDriveScope =
          BigQueryJdbcUrlUtility.convertToBoolean(
              String.valueOf(ds.getRequestGoogleDriveScope()),
              BigQueryJdbcUrlUtility.REQUEST_GOOGLE_DRIVE_SCOPE_PROPERTY_NAME);

      this.proxyProperties =
          BigQueryJdbcProxyUtility.parseProxyProperties(ds, this.connectionClassName);

      this.sslTrustStorePath = ds.getSSLTrustStorePath();
      this.sslTrustStorePassword = ds.getSSLTrustStorePassword();
      this.sslTrustStoreType = ds.getSSLTrustStoreType();
      this.sslTrustStoreProvider = ds.getSSLTrustStoreProvider();
      this.httpConnectTimeout = ds.getHttpConnectTimeout();
      this.httpReadTimeout = ds.getHttpReadTimeout();

      this.httpTransportOptions =
          BigQueryJdbcProxyUtility.getHttpTransportOptions(
              proxyProperties,
              this.sslTrustStorePath,
              this.sslTrustStorePassword,
              this.sslTrustStoreType,
              this.sslTrustStoreProvider,
              this.httpConnectTimeout,
              this.httpReadTimeout,
              this.connectionClassName);

      HttpTransportFactory httpTransportFactory =
          this.httpTransportOptions != null
              ? this.httpTransportOptions.getHttpTransportFactory()
              : null;

      this.credentials =
          BigQueryJdbcOAuthUtility.getCredentials(
              authProperties,
              overrideProperties,
              this.reqGoogleDriveScope,
              httpTransportFactory,
              this.connectionClassName);
      BigQueryJdbcDiagnosticTelemetry.disableIfSuppressedOrOptedOut(ds, this.credentials);
      this.defaultDataset = BigQueryJdbcUrlUtility.parseDefaultDataset(ds.getDefaultDataset());
      this.location = ds.getLocation();
      this.enableHighThroughputAPI = ds.getEnableHighThroughputAPI();
      this.highThroughputMinTableSize = ds.getHighThroughputMinTableSize();
      this.highThroughputActivationRatio = ds.getHighThroughputActivationRatio();
      this.useQueryCache = ds.getUseQueryCache();
      this.useStatelessQueryMode = ds.getUseStatelessQueryMode();

      this.queryDialect = ds.getQueryDialect();
      this.allowLargeResults = ds.getAllowLargeResults();
      this.destinationTable = ds.getDestinationTable();
      this.destinationDataset = ds.getDestinationDataset();
      this.destinationDatasetExpirationTime = ds.getDestinationDatasetExpirationTime();
      this.kmsKeyName = ds.getKmsKeyName();
      this.transportChannelProvider =
          BigQueryJdbcProxyUtility.getTransportChannelProvider(
              proxyProperties,
              this.sslTrustStorePath,
              this.sslTrustStorePassword,
              this.sslTrustStoreType,
              this.sslTrustStoreProvider,
              this.connectionClassName);
      this.enableSession = ds.getEnableSession();
      this.enableTimestampPicos = ds.getEnableTimestampPicos();
      this.unsupportedHTAPIFallback = ds.getUnsupportedHTAPIFallback();
      this.maxResults = ds.getMaxResults();
      Map<String, String> queryPropertiesMap = ds.getQueryProperties();
      this.initialSessionState =
          new SessionState(
              getSessionPropertyFromQueryProperties(queryPropertiesMap),
              convertMapToConnectionPropertiesList(queryPropertiesMap),
              false);
      this.sessionState.set(this.initialSessionState);
      this.enableWriteAPI = ds.getEnableWriteAPI();
      this.writeAPIActivationRowCount = ds.getSwaActivationRowCount();
      this.writeAPIAppendRowCount = ds.getSwaAppendRowCount();

      this.additionalProjects = ds.getAdditionalProjects();

      this.filterTablesOnDefaultDataset = ds.getFilterTablesOnDefaultDataset();
      this.enableProjectDiscovery = ds.getEnableProjectDiscovery();
      this.requestGoogleDriveScope = ds.getRequestGoogleDriveScope();
      this.metadataFetchThreadCount = ds.getMetadataFetchThreadCount();
      this.requestReason = ds.getRequestReason();
      this.connectionPoolSize = ds.getConnectionPoolSize();
      this.listenerPoolSize = ds.getListenerPoolSize();
      this.partnerToken = ds.getPartnerToken();
      this.enableGraphMetadata = ds.getEnableGraphMetadata();

      this.headerProvider = createHeaderProvider();
      this.enableGcpTraceExporter = ds.getEnableGcpTraceExporter();
      this.enableGcpLogExporter = ds.getEnableGcpLogExporter();
      this.customOpenTelemetry = ds.getCustomOpenTelemetry();
      this.useGlobalOpenTelemetry = ds.getUseGlobalOpenTelemetry();
      this.openTelemetry = getOpenTelemetryInstance();
      this.bigQuery = getBigQueryConnection();
      // Cached pool executes queries immediately without queueing and reclaims all idle threads
      // when inactive, minimizing resources.
      createdQueryExecutor =
          BigQueryJdbcMdc.newCachedThreadPool(String.format("BQ-Query-%s", connectionId));
      this.queryExecutor = createdQueryExecutor;
      createdMetadataExecutor =
          BigQueryJdbcMdc.newFixedThreadPool(
              String.format("BQ-Metadata-%s", connectionId), this.metadataFetchThreadCount);
      this.metadataExecutor = createdMetadataExecutor;
      BigQueryJdbcRootLogger.trackConnectionLifecycle(this, this.connectionId);
      BigQueryJdbcDiagnosticTelemetry.initializeOrDisable(
          ds, this.proxyProperties, this.credentials);
      initialized = true;
    } finally {
      if (!initialized) {
        if (createdQueryExecutor != null) {
          createdQueryExecutor.shutdownNow();
        }
        if (createdMetadataExecutor != null) {
          createdMetadataExecutor.shutdownNow();
        }
        try (BigQueryJdbcMdc.MdcCloseable cleanupMdc =
            BigQueryJdbcMdc.registerInstance(this.connectionId)) {
          try {
            BigQueryJdbcOpenTelemetry.unregisterConnection(this.connectionId);
          } finally {
            BigQueryJdbcOpenTelemetry.releaseSdk(this.openTelemetry);
            this.openTelemetry = null;
          }
        } finally {
          BigQueryJdbcRootLogger.closeConnectionHandler(this.connectionId);
        }
      }
    }
  }

  String getLibraryVersion(Class<?> libraryClass) {
    LOG.finer("++enter++");
    String version = null;
    try (InputStream in =
        libraryClass.getResourceAsStream(
            "/com/google/cloud/bigquery/jdbc/dependencies.properties")) {
      if (in != null) {
        Properties props = new Properties();
        props.load(in);
        version = props.getProperty("version.jdbc");
      }
    } catch (IOException e) {
      LOG.warning("Failed to load dependencies.properties");
      return DEFAULT_VERSION;
    }

    return version != null ? version : DEFAULT_VERSION;
  }

  HeaderProvider createHeaderProvider() {
    String headerToken = DEFAULT_JDBC_TOKEN_VALUE + "/" + getLibraryVersion(this.getClass());
    if (this.partnerToken != null && !this.partnerToken.isEmpty()) {
      headerToken += this.partnerToken;
    }
    Map<String, String> headers = new java.util.HashMap<>();
    headers.put("user-agent", headerToken);
    if (this.requestReason != null) {
      headers.put("x-goog-request-reason", this.requestReason);
    }
    return FixedHeaderProvider.create(headers);
  }

  protected void addOpenStatements(Statement statement) {
    LOG.finer("Statement %s added to Connection %s.", statement, this);
    this.openStatements.add(statement);
  }

  BigQueryReadClient getBigQueryReadClient() {
    try {
      if (this.bigQueryReadClient == null) {
        this.bigQueryReadClient = getBigQueryReadClientConnection();
      }
    } catch (IOException e) {
      throw new BigQueryJdbcRuntimeException("Failed to initialize BigQueryReadClient", e);
    }
    return this.bigQueryReadClient;
  }

  BigQueryWriteClient getBigQueryWriteClient() throws BigQueryJdbcException {
    synchronized (this.lifecycleLock) {
      checkClosed();
      if (this.bigQueryWriteClient == null) {
        try {
          this.bigQueryWriteClient = getBigQueryWriteClientConnection();
        } catch (IOException e) {
          throw new BigQueryJdbcException("Failed to initialize BigQueryWriteClient", e);
        }
      }
      return this.bigQueryWriteClient;
    }
  }

  BigQuery getBigQuery() {
    return this.bigQuery;
  }

  String getConnectionUrl() {
    return connectionUrl;
  }

  @VisibleForTesting
  public String getConnectionId() {
    return this.connectionId;
  }

  /**
   * Creates and returns a new {@code Statement} object for executing BigQuery SQL queries
   *
   * @return a new {@code Statement} object
   * @see Connection#createStatement()
   */
  @Override
  public Statement createStatement() throws SQLException {
    checkClosed();
    BigQueryStatement currentStatement = new BigQueryStatement(this);
    LOG.fine("Statement %s created.", currentStatement);
    addOpenStatements(currentStatement);

    TelemetryManager.recordFeatureUsage(
        DriverFeature.DRIVER_FEATURE_CUSTOM, "DRIVER_FEATURE_REGULAR_STATEMENT");
    return currentStatement;
  }

  /**
   * Creates a {@code Statement} for the driver's own use (for example the {@code isValid}
   * health-check query). Identical to {@link #createStatement()} except that neither the statement
   * nor anything it executes is reported as user activity in usage telemetry.
   */
  BigQueryStatement createStatementInternal() throws SQLException {
    checkClosed();
    BigQueryStatement statement = new BigQueryStatement(this, false);
    LOG.fine("Internal Statement %s created.", statement);
    addOpenStatements(statement);
    return statement;
  }

  /**
   * Creates a {@code PreparedStatement} for the driver's own metadata queries. Identical to {@link
   * #prepareStatement(String)} except that neither the statement, its parameter bindings, nor
   * anything it executes is reported as user activity in usage telemetry.
   */
  BigQueryPreparedStatement prepareStatementInternal(String sql) throws SQLException {
    return prepareStatementInternal(sql, false);
  }

  BigQueryPreparedStatement prepareStatementInternal(String sql, boolean skipDryRun)
      throws SQLException {
    checkClosed();
    BigQueryPreparedStatement statement =
        new BigQueryPreparedStatement(this, sql, skipDryRun, false);
    LOG.fine("Internal Prepared Statement %s created.", statement);
    addOpenStatements(statement);
    return statement;
  }

  /**
   * Creates and returns a new {@code Statement} object for executing BigQuery SQL queries. This
   * method is similar to {@link BigQueryConnection#createStatement()}, but it overrides the type
   * and concurrency of the generated {@code ResultSet}.
   *
   * @throws SQLException if a BigQuery connection error occurs, if this method is called on a
   *     closed connection, or the given parameters are not {@code ResultSet} constants indicating
   *     type and concurrency.
   * @throws BigQueryJdbcSqlFeatureNotSupportedException if this method is not supported for the
   *     specified result set type and result set concurrency.
   * @see Connection#createStatement(int, int)
   * @see ResultSet
   */
  @Override
  public Statement createStatement(int resultSetType, int resultSetConcurrency)
      throws SQLException {
    checkClosed();
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("Unsupported createStatement feature.");
    }
    return createStatement();
  }

  /**
   * Creates and returns a new {@code Statement} object for executing BigQuery SQL queries. This
   * method is similar to {@link BigQueryConnection#createStatement()}, but it overrides the type,
   * concurrency, and holdability of the generated {@code ResultSet}.
   *
   * @throws SQLException if a BigQuery connection error occurs, if this method is called on a
   *     closed connection, or the given parameters are not {@code ResultSet} constants indicating
   *     type, concurrency, and holdability.
   * @throws BigQueryJdbcSqlFeatureNotSupportedException if this method is not supported for the
   *     specified result set type, result set holdability and result set concurrency.
   * @see Connection#createStatement(int, int, int)
   * @see ResultSet
   */
  @Override
  public Statement createStatement(
      int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
    checkClosed();
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY
        || resultSetHoldability != ResultSet.CLOSE_CURSORS_AT_COMMIT) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("Unsupported createStatement feature");
    }
    return createStatement();
  }

  @Override
  public PreparedStatement prepareStatement(String sql) throws SQLException {
    return prepareStatement(sql, false);
  }

  PreparedStatement prepareStatement(String sql, boolean skipDryRun) throws SQLException {
    checkClosed();
    PreparedStatement currentStatement = new BigQueryPreparedStatement(this, sql, skipDryRun);
    LOG.fine("Prepared Statement %s created.", currentStatement);
    addOpenStatements(currentStatement);

    TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_PREPARED_STATEMENT);

    return currentStatement;
  }

  @Override
  public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
    if (autoGeneratedKeys != Statement.NO_GENERATED_KEYS) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("autoGeneratedKeys is not supported");
    }
    return prepareStatement(sql);
  }

  @Override
  public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
    throw new BigQueryJdbcSqlFeatureNotSupportedException("autoGeneratedKeys is not supported");
  }

  @Override
  public PreparedStatement prepareStatement(
      String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability)
      throws SQLException {
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY
        || resultSetHoldability != ResultSet.CLOSE_CURSORS_AT_COMMIT) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("Unsupported prepareStatement feature");
    }
    return prepareStatement(sql);
  }

  @Override
  public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
      throws SQLException {
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException("Unsupported prepareStatement feature");
    }
    return prepareStatement(sql);
  }

  public DatasetId getDefaultDataset() throws BigQueryJdbcException {
    checkClosed();
    return this.defaultDataset;
  }

  String getDestinationDataset() {
    return this.destinationDataset;
  }

  String getDestinationTable() {
    return this.destinationTable;
  }

  long getDestinationDatasetExpirationTime() {
    return this.destinationDatasetExpirationTime;
  }

  String getKmsKeyName() {
    return this.kmsKeyName;
  }

  public String getLocation() throws BigQueryJdbcException {
    checkClosed();
    return this.location;
  }

  public Map<String, String> getAuthProperties() throws BigQueryJdbcException {
    checkClosed();
    return this.authProperties;
  }

  long getMaxResults() {
    return maxResults;
  }

  long getRetryTimeoutInSeconds() {
    return this.retryTimeoutInSeconds;
  }

  Duration getRetryTimeoutDuration() {
    return this.retryTimeoutDuration;
  }

  long getRetryInitialDelayInSeconds() {
    return this.retryInitialDelayInSeconds;
  }

  Duration getRetryInitialDelayDuration() {
    return this.retryInitialDelayDuration;
  }

  long getRetryMaxDelayInSeconds() {
    return this.retryMaxDelayInSeconds;
  }

  Duration getRetryMaxDelayDuration() {
    return this.retryMaxDelayDuration;
  }

  long getJobTimeoutInSeconds() {
    return this.jobTimeoutInSeconds;
  }

  long getMaxBytesBilled() {
    return this.maxBytesBilled;
  }

  Map<String, String> getLabels() {
    return this.labels;
  }

  List<ConnectionProperty> getQueryProperties() {
    return this.sessionState.get().queryProperties;
  }

  SessionState getSessionStateSnapshot() {
    return this.sessionState.get();
  }

  /**
   * Begins a transaction. <br>
   * The transaction ends when a {@link BigQueryConnection#commit()} or {@link
   * BigQueryConnection#rollback()} is made. <br>
   * For more information about transactions in BigQuery, see <a
   * href="https://cloud.google.com/bigquery/docs/transactions">Multi-statement transactions</a>.
   */
  private void beginTransaction() throws BigQueryJdbcException {
    LOG.finer("++enter++");
    SessionState snapshot = this.sessionState.get();
    QueryJobConfiguration.Builder transactionBeginJobConfig =
        QueryJobConfiguration.newBuilder("BEGIN TRANSACTION;");
    try {

      if (snapshot.sessionInfo != null) {
        transactionBeginJobConfig.setConnectionProperties(
            Collections.singletonList(snapshot.sessionInfo));
      } else {
        transactionBeginJobConfig.setCreateSession(true);
        markSessionCreatedByDriver();
      }
      TableResult transactionResult = this.bigQuery.query(transactionBeginJobConfig.build());
      initSessionInfo(transactionResult.getSessionInfo().getSessionId());
      this.transactionStarted = true;

      TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_TRANSACTIONS);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Failed to begin transaction", ex);
    }
  }

  /**
   * Establishes the session for this connection.
   *
   * <p>A connection's session is write-once: it is fixed either from a user-supplied {@code
   * session_id} at construction or by the first job that creates one, and does not change until the
   * connection closes. Repeat calls with the same id are no-ops. A call with a <em>different</em>
   * id is ignored and logged, because silently swapping the session would strand the original and
   * invalidate any open transaction.
   */
  void initSessionInfo(String sessionId) {
    LOG.finer("++enter++");
    if (sessionId == null || sessionId.isEmpty()) {
      return;
    }
    SessionState previous =
        this.sessionState.getAndUpdate(
            current ->
                current.sessionInfo == null
                    ? current.withSessionId(sessionId, current.createdByDriver)
                    : current);
    if (previous.sessionInfo == null) {
      LOG.info("Established session: %s", sessionId);
    } else if (!sessionId.equals(previous.sessionInfo.getValue())) {
      LOG.warning(
          "Ignoring attempt to change session from '%s' to '%s'; a connection's session is"
              + " immutable for its lifetime.",
          previous.sessionInfo.getValue(), sessionId);
    }
  }

  /**
   * Marks this connection's session as driver-owned, so that it is aborted when the connection
   * closes.
   *
   * <p>This is called when a job is configured with {@code createSession=true}, which is
   * necessarily <em>before</em> the session id is known. {@link #initSessionInfo} carries the flag
   * forward onto the session once BigQuery returns its id. If the job fails and no session is ever
   * established, the flag is harmless: {@link #close} aborts only when an id is also present.
   */
  void markSessionCreatedByDriver() {
    this.sessionState.updateAndGet(
        current ->
            current.createdByDriver
                ? current
                : new SessionState(current.sessionInfo, current.queryProperties, true));
  }

  public boolean isTransactionStarted() {
    return this.transactionStarted;
  }

  boolean isSessionEnabled() {
    return this.enableSession;
  }

  boolean isEnableTimestampPicos() {
    return this.enableTimestampPicos;
  }

  boolean isUnsupportedHTAPIFallback() {
    return this.unsupportedHTAPIFallback;
  }

  public ConnectionProperty getSessionInfoConnectionProperty() {
    return this.sessionState.get().sessionInfo;
  }

  boolean isSessionCreatedByDriver() {
    return this.sessionState.get().createdByDriver;
  }

  boolean isEnableHighThroughputAPI() {
    return this.enableHighThroughputAPI;
  }

  boolean isUseQueryCache() {
    return useQueryCache;
  }

  boolean getUseStatelessQueryMode() {
    return useStatelessQueryMode;
  }

  boolean isAllowLargeResults() {
    return allowLargeResults;
  }

  String getQueryDialect() {
    return queryDialect;
  }

  Integer getNumBufferedRows() {
    return numBufferedRows;
  }

  int getHighThroughputMinTableSize() {
    return highThroughputMinTableSize;
  }

  String getAdditionalProjects() {
    return this.additionalProjects;
  }

  int getHighThroughputActivationRatio() {
    return highThroughputActivationRatio;
  }

  boolean isFilterTablesOnDefaultDataset() {
    return this.filterTablesOnDefaultDataset;
  }

  int isRequestGoogleDriveScope() {
    return requestGoogleDriveScope;
  }

  int getMetadataFetchThreadCount() {
    return this.metadataFetchThreadCount;
  }

  boolean isEnableWriteAPI() {
    return enableWriteAPI;
  }

  int getWriteAPIActivationRowCount() {
    return writeAPIActivationRowCount;
  }

  int getWriteAPIAppendRowCount() {
    return writeAPIAppendRowCount;
  }

  String getSSLTrustStorePath() {
    return sslTrustStorePath;
  }

  String getSSLTrustStorePassword() {
    return sslTrustStorePassword;
  }

  Integer getHttpConnectTimeout() {
    return httpConnectTimeout;
  }

  Integer getHttpReadTimeout() {
    return httpReadTimeout;
  }

  Long getConnectionPoolSize() {
    return connectionPoolSize;
  }

  Long getListenerPoolSize() {
    return listenerPoolSize;
  }

  boolean isEnableGraphMetadata() {
    return this.enableGraphMetadata;
  }

  @Override
  public boolean isValid(int timeout) throws SQLException {
    if (timeout < 0) {
      throw new BigQueryJdbcException("timeout must be >= 0");
    }
    if (!isClosed()) {
      // Internal statement: a pool health-check must not count as user statements or SELECTs.
      try (Statement statement = createStatementInternal();
          ResultSet rs = statement.executeQuery("SELECT 1")) {
        LOG.finer("Running validation query");
        if (rs.next()) {
          if (rs.getInt(1) == 1) {
            return true;
          }
        }
      } catch (SQLException ex) {
        // Ignore
      }
    }
    return false;
  }

  @Override
  public void abort(Executor executor) throws SQLException {
    if (executor == null) {
      throw new BigQueryJdbcException("Executor cannot be null.");
    }
    synchronized (this.closeStateLock) {
      if (this.isClosed || this.closeInitiated) {
        return;
      }
      this.closeInitiated = true;
      try {
        executor.execute(
            () -> {
              this.isClosed = true;
              String previousConnectionId = BigQueryJdbcMdc.getConnectionId();
              try {
                BigQueryJdbcMdc.registerInstance(this.connectionId);
                LOG.fine("Aborting Connection %s", this);
                closeImpl();
              } catch (SQLException ex) {
                LOG.warning(ex, "Failed to release resources during connection abort");
              } finally {
                if (previousConnectionId != null
                    && !previousConnectionId.equals(this.connectionId)) {
                  BigQueryJdbcMdc.registerInstance(previousConnectionId);
                }
              }
            });
        this.isClosed = true;
      } catch (RuntimeException | Error ex) {
        if (!this.isClosed) {
          this.closeInitiated = false;
        }
        throw ex;
      }
    }
  }

  @Override
  public void setClientInfo(String name, String value) {
    if (value == null) {
      this.clientInfo.remove(name);
    } else {
      this.clientInfo.setProperty(name, value);
    }
  }

  @Override
  public String getClientInfo(String name) {
    return this.clientInfo.getProperty(name);
  }

  @Override
  public String getCatalog() {
    return this.catalog;
  }

  @Override
  public String nativeSQL(String sql) throws SQLException {
    checkClosed();
    return sql;
  }

  @Override
  public Properties getClientInfo() {
    return this.clientInfo;
  }

  @Override
  public void setClientInfo(Properties properties) {
    this.clientInfo.clear();
    if (properties != null) {
      this.clientInfo.putAll(properties);
    }
  }

  @Override
  public SQLWarning getWarnings() {
    Iterator<SQLWarning> iterator = this.sqlWarnings.iterator();
    return iterator.hasNext() ? iterator.next() : null;
  }

  @Override
  public void clearWarnings() {
    this.sqlWarnings.clear();
  }

  @Override
  public boolean getAutoCommit() throws SQLException {
    checkClosed();
    return this.autoCommit;
  }

  @Override
  public void setAutoCommit(boolean autoCommit) throws SQLException {
    checkClosed();
    checkIfEnabledSession("setAutoCommit");
    if (this.autoCommit == autoCommit) {
      return;
    }

    if (isTransactionStarted()) {
      commitTransaction();
    }

    this.autoCommit = autoCommit;
    if (!this.autoCommit) {
      beginTransaction();
    }

    if (autoCommit) {
      TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_AUTOCOMMIT_ENABLED);
    } else {
      TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_AUTOCOMMIT_DISABLED);
    }
  }

  @Override
  public void commit() throws SQLException {
    checkClosed();
    checkIfEnabledSession("commit");
    if (!isTransactionStarted()) {
      throw new BigQueryJdbcException(
          "Cannot commit without an active transaction. Please set setAutoCommit to false to start"
              + " a transaction.");
    }
    commitTransaction();
    if (!getAutoCommit()) {
      beginTransaction();
    }
  }

  @Override
  public void rollback() throws SQLException {
    checkClosed();
    checkIfEnabledSession("rollback");
    if (!isTransactionStarted()) {
      throw new BigQueryJdbcException(
          "Cannot rollback without an active transaction. Please set setAutoCommit to false to"
              + " start a transaction.");
    }
    rollbackImpl(!getAutoCommit());
  }

  private void rollbackImpl(boolean startNextTransaction) throws SQLException {
    try {
      QueryJobConfiguration transactionRollbackJobConfig =
          QueryJobConfiguration.newBuilder("ROLLBACK TRANSACTION;")
              .setConnectionProperties(
                  Collections.singletonList(this.sessionState.get().sessionInfo))
              .build();
      Job rollbackJob = this.bigQuery.create(JobInfo.of(transactionRollbackJobConfig));
      waitForTransactionJob(rollbackJob, "rollback");
      this.transactionStarted = false;
      if (startNextTransaction) {
        beginTransaction();
      }
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException("Failed to rollback transaction", ex);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted during rollback transaction", ex);
    }
  }

  private void waitForTransactionJob(Job job, String operationName)
      throws BigQueryJdbcException, InterruptedException {
    Job completedJob =
        this.retryTimeoutInSeconds > 0L
            ? job.waitFor(RetryOption.totalTimeoutDuration(this.retryTimeoutDuration))
            : job.waitFor();
    if (completedJob == null) {
      throw new BigQueryJdbcException(
          "Transaction " + operationName + " job no longer exists before completion.");
    }
    JobStatus status = completedJob.getStatus();
    if (status != null) {
      if (status.getState() != null && status.getState() != JobStatus.State.DONE) {
        throw new BigQueryJdbcException(
            "Timed out waiting for transaction " + operationName + " job to complete.");
      }
      if (status.getError() != null) {
        throw new BigQueryJdbcException(
            "Transaction " + operationName + " job failed: " + status.getError().getMessage());
      }
    }
  }

  /**
   * Resets mutable JDBC connection state, closes remaining open statements, rolls back any active
   * transaction without starting a follow-up transaction, and aborts any driver-created BigQuery
   * session before returning this physical connection for pooled reuse.
   */
  void resetForReuse() throws SQLException {
    try (BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(this.connectionId)) {
      LOG.finer("++enter++");
      synchronized (this.lifecycleLock) {
        checkClosed();
        boolean callerInterrupted = Thread.interrupted();
        try {
          SQLException exceptionToThrow = closeOpenStatements();

          this.autoCommit = true;
          boolean rollbackFailed = false;
          if (this.transactionStarted) {
            try {
              rollbackImpl(false);
            } catch (SQLException e) {
              rollbackFailed = true;
              exceptionToThrow = accumulateException(exceptionToThrow, e);
            }
          }

          boolean sessionAbortFailed = false;
          SessionState snapshot = this.sessionState.get();
          if (snapshot.sessionInfo != null && snapshot.createdByDriver) {
            try {
              abortSession(snapshot, true);
            } catch (SQLException e) {
              sessionAbortFailed = true;
              exceptionToThrow = accumulateException(exceptionToThrow, e);
            }
          }
          if (!rollbackFailed && !sessionAbortFailed) {
            this.sessionState.set(this.initialSessionState);
          }

          this.clientInfo.clear();
          this.sqlWarnings.clear();
          this.holdability = ResultSet.CLOSE_CURSORS_AT_COMMIT;

          if (exceptionToThrow != null) {
            throw exceptionToThrow;
          }
        } finally {
          if (callerInterrupted) {
            Thread.currentThread().interrupt();
          }
          LOG.finer("++exit++");
        }
      }
    }
  }

  private SQLException closeOpenStatements() {
    SQLException exceptionToThrow = null;
    for (Statement statement : new ArrayList<>(this.openStatements)) {
      try {
        statement.close();
      } catch (SQLException e) {
        exceptionToThrow = accumulateException(exceptionToThrow, e);
      }
    }
    this.openStatements.clear();
    return exceptionToThrow;
  }

  private static SQLException accumulateException(SQLException current, SQLException next) {
    if (current == null) {
      return next;
    }
    if (current != next) {
      current.addSuppressed(next);
    }
    return current;
  }

  /**
   * Returns metadata about this BigQuery connection.
   *
   * <p>{@link DatabaseMetaData#getURL()} returns only the sanitized {@code jdbc:bigquery:}
   * connection endpoint with all connection properties stripped (prefixes containing {@code =},
   * {@code ?}, or {@code @} collapse to {@code jdbc:bigquery:}). Use {@link #getCatalog()} for
   * {@code ProjectId}, or {@link java.sql.Connection#unwrap(java.lang.Class)
   * unwrap(BigQueryConnection.class)} to read {@link #getDefaultDataset()} and {@link
   * #getLocation()}.
   */
  @Override
  public DatabaseMetaData getMetaData() throws SQLException {
    checkClosed();
    DatabaseMetaData metaData = getMetaDataInternal();
    // Adoption signal, recorded once per connection on the first user call. Tied to this flag
    // rather than to instance creation so the driver's own startup lookup does not consume it.
    if (this.metadataRetrievalRecorded.compareAndSet(false, true)) {
      TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_METADATA_RETRIEVAL);
    }
    return metaData;
  }

  /**
   * Same instance as {@link #getMetaData()} without the usage-telemetry record. Driver-internal.
   */
  DatabaseMetaData getMetaDataInternal() {
    DatabaseMetaData result = this.databaseMetaData;
    if (result == null) {
      synchronized (this.metaDataLock) {
        result = this.databaseMetaData;
        if (result == null) {
          result = new BigQueryDatabaseMetaData(this);
          this.databaseMetaData = result;
        }
      }
    }
    return result;
  }

  @Override
  public int getTransactionIsolation() {
    return Connection.TRANSACTION_SERIALIZABLE;
  }

  @Override
  public void setTransactionIsolation(int level) throws SQLException {
    if (level != Connection.TRANSACTION_SERIALIZABLE) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "Unsupported transaction isolation level");
    }
    this.transactionIsolation = level;
  }

  @Override
  public int getHoldability() {
    return this.holdability;
  }

  @Override
  public void setHoldability(int holdability) throws SQLException {
    if (holdability != ResultSet.CLOSE_CURSORS_AT_COMMIT) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "CLOSE_CURSORS_AT_COMMIT not supported");
    }
    this.holdability = holdability;
  }

  /**
   * Releases this {@code BigQueryConnection} object's BigQuery resources immediately instead of
   * waiting for them to be automatically released.
   *
   * @throws SQLException if a BigQuery access error occurs
   * @see Connection#close()
   */
  @Override
  public void close() throws SQLException {
    synchronized (this.closeStateLock) {
      if (this.isClosed || this.closeInitiated) {
        return;
      }
      this.closeInitiated = true;
    }

    String previousConnectionId = BigQueryJdbcMdc.getConnectionId();
    try {
      BigQueryJdbcMdc.registerInstance(this.connectionId);
      LOG.fine("Closing Connection %s", this);
      closeImpl();
    } finally {
      if (previousConnectionId != null && !previousConnectionId.equals(this.connectionId)) {
        BigQueryJdbcMdc.registerInstance(previousConnectionId);
      }
    }
  }

  private void closeImpl() throws SQLException {
    synchronized (this.lifecycleLock) {
      SQLException exceptionToThrow = null;
      boolean callerInterrupted = Thread.interrupted();
      try {
        if (this.bigQueryReadClient != null) {
          this.bigQueryReadClient.shutdown();
        }
        if (this.bigQueryWriteClient != null) {
          this.bigQueryWriteClient.shutdown();
        }
        if (this.metadataExecutor != null) {
          this.metadataExecutor.shutdown();
        }
        if (this.queryExecutor != null) {
          this.queryExecutor.shutdown();
        }

        exceptionToThrow = closeOpenStatements();

        if (isTransactionStarted()) {
          try {
            rollbackImpl(false);
          } catch (SQLException e) {
            exceptionToThrow = accumulateException(exceptionToThrow, e);
          }
        }

        SessionState snapshot = this.sessionState.get();
        if (snapshot.sessionInfo != null && snapshot.createdByDriver) {
          try {
            abortSession(snapshot, false);
          } catch (SQLException e) {
            exceptionToThrow = accumulateException(exceptionToThrow, e);
          }
        }

        boolean interrupted = callerInterrupted || Thread.currentThread().isInterrupted();
        InterruptedException terminationInterruptedException = null;

        try {
          if (this.bigQueryReadClient != null) {
            if (interrupted) {
              this.bigQueryReadClient.shutdownNow();
            } else {
              this.bigQueryReadClient.awaitTermination(1, TimeUnit.MINUTES);
            }
          }
          if (this.bigQueryWriteClient != null) {
            if (interrupted) {
              this.bigQueryWriteClient.shutdownNow();
            } else {
              this.bigQueryWriteClient.awaitTermination(1, TimeUnit.MINUTES);
            }
          }
          if (this.metadataExecutor != null) {
            if (interrupted || !this.metadataExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
              this.metadataExecutor.shutdownNow();
            }
          }
          if (this.queryExecutor != null) {
            if (interrupted || !this.queryExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
              this.queryExecutor.shutdownNow();
            }
          }
        } catch (InterruptedException e) {
          interrupted = true;
          terminationInterruptedException = e;
          if (this.bigQueryReadClient != null) {
            this.bigQueryReadClient.shutdownNow();
          }
          if (this.bigQueryWriteClient != null) {
            this.bigQueryWriteClient.shutdownNow();
          }
          if (this.metadataExecutor != null) {
            this.metadataExecutor.shutdownNow();
          }
          if (this.queryExecutor != null) {
            this.queryExecutor.shutdownNow();
          }
        } finally {
          try {
            if (this.bigQueryReadClient != null) {
              this.bigQueryReadClient.close();
            }
          } finally {
            if (this.bigQueryWriteClient != null) {
              this.bigQueryWriteClient.close();
            }
          }
        }

        if (interrupted) {
          Thread.currentThread().interrupt();
        }
        if (terminationInterruptedException != null) {
          exceptionToThrow =
              accumulateException(
                  exceptionToThrow,
                  new BigQueryJdbcException(
                      "Interrupted during close", terminationInterruptedException));
        }
      } catch (ConcurrentModificationException ex) {
        throw new BigQueryJdbcException("Concurrent modification during close", ex);
      } finally {
        this.isClosed = true;
        if (callerInterrupted) {
          Thread.currentThread().interrupt();
        }
        try {
          try {
            BigQueryJdbcOpenTelemetry.unregisterConnection(this.connectionId);
          } finally {
            BigQueryJdbcOpenTelemetry.releaseSdk(this.openTelemetry);
            this.openTelemetry = null;
          }
        } finally {
          if (this.connectionId.equals(BigQueryJdbcMdc.getConnectionId())) {
            BigQueryJdbcMdc.clear();
          }
          BigQueryJdbcRootLogger.closeConnectionHandler(this.connectionId);
        }
      }

      if (exceptionToThrow != null) {
        throw exceptionToThrow;
      }
    }
  }

  ExecutorService getExecutorService() {
    return this.queryExecutor;
  }

  ExecutorService getMetadataExecutor() {
    return this.metadataExecutor;
  }

  @Override
  public boolean isClosed() {
    return this.isClosed;
  }

  private void checkClosed() throws BigQueryJdbcException {
    if (this.isClosed || this.closeInitiated) {
      throw new BigQueryJdbcException("This " + getClass().getName() + " has been closed");
    }
  }

  private void checkIfEnabledSession(String methodName) throws BigQueryJdbcException {
    if (!this.enableSession) {
      throw new BigQueryJdbcException(
          String.format("Session needs to be enabled to use %s method.", methodName));
    }
  }

  private ConnectionProperty getSessionPropertyFromQueryProperties(
      Map<String, String> queryPropertiesMap) throws SQLException {
    LOG.finer("++enter++");

    if (queryPropertiesMap == null) {
      return null;
    }
    Map.Entry<String, String> match = null;
    for (Map.Entry<String, String> entry : queryPropertiesMap.entrySet()) {
      if (!isSessionIdKey(entry.getKey())) {
        continue;
      }
      if (match != null) {
        // HashMap iteration order is undefined, so picking one would be non-deterministic.
        throw new BigQueryJdbcException(
            String.format(
                "QueryProperties contains multiple '%s' entries differing only by case ('%s' and"
                    + " '%s'). Specify exactly one.",
                SESSION_ID_KEY, match.getKey(), entry.getKey()));
      }
      match = entry;
    }
    if (match == null) {
      return null;
    }
    if (!SESSION_ID_KEY.equals(match.getKey())) {
      LOG.warning(
          "Normalizing QueryProperties key '%s' to '%s'; BigQuery connection property keys are"
              + " case-sensitive.",
          match.getKey(), SESSION_ID_KEY);
    }
    return ConnectionProperty.newBuilder()
        .setKey(SESSION_ID_KEY)
        .setValue(match.getValue())
        .build();
  }

  private List<ConnectionProperty> convertMapToConnectionPropertiesList(
      Map<String, String> queryPropertiesMap) {
    LOG.finer("++enter++");
    List<ConnectionProperty> connectionProperties = new ArrayList<ConnectionProperty>();
    if (queryPropertiesMap != null) {
      for (Map.Entry<String, String> entry : queryPropertiesMap.entrySet()) {
        String key = isSessionIdKey(entry.getKey()) ? SESSION_ID_KEY : entry.getKey();
        connectionProperties.add(
            ConnectionProperty.newBuilder().setKey(key).setValue(entry.getValue()).build());
      }
    }
    return Collections.unmodifiableList(connectionProperties);
  }

  void removeStatement(Statement statement) {
    this.openStatements.remove(statement);
  }

  @VisibleForTesting
  TelemetryTransportConfig createTelemetryTransportConfig() {
    String effectiveProjectId =
        (this.gcpTelemetryProjectId != null) ? this.gcpTelemetryProjectId : this.catalog;
    return TelemetryTransportConfig.builder()
        .setProjectId(effectiveProjectId)
        .setTelemetryCredentials(this.gcpTelemetryCredentials)
        .setFallbackCredentials(this.credentials)
        .setUniverseDomain(this.universeDomain)
        .setAuthProperties(this.authProperties)
        .setOverrideProperties(this.overrideProperties)
        .setProxyProperties(this.proxyProperties)
        .setSslTrustStore(
            this.sslTrustStorePath,
            this.sslTrustStorePassword,
            this.sslTrustStoreType,
            this.sslTrustStoreProvider)
        .setHttpTransportFactory(this.httpTransportOptions.getHttpTransportFactory())
        .setTransportChannelProvider(this.transportChannelProvider)
        .build();
  }

  private OpenTelemetry getOpenTelemetryInstance() throws SQLException {
    BigQueryJdbcOpenTelemetry.ensureGlobalHandlerAttached();

    boolean hasExternalOtel = this.customOpenTelemetry != null || this.useGlobalOpenTelemetry;
    if (!hasExternalOtel) {
      validateTraceConfiguration(
          this.enableGcpTraceExporter,
          this.gcpTelemetryCredentials != null
              ? this.gcpTelemetryCredentials
              : resolveEffectiveCredentials());
    }

    TelemetryTransportConfig transportConfig = createTelemetryTransportConfig();

    OpenTelemetry openTelemetry =
        BigQueryJdbcOpenTelemetry.getOpenTelemetry(
            this.useGlobalOpenTelemetry,
            this.enableGcpTraceExporter,
            this.enableGcpLogExporter,
            this.customOpenTelemetry,
            transportConfig);
    this.openTelemetry = openTelemetry;

    GcpLogWriter localLogWriter = null;
    if (this.enableGcpLogExporter && !hasExternalOtel) {
      localLogWriter = GcpLogWriter.create(this.headerProvider, transportConfig);
    }

    if (this.enableGcpLogExporter || hasExternalOtel) {
      BigQueryJdbcOpenTelemetry.registerConnection(
          this.connectionId,
          openTelemetry,
          localLogWriter,
          this.enableGcpLogExporter && !hasExternalOtel);
    }

    return openTelemetry;
  }

  private String resolveEffectiveCredentials() {
    if (this.gcpTelemetryCredentials != null) {
      return this.gcpTelemetryCredentials;
    }

    String authTypeStr = this.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME);
    if (!BigQueryJdbcOAuthUtility.AuthType.GOOGLE_SERVICE_ACCOUNT.name().equals(authTypeStr)) {
      return null;
    }

    String pvtKey = this.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PROPERTY_NAME);
    if (pvtKey != null) {
      return pvtKey;
    }

    return this.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_PVT_KEY_PATH_PROPERTY_NAME);
  }

  private void validateTraceConfiguration(boolean isTraceEnabled, String effectiveCredentials)
      throws BigQueryJdbcException {
    if (isTraceEnabled && effectiveCredentials == null) {
      String authTypeStr = this.authProperties.get(BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME);
      if (!BigQueryJdbcOAuthUtility.AuthType.GOOGLE_SERVICE_ACCOUNT.name().equals(authTypeStr)
          && !BigQueryJdbcOAuthUtility.AuthType.APPLICATION_DEFAULT_CREDENTIALS
              .name()
              .equals(authTypeStr)
          && !BigQueryJdbcOAuthUtility.AuthType.EXTERNAL_ACCOUNT_AUTH.name().equals(authTypeStr)) {
        throw new BigQueryJdbcException(
            "Exporting traces to Google Cloud is only supported when using Application Default"
                + " Credentials (ADC), Service Account, or External Account authentication.");
      }
    }
  }

  private BigQuery getBigQueryConnection() {
    BigQueryOptions.Builder bigQueryOptions = BigQueryOptions.newBuilder();
    if (this.retryTimeoutInSeconds > 0L
        || (this.retryInitialDelayInSeconds > 0L && this.retryMaxDelayInSeconds > 0L)) {
      RetrySettings.Builder retry_settings_builder = RetrySettings.newBuilder();
      if (this.retryTimeoutInSeconds > 0L) {
        retry_settings_builder.setTotalTimeoutDuration(this.retryTimeoutDuration);
      }
      if (this.retryInitialDelayInSeconds > 0L && this.retryMaxDelayInSeconds > 0L) {
        retry_settings_builder.setInitialRetryDelayDuration(retryInitialDelayDuration);
        retry_settings_builder.setMaxRetryDelayDuration(retryMaxDelayDuration);
      }
      bigQueryOptions.setRetrySettings(retry_settings_builder.build());
    }

    // Default FLOAT64 timestamps lose microseconds far from the epoch. ISO8601_STRING is the only
    // format carrying picoseconds; BigQuery rejects it combined with useInt64Timestamp.
    bigQueryOptions.setDataFormatOptions(
        this.enableTimestampPicos
            ? DataFormatOptions.newBuilder()
                .timestampFormatOptions(DataFormatOptions.TimestampFormatOptions.ISO8601_STRING)
                .build()
            : DataFormatOptions.newBuilder().useInt64Timestamp(true).build());

    if (this.catalog != null) {
      bigQueryOptions.setProjectId(this.catalog);
    }
    if (this.credentials != null) {
      bigQueryOptions.setCredentials(this.credentials);
    }
    if (this.location != null) {
      bigQueryOptions.setLocation(this.location);
    }
    if (this.overrideProperties.containsKey(
        BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME)) {
      bigQueryOptions.setHost(
          this.overrideProperties.get(
              BigQueryJdbcUrlUtility.BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME));
    }
    if (this.universeDomain != null) {
      bigQueryOptions.setUniverseDomain(this.universeDomain);
    }
    if (this.httpTransportOptions != null) {
      bigQueryOptions.setTransportOptions(this.httpTransportOptions);
    }
    if (this.enableGcpTraceExporter
        || this.customOpenTelemetry != null
        || this.useGlobalOpenTelemetry) {
      Tracer sdkTracer = this.openTelemetry.getTracer(BigQueryJdbcOpenTelemetry.BIGQUERY_NAMESPACE);
      bigQueryOptions.setOpenTelemetryTracer(sdkTracer);
      bigQueryOptions.setEnableOpenTelemetryTracing(true);
      this.tracer =
          this.openTelemetry.getTracer(BigQueryJdbcOpenTelemetry.INSTRUMENTATION_SCOPE_NAME);
    }

    BigQueryOptions options = bigQueryOptions.setHeaderProvider(this.headerProvider).build();
    options.setDefaultJobCreationMode(
        this.useStatelessQueryMode
            ? JobCreationMode.JOB_CREATION_OPTIONAL
            : JobCreationMode.JOB_CREATION_REQUIRED);

    return options.getService();
  }

  private BigQueryReadClient getBigQueryReadClientConnection() throws IOException {
    BigQueryReadSettings.Builder bigQueryReadSettings =
        BigQueryReadSettings.newBuilder().setHeaderProvider(this.headerProvider);
    if (getRetrySettings() != null) {
      bigQueryReadSettings.createReadSessionSettings().setRetrySettings(getRetrySettings());
    }
    if (this.catalog != null) {
      bigQueryReadSettings.setQuotaProjectId(this.catalog);
    }
    if (this.credentials != null) {
      CredentialsProvider fixedProvider =
          FixedCredentialsProvider.create(
              scopeStorageCredentials(
                  this.credentials, BigQueryReadSettings.getDefaultServiceScopes()));
      bigQueryReadSettings.setCredentialsProvider(fixedProvider);
    }
    if (this.overrideProperties.containsKey(
        BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME)) {
      bigQueryReadSettings.setEndpoint(
          this.overrideProperties.get(
              BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME));
    }
    if (this.universeDomain != null) {
      bigQueryReadSettings.setUniverseDomain(this.universeDomain);
    }
    TransportChannelProvider activeProvider = this.transportChannelProvider;
    if (activeProvider == null) {
      InstantiatingGrpcChannelProvider.Builder builder =
          BigQueryReadSettings.defaultGrpcTransportProviderBuilder();
      if (this.enableGcpTraceExporter
          || this.customOpenTelemetry != null
          || this.useGlobalOpenTelemetry) {
        GrpcOpenTelemetry grpcOpenTelemetry =
            GrpcOpenTelemetry.newBuilder().sdk(this.openTelemetry).build();
        builder.setChannelConfigurator(
            b -> {
              grpcOpenTelemetry.configureChannelBuilder((ManagedChannelBuilder) b);
              return b;
            });
      }
      activeProvider = builder.build();
    }

    if (activeProvider instanceof InstantiatingGrpcChannelProvider) {
      activeProvider =
          ((InstantiatingGrpcChannelProvider) activeProvider)
              .toBuilder()
                  .setKeepAliveTimeDuration(java.time.Duration.ofSeconds(10))
                  .setKeepAliveTimeoutDuration(java.time.Duration.ofSeconds(5))
                  .setKeepAliveWithoutCalls(true)
                  .build();
    }

    bigQueryReadSettings.setTransportChannelProvider(activeProvider);

    if (this.enableGcpTraceExporter
        || this.customOpenTelemetry != null
        || this.useGlobalOpenTelemetry) {
      bigQueryReadSettings.setOpenTelemetryTracerProvider(this.openTelemetry.getTracerProvider());
      bigQueryReadSettings.setEnableOpenTelemetryTracing(true);
    }

    return BigQueryReadClient.create(bigQueryReadSettings.build());
  }

  private BigQueryWriteClient getBigQueryWriteClientConnection() throws IOException {
    BigQueryWriteSettings.Builder bigQueryWriteSettings =
        BigQueryWriteSettings.newBuilder().setHeaderProvider(this.headerProvider);
    if (getRetrySettings() != null) {
      bigQueryWriteSettings.createWriteStreamSettings().setRetrySettings(getRetrySettings());
    }
    if (this.catalog != null) {
      bigQueryWriteSettings.setQuotaProjectId(this.catalog);
    }
    if (this.credentials != null) {
      CredentialsProvider fixedProvider =
          FixedCredentialsProvider.create(
              scopeStorageCredentials(
                  this.credentials, BigQueryWriteSettings.getDefaultServiceScopes()));
      bigQueryWriteSettings.setCredentialsProvider(fixedProvider);
    }
    // Same endpoint as READ API
    if (this.overrideProperties.containsKey(
        BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME)) {
      bigQueryWriteSettings.setEndpoint(
          this.overrideProperties.get(
              BigQueryJdbcUrlUtility.HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME));
    }
    if (this.universeDomain != null) {
      bigQueryWriteSettings.setUniverseDomain(this.universeDomain);
    }
    if (this.transportChannelProvider != null) {
      bigQueryWriteSettings.setTransportChannelProvider(this.transportChannelProvider);
    }

    return BigQueryWriteClient.create(bigQueryWriteSettings.build());
  }

  static Credentials scopeStorageCredentials(Credentials credentials, List<String> defaultScopes) {
    Credentials scopedCredentials = credentials;
    if (scopedCredentials instanceof GoogleCredentials
        && ((GoogleCredentials) scopedCredentials).createScopedRequired()) {
      scopedCredentials = ((GoogleCredentials) scopedCredentials).createScoped(defaultScopes);
    }
    if (scopedCredentials instanceof ServiceAccountCredentials) {
      scopedCredentials =
          ((ServiceAccountCredentials) scopedCredentials).createWithUseJwtAccessWithScope(true);
    }
    return scopedCredentials;
  }

  RetrySettings getRetrySettings() {
    RetrySettings.Builder retrySettingsBuilder = null;

    if (this.retryTimeoutInSeconds > 0L
        || (this.retryInitialDelayInSeconds > 0L && this.retryMaxDelayInSeconds > 0L)) {
      retrySettingsBuilder = RetrySettings.newBuilder();
      if (this.retryTimeoutInSeconds > 0L) {
        retrySettingsBuilder.setTotalTimeoutDuration(this.retryTimeoutDuration);
      }
      if (this.retryInitialDelayInSeconds > 0L && this.retryMaxDelayInSeconds > 0L) {
        retrySettingsBuilder.setInitialRetryDelayDuration(retryInitialDelayDuration);
        retrySettingsBuilder.setMaxRetryDelayDuration(retryMaxDelayDuration);
      }
    }
    return retrySettingsBuilder == null ? null : retrySettingsBuilder.build();
  }

  private void commitTransaction() throws BigQueryJdbcException {
    try {
      QueryJobConfiguration transactionCommitJobConfig =
          QueryJobConfiguration.newBuilder("COMMIT TRANSACTION;")
              .setConnectionProperties(
                  Collections.singletonList(this.sessionState.get().sessionInfo))
              .build();
      Job commitJob = this.bigQuery.create(JobInfo.of(transactionCommitJobConfig));
      waitForTransactionJob(commitJob, "commit");
      this.transactionStarted = false;
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException("Failed to commit transaction", ex);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted during commitTransaction", ex);
    }
  }

  private void abortSession(SessionState snapshot, boolean throwOnError)
      throws BigQueryJdbcException {
    boolean clearLocalSession = false;
    try {
      LOG.fine("Aborting session: %s", snapshot.sessionInfo.getValue());
      QueryJobConfiguration abortSessionJobConfig =
          QueryJobConfiguration.newBuilder("CALL BQ.ABORT_SESSION();")
              .setConnectionProperties(Collections.singletonList(snapshot.sessionInfo))
              .build();
      this.bigQuery.query(abortSessionJobConfig);
      clearLocalSession = true;
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BigQueryJdbcException("Interrupted during session abort", ex);
    } catch (BigQueryException ex) {
      // Keep failing when rollback failed so closeImpl() still retries rollback.
      if (throwOnError
          && !this.transactionStarted
          && isSessionAlreadyEnded(ex, snapshot.sessionInfo.getValue())) {
        LOG.fine("Session already ended during abort.");
        clearLocalSession = true;
        return;
      }
      if (throwOnError) {
        throw new BigQueryJdbcException("Failed to abort session", ex);
      }
      LOG.warning(
          ex,
          "Failed to abort session during session abort (session may have already ended): %s",
          ex.getMessage());
      clearLocalSession = true;
    } finally {
      if (clearLocalSession) {
        this.sessionState.updateAndGet(SessionState::withoutSession);
        this.transactionStarted = false;
      }
    }
  }

  private static boolean isSessionAlreadyEnded(BigQueryException ex, String sessionId) {
    BigQueryError error = ex.getError();
    if (error == null || ex.getErrors().size() != 1) {
      return false;
    }
    // BigQueryException(List<BigQueryError>) uses code 0 for job/query-response errors.
    int code = ex.getCode();
    String reason = error.getReason();
    String message = error.getMessage();
    if (SESSION_EXPIRED_REASON.equals(reason)
        && (code == HttpURLConnection.HTTP_BAD_REQUEST || code == 0)) {
      return ("Session " + sessionId + " has expired and is no longer available.").equals(message);
    }
    return SESSION_NOT_FOUND_REASON.equals(reason)
        && (code == HttpURLConnection.HTTP_NOT_FOUND || code == 0)
        && ("Not found: Session " + sessionId).equals(message);
  }

  @Override
  public CallableStatement prepareCall(String sql) throws SQLException {
    checkClosed();
    CallableStatement currentStatement = new BigQueryCallableStatement(this, sql);
    LOG.fine("Callable Statement %s created.", currentStatement);
    addOpenStatements(currentStatement);

    TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_CALLABLE_STATEMENT);

    return currentStatement;
  }

  @Override
  public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency)
      throws SQLException {
    checkClosed();
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "Unsupported CallableStatement feature");
    }
    return prepareCall(sql);
  }

  @Override
  public CallableStatement prepareCall(
      String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability)
      throws SQLException {
    checkClosed();
    if (resultSetType != ResultSet.TYPE_FORWARD_ONLY
        || resultSetConcurrency != ResultSet.CONCUR_READ_ONLY
        || resultSetHoldability != ResultSet.CLOSE_CURSORS_AT_COMMIT) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "Unsupported CallableStatement feature");
    }
    return prepareCall(sql);
  }

  public Tracer getTracer() {
    return this.tracer;
  }

  public Context getOtelContext() {
    return this.otelContext;
  }

  public String getPartnerToken() {
    return this.partnerToken;
  }

  public boolean isReadOnlyTokenUsed() {
    return this.isReadOnlyTokenUsed;
  }

  private boolean checkIsReadOnlyTokenUsed(Map<String, String> authProps) {
    String readonlyValue =
        authProps.get(BigQueryJdbcUrlUtility.OAUTH_ACCESS_TOKEN_READONLY_PROPERTY_NAME);
    if (readonlyValue != null) {
      return BigQueryJdbcUrlUtility.convertToBoolean(
          readonlyValue, BigQueryJdbcUrlUtility.OAUTH_ACCESS_TOKEN_READONLY_PROPERTY_NAME);
    }
    return false;
  }

  public boolean isEnableProjectDiscovery() {
    return this.enableProjectDiscovery;
  }

  public synchronized List<String> getDiscoveredProjects() throws SQLException {
    if (this.discoveredProjectsCache != null) {
      return this.discoveredProjectsCache;
    }

    try {
      BigQuery bigQuery = getBigQuery();
      List<String> projects = new ArrayList<>();
      Page<Project> projectPage = bigQuery.listProjects();
      for (Project project : projectPage.iterateAll()) {
        projects.add(project.getProjectId());
      }
      this.discoveredProjectsCache = ImmutableList.copyOf(projects);
    } catch (Exception e) {
      throw new BigQueryJdbcException("Failed to list all accessible projects.", e);
    }
    return this.discoveredProjectsCache;
  }

  @Override
  public <T> T unwrap(Class<T> iface) throws SQLException {
    if (iface.isInstance(this)) {
      return iface.cast(this);
    }
    throw new BigQueryJdbcException("Cannot unwrap to " + iface.getName());
  }

  @Override
  public boolean isWrapperFor(Class<?> iface) throws SQLException {
    return iface != null && iface.isInstance(this);
  }

  /** Returns whether {@code key} is the {@code session_id} property, ignoring case. */
  private static boolean isSessionIdKey(String key) {
    return SESSION_ID_KEY.equalsIgnoreCase(key);
  }

  /**
   * Immutable snapshot of session-scoped connection state.
   *
   * <p>Grouping these values into a single object lets them be published with one atomic write, so
   * a reader can never observe the session property updated without the matching {@code session_id}
   * entry in the query property list.
   */
  static final class SessionState {

    /** The active {@code session_id} property, or {@code null} when no session is active. */
    final ConnectionProperty sessionInfo;

    /** Unmodifiable properties, including {@code session_id} when a session is active. */
    final List<ConnectionProperty> queryProperties;

    /**
     * Whether the driver created the session and is therefore responsible for aborting it on close.
     * False by default, and for user-supplied sessions.
     */
    final boolean createdByDriver;

    SessionState(
        ConnectionProperty sessionInfo,
        List<ConnectionProperty> queryProperties,
        boolean createdByDriver) {
      this.sessionInfo = sessionInfo;
      this.queryProperties = queryProperties;
      this.createdByDriver = createdByDriver;
    }

    /** A state with no session and no query properties. Also the default for mocked connections. */
    static SessionState empty() {
      return new SessionState(null, Collections.emptyList(), false);
    }

    /**
     * Returns a copy of this state with {@code session_id} set to {@code sessionId}.
     *
     * <p>Only called when no session is active, so {@code queryProperties} cannot already contain a
     * {@code session_id} entry; duplicate case-variants are rejected at construction by {@code
     * getSessionPropertyFromQueryProperties}.
     */
    SessionState withSessionId(String sessionId, boolean createdByDriver) {
      ConnectionProperty session =
          ConnectionProperty.newBuilder().setKey(SESSION_ID_KEY).setValue(sessionId).build();
      List<ConnectionProperty> updated = new ArrayList<>(this.queryProperties.size() + 1);
      updated.addAll(this.queryProperties);
      updated.add(session);
      return new SessionState(session, Collections.unmodifiableList(updated), createdByDriver);
    }

    /** Returns a copy of this state with every {@code session_id} entry removed. */
    SessionState withoutSession() {
      List<ConnectionProperty> updated = new ArrayList<>(this.queryProperties.size());
      for (ConnectionProperty existing : this.queryProperties) {
        if (!isSessionIdKey(existing.getKey())) {
          updated.add(existing);
        }
      }
      return new SessionState(null, Collections.unmodifiableList(updated), false);
    }
  }
}

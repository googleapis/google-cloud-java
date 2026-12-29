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

import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.AuthenticationType;
import com.google.cloud.bigquery.jdbc.telemetry.v1.Status;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import com.google.cloud.bigquery.jdbc.utils.BigQueryJdbcVersionUtility;
import io.grpc.LoadBalancerRegistry;
import io.grpc.internal.PickFirstLoadBalancerProvider;
import io.opentelemetry.api.OpenTelemetry;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC {@link Driver} implementation for BigQuery.
 *
 * <p>Usage:
 *
 * <pre>
 *  String CONNECTION_URL = "jdbc:bigquery://https://www.googleapis.com/bigquery/v2:443"
 *            + "ProjectId=test;OAuthType=3""
 *  Connection connection = DriverManager.getConnection(CONNECTION_URL);
 * </pre>
 *
 * <p>Valid URLs take the form:
 *
 * <pre>
 *  jdbc:bigquery://{host}:{port};ProjectId={projectId};OAuthType={oAuthType};
 *  {property1}={value1};{property2}={value2};...
 * </pre>
 */
public class BigQueryDriver implements Driver {

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryDriver.class.getName());
  static BigQueryDriver registeredBigqueryJdbcDriver;

  static {
    try {
      register();
    } catch (SQLException e) {
      ExceptionInInitializerError ex =
          new ExceptionInInitializerError("Registering driver failed: " + e.getMessage());
      LOG.severe(ex.getMessage(), ex);
      throw ex;
    }
    LoadBalancerRegistry.getDefaultRegistry().register(new PickFirstLoadBalancerProvider());
  }

  public BigQueryDriver() {}

  static void register() throws SQLException {
    LOG.finest("++enter++");
    if (isRegistered()) {
      LOG.warning("Driver is already registered. It can only be registered once.");
    }

    DriverManager.registerDriver(LazyHolder.INSTANCE);
    BigQueryDriver.registeredBigqueryJdbcDriver = LazyHolder.INSTANCE;
  }

  static boolean isRegistered() {
    LOG.finest("++enter++");
    return registeredBigqueryJdbcDriver != null;
  }

  /**
   * @return the registered JDBC driver for BigQuery.
   * @throws IllegalStateException if the driver has not been registered.
   */
  public static BigQueryDriver getRegisteredDriver() throws IllegalStateException {
    LOG.finest("++enter++");
    if (isRegistered()) {
      return registeredBigqueryJdbcDriver;
    }
    IllegalStateException ex =
        new IllegalStateException(
            "Driver is not registered (or it has not been registered using Driver.register()"
                + " method)");
    LOG.severe(ex.getMessage(), ex);
    throw ex;
  }

  /**
   * Result of validating and normalizing caller-supplied {@link Properties} passed to {@link
   * Driver} methods without flattening them onto the JDBC URL.
   *
   * <p>"Normalized" here means:
   *
   * <ul>
   *   <li>Every key has been checked by {@link BigQueryJdbcUrlUtility#extractValidPropertyKey};
   *       keys containing delimiters ({@code ';'}, {@code '='}), control characters, or outer
   *       whitespace are ignored with a warning.
   *   <li>Case-insensitive known property names are mapped to their canonical names from {@link
   *       BigQueryJdbcUrlUtility#PROPERTY_NAME_MAP}.
   *   <li>Direct entries in the caller's {@link Properties} deterministically override any
   *       inherited parent defaults.
   *   <li>Unknown keys are truncated and log-sanitized separately so Phase 2 can log warnings once
   *       logging is active, and any {@link OpenTelemetry} instance under {@code
   *       customOpenTelemetry} is extracted out of band.
   * </ul>
   */
  static final class ValidatedConnectionProperties {
    final Map<String, String> canonicalProperties;
    final List<String> unknownPropertyKeys;
    final boolean hasIgnoredInvalidPropertyKeys;
    final OpenTelemetry customOpenTelemetry;
    final boolean hasUninspectedProperties;

    ValidatedConnectionProperties(
        Map<String, String> canonicalProperties,
        List<String> unknownPropertyKeys,
        boolean hasIgnoredInvalidPropertyKeys,
        OpenTelemetry customOpenTelemetry) {
      this(
          canonicalProperties,
          unknownPropertyKeys,
          hasIgnoredInvalidPropertyKeys,
          customOpenTelemetry,
          false);
    }

    ValidatedConnectionProperties(
        Map<String, String> canonicalProperties,
        List<String> unknownPropertyKeys,
        boolean hasIgnoredInvalidPropertyKeys,
        OpenTelemetry customOpenTelemetry,
        boolean hasUninspectedProperties) {
      this.canonicalProperties = Collections.unmodifiableMap(canonicalProperties);
      this.unknownPropertyKeys = Collections.unmodifiableList(unknownPropertyKeys);
      this.hasIgnoredInvalidPropertyKeys = hasIgnoredInvalidPropertyKeys;
      this.customOpenTelemetry = customOpenTelemetry;
      this.hasUninspectedProperties = hasUninspectedProperties;
    }
  }

  /**
   * Validates and normalizes (canonicalizes) caller-supplied {@link Properties} without serializing
   * them onto the JDBC URL. Preserves inherited {@link Properties} defaults, non-String values via
   * {@link String#valueOf(Object)}, and out-of-band {@code customOpenTelemetry} instances.
   */
  static ValidatedConnectionProperties validateAndCanonicalizeProperties(
      Properties callerProperties) {
    return extractPropertiesInternal(callerProperties, true);
  }

  /**
   * Best-effort scan of caller-supplied {@link Properties} used when {@link
   * #validateAndCanonicalizeProperties(Properties)} throws (for example, because a non-String key
   * is present). Extracts all valid String-keyed properties without throwing so pre-connect
   * diagnostic telemetry still honors opt-out, suppression, and transport settings, and marks
   * {@code hasUninspectedProperties} if scanning any entry or the {@code Properties} instance
   * itself fails so callers fail closed rather than initializing a direct transport blindly.
   */
  static ValidatedConnectionProperties extractPreConnectPropertiesBestEffort(
      Properties callerProperties) {
    return extractPropertiesInternal(callerProperties, false);
  }

  private static ValidatedConnectionProperties extractPropertiesInternal(
      Properties callerProperties, boolean strict) {
    if (callerProperties == null) {
      return new ValidatedConnectionProperties(
          Collections.emptyMap(), Collections.emptyList(), false, null, false);
    }
    Map<String, String> canonicalProperties = new LinkedHashMap<>();
    List<String> unknownPropertyKeys = new ArrayList<>();
    boolean hasIgnoredInvalidPropertyKeys = false;
    OpenTelemetry customOpenTelemetry = null;
    boolean hasUninspectedProperties = false;
    try {
      Properties propertiesSnapshot = (Properties) callerProperties.clone();
      if (strict) {
        Object customOpenTelemetryValue = propertiesSnapshot.get("customOpenTelemetry");
        if (customOpenTelemetryValue instanceof OpenTelemetry) {
          customOpenTelemetry = (OpenTelemetry) customOpenTelemetryValue;
        } else if (customOpenTelemetryValue != null && !"".equals(customOpenTelemetryValue)) {
          unknownPropertyKeys.add("customOpenTelemetry");
        }
      }

      // Pass 1: record inherited String defaults that are not directly shadowed in
      // propertiesSnapshot.
      for (String defaultPropertyKey : propertiesSnapshot.stringPropertyNames()) {
        if ("customOpenTelemetry".equals(defaultPropertyKey)
            || propertiesSnapshot.containsKey(defaultPropertyKey)) {
          continue;
        }
        String validatedPropertyKey =
            BigQueryJdbcUrlUtility.extractValidPropertyKey(defaultPropertyKey);
        if (validatedPropertyKey == null) {
          hasIgnoredInvalidPropertyKeys = true;
          continue;
        }
        String defaultPropertyValue = propertiesSnapshot.getProperty(defaultPropertyKey);
        recordValidatedProperty(
            validatedPropertyKey, defaultPropertyValue, canonicalProperties, unknownPropertyKeys);
      }

      // Pass 2: overlay direct entries from propertiesSnapshot (both String and non-String values)
      // so direct entries always win deterministically over inherited defaults, including
      // case-variant keys.
      for (Map.Entry<Object, Object> directPropertyEntry : propertiesSnapshot.entrySet()) {
        try {
          Object directKeyObject = directPropertyEntry.getKey();
          Object directValueObject = directPropertyEntry.getValue();
          if ("customOpenTelemetry".equals(directKeyObject)
              || directKeyObject == null
              || directValueObject == null) {
            continue;
          }
          if (!strict && !(directKeyObject instanceof String)) {
            continue;
          }
          String validatedPropertyKey =
              BigQueryJdbcUrlUtility.extractValidPropertyKey(directKeyObject);
          if (validatedPropertyKey == null) {
            hasIgnoredInvalidPropertyKeys = true;
            continue;
          }
          recordValidatedProperty(
              validatedPropertyKey,
              String.valueOf(directValueObject),
              canonicalProperties,
              unknownPropertyKeys);
        } catch (RuntimeException e) {
          if (strict) {
            throw e;
          }
          hasUninspectedProperties = true;
        }
      }
    } catch (RuntimeException e) {
      if (strict) {
        throw e;
      }
      hasUninspectedProperties = true;
    }

    return new ValidatedConnectionProperties(
        canonicalProperties,
        unknownPropertyKeys,
        strict && hasIgnoredInvalidPropertyKeys,
        customOpenTelemetry,
        hasUninspectedProperties);
  }

  private static void recordValidatedProperty(
      String propertyKey,
      String propertyValue,
      Map<String, String> canonicalProperties,
      List<String> unknownPropertyKeys) {
    if (propertyValue == null || propertyValue.isEmpty()) {
      return;
    }
    String uppercasePropertyKey = propertyKey.toUpperCase(Locale.ROOT);
    String canonicalPropertyName =
        BigQueryJdbcUrlUtility.PROPERTY_NAME_MAP.get(uppercasePropertyKey);
    if (canonicalPropertyName != null) {
      canonicalProperties.put(canonicalPropertyName, propertyValue);
    } else {
      String truncatedPropertyKey =
          uppercasePropertyKey.length() > 32
              ? uppercasePropertyKey.substring(0, 32) + "..."
              : uppercasePropertyKey;
      unknownPropertyKeys.add(BigQueryConnection.sanitizeForLog(truncatedPropertyKey));
    }
  }

  /**
   * {@code EndpointOverrides} and {@code PrivateServiceConnectUris} are aliases; a caller value for
   * either replaces both so a URL-supplied alias can never shadow it.
   */
  private static void removeAliasesOverriddenBy(
      Map<String, String> baseProperties, Map<String, String> overrideProperties) {
    if (overrideProperties.containsKey(BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME)
        || overrideProperties.containsKey(
            BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME)) {
      baseProperties.remove(BigQueryJdbcUrlUtility.ENDPOINT_OVERRIDES_PROPERTY_NAME);
      baseProperties.remove(BigQueryJdbcUrlUtility.PRIVATE_SERVICE_CONNECT_PROPERTY_NAME);
    }
  }

  private static boolean isTelemetryOptOut(String value) {
    if (value == null) {
      return false;
    }
    String trimmed = value.trim();
    if ("false".equalsIgnoreCase(trimmed)) {
      return true;
    }
    try {
      return Integer.parseInt(trimmed) == 0;
    } catch (NumberFormatException ignored) {
      return false;
    }
  }

  /**
   * Resolves a pre-connect ("bootstrap") setting—one of the four logging/telemetry properties
   * ({@code EnableDiagnosticTelemetry}, {@code LogLevel}, {@code LogPath}, {@code
   * enableGcpLogExporter}) that must be read before the pre-connect logger opens and before Phase 2
   * URL validation throws—applying strict precedence: {@code DataSource} setter &gt; caller {@link
   * Properties} &gt; URL parameter (last-wins). For {@code EnableDiagnosticTelemetry}, callers
   * check {@link #isTelemetryOptOut(String)} across all sources first so an opt-out always wins.
   */
  private static String resolvePreConnectProperty(
      String canonicalPropertyName,
      String dataSourceOverrideValue,
      ValidatedConnectionProperties propertiesOverrides,
      BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl) {
    if (dataSourceOverrideValue != null) {
      return dataSourceOverrideValue;
    }
    if (propertiesOverrides != null
        && propertiesOverrides.canonicalProperties.containsKey(canonicalPropertyName)) {
      return propertiesOverrides.canonicalProperties.get(canonicalPropertyName);
    }
    return parsedUrl.getPreConnectProperty(canonicalPropertyName);
  }

  /**
   * Attempts to establish a BigQuery connection to the given URL, using the provided connection
   * Properties.
   *
   * <p>Valid URLs take the form:
   *
   * <pre>
   *  jdbc:bigquery://{host}:{port};ProjectId={projectId};OAuthType={oAuthType};
   *  {property1}={value1};{property2}={value2};...
   * </pre>
   *
   * @param url the BigQuery URL to connect to
   * @param info a list of arbitrary string tag/value pairs as connection arguments.
   * @return A connection to the URL if it was established successfully, otherwise {@code null}
   * @throws SQLException if driver fails to connect to clients.
   * @see Driver#connect(String, Properties)
   */
  @Override
  public Connection connect(String url, Properties info) throws SQLException {
    LOG.finest("++enter++");
    if (!acceptsURL(url)) {
      return null;
    }
    ValidatedConnectionProperties propertiesOverrides;
    try {
      propertiesOverrides = validateAndCanonicalizeProperties(info);
    } catch (RuntimeException e) {
      LOG.log(Level.SEVERE, "Failed to parse connection URL properties", e);
      BigQueryJdbcException jdbcException =
          new BigQueryJdbcException("Failed to parse connection URL properties", e);
      TelemetryManager.runSafely(
          () ->
              BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
                  BigQueryJdbcUrlUtility.parseConnectionUrl(url),
                  extractPreConnectPropertiesBestEffort(info),
                  null,
                  null,
                  AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED,
                  jdbcException));
      throw jdbcException;
    }
    return connectInternal(url, propertiesOverrides, null);
  }

  /**
   * Package-private entry point used by {@link DataSource#getConnection()} to pass a defensive
   * typed snapshot directly into the driver without flattening fields into a URL string.
   */
  Connection connectWithDataSource(String url, DataSource configuredDataSourceSnapshot)
      throws SQLException {
    LOG.finest("++enter++");
    if (!acceptsURL(url)) {
      return null;
    }
    return connectInternal(url, null, configuredDataSourceSnapshot);
  }

  private Connection connectInternal(
      String url, ValidatedConnectionProperties propertiesOverrides, DataSource dataSourceOverrides)
      throws SQLException {
    AuthenticationType authType = AuthenticationType.AUTHENTICATION_TYPE_UNSPECIFIED;
    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl = null;
    DataSource resolvedDataSource = null;
    try {
      parsedUrl = BigQueryJdbcUrlUtility.parseConnectionUrl(url);

      String dataSourceTelemetryFlag =
          dataSourceOverrides != null
                  && dataSourceOverrides.getConfiguredEnableDiagnosticTelemetry() != null
              ? String.valueOf(dataSourceOverrides.getConfiguredEnableDiagnosticTelemetry())
              : null;
      String propertiesTelemetryFlag =
          propertiesOverrides != null
              ? propertiesOverrides.canonicalProperties.get(
                  BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME)
              : null;
      String urlTelemetryFlag =
          parsedUrl.getPreConnectProperty(
              BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME);
      boolean telemetryOptOut =
          isTelemetryOptOut(dataSourceTelemetryFlag)
              || isTelemetryOptOut(propertiesTelemetryFlag)
              || isTelemetryOptOut(urlTelemetryFlag);

      Level logLevel;
      String logPath;
      boolean isConfiguredLogPathIgnored;
      try {
        String configuredLogLevel =
            resolvePreConnectProperty(
                BigQueryJdbcUrlUtility.LOG_LEVEL_PROPERTY_NAME,
                dataSourceOverrides != null ? dataSourceOverrides.getLogLevel() : null,
                propertiesOverrides,
                parsedUrl);
        if (configuredLogLevel == null) {
          configuredLogLevel = System.getenv(BigQueryJdbcUrlUtility.LOG_LEVEL_ENV_VAR);
        }
        logLevel = BigQueryJdbcUrlUtility.parseLogLevel(configuredLogLevel);

        String configuredLogPath =
            resolvePreConnectProperty(
                BigQueryJdbcUrlUtility.LOG_PATH_PROPERTY_NAME,
                dataSourceOverrides != null ? dataSourceOverrides.getLogPath() : null,
                propertiesOverrides,
                parsedUrl);
        String environmentLogPath = System.getenv(BigQueryJdbcUrlUtility.LOG_PATH_ENV_VAR);

        boolean enableGcpLogExporter;
        if (dataSourceOverrides != null
            && dataSourceOverrides.getConfiguredEnableGcpLogExporter() != null) {
          enableGcpLogExporter = dataSourceOverrides.getConfiguredEnableGcpLogExporter();
        } else {
          String configuredGcpLogExporter =
              resolvePreConnectProperty(
                  BigQueryJdbcUrlUtility.ENABLE_GCP_LOG_EXPORTER_PROPERTY_NAME,
                  null,
                  propertiesOverrides,
                  parsedUrl);
          enableGcpLogExporter =
              configuredGcpLogExporter != null
                  && BigQueryJdbcUrlUtility.convertToBoolean(
                      configuredGcpLogExporter,
                      BigQueryJdbcUrlUtility.ENABLE_GCP_LOG_EXPORTER_PROPERTY_NAME);
        }
        isConfiguredLogPathIgnored =
            !BigQueryJdbcUrlUtility.isUrlLogPathAllowed() && configuredLogPath != null;
        logPath =
            BigQueryJdbcUrlUtility.resolveEffectiveLogPath(
                configuredLogPath, environmentLogPath, !enableGcpLogExporter);

        BigQueryJdbcRootLogger.setLevel(logLevel, logPath);
      } catch (RuntimeException e) {
        LOG.log(Level.SEVERE, "Failed to parse connection URL properties", e);
        throw new BigQueryJdbcException("Failed to parse connection URL properties", e);
      }

      // Logging starts from here.
      BigQueryConnection connection;
      try (BigQueryJdbcMdc.MdcCloseable preConnect =
          BigQueryJdbcRootLogger.openPreConnectScope(logLevel, logPath)) {
        if (isConfiguredLogPathIgnored) {
          LOG.warning(
              "Ignoring URL/Properties %s because system property %s is false.",
              BigQueryJdbcUrlUtility.LOG_PATH_PROPERTY_NAME,
              BigQueryJdbcUrlUtility.ALLOW_URL_LOG_PATH_SYSTEM_PROPERTY);
        }
        String sanitizedDisplayUrl = parsedUrl.toSanitizedDisplayUrl();
        try {
          Map<String, String> validatedUrlProperties = parsedUrl.validateAndGetProperties();
          if (propertiesOverrides != null) {
            for (String unknownPropertyKey : propertiesOverrides.unknownPropertyKeys) {
              LOG.warning("Wrong value or unknown setting: %s", unknownPropertyKey);
            }
            if (propertiesOverrides.hasIgnoredInvalidPropertyKeys) {
              LOG.warning(BigQueryJdbcUrlUtility.IGNORED_PROPERTY_KEY_WARNING);
            }
          }
          DataSource candidateDataSource;
          if (dataSourceOverrides != null) {
            Map<String, String> urlProperties = new LinkedHashMap<>(validatedUrlProperties);
            // A configured DataSource setter replaces the URL value (except an explicit
            // EnableDiagnosticTelemetry opt-out, which telemetryOptOut enforces below), so skip
            // parsing overridden URL values as typed properties before applying the overlay.
            urlProperties.keySet().removeAll(dataSourceOverrides.getConfiguredPropertyNames());
            candidateDataSource =
                DataSource.fromCanonicalProperties(sanitizedDisplayUrl, urlProperties);
            dataSourceOverrides.applyConfiguredFieldsTo(candidateDataSource);
          } else {
            Map<String, String> mergedConnectionProperties =
                new LinkedHashMap<>(validatedUrlProperties);
            if (propertiesOverrides != null) {
              removeAliasesOverriddenBy(
                  mergedConnectionProperties, propertiesOverrides.canonicalProperties);
              mergedConnectionProperties.putAll(propertiesOverrides.canonicalProperties);
            }
            candidateDataSource =
                DataSource.fromCanonicalProperties(sanitizedDisplayUrl, mergedConnectionProperties);
            if (propertiesOverrides != null && propertiesOverrides.customOpenTelemetry != null) {
              candidateDataSource.setCustomOpenTelemetry(propertiesOverrides.customOpenTelemetry);
            }
          }
          if (telemetryOptOut) {
            candidateDataSource.setEnableDiagnosticTelemetry(false);
          }
          resolvedDataSource = candidateDataSource;
        } catch (BigQueryJdbcRuntimeException | IllegalArgumentException e) {
          LOG.log(Level.SEVERE, "Failed to parse connection URL", e);
          throw new BigQueryJdbcException("Failed to parse connection URL", e);
        }
        authType = TelemetryManager.toAuthenticationType(resolvedDataSource.getOAuthType());
        connection = new BigQueryConnection(sanitizedDisplayUrl, resolvedDataSource);
      }
      try (BigQueryJdbcMdc.MdcCloseable mdc =
          BigQueryJdbcMdc.registerInstance(connection.getConnectionId())) {
        DatabaseMetaData metaData = connection.getMetaDataInternal();
        LOG.info(
            "Driver info : { {Database Product Name : %s}, "
                + "{Database Product Version : %s}, "
                + "{Driver Name : %s}, "
                + "{Driver Version : %s}, "
                + "{LogLevel : %s}, "
                + "{LogPath : %s}, "
                + "{Driver Instance : %s} }",
            metaData.getDatabaseProductName(),
            metaData.getDatabaseProductVersion(),
            metaData.getDriverName(),
            metaData.getDriverVersion(),
            logLevel,
            logPath,
            this.toString());
      }

      Connection proxiedConnection = BigQueryJdbcContextProxy.wrap(connection, Connection.class);

      TelemetryManager.recordConnectionAttempt(Status.STATUS_SUCCESS, 0, authType);
      return proxiedConnection;
    } catch (IOException e) {
      BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
          parsedUrl, propertiesOverrides, dataSourceOverrides, resolvedDataSource, authType, e);
      throw new BigQueryJdbcException("Failed to establish connection", e);
    } catch (Throwable t) {
      BigQueryJdbcDiagnosticTelemetry.recordFailedConnection(
          parsedUrl, propertiesOverrides, dataSourceOverrides, resolvedDataSource, authType, t);
      throw t;
    }
  }

  /**
   * @param url a JDBC connection URL
   * @return True if the URL is non-empty and starts with "jdbc:bigquery"
   * @see Driver#acceptsURL(String)
   */
  @Override
  public boolean acceptsURL(String url) throws SQLException {
    LOG.finest("++enter++");
    if (url == null || url.isEmpty()) {
      throw new BigQueryJdbcException("Connection URL is null.");
    }
    return url.startsWith("jdbc:bigquery:");
  }

  /**
   * Gets information about the possible BigQuery JDBC Connection Properties.
   *
   * @param url the BigQuery connection URL
   * @param info a proposed list BigQuery connection properties
   * @return an array of {@code DriverPropertyInfo} objects describing possible properties.
   * @throws SQLException if the connection URL or properties cannot be parsed
   * @see Driver#getPropertyInfo(String, Properties)
   */
  @Override
  public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
    try {
      return describeProperties(url, info);
    } catch (BigQueryJdbcRuntimeException | IllegalArgumentException e) {
      throw new BigQueryJdbcException("Failed to parse connection URL properties", e);
    }
  }

  private DriverPropertyInfo[] describeProperties(String url, Properties info) {
    LOG.finest("++enter++");
    if (url == null || !url.startsWith("jdbc:bigquery:")) {
      return new DriverPropertyInfo[0];
    }
    BigQueryJdbcUrlUtility.ParsedConnectionUrl parsedUrl =
        BigQueryJdbcUrlUtility.parseConnectionUrl(url);
    Map<String, String> mergedConnectionProperties =
        new LinkedHashMap<>(parsedUrl.validateAndGetProperties());
    ValidatedConnectionProperties propertiesOverrides = validateAndCanonicalizeProperties(info);
    mergedConnectionProperties.putAll(propertiesOverrides.canonicalProperties);
    // Mirror connect(): an EnableDiagnosticTelemetry opt-out from any source wins.
    String telemetryPropertyName = BigQueryJdbcUrlUtility.ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME;
    if (isTelemetryOptOut(parsedUrl.getPreConnectProperty(telemetryPropertyName))
        || isTelemetryOptOut(propertiesOverrides.canonicalProperties.get(telemetryPropertyName))) {
      mergedConnectionProperties.put(telemetryPropertyName, "false");
    }

    List<DriverPropertyInfo> propertyInfoList = new ArrayList<>();
    for (BigQueryConnectionProperty connectionProperty : BigQueryJdbcUrlUtility.VALID_PROPERTIES) {
      String propertyName = connectionProperty.getName();
      DriverPropertyInfo driverProperty =
          new DriverPropertyInfo(
              propertyName,
              redactPropertyInfoValue(propertyName, mergedConnectionProperties.get(propertyName)));
      driverProperty.description = connectionProperty.getDescription();
      propertyInfoList.add(driverProperty);
    }

    if (mergedConnectionProperties.containsKey(BigQueryJdbcUrlUtility.OAUTH_TYPE_PROPERTY_NAME)) {
      DataSource parsedDataSource =
          DataSource.fromCanonicalProperties(
              parsedUrl.toSanitizedDisplayUrl(), mergedConnectionProperties);
      Map<String, String> oAuthProperties =
          BigQueryJdbcOAuthUtility.parseOAuthProperties(parsedDataSource, this.toString());
      for (Map.Entry<String, String> authProperty : oAuthProperties.entrySet()) {
        propertyInfoList.add(
            new DriverPropertyInfo(
                authProperty.getKey(),
                redactPropertyInfoValue(authProperty.getKey(), authProperty.getValue())));
      }
    }
    return propertyInfoList.toArray(new DriverPropertyInfo[0]);
  }

  private static String redactPropertyInfoValue(String propertyName, String propertyValue) {
    // Return null (per JDBC Driver.getPropertyInfo contract) for non-allowlisted secret properties
    // rather than plaintext or "*****", preventing credential disclosure and ensuring GUI/BI tools
    // never resubmit a masked placeholder as a live credential.
    if (!BigQueryConnection.isSafeToLogProperty(propertyName)) {
      return null;
    }
    return propertyValue;
  }

  @Override
  public int getMajorVersion() {
    LOG.finest("++enter++");
    return BigQueryJdbcVersionUtility.getDriverMajorVersion();
  }

  @Override
  public int getMinorVersion() {
    LOG.finest("++enter++");
    return BigQueryJdbcVersionUtility.getDriverMinorVersion();
  }

  @Override
  public boolean jdbcCompliant() {
    LOG.finest("++enter++");
    return false;
  }

  @Override
  public Logger getParentLogger() {
    LOG.finest("++enter++");
    return BigQueryJdbcRootLogger.getRootLogger();
  }

  private static class LazyHolder {
    static final BigQueryDriver INSTANCE = new BigQueryDriver();
  }
}

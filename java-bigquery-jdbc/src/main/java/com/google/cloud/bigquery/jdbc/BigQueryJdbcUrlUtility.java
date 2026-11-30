/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import com.google.api.client.util.escape.CharEscapers;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryPropertyUtility;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.net.UrlEscapers;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class implements all the methods that parse Connection property values from the Connection
 * String.
 */
final class BigQueryJdbcUrlUtility {

  // TODO: Add all Connection options
  static final String ALLOW_LARGE_RESULTS_PROPERTY_NAME = "AllowLargeResults";
  static final String LARGE_RESULTS_TABLE_PROPERTY_NAME = "LargeResultTable";
  static final String LARGE_RESULTS_DATASET_PROPERTY_NAME = "LargeResultDataset";
  static final String UNSUPPORTED_HTAPI_FALLBACK_PROPERTY_NAME = "UnsupportedHTAPIFallback";
  static final boolean DEFAULT_UNSUPPORTED_HTAPI_FALLBACK_VALUE = true;
  static final String DESTINATION_DATASET_EXPIRATION_TIME_PROPERTY_NAME =
      "LargeResultsDatasetExpirationTime";
  static final long DEFAULT_DESTINATION_DATASET_EXPIRATION_TIME_VALUE = 3600000L;
  static final boolean DEFAULT_ALLOW_LARGE_RESULTS = true;
  static final String QUERY_DIALECT_PROPERTY_NAME = "QueryDialect";
  static final String DEFAULT_QUERY_DIALECT_VALUE = "SQL";
  static final String UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME = "universeDomain";
  static final String DEFAULT_UNIVERSE_DOMAIN_VALUE = "googleapis.com";
  static final String GOOGLE_CLOUD_UNIVERSE_DOMAIN_ENV_VAR = "GOOGLE_CLOUD_UNIVERSE_DOMAIN";
  private static final String STS_TOKEN_URI_FORMAT = "https://sts.%s/v1/token";
  static final String PROJECT_ID_PROPERTY_NAME = "ProjectId";
  static final String DEFAULT_DATASET_PROPERTY_NAME = "DefaultDataset";
  static final String OAUTH_TYPE_PROPERTY_NAME = "OAuthType";
  static final String HTAPI_ACTIVATION_RATIO_PROPERTY_NAME = "HighThroughputActivationRatio";
  static final String KMS_KEY_NAME_PROPERTY_NAME = "KMSKeyName";
  static final String QUERY_PROPERTIES_NAME = "QueryProperties";
  static final int DEFAULT_HTAPI_ACTIVATION_RATIO_VALUE = 2;
  static final String HTAPI_MIN_TABLE_SIZE_PROPERTY_NAME = "HighThroughputMinTableSize";
  static final int DEFAULT_HTAPI_MIN_TABLE_SIZE_VALUE = 10000;
  static final int DEFAULT_OAUTH_TYPE_VALUE = -1;
  static final String LOCATION_PROPERTY_NAME = "Location";
  static final String ENDPOINT_OVERRIDES_PROPERTY_NAME = "EndpointOverrides";
  static final String PRIVATE_SERVICE_CONNECT_PROPERTY_NAME = "PrivateServiceConnectUris";
  static final String OAUTH_SA_IMPERSONATION_EMAIL_PROPERTY_NAME =
      "ServiceAccountImpersonationEmail";
  static final String DEFAULT_OAUTH_SA_IMPERSONATION_EMAIL_VALUE = null;
  static final String OAUTH_SA_IMPERSONATION_CHAIN_PROPERTY_NAME =
      "ServiceAccountImpersonationChain";
  static final String DEFAULT_OAUTH_SA_IMPERSONATION_CHAIN_VALUE = null;
  static final String OAUTH_SA_IMPERSONATION_SCOPES_PROPERTY_NAME =
      "ServiceAccountImpersonationScopes";
  static final String OAUTH_SA_IMPERSONATION_TOKEN_LIFETIME_PROPERTY_NAME =
      "ServiceAccountImpersonationTokenLifetime";
  static final String DEFAULT_OAUTH_SA_IMPERSONATION_TOKEN_LIFETIME_VALUE = "3600";
  static final String OAUTH_SA_EMAIL_PROPERTY_NAME = "OAuthServiceAcctEmail";
  static final String OAUTH_PVT_KEY_PATH_PROPERTY_NAME = "OAuthPvtKeyPath";
  static final String OAUTH_P12_PASSWORD_PROPERTY_NAME = "OAuthP12Password";
  static final String DEFAULT_OAUTH_P12_PASSWORD_VALUE = "notasecret";
  static final String OAUTH_PVT_KEY_PROPERTY_NAME = "OAuthPvtKey";
  static final String OAUTH2_TOKEN_URI_PROPERTY_NAME = "OAUTH2";
  static final String HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME = "READ_API";
  static final String BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME = "BIGQUERY";
  static final String STS_ENDPOINT_OVERRIDE_PROPERTY_NAME = "STS";
  static final String OAUTH_ACCESS_TOKEN_PROPERTY_NAME = "OAuthAccessToken";
  static final String GCP_TELEMETRY_PROJECT_ID_PROPERTY_NAME = "gcpTelemetryProjectId";
  static final String GCP_TELEMETRY_CREDENTIALS_PROPERTY_NAME = "gcpTelemetryCredentials";
  static final String OAUTH_ACCESS_TOKEN_READONLY_PROPERTY_NAME = "OAuthAccessTokenReadonly";
  static final String OAUTH_REFRESH_TOKEN_PROPERTY_NAME = "OAuthRefreshToken";
  static final String OAUTH_CLIENT_ID_PROPERTY_NAME = "OAuthClientId";
  static final String OAUTH_CLIENT_SECRET_PROPERTY_NAME = "OAuthClientSecret";
  static final String DEFAULT_OAUTH_CLIENT_ID = "977385342095.apps.googleusercontent.com";
  static final String DEFAULT_OAUTH_CLIENT_SECRET = "wbER7576mc_1YOII0dGk7jEE";
  static final String ENABLE_HTAPI_PROPERTY_NAME = "EnableHighThroughputAPI";
  static final String PROXY_HOST_PROPERTY_NAME = "ProxyHost";
  static final String PROXY_PORT_PROPERTY_NAME = "ProxyPort";
  static final String PROXY_USER_ID_PROPERTY_NAME = "ProxyUid";
  static final String PROXY_PASSWORD_PROPERTY_NAME = "ProxyPwd";
  static final String HTTP_CONNECT_TIMEOUT_PROPERTY_NAME = "HttpConnectTimeout";
  static final String HTTP_READ_TIMEOUT_PROPERTY_NAME = "HttpReadTimeout";
  static final boolean DEFAULT_ENABLE_HTAPI_VALUE = false;
  static final boolean DEFAULT_ENABLE_SESSION_VALUE = false;
  static final int DEFAULT_LOG_LEVEL = 0;
  static final String LOG_LEVEL_PROPERTY_NAME = "LogLevel";
  static final String LOG_PATH_PROPERTY_NAME = "LogPath";
  static final String LOG_LEVEL_ENV_VAR = "BIGQUERY_JDBC_LOG_LEVEL";
  static final String LOG_PATH_ENV_VAR = "BIGQUERY_JDBC_LOG_PATH";
  static final String ALLOW_URL_LOG_PATH_SYSTEM_PROPERTY =
      "com.google.cloud.bigquery.jdbc.allowUrlLogPath";
  static final String ENABLE_SESSION_PROPERTY_NAME = "EnableSession";
  static final String ENABLE_TIMESTAMP_PICOS_PROPERTY_NAME = "EnableTimestampPicos";
  static final boolean DEFAULT_ENABLE_TIMESTAMP_PICOS_VALUE = false;
  static final String DEFAULT_LOG_PATH = "";
  static final String USE_QUERY_CACHE_PROPERTY_NAME = "UseQueryCache";
  static final boolean DEFAULT_USE_QUERY_CACHE = true;
  static final String JOB_CREATION_MODE_PROPERTY_NAME = "JobCreationMode";
  static final int DEFAULT_JOB_CREATION_MODE = 2;
  static final String MAX_RESULTS_PROPERTY_NAME = "MaxResults";
  static final long DEFAULT_MAX_RESULTS_VALUE = 10000;
  static final String BYOID_AUDIENCE_URI_PROPERTY_NAME = "BYOID_AudienceUri";
  static final String BYOID_CREDENTIAL_SOURCE_PROPERTY_NAME = "BYOID_CredentialSource";
  static final String BYOID_POOL_USER_PROJECT_PROPERTY_NAME = "BYOID_PoolUserProject";
  static final String BYOID_SA_IMPERSONATION_URI_PROPERTY_NAME = "BYOID_SA_Impersonation_Uri";
  static final String BYOID_SUBJECT_TOKEN_TYPE_PROPERTY_NAME = "BYOID_SubjectTokenType";
  static final String DEFAULT_BYOID_SUBJECT_TOKEN_TYPE_VALUE =
      "urn:ietf:params:oauth:tokentype:id_token";
  static final String BYOID_TOKEN_URI_PROPERTY_NAME = "BYOID_TokenUri";
  static final String DEFAULT_BYOID_TOKEN_URI_VALUE = "https://sts.googleapis.com/v1/token";
  static final String PARTNER_TOKEN_PROPERTY_NAME = "PartnerToken";
  private static final Pattern PARTNER_TOKEN_PATTERN =
      Pattern.compile(
          "(?:^|(?<=;))" + PARTNER_TOKEN_PROPERTY_NAME + "=\\s*((?:\\([^)]*\\)|[^;])*?)(?=(?:;|$))",
          Pattern.CASE_INSENSITIVE);
  static final String METADATA_FETCH_THREAD_COUNT_PROPERTY_NAME = "MetaDataFetchThreadCount";
  static final int DEFAULT_METADATA_FETCH_THREAD_COUNT_VALUE = 32;

  static final String RETRY_TIMEOUT_IN_SECS_PROPERTY_NAME = "Timeout";
  static final long DEFAULT_RETRY_TIMEOUT_IN_SECS_VALUE = 0L;
  static final String JOB_TIMEOUT_PROPERTY_NAME = "JobTimeout";
  static final long DEFAULT_JOB_TIMEOUT_VALUE = 0L;
  static final String RETRY_INITIAL_DELAY_PROPERTY_NAME = "RetryInitialDelay";
  static final long DEFAULT_RETRY_INITIAL_DELAY_VALUE = 0L;
  static final String RETRY_MAX_DELAY_PROPERTY_NAME = "RetryMaxDelay";
  static final long DEFAULT_RETRY_MAX_DELAY_VALUE = 0L;
  static final String ADDITIONAL_PROJECTS_PROPERTY_NAME = "AdditionalProjects";
  // Applicable only for connection pooling.
  static final String CONNECTION_POOL_SIZE_PROPERTY_NAME = "ConnectionPoolSize";
  static final long DEFAULT_CONNECTION_POOL_SIZE_VALUE = 10L;
  static final String LISTENER_POOL_SIZE_PROPERTY_NAME = "ListenerPoolSize";
  static final long DEFAULT_LISTENER_POOL_SIZE_VALUE = 10L;
  static final String ENABLE_WRITE_API_PROPERTY_NAME = "EnableWriteAPI";
  static final boolean DEFAULT_ENABLE_WRITE_API_VALUE = false;
  static final String SWA_APPEND_ROW_COUNT_PROPERTY_NAME = "SWA_AppendRowCount";
  static final int DEFAULT_SWA_APPEND_ROW_COUNT_VALUE = 1000;
  static final String SWA_ACTIVATION_ROW_COUNT_PROPERTY_NAME = "SWA_ActivationRowCount";
  static final int DEFAULT_SWA_ACTIVATION_ROW_COUNT_VALUE = 3;
  static final String ENABLE_GCP_TRACE_EXPORTER_PROPERTY_NAME = "enableGcpTraceExporter";
  static final boolean DEFAULT_ENABLE_GCP_TRACE_EXPORTER_VALUE = false;
  static final String ENABLE_GCP_LOG_EXPORTER_PROPERTY_NAME = "enableGcpLogExporter";
  static final boolean DEFAULT_ENABLE_GCP_LOG_EXPORTER_VALUE = false;
  static final String USE_GLOBAL_OTEL_PROPERTY_NAME = "useGlobalOpenTelemetry";
  static final boolean DEFAULT_USE_GLOBAL_OTEL_VALUE = false;
  static final String ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME = "EnableDiagnosticTelemetry";
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryJdbcUrlUtility.class.getName());
  static final String FILTER_TABLES_ON_DEFAULT_DATASET_PROPERTY_NAME =
      "FilterTablesOnDefaultDataset";
  static final boolean DEFAULT_FILTER_TABLES_ON_DEFAULT_DATASET_VALUE = false;
  static final String ENABLE_PROJECT_DISCOVERY_PROPERTY_NAME = "EnableProjectDiscovery";
  static final boolean DEFAULT_ENABLE_PROJECT_DISCOVERY_VALUE = false;
  static final String REQUEST_GOOGLE_DRIVE_SCOPE_PROPERTY_NAME = "RequestGoogleDriveScope";
  static final String SSL_TRUST_STORE_PROPERTY_NAME = "SSLTrustStore";
  static final String SSL_TRUST_STORE_PWD_PROPERTY_NAME = "SSLTrustStorePwd";
  static final String SSL_TRUST_STORE_TYPE_PROPERTY_NAME = "SSLTrustStoreType";
  static final String SSL_TRUST_STORE_PROVIDER_PROPERTY_NAME = "SSLTrustStoreProvider";
  static final int DEFAULT_REQUEST_GOOGLE_DRIVE_SCOPE_VALUE = 0;
  static final String MAX_BYTES_BILLED_PROPERTY_NAME = "MaximumBytesBilled";
  static final Long DEFAULT_MAX_BYTES_BILLED_VALUE = 0L;
  static final String LABELS_PROPERTY_NAME = "Labels";
  static final String ENABLE_GRAPH_METADATA_PROPERTY_NAME = "EnableGraphMetadata";
  static final boolean DEFAULT_ENABLE_GRAPH_METADATA_VALUE = false;
  static final List<String> OVERRIDE_PROPERTIES =
      Arrays.asList(
          BIGQUERY_ENDPOINT_OVERRIDE_PROPERTY_NAME,
          OAUTH2_TOKEN_URI_PROPERTY_NAME,
          HTAPI_ENDPOINT_OVERRIDE_PROPERTY_NAME,
          STS_ENDPOINT_OVERRIDE_PROPERTY_NAME);
  static final String REQUEST_REASON_PROPERTY_NAME = "RequestReason";
  static final List<String> BYOID_PROPERTIES =
      Arrays.asList(
          BYOID_AUDIENCE_URI_PROPERTY_NAME,
          BYOID_CREDENTIAL_SOURCE_PROPERTY_NAME,
          BYOID_POOL_USER_PROJECT_PROPERTY_NAME,
          BYOID_SA_IMPERSONATION_URI_PROPERTY_NAME,
          BYOID_SUBJECT_TOKEN_TYPE_PROPERTY_NAME,
          BYOID_TOKEN_URI_PROPERTY_NAME);

  static Set<BigQueryConnectionProperty> PROXY_PROPERTIES =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PROXY_HOST_PROPERTY_NAME)
                      .setDescription("The host name of the proxy server.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PROXY_PORT_PROPERTY_NAME)
                      .setDescription(
                          "The port number of the proxy server to connect to. No defaulting"
                              + " behavior happens.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PROXY_USER_ID_PROPERTY_NAME)
                      .setDescription("The user name for an authenticated proxy server.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PROXY_PASSWORD_PROPERTY_NAME)
                      .setDescription("The password for an authenticated proxy server.")
                      .build())));

  static Set<BigQueryConnectionProperty> AUTH_PROPERTIES =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_TYPE_PROPERTY_NAME)
                      .setDescription(
                          "This option specifies how the connector obtains or provides the"
                              + " credentials for OAuth\n"
                              + "2.0 authentication")
                      .setDefaultValue(String.valueOf(DEFAULT_OAUTH_TYPE_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_SA_EMAIL_PROPERTY_NAME)
                      .setDescription(
                          "The Service Account email use for Service Account Authentication.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_PVT_KEY_PATH_PROPERTY_NAME)
                      .setDescription(
                          "The location of the credentials file used for this connection.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_PVT_KEY_PROPERTY_NAME)
                      .setDescription("The OAuth private key used for this connection.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_REFRESH_TOKEN_PROPERTY_NAME)
                      .setDescription(
                          "The pre-generated refresh token to be used with BigQuery for"
                              + " authentication.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_ACCESS_TOKEN_PROPERTY_NAME)
                      .setDescription(
                          "The pre-generated access token to be used with BigQuery for"
                              + " authentication.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_ACCESS_TOKEN_READONLY_PROPERTY_NAME)
                      .setDescription(
                          "Set to true if the pre-generated access token has a read-only scope.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_CLIENT_ID_PROPERTY_NAME)
                      .setDescription(
                          "The client ID to be used for user authentication or to refresh"
                              + " pre-generated tokens.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_CLIENT_SECRET_PROPERTY_NAME)
                      .setDescription(
                          "The client secret to be used for user authentication or to refresh"
                              + " pre-generated tokens.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_SA_IMPERSONATION_EMAIL_PROPERTY_NAME)
                      .setDescription("The service account email to be impersonated.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_SA_IMPERSONATION_CHAIN_PROPERTY_NAME)
                      .setDescription(
                          "Comma separated list of service account emails in the impersonation"
                              + " chain.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_SA_IMPERSONATION_SCOPES_PROPERTY_NAME)
                      .setDescription(
                          "Comma separated list of OAuth2 scopes to use with impersonated account.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_SA_IMPERSONATION_TOKEN_LIFETIME_PROPERTY_NAME)
                      .setDescription("Impersonated account token lifetime.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(OAUTH_P12_PASSWORD_PROPERTY_NAME)
                      .setDescription("Password for p12 secret file.")
                      .build())));

  static Set<BigQueryConnectionProperty> VALID_PROPERTIES =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  BigQueryConnectionProperty.newBuilder()
                      .setName(MAX_BYTES_BILLED_PROPERTY_NAME)
                      .setDescription(
                          " Limits the bytes billed for this query. Queries with bytes billed above"
                              + " this limit will fail (without incurring a charge). If"
                              + " unspecified, the project default is used.")
                      .setDefaultValue(String.valueOf(DEFAULT_MAX_BYTES_BILLED_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(CONNECTION_POOL_SIZE_PROPERTY_NAME)
                      .setDescription("Connection pool size if connection pooling is enabled.")
                      .setDefaultValue(String.valueOf(DEFAULT_CONNECTION_POOL_SIZE_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LISTENER_POOL_SIZE_PROPERTY_NAME)
                      .setDescription("Listener pool size if connection pooling is enabled.")
                      .setDefaultValue(String.valueOf(DEFAULT_LISTENER_POOL_SIZE_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(RETRY_INITIAL_DELAY_PROPERTY_NAME)
                      .setDescription("Initial delay, in seconds, before the first retry.")
                      .setDefaultValue(String.valueOf(DEFAULT_RETRY_INITIAL_DELAY_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(RETRY_MAX_DELAY_PROPERTY_NAME)
                      .setDescription("Max limit for the retry delay, in seconds.")
                      .setDefaultValue(String.valueOf(DEFAULT_RETRY_MAX_DELAY_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(RETRY_TIMEOUT_IN_SECS_PROPERTY_NAME)
                      .setDescription(
                          "The length of time, in seconds, for which the connector retries a failed"
                              + " API call before timing out.")
                      .setDefaultValue(String.valueOf(DEFAULT_RETRY_TIMEOUT_IN_SECS_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(JOB_TIMEOUT_PROPERTY_NAME)
                      .setDescription(
                          "Job timeout (in seconds) after which the job is cancelled on the server")
                      .setDefaultValue(String.valueOf(DEFAULT_JOB_TIMEOUT_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(UNSUPPORTED_HTAPI_FALLBACK_PROPERTY_NAME)
                      .setDescription(
                          "This option determines whether the connector uses the REST API or"
                              + " returns an error when encountering fetch workflows unsupported by"
                              + " the High-Throughput API.")
                      .setDefaultValue(String.valueOf(DEFAULT_UNSUPPORTED_HTAPI_FALLBACK_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(DESTINATION_DATASET_EXPIRATION_TIME_PROPERTY_NAME)
                      .setDescription(
                          "The expiration time (in milliseconds) for tables in a user-specified"
                              + " large result dataset.")
                      .setDefaultValue(
                          String.valueOf(DEFAULT_DESTINATION_DATASET_EXPIRATION_TIME_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(UNIVERSE_DOMAIN_OVERRIDE_PROPERTY_NAME)
                      .setDescription(
                          "The universe domain for the target cloud environment. Defaults to"
                              + " googleapis.com.")
                      .setDefaultValue(DEFAULT_UNIVERSE_DOMAIN_VALUE)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PROJECT_ID_PROPERTY_NAME)
                      .setDescription("A globally unique identifier for your project.")
                      .setLazyDefaultValue(() -> BigQueryOptions.getDefaultProjectId())
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LOG_PATH_PROPERTY_NAME)
                      .setDescription(
                          "The directory where the connector saves log files (when logging is"
                              + " enabled).")
                      .setDefaultValue(DEFAULT_LOG_PATH)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(DEFAULT_DATASET_PROPERTY_NAME)
                      .setDescription(
                          "This default dataset for query execution. If this option is set, queries"
                              + " with unqualified \n"
                              + "table names will run against this dataset.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LOCATION_PROPERTY_NAME)
                      .setDescription(
                          "The location where datasets are created/queried. The location will be"
                              + " determined\n"
                              + " automatically by BigQuery if not specified.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_HTAPI_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables Read API usage in the Driver. Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_HTAPI_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(HTAPI_ACTIVATION_RATIO_PROPERTY_NAME)
                      .setDescription(
                          "Connector switches to BigQuery Storage API when the number of pages"
                              + " exceed this value.")
                      .setDefaultValue(String.valueOf(DEFAULT_HTAPI_ACTIVATION_RATIO_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(KMS_KEY_NAME_PROPERTY_NAME)
                      .setDescription(
                          "The KMS key name tells BigQuery which key to use when encrypting or"
                              + " decrypting your data.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(QUERY_PROPERTIES_NAME)
                      .setDescription(
                          "Connection-level properties to customize query behavior.") // TODO:
                      // Figure out
                      // a clean way
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LABELS_PROPERTY_NAME)
                      .setDescription(
                          "Labels associated with the query to organize and group query jobs.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(HTAPI_MIN_TABLE_SIZE_PROPERTY_NAME)
                      .setDescription(
                          "If the number of total rows exceeds this value, the connector switches"
                              + " to the BigQuery Storage API for faster processing.")
                      .setDefaultValue(String.valueOf(DEFAULT_HTAPI_MIN_TABLE_SIZE_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_SESSION_PROPERTY_NAME)
                      .setDescription(
                          "Enable to capture your SQL activities or enable multi statement"
                              + " transactions. Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_SESSION_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_TIMESTAMP_PICOS_PROPERTY_NAME)
                      .setDescription(
                          "Enables picosecond precision for TIMESTAMP data types. When enabled,"
                              + " TIMESTAMP(12) columns are retrieved with 12-digit picosecond"
                              + " precision formatted in UTC. Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_TIMESTAMP_PICOS_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LOG_LEVEL_PROPERTY_NAME)
                      .setDescription(
                          "Sets the Log Level for the Driver. Set to Level.OFF by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_LOG_LEVEL))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(USE_QUERY_CACHE_PROPERTY_NAME)
                      .setDescription("Enables or disables Query caching. Set to true by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_USE_QUERY_CACHE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(QUERY_DIALECT_PROPERTY_NAME)
                      .setDescription(
                          "Parameter for selecting if the queries should use standard or legacy SQL"
                              + " syntax.")
                      .setDefaultValue(DEFAULT_QUERY_DIALECT_VALUE)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ALLOW_LARGE_RESULTS_PROPERTY_NAME)
                      .setDescription(
                          "Enabled by default, must be used with legacy SQL. Used for setting"
                              + " destination table & dataset.")
                      .setDefaultValue(String.valueOf(DEFAULT_ALLOW_LARGE_RESULTS))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LARGE_RESULTS_TABLE_PROPERTY_NAME)
                      .setDescription("The destination table where queries are saved.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(LARGE_RESULTS_DATASET_PROPERTY_NAME)
                      .setDescription("The destination dataset where queries are saved.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(JOB_CREATION_MODE_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables Stateless Query mode. Set to false by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_JOB_CREATION_MODE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(MAX_RESULTS_PROPERTY_NAME)
                      .setDescription("Maximum number of results per page")
                      .setDefaultValue(String.valueOf(DEFAULT_MAX_RESULTS_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_AUDIENCE_URI_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. Corresponds to the audience"
                              + " property\n"
                              + " in the external account configuration file.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_CREDENTIAL_SOURCE_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. The file location or the URI"
                              + " of\n"
                              + " the subject token. Corresponds to the credential_source property"
                              + " in\n"
                              + " the external account configuration file.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_POOL_USER_PROJECT_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. The project number associated"
                              + " with\n"
                              + " the workforce pool. Corresponds to the"
                              + " workforce_pool_user_project\n"
                              + " property in the external account configuration file.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_SA_IMPERSONATION_URI_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. The service account email."
                              + " Only\n"
                              + " present when service account impersonation is used. Corresponds"
                              + " to\n"
                              + " the service_account_impersonation_url property in the external"
                              + " account\n"
                              + " configuration file.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_SUBJECT_TOKEN_TYPE_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. The subject token type."
                              + " Corresponds\n"
                              + " to the subject_token_type property in the external account"
                              + " configuration file.")
                      .setDefaultValue(DEFAULT_BYOID_SUBJECT_TOKEN_TYPE_VALUE)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(BYOID_TOKEN_URI_PROPERTY_NAME)
                      .setDescription(
                          "Used for External Account Authentication. The URI used to generate"
                              + " authentication\n"
                              + " tokens. Corresponds to the token_url property in the external"
                              + " account\n"
                              + " configuration file.")
                      .setDefaultValue(DEFAULT_BYOID_TOKEN_URI_VALUE)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(PARTNER_TOKEN_PROPERTY_NAME)
                      .setDescription("The partner name and environment.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(METADATA_FETCH_THREAD_COUNT_PROPERTY_NAME)
                      .setDescription(
                          "The number of threads used to call a DatabaseMetaData method.")
                      .setDefaultValue(String.valueOf(DEFAULT_METADATA_FETCH_THREAD_COUNT_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_WRITE_API_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables Write API usage for bulk inserts in the Driver."
                              + " Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_WRITE_API_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SWA_ACTIVATION_ROW_COUNT_PROPERTY_NAME)
                      .setDescription(
                          "Connector switches to BigQuery Storage Write API when the number of rows"
                              + " for executeBatch insert exceed this value. Do not change unless"
                              + " necessary.")
                      .setDefaultValue(String.valueOf(DEFAULT_SWA_ACTIVATION_ROW_COUNT_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SWA_APPEND_ROW_COUNT_PROPERTY_NAME)
                      .setDescription("Size of the write stream. Do not change unless necessary.")
                      .setDefaultValue(String.valueOf(DEFAULT_SWA_APPEND_ROW_COUNT_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ADDITIONAL_PROJECTS_PROPERTY_NAME)
                      .setDescription(
                          "A comma-separated list of Google Cloud project IDs that can be accessed"
                              + " for querying, in addition to the primary project specified in the"
                              + " connection.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(FILTER_TABLES_ON_DEFAULT_DATASET_PROPERTY_NAME)
                      .setDescription(
                          "If true and DefaultDataset is set, DatabaseMetaData.getTables() and"
                              + " .getColumns() will filter results based on the DefaultDataset"
                              + " when catalog/schema patterns are null or wildcards.")
                      .setDefaultValue(
                          String.valueOf(DEFAULT_FILTER_TABLES_ON_DEFAULT_DATASET_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_PROJECT_DISCOVERY_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables automatic discovery of all accessible Google Cloud projects. "
                              + "When disabled, only the default ProjectId and AdditionalProjects are listed as catalogs.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_PROJECT_DISCOVERY_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(REQUEST_GOOGLE_DRIVE_SCOPE_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables whether the connector requests access to Google"
                              + " Drive. Set to false (0) by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_REQUEST_GOOGLE_DRIVE_SCOPE_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SSL_TRUST_STORE_PROPERTY_NAME)
                      .setDescription(
                          "The full path of the Java TrustStore containing the server certificate"
                              + " for one-way SSL authentication.\n"
                              + "If the trust store requires a password, provide it using the"
                              + " property SSLTrustStorePwd.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SSL_TRUST_STORE_PWD_PROPERTY_NAME)
                      .setDescription(
                          "The password for accessing the Java TrustStore that is specified using"
                              + " the property SSLTrustStore.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SSL_TRUST_STORE_TYPE_PROPERTY_NAME)
                      .setDescription(
                          "The type of the Java TrustStore specified using the property SSLTrustStore.")
                      .setLazyDefaultValue(KeyStore::getDefaultType)
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(SSL_TRUST_STORE_PROVIDER_PROPERTY_NAME)
                      .setDescription(
                          "The security provider of the Java TrustStore specified using the property SSLTrustStore.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(HTTP_CONNECT_TIMEOUT_PROPERTY_NAME)
                      .setDescription(
                          "The timeout (in milliseconds) for establishing a connection to the"
                              + " server.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(HTTP_READ_TIMEOUT_PROPERTY_NAME)
                      .setDescription("The timeout (in milliseconds) when reading from the server.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(REQUEST_REASON_PROPERTY_NAME)
                      .setDescription(
                          "Reason for the request, which is passed as the x-goog-request-reason"
                              + " header.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_GCP_TRACE_EXPORTER_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables GCP OpenTelemetry Trace exporter. Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_GCP_TRACE_EXPORTER_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_GCP_LOG_EXPORTER_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables GCP OpenTelemetry Log exporter. Disabled by default.")
                      .setDefaultValue(String.valueOf(DEFAULT_ENABLE_GCP_LOG_EXPORTER_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(GCP_TELEMETRY_CREDENTIALS_PROPERTY_NAME)
                      .setDescription("Path or raw JSON of credentials for OTel exporter.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(GCP_TELEMETRY_PROJECT_ID_PROPERTY_NAME)
                      .setDescription("GCP Project ID for OTel exporter.")
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(USE_GLOBAL_OTEL_PROPERTY_NAME)
                      .setDescription(
                          "Enables usage of the Global OpenTelemetry instance when true. Default is false.")
                      .setDefaultValue(String.valueOf(DEFAULT_USE_GLOBAL_OTEL_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_DIAGNOSTIC_TELEMETRY_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables client-side diagnostic telemetry. Enabled by default.")
                      .setDefaultValue(
                          String.valueOf(
                              TelemetryPropertyUtility.DEFAULT_ENABLE_DIAGNOSTIC_TELEMETRY_VALUE))
                      .build(),
                  BigQueryConnectionProperty.newBuilder()
                      .setName(ENABLE_GRAPH_METADATA_PROPERTY_NAME)
                      .setDescription(
                          "Enables or disables discovery of Property Graphs and related metadata in DatabaseMetaData methods.")
                      .build())));

  private static final List<String> NETWORK_PROPERTIES =
      ImmutableList.of(
          PARTNER_TOKEN_PROPERTY_NAME,
          ENDPOINT_OVERRIDES_PROPERTY_NAME,
          PRIVATE_SERVICE_CONNECT_PROPERTY_NAME);

  static final Map<String, String> PROPERTY_NAME_MAP;

  static {
    Map<String, String> map = new HashMap<>();
    for (BigQueryConnectionProperty p : VALID_PROPERTIES) {
      map.put(p.getName().toUpperCase(Locale.ROOT), p.getName());
    }
    for (BigQueryConnectionProperty p : AUTH_PROPERTIES) {
      map.put(p.getName().toUpperCase(Locale.ROOT), p.getName());
    }
    for (BigQueryConnectionProperty p : PROXY_PROPERTIES) {
      map.put(p.getName().toUpperCase(Locale.ROOT), p.getName());
    }
    for (String p : OVERRIDE_PROPERTIES) {
      map.put(p.toUpperCase(Locale.ROOT), p);
    }
    for (String p : BYOID_PROPERTIES) {
      map.put(p.toUpperCase(Locale.ROOT), p);
    }
    for (String p : NETWORK_PROPERTIES) {
      map.put(p.toUpperCase(Locale.ROOT), p);
    }
    PROPERTY_NAME_MAP = Collections.unmodifiableMap(map);
  }

  private BigQueryJdbcUrlUtility() {}

  /**
   * Parses a URI property from the given URI.
   *
   * @param uri The URI to parse.
   * @param property The name of the property to parse.
   * @return The String value of the property, or the default value if the property is not found.
   */
  static String parseUriProperty(String uri, String property) {
    Map<String, String> map = parseUrl(uri);
    if (PROPERTY_NAME_MAP.containsKey(property.toUpperCase(Locale.ROOT))) {
      return map.get(PROPERTY_NAME_MAP.get(property.toUpperCase(Locale.ROOT)));
    }
    return map.get(property);
  }

  /**
   * Parses a URI property from the given URI without validating any other properties.
   *
   * @param uri The URI to parse.
   * @param property The name of the property to parse.
   * @return The String value of the property, or null if the property is not found.
   */
  static String parseUriPropertyWithoutValidation(String uri, String property) {
    if (uri == null) {
      return null;
    }
    int start = 0;
    int len = uri.length();
    while (start < len) {
      int nextSemi = uri.indexOf(';', start);
      int end = (nextSemi == -1) ? len : nextSemi;

      int eqIndex = uri.indexOf('=', start);
      if (eqIndex > start && eqIndex < end) {
        String key = uri.substring(start, eqIndex).trim();
        if (key.equalsIgnoreCase(property)) {
          String value = uri.substring(eqIndex + 1, end);
          return CharEscapers.decodeUriPath(value.replace("+", "%2B"));
        }
      }

      start = end + 1;
    }
    return null;
  }

  /**
   * Immutable result of a single-pass, non-throwing parse of a BigQuery JDBC connection URL.
   *
   * <p>Connection setup uses this result in two phases:
   *
   * <ul>
   *   <li><b>Phase 1 (pre-connect / bootstrap lookup):</b> "Bootstrap" here refers strictly to the
   *       pre-connect logging and telemetry settings ({@code EnableDiagnosticTelemetry}, {@code
   *       LogLevel}, {@code LogPath}, {@code enableGcpLogExporter}) that must be read using
   *       last-wins semantics before opening the pre-connect log scope and before full URL
   *       validation throws.
   *   <li><b>Phase 2 (validation):</b> Once logging is active, callers invoke {@link
   *       #validateAndGetProperties()} to reject malformed segments or invalid percent-encoding (by
   *       1-based segment position only, never echoing raw secret slices) and warn on unknown keys.
   * </ul>
   */
  static final class ParsedConnectionUrl {
    private final String urlPrefix;
    private final Map<String, String> canonicalProperties;
    private final Map<String, String> allowlistedDisplayProperties;
    private final List<Integer> malformedSegmentPositions;
    private final List<Integer> invalidPercentEncodingPositions;
    private final List<String> unknownPropertyKeys;

    ParsedConnectionUrl(
        String urlPrefix,
        Map<String, String> canonicalProperties,
        Map<String, String> allowlistedDisplayProperties,
        List<Integer> malformedSegmentPositions,
        List<Integer> invalidPercentEncodingPositions,
        List<String> unknownPropertyKeys) {
      this.urlPrefix = urlPrefix;
      this.canonicalProperties = Collections.unmodifiableMap(canonicalProperties);
      this.allowlistedDisplayProperties = Collections.unmodifiableMap(allowlistedDisplayProperties);
      this.malformedSegmentPositions = Collections.unmodifiableList(malformedSegmentPositions);
      this.invalidPercentEncodingPositions =
          Collections.unmodifiableList(invalidPercentEncodingPositions);
      this.unknownPropertyKeys = Collections.unmodifiableList(unknownPropertyKeys);
    }

    /**
     * Phase 1 non-throwing last-wins lookup for a pre-connect (bootstrap) property such as {@code
     * LogLevel}, {@code LogPath}, {@code enableGcpLogExporter}, or {@code
     * EnableDiagnosticTelemetry}, matched case-insensitively.
     */
    String getPreConnectProperty(String propertyName) {
      if (propertyName == null) {
        return null;
      }
      String canonicalPropertyName = PROPERTY_NAME_MAP.get(propertyName.toUpperCase(Locale.ROOT));
      return canonicalPropertyName != null
          ? canonicalProperties.get(canonicalPropertyName)
          : canonicalProperties.get(propertyName);
    }

    /**
     * Phase 2 validation step: rejects malformed segments or invalid percent-encoding without
     * echoing raw parameter text, logs warnings for unknown property keys, and returns the
     * canonicalized URL property map.
     */
    Map<String, String> validateAndGetProperties() {
      if (!malformedSegmentPositions.isEmpty()) {
        throw new BigQueryJdbcRuntimeException(
            String.format(
                "Malformed connection property segment at index %d. Expected key=value format.",
                malformedSegmentPositions.get(0)));
      }
      if (!invalidPercentEncodingPositions.isEmpty()) {
        throw new BigQueryJdbcRuntimeException(
            String.format(
                "Invalid URL-encoded value at connection property segment %d.",
                invalidPercentEncodingPositions.get(0)));
      }
      for (String unknownPropertyKey : unknownPropertyKeys) {
        LOG.warning("Wrong value or unknown setting: %s", unknownPropertyKey);
      }
      return canonicalProperties;
    }

    /**
     * Builds a sanitized display URL suitable for {@code DatabaseMetaData.getURL()} and logs.
     *
     * <p>Non-allowlisted URL parameters are omitted (rather than masked as {@code key=*****}) so
     * the returned URL stays syntactically valid for JDBC callers, avoids leaking secret parameter
     * names to secret scanners, and prevents callers or BI tools from feeding {@code *****} back as
     * a literal credential. Out-of-band {@code Properties}/{@code DataSource} credentials are never
     * appended to the URL.
     */
    String toSanitizedDisplayUrl() {
      if (urlPrefix == null) {
        return null;
      }
      if (urlPrefix.isEmpty()) {
        return "";
      }
      String sanitizedUrlPrefix = BigQueryConnection.sanitizeForLog(urlPrefix);
      String normalizedUrlPrefix =
          sanitizedUrlPrefix.startsWith("bigquery:")
              ? "jdbc:" + sanitizedUrlPrefix
              : sanitizedUrlPrefix;
      if (normalizedUrlPrefix.indexOf('=') >= 0
          || normalizedUrlPrefix.indexOf('?') >= 0
          || normalizedUrlPrefix.indexOf('@') >= 0) {
        // A well-formed prefix is scheme://host[:port]; anything else may carry a credential.
        normalizedUrlPrefix = "jdbc:bigquery:";
      }
      if (allowlistedDisplayProperties.isEmpty()) {
        return normalizedUrlPrefix;
      }
      StringBuilder displayUrlBuilder = new StringBuilder(normalizedUrlPrefix);
      for (Entry<String, String> displayEntry : allowlistedDisplayProperties.entrySet()) {
        displayUrlBuilder
            .append(';')
            .append(displayEntry.getKey())
            .append('=')
            .append(displayEntry.getValue());
      }
      return displayUrlBuilder.toString();
    }
  }

  /**
   * Formats an already-decoded {@code PartnerToken} value into the canonical {@code " (GPN:...)"}
   * user-agent header suffix by trimming surrounding whitespace, stripping optional outer
   * parentheses, and requiring a case-insensitive {@code GPN:} prefix. Returns {@code null} when
   * the value does not carry a {@code GPN:} partner identifier.
   *
   * <p>URL percent-decoding is intentionally performed only once in {@link
   * #parseConnectionUrl(String)} so URL values are never double-decoded and discrete {@code
   * Properties}/{@code DataSource} values preserve literal {@code %} sequences.
   */
  static String formatPartnerTokenHeaderValue(String partnerTokenValue) {
    if (partnerTokenValue == null) {
      return null;
    }
    String trimmedToken = partnerTokenValue.trim();
    String unwrappedToken =
        (trimmedToken.startsWith("(") && trimmedToken.endsWith(")") && trimmedToken.length() >= 2)
            ? trimmedToken.substring(1, trimmedToken.length() - 1).trim()
            : trimmedToken;
    if (!unwrappedToken.equals(BigQueryConnection.sanitizeForLog(unwrappedToken))) {
      return null; // control characters must never reach the user-agent header
    }
    if (unwrappedToken.toUpperCase(Locale.ROOT).startsWith("GPN:")) {
      return " (" + unwrappedToken + ")";
    }
    return null;
  }

  /**
   * Performs a single-pass, non-throwing parse of {@code connectionUrl} using last-wins semantics.
   *
   * <p>URLs are intentionally not cached in static memory to avoid retaining plaintext credentials
   * across connections and to avoid global lock contention during concurrent connect bursts.
   */
  static ParsedConnectionUrl parseConnectionUrl(String connectionUrl) {
    if (connectionUrl == null) {
      return new ParsedConnectionUrl(
          null,
          Collections.emptyMap(),
          Collections.emptyMap(),
          Collections.emptyList(),
          Collections.emptyList(),
          Collections.emptyList());
    }

    int firstSemicolonIndex = connectionUrl.indexOf(';');
    if (firstSemicolonIndex == -1) {
      return new ParsedConnectionUrl(
          connectionUrl,
          Collections.emptyMap(),
          Collections.emptyMap(),
          Collections.emptyList(),
          Collections.emptyList(),
          Collections.emptyList());
    }

    String urlPrefix = connectionUrl.substring(0, firstSemicolonIndex);
    String parameterSection = connectionUrl.substring(firstSemicolonIndex + 1);
    Map<String, String> canonicalProperties = new LinkedHashMap<>();
    Map<String, String> allowlistedDisplayProperties = new LinkedHashMap<>();
    List<Integer> malformedSegmentPositions = new ArrayList<>();
    List<Integer> invalidPercentEncodingPositions = new ArrayList<>();
    List<String> unknownPropertyKeys = new ArrayList<>();

    // Parse all PartnerToken occurrences separately because valid tokens may contain ';'.
    Matcher partnerTokenMatcher = PARTNER_TOKEN_PATTERN.matcher(parameterSection);
    StringBuffer remainingParameterSection = null;
    while (partnerTokenMatcher.find()) {
      if (remainingParameterSection == null) {
        remainingParameterSection = new StringBuffer();
      }
      String encodedPartnerToken = partnerTokenMatcher.group(1);
      String decodedPartnerToken = encodedPartnerToken;
      if (decodedPartnerToken.indexOf('%') >= 0) {
        try {
          decodedPartnerToken = CharEscapers.decodeUriPath(decodedPartnerToken.replace("+", "%2B"));
        } catch (IllegalArgumentException ignored) {
          // Keep original partner token text when '%' is not a valid percent-escape.
        }
      }
      String formattedPartnerToken = formatPartnerTokenHeaderValue(decodedPartnerToken);
      if (formattedPartnerToken != null) {
        canonicalProperties.put(PARTNER_TOKEN_PROPERTY_NAME, formattedPartnerToken);
        if (BigQueryConnection.isSafeToLogProperty(PARTNER_TOKEN_PROPERTY_NAME)) {
          allowlistedDisplayProperties.put(
              PARTNER_TOKEN_PROPERTY_NAME,
              BigQueryConnection.sanitizeForLog(encodedPartnerToken.trim()));
        }
      } else {
        canonicalProperties.remove(PARTNER_TOKEN_PROPERTY_NAME);
        allowlistedDisplayProperties.remove(PARTNER_TOKEN_PROPERTY_NAME);
      }
      partnerTokenMatcher.appendReplacement(remainingParameterSection, "");
    }
    if (remainingParameterSection != null) {
      partnerTokenMatcher.appendTail(remainingParameterSection);
      parameterSection = remainingParameterSection.toString();
    }

    int segmentPosition = 0;
    int segmentStart = 0;
    int parameterSectionLength = parameterSection.length();
    while (segmentStart <= parameterSectionLength) {
      int nextSemicolonIndex = parameterSection.indexOf(';', segmentStart);
      int segmentEnd = (nextSemicolonIndex == -1) ? parameterSectionLength : nextSemicolonIndex;
      String segment = parameterSection.substring(segmentStart, segmentEnd);
      segmentStart =
          (nextSemicolonIndex == -1) ? parameterSectionLength + 1 : nextSemicolonIndex + 1;

      if (segment.trim().isEmpty()) {
        continue;
      }
      segmentPosition++;

      int equalsIndex = segment.indexOf('=');
      if (equalsIndex <= 0 || segment.substring(0, equalsIndex).trim().isEmpty()) {
        malformedSegmentPositions.add(segmentPosition);
        continue;
      }
      String uppercasePropertyKey =
          segment.substring(0, equalsIndex).trim().toUpperCase(Locale.ROOT);
      String canonicalPropertyName = PROPERTY_NAME_MAP.get(uppercasePropertyKey);
      if (canonicalPropertyName == null) {
        // Some tools pass unknown keys; preserve compatibility by warning in Phase 2 instead of
        // failing the connection, while keeping unknown keys out of the sanitized display URL.
        String truncatedPropertyKey =
            uppercasePropertyKey.length() > 32
                ? uppercasePropertyKey.substring(0, 32) + "..."
                : uppercasePropertyKey;
        unknownPropertyKeys.add(BigQueryConnection.sanitizeForLog(truncatedPropertyKey));
        continue;
      }

      String encodedPropertyValue = segment.substring(equalsIndex + 1);
      String decodedPropertyValue;
      try {
        decodedPropertyValue = CharEscapers.decodeUriPath(encodedPropertyValue.replace("+", "%2B"));
      } catch (IllegalArgumentException e) {
        invalidPercentEncodingPositions.add(segmentPosition);
        continue;
      }
      canonicalProperties.put(canonicalPropertyName, decodedPropertyValue);
      // Omit non-allowlisted URL parameters from the display URL (DatabaseMetaData.getURL()
      // contract) so credentials embedded in a URL never leak into metadata, traces, or logs.
      if (BigQueryConnection.isSafeToLogProperty(canonicalPropertyName)) {
        allowlistedDisplayProperties.put(
            canonicalPropertyName, BigQueryConnection.sanitizeForLog(encodedPropertyValue));
      }
    }

    return new ParsedConnectionUrl(
        urlPrefix,
        canonicalProperties,
        allowlistedDisplayProperties,
        malformedSegmentPositions,
        invalidPercentEncodingPositions,
        unknownPropertyKeys);
  }

  /**
   * Returns a sanitized display URL with the {@code jdbc:bigquery:} prefix preserved and all
   * non-allowlisted ({@code !SAFE_TO_LOG_PROPERTIES}) URL parameters omitted.
   */
  static String sanitizeUrlForDisplay(String connectionUrl) {
    return parseConnectionUrl(connectionUrl).toSanitizedDisplayUrl();
  }

  /**
   * Validates a caller-supplied connection property key from {@code Properties}, rejecting
   * delimiters ({@code ';'}, {@code '='}), ASCII control characters, blank keys, and
   * leading/trailing whitespace so caller keys cannot inject or forge sibling connection
   * properties.
   */
  static String validatePropertyKey(Object propertyKeyObject) {
    if (propertyKeyObject == null) {
      throw new BigQueryJdbcRuntimeException("Connection property key must not be null.");
    }
    String propertyKey = String.valueOf(propertyKeyObject);
    if (propertyKey.isEmpty() || !propertyKey.equals(propertyKey.trim())) {
      throw new BigQueryJdbcRuntimeException(
          "Invalid connection property key: key must not be empty or contain leading/trailing"
              + " whitespace.");
    }
    for (int index = 0; index < propertyKey.length(); index++) {
      char character = propertyKey.charAt(index);
      if (character == ';' || character == '=' || character < 0x20 || character == 0x7F) {
        throw new BigQueryJdbcRuntimeException(
            "Invalid connection property key: key must not contain ';', '=', or control"
                + " characters.");
      }
    }
    return propertyKey;
  }

  /**
   * Parses the URL into a map of key-value pairs, validating that all segments are well-formed.
   *
   * @param url The URL to parse.
   * @return An unmodifiable map of canonical property names to decoded values.
   * @throws BigQueryJdbcRuntimeException if any segment is malformed or has invalid URL encoding.
   */
  static Map<String, String> parseUrl(String url) {
    return parseConnectionUrl(url).validateAndGetProperties();
  }

  static boolean isUrlLogPathAllowed() {
    try {
      String prop = System.getProperty(ALLOW_URL_LOG_PATH_SYSTEM_PROPERTY);
      if (prop == null) {
        return true;
      }
      String trimmed = prop.trim();
      return trimmed.isEmpty() || "true".equalsIgnoreCase(trimmed) || "1".equals(trimmed);
    } catch (SecurityException e) {
      return true;
    }
  }

  static String resolveEffectiveLogPath(
      String urlLogPath, String envLogPath, boolean allowDefaultFallback) {
    if (!isUrlLogPathAllowed()) {
      return envLogPath;
    }
    if (urlLogPath != null) {
      return urlLogPath;
    }
    if (envLogPath != null) {
      return envLogPath;
    }
    return allowDefaultFallback ? DEFAULT_LOG_PATH : null;
  }

  /**
   * Appends the given properties to the given URL.
   *
   * @param url The URL to append the properties to.
   * @param properties The properties to append.
   * @return The string value of the updated URL.
   */
  static String appendPropertiesToURL(String url, String callerClassName, Properties properties) {
    LOG.finest(() -> "++enter++  " + callerClassName);
    if (properties == null || properties.isEmpty()) {
      return url;
    }
    StringBuilder urlBuilder = new StringBuilder(url);
    for (Entry<Object, Object> entry : properties.entrySet()) {
      Object rawKey = entry.getKey();
      Object rawValue = entry.getValue();
      if (rawKey != null && rawValue != null) {
        String key = validatePropertyKey(rawKey);
        String valueStr = String.valueOf(rawValue);
        if (!valueStr.isEmpty()) {
          LOG.finest(
              () ->
                  String.format(
                      "Appending %s with value %s to URL",
                      BigQueryConnection.sanitizeForLog(key),
                      BigQueryConnection.maskPropertyValue(key, valueStr)));
          String encodedValue =
              UrlEscapers.urlFormParameterEscaper().escape(valueStr).replace("+", "%20");
          urlBuilder.append(";").append(key).append("=").append(encodedValue);
        }
      }
    }
    return urlBuilder.toString();
  }

  static boolean convertToBoolean(String value, String propertyName) {
    int integerValue;

    try {
      if (value.equalsIgnoreCase("true")) {
        integerValue = 1;
      } else if (value.equalsIgnoreCase("false")) {
        integerValue = 0;
      } else {
        integerValue = Integer.parseInt(value);
      }

    } catch (NumberFormatException ex) {
      IllegalArgumentException e =
          new IllegalArgumentException(
              String.format(
                  "Invalid value for %s. For Boolean connection properties, use 0 for false and 1 for"
                      + " true.",
                  propertyName),
              ex);
      LOG.severe(e.getMessage(), e);
      throw e;
    }
    if (integerValue == 1) {
      return true;
    } else if (integerValue == 0) {
      return false;
    } else {
      IllegalArgumentException ex =
          new IllegalArgumentException(
              String.format(
                  "Invalid value for %s. For Boolean connection properties, use 0 for false and 1 for"
                      + " true.",
                  propertyName));
      LOG.severe(ex.getMessage(), ex);
      throw ex;
    }
  }

  public static Level parseLogLevel(String logLevelString) {
    int logLevel = logLevelString != null ? Integer.parseInt(logLevelString) : DEFAULT_LOG_LEVEL;
    switch (logLevel) {
      case 8:
        return Level.ALL;
      case 7:
        return Level.FINEST;
      case 6:
        return Level.FINER;
      case 5:
        return Level.FINE;
      case 4:
        return Level.CONFIG;
      case 3:
        return Level.INFO;
      case 2:
        return Level.WARNING;
      case 1:
        return Level.SEVERE;
      case 0:
      default:
        LOG.info("%s value not provided, defaulting to %s.", LOG_LEVEL_PROPERTY_NAME, Level.OFF);
        return Level.OFF;
    }
  }

  static Map<String, String> parsePropertiesMapFromValue(
      String propertiesString, String propertyName, String context) {
    if (propertiesString == null || propertiesString.isEmpty()) {
      LOG.fine("Unable to parse property name: %s from context: %s", propertyName, context);
      return null;
    }
    Map<String, String> propertiesMap = new LinkedHashMap<>();
    for (String keyValuePair : Splitter.on(",").split(propertiesString)) {
      List<String> keyValueParts = Splitter.on("=").limit(2).splitToList(keyValuePair);
      if (keyValueParts.size() == 2) {
        String entryKey = keyValueParts.get(0).trim();
        if (entryKey.isEmpty()) {
          throw new BigQueryJdbcRuntimeException(
              String.format("Invalid empty key in %s.", propertyName));
        }
        if (propertiesMap.containsKey(entryKey)) {
          throw new BigQueryJdbcRuntimeException(
              String.format(
                  "Duplicate key '%s' in %s.",
                  BigQueryConnection.sanitizeForLog(entryKey), propertyName));
        }
        propertiesMap.put(entryKey, keyValueParts.get(1));
      } else {
        LOG.warning(
            "Invalid KeyValue pair: %s found in context: %s for property name: %s",
            BigQueryConnection.sanitizeForLog(keyValuePair), context, propertyName);
      }
    }
    return propertiesMap;
  }

  static DatasetId parseDefaultDataset(String defaultDataset) {
    if (defaultDataset == null || defaultDataset.trim().isEmpty()) {
      return null;
    }

    String trimmed = defaultDataset.trim();
    int colonIdx = trimmed.lastIndexOf(':');
    if (colonIdx >= 0) {
      String project = trimmed.substring(0, colonIdx).trim();
      String dataset = trimmed.substring(colonIdx + 1).trim();
      if (project.isEmpty() || dataset.isEmpty()) {
        throw new BigQueryJdbcRuntimeException(
            "DefaultDataset format is invalid. Supported options are datasetId, "
                + "catalog.namespace, projectId:datasetId, or projectId:catalog.namespace");
      }
      return DatasetId.of(project, dataset);
    }

    return DatasetId.of(trimmed);
  }

  /**
   * Reads {@code GOOGLE_CLOUD_UNIVERSE_DOMAIN} from the environment. Returns {@code null} when the
   * variable is unset, or {@code googleapis.com} when set to an empty/whitespace string so callers
   * override GAX EndpointContext's raw {@code System.getenv} read instead of producing an empty
   * host.
   */
  static String getEnvUniverseDomain() {
    return resolveEnvUniverseDomain(readRawEnvUniverseDomain());
  }

  static String readRawEnvUniverseDomain() {
    return System.getenv(GOOGLE_CLOUD_UNIVERSE_DOMAIN_ENV_VAR);
  }

  static String resolveEnvUniverseDomain(String rawEnvValue) {
    if (rawEnvValue == null) {
      return null;
    }
    String trimmed = rawEnvValue.trim();
    return trimmed.isEmpty() ? DEFAULT_UNIVERSE_DOMAIN_VALUE : trimmed;
  }

  /** Trims a universe domain string and normalizes empty/whitespace values to {@code null}. */
  static String normalizeUniverseDomain(String universeDomain) {
    if (universeDomain == null) {
      return null;
    }
    String trimmed = universeDomain.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  /** Derives the Security Token Service (STS) token URI from the resolved universe domain. */
  static String formatByoidTokenUri(String universeDomain) {
    String normalized = normalizeUniverseDomain(universeDomain);
    String domain = normalized != null ? normalized : DEFAULT_UNIVERSE_DOMAIN_VALUE;
    return String.format(STS_TOKEN_URI_FORMAT, domain);
  }
}

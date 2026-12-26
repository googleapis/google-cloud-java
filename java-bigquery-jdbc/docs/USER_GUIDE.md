# Google BigQuery JDBC Driver User Guide

This guide provides comprehensive instructions for configuring, developing with, and optimizing the **Google BigQuery JDBC Driver** (`google-cloud-bigquery-jdbc`).

> [!NOTE]
> This guide is aligned with and references the official [Google Cloud BigQuery JDBC Documentation](https://cloud.google.com/bigquery/docs/jdbc-for-bigquery) and [Running Queries with the JDBC Driver](https://cloud.google.com/bigquery/docs/jdbc-for-bigquery#run_queries_with_the_driver).

---

## Table of Contents
1. [Overview & Prerequisites](#1-overview--prerequisites)
2. [Connection URL Syntax & Quickstart](#2-connection-url-syntax--quickstart)
3. [Authentication Modes & Configuration](#3-authentication-modes--configuration)
4. [Connection Properties Reference](#4-connection-properties-reference)
5. [Data Type Mapping Reference](#5-data-type-mapping-reference)
6. [JDBC Driver Architecture & Core Features](#6-jdbc-driver-architecture--core-features)
   - [Multi-Statement Sessions & Transaction Management](#multi-statement-sessions--transaction-management)
   - [High-Throughput Storage Read & Write APIs](#high-throughput-storage-read--write-apis)
   - [DatabaseMetaData Case Sensitivity and Search Patterns](#databasemetadata-case-sensitivity-and-search-patterns)
7. [Feature Examples & Code Snippets](#7-feature-examples--code-snippets)
   - [Transactions (Manual Commit & Rollback)](#transactions-manual-commit--rollback)
   - [Connecting to a Pre-Existing Session](#connecting-to-a-pre-existing-session)
   - [Prepared Statements & Parameter Binding](#prepared-statements--parameter-binding)
   - [Callable Statements & Stored Procedures](#callable-statements--stored-procedures)
   - [Batch Ingestion with Storage Write API](#batch-ingestion-with-storage-write-api)
   - [High-Throughput Storage Read API](#high-throughput-storage-read-api)
   - [Struct & Array Column Operations](#struct--array-column-operations)
   - [Service Account Impersonation](#service-account-impersonation)
8. [High-Throughput & Performance Tuning](#8-high-throughput--performance-tuning)
9. [Framework Integration & Deployment](#9-framework-integration--deployment)
   - [Spring Boot (application.yml)](#spring-boot-applicationyml)
   - [Key Deployment Guidelines](#key-deployment-guidelines)
10. [Logging, Diagnostics & Troubleshooting](#10-logging-diagnostics--troubleshooting)
11. [Official Documentation References](#11-official-documentation-references)

---

## 1. Overview & Prerequisites

The BigQuery JDBC Driver enables Java applications, BI tools, and ETL pipelines to interact with Google Cloud BigQuery using the standard Java Database Connectivity (JDBC) API (JDBC 4.2 compliant).

### Prerequisites
- **Java Runtime**: JDK 8 or higher (JDK 11, 17, or 21 recommended).
- **Google Cloud Platform**:
  - An active GCP Project with BigQuery API enabled.
  - Required IAM roles (e.g., `BigQuery Data Viewer`, `BigQuery Job User`).

### Installation Coordinates

**Maven**:
```xml
<dependency>
  <groupId>com.google.cloud</groupId>
  <artifactId>google-cloud-bigquery-jdbc</artifactId>
  <version>1.1.0</version> <!-- Replace with desired version -->
</dependency>
```

**Gradle**:
```groovy
implementation 'com.google.cloud:google-cloud-bigquery-jdbc:1.1.0'
```

---

## 2. Connection URL Syntax & Quickstart

The JDBC connection string format for BigQuery is:

```
jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=<PROJECT_ID>;[DefaultDataset=<DATASET_ID>;][Property1=Value1;...]
```

### Basic Quickstart Example

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class BigQueryQuickstart {
  public static void main(String[] args) throws Exception {
    String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
        + ";ProjectId=my-gcp-project-id"
        + ";DefaultDataset=my_dataset"
        + ";OAuthType=3"; // 3 = Application Default Credentials (ADC)

    try (Connection conn = DriverManager.getConnection(url);
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery("SELECT name, age FROM `my-gcp-project-id.my_dataset.users` LIMIT 10")) {
      
      while (rs.next()) {
        System.out.printf("User: %s, Age: %d%n", rs.getString("name"), rs.getInt("age"));
      }
    }
  }
}
```

---

## 3. Authentication Modes & Configuration

The driver supports multiple OAuth 2.0 and identity workflows specified via the `OAuthType` connection property.

| `OAuthType` | Authentication Strategy / Variant | Required Properties | Supported / Optional Properties | Notes |
| :---: | :--- | :--- | :--- | :--- |
| **`0`** | **Service Account Key File (JSON)** | `OAuthPvtKeyPath` | `OAuthServiceAcctEmail` | Path to service account `.json` key file. Service account email and private key are automatically extracted from the file. |
| **`0`** | **Service Account Key File (P12)** | `OAuthPvtKeyPath`, `OAuthServiceAcctEmail` | `OAuthP12Password` | Path to `.p12` key file. Requires explicit `OAuthServiceAcctEmail` as `.p12` files do not contain email metadata. `OAuthP12Password` defaults to `notasecret`. |
| **`0`** | **Service Account Key String (JSON)** | `OAuthPvtKey` | `OAuthServiceAcctEmail` | Raw JSON key file string content in URL. Service account email and private key are automatically extracted from the JSON string. |
| **`0`** | **Service Account Key String (PKCS#8 / P12 Bytes)** | `OAuthPvtKey`, `OAuthServiceAcctEmail` | `OAuthP12Password` | Raw PKCS#8 or P12 bytes key string content in URL. Requires explicit `OAuthServiceAcctEmail`. |
| **`1`** | **User Account (Interactive 3-Legged OAuth)** | None (for built-in client app) | `OAuthClientId`, `OAuthClientSecret` | Launches local browser tab for interactive user login on desktop. Built-in client ID/secret used if omitted. Custom `OAuthClientId` values must be configured as a **Desktop app** OAuth 2.0 client. |
| **`2`** | **Pre-generated Access Token** | `OAuthAccessToken` | `OAuthAccessTokenReadonly` | Uses short-lived bearer token directly. `OAuthAccessTokenReadonly` defaults to `false`. |
| **`2`** | **Pre-generated Refresh Token** | `OAuthRefreshToken`, `OAuthClientId`, `OAuthClientSecret` | None | Uses refresh token with client credentials to automatically mint access tokens. |
| **`3`** | **Application Default Credentials (ADC)** | None | None | Uses GCP standard credential resolution (`GOOGLE_APPLICATION_CREDENTIALS` env var or `gcloud` CLI context). |
| **`4`** | **Workload / Workforce Identity Federation (BYOID File)** | `OAuthPvtKeyPath` | None | Path to external account credential JSON configuration file. |
| **`4`** | **Workload / Workforce Identity Federation (BYOID Content)** | `OAuthPvtKey` | None | Raw JSON string content of external account credentials. |
| **`4`** | **Workload / Workforce Identity Federation (BYOID Properties)** | `BYOID_AudienceUri`, `BYOID_CredentialSource`, `BYOID_SubjectTokenType` | `BYOID_PoolUserProject`, `BYOID_SA_Impersonation_Uri`, `BYOID_TokenUri` | Inline BYOID connection properties configured directly in connection URL string. |

> [!NOTE]
> **Global Authentication Properties**:
> The following properties are supported across **all** `OAuthType` authentication modes:
> - `universeDomain`: Custom universe domain name for Google Cloud Dedicated (GCD) or non-default Google Cloud environments (defaults to `googleapis.com`).
> - `ServiceAccountImpersonationEmail`, `ServiceAccountImpersonationChain`, `ServiceAccountImpersonationScopes`, `ServiceAccountImpersonationTokenLifetime`: Service account impersonation properties.

### Service Account Authentication Example
```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
    + ";ProjectId=my-gcp-project-id"
    + ";OAuthType=0"
    + ";OAuthPvtKeyPath=/path/to/service-account-key.json";
```

### Service Account Impersonation
To execute queries as an impersonated service account:
```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
    + ";ProjectId=my-gcp-project-id"
    + ";OAuthType=3"
    + ";ServiceAccountImpersonationEmail=target-sa@my-gcp-project.iam.gserviceaccount.com";
```

---

## 4. Connection Properties Reference

> [!TIP]
> **Boolean Connection Properties**:
> For boolean connection properties (such as `OAuthAccessTokenReadonly`, `RequestGoogleDriveScope`, `EnableHighThroughputAPI`, etc.), prefer using boolean values (`true` / `false`) when possible (e.g., `;OAuthAccessTokenReadonly=true`). Numeric representation (`1` / `0`) is also accepted for backwards compatibility.

### Authentication & Impersonation Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `OAuthType` | **Required** (Default: `-1`) | **Required.** Specifies the authentication mechanism: `0` (Service Account), `1` (User Account), `2` (Pre-generated Token / Refresh Token), `3` (ADC), `4` (Workload & Workforce Identity Federation / BYOID). |
| `OAuthServiceAcctEmail` | `null` | Service Account email address for Service Account authentication or token scope. |
| `OAuthPvtKeyPath` | `null` | Path to JSON or P12 private key file for Service Account authentication. |
| `OAuthPvtKey` | `null` | Raw PKCS#8 private key string content for Service Account authentication. |
| `OAuthP12Password` | `notasecret` | Password for accessing encrypted `.p12` key files. |
| `OAuthAccessToken` | `null` | Pre-generated OAuth 2.0 access token string. |
| `OAuthAccessTokenReadonly` | `false` | Indicates whether the pre-generated access token has read-only scope. |
| `OAuthRefreshToken` | `null` | Pre-generated refresh token to automatically mint access tokens. |
| `OAuthClientId` | *Google Client ID* | OAuth 2.0 Client ID for user authentication or refresh token flows. For `OAuthType=1`, custom client IDs must be configured as a **Desktop app** OAuth 2.0 client so dynamic loopback redirect URIs (`http://127.0.0.1:<port>` or `http://[::1]:<port>`) are accepted. |
| `OAuthClientSecret` | *Google Secret* | OAuth 2.0 Client Secret for user authentication or refresh token flows. |
| `ServiceAccountImpersonationEmail` | `null` | Target Service Account email to impersonate for query job execution. |
| `ServiceAccountImpersonationChain` | `null` | Comma-separated list of service account emails representing the impersonation chain. |
| `ServiceAccountImpersonationScopes` | `https://www.googleapis.com/auth/bigquery` | Comma-separated OAuth 2.0 scopes for impersonated credentials. |
| `ServiceAccountImpersonationTokenLifetime` | `3600` | Lifetime (in seconds) for impersonated service account tokens. |
| `RequestGoogleDriveScope` | `0` | If `1` (or `true`), appends the Google Drive read-only scope (`https://www.googleapis.com/auth/drive.readonly`) to query external Drive tables. |

### Workload & Workforce Identity Federation (BYOID) Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `BYOID_AudienceUri` | `null` | Audience URI corresponding to the Workforce/Workload identity pool provider. |
| `BYOID_CredentialSource` | `null` | File path or JSON content defining the external subject token source. |
| `BYOID_PoolUserProject` | `null` | Google Cloud project number associated with the workforce pool. |
| `BYOID_SA_Impersonation_Uri` | `null` | Service Account impersonation URL for Workload Identity Federation. |
| `BYOID_SubjectTokenType` | `urn:ietf:params:oauth:tokentype:id_token` | Type of subject token provided (e.g., `urn:ietf:params:oauth:tokentype:jwt`). |
| `BYOID_TokenUri` | `https://sts.<universeDomain>/v1/token` (`https://sts.googleapis.com/v1/token`) | Security Token Service (STS) token exchange endpoint URI for inline `BYOID_*` properties only (ignored for External Account JSON files or `OAuthPvtKey` payloads). Derived from explicit `universeDomain` when omitted (defaults to `https://sts.googleapis.com/v1/token`). |

### Core Query & Catalog Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `ProjectId` | *Default Project* | Google Cloud Project ID for billing and query execution. |
| `DefaultDataset` | `null` | Default dataset scope for unqualified table references in SQL queries and metadata catalog filtering (when `FilterTablesOnDefaultDataset=true`). |
| `AdditionalProjects` | `null` | Comma-separated list of additional project IDs accessible for catalog discovery and querying. |
| `EnableProjectDiscovery` | `false` | Automatically discovers all accessible Google Cloud projects as catalog entries when `true`. |
| `FilterTablesOnDefaultDataset` | `false` | When `true`, restricts `DatabaseMetaData.getTables()` and `getColumns()` to `DefaultDataset` whenever catalog/schema parameters are omitted or set to wildcard (`%`), preventing full project scans. The substituted `DefaultDataset` is treated as a literal dataset name so underscores are not `LIKE` wildcards. |
| `Location` | *Auto-detected* | GCP location/region for dataset and job execution (e.g., `US`, `EU`, `asia-east1`). |
| `QueryDialect` | `SQL` | Query dialect: `SQL` (Standard SQL) or `LEGACY_SQL`. |
| `UseQueryCache` | `true` | Enables or disables BigQuery query result caching. |
| `MaximumBytesBilled` | `0` (unlimited) | Limits bytes billed per query; query fails without cost if estimated bytes exceed this limit. |
| `Labels` | `null` | Comma-separated `key=value` pairs attached to query jobs (e.g., `env=prod,dept=analytics`). Duplicate or empty keys in URL/`Properties` strings are rejected; see [Configuration precedence and credential handling](#configuration-precedence-and-credential-handling). |
| `JobCreationMode` | `2` | Job creation strategy: `1` (`JOB_CREATION_REQUIRED` - forces explicit query job creation for every query) or `2` (`JOB_CREATION_OPTIONAL` - default, allows queries to execute directly without creating explicit jobs when possible). |
| `MaxResults` | `10000` | Maximum number of rows returned per page during standard REST result set iteration. |
| `AllowLargeResults` | `true` | Allows large query results (required when using legacy SQL destination tables). |
| `LargeResultTable` | `null` | Destination table name for query result sets. If omitted when `LargeResultDataset` is set, the driver automatically generates a unique temporary table name (`temp_table_<epochMs>_<uuid>`). |
| `LargeResultDataset` | `null` | Destination dataset name for query result sets. If the specified dataset does not exist, the driver automatically creates it. Under Legacy SQL mode, defaults to creating/using `_jdbc_tmp`. |
| `LargeResultsDatasetExpirationTime` | `3600000` (1 hour) | Non-negative expiration time (in milliseconds) for temporary destination tables in auto-created destination datasets (`0` sets unlimited expiration; positive values under 1 hour are clamped to `3600000` ms with a warning). |
| `KMSKeyName` | `null` | Cloud KMS key resource name used for encrypting query results and destination tables. |

### Session & Transaction Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `EnableSession` | `false` | Enables BigQuery multi-statement session creation and transaction support (`BEGIN`, `COMMIT`, `ROLLBACK`). |
| `QueryProperties` | `null` | Comma-separated `key=value` pairs passed as connection-level job properties (e.g., `QueryProperties=session_id=<session_id>` to connect to a pre-existing session). Duplicate or empty keys in URL/`Properties` strings (and case-variant `session_id` duplicates across all sources) are rejected; see [Configuration precedence and credential handling](#configuration-precedence-and-credential-handling). |

### Data Types & Extended Precision Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `EnableTimestampPicos` | `false` | Enables 12-digit picosecond precision for `TIMESTAMP(12)` data types. When enabled, `TIMESTAMP(12)` columns are retrieved with 12 fractional digits formatted in UTC (`YYYY-MM-DD HH:MM:SS.ffffffffffff`) via `getString()` and `getObject()`, typed as `Types.VARCHAR` (`12`) with type name `"TIMESTAMP_PICOSECONDS"`. Picosecond precision is incompatible with Legacy SQL (`QueryDialect=BIG_QUERY`). |

> [!IMPORTANT]
> **Writing picosecond values with a `PreparedStatement`.** BigQuery currently truncates
> `TIMESTAMP`-typed query parameters to microsecond precision, even when the target column is
> `TIMESTAMP(12)`. Binding a value via `setTimestamp()` or `setObject(..., Types.TIMESTAMP)`
> therefore silently drops any sub-microsecond digits.
>
> To write full picosecond precision, bind the value as a string; it is coerced to `TIMESTAMP(12)`
> server side with all 12 digits intact:
>
> ```java
> ps.setString(1, "2026-10-05 08:15:30.987654321098");
> ```
>
> Reading picosecond values is unaffected; `getString()` returns all 12 digits on both the REST and
> Storage Read API paths.

### High-Throughput Storage & Write API Properties

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `EnableHighThroughputAPI` | `false` | Enables BigQuery Storage Read API (gRPC/Arrow) for faster result retrieval. Requires `BigQuery Read Session User` (`roles/bigquery.readSessionUser`) IAM permission. |
| `HighThroughputMinTableSize` | `10000` | Minimum query result row count threshold required to trigger the Storage Read API. |
| `HighThroughputActivationRatio` | `2` | Minimum number of result pages required before switching to the Storage Read API. |
| `UnsupportedHTAPIFallback` | `true` | Automatically falls back to standard REST API when Storage Read API is unsupported or lacks permissions. |
| `EnableWriteAPI` | `false` | Enables BigQuery Storage Write API for high-performance batch insert streams. |
| `SWA_ActivationRowCount` | `3` | Minimum row threshold in `executeBatch()` to activate Storage Write API streaming. |
| `SWA_AppendRowCount` | `1000` | Batch row size per append stream request when using Storage Write API. |

### Network, Proxy & Endpoint Overrides

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `ProxyHost` | `null` | Hostname or IP address of the HTTP/HTTPS proxy server. |
| `ProxyPort` | `null` | Port number of the proxy server. |
| `ProxyUid` | `null` | Username for proxy server authentication. |
| `ProxyPwd` | `null` | Password for proxy server authentication. |
| `EndpointOverrides` | `null` | Comma-separated (or semicolon-separated via `Properties`/`DataSource` or `%3B` in URLs) list of custom service endpoint overrides. Supported keys: `BIGQUERY`, `READ_API`, `OAUTH2`. |
| `PrivateServiceConnectUris` | `null` | Alias for `EndpointOverrides`. Accepts the same custom service endpoint override format and supported keys. |
| `universeDomain` | `null` (falls back to `GOOGLE_CLOUD_UNIVERSE_DOMAIN`, then `googleapis.com`) | Domain name for Google Cloud Dedicated (GCD) or custom universe domain instances. Configures BigQuery, Storage Read/Write, Cloud Logging, and Cloud Trace client endpoints. Explicit `universeDomain` also applies to non-JSON credentials (PKCS#8/P12 keys, pre-generated access tokens `OAuthType=2`, and inline `BYOID_*` properties; `UserCredentials` token refreshes for `OAuthType=1` and `OAuthType=2` refresh tokens are rejected outside `googleapis.com`), while `GOOGLE_CLOUD_UNIVERSE_DOMAIN` applies to client endpoints only and JSON credentials always preserve their own `universe_domain`. |
| `SSLTrustStore` | `null` | Path to custom Java TrustStore file containing trusted server certificates for SSL. |
| `SSLTrustStorePwd` | `null` | Password for accessing the custom Java TrustStore file. |
| `SSLTrustStoreType` | *System Default* (`JKS`/`PKCS12`) | Type of the custom Java TrustStore file. |
| `SSLTrustStoreProvider` | `null` | Security provider name for the custom Java TrustStore. |
| `HttpConnectTimeout` | `0` (system default) | HTTP socket connection timeout in milliseconds. |
| `HttpReadTimeout` | `0` (system default) | HTTP socket read timeout in milliseconds. |

### Driver Logging, Retries & Concurrency Tuning

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `LogLevel` | `0` (OFF) | Logging verbosity level (`0` = OFF to `7` = FINEST). Controls internal `java.util.logging` detail. See [Logging, Diagnostics & Troubleshooting](#10-logging-diagnostics--troubleshooting) for level definitions and details. |
| `LogPath` | `""` | Directory path where log files are written when logging is enabled. |
| `Timeout` | `0` (unlimited) | Length of time (in seconds) the connector retries failed API calls before timing out. |
| `JobTimeout` | `0` (unlimited) | Job execution timeout (in seconds) after which BigQuery cancels the query job server-side. |
| `RetryInitialDelay` | `0` | Initial delay (in seconds) before executing the first retry attempt. |
| `RetryMaxDelay` | `0` | Maximum delay limit (in seconds) between retry attempts. |
| `MetaDataFetchThreadCount` | `32` | Thread pool size used to parallelize `DatabaseMetaData` catalog RPC calls. |
| `ConnectionPoolSize` | `10` | Maximum number of idle physical connections retained in `PooledConnectionDataSource`'s built-in pool (`0` = unbounded). Latched from the first physical connection checkout; changing it on the same `PooledConnectionDataSource` afterward has no effect. |
| `ListenerPoolSize` | `10` | Maximum number of `ConnectionEventListener` instances that can be registered on a single `PooledConnection` (`0` = unbounded). **Note:** Attaching any external `ConnectionEventListener` (including a passive metrics or audit observer) permanently detaches that `PooledConnection` from `PooledConnectionDataSource`'s built-in pool; removing the listener later does not re-attach it, and the caller or external pool manager becomes responsible for closing the `PooledConnection`. |
| `RequestReason` | `null` | Reason string passed in the `x-goog-request-reason` HTTP header for auditing. |

### OpenTelemetry & Cloud Observability Exporters

| Property Name | Default Value | Description |
| :--- | :---: | :--- |
| `enableGcpTraceExporter` | `false` | Enables direct exporting of driver OpenTelemetry trace spans to Google Cloud Trace. |
| `enableGcpLogExporter` | `false` | Enables direct exporting of driver OpenTelemetry logs to Google Cloud Logging. |
| `gcpTelemetryProjectId` | `null` | GCP Project ID target for OpenTelemetry log and trace telemetry export. Defaults to query `ProjectId` if omitted. |
| `gcpTelemetryCredentials` | `null` | File path or raw JSON credentials string for OpenTelemetry GCP exporters. |
| `useGlobalOpenTelemetry` | `false` | Instructs the driver to register with the global OpenTelemetry instance (`GlobalOpenTelemetry`) in the JVM environment. |

### Configuration precedence and credential handling

- When a property is set in more than one place, `DataSource` setters win over
  `Properties`, which win over the JDBC URL. Overridden URL property values are
  not parsed or validated (so template placeholders in the URL can be overridden
  by setters or `Properties`), although structural URL errors such as missing
  `=` or invalid percent-encoding are still rejected. An explicit
  `EnableDiagnosticTelemetry` opt-out (`0` or `false`) in any source always wins.
- `DatabaseMetaData.getURL()` returns only the connection endpoint, without any
  connection properties, so it cannot be used to open a second connection. Use
  `Connection.getCatalog()` for `ProjectId`, and
  `conn.unwrap(BigQueryConnection.class)` (`getDefaultDataset()`, which returns
  `DatasetId`, and `getLocation()`) for dataset and location metadata.
- `Driver.getPropertyInfo()` returns `null` as the value of credentials and of any
  other property that is not on the driver's safe-to-log list.
- `Labels` and `QueryProperties` values from the URL or from `Properties` reject
  duplicate or empty keys with `SQLException` (an overridden URL value is not
  checked, and `DataSource.setLabels`/`setQueryProperties` maps do not reject
  empty keys). Case-variant `session_id` duplicates in `QueryProperties` are
  rejected with `SQLException` across all sources.
- `Properties` keys that contain `;`, `=`, control characters, or leading or
  trailing spaces are ignored with a warning.
- Empty strings (`""`) from `Properties` or `DataSource` setters, and empty maps
  passed to `DataSource.setQueryProperties` or `DataSource.setLabels`, are
  treated as unset.
- `DatabaseMetaData` schema, table, procedure, and function search patterns
  containing only escaped wildcards (such as `my\_dataset`, `my\_table`,
  `my\_proc`) use direct lookups matching plain literals (case-sensitive by
  default), and patterns with unescaped `%` or `_` match case-sensitively
  against stored names; `columnNamePattern` values match US-ASCII
  case-insensitively. Patterns longer than 8,192 characters or ending in an
  unescaped `\` throw `BigQueryJdbcException` (use `\\` for a literal `\`).
  When `EnableGraphMetadata=true`, graph metadata queries use server-side
  `LOWER(...) LIKE LOWER(?)` matching and reject `\` in `%`-free
  `schemaPattern` values when graph rows are requested. See
  [DatabaseMetaData Case Sensitivity and Search Patterns](#databasemetadata-case-sensitivity-and-search-patterns)
  for details, including `is_case_insensitive = TRUE` datasets.

---

## 5. Data Type Mapping Reference

When running queries through the JDBC driver for BigQuery, data types map as specified in the official [BigQuery JDBC Data Type Mapping](https://cloud.google.com/bigquery/docs/jdbc-for-bigquery#run_queries_with_the_driver):

| BigQuery SQL Type | Java / JDBC Type | Recommended Getter / Setter |
| :--- | :--- | :--- |
| `ARRAY` | `java.sql.Array` | `rs.getArray(col)` |
| `BIGNUMERIC` | `java.math.BigDecimal` | `rs.getBigDecimal(col)` |
| `BOOL` | `java.lang.Boolean` | `rs.getBoolean(col)` |
| `BYTES` | `byte[]` | `rs.getBytes(col)` |
| `DATE` | `java.sql.Date` / `java.time.LocalDate` | `rs.getDate(col)` or `rs.getObject(col, LocalDate.class)` |
| `DATETIME` | `java.sql.Timestamp` / `java.time.LocalDateTime` | `rs.getTimestamp(col)` or `rs.getObject(col, LocalDateTime.class)` |
| `FLOAT64` | `java.lang.Double` | `rs.getDouble(col)` |
| `GEOGRAPHY` | `java.lang.String` | `rs.getString(col)` |
| `INT64` | `java.lang.Long` | `rs.getLong(col)` |
| `INTERVAL` | `java.lang.String` | `rs.getString(col)` |
| `JSON` | `java.lang.String` | `rs.getString(col)` |
| `NUMERIC` | `java.math.BigDecimal` | `rs.getBigDecimal(col)` |
| `STRING` | `java.lang.String` | `rs.getString(col)` |
| `STRUCT` | `java.sql.Struct` | `rs.getObject(col)` (casts to `java.sql.Struct`) |
| `TIME` | `java.sql.Time` / `java.time.LocalTime` | `rs.getTime(col)` or `rs.getObject(col, LocalTime.class)` |
| `TIMESTAMP` | `java.sql.Timestamp` / `java.time.Instant` | `rs.getTimestamp(col)` or `rs.getObject(col, Instant.class)` |

---

## 6. JDBC Driver Architecture & Core Features

### Multi-Statement Sessions & Transaction Management

BigQuery supports **Multi-Statement Sessions**, which preserve state across multiple SQL statements executed on the same connection.

1. **Enabling Sessions (`EnableSession=true`)**:
   - Add `;EnableSession=true` (or `EnableSession=1`) to the JDBC connection URL or DataSource properties.
   - Under default auto-commit mode (`autoCommit=true`), statements execute and commit individually while sharing session state.

2. **Multi-Statement Transactions (`setAutoCommit(false)`)**:
   - Multi-statement transactions require `;EnableSession=true` (calling `setAutoCommit(false)`, `commit()`, or `rollback()` with sessions disabled throws an exception).
   - Calling `conn.setAutoCommit(false)` begins a multi-statement transaction in BigQuery. Statements executed within the transaction block remain uncommitted until `conn.commit()` is explicitly called (or discarded via `conn.rollback()`).
   - If `autoCommit` remains `false`, the driver automatically starts the next transaction block for subsequent statements.
   - Isolation level: `Connection.TRANSACTION_SERIALIZABLE` (BigQuery snapshot isolation).

3. **Using an Existing Session (`QueryProperties=session_id=...`)**:
   - You can attach to a pre-existing BigQuery session by specifying `;QueryProperties=session_id=<existing_session_id>` in the connection URL.

4. **Connection Closure & Lifecycle**:
   - When `conn.close()` is called, sessions created by the driver are automatically terminated to release BigQuery server resources.
   - If a pre-existing session ID was supplied by the user (`QueryProperties=session_id=...`), the session is preserved when the connection is closed.

---

### High-Throughput Storage Read & Write APIs

For enterprise data ingestion and analytics extraction, the driver integrates with BigQuery Storage APIs:

- **Storage Read API (`EnableHighThroughputAPI=true`)**:
  Performs high-speed result extraction over gRPC streams using Apache Arrow instead of REST JSON pagination for large ResultSets.
- **Storage Write API (`EnableWriteAPI=true`)**:
  Enables high-throughput streaming appends for batch operations executed via `PreparedStatement.executeBatch()`.

---

### DatabaseMetaData Case Sensitivity and Search Patterns

- **Identifier case flags:** `DatabaseMetaData.supportsMixedCaseIdentifiers()` and
  `supportsMixedCaseQuotedIdentifiers()` return `true`; all six `stores*Case*Identifiers()`
  methods return `false`. Unquoted and backtick-quoted identifiers behave identically: datasets,
  tables, views, and persistent routines are case-sensitive by default and stored in mixed case.
- **Schemas, tables, procedures, and functions:** In the 7 supported search-pattern methods
  (`getSchemas`, `getTables`, `getColumns`, `getProcedures`, `getProcedureColumns`, `getFunctions`,
  `getFunctionColumns`), schema, table, procedure, and function patterns (including unescaped `%`
  and `_`) match **case-sensitively** against stored names. Pass stored casing; callers or tools
  that uppercase or lowercase names receive zero rows.
- **Columns and routine arguments:** `columnNamePattern` in `getColumns`, `getProcedureColumns`,
  and `getFunctionColumns` matches **US-ASCII case-insensitively** (`A`–`Z` / `a`–`z`). Non-ASCII
  characters require exact case, matching GoogleSQL query resolution.
- **Case-insensitive datasets (`is_case_insensitive = TRUE`):** Patterns without unescaped `%` or
  `_` (including `\_`-escaped literals) and substituted `DefaultDataset` values use direct lookups
  that resolve case-insensitively on BigQuery for **datasets and tables/views** (persistent
  procedures and functions remain case-sensitive). In `getTables()` and `getColumns()`, a
  `tableNamePattern` with unescaped `%` or `_` also ignores case when the schema is such a literal
  dataset name or the substituted `DefaultDataset`: the pattern and table name are compared in
  uppercase, matching BigQuery (`STRASSE%` matches `Straße_1`). The driver reads the dataset's
  setting only when a listed table of a requested type differs from the pattern by case
  alone—including on case-sensitive datasets and across projects in multi-project calls. That read
  requires `bigquery.datasets.get`; without it the call fails. With a wildcard or `null`
  `schemaPattern` (when `DefaultDataset` is not substituted), table patterns stay case-sensitive.
- **Graph metadata (`EnableGraphMetadata=true`):** Graph rows match case-insensitively alongside
  REST rows; when `schemaPattern` has no `%` and contains `\` (such as `my\_dataset`),
  `getTables()` and `getColumns()` reject it with `BigQueryJdbcException` when graph rows are
  requested.

---

## 7. Feature Examples & Code Snippets

### Transactions (Manual Commit & Rollback)
Transactions require `;EnableSession=true` in the connection URL to enable multi-statement transactions in BigQuery:

```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;EnableSession=true;OAuthType=3";

try (Connection conn = DriverManager.getConnection(url)) {
    conn.setAutoCommit(false); // Enable manual transaction control

    try (PreparedStatement debit = conn.prepareStatement("UPDATE finance.accounts SET balance = balance - ? WHERE account_id = ?");
         PreparedStatement credit = conn.prepareStatement("UPDATE finance.accounts SET balance = balance + ? WHERE account_id = ?")) {
        
        debit.setDouble(1, 500.00);
        debit.setLong(2, 1001L);
        debit.executeUpdate();

        credit.setDouble(1, 500.00);
        credit.setLong(2, 2002L);
        credit.executeUpdate();

        conn.commit(); // Commit transaction atomically
    } catch (SQLException e) {
        conn.rollback(); // Rollback on error
        throw e;
    }
}
```

---

### Connecting to a Pre-Existing Session
To attach to an existing BigQuery session created outside the driver:

```java
String existingSessionId = "your_existing_session_id_here";
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;EnableSession=true;"
           + "QueryProperties=session_id=" + existingSessionId + ";OAuthType=3";

try (Connection conn = DriverManager.getConnection(url);
     Statement stmt = conn.createStatement()) {

    // Query tables or temporary objects in the pre-existing session
    try (ResultSet rs = stmt.executeQuery("SELECT * FROM ExistingTempTable")) {
        while (rs.next()) {
            // Process rows...
        }
    }
}
```

---

### Prepared Statements & Parameter Binding
Use `PreparedStatement` to safely bind parameters including primitive types, decimals (`BigDecimal`), temporal values (`Date`, `Timestamp`), and byte arrays (`byte[]`).

```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;OAuthType=3";
String sql = "SELECT order_id FROM sales.orders WHERE order_date = ? AND total_amount >= ? AND status_code = ?";

try (Connection conn = DriverManager.getConnection(url);
     PreparedStatement pstmt = conn.prepareStatement(sql)) {

    pstmt.setDate(1, java.sql.Date.valueOf(LocalDate.of(2026, 7, 22)));
    pstmt.setBigDecimal(2, new BigDecimal("12499.99"));
    pstmt.setString(3, "COMPLETED");

    try (ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
            long orderId = rs.getLong("order_id");
        }
    }
}
```

---

### Callable Statements & Stored Procedures
BigQuery stored procedure outputs are returned as standard result sets (`TableResult`) rather than JDBC `OUT` parameters.

#### Pattern A: Executing a Stored Procedure Returning a ResultSet
```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;OAuthType=3";

try (Connection conn = DriverManager.getConnection(url);
     Statement stmt = conn.createStatement();
     ResultSet rs = stmt.executeQuery("CALL my_dataset.get_top_customers()")) {

    while (rs.next()) {
        String customer = rs.getString("customer_name");
        double spent = rs.getDouble("total_spent");
    }
}
```

#### Pattern B: Retrieving Procedure Output Variables via Multi-Statement Script
To retrieve `OUT` parameters from a procedure, execute a procedural script that declares an output variable, calls the procedure, and returns the variable in a final `SELECT` statement:

```java
String scriptSql = "DECLARE tax_out NUMERIC; "
                 + "CALL my_dataset.calculate_tax(?, tax_out); "
                 + "SELECT tax_out AS calculated_tax;";

try (Connection conn = DriverManager.getConnection(url);
     PreparedStatement pstmt = conn.prepareStatement(scriptSql)) {

    pstmt.setBigDecimal(1, new BigDecimal("1000.00"));

    try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) {
            BigDecimal taxAmount = rs.getBigDecimal("calculated_tax");
        }
    }
}
```

---

### Batch Ingestion with Storage Write API
Enable `;EnableWriteAPI=true` in the connection URL to stream bulk batches via `executeBatch()`.

```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;EnableWriteAPI=true;OAuthType=3";
String sql = "INSERT INTO telemetry.sensor_readings (sensor_id, temperature, is_valid) VALUES (?, ?, ?)";

try (Connection conn = DriverManager.getConnection(url);
     PreparedStatement pstmt = conn.prepareStatement(sql)) {

    for (int i = 0; i < 1000; i++) {
        pstmt.setInt(1, 100 + (i % 10));
        pstmt.setDouble(2, 25.5);
        pstmt.setBoolean(3, true);
        pstmt.addBatch();

        if (i % 500 == 0) {
            pstmt.executeBatch(); // Flushes batch using Storage Write API
        }
    }
    pstmt.executeBatch();
}
```

---

### High-Throughput Storage Read API
Enable `;EnableHighThroughputAPI=true` to stream large query result sets over high-speed gRPC streams using Apache Arrow format.

```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;EnableHighThroughputAPI=true;OAuthType=3";

try (Connection conn = DriverManager.getConnection(url);
     Statement stmt = conn.createStatement();
     ResultSet rs = stmt.executeQuery("SELECT user_id, event_name FROM analytics.user_events WHERE event_date >= '2026-01-01'")) {

    while (rs.next()) {
        String userId = rs.getString("user_id");
        String event = rs.getString("event_name");
    }
}
```

---

### Struct & Array Column Operations
Extract nested BigQuery `STRUCT` columns (using `java.sql.Struct`) and `ARRAY` columns (using `java.sql.Array`).

```java
String query = "SELECT STRUCT('123 Main St' AS street, 'Seattle' AS city) AS address, ['tag1', 'tag2'] AS tags";

try (Connection conn = DriverManager.getConnection(url);
     Statement stmt = conn.createStatement();
     ResultSet rs = stmt.executeQuery(query)) {

    if (rs.next()) {
        // Read STRUCT attributes
        Struct address = (Struct) rs.getObject("address");
        Object[] attrs = address.getAttributes(); // [123 Main St, Seattle]

        // Read ARRAY elements
        Array tagsArray = rs.getArray("tags");
        String[] tags = (String[]) tagsArray.getArray(); // [tag1, tag2]
    }
}
```

---

### Service Account Impersonation
Impersonate a service account using Application Default Credentials (ADC) without managing static service account key files.

> [!NOTE]
> **IAM Roles Required for Impersonation**:
> 1. **Caller Principal (ADC)**: Must have the `roles/iam.serviceAccountTokenCreator` role on the target Service Account.
> 2. **Impersonated Service Account**: Must have `roles/bigquery.jobUser` (to submit query jobs) and `roles/bigquery.dataViewer` (to read target datasets).

```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
    + ";ProjectId=my-project"
    + ";OAuthType=3" // Application Default Credentials (ADC)
    + ";ServiceAccountImpersonationEmail=analytics-executor@my-project.iam.gserviceaccount.com";

try (Connection conn = DriverManager.getConnection(url);
     Statement stmt = conn.createStatement();
     ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM analytics.user_events")) {

    if (rs.next()) {
        long count = rs.getLong(1);
    }
}
```

---

## 8. High-Throughput & Performance Tuning

For large dataset extractions and high-concurrency ingestion, tune the following connection options:

### Storage Read & Write APIs Summary

The BigQuery JDBC driver supports gRPC-accelerated streaming APIs for both reading large result sets and appending batch records:

- **Storage Read API (`EnableHighThroughputAPI=true`)**:
  Streams query result sets over high-speed gRPC channels using Apache Arrow format instead of standard REST JSON pagination. Automatically evaluates minimum table size and page count thresholds before activating.
- **Storage Write API (`EnableWriteAPI=true`)**:
  Streams bulk batch insertions (`PreparedStatement.executeBatch()`) over gRPC append streams instead of concatenated SQL DML statements.

> [!TIP]
> For complete property matrices, activation criteria, and workload tuning scenario matrices for both Storage Read and Write APIs, see the [Storage APIs Guide](STORAGE_APIS.md).

---

### Additional Performance Tuning Options

- **Metadata Thread Pooling**: For applications fetching schema catalog metadata across multiple datasets, set `;MetaDataFetchThreadCount=64` to parallelize catalog RPC calls.

---

### Custom Endpoints, Private Service Connect (PSC) & Universe Domains

For enterprise environments using **VPC Service Controls**, **Private Service Connect (PSC)**, **Regional Endpoints**, or **Google Cloud Dedicated (GCD)** instances, the driver supports full endpoint overriding and universe domain configuration.

#### 1. Endpoint Overrides (`EndpointOverrides`)

The `EndpointOverrides` property allows redirecting traffic for individual Google Cloud services to private IP endpoints, regional gateways, or corporate proxy targets.

**Format**:
```
EndpointOverrides=BIGQUERY=https://bigquery.googleapis.com,OAUTH2=https://oauth2.googleapis.com/token;
```

**Supported Service Keys**:

| Service Key | Target Service / Auth Flow | Default Endpoint URI | When to Use & Applicable Auth Modes |
| :--- | :--- | :--- | :--- |
| **`BIGQUERY`** | BigQuery Core REST API | `https://bigquery.googleapis.com` | Overrides BigQuery REST query execution endpoints for regional gateways or PSC VIPs (**Applies to all `OAuthType` modes**). |
| **`READ_API`** | Storage API (Read & Write) | `https://bigquerystorage.googleapis.com` | Overrides gRPC stream endpoints for Storage Read (HTAPI) and Storage Write (SWA) (**Applies to all `OAuthType` modes**). |
| **`OAUTH2`** | Google OAuth 2.0 Token Server | `https://oauth2.googleapis.com/token` | Overrides OAuth token exchange endpoints for **Service Account (`OAuthType=0`)**, **User Account (`OAuthType=1`)**, and **Refresh Token (`OAuthType=2`)**. |

> [!NOTE]
> **Credentials File Endpoint & Universe Domain Resolution**:
> Self-describing credentials (Service Account JSON keys, External Account / Workload Identity JSON files or `OAuthPvtKey` payloads, and Application Default Credentials—which on Compute Engine read `universe_domain` from the metadata server) always preserve their own `universe_domain` (defaulting to `googleapis.com` when omitted; `authorized_user` JSON with a non-default `universe_domain` is rejected by `google-auth-library-java`) and are never overridden by `universeDomain` or `GOOGLE_CLOUD_UNIVERSE_DOMAIN` (AIP-4115 cross-universe isolation).
> - `universeDomain` in the JDBC URL, connection `Properties`, or `DataSource.setUniverseDomain(...)` configures client endpoints and applies only to non-JSON credentials (PKCS#8/P12 keys, pre-generated access tokens `OAuthType=2`, and inline `BYOID_*` properties; `UserCredentials` token refreshes for `OAuthType=1` and `OAuthType=2` refresh tokens are rejected outside `googleapis.com`); `GOOGLE_CLOUD_UNIVERSE_DOMAIN` configures client endpoints only.
> - To configure a custom STS endpoint for Workload Identity / BYOID (`OAuthType=4`), set `BYOID_TokenUri` (for inline `BYOID_*` properties) or set `token_url` directly inside the External Account JSON file or `OAuthPvtKey` payload. `BYOID_TokenUri` does not override `token_url` inside External Account JSON files, `OAuthPvtKey` payloads, or ADC.
> - `EndpointOverrides=OAUTH2=...` overrides the OAuth token server URI for `OAuthType=0` (Service Account, including `token_uri` inside Service Account JSON keys), `OAuthType=1` (token server URI only, not the browser authorization URI), and `OAuthType=2` (refresh token), but does not override External Account / BYOID (`OAuthType=4`) or ADC (`OAuthType=3`).
> - For Service Account JSON keys (files or inline `OAuthPvtKey` payloads) targeting a custom universe domain, ensure `"universe_domain"` is set inside the JSON so it matches the target client universe; if omitted, the credential defaults to `googleapis.com` and requests fail on universe mismatch (re-download the key or add `"universe_domain"`).

---

#### 2. Private Service Connect URIs (`PrivateServiceConnectUris`)

For VPC setups using explicit Private Service Connect URI aliases:
```
jdbc:bigquery://https://bigquery.googleapis.com:443
  ;ProjectId=my-gcp-project
  ;OAuthType=0
  ;PrivateServiceConnectUris=BIGQUERY=https://bigquery-privateendpoint.p.googleapis.com
```

#### 3. Custom Universe Domains (`universeDomain` / `GOOGLE_CLOUD_UNIVERSE_DOMAIN`)

To target Google Cloud Dedicated (GCD) or custom universe domain instances, specify `universeDomain` in the connection URL (or set the `GOOGLE_CLOUD_UNIVERSE_DOMAIN` environment variable):

```
jdbc:bigquery://https://www.my-universe.cloud:443
  ;ProjectId=my-gcp-project
  ;OAuthType=0
  ;universeDomain=my-universe.cloud
```

---

## 9. Framework Integration & Deployment

### Spring Boot (`application.yml`)
```yaml
spring:
  datasource:
    url: "jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-gcp-project;DefaultDataset=my_dataset;OAuthType=0;OAuthPvtKeyPath=/path/to/key.json"
    driver-class-name: com.google.cloud.bigquery.jdbc.BigQueryDriver
    hikari:
      maximum-pool-size: 10
      minimum-idle: 2
      idle-timeout: 300000
      connection-test-query: SELECT 1
```

### Key Deployment Guidelines
1. **Driver Class**: `com.google.cloud.bigquery.jdbc.BigQueryDriver`
2. **Connection Pooling**: BigQuery connection objects are lightweight wrappers around thread-safe Google API clients. Standard connection pools like HikariCP can be safely used.
3. **IAM Permissions**: Ensure the principal has `BigQuery Data Viewer` and `BigQuery Job User` roles on the target project and dataset.

---

## 10. Logging, Diagnostics & Troubleshooting

### Configuring Connection-Level Logging

The driver includes a built-in logging subsystem built on top of `java.util.logging`. Logging can be configured directly via JDBC URL connection properties or system environment variables:

#### Connection URL Parameters:
```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
    + ";ProjectId=my-gcp-project"
    + ";OAuthType=0"
    + ";LogLevel=5"                      // Set log level (1=SEVERE to 7=FINEST)
    + ";LogPath=/var/log/bigquery-jdbc"; // Output directory for log files
```

#### Environment Variables for Logging:

Logging can also be configured globally across all driver connections using environment variables:

| Environment Variable | Equivalent Connection Property | Description | Example |
| :--- | :--- | :--- | :--- |
| **`BIGQUERY_JDBC_LOG_LEVEL`** | `LogLevel` | Global default log verbosity level (`0`–`7` or `OFF`–`FINEST`). Overridden by `LogLevel` URL parameter. | `export BIGQUERY_JDBC_LOG_LEVEL=5` |
| **`BIGQUERY_JDBC_LOG_PATH`** | `LogPath` | Global output directory for driver log files. Overridden by `LogPath` URL parameter. | `export BIGQUERY_JDBC_LOG_PATH=/var/log/bigquery-jdbc` |

#### Log Level Reference:

| Integer Value | String Constant | `java.util.logging` Level | Description |
| :---: | :---: | :---: | :--- |
| `0` | `OFF` | `Level.OFF` | Logging completely disabled (default). |
| `1` | `SEVERE` | `Level.SEVERE` | Critical errors, connection failures, unrecoverable exceptions. |
| `2` | `WARNING` | `Level.WARNING` | Non-fatal warnings, API fallbacks (e.g., Read API permission denied fallback to REST). |
| `3` | `INFO` | `Level.INFO` | High-level driver events, connection establishment, job submission. |
| `4` | `CONFIG` | `Level.CONFIG` | Driver configuration initialization and property resolution details. |
| `5` | `FINE` | `Level.FINE` | SQL query execution statements, parameter binding, row counts. |
| `6` | `FINER` | `Level.FINER` | Internal method entry (`++enter++`) and exit (`++exit++`) tracing. |
| `7` | `FINEST` | `Level.FINEST` | Maximum diagnostic verbosity, raw batch payloads, Arrow stream packet details. |

#### Log File Naming & Format

Log files are generated inside the specified `LogPath` directory with per-connection log isolation:
- **Global log file**: `BQ-JDBC-GLOBAL.log` (or `BQ-JDBC-GLOBAL-<timestamp>-<rand>.log` on lock/ownership contention), used for pre-connection driver events (such as URL parsing warnings and connection-setup failures before a connection ID exists) and fallback records when a per-connection file cannot be opened; all connection-scoped logs go to the per-connection file.
- **Per-connection log file**: `BQ-JDBC-<yyyyMMddHHmmss>-<shortId>.log` (with a numeric collision suffix if needed).
- **File permissions**: Created directories and log files enforce owner-only permissions (`0700` on directories, `0600` on files) on POSIX filesystems and reject symbolic links.
- **Size cap & rotation**: Each active log file is capped at `1 GiB` by default (configurable via `-Dcom.google.cloud.bigquery.jdbc.maxLogFileBytes=<bytes>`) and rotates onto a single `.1.log` backup file (falling back to in-place truncation if rotation is blocked).
- **URL `LogPath` restriction**: Set `-Dcom.google.cloud.bigquery.jdbc.allowUrlLogPath=false` to ignore `LogPath` values supplied via JDBC URLs or connection `Properties` and restrict file logging to `BIGQUERY_JDBC_LOG_PATH`.

**Standard Log Record Format**:
```text
2026-07-22 14:25:10.123 [conn-bq-8f3a] INFO    12345 --- [     main      ] com.google.cloud.bigquery.jdbc.BigQueryStatement                   executeQuery                  : Executing query: SELECT COUNT(*) FROM `my-project.analytics.orders`
```

- **Timestamp**: `yyyy-MM-dd HH:mm:ss.SSS` in local time.
- **Connection ID (`MDC`)**: Unique identifier `[conn-bq-XXXX]` isolating statements per connection context.
- **Level**: Padded log level (`INFO`, `FINE`, `WARNING`, etc.).
- **Process ID & Thread**: OS Process ID and centered Thread Name.
- **Class & Method**: Fully qualified source class name and method name originating the log message.

---

### OpenTelemetry & Cloud Observability

The BigQuery JDBC driver features native OpenTelemetry (OTel) instrumentation for distributed tracing and Cloud Logging correlation across SQL query executions, prepared statement batching, and gRPC storage streams.

#### Telemetry Connection Properties:

| Connection Property | Type | Default | Description |
| :--- | :---: | :---: | :--- |
| **`enableGcpTraceExporter`** | `Boolean` | `false` | Enables automatic exporting of OpenTelemetry trace spans directly to Google Cloud Trace over OTLP gRPC (`https://telemetry.googleapis.com:443`). |
| **`enableGcpLogExporter`** | `Boolean` | `false` | Enables exporting driver log events directly to Google Cloud Logging with correlated `traceId` and `spanId` context. |
| **`useGlobalOpenTelemetry`** | `Boolean` | `false` | Directs the driver to use the application's global `GlobalOpenTelemetry` instance registered in the JVM context. |
| **`gcpTelemetryProjectId`** | `String` | `null` | Specifies a custom GCP Project ID for telemetry export when different from the main query connection project catalog. |
| **`gcpTelemetryCredentials`** | `String` | `null` | Path or raw JSON string for dedicated service account credentials used for telemetry export. |

#### OpenTelemetry Span Attributes:

Spans generated by the driver automatically capture standard OpenTelemetry database semantic conventions:
- `db.system`: Always set to `bigquery`.
- `db.connection_id`: Unique connection identifier (e.g., `conn-bq-8f3a`).
- `db.statement`: Executed SQL statement text (safely truncated at 32KB to avoid trace payload overflow).
- `db.application`: Application client name (defaults to `Google-BigQuery-JDBC-Driver` or custom partner token).

#### Enabling GCP Cloud Trace & Cloud Logging via JDBC URL:
```java
String url = "jdbc:bigquery://https://bigquery.googleapis.com:443"
    + ";ProjectId=my-gcp-project"
    + ";OAuthType=0"
    + ";OAuthPvtKeyPath=/var/secrets/bq-key.json"
    + ";enableGcpTraceExporter=true"
    + ";enableGcpLogExporter=true";

Connection conn = DriverManager.getConnection(url);
```

#### Programmatic Custom OpenTelemetry Injection:
Applications with an existing `OpenTelemetry` SDK instance can pass it programmatically via connection `Properties`:
```java
OpenTelemetry customOtel = OpenTelemetrySdk.builder()...build();

Properties props = new Properties();
props.put("customOpenTelemetry", customOtel);

Connection conn = DriverManager.getConnection("jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=my-project;OAuthType=3", props);
```

---

### Exception Hierarchy

All driver exceptions inherit from `java.sql.SQLException`:

- **`BigQueryJdbcException`**: Base exception class wrapping underlying Google Cloud API and network RPC errors.
- **`BigQueryJdbcSqlSyntaxErrorException`**: Thrown when standard SQL query validation or parsing fails on the server.
- **`BigQueryConversionException`**: Thrown on data type coercion failures or unparseable target representations.
- **`BigQueryJdbcSqlFeatureNotSupportedException`**: Thrown when an unsupported JDBC API method is invoked.

---

## 11. Official Documentation References

- 🌐 [Official Google Cloud BigQuery JDBC Driver Overview](https://cloud.google.com/bigquery/docs/jdbc-for-bigquery)
- ⚙️ [Running Queries with the JDBC Driver](https://cloud.google.com/bigquery/docs/jdbc-for-bigquery#run_queries_with_the_driver)
- 📊 [BigQuery Quotas & Limits](https://cloud.google.com/bigquery/quotas)

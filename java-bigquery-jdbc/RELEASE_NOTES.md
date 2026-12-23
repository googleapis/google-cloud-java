# BigQuery JDBC Driver Release Notes

All notable customer-facing changes to the Google Cloud BigQuery JDBC driver (`google-cloud-bigquery-jdbc`) are documented below.

*(Versions `1.8.0` through `1.13.0` were published to Maven Central only; standalone direct-download uber-JAR releases resumed with `1.13.1`.)*

---

## 1.13.1 (2026-12-18)

*(Targeted patch release of `google-cloud-bigquery-jdbc` containing the fixes below)*

### Bugs
* Skipped typed URL parsing and validation during connection establishment for properties overridden by `DataSource` setters when configured via `DataSource.setURL()` (matching connection `Properties` overrides, so template placeholders in the JDBC URL can be overridden before calling `getConnection()`; `DataSource.fromUrl()` continues to parse the URL eagerly). Structural URL errors (such as missing `=`) and invalid percent-encoding in recognized property values other than `PartnerToken` continue to be rejected.
* Treated empty maps passed to `DataSource.setQueryProperties()` and `DataSource.setLabels()` as unset instead of overwriting URL-configured values, and skipped checking URL `Labels` / `QueryProperties` values when overridden by a non-empty `DataSource` map (matching `Properties` overrides).
* Trimmed whitespace around `EnableDiagnosticTelemetry` values when resolving opt-out precedence (for example, so a padded URL opt-out such as `EnableDiagnosticTelemetry= 0` still takes precedence over a `DataSource` or `Properties` override enabling telemetry; un-overridden padded values are still rejected as invalid booleans).
* Kept disk file logging strictly opt-in via explicit `LogLevel` or `BIGQUERY_JDBC_LOG_LEVEL` so connections that omit `LogLevel` do not start file logging when an external `java.util.logging.Handler` and `LogPath` / `BIGQUERY_JDBC_LOG_PATH` are present.
* Honored startup and runtime `Logger.setLevel(...)` changes (including external handler and `setUseParentHandlers(...)` updates) for `OpenTelemetryJulHandler` export without affecting active `LogLevel`-configured connections.

---

## 1.13.0 (2026-12-16)

### Important
* **Client-side usage telemetry:**
  * Opting out now immediately discards queued metrics without initiating a flush or blocking on an outbound upload, honors `BIGQUERY_JDBC_TELEMETRY_ENABLED` consistently, and registers at most one JVM shutdown hook.
  * Automatically and permanently suppresses diagnostic telemetry for the remainder of the JVM lifecycle if any connection configures a non-default `universeDomain` (via connection property, `DataSource` setter, `GOOGLE_CLOUD_UNIVERSE_DOMAIN`, or credential universe), `EndpointOverrides`, or `PrivateServiceConnectUris`.
  * Propagates the connection's HTTP proxy (`ProxyHost`/`ProxyPort`/`ProxyUid`/`ProxyPwd`) and `SSLTrustStore*` transport profile to the telemetry transport, shutting telemetry down without flushing if a subsequent established connection uses a conflicting profile.

### Breaking changes
* Replaced `AutoConfiguredOpenTelemetrySdk` with a programmatic `OpenTelemetrySdk` for the driver-owned trace exporter, isolating it from ambient `OTEL_EXPORTER_OTLP_ENDPOINT`, `OTEL_EXPORTER_OTLP_HEADERS`, and `OTEL_TRACES_EXPORTER` settings while continuing to honor `otel.exporter.otlp.protocol` / `OTEL_EXPORTER_OTLP_PROTOCOL` (`grpc` default, `http/protobuf` opt-in).
* Enabling the built-in OpenTelemetry trace exporter (`enableGcpTraceExporter=true`) together with an authenticated proxy (`ProxyUid`/`ProxyPwd`) now fails fast at connect time with a `BigQueryJdbcException`. To keep driver-managed Cloud Logging (`enableGcpLogExporter=true`) working through an authenticated proxy, disable `enableGcpTraceExporter` only; setting `useGlobalOpenTelemetry=true` or passing a custom `OpenTelemetry` instance via `DataSource.setCustomOpenTelemetry(...)` transfers ownership of both trace and log pipelines to the external `OpenTelemetry` instance and disables the driver's built-in Cloud Logging writer. Unauthenticated proxies automatically switch trace export to `http/protobuf`.
* Rejected negative `LargeResultsDatasetExpirationTime` values and clamped positive values under 1 hour (`1`–`3599999` ms) to `3600000` ms (1 hour) with a warning. This property sets the default table lifetime only when the driver creates a new destination dataset—it does not modify existing datasets or override their expiration policies. `0` leaves no default table expiration on driver-created datasets, and omitting the property continues to default to `3600000` ms.

### Bugs
* Propagated `universeDomain`, HTTP proxy settings, and `SSLTrustStore*` configuration to driver-owned OpenTelemetry trace exporters, validated credential universe match fail-closed, and isolated cached trace-exporting OpenTelemetry SDKs by project, target universe, protocol, OAuth2 token URI override, proxy host/port, credential identity, and `SSLTrustStore` identity/rotation.
* Migrated direct Cloud Logging export (`enableGcpLogExporter=true`) to the GAPIC `LoggingClient`, routing it through per-connection gRPC proxy (including authenticated proxies), `SSLTrustStore*`, `universeDomain`, and OAuth scope settings.
* Generated temporary destination table names in `LargeResultDataset` as `temp_table_<epochMs>_<uuid>` instead of using a 4-digit random suffix.
* Handled HTTP `409 Conflict` races when concurrent queries auto-create the same `LargeResultDataset`, propagated `LargeResultsDatasetExpirationTime` to auto-created legacy SQL `_google_jdbc` datasets, and wrapped dataset creation/lookup `BigQueryException` errors in `BigQueryJdbcException`.

---

## 1.12.0 (2026-12-11)

### Breaking changes
* **`DatabaseMetaData.getURL()` returns the endpoint only:** `getURL()` now strips all connection properties (including non-secret `ProjectId`, `DefaultDataset`, and `Location`) and returns only the sanitized `jdbc:bigquery:` connection endpoint (prefixes containing `=`, `?`, or `@` collapse to `jdbc:bigquery:`), so the returned string can no longer be used to open a second connection.
  * **Migration:** Use `Connection.getCatalog()` to read `ProjectId`, and `conn.unwrap(BigQueryConnection.class)` to call `getDefaultDataset()` (returns `DatasetId`) and `getLocation()`.
* **`Driver.getPropertyInfo()` redaction:** `Driver.getPropertyInfo()` now returns `null` for `DriverPropertyInfo.value` on credentials and any property outside the driver's safe-to-log list, and reports connection URL parse errors via `SQLException`.

### Features
* Honored the global Conscrypt opt-out system property (`-Dcom.google.api.gax.httpjson.disableConscrypt=true`), including in the shaded `-all` uber-JAR, so HTTP/JSON transport can fall back to the JVM default TLS provider.

### Bugs
* Passed typed `DataSource` field snapshots and validated `Properties` directly into a unified connect pipeline (`DataSource` > `Properties` > URL, with an explicit `EnableDiagnosticTelemetry` opt-out winning among connection-level sources; see `README.MD` for JVM system property and environment variable precedence) instead of round-tripping through JDBC URL strings. This preserves `,` and `=` inside typed `QueryProperties` and `Labels` maps, applies 15 previously dropped `DataSource` properties (including impersonation, `PrivateServiceConnectUris`, `EndpointOverrides`, telemetry, `OAuthP12Password`, and `BYOID_*` settings), treats empty `DataSource` strings as unset, and keeps `EndpointOverrides` and `PrivateServiceConnectUris` aliases consistent.
* Masked non-allowlisted fields fail-closed in `CONFIG`-level connection diagnostics and removed internal legacy URL round-trip helpers.
* Disabled automatic HTTP `3xx` redirect following in the diagnostic telemetry HTTP transport.

---

## 1.11.0 (2026-12-04)

### Breaking changes
* **Explicit `universeDomain` no longer overrides self-describing JSON credentials:** Service Account JSON keys (files or inline `OAuthPvtKey` payloads), External Account JSON files or `OAuthPvtKey` payloads, and Application Default Credentials (which read `universe_domain` from the metadata server on Compute Engine) always preserve their own `universe_domain` (defaulting to `googleapis.com` when omitted). `universeDomain` (URL, `Properties`, or `DataSource.setUniverseDomain(...)`) configures client endpoints and applies only to non-JSON credentials (PKCS#8/P12 keys, `OAuthType=2` access tokens, and inline `BYOID_*` properties; `UserCredentials` token refreshes for `OAuthType=1` and `OAuthType=2` refresh tokens are rejected outside `googleapis.com`). `GOOGLE_CLOUD_UNIVERSE_DOMAIN` configures client endpoints only. For inline `BYOID_*` without `BYOID_TokenUri`, the driver derives `https://sts.<universeDomain>/v1/token` when `universeDomain` is explicitly set (otherwise `https://sts.googleapis.com/v1/token`).
  * **Migration:** For Service Account JSON keys targeting a custom universe domain, ensure `"universe_domain"` is set inside the JSON (re-download the key or add the field); otherwise the credential defaults to `googleapis.com` and requests fail on universe mismatch.
* **External `ConnectionEventListener` permanently detaches pooled connections:** Registering any external `ConnectionEventListener`—including a passive metrics, logging, or audit observer—on a `PooledConnection` returned by `PooledConnectionDataSource` permanently detaches that `PooledConnection` from the built-in pool. Removing the listener later does not re-attach it. This prevents two pools from concurrently reusing the same physical connection because `javax.sql.ConnectionEventListener` cannot distinguish an external pool manager from a passive observer.
  * **Migration:** Callers that attach an external `ConnectionEventListener` become responsible for managing the detached `PooledConnection` lifecycle and calling `PooledConnection.close()`.
* **Duplicate and empty keys rejected in `Labels` and `QueryProperties`:** URL and `Properties` strings for `Labels` and `QueryProperties` now reject duplicate or empty keys with `SQLException` instead of silently applying last-wins (alongside existing rejection of case-variant `session_id` duplicates in `QueryProperties` across all sources). *(In `1.13.1`, overridden URL values are no longer checked.)*
* **Escaped literal `DatabaseMetaData` patterns use direct lookups:** Schema, table, procedure, and function search patterns containing only escaped wildcards (such as `my\_dataset`, `my\_table`, `my\_proc`) now take the direct lookup path matching plain literals (case-sensitive by default) instead of listing and filtering case-insensitively (patterns with unescaped `%` or `_`, and `columnNamePattern`, continue using US-ASCII case-insensitive matching in `1.11.0`). Search patterns longer than 8,192 characters or ending in an unescaped `\` now throw `BigQueryJdbcException` (use `\\` for a literal backslash).
* **Stricter connection URL, `Properties`, and `ProxyHost` validation:** Malformed URL segments and invalid percent-encoding in recognized property values other than `PartnerToken` are rejected without echoing raw values (`PartnerToken` falls back to the original undecoded value if percent-decoding fails, subject to normal token-format validation; unknown properties are skipped with a warning); `Properties` keys that are blank, have leading/trailing whitespace, or contain `;`, `=`, or control characters are ignored with a warning (non-`String` keys are rejected); `ProxyHost` is trimmed and blank or whitespace-containing values are rejected during parsing.
* **`BigQueryDriver.connect()` error handling:** Accepted URLs that fail with an `IOException` now throw `BigQueryJdbcException` instead of returning `null`, matching the JDBC specification.
* **Arrow `ResultSet` cursor bounds:** Calling Arrow `ResultSet` getters before `next()` or after the last row now throws `SQLException` instead of throwing `IndexOutOfBoundsException` or returning stale values.

### Bugs
* Reworked `PooledConnectionDataSource` and `BigQueryPooledConnection` lifecycle and isolation: each cache miss opens a dedicated physical `BigQueryConnection`, recycled idle connections are wrapped in new `PooledConnection` holders, and returning a connection resets mutable state (closing open statements, resetting `autoCommit` to `true`, rolling back active transactions, aborting driver-created sessions while preserving caller-configured `session_id`, and clearing `clientInfo` and warnings). Returning a connection when the pool is at `ConnectionPoolSize` (`0` = unbounded) closes the excess physical connection, and `Connection.close()` propagates reset `SQLException`s after firing `connectionErrorOccurred`.
* Replaced regex-based SQL `LIKE` compilation in `BigQueryDatabaseMetaData` with an iterative, escape-aware matcher, and bound the `table` parameter positionally in `DatabaseMetaData.getExportedKeys()`.
* Replaced the static `PARSE_CACHE` with a lock-free single-pass URL parser, used `Locale.ROOT` for property-name canonicalization, and decoded `PartnerToken` percent-encoding once for URL values.
* Updated interactive user-account OAuth (`OAuthType=1`) to check desktop browse support before opening a socket, bind the local callback listener to loopback only (`127.0.0.1` or `::1`), enable PKCE and `state` verification, and apply `RequestGoogleDriveScope` and explicit `universeDomain`.
* Improved per-connection file logging: created log directories and files with owner-only POSIX permissions (`0700`/`0600`) plus symlink, ownership, and hard-link checks; added 1 GiB log rotation to a single `.1.log` backup (configurable via `-Dcom.google.cloud.bigquery.jdbc.maxLogFileBytes`, with truncation fallback); isolated per-connection `LogLevel` and `LogPath` directories with cross-process global log locking and interrupt recovery; replaced raw `String` log-parameter routing with typed connection context; masked non-allowlisted URL properties; and added `-Dcom.google.cloud.bigquery.jdbc.allowUrlLogPath=false` to ignore URL, `Properties`, or `DataSource` `LogPath` values (leaving only `BIGQUERY_JDBC_LOG_PATH`).
* Bounded input length (128 characters) and numeric scale/magnitude when parsing epoch-decimal timestamp strings to avoid excessive CPU or memory usage on out-of-range scientific-notation values.
* Guarded Conscrypt socket setup when `SSLTrustStore` is configured without Conscrypt on the classpath, avoiding `NoClassDefFoundError` when falling back to the JDK TLS provider.
* Scoped Storage Read and Write API credentials (and enabled JWT access with scope for Service Account credentials) for custom universe domain environments.
* Honored `MaxResults` when reading child job results in `BigQueryStatement`.
* Fixed `ResultSet.isLast()` when `setMaxRows()` exceeds the actual row count, and decoded Arrow batches directly from `ByteString` without an extra heap `byte[]` copy.
* Excluded driver-internal calls from usage-telemetry counts, deduplicated per-object feature counts, recorded real authentication types on failed connection attempts, and marked failed Storage Write batches as errors.

---

## 1.10.0 (2026-11-12)

### Features
* Added opt-in BigQuery property graph metadata discovery via the `EnableGraphMetadata` connection property (default `false`) in `DatabaseMetaData` (`getTableTypes()`, `getTables()`, `getColumns()`, and `getPrimaryKeys()`).

---

## 1.9.0 (2026-11-05)

### Bugs
* Preserved exact civil date and time digits for `DATETIME`, `DATE`, and `TIME` values when extracting `java.sql.Date`/`java.sql.Time` or formatting `ARRAY` and `STRUCT` elements, preventing shifts across JVM DST spring-forward gaps and historical calendar boundaries.

---

## 1.8.0 (2026-11-03)

### Breaking changes
* Standardized `RANGE` bound formatting across REST and Arrow read paths (top-level, `ARRAY`, and `STRUCT`) to match `getString()` for each element type (`DATE`, `DATETIME`, and UTC `TIMESTAMP`, keeping `UNBOUNDED` for open bounds). REST callers parsing the previous epoch-second `RANGE<TIMESTAMP>` or `T`-separated `RANGE<DATETIME>` formats will see the updated strings.

### Features
* Made `BigQueryResultSetMetadata` `public` and exposed `getField(int)` to inspect the BigQuery `Field` schema definition for a 1-based SQL column index.

### Bugs
* Requested `INT64` timestamps on the REST path (`useInt64Timestamp(true)`) so `TIMESTAMP` values are lossless across the full range (retaining `ISO8601_STRING` when `EnableTimestampPicos=1`).
* Preserved exact pre-1582 and pre-standard-time `DATE` and `DATETIME` digits and derived `TIMESTAMP` local views consistently from the instant.
* Populated `ResultSetMetaData` on empty `DatabaseMetaData` result sets returned by early-exit guards, preventing `NullPointerException` on `getMetaData()` or `findColumn()`.
* Fixed `PreparedStatement` parameter count fallback to return `0` when dry-run `QueryStatistics` is present with no parameters, instead of counting `?` characters in the SQL text.
* Parsed scientific-notation epoch `TIMESTAMP` values (such as values within 1 ms of the Unix epoch, including inside `ARRAY` and `STRUCT`) on the REST path without throwing `BigQueryConversionException`.
* Propagated `Throwable` (including `OutOfMemoryError`) from background Arrow and JSON result-set producer threads so `ResultSet` consumers do not hang on fatal errors.
* Preserved default BigQuery SDK `HttpTransportOptions` settings (such as connect and read timeouts) when custom timeout properties are not specified.

---

## 1.7.0 (2026-10-23)

### Important
* **Client-side usage telemetry (opt-out):** Starting in version 1.7.0, the driver collects anonymous client-side usage and diagnostic telemetry by default to help improve driver reliability.
  * **No identifiable information collected:** Telemetry **never** collects personally identifiable information (PII), credentials, project IDs, SQL query text, query parameter values, dataset or table names, database schema information, or query result data.
  * **What is collected:** Anonymous environment metadata (driver version, JVM major version, OS platform/version, and a locally generated anonymous correlation ID), connection outcome and authentication method type, high-level operation categories (such as `SELECT`, `INSERT`, `CREATE TABLE`), execution substrate used (REST vs. Storage APIs), latency distributions, feature usage counters, and internal error codes. Collection runs asynchronously in the background and fails silently if network access is restricted.
  * **How to disable telemetry:** You can opt out and disable telemetry for the entire JVM lifecycle using any of the following methods:
    * **Connection string property:** Append `EnableDiagnosticTelemetry=0;` (or `EnableDiagnosticTelemetry=false;`) to your JDBC URL:
      ```text
      jdbc:bigquery://https://bigquery.googleapis.com:443;ProjectId=<PROJECT_ID>;OAuthType=<AUTH_TYPE>;EnableDiagnosticTelemetry=0;
      ```
    * **Environment variable:**
      ```bash
      export BIGQUERY_JDBC_TELEMETRY_ENABLED=false
      ```
    * **JVM system property:**
      ```bash
      -DBIGQUERY_JDBC_TELEMETRY_ENABLED=false
      ```

### Breaking changes
* Public JDBC methods (`execute*`, `next`, `commit`, `rollback`, `close`, and getters) now consistently throw checked `SQLException` instead of unchecked `RuntimeException` or `IllegalStateException` to comply with the JDBC specification.
* `ResultSet.getString()` and `getObject(..., String.class)` now format `TIMESTAMP` values (including nested values in `ARRAY` and `STRUCT`) in UTC rather than the local JVM timezone.

### Features
* Enabled Post-Quantum Cryptography (PQC) TLS cipher suites (`X25519MLKEM768` and `MLKEM1024`) by default across direct and proxied connections.
* Exposed `QueryStatistics` on `BigQueryResultSet` for fast-path (jobless) queries.

### Bugs
* Preserved exact UTC instants when binding `Timestamp`, `Instant`, `OffsetDateTime`, and `ZonedDateTime` parameters (including `Calendar` overloads), and bound `LocalDateTime` as `STRING` for compatibility with `DATETIME` columns.
* Honored `Calendar` timezones and fixed `ClassCastException` errors in `ResultSet` temporal getters (`getDate`, `getTime`, `getTimestamp`).
* Corrected the timezone offset direction in `PreparedStatement.setTime(..., Calendar)`.
* Preserved microsecond precision for `TIME` values (including inside `ARRAY` and `STRUCT`) when calling `getString()` or converting to `LocalTime`.
* Formatted nested `ARRAY` fields inside `STRUCT` values as valid JSON strings in `Struct.toString()` and `ResultSet.getString()`.
* Stopped background producer threads, cancelled active gRPC streams, and released Arrow buffer memory immediately when `ResultSet.close()` is called.
* Fixed memory leaks in `ResultSet` GC finalizer queues and per-connection logger registrations during long-running sessions.
* Capped the Storage Read API Arrow batch queue at 32 batches per `ResultSet` to bound heap memory usage on large result sets.

---

## 1.6.0 (2026-09-30)

### Features
* Added pre-execution parameter type and count inference via dry-run in `PreparedStatement`, populating `getParameterMetaData()` and `getMetaData()` prior to execution while ignoring `?` characters inside string literals.

### Bugs
* Automatically terminated active BigQuery sessions when closing the JDBC `Connection`.

---

## 1.5.0 (2026-09-23)

*(Includes changes from interim version 1.4.1)*

### Features
* Added end-to-end support for picosecond-precision timestamps (`TIMESTAMP(12)`) via the `EnableTimestampPicos` connection property across REST JSON, Storage Read API (Arrow), nested `ARRAY`/`STRUCT`/`RANGE` types, `PreparedStatement` parameters, and metadata APIs.
* Added support for colon-delimited project qualifiers (`project:dataset` and `project:warehouse.namespace`) in the `DefaultDataset` connection property for Lakehouse and multi-catalog environments.

### Bugs
* Fixed SQL `NULL` handling in `ResultSet` primitive getters (`getInt`, `getLong`, `getBoolean`, etc.) and `getBlob`/`getClob` to return JDBC-compliant defaults (`0`, `false`, `null`) instead of throwing `NullPointerException`.
* Handled `null` parameter bindings properly during Storage Write API bulk inserts.
* Fixed automatic fallback from the Storage Read API to the REST API when permission errors occur.

---

## 1.4.0 (2026-09-04)

### Bugs
* Preserved local wall-clock time without unintended UTC shifts when reading `DATETIME` values inside `ARRAY` and `RANGE` columns.
* Enforced strict numeric overflow and underflow bounds checking and rejected invalid cross-temporal coercions (`Date` to `Time` and vice versa) in `ResultSet` getters.
* Resolved statement types via `getJob` fallback to avoid unnecessary post-execution dry-run queries for DDL statements.

### Performance
* Eliminated redundant synchronous `jobs.get` RPC calls on the fast query execution path.

---

## 1.3.0 (2026-08-24)

### Features
* Unified SQL and Java type mapping and coercion across read, write, and metadata paths through a centralized type registry.

### Bugs
* Fixed session ID propagation across sequential statements when `EnableSession=1` is enabled.
* Propagated connection proxy settings (`ProxyHost`, `ProxyPort`) to OpenTelemetry span exporters.
* Prevented OpenTelemetry log handlers from being detached when driver logger levels or handlers are reconfigured.
* Fixed exact schema name matching in `DatabaseMetaData.getExportedKeys()` catalog fallback queries.

### Performance
* Eliminated pre-execution dry-run RPCs previously used to classify statement types and DML row counts.
* Accelerated `DatabaseMetaData` queries and prevented thread-pool starvation deadlocks using a two-tier parallel execution model.

### Documentation
* Added a comprehensive `USER_GUIDE.md` detailing connection URL properties, authentication methods, and custom endpoint configuration.

---

## 1.2.0 (2026-07-30)

### Breaking changes
* `DatabaseMetaData` methods now throw a `SQLException` on `403 Forbidden` access errors and project-level `404 Not Found` errors instead of silently returning empty results.

### Features
* Added OpenTelemetry distributed tracing, metrics, and Cloud Logging support, including automatic trace and span ID injection into local log files.
* Added `SSLTrustStoreType` and `SSLTrustStoreProvider` connection properties for custom TLS trustStore configurations.
* Implemented `ParameterMetaData` with dynamic `IN`, `OUT`, and `INOUT` parameter mode support and completed `PreparedStatement` parameter setter methods.

### Bugs
* Fixed Storage Write API bulk inserts in custom endpoint and VPC-SC environments by routing `JsonStreamWriter` through the configured client settings.
* Fixed timezone coercion, `Calendar` defensive copying, and `wasNull()` state tracking across `PreparedStatement` and `CallableStatement`.

### Performance
* Accelerated `DatabaseMetaData` constraint queries (`getPrimaryKeys`, `getImportedKeys`, `getExportedKeys`, `getCrossReference`) using native BigQuery API and hybrid metadata lookups.
* Reduced memory footprint during JSON result set streaming.

---

## 1.1.0 (2026-07-07)

### Features
* Added the `EnableProjectDiscovery` connection property to allow `DatabaseMetaData` (`getCatalogs`, `getSchemas`, `getTables`) to discover datasets across all accessible Google Cloud projects.
* Respected standard JVM trustStore system properties (`javax.net.ssl.trustStore` and related properties) by default for TLS connections.
* Implemented `ResultSet` fetch size, fetch direction, and SQL warning methods (`getFetchSize`, `setFetchSize`, `getFetchDirection`, `setFetchDirection`, `getWarnings`, `clearWarnings`).

### Bugs
* Prevented unintended transaction rollbacks when closing statements in manual commit mode (`autoCommit=false`).
* Propagated connection proxy settings (`ProxyHost`, `ProxyPort`, `ProxyUid`, `ProxyPwd`) to Google Auth Library requests for OAuth token retrieval.
* Fixed large result destination table handling (`AllowLargeResults`, `LargeResultsDataset`, `LargeResultsTable`) in `PreparedStatement` and automatically matched dataset location when creating temporary datasets.
* Corrected `FilterTablesOnDefaultDataset` fallback behavior when empty strings or wildcard patterns are supplied to `DatabaseMetaData`.
* Fixed `BigQueryDriver` to report accurate major and minor driver version numbers instead of `0.0`.
* Shaded `org.slf4j` classes in the standalone uber JAR to prevent classpath conflicts with host applications.
* Preserved accurate page row counts across paginated REST `TableResult` responses.
* Propagated thread interruptions and exceptions in background metadata fetchers as `SQLException` instead of returning truncated results.

### Performance
* Isolated query and metadata thread pools per connection using daemon threads to prevent cross-connection blocking and allow clean JVM shutdown.
* Optimized `DatabaseMetaData` catalog and schema enumeration with parallel project scanning, API field masking, and cached job statistics.
* Eliminated eager stack-trace walking overhead during result set type coercion when SLF4J logging bridges are active.

---

## 1.0.0 / 0.11.0 (2026-06-04)

*(Version 0.11.0 was promoted to 1.0.0 GA with identical functionality)*

### Breaking changes
* Validated integer connection properties and `DataSource` setters at configuration time, rejecting negative values with a driver exception.

### Features
* Implemented JDBC 4.2 `ResultSet.getObject(column, Class<T>)` type conversion support.
* Added support for executing `EXPORT DATA`, `EXPORT MODEL`, and `LOAD DATA` SQL statements.
* Implemented JDBC `Wrapper` methods (`unwrap` and `isWrapperFor`) across `Connection`, `Statement`, `ResultSet`, `DataSource`, `DatabaseMetaData`, and `ResultSetMetaData`.
* Completed per-connection log isolation across background worker threads and result sets.

### Bugs
* Fixed manual commit mode (`autoCommit=false`) query failures when operating on datasets in non-US regions.
* Added automatic fallback to the REST API when the Storage Read API is blocked by IAM permission errors.
* Fixed timezone shifts when converting epoch values to `java.sql.Time` and `java.sql.Timestamp` in Arrow and JSON result sets.
* Standardized precision, scale, and SQL type mappings for numeric, temporal, `STRING` (`NVARCHAR`), `GEOGRAPHY`, `JSON`, and `INTERVAL` types in `ResultSetMetaData` and `DatabaseMetaData`.
* Added support for backslash (`\`) escape characters in `DatabaseMetaData` wildcard pattern filters.
* Isolated `Statement` instances per `DatabaseMetaData` query to prevent state interference across concurrent metadata calls.
* Initialized driver logging prior to JDBC URL parsing so connection string warnings and errors are captured in logs.
* Updated standalone uber JAR shading rules to prevent dependency conflicts.

### Performance
* Tuned Storage Read API eligibility heuristics and increased the default `HighThroughputMinTableSize` threshold to 10,000 rows to avoid gRPC session overhead on small results.

---

## 0.10.0 (2026-05-05)

### Features
* Added per-connection log files using unique UUID connection identifiers so concurrent connections can write isolated diagnostic logs.
* Bypassed dry-run job creation when authenticating with read-only OAuth tokens (`bigquery.readonly` scope).

### Bugs
* Added support for Service Account Impersonation when authenticating with Application Default Credentials (ADC).
* Provided default OAuth client ID and secret values to simplify user OAuth authentication flows.
* Improved `DatabaseMetaData` compliance and implemented `Struct.getSQLTypeName()` for nested `STRUCT` values.
* Enhanced driver exception messages and logs to include full causal chains, stack traces, and originating caller context.

---

## 0.9.0 (2026-04-13)

### Bugs
* Added the Google Drive OAuth scope across all credential types to support querying Drive-backed external tables.
* Scoped `DatabaseMetaData` instances to their parent `Connection` and lazily initialized internal `Statement` resources.

---

## 0.8.0 (2026-04-10)

### Bugs
* Refined dependency bundling and shading rules in the standalone uber JAR artifact.

---

## 0.7.0 (2026-04-07)

### Bugs
* Fixed `Statement.getMoreResults()` to consistently advance past the current result cursor.
* Ignored unrecognized properties in the JDBC connection URL with a warning instead of failing the connection.

---

## 0.6.0 (2026-03-20)

### Bugs
* Unshaded `com.google.cloud.bigquery` SDK classes in the uber JAR to maintain compatibility with applications using the BigQuery client library.

---

## 0.5.0 (2026-03-12)

### Features
* Synchronized all supported connection properties across JDBC URLs, `BigQueryConnection`, and `DataSource` getters and setters.

### Performance
* Reduced connection initialization latency by optimizing credential creation and connection setup.

---

## 0.4.0 (2026-02-27)

### Breaking changes
* Enforced strict JDBC URL syntax validation, rejecting malformed connection strings instead of silently ignoring invalid segments.

### Features
* Added support for escaping special characters in JDBC URL property values.

---

## 0.3.0 (2026-02-12)

### Features
* Added automatic stream retry handling for transient failures in the BigQuery Storage Read API (Arrow).

---

## 0.2.0 (2026-01-26)

### Features
* Enabled gRPC keep-alive pings for the BigQuery Storage Read API to prevent idle stream disconnects on long-running reads.
* Added the `RequestReason` connection property to attach audit reasons to BigQuery API requests.
* Added `HttpConnectTimeout` and `HttpReadTimeout` connection properties to configure REST transport timeouts.

### Bugs
* Returned `null` from `Driver.connect()` when given a non-BigQuery JDBC URL, allowing `DriverManager` to delegate to other registered JDBC drivers.

### Performance
* Avoided eager string formatting in disabled log statements to reduce CPU and allocation overhead.

---

## 0.1.0 (2026-01-19)

### Features
* Initial preview release of the official Google Cloud BigQuery JDBC driver (`google-cloud-bigquery-jdbc`), supporting SQL query execution, `PreparedStatement` and `CallableStatement`, multi-statement transactions, Google Cloud authentication flows, the High-Throughput Storage Read API (Arrow), and the Storage Write API.

# BigQuery JDBC Developer & Contributor Guide

This guide details the architectural design, core abstractions, coding principles, and testing workflows for developers contributing to the `google-cloud-bigquery-jdbc` module.

---

## Table of Contents
1. [Core Architecture & Component Map](#1-core-architecture--component-map)
2. [Developer Guardrails & Rules of Engagement](#2-developer-guardrails--rules-of-engagement)
3. [Build & Test Playbook](#3-build--test-playbook)
   - [Local Build Commands](#local-build-commands)
   - [Running Unit Tests](#running-unit-tests)
   - [Running Integration Tests](#running-integration-tests)
   - [Dockerized Execution](#dockerized-execution)
4. [Logging Architecture & Developer Conventions](#4-logging-architecture--developer-conventions)
   - [Instantiating Loggers](#instantiating-loggers)
   - [Developer Logging Rules & Conventions](#developer-logging-rules--conventions)
5. [Pre-PR Checklist](#5-pre-pr-checklist)
6. [Agent Rules & Skills](#6-agent-rules--skills)

---

## 1. Core Architecture & Component Map

The driver is structured to provide high performance, zero-allocation MDC log tracing, strict JDBC compliance, and seamless execution over the Google Cloud BigQuery REST and Storage APIs.

```mermaid
graph TD
    Client[Client Application / BI Tool] -->|DriverManager.getConnection| Driver[BigQueryDriver]
    Driver -->|Parses URI & Options| UrlUtil[BigQueryJdbcUrlUtility]
    Driver -->|Configures Logging| RootLogger[BigQueryJdbcRootLogger]
    Driver -->|Creates| Conn[BigQueryConnection]
    Conn -->|Dynamic Context Proxy| Proxy[BigQueryJdbcContextProxy]
    Proxy -->|MDC Tracing| Mdc[BigQueryJdbcMdc]
    Proxy -->|Delegates Exec| DirectConn[Client Session]
    Conn -->|Type Mapping & Coercion| Coercion[BigQueryTypeRegistry & TypeDescriptor]
    Conn -->|REST / Storage API| BQSDK[google-cloud-bigquery]
```

### Key Abstractions

- **`BigQueryDriver`**: JDBC entry point registered with `java.sql.DriverManager`. Intercepts `jdbc:bigquery://` URLs, initializes early logger state, and instantiates `BigQueryConnection`.
- **`BigQueryConnection`**: Represents an active BigQuery session, holding dataset defaults, connection configuration maps, and transaction/session state (`EnableSession=true`, `session_id`).
- **`BigQueryJdbcUrlUtility`**: Parses and validates connection string parameters in a single pass (`parseConnectionUrl`). It keeps no static cache, so URLs that carry credentials are not retained across connections.
- **`BigQueryJdbcContextProxy`**: A dynamic proxy layer (`java.lang.reflect.Proxy`) wrapping JDBC connections, statements, and metadata objects. For each JDBC call except `unwrap` and `isWrapperFor`, it registers the connection's `connectionId` in the MDC, logs entry and exit at `FINER`, logs an exception once, and wraps the statements and metadata objects that the call returns. Result sets are deliberately not proxied, so that row iteration stays fast.
- **`BigQueryTypeRegistry` & `TypeDescriptor`**: Centralized, bidirectional mapping between JDBC SQL types, Java classes and BigQuery types (`StandardSQLTypeName`), including the coercion of raw values (`Date`, `Timestamp`, `BigDecimal`, etc.) into the expected Java type.
- **`BigQueryArrowResultSet`**: Custom result set implementation accelerating large query result retrieval via the BigQuery Storage Read API gRPC stream.

---

## 2. Developer Guardrails & Rules of Engagement

> [!IMPORTANT]
> **Adhere strictly to the following guardrails when making code changes:**

1. **Visibility Principle**: Always default to the most restrictive access level (`private`, package-private, or `@InternalApi`). Do **NOT** expose classes or methods as `public` unless strictly required by standard JDBC interfaces.
2. **Explicit Class Imports**: Always write explicit `import` statements. Do **NOT** use wildcard star imports or inline fully qualified class names (e.g., use `import java.math.BigDecimal;` instead of `java.math.BigDecimal` inline).
3. **Logger Preference**: Always prefer `BigQueryJdbcCustomLogger` over `java.util.logging.Logger`. Result sets, arrays, structs and the classes that work for them log through `BigQueryJdbcResultSetLogger` instead ([section 4](#4-logging-architecture--developer-conventions) says why). Pass a format string and its arguments (`LOG.fine("Dataset: %s", datasetId)`) or a supplier (`LOG.fine(() -> ...)`): the logger builds the message only if the level is enabled. Do **NOT** build the message before the call, by concatenation or with `String.format(...)`, and do **NOT** use `java.util.logging` placeholders (`{0}`), because `BigQueryJdbcRootLogger` prints `record.getMessage()` as it is.
4. **Exception Handling**: Always throw exceptions from the `com.google.cloud.bigquery.exception` package (`BigQueryJdbcException`, `BigQueryJdbcSqlSyntaxErrorException`, `BigQueryConversionException`). Translate library exceptions such as `BigQueryException` into them before they leave a JDBC method, and keep the cause.
5. **No Mocking of Final JDK Classes**: Do **NOT** mock final JDK types (`BigDecimal`, `LocalDate`, `Instant`, `UUID`) with Mockito. Mocking final JDK classes is unstable and can cause JVM crashes under JDK 21+. Always construct real instances in unit tests.

Guardrails 6 to 15 are design habits for the code you add or change. Apply them while you write, not only when a reviewer asks for them. Existing code that doesn't follow one is not yours to rewrite, unless that is the task.

6. **Early Return**: Return, `continue` or throw as soon as a case is settled, instead of nesting `if`/`else`. Put braces around every `if`, `else` and loop body, even a single statement. Google Java Style requires the braces, and `make lint` does not add them.
7. **Real Failures Only**: Add a null check, a `try`/`catch` or an argument validation only when the failure can happen and the callee or the API doesn't already reject it. Validate only where the driver's own error is clearly better. Don't wrap a helper that handles its own failures. This is about defensive code: it does not relax the SQL `NULL` handling that JDBC requires.
8. **No Sentinel Values**: If a value inside the driver can be absent, use a nullable type, not a magic constant such as `-1`. A JDBC method still returns what its specification defines: `getUpdateCount()` returns `-1` when there is no update count, and `0` means "no limit" for `setMaxRows` and `setQueryTimeout`.
9. **Final Fields**: Initialize fields in the constructor and declare them `final`. A thread pool too: it starts no thread until it gets a task. A final field needs no locking and has no lifecycle race. Do **NOT** make a field mutable or lazily initialized without a measured reason. State that JDBC defines as changeable (closed, auto-commit, the current result) is exempt. A field that is initialized lazily with double-checked locking must be `volatile`.
10. **Results, Not Side Effects**: A method returns its result or throws. It doesn't update state it doesn't own, and a check stays with the object that owns the data. A comment that explains a side effect means the code needs restructuring. Getters return a copy or an unmodifiable view, not the internal collection or array.
11. **Reuse Before You Write**: Before you add a helper, search this module, the JDK and the libraries already on the classpath. Extract logic that you would otherwise write twice.
12. **Root Cause**: Do **NOT** work around an existing signature. Audit all callers and ask what the cleanest change to the abstraction is. When you add a factory, constructor or overload, find who still calls the old one in main code, then remove it or say in the PR why it stays. If callers wrap a single item in an array or a collection, or pass trailing `null`s, add an overload or varargs. Being told where logic belongs doesn't mean that one method should hold all of it.
13. **Concurrency and Resources**: Run background work on an executor, not on a raw thread. A connection owns `getExecutorService()` and `getMetadataExecutor()`; build any new pool with `BigQueryJdbcMdc`, so that its worker threads carry the connection's `connectionId`. Synchronize shared mutable state, and cancel every outstanding task in a `finally` block. Use try-with-resources for every `AutoCloseable` that a method opens and neither returns to its caller nor stores in a field that `close()` releases.
14. **Reflection**: Do **NOT** use it unless nothing else works, and say why in the PR.
15. **Why Before How**: Before you add a behaviour, or copy one from existing code, ask why the driver needs it. Correct code for a requirement nobody has is still wrong, and a copy of old behaviour copies its bugs. If you can't answer, ask instead of implementing it.

Guardrails 16 to 18 are about the change as a whole. Settle them before you write code, and again whenever a review comment asks for more.

16. **Right Place**: Ask what the bug or the request needs, and whether the driver is where to solve it. The driver is built on the BigQuery client (`java-bigquery`), the Storage client (`java-bigquerystorage`), the auth library (`google-auth-library-java`) and GAX (`sdk-platform-java`), and it talks to the BigQuery service. A cause in one of them is better fixed there, where the fix helps every client and not only JDBC users. Do **NOT** quietly work around it in the driver: say what you found and propose an issue for the component that owns it. Whether the driver needs a stopgap until that fix arrives is a decision for the people who own the driver. A stopgap is small, and the PR says what it stands in for.
17. **One Change Per PR**: A PR holds one functionality and one logical change. Aim for about 300 changed lines of main code (`src/main`); tests and docs don't count. A refactoring that a fix needs goes first, in a PR of its own. If a change is bigger or does two things, split it, or say in the PR why it can't be split.
18. **Stay on the Problem**: Keep the solution to what the problem needs, while you design it and when you answer review comments, whoever they come from. Check each comment against the problem the PR solves before you act on it. Push back on a request that isn't about this PR, with the reason, and move what is worth doing into a follow-up PR or issue. Do **NOT** let a PR grow to settle a discussion.

---

## 3. Build & Test Playbook

Builds and test tasks are managed via the module [Makefile](Makefile).

### Local Build Commands

```bash
# Build & install module locally
make install

# Clean project target directory
make clean

# Format code in place (google-java-format)
make lint
```

### Running Unit Tests

```bash
# Run all unit tests
make unittest

# Run a specific unit test class
make unittest test=BigQueryPreparedStatementSettersTest

# Run a specific unit test method
make unittest test=BigQueryPreparedStatementSettersTest#testSetShort
```

### Running Integration Tests

> [!WARNING]
> Integration tests connect to real GCP BigQuery resources and require valid GCP credentials.

```bash
# Set GCP service account credentials
export GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account-key.json

# Run a specific integration test
make integration-test test=ITAuthTests#testValidServiceAccountAuthentication
```

### Dockerized Execution

If local Java/Maven environments are not available, use the dockerized environment:

```bash
# Start an interactive shell session inside Docker container
make docker-session

# Run unit tests inside Docker
make docker-unittest
```

---

## 4. Logging Architecture & Developer Conventions

The driver uses a custom logging subsystem built on top of `java.util.logging`: `BigQueryJdbcCustomLogger` and `BigQueryJdbcRootLogger`.

### Instantiating Loggers

Every class that logs declares one static logger, named after the class. Instance components (`BigQueryConnection`, `BigQueryStatement`, `BigQueryDatabaseMetaData`) do the same: the connection that a log line belongs to comes from the MDC (`BigQueryJdbcMdc`), not from the logger's name.

```java
private static final BigQueryJdbcCustomLogger LOG =
    new BigQueryJdbcCustomLogger(BigQueryJdbcUrlUtility.class.getName());
```

Result sets, arrays and structs are the exception. Their calls are not proxied, so the MDC is normally empty there, and a `java.util.logging.Logger` per instance would never be released. They take a `BigQueryJdbcResultSetLogger` instead: a facade that shares one logger per class and carries the connection ID of its result set. The classes that work for them, `BigQueryResultSetMetadata` and `BigQueryResultSetFinalizers`, log through the same facade.

```java
this.LOG = BigQueryJdbcResultSetLogger.getLogger(this.getClass(), connectionId);
```

### Developer Logging Rules & Conventions

1. **Method Entry Tracing**:
   Log `++enter++` as the first statement of a method that is worth tracing. The code uses `FINER` and `FINEST` for it; take the level of the methods around yours:
   ```java
   private void beginTransaction() throws BigQueryJdbcException {
     LOG.finer("++enter++");
     // ... execution logic ...
   }
   ```
   In a result set, an array or a struct, trace the entry with `LOG.finestTrace("<method name>")`. It is given the method name, so it needs no stack walk on the per-row path.

   Do **NOT** log the exit yourself. `BigQueryJdbcContextProxy` logs `++entry++` and `++exit++` at `FINER` around the JDBC calls it proxies, except `unwrap` and `isWrapperFor`. It logs no exit for `Connection.close()` or for a call that throws: it logs the exception instead.
2. **Format Placeholders (Zero Allocation)**:
   Avoid string concatenation in log calls. Use formatting placeholders or `Supplier<String>` lambdas to prevent unneeded string allocation when the log level is disabled:
   ```java
   // Recommended: Use printf-style formatting
   LOG.fine("Executing query on dataset: %s, table: %s", datasetId, tableId);

   // Recommended: Use supplier lambda for expensive calculations
   LOG.fine(() -> "Parsed properties: " + complexObject.toDebugString());
   ```
   `BigQueryJdbcResultSetLogger` has no format overload for `fine`, `finer` and `finest`. Pass a supplier there: `LOG.fineTrace("close", () -> ...)`.
3. **Caller Inference & MDC Propagation**:
   - `BigQueryJdbcCustomLogger` automatically wraps log records in `BigQueryJdbcLogRecord`, which inspects the stack trace to accurately infer caller class and method names.
   - `BigQueryJdbcMdc` maintains `connectionId` in a `ThreadLocal` context. When logging from proxy or worker threads, always ensure MDC context is preserved or propagated via `BigQueryJdbcContextProxy`.

---

## 5. Pre-PR Checklist

Before submitting a Pull Request, go through your own diff (`git diff "$(git merge-base origin/main HEAD)"`) once for each group. A number in brackets is the guardrail in section 2 that explains the item.

**Scope**

- [ ] The problem belongs in the driver. If its cause is in a library the driver uses or in the BigQuery service, you have said so and proposed an issue there. [16]
- [ ] The PR holds one logical change, with about 300 changed lines of main code or fewer: `git diff --shortstat "$(git merge-base origin/main HEAD)" -- src/main`, from `java-bigquery-jdbc/`. If not, it is split, or the PR says why it can't be. [17]
- [ ] Nothing in the diff goes beyond what the problem needs. What else came up is in a follow-up PR or issue. [18]

**Why and reuse**

- [ ] For each behaviour the change adds or copies, you can say why the driver needs it. What you can't justify is a question in the PR description, not code. [15]
- [ ] No new helper repeats what this module, the JDK or a library already on the classpath does, and no logic appears twice in the change. [11]
- [ ] The change fixes the root cause. It doesn't work around an existing signature, the callers were audited, and no replaced overload, factory or constructor is left behind without a reason in the PR. [12]

**Code quality and style**

- [ ] Code is formatted with `make lint`.
- [ ] All new classes and methods use the narrowest possible visibility scope (`private` or package-private). [1]
- [ ] No inline fully qualified names or wildcard star imports are present. [2]
- [ ] Early returns and `continue` replace nested `if`/`else`, and every `if`, `else` and loop body has braces. [6]
- [ ] No null check, `try`/`catch` or validation guards a case that cannot happen. [7]
- [ ] No reflection, or the PR says why nothing else works. [14]

**Design**

- [ ] Fields are `final` and initialized in the constructor, apart from state that JDBC defines as changeable. Lazy initialization has a measured reason, and a double-checked field is `volatile`. [9]
- [ ] No sentinel values inside the driver. A JDBC method returns what its specification defines. [8]
- [ ] No method updates state it doesn't own, and no getter returns an internal collection or array. [10]
- [ ] No caller wraps a single item in an array or a collection, or passes trailing `null`s. An overload or varargs takes their place. [12]

**Concurrency, resources and errors**

- [ ] Shared mutable state is synchronized or confined to one thread. [13]
- [ ] Background work runs on an executor, and every outstanding task is cancelled in a `finally` block. [13]
- [ ] Every `AutoCloseable` that a method opens and doesn't hand on is in a try-with-resources. [13]
- [ ] Library exceptions are translated to the driver's exception types before they leave a JDBC method, with their cause, and none is swallowed. [4]

**Logging**

- [ ] All loggers are a `BigQueryJdbcCustomLogger`, or a `BigQueryJdbcResultSetLogger` in result sets, arrays, structs and the classes that work for them. [3]
- [ ] Log calls pass a format and its arguments, or a supplier. None builds its message before the call, least of all in a loop or on the per-row path. [3]
- [ ] New methods that are worth tracing log `++enter++`, with `finestTrace` in result sets, arrays and structs. None logs `++exit++`.

**JDBC behaviour**

- [ ] Every `java.sql` method the change touches does what its Javadoc and the JDBC specification require.
- [ ] The statements and metadata objects that a proxied call returns need nothing: `BigQueryJdbcContextProxy` wraps them. Result sets are deliberately not proxied, so a result-set method that returns a metadata object wraps it itself with `BigQueryJdbcContextProxy.wrap()`, as `getMetaData()` does.

**Tests and docs**

- [ ] All method changes and feature additions are covered by corresponding JUnit 5 tests, on both sides of every new branch. A bug fix has a test that failed before the fix.
- [ ] Unit tests pass cleanly without Mockito `UnnecessaryStubbingException` warnings.
- [ ] No test mocks a final JDK type. [5]
- [ ] Every class, method, constant, make target and path named in a doc, a comment or the PR description exists.

---

## 6. Agent Rules & Skills

AI coding agents that follow the `AGENTS.md` convention load [AGENTS.md](AGENTS.md) for this module. It carries the short form of the guardrails in section 2 and lists the shared agent skills in `.agents/skills/`, when each one applies, and how to add a new one. The skills cover writing tests (`bigquery-jdbc-testing`), preparing a PR with independent review (`bigquery-jdbc-prepare-pr`) and reviewing a PR (`bigquery-jdbc-review-pr`).

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner.jdbc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.cloud.spanner.connection.AbstractMockServerTest;
import com.google.cloud.spanner.connection.ConnectionOptions;
import com.google.cloud.spanner.connection.ConnectionOptionsTest;
import com.google.common.io.BaseEncoding;
import com.google.rpc.Code;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class JdbcDataSourceTest extends AbstractMockServerTest {

  @Override
  protected String getBaseUrl() {
    return String.format(
        "jdbc:cloudspanner://localhost:%d/projects/p/instances/i/databases/d?usePlainText=true",
        getPort());
  }

  @Test
  public void testGetConnectionFromNewDataSource() throws SQLException {
    for (boolean autoCommit : new boolean[] {true, false}) {
      JdbcDataSource dataSource = new JdbcDataSource();
      dataSource.setUrl(getBaseUrl());
      dataSource.setAutocommit(autoCommit);
      try (Connection connection = dataSource.getConnection()) {
        assertEquals(autoCommit, connection.getAutoCommit());
      }
    }
  }

  @Test
  public void testGetConnectionFromCachedDataSource() throws SQLException {
    JdbcDataSource dataSource = new JdbcDataSource();
    dataSource.setUrl(getBaseUrl());
    for (boolean autoCommit : new boolean[] {true, false}) {
      // Changing a property on the DataSource should invalidate the internally cached
      // ConnectionOptions.
      dataSource.setAutocommit(autoCommit);
      try (Connection connection = dataSource.getConnection()) {
        assertEquals(autoCommit, connection.getAutoCommit());
      }
    }
  }

  @Test
  public void testPropertiesPrecedence() throws SQLException {
    JdbcDataSource dataSource = new JdbcDataSource();
    dataSource.setUrl(getBaseUrl() + ";autocommit=false");
    dataSource.setAutocommit(true);
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
    }
  }

  @Test
  public void testCredentialsWithSemicolons() throws Exception {
    File tempKeyFile = File.createTempFile("key;with=semicolons", ".json");
    try {
      Files.copy(
          Paths.get(
              Objects.requireNonNull(JdbcDriverTest.class.getResource("test-key.json")).toURI()),
          tempKeyFile.toPath(),
          StandardCopyOption.REPLACE_EXISTING);

      JdbcDataSource dataSource = new JdbcDataSource();
      dataSource.setUrl(getBaseUrl());
      dataSource.setCredentials(tempKeyFile.getAbsolutePath());
      try (Connection connection = dataSource.getConnection()) {
        JdbcConnection jdbcConnection = connection.unwrap(JdbcConnection.class);
        assertEquals(
            tempKeyFile.getAbsolutePath(),
            jdbcConnection.getConnectionOptions().getCredentialsUrl());
      }
    } finally {
      Files.deleteIfExists(tempKeyFile.toPath());
    }
  }

  @Test
  public void testInvalidPropertyThrowsSQLException() {
    JdbcDataSource dataSource = new JdbcDataSource();
    dataSource.setUrl(getBaseUrl() + ";unknownProperty=value");
    SQLException sqlException = assertThrows(SQLException.class, dataSource::getConnection);
    assertEquals(Code.INVALID_ARGUMENT_VALUE, sqlException.getErrorCode());
  }

  @Test
  public void testInvalidUrlDoesNotLeakSecrets() {
    String[] invalidUrls =
        new String[] {
          "jdbc:postgresql://localhost:5432/db?oauthToken=datasource-secret-token",
          "jdbc:postgresql://user:datasource-userinfo-secret@localhost:5432/db",
          "invalid://host/db?autocommit=false&password=datasource-delimited-secret",
          "jdbc:cloudspanner://not-a-valid-path?oauthToken=datasource-spanner-secret",
        };
    String[] secrets =
        new String[] {
          "datasource-secret-token",
          "datasource-userinfo-secret",
          "datasource-delimited-secret",
          "datasource-spanner-secret",
        };
    for (int index = 0; index < invalidUrls.length; index++) {
      JdbcDataSource dataSource = new JdbcDataSource();
      dataSource.setUrl(invalidUrls[index]);
      SQLException exception = assertThrows(SQLException.class, dataSource::getConnection);
      assertEquals(Code.FAILED_PRECONDITION_VALUE, exception.getErrorCode());
      assertTrue(
          exception.getMessage(),
          exception.getMessage().contains("is not valid for the data source"));
      assertFalse(exception.getMessage(), exception.getMessage().contains(secrets[index]));
    }
  }

  @Test
  public void testDataSourceConnectionRedactsInlineSecretsInUrlAndMetaData() throws Throwable {
    String testKeyPath =
        Objects.requireNonNull(JdbcDriverTest.class.getResource("test-key.json")).getFile();

    // OAuth token and password in URL are redacted to REDACTED on both first and cached checkouts.
    JdbcDataSource oauthDataSource = new JdbcDataSource();
    oauthDataSource.setUrl(
        getBaseUrl()
            + ";autocommit=false;oauthToken=ds-secret-oauth-token;password=ds-secret-password");
    String expectedOAuthUrl =
        getBaseUrl() + ";autocommit=false;oauthToken=REDACTED;password=REDACTED";
    for (int attempt = 0; attempt < 2; attempt++) {
      try (Connection connection = oauthDataSource.getConnection()) {
        CloudSpannerJdbcConnection spannerConnection =
            connection.unwrap(CloudSpannerJdbcConnection.class);
        String metaDataUrl = connection.getMetaData().getURL();
        assertEquals(expectedOAuthUrl, spannerConnection.getConnectionUrl());
        assertEquals(expectedOAuthUrl, metaDataUrl);
        assertFalse(metaDataUrl.contains("ds-secret-oauth-token"));
        assertFalse(metaDataUrl.contains("ds-secret-password"));
        assertFalse(connection.getAutoCommit());
      }
    }

    // Encoded credentials are redacted and re-passing the returned URL fails closed instead of
    // silently falling back to Application Default Credentials.
    ConnectionOptionsTest.runWithSystemPropertyEnabled(
        ConnectionOptions.ENABLE_ENCODED_CREDENTIALS_SYSTEM_PROPERTY,
        () -> {
          String encoded =
              BaseEncoding.base64Url().encode(Files.readAllBytes(new File(testKeyPath).toPath()));
          JdbcDataSource encodedDataSource = new JdbcDataSource();
          encodedDataSource.setUrl(getBaseUrl() + ";encodedCredentials=" + encoded);
          String expectedEncodedUrl = getBaseUrl() + ";encodedCredentials=REDACTED";
          try (Connection connection = encodedDataSource.getConnection()) {
            CloudSpannerJdbcConnection spannerConnection =
                connection.unwrap(CloudSpannerJdbcConnection.class);
            String metaDataUrl = connection.getMetaData().getURL();
            assertEquals(expectedEncodedUrl, spannerConnection.getConnectionUrl());
            assertEquals(expectedEncodedUrl, metaDataUrl);
            assertFalse(metaDataUrl.contains(encoded));

            JdbcDataSource reconnectedDataSource = new JdbcDataSource();
            reconnectedDataSource.setUrl(metaDataUrl);
            SQLException failClosedException =
                assertThrows(SQLException.class, reconnectedDataSource::getConnection);
            assertEquals(Code.INVALID_ARGUMENT_VALUE, failClosedException.getErrorCode());
          }
        });

    // Omni short URL format also redacts inline password.
    String omniShortBaseUrl =
        String.format(
            "jdbc:cloudspanner://localhost:%d/databases/db?usePlainText=true;type=omni", getPort());
    JdbcDataSource omniDataSource = new JdbcDataSource();
    omniDataSource.setUrl(omniShortBaseUrl + ";password=ds-omni-secret");
    String expectedOmniUrl = omniShortBaseUrl + ";password=REDACTED";
    try (Connection connection = omniDataSource.getConnection()) {
      CloudSpannerJdbcConnection spannerConnection =
          connection.unwrap(CloudSpannerJdbcConnection.class);
      assertEquals(expectedOmniUrl, spannerConnection.getConnectionUrl());
      assertEquals(expectedOmniUrl, connection.getMetaData().getURL());
      assertFalse(spannerConnection.getConnectionUrl().contains("ds-omni-secret"));
    }
  }

  @Test
  public void testDataSourceConnectionPreservesCredentialsFilePathInUrlAndMetaData()
      throws SQLException {
    String testKeyPath =
        Objects.requireNonNull(JdbcDriverTest.class.getResource("test-key.json")).getFile();
    String credentialsUrl = getBaseUrl() + ";credentials=" + testKeyPath;
    JdbcDataSource credentialsDataSource = new JdbcDataSource();
    credentialsDataSource.setUrl(credentialsUrl);
    try (Connection connection = credentialsDataSource.getConnection()) {
      CloudSpannerJdbcConnection spannerConnection =
          connection.unwrap(CloudSpannerJdbcConnection.class);
      String metaDataUrl = connection.getMetaData().getURL();
      assertEquals(credentialsUrl, spannerConnection.getConnectionUrl());
      assertEquals(credentialsUrl, metaDataUrl);

      // Reconnecting from the returned URL preserves the configured credentials file.
      JdbcDataSource reconnectedDataSource = new JdbcDataSource();
      reconnectedDataSource.setUrl(metaDataUrl);
      try (Connection reconnected = reconnectedDataSource.getConnection()) {
        JdbcConnection reconnectedJdbc = reconnected.unwrap(JdbcConnection.class);
        assertEquals(testKeyPath, reconnectedJdbc.getConnectionOptions().getCredentialsUrl());
      }
    }
  }

  @Test
  public void testAllSettersInvalidateCachedConnectionOptions() throws SQLException {
    String testKeyPath =
        Objects.requireNonNull(JdbcDriverTest.class.getResource("test-key.json")).getFile();
    JdbcDataSource dataSource = new JdbcDataSource();

    // Missing URL fails before building options.
    SQLException initialMissingUrl = assertThrows(SQLException.class, dataSource::getConnection);
    assertEquals(Code.FAILED_PRECONDITION_VALUE, initialMissingUrl.getErrorCode());

    dataSource.setUrl(getBaseUrl());
    assertEquals(getBaseUrl(), dataSource.getUrl());
    ConnectionOptions initialOptions;
    try (Connection firstConnection = dataSource.getConnection();
        Connection secondConnection = dataSource.getConnection()) {
      initialOptions = firstConnection.unwrap(JdbcConnection.class).getConnectionOptions();
      assertSame(
          initialOptions, secondConnection.unwrap(JdbcConnection.class).getConnectionOptions());
      assertTrue(firstConnection.getAutoCommit());
      assertFalse(firstConnection.isReadOnly());
      assertTrue(
          firstConnection.unwrap(CloudSpannerJdbcConnection.class).isRetryAbortsInternally());
      assertNull(initialOptions.getCredentialsUrl());
    }

    // Set all optional properties cumulatively so each setter also verifies sibling fields are
    // preserved.
    dataSource.setAutocommit(false);
    assertEquals(Boolean.FALSE, dataSource.getAutocommit());
    try (Connection connection = dataSource.getConnection()) {
      assertNotSame(initialOptions, connection.unwrap(JdbcConnection.class).getConnectionOptions());
      assertFalse(connection.getAutoCommit());
    }

    dataSource.setReadonly(true);
    assertEquals(Boolean.TRUE, dataSource.getReadonly());
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
      assertTrue(connection.isReadOnly());
    }

    dataSource.setRetryAbortsInternally(false);
    assertEquals(Boolean.FALSE, dataSource.getRetryAbortsInternally());
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
      assertTrue(connection.isReadOnly());
      assertFalse(connection.unwrap(CloudSpannerJdbcConnection.class).isRetryAbortsInternally());
    }

    dataSource.setCredentials(testKeyPath);
    assertEquals(testKeyPath, dataSource.getCredentials());
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
      assertTrue(connection.isReadOnly());
      assertFalse(connection.unwrap(CloudSpannerJdbcConnection.class).isRetryAbortsInternally());
      assertEquals(
          testKeyPath,
          connection.unwrap(JdbcConnection.class).getConnectionOptions().getCredentialsUrl());
    }

    String updatedUrl = getBaseUrl() + ";autocommit=true";
    dataSource.setUrl(updatedUrl);
    assertEquals(updatedUrl, dataSource.getUrl());
    try (Connection connection = dataSource.getConnection()) {
      assertTrue(connection.getAutoCommit());
      assertTrue(connection.isReadOnly());
      assertFalse(connection.unwrap(CloudSpannerJdbcConnection.class).isRetryAbortsInternally());
      assertEquals(
          testKeyPath,
          connection.unwrap(JdbcConnection.class).getConnectionOptions().getCredentialsUrl());
      assertEquals(
          updatedUrl, connection.unwrap(CloudSpannerJdbcConnection.class).getConnectionUrl());
    }

    // Resetting optional properties back to null reverts them to defaults.
    dataSource.setUrl(getBaseUrl());
    dataSource.setAutocommit(null);
    dataSource.setReadonly(null);
    dataSource.setRetryAbortsInternally(null);
    dataSource.setCredentials(null);
    assertNull(dataSource.getAutocommit());
    assertNull(dataSource.getReadonly());
    assertNull(dataSource.getRetryAbortsInternally());
    assertNull(dataSource.getCredentials());
    try (Connection connection = dataSource.getConnection()) {
      assertTrue(connection.getAutoCommit());
      assertFalse(connection.isReadOnly());
      assertTrue(connection.unwrap(CloudSpannerJdbcConnection.class).isRetryAbortsInternally());
      assertNull(
          connection.unwrap(JdbcConnection.class).getConnectionOptions().getCredentialsUrl());
    }

    // Clearing the URL after caching invalidates cachedConnectionOptions.
    dataSource.setUrl(null);
    assertNull(dataSource.getUrl());
    SQLException clearedUrlException = assertThrows(SQLException.class, dataSource::getConnection);
    assertEquals(Code.FAILED_PRECONDITION_VALUE, clearedUrlException.getErrorCode());
  }

  @Test
  public void testLateStaleBuildDoesNotPoisonEmptyCache() throws Exception {
    CountDownLatch enteredFirstBuildLatch = new CountDownLatch(1);
    CountDownLatch releaseFirstBuildLatch = new CountDownLatch(1);
    AtomicBoolean pauseNextBuild = new AtomicBoolean(true);

    JdbcDataSource dataSource =
        new JdbcDataSource() {
          @Override
          ConnectionOptions createConnectionOptions(String connectionUri, Properties properties) {
            if (pauseNextBuild.compareAndSet(true, false)) {
              enteredFirstBuildLatch.countDown();
              try {
                assertTrue(releaseFirstBuildLatch.await(10, TimeUnit.SECONDS));
              } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new AssertionError(interruptedException);
              }
            }
            return super.createConnectionOptions(connectionUri, properties);
          }
        };
    dataSource.setUrl(getBaseUrl());
    dataSource.setAutocommit(true);

    AtomicReference<Boolean> firstConnectionAutocommit = new AtomicReference<>();
    AtomicReference<ConnectionOptions> firstConnectionOptions = new AtomicReference<>();
    AtomicReference<Throwable> firstThreadError = new AtomicReference<>();
    Thread firstReaderThread =
        new Thread(
            () -> {
              try (Connection connection = dataSource.getConnection()) {
                firstConnectionAutocommit.set(connection.getAutoCommit());
                firstConnectionOptions.set(
                    connection.unwrap(JdbcConnection.class).getConnectionOptions());
              } catch (Throwable throwable) {
                firstThreadError.set(throwable);
              }
            });
    firstReaderThread.start();
    try {
      assertTrue(enteredFirstBuildLatch.await(10, TimeUnit.SECONDS));
      // Update the property while the first build is still in flight, then let the stale build
      // finish BEFORE any getConnection() call runs against the updated configuration.
      dataSource.setAutocommit(false);
    } finally {
      releaseFirstBuildLatch.countDown();
      firstReaderThread.join(10_000);
    }

    assertFalse(firstReaderThread.isAlive());
    assertNull(firstThreadError.get());
    assertEquals(Boolean.TRUE, firstConnectionAutocommit.get());

    // The first getConnection() after the stale build completed must observe the updated setting
    // rather than stale options cached by the late-finishing build.
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
      assertNotSame(
          firstConnectionOptions.get(),
          connection.unwrap(JdbcConnection.class).getConnectionOptions());
    }
  }

  @Test
  public void testConcurrentSetterDoesNotBlockOrPoisonInFlightBuild() throws Exception {
    CountDownLatch enteredFirstBuildLatch = new CountDownLatch(1);
    CountDownLatch releaseFirstBuildLatch = new CountDownLatch(1);
    AtomicBoolean pauseNextBuild = new AtomicBoolean(true);

    JdbcDataSource dataSource =
        new JdbcDataSource() {
          @Override
          ConnectionOptions createConnectionOptions(String connectionUri, Properties properties) {
            if (pauseNextBuild.compareAndSet(true, false)) {
              enteredFirstBuildLatch.countDown();
              try {
                assertTrue(releaseFirstBuildLatch.await(10, TimeUnit.SECONDS));
              } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new AssertionError(interruptedException);
              }
            }
            return super.createConnectionOptions(connectionUri, properties);
          }
        };
    dataSource.setUrl(getBaseUrl());
    dataSource.setAutocommit(true);

    AtomicReference<Boolean> firstConnectionAutocommit = new AtomicReference<>();
    AtomicReference<ConnectionOptions> firstConnectionOptions = new AtomicReference<>();
    AtomicReference<Throwable> firstThreadError = new AtomicReference<>();
    Thread firstReaderThread =
        new Thread(
            () -> {
              try (Connection connection = dataSource.getConnection()) {
                firstConnectionAutocommit.set(connection.getAutoCommit());
                firstConnectionOptions.set(
                    connection.unwrap(JdbcConnection.class).getConnectionOptions());
              } catch (Throwable throwable) {
                firstThreadError.set(throwable);
              }
            });
    firstReaderThread.start();
    ConnectionOptions updatedOptions;
    try {
      assertTrue(enteredFirstBuildLatch.await(10, TimeUnit.SECONDS));

      // Setters and getters are lock-free and complete immediately even while an older
      // ConnectionOptions build is still in flight.
      dataSource.setAutocommit(false);
      assertEquals(Boolean.FALSE, dataSource.getAutocommit());

      // A getConnection() call against the updated configuration also proceeds immediately
      // without waiting on the stale in-flight build.
      try (Connection connection = dataSource.getConnection()) {
        assertFalse(connection.getAutoCommit());
        updatedOptions = connection.unwrap(JdbcConnection.class).getConnectionOptions();
      }
    } finally {
      releaseFirstBuildLatch.countDown();
      firstReaderThread.join(10_000);
    }

    assertFalse(firstReaderThread.isAlive());
    assertNull(firstThreadError.get());
    assertEquals(Boolean.TRUE, firstConnectionAutocommit.get());
    assertNotSame(updatedOptions, firstConnectionOptions.get());

    // The late-finishing stale build must not overwrite or poison the new configuration's cache.
    try (Connection connection = dataSource.getConnection()) {
      assertFalse(connection.getAutoCommit());
      assertSame(updatedOptions, connection.unwrap(JdbcConnection.class).getConnectionOptions());
    }
  }

  @Test
  public void testConcurrentGetConnectionBuildsOptionsOncePerConfiguration() throws Exception {
    CountDownLatch enteredBuildLatch = new CountDownLatch(1);
    CountDownLatch releaseBuildLatch = new CountDownLatch(1);
    AtomicInteger buildCount = new AtomicInteger();

    JdbcDataSource dataSource =
        new JdbcDataSource() {
          @Override
          ConnectionOptions createConnectionOptions(String connectionUri, Properties properties) {
            if (buildCount.incrementAndGet() == 1) {
              enteredBuildLatch.countDown();
              try {
                assertTrue(releaseBuildLatch.await(10, TimeUnit.SECONDS));
              } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new AssertionError(interruptedException);
              }
            }
            return super.createConnectionOptions(connectionUri, properties);
          }
        };
    dataSource.setUrl(getBaseUrl());

    int followerCount = 3;
    int totalThreads = 1 + followerCount;
    CountDownLatch followersStartedLatch = new CountDownLatch(followerCount);
    List<Thread> threads = new ArrayList<>(totalThreads);
    List<AtomicReference<ConnectionOptions>> results = new ArrayList<>(totalThreads);
    List<AtomicReference<Throwable>> errors = new ArrayList<>(totalThreads);
    for (int index = 0; index < totalThreads; index++) {
      results.add(new AtomicReference<>());
      errors.add(new AtomicReference<>());
    }

    Thread leaderThread =
        new Thread(
            () -> {
              try (Connection connection = dataSource.getConnection()) {
                results.get(0).set(connection.unwrap(JdbcConnection.class).getConnectionOptions());
              } catch (Throwable throwable) {
                errors.get(0).set(throwable);
              }
            });
    threads.add(leaderThread);

    for (int index = 1; index < totalThreads; index++) {
      final int threadIndex = index;
      threads.add(
          new Thread(
              () -> {
                followersStartedLatch.countDown();
                try (Connection connection = dataSource.getConnection()) {
                  results
                      .get(threadIndex)
                      .set(connection.unwrap(JdbcConnection.class).getConnectionOptions());
                } catch (Throwable throwable) {
                  errors.get(threadIndex).set(throwable);
                }
              }));
    }

    try {
      leaderThread.start();
      assertTrue(enteredBuildLatch.await(10, TimeUnit.SECONDS));

      for (int index = 1; index < totalThreads; index++) {
        threads.get(index).start();
      }
      assertTrue(followersStartedLatch.await(10, TimeUnit.SECONDS));

      // Wait until each follower has progressed past startup into the lock wait (or completed if
      // locking were broken) before releasing the leader, without asserting a specific
      // Thread.State.
      long deadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
      for (int index = 1; index < totalThreads; index++) {
        Thread followerThread = threads.get(index);
        while (followerThread.getState() == Thread.State.RUNNABLE
            && System.nanoTime() < deadlineNanos) {
          Thread.yield();
        }
      }
      releaseBuildLatch.countDown();
    } finally {
      releaseBuildLatch.countDown();
      for (Thread thread : threads) {
        thread.join(10_000);
      }
    }

    for (int index = 0; index < totalThreads; index++) {
      assertFalse(threads.get(index).isAlive());
      assertNull(errors.get(index).get());
    }
    ConnectionOptions firstOptions = results.get(0).get();
    for (int index = 1; index < totalThreads; index++) {
      assertSame(firstOptions, results.get(index).get());
    }
    assertEquals(1, buildCount.get());
  }

  @Test
  public void testFailedBuildDoesNotCacheFailure() throws SQLException {
    AtomicInteger buildCount = new AtomicInteger();
    JdbcDataSource dataSource =
        new JdbcDataSource() {
          @Override
          ConnectionOptions createConnectionOptions(String connectionUri, Properties properties) {
            if (buildCount.incrementAndGet() == 1) {
              throw SpannerExceptionFactory.newSpannerException(
                  ErrorCode.UNAVAILABLE, "transient failure");
            }
            return super.createConnectionOptions(connectionUri, properties);
          }
        };
    dataSource.setUrl(getBaseUrl());

    SQLException failure = assertThrows(SQLException.class, dataSource::getConnection);
    assertEquals(Code.UNAVAILABLE_VALUE, failure.getErrorCode());

    try (Connection firstSuccess = dataSource.getConnection();
        Connection secondSuccess = dataSource.getConnection()) {
      assertSame(
          firstSuccess.unwrap(JdbcConnection.class).getConnectionOptions(),
          secondSuccess.unwrap(JdbcConnection.class).getConnectionOptions());
    }
    assertEquals(2, buildCount.get());
  }
}

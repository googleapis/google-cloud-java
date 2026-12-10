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
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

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
import java.util.Objects;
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
}

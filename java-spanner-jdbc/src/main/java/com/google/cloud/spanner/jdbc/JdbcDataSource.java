/*
 * Copyright 2019 Google LLC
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

import static com.google.cloud.spanner.jdbc.JdbcDriver.buildConnectionOptions;
import static com.google.cloud.spanner.jdbc.JdbcDriver.maybeAddUserAgent;

import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.connection.ConnectionOptions;
import com.google.common.annotations.VisibleForTesting;
import com.google.rpc.Code;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;
import javax.sql.DataSource;
import org.jspecify.annotations.Nullable;

/** {@link DataSource} implementation for Google Cloud Spanner. */
public class JdbcDataSource extends AbstractJdbcWrapper implements DataSource {
  private final AtomicReference<Configuration> configuration =
      new AtomicReference<>(new Configuration());

  // Make sure the JDBC driver class is loaded.
  static {
    try {
      Class.forName("com.google.cloud.spanner.jdbc.JdbcDriver");
    } catch (ClassNotFoundException exception) {
      throw new IllegalStateException(
          "JdbcDataSource failed to load com.google.cloud.spanner.jdbc.JdbcDriver", exception);
    }
  }

  private static final class Configuration {
    private final @Nullable String url;
    private final @Nullable String credentials;
    private final @Nullable Boolean autocommit;
    private final @Nullable Boolean readonly;
    private final @Nullable Boolean retryAbortsInternally;
    private final ReentrantLock lock = new ReentrantLock();
    private volatile @Nullable ConnectionOptions cachedConnectionOptions;

    private Configuration() {
      this(null, null, null, null, null);
    }

    private Configuration(
        @Nullable String url,
        @Nullable String credentials,
        @Nullable Boolean autocommit,
        @Nullable Boolean readonly,
        @Nullable Boolean retryAbortsInternally) {
      this.url = url;
      this.credentials = credentials;
      this.autocommit = autocommit;
      this.readonly = readonly;
      this.retryAbortsInternally = retryAbortsInternally;
    }

    private Configuration withUrl(@Nullable String url) {
      return new Configuration(url, credentials, autocommit, readonly, retryAbortsInternally);
    }

    private Configuration withCredentials(@Nullable String credentials) {
      return new Configuration(url, credentials, autocommit, readonly, retryAbortsInternally);
    }

    private Configuration withAutocommit(@Nullable Boolean autocommit) {
      return new Configuration(url, credentials, autocommit, readonly, retryAbortsInternally);
    }

    private Configuration withReadonly(@Nullable Boolean readonly) {
      return new Configuration(url, credentials, autocommit, readonly, retryAbortsInternally);
    }

    private Configuration withRetryAbortsInternally(@Nullable Boolean retryAbortsInternally) {
      return new Configuration(url, credentials, autocommit, readonly, retryAbortsInternally);
    }

    private Properties createProperties() {
      Properties properties = new Properties();
      if (this.credentials != null) {
        properties.setProperty(ConnectionOptions.CREDENTIALS_PROPERTY_NAME, this.credentials);
      }
      if (this.autocommit != null) {
        properties.setProperty(
            ConnectionOptions.AUTOCOMMIT_PROPERTY_NAME, String.valueOf(this.autocommit));
      }
      if (this.readonly != null) {
        properties.setProperty(
            ConnectionOptions.READONLY_PROPERTY_NAME, String.valueOf(this.readonly));
      }
      if (this.retryAbortsInternally != null) {
        properties.setProperty(
            ConnectionOptions.RETRY_ABORTS_INTERNALLY_PROPERTY_NAME,
            String.valueOf(this.retryAbortsInternally));
      }
      return properties;
    }
  }

  @Override
  public @Nullable PrintWriter getLogWriter() {
    return null;
  }

  @Override
  public void setLogWriter(@Nullable PrintWriter out) {
    // no-op
  }

  @Override
  public void setLoginTimeout(int seconds) {
    // no-op
  }

  @Override
  public int getLoginTimeout() {
    return 0;
  }

  @Override
  public Logger getParentLogger() throws SQLFeatureNotSupportedException {
    throw JdbcSqlExceptionFactory.unsupported("java.util.logging is not used");
  }

  @Override
  public Connection getConnection() throws SQLException {
    ConnectionOptions options = getConnectionOptions();
    return new JdbcConnection("jdbc:" + options.getUri(), options);
  }

  private ConnectionOptions getConnectionOptions() throws SQLException {
    Configuration currentConfiguration = this.configuration.get();
    ConnectionOptions options = currentConfiguration.cachedConnectionOptions;
    if (options != null) {
      return options;
    }
    if (currentConfiguration.url == null) {
      throw JdbcSqlExceptionFactory.of(
          "There is no URL specified for this data source", Code.FAILED_PRECONDITION);
    }
    currentConfiguration.lock.lock();
    try {
      options = currentConfiguration.cachedConnectionOptions;
      if (options == null) {
        if (!JdbcDriver.getRegisteredDriver().acceptsURL(currentConfiguration.url)) {
          throw JdbcSqlExceptionFactory.of(
              "The specified URL is not valid for the data source " + getClass().getName(),
              Code.FAILED_PRECONDITION);
        }
        Properties properties = currentConfiguration.createProperties();
        maybeAddUserAgent(properties);
        try {
          options = createConnectionOptions(currentConfiguration.url.substring(5), properties);
          currentConfiguration.cachedConnectionOptions = options;
        } catch (SpannerException exception) {
          throw JdbcSqlExceptionFactory.of(exception);
        } catch (IllegalArgumentException exception) {
          throw JdbcSqlExceptionFactory.of(
              exception.getMessage(), Code.INVALID_ARGUMENT, exception);
        } catch (Exception exception) {
          throw JdbcSqlExceptionFactory.of(exception.getMessage(), Code.UNKNOWN, exception);
        }
      }
      return options;
    } finally {
      currentConfiguration.lock.unlock();
    }
  }

  @VisibleForTesting
  ConnectionOptions createConnectionOptions(String connectionUri, Properties properties) {
    return buildConnectionOptions(connectionUri, properties);
  }

  @Override
  public Connection getConnection(@Nullable String username, @Nullable String password)
      throws SQLException {
    return getConnection();
  }

  @Override
  public boolean isClosed() {
    return false;
  }

  /**
   * @return the JDBC URL to use for this {@link DataSource}.
   */
  public @Nullable String getUrl() {
    return configuration.get().url;
  }

  /**
   * @param url The JDBC URL to use for this {@link DataSource}.
   */
  public void setUrl(@Nullable String url) {
    configuration.updateAndGet(current -> current.withUrl(url));
  }

  /**
   * @return the credentials URL to use for this {@link DataSource}. If a credentials URL is
   *     specified in both the connection URL and using this property, the value in the connection
   *     URL will be used.
   */
  public @Nullable String getCredentials() {
    return configuration.get().credentials;
  }

  /**
   * @param credentials The credentials URL to use for this {@link DataSource}. If a credentials URL
   *     is specified in both the connection URL and using this property, the value in the
   *     connection URL will be used.
   */
  public void setCredentials(@Nullable String credentials) {
    configuration.updateAndGet(current -> current.withCredentials(credentials));
  }

  /**
   * @return the initial autocommit setting to use for this {@link DataSource}. If autocommit is
   *     specified in both the connection URL and using this property, the value in the connection
   *     URL will be used.
   */
  public @Nullable Boolean getAutocommit() {
    return configuration.get().autocommit;
  }

  /**
   * @param autocommit The initial autocommit setting to use for this {@link DataSource}. If
   *     autocommit is specified in both the connection URL and using this property, the value in
   *     the connection URL will be used.
   */
  public void setAutocommit(@Nullable Boolean autocommit) {
    configuration.updateAndGet(current -> current.withAutocommit(autocommit));
  }

  /**
   * @return the initial readonly setting to use for this {@link DataSource}. If readonly is
   *     specified in both the connection URL and using this property, the value in the connection
   *     URL will be used.
   */
  public @Nullable Boolean getReadonly() {
    return configuration.get().readonly;
  }

  /**
   * @param readonly The initial readonly setting to use for this {@link DataSource}. If readonly is
   *     specified in both the connection URL and using this property, the value in the connection
   *     URL will be used.
   */
  public void setReadonly(@Nullable Boolean readonly) {
    configuration.updateAndGet(current -> current.withReadonly(readonly));
  }

  /**
   * @return the initial retryAbortsInternally setting to use for this {@link DataSource}. If
   *     retryAbortsInternally is specified in both the connection URL and using this property, the
   *     value in the connection URL will be used.
   */
  public @Nullable Boolean getRetryAbortsInternally() {
    return configuration.get().retryAbortsInternally;
  }

  /**
   * @param retryAbortsInternally The initial retryAbortsInternally setting to use for this {@link
   *     DataSource}. If retryAbortsInternally is specified in both the connection URL and using
   *     this property, the value in the connection URL will be used.
   */
  public void setRetryAbortsInternally(@Nullable Boolean retryAbortsInternally) {
    configuration.updateAndGet(current -> current.withRetryAbortsInternally(retryAbortsInternally));
  }
}

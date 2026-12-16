/*
 * Copyright 2026 Google LLC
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

import com.google.api.client.http.HttpTransport;
import com.google.api.gax.rpc.TransportChannelProvider;
import java.util.Map;

/**
 * Test-only bridge exposing package-private {@link BigQueryJdbcProxyUtility} helpers to integration
 * tests in {@code com.google.cloud.bigquery.jdbc.it} without widening production API visibility.
 */
public final class ProxyTestHelper {

  private ProxyTestHelper() {}

  public static HttpTransport createHttpTransport(DataSource ds, String callerClassName) {
    Map<String, String> proxyProperties =
        BigQueryJdbcProxyUtility.parseProxyProperties(ds, callerClassName);
    String trustStorePath = normalizeTrustStorePath(ds.getSSLTrustStorePath());
    if (!BigQueryJdbcProxyUtility.hasProxy(proxyProperties) && trustStorePath == null) {
      return null;
    }
    return BigQueryJdbcProxyUtility.getHttpTransportOptions(
            proxyProperties,
            trustStorePath,
            ds.getSSLTrustStorePassword(),
            ds.getSSLTrustStoreType(),
            ds.getSSLTrustStoreProvider(),
            null,
            null,
            callerClassName)
        .getHttpTransportFactory()
        .create();
  }

  public static TransportChannelProvider createTransportChannelProvider(
      DataSource ds, String callerClassName) {
    Map<String, String> proxyProperties =
        BigQueryJdbcProxyUtility.parseProxyProperties(ds, callerClassName);
    String trustStorePath = normalizeTrustStorePath(ds.getSSLTrustStorePath());
    return BigQueryJdbcProxyUtility.getTransportChannelProvider(
        proxyProperties,
        trustStorePath,
        ds.getSSLTrustStorePassword(),
        ds.getSSLTrustStoreType(),
        ds.getSSLTrustStoreProvider(),
        callerClassName);
  }

  private static String normalizeTrustStorePath(String path) {
    if (path == null) {
      return null;
    }
    String trimmed = path.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}

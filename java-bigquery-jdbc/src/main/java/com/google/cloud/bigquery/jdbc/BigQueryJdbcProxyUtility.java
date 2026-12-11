/*
 * Copyright 2024 Google LLC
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

import static com.google.cloud.bigquery.storage.v1.stub.BigQueryReadStubSettings.defaultGrpcTransportProviderBuilder;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.apache.v5.Apache5HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.gax.httpjson.HttpJsonConscryptUtils;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.auth.http.HttpTransportFactory;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.exception.BigQueryJdbcRuntimeException;
import com.google.cloud.http.HttpTransportOptions;
import io.grpc.HttpConnectProxiedSocketAddress;
import io.grpc.ProxiedSocketAddress;
import io.grpc.ProxyDetector;
import io.grpc.netty.shaded.io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContext;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.Provider;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.DefaultAuthenticationStrategy;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.impl.routing.DefaultProxyRoutePlanner;
import org.apache.hc.client5.http.routing.HttpRoutePlanner;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.HttpHost;
import org.conscrypt.Conscrypt;

final class BigQueryJdbcProxyUtility {
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryJdbcProxyUtility.class.getName());
  static final String validPortRegex =
      "^([1-9][0-9]{0,3}|[1-5][0-9]{4}|6[0-4][0-9]{3}|65[0-4][0-9]{2}|655[0-2][0-9]|6553[0-5])$";
  private static final Pattern VALID_PORT_PATTERN = Pattern.compile(validPortRegex);
  private static final String[] DEFAULT_CONSCRYPT_NAMED_GROUPS =
      new String[] {"X25519MLKEM768", "MLKEM1024", "X25519", "secp256r1", "secp384r1"};
  private static final Provider CONSCRYPT_PROVIDER = createConscryptProvider();
  private static final HttpTransport DEFAULT_TRANSPORT =
      HttpJsonConscryptUtils.configureConscryptSecurityProvider(new NetHttpTransport.Builder())
          .build();

  static final class SslConfig {
    final SSLContext sslContext;
    final X509TrustManager trustManager;

    SslConfig(SSLContext sslContext, X509TrustManager trustManager) {
      this.sslContext = sslContext;
      this.trustManager = trustManager;
    }
  }

  private BigQueryJdbcProxyUtility() {}

  private static Provider createConscryptProvider() {
    try {
      return Conscrypt.newProvider();
    } catch (SecurityException | LinkageError t) {
      LOG.fine(
          "Conscrypt native library unavailable, falling back to default SSL provider: "
              + t.getMessage());
      return null;
    }
  }

  private static SSLConnectionSocketFactory createSslConnectionSocketFactory(
      SSLContext sslContext) {
    return new SSLConnectionSocketFactory(sslContext) {
      @Override
      protected void prepareSocket(SSLSocket socket) throws IOException {
        if (CONSCRYPT_PROVIDER != null && Conscrypt.isConscrypt(socket)) {
          try {
            Conscrypt.setNamedGroups(socket, DEFAULT_CONSCRYPT_NAMED_GROUPS);
          } catch (Exception e) {
            LOG.fine("Failed to set PQC named groups on Conscrypt socket: " + e.getMessage());
          }
        }
      }
    };
  }

  /**
   * Builds an {@link SslConfig} from an optional custom TrustStore file and optional JCA {@link
   * Provider}. A {@code null} {@code sslTrustStorePath} initializes the trust manager with the
   * platform default trust store; a {@code null} {@code sslProvider} uses the default JDK TLS
   * provider.
   */
  static SslConfig createSslConfig(
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      Provider sslProvider) {
    try {
      TrustManagerFactory trustManagerFactory =
          createTrustManagerFactory(
              sslTrustStorePath,
              sslTrustStorePassword,
              sslTrustStoreType,
              sslTrustStoreProvider,
              sslProvider);
      TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
      X509TrustManager x509TrustManager = findX509TrustManager(trustManagers);

      SSLContext sslContext =
          sslProvider != null
              ? SSLContext.getInstance("TLS", sslProvider)
              : SSLContext.getInstance("TLS");
      sslContext.init(null, trustManagers, null);
      return new SslConfig(sslContext, x509TrustManager);
    } catch (IOException | GeneralSecurityException e) {
      String resolvedType = resolveTrustStoreType(sslTrustStoreType);
      throw new BigQueryJdbcRuntimeException(
          String.format(
              "Failed to configure SSL TrustStore (path=%s, type=%s)",
              sslTrustStorePath, resolvedType),
          e);
    }
  }

  private static TrustManagerFactory createTrustManagerFactory(
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      Provider trustManagerProvider)
      throws IOException, GeneralSecurityException {
    TrustManagerFactory trustManagerFactory =
        trustManagerProvider != null
            ? TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm(), trustManagerProvider)
            : TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());

    if (sslTrustStorePath == null) {
      trustManagerFactory.init((KeyStore) null);
      return trustManagerFactory;
    }

    try (FileInputStream trustStoreStream = new FileInputStream(sslTrustStorePath)) {
      KeyStore trustStore = loadKeyStore(sslTrustStoreType, sslTrustStoreProvider);
      char[] trustStorePasswordChars =
          sslTrustStorePassword != null ? sslTrustStorePassword.toCharArray() : null;
      trustStore.load(trustStoreStream, trustStorePasswordChars);
      trustManagerFactory.init(trustStore);
      return trustManagerFactory;
    }
  }

  private static X509TrustManager findX509TrustManager(TrustManager[] trustManagers)
      throws GeneralSecurityException {
    for (TrustManager trustManager : trustManagers) {
      if (trustManager instanceof X509TrustManager) {
        return (X509TrustManager) trustManager;
      }
    }
    throw new GeneralSecurityException("No X509TrustManager found in configured TrustStore");
  }

  private static boolean containsWhitespace(String value) {
    for (int i = 0; i < value.length(); i++) {
      if (Character.isWhitespace(value.charAt(i))) {
        return true;
      }
    }
    return false;
  }

  static Map<String, String> parseProxyProperties(DataSource ds, String callerClassName) {
    LOG.finest("++enter++\t" + callerClassName);
    String validationError =
        validateProxyProperties(
            ds.getProxyHost(), ds.getProxyPort(), ds.getProxyUid(), ds.getProxyPwd());
    if (validationError != null) {
      IllegalArgumentException ex = new IllegalArgumentException(validationError);
      LOG.severe(ex.getMessage(), ex);
      throw ex;
    }
    return buildProxyPropertiesMap(
        ds.getProxyHost(), ds.getProxyPort(), ds.getProxyUid(), ds.getProxyPwd());
  }

  /**
   * Validates and extracts proxy properties without logging {@code SEVERE} errors. Returns {@link
   * Optional#empty()} if the proxy configuration is incomplete or invalid.
   */
  static Optional<Map<String, String>> tryParseProxyProperties(DataSource ds) {
    String validationError =
        validateProxyProperties(
            ds.getProxyHost(), ds.getProxyPort(), ds.getProxyUid(), ds.getProxyPwd());
    if (validationError != null) {
      return Optional.empty();
    }
    return Optional.of(
        buildProxyPropertiesMap(
            ds.getProxyHost(), ds.getProxyPort(), ds.getProxyUid(), ds.getProxyPwd()));
  }

  private static String validateProxyProperties(
      String proxyHost, String proxyPort, String proxyUid, String proxyPwd) {
    if (proxyHost != null) {
      String trimmedHost = normalizeProxyHost(proxyHost);
      if (trimmedHost.isEmpty() || containsWhitespace(trimmedHost)) {
        return "ProxyHost cannot be empty or contain whitespace when specified.";
      }
    }
    if (proxyPort != null && !VALID_PORT_PATTERN.matcher(proxyPort).find()) {
      return String.format(
          "Illegal port number provided %s. Please provide a valid port number.", proxyPort);
    }
    boolean isMissingProxyHostOrPortWhenProxySet =
        (proxyHost == null && proxyPort != null) || (proxyHost != null && proxyPort == null);
    if (isMissingProxyHostOrPortWhenProxySet) {
      return "Both ProxyHost and ProxyPort parameters need to be specified. No defaulting behavior"
          + " occurs.";
    }
    boolean isMissingProxyUidOrPwdWhenAuthSet =
        (proxyUid == null && proxyPwd != null) || (proxyUid != null && proxyPwd == null);
    if (isMissingProxyUidOrPwdWhenAuthSet) {
      return "Both ProxyUid and ProxyPwd parameters need to be specified for authentication.";
    }
    boolean isProxyAuthSetWithoutProxySettings = proxyUid != null && proxyHost == null;
    if (isProxyAuthSetWithoutProxySettings) {
      return "Proxy authentication provided via connection string with no proxy host or port set.";
    }
    return null;
  }

  private static Map<String, String> buildProxyPropertiesMap(
      String proxyHost, String proxyPort, String proxyUid, String proxyPwd) {
    Map<String, String> proxyProperties = new HashMap<>();
    if (proxyHost != null) {
      proxyProperties.put(
          BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME, normalizeProxyHost(proxyHost));
    }
    if (proxyPort != null) {
      proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME, proxyPort);
    }
    if (proxyUid != null) {
      proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME, proxyUid);
    }
    if (proxyPwd != null) {
      proxyProperties.put(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME, proxyPwd);
    }
    return proxyProperties;
  }

  static Map<String, String> parseProxyProperties(String URL, String callerClassName) {
    return parseProxyProperties(DataSource.fromUrl(URL), callerClassName);
  }

  static boolean hasProxy(Map<String, String> proxyProperties) {
    return proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME)
        && proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME);
  }

  static boolean hasProxyAuth(Map<String, String> proxyProperties) {
    return proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME)
        && proxyProperties.containsKey(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME);
  }

  static HttpTransportOptions getHttpTransportOptions(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      Integer connectTimeout,
      Integer readTimeout,
      String callerClassName) {
    LOG.finest("++enter++\t" + callerClassName);

    boolean hasProxyOrSsl = hasProxy(proxyProperties) || sslTrustStorePath != null;

    HttpTransportOptions.Builder httpTransportOptionsBuilder =
        BigQueryOptions.getDefaultHttpTransportOptions().toBuilder();
    if (hasProxyOrSsl) {
      httpTransportOptionsBuilder.setHttpTransportFactory(
          getHttpTransportFactory(
              proxyProperties,
              sslTrustStorePath,
              sslTrustStorePassword,
              sslTrustStoreType,
              sslTrustStoreProvider,
              callerClassName));
    } else {
      httpTransportOptionsBuilder.setHttpTransportFactory(() -> DEFAULT_TRANSPORT);
    }

    if (connectTimeout != null) {
      httpTransportOptionsBuilder.setConnectTimeout(connectTimeout);
    }
    if (readTimeout != null) {
      httpTransportOptionsBuilder.setReadTimeout(readTimeout);
    }

    return httpTransportOptionsBuilder.build();
  }

  /**
   * Builds a dedicated {@link HttpTransport} configured with the given proxy and SSL TrustStore
   * settings. Callers own the returned transport and are responsible for shutting it down.
   */
  static HttpTransport createCustomHttpTransport(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      String callerClassName) {
    return getHttpTransportFactory(
            proxyProperties,
            sslTrustStorePath,
            sslTrustStorePassword,
            sslTrustStoreType,
            sslTrustStoreProvider,
            callerClassName)
        .create();
  }

  private static HttpTransportFactory getHttpTransportFactory(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      String callerClassName) {
    LOG.finest("++enter++\t" + callerClassName);
    HttpClientBuilder httpClientBuilder = HttpClients.custom();
    if (hasProxy(proxyProperties)) {
      HttpHost proxyHostDetails =
          new HttpHost(
              proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME),
              Integer.parseInt(
                  proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME)));
      HttpRoutePlanner httpRoutePlanner = new DefaultProxyRoutePlanner(proxyHostDetails);
      httpClientBuilder.setRoutePlanner(httpRoutePlanner);
      addAuthToProxyIfPresent(proxyProperties, httpClientBuilder, callerClassName);
    }
    httpClientBuilder.useSystemProperties();

    if (sslTrustStorePath != null) {
      SslConfig sslConfig =
          createSslConfig(
              sslTrustStorePath,
              sslTrustStorePassword,
              sslTrustStoreType,
              sslTrustStoreProvider,
              CONSCRYPT_PROVIDER);
      configureHttpClientSsl(httpClientBuilder, sslConfig.sslContext);
    } else if (CONSCRYPT_PROVIDER != null) {
      try {
        SslConfig sslConfig = createSslConfig(null, null, null, null, CONSCRYPT_PROVIDER);
        configureHttpClientSsl(httpClientBuilder, sslConfig.sslContext);
      } catch (BigQueryJdbcRuntimeException e) {
        LOG.fine(
            "Failed to configure Conscrypt SSLContext for proxy HTTP transport. Falling back to"
                + " default SSLContext: "
                + e.getMessage());
      }
    }

    CloseableHttpClient httpClient = httpClientBuilder.build();
    final HttpTransport httpTransport = new Apache5HttpTransport(httpClient);
    return () -> httpTransport;
  }

  private static void configureHttpClientSsl(
      HttpClientBuilder httpClientBuilder, SSLContext sslContext) {
    SSLConnectionSocketFactory sslSocketFactory = createSslConnectionSocketFactory(sslContext);
    httpClientBuilder.setConnectionManager(
        PoolingHttpClientConnectionManagerBuilder.create()
            .setSSLSocketFactory(sslSocketFactory)
            .build());
  }

  private static void addAuthToProxyIfPresent(
      Map<String, String> proxyProperties,
      HttpClientBuilder closeableHttpClientBuilder,
      String callerClassName) {
    LOG.finest("++enter++\t" + callerClassName);
    if (hasProxyAuth(proxyProperties)) {
      AuthScope authScope =
          new AuthScope(
              proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME),
              Integer.parseInt(
                  proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME)));
      UsernamePasswordCredentials usernamePasswordCredentials =
          new UsernamePasswordCredentials(
              proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME),
              proxyProperties
                  .get(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME)
                  .toCharArray());

      BasicCredentialsProvider proxyCredentialsProvider = new BasicCredentialsProvider();
      proxyCredentialsProvider.setCredentials(authScope, usernamePasswordCredentials);
      closeableHttpClientBuilder.setDefaultCredentialsProvider(proxyCredentialsProvider);
      closeableHttpClientBuilder.setProxyAuthenticationStrategy(
          DefaultAuthenticationStrategy.INSTANCE);
    }
  }

  static TransportChannelProvider getTransportChannelProvider(
      Map<String, String> proxyProperties,
      String sslTrustStorePath,
      String sslTrustStorePassword,
      String sslTrustStoreType,
      String sslTrustStoreProvider,
      String callerClassName) {
    LOG.finest("++enter++\t" + callerClassName);
    boolean hasProxy = hasProxy(proxyProperties);
    boolean hasSsl = sslTrustStorePath != null;

    if (!hasProxy && !hasSsl) {
      return null;
    }

    return defaultGrpcTransportProviderBuilder()
        .setChannelConfigurator(
            managedChannelBuilder -> {
              if (hasProxy) {
                managedChannelBuilder.proxyDetector(
                    new ProxyDetector() {
                      @Override
                      public ProxiedSocketAddress proxyFor(SocketAddress socketAddress) {
                        return getHttpConnectProxiedSocketAddress(
                            (InetSocketAddress) socketAddress, proxyProperties);
                      }
                    });
              }
              if (hasSsl && managedChannelBuilder instanceof NettyChannelBuilder) {
                try {
                  TrustManagerFactory trustManagerFactory =
                      createTrustManagerFactory(
                          sslTrustStorePath,
                          sslTrustStorePassword,
                          sslTrustStoreType,
                          sslTrustStoreProvider,
                          null);
                  SslContext grpcSslContext =
                      GrpcSslContexts.forClient().trustManager(trustManagerFactory).build();
                  ((NettyChannelBuilder) managedChannelBuilder).sslContext(grpcSslContext);
                } catch (IOException | GeneralSecurityException e) {
                  String resolvedType = resolveTrustStoreType(sslTrustStoreType);
                  throw new BigQueryJdbcRuntimeException(
                      String.format(
                          "Failed to configure SSL TrustStore for GRPC channel (path=%s, type=%s)",
                          sslTrustStorePath, resolvedType),
                      e);
                }
              }
              return managedChannelBuilder;
            })
        .build();
  }

  static String normalizeProxyHost(String host) {
    if (host == null) {
      return null;
    }
    return host.trim().toLowerCase(Locale.ROOT);
  }

  static String normalizeTrustStoreType(String type) {
    return resolveTrustStoreType(type).toLowerCase(Locale.ROOT);
  }

  static String normalizeTrustStoreProvider(String provider) {
    if (provider == null) {
      return null;
    }
    String trimmed = provider.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  static String normalizeTrustStorePath(String path) {
    if (path == null) {
      return null;
    }
    String trimmed = path.trim();
    if (trimmed.isEmpty()) {
      return null;
    }
    try {
      return Paths.get(trimmed).toRealPath().toString();
    } catch (IOException | InvalidPathException | SecurityException e) {
      return trimmed;
    }
  }

  private static String resolveTrustStoreType(String type) {
    return (type != null && !type.trim().isEmpty()) ? type.trim() : KeyStore.getDefaultType();
  }

  private static KeyStore loadKeyStore(String type, String provider)
      throws GeneralSecurityException {
    String resolvedType = resolveTrustStoreType(type);
    String normalizedProvider = normalizeTrustStoreProvider(provider);
    return normalizedProvider != null
        ? KeyStore.getInstance(resolvedType, normalizedProvider)
        : KeyStore.getInstance(resolvedType);
  }

  private static HttpConnectProxiedSocketAddress getHttpConnectProxiedSocketAddress(
      InetSocketAddress socketAddress, Map<String, String> proxyProperties) {
    String proxyHost = proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_HOST_PROPERTY_NAME);
    int proxyPort =
        Integer.parseInt(proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PORT_PROPERTY_NAME));
    HttpConnectProxiedSocketAddress.Builder builder =
        HttpConnectProxiedSocketAddress.newBuilder()
            .setProxyAddress(new InetSocketAddress(proxyHost, proxyPort))
            .setTargetAddress(socketAddress);
    if (hasProxyAuth(proxyProperties)) {
      builder.setUsername(proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_USER_ID_PROPERTY_NAME));
      builder.setPassword(proxyProperties.get(BigQueryJdbcUrlUtility.PROXY_PASSWORD_PROPERTY_NAME));
    }
    return builder.build();
  }
}

/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.Tuple;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.Field.Mode;
import com.google.cloud.bigquery.FieldElementType;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.FieldValue;
import com.google.cloud.bigquery.FieldValue.Attribute;
import com.google.cloud.bigquery.FieldValueList;
import com.google.cloud.bigquery.StandardSQLTypeName;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.netty.shaded.io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContext;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContextBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.sql.ConnectionEvent;
import javax.sql.ConnectionEventListener;
import org.apache.arrow.vector.util.JsonStringArrayList;
import org.apache.arrow.vector.util.JsonStringHashMap;

public class TestUtilities {

  public static Tuple<Field, FieldValue> primitiveSchemaAndValue(
      StandardSQLTypeName typeName, String value) {
    Field schema =
        Field.newBuilder(typeName.name() + "_column", typeName).setMode(Mode.NULLABLE).build();
    FieldValue primitiveValue = FieldValue.of(Attribute.PRIMITIVE, value);

    return Tuple.of(schema, primitiveValue);
  }

  public static Tuple<Field, FieldValue> arraySchemaAndValue(
      StandardSQLTypeName typeName, String... values) {
    Field schema =
        Field.newBuilder(typeName.name() + "_arr_column", typeName).setMode(Mode.REPEATED).build();

    FieldValue arrayValues =
        FieldValue.of(
            Attribute.REPEATED,
            FieldValueList.of(
                Arrays.stream(values)
                    .map(value -> FieldValue.of(Attribute.PRIMITIVE, value))
                    .collect(Collectors.toList())));

    return Tuple.of(schema, arrayValues);
  }

  public static <T> Tuple<ArrayList<Object>, ArrayList<T>> nestedResultSetToColumnLists(
      ResultSet resultSet) throws SQLException {
    ArrayList<Object> indexes = new ArrayList<>();
    ArrayList<T> columnValues = new ArrayList<>();
    while (resultSet.next()) {
      indexes.add(resultSet.getObject(1));
      columnValues.add((T) resultSet.getObject(2));
    }
    return Tuple.of(indexes, columnValues);
  }

  @SafeVarargs
  public static Tuple<FieldList, JsonStringHashMap<String, Object>> arrowStructOf(
      Tuple<StandardSQLTypeName, Object>... tuples) {
    ArrayList<Field> fields = new ArrayList<>();
    JsonStringHashMap<String, Object> values = new JsonStringHashMap<>();

    for (Tuple<StandardSQLTypeName, Object> tuple : tuples) {
      StandardSQLTypeName typeName = tuple.x();
      Object value = tuple.y();
      String name = typeName.name() + "_column";
      Field schema = Field.newBuilder(name, typeName).setMode(Mode.NULLABLE).build();
      fields.add(schema);
      values.put(name, value);
    }
    return Tuple.of(FieldList.of(fields), values);
  }

  public static <T> Tuple<Field, JsonStringArrayList<T>> arrowArraySchemaAndValue(
      StandardSQLTypeName typeName, T... values) {
    Field schema =
        Field.newBuilder(typeName.name() + "_arr_column", typeName).setMode(Mode.REPEATED).build();

    JsonStringArrayList<T> arrayValues = new JsonStringArrayList<>();
    arrayValues.addAll(Arrays.asList(values));
    return Tuple.of(schema, arrayValues);
  }

  @SafeVarargs
  public static <T> JsonStringArrayList<T> arrowArrayOf(T... values) {
    JsonStringArrayList<T> arrayValues = new JsonStringArrayList<>();
    arrayValues.addAll(Arrays.asList(values));
    return arrayValues;
  }

  public static Field rangeField(String name, String elementType) {
    return Field.newBuilder(name, StandardSQLTypeName.RANGE)
        .setRangeElementType(FieldElementType.newBuilder().setType(elementType).build())
        .build();
  }

  /** Arrow RANGE value; a null bound is unbounded. */
  public static JsonStringHashMap<String, Object> arrowRange(Object start, Object end) {
    JsonStringHashMap<String, Object> range = new JsonStringHashMap<>();
    range.put("start", start);
    range.put("end", end);
    return range;
  }

  // struct of arrays
  public static JsonStringHashMap<String, Object> toArrowStruct(
      Iterable<Tuple<Field, JsonStringArrayList<Object>>> schemaAndValues) {
    JsonStringHashMap<String, Object> struct = new JsonStringHashMap<>();
    for (Tuple<Field, JsonStringArrayList<Object>> schemaAndValue : schemaAndValues) {
      Field schema = schemaAndValue.x();
      JsonStringArrayList<Object> value = schemaAndValue.y();
      struct.put(schema.getName(), value);
    }
    return struct;
  }

  public static class TestConnectionListener implements ConnectionEventListener {
    private int connectionClosedCount = 0;
    private int connectionErrorCount = 0;

    @Override
    public void connectionClosed(ConnectionEvent arg0) {
      connectionClosedCount++;
    }

    @Override
    public void connectionErrorOccurred(ConnectionEvent arg0) {
      connectionErrorCount++;
    }

    public int getConnectionClosedCount() {
      return connectionClosedCount;
    }

    public int getConnectionErrorCount() {
      return connectionErrorCount;
    }
  }

  private static String getEnvOrProperty(String envVar, String sysProp, String defaultValue) {
    String value = System.getenv(envVar);
    if (value == null || value.isEmpty()) {
      value = System.getProperty(sysProp, defaultValue);
    }
    return value;
  }

  public static String getBaseUrl() {
    return getEnvOrProperty(
        "BIGQUERY_BASE_URL", "bigquery.baseUrl", "https://www.googleapis.com/bigquery/v2:443");
  }

  public static String getUrlFlags() {
    return getEnvOrProperty("BIGQUERY_URL_FLAGS", "bigquery.urlFlags", "");
  }

  public static String getBaseConnectionUrl() {
    String baseUrl = getBaseUrl();
    String flags = getUrlFlags().trim();
    return "jdbc:bigquery://" + baseUrl + ";" + flags + ";";
  }

  public static String getTestResourcePath(String resourceName) throws URISyntaxException {
    URL resourceUrl = TestUtilities.class.getClassLoader().getResource(resourceName);
    if (resourceUrl == null) {
      throw new IllegalStateException("Test resource not found: " + resourceName);
    }
    return new File(resourceUrl.toURI()).getAbsolutePath();
  }

  public static KeyManagerFactory loadLocalhostKeyManagerFactory()
      throws IOException, GeneralSecurityException {
    KeyStore serverKeyStore = KeyStore.getInstance("JKS");
    try (InputStream ksStream =
        TestUtilities.class.getResourceAsStream("/localhost-keystore.jks")) {
      if (ksStream == null) {
        throw new IllegalStateException("Test resource not found: /localhost-keystore.jks");
      }
      serverKeyStore.load(ksStream, "changeit".toCharArray());
    }
    KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
    kmf.init(serverKeyStore, "changeit".toCharArray());
    return kmf;
  }

  public static SSLContext createLocalhostServerSslContext()
      throws IOException, GeneralSecurityException {
    KeyManagerFactory kmf = loadLocalhostKeyManagerFactory();
    SSLContext serverSslContext = SSLContext.getInstance("TLS");
    serverSslContext.init(kmf.getKeyManagers(), null, null);
    return serverSslContext;
  }

  public static SslContext createLocalhostGrpcServerSslContext()
      throws IOException, GeneralSecurityException {
    return GrpcSslContexts.configure(SslContextBuilder.forServer(loadLocalhostKeyManagerFactory()))
        .build();
  }

  public static GoogleCredentials createTokenCredentials(String tokenValue) {
    return GoogleCredentials.create(
        new AccessToken(
            tokenValue, new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1))));
  }

  public static ServerInterceptor createAuthorizationCapturingInterceptor(
      AtomicReference<String> capturedAuthHeader) {
    return new ServerInterceptor() {
      @Override
      public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
          ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
        capturedAuthHeader.set(
            headers.get(Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER)));
        return next.startCall(call, headers);
      }
    };
  }

  /** Loopback HTTP CONNECT tunnel proxy for testing TLS and optional Basic proxy auth. */
  public static final class LoopbackConnectProxy implements AutoCloseable {
    private final ServerSocket serverSocket;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final AtomicInteger connectCount = new AtomicInteger(0);
    private final String expectedBasicAuthHeader;

    public LoopbackConnectProxy(String expectedUser, String expectedPassword) throws IOException {
      this.serverSocket = new ServerSocket(0, 16, InetAddress.getLoopbackAddress());
      this.expectedBasicAuthHeader =
          (expectedUser != null && expectedPassword != null)
              ? "Basic "
                  + Base64.getEncoder()
                      .encodeToString(
                          (expectedUser + ":" + expectedPassword).getBytes(StandardCharsets.UTF_8))
              : null;
      executor.submit(this::acceptLoop);
    }

    public int getPort() {
      return serverSocket.getLocalPort();
    }

    public int getConnectCount() {
      return connectCount.get();
    }

    private void acceptLoop() {
      while (!serverSocket.isClosed()) {
        try {
          Socket clientSocket = serverSocket.accept();
          executor.submit(() -> handleTunnel(clientSocket));
        } catch (IOException ignored) {
          break;
        }
      }
    }

    private void handleTunnel(Socket clientSocket) {
      try (Socket client = clientSocket) {
        BufferedReader reader =
            new BufferedReader(
                new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
        String requestLine = reader.readLine();
        if (requestLine == null || !requestLine.startsWith("CONNECT ")) {
          return;
        }
        String target = requestLine.split(" ")[1];
        String proxyAuthHeader = null;
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
          if (line.toLowerCase(Locale.ROOT).startsWith("proxy-authorization:")) {
            proxyAuthHeader = line.substring(line.indexOf(':') + 1).trim();
          }
        }
        OutputStream clientOut = client.getOutputStream();
        if (expectedBasicAuthHeader != null && !expectedBasicAuthHeader.equals(proxyAuthHeader)) {
          clientOut.write(
              ("HTTP/1.1 407 Proxy Authentication Required\r\n"
                      + "Proxy-Authenticate: Basic realm=\"test\"\r\n"
                      + "Content-Length: 0\r\n\r\n")
                  .getBytes(StandardCharsets.US_ASCII));
          clientOut.flush();
          return;
        }
        int colon = target.lastIndexOf(':');
        String targetHost = target.substring(0, colon);
        int targetPort = Integer.parseInt(target.substring(colon + 1));
        connectCount.incrementAndGet();

        try (Socket upstream = new Socket(targetHost, targetPort)) {
          clientOut.write(
              "HTTP/1.1 200 Connection Established\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
          clientOut.flush();
          Thread c2u = new Thread(() -> pipe(client, upstream));
          c2u.setDaemon(true);
          c2u.start();
          pipe(upstream, client);
          c2u.join(2000);
        }
      } catch (Exception ignored) {
        // Tunnel closed by client or test teardown.
      }
    }

    private static void pipe(Socket inSocket, Socket outSocket) {
      try {
        InputStream in = inSocket.getInputStream();
        OutputStream out = outSocket.getOutputStream();
        byte[] buf = new byte[8192];
        int read;
        while ((read = in.read(buf)) != -1) {
          out.write(buf, 0, read);
          out.flush();
        }
      } catch (IOException ignored) {
        // Expected on close.
      }
    }

    @Override
    public void close() throws IOException {
      serverSocket.close();
      executor.shutdownNow();
    }
  }

  /**
   * Advances {@code rs} via {@link ResultSet#next()} and asserts {@code COLUMN_NAME}, {@code
   * COLUMN_SIZE}, and {@code DECIMAL_DIGITS}.
   */
  public static void assertColumnMetadata(
      ResultSet rs, String expectedName, Integer expectedSize, Integer expectedDigits)
      throws SQLException {
    assertTrue(rs.next(), "Expected column row for " + expectedName);
    assertEquals(expectedName, rs.getString("COLUMN_NAME"));
    assertNullableIntColumn(rs, "COLUMN_SIZE", expectedName, expectedSize);
    assertNullableIntColumn(rs, "DECIMAL_DIGITS", expectedName, expectedDigits);
  }

  private static void assertNullableIntColumn(
      ResultSet rs, String columnLabel, String targetColumnName, Integer expected)
      throws SQLException {
    int actual = rs.getInt(columnLabel);
    if (expected == null) {
      assertEquals(0, actual, "Expected 0 for NULL " + columnLabel + " on " + targetColumnName);
      assertTrue(
          rs.wasNull(),
          "Expected wasNull() == true for " + columnLabel + " on " + targetColumnName);
    } else {
      assertEquals(expected, actual, "Unexpected " + columnLabel + " on " + targetColumnName);
      assertFalse(
          rs.wasNull(),
          "Expected wasNull() == false for " + columnLabel + " on " + targetColumnName);
    }
  }
}

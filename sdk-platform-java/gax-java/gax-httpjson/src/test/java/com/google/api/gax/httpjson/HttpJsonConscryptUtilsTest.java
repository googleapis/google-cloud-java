/*
 * Copyright 2026 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.google.api.gax.httpjson;

import static com.google.common.truth.Truth.assertThat;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.javanet.NetHttpTransport;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.Socket;
import java.net.URL;
import java.security.Provider;
import java.security.Security;
import java.security.cert.Certificate;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import org.conscrypt.Conscrypt;
import org.junit.jupiter.api.Test;

class HttpJsonConscryptUtilsTest {

  @Test
  void testGetConscryptProvider_doesNotThrow() {
    Provider provider = HttpJsonConscryptUtils.getConscryptProvider();
    if (provider != null) {
      assertThat(provider.getName()).isEqualTo("Conscrypt");
    }
  }

  @Test
  void testConfigureConscryptSecurityProvider() throws Exception {
    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    NetHttpTransport.Builder configured =
        HttpJsonConscryptUtils.configureConscryptSecurityProvider(builder);
    assertThat(configured).isSameInstanceAs(builder);

    Provider provider = HttpJsonConscryptUtils.getConscryptProvider();
    if (provider != null) {
      SSLSocketFactory captured = captureConfiguredSslSocketFactory();
      assertThat(captured).isNotNull();
      try (Socket socket = captured.createSocket()) {
        assertThat(socket).isInstanceOf(SSLSocket.class);
        assertThat(Conscrypt.isConscrypt((SSLSocket) socket)).isTrue();
      }
    }
  }

  @Test
  void testDefaultConscryptNamedGroups_containsExpectedGroups() {
    assertThat(HttpJsonConscryptUtils.DEFAULT_CONSCRYPT_NAMED_GROUPS)
        .asList()
        .containsExactly("X25519MLKEM768", "MLKEM1024", "X25519", "secp256r1", "secp384r1")
        .inOrder();
  }

  @Test
  void testShouldUseConscrypt_unsetFlagUsesAutoDetect() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "Conscrypt")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "BCJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "IBMJSSE2")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, null)).isFalse();
  }

  @Test
  void testShouldUseConscrypt_systemPropertyDisablesCaseInsensitively() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("true", null, "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("TRUE", null, "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("True", "false", "Conscrypt")).isFalse();
  }

  @Test
  void testShouldUseConscrypt_envVarDisablesWhenPropertyUnsetOrEmpty() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "true", "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "TRUE", "Conscrypt")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("", "true", "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "false", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "invalid", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "", "SunJSSE")).isTrue();
  }

  @Test
  void testShouldUseConscrypt_systemPropertyTakesPrecedenceOverEnvVar() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", "true", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("invalid", "true", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", "true", "BCJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", null, "BCJSSE")).isFalse();
  }

  @Test
  void testGetConscryptProvider_disabledBySystemProperty_returnsNullAndSkipsTransportConfig()
      throws Exception {
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    try {
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(captureConfiguredSslSocketFactory()).isNull();
    } finally {
      restoreProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previous);
    }
  }

  @Test
  void testGetConscryptProvider_skippedWhenCustomTlsProviderPreferred() throws Exception {
    Provider customProvider = createTestTlsProvider("TestFipsJSSE");
    Security.insertProviderAt(customProvider, 1);
    try {
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(captureConfiguredSslSocketFactory()).isNull();
    } finally {
      Security.removeProvider(customProvider.getName());
    }
  }

  @Test
  void testDisabledBySystemProperty_doesNotLoadConscryptClasses() throws Exception {
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    try {
      assertConscryptNotLoadedInIsolatedClassLoader();
    } finally {
      restoreProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previous);
    }
  }

  @Test
  void testCustomTlsProviderPreferred_doesNotLoadConscryptClasses() throws Exception {
    Provider customProvider = createTestTlsProvider("TestFipsJSSE");
    Security.insertProviderAt(customProvider, 1);
    try {
      assertConscryptNotLoadedInIsolatedClassLoader();
    } finally {
      Security.removeProvider(customProvider.getName());
    }
  }

  @Test
  void testShouldUseConscrypt_logsReasonAtFineLevel() {
    Logger logger = Logger.getLogger(HttpJsonConscryptUtils.class.getName());
    Level previousLevel = logger.getLevel();
    List<String> messages = new ArrayList<>();
    Handler handler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getLevel().equals(Level.FINE)) {
              String message = record.getMessage();
              if (record.getParameters() != null && record.getParameters().length > 0) {
                message = MessageFormat.format(message, record.getParameters());
              }
              messages.add(message);
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    logger.setLevel(Level.FINE);
    logger.addHandler(handler);
    try {
      HttpJsonConscryptUtils.shouldUseConscrypt("true", null, "SunJSSE");
      HttpJsonConscryptUtils.shouldUseConscrypt(null, "true", "SunJSSE");
      HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "BCJSSE");
      HttpJsonConscryptUtils.shouldUseConscrypt(null, null, null);
    } finally {
      logger.removeHandler(handler);
      logger.setLevel(previousLevel);
    }

    assertThat(messages).hasSize(4);
    assertThat(messages.get(0)).contains(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    assertThat(messages.get(1)).contains(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_ENV);
    assertThat(messages.get(2)).contains("BCJSSE");
    assertThat(messages.get(3)).contains("no preferred JVM TLS provider");
  }

  private static SSLSocketFactory captureConfiguredSslSocketFactory() throws IOException {
    CapturingHttpsURLConnection connection =
        new CapturingHttpsURLConnection(new URL("https://example.com"));
    NetHttpTransport transport =
        HttpJsonConscryptUtils.configureConscryptSecurityProvider(
                new NetHttpTransport.Builder().setConnectionFactory(url -> connection))
            .build();
    transport
        .createRequestFactory()
        .buildGetRequest(new GenericUrl("https://example.com"))
        .execute();
    return connection.configuredSslSocketFactory;
  }

  private static final class CapturingHttpsURLConnection extends HttpsURLConnection {
    SSLSocketFactory configuredSslSocketFactory;

    CapturingHttpsURLConnection(URL url) {
      super(url);
    }

    @Override
    public void setSSLSocketFactory(SSLSocketFactory sf) {
      this.configuredSslSocketFactory = sf;
    }

    @Override
    public int getResponseCode() {
      return 200;
    }

    @Override
    public Map<String, List<String>> getHeaderFields() {
      return Collections.emptyMap();
    }

    @Override
    public InputStream getInputStream() {
      return new ByteArrayInputStream(new byte[0]);
    }

    @Override
    public String getCipherSuite() {
      return "";
    }

    @Override
    public Certificate[] getLocalCertificates() {
      return null;
    }

    @Override
    public Certificate[] getServerCertificates() {
      return null;
    }

    @Override
    public void disconnect() {}

    @Override
    public boolean usingProxy() {
      return false;
    }

    @Override
    public void connect() {}
  }

  private static void assertConscryptNotLoadedInIsolatedClassLoader() throws Exception {
    ClassLoader loader =
        new ConscryptBlockingClassLoader(HttpJsonConscryptUtils.class.getClassLoader());
    Class<?> utilsClass = loader.loadClass(HttpJsonConscryptUtils.class.getName());
    Method getProvider = utilsClass.getMethod("getConscryptProvider");
    assertThat(getProvider.invoke(null)).isNull();

    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    Method configure =
        utilsClass.getMethod("configureConscryptSecurityProvider", NetHttpTransport.Builder.class);
    Object result = configure.invoke(null, builder);
    assertThat(result).isSameInstanceAs(builder);
    assertThat(builder.build()).isNotNull();
  }

  @SuppressWarnings("deprecation")
  private static Provider createTestTlsProvider(String name) {
    return new Provider(name, 1.0, "Test TLS provider") {
      {
        put("SSLContext.TLS", "com.example.UnusedSslContextSpi");
      }
    };
  }

  private static void restoreProperty(String key, String previousValue) {
    if (previousValue == null) {
      System.clearProperty(key);
    } else {
      System.setProperty(key, previousValue);
    }
  }

  private static final class ConscryptBlockingClassLoader extends ClassLoader {
    ConscryptBlockingClassLoader(ClassLoader parent) {
      super(parent);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
      if (name.startsWith("org.conscrypt.")) {
        throw new AssertionError("Unexpected load of Conscrypt class: " + name);
      }
      if (name.equals(HttpJsonConscryptUtils.class.getName())
          || name.startsWith(HttpJsonConscryptUtils.class.getName() + "$")) {
        Class<?> loaded = findLoadedClass(name);
        if (loaded == null) {
          loaded = defineFromParentResource(name);
        }
        if (resolve) {
          resolveClass(loaded);
        }
        return loaded;
      }
      return super.loadClass(name, resolve);
    }

    private Class<?> defineFromParentResource(String name) throws ClassNotFoundException {
      String resource = name.replace('.', '/') + ".class";
      try (InputStream in = getParent().getResourceAsStream(resource)) {
        if (in == null) {
          throw new ClassNotFoundException(name);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
          out.write(buffer, 0, bytesRead);
        }
        byte[] bytes = out.toByteArray();
        return defineClass(name, bytes, 0, bytes.length);
      } catch (IOException e) {
        throw new ClassNotFoundException(name, e);
      }
    }
  }
}

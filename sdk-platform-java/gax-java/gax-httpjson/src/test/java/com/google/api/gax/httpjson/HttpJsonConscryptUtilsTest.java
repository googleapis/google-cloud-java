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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.common.io.ByteStreams;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.Socket;
import java.security.Provider;
import java.security.Security;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import org.conscrypt.Conscrypt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpJsonConscryptUtilsTest {

  private static final String TEST_TLS_PROVIDER_NAME = "TestCustomJSSE";

  private String previousDisableProperty;

  @BeforeEach
  void setUp() {
    previousDisableProperty = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
  }

  @AfterEach
  void tearDown() {
    if (previousDisableProperty == null) {
      System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    } else {
      System.setProperty(
          HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previousDisableProperty);
    }
    Security.removeProvider(TEST_TLS_PROVIDER_NAME);
  }

  @Test
  void testGetConscryptProvider_doesNotThrow() {
    Provider provider = HttpJsonConscryptUtils.getConscryptProvider();
    if (provider != null) {
      assertThat(provider.getName()).isEqualTo("Conscrypt");
    }
  }

  @Test
  void testConfigureConscryptSecurityProvider_returnsSameBuilder() {
    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    NetHttpTransport.Builder configured =
        HttpJsonConscryptUtils.configureConscryptSecurityProvider(builder);
    assertThat(configured).isSameInstanceAs(builder);
  }

  @Test
  void testConfigureConscryptSecurityProvider_usesConscryptWhenAvailable() throws Exception {
    if (HttpJsonConscryptUtils.getConscryptProvider() == null) {
      return;
    }
    SSLSocketFactory captured = captureConfiguredSslSocketFactory();
    assertThat(captured).isNotNull();
    try (Socket socket = captured.createSocket()) {
      assertThat(socket).isInstanceOf(SSLSocket.class);
      assertThat(Conscrypt.isConscrypt((SSLSocket) socket)).isTrue();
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
  void testShouldUseConscrypt_allowsSunJsseWhenUnset() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "SunJSSE")).isTrue();
  }

  @Test
  void testShouldUseConscrypt_allowsConscryptWhenUnset() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "Conscrypt")).isTrue();
  }

  @Test
  void testShouldUseConscrypt_skipsNonDefaultTlsProvider() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "BCJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, "IBMJSSE2")).isFalse();
  }

  @Test
  void testShouldUseConscrypt_skipsWhenNoTlsProviderFound() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, null, null)).isFalse();
  }

  @Test
  void testShouldUseConscrypt_disabledBySystemProperty() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("true", null, "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("TRUE", "false", "Conscrypt")).isFalse();
  }

  @Test
  void testShouldUseConscrypt_disabledByEnvVarWhenPropertyUnsetOrEmpty() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "true", "SunJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("", "TRUE", "Conscrypt")).isFalse();
  }

  @Test
  void testShouldUseConscrypt_ignoresNonTrueEnvVarValues() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "false", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "invalid", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt(null, "", "SunJSSE")).isTrue();
  }

  @Test
  void testShouldUseConscrypt_systemPropertyOverridesEnvVar() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", "true", "SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("invalid", "true", "SunJSSE")).isTrue();
  }

  @Test
  void testShouldUseConscrypt_falseSystemPropertyStillRespectsAutoDetect() {
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", null, "BCJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.shouldUseConscrypt("false", "true", "BCJSSE")).isFalse();
  }

  @Test
  void testGetConscryptProvider_disabledBySystemProperty_returnsNull() {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
  }

  @Test
  void testConfigureConscryptSecurityProvider_disabledBySystemProperty_skipsConscrypt()
      throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    assertThat(captureConfiguredSslSocketFactory()).isNull();
  }

  @Test
  void testGetConscryptProvider_customTlsProviderPreferred_returnsNull() {
    Security.insertProviderAt(createTestTlsProvider(), 1);
    assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
  }

  @Test
  void testConfigureConscryptSecurityProvider_customTlsProviderPreferred_skipsConscrypt()
      throws Exception {
    Security.insertProviderAt(createTestTlsProvider(), 1);
    assertThat(captureConfiguredSslSocketFactory()).isNull();
  }

  @Test
  void testGetConscryptProvider_disabledBySystemProperty_doesNotLoadConscrypt() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    ClassLoader loader =
        new ConscryptBlockingClassLoader(HttpJsonConscryptUtils.class.getClassLoader());
    Class<?> utilsClass = loader.loadClass(HttpJsonConscryptUtils.class.getName());
    Method getProvider = utilsClass.getMethod("getConscryptProvider");
    assertThat(getProvider.invoke(null)).isNull();
  }

  private static SSLSocketFactory captureConfiguredSslSocketFactory() throws IOException {
    AtomicReference<SSLSocketFactory> captured = new AtomicReference<>();
    HttpsURLConnection connection = mock(HttpsURLConnection.class);
    doAnswer(
            invocation -> {
              captured.set(invocation.getArgument(0));
              return null;
            })
        .when(connection)
        .setSSLSocketFactory(any(SSLSocketFactory.class));
    when(connection.getResponseCode()).thenReturn(200);
    when(connection.getHeaderFields()).thenReturn(Collections.emptyMap());

    NetHttpTransport transport =
        HttpJsonConscryptUtils.configureConscryptSecurityProvider(
                new NetHttpTransport.Builder().setConnectionFactory(url -> connection))
            .build();
    transport
        .createRequestFactory()
        .buildGetRequest(new GenericUrl("https://example.com"))
        .execute();
    return captured.get();
  }

  @SuppressWarnings("deprecation")
  private static Provider createTestTlsProvider() {
    return new Provider(TEST_TLS_PROVIDER_NAME, 1.0, "Test TLS provider") {
      {
        put("SSLContext.TLS", "com.example.UnusedSslContextSpi");
      }
    };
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
          loaded = defineFromParent(name);
        }
        if (resolve) {
          resolveClass(loaded);
        }
        return loaded;
      }
      return super.loadClass(name, resolve);
    }

    private Class<?> defineFromParent(String name) throws ClassNotFoundException {
      String resource = name.replace('.', '/') + ".class";
      try (InputStream in = getParent().getResourceAsStream(resource)) {
        if (in == null) {
          throw new ClassNotFoundException(name);
        }
        byte[] bytes = ByteStreams.toByteArray(in);
        return defineClass(name, bytes, 0, bytes.length);
      } catch (IOException e) {
        throw new ClassNotFoundException(name, e);
      }
    }
  }
}

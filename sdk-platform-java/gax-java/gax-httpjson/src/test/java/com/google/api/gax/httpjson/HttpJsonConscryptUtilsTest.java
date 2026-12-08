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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import org.conscrypt.Conscrypt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

@ResourceLock(Resources.SYSTEM_PROPERTIES)
class HttpJsonConscryptUtilsTest {

  private String previousDisableProperty;

  @BeforeEach
  void setUp() {
    previousDisableProperty = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
  }

  @AfterEach
  void tearDown() {
    if (previousDisableProperty == null) {
      System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    } else {
      System.setProperty(
          HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previousDisableProperty);
    }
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

  /**
   * Condition method for {@link EnabledIf} on tests that require the Conscrypt native library. Uses
   * {@code EnabledIf} instead of JUnit {@code Assumptions} to avoid a dependency on {@code
   * org.opentest4j}, which is not on the Bazel test classpath.
   */
  static boolean isConscryptAvailable() {
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    try {
      System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
      return HttpJsonConscryptUtils.getConscryptProvider() != null;
    } finally {
      if (previous == null) {
        System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
      } else {
        System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previous);
      }
    }
  }

  @Test
  @EnabledIf(
      value = "isConscryptAvailable",
      disabledReason = "Conscrypt native library is unavailable in this environment")
  void testConfigureConscryptSecurityProvider_usesConscryptWhenAvailable() throws Exception {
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
  void testIsDisabledBySystemProperty_trueValues() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      for (String value : new String[] {"true", "TRUE", " true ", "true\n"}) {
        System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, value);
        assertThat(HttpJsonConscryptUtils.isDisabledBySystemProperty()).isTrue();
      }
      assertThat(handler.messagesAt(Level.FINE)).hasSize(4);
      assertThat(handler.messagesAt(Level.FINE).get(0))
          .contains(
              "Conscrypt disabled via system property "
                  + HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    } finally {
      detachLogHandler(handler);
    }
  }

  @Test
  void testIsDisabledBySystemProperty_falseOrUnsetValues() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
      assertThat(HttpJsonConscryptUtils.isDisabledBySystemProperty()).isFalse();
      for (String value : new String[] {"", "   ", "false", " FALSE "}) {
        System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, value);
        assertThat(HttpJsonConscryptUtils.isDisabledBySystemProperty()).isFalse();
      }
      assertThat(handler.messagesAt(Level.FINE)).isEmpty();
      assertThat(handler.messagesAt(Level.WARNING)).isEmpty();
    } finally {
      detachLogHandler(handler);
    }
  }

  @Test
  void testIsDisabledBySystemProperty_ignoresUnrecognizedValuesAndLogsFine() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      for (String value : new String[] {"1", "yes", "invalid"}) {
        System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, value);
        assertThat(HttpJsonConscryptUtils.isDisabledBySystemProperty()).isFalse();
      }
      assertThat(handler.messagesAt(Level.WARNING)).isEmpty();
      assertThat(handler.messagesAt(Level.FINE)).hasSize(3);
      assertThat(handler.messagesAt(Level.FINE).get(0))
          .contains("Ignoring unrecognized boolean value");
    } finally {
      detachLogHandler(handler);
    }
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
  void testDisabledBySystemProperty_doesNotLoadConscrypt() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    ClassLoader loader =
        new ConscryptBlockingClassLoader(HttpJsonConscryptUtils.class.getClassLoader());
    Class<?> utilsClass = loader.loadClass(HttpJsonConscryptUtils.class.getName());
    Method getProvider = utilsClass.getDeclaredMethod("getConscryptProvider");
    getProvider.setAccessible(true);
    assertThat(getProvider.invoke(null)).isNull();

    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    Method configure =
        utilsClass.getMethod("configureConscryptSecurityProvider", NetHttpTransport.Builder.class);
    assertThat(configure.invoke(null, builder)).isSameInstanceAs(builder);
    assertThat(builder.build()).isNotNull();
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

  private static CapturingLogHandler attachLogHandler(Level level) {
    Logger logger = Logger.getLogger(HttpJsonConscryptUtils.class.getName());
    CapturingLogHandler handler = new CapturingLogHandler(logger.getLevel());
    handler.setLevel(level);
    logger.setLevel(level);
    logger.addHandler(handler);
    return handler;
  }

  private static void detachLogHandler(CapturingLogHandler handler) {
    Logger logger = Logger.getLogger(HttpJsonConscryptUtils.class.getName());
    logger.removeHandler(handler);
    logger.setLevel(handler.previousLevel);
  }

  private static final class CapturingLogHandler extends Handler {
    private final Level previousLevel;
    private final List<LogRecord> records = new ArrayList<>();

    CapturingLogHandler(Level previousLevel) {
      this.previousLevel = previousLevel;
    }

    @Override
    public void publish(LogRecord record) {
      records.add(record);
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}

    List<String> messagesAt(Level level) {
      List<String> messages = new ArrayList<>();
      for (LogRecord record : records) {
        if (level.equals(record.getLevel())) {
          messages.add(record.getMessage());
        }
      }
      return messages;
    }
  }

  /**
   * Child-first classloader that defines fresh copies of {@link HttpJsonConscryptUtils} and its
   * nested holder class while failing with {@link AssertionError} if any {@code org.conscrypt.*}
   * class is requested.
   */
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

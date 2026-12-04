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
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.Provider;
import java.security.Security;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.ManagerFactoryParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactorySpi;
import org.conscrypt.Conscrypt;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/**
 * Unit tests for {@link HttpJsonConscryptUtils}.
 *
 * <p>Locked on system properties and JCA security providers because tests mutate JVM-global
 * configuration ({@link System#setProperty}, {@link Security#setProperty}, and {@link
 * Security#insertProviderAt}).
 */
@ResourceLock(Resources.SYSTEM_PROPERTIES)
@ResourceLock("java.security.providers")
class HttpJsonConscryptUtilsTest {

  private static final String TEST_TLS_PROVIDER_NAME = "TestCustomJSSE";
  private static final String TRUST_MANAGER_ALGORITHM_PROPERTY =
      "ssl.TrustManagerFactory.algorithm";

  private String previousDisableProperty;
  private String previousSslSocketFactoryProvider;
  private String previousTrustManagerAlgorithm;

  @BeforeEach
  void setUp() {
    previousDisableProperty = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    previousSslSocketFactoryProvider =
        Security.getProperty(HttpJsonConscryptUtils.SSL_SOCKET_FACTORY_PROVIDER_PROPERTY);
    previousTrustManagerAlgorithm = Security.getProperty(TRUST_MANAGER_ALGORITHM_PROPERTY);
    System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    // Security.setProperty rejects null, so clear ssl.SocketFactory.provider with an empty string.
    Security.setProperty(HttpJsonConscryptUtils.SSL_SOCKET_FACTORY_PROVIDER_PROPERTY, "");
    HttpJsonConscryptUtils.resetLogStateForTesting();
  }

  @AfterEach
  void tearDown() {
    if (previousDisableProperty == null) {
      System.clearProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    } else {
      System.setProperty(
          HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previousDisableProperty);
    }
    Security.setProperty(
        HttpJsonConscryptUtils.SSL_SOCKET_FACTORY_PROVIDER_PROPERTY,
        previousSslSocketFactoryProvider == null ? "" : previousSslSocketFactoryProvider);
    // Only restore ssl.TrustManagerFactory.algorithm when it had a prior non-null value. Setting it
    // to "" breaks TrustManagerFactory.getDefaultAlgorithm(), which only falls back to "SunX509" on
    // null.
    if (previousTrustManagerAlgorithm != null) {
      Security.setProperty(TRUST_MANAGER_ALGORITHM_PROPERTY, previousTrustManagerAlgorithm);
    }
    Security.removeProvider(TEST_TLS_PROVIDER_NAME);
    HttpJsonConscryptUtils.resetLogStateForTesting();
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
   * Condition method for {@link EnabledIf} on tests that require the Conscrypt native library.
   *
   * <p>Used instead of JUnit's {@code Assumptions} to avoid a compile dependency on {@code
   * org.opentest4j}, which is not on the Bazel test classpath. Temporarily sets the disable
   * property to {@code "false"} so the check still succeeds if the host sets {@code
   * GOOGLE_SDK_JAVA_DISABLE_CONSCRYPT=true}.
   */
  static boolean isConscryptAvailable() {
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    try {
      System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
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
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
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
  void testIsDefaultOrConscryptTlsProvider_allowsSunJsseAndConscrypt() {
    assertThat(HttpJsonConscryptUtils.isDefaultOrConscryptTlsProvider("SunJSSE")).isTrue();
    assertThat(HttpJsonConscryptUtils.isDefaultOrConscryptTlsProvider("Conscrypt")).isTrue();
  }

  @Test
  void testIsDefaultOrConscryptTlsProvider_skipsNonDefaultOrMissingProvider() {
    assertThat(HttpJsonConscryptUtils.isDefaultOrConscryptTlsProvider("BCJSSE")).isFalse();
    assertThat(HttpJsonConscryptUtils.isDefaultOrConscryptTlsProvider("IBMJSSE2")).isFalse();
    assertThat(HttpJsonConscryptUtils.isDefaultOrConscryptTlsProvider(null)).isFalse();
  }

  @Test
  void testIsDisabledByConfig_disabledBySystemProperty() {
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("true", null)).isTrue();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("TRUE", "false")).isTrue();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig(" true ", null)).isTrue();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("true\n", null)).isTrue();
  }

  @Test
  void testIsDisabledByConfig_disabledByEnvVarWhenPropertyUnsetOrBlank() {
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "true")).isTrue();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("", "TRUE")).isTrue();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("   ", "true ")).isTrue();
  }

  @Test
  void testIsDisabledByConfig_falseSystemPropertyOverridesEnvVar() {
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig("false", "true")).isFalse();
    assertThat(HttpJsonConscryptUtils.isDisabledByConfig(" FALSE ", "true")).isFalse();
  }

  @Test
  void testIsDisabledByConfig_ignoresUnrecognizedValuesAndLogsWarning() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "false")).isFalse();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "")).isFalse();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "   ")).isFalse();
      assertThat(handler.warnings()).isEmpty();

      assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "1")).isFalse();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig(null, "yes")).isFalse();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig("invalid", null)).isFalse();
      assertThat(handler.warnings()).hasSize(3);
    } finally {
      detachLogHandler(handler);
    }
  }

  @Test
  void testIsDisabledByConfig_unrecognizedSystemPropertyDoesNotOverrideEnvVar() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig("invalid", "true")).isTrue();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig("1", "true")).isTrue();
      assertThat(HttpJsonConscryptUtils.isDisabledByConfig("yes", "true")).isTrue();
      assertThat(handler.warnings()).hasSize(3);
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
  void testGetConscryptProvider_customTlsProviderPreferred_returnsNull() {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Security.insertProviderAt(new TestTlsProvider(), 1);
    assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
  }

  @Test
  void testConfigureConscryptSecurityProvider_customTlsProviderPreferred_skipsConscrypt()
      throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Security.insertProviderAt(new TestTlsProvider(), 1);
    assertThat(captureConfiguredSslSocketFactory()).isNull();
  }

  @Test
  void testGetConscryptProvider_deduplicatesSkipLogsUntilReasonChanges() {
    CapturingLogHandler handler = attachLogHandler(Level.FINE);
    try {
      System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(handler.fineMessages()).hasSize(1);
      assertThat(handler.fineMessages().get(0))
          .contains(
              "Conscrypt disabled via system property "
                  + HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);

      System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
      Security.insertProviderAt(new TestTlsProvider(), 1);
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
      assertThat(handler.fineMessages()).hasSize(2);
      assertThat(handler.fineMessages().get(1)).contains(TEST_TLS_PROVIDER_NAME);
    } finally {
      detachLogHandler(handler);
    }
  }

  @Test
  void testDisabledBySystemProperty_doesNotLoadConscrypt() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
    assertConscryptNotLoadedInIsolatedClassLoader();
  }

  @Test
  void testCustomTlsProviderPreferred_doesNotLoadConscrypt() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Security.insertProviderAt(new TestTlsProvider(), 1);
    assertConscryptNotLoadedInIsolatedClassLoader();
  }

  @Test
  void testHasCustomSslSocketFactoryProvider() {
    assertThat(HttpJsonConscryptUtils.hasCustomSslSocketFactoryProvider(null)).isFalse();
    assertThat(HttpJsonConscryptUtils.hasCustomSslSocketFactoryProvider("")).isFalse();
    assertThat(HttpJsonConscryptUtils.hasCustomSslSocketFactoryProvider("   ")).isFalse();
    assertThat(
            HttpJsonConscryptUtils.hasCustomSslSocketFactoryProvider(
                "com.example.CustomSslSocketFactory"))
        .isTrue();
    assertThat(
            HttpJsonConscryptUtils.hasCustomSslSocketFactoryProvider(
                " com.example.CustomSslSocketFactory "))
        .isTrue();
  }

  @Test
  void testCustomSslSocketFactoryProvider_skipsAndDoesNotLoadConscrypt() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Security.setProperty(
        HttpJsonConscryptUtils.SSL_SOCKET_FACTORY_PROVIDER_PROPERTY,
        "com.example.CustomSslSocketFactory");
    assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
    assertThat(captureConfiguredSslSocketFactory()).isNull();
    assertConscryptNotLoadedInIsolatedClassLoader();
  }

  @Test
  void testSupportsDefaultTrustManagerAlgorithm() {
    Provider pkixOnlyProvider = new PkixOnlyProvider();
    assertThat(
            HttpJsonConscryptUtils.supportsDefaultTrustManagerAlgorithm(pkixOnlyProvider, "PKIX"))
        .isTrue();
    assertThat(
            HttpJsonConscryptUtils.supportsDefaultTrustManagerAlgorithm(pkixOnlyProvider, "X509"))
        .isTrue();
    assertThat(
            HttpJsonConscryptUtils.supportsDefaultTrustManagerAlgorithm(
                pkixOnlyProvider, "SunX509"))
        .isFalse();
    assertThat(
            HttpJsonConscryptUtils.supportsDefaultTrustManagerAlgorithm(
                pkixOnlyProvider, "CustomTMF"))
        .isFalse();
    assertThat(HttpJsonConscryptUtils.supportsDefaultTrustManagerAlgorithm(pkixOnlyProvider, null))
        .isFalse();
  }

  @Test
  void testGetConscryptProvider_unsupportedTrustManagerAlgorithm_returnsNull() throws Exception {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Security.setProperty(TRUST_MANAGER_ALGORITHM_PROPERTY, "SunX509");
    assertThat(HttpJsonConscryptUtils.getConscryptProvider()).isNull();
    assertThat(captureConfiguredSslSocketFactory()).isNull();
  }

  @Test
  void testCanInitializeDefaultTrustManagerFactory_whenInitFails_returnsFalse() {
    assertThat(
            HttpJsonConscryptUtils.canInitializeDefaultTrustManagerFactory(
                new FailingTrustManagerProvider()))
        .isFalse();
  }

  @Test
  @EnabledIf(
      value = "isConscryptAvailable",
      disabledReason = "Conscrypt native library is unavailable in this environment")
  void testCanInitializeDefaultTrustManagerFactory_withConscrypt_returnsTrue() {
    System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
    Provider provider = HttpJsonConscryptUtils.getConscryptProvider();
    assertThat(provider).isNotNull();
    assertThat(HttpJsonConscryptUtils.canInitializeDefaultTrustManagerFactory(provider)).isTrue();
  }

  /**
   * Reloads {@link HttpJsonConscryptUtils} in a fresh child-first {@link
   * ConscryptBlockingClassLoader} and invokes both entry points to prove that skip paths return
   * without touching {@code org.conscrypt.*} or loading Conscrypt's native library.
   */
  private static void assertConscryptNotLoadedInIsolatedClassLoader() throws Exception {
    ClassLoader loader =
        new ConscryptBlockingClassLoader(HttpJsonConscryptUtils.class.getClassLoader());
    Class<?> utilsClass = loader.loadClass(HttpJsonConscryptUtils.class.getName());
    Method getProvider = utilsClass.getMethod("getConscryptProvider");
    assertThat(getProvider.invoke(null)).isNull();

    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    Method configure =
        utilsClass.getMethod("configureConscryptSecurityProvider", NetHttpTransport.Builder.class);
    assertThat(configure.invoke(null, builder)).isSameInstanceAs(builder);
    assertThat(builder.build()).isNotNull();
  }

  /**
   * Builds a {@link NetHttpTransport} configured by {@link HttpJsonConscryptUtils} against a mocked
   * {@link HttpsURLConnection} and returns the {@link SSLSocketFactory} applied to the connection,
   * or {@code null} if Conscrypt was skipped and TLS was left to {@link HttpsURLConnection}'s
   * default factory.
   */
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

    List<String> fineMessages() {
      List<String> messages = new ArrayList<>();
      for (LogRecord record : records) {
        if (Level.FINE.equals(record.getLevel())) {
          messages.add(record.getMessage());
        }
      }
      return messages;
    }

    List<String> warnings() {
      List<String> messages = new ArrayList<>();
      for (LogRecord record : records) {
        if (Level.WARNING.equals(record.getLevel())) {
          messages.add(record.getMessage());
        }
      }
      return messages;
    }
  }

  /** Stub JCA provider simulating a custom highest-priority TLS provider such as BCJSSE. */
  private static final class TestTlsProvider extends Provider {
    @SuppressWarnings("deprecation")
    TestTlsProvider() {
      super(TEST_TLS_PROVIDER_NAME, 1.0, "Test TLS provider");
      put("SSLContext.TLS", "com.example.UnusedSslContextSpi");
    }
  }

  /**
   * Stub JCA provider mirroring Conscrypt's {@code TrustManagerFactory} registrations ({@code PKIX}
   * with alias {@code X509}, without {@code SunX509}).
   */
  private static final class PkixOnlyProvider extends Provider {
    @SuppressWarnings("deprecation")
    PkixOnlyProvider() {
      super("PkixOnlyTestProvider", 1.0, "Test provider supporting PKIX/X509 TrustManagerFactory");
      put("TrustManagerFactory.PKIX", "com.example.UnusedTrustManagerFactorySpi");
      put("Alg.Alias.TrustManagerFactory.X509", "PKIX");
    }
  }

  /**
   * Stub JCA provider whose {@code PKIX} {@link javax.net.ssl.TrustManagerFactory} fails {@code
   * init((KeyStore) null)}, simulating environments with a read-only default {@link KeyStore} type.
   */
  private static final class FailingTrustManagerProvider extends Provider {
    @SuppressWarnings("deprecation")
    FailingTrustManagerProvider() {
      super("FailingTmfTestProvider", 1.0, "Test provider whose TrustManagerFactory fails init");
      putService(
          new Service(
              this,
              "TrustManagerFactory",
              "PKIX",
              FailingTrustManagerFactorySpi.class.getName(),
              null,
              null) {
            @Override
            public Object newInstance(Object constructorParameter) {
              return new FailingTrustManagerFactorySpi();
            }
          });
    }
  }

  private static final class FailingTrustManagerFactorySpi extends TrustManagerFactorySpi {
    @Override
    protected void engineInit(KeyStore ks) throws KeyStoreException {
      throw new KeyStoreException("Simulated read-only default KeyStore failure");
    }

    @Override
    protected void engineInit(ManagerFactoryParameters spec) {}

    @Override
    protected TrustManager[] engineGetTrustManagers() {
      return new TrustManager[0];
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

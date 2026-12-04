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

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.core.InternalApi;
import com.google.common.annotations.VisibleForTesting;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.Provider;
import java.security.Security;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.net.ssl.TrustManagerFactory;
import org.conscrypt.Conscrypt;

/** Utility class for creating and configuring {@link NetHttpTransport} instances. */
@InternalApi
public class HttpJsonConscryptUtils {

  private static final Logger LOG = Logger.getLogger(HttpJsonConscryptUtils.class.getName());

  static final String DISABLE_CONSCRYPT_PROPERTY = "com.google.api.gax.httpjson.disableConscrypt";
  static final String DISABLE_CONSCRYPT_ENV = "GOOGLE_SDK_JAVA_DISABLE_CONSCRYPT";
  static final String SSL_SOCKET_FACTORY_PROVIDER_PROPERTY = "ssl.SocketFactory.provider";
  private static final String SUN_JSSE_PROVIDER_NAME = "SunJSSE";
  private static final String CONSCRYPT_PROVIDER_NAME = "Conscrypt";

  private static volatile String lastSkipLogMessage;
  private static volatile String lastWarningLogMessage;

  /**
   * Default TLS 1.3 named groups configured when Conscrypt security provider is present, organized
   * in client preference order:
   *
   * <ol>
   *   <li><b>Standard ML-KEM algorithms</b>: Prioritized first for quantum resistance.
   *   <li><b>Classical curves</b>: Fallback for endpoints without PQC support.
   * </ol>
   *
   * <p>In TLS 1.3, the client offers key exchange groups via the {@code supported_groups}
   * ClientHello extension in preference order. The server selects the first group it supports.
   *
   * <p>For details on Conscrypt's supported TLS algorithms, see <a
   * href="https://github.com/google/conscrypt/blob/2.6.2/CAPABILITIES.md">Conscrypt
   * CAPABILITIES.md</a>.
   */
  static final String[] DEFAULT_CONSCRYPT_NAMED_GROUPS =
      new String[] {"X25519MLKEM768", "MLKEM1024", "X25519", "secp256r1", "secp384r1"};

  /**
   * Lazy initialization holder for Conscrypt {@link Provider}.
   *
   * <p>Caches the Conscrypt {@link Provider} instance (or {@code null} if initialization fails) to
   * avoid repeated expensive JNI initialization operations on every transport creation.
   *
   * <p>Returns {@code null} on failure so that transport creation can fall back to default JDK TLS,
   * ensuring that setting Conscrypt as the default security provider does not cause breaking
   * failures for customers running on environments where Conscrypt is unsupported or unavailable.
   */
  private static class ConscryptProviderHolder {
    private static final Provider INSTANCE = createProvider();

    private static Provider createProvider() {
      Provider provider;
      try {
        provider = Conscrypt.newProvider();
      } catch (SecurityException | LinkageError t) {
        LOG.log(
            Level.FINE,
            "Conscrypt native library unavailable. Falling back to default JDK TLS.",
            t);
        return null;
      }
      if (!canInitializeDefaultTrustManagerFactory(provider)) {
        return null;
      }
      return provider;
    }
  }

  /**
   * Configures the given {@link NetHttpTransport.Builder} with Conscrypt as the security provider
   * by default when Conscrypt is enabled and available. Skips Conscrypt and leaves the builder
   * unchanged if disabled via {@code -Dcom.google.api.gax.httpjson.disableConscrypt=true} or {@code
   * GOOGLE_SDK_JAVA_DISABLE_CONSCRYPT=true}, if {@code ssl.SocketFactory.provider} is configured,
   * if the JVM's preferred TLS provider is neither {@code SunJSSE} nor {@code Conscrypt}, if the
   * JVM's default {@link TrustManagerFactory} is incompatible with Conscrypt, or if Conscrypt is
   * unavailable.
   *
   * @param builder the {@link NetHttpTransport.Builder} to configure
   * @return the configured {@link NetHttpTransport.Builder}
   */
  public static NetHttpTransport.Builder configureConscryptSecurityProvider(
      NetHttpTransport.Builder builder) {
    return configureConscryptSecurityProvider(builder, getConscryptProvider());
  }

  static NetHttpTransport.Builder configureConscryptSecurityProvider(
      NetHttpTransport.Builder builder, Provider conscryptProvider) {
    if (conscryptProvider == null) {
      return builder;
    }
    return builder
        .setSecurityProvider(conscryptProvider)
        .setSslSocketConfigurator(
            socket -> {
              if (!Conscrypt.isConscrypt(socket)) {
                return;
              }
              try {
                Conscrypt.setNamedGroups(socket, DEFAULT_CONSCRYPT_NAMED_GROUPS);
              } catch (Exception e) {
                // Native JNI linkage errors (e.g. UnsatisfiedLinkError) are caught during
                // ConscryptProviderHolder initialization. Catching Exception here safely
                // intercepts runtime socket configuration errors (e.g. unsupported groups or
                // closed socket) without swallowing JVM errors like OutOfMemoryError.
                LOG.log(
                    Level.FINE,
                    "Failed to set PQC named groups on Conscrypt socket. Falling back to Conscrypt"
                        + " default TLS groups.",
                    e);
              }
            });
  }

  /**
   * Returns the Conscrypt {@link Provider} instance, or {@code null} if Conscrypt is disabled,
   * skipped because a custom JVM TLS provider or socket factory is configured, incompatible with
   * the JVM's default {@link TrustManagerFactory}, or unavailable.
   *
   * @return the Conscrypt provider or {@code null}
   */
  public static Provider getConscryptProvider() {
    if (isDisabledByConfig()
        || hasCustomSslSocketFactoryProvider(
            getSecurityProperty(SSL_SOCKET_FACTORY_PROVIDER_PROPERTY))
        || !isDefaultOrConscryptTlsProvider(getPreferredTlsProviderName())) {
      return null;
    }
    Provider conscryptProvider = ConscryptProviderHolder.INSTANCE;
    if (conscryptProvider == null
        || !supportsDefaultTrustManagerAlgorithm(
            conscryptProvider, TrustManagerFactory.getDefaultAlgorithm())) {
      return null;
    }
    lastSkipLogMessage = null;
    return conscryptProvider;
  }

  private static boolean isDisabledByConfig() {
    return isDisabledByConfig(
        getSystemProperty(DISABLE_CONSCRYPT_PROPERTY), () -> getEnv(DISABLE_CONSCRYPT_ENV));
  }

  @VisibleForTesting
  static boolean isDisabledByConfig(String disableProperty, String disableEnv) {
    return isDisabledByConfig(disableProperty, () -> disableEnv);
  }

  private static boolean isDisabledByConfig(
      String disableProperty, Supplier<String> disableEnvSupplier) {
    Boolean propertyValue =
        parseBooleanFlag(disableProperty, "system property", DISABLE_CONSCRYPT_PROPERTY);
    if (propertyValue != null) {
      if (propertyValue) {
        logSkipOnce(
            "Conscrypt disabled via system property "
                + DISABLE_CONSCRYPT_PROPERTY
                + ". Using JVM default TLS provider.");
      }
      return propertyValue;
    }

    Boolean envValue =
        parseBooleanFlag(disableEnvSupplier.get(), "environment variable", DISABLE_CONSCRYPT_ENV);
    if (Boolean.TRUE.equals(envValue)) {
      logSkipOnce(
          "Conscrypt disabled via environment variable "
              + DISABLE_CONSCRYPT_ENV
              + ". Using JVM default TLS provider.");
      return true;
    }
    return false;
  }

  private static Boolean parseBooleanFlag(String rawValue, String sourceKind, String name) {
    if (rawValue == null) {
      return null;
    }
    String trimmed = rawValue.trim();
    if (trimmed.isEmpty()) {
      return null;
    }
    if ("true".equalsIgnoreCase(trimmed)) {
      return Boolean.TRUE;
    }
    if ("false".equalsIgnoreCase(trimmed)) {
      return Boolean.FALSE;
    }
    logWarningOnce(
        "Ignoring unrecognized boolean value \""
            + rawValue
            + "\" for "
            + sourceKind
            + " "
            + name
            + ". Expected \"true\" or \"false\".");
    return null;
  }

  @VisibleForTesting
  static boolean hasCustomSslSocketFactoryProvider(String sslSocketFactoryProvider) {
    if (sslSocketFactoryProvider == null || sslSocketFactoryProvider.trim().isEmpty()) {
      return false;
    }
    logSkipOnce(
        "Skipping Conscrypt because security property "
            + SSL_SOCKET_FACTORY_PROVIDER_PROPERTY
            + " is set to "
            + sslSocketFactoryProvider.trim()
            + ".");
    return true;
  }

  @VisibleForTesting
  static boolean isDefaultOrConscryptTlsProvider(String preferredTlsProvider) {
    if (SUN_JSSE_PROVIDER_NAME.equals(preferredTlsProvider)
        || CONSCRYPT_PROVIDER_NAME.equals(preferredTlsProvider)) {
      return true;
    }
    if (preferredTlsProvider == null) {
      logSkipOnce("Skipping Conscrypt because no preferred JVM TLS provider was found.");
    } else {
      logSkipOnce(
          "Skipping Conscrypt because preferred JVM TLS provider is " + preferredTlsProvider + ".");
    }
    return false;
  }

  @VisibleForTesting
  static boolean supportsDefaultTrustManagerAlgorithm(Provider provider, String defaultAlgorithm) {
    if (defaultAlgorithm != null
        && provider.getService("TrustManagerFactory", defaultAlgorithm) != null) {
      return true;
    }
    logSkipOnce(
        "Skipping Conscrypt because default TrustManagerFactory algorithm "
            + defaultAlgorithm
            + " is not supported by Conscrypt.");
    return false;
  }

  @VisibleForTesting
  static boolean canInitializeDefaultTrustManagerFactory(Provider provider) {
    try {
      TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance("PKIX", provider);
      trustManagerFactory.init((KeyStore) null);
      return true;
    } catch (GeneralSecurityException | RuntimeException e) {
      LOG.log(
          Level.FINE,
          "Conscrypt default TrustManagerFactory unavailable. Falling back to default JVM TLS.",
          e);
      return false;
    }
  }

  private static void logSkipOnce(String message) {
    if (!message.equals(lastSkipLogMessage)) {
      lastSkipLogMessage = message;
      LOG.log(Level.FINE, message);
    }
  }

  private static void logWarningOnce(String message) {
    if (!message.equals(lastWarningLogMessage)) {
      lastWarningLogMessage = message;
      LOG.log(Level.WARNING, message);
    }
  }

  @VisibleForTesting
  static void resetLogStateForTesting() {
    lastSkipLogMessage = null;
    lastWarningLogMessage = null;
  }

  private static String getSystemProperty(String name) {
    try {
      return System.getProperty(name);
    } catch (SecurityException e) {
      LOG.log(Level.FINE, "SecurityException reading system property " + name, e);
      return null;
    }
  }

  private static String getEnv(String name) {
    try {
      return System.getenv(name);
    } catch (SecurityException e) {
      LOG.log(Level.FINE, "SecurityException reading environment variable " + name, e);
      return null;
    }
  }

  private static String getSecurityProperty(String name) {
    try {
      return Security.getProperty(name);
    } catch (SecurityException e) {
      LOG.log(Level.FINE, "SecurityException reading security property " + name, e);
      return null;
    }
  }

  private static String getPreferredTlsProviderName() {
    Provider[] providers = Security.getProviders("SSLContext.TLS");
    if (providers == null || providers.length == 0) {
      return null;
    }
    return providers[0].getName();
  }

  private HttpJsonConscryptUtils() {}
}

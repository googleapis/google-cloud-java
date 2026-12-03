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
import java.security.Provider;
import java.security.Security;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.conscrypt.Conscrypt;

/** Utility class for creating and configuring {@link NetHttpTransport} instances. */
@InternalApi
public class HttpJsonConscryptUtils {

  private static final Logger LOG = Logger.getLogger(HttpJsonConscryptUtils.class.getName());

  static final String DISABLE_CONSCRYPT_PROPERTY = "com.google.api.gax.httpjson.disableConscrypt";
  static final String DISABLE_CONSCRYPT_ENV = "GOOGLE_SDK_JAVA_DISABLE_CONSCRYPT";
  private static final String SUN_JSSE_PROVIDER_NAME = "SunJSSE";
  private static final String CONSCRYPT_PROVIDER_NAME = "Conscrypt";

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
      try {
        return Conscrypt.newProvider();
      } catch (SecurityException | LinkageError t) {
        LOG.log(
            Level.FINE,
            "Conscrypt native library unavailable. Falling back to default JDK TLS.",
            t);
        return null;
      }
    }
  }

  /**
   * Configures the given {@link NetHttpTransport.Builder} with Conscrypt as the security provider
   * by default when Conscrypt is enabled and available. Skips Conscrypt and leaves the builder
   * unchanged if disabled via {@code -Dcom.google.api.gax.httpjson.disableConscrypt=true} or {@code
   * GOOGLE_SDK_JAVA_DISABLE_CONSCRYPT=true}, if the JVM's preferred TLS provider is neither {@code
   * SunJSSE} nor {@code Conscrypt}, or if Conscrypt is unavailable.
   *
   * @param builder the {@link NetHttpTransport.Builder} to configure
   * @return the configured {@link NetHttpTransport.Builder}
   */
  public static NetHttpTransport.Builder configureConscryptSecurityProvider(
      NetHttpTransport.Builder builder) {
    Provider conscryptProvider = getConscryptProvider();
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
   * skipped because a non-default JVM TLS provider is preferred, or unavailable.
   *
   * @return the Conscrypt provider or {@code null}
   */
  public static Provider getConscryptProvider() {
    if (!shouldUseConscrypt(
        getSystemProperty(DISABLE_CONSCRYPT_PROPERTY),
        getEnv(DISABLE_CONSCRYPT_ENV),
        getPreferredTlsProviderName())) {
      return null;
    }
    return ConscryptProviderHolder.INSTANCE;
  }

  @VisibleForTesting
  static boolean shouldUseConscrypt(
      String disableProperty, String disableEnv, String preferredTlsProvider) {
    if (disableProperty != null && !disableProperty.isEmpty()) {
      if ("true".equalsIgnoreCase(disableProperty)) {
        LOG.log(
            Level.FINE,
            "Conscrypt disabled via system property {0}. Using JVM default TLS provider.",
            DISABLE_CONSCRYPT_PROPERTY);
        return false;
      }
    } else if ("true".equalsIgnoreCase(disableEnv)) {
      LOG.log(
          Level.FINE,
          "Conscrypt disabled via environment variable {0}. Using JVM default TLS provider.",
          DISABLE_CONSCRYPT_ENV);
      return false;
    }

    if (!SUN_JSSE_PROVIDER_NAME.equals(preferredTlsProvider)
        && !CONSCRYPT_PROVIDER_NAME.equals(preferredTlsProvider)) {
      LOG.log(
          Level.FINE,
          preferredTlsProvider == null
              ? "Skipping Conscrypt because no preferred JVM TLS provider was found."
              : "Skipping Conscrypt because preferred JVM TLS provider is {0}.",
          preferredTlsProvider);
      return false;
    }

    return true;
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

  private static String getPreferredTlsProviderName() {
    Provider[] providers = Security.getProviders("SSLContext.TLS");
    if (providers == null || providers.length == 0) {
      return null;
    }
    return providers[0].getName();
  }

  private HttpJsonConscryptUtils() {}
}

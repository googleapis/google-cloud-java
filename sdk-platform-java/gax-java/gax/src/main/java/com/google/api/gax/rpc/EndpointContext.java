/*
 * Copyright 2023 Google LLC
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
package com.google.api.gax.rpc;

import com.google.api.core.InternalApi;
import com.google.api.gax.rpc.internal.EnvironmentProvider;
import com.google.api.gax.rpc.mtls.CertificateBasedAccess;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.Credentials;
import com.google.auth.mtls.CertificateSourceUnavailableException;
import com.google.auth.mtls.MtlsProvider;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auto.value.AutoValue;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Strings;
import com.google.common.net.HostAndPort;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * EndpointContext is an internal class used by the client library to resolve the endpoint. It is
 * created once the library is initialized should not be updated manually.
 *
 * <p>Contains the fields required to resolve the endpoint and Universe Domain
 */
@NullMarked
@InternalApi
@AutoValue
public abstract class EndpointContext {

  @VisibleForTesting static final Logger LOG = Logger.getLogger(EndpointContext.class.getName());

  private static final EndpointContext INSTANCE;

  // static block initialization for exception handling
  static {
    try {
      INSTANCE =
          EndpointContext.newBuilder()
              .setServiceName("")
              .setCertificateBasedAccess(new CertificateBasedAccess(name -> "false"))
              .build();
    } catch (IOException e) {
      throw new RuntimeException("Unable to create a default empty EndpointContext", e);
    }
  }

  public static final String GOOGLE_CLOUD_UNIVERSE_DOMAIN = "GOOGLE_CLOUD_UNIVERSE_DOMAIN";
  public static final String INVALID_UNIVERSE_DOMAIN_ERROR_TEMPLATE =
      "The configured universe domain (%s) does not match the universe domain found in the"
          + " credentials (%s). If you haven't configured the universe domain explicitly,"
          + " `googleapis.com` is the default.";
  public static final String UNABLE_TO_RETRIEVE_CREDENTIALS_ERROR_MESSAGE =
      "Unable to retrieve the Universe Domain from the Credentials.";
  // This environment variable is a temporary measure. It will be removed when the feature is
  // non-experimental.
  static final String S2A_ENV_ENABLE_USE_S2A = "EXPERIMENTAL_GOOGLE_API_USE_S2A_JAVA";

  public static EndpointContext getDefaultInstance() {
    return INSTANCE;
  }

  /**
   * ServiceName is host URI for Google Cloud Services. It follows the format of
   * `{ServiceName}.googleapis.com`. For example, speech.googleapis.com would have a ServiceName of
   * speech and cloudasset.googleapis.com would have a ServiceName of cloudasset.
   */
  public abstract @Nullable String serviceName();

  /**
   * Universe Domain is the domain for Google Cloud Services. It follows the format of
   * `{ServiceName}.{UniverseDomain}`. For example, speech.googleapis.com would have a Universe
   * Domain value of `googleapis.com` and cloudasset.test.com would have a Universe Domain of
   * `test.com`. If this value is not set, this will default to `googleapis.com`.
   */
  public abstract @Nullable String universeDomain();

  /**
   * ClientSettingsEndpoint is the endpoint value set via the ClientSettings/StubSettings classes.
   */
  public abstract @Nullable String clientSettingsEndpoint();

  /**
   * TransportChannelProviderEndpoint is the endpoint value set via the TransportChannelProvider
   * class.
   */
  public abstract @Nullable String transportChannelProviderEndpoint();

  abstract boolean useS2A();

  abstract @Nullable EnvironmentProvider envProvider();

  public abstract @Nullable String mtlsEndpoint();

  public abstract boolean switchToMtlsEndpointAllowed();

  public abstract @Nullable MtlsProvider mtlsProvider();

  abstract @Nullable CertificateBasedAccess certificateBasedAccess();

  public abstract boolean usingGDCH();

  abstract String resolvedUniverseDomain();

  public abstract String resolvedEndpoint();

  public abstract @Nullable String resolvedServerAddress();

  public abstract @Nullable Integer resolvedServerPort();

  @Nullable String getUrlDomain() {
    if (!Strings.isNullOrEmpty(serviceName()) && !Strings.isNullOrEmpty(resolvedUniverseDomain())) {
      return serviceName() + "." + resolvedUniverseDomain();
    }
    return null;
  }

  public abstract Builder toBuilder();

  public static Builder newBuilder() {
    return new AutoValue_EndpointContext.Builder()
        .setSwitchToMtlsEndpointAllowed(false)
        .setUsingGDCH(false)
        .setEnvProvider(System::getenv);
  }

  /** Configure the existing EndpointContext to be using GDC-H */
  EndpointContext withGDCH() throws IOException {
    return toBuilder().setUsingGDCH(true).build();
  }

  /**
   * Check that the User configured universe domain matches the Credentials' universe domain. The
   * status code parameter is passed in to this method as it's a limitation of Gax's modules. The
   * transport-neutral module does have access the transport-specific modules (which contain the
   * implementation of the StatusCode). This method is scoped to be internal and should be not be
   * accessed by users.
   *
   * <p>Universe domain validation is skipped for {@link ApiKeyCredentials} because API keys do not
   * carry universe domain metadata and are expected to match the configured universe domain.
   *
   * @param credentials Auth Library Credentials
   * @param invalidUniverseDomainStatusCode Transport-specific Status Code to be returned if the
   *     Universe Domain is invalid. For both transports, this is defined to be Unauthorized.
   * @throws IOException Implementation of Auth's Retryable interface which tells the client library
   *     whether the RPC should be retried or not.
   */
  public void validateUniverseDomain(
      @Nullable Credentials credentials, StatusCode invalidUniverseDomainStatusCode)
      throws IOException {
    if (usingGDCH()) {
      // GDC-H has no universe domain, return
      return;
    }
    // Client-side universe domain configuration is already validated in Builder#build().
    // API keys carry no universe domain metadata, so callers are responsible for ensuring the
    // API key belongs to the configured universe domain.
    if (credentials instanceof ApiKeyCredentials) {
      return;
    }
    // (TODO: b/349488459) - Disable automatic requests to MDS until 01/2025
    // If MDS is required for Universe Domain, do not do any validation
    if (credentials instanceof ComputeEngineCredentials) {
      return;
    }
    String credentialsUniverseDomain = Credentials.GOOGLE_DEFAULT_UNIVERSE;
    // If credentials is not NoCredentialsProvider, use the Universe Domain inside Credentials
    if (credentials != null) {
      credentialsUniverseDomain = credentials.getUniverseDomain();
    }
    if (!resolvedUniverseDomain().equals(credentialsUniverseDomain)) {
      throw ApiExceptionFactory.createException(
          new Throwable(
              String.format(
                  EndpointContext.INVALID_UNIVERSE_DOMAIN_ERROR_TEMPLATE,
                  resolvedUniverseDomain(),
                  credentialsUniverseDomain)),
          invalidUniverseDomainStatusCode,
          false);
    }
  }

  @AutoValue.Builder
  public abstract static class Builder {
    /**
     * ServiceName is host URI for Google Cloud Services. It follows the format of
     * `{ServiceName}.googleapis.com`. For example, speech.googleapis.com would have a ServiceName
     * of speech and cloudasset.googleapis.com would have a ServiceName of cloudasset.
     */
    public abstract Builder setServiceName(String serviceName);

    /**
     * Universe Domain is the domain for Google Cloud Services. It follows the format of
     * `{ServiceName}.{UniverseDomain}`. For example, speech.googleapis.com would have a Universe
     * Domain value of `googleapis.com` and cloudasset.test.com would have a Universe Domain of
     * `test.com`. If this value is not set, this will default to `googleapis.com`.
     */
    public abstract Builder setUniverseDomain(String universeDomain);

    /**
     * ClientSettingsEndpoint is the endpoint value set via the ClientSettings/StubSettings classes.
     */
    public abstract Builder setClientSettingsEndpoint(String clientSettingsEndpoint);

    /**
     * TransportChannelProviderEndpoint is the endpoint value set via the TransportChannelProvider
     * class.
     */
    public abstract Builder setTransportChannelProviderEndpoint(String transportChannelEndpoint);

    public abstract Builder setMtlsEndpoint(String mtlsEndpoint);

    public abstract Builder setSwitchToMtlsEndpointAllowed(boolean switchToMtlsEndpointAllowed);

    public abstract Builder setMtlsProvider(@Nullable MtlsProvider mtlsProvider);

    abstract Builder setCertificateBasedAccess(CertificateBasedAccess certificateBasedAccess);

    public abstract Builder setUsingGDCH(boolean usingGDCH);

    public abstract Builder setResolvedEndpoint(String resolvedEndpoint);

    public abstract Builder setResolvedServerAddress(@Nullable String serverAddress);

    public abstract Builder setResolvedServerPort(@Nullable Integer serverPort);

    public abstract Builder setResolvedUniverseDomain(String resolvedUniverseDomain);

    abstract Builder setUseS2A(boolean useS2A);

    abstract Builder setEnvProvider(EnvironmentProvider envProvider);

    abstract String serviceName();

    abstract String universeDomain();

    abstract String clientSettingsEndpoint();

    abstract String transportChannelProviderEndpoint();

    abstract boolean useS2A();

    abstract EnvironmentProvider envProvider();

    abstract String mtlsEndpoint();

    abstract boolean switchToMtlsEndpointAllowed();

    abstract @Nullable MtlsProvider mtlsProvider();

    abstract CertificateBasedAccess certificateBasedAccess();

    abstract boolean usingGDCH();

    abstract String resolvedUniverseDomain();

    abstract String resolvedEndpoint();

    abstract EndpointContext autoBuild();

    /**
     * Resolves the client universe domain using the precedence: explicit {@link #universeDomain()},
     * a non-empty {@code GOOGLE_CLOUD_UNIVERSE_DOMAIN} environment variable (read via {@link
     * #envProvider()}), and finally {@link Credentials#GOOGLE_DEFAULT_UNIVERSE}.
     *
     * <p>An explicit empty string ({@code ""}) throws {@link IllegalArgumentException}, whereas an
     * empty environment variable is treated as unset and falls back to {@link
     * Credentials#GOOGLE_DEFAULT_UNIVERSE}. Under GDC-H, any explicit value is rejected.
     */
    private String determineUniverseDomain() {
      String universeDomain = universeDomain();
      if (usingGDCH()) {
        // GDC-H has no concept of Universe Domain. User should not set a custom value
        if (universeDomain != null) {
          throw new IllegalArgumentException(
              "Universe domain configuration is incompatible with GDC-H");
        }
        return Credentials.GOOGLE_DEFAULT_UNIVERSE;
      }
      // Check for "" (empty string)
      if (universeDomain != null && universeDomain.isEmpty()) {
        throw new IllegalArgumentException("The universe domain value cannot be empty.");
      }
      // If the universe domain wasn't configured explicitly in the settings, check the
      // environment variable for the value
      if (universeDomain == null) {
        EnvironmentProvider envProvider = envProvider();
        universeDomain =
            envProvider != null
                ? envProvider.getenv(GOOGLE_CLOUD_UNIVERSE_DOMAIN)
                : System.getenv(GOOGLE_CLOUD_UNIVERSE_DOMAIN);
      }
      // Treat an unset or empty environment variable as the default universe domain.
      return !Strings.isNullOrEmpty(universeDomain)
          ? universeDomain
          : Credentials.GOOGLE_DEFAULT_UNIVERSE;
    }

    /** Determines the fully resolved endpoint and universe domain values */
    private String determineEndpoint() throws IOException {
      CertificateBasedAccess certificateBasedAccess =
          certificateBasedAccess() == null
              ? CertificateBasedAccess.createWithSystemEnv()
              : certificateBasedAccess();
      MtlsProvider mtlsProvider = mtlsProvider();

      // Only attempt to create a default MtlsProvider if client certificate usage is enabled.
      if (certificateBasedAccess.useMtlsClientCertificate()) {
        if (mtlsProvider == null) {
          try {
            mtlsProvider = certificateBasedAccess.createDefaultMtlsProvider();
          } catch (CertificateSourceUnavailableException e) {
            // This is okay. Leave mtlsProvider as null;
          }
        }
      }

      // TransportChannelProvider's endpoint will override the ClientSettings' endpoint
      String customEndpoint =
          transportChannelProviderEndpoint() == null
              ? clientSettingsEndpoint()
              : transportChannelProviderEndpoint();

      // GDC-H has a separate flow
      if (usingGDCH()) {
        if (customEndpoint == null) {
          return buildEndpointTemplate(serviceName(), resolvedUniverseDomain());
        }
        return customEndpoint;
      }

      // If user does not provide a custom endpoint, build one with the universe domain
      if (Strings.isNullOrEmpty(customEndpoint)) {
        customEndpoint = buildEndpointTemplate(serviceName(), resolvedUniverseDomain());
      }

      String endpoint =
          mtlsEndpointResolver(
              customEndpoint,
              mtlsEndpoint(),
              switchToMtlsEndpointAllowed(),
              mtlsProvider,
              certificateBasedAccess);

      // Check if mTLS is configured with non-GDU
      if (endpoint.equals(mtlsEndpoint())
          && !resolvedUniverseDomain().equals(Credentials.GOOGLE_DEFAULT_UNIVERSE)) {
        throw new IllegalArgumentException(
            "mTLS is not supported in any universe other than googleapis.com");
      }

      return endpoint;
    }

    /** Determine if S2A can be used */
    @VisibleForTesting
    boolean shouldUseS2A() {
      // If mTLS endpoint is not available, skip S2A
      if (Strings.isNullOrEmpty(mtlsEndpoint())) {
        return false;
      }

      // If EXPERIMENTAL_GOOGLE_API_USE_S2A_JAVA is not set to true, skip S2A.
      String s2AEnv = envProvider().getenv(S2A_ENV_ENABLE_USE_S2A);
      boolean s2AEnabled = Boolean.parseBoolean(s2AEnv);
      if (!s2AEnabled) {
        return false;
      }

      // Skip S2A when using GDC-H
      if (usingGDCH()) {
        return false;
      }

      // If a custom endpoint is being used, skip S2A.
      if ((!Strings.isNullOrEmpty(clientSettingsEndpoint())
              && !buildEndpointTemplate(serviceName(), resolvedUniverseDomain())
                  .contains(clientSettingsEndpoint()))
          || (!Strings.isNullOrEmpty(transportChannelProviderEndpoint())
              && !buildEndpointTemplate(serviceName(), resolvedUniverseDomain())
                  .contains(transportChannelProviderEndpoint()))) {
        return false;
      }

      // mTLS via S2A is not supported in any universe other than googleapis.com. Check
      // resolvedUniverseDomain() first because generated StubSettings keep mtlsEndpoint set to
      // <service>.mtls.googleapis.com:443 even when configured for another universe.
      if (!Credentials.GOOGLE_DEFAULT_UNIVERSE.equals(resolvedUniverseDomain())) {
        throw new IllegalArgumentException(
            "S2A is not supported in any universe other than googleapis.com");
      }

      return isGoogleDefaultUniverseEndpoint(mtlsEndpoint());
    }

    /**
     * Checks that {@code endpoint}'s parsed host is a {@code .googleapis.com} subdomain, rather
     * than a substring match on the raw endpoint string.
     */
    private boolean isGoogleDefaultUniverseEndpoint(String endpoint) {
      String host = parseServerAddress(endpoint);
      if (Strings.isNullOrEmpty(host)) {
        return false;
      }
      return host.toLowerCase(Locale.ROOT).endsWith("." + Credentials.GOOGLE_DEFAULT_UNIVERSE);
    }

    private @Nullable String parseServerAddress(String endpoint) {
      if (endpoint.isEmpty()) {
        return endpoint;
      }
      HostAndPort hostAndPort = parseServerHostAndPort(endpoint);
      if (hostAndPort == null) {
        return null;
      }
      return hostAndPort.getHost();
    }

    private @Nullable Integer parseServerPort(String endpoint) {
      if (endpoint.isEmpty()) {
        return null;
      }
      HostAndPort hostAndPort = parseServerHostAndPort(endpoint);
      if (hostAndPort == null || !hostAndPort.hasPort()) {
        return null;
      }
      return hostAndPort.getPort();
    }

    private @Nullable HostAndPort parseServerHostAndPort(String endpoint) {
      String hostPort = endpoint;
      if (hostPort.contains("://")) {
        // Strip the scheme if present. HostAndPort doesn't support schemes.
        hostPort = hostPort.substring(hostPort.indexOf("://") + 3);
      }
      try {
        return HostAndPort.fromString(hostPort);
      } catch (IllegalArgumentException e) {
        // Fallback for cases HostAndPort can't handle.
        return null;
      }
    }

    // Default to port 443 for HTTPS. Using HTTP requires explicitly setting the endpoint
    private String buildEndpointTemplate(String serviceName, String resolvedUniverseDomain) {
      return serviceName + "." + resolvedUniverseDomain + ":443";
    }

    // Follows https://google.aip.dev/auth/4114 for resolving the endpoint
    @VisibleForTesting
    String mtlsEndpointResolver(
        String endpoint,
        String mtlsEndpoint,
        boolean switchToMtlsEndpointAllowed,
        @Nullable MtlsProvider mtlsProvider,
        CertificateBasedAccess certificateBasedAccess)
        throws IOException {
      if (switchToMtlsEndpointAllowed && certificateBasedAccess != null && mtlsProvider != null) {
        switch (certificateBasedAccess.getMtlsEndpointUsagePolicy()) {
          case ALWAYS:
            return mtlsEndpoint;
          case NEVER:
            return endpoint;
          default:
            if (certificateBasedAccess.useMtlsClientCertificate()
                && mtlsProvider.getKeyStore() != null) {
              return mtlsEndpoint;
            }
            return endpoint;
        }
      }
      return endpoint;
    }

    public EndpointContext build() throws IOException {
      // The Universe Domain is used to resolve the Endpoint. It should be resolved first
      setResolvedUniverseDomain(determineUniverseDomain());
      String endpoint = determineEndpoint();
      setResolvedEndpoint(endpoint);
      try {
        setResolvedServerAddress(parseServerAddress(resolvedEndpoint()));
        setResolvedServerPort(parseServerPort(resolvedEndpoint()));
      } catch (Exception throwable) {
        // Server address and server port are only used for observability.
        // We should ignore any errors parsing them and not affect the main client requests.
      }
      setUseS2A(shouldUseS2A());
      return autoBuild();
    }
  }
}

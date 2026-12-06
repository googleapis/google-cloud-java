/*
 * Copyright 2019 Google LLC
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.gax.rpc.HeaderProvider;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.rpc.mtls.AbstractMtlsTransportChannelTest;
import com.google.api.gax.rpc.mtls.CertificateBasedAccess;
import com.google.api.gax.rpc.testing.FakeMtlsProvider;
import com.google.auth.mtls.CertificateSourceUnavailableException;
import com.google.auth.mtls.MtlsProvider;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLContextSpi;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSessionContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import org.conscrypt.Conscrypt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.mockito.Mockito;

class InstantiatingHttpJsonChannelProviderTest extends AbstractMtlsTransportChannelTest {

  private static final String DEFAULT_ENDPOINT = "localhost:8080";
  private static final Map<String, String> DEFAULT_HEADER_MAP = Collections.emptyMap();
  private CertificateBasedAccess certificateBasedAccess;

  @BeforeEach
  public void setup() throws IOException {
    certificateBasedAccess = Mockito.mock(CertificateBasedAccess.class);
    Mockito.when(certificateBasedAccess.getMtlsEndpointUsagePolicy())
        .thenReturn(CertificateBasedAccess.MtlsEndpointUsagePolicy.NEVER);
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(false);
  }

  @Test
  void basicTest() throws IOException {
    ScheduledExecutorService executor = new ScheduledThreadPoolExecutor(1);
    executor.shutdown();

    TransportChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();

    assertThat(provider.needsEndpoint()).isTrue();
    provider = provider.withEndpoint(DEFAULT_ENDPOINT);
    assertThat(provider.needsEndpoint()).isFalse();

    assertThat(provider.needsHeaders()).isTrue();
    provider = provider.withHeaders(DEFAULT_HEADER_MAP);
    assertThat(provider.needsHeaders()).isFalse();

    // Make sure getTransportChannel works without setting executor
    assertThat(provider.getTransportChannel()).isInstanceOf(HttpJsonTransportChannel.class);

    assertThat(provider.needsExecutor()).isTrue();
    provider = provider.withExecutor((Executor) executor);
    assertThat(provider.needsExecutor()).isFalse();

    // Added for code coverage. Remove when withExecutor(ScheduledExecutorService) is removed.
    assertThat(provider.needsExecutor()).isFalse();
    provider = provider.withExecutor(executor);
    assertThat(provider.needsExecutor()).isFalse();

    assertThat(provider.acceptsPoolSize()).isFalse();
    Exception thrownException = null;
    try {
      provider.withPoolSize(1);
    } catch (Exception e) {
      thrownException = e;
    }
    assertThat(thrownException).isInstanceOf(UnsupportedOperationException.class);

    assertThat(provider.needsCredentials()).isFalse();
    thrownException = null;
    try {
      provider.withCredentials(null);
    } catch (Exception e) {
      thrownException = e;
    }
    assertThat(thrownException).isInstanceOf(UnsupportedOperationException.class);

    assertEquals(HttpJsonTransportChannel.getHttpJsonTransportName(), provider.getTransportName());
    assertThat(provider.getTransportChannel()).isInstanceOf(HttpJsonTransportChannel.class);

    // Make sure we can create channels OK.
    provider.getTransportChannel().shutdownNow();
  }

  // Ensure that a default executor is created by the ManagedHttpJsonChannel even
  // if not provided by the TransportChannelProvider
  @Test
  void managedChannelUsesDefaultChannelExecutor() throws IOException {
    InstantiatingHttpJsonChannelProvider instantiatingHttpJsonChannelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    instantiatingHttpJsonChannelProvider =
        (InstantiatingHttpJsonChannelProvider)
            instantiatingHttpJsonChannelProvider.withHeaders(DEFAULT_HEADER_MAP);
    HttpJsonTransportChannel httpJsonTransportChannel =
        instantiatingHttpJsonChannelProvider.getTransportChannel();

    // By default, the channel will be wrapped with ManagedHttpJsonInterceptorChannel
    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    // call getChannel() twice because interceptors are chained in layers by recursive construction
    // inside com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider.createChannel
    ManagedHttpJsonInterceptorChannel managedHttpJsonChannel =
        (ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel();
    ManagedHttpJsonChannel channel = managedHttpJsonChannel.getChannel();
    assertThat(channel.getExecutor()).isNotNull();

    // Clean up the resources (executor, deadlineScheduler, httpTransport)
    instantiatingHttpJsonChannelProvider.getTransportChannel().shutdownNow();
  }

  // Ensure that the user's executor is used by the ManagedHttpJsonChannel
  @Test
  void managedChannelUsesCustomExecutor() throws IOException {
    // Custom executor to use -- Lifecycle must be managed by this test
    ScheduledExecutorService executor = new ScheduledThreadPoolExecutor(1);
    executor.shutdown();

    InstantiatingHttpJsonChannelProvider instantiatingHttpJsonChannelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setExecutor(executor)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    instantiatingHttpJsonChannelProvider =
        (InstantiatingHttpJsonChannelProvider)
            instantiatingHttpJsonChannelProvider.withHeaders(DEFAULT_HEADER_MAP);
    HttpJsonTransportChannel httpJsonTransportChannel =
        instantiatingHttpJsonChannelProvider.getTransportChannel();

    // By default, the channel will be wrapped with ManagedHttpJsonInterceptorChannel
    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    // call getChannel() twice because interceptors are chained in layers by recursive construction
    // inside com.google.api.gax.httpjson.InstantiatingHttpJsonChannelProvider.createChannel
    ManagedHttpJsonInterceptorChannel managedHttpJsonChannel =
        (ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel();
    ManagedHttpJsonChannel channel = managedHttpJsonChannel.getChannel();

    assertThat(channel.getExecutor()).isNotNull();
    assertThat(channel.getExecutor()).isEqualTo(executor);

    // Clean up the resources (executor, deadlineScheduler, httpTransport)
    instantiatingHttpJsonChannelProvider.getTransportChannel().shutdownNow();
  }

  @Test
  void managedChannelDoesNotShutdownCustomHttpTransport() throws IOException {
    HttpTransport mockHttpTransport = Mockito.mock(HttpTransport.class);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setHttpTransport(mockHttpTransport)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    provider = (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    HttpJsonTransportChannel httpJsonTransportChannel = provider.getTransportChannel();

    // Verify custom transport is injected (direct ManagedHttpJsonChannel when workloadCertPath is
    // null)
    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    ManagedHttpJsonInterceptorChannel managedHttpJsonChannel =
        (ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel();
    ManagedHttpJsonChannel channel = managedHttpJsonChannel.getChannel();

    assertThat(channel.getHttpTransport()).isEqualTo(mockHttpTransport);

    // Perform a shutdown
    provider.getTransportChannel().shutdownNow();

    // Verify that shutdown() was NOT called on the custom HttpTransport
    Mockito.verify(mockHttpTransport, Mockito.never()).shutdown();
  }

  @Test
  void channelCreation_withWorkloadCertPath_wrapsWithRefreshingHttpJsonChannel()
      throws IOException, GeneralSecurityException {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn("fake/cert/path.json");
    MtlsProvider mtlsProvider =
        new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(mtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    provider = (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    HttpJsonTransportChannel httpJsonTransportChannel = provider.getTransportChannel();

    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    ManagedHttpJsonInterceptorChannel managedHttpJsonChannel =
        (ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel();
    assertThat(managedHttpJsonChannel.getChannel()).isInstanceOf(RefreshingHttpJsonChannel.class);

    provider.getTransportChannel().shutdownNow();
  }

  @Test
  void channelCreation_withCustomHttpTransport_ignoresWorkloadCertPathAndDoesNotWrap()
      throws IOException, GeneralSecurityException {
    // mTLS is otherwise fully configured, so only the custom transport prevents wrapping. Lenient
    // because a custom transport is expected to skip these lookups.
    Mockito.lenient().when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.lenient()
        .when(certificateBasedAccess.getWorkloadCertPath())
        .thenReturn("fake/cert/path.json");
    MtlsProvider mtlsProvider =
        new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);
    HttpTransport mockHttpTransport = Mockito.mock(HttpTransport.class);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setHttpTransport(mockHttpTransport)
            .setMtlsProvider(mtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    provider = (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    HttpJsonTransportChannel httpJsonTransportChannel = provider.getTransportChannel();

    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    ManagedHttpJsonInterceptorChannel managedHttpJsonChannel =
        (ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel();
    assertThat(managedHttpJsonChannel.getChannel())
        .isNotInstanceOf(RefreshingHttpJsonChannel.class);
    Mockito.verify(certificateBasedAccess, Mockito.never()).getWorkloadCertPath();

    httpJsonTransportChannel.shutdownNow();
  }

  @Test
  void getTransportChannel_withMtlsKeyStore_usesMtlsTransport() throws IOException {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    MtlsProvider mtlsProvider =
        new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(mtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    provider = (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    HttpJsonTransportChannel httpJsonTransportChannel = provider.getTransportChannel();
    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    ManagedHttpJsonChannel channel =
        ((ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel()).getChannel();

    assertThat(channel).isNotInstanceOf(RefreshingHttpJsonChannel.class);
    assertThat(((NetHttpTransport) channel.getHttpTransport()).isMtls()).isTrue();

    httpJsonTransportChannel.shutdownNow();
  }

  @Test
  void refresh_whenKeyStoreUnavailableDuringRotation_keepsCurrentTransport(@TempDir Path tempDir)
      throws IOException {
    Path certPath = tempDir.resolve("cert.pem");
    Files.write(certPath, "certificate-v1".getBytes(StandardCharsets.UTF_8));
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn(certPath.toString());
    KeyStore keyStore = FakeMtlsProvider.createTestMtlsKeyStore();
    AtomicReference<KeyStore> currentKeyStore = new AtomicReference<>(keyStore);
    MtlsProvider mtlsProvider =
        new MtlsProvider() {
          @Override
          public KeyStore getKeyStore() {
            return currentKeyStore.get();
          }

          @Override
          public boolean isAvailable() {
            return true;
          }
        };

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(mtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    provider = (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);
    HttpJsonTransportChannel httpJsonTransportChannel = provider.getTransportChannel();
    ManagedHttpJsonInterceptorChannel interceptorChannel =
        (ManagedHttpJsonInterceptorChannel) httpJsonTransportChannel.getManagedChannel();
    RefreshingHttpJsonChannel channel =
        (RefreshingHttpJsonChannel)
            ((ManagedHttpJsonInterceptorChannel) interceptorChannel.getChannel()).getChannel();
    HttpTransport initialTransport = channel.getHttpTransport();
    assertThat(((NetHttpTransport) initialTransport).isMtls()).isTrue();

    // The certificate rotates on disk, but the provider cannot return the new key store yet.
    Files.write(certPath, "certificate-v2".getBytes(StandardCharsets.UTF_8));
    currentKeyStore.set(null);
    assertThat(channel.shouldRefresh()).isTrue();
    channel.refresh();

    // The current authenticated transport is kept instead of one without a client certificate.
    assertThat(channel.getHttpTransport()).isSameInstanceAs(initialTransport);
    assertThat(channel.getGeneration()).isEqualTo(0);
    assertThat(channel.shouldRefresh()).isTrue();

    // Once the key store is available again, the next refresh swaps in a new mTLS transport.
    currentKeyStore.set(keyStore);
    channel.refresh();
    assertThat(channel.getHttpTransport()).isNotSameInstanceAs(initialTransport);
    assertThat(((NetHttpTransport) channel.getHttpTransport()).isMtls()).isTrue();
    assertThat(channel.getGeneration()).isEqualTo(1);

    httpJsonTransportChannel.shutdownNow();
  }

  @Test
  void getTransportChannel_whenMtlsKeyStoreThrowsIOException_throwsCheckedIOException()
      throws Exception {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn("fake/cert/path.json");
    MtlsProvider failingMtlsProvider =
        Mockito.mock(MtlsProvider.class, Mockito.withSettings().withoutAnnotations());
    Mockito.when(failingMtlsProvider.getKeyStore())
        .thenThrow(new IOException("Simulated keystore read failure"));

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(failingMtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    final InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    // Must throw checked IOException directly (not wrapped in RuntimeException)
    IOException thrown = assertThrows(IOException.class, finalProvider::getTransportChannel);
    assertThat(thrown).hasMessageThat().contains("Simulated keystore read failure");
  }

  @Test
  void getTransportChannel_whenMtlsActiveAndKeyStoreNull_throwsIOException() {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    MtlsProvider providerWithNullKeyStore = new FakeMtlsProvider(null, "", false);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(providerWithNullKeyStore)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    IOException thrown = assertThrows(IOException.class, finalProvider::getTransportChannel);
    assertThat(thrown).hasMessageThat().contains("Failed to initialize mTLS HttpTransport");
  }

  @Test
  void getTransportChannel_whenRotationEnabledAndKeyStoreNull_throwsIOException() {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn("fake/cert/path.json");
    MtlsProvider providerWithNullKeyStore = new FakeMtlsProvider(null, "", false);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(providerWithNullKeyStore)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    IOException thrown = assertThrows(IOException.class, finalProvider::getTransportChannel);
    assertThat(thrown).hasMessageThat().contains("Failed to initialize mTLS HttpTransport");
  }

  @Test
  void getTransportChannel_whenKeyStoreUninitialized_wrapsGeneralSecurityException()
      throws Exception {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn("fake/cert/path.json");
    // A KeyStore that was never loaded makes transport creation fail with a KeyStoreException.
    KeyStore uninitializedKeyStore = KeyStore.getInstance("PKCS12");
    MtlsProvider providerWithBadKeyStore = new FakeMtlsProvider(uninitializedKeyStore, "", false);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(providerWithBadKeyStore)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    // The GeneralSecurityException must be unwrapped from the factory's RuntimeException, so that
    // getTransportChannel() surfaces it as the direct cause of its checked IOException.
    IOException thrown = assertThrows(IOException.class, finalProvider::getTransportChannel);
    assertThat(thrown).hasCauseThat().isInstanceOf(GeneralSecurityException.class);
  }

  @Test
  void getTransportChannel_whenMtlsKeyStoreThrowsRuntimeException_propagatesUnwrapped()
      throws Exception {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.getWorkloadCertPath()).thenReturn("fake/cert/path.json");
    IllegalStateException failure = new IllegalStateException("Simulated keystore failure");
    MtlsProvider failingMtlsProvider =
        Mockito.mock(MtlsProvider.class, Mockito.withSettings().withoutAnnotations());
    Mockito.when(failingMtlsProvider.getKeyStore()).thenThrow(failure);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(failingMtlsProvider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    IllegalStateException thrown =
        assertThrows(IllegalStateException.class, finalProvider::getTransportChannel);
    assertThat(thrown).isSameInstanceAs(failure);
  }

  @Test
  void getTransportChannel_whenDefaultMtlsProviderThrowsIOException_propagatesIOException()
      throws Exception {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    IOException expected = new IOException("Corrupt PEM file");
    Mockito.when(certificateBasedAccess.createDefaultMtlsProvider()).thenThrow(expected);

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    IOException thrown = assertThrows(IOException.class, finalProvider::getTransportChannel);
    assertThat(thrown).isSameInstanceAs(expected);
  }

  @Test
  void
      getTransportChannel_whenDefaultMtlsProviderThrowsCertificateSourceUnavailable_fallsBackWithoutMtls()
          throws Exception {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    Mockito.when(certificateBasedAccess.createDefaultMtlsProvider())
        .thenThrow(new CertificateSourceUnavailableException("No certificates on disk"));

    InstantiatingHttpJsonChannelProvider provider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    InstantiatingHttpJsonChannelProvider finalProvider =
        (InstantiatingHttpJsonChannelProvider) provider.withHeaders(DEFAULT_HEADER_MAP);

    HttpTransport transport = finalProvider.createHttpTransport();
    assertThat(transport).isInstanceOf(NetHttpTransport.class);
    assertThat(((NetHttpTransport) transport).isMtls()).isFalse();

    HttpJsonTransportChannel channel = finalProvider.getTransportChannel();
    assertThat(channel).isNotNull();
    channel.shutdownNow();
  }

  @Test
  void createHttpTransport_withMtlsKeyStore_returnsMtlsTransport()
      throws IOException, GeneralSecurityException {
    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
    MtlsProvider provider =
        new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);

    InstantiatingHttpJsonChannelProvider channelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(provider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();

    HttpTransport transport = channelProvider.createHttpTransport();
    assertThat(transport).isNotNull();
    assertThat(transport).isInstanceOf(NetHttpTransport.class);
    assertThat(((NetHttpTransport) transport).isMtls()).isTrue();
  }

  @Test
  void createHttpTransport_whenMtlsProviderNullOrNotUsingClientCert_returnsNonMtlsTransport()
      throws IOException, GeneralSecurityException {
    InstantiatingHttpJsonChannelProvider nullMtlsProviderChannelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(null)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    NetHttpTransport nullMtlsProviderTransport =
        (NetHttpTransport) nullMtlsProviderChannelProvider.createHttpTransport();
    assertThat(nullMtlsProviderTransport).isNotNull();
    assertThat(nullMtlsProviderTransport.isMtls()).isFalse();

    Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(false);
    MtlsProvider provider =
        new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);
    InstantiatingHttpJsonChannelProvider disabledMtlsChannelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setMtlsProvider(provider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .build();
    NetHttpTransport disabledMtlsTransport =
        (NetHttpTransport) disabledMtlsChannelProvider.createHttpTransport();
    assertThat(disabledMtlsTransport).isNotNull();
    assertThat(disabledMtlsTransport.isMtls()).isFalse();
  }

  @Test
  void testCreateHttpTransport_returnsValidTransport() throws Exception {
    InstantiatingHttpJsonChannelProvider channelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint("localhost:8080")
            .setHeaderProvider(Collections::emptyMap)
            .setExecutor(Runnable::run)
            .build();
    NetHttpTransport transport = (NetHttpTransport) channelProvider.createHttpTransport();
    assertThat(transport).isNotNull();
  }

  @Test
  void testConfigureConscryptSecurityProvider_returnsConfiguredBuilder() {
    NetHttpTransport.Builder builder = new NetHttpTransport.Builder();
    NetHttpTransport.Builder result =
        HttpJsonConscryptUtils.configureConscryptSecurityProvider(builder);
    assertThat(result).isSameInstanceAs(builder);
  }

  @Test
  @ResourceLock(Resources.SYSTEM_PROPERTIES)
  void testCreateHttpTransport_withMtls_disabledBySystemProperty_skipsConscrypt() throws Exception {
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    try {
      System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "true");
      Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
      MtlsProvider mtlsProvider =
          new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);
      InstantiatingHttpJsonChannelProvider channelProvider =
          InstantiatingHttpJsonChannelProvider.newBuilder()
              .setEndpoint(DEFAULT_ENDPOINT)
              .setMtlsProvider(mtlsProvider)
              .setCertificateBasedAccess(certificateBasedAccess)
              .setHeaderProvider(Collections::emptyMap)
              .setExecutor(Runnable::run)
              .build();

      NetHttpTransport transport = (NetHttpTransport) channelProvider.createHttpTransport();
      assertThat(transport.isMtls()).isTrue();
      SSLSocketFactory socketFactory = getSslSocketFactory(transport);
      assertThat(socketFactory).isNotNull();
      try (Socket socket = socketFactory.createSocket()) {
        assertThat(socket).isInstanceOf(SSLSocket.class);
        assertThat(Conscrypt.isConscrypt((SSLSocket) socket)).isFalse();
      }
    } finally {
      restoreSystemProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previous);
    }
  }

  /**
   * Verifies that when a custom JCA TLS provider is prioritized at position 1, mTLS transport
   * creation skips Conscrypt and uses the preferred provider's {@link SSLContext}.
   */
  @Test
  @ResourceLock(Resources.SYSTEM_PROPERTIES)
  @ResourceLock("java.security.providers")
  void testCreateHttpTransport_withMtls_customTlsProviderPreferred_skipsConscrypt()
      throws Exception {
    String providerName = "TestMtlsCustomJSSE";
    String previous = System.getProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY);
    DelegatingTlsProvider customProvider = new DelegatingTlsProvider(providerName);
    try {
      System.setProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, "false");
      Security.insertProviderAt(customProvider, 1);
      Mockito.when(certificateBasedAccess.useMtlsClientCertificate()).thenReturn(true);
      MtlsProvider mtlsProvider =
          new FakeMtlsProvider(FakeMtlsProvider.createTestMtlsKeyStore(), "", false);
      InstantiatingHttpJsonChannelProvider channelProvider =
          InstantiatingHttpJsonChannelProvider.newBuilder()
              .setEndpoint(DEFAULT_ENDPOINT)
              .setMtlsProvider(mtlsProvider)
              .setCertificateBasedAccess(certificateBasedAccess)
              .setHeaderProvider(Collections::emptyMap)
              .setExecutor(Runnable::run)
              .build();

      NetHttpTransport transport = (NetHttpTransport) channelProvider.createHttpTransport();
      assertThat(transport.isMtls()).isTrue();
      assertThat(customProvider.wasSslContextRequested()).isTrue();
      SSLSocketFactory socketFactory = getSslSocketFactory(transport);
      assertThat(socketFactory).isNotNull();
      try (Socket socket = socketFactory.createSocket()) {
        assertThat(socket).isInstanceOf(SSLSocket.class);
        assertThat(Conscrypt.isConscrypt((SSLSocket) socket)).isFalse();
      }
    } finally {
      Security.removeProvider(providerName);
      restoreSystemProperty(HttpJsonConscryptUtils.DISABLE_CONSCRYPT_PROPERTY, previous);
    }
  }

  /**
   * Reads {@link NetHttpTransport}'s private {@code sslSocketFactory} field via reflection because
   * {@code NetHttpTransport} does not expose a getter for it.
   */
  private static SSLSocketFactory getSslSocketFactory(NetHttpTransport transport) throws Exception {
    Field field = NetHttpTransport.class.getDeclaredField("sslSocketFactory");
    field.setAccessible(true);
    return (SSLSocketFactory) field.get(transport);
  }

  private static void restoreSystemProperty(String key, String previousValue) {
    if (previousValue == null) {
      System.clearProperty(key);
    } else {
      System.setProperty(key, previousValue);
    }
  }

  /**
   * Custom JCA {@link Provider} registered at position 1 to simulate a preferred TLS provider (such
   * as BCJSSE) during mTLS transport construction. Delegates to {@code SunJSSE} so {@link
   * NetHttpTransport.Builder#trustCertificates} can build a working {@link SSLContext}, while
   * recording whether {@code SSLContext.TLS} was actually resolved from this provider.
   */
  private static final class DelegatingTlsProvider extends Provider {
    private final AtomicBoolean sslContextRequested = new AtomicBoolean(false);

    @SuppressWarnings("deprecation")
    DelegatingTlsProvider(String name) {
      super(name, 1.0, "Test delegating TLS provider");
      putService(
          new Service(
              this, "SSLContext", "TLS", DelegatingSslContextSpi.class.getName(), null, null) {
            @Override
            public Object newInstance(Object constructorParameter) throws NoSuchAlgorithmException {
              sslContextRequested.set(true);
              return new DelegatingSslContextSpi();
            }
          });
    }

    boolean wasSslContextRequested() {
      return sslContextRequested.get();
    }
  }

  private static final class DelegatingSslContextSpi extends SSLContextSpi {
    private final SSLContext delegate;

    DelegatingSslContextSpi() throws NoSuchAlgorithmException {
      try {
        this.delegate = SSLContext.getInstance("TLS", "SunJSSE");
      } catch (NoSuchProviderException e) {
        throw new NoSuchAlgorithmException(e);
      }
    }

    @Override
    protected void engineInit(KeyManager[] km, TrustManager[] tm, SecureRandom sr)
        throws KeyManagementException {
      delegate.init(km, tm, sr);
    }

    @Override
    protected SSLSocketFactory engineGetSocketFactory() {
      return delegate.getSocketFactory();
    }

    @Override
    protected SSLServerSocketFactory engineGetServerSocketFactory() {
      return delegate.getServerSocketFactory();
    }

    @Override
    protected SSLEngine engineCreateSSLEngine() {
      return delegate.createSSLEngine();
    }

    @Override
    protected SSLEngine engineCreateSSLEngine(String host, int port) {
      return delegate.createSSLEngine(host, port);
    }

    @Override
    protected SSLSessionContext engineGetServerSessionContext() {
      return delegate.getServerSessionContext();
    }

    @Override
    protected SSLSessionContext engineGetClientSessionContext() {
      return delegate.getClientSessionContext();
    }
  }

  @Override
  protected Object getMtlsObjectFromTransportChannel(
      MtlsProvider provider, CertificateBasedAccess certificateBasedAccess)
      throws IOException, GeneralSecurityException {
    InstantiatingHttpJsonChannelProvider channelProvider =
        InstantiatingHttpJsonChannelProvider.newBuilder()
            .setEndpoint("localhost:8080")
            .setMtlsProvider(provider)
            .setCertificateBasedAccess(certificateBasedAccess)
            .setHeaderProvider(
                mock(HeaderProvider.class, Mockito.withSettings().withoutAnnotations()))
            .setExecutor(mock(Executor.class))
            .build();
    NetHttpTransport transport = (NetHttpTransport) channelProvider.createHttpTransport();
    return (transport != null && transport.isMtls()) ? transport : null;
  }
}

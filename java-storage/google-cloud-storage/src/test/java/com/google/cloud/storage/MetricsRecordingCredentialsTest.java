/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.storage;

import static com.google.cloud.storage.StorageClientMetrics.ARTIFACT_STORAGE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_ERROR_TYPE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_CLIENT_SERVICE;
import static com.google.cloud.storage.StorageClientMetrics.KEY_GCP_CLIENT_VERSION;
import static com.google.cloud.storage.StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_AUTH_CREDENTIAL_REFRESH_DURATION;
import static com.google.cloud.storage.StorageClientMetrics.SERVICE_STORAGE;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_CANCELLED;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_OK;
import static com.google.cloud.storage.StorageErrorTypeMapper.STATUS_TIMEOUT;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;

import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.ApiClock;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.api.gax.rpc.internal.QuotaProjectIdHidingCredentials;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.RequestMetadataCallback;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.auth.oauth2.QuotaProjectIdProvider;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.spi.v1.HttpStorageRpc;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.util.concurrent.MoreExecutors;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.DoubleHistogramBuilder;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.metrics.MeterBuilder;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.DoubleExemplarData;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import org.mockito.Mockito;

public final class MetricsRecordingCredentialsTest {

  private static final URI STORAGE_URI = URI.create("https://storage.googleapis.com");
  private static final String CE_TOKEN_JSON = "{\"access_token\":\"ce-token\",\"expires_in\":3600}";
  private static final MeterProvider THROWING_METER_PROVIDER =
      name -> {
        throw new AssertionError("metrics should not be initialized");
      };

  private InMemoryMetricReader reader;
  private SdkMeterProvider provider;
  private StorageClientMetrics debugMetrics;
  private AtomicLong clockNanos;
  private ApiClock fakeClock;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    provider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    clockNanos = new AtomicLong(1_000_000_000L);
    fakeClock = StorageMetricsContextTest.fakeClock(clockNanos);
    debugMetrics = createMetrics(provider, /* debug= */ true);
  }

  @Test
  public void wrap_returnsSameInstanceForUnsupportedTypes() throws Exception {
    Credentials apiKey = ApiKeyCredentials.create("test-api-key");
    // Construct real instances instead of Mockito mocks because JSpecify @NullMarked on
    // google-auth-library classes triggers ArrayStoreException under ByteBuddy on JDK 8.
    PrivateKey dummyPrivateKey = new DummyPrivateKey();
    HttpTransportFactory unusedTransportFactory =
        () -> {
          throw new UnsupportedOperationException("unused");
        };
    GdchCredentials gdch =
        GdchCredentials.newBuilder()
            .setProjectId("test-project")
            .setPrivateKeyId("test-key-id")
            .setPrivateKey(dummyPrivateKey)
            .setServiceIdentityName("test-identity")
            .setTokenServerUri(URI.create("https://sts.example.com/token"))
            .setHttpTransportFactory(unusedTransportFactory)
            .build();
    ServiceAccountCredentials unscopedSa =
        ServiceAccountCredentials.newBuilder()
            .setClientEmail("test@test-project.iam.gserviceaccount.com")
            .setPrivateKey(dummyPrivateKey)
            .setHttpTransportFactory(unusedTransportFactory)
            .build();
    assertThat(unscopedSa.createScopedRequired()).isTrue();
    ServiceAccountCredentials defaultScopedOnlySa =
        (ServiceAccountCredentials)
            unscopedSa.createScoped(
                Collections.emptyList(),
                Collections.singletonList("https://www.googleapis.com/auth/devstorage.read_only"));
    assertThat(defaultScopedOnlySa.createScopedRequired()).isFalse();
    assertThat(defaultScopedOnlySa.getScopes()).isEmpty();
    Credentials scopedSa =
        unscopedSa.createScoped(
            Collections.singletonList("https://www.googleapis.com/auth/devstorage.read_only"));
    assertThat(((ServiceAccountCredentials) scopedSa).createScopedRequired()).isFalse();
    assertThat(((ServiceAccountCredentials) scopedSa).getScopes()).isNotEmpty();

    assertThat(MetricsRecordingCredentials.wrap(null, debugMetrics)).isNull();
    assertThat(MetricsRecordingCredentials.wrap(NoCredentials.getInstance(), debugMetrics))
        .isSameInstanceAs(NoCredentials.getInstance());
    assertThat(MetricsRecordingCredentials.wrap(apiKey, debugMetrics)).isSameInstanceAs(apiKey);
    assertThat(MetricsRecordingCredentials.wrap(gdch, debugMetrics)).isSameInstanceAs(gdch);
    assertThat(MetricsRecordingCredentials.wrap(unscopedSa, debugMetrics))
        .isSameInstanceAs(unscopedSa);
    assertThat(MetricsRecordingCredentials.wrap(defaultScopedOnlySa, debugMetrics))
        .isSameInstanceAs(defaultScopedOnlySa);

    Credentials wrappedScopedSa = MetricsRecordingCredentials.wrap(scopedSa, debugMetrics);
    assertThat(wrappedScopedSa).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(((GoogleCredentials) wrappedScopedSa).toBuilder().build()).isEqualTo(scopedSa);
    assertThat(MetricsRecordingCredentials.wrap(wrappedScopedSa, debugMetrics))
        .isSameInstanceAs(wrappedScopedSa);
  }

  @Test
  public void wrap_returnsSameInstanceWhenDebugMetricsDisabled() {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    assertThat(MetricsRecordingCredentials.wrap(delegate, null)).isSameInstanceAs(delegate);
    assertThat(MetricsRecordingCredentials.wrap(delegate, createMetrics(/* debug= */ false)))
        .isSameInstanceAs(delegate);
    TestOAuth2Credentials oauth2 = new TestOAuth2Credentials();
    assertThat(MetricsRecordingCredentials.wrap(oauth2, createMetrics(/* debug= */ false)))
        .isSameInstanceAs(oauth2);
  }

  @Test
  public void plainOAuth2Credentials_staysPlainOAuth2AndDelegatesAccessors() throws Exception {
    TestOAuth2Credentials delegate = new TestOAuth2Credentials();
    delegate.refresh();
    TestOAuth2Credentials distinctDelegate = new TestOAuth2Credentials();

    Credentials wrappedCredentials = MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    assertThat(wrappedCredentials).isNotInstanceOf(TestOAuth2Credentials.class);
    assertThat(wrappedCredentials).isNotInstanceOf(GoogleCredentials.class);
    assertThat(wrappedCredentials).isNotInstanceOf(QuotaProjectIdProvider.class);
    assertThat(MetricsRecordingCredentials.wrap(wrappedCredentials, debugMetrics))
        .isSameInstanceAs(wrappedCredentials);
    OAuth2Credentials wrapped = (OAuth2Credentials) wrappedCredentials;
    assertThat(wrapped.getAuthenticationType()).isEqualTo("TestOAuth2");
    assertThat(wrapped.getUniverseDomain()).isEqualTo("oauth2.universe.test");
    assertThat(wrapped.getMetricsCredentialType())
        .isEqualTo(CredentialTypeForMetrics.USER_CREDENTIALS);
    assertThat(wrapped.hasRequestMetadata()).isFalse();
    assertThat(wrapped.hasRequestMetadataOnly()).isFalse();
    assertThat(wrapped.toBuilder().getAccessToken()).isSameInstanceAs(delegate.getAccessToken());
    assertThat(wrapped).isEqualTo(MetricsRecordingCredentials.wrap(delegate, debugMetrics));
    assertThat(wrapped.hashCode()).isEqualTo(delegate.hashCode());
    assertThat(wrapped)
        .isNotEqualTo(MetricsRecordingCredentials.wrap(distinctDelegate, debugMetrics));
    assertThat(wrapped).isNotEqualTo(delegate);
  }

  @Test
  public void plainOAuth2Credentials_recordsOnlyActualRefreshes() throws Exception {
    OAuth2Credentials asyncWrapped = newWrappedOAuth2Credentials(200_000_000L);
    AtomicInteger asyncCompletions = new AtomicInteger();
    asyncWrapped.getRequestMetadata(
        STORAGE_URI, MoreExecutors.directExecutor(), countingCallback(asyncCompletions));
    assertThat(asyncCompletions.get()).isEqualTo(1);
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);

    // Cached sync lookup and refreshIfExpired skip recording; explicit refresh() records.
    assertThat(asyncWrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    asyncWrapped.refreshIfExpired();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
    asyncWrapped.refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(2L);

    // Fresh instances exercise actual refreshes on refreshIfExpired() and sync getRequestMetadata.
    OAuth2Credentials refreshIfExpiredWrapped = newWrappedOAuth2Credentials(200_000_000L);
    refreshIfExpiredWrapped.refreshIfExpired();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(3L);

    OAuth2Credentials syncWrapped = newWrappedOAuth2Credentials(200_000_000L);
    assertThat(syncWrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");

    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(4L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.8);
  }

  @Test
  public void delegatesAccessors() throws Exception {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    delegate.authenticationType = "TestAuth";
    delegate.hasRequestMetadata = false;
    delegate.hasRequestMetadataOnly = false;
    delegate.createScopedRequired = true;

    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    assertThat(wrapped).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(wrapped).isInstanceOf(QuotaProjectIdProvider.class);
    assertThat(wrapped.getAuthenticationType()).isEqualTo("TestAuth");
    assertThat(wrapped.getUniverseDomain()).isEqualTo("custom.universe.test");
    assertThat(wrapped.getMetricsCredentialType())
        .isEqualTo(CredentialTypeForMetrics.SERVICE_ACCOUNT_CREDENTIALS_AT);
    assertThat(wrapped.getQuotaProjectId()).isEqualTo("quota-proj");
    assertThat(wrapped.getProjectId()).isEqualTo("cred-proj");
    assertThat(wrapped.hasRequestMetadata()).isFalse();
    assertThat(wrapped.hasRequestMetadataOnly()).isFalse();
    assertThat(wrapped.createScopedRequired()).isTrue();
    assertThat(wrapped.createScoped(Collections.singletonList("scope"))).isSameInstanceAs(wrapped);
    assertThat(
            wrapped.createScoped(
                Collections.singletonList("scope"), Collections.singletonList("defaultScope")))
        .isSameInstanceAs(wrapped);
    assertThat(wrapped.getCredentialInfo()).containsEntry("Credential Source", "test-source");
  }

  @Test
  public void equalsAndHashCode_delegate() {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    TestGoogleCredentials equalDelegate = new TestGoogleCredentials();
    TestGoogleCredentials distinctDelegate = new TestGoogleCredentials();
    distinctDelegate.credentialSource = "other-source";

    Credentials wrapped = MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    Credentials sameWrappedAgain = MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    Credentials equalWrapped = MetricsRecordingCredentials.wrap(equalDelegate, debugMetrics);
    Credentials distinctWrapped = MetricsRecordingCredentials.wrap(distinctDelegate, debugMetrics);

    assertThat(wrapped).isEqualTo(sameWrappedAgain);
    assertThat(wrapped.hashCode()).isEqualTo(delegate.hashCode());
    assertThat(wrapped.hashCode()).isEqualTo(sameWrappedAgain.hashCode());
    assertThat(wrapped).isEqualTo(equalWrapped);
    assertThat(wrapped.hashCode()).isEqualTo(equalWrapped.hashCode());
    assertThat(wrapped).isNotEqualTo(distinctWrapped);
    assertThat(wrapped).isNotEqualTo(delegate);
    assertThat(wrapped).isNotEqualTo(null);
  }

  @Test
  public void factoryMethods_rewrapNewDelegate() {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    delegate.returnNewCopyOnFactory = true;
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);

    GoogleCredentials scopedSingle = wrapped.createScoped(Collections.singletonList("scope-a"));
    assertThat(scopedSingle).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(scopedSingle).isNotSameInstanceAs(wrapped);
    assertThat(scopedSingle.getCredentialInfo()).containsEntry("Tag", "createScoped1:scope-a");

    GoogleCredentials scopedDual =
        wrapped.createScoped(
            Collections.singletonList("scope-b"), Collections.singletonList("default-c"));
    assertThat(scopedDual).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(scopedDual).isNotSameInstanceAs(wrapped);
    assertThat(scopedDual.getCredentialInfo())
        .containsEntry("Tag", "createScoped2:scope-b|default-c");

    GoogleCredentials withQuota = wrapped.createWithQuotaProject("new-quota");
    assertThat(withQuota).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(withQuota).isNotSameInstanceAs(wrapped);
    assertThat(withQuota.getQuotaProjectId()).isEqualTo("new-quota");

    GoogleCredentials clearedQuota = wrapped.createWithQuotaProject(null);
    assertThat(clearedQuota).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(clearedQuota.getQuotaProjectId()).isNull();

    GoogleCredentials delegated = wrapped.createDelegated("impersonated@example.com");
    assertThat(delegated).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(delegated).isNotSameInstanceAs(wrapped);
    assertThat(delegated.getCredentialInfo())
        .containsEntry("Tag", "delegated:impersonated@example.com");

    GoogleCredentials customRetry = wrapped.createWithCustomRetryStrategy(false);
    assertThat(customRetry).isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(customRetry).isNotSameInstanceAs(wrapped);
    assertThat(customRetry.getCredentialInfo()).containsEntry("Tag", "retry:false");
  }

  @Test
  public void deserialized_passesThroughWithoutRecording() throws Exception {
    TestGoogleCredentials googleDelegate = new TestGoogleCredentials();
    googleDelegate.returnNewCopyOnFactory = true;
    // Deserialized wrappers have no transient recorder and pass every call through.
    GoogleCredentials google =
        roundTrip(
            (GoogleCredentials) MetricsRecordingCredentials.wrap(googleDelegate, debugMetrics));
    OAuth2Credentials oauth2 =
        roundTrip(
            (OAuth2Credentials)
                MetricsRecordingCredentials.wrap(new TestOAuth2Credentials(), debugMetrics));

    for (OAuth2Credentials deserialized : ImmutableList.of(google, oauth2)) {
      assertThat(deserialized.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
      AtomicInteger asyncSuccess = new AtomicInteger();
      deserialized.getRequestMetadata(
          STORAGE_URI, MoreExecutors.directExecutor(), countingCallback(asyncSuccess));
      assertThat(asyncSuccess.get()).isEqualTo(1);
      deserialized.refresh();
      deserialized.refreshIfExpired();
    }
    assertThat(google.createWithQuotaProject("q")).isInstanceOf(TestGoogleCredentials.class);
    assertThat(reader.collectAllMetrics()).isEmpty();
  }

  @Test
  public void forcedRefresh_sameTokenValueAndExpiration_recordsEachRefresh() throws Exception {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    delegate.fixedExpiration = new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1));
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);

    wrapped.refresh();
    assertThat(wrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    wrapped.refresh();

    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(2L);
  }

  @Test
  public void syncAndForcedRefresh_recordsOnlyActualRefreshes() throws Exception {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    delegate.onRefresh = () -> clockNanos.addAndGet(200_000_000L);
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);

    // Initial fetch refreshes (0.2s, OK); cached getRequestMetadata & refreshIfExpired skip.
    assertThat(wrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    clockNanos.addAndGet(50_000_000L);
    assertThat(wrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    wrapped.refreshIfExpired();
    // Explicit refresh() records once (0.2s, OK); following getRequestMetadata does not double.
    wrapped.refresh();
    assertThat(wrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");

    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(2L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.4);
    assertThat(okPoint.getAttributes())
        .isEqualTo(
            Attributes.builder()
                .put(KEY_GCP_CLIENT_SERVICE, SERVICE_STORAGE)
                .put(KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                .put(KEY_GCP_CLIENT_ARTIFACT, ARTIFACT_STORAGE)
                .put(KEY_ERROR_TYPE, STATUS_OK)
                .build());
  }

  @Test
  public void refreshFailure_mapsErrorType() {
    assertFailureMapsErrorType(
        "sync SocketTimeoutException",
        IOException.class,
        STATUS_TIMEOUT,
        metrics -> {
          TestGoogleCredentials d = new TestGoogleCredentials();
          d.failureToThrow = new SocketTimeoutException("token endpoint timed out");
          return () -> MetricsRecordingCredentials.wrap(d, metrics).getRequestMetadata(STORAGE_URI);
        });
    assertFailureMapsErrorType(
        "refresh InterruptedIOException",
        IOException.class,
        STATUS_CANCELLED,
        metrics -> {
          TestGoogleCredentials d = new TestGoogleCredentials();
          d.failureToThrow = new InterruptedIOException("cancelled");
          GoogleCredentials w = (GoogleCredentials) MetricsRecordingCredentials.wrap(d, metrics);
          return w::refresh;
        });
    assertFailureMapsErrorType(
        "refresh IOException",
        IOException.class,
        STATUS_AUTHENTICATION_ERROR,
        metrics -> {
          TestGoogleCredentials d = new TestGoogleCredentials();
          d.failureToThrow = new IOException("invalid_grant");
          GoogleCredentials w = (GoogleCredentials) MetricsRecordingCredentials.wrap(d, metrics);
          return w::refresh;
        });
    assertFailureMapsErrorType(
        "plain OAuth2 refresh IOException",
        IOException.class,
        STATUS_AUTHENTICATION_ERROR,
        metrics -> {
          TestOAuth2Credentials d = new TestOAuth2Credentials();
          d.failureToThrow = new IOException("invalid_grant");
          OAuth2Credentials w = (OAuth2Credentials) MetricsRecordingCredentials.wrap(d, metrics);
          return w::refresh;
        });
    assertFailureMapsErrorType(
        "sync CancellationException",
        CancellationException.class,
        STATUS_CANCELLED,
        metrics -> {
          TestGoogleCredentials d = new TestGoogleCredentials();
          d.runtimeFailureToThrow = new CancellationException("cancelled sync");
          return () -> MetricsRecordingCredentials.wrap(d, metrics).getRequestMetadata(STORAGE_URI);
        });
    assertFailureMapsErrorType(
        "async CancellationException",
        CancellationException.class,
        STATUS_CANCELLED,
        metrics -> {
          TestGoogleCredentials d = new TestGoogleCredentials();
          d.throwRuntimeOnAsync = new CancellationException("cancelled async");
          Credentials w = MetricsRecordingCredentials.wrap(d, metrics);
          return () ->
              w.getRequestMetadata(
                  STORAGE_URI,
                  MoreExecutors.directExecutor(),
                  countingCallback(new AtomicInteger()));
        });
  }

  @Test
  public void illegalStateException_notRecorded() throws Exception {
    GoogleCredentials staticWrapped =
        (GoogleCredentials)
            MetricsRecordingCredentials.wrap(GoogleCredentials.create(null), debugMetrics);
    assertThrows(IllegalStateException.class, staticWrapped::refresh);
    assertThrows(IllegalStateException.class, () -> staticWrapped.getRequestMetadata(STORAGE_URI));
    List<Throwable> staticAsyncFailures = new ArrayList<>();
    staticWrapped.getRequestMetadata(
        STORAGE_URI, MoreExecutors.directExecutor(), failureRecordingCallback(staticAsyncFailures));
    assertThat(staticAsyncFailures).hasSize(1);
    assertThat(staticAsyncFailures.get(0)).isInstanceOf(IllegalStateException.class);

    TestGoogleCredentials asyncIllegalStateDelegate = new TestGoogleCredentials();
    asyncIllegalStateDelegate.throwRuntimeOnAsync = new IllegalStateException("non-refreshable");
    Credentials asyncIllegalStateWrapped =
        MetricsRecordingCredentials.wrap(asyncIllegalStateDelegate, debugMetrics);
    assertThrows(
        IllegalStateException.class,
        () ->
            asyncIllegalStateWrapped.getRequestMetadata(
                STORAGE_URI,
                MoreExecutors.directExecutor(),
                countingCallback(new AtomicInteger())));
    assertThat(reader.collectAllMetrics()).isEmpty();

    // Positive control: a real refresh on a refreshable credential records OK.
    ((GoogleCredentials)
            MetricsRecordingCredentials.wrap(new TestGoogleCredentials(), debugMetrics))
        .refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void refreshIfExpired_onUninitializedOrExpiredCredential_recordsDurationWithOk()
      throws Exception {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    delegate.onRefresh = () -> clockNanos.addAndGet(150_000_000L);
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);

    wrapped.refreshIfExpired();

    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
  }

  @Test
  public void asyncCoalescedRefresh_recordsOnce() {
    TestGoogleCredentials delegate = new TestGoogleCredentials();
    Credentials wrapped = MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    List<Runnable> pendingTasks = new ArrayList<>();
    AtomicInteger completions = new AtomicInteger();
    RequestMetadataCallback cb = countingCallback(completions);

    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, cb);
    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, cb);
    assertThat(pendingTasks).hasSize(1);
    clockNanos.addAndGet(300_000_000L);
    pendingTasks.get(0).run();
    assertThat(completions.get()).isEqualTo(2);

    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.3);

    // Cached async call completes immediately without queuing or recording.
    pendingTasks.clear();
    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, cb);
    assertThat(pendingTasks).isEmpty();
    assertThat(completions.get()).isEqualTo(3);
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncDeferredRefresh_outsideSampledSpanScope_preservesCallerExemplarSpanContext() {
    Credentials wrapped =
        MetricsRecordingCredentials.wrap(new TestGoogleCredentials(), debugMetrics);
    List<Runnable> pendingTasks = new ArrayList<>();
    AtomicInteger completions = new AtomicInteger();
    SpanContext callerSpan =
        SpanContext.create(
            "0af7651916cd43dd8448eb211c80319c",
            "b7ad6b7169203331",
            TraceFlags.getSampled(),
            TraceState.getDefault());

    Context callerContext = Context.root().with(Span.wrap(callerSpan));
    try (Scope ignored = callerContext.makeCurrent()) {
      wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, countingCallback(completions));
    }
    assertThat(pendingTasks).hasSize(1);
    pendingTasks.get(0).run();
    assertThat(completions.get()).isEqualTo(1);

    List<DoubleExemplarData> exemplars = findOnlyPoint(STATUS_OK).getExemplars();
    assertThat(exemplars).hasSize(1);
    assertThat(exemplars.get(0).getSpanContext().getTraceId()).isEqualTo(callerSpan.getTraceId());
    assertThat(exemplars.get(0).getSpanContext().getSpanId()).isEqualTo(callerSpan.getSpanId());
  }

  @Test
  public void staleAsyncLookup_thenCachedCallAfterBackgroundRefresh_recordsNothing()
      throws Exception {
    // 200s left is inside the refresh margin (3m45s) but outside the expiration margin (3m), so the
    // token is STALE.
    TestGoogleCredentials delegate =
        new TestGoogleCredentials(
            new AccessToken(
                "stale-token",
                new Date(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(200))));
    delegate.onRefresh = () -> clockNanos.addAndGet(300_000_000L);
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);
    List<Runnable> background = new ArrayList<>();
    AtomicInteger completions = new AtomicInteger();

    // STALE: returns the cached token right away and queues a background refresh.
    wrapped.getRequestMetadata(STORAGE_URI, background::add, countingCallback(completions));
    assertThat(completions.get()).isEqualTo(1);
    assertThat(background).hasSize(1);
    background.get(0).run();
    assertThat(delegate.getAccessToken().getTokenValue()).isNotEqualTo("stale-token");

    // FRESH cached call after the background refresh: before == after, so nothing is recorded.
    assertThat(wrapped.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    assertThat(reader.collectAllMetrics()).isEmpty();

    // Positive control: a forced refresh on the same wrapper does record.
    wrapped.refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void concurrentRefreshAndAsync_recordsOnce() throws Exception {
    TestGoogleCredentials coalescedDelegate = new TestGoogleCredentials();
    GoogleCredentials coalescedWrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(coalescedDelegate, debugMetrics);
    CountDownLatch entered = new CountDownLatch(1);
    CountDownLatch release = new CountDownLatch(1);
    coalescedDelegate.onRefresh =
        () -> {
          entered.countDown();
          try {
            release.await(5, TimeUnit.SECONDS);
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
          }
          clockNanos.addAndGet(100_000_000L);
        };
    List<Runnable> pendingTasks = new ArrayList<>();
    AtomicInteger coalescedCompletions = new AtomicInteger();
    ExecutorService pool = Executors.newSingleThreadExecutor();
    try {
      Future<?> refreshFuture =
          pool.submit(
              () -> {
                try {
                  coalescedWrapped.refresh();
                } catch (IOException e) {
                  throw new RuntimeException(e);
                }
              });
      assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
      coalescedWrapped.getRequestMetadata(
          STORAGE_URI, pendingTasks::add, countingCallback(coalescedCompletions));
      assertThat(pendingTasks).isEmpty();
      assertThat(coalescedCompletions.get()).isEqualTo(0);
      release.countDown();
      refreshFuture.get(5, TimeUnit.SECONDS);
    } finally {
      pool.shutdownNow();
    }
    assertThat(coalescedCompletions.get()).isEqualTo(1);
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncFailure_recordsAuthError() {
    TestGoogleCredentials failing = new TestGoogleCredentials();
    failing.failureToThrow = new IOException("async auth error");
    List<Throwable> observedErrors = new ArrayList<>();
    MetricsRecordingCredentials.wrap(failing, debugMetrics)
        .getRequestMetadata(
            STORAGE_URI, MoreExecutors.directExecutor(), failureRecordingCallback(observedErrors));
    assertThat(observedErrors).hasSize(1);
    assertThat(observedErrors.get(0)).isInstanceOf(IOException.class);
    assertThat(findOnlyPoint(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncCoalescedFailure_recordsOnce() {
    TestGoogleCredentials failing = new TestGoogleCredentials();
    IOException expectedFailure = new IOException("coalesced async auth error");
    failing.failureToThrow = expectedFailure;
    Credentials wrapped = MetricsRecordingCredentials.wrap(failing, debugMetrics);
    List<Runnable> pendingTasks = new ArrayList<>();
    List<Throwable> observedErrors = new ArrayList<>();
    RequestMetadataCallback cb = failureRecordingCallback(observedErrors);

    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, cb);
    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, cb);
    assertThat(pendingTasks).hasSize(1);
    clockNanos.addAndGet(250_000_000L);
    pendingTasks.get(0).run();

    assertThat(observedErrors).containsExactly(expectedFailure, expectedFailure);
    HistogramPointData point = findOnlyPoint(STATUS_AUTHENTICATION_ERROR);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(0.0001).of(0.25);

    // A later, separate refresh failure (new Throwable) is still recorded.
    failing.failureToThrow = new IOException("second refresh failure");
    wrapped.getRequestMetadata(STORAGE_URI, MoreExecutors.directExecutor(), cb);
    assertThat(observedErrors).hasSize(3);
    assertThat(findOnlyPoint(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(2L);
  }

  @Test
  public void asyncCoalescedFailure_successBetweenWaiters_recordsFailureOnce() {
    runCoalescedFailureWithInterveningAction(
        new IOException("coalesced async auth error"),
        (failing, wrapped) -> {
          failing.failureToThrow = null;
          try {
            wrapped.refresh();
          } catch (IOException e) {
            throw new AssertionError(e);
          }
        });
    assertThat(findPointByError(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);
    assertThat(findPointByError(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncCoalescedFailure_interveningFailedRetryBetweenWaiters_recordsEachFailureOnce() {
    SocketTimeoutException secondFailure = new SocketTimeoutException("intervening retry timeout");
    runCoalescedFailureWithInterveningAction(
        new IOException("first coalesced auth error"),
        (failing, wrapped) -> {
          failing.failureToThrow = secondFailure;
          IOException retryError = assertThrows(IOException.class, wrapped::refresh);
          assertThat(retryError).isSameInstanceAs(secondFailure);
        });
    assertThat(findPointByError(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);
    assertThat(findPointByError(STATUS_TIMEOUT).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncCallbackOnSuccessThrows_doesNotRecordSpuriousError() {
    TestGoogleCredentials successDelegate = new TestGoogleCredentials();
    successDelegate.useBlockingGetToCallback = true;
    Credentials successWrapped = MetricsRecordingCredentials.wrap(successDelegate, debugMetrics);
    RuntimeException successCallbackThrow =
        assertThrows(
            RuntimeException.class,
            () ->
                successWrapped.getRequestMetadata(
                    STORAGE_URI,
                    MoreExecutors.directExecutor(),
                    new RequestMetadataCallback() {
                      @Override
                      public void onSuccess(Map<String, List<String>> metadata) {
                        throw new RuntimeException("inline onSuccess bug");
                      }

                      @Override
                      public void onFailure(Throwable exception) {
                        throw new AssertionError(exception);
                      }
                    }));
    assertThat(successCallbackThrow).hasMessageThat().contains("inline onSuccess bug");
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void asyncCallbackOnFailureThrows_doesNotRecordDuplicateError() {
    TestGoogleCredentials failDelegate = new TestGoogleCredentials();
    failDelegate.useBlockingGetToCallback = true;
    failDelegate.failureToThrow = new SocketTimeoutException("token timeout");
    Credentials failWrapped = MetricsRecordingCredentials.wrap(failDelegate, debugMetrics);
    RuntimeException failCallbackThrow =
        assertThrows(
            RuntimeException.class,
            () ->
                failWrapped.getRequestMetadata(
                    STORAGE_URI,
                    MoreExecutors.directExecutor(),
                    new RequestMetadataCallback() {
                      @Override
                      public void onSuccess(Map<String, List<String>> metadata) {
                        throw new AssertionError("Expected onFailure");
                      }

                      @Override
                      public void onFailure(Throwable exception) {
                        throw new RuntimeException("inline onFailure bug");
                      }
                    }));
    assertThat(failCallbackThrow).hasMessageThat().contains("inline onFailure bug");
    assertThat(findOnlyPoint(STATUS_TIMEOUT).getCount()).isEqualTo(1L);
  }

  @Test
  public void httpGetScopedCredentials_returnsUnwrappedWithoutInitializingMetrics()
      throws Exception {
    TestGoogleCredentials creds = new TestGoogleCredentials();
    HttpStorageOptions lazyOptions =
        httpDebugBuilder(creds).setMeterProvider(THROWING_METER_PROVIDER).build();

    Credentials publicScoped = lazyOptions.getScopedCredentials();
    assertThat(lazyOptions.getCredentials()).isSameInstanceAs(creds);
    assertThat(publicScoped).isSameInstanceAs(creds);
    assertThat(((GoogleCredentials) publicScoped).refreshAccessToken().getTokenValue())
        .isEqualTo("gtoken-1");
    assertThat(lazyOptions.hasInitializedStorageClientMetrics()).isFalse();
  }

  @Test
  public void httpStorageRpc_wrapsCredentialsAndRecordsRefresh() throws Exception {
    TestGoogleCredentials creds = new TestGoogleCredentials();
    creds.onRefresh = () -> clockNanos.addAndGet(150_000_000L);
    MockHttpTransport okTransport = createJsonTransport(200, "{}");

    HttpStorageOptions httpDebugOptions =
        httpDebugBuilder(creds)
            .setTransportOptions(
                HttpTransportOptions.newBuilder()
                    .setHttpTransportFactory(() -> okTransport)
                    .build())
            .build();
    Credentials publicScoped = httpDebugOptions.getScopedCredentials();
    assertThat(publicScoped).isSameInstanceAs(creds);
    assertThat(((GoogleCredentials) publicScoped).refreshAccessToken().getTokenValue())
        .isEqualTo("gtoken-1");

    HttpStorageRpc rpc = (HttpStorageRpc) httpDebugOptions.getRpc();
    rpc.getStorage().buckets().get("test-bucket").execute();
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
    assertThat(((GoogleCredentials) publicScoped).getAccessToken().getTokenValue())
        .isEqualTo("gtoken-2");
  }

  @Test
  public void httpInitializer_preservesCustomHeaderProviderAndNullQuotaProjectId()
      throws Exception {
    TestGoogleCredentials creds = new TestGoogleCredentials();
    HttpStorageOptions httpOptions =
        httpDebugBuilder(creds)
            .setHeaderProvider(
                FixedHeaderProvider.create(ImmutableMap.of("x-custom-header", "custom-value")))
            .setQuotaProjectId(null)
            .build();
    assertThat(httpOptions.getQuotaProjectId()).isNull();

    HttpRequest request = buildGetRequestWithInitializer(httpOptions);
    assertThat(((HttpCredentialsAdapter) request.getUnsuccessfulResponseHandler()).getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(request.getHeaders().getFirstHeaderStringValue("x-custom-header"))
        .isEqualTo("custom-value");
    assertThat(request.getHeaders().get("x-goog-user-project")).isNull();
  }

  @Test
  public void httpInitializer_wrapsComputeEngineCredentials() throws Exception {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(createJsonTransport(200, CE_TOKEN_JSON));
    HttpStorageOptions httpComputeOptions =
        httpDebugBuilder(computeCreds).setUniverseDomain("googleapis.com").build();

    assertThat(httpComputeOptions.getScopedCredentials()).isSameInstanceAs(computeCreds);
    HttpRequest computeReq = buildGetRequestWithInitializer(httpComputeOptions);
    assertThat(
            ((HttpCredentialsAdapter) computeReq.getUnsuccessfulResponseHandler()).getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void httpInitializer_debugDisabled_passesThroughWithoutInitializingMetrics()
      throws Exception {
    TestGoogleCredentials creds = new TestGoogleCredentials();
    HttpStorageOptions httpStdOptions =
        httpDebugBuilder(creds)
            .setEnableOtelDebugMetrics(false)
            .setMeterProvider(THROWING_METER_PROVIDER)
            .build();

    assertThat(httpStdOptions.getScopedCredentials()).isSameInstanceAs(creds);
    HttpRequest stdReq = buildGetRequestWithInitializer(httpStdOptions);
    assertThat(((HttpCredentialsAdapter) stdReq.getUnsuccessfulResponseHandler()).getCredentials())
        .isSameInstanceAs(creds);
    assertThat(httpStdOptions.hasInitializedStorageClientMetrics()).isFalse();
  }

  @Test
  public void httpStorageOptions_unscopedServiceAccountCredentials_scopedBeforeWrapping()
      throws Exception {
    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    PrivateKey rsaKey = keyPairGenerator.generateKeyPair().getPrivate();
    MockHttpTransport tokenTransport =
        createJsonTransport(
            200,
            "{\"access_token\":\"sa-token\",\"expires_in\":3600,\"token_type\":\"Bearer\"}",
            () -> clockNanos.addAndGet(150_000_000L));
    ServiceAccountCredentials unscopedSa =
        ServiceAccountCredentials.newBuilder()
            .setClientEmail("test@test-project.iam.gserviceaccount.com")
            .setPrivateKey(rsaKey)
            .setHttpTransportFactory(() -> tokenTransport)
            .build();
    assertThat(unscopedSa.createScopedRequired()).isTrue();

    MockHttpTransport apiTransport = createJsonTransport(200, "{}");
    HttpStorageOptions saOptions =
        httpDebugBuilder(unscopedSa)
            .setUniverseDomain("googleapis.com")
            .setTransportOptions(
                HttpTransportOptions.newBuilder()
                    .setHttpTransportFactory(() -> apiTransport)
                    .build())
            .build();

    // getScopedCredentials() scopes without wrapping; HttpStorageRpc scopes before wrapping.
    Credentials scopedPublic = saOptions.getScopedCredentials();
    assertThat(scopedPublic).isInstanceOf(ServiceAccountCredentials.class);
    assertThat(scopedPublic).isNotInstanceOf(MetricsRecordingCredentials.class);
    assertThat(((ServiceAccountCredentials) scopedPublic).createScopedRequired()).isFalse();
    assertThat(((ServiceAccountCredentials) scopedPublic).getScopes()).isNotEmpty();

    // Wrapper delegates createScopedRequired(); this asserts end-to-end scoped token auth.
    HttpStorageRpc rpc = (HttpStorageRpc) saOptions.getRpc();
    rpc.getStorage().buckets().get("test-bucket").execute();
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
  }

  @Test
  public void grpcNullAccessToken_probeIllegalState_recordsNothing() throws Exception {
    // GoogleCredentials.create(null) is wrapped by MetricsRecordingCredentials and throws
    // IllegalStateException during the quota-project probe; must not emit a spurious error.
    GrpcStorageOptions nullTokenOptions =
        grpcDebugBuilder(GoogleCredentials.create(/* accessToken= */ null)).build();
    assertThat(nullTokenOptions.getStorageSettings().getCredentialsProvider().getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(findRefreshMetric(reader)).isNull();
  }

  @Test
  public void grpcQuotaProject_wrapsInsideQuotaProjectIdHidingCredentials() throws Exception {
    TestGoogleCredentials grpcCreds = new TestGoogleCredentials();
    grpcCreds.extraHeaders = ImmutableMap.of("x-goog-user-project", ImmutableList.of("quota-proj"));
    grpcCreds.onRefresh = () -> clockNanos.addAndGet(150_000_000L);
    GrpcStorageOptions grpcDebugOptions = grpcDebugBuilder(grpcCreds).build();

    assertThat(grpcDebugOptions.getCredentials()).isSameInstanceAs(grpcCreds);
    Credentials providerCreds =
        grpcDebugOptions.getStorageSettings().getCredentialsProvider().getCredentials();
    assertThat(providerCreds).isInstanceOf(QuotaProjectIdHidingCredentials.class);
    assertThat(providerCreds.getRequestMetadata(STORAGE_URI))
        .doesNotContainKey("x-goog-user-project");
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
    providerCreds.refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(2L);
  }

  @Test
  public void grpcNoQuotaProject_debugEnabled_wrapsCredentials() throws Exception {
    TestGoogleCredentials noQuotaCreds = new TestGoogleCredentials();
    GrpcStorageOptions grpcNoQuotaDebug = grpcDebugBuilder(noQuotaCreds).build();
    assertThat(grpcNoQuotaDebug.getStorageSettings().getCredentialsProvider().getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
  }

  @Test
  public void grpcNoQuotaProject_debugDisabled_passesThroughCredentials() throws Exception {
    TestGoogleCredentials noQuotaCreds = new TestGoogleCredentials();
    GrpcStorageOptions grpcNoQuotaStd =
        grpcDebugBuilder(noQuotaCreds).setEnableOtelDebugMetrics(false).build();
    assertThat(grpcNoQuotaStd.getStorageSettings().getCredentialsProvider().getCredentials())
        .isSameInstanceAs(noQuotaCreds);
    assertThat(findRefreshMetric(reader)).isNull();
  }

  @Test
  public void grpcComputeEngineCredentials_copiedWithRecordingTransport() throws Exception {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(
            createJsonTransport(200, CE_TOKEN_JSON, () -> clockNanos.addAndGet(150_000_000L)));
    GrpcStorageOptions grpcComputeOptions = grpcDebugBuilder(computeCreds).build();

    // The quota project probe performs the first token refresh.
    assertThat(grpcComputeOptions.getCredentials()).isSameInstanceAs(computeCreds);
    Credentials providerCreds =
        grpcComputeOptions.getStorageSettings().getCredentialsProvider().getCredentials();
    assertThat(providerCreds).isInstanceOf(ComputeEngineCredentials.class);
    assertThat(providerCreds).isNotSameInstanceAs(computeCreds);
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);

    // InstantiatingGrpcChannelProvider builds DirectPath ALTS credentials with newBuilder() and the
    // original transport factory; their token URL ends in ?transport=alts.
    ComputeEngineCredentials altsCreds =
        ComputeEngineCredentials.newBuilder()
            .setUniverseDomain("googleapis.com")
            .setHttpTransportFactory(
                ((ComputeEngineCredentials) providerCreds).toBuilder().getHttpTransportFactory())
            .setGoogleAuthTransport(ComputeEngineCredentials.GoogleAuthTransport.ALTS)
            .build();
    altsCreds.refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(2L);
  }

  @Test
  public void
      grpcComputeEngineCredentials_withQuotaProjectAndCachedToken_hidesQuotaProjectAndRecordsRefresh()
          throws Exception {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(
            createJsonTransport(200, CE_TOKEN_JSON, () -> clockNanos.addAndGet(150_000_000L)),
            "quota-proj");
    computeCreds.refresh();
    assertThat(computeCreds.getAccessToken()).isNotNull();
    assertThat(computeCreds.getRequestMetadata(STORAGE_URI))
        .containsEntry("x-goog-user-project", ImmutableList.of("quota-proj"));

    GrpcStorageOptions grpcOptions = grpcDebugBuilder(computeCreds).build();

    assertThat(grpcOptions.getCredentials()).isSameInstanceAs(computeCreds);
    Credentials providerCreds =
        grpcOptions.getStorageSettings().getCredentialsProvider().getCredentials();
    assertThat(providerCreds).isInstanceOf(QuotaProjectIdHidingCredentials.class);
    Map<String, List<String>> providerMetadata = providerCreds.getRequestMetadata(STORAGE_URI);
    assertThat(providerMetadata).containsKey("Authorization");
    assertThat(providerMetadata).doesNotContainKey("x-goog-user-project");
    assertThat(findRefreshMetric(reader)).isNull();

    providerCreds.refresh();
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
  }

  @Test
  public void wrapComputeEngine_recordsOnlyTokenRequests() throws Exception {
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(
            computeEngineCredentials(createJsonTransport(200, "{}")), debugMetrics);
    HttpRequestFactory requestFactory =
        recordingCreds.toBuilder().getHttpTransportFactory().create().createRequestFactory();
    String tokenUrl = ComputeEngineCredentials.getTokenServerEncodedUrl();

    requestFactory
        .buildGetRequest(new GenericUrl(ComputeEngineCredentials.getUniverseDomainUrl()))
        .execute();
    requestFactory.buildGetRequest(new GenericUrl(tokenUrl + "-other")).execute();
    assertThat(findRefreshMetric(reader)).isNull();

    requestFactory.buildGetRequest(new GenericUrl(tokenUrl + "?scopes=a")).execute();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void wrapComputeEngine_forwardsHeadersAndContent() throws Exception {
    MockLowLevelHttpRequest lowLevelRequest = new MockLowLevelHttpRequest();
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(
            computeEngineCredentials(
                new MockHttpTransport.Builder().setLowLevelHttpRequest(lowLevelRequest).build()),
            debugMetrics);
    HttpRequest request =
        recordingCreds.toBuilder()
            .getHttpTransportFactory()
            .create()
            .createRequestFactory()
            .buildPostRequest(
                new GenericUrl(ComputeEngineCredentials.getTokenServerEncodedUrl()),
                ByteArrayContent.fromString("application/json", "{\"certificate_chain\":\"c\"}"));
    request.getHeaders().set("Metadata-Flavor", "Google");
    request.execute();

    assertThat(lowLevelRequest.getFirstHeaderValue("Metadata-Flavor")).isEqualTo("Google");
    assertThat(lowLevelRequest.getContentType()).isEqualTo("application/json");
    assertThat(lowLevelRequest.getContentAsString()).isEqualTo("{\"certificate_chain\":\"c\"}");
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void wrapComputeEngine_refreshFailure_mapsErrorType() {
    // ComputeEngineCredentials reads non-200 responses without throwing from the transport.
    assertFailureMapsErrorType(
        "MDS HTTP 500",
        IOException.class,
        STATUS_AUTHENTICATION_ERROR,
        metrics ->
            MetricsRecordingCredentials.wrapComputeEngine(
                    computeEngineCredentials(createJsonTransport(500, "{}")), metrics)
                ::refresh);
    assertFailureMapsErrorType(
        "MDS SocketTimeoutException",
        SocketTimeoutException.class,
        STATUS_TIMEOUT,
        metrics ->
            MetricsRecordingCredentials.wrapComputeEngine(
                    computeEngineCredentials(
                        createJsonTransport(
                            200,
                            CE_TOKEN_JSON,
                            () -> {
                              throw new SocketTimeoutException("metadata server timed out");
                            })),
                    metrics)
                ::refresh);
    assertFailureMapsErrorType(
        "MDS CancellationException",
        CancellationException.class,
        STATUS_CANCELLED,
        metrics ->
            MetricsRecordingCredentials.wrapComputeEngine(
                    computeEngineCredentials(
                        createJsonTransport(
                            200,
                            CE_TOKEN_JSON,
                            () -> {
                              throw new CancellationException("refresh cancelled");
                            })),
                    metrics)
                ::refresh);
  }

  @Test
  public void wrapComputeEngine_getStatusCodeFailure_disconnectsResponseAndRecordsError()
      throws Exception {
    LowLevelHttpResponse raw = Mockito.mock(LowLevelHttpResponse.class);
    Mockito.when(raw.getStatusCode()).thenThrow(new IOException("status read failed"));
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                return raw;
              }
            };
          }
        };
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(
            computeEngineCredentials(transport), debugMetrics);

    IOException thrown = assertThrows(IOException.class, recordingCreds::refresh);
    assertThat(thrown).hasMessageThat().contains("status read failed");
    Mockito.verify(raw).disconnect();
    assertThat(findOnlyPoint(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);
  }

  @Test
  public void wrapComputeEngine_throwingMeterOnSuccess_disconnectsResponse() {
    RuntimeException meterFailure = new RuntimeException("meter failure");
    DoubleHistogram throwingHistogram = throwingRefreshHistogram(meterFailure);
    MockLowLevelHttpResponse raw =
        new MockLowLevelHttpResponse()
            .setStatusCode(200)
            .setContentType("application/json")
            .setContent(CE_TOKEN_JSON);
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(
            computeEngineCredentials(
                new MockHttpTransport.Builder().setLowLevelHttpResponse(raw).build()),
            throwingRefreshMetrics(throwingHistogram));

    RuntimeException thrown = assertThrows(RuntimeException.class, recordingCreds::refresh);
    assertThat(thrown).isSameInstanceAs(meterFailure);
    assertThat(raw.isDisconnected()).isTrue();
    Mockito.verify(throwingHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));
  }

  @Test
  public void wrapComputeEngine_throwingMeterOnFailure_preservesPrimaryException() {
    RuntimeException meterFailure = new RuntimeException("meter failure");
    DoubleHistogram throwingHistogram = throwingRefreshHistogram(meterFailure);
    SocketTimeoutException timeout = new SocketTimeoutException("metadata server timed out");
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(
            computeEngineCredentials(
                createJsonTransport(
                    200,
                    CE_TOKEN_JSON,
                    () -> {
                      throw timeout;
                    })),
            throwingRefreshMetrics(throwingHistogram));

    SocketTimeoutException thrown =
        assertThrows(SocketTimeoutException.class, recordingCreds::refresh);
    assertThat(thrown).isSameInstanceAs(timeout);
    assertThat(thrown.getSuppressed()).asList().containsExactly(meterFailure);
    Mockito.verify(throwingHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));
  }

  @Test
  public void wrapComputeEngine_returnsSameInstanceWhenDebugDisabledOrAlreadyRecording() {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(createJsonTransport(200, CE_TOKEN_JSON));
    assertThat(MetricsRecordingCredentials.wrapComputeEngine(computeCreds, /* metrics= */ null))
        .isSameInstanceAs(computeCreds);
    assertThat(
            MetricsRecordingCredentials.wrapComputeEngine(
                computeCreds, createMetrics(/* debug= */ false)))
        .isSameInstanceAs(computeCreds);
    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(computeCreds, debugMetrics);
    assertThat(recordingCreds).isNotSameInstanceAs(computeCreds);
    assertThat(MetricsRecordingCredentials.wrapComputeEngine(recordingCreds, debugMetrics))
        .isSameInstanceAs(recordingCreds);
  }

  @Test
  public void
      wrapComputeEngine_withQuotaProjectAndCachedToken_clearsCachedTokenAndPreservesQuotaProject()
          throws Exception {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(
            createJsonTransport(200, CE_TOKEN_JSON, () -> clockNanos.addAndGet(150_000_000L)),
            "quota-proj");
    computeCreds.refresh();
    assertThat(computeCreds.getAccessToken()).isNotNull();

    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(computeCreds, debugMetrics);

    assertThat(recordingCreds.getAccessToken()).isNull();
    assertThat(recordingCreds.getRequestMetadata(STORAGE_URI))
        .containsEntry("x-goog-user-project", ImmutableList.of("quota-proj"));
    HistogramPointData okPoint = findOnlyPoint(STATUS_OK);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(0.0001).of(0.15);
  }

  @Test
  public void wrapComputeEngine_withoutQuotaProject_preservesCachedToken() throws Exception {
    ComputeEngineCredentials computeCreds =
        computeEngineCredentials(createJsonTransport(200, CE_TOKEN_JSON));
    computeCreds.refresh();
    AccessToken cachedToken = computeCreds.getAccessToken();
    assertThat(cachedToken).isNotNull();

    ComputeEngineCredentials recordingCreds =
        MetricsRecordingCredentials.wrapComputeEngine(computeCreds, debugMetrics);

    assertThat(recordingCreds.getAccessToken()).isEqualTo(cachedToken);
    assertThat(recordingCreds.getRequestMetadata(STORAGE_URI)).containsKey("Authorization");
    assertThat(findRefreshMetric(reader)).isNull();
    recordingCreds.refresh();
    assertThat(findOnlyPoint(STATUS_OK).getCount()).isEqualTo(1L);
  }

  @Test
  public void getStorageSettings_probeIOException_resetsNewlyInitializedMetricsAndAllowsRetry()
      throws Exception {
    TestGoogleCredentials failingCreds = new TestGoogleCredentials();
    failingCreds.failureToThrow = new IOException("probe network error");
    GrpcStorageOptions options = grpcDebugBuilder(failingCreds).build();
    assertThat(options.hasInitializedStorageClientMetrics()).isFalse();

    IOException thrown = assertThrows(IOException.class, options::getStorageSettings);
    assertThat(thrown).hasMessageThat().isEqualTo("probe network error");
    assertThat(options.hasInitializedStorageClientMetrics()).isFalse();
    assertThat(findOnlyPoint(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);

    failingCreds.failureToThrow = null;
    assertThat(options.getStorageSettings().getCredentialsProvider().getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(options.hasInitializedStorageClientMetrics()).isTrue();
  }

  @Test
  public void grpcStorageFactory_probeFailure_resetsNewlyInitializedMetricsAndAllowsRetry()
      throws Exception {
    TestGoogleCredentials failingCreds = new TestGoogleCredentials();
    failingCreds.failureToThrow = new IOException("probe network error");
    GrpcStorageOptions freshOptions = grpcDebugBuilder(failingCreds).build();
    assertThat(freshOptions.hasInitializedStorageClientMetrics()).isFalse();

    IllegalStateException thrown =
        assertThrows(IllegalStateException.class, freshOptions::getService);
    assertThat(thrown).hasCauseThat().isInstanceOf(IOException.class);
    assertThat(thrown.getCause()).hasMessageThat().isEqualTo("probe network error");
    assertThat(freshOptions.hasInitializedStorageClientMetrics()).isFalse();
    assertThat(findOnlyPoint(STATUS_AUTHENTICATION_ERROR).getCount()).isEqualTo(1L);

    failingCreds.failureToThrow = null;
    assertThat(freshOptions.getStorageSettings().getCredentialsProvider().getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(freshOptions.hasInitializedStorageClientMetrics()).isTrue();
  }

  @Test
  public void grpcStorageFactory_probeRuntimeException_propagatesUnwrappedAndResetsMetrics() {
    TestGoogleCredentials failingCreds = new TestGoogleCredentials();
    failingCreds.runtimeFailureToThrow = new IllegalArgumentException("boom");
    GrpcStorageOptions options = grpcDebugBuilder(failingCreds).build();

    IllegalArgumentException thrown =
        assertThrows(IllegalArgumentException.class, options::getService);
    assertThat(thrown).hasMessageThat().isEqualTo("boom");
    assertThat(options.hasInitializedStorageClientMetrics()).isFalse();
  }

  @Test
  public void grpcStorageFactory_probeFailure_preservesPreExistingMetrics() {
    TestGoogleCredentials failingCreds = new TestGoogleCredentials();
    failingCreds.failureToThrow = new IOException("probe network error");
    GrpcStorageOptions preInitOptions = grpcDebugBuilder(failingCreds).build();
    assertThat(preInitOptions.getStorageClientMetrics()).isNotNull();
    assertThat(preInitOptions.hasInitializedStorageClientMetrics()).isTrue();

    IllegalStateException thrown =
        assertThrows(IllegalStateException.class, preInitOptions::getService);
    assertThat(thrown).hasCauseThat().isInstanceOf(IOException.class);
    assertThat(thrown.getCause()).hasMessageThat().isEqualTo("probe network error");
    assertThat(preInitOptions.hasInitializedStorageClientMetrics()).isTrue();
  }

  @Test
  public void grpcStorageFactory_postResolveFailure_resetsNewlyInitializedMetricsAndAllowsRetry()
      throws Exception {
    TestGoogleCredentials creds = new TestGoogleCredentials();
    StubBlobWriteSessionConfig failingConfig =
        new StubBlobWriteSessionConfig(
            () -> {
              throw new IOException("post-resolve factory failure");
            });
    GrpcStorageOptions options =
        grpcDebugBuilder(creds).setBlobWriteSessionConfig(failingConfig).build();
    assertThat(options.hasInitializedStorageClientMetrics()).isFalse();

    IllegalStateException thrown = assertThrows(IllegalStateException.class, options::getService);
    assertThat(thrown).hasCauseThat().isInstanceOf(IOException.class);
    assertThat(thrown.getCause()).hasMessageThat().isEqualTo("post-resolve factory failure");
    assertThat(options.hasInitializedStorageClientMetrics()).isFalse();

    assertThat(options.getStorageSettings().getCredentialsProvider().getCredentials())
        .isInstanceOf(MetricsRecordingCredentials.class);
    assertThat(options.hasInitializedStorageClientMetrics()).isTrue();
  }

  @Test
  public void grpcStorageFactory_concurrentGetService_failureDoesNotCloseSharedMetrics()
      throws Exception {
    CountDownLatch firstEnteredFactory = new CountDownLatch(1);
    CountDownLatch secondFinished = new CountDownLatch(1);
    AtomicInteger factoryCalls = new AtomicInteger();
    TestGoogleCredentials creds = new TestGoogleCredentials();
    StubBlobWriteSessionConfig racingConfig =
        new StubBlobWriteSessionConfig(
            () -> {
              if (factoryCalls.incrementAndGet() == 1) {
                firstEnteredFactory.countDown();
                try {
                  assertThat(secondFinished.await(10, TimeUnit.SECONDS)).isTrue();
                } catch (InterruptedException e) {
                  Thread.currentThread().interrupt();
                  throw new AssertionError(e);
                }
                throw new IOException("first caller factory failure");
              }
            });
    GrpcStorageOptions options =
        grpcDebugBuilder(creds).setBlobWriteSessionConfig(racingConfig).build();
    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      Future<Storage> firstCall = executor.submit(options::getService);
      assertThat(firstEnteredFactory.await(10, TimeUnit.SECONDS)).isTrue();
      assertThat(options.hasInitializedStorageClientMetrics()).isTrue();

      Storage secondStorage = options.getService();
      try {
        secondFinished.countDown();
        ExecutionException thrown =
            assertThrows(ExecutionException.class, () -> firstCall.get(10, TimeUnit.SECONDS));
        assertThat(thrown).hasCauseThat().isInstanceOf(IllegalStateException.class);
        assertThat(thrown.getCause()).hasCauseThat().isInstanceOf(IOException.class);
        assertThat(thrown.getCause().getCause())
            .hasMessageThat()
            .isEqualTo("first caller factory failure");
        assertThat(options.hasInitializedStorageClientMetrics()).isTrue();
      } finally {
        secondStorage.close();
      }
      assertThat(options.hasInitializedStorageClientMetrics()).isFalse();
    } finally {
      executor.shutdownNow();
    }
  }

  private HttpStorageOptions.Builder httpDebugBuilder(Credentials credentials) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setUniverseDomain("custom.universe.test")
        .setCredentials(credentials)
        .setClock(fakeClock)
        .setEnableOtelMetrics(true)
        .setEnableOtelDebugMetrics(true)
        .setMeterProvider(provider);
  }

  private GrpcStorageOptions.Builder grpcDebugBuilder(Credentials credentials) {
    return StorageOptions.grpc()
        .setProjectId("test-project")
        .setCredentials(credentials)
        .setClock(fakeClock)
        .setEnableGrpcClientMetrics(false)
        .setEnableOtelMetrics(true)
        .setEnableOtelDebugMetrics(true)
        .setMeterProvider(provider);
  }

  private static MockHttpTransport createJsonTransport(int statusCode, String jsonBody) {
    return createJsonTransport(statusCode, jsonBody, /* onExecute= */ null);
  }

  private static MockHttpTransport createJsonTransport(
      int statusCode, String jsonBody, @Nullable IoAction onExecute) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            if (onExecute != null) {
              onExecute.run();
            }
            return new MockLowLevelHttpResponse()
                .setStatusCode(statusCode)
                .setContentType("application/json")
                .setContent(jsonBody);
          }
        };
      }
    };
  }

  private static ComputeEngineCredentials computeEngineCredentials(HttpTransport transport) {
    return computeEngineCredentials(transport, /* quotaProjectId= */ null);
  }

  private static ComputeEngineCredentials computeEngineCredentials(
      HttpTransport transport, @Nullable String quotaProjectId) {
    ComputeEngineCredentials.Builder builder =
        ComputeEngineCredentials.newBuilder()
            .setUniverseDomain("googleapis.com")
            .setHttpTransportFactory(() -> transport);
    if (quotaProjectId != null) {
      builder.setQuotaProjectId(quotaProjectId);
    }
    return builder.build();
  }

  private static DoubleHistogram throwingRefreshHistogram(RuntimeException failure) {
    DoubleHistogram histogram = Mockito.mock(DoubleHistogram.class);
    Mockito.doThrow(failure)
        .when(histogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));
    return histogram;
  }

  private StorageClientMetrics throwingRefreshMetrics(DoubleHistogram refreshHistogram) {
    DoubleHistogramBuilder histBuilder =
        Mockito.mock(DoubleHistogramBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(histBuilder.build()).thenReturn(refreshHistogram);
    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(
            mockMeter.histogramBuilder(METRIC_GCP_STORAGE_CLIENT_AUTH_CREDENTIAL_REFRESH_DURATION))
        .thenReturn(histBuilder);
    MeterBuilder meterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(meterBuilder.build()).thenReturn(mockMeter);
    MeterProvider mockProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockProvider.meterBuilder(Mockito.anyString())).thenReturn(meterBuilder);
    return createMetrics(mockProvider, /* debug= */ true);
  }

  private StorageClientMetrics createMetrics(boolean debug) {
    return createMetrics(provider, debug);
  }

  private StorageClientMetrics createMetrics(InMemoryMetricReader metricReader, boolean debug) {
    return createMetrics(
        SdkMeterProvider.builder().registerMetricReader(metricReader).build(), debug);
  }

  private StorageClientMetrics createMetrics(MeterProvider meterProvider, boolean debug) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setClock(fakeClock)
        .setEnableOtelMetrics(true)
        .setEnableOtelDebugMetrics(debug)
        .setMeterProvider(meterProvider)
        .build()
        .getStorageClientMetrics();
  }

  private OAuth2Credentials newWrappedOAuth2Credentials(long refreshNanos) {
    TestOAuth2Credentials delegate = new TestOAuth2Credentials();
    delegate.onRefresh = () -> clockNanos.addAndGet(refreshNanos);
    return (OAuth2Credentials) MetricsRecordingCredentials.wrap(delegate, debugMetrics);
  }

  private void runCoalescedFailureWithInterveningAction(
      IOException firstFailure,
      BiConsumer<TestGoogleCredentials, GoogleCredentials> onFirstFailure) {
    TestGoogleCredentials failing = new TestGoogleCredentials();
    failing.failureToThrow = firstFailure;
    GoogleCredentials wrapped =
        (GoogleCredentials) MetricsRecordingCredentials.wrap(failing, debugMetrics);
    List<Runnable> pendingTasks = new ArrayList<>();
    List<Throwable> observedErrors = new ArrayList<>();
    RequestMetadataCallback firstCallback =
        new RequestMetadataCallback() {
          @Override
          public void onSuccess(Map<String, List<String>> metadata) {
            throw new AssertionError("Expected onFailure");
          }

          @Override
          public void onFailure(Throwable exception) {
            observedErrors.add(exception);
            onFirstFailure.accept(failing, wrapped);
          }
        };

    wrapped.getRequestMetadata(STORAGE_URI, pendingTasks::add, firstCallback);
    wrapped.getRequestMetadata(
        STORAGE_URI, pendingTasks::add, failureRecordingCallback(observedErrors));
    assertThat(pendingTasks).hasSize(1);
    pendingTasks.get(0).run();

    assertThat(observedErrors).containsExactly(firstFailure, firstFailure);
  }

  private static @Nullable MetricData findRefreshMetric(InMemoryMetricReader metricReader) {
    return metricReader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(METRIC_GCP_STORAGE_CLIENT_AUTH_CREDENTIAL_REFRESH_DURATION))
        .findFirst()
        .orElse(null);
  }

  private HistogramPointData findPointByError(String errorType) {
    MetricData metric = findRefreshMetric(reader);
    assertThat(metric).isNotNull();
    assertThat(metric.getUnit()).isEqualTo("s");
    return metric.getHistogramData().getPoints().stream()
        .filter(p -> errorType.equals(p.getAttributes().get(KEY_ERROR_TYPE)))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Missing point for error.type=" + errorType));
  }

  private HistogramPointData findOnlyPoint(String errorType) {
    return findOnlyPoint(reader, errorType);
  }

  // Collects once so exemplars, which reset on every collection, are still present.
  private static HistogramPointData findOnlyPoint(
      InMemoryMetricReader metricReader, String errorType) {
    MetricData metric = findRefreshMetric(metricReader);
    assertThat(metric).isNotNull();
    assertThat(metric.getUnit()).isEqualTo("s");
    Collection<HistogramPointData> points = metric.getHistogramData().getPoints();
    assertThat(points).hasSize(1);
    HistogramPointData point = points.iterator().next();
    assertThat(point.getAttributes().get(KEY_ERROR_TYPE)).isEqualTo(errorType);
    return point;
  }

  @SuppressWarnings("unchecked")
  private static <T> T roundTrip(T credentials) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(credentials);
    }
    try (ObjectInputStream ois =
        new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }

  private void assertFailureMapsErrorType(
      String name,
      Class<? extends Throwable> expectedException,
      String expectedErrorType,
      Function<StorageClientMetrics, ThrowingRunnable> actionFactory) {
    InMemoryMetricReader caseReader = InMemoryMetricReader.create();
    StorageClientMetrics caseMetrics = createMetrics(caseReader, /* debug= */ true);
    assertThrows(expectedException, actionFactory.apply(caseMetrics));
    assertWithMessage(name)
        .that(findOnlyPoint(caseReader, expectedErrorType).getCount())
        .isEqualTo(1L);
  }

  private static RequestMetadataCallback countingCallback(AtomicInteger completions) {
    return new RequestMetadataCallback() {
      @Override
      public void onSuccess(Map<String, List<String>> metadata) {
        completions.incrementAndGet();
      }

      @Override
      public void onFailure(Throwable exception) {
        throw new AssertionError(exception);
      }
    };
  }

  private static RequestMetadataCallback failureRecordingCallback(List<Throwable> errors) {
    return new RequestMetadataCallback() {
      @Override
      public void onSuccess(Map<String, List<String>> metadata) {
        throw new AssertionError("Expected onFailure");
      }

      @Override
      public void onFailure(Throwable exception) {
        errors.add(exception);
      }
    };
  }

  private static HttpRequest buildGetRequestWithInitializer(HttpStorageOptions options)
      throws IOException {
    return createJsonTransport(200, "{}")
        .createRequestFactory(
            options.getHttpRequestInitializer((HttpTransportOptions) options.getTransportOptions()))
        .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/b"));
  }

  private static final class StubBlobWriteSessionConfig extends BlobWriteSessionConfig
      implements BlobWriteSessionConfig.GrpcCompatible {
    private static final long serialVersionUID = 1L;
    private final transient IoAction onCreateFactory;

    private StubBlobWriteSessionConfig(IoAction onCreateFactory) {
      this.onCreateFactory = onCreateFactory;
    }

    @Override
    WriterFactory createFactory(Clock clock) throws IOException {
      onCreateFactory.run();
      return (s, info, opts) -> {
        throw new UnsupportedOperationException("unused");
      };
    }

    @Override
    public int hashCode() {
      return System.identityHashCode(this);
    }

    @Override
    public boolean equals(Object obj) {
      return this == obj;
    }
  }

  @FunctionalInterface
  private interface IoAction {
    void run() throws IOException;
  }

  private static final class TestGoogleCredentials extends GoogleCredentials {
    private static final long serialVersionUID = 1L;
    private final AtomicInteger counter = new AtomicInteger();
    String credentialSource = "test-source";
    @Nullable String quotaProjectId = "quota-proj";
    @Nullable String tag;
    String authenticationType = "OAuth2";
    boolean hasRequestMetadata = true;
    boolean hasRequestMetadataOnly = true;
    boolean createScopedRequired = false;
    boolean returnNewCopyOnFactory;
    transient boolean useBlockingGetToCallback;
    transient @Nullable Runnable onRefresh;
    transient @Nullable Date fixedExpiration;
    transient @Nullable IOException failureToThrow;
    transient @Nullable Map<String, List<String>> extraHeaders;
    transient @Nullable RuntimeException runtimeFailureToThrow;
    transient @Nullable RuntimeException throwRuntimeOnAsync;

    TestGoogleCredentials() {
      super();
    }

    TestGoogleCredentials(@Nullable AccessToken initialToken) {
      super(initialToken);
    }

    @Override
    public AccessToken refreshAccessToken() throws IOException {
      if (onRefresh != null) {
        onRefresh.run();
      }
      if (runtimeFailureToThrow != null) {
        throw runtimeFailureToThrow;
      }
      if (failureToThrow != null) {
        throw failureToThrow;
      }
      if (fixedExpiration != null) {
        return new AccessToken("same-token", fixedExpiration);
      }
      return new AccessToken(
          "gtoken-" + counter.incrementAndGet(),
          new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));
    }

    @Override
    protected Map<String, List<String>> getAdditionalHeaders() {
      return extraHeaders != null ? extraHeaders : ImmutableMap.of();
    }

    @Override
    public void getRequestMetadata(
        @Nullable URI uri, Executor executor, RequestMetadataCallback callback) {
      if (throwRuntimeOnAsync != null) {
        throw throwRuntimeOnAsync;
      }
      if (useBlockingGetToCallback) {
        blockingGetToCallback(uri, callback);
        return;
      }
      super.getRequestMetadata(uri, executor, callback);
    }

    @Override
    public String getAuthenticationType() {
      return authenticationType;
    }

    @Override
    public boolean hasRequestMetadata() {
      return hasRequestMetadata;
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return hasRequestMetadataOnly;
    }

    @Override
    public boolean createScopedRequired() {
      return createScopedRequired;
    }

    @Override
    public String getUniverseDomain() {
      return "custom.universe.test";
    }

    @Override
    public CredentialTypeForMetrics getMetricsCredentialType() {
      return CredentialTypeForMetrics.SERVICE_ACCOUNT_CREDENTIALS_AT;
    }

    @Override
    public @Nullable String getQuotaProjectId() {
      return quotaProjectId;
    }

    @Override
    public String getProjectId() {
      return "cred-proj";
    }

    @Override
    public GoogleCredentials createScoped(Collection<String> scopes) {
      if (!returnNewCopyOnFactory) {
        return this;
      }
      return copyWithTag("createScoped1:" + String.join(",", scopes));
    }

    @Override
    public GoogleCredentials createScoped(
        Collection<String> scopes, Collection<String> defaultScopes) {
      if (!returnNewCopyOnFactory) {
        return this;
      }
      return copyWithTag(
          "createScoped2:" + String.join(",", scopes) + "|" + String.join(",", defaultScopes));
    }

    @Override
    public GoogleCredentials createWithQuotaProject(@Nullable String quotaProject) {
      if (!returnNewCopyOnFactory) {
        return this;
      }
      TestGoogleCredentials copy = copyWithTag("quota:" + quotaProject);
      copy.quotaProjectId = quotaProject;
      return copy;
    }

    @Override
    public GoogleCredentials createDelegated(String user) {
      if (!returnNewCopyOnFactory) {
        return this;
      }
      return copyWithTag("delegated:" + user);
    }

    @Override
    public GoogleCredentials createWithCustomRetryStrategy(boolean defaultRetriesEnabled) {
      if (!returnNewCopyOnFactory) {
        return this;
      }
      return copyWithTag("retry:" + defaultRetriesEnabled);
    }

    @Override
    public Map<String, String> getCredentialInfo() {
      Map<String, String> info = new HashMap<>();
      info.put("Credential Source", credentialSource);
      if (tag != null) {
        info.put("Tag", tag);
      }
      return Collections.unmodifiableMap(info);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
      if (!(obj instanceof TestGoogleCredentials)) {
        return false;
      }
      TestGoogleCredentials other = (TestGoogleCredentials) obj;
      return Objects.equals(credentialSource, other.credentialSource)
          && Objects.equals(quotaProjectId, other.quotaProjectId)
          && Objects.equals(tag, other.tag);
    }

    @Override
    public int hashCode() {
      return Objects.hash(credentialSource, quotaProjectId, tag);
    }

    private TestGoogleCredentials copyWithTag(String newTag) {
      TestGoogleCredentials copy = new TestGoogleCredentials();
      copy.credentialSource = credentialSource;
      copy.quotaProjectId = quotaProjectId;
      copy.tag = newTag;
      return copy;
    }
  }

  private static final class TestOAuth2Credentials extends OAuth2Credentials {
    private static final long serialVersionUID = 1L;
    private final AtomicInteger counter = new AtomicInteger();
    transient @Nullable Runnable onRefresh;
    transient @Nullable IOException failureToThrow;

    @Override
    public AccessToken refreshAccessToken() throws IOException {
      if (onRefresh != null) {
        onRefresh.run();
      }
      if (failureToThrow != null) {
        throw failureToThrow;
      }
      return new AccessToken(
          "otoken-" + counter.incrementAndGet(),
          new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));
    }

    @Override
    public String getAuthenticationType() {
      return "TestOAuth2";
    }

    @Override
    public boolean hasRequestMetadata() {
      return false;
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return false;
    }

    @Override
    public String getUniverseDomain() {
      return "oauth2.universe.test";
    }

    @Override
    public CredentialTypeForMetrics getMetricsCredentialType() {
      return CredentialTypeForMetrics.USER_CREDENTIALS;
    }
  }

  private static final class DummyPrivateKey implements PrivateKey {
    private static final long serialVersionUID = 1L;

    @Override
    public String getAlgorithm() {
      return "RSA";
    }

    @Override
    public String getFormat() {
      return "PKCS#8";
    }

    @Override
    public byte[] getEncoded() {
      return new byte[0];
    }
  }
}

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

import static java.util.Objects.requireNonNull;

import com.google.api.client.http.HttpStatusCodes;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.RequestMetadataCallback;
import com.google.auth.http.HttpTransportFactory;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.NoCredentials;
import com.google.common.collect.MapMaker;
import io.opentelemetry.context.Context;
import java.io.IOException;
import java.net.URI;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Package-private credentials decorators that record {@code
 * gcp.storage.client.auth.credential_refresh.duration} for blocking token acquisitions and
 * refreshes. {@link GoogleCredentials} delegates are wrapped in this class, preserving {@code
 * instanceof GoogleCredentials} (for gRPC {@code PRIVACY_AND_INTEGRITY}) and {@code
 * QuotaProjectIdProvider}; other {@link OAuth2Credentials} delegates are wrapped in a plain {@code
 * OAuth2Credentials} subclass so neither type check changes. Cached and non-blocking {@code STALE}
 * async lookups are skipped; concurrent coalesced refreshes (both successes and failures) are
 * deduplicated, and a coalesced refresh is attributed to the first caller that observes the new
 * token. gRPC {@code ComputeEngineCredentials} without a quota project record at the HTTP layer
 * instead; see {@link #wrapComputeEngine}.
 */
@NullMarked
final class MetricsRecordingCredentials extends GoogleCredentials {

  private static final long serialVersionUID = 1L;
  private static final String APP_ENGINE_CREDENTIALS_CLASS =
      "com.google.auth.appengine.AppEngineCredentials";
  private static final String LEGACY_APP_ENGINE_CREDENTIALS_CLASS =
      "com.google.auth.oauth2.AppEngineCredentials";

  private final GoogleCredentials delegate;
  // Transient: a deserialized wrapper passes every call through to the delegate.
  private final transient @Nullable RefreshRecorder recorder;

  private MetricsRecordingCredentials(GoogleCredentials delegate, StorageClientMetrics metrics) {
    this.delegate = delegate;
    this.recorder = new RefreshRecorder(delegate, metrics);
  }

  static @Nullable Credentials wrap(
      @Nullable Credentials credentials, @Nullable StorageClientMetrics metrics) {
    // Leave these types unwrapped:
    // - NoCredentials: transports compare it by identity to skip authentication.
    // - GdchCredentials: gax ClientContext rebuilds them with the GDC-H API audience.
    // - ServiceAccountCredentials without explicit scopes (including defaultScopes-only): gRPC
    //   swaps them for self-signed JWT credentials.
    // - AppEngineCredentials (and subclasses): gRPC must call them on the request thread
    //   (InternalMayRequireSpecificExecutor). Matched by class name to avoid an appengine
    //   dependency.
    if (metrics == null
        || metrics.getCredentialRefreshDuration() == null
        || !(credentials instanceof OAuth2Credentials)
        || credentials instanceof NoCredentials
        || credentials instanceof GdchCredentials
        || (credentials instanceof ServiceAccountCredentials
            && ((ServiceAccountCredentials) credentials).getScopes().isEmpty())
        || credentials instanceof MetricsRecordingCredentials
        || credentials instanceof RecordingOAuth2Credentials
        || isAppEngineCredentials(credentials)) {
      return credentials;
    }
    if (credentials instanceof GoogleCredentials) {
      return new MetricsRecordingCredentials((GoogleCredentials) credentials, metrics);
    }
    return new RecordingOAuth2Credentials((OAuth2Credentials) credentials, metrics);
  }

  /**
   * Returns a copy of {@code credentials} whose metadata server access token requests record {@code
   * gcp.storage.client.auth.credential_refresh.duration}, or {@code credentials} itself when
   * recording is unavailable or already enabled. Unlike {@link #wrap}, the copy is still a {@link
   * ComputeEngineCredentials}, and credentials built with its transport factory keep recording.
   * When {@code credentials} has a quota project, any cached access token is cleared on the copy so
   * {@code x-goog-user-project} metadata is not dropped before the next refresh. Because recording
   * happens at the HTTP layer, every token request is timed, including proactive refreshes that do
   * not block a request, and the exemplar comes from the refreshing thread's context.
   */
  static ComputeEngineCredentials wrapComputeEngine(
      ComputeEngineCredentials credentials, @Nullable StorageClientMetrics metrics) {
    if (metrics == null
        || metrics.getCredentialRefreshDuration() == null
        || !StorageHttpMetricsInterceptor.canDelegateHttpTransport()) {
      return credentials;
    }
    ComputeEngineCredentials.Builder builder = credentials.toBuilder();
    HttpTransportFactory transportFactory = builder.getHttpTransportFactory();
    if (transportFactory == null
        || transportFactory instanceof TokenRefreshRecordingTransportFactory) {
      return credentials;
    }
    if (builder.getQuotaProjectId() != null) {
      // OAuth2Credentials(AccessToken, ...) initializes cached metadata without extra headers,
      // dropping x-goog-user-project until the next refresh.
      builder.setAccessToken(null);
    }
    return builder
        .setHttpTransportFactory(
            new TokenRefreshRecordingTransportFactory(transportFactory, metrics))
        .build();
  }

  private static boolean isAppEngineCredentials(Credentials credentials) {
    for (Class<?> cls = credentials.getClass(); cls != null; cls = cls.getSuperclass()) {
      String className = cls.getName();
      if (APP_ENGINE_CREDENTIALS_CLASS.equals(className)
          || LEGACY_APP_ENGINE_CREDENTIALS_CLASS.equals(className)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof MetricsRecordingCredentials)) {
      return false;
    }
    MetricsRecordingCredentials other = (MetricsRecordingCredentials) obj;
    return Objects.equals(delegate, other.delegate);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(delegate);
  }

  @Override
  public String getAuthenticationType() {
    return delegate.getAuthenticationType();
  }

  @Override
  public String getUniverseDomain() throws IOException {
    return delegate.getUniverseDomain();
  }

  @Override
  public CredentialTypeForMetrics getMetricsCredentialType() {
    return delegate.getMetricsCredentialType();
  }

  @Override
  public boolean hasRequestMetadata() {
    return delegate.hasRequestMetadata();
  }

  @Override
  public boolean hasRequestMetadataOnly() {
    return delegate.hasRequestMetadataOnly();
  }

  @Override
  public @Nullable String getQuotaProjectId() {
    return delegate.getQuotaProjectId();
  }

  @Override
  public @Nullable String getProjectId() {
    return delegate.getProjectId();
  }

  @Override
  public boolean createScopedRequired() {
    return delegate.createScopedRequired();
  }

  @Override
  public GoogleCredentials createScoped(Collection<String> scopes) {
    return rewrap(delegate.createScoped(scopes));
  }

  @Override
  public GoogleCredentials createScoped(
      Collection<String> scopes, Collection<String> defaultScopes) {
    return rewrap(delegate.createScoped(scopes, defaultScopes));
  }

  @Override
  public GoogleCredentials createWithQuotaProject(@Nullable String quotaProject) {
    return rewrap(delegate.createWithQuotaProject(quotaProject));
  }

  @Override
  public GoogleCredentials createDelegated(String user) {
    return rewrap(delegate.createDelegated(user));
  }

  @Override
  public GoogleCredentials createWithCustomRetryStrategy(boolean defaultRetriesEnabled) {
    return rewrap(delegate.createWithCustomRetryStrategy(defaultRetriesEnabled));
  }

  @Override
  public Map<String, String> getCredentialInfo() {
    return delegate.getCredentialInfo();
  }

  @Override
  public GoogleCredentials.Builder toBuilder() {
    return delegate.toBuilder();
  }

  @Override
  public Map<String, List<String>> getRequestMetadata(@Nullable URI uri) throws IOException {
    return RefreshRecorder.call(recorder, () -> delegate.getRequestMetadata(uri));
  }

  @Override
  public void getRequestMetadata(
      @Nullable URI uri, Executor executor, RequestMetadataCallback callback) {
    RefreshRecorder.getRequestMetadata(recorder, delegate, uri, executor, callback);
  }

  @Override
  public void refresh() throws IOException {
    RefreshRecorder.run(recorder, delegate::refresh);
  }

  @Override
  public void refreshIfExpired() throws IOException {
    RefreshRecorder.run(recorder, delegate::refreshIfExpired);
  }

  private GoogleCredentials rewrap(GoogleCredentials updated) {
    if (updated == delegate) {
      return this;
    }
    RefreshRecorder r = recorder;
    if (r == null) {
      return updated;
    }
    return (GoogleCredentials) requireNonNull(wrap(updated, r.metrics));
  }

  /** Records refreshes of a plain {@link OAuth2Credentials} delegate. */
  private static final class RecordingOAuth2Credentials extends OAuth2Credentials {

    private static final long serialVersionUID = 1L;

    private final OAuth2Credentials delegate;
    private final transient @Nullable RefreshRecorder recorder;

    private RecordingOAuth2Credentials(OAuth2Credentials delegate, StorageClientMetrics metrics) {
      this.delegate = delegate;
      this.recorder = new RefreshRecorder(delegate, metrics);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
      if (this == obj) {
        return true;
      }
      if (!(obj instanceof RecordingOAuth2Credentials)) {
        return false;
      }
      return Objects.equals(delegate, ((RecordingOAuth2Credentials) obj).delegate);
    }

    @Override
    public int hashCode() {
      return Objects.hashCode(delegate);
    }

    @Override
    public String getAuthenticationType() {
      return delegate.getAuthenticationType();
    }

    @Override
    public String getUniverseDomain() throws IOException {
      return delegate.getUniverseDomain();
    }

    @Override
    public CredentialTypeForMetrics getMetricsCredentialType() {
      return delegate.getMetricsCredentialType();
    }

    @Override
    public boolean hasRequestMetadata() {
      return delegate.hasRequestMetadata();
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return delegate.hasRequestMetadataOnly();
    }

    @Override
    public OAuth2Credentials.Builder toBuilder() {
      return delegate.toBuilder();
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(@Nullable URI uri) throws IOException {
      return RefreshRecorder.call(recorder, () -> delegate.getRequestMetadata(uri));
    }

    @Override
    public void getRequestMetadata(
        @Nullable URI uri, Executor executor, RequestMetadataCallback callback) {
      RefreshRecorder.getRequestMetadata(recorder, delegate, uri, executor, callback);
    }

    @Override
    public void refresh() throws IOException {
      RefreshRecorder.run(recorder, delegate::refresh);
    }

    @Override
    public void refreshIfExpired() throws IOException {
      RefreshRecorder.run(recorder, delegate::refreshIfExpired);
    }
  }

  /**
   * Times calls on an {@link OAuth2Credentials} delegate and records them only when they install a
   * new access token or fail. A {@code null} recorder (after deserialization) passes calls through.
   */
  private static final class RefreshRecorder {
    private final OAuth2Credentials delegate;
    private final StorageClientMetrics metrics;
    private final AtomicReference<@Nullable AccessToken> lastObservedToken;
    private final Set<Throwable> recordedFailures =
        Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());

    private RefreshRecorder(OAuth2Credentials delegate, StorageClientMetrics metrics) {
      this.delegate = delegate;
      this.metrics = metrics;
      this.lastObservedToken = new AtomicReference<>(delegate.getAccessToken());
    }

    private static void run(@Nullable RefreshRecorder recorder, IoAction action)
        throws IOException {
      call(
          recorder,
          () -> {
            action.run();
            return null;
          });
    }

    private static <T extends @Nullable Object> T call(
        @Nullable RefreshRecorder recorder, IoSupplier<T> supplier) throws IOException {
      if (recorder == null) {
        return supplier.get();
      }
      Context otelContext = Context.current();
      AccessToken before = recorder.delegate.getAccessToken();
      long startNanos = recorder.metrics.getClock().nanoTime();
      try {
        T result = supplier.get();
        recorder.maybeRecordTokenChange(otelContext, startNanos, before);
        return result;
      } catch (IOException | RuntimeException e) {
        recorder.maybeRecordFailure(otelContext, startNanos, e);
        throw e;
      }
    }

    private static void getRequestMetadata(
        @Nullable RefreshRecorder recorder,
        OAuth2Credentials delegate,
        @Nullable URI uri,
        Executor executor,
        RequestMetadataCallback callback) {
      if (recorder == null) {
        delegate.getRequestMetadata(uri, executor, callback);
        return;
      }
      Context otelContext = Context.current();
      AccessToken before = recorder.delegate.getAccessToken();
      long startNanos = recorder.metrics.getClock().nanoTime();
      AtomicBoolean callbackInvoked = new AtomicBoolean(false);
      try {
        recorder.delegate.getRequestMetadata(
            uri,
            executor,
            new RequestMetadataCallback() {
              @Override
              public void onSuccess(Map<String, List<String>> metadata) {
                callbackInvoked.set(true);
                recorder.maybeRecordTokenChange(otelContext, startNanos, before);
                callback.onSuccess(metadata);
              }

              @Override
              public void onFailure(Throwable exception) {
                callbackInvoked.set(true);
                recorder.maybeRecordFailure(otelContext, startNanos, exception);
                callback.onFailure(exception);
              }
            });
      } catch (RuntimeException e) {
        if (!callbackInvoked.get()) {
          recorder.maybeRecordFailure(otelContext, startNanos, e);
        }
        throw e;
      }
    }

    // Reference equality matches compareAndSet: every refresh installs a new AccessToken instance,
    // even when its value and expiration equal the previous token's.
    private void maybeRecordTokenChange(
        Context otelContext, long startNanos, @Nullable AccessToken before) {
      AccessToken after = delegate.getAccessToken();
      if (after == null || before == after) {
        return;
      }
      while (true) {
        AccessToken prev = lastObservedToken.get();
        if (prev == after || delegate.getAccessToken() != after) {
          return;
        }
        if (lastObservedToken.compareAndSet(prev, after)) {
          recordDuration(metrics, otelContext, startNanos, StorageErrorTypeMapper.STATUS_OK);
          return;
        }
      }
    }

    // Static non-refreshable credentials (e.g., GoogleCredentials.create(null)) throw
    // IllegalStateException on probes and must not emit spurious AUTHENTICATION_ERROR metrics.
    // CancellationException extends IllegalStateException and must still be recorded.
    private void maybeRecordFailure(Context otelContext, long startNanos, Throwable t) {
      if (t instanceof IllegalStateException && !(t instanceof CancellationException)) {
        return;
      }
      // Coalesced waiters of one OAuth2Credentials refresh task all receive the same Throwable.
      // A weak-keyed identity set prevents an intervening failed retry from causing remaining
      // waiters to double-record the first failure, while letting GC reclaim past failures.
      if (!recordedFailures.add(t)) {
        return;
      }
      recordDuration(metrics, otelContext, startNanos, StorageErrorTypeMapper.mapAuthErrorType(t));
    }
  }

  private static void recordDuration(
      StorageClientMetrics metrics, Context otelContext, long startNanos, String errorType) {
    double durationSeconds = (metrics.getClock().nanoTime() - startNanos) / 1_000_000_000.0;
    metrics.recordCredentialRefreshDuration(otelContext, durationSeconds, errorType);
  }

  private static final class TokenRefreshRecordingTransportFactory implements HttpTransportFactory {
    private final HttpTransportFactory delegate;
    private final StorageClientMetrics metrics;

    private TokenRefreshRecordingTransportFactory(
        HttpTransportFactory delegate, StorageClientMetrics metrics) {
      this.delegate = delegate;
      this.metrics = metrics;
    }

    @Override
    public HttpTransport create() {
      return new TokenRefreshRecordingTransport(delegate.create(), metrics);
    }
  }

  /** Records metadata-server access token requests; other requests pass through unchanged. */
  private static final class TokenRefreshRecordingTransport
      extends StorageHttpMetricsInterceptor.ForwardingHttpTransport {
    private final StorageClientMetrics metrics;
    private final String tokenUrl = ComputeEngineCredentials.getTokenServerEncodedUrl();

    private TokenRefreshRecordingTransport(HttpTransport delegate, StorageClientMetrics metrics) {
      super(delegate);
      this.metrics = metrics;
    }

    @Override
    protected LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
      LowLevelHttpRequest request = super.buildRequest(method, url);
      return isTokenUrl(url) ? new TokenRefreshRecordingRequest(request, metrics) : request;
    }

    // Scoped and DirectPath ALTS refreshes append query parameters such as ?scopes= or
    // ?transport=alts.
    private boolean isTokenUrl(String url) {
      return url.startsWith(tokenUrl)
          && (url.length() == tokenUrl.length() || url.charAt(tokenUrl.length()) == '?');
    }
  }

  private static final class TokenRefreshRecordingRequest
      extends StorageHttpMetricsInterceptor.ForwardingLowLevelHttpRequest {
    private final StorageClientMetrics metrics;

    private TokenRefreshRecordingRequest(
        LowLevelHttpRequest delegateRequest, StorageClientMetrics metrics) {
      super(delegateRequest);
      this.metrics = metrics;
    }

    @Override
    public @Nullable LowLevelHttpResponse execute() throws IOException {
      Context otelContext = Context.current();
      long startNanos = metrics.getClock().nanoTime();
      LowLevelHttpResponse response = null;
      int statusCode;
      try {
        response = super.execute();
        statusCode = response != null ? response.getStatusCode() : 0;
      } catch (IOException | RuntimeException e) {
        disconnectSuppressing(response, e);
        try {
          recordDuration(
              metrics, otelContext, startNanos, StorageErrorTypeMapper.mapAuthErrorType(e));
        } catch (Throwable suppressed) {
          e.addSuppressed(suppressed);
        }
        throw e;
      } catch (Error e) {
        disconnectSuppressing(response, e);
        throw e;
      }
      // ComputeEngineCredentials reads the status itself and fails the refresh on any non-200.
      try {
        recordDuration(
            metrics,
            otelContext,
            startNanos,
            statusCode == HttpStatusCodes.STATUS_CODE_OK
                ? StorageErrorTypeMapper.STATUS_OK
                : StorageErrorTypeMapper.STATUS_AUTHENTICATION_ERROR);
      } catch (Throwable t) {
        disconnectSuppressing(response, t);
        throw t;
      }
      return response;
    }
  }

  @FunctionalInterface
  private interface IoSupplier<T extends @Nullable Object> {
    T get() throws IOException;
  }

  @FunctionalInterface
  private interface IoAction {
    void run() throws IOException;
  }
}

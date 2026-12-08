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

import com.google.api.core.ApiClock;
import com.google.auth.CredentialTypeForMetrics;
import com.google.auth.Credentials;
import com.google.auth.RequestMetadataCallback;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GdchCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.common.annotations.VisibleForTesting;
import io.opentelemetry.context.Context;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Package-private {@link GoogleCredentials} decorator that records {@code
 * gcp.storage.client.auth.credential_refresh.duration} for blocking token acquisitions and
 * refreshes while preserving {@code instanceof GoogleCredentials} (for gRPC {@code
 * PRIVACY_AND_INTEGRITY}) and {@code QuotaProjectIdProvider}. Cached and non-blocking {@code STALE}
 * async lookups are skipped; concurrent coalesced successful refreshes are deduplicated while
 * failures are recorded per waiter.
 */
@NullMarked
final class MetricsRecordingCredentials extends GoogleCredentials {

  private static final long serialVersionUID = 1L;
  private static final String APP_ENGINE_CREDENTIALS_CLASS =
      "com.google.auth.appengine.AppEngineCredentials";
  private static final String LEGACY_APP_ENGINE_CREDENTIALS_CLASS =
      "com.google.auth.oauth2.AppEngineCredentials";

  private final GoogleCredentials delegate;
  private final transient @Nullable StorageClientMetrics metrics;
  private final transient @Nullable ApiClock clock;
  private transient AtomicReference<@Nullable AccessToken> lastObservedToken;

  private MetricsRecordingCredentials(
      GoogleCredentials delegate, StorageClientMetrics metrics, ApiClock clock) {
    this.delegate = requireNonNull(delegate, "delegate cannot be null");
    this.metrics = requireNonNull(metrics, "metrics cannot be null");
    this.clock = requireNonNull(clock, "clock cannot be null");
    this.lastObservedToken = new AtomicReference<>(delegate.getAccessToken());
  }

  static @Nullable Credentials wrap(
      @Nullable Credentials credentials, @Nullable StorageClientMetrics metrics, ApiClock clock) {
    if (!(credentials instanceof GoogleCredentials)
        || credentials instanceof GdchCredentials
        || (credentials instanceof ServiceAccountCredentials
            && ((ServiceAccountCredentials) credentials).getScopes().isEmpty())
        || credentials instanceof MetricsRecordingCredentials
        || metrics == null
        || metrics.getCredentialRefreshDuration() == null) {
      return credentials;
    }
    String className = credentials.getClass().getName();
    if (APP_ENGINE_CREDENTIALS_CLASS.equals(className)
        || LEGACY_APP_ENGINE_CREDENTIALS_CLASS.equals(className)) {
      return credentials;
    }
    return new MetricsRecordingCredentials((GoogleCredentials) credentials, metrics, clock);
  }

  @VisibleForTesting
  @Nullable ApiClock getClock() {
    return clock;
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
  public GoogleCredentials createWithQuotaProject(String quotaProject) {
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
    return runRecorded(() -> delegate.getRequestMetadata(uri));
  }

  @Override
  public void getRequestMetadata(
      @Nullable URI uri, Executor executor, RequestMetadataCallback callback) {
    StorageClientMetrics m = this.metrics;
    ApiClock c = this.clock;
    if (m == null || c == null) {
      delegate.getRequestMetadata(uri, executor, callback);
      return;
    }
    Context otelContext = Context.current();
    AccessToken before = delegate.getAccessToken();
    long startNanos = c.nanoTime();
    AtomicBoolean callbackInvoked = new AtomicBoolean(false);
    try {
      delegate.getRequestMetadata(
          uri,
          executor,
          new RequestMetadataCallback() {
            @Override
            public void onSuccess(Map<String, List<String>> metadata) {
              callbackInvoked.set(true);
              maybeRecordTokenChange(m, c, otelContext, startNanos, before);
              callback.onSuccess(metadata);
            }

            @Override
            public void onFailure(Throwable exception) {
              callbackInvoked.set(true);
              maybeRecordFailure(m, c, otelContext, startNanos, exception);
              callback.onFailure(exception);
            }
          });
    } catch (RuntimeException e) {
      if (!callbackInvoked.get()) {
        maybeRecordFailure(m, c, otelContext, startNanos, e);
      }
      throw e;
    }
  }

  @Override
  public void refresh() throws IOException {
    runRecorded(delegate::refresh);
  }

  @Override
  public void refreshIfExpired() throws IOException {
    runRecorded(delegate::refreshIfExpired);
  }

  private void runRecorded(IoAction action) throws IOException {
    runRecorded(
        () -> {
          action.run();
          return null;
        });
  }

  private <T extends @Nullable Object> T runRecorded(IoSupplier<T> supplier) throws IOException {
    StorageClientMetrics m = this.metrics;
    ApiClock c = this.clock;
    if (m == null || c == null) {
      return supplier.get();
    }
    Context otelContext = Context.current();
    AccessToken before = delegate.getAccessToken();
    long startNanos = c.nanoTime();
    try {
      T result = supplier.get();
      maybeRecordTokenChange(m, c, otelContext, startNanos, before);
      return result;
    } catch (IOException | RuntimeException e) {
      maybeRecordFailure(m, c, otelContext, startNanos, e);
      throw e;
    }
  }

  // Static non-refreshable credentials (e.g., GoogleCredentials.create(null)) throw
  // IllegalStateException on probes and must not emit spurious AUTHENTICATION_ERROR metrics.
  // CancellationException extends IllegalStateException and must still be recorded.
  private static void maybeRecordFailure(
      StorageClientMetrics m, ApiClock c, Context otelContext, long startNanos, Throwable t) {
    if (!(t instanceof IllegalStateException) || t instanceof CancellationException) {
      record(m, c, otelContext, startNanos, StorageErrorTypeMapper.mapAuthErrorType(t));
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

  private GoogleCredentials rewrap(GoogleCredentials updated) {
    if (updated == delegate) {
      return this;
    }
    StorageClientMetrics m = this.metrics;
    ApiClock c = this.clock;
    if (m == null || c == null) {
      return updated;
    }
    return (GoogleCredentials) requireNonNull(wrap(updated, m, c));
  }

  private void maybeRecordTokenChange(
      StorageClientMetrics m,
      ApiClock c,
      Context otelContext,
      long startNanos,
      @Nullable AccessToken before) {
    AccessToken after = delegate.getAccessToken();
    if (after == null || Objects.equals(before, after)) {
      return;
    }
    while (true) {
      AccessToken prev = lastObservedToken.get();
      if (Objects.equals(prev, after) || !Objects.equals(delegate.getAccessToken(), after)) {
        return;
      }
      if (lastObservedToken.compareAndSet(prev, after)) {
        record(m, c, otelContext, startNanos, StorageErrorTypeMapper.STATUS_OK);
        return;
      }
    }
  }

  private static void record(
      StorageClientMetrics m, ApiClock c, Context otelContext, long startNanos, String errorType) {
    double durationSeconds = Math.max(0L, c.nanoTime() - startNanos) / 1_000_000_000.0;
    m.recordCredentialRefreshDuration(otelContext, durationSeconds, errorType);
  }

  private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
    in.defaultReadObject();
    this.lastObservedToken = new AtomicReference<>(delegate.getAccessToken());
  }
}

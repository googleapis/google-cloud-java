/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigtable.data.v2.internal.compat.ops;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.auth.Credentials;
import com.google.bigtable.v2.ClientConfiguration;
import com.google.bigtable.v2.SessionClientConfiguration;
import com.google.bigtable.v2.SessionDiversionConfiguration;
import com.google.bigtable.v2.SessionDiversionConfiguration.PerScopeDiversion;
import com.google.bigtable.v2.SessionScopeDiversionConfiguration;
import com.google.bigtable.v2.TelemetryConfiguration;
import com.google.cloud.bigtable.data.v2.internal.compat.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.DebugTagTracer;
import com.google.cloud.bigtable.data.v2.internal.util.ClientConfigurationManager;
import com.google.cloud.bigtable.data.v2.internal.util.SessionScope;
import io.grpc.Context;
import io.grpc.Deadline;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DivertingUnaryCallableTest {

  private ClientConfigurationManager configManager;
  private RecordingCallable<String, String> classic;
  private RecordingShim<String, String> experimental;
  private RecordingDebugTagTracer tracer;

  @BeforeEach
  void setUp() {
    configManager = mock(ClientConfigurationManager.class);
    stubGlobalDiversion(1.0f);
    classic = new RecordingCallable<>(ApiFutures.immediateFuture("classic"));
    experimental = new RecordingShim<>();
    tracer = new RecordingDebugTagTracer();
  }

  @Test
  void perRpcCredentials_fallsBackToClassicAndRecordsTag() throws Exception {
    DivertingUnaryCallable<String, String> callable = callable();
    GrpcCallContext ctx = GrpcCallContext.createDefault().withCredentials(new FakeCredentials());

    ApiFuture<String> result = callable.futureCall("req", ctx);

    assertThat(result.get()).isEqualTo("classic");
    assertThat(classic.capturedContexts).hasSize(1);
    assertThat(classic.capturedContexts.get(0)).isSameInstanceAs(ctx);
    assertThat(experimental.callCount).isEqualTo(0);
    assertThat(tracer.tags).containsExactly("per_rpc_credentials_session_fallback");
  }

  @Test
  void noPerRpcCredentials_routesToExperimental() {
    DivertingUnaryCallable<String, String> callable = callable();
    GrpcCallContext ctx = GrpcCallContext.createDefault();

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", ctx);

    assertThat(classic.capturedContexts).isEmpty();
    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(tracer.tags).isEmpty();
  }

  @Test
  void nullContext_routesToExperimental() {
    DivertingUnaryCallable<String, String> callable = callable();

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", null);

    assertThat(classic.capturedContexts).isEmpty();
    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(tracer.tags).isEmpty();
  }

  @Test
  void sessionLoadZero_routesToClassicWithoutCredentialsCheck() throws Exception {
    stubSessionLoad(0.0f);
    DivertingUnaryCallable<String, String> callable = callable();
    GrpcCallContext ctx = GrpcCallContext.createDefault();

    ApiFuture<String> result = callable.futureCall("req", ctx);

    assertThat(result.get()).isEqualTo("classic");
    assertThat(classic.capturedContexts).hasSize(1);
    assertThat(experimental.callCount).isEqualTo(0);
    assertThat(tracer.tags).isEmpty();
  }

  @Test
  void globalDiversion_usesGlobalSessionLoad() {
    stubGlobalDiversion(1.0f);
    DivertingUnaryCallable<String, String> callable = callable();

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(experimental.callCount).isEqualTo(1);
  }

  @Test
  void globalDiversionZero_routesToClassic() throws Exception {
    stubGlobalDiversion(0.0f);
    DivertingUnaryCallable<String, String> callable = callable();

    ApiFuture<String> result = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(result.get()).isEqualTo("classic");
    assertThat(experimental.callCount).isEqualTo(0);
  }

  @Test
  void perScopeDiversion_matchingScope_routesToExperimental() {
    stubPerScopeDiversion(SessionScope.READ_ROW.getKey(), 1.0f);
    DivertingUnaryCallable<String, String> callable = callable();

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(experimental.callCount).isEqualTo(1);
  }

  @Test
  void noDiversionConfig_flatSessionLoadIgnored() throws Exception {
    stubSessionLoad(1.0f);
    for (SessionScope scope : SessionScope.values()) {
      DivertingUnaryCallable<String, String> callable = callable(scope);

      ApiFuture<String> result = callable.futureCall("req", GrpcCallContext.createDefault());

      assertThat(result.get()).isEqualTo("classic");
      assertThat(experimental.callCount).isEqualTo(0);
    }
  }

  @Test
  void perScopeDiversion_nonMatchingScope_routesToClassic() throws Exception {
    stubPerScopeDiversion(SessionScope.MUTATE_ROW.getKey(), 1.0f);
    DivertingUnaryCallable<String, String> callable = callable();

    ApiFuture<String> result = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(result.get()).isEqualTo("classic");
    assertThat(experimental.callCount).isEqualTo(0);
  }

  @Test
  void ambientDeadlineLongerThanDefaultTimeout_usesDefaultTimeout() {
    DivertingUnaryCallable<String, String> callable = callable();
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx =
        Context.current().withDeadlineAfter(60, TimeUnit.SECONDS, scheduler)) {
      ctx.run(
          () -> {
            @SuppressWarnings("unused")
            ApiFuture<?> ignored = callable.futureCall("req", null);
          });
    } finally {
      scheduler.shutdownNow();
    }

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(10);
  }

  @Test
  void stubZeroTotalTimeoutWithInitialRpcTimeout_usesDerivedTimeout() {
    RetrySettings stubSettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(500))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(500))
            .build();
    Duration defaultTimeout = Duration.ofMinutes(10);
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.READ_ROW, Util.extractTimeout(stubSettings), defaultTimeout);

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.MILLISECONDS)).isGreaterThan(0);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.MILLISECONDS)).isAtMost(500);
  }

  @Test
  void stubZeroTotalAndInitialTimeout_usesDefaultTimeoutWhenNoAmbientDeadline() {
    Duration defaultTimeout = Duration.ofSeconds(60);
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.MUTATE_ROW, null, defaultTimeout);

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isGreaterThan(50);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(60);
  }

  @Test
  void perCallRetrySettings_overridesStubTimeout() {
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.READ_ROW, Duration.ofMinutes(10), Duration.ofMinutes(10));
    RetrySettings perCallSettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofMillis(400))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(400))
            .build();
    GrpcCallContext ctx = GrpcCallContext.createDefault().withRetrySettings(perCallSettings);

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", ctx);

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.MILLISECONDS)).isGreaterThan(0);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.MILLISECONDS)).isAtMost(400);
  }

  @Test
  void stubZeroTotalTimeoutMultiAttemptExceedingDefaultTimeout_notShrunk() {
    RetrySettings stubSettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(5)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .build();
    Duration defaultTimeout = Duration.ofSeconds(60);
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.MUTATE_ROW, Util.extractTimeout(stubSettings), defaultTimeout);

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isGreaterThan(90);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(100);
  }

  @Test
  void perCallRetrySettings_longerThanStubAndDefaultTimeout_notShrunk() {
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.MUTATE_ROW, Duration.ofSeconds(5), Duration.ofSeconds(60));
    RetrySettings perCallSettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(5)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .build();
    GrpcCallContext ctx = GrpcCallContext.createDefault().withRetrySettings(perCallSettings);

    @SuppressWarnings("unused")
    ApiFuture<?> ignored = callable.futureCall("req", ctx);

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isGreaterThan(90);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(100);
  }

  @Test
  void stubZeroTotalAndInitialTimeout_ambientLongerThanDefaultTimeout_usesAmbientDeadline() {
    DivertingUnaryCallable<String, String> callable =
        callable(SessionScope.CHECK_AND_MUTATE_ROW, null, Duration.ofSeconds(20));
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    try (Context.CancellableContext ctx =
        Context.current().withDeadlineAfter(60, TimeUnit.SECONDS, scheduler)) {
      ctx.run(
          () -> {
            @SuppressWarnings("unused")
            ApiFuture<?> ignored = callable.futureCall("req", GrpcCallContext.createDefault());
          });
    } finally {
      scheduler.shutdownNow();
    }

    assertThat(experimental.callCount).isEqualTo(1);
    assertThat(experimental.lastDeadline).isNotNull();
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isGreaterThan(50);
    assertThat(experimental.lastDeadline.timeRemaining(TimeUnit.SECONDS)).isAtMost(60);
  }

  @Test
  void constructor_invalidTimeouts_throwException() {
    assertThrows(NullPointerException.class, () -> callable(SessionScope.READ_ROW, null, null));
    assertThrows(
        IllegalArgumentException.class, () -> callable(SessionScope.READ_ROW, null, Duration.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> callable(SessionScope.READ_ROW, null, Duration.ofNanos(-1)));
    assertThrows(
        IllegalArgumentException.class,
        () -> callable(SessionScope.READ_ROW, Duration.ZERO, Duration.ofMinutes(10)));
    assertThrows(
        IllegalArgumentException.class,
        () -> callable(SessionScope.READ_ROW, Duration.ofNanos(-1), Duration.ofMinutes(10)));

    assertThat(callable(SessionScope.READ_ROW, null, Duration.ofMinutes(10))).isNotNull();
  }

  // --- helpers ---

  private DivertingUnaryCallable<String, String> callable() {
    return callable(SessionScope.READ_ROW);
  }

  private DivertingUnaryCallable<String, String> callable(SessionScope scope) {
    return callable(scope, Duration.ofSeconds(10), Duration.ofMinutes(10));
  }

  private DivertingUnaryCallable<String, String> callable(
      SessionScope scope, @Nullable Duration stubTimeout, Duration defaultTimeout) {
    return new DivertingUnaryCallable<>(
        configManager, classic, experimental, stubTimeout, defaultTimeout, tracer, scope);
  }

  private void stubSessionLoad(float load) {
    ClientConfiguration config =
        ClientConfiguration.newBuilder()
            .setSessionConfiguration(SessionClientConfiguration.newBuilder().setSessionLoad(load))
            .build();
    when(configManager.getClientConfiguration()).thenReturn(config);
  }

  private void stubGlobalDiversion(float load) {
    ClientConfiguration config =
        ClientConfiguration.newBuilder()
            .setSessionConfiguration(
                SessionClientConfiguration.newBuilder()
                    .setSessionDiversionConfiguration(
                        SessionDiversionConfiguration.newBuilder()
                            .setGlobalDiversion(
                                SessionScopeDiversionConfiguration.newBuilder()
                                    .setSessionLoad(load))))
            .build();
    when(configManager.getClientConfiguration()).thenReturn(config);
  }

  private void stubPerScopeDiversion(String scopeKey, float load) {
    ClientConfiguration config =
        ClientConfiguration.newBuilder()
            .setSessionConfiguration(
                SessionClientConfiguration.newBuilder()
                    .setSessionDiversionConfiguration(
                        SessionDiversionConfiguration.newBuilder()
                            .setPerScopeDiversion(
                                PerScopeDiversion.newBuilder()
                                    .putScopeDiversions(
                                        scopeKey,
                                        SessionScopeDiversionConfiguration.newBuilder()
                                            .setSessionLoad(load)
                                            .build()))))
            .build();
    when(configManager.getClientConfiguration()).thenReturn(config);
  }

  private static class RecordingCallable<ReqT, RespT> extends UnaryCallable<ReqT, RespT> {
    final List<ApiCallContext> capturedContexts = new ArrayList<>();
    private final ApiFuture<RespT> response;

    RecordingCallable(ApiFuture<RespT> response) {
      this.response = response;
    }

    @Override
    public ApiFuture<RespT> futureCall(ReqT request, ApiCallContext context) {
      capturedContexts.add(context);
      return response;
    }
  }

  private static class RecordingShim<ReqT, RespT> implements UnaryShim<ReqT, RespT> {
    int callCount;
    Deadline lastDeadline;

    @Override
    public CompletableFuture<RespT> call(ReqT request, Deadline deadline) {
      callCount++;
      lastDeadline = deadline;
      return new CompletableFuture<>(); // never completes — test doesn't wait on it
    }

    @Override
    public void close() {}
  }

  private static class FakeCredentials extends Credentials {
    @Override
    public String getAuthenticationType() {
      return "fake";
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) throws IOException {
      return Collections.emptyMap();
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
    public void refresh() {}
  }

  private static class RecordingDebugTagTracer extends DebugTagTracer {
    final List<String> tags = new ArrayList<>();

    @Override
    public void record(TelemetryConfiguration.Level level, String tag) {
      tags.add(tag);
    }

    @Override
    public void setClientConfigurationManager(ClientConfigurationManager manager) {}
  }
}

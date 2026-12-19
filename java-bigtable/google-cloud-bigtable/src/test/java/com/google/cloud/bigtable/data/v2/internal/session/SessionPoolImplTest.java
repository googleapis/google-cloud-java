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
package com.google.cloud.bigtable.data.v2.internal.session;

import static com.google.cloud.bigtable.data.v2.internal.test_helpers.VRpcResultSubject.assertThat;
import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.longThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.bigtable.v2.CloseSessionRequest;
import com.google.bigtable.v2.CloseSessionRequest.CloseSessionReason;
import com.google.bigtable.v2.FeatureFlags;
import com.google.bigtable.v2.HeartbeatResponse;
import com.google.bigtable.v2.OpenFakeSessionRequest;
import com.google.bigtable.v2.OpenFakeSessionRequest.Action;
import com.google.bigtable.v2.OpenFakeSessionRequest.ActionList;
import com.google.bigtable.v2.OpenFakeSessionRequest.StreamError;
import com.google.bigtable.v2.OpenSessionRequest;
import com.google.bigtable.v2.OpenSessionResponse;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import com.google.bigtable.v2.SessionClientConfiguration.ChannelPoolConfiguration;
import com.google.bigtable.v2.SessionClientConfiguration.SessionPoolConfiguration;
import com.google.bigtable.v2.SessionFakeScriptedRequest;
import com.google.bigtable.v2.SessionFakeScriptedResponse;
import com.google.bigtable.v2.SessionRefreshConfig;
import com.google.bigtable.v2.SessionRequest;
import com.google.bigtable.v2.SessionResponse;
import com.google.bigtable.v2.VirtualRpcResponse;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.api.UnaryResponseFuture;
import com.google.cloud.bigtable.data.v2.internal.api.VRpcException;
import com.google.cloud.bigtable.data.v2.internal.channels.ChannelPool;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import com.google.cloud.bigtable.data.v2.internal.channels.SingleChannelPool;
import com.google.cloud.bigtable.data.v2.internal.csm.Metrics;
import com.google.cloud.bigtable.data.v2.internal.csm.NoopMetrics;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.VRpcTracer;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcCallContext;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.session.Session.SessionState;
import com.google.cloud.bigtable.data.v2.internal.session.SessionList.SessionHandle;
import com.google.cloud.bigtable.data.v2.internal.session.fake.DirectSessionStream;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeClock;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeServiceBuilder;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeSessionService;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeTicker;
import com.google.cloud.bigtable.data.v2.internal.session.fake.PeerInfoInterceptor;
import com.google.cloud.bigtable.data.v2.internal.util.ClientConfigurationManager;
import com.google.common.base.Suppliers;
import com.google.common.truth.Correspondence;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.ByteString;
import com.google.protobuf.Message;
import com.google.protobuf.util.Durations;
import com.google.rpc.Code;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Context;
import io.grpc.Deadline;
import io.grpc.ForwardingClientCall.SimpleForwardingClientCall;
import io.grpc.ForwardingClientCallListener.SimpleForwardingClientCallListener;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.LongPredicate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@Timeout(30)
@ExtendWith(MockitoExtension.class)
public class SessionPoolImplTest {
  private static final ClientInfo CLIENT_INFO =
      ClientInfo.builder()
          .setAppProfileId("default")
          .setInstanceName(InstanceName.parse("projects/fake-project/instances/fake-instance"))
          .build();

  private static Correspondence<SessionRequest, OpenSessionRequest>
      OPEN_SESSION_REQUEST_CORRESPONDENCE =
          Correspondence.transforming(SessionRequest::getOpenSession, "open session");

  private ScheduledExecutorService executor;
  private HashedWheelTimer testTimer;

  @Mock(answer = Answers.RETURNS_DEEP_STUBS)
  private Metrics metrics;

  @Mock private ClientConfigurationManager configManager;

  private Server server;
  private final VRpcTracer vrpcTracer = NoopMetrics.NoopVrpcTracer.INSTANCE;
  private ChannelPool channelPool;
  private SessionPoolImpl<OpenFakeSessionRequest> sessionPool;
  private FakeSessionService fakeService;
  private HeaderInterceptor headerInterceptor;

  @BeforeEach
  void setUp() throws IOException {
    executor = Executors.newScheduledThreadPool(4);
    testTimer = new HashedWheelTimer("test-timer");
    fakeService = new FakeSessionService(executor);
    headerInterceptor = new HeaderInterceptor();
    server =
        FakeServiceBuilder.create(fakeService)
            .intercept(new PeerInfoInterceptor())
            .intercept(headerInterceptor)
            .start();

    channelPool =
        new SingleChannelPool(
            Suppliers.ofInstance(
                Grpc.newChannelBuilderForAddress(
                        "localhost", server.getPort(), InsecureChannelCredentials.create())
                    .build()));
    channelPool.start();

    ClientConfigurationManager.ListenerHandle listenerHandle =
        Mockito.mock(ClientConfigurationManager.ListenerHandle.class);
    when(configManager.getClientConfiguration())
        .thenReturn(ClientConfigurationManager.loadDefault());
    when(configManager.addListener(any(), any())).thenReturn(listenerHandle);
    doNothing().when(listenerHandle).close();

    sessionPool =
        new SessionPoolImpl<>(
            metrics,
            FeatureFlags.getDefaultInstance(),
            CLIENT_INFO,
            configManager,
            channelPool,
            CallOptions.DEFAULT,
            FakeDescriptor.FAKE_SESSION,
            "fake-pool",
            testTimer,
            MoreExecutors.directExecutor());
  }

  @AfterEach
  void tearDown() throws InterruptedException {
    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("close session")
            .build());
    // Wait for sessions to drain before stopping the shared timer.
    sessionPool.awaitTerminated(Duration.ofSeconds(10));
    channelPool.close();
    // channel gets shutdown in channelPool.close()
    server.shutdownNow();
    executor.shutdownNow();
    testTimer.stop();
  }

  @Test
  public void consecutiveFailuresTest() {
    com.google.rpc.Status errorStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(Code.INTERNAL_VALUE)
            .setMessage("fake internal error")
            .build();

    OpenFakeSessionRequest request =
        OpenFakeSessionRequest.newBuilder()
            .setStreamError(
                StreamError.newBuilder()
                    .setStatus(errorStatus)
                    .setDelay(Durations.fromMillis(0))
                    .build())
            .build();
    sessionPool.start(request, new Metadata());

    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpc.VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        f);

    VRpcException exception =
        (VRpcException) assertThrows(ExecutionException.class, f::get).getCause();
    assertThat(exception)
        .hasMessageThat()
        .contains(
            "INTERNAL: Session failed with consecutive failures. Most recent server status:"
                + " Status{code=INTERNAL, description=fake internal error. PeerInfo:"
                + " transport_type: TRANSPORT_TYPE_SESSION_UNKNOWN, cause=null}");
  }

  @Test
  void pendingVRpcDrainTest() throws ExecutionException, InterruptedException, TimeoutException {
    // delay all messages to force the first vrpc to be queued

    SessionPool<OpenFakeSessionRequest> testSessionPool = null;

    // Create a channel that will delay all response messages by 10ms
    try (ChannelPool delayedPool =
        new SingleChannelPool(
            Suppliers.ofInstance(
                Grpc.newChannelBuilderForAddress(
                        "localhost", server.getPort(), InsecureChannelCredentials.create())
                    .intercept(new DelayedClientInterceptor(Duration.ofMillis(10)))
                    .build()))) {

      delayedPool.start();

      // wrap it with a session pool
      testSessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              delayedPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool",
              testTimer,
              MoreExecutors.directExecutor());

      // session ack should be delayed by at least 10ms
      testSessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

      // Start a vRpc that will be put in the pending queue due to slow session start
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
          testSessionPool.newCall(FakeDescriptor.SCRIPTED);
      CompletableFuture<VRpcResult> resultFuture = new CompletableFuture<>();
      vrpc.start(
          SessionFakeScriptedRequest.getDefaultInstance(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.SECONDS), true, vrpcTracer),
          new VRpc.VRpcListener<SessionFakeScriptedResponse>() {
            @Override
            public void onMessage(SessionFakeScriptedResponse msg) {}

            @Override
            public void onClose(VRpcResult result) {
              resultFuture.complete(result);
            }
          });

      // Ensure that the rpc eventually succeeded
      VRpcResult result = resultFuture.get(1, TimeUnit.MINUTES);
      assertThat(result).isOk();

    } finally {
      if (testSessionPool != null) {
        testSessionPool.close(CloseSessionRequest.getDefaultInstance());
      }
    }
  }

  @Test
  void awaitTerminatedReturnsTrueWhenPoolIsEmpty() throws InterruptedException {
    // A pool that was never started has no sessions; close() should complete drainedFuture
    // immediately and awaitTerminated should return true without blocking.
    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("empty pool")
            .build());
    assertThat(sessionPool.awaitTerminated(Duration.ofMillis(100))).isTrue();
  }

  @Test
  void awaitTerminatedReturnsTrueAfterSessionsDrain()
      throws InterruptedException, ExecutionException, TimeoutException {
    // Start a real session, issue + complete a vRPC so the session is fully open, then close
    // the pool and verify awaitTerminated returns true (sessions cleanly drained).
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> resultFuture = new UnaryResponseFuture<>();
    vrpc.start(
        SessionFakeScriptedRequest.getDefaultInstance(),
        VRpcCallContext.create(Deadline.after(10, TimeUnit.SECONDS), true, vrpcTracer),
        resultFuture);
    resultFuture.get(10, TimeUnit.SECONDS);

    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("after drain")
            .build());

    assertThat(sessionPool.awaitTerminated(Duration.ofSeconds(10))).isTrue();
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void goAwayOnClosedPoolDoesNotCreateReplacementSession() throws Exception {
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

    long deadlineNano = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    while (System.nanoTime() < deadlineNano) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() == 5) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(20);
    }

    SessionHandle handle;
    poolLock.lock();
    try {
      handle = sessionPool.sessions.getAllSessions().iterator().next();
    } finally {
      poolLock.unlock();
    }

    int openCountBeforeClose = fakeService.getOpenRequestCount().get();
    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("closed before goaway")
            .build());

    java.lang.reflect.Method onSessionGoAway =
        SessionPoolImpl.class.getDeclaredMethod(
            "onSessionGoAway", SessionHandle.class, com.google.bigtable.v2.GoAwayResponse.class);
    onSessionGoAway.setAccessible(true);
    onSessionGoAway.invoke(
        sessionPool, handle, com.google.bigtable.v2.GoAwayResponse.getDefaultInstance());

    assertThat(fakeService.getOpenRequestCount().get()).isEqualTo(openCountBeforeClose);
  }

  @Test
  void closeCancelsInFlightVRpcAndDrains() throws InterruptedException {
    // Park the session-open response in the client interceptor so the vRPC cannot drain to a
    // ready session and sits in pendingRpcs. Then close the pool and verify (a) the queued
    // vRPC's listener gets a CANCELLED onClose with the "SessionPool closed:" description from
    // SessionPoolImpl.close()'s cancellation loop, (b) awaitTerminated returns true (the
    // OPENING session is driven to CLOSED by sessions.close(req), not parked until the
    // closeTimeout tick), and (c) no second onClose arrives once the delayed responses finally
    // flush past the interceptor.
    SessionPool<OpenFakeSessionRequest> testSessionPool = null;
    try (ChannelPool delayedPool =
        new SingleChannelPool(
            Suppliers.ofInstance(
                Grpc.newChannelBuilderForAddress(
                        "localhost", server.getPort(), InsecureChannelCredentials.create())
                    .intercept(new DelayedClientInterceptor(Duration.ofMillis(100)))
                    .build()))) {

      delayedPool.start();

      testSessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              delayedPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool-in-flight",
              testTimer,
              MoreExecutors.directExecutor());

      testSessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
          testSessionPool.newCall(FakeDescriptor.SCRIPTED);
      CopyOnWriteArrayList<VRpcResult> closes = new CopyOnWriteArrayList<>();
      CountDownLatch firstClose = new CountDownLatch(1);
      Duration deadline = Duration.ofSeconds(10);
      vrpc.start(
          SessionFakeScriptedRequest.getDefaultInstance(),
          VRpcCallContext.create(
              Deadline.after(deadline.toMillis(), TimeUnit.MILLISECONDS), true, vrpcTracer),
          new VRpc.VRpcListener<SessionFakeScriptedResponse>() {
            @Override
            public void onMessage(SessionFakeScriptedResponse msg) {}

            @Override
            public void onClose(VRpcResult result) {
              closes.add(result);
              firstClose.countDown();
            }
          });

      // vRPC is now queued in pendingRpcs behind the parked session-open. Close the pool.
      testSessionPool.close(
          CloseSessionRequest.newBuilder()
              .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
              .setDescription("close while in flight")
              .build());

      // Cancellation hops through the vRPC's per-op SerializingExecutor — not the gRPC
      // listener thread — so it should arrive promptly even while the interceptor is asleep.
      assertThat(firstClose.await(2, TimeUnit.SECONDS)).isTrue();
      assertThat(closes).hasSize(1);
      VRpcResult result = closes.get(0);
      assertThat(result).status().code().isEqualTo(Status.Code.CANCELLED);
      assertThat(result).status().description().contains("SessionPool closed:");

      // OPENING session drains via sessions.close(req) once the delayed onMessages flush.
      assertThat(testSessionPool.awaitTerminated(Duration.ofSeconds(10))).isTrue();

      // Regression guard: the delayed session-open responses arriving post-cancellation must
      // not produce a phantom second onClose on the cancelled vRPC's listener.
      Thread.sleep(200);
      assertThat(closes).hasSize(1);
    } finally {
      if (testSessionPool != null) {
        testSessionPool.close(CloseSessionRequest.getDefaultInstance());
      }
    }
  }

  @Test
  void pendingVRpcOnClosedPoolDoesNotLeakDeadlineMonitor() throws InterruptedException {
    // Regression: PendingVRpc.start used to arm the deadline timer before the pool-state
    // check, so the fast-fail "pool closed" branch leaked an armed timer that fired later
    // and called listener.onClose a second time with DEADLINE_EXCEEDED.
    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("close before issuing rpc")
            .build());

    CopyOnWriteArrayList<VRpcResult> closes = new CopyOnWriteArrayList<>();
    CountDownLatch firstClose = new CountDownLatch(1);
    Duration deadline = Duration.ofMillis(100);

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    vrpc.start(
        SessionFakeScriptedRequest.getDefaultInstance(),
        VRpcCallContext.create(
            Deadline.after(deadline.toMillis(), TimeUnit.MILLISECONDS), true, vrpcTracer),
        new VRpc.VRpcListener<SessionFakeScriptedResponse>() {
          @Override
          public void onMessage(SessionFakeScriptedResponse msg) {}

          @Override
          public void onClose(VRpcResult result) {
            closes.add(result);
            firstClose.countDown();
          }
        });

    // The fast-fail UNAVAILABLE onClose should arrive immediately.
    assertThat(firstClose.await(1, TimeUnit.SECONDS)).isTrue();
    assertThat(closes).hasSize(1);

    // Wait past the deadline. With the bug (leaked deadlineMonitor), a phantom
    // onClose(DEADLINE_EXCEEDED) would arrive in this window. With the fix, no second close.
    Thread.sleep(deadline.toMillis() * 5);
    assertThat(closes).hasSize(1);
  }

  @Test
  void testCreateSessionDoesntPropagateDeadline() {
    DeadlineInterceptor deadlineInterceptor = new DeadlineInterceptor();
    try (ChannelPool capturedDeadlinePool =
        new SingleChannelPool(
            Suppliers.ofInstance(
                Grpc.newChannelBuilderForAddress(
                        "localhost", server.getPort(), InsecureChannelCredentials.create())
                    .intercept(deadlineInterceptor)
                    .build()))) {

      capturedDeadlinePool.start();

      SessionPoolImpl<OpenFakeSessionRequest> testSessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              capturedDeadlinePool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool",
              testTimer,
              MoreExecutors.directExecutor());

      Context.current()
          .withDeadlineAfter(1, TimeUnit.MINUTES, executor)
          .run(
              () ->
                  testSessionPool.start(
                      OpenFakeSessionRequest.getDefaultInstance(), new Metadata()));

      assertThat(deadlineInterceptor.getObservedDeadline()).isNull();

      testSessionPool.close(CloseSessionRequest.getDefaultInstance());
    }
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void readyIdleSessionAbnormallyClosedIsReplaced() throws Exception {
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

    // Wait until sessions are READY
    long deadline = System.currentTimeMillis() + 5000;
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    while (System.currentTimeMillis() < deadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() > 0) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(20);
    }

    poolLock.lock();
    SessionHandle handle;
    try {
      assertThat(sessionPool.sessions.getStats().getReadyCount()).isGreaterThan(0);
      handle = sessionPool.sessions.getAllSessions().iterator().next();
    } finally {
      poolLock.unlock();
    }

    int requestCountBefore = fakeService.getOpenRequestCount().get();

    // Now simulate heartbeat failure / forceClose on the idle session:
    // This transitions state -> WAIT_SERVER_CLOSE and cancels stream.
    handle
        .getSession()
        .forceClose(
            CloseSessionRequest.newBuilder()
                .setReason(
                    CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_MISSED_HEARTBEAT)
                .setDescription("missed heartbeat")
                .build());

    waitForOpenRequestCount(requestCountBefore + 1, Duration.ofSeconds(5));

    // Expected behavior: The pool should recognize that an idle session was lost below
    // min_session_count
    // and replace it with a new session.
    assertThat(fakeService.getOpenRequestCount().get()).isGreaterThan(requestCountBefore);
  }

  @Test
  void startingSessionFailedHandshakeIsReplaced() throws Exception {
    // When a starting session receives GoAway before open, the pool should replace the session
    // to maintain min_session_count.
    sessionPool.start(
        OpenFakeSessionRequest.newBuilder().setGoAwayBeforeOpen(true).build(), new Metadata());

    waitForOpenRequestCount(6, Duration.ofSeconds(5));

    assertThat(fakeService.getOpenRequestCount().get()).isGreaterThan(5);
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void pendingCallOnHotPathCreatesOnlyOneSession() throws Exception {
    ActionList delayedAction =
        ActionList.newBuilder()
            .addActions(
                Action.newBuilder()
                    .setDelay(Durations.fromMillis(2000))
                    .setResponse(VirtualRpcResponse.getDefaultInstance()))
            .build();

    sessionPool.start(
        OpenFakeSessionRequest.newBuilder().putVrpcActions(0, delayedAction).build(),
        new Metadata());

    // Wait until initial 5 sessions are READY
    long deadline = System.currentTimeMillis() + 5000;
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    while (System.currentTimeMillis() < deadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() == 5) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(20);
    }

    int openCountBefore = fakeService.getOpenRequestCount().get();
    assertThat(openCountBefore).isEqualTo(5);

    // Occupy all 5 sessions with active calls
    for (int i = 0; i < 5; i++) {
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
      rpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          f);
    }

    // Now all 5 sessions are in-use. Start an additional call.
    // On the hot path, only 1 session is created even though scaleDelta > 1.
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> pendingCall =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> pf = new UnaryResponseFuture<>();
    pendingCall.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        pf);

    waitForOpenRequestCount(openCountBefore + 1, Duration.ofSeconds(5));

    assertThat(fakeService.getOpenRequestCount().get()).isEqualTo(openCountBefore + 1);
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void abnormalCloseReplacesSession() throws Exception {
    ActionList delayedAction =
        ActionList.newBuilder()
            .addActions(
                Action.newBuilder()
                    .setDelay(Durations.fromMillis(2000))
                    .setResponse(VirtualRpcResponse.getDefaultInstance()))
            .build();

    sessionPool.start(
        OpenFakeSessionRequest.newBuilder().putVrpcActions(0, delayedAction).build(),
        new Metadata());

    // Wait until initial 5 sessions are READY
    long deadline = System.currentTimeMillis() + 5000;
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    while (System.currentTimeMillis() < deadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() == 5) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(20);
    }

    int openCountBefore = fakeService.getOpenRequestCount().get();
    assertThat(openCountBefore).isEqualTo(5);

    // Occupy 4 of the 5 sessions with active calls
    for (int i = 0; i < 4; i++) {
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
      rpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          f);
    }

    // Pick the 1 remaining idle session
    SessionHandle idleHandle;
    poolLock.lock();
    try {
      idleHandle =
          sessionPool.sessions.getAfesWithReadySessions().get(0).sessions.iterator().next();
    } finally {
      poolLock.unlock();
    }

    // When the idle session abnormally closes, onSessionClose performs a 1:1 replacement
    idleHandle
        .getSession()
        .forceClose(
            CloseSessionRequest.newBuilder()
                .setReason(CloseSessionReason.CLOSE_SESSION_REASON_MISSED_HEARTBEAT)
                .setDescription("missed heartbeat")
                .build());

    waitForOpenRequestCount(openCountBefore + 1, Duration.ofSeconds(5));

    assertThat(fakeService.getOpenRequestCount().get()).isEqualTo(openCountBefore + 1);
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void readySessionsHeartbeatMissDoesNotIncrementConsecutiveFailures() throws Exception {
    ActionList delayedAction =
        ActionList.newBuilder()
            .addActions(
                Action.newBuilder()
                    .setDelay(Durations.fromMillis(500))
                    .setResponse(VirtualRpcResponse.getDefaultInstance()))
            .build();

    sessionPool.start(
        OpenFakeSessionRequest.newBuilder().putVrpcActions(0, delayedAction).build(),
        new Metadata());

    // Wait until initial 5 sessions are READY
    long deadline = System.currentTimeMillis() + 5000;
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    while (System.currentTimeMillis() < deadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() == 5) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(20);
    }

    // Occupy all 5 sessions with active calls
    for (int i = 0; i < 5; i++) {
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
      rpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          f);
    }

    // Capture all 5 ready session handles before starting additional calls
    List<SessionHandle> handles;
    poolLock.lock();
    try {
      handles = new ArrayList<>(sessionPool.sessions.getAllSessions());
    } finally {
      poolLock.unlock();
    }
    assertThat(handles).hasSize(5);

    // Start a 6th call that must queue in pendingRpcs because all 5 sessions are occupied
    UnaryResponseFuture<SessionFakeScriptedResponse> pendingFuture = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> queuedRpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    queuedRpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        pendingFuture);

    // Verify the 6th call could not be immediately dispatched and is queued
    assertThat(pendingFuture.isDone()).isFalse();

    // Force-close all 5 ready sessions (simulating simultaneous missed heartbeat)
    for (SessionHandle handle : handles) {
      handle
          .getSession()
          .forceClose(
              CloseSessionRequest.newBuilder()
                  .setReason(CloseSessionReason.CLOSE_SESSION_REASON_MISSED_HEARTBEAT)
                  .setDescription("missed heartbeat")
                  .build());
    }

    // If consecutiveFailures incremented on READY force-closes, consecutiveFailures would hit 5
    // and popClosableRpcs() would have rejected pendingFuture with REJECTED.
    // With the fix, consecutiveFailures does NOT increment for READY sessions. The pending vRPC
    // remains queued, replacement sessions become READY, and it completes successfully.
    SessionFakeScriptedResponse response = pendingFuture.get(5, TimeUnit.SECONDS);
    assertThat(response).isNotNull();
  }

  @Nested
  class RetrySessionCreation {

    private FakeClock fakeClock;
    private BigtableTimer mockTimer;
    private FakeSessionService fakeService;
    private ChannelPool channelPool;
    private SessionPoolImpl<OpenFakeSessionRequest> sessionPool;

    private final Duration penalty = Duration.ofMinutes(1);

    @BeforeEach
    void setUp() throws Exception {
      fakeClock = new FakeClock(Instant.now());
      // The retry-create-session site uses timer.newTimeout(); we capture the scheduled body on a
      // mock timer and run it inline below.
      mockTimer = mock(BigtableTimer.class, Mockito.RETURNS_DEEP_STUBS);

      Duration penalty = Duration.ofMinutes(1);
      SessionCreationBudget budget = new SessionCreationBudget(10, penalty, fakeClock);

      fakeService = new FakeSessionService(executor);
      Server rejectRequestServer =
          FakeServiceBuilder.create(fakeService).intercept(new PeerInfoInterceptor()).start();

      channelPool =
          new SingleChannelPool(
              Suppliers.ofInstance(
                  Grpc.newChannelBuilderForAddress(
                          "localhost",
                          rejectRequestServer.getPort(),
                          InsecureChannelCredentials.create())
                      .build()));
      channelPool.start();

      sessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              channelPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool",
              mockTimer,
              MoreExecutors.directExecutor(),
              budget);
    }

    @AfterEach
    void tearDown() {
      sessionPool.close(
          CloseSessionRequest.newBuilder()
              .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
              .setDescription("close session")
              .build());
      server.shutdown();
      channelPool.close();
    }

    @Test
    public void test() throws Exception {
      ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
      // Filter out close-timeout (5 min, exact), AFE prune (10 min, exact), per-session
      // open-timeout (OPEN_SESSION_TIMEOUT, exact), and heartbeat-scan (100 ms, exact) ticks. The
      // retry-create-session site computes its delay against the real wall clock and the fake
      // budget clock, so it can land anywhere from sub-second to a couple of penalty intervals.
      // Match anything that isn't one of the fixed cadences.
      long closeTimeoutMs = SessionImpl.CLOSE_SESSION_TIMEOUT.toMillis();
      long afePruneMs = SessionList.SESSION_LIST_PRUNE_INTERVAL.toMillis();
      long openTimeoutMs = SessionImpl.OPEN_SESSION_TIMEOUT.toMillis();
      long heartbeatScanMs = SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL.toMillis();
      LongPredicate isRetrySchedule =
          d ->
              d > 0
                  && d != closeTimeoutMs
                  && d != afePruneMs
                  && d != openTimeoutMs
                  && d != heartbeatScanMs;

      // start the pool
      sessionPool.start(
          OpenFakeSessionRequest.newBuilder()
              .setStreamError(StreamError.getDefaultInstance())
              .build(),
          new Metadata());

      // Session creations should fail and a task to retry session creation should be scheduled.
      // The delay should be around budget creation failure penalty. It'll take some time for the
      // job to exhaust all the creation budget so set a delay before verifying.
      int waitForReadyMs = 1000;
      verify(mockTimer, Mockito.timeout(waitForReadyMs))
          .newTimeout(
              runnableCaptor.capture(),
              any(Executor.class),
              longThat(isRetrySchedule::test),
              eq(TimeUnit.MILLISECONDS));

      // we should have received some open requests
      int requestsBefore = fakeService.getOpenRequestCount().get();
      assertThat(requestsBefore).isGreaterThan(0);

      // vrpc will queue in the PendingVRpcs queue
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
      vrpc.start(
          SessionFakeScriptedRequest.getDefaultInstance(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.SECONDS), true, vrpcTracer),
          f);

      // Advance the clock so there's more budget to create sessions
      fakeClock.increment(penalty.plusMillis(1));

      // Run the scheduled timer body inline. The body executes the retry which schedules another
      // timer tick.
      runnableCaptor.getValue().run();

      // The retry task will try to open new sessions. This will fail and schedule another retry.
      verify(mockTimer, Mockito.timeout(5000).times(2))
          .newTimeout(
              any(Runnable.class),
              any(Executor.class),
              longThat(isRetrySchedule::test),
              eq(TimeUnit.MILLISECONDS));

      // the retry will exhaust the budget again. we should see double the request compared to
      // before
      int requestsAfter = fakeService.getOpenRequestCount().get();
      assertThat(requestsAfter).isGreaterThan(requestsBefore);
    }
  }

  @Nested
  class GoAwayBeforeReadyBudgetRelease {

    private FakeClock fakeClock;
    private BigtableTimer mockTimer;
    private FakeSessionService fakeService;
    private Server server;
    private ChannelPool channelPool;
    private SessionPoolImpl<OpenFakeSessionRequest> sessionPool;
    private SessionCreationBudget budget;

    private final Duration penalty = Duration.ofMinutes(1);

    @BeforeEach
    void setUp() throws Exception {
      fakeClock = new FakeClock(Instant.now());
      // Mock timer so the pool's AFE-prune / create-session-retry ticks never fire on
      // their own -- the budget stays quiescent after the session lifecycle completes, leaving the
      // test thread as the only actor that touches it.
      mockTimer = mock(BigtableTimer.class, Mockito.RETURNS_DEEP_STUBS);

      // Budget of 1 so exactly one session goes STARTING; any extra create attempts fail to reserve
      // and just schedule a (no-op) retry on the mock timer.
      budget = new SessionCreationBudget(1, penalty, fakeClock);

      fakeService = new FakeSessionService(executor);
      server = FakeServiceBuilder.create(fakeService).intercept(new PeerInfoInterceptor()).start();

      channelPool =
          new SingleChannelPool(
              Suppliers.ofInstance(
                  Grpc.newChannelBuilderForAddress(
                          "localhost", server.getPort(), InsecureChannelCredentials.create())
                      .build()));
      channelPool.start();

      sessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              channelPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool",
              mockTimer,
              MoreExecutors.directExecutor(),
              budget);
    }

    @AfterEach
    void tearDown() {
      sessionPool.close(
          CloseSessionRequest.newBuilder()
              .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
              .setDescription("close session")
              .build());
      channelPool.close();
      server.shutdownNow();
    }

    @Test
    void goAwayWhileStartingReleasesBudget() throws Exception {
      // Drive a single session that receives a GO_AWAY before the open handshake, so it transitions
      // STARTING -> WAIT_SERVER_CLOSE and closes with prevState == WAIT_SERVER_CLOSE. The
      // abnormal-close branch (prevState != WAIT_SERVER_CLOSE) is skipped, so before the fix the
      // STARTING budget slot -- which was released only on the prevState == STARTING path -- leaked
      // permanently. The fix keys the release off the reservation set, releasing it here as a
      // creation failure.
      sessionPool.start(
          OpenFakeSessionRequest.newBuilder().setGoAwayBeforeOpen(true).build(), new Metadata());

      // Poll for the leaked slot to become reclaimable. onSessionClose(WAIT_SERVER_CLOSE) records a
      // creation failure (fix only); advancing past the penalty lets tryReserveSession drain it and
      // succeed. SessionCreationBudget has no internal locking -- the pool guards it with poolLock
      // --
      // so hold that same lock here so this doesn't race the session-close callback that mutates
      // the
      // budget. With the bug no slot is ever released and this stays false until the deadline.
      ReentrantLock poolLock = extractPoolLock(sessionPool);
      boolean recovered = false;
      long deadlineMs = System.currentTimeMillis() + 5_000;
      while (System.currentTimeMillis() < deadlineMs) {
        poolLock.lock();
        try {
          fakeClock.increment(penalty.plusMillis(1));
          if (budget.tryReserveSession()) {
            recovered = true;
            break;
          }
        } finally {
          poolLock.unlock();
        }
        Thread.sleep(20);
      }

      assertThat(recovered).isTrue();

      // Sanity check that the client actually walked the GO_AWAY-before-open path: on receiving the
      // GO_AWAY while STARTING it moves to WAIT_SERVER_CLOSE and sends a CloseSession.
      boolean sentClose =
          fakeService.getSessionRequests().stream()
              .anyMatch(r -> r.getPayloadCase() == SessionRequest.PayloadCase.CLOSE_SESSION);
      assertThat(sentClose).isTrue();
    }
  }

  @Nested
  class CreateSessionFailureBudgetRelease {

    private FakeClock fakeClock;
    private BigtableTimer mockTimer;
    private ChannelPool throwingChannelPool;
    private SessionPoolImpl<OpenFakeSessionRequest> sessionPool;
    private SessionCreationBudget budget;

    private final Duration penalty = Duration.ofMinutes(1);

    @BeforeEach
    void setUp() {
      fakeClock = new FakeClock(Instant.now());
      // Mock timer so the pool's AFE-prune / create-session-retry ticks never fire on
      // their own, leaving the test thread as the only actor touching the budget.
      mockTimer = mock(BigtableTimer.class, Mockito.RETURNS_DEEP_STUBS);

      // Budget of 1 so a single create attempt reserves the only slot.
      budget = new SessionCreationBudget(1, penalty, fakeClock);

      // newStream throws synchronously, so factory.createNew() fails inside createSession before a
      // SessionImpl is constructed and before any listener is wired -- the failure mode Claim 2
      // addresses. With no session, no terminal callback ever runs to release the reservation.
      throwingChannelPool = mock(ChannelPool.class);
      when(throwingChannelPool.newStream(any(), any()))
          .thenThrow(new RuntimeException("boom: newStream failed"));

      sessionPool =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              throwingChannelPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "fake-pool",
              mockTimer,
              MoreExecutors.directExecutor(),
              budget);
    }

    @AfterEach
    void tearDown() {
      sessionPool.close(
          CloseSessionRequest.newBuilder()
              .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
              .setDescription("close session")
              .build());
    }

    @Test
    void createSessionSynchronousFailureReleasesBudget() throws Exception {
      // Starting the pool drives createSession, whose factory.createNew() throws synchronously. No
      // session is constructed and no listener is wired, so no terminal callback will ever run.
      // Before the fix the reserved budget slot leaked permanently; the fix releases it as a
      // creation failure in createSession's catch block (and unwinds any partial handle).
      sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());

      // Poll for the slot to become reclaimable: draining the failure penalty must let a fresh
      // reservation succeed. SessionCreationBudget has no internal locking -- the pool guards it
      // with
      // poolLock -- so hold that same lock here so this doesn't race any callback. With the bug no
      // slot is ever released and this stays false until the deadline.
      ReentrantLock poolLock = extractPoolLock(sessionPool);
      boolean recovered = false;
      long deadlineMs = System.currentTimeMillis() + 5_000;
      while (System.currentTimeMillis() < deadlineMs) {
        poolLock.lock();
        try {
          fakeClock.increment(penalty.plusMillis(1));
          if (budget.tryReserveSession()) {
            recovered = true;
            break;
          }
        } finally {
          poolLock.unlock();
        }
        Thread.sleep(20);
      }

      assertThat(recovered).isTrue();
    }
  }

  @Test
  public void refreshConfigTest() throws Exception {
    OpenSessionRequest refreshRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build();
    String refreshHeaderKey = "x-refresh-header";
    Metadata.Key metadataKey = Metadata.Key.of(refreshHeaderKey, Metadata.ASCII_STRING_MARSHALLER);
    SessionRefreshConfig refreshConfig =
        SessionRefreshConfig.newBuilder()
            .setOptimizedOpenRequest(refreshRequest)
            .addMetadata(
                SessionRefreshConfig.Metadata.newBuilder()
                    .setKey(refreshHeaderKey)
                    .setValue(ByteString.copyFromUtf8("refresh_value")))
            .build();

    OpenFakeSessionRequest request =
        OpenFakeSessionRequest.newBuilder()
            .setRefreshConfig(refreshConfig)
            .setRefreshConfigDelay(Durations.fromMillis(100))
            .setGoAwayDelay(Durations.fromMillis(120))
            .build();

    sessionPool.start(request, new Metadata());

    long deadline = System.currentTimeMillis() + 10_000;
    boolean conditionMet = false;
    List<SessionRequest> requests = null;
    boolean containsHeader = false;

    while (System.currentTimeMillis() < deadline) {
      requests = fakeService.getSessionRequests();
      List<Metadata> headers = headerInterceptor.getHeadersList();

      boolean matchesRefreshRequest = false;
      for (SessionRequest r : requests) {
        if (OPEN_SESSION_REQUEST_CORRESPONDENCE.compare(r, refreshRequest)) {
          matchesRefreshRequest = true;
          break;
        }
      }

      containsHeader = false;
      for (Metadata header : headers) {
        if (header.containsKey(metadataKey) && "refresh_value".equals(header.get(metadataKey))) {
          containsHeader = true;
          break;
        }
      }

      if (requests.size() > 1 && matchesRefreshRequest && containsHeader) {
        conditionMet = true;
        break;
      }

      Thread.sleep(50);
    }

    assertThat(conditionMet).isTrue();
    assertThat(requests.size()).isGreaterThan(1);
    assertThat(requests)
        .comparingElementsUsing(OPEN_SESSION_REQUEST_CORRESPONDENCE)
        .contains(refreshRequest);
    assertThat(containsHeader).isTrue();
  }

  private void assertPoolServesVRpc(SessionPoolImpl<OpenFakeSessionRequest> pool, String label)
      throws Exception {
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
        pool.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    vrpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(15, TimeUnit.SECONDS), true, vrpcTracer),
        f);
    try {
      f.get(15, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new AssertionError(
          "pool did not serve a vRPC (" + label + ") within 15s — the pool monitor appears wedged",
          e);
    }
  }

  /**
   * Reproduces the production thread-dump wedge and verifies the fix.
   *
   * <p>The dump (2026-07-23) showed a {@code SessionPoolImpl} whose pool lock had <em>no owner but
   * dozens of waiters</em> — an orphaned monitor, the classic signature of a thread that died while
   * holding the lock (e.g. a native-thread OOM mid-critical-section). Because the shim probes the
   * pool on every RPC via the {@code synchronized hasSession()} / {@code newCall()} path, every
   * incoming request then blocked on that lock forever, threads piled up, and the pod shed 100% of
   * traffic with no recovery.
   *
   * <p>A truly orphaned intrinsic monitor cannot be produced inside a JVM unit test (a dead
   * thread's {@code synchronized} block always unwinds), so we simulate the dead owner faithfully:
   * a helper thread grabs the pool lock and never lets go. Under the old {@code synchronized
   * (this)} design every call below would block on that held monitor indefinitely and this test
   * would fail on its timeout. With the {@link java.util.concurrent.locks.ReentrantLock} + bounded
   * {@code tryLock} fix, the request-serving hot path degrades to a bounded fast-fail instead of
   * hanging, and the pool fully recovers once the lock is released.
   */
  @Test
  @Timeout(60)
  void orphanedPoolLock_hotPathDegradesInsteadOfHangingForever() throws Exception {
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());
    // Baseline: a live session exists and the pool serves traffic normally.
    assertPoolServesVRpc(sessionPool, "baseline (before lock is orphaned)");

    ReentrantLock poolLock = extractPoolLock(sessionPool);

    // A separate probe thread stands in for real request threads; the test thread must never touch
    // the pool directly, because on the unfixed code those calls would block forever.
    ExecutorService probe = Executors.newSingleThreadExecutor();
    // The "dead owner": this thread acquires the pool lock and parks holding it, exactly like the
    // thread dump's owner-less-but-waited-on monitor.
    ExecutorService deadOwner = Executors.newSingleThreadExecutor();
    CountDownLatch lockHeld = new CountDownLatch(1);
    CountDownLatch releaseLock = new CountDownLatch(1);
    try {
      deadOwner.submit(
          () -> {
            poolLock.lock();
            try {
              lockHeld.countDown();
              releaseLock.await(); // hold the lock until the test releases us
            } finally {
              poolLock.unlock();
            }
            return null;
          });
      assertThat(lockHeld.await(10, TimeUnit.SECONDS)).isTrue();
      assertThat(poolLock.isLocked()).isTrue();
      assertThat(poolLock.isHeldByCurrentThread()).isFalse(); // owned by the dead-owner thread

      // (1) The per-RPC routing probe must return promptly instead of blocking on the wedged lock.
      // On the old synchronized code this get() would time out (the probe thread would be stuck).
      Future<Boolean> hasSession = probe.submit(sessionPool::hasSession);
      assertThat(hasSession.get(15, TimeUnit.SECONDS)).isFalse();

      // (2) A brand-new call must also degrade to a bounded fast-fail rather than hang. newCall()
      // returns without blocking and start() fast-fails the vRPC with UNAVAILABLE (uncommitted, so
      // gax can still retry / fall back to the classic client).
      CompletableFuture<VRpcResult> wedgedResult = new CompletableFuture<>();
      Future<?> starter =
          probe.submit(
              () -> {
                VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
                    sessionPool.newCall(FakeDescriptor.SCRIPTED);
                vrpc.start(
                    SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
                    VRpcCallContext.create(Deadline.after(30, TimeUnit.SECONDS), true, vrpcTracer),
                    new VRpc.VRpcListener<SessionFakeScriptedResponse>() {
                      @Override
                      public void onMessage(SessionFakeScriptedResponse msg) {}

                      @Override
                      public void onClose(VRpcResult result) {
                        wedgedResult.complete(result);
                      }
                    });
              });
      starter.get(15, TimeUnit.SECONDS); // start() itself must return bounded
      VRpcResult result = wedgedResult.get(15, TimeUnit.SECONDS);
      assertThat(result.getStatus().getCode()).isEqualTo(Status.Code.UNAVAILABLE);

      // (2b) Cancelling a call must also be bounded. PendingVRpc.cancel() takes poolLock only to
      // eagerly remove itself from pendingRpcs; on the old code that was an unbounded lock() and
      // would park this (callback-path) thread forever on the wedged lock. It must now skip the
      // eager removal after the bounded timeout and return promptly.
      Future<?> canceller =
          probe.submit(
              () -> {
                VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> vrpc =
                    sessionPool.newCall(FakeDescriptor.SCRIPTED);
                vrpc.start(
                    SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
                    VRpcCallContext.create(Deadline.after(30, TimeUnit.SECONDS), true, vrpcTracer),
                    new VRpc.VRpcListener<SessionFakeScriptedResponse>() {
                      @Override
                      public void onMessage(SessionFakeScriptedResponse msg) {}

                      @Override
                      public void onClose(VRpcResult ignored) {}
                    });
                vrpc.cancel("cancelled while pool lock is wedged", null);
              });
      canceller.get(15, TimeUnit.SECONDS); // cancel() must return bounded, not hang on the lock
    } finally {
      // Revive the pool: the "dead owner" releases the lock. A healthy pool must resume serving.
      releaseLock.countDown();
      deadOwner.shutdown();
      assertThat(deadOwner.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
      probe.shutdownNow();
    }

    // (3) Recovery: once the lock is free, the pool serves traffic again — no permanent wedge.
    assertPoolServesVRpc(sessionPool, "after the orphaned lock was released");
  }

  /**
   * Regression guard for the bounded-lock fix: the timed {@code tryLock(timeout)} used on the hot
   * path throws {@code InterruptedException} <em>immediately</em> if the calling thread already has
   * its interrupt flag set, even when the lock is free. The old {@code synchronized} never observed
   * the interrupt flag, so without the non-interruptible zero-arg {@code tryLock()} fast path a
   * pre-existing interrupt (common on reused worker threads) would spuriously shed traffic on a
   * perfectly healthy pool. This verifies a healthy pool still serves — and still reports a session
   * — when the caller arrives interrupted, and that the interrupt status is preserved.
   */
  @Test
  @Timeout(60)
  void healthyPool_preExistingInterrupt_doesNotSpuriouslyDegrade() throws Exception {
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());
    assertPoolServesVRpc(sessionPool, "baseline (before interrupt)");

    ExecutorService probe = Executors.newSingleThreadExecutor();
    try {
      Future<Boolean> interruptStillSet =
          probe.submit(
              () -> {
                Thread.currentThread().interrupt(); // arrive already-interrupted
                // A healthy pool must still report its ready session rather than fast-failing.
                assertThat(sessionPool.hasSession()).isTrue();
                // The interrupt flag must survive the acquisition (fast path never consumes it).
                return Thread.currentThread().isInterrupted();
              });
      assertThat(interruptStillSet.get(15, TimeUnit.SECONDS)).isTrue();
    } finally {
      probe.shutdownNow();
    }

    assertPoolServesVRpc(sessionPool, "after an interrupted caller (pool must remain healthy)");
  }

  @Test
  @SuppressWarnings({"unchecked", "GuardedBy"})
  void configUpdateToEmptyClosesSessionsAndScalesBackUpWhenEnabled() throws Exception {
    ArgumentCaptor<ClientConfigurationManager.ConfigListener<SessionPoolConfiguration>>
        listenerCaptor = ArgumentCaptor.forClass(ClientConfigurationManager.ConfigListener.class);
    verify(configManager).addListener(any(), listenerCaptor.capture());
    ClientConfigurationManager.ConfigListener<SessionPoolConfiguration> configListener =
        listenerCaptor.getValue();

    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());
    assertPoolServesVRpc(sessionPool, "initial started pool");
    waitForOpenRequestCount(5, Duration.ofSeconds(5));
    assertThat(sessionPool.hasSession()).isTrue();

    // Queue a pending vRPC while no ready sessions are available, then update config to empty and
    // verify the pending vRPC is rejected immediately instead of hanging until deadline.
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    UnaryResponseFuture<SessionFakeScriptedResponse> pendingFuture = new UnaryResponseFuture<>();
    poolLock.lock();
    try {
      for (SessionHandle handle : new ArrayList<>(sessionPool.sessions.getAllSessions())) {
        handle.onSessionClosing();
      }
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> queuedRpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      queuedRpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          pendingFuture);
      assertThat(pendingFuture.isDone()).isFalse();
    } finally {
      poolLock.unlock();
    }

    // Update config to empty (session_load == 0 clears session_configuration).
    configListener.onChange(SessionPoolConfiguration.getDefaultInstance());
    assertThat(sessionPool.hasSession()).isFalse();
    ExecutionException pendingError =
        assertThrows(ExecutionException.class, () -> pendingFuture.get(5, TimeUnit.SECONDS));
    assertThat(pendingError).hasCauseThat().isInstanceOf(VRpcException.class);
    VRpcException vrpcError = (VRpcException) pendingError.getCause();
    assertThat(vrpcError.getResult().getRejected()).isTrue();
    assertThat(vrpcError.getStatus().getCode()).isEqualTo(Status.Code.UNAVAILABLE);

    // Wait for all sessions to finish closing.
    long deadline = System.currentTimeMillis() + 5000;
    while (System.currentTimeMillis() < deadline
        && !sessionPool.sessions.getAllSessions().isEmpty()) {
      Thread.sleep(10);
    }
    assertThat(sessionPool.sessions.getAllSessions()).isEmpty();
    assertThat(sessionPool.sessions.getStats().getExpectedCapacity()).isEqualTo(0);

    // Starting a new call while config is disabled must also fail immediately without queueing.
    UnaryResponseFuture<SessionFakeScriptedResponse> disabledCallFuture =
        new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> disabledRpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    disabledRpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        disabledCallFuture);
    ExecutionException disabledCallError =
        assertThrows(ExecutionException.class, () -> disabledCallFuture.get(5, TimeUnit.SECONDS));
    assertThat(disabledCallError).hasCauseThat().isInstanceOf(VRpcException.class);
    assertThat(((VRpcException) disabledCallError.getCause()).getResult().getRejected()).isTrue();

    // Re-enable SessionPoolConfiguration and verify pool scales back up.
    SessionPoolConfiguration enabledConfig =
        ClientConfigurationManager.loadDefault()
            .getSessionConfiguration()
            .getSessionPoolConfiguration();
    configListener.onChange(enabledConfig);

    waitForOpenRequestCount(10, Duration.ofSeconds(5));
    assertPoolServesVRpc(sessionPool, "after re-enabling session pool configuration");
    assertThat(sessionPool.hasSession()).isTrue();
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void consecutiveFailuresFastFailsDuringBudgetLockout() throws Exception {
    com.google.rpc.Status errorStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(Code.INTERNAL_VALUE)
            .setMessage("fake internal error")
            .build();
    OpenFakeSessionRequest request =
        OpenFakeSessionRequest.newBuilder()
            .setStreamError(
                StreamError.newBuilder()
                    .setStatus(errorStatus)
                    .setDelay(Durations.fromMillis(0))
                    .build())
            .build();
    sessionPool.start(request, new Metadata());

    // Wait until all initial SessionCreationBudget slots have been exhausted and closed on the
    // client
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    Field consecutiveFailuresField = SessionPoolImpl.class.getDeclaredField("consecutiveFailures");
    consecutiveFailuresField.setAccessible(true);
    long deadline = System.currentTimeMillis() + 5000;
    while (System.currentTimeMillis() < deadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getAllSessions().isEmpty()
            && consecutiveFailuresField.getInt(sessionPool) >= 10) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(10);
    }
    poolLock.lock();
    try {
      assertThat(sessionPool.sessions.getAllSessions()).isEmpty();
      assertThat(consecutiveFailuresField.getInt(sessionPool)).isAtLeast(10);
    } finally {
      poolLock.unlock();
    }

    // A new call arriving during the 60s budget lockout must fail immediately instead of queueing
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        sessionPool.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.getDefaultInstance(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        f);

    ExecutionException ex =
        assertThrows(ExecutionException.class, () -> f.get(1, TimeUnit.SECONDS));
    assertThat(ex.getCause())
        .hasMessageThat()
        .contains("INTERNAL: Session failed with consecutive failures.");
  }

  @Test
  @SuppressWarnings("GuardedBy")
  void consecutiveFailuresPreservesPendingRpcsWhilePoolHasInUseSessions() throws Exception {
    sessionPool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());
    ReentrantLock poolLock = extractPoolLock(sessionPool);
    long readyDeadline = System.currentTimeMillis() + 5000;
    while (System.currentTimeMillis() < readyDeadline) {
      poolLock.lock();
      try {
        if (sessionPool.sessions.getStats().getReadyCount() == 5) {
          break;
        }
      } finally {
        poolLock.unlock();
      }
      Thread.sleep(10);
    }

    Field consecutiveFailuresField = SessionPoolImpl.class.getDeclaredField("consecutiveFailures");
    consecutiveFailuresField.setAccessible(true);
    Field budgetField = SessionPoolImpl.class.getDeclaredField("budget");
    budgetField.setAccessible(true);
    Method onSessionCloseMethod =
        SessionPoolImpl.class.getDeclaredMethod(
            "onSessionClose",
            SessionHandle.class,
            SessionState.class,
            Status.class,
            Metadata.class);
    onSessionCloseMethod.setAccessible(true);

    UnaryResponseFuture<SessionFakeScriptedResponse> checkedOutFuture = new UnaryResponseFuture<>();
    UnaryResponseFuture<SessionFakeScriptedResponse> queuedBeforeCloseFuture =
        new UnaryResponseFuture<>();
    UnaryResponseFuture<SessionFakeScriptedResponse> queuedAfterCloseFuture =
        new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> checkedOutRpc;
    poolLock.lock();
    try {
      assertThat(sessionPool.sessions.getStats().getReadyCount()).isEqualTo(5);
      // Exhaust the session creation budget so scale-up triggers in start()/onSessionClose() do not
      // open new background sessions that could race with the single in-use session under test.
      SessionCreationBudget budget = (SessionCreationBudget) budgetField.get(sessionPool);
      while (budget.tryReserveSession()) {
        budget.onSessionCreationFailure();
      }

      // Mark 4 of the 5 ready sessions closing, then check out the remaining 1 ready session via
      // newCall() so readyCount == 0 and inUseCount == 1.
      List<SessionHandle> handles = new ArrayList<>(sessionPool.sessions.getAllSessions());
      for (int i = 1; i < handles.size(); i++) {
        handles.get(i).onSessionClosing();
      }
      checkedOutRpc = sessionPool.newCall(FakeDescriptor.SCRIPTED);
      assertThat(sessionPool.sessions.getStats().getReadyCount()).isEqualTo(0);
      assertThat(sessionPool.sessions.getStats().getInUseCount()).isEqualTo(1);

      // Queue a first PendingVRpc before the 10th STARTING failure arrives in onSessionClose.
      consecutiveFailuresField.setInt(sessionPool, 9);
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> queuedBeforeCloseRpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      queuedBeforeCloseRpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          queuedBeforeCloseFuture);
      assertThat(queuedBeforeCloseFuture.isDone()).isFalse();

      Session mockStartingSession = mock(Session.class);
      when(mockStartingSession.getLogName()).thenReturn("mock-starting");
      SessionHandle failingStartingHandle = sessionPool.sessions.newHandle(mockStartingSession);

      // Trigger the 10th STARTING failure via onSessionClose while inUseCount == 1;
      // queuedBeforeCloseFuture must remain queued rather than being aborted.
      onSessionCloseMethod.invoke(
          sessionPool,
          failingStartingHandle,
          SessionState.STARTING,
          Status.INTERNAL.withDescription("fake internal error"),
          new Metadata());
      assertThat(consecutiveFailuresField.getInt(sessionPool)).isEqualTo(10);
      assertThat(queuedBeforeCloseFuture.isDone()).isFalse();

      // A second PendingVRpc started after consecutiveFailures == 10 while inUseCount == 1 must
      // also queue instead of failing fast.
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> queuedAfterCloseRpc =
          sessionPool.newCall(FakeDescriptor.SCRIPTED);
      queuedAfterCloseRpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          queuedAfterCloseFuture);
      assertThat(queuedAfterCloseFuture.isDone()).isFalse();
    } finally {
      poolLock.unlock();
    }

    // Complete the checked-out RPC so its session returns to the pool and drains both pending RPCs.
    checkedOutRpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
        checkedOutFuture);
    assertThat(checkedOutFuture.get(5, TimeUnit.SECONDS)).isNotNull();
    assertThat(queuedBeforeCloseFuture.get(5, TimeUnit.SECONDS)).isNotNull();
    assertThat(queuedAfterCloseFuture.get(5, TimeUnit.SECONDS)).isNotNull();
  }

  @Nested
  class HeartbeatScanner {
    private final PeerInfo directPeerInfo =
        PeerInfo.newBuilder()
            .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_DIRECT_ACCESS)
            .setApplicationFrontendId(1L)
            .setApplicationFrontendRegion("local")
            .setApplicationFrontendSubzone("ll")
            .build();

    private FakeTicker ticker;
    private CapturingBigtableTimer capturingTimer;
    private Executor backgroundExecutor;
    private List<DirectSessionStream> streams;
    private SessionPoolImpl<OpenFakeSessionRequest> pool;
    private final List<SessionPoolImpl<OpenFakeSessionRequest>> poolsToClose = new ArrayList<>();

    @BeforeEach
    void setUp() {
      ticker = new FakeTicker(TimeUnit.SECONDS.toNanos(1));
      capturingTimer = new CapturingBigtableTimer();
      backgroundExecutor = Runnable::run;
      streams = new CopyOnWriteArrayList<>();
      pool = newPool(ticker, capturingTimer, backgroundExecutor);
    }

    @AfterEach
    void tearDown() {
      for (SessionPoolImpl<OpenFakeSessionRequest> p : poolsToClose) {
        p.close(CloseSessionRequest.getDefaultInstance());
      }
    }

    private SessionPoolImpl<OpenFakeSessionRequest> newPool(
        FakeTicker poolTicker, CapturingBigtableTimer poolTimer, Executor poolBgExecutor) {
      ChannelPool directChannelPool =
          new ChannelPool() {
            @Override
            public void start() {}

            @Override
            public void close() {}

            @Override
            public SessionStream newStream(
                MethodDescriptor<SessionRequest, SessionResponse> desc, CallOptions callOptions) {
              DirectSessionStream stream = new DirectSessionStream(directPeerInfo);
              streams.add(stream);
              return stream;
            }

            @Override
            public void updateConfig(ChannelPoolConfiguration config) {}
          };
      SessionCreationBudget budget =
          new SessionCreationBudget(100, Duration.ofMinutes(1), new FakeClock(Instant.EPOCH));
      SessionPoolImpl<OpenFakeSessionRequest> created =
          new SessionPoolImpl<>(
              metrics,
              FeatureFlags.getDefaultInstance(),
              CLIENT_INFO,
              configManager,
              directChannelPool,
              CallOptions.DEFAULT,
              FakeDescriptor.FAKE_SESSION,
              "heartbeat-test-pool",
              poolTimer,
              poolBgExecutor,
              budget,
              poolTicker);
      poolsToClose.add(created);
      return created;
    }

    private void startAndOpenAllStreams() {
      pool.start(OpenFakeSessionRequest.getDefaultInstance(), new Metadata());
      for (DirectSessionStream stream : streams) {
        stream.deliver(
            SessionResponse.newBuilder()
                .setOpenSession(OpenSessionResponse.getDefaultInstance())
                .build());
      }
    }

    private DirectSessionStream startRpcAndFindStream(List<DirectSessionStream> alreadyActive) {
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
          pool.newCall(FakeDescriptor.SCRIPTED);
      rpc.start(
          SessionFakeScriptedRequest.getDefaultInstance(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, vrpcTracer),
          new UnaryResponseFuture<>());
      for (DirectSessionStream stream : streams) {
        if (!alreadyActive.contains(stream) && stream.hasVirtualRpcRequest()) {
          alreadyActive.add(stream);
          return stream;
        }
      }
      throw new AssertionError("No stream received VirtualRpcRequest");
    }

    @Test
    void schedulesReschedulesAndCancelsHeartbeatScan() throws Exception {
      long scanMs = SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL.toMillis();
      assertThat(capturingTimer.heartbeatScans()).hasSize(1);
      ScheduledTimeout first = capturingTimer.latestHeartbeatScan();
      assertThat(first.executor).isSameInstanceAs(backgroundExecutor);
      assertThat(first.unit).isEqualTo(TimeUnit.MILLISECONDS);
      assertThat(first.delay).isEqualTo(scanMs);
      assertThat(first.isCancelled()).isFalse();

      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL);
      first.task.run();

      assertThat(capturingTimer.heartbeatScans()).hasSize(2);
      ScheduledTimeout second = capturingTimer.latestHeartbeatScan();
      assertThat(second).isNotSameInstanceAs(first);
      assertThat(second.executor).isSameInstanceAs(backgroundExecutor);
      assertThat(second.unit).isEqualTo(TimeUnit.MILLISECONDS);
      assertThat(second.delay).isEqualTo(scanMs);

      pool.close(CloseSessionRequest.getDefaultInstance());
      assertThat(second.isCancelled()).isTrue();
      assertThat(capturingTimer.heartbeatScans()).hasSize(2);

      // Closing while a tick is already in flight keeps the scanner armed while sessions remain,
      // then cancels it and skips rescheduling once the last session closes. Also verify poolLock
      // is not held while scanning (poolLock is reentrant, so close() alone does not prove it).
      CapturingBigtableTimer inFlightTimer = new CapturingBigtableTimer();
      SessionPoolImpl<OpenFakeSessionRequest> inFlightPool =
          newPool(ticker, inFlightTimer, backgroundExecutor);
      ScheduledTimeout inFlightTick = inFlightTimer.latestHeartbeatScan();
      int countBefore = inFlightTimer.heartbeatScans().size();
      AtomicBoolean lockHeldDuringScan = new AtomicBoolean(true);
      AtomicBoolean closedDuringScan = new AtomicBoolean(false);
      AtomicBoolean cancelledWhileSessionRemains = new AtomicBoolean(true);
      AtomicReference<Throwable> probeError = new AtomicReference<>();
      AtomicReference<SessionHandle> probingHandle = new AtomicReference<>();
      ReentrantLock lock = extractPoolLock(inFlightPool);
      lock.lock();
      try {
        probingHandle.set(
            addProbingSession(
                inFlightPool,
                now -> {
                  try {
                    lockHeldDuringScan.set(lock.isHeldByCurrentThread());
                    if (closedDuringScan.compareAndSet(false, true)) {
                      inFlightPool.close(CloseSessionRequest.getDefaultInstance());
                      cancelledWhileSessionRemains.set(inFlightTick.isCancelled());
                      invokeOnSessionClose(
                          inFlightPool, probingHandle.get(), SessionState.STARTING);
                    }
                  } catch (Throwable t) {
                    probeError.set(t);
                  }
                  return false;
                }));
      } finally {
        lock.unlock();
      }
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL);
      inFlightTick.task.run();

      assertThat(probeError.get()).isNull();
      assertThat(lockHeldDuringScan.get()).isFalse();
      assertThat(closedDuringScan.get()).isTrue();
      assertThat(cancelledWhileSessionRemains.get()).isFalse();
      assertThat(inFlightTick.isCancelled()).isTrue();
      assertThat(inFlightTimer.heartbeatScans()).hasSize(countBefore);
      assertThat(inFlightPool.awaitTerminated(Duration.ZERO)).isTrue();
    }

    @Test
    void closeKeepsHeartbeatScannerRunningUntilClosingSessionExpires() throws Exception {
      startAndOpenAllStreams();
      List<DirectSessionStream> active = new ArrayList<>();
      DirectSessionStream activeStream = startRpcAndFindStream(active); // deadline = +100 ms
      ScheduledTimeout scanAtClose = capturingTimer.latestHeartbeatScan();

      pool.close(CloseSessionRequest.getDefaultInstance());
      assertThat(scanAtClose.isCancelled()).isFalse();
      assertThat(pool.awaitTerminated(Duration.ZERO)).isFalse();

      // Drain all idle sessions (now in WAIT_SERVER_CLOSE); activeStream remains in CLOSING.
      for (DirectSessionStream stream : streams) {
        if (stream != activeStream) {
          stream.close(Status.OK, new Metadata());
        }
      }
      assertThat(scanAtClose.isCancelled()).isFalse();
      assertThat(pool.awaitTerminated(Duration.ZERO)).isFalse();

      // A heartbeat keeps the draining CLOSING session alive and the scanner reschedules +100 ms.
      ticker.advance(Duration.ofMillis(50));
      activeStream.deliver(
          SessionResponse.newBuilder()
              .setHeartbeat(HeartbeatResponse.getDefaultInstance())
              .build()); // deadline = +150 ms
      ticker.advance(Duration.ofMillis(50)); // elapsed = 100 ms, lag = 0
      int scansBefore = capturingTimer.heartbeatScans().size();
      scanAtClose.task.run();
      assertThat(activeStream.getForceCloseCount()).isEqualTo(0);
      assertThat(capturingTimer.heartbeatScans()).hasSize(scansBefore + 1);
      assertThat(pool.awaitTerminated(Duration.ZERO)).isFalse();

      // Once the stalled server misses the extended deadline, the scanner force-closes the session,
      // completes drain, cancels the scan, and stops rescheduling.
      ScheduledTimeout nextScan = capturingTimer.latestHeartbeatScan();
      int scansBeforeExpiry = capturingTimer.heartbeatScans().size();
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL); // elapsed = 200 ms, lag = 0
      nextScan.task.run();
      assertThat(activeStream.getForceCloseCount()).isEqualTo(1);
      assertThat(activeStream.getForceCloseMessage()).contains("missed heartbeat");
      assertThat(nextScan.isCancelled()).isTrue();
      assertThat(capturingTimer.heartbeatScans()).hasSize(scansBeforeExpiry);
      assertThat(pool.awaitTerminated(Duration.ZERO)).isTrue();
    }

    @Test
    void closeCancelsHeartbeatScanWhenLastSessionDrainsBetweenTicks() throws Exception {
      startAndOpenAllStreams();
      List<DirectSessionStream> active = new ArrayList<>();
      DirectSessionStream activeStream = startRpcAndFindStream(active);

      pool.close(CloseSessionRequest.getDefaultInstance());
      for (DirectSessionStream stream : streams) {
        if (stream != activeStream) {
          stream.close(Status.OK, new Metadata());
        }
      }
      ScheduledTimeout pendingScan = capturingTimer.latestHeartbeatScan();
      assertThat(pendingScan.isCancelled()).isFalse();
      assertThat(pool.awaitTerminated(Duration.ZERO)).isFalse();

      // Completing the vRPC moves activeStream from CLOSING to WAIT_SERVER_CLOSE; scanner stays
      // armed until the server closes the stream.
      activeStream.deliver(
          SessionResponse.newBuilder()
              .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(1))
              .build());
      assertThat(pendingScan.isCancelled()).isFalse();

      activeStream.close(Status.OK, new Metadata());
      assertThat(pendingScan.isCancelled()).isTrue();
      assertThat(pool.awaitTerminated(Duration.ZERO)).isTrue();

      // An already-dispatched tick must not reschedule once closed and drained.
      int scansAfterDrain = capturingTimer.heartbeatScans().size();
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL);
      pendingScan.task.run();
      assertThat(capturingTimer.heartbeatScans()).hasSize(scansAfterDrain);
    }

    @Test
    void constructorDoesNotScheduleHeartbeatScanWhenAddListenerThrows() throws Exception {
      ClientConfigurationManager failingConfigManager = mock(ClientConfigurationManager.class);
      when(failingConfigManager.getClientConfiguration())
          .thenReturn(ClientConfigurationManager.loadDefault());
      when(failingConfigManager.addListener(any(), any()))
          .thenThrow(new IllegalStateException("listener failed"));
      CapturingBigtableTimer failingTimer = new CapturingBigtableTimer();
      SessionCreationBudget budget =
          new SessionCreationBudget(1, Duration.ofMinutes(1), new FakeClock(Instant.EPOCH));

      assertThrows(
          IllegalStateException.class,
          () ->
              new SessionPoolImpl<>(
                  metrics,
                  FeatureFlags.getDefaultInstance(),
                  CLIENT_INFO,
                  failingConfigManager,
                  mock(ChannelPool.class),
                  CallOptions.DEFAULT,
                  FakeDescriptor.FAKE_SESSION,
                  "failing-pool",
                  failingTimer,
                  backgroundExecutor,
                  budget,
                  ticker));
      assertThat(failingTimer.heartbeatScans()).isEmpty();
    }

    @Test
    void normalTickClosesExpiredActiveSessionOnly() {
      startAndOpenAllStreams();
      List<DirectSessionStream> initialStreams = new ArrayList<>(streams);
      assertThat(initialStreams.size()).isAtLeast(3);

      // Advance > 30 minutes to verify long-idle sessions stay untouched, then resync
      // lastScheduled.
      ticker.advance(Duration.ofMinutes(31));
      capturingTimer.latestHeartbeatScan().task.run();

      List<DirectSessionStream> active = new ArrayList<>();
      DirectSessionStream expiredStream = startRpcAndFindStream(active); // deadline = +100 ms
      ticker.advance(Duration.ofMillis(100));
      DirectSessionStream healthyStream = startRpcAndFindStream(active); // deadline = +200 ms
      ticker.advance(Duration.ofMillis(49)); // elapsed = 149 ms, lag = 49 ms (< 50 ms)

      capturingTimer.latestHeartbeatScan().task.run();

      assertThat(expiredStream.getForceCloseCount()).isEqualTo(1);
      assertThat(expiredStream.getForceCloseMessage()).contains("missed heartbeat");
      assertThat(healthyStream.getForceCloseCount()).isEqualTo(0);
      for (DirectSessionStream stream : initialStreams) {
        if (stream != expiredStream) {
          assertThat(stream.getForceCloseCount()).isEqualTo(0);
        }
      }
    }

    @Test
    void lateTickSkipsExpiredSessionAndNextTickRespectsHeartbeat() {
      startAndOpenAllStreams();
      List<DirectSessionStream> active = new ArrayList<>();
      DirectSessionStream stream = startRpcAndFindStream(active); // deadline = +100 ms

      // Late by exact threshold (elapsed = 150 ms, lag = 50 ms): skip scan and reschedule +100 ms.
      int scansBefore = capturingTimer.heartbeatScans().size();
      ticker.advance(Duration.ofMillis(150));
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(stream.getForceCloseCount()).isEqualTo(0);
      assertThat(capturingTimer.heartbeatScans()).hasSize(scansBefore + 1);
      assertThat(capturingTimer.latestHeartbeatScan().delay)
          .isEqualTo(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL.toMillis());

      // Heartbeat arrives before next tick -> session stays open on the next on-time tick.
      ticker.advance(Duration.ofMillis(50));
      stream.deliver(
          SessionResponse.newBuilder()
              .setHeartbeat(HeartbeatResponse.getDefaultInstance())
              .build());
      ticker.advance(Duration.ofMillis(50)); // lag == 0, deadline is +50 ms in the future
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(stream.getForceCloseCount()).isEqualTo(0);

      // Large pause (elapsed = 650 ms, lag = 550 ms): skip scan and reschedule +100 ms.
      ticker.advance(Duration.ofMillis(650));
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(stream.getForceCloseCount()).isEqualTo(0);

      // No heartbeat arrives before the next on-time tick -> session is closed.
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL); // lag == 0
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(stream.getForceCloseCount()).isEqualTo(1);
      assertThat(stream.getForceCloseMessage()).contains("missed heartbeat");
    }

    @Test
    void scanDurationExcludedFromWakeupLag() throws Exception {
      startAndOpenAllStreams();
      AtomicBoolean advancedOnce = new AtomicBoolean(false);
      ReentrantLock lock = extractPoolLock(pool);
      lock.lock();
      try {
        addProbingSession(
            pool,
            now -> {
              if (advancedOnce.compareAndSet(false, true)) {
                ticker.advance(Duration.ofMillis(200));
              }
              return false;
            });
      } finally {
        lock.unlock();
      }

      // First tick runs on time (lag == 0), but the scan itself takes 200 ms.
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL);
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(advancedOnce.get()).isTrue();

      // Start an RPC after the scan finishes, then run the next tick exactly 100 ms later.
      // Because scan time is excluded from wakeup lag, lag == 0 and the expired session closes.
      DirectSessionStream stream = startRpcAndFindStream(new ArrayList<>());
      ticker.advance(SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL);
      capturingTimer.latestHeartbeatScan().task.run();
      assertThat(stream.getForceCloseCount()).isEqualTo(1);
      assertThat(stream.getForceCloseMessage()).contains("missed heartbeat");
    }

    private void invokeOnSessionClose(
        SessionPoolImpl<?> targetPool, SessionHandle handle, SessionState prevState)
        throws Exception {
      Method onSessionClose =
          SessionPoolImpl.class.getDeclaredMethod(
              "onSessionClose",
              SessionHandle.class,
              SessionState.class,
              Status.class,
              Metadata.class);
      onSessionClose.setAccessible(true);
      onSessionClose.invoke(targetPool, handle, prevState, Status.OK, new Metadata());
    }

    @SuppressWarnings("GuardedBy")
    private SessionHandle addProbingSession(
        SessionPoolImpl<?> targetPool, LongPredicate isExpiredCallback) {
      return targetPool.sessions.newHandle(
          new Session() {
            @Override
            public SessionState getState() {
              return SessionState.READY;
            }

            @Override
            public OpenParams getOpenParams() {
              throw new UnsupportedOperationException();
            }

            @Override
            public boolean isOpenParamsUpdated() {
              return false;
            }

            @Override
            public PeerInfo getPeerInfo() {
              return PeerInfo.getDefaultInstance();
            }

            @Override
            public String getLogName() {
              return "probing-session";
            }

            @Override
            public boolean isHeartbeatExpired(long nowNanos) {
              return isExpiredCallback.test(nowNanos);
            }

            @Override
            public void checkHeartbeatIfExpired() {}

            @Override
            public void start(OpenSessionRequest req, Metadata headers, Listener sessionListener) {}

            @Override
            public void close(CloseSessionRequest req) {}

            @Override
            public void forceClose(CloseSessionRequest reason) {}

            @Override
            public <OpenReqT extends Message, ReqT extends Message, RespT extends Message>
                VRpc<ReqT, RespT> newCall(VRpcDescriptor<OpenReqT, ReqT, RespT> descriptor) {
              throw new UnsupportedOperationException();
            }
          });
    }
  }

  private static final class ScheduledTimeout implements BigtableTimer.Timeout {
    final Runnable task;
    final Executor executor;
    final long delay;
    final TimeUnit unit;
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    ScheduledTimeout(Runnable task, Executor executor, long delay, TimeUnit unit) {
      this.task = task;
      this.executor = executor;
      this.delay = delay;
      this.unit = unit;
    }

    @Override
    public boolean cancel() {
      return cancelled.compareAndSet(false, true);
    }

    @Override
    public boolean isCancelled() {
      return cancelled.get();
    }
  }

  private static final class CapturingBigtableTimer implements BigtableTimer {
    final List<ScheduledTimeout> timeouts = Collections.synchronizedList(new ArrayList<>());

    @Override
    public Timeout newTimeout(Runnable task, Executor executor, long delay, TimeUnit unit) {
      ScheduledTimeout timeout = new ScheduledTimeout(task, executor, delay, unit);
      timeouts.add(timeout);
      return timeout;
    }

    @Override
    public void stop() {}

    @Override
    public Registration onStop(Runnable hook) {
      return () -> {};
    }

    List<ScheduledTimeout> heartbeatScans() {
      long scanMs = SessionPoolImpl.HEARTBEAT_SCAN_INTERVAL.toMillis();
      List<ScheduledTimeout> result = new ArrayList<>();
      synchronized (timeouts) {
        for (ScheduledTimeout t : timeouts) {
          if (t.unit == TimeUnit.MILLISECONDS && t.delay == scanMs) {
            result.add(t);
          }
        }
      }
      return result;
    }

    ScheduledTimeout latestHeartbeatScan() {
      List<ScheduledTimeout> scans = heartbeatScans();
      assertThat(scans).isNotEmpty();
      return scans.get(scans.size() - 1);
    }
  }

  private void waitForOpenRequestCount(int minCount, Duration timeout) throws InterruptedException {
    long deadline = System.currentTimeMillis() + timeout.toMillis();
    while (System.currentTimeMillis() < deadline) {
      if (fakeService.getOpenRequestCount().get() >= minCount) {
        return;
      }
      Thread.sleep(10);
    }
  }

  private static ReentrantLock extractPoolLock(SessionPoolImpl<?> pool) throws Exception {
    Field field = SessionPoolImpl.class.getDeclaredField("poolLock");
    field.setAccessible(true);
    return (ReentrantLock) field.get(pool);
  }

  private static class DelayedClientInterceptor implements ClientInterceptor {
    private final Duration delay;

    private DelayedClientInterceptor(Duration delay) {
      this.delay = delay;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> methodDescriptor, CallOptions callOptions, Channel channel) {
      return new SimpleForwardingClientCall<ReqT, RespT>(
          channel.newCall(methodDescriptor, callOptions)) {
        @Override
        public void start(Listener<RespT> responseListener, Metadata headers) {
          super.start(
              new SimpleForwardingClientCallListener<RespT>(responseListener) {
                @Override
                public void onMessage(RespT message) {
                  try {
                    // delay all messages to force the first vrpc to be queued
                    Thread.sleep(delay.toMillis());
                  } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                  }
                  super.onMessage(message);
                }
              },
              headers);
        }
      };
    }
  }

  private static class DeadlineInterceptor implements ClientInterceptor {
    private volatile Deadline observedDeadline;

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      if (method.getBareMethodName().equals("OpenSession")) {
        observedDeadline = Context.current().getDeadline();
      }
      return next.newCall(method, callOptions);
    }

    public Deadline getObservedDeadline() {
      return observedDeadline;
    }
  }

  private static class HeaderInterceptor implements ServerInterceptor {
    private final List<Metadata> headersList = new CopyOnWriteArrayList<>();

    @Override
    public <ReqT, RespT> io.grpc.ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
      headersList.add(headers);
      return next.startCall(call, headers);
    }

    public List<Metadata> getHeadersList() {
      return headersList;
    }
  }
}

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

import static com.google.cloud.bigtable.data.v2.internal.test_helpers.StatusSubject.assertThat;
import static com.google.cloud.bigtable.data.v2.internal.test_helpers.VRpcResultSubject.assertThat;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.bigtable.v2.CloseSessionRequest;
import com.google.bigtable.v2.CloseSessionRequest.CloseSessionReason;
import com.google.bigtable.v2.ClusterInformation;
import com.google.bigtable.v2.ErrorResponse;
import com.google.bigtable.v2.GoAwayResponse;
import com.google.bigtable.v2.HeartbeatResponse;
import com.google.bigtable.v2.OpenFakeSessionRequest;
import com.google.bigtable.v2.OpenFakeSessionRequest.Action;
import com.google.bigtable.v2.OpenFakeSessionRequest.ActionList;
import com.google.bigtable.v2.OpenFakeSessionRequest.StreamError;
import com.google.bigtable.v2.OpenSessionRequest;
import com.google.bigtable.v2.OpenSessionResponse;
import com.google.bigtable.v2.SessionFakeScriptedRequest;
import com.google.bigtable.v2.SessionFakeScriptedResponse;
import com.google.bigtable.v2.SessionParametersResponse;
import com.google.bigtable.v2.SessionRefreshConfig;
import com.google.bigtable.v2.SessionRequest;
import com.google.bigtable.v2.SessionResponse;
import com.google.bigtable.v2.VirtualRpcResponse;
import com.google.cloud.bigtable.data.v2.internal.api.InstanceName;
import com.google.cloud.bigtable.data.v2.internal.api.UnaryResponseFuture;
import com.google.cloud.bigtable.data.v2.internal.api.VRpcException;
import com.google.cloud.bigtable.data.v2.internal.channels.ChannelPool;
import com.google.cloud.bigtable.data.v2.internal.channels.ForwardingSessionStream;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import com.google.cloud.bigtable.data.v2.internal.channels.SingleChannelPool;
import com.google.cloud.bigtable.data.v2.internal.csm.Metrics;
import com.google.cloud.bigtable.data.v2.internal.csm.NoopMetrics;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.VRpcTracer;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcCallContext;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult.State;
import com.google.cloud.bigtable.data.v2.internal.session.Session.SessionState;
import com.google.cloud.bigtable.data.v2.internal.session.fake.DirectSessionStream;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeClock;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeServiceBuilder;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeSessionListener;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeSessionService;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeTicker;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeVRpcListener;
import com.google.cloud.bigtable.data.v2.internal.session.fake.PeerInfoInterceptor;
import com.google.common.base.Stopwatch;
import com.google.common.base.Suppliers;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.util.Durations;
import com.google.rpc.Code;
import io.grpc.CallOptions;
import io.grpc.Deadline;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.Metadata;
import io.grpc.Server;
import io.grpc.Status;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Timeout(30)
@ExtendWith(MockitoExtension.class)
public class SessionImplTest {
  private ScheduledExecutorService executor;
  private BigtableTimer timer;

  @Mock(answer = Answers.RETURNS_DEEP_STUBS)
  private Metrics metrics;

  private Server server;
  private ChannelPool channelPool;
  private SessionFactory sessionFactory;
  private final VRpcTracer tracer = NoopMetrics.NoopVrpcTracer.INSTANCE;
  private SessionPoolInfo poolInfo;

  @BeforeEach
  void setUp() throws IOException {
    executor = Executors.newScheduledThreadPool(4);
    timer = new HashedWheelTimer("session-impl-test");
    server =
        FakeServiceBuilder.create(new FakeSessionService(executor))
            .intercept(new PeerInfoInterceptor())
            .start();

    ClientInfo clientInfo =
        ClientInfo.builder()
            .setAppProfileId("default")
            .setInstanceName(InstanceName.parse("projects/fake-project/instances/fake-instance"))
            .build();

    channelPool =
        new SingleChannelPool(
            Suppliers.ofInstance(
                Grpc.newChannelBuilderForAddress(
                        "localhost", server.getPort(), InsecureChannelCredentials.create())
                    .build()));
    channelPool.start();

    // TODO: extract this out to a SimpleSessionPoolImpl that simply wraps a single Session
    poolInfo = SessionPoolInfo.create(clientInfo, FakeDescriptor.FAKE_SESSION, "fake-pool");
    sessionFactory =
        new SessionFactory(
            channelPool, FakeDescriptor.FAKE_SESSION.getMethodDescriptor(), CallOptions.DEFAULT);
  }

  @AfterEach
  void tearDown() {
    channelPool.close();
    server.shutdownNow();
    timer.stop();
    executor.shutdownNow();
  }

  @Test
  void sessionSendAndCloseTest() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    FakeSessionListener sessionListener = new FakeSessionListener();
    OpenSessionRequest openSessionRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build();
    session.start(openSessionRequest, new Metadata(), sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    assertThat(f.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());
    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test closed session")
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  @Test
  void sessionCloseBeforeInit() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    FakeSessionListener sessionListener = new FakeSessionListener();
    OpenSessionRequest openSessionRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build();
    session.start(openSessionRequest, new Metadata(), sessionListener);
    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  @Test
  void sessionGoAwayTest() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    Duration goAwayDelay = Duration.ofMillis(500);
    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .setGoAwayDelay(Durations.fromMillis(goAwayDelay.toMillis()))
                    .putVrpcActions(0, ActionList.getDefaultInstance())
                    .putVrpcActions(1, ActionList.getDefaultInstance())
                    .putVrpcActions(2, ActionList.getDefaultInstance())
                    .build()
                    .toByteString())
            .build(),
        new Metadata(),
        sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    Stopwatch stopwatch = Stopwatch.createStarted();
    int numOkBeforeError = 0;
    int numOkAfterError = 0;
    int numUncommittedErrors = 0;
    int otherErrors = 0;
    boolean encounteredError = false;

    while (stopwatch.elapsed(TimeUnit.MILLISECONDS) < goAwayDelay.toMillis() + 200) {
      VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
          session.newCall(FakeDescriptor.SCRIPTED);
      UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
      rpc.start(
          SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
          VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
          f);
      try {
        f.get();
        if (!encounteredError) {
          numOkBeforeError++;
        } else {
          numOkAfterError++;
        }
      } catch (ExecutionException e) {
        encounteredError = true;
        if (e.getCause() instanceof VRpcException) {
          VRpcException vrpcException = (VRpcException) e.getCause();
          if (vrpcException.getResult().getState() == State.UNCOMMITED) {
            numUncommittedErrors++;
          } else {
            otherErrors++;
          }
        } else {
          otherErrors++;
        }
      }
    }

    assertWithMessage("Ensure that some vRpcs succeeded prior to the goaway")
        .that(numOkBeforeError)
        .isGreaterThan(0);
    assertWithMessage("Ensure that no vRpcs succeeded after the first error")
        .that(numOkAfterError)
        .isEqualTo(0);
    assertWithMessage("Ensure that we received uncommitted errors after goaway")
        .that(numUncommittedErrors)
        .isGreaterThan(0);
    assertWithMessage("Ensure that we received no other types of errors")
        .that(otherErrors)
        .isEqualTo(0);

    assertThat(sessionListener.popUntil(GoAwayResponse.class)).isInstanceOf(GoAwayResponse.class);

    // Make sure we can't send vrpc after receiving goaway
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(1).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    assertThrows(ExecutionException.class, f::get);

    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  @Test
  void streamErrorDuringRpcTest() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    FakeSessionListener sessionListener = new FakeSessionListener();
    Status.Code actualCode = Status.Code.INTERNAL;
    com.google.rpc.Status actualSessionStatusProto =
        com.google.rpc.Status.newBuilder()
            .setCode(actualCode.value())
            .setMessage("fake internal error")
            .build();

    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .setStreamError(
                        StreamError.newBuilder()
                            .setDelay(Durations.fromMillis(200))
                            .setStatus(actualSessionStatusProto))
                    .putVrpcActions(
                        0,
                        ActionList.newBuilder()
                            .addActions(
                                Action.newBuilder()
                                    .setResponse(VirtualRpcResponse.getDefaultInstance())
                                    .setDelay(
                                        com.google.protobuf.Duration.newBuilder()
                                            .setNanos(300000000))
                                    .build())
                            .build())
                    .build()
                    .toByteString())
            .build(),
        new Metadata(),
        sessionListener);

    sessionListener.popUntil(OpenSessionResponse.class);

    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    VRpcException error = (VRpcException) assertThrows(ExecutionException.class, f::get).getCause();
    assertThat(error)
        .hasMessageThat()
        .isEqualTo(
            "UNAVAILABLE: vRPC failed due to transport error\n"
                + "Transport error: INTERNAL: fake internal error. PeerInfo:"
                + " application_frontend_subzone: \"ll\" transport_type:"
                + " TRANSPORT_TYPE_SESSION_DIRECT_ACCESS application_frontend_region: \"local\"");
    assertThat(error.getResult()).state().isEqualTo(State.TRANSPORT_FAILURE);
    // TODO: fix server Latency definition - need to split node latency from transport latency
    assertThat(error.getResult()).backendLatency().isEqualTo(Duration.ZERO);

    Status status = sessionListener.popUntil(Status.class);
    assertThat(status).code().isEqualTo(actualCode);
    assertThat(status)
        .description()
        .isEqualTo(
            actualSessionStatusProto.getMessage()
                + ". PeerInfo: application_frontend_subzone: \"ll\" transport_type:"
                + " TRANSPORT_TYPE_SESSION_DIRECT_ACCESS application_frontend_region: \"local\"");
  }

  @Test
  void rpcErrorDuringRpcTest() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    com.google.rpc.Status expectedRpcStatus =
        com.google.rpc.Status.newBuilder()
            .setCode(Code.DEADLINE_EXCEEDED_VALUE)
            .setMessage("fake deadline exceeded")
            .build();

    ErrorResponse errorResponse =
        ErrorResponse.newBuilder()
            .setRpcId(1)
            .setStatus(expectedRpcStatus)
            .setClusterInfo(ClusterInformation.getDefaultInstance())
            .build();

    ActionList errorActionList =
        ActionList.newBuilder()
            .addActions(Action.newBuilder().setErrorResponse(errorResponse).build())
            .build();
    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .putVrpcActions(0, errorActionList)
                    .putVrpcActions(1, ActionList.getDefaultInstance())
                    .build()
                    .toByteString())
            .build(),
        new Metadata(),
        sessionListener);

    sessionListener.popUntil(OpenSessionResponse.class);

    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    // error response
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    VRpcException error = (VRpcException) assertThrows(ExecutionException.class, f::get).getCause();
    assertThat(error).hasMessageThat().isEqualTo("DEADLINE_EXCEEDED: fake deadline exceeded");
    assertThat(error.getResult()).state().isEqualTo(State.SERVER_RESULT);
    // TODO: fix server Latency definition - need to split node latency from transport latency
    assertThat(error.getResult()).backendLatency().isEqualTo(Duration.ZERO);

    // Sending another vRPC after a failed vRPC is ok
    f = new UnaryResponseFuture<>();
    rpc = session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(1).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    // shouldn't throw an error
    assertThat(f.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());

    session.close(CloseSessionRequest.getDefaultInstance());

    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  @Test
  void localErrorTest() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        sessionListener);

    sessionListener.popUntil(OpenSessionResponse.class);

    RuntimeException expectedError = new RuntimeException("my fake onMessageError");
    FakeVRpcListener<SessionFakeScriptedResponse> rpcListener =
        new FakeVRpcListener<SessionFakeScriptedResponse>() {
          @Override
          public void onMessage(SessionFakeScriptedResponse msg) {
            throw expectedError;
          }
        };

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        rpcListener);

    VRpcResult result = (VRpcResult) rpcListener.popNext();

    // TODO: Need a different State to represent local processing failure
    assertThat(result).state().isEqualTo(State.USER_FAILURE);
    // The status is INTERNAL with a desc explaining the failure was due to local handling
    assertThat(result).status().code().isEqualTo(Status.CANCELLED.getCode());
    assertThat(result)
        .status()
        .description()
        .isEqualTo("Cancelling RPC due to exception thrown by user callback");
    assertThat(result).status().cause().isSameInstanceAs(expectedError);
  }

  @Test
  void testHeartbeat() throws Exception {
    FakeClock clock = new FakeClock(Instant.now());
    long tickerStart = TimeUnit.SECONDS.toNanos(1);
    FakeTicker ticker = new FakeTicker(tickerStart);

    SessionImpl session =
        new SessionImpl(
            metrics,
            clock,
            ticker,
            poolInfo,
            0,
            sessionFactory.createNew(),
            timer,
            MoreExecutors.directExecutor());

    int keepAliveDurationMs = 150;

    FakeSessionListener sessionListener = new FakeSessionListener();
    OpenSessionRequest openSessionRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .setSessionParams(
                        SessionParametersResponse.newBuilder()
                            .setKeepAlive(Durations.fromMillis(keepAliveDurationMs))
                            .build())
                    .putVrpcActions(
                        0,
                        ActionList.newBuilder()
                            .addActions(
                                Action.newBuilder()
                                    .setDelay(Durations.fromMillis(500))
                                    .setResponse(VirtualRpcResponse.getDefaultInstance())
                                    .build())
                            .build())
                    .build()
                    .toByteString())
            .build();
    session.start(openSessionRequest, new Metadata(), sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    // startRpc() is async; poll until sessionSyncContext processes it.
    long expectedHeartbeat = tickerStart + TimeUnit.MILLISECONDS.toNanos(keepAliveDurationMs);
    Stopwatch sw = Stopwatch.createStarted();
    while (session.getNextHeartbeatNanos() != expectedHeartbeat
        && sw.elapsed(TimeUnit.SECONDS) < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(expectedHeartbeat);

    assertThat(f.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());

    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test closed session")
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  @Test
  void missedHeartbeatDeliversUnavailableStatus() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    FakeSessionListener sessionListener = new FakeSessionListener();
    OpenSessionRequest openSessionRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build();
    session.start(openSessionRequest, new Metadata(), sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    session.forceClose(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_MISSED_HEARTBEAT)
            .setDescription("missed heartbeat")
            .build());

    Status status = sessionListener.popUntil(Status.class);
    assertThat(status.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
  }

  @Test
  void testCancel() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    int responseDelayMs = 200;
    // Configure the fake service to delay the response, giving us time to cancel it
    ActionList actions =
        ActionList.newBuilder()
            .addActions(
                Action.newBuilder()
                    .setDelay(Durations.fromMillis(responseDelayMs))
                    .setResponse(VirtualRpcResponse.getDefaultInstance()))
            .build();

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .putVrpcActions(0, actions)
                    .build()
                    .toByteString())
            .build(),
        new Metadata(),
        sessionListener);

    // Wait for the session to be ready
    sessionListener.popUntil(OpenSessionResponse.class);

    // Start the RPC
    FakeVRpcListener<SessionFakeScriptedResponse> rpcListener = new FakeVRpcListener<>();
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        rpcListener);

    // Cancel it immediately
    rpc.cancel("test cancel", null);

    // Verify that the rpc was closed with a CANCELLED status
    VRpcResult result = rpcListener.popUntil(VRpcResult.class);
    assertThat(result).state().isEqualTo(State.UNCOMMITED);
    assertThat(result).status().code().isEqualTo(Status.Code.CANCELLED);
    assertThat(result).status().description().isEqualTo("test cancel");

    // Verify that the response is ignored
    Thread.sleep(responseDelayMs + 10);
    assertThat(rpcListener.getOnMessageCount()).isEqualTo(0);

    session.close(CloseSessionRequest.getDefaultInstance());
    sessionListener.popUntil(Status.class);
  }

  // Regression test: a READY session with no in-flight vRPC must not arm a heartbeat timer on the
  // wheel. Heartbeat scanning lives in SessionPoolImpl, and idle sessions leave nextHeartbeatNanos
  // unset (NO_DEADLINE) so delayed heartbeats cannot force-close them.
  @Test
  void testHeartbeatNotScheduledWithoutVRpc() throws Exception {
    CountingBigtableTimer counting = new CountingBigtableTimer(timer);
    SessionImpl session =
        new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), counting);

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    // The open-handshake deadline is armed while STARTING and cancelled once READY (before onReady,
    // so it's already settled here). Reset the counters to scope the assertion below to the
    // heartbeat lifecycle only.
    counting.scheduleCount.set(0);
    counting.cancelCount.set(0);

    // After session is READY with no vRPC, no Timeout should ever have been scheduled. Wait a
    // bit so that any background tick (none expected) would have shown up.
    Thread.sleep(50);
    assertWithMessage("no heartbeat timer should be armed before any vRPC starts")
        .that(counting.scheduleCount.get())
        .isEqualTo(0);

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test closed session")
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  // Heartbeat scheduling moved to SessionPoolImpl, so SessionImpl itself schedules zero timers
  // during a vRPC (only open and close handshakes use BigtableTimer).
  @Test
  void testHeartbeatScheduledOnlyDuringVRpc() throws Exception {
    CountingBigtableTimer counting = new CountingBigtableTimer(timer);
    SessionImpl session =
        new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), counting);

    FakeSessionListener sessionListener = new FakeSessionListener();
    OpenSessionRequest openSessionRequest =
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder()
                    .putVrpcActions(
                        0,
                        ActionList.newBuilder()
                            .addActions(
                                Action.newBuilder()
                                    .setResponse(VirtualRpcResponse.getDefaultInstance())
                                    .build())
                            .build())
                    .build()
                    .toByteString())
            .build();
    session.start(openSessionRequest, new Metadata(), sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    // The open-handshake deadline is armed while STARTING and cancelled once READY. Reset the
    // counters so the assertions below track only the vRPC lifecycle.
    counting.scheduleCount.set(0);
    counting.cancelCount.set(0);

    assertThat(counting.scheduleCount.get()).isEqualTo(0);

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);
    assertThat(f.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());

    assertWithMessage("SessionImpl must not schedule per-vRPC heartbeat timers")
        .that(counting.scheduleCount.get())
        .isEqualTo(0);
    assertWithMessage("SessionImpl must not cancel per-vRPC heartbeat timers")
        .that(counting.cancelCount.get())
        .isEqualTo(0);

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test closed session")
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();
  }

  // region uncaught-exception abort behaviors

  @Test
  void abortFiresWhenListenerOnReadyThrows() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    CountDownLatch onCloseLatch = new CountDownLatch(1);
    AtomicReference<Status> capturedStatus = new AtomicReference<>();

    Session.Listener throwingListener =
        new Session.Listener() {
          @Override
          public void onReady(OpenSessionResponse msg) {
            throw new RuntimeException("simulated onReady failure");
          }

          @Override
          public void onGoAway(GoAwayResponse msg) {}

          @Override
          public void onClose(Session.SessionState prevState, Status status, Metadata trailers) {
            capturedStatus.set(status);
            onCloseLatch.countDown();
          }
        };

    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        throwingListener);

    // The abort path must drive the session to CLOSED and notify the listener via onClose, even
    // though the original onReady threw.
    assertWithMessage("listener.onClose must be invoked after onReady throws")
        .that(onCloseLatch.await(5, TimeUnit.SECONDS))
        .isTrue();
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
    assertThat(capturedStatus.get().getCode()).isEqualTo(Status.Code.INTERNAL);
  }

  @Test
  void abortDoesNotHangWhenListenerOnCloseThrows() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    CountDownLatch onReadyLatch = new CountDownLatch(1);
    CountDownLatch onCloseLatch = new CountDownLatch(1);

    Session.Listener throwingListener =
        new Session.Listener() {
          @Override
          public void onReady(OpenSessionResponse msg) {
            onReadyLatch.countDown();
          }

          @Override
          public void onGoAway(GoAwayResponse msg) {}

          @Override
          public void onClose(Session.SessionState prevState, Status status, Metadata trailers) {
            onCloseLatch.countDown();
            throw new RuntimeException("simulated onClose failure");
          }
        };

    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        throwingListener);

    assertThat(onReadyLatch.await(5, TimeUnit.SECONDS)).isTrue();

    // Close normally. The listener's onClose throws — the local guard inside notifyTerminalClose
    // must swallow it so the SyncContext drain doesn't recurse infinitely or hang.
    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test")
            .build());

    assertWithMessage("listener.onClose should be invoked exactly once during normal close")
        .that(onCloseLatch.await(5, TimeUnit.SECONDS))
        .isTrue();

    // The session should reach CLOSED state cleanly within the test timeout.
    Stopwatch sw = Stopwatch.createStarted();
    while (session.getState() != Session.SessionState.CLOSED && sw.elapsed().getSeconds() < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
  }

  @Test
  void abortDoesNotInfiniteLoopWhenRecoveryListenerAlsoThrows() throws Exception {
    SessionImpl session = new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), timer);

    CountDownLatch onCloseInvoked = new CountDownLatch(1);

    Session.Listener doublyThrowingListener =
        new Session.Listener() {
          @Override
          public void onReady(OpenSessionResponse msg) {
            throw new RuntimeException("simulated onReady failure");
          }

          @Override
          public void onGoAway(GoAwayResponse msg) {}

          @Override
          public void onClose(Session.SessionState prevState, Status status, Metadata trailers) {
            onCloseInvoked.countDown();
            throw new RuntimeException("simulated onClose failure during abort");
          }
        };

    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        doublyThrowingListener);

    // onReady throws → abort fires → abort calls onClose, which also throws → Guard 4 swallows
    // and isAborting prevents the handler from re-driving abort. The session must reach CLOSED
    // without hanging (the @Timeout(30) on the class is the safety net for infinite loops).
    assertThat(onCloseInvoked.await(5, TimeUnit.SECONDS)).isTrue();
    Stopwatch sw = Stopwatch.createStarted();
    while (session.getState() != Session.SessionState.CLOSED && sw.elapsed().getSeconds() < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
  }

  // Regression test: a session that connects but never completes the open handshake must not stay
  // wedged in STARTING forever. Without the open-handshake deadline the session would never fire a
  // terminal callback, so the pool's reserved session-creation-budget slot would leak. Arming
  // OPEN_SESSION_TIMEOUT force-closes such a session, routing STARTING -> WAIT_SERVER_CLOSE and
  // driving the listener to a terminal Status (which releases the budget in the pool).
  @Test
  void sessionOpenTimeoutForcesClose() throws Exception {
    // Capture the scheduled open-timeout tick so we can fire it deterministically instead of
    // waiting the real OPEN_SESSION_TIMEOUT.
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    SessionImpl session =
        new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), capturing);

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(
                OpenFakeSessionRequest.newBuilder().setHangBeforeOpen(true).build().toByteString())
            .build(),
        new Metadata(),
        sessionListener);

    // start() runs on the sessionSyncContext; wait until it has armed the open-timeout tick and the
    // session is STARTING. The server never responds, so it stays STARTING.
    Stopwatch sw = Stopwatch.createStarted();
    while ((capturing.tasks.isEmpty() || session.getState() != Session.SessionState.STARTING)
        && sw.elapsed(TimeUnit.SECONDS) < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getState()).isEqualTo(Session.SessionState.STARTING);
    assertWithMessage("open-timeout tick should have been armed while STARTING")
        .that(capturing.tasks)
        .isNotEmpty();

    // Fire the open-timeout tick on its executor (backgroundExecutor, which defaults to
    // directExecutor and dispatches onto sessionSyncContext), simulating the deadline elapsing
    // while still STARTING.
    capturing.executors.get(0).execute(capturing.tasks.get(0));

    // The session must force-close and drive the listener to a terminal Status.
    Status status = sessionListener.popUntil(Status.class);
    assertThat(status.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
    assertThat(sessionListener.getLastPrevState()).isEqualTo(Session.SessionState.STARTING);
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
  }

  @Test
  void sessionCloseTimeoutForcesClose() throws Exception {
    FakeClock clock = new FakeClock(Instant.now());
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    SessionStream underlying = sessionFactory.createNew();
    // Drop CloseSession and halfClose so the server never closes the stream and the session stays
    // in WAIT_SERVER_CLOSE until the per-session closeTimeout fires.
    SessionStream hangingCloseStream =
        new ForwardingSessionStream(underlying) {
          @Override
          public void sendMessage(SessionRequest request) {
            if (request.hasCloseSession()) {
              return;
            }
            super.sendMessage(request);
          }

          @Override
          public void halfClose() {}
        };
    SessionImpl session =
        new SessionImpl(metrics, clock, poolInfo, 0, hangingCloseStream, capturing);

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    capturing.tasks.clear();
    capturing.executors.clear();

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("test close timeout")
            .build());

    Stopwatch sw = Stopwatch.createStarted();
    while ((capturing.tasks.isEmpty()
            || session.getState() != Session.SessionState.WAIT_SERVER_CLOSE)
        && sw.elapsed(TimeUnit.SECONDS) < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getState()).isEqualTo(Session.SessionState.WAIT_SERVER_CLOSE);
    assertWithMessage("close-timeout tick should have been armed while WAIT_SERVER_CLOSE")
        .that(capturing.tasks)
        .hasSize(1);

    clock.increment(SessionImpl.CLOSE_SESSION_TIMEOUT);

    // Fire the close-timeout tick on its executor (backgroundExecutor, which defaults to
    // directExecutor and dispatches onto sessionSyncContext).
    capturing.executors.get(0).execute(capturing.tasks.get(0));

    Status status = sessionListener.popUntil(Status.class);
    assertThat(status.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
    assertThat(status.getDescription()).contains("awaiting close for too long");
    assertThat(status.getDescription()).contains("PT5M ago");
    assertThat(sessionListener.getLastPrevState())
        .isEqualTo(Session.SessionState.WAIT_SERVER_CLOSE);
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
  }

  @Test
  void sessionNormalCloseCancelsCloseTimeout() throws Exception {
    CountingBigtableTimer counting = new CountingBigtableTimer(timer);
    SessionImpl session =
        new SessionImpl(metrics, poolInfo, 0, sessionFactory.createNew(), counting);

    FakeSessionListener sessionListener = new FakeSessionListener();
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        sessionListener);
    assertThat(sessionListener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);

    counting.scheduleCount.set(0);
    counting.cancelCount.set(0);

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("normal close")
            .build());
    assertThat(sessionListener.popUntil(Status.class)).isOk();

    assertWithMessage("startGracefulClose must arm the close-timeout tick")
        .that(counting.scheduleCount.get())
        .isEqualTo(1);
    assertWithMessage("reaching CLOSED must cancel the close-timeout tick")
        .that(counting.cancelCount.get())
        .isEqualTo(1);
  }

  // endregion

  // region deterministic heartbeat deadline and timeout offloading tests

  @Test
  void controlFramesExtendHeartbeatDeadlineWhileVRpcActive() {
    FakeTicker ticker = new FakeTicker(TimeUnit.MILLISECONDS.toNanos(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_100));

    ticker.advance(Duration.ofMillis(50)); // 1050
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(200)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_250));

    ticker.advance(Duration.ofMillis(50)); // 1100
    stream.deliver(
        SessionResponse.newBuilder().setHeartbeat(HeartbeatResponse.getDefaultInstance()).build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_300));

    ticker.advance(Duration.ofMillis(50)); // 1150
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionRefreshConfig(SessionRefreshConfig.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_350));

    ticker.advance(Duration.ofMillis(50)); // 1200
    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    // A duplicate OPEN_SESSION while READY is ignored and does not refresh the deadline.
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_350));

    ticker.advance(Duration.ofMillis(50)); // 1250
    stream.deliver(
        SessionResponse.newBuilder().setGoAway(GoAwayResponse.getDefaultInstance()).build());
    assertThat(session.getState()).isEqualTo(SessionState.CLOSING);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_450));

    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(1))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);
    assertThat(session.getState()).isEqualTo(SessionState.WAIT_SERVER_CLOSE);
  }

  @Test
  void controlFramesLeaveIdleSessionUnarmed() {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(200)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    stream.deliver(
        SessionResponse.newBuilder().setHeartbeat(HeartbeatResponse.getDefaultInstance()).build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionRefreshConfig(SessionRefreshConfig.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    stream.deliver(
        SessionResponse.newBuilder().setGoAway(GoAwayResponse.getDefaultInstance()).build());
    assertThat(session.getState()).isEqualTo(SessionState.WAIT_SERVER_CLOSE);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);
  }

  @Test
  void unknownPayloadDoesNotExtendAndRpcResponsesClearDeadline() {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    startDirectRpc(session);
    long deadline1 = session.getNextHeartbeatNanos();
    assertThat(deadline1).isEqualTo(ms(1_100));

    ticker.advance(Duration.ofMillis(50));
    stream.deliver(SessionResponse.getDefaultInstance()); // PAYLOAD_NOT_SET
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(deadline1);

    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(1))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);

    startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_150));

    stream.deliver(
        SessionResponse.newBuilder()
            .setError(
                ErrorResponse.newBuilder()
                    .setRpcId(2)
                    .setStatus(com.google.rpc.Status.newBuilder().setCode(Code.INTERNAL_VALUE)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(SessionImpl.NO_DEADLINE);
  }

  @Test
  void sessionParamsIgnoresInvalidKeepAliveAndClampsOverflow() {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_100));

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(250)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_250));

    // Unset keep_alive is ignored (interval stays 250 ms).
    ticker.advance(Duration.ofMillis(10)); // 1010
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(SessionParametersResponse.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_260));

    // Zero keep_alive is ignored.
    ticker.advance(Duration.ofMillis(10)); // 1020
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.ZERO))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_270));

    // Negative keep_alive is ignored.
    ticker.advance(Duration.ofMillis(10)); // 1030
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(-100)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_280));

    // Malformed Duration (Durations.isValid == false) is ignored: mismatched sign.
    com.google.protobuf.Duration mismatchedSign =
        com.google.protobuf.Duration.newBuilder().setSeconds(1).setNanos(-1).build();
    assertThat(Durations.isValid(mismatchedSign)).isFalse();
    ticker.advance(Duration.ofMillis(10)); // 1040
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(mismatchedSign))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_290));

    // Malformed Duration (Durations.isValid == false) is ignored: out-of-range nanos.
    com.google.protobuf.Duration nanosOutOfRange =
        com.google.protobuf.Duration.newBuilder().setSeconds(0).setNanos(1_000_000_000).build();
    assertThat(Durations.isValid(nanosOutOfRange)).isFalse();
    ticker.advance(Duration.ofMillis(10)); // 1050
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(nanosOutOfRange))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_300));

    // Overflowing positive Duration (> Long.MAX_VALUE / 2 nanos) is clamped without throwing.
    ticker.advance(Duration.ofMillis(10)); // 1060
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.MAX_VALUE))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_060) + (Long.MAX_VALUE / 2));
  }

  @Test
  void sessionParamsShrinkingKeepAliveUpdatesDeadlineImmediately() {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(500)))
            .build());
    startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_500));

    ticker.advance(Duration.ofMillis(10)); // 1010
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.fromMillis(20)))
            .build());
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_030));
  }

  @Test
  void cancelRpcLeavesHeartbeatDeadlineArmed() throws Exception {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        openDirectSession(
            ticker,
            new CapturingBigtableTimer(timer),
            MoreExecutors.directExecutor(),
            stream,
            listener);

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc = startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_100));

    rpc.cancel("client cancelled", null);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(ms(1_100));

    ticker.advance(Duration.ofMillis(100));
    session.checkHeartbeatIfExpired();
    assertThat(session.getState()).isEqualTo(SessionState.CLOSED);
    Status status = listener.popUntil(Status.class);
    assertThat(status.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
    assertThat(status.getDescription()).contains("missed heartbeat");
  }

  @Test
  void isHeartbeatExpiredBoundaryWrapAroundAndZeroSentinel() {
    FakeTicker ticker = new FakeTicker(0L);
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    startDirectRpc(session);
    long deadline = ms(100);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(deadline);
    assertThat(session.isHeartbeatExpired(deadline - 1)).isFalse();
    assertThat(session.isHeartbeatExpired(deadline)).isTrue();
    assertThat(session.isHeartbeatExpired(deadline + 1)).isTrue();

    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(1))
            .build());
    assertThat(session.isHeartbeatExpired(0L)).isFalse();
    assertThat(session.isHeartbeatExpired(Long.MAX_VALUE)).isFalse();

    // Signed wrap-around across Long.MAX_VALUE -> Long.MIN_VALUE.
    ticker.set(Long.MAX_VALUE - 50L);
    startDirectRpc(session);
    long wrappedDeadline = (Long.MAX_VALUE - 50L) + ms(100);
    assertThat(wrappedDeadline).isLessThan(0L);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(wrappedDeadline);
    assertThat(session.isHeartbeatExpired(Long.MAX_VALUE)).isFalse();
    assertThat(session.isHeartbeatExpired(Long.MIN_VALUE)).isFalse();
    assertThat(session.isHeartbeatExpired(wrappedDeadline - 1L)).isFalse();
    assertThat(session.isHeartbeatExpired(wrappedDeadline)).isTrue();

    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(2))
            .build());

    // Computed 0L deadline maps to 1L so it is never confused with NO_DEADLINE.
    ticker.set(-ms(100));
    startDirectRpc(session);
    assertThat(session.getNextHeartbeatNanos()).isEqualTo(1L);
    assertThat(session.isHeartbeatExpired(0L)).isFalse();
    assertThat(session.isHeartbeatExpired(1L)).isTrue();
  }

  @Test
  void checkHeartbeatIfExpiredNoOpUnlessActiveAndExpired() throws Exception {
    FakeTicker ticker = new FakeTicker(ms(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            ticker, new CapturingBigtableTimer(timer), MoreExecutors.directExecutor(), stream);

    // Idle session: no-op.
    session.checkHeartbeatIfExpired();
    assertThat(session.getState()).isEqualTo(SessionState.READY);

    // ABA race: vRPC #1 expires, finishes, and vRPC #2 arms a fresh deadline before re-check runs.
    startDirectRpc(session);
    ticker.advance(Duration.ofMillis(100)); // 1100
    assertThat(session.isHeartbeatExpired(ticker.read())).isTrue();
    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(1))
            .build());
    startDirectRpc(session); // deadline = 1200
    session.checkHeartbeatIfExpired();
    assertThat(session.getState()).isEqualTo(SessionState.READY);

    // WAIT_SERVER_CLOSE: no-op.
    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(2))
            .build());
    session.close(CloseSessionRequest.getDefaultInstance());
    assertThat(session.getState()).isEqualTo(SessionState.WAIT_SERVER_CLOSE);
    session.checkHeartbeatIfExpired();
    assertThat(session.getState()).isEqualTo(SessionState.WAIT_SERVER_CLOSE);

    // Expired active vRPC: force-closes with UNAVAILABLE and "missed heartbeat".
    FakeSessionListener expiringListener = new FakeSessionListener();
    SessionImpl expiringSession =
        openDirectSession(
            ticker,
            new CapturingBigtableTimer(timer),
            MoreExecutors.directExecutor(),
            new DirectSessionStream(),
            expiringListener);
    startDirectRpc(expiringSession);
    ticker.advance(SessionImpl.DEFAULT_HEARTBEAT_INTERVAL);
    expiringSession.checkHeartbeatIfExpired();
    assertThat(expiringSession.getState()).isEqualTo(SessionState.CLOSED);
    Status status = expiringListener.popUntil(Status.class);
    assertThat(status.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
    assertThat(status.getDescription()).contains("missed heartbeat");
  }

  @Test
  void openAndCloseTimeoutsOffloadToBackgroundExecutor() throws Exception {
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    Executor bgMarker = Runnable::run;
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        new SessionImpl(
            metrics,
            new FakeClock(Instant.EPOCH),
            new FakeTicker(0L),
            poolInfo,
            0,
            stream,
            capturing,
            bgMarker);
    session.start(
        OpenSessionRequest.getDefaultInstance(), new Metadata(), new FakeSessionListener());
    assertThat(capturing.executors).hasSize(1);
    assertThat(capturing.executors.get(0)).isSameInstanceAs(bgMarker);

    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    capturing.executors.clear();
    session.close(CloseSessionRequest.getDefaultInstance());
    assertThat(capturing.executors).hasSize(1);
    assertThat(capturing.executors.get(0)).isSameInstanceAs(bgMarker);

    // On a real HashedWheelTimer, a blocking onClose triggered by open or close timeout runs on
    // backgroundExecutor without stalling a sibling timeout on the same wheel.
    assertTimeoutOffloadsBlockingOnClose(true);
    assertTimeoutOffloadsBlockingOnClose(false);
  }

  private void assertTimeoutOffloadsBlockingOnClose(boolean testOpenTimeout) throws Exception {
    long targetDelayMs =
        testOpenTimeout
            ? SessionImpl.OPEN_SESSION_TIMEOUT.toMillis()
            : SessionImpl.CLOSE_SESSION_TIMEOUT.toMillis();
    AtomicBoolean interceptTarget = new AtomicBoolean(testOpenTimeout);
    AtomicReference<Runnable> targetTask = new AtomicReference<>();
    AtomicReference<Executor> targetExec = new AtomicReference<>();
    AtomicBoolean targetCancelled = new AtomicBoolean();
    BigtableTimer deferredTimer =
        new BigtableTimer() {
          @Override
          public Timeout newTimeout(Runnable task, Executor exec, long delay, TimeUnit unit) {
            if (interceptTarget.get() && unit.toMillis(delay) == targetDelayMs) {
              targetTask.set(task);
              targetExec.set(exec);
              return new Timeout() {
                @Override
                public boolean cancel() {
                  return targetCancelled.compareAndSet(false, true);
                }

                @Override
                public boolean isCancelled() {
                  return targetCancelled.get();
                }
              };
            }
            return timer.newTimeout(task, exec, delay, unit);
          }

          @Override
          public void stop() {
            timer.stop();
          }

          @Override
          public Registration onStop(Runnable hook) {
            return timer.onStop(hook);
          }
        };

    ExecutorService bgExecutor = Executors.newSingleThreadExecutor();
    CountDownLatch enteredOnClose = new CountDownLatch(1);
    CountDownLatch releaseOnClose = new CountDownLatch(1);
    AtomicReference<Thread> onCloseThread = new AtomicReference<>();
    BigtableTimer.Timeout scheduled = null;
    try {
      Thread bgThread = bgExecutor.submit(Thread::currentThread).get(5, TimeUnit.SECONDS);
      DirectSessionStream stream = new DirectSessionStream();
      SessionImpl session =
          new SessionImpl(
              metrics,
              new FakeClock(Instant.EPOCH),
              new FakeTicker(0L),
              poolInfo,
              0,
              stream,
              deferredTimer,
              bgExecutor);
      session.start(
          OpenSessionRequest.getDefaultInstance(),
          new Metadata(),
          new Session.Listener() {
            @Override
            public void onReady(OpenSessionResponse msg) {}

            @Override
            public void onGoAway(GoAwayResponse msg) {}

            @Override
            public void onClose(SessionState prevState, Status status, Metadata trailers) {
              onCloseThread.set(Thread.currentThread());
              enteredOnClose.countDown();
              try {
                releaseOnClose.await(10, TimeUnit.SECONDS);
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              }
            }
          });
      if (!testOpenTimeout) {
        stream.deliver(
            SessionResponse.newBuilder()
                .setOpenSession(OpenSessionResponse.getDefaultInstance())
                .build());
        interceptTarget.set(true);
        session.close(CloseSessionRequest.getDefaultInstance());
      }

      // Schedule on the real wheel only after start()/close() return so the test thread has left
      // sessionSyncContext and cannot drain the timeout's onClose callback inline.
      assertThat(targetTask.get()).isNotNull();
      assertThat(targetExec.get()).isSameInstanceAs(bgExecutor);
      assertThat(targetCancelled.get()).isFalse();
      scheduled = timer.newTimeout(targetTask.get(), targetExec.get(), 10, TimeUnit.MILLISECONDS);

      assertThat(enteredOnClose.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(onCloseThread.get()).isSameInstanceAs(bgThread);

      // While onClose is blocked on bgExecutor, a sibling timeout on the same wheel still fires.
      CountDownLatch siblingFired = new CountDownLatch(1);
      timer.newTimeout(
          siblingFired::countDown, MoreExecutors.directExecutor(), 10, TimeUnit.MILLISECONDS);
      assertThat(siblingFired.await(5, TimeUnit.SECONDS)).isTrue();
    } finally {
      if (scheduled != null) {
        scheduled.cancel();
      }
      releaseOnClose.countDown();
      bgExecutor.shutdownNow();
      assertThat(bgExecutor.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
    }
  }

  @Test
  void repeatedRpcCyclesScheduleZeroTimers() {
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    DirectSessionStream stream = new DirectSessionStream();
    SessionImpl session =
        openDirectSession(
            new FakeTicker(ms(1_000)), capturing, MoreExecutors.directExecutor(), stream);
    capturing.tasks.clear();
    capturing.executors.clear();

    for (long rpcId = 1; rpcId <= 10; rpcId++) {
      startDirectRpc(session);
      stream.deliver(
          SessionResponse.newBuilder()
              .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(rpcId))
              .build());
    }
    assertThat(capturing.tasks).isEmpty();
  }

  private SessionImpl openDirectSession(
      FakeTicker ticker,
      BigtableTimer customTimer,
      Executor bgExecutor,
      DirectSessionStream stream) {
    return openDirectSession(ticker, customTimer, bgExecutor, stream, new FakeSessionListener());
  }

  private SessionImpl openDirectSession(
      FakeTicker ticker,
      BigtableTimer customTimer,
      Executor bgExecutor,
      DirectSessionStream stream,
      Session.Listener listener) {
    SessionImpl session =
        new SessionImpl(
            metrics,
            new FakeClock(Instant.EPOCH),
            ticker,
            poolInfo,
            0,
            stream,
            customTimer,
            bgExecutor);
    session.start(OpenSessionRequest.getDefaultInstance(), new Metadata(), listener);
    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    return session;
  }

  private VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> startDirectRpc(
      SessionImpl session) {
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    rpc.start(
        SessionFakeScriptedRequest.getDefaultInstance(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        new FakeVRpcListener<>());
    return rpc;
  }

  private static long ms(long millis) {
    return TimeUnit.MILLISECONDS.toNanos(millis);
  }

  // endregion

  // Captures newTimeout tasks/executors so a scheduled tick can be fired deterministically instead
  // of waiting out the real delay.
  private static final class CapturingBigtableTimer implements BigtableTimer {
    private final BigtableTimer delegate;
    final List<Runnable> tasks = Collections.synchronizedList(new ArrayList<>());
    final List<Executor> executors = Collections.synchronizedList(new ArrayList<>());

    CapturingBigtableTimer(BigtableTimer delegate) {
      this.delegate = delegate;
    }

    @Override
    public Timeout newTimeout(Runnable task, Executor executor, long delay, TimeUnit unit) {
      tasks.add(task);
      executors.add(executor);
      return new Timeout() {
        @Override
        public boolean cancel() {
          return true;
        }

        @Override
        public boolean isCancelled() {
          return false;
        }
      };
    }

    @Override
    public Registration onStop(Runnable hook) {
      return delegate.onStop(hook);
    }

    @Override
    public void stop() {
      delegate.stop();
    }
  }

  // Wraps a real BigtableTimer and counts newTimeout / cancel calls. Used to assert that the
  // heartbeat tick is only armed while a vRPC is in flight.
  private static final class CountingBigtableTimer implements BigtableTimer {
    private final BigtableTimer delegate;
    final AtomicInteger scheduleCount = new AtomicInteger();
    final AtomicInteger cancelCount = new AtomicInteger();

    CountingBigtableTimer(BigtableTimer delegate) {
      this.delegate = delegate;
    }

    @Override
    public Timeout newTimeout(Runnable task, Executor executor, long delay, TimeUnit unit) {
      scheduleCount.incrementAndGet();
      Timeout inner = delegate.newTimeout(task, executor, delay, unit);
      return new Timeout() {
        @Override
        public boolean cancel() {
          cancelCount.incrementAndGet();
          return inner.cancel();
        }

        @Override
        public boolean isCancelled() {
          return inner.isCancelled();
        }
      };
    }

    @Override
    public Registration onStop(Runnable hook) {
      return delegate.onStop(hook);
    }

    @Override
    public void stop() {
      delegate.stop();
    }
  }
}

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
import com.google.bigtable.v2.PeerInfo;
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
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeClock;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeServiceBuilder;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeSessionListener;
import com.google.cloud.bigtable.data.v2.internal.session.fake.FakeSessionService;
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
import javax.annotation.Nullable;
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

    Instant time = clock.instant();

    SessionImpl session =
        new SessionImpl(metrics, clock, poolInfo, 0, sessionFactory.createNew(), timer);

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

    assertThat(session.getNextHeartbeat()).isEqualTo(time.plus(SessionImpl.FUTURE_TIME));

    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> f = new UnaryResponseFuture<>();
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        f);

    // startRpc() is now async; poll until sessionSyncContext processes it.
    Instant expectedHeartbeat = time.plus(Duration.ofMillis(keepAliveDurationMs));
    Stopwatch sw = Stopwatch.createStarted();
    while (!session.getNextHeartbeat().equals(expectedHeartbeat)
        && sw.elapsed(TimeUnit.SECONDS) < 5) {
      Thread.sleep(10);
    }
    assertThat(session.getNextHeartbeat()).isEqualTo(expectedHeartbeat);

    assertThat(f.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());

    assertThat(session.getNextHeartbeat()).isEqualTo(time.plus(SessionImpl.FUTURE_TIME));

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

  // Regression test: a READY session with no in-flight vRPC must not have the heartbeat tick
  // armed on the wheel. Without this, every idle session burns periodic wheel wake-ups, and a
  // server heartbeat resetting nextHeartbeat to a near-future deadline can force-close a healthy
  // idle session if subsequent heartbeats are briefly delayed.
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

  // Verifies the lifecycle: timer is armed exactly when a vRPC starts and cancelled when it
  // completes. Paired with testHeartbeatNotScheduledWithoutVRpc, this locks in "scheduled iff
  // active vRPC".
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
    // counters so the assertions below track only the heartbeat lifecycle.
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

    int schedulesAfterRpc = counting.scheduleCount.get();
    int cancelsAfterRpc = counting.cancelCount.get();
    assertWithMessage("startRpc must arm at least one heartbeat tick")
        .that(schedulesAfterRpc)
        .isAtLeast(1);
    assertWithMessage("vRPC completion must cancel the heartbeat tick")
        .that(cancelsAfterRpc)
        .isAtLeast(1);

    // After completion no further schedules should happen — wait past one
    // DEFAULT_HEARTBEAT_INTERVAL to give a stray tick a chance to re-arm itself if the cancel were
    // ineffective.
    Thread.sleep(SessionImpl.DEFAULT_HEARTBEAT_INTERVAL.toMillis() + 50);
    assertWithMessage("no further heartbeat schedules after vRPC completes")
        .that(counting.scheduleCount.get())
        .isEqualTo(schedulesAfterRpc);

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

    // Fire the open-timeout tick on its executor (the sessionSyncContext), simulating the deadline
    // elapsing while still STARTING.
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

    capturing.clear();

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

    // Fire the close-timeout tick on its executor (sessionSyncContext).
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

  // region heartbeat hardening and non-blocking timer hop

  @Test
  void heartbeatDeadlineResetsOnRecognizedControlFramesWhileVRpcActive() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(1_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    UnaryResponseFuture<SessionFakeScriptedResponse> rpcFuture = startInFlightRpc(session);
    assertThat(capturing.tasks).hasSize(1);
    assertThat(capturing.delays.get(0))
        .isEqualTo(SessionImpl.DEFAULT_HEARTBEAT_INTERVAL.toMillis());
    assertThat(session.getNextHeartbeat())
        .isEqualTo(clock.instant().plus(SessionImpl.DEFAULT_HEARTBEAT_INTERVAL));

    // SESSION_PARAMETERS expanding keep_alive updates heartbeatInterval and extends nextHeartbeat
    // lazily without churning the wheel.
    clock.increment(Duration.ofMillis(40));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));
    assertThat(capturing.tasks).hasSize(1);

    // HEARTBEAT extends nextHeartbeat while vRPC is active.
    clock.increment(Duration.ofMillis(200));
    stream.deliver(
        SessionResponse.newBuilder().setHeartbeat(HeartbeatResponse.getDefaultInstance()).build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));

    // SESSION_REFRESH_CONFIG extends nextHeartbeat while vRPC is active.
    clock.increment(Duration.ofMillis(200));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionRefreshConfig(SessionRefreshConfig.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));

    // GO_AWAY transitions to CLOSING while keeping the in-flight vRPC alive and resets
    // nextHeartbeat.
    clock.increment(Duration.ofMillis(200));
    stream.deliver(
        SessionResponse.newBuilder()
            .setGoAway(GoAwayResponse.newBuilder().setReason("DRAIN").build())
            .build());
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSING);
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));
    assertThat(rpcFuture.isDone()).isFalse();
  }

  @Test
  void sessionParametersShrinkingKeepAliveReschedulesHeartbeatEarlier() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(2_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());
    UnaryResponseFuture<SessionFakeScriptedResponse> rpcFuture = startInFlightRpc(session);
    assertThat(capturing.delays).containsExactly(500L);
    assertThat(capturing.cancelled.get(0).get()).isFalse();

    // Shrinking keep_alive moves nextHeartbeat earlier, so the old 500ms timeout is cancelled and a
    // new 100ms timeout is scheduled immediately.
    clock.increment(Duration.ofMillis(50));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(100))
                    .build())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(100));
    assertThat(capturing.cancelled.get(0).get()).isTrue();
    assertThat(capturing.delays).containsExactly(500L, 100L).inOrder();
    assertThat(capturing.units.get(1)).isEqualTo(TimeUnit.MILLISECONDS);
    assertThat(rpcFuture.isDone()).isFalse();
  }

  @Test
  void sessionParametersIgnoresUnsetAndNonPositiveKeepAlive() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(3_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());
    UnaryResponseFuture<SessionFakeScriptedResponse> rpcFuture = startInFlightRpc(session);

    // Unset keep_alive must not zero heartbeatInterval.
    clock.increment(Duration.ofMillis(50));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(SessionParametersResponse.getDefaultInstance())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));

    // Zero keep_alive must not zero heartbeatInterval.
    clock.increment(Duration.ofMillis(50));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder().setKeepAlive(Durations.ZERO).build())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));

    // Negative keep_alive must not overwrite heartbeatInterval.
    clock.increment(Duration.ofMillis(50));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(-50))
                    .build())
            .build());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plusMillis(500));
    assertThat(rpcFuture.isDone()).isFalse();
  }

  @Test
  void idleSessionPreservesFutureHeartbeatDeadlineOnControlFrames() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(4_000));
    Instant startTime = clock.instant();
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    Instant expectedIdleDeadline = startTime.plus(SessionImpl.FUTURE_TIME);
    assertThat(session.getNextHeartbeat()).isEqualTo(expectedIdleDeadline);

    clock.increment(Duration.ofSeconds(1));
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(250))
                    .build())
            .build());
    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionRefreshConfig(SessionRefreshConfig.getDefaultInstance())
            .build());
    // Stray HEARTBEAT while idle must not replace FUTURE_TIME.
    stream.deliver(
        SessionResponse.newBuilder().setHeartbeat(HeartbeatResponse.getDefaultInstance()).build());
    assertThat(session.getNextHeartbeat()).isEqualTo(expectedIdleDeadline);
    assertThat(capturing.tasks).isEmpty();

    // GO_AWAY while idle transitions directly to WAIT_SERVER_CLOSE without resetting nextHeartbeat.
    stream.deliver(
        SessionResponse.newBuilder()
            .setGoAway(GoAwayResponse.newBuilder().setReason("IDLE_DRAIN").build())
            .build());
    assertThat(session.getState()).isEqualTo(Session.SessionState.WAIT_SERVER_CLOSE);
    assertThat(session.getNextHeartbeat()).isEqualTo(expectedIdleDeadline);
  }

  @Test
  void vrpcCompletionAndErrorResetHeartbeatToFutureAndUnknownFrameDoesNotReset() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(5_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());

    // Start vRPC #1.
    UnaryResponseFuture<SessionFakeScriptedResponse> rpc1 = startInFlightRpc(session);
    long rpc1Id = stream.lastVRpcId();
    Instant deadlineAfterStart = session.getNextHeartbeat();

    // PAYLOAD_NOT_SET must NOT reset nextHeartbeat.
    clock.increment(Duration.ofMillis(200));
    stream.deliver(SessionResponse.getDefaultInstance());
    assertThat(session.getNextHeartbeat()).isEqualTo(deadlineAfterStart);

    // VIRTUAL_RPC completes the vRPC, resets nextHeartbeat to FUTURE_TIME, and cancels the timer.
    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(rpc1Id).build())
            .build());
    assertThat(rpc1.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plus(SessionImpl.FUTURE_TIME));
    assertThat(capturing.cancelled.get(0).get()).isTrue();

    // Start vRPC #2 and complete it with ERROR.
    capturing.clear();
    clock.increment(Duration.ofSeconds(1));
    UnaryResponseFuture<SessionFakeScriptedResponse> rpc2 = startInFlightRpc(session);
    long rpc2Id = stream.lastVRpcId();
    clock.increment(Duration.ofMillis(100));
    stream.deliver(
        SessionResponse.newBuilder()
            .setError(
                ErrorResponse.newBuilder()
                    .setRpcId(rpc2Id)
                    .setStatus(
                        com.google.rpc.Status.newBuilder()
                            .setCode(Code.DEADLINE_EXCEEDED_VALUE)
                            .setMessage("simulated error")
                            .build())
                    .build())
            .build());
    assertThrows(ExecutionException.class, rpc2::get);
    assertThat(session.getNextHeartbeat()).isEqualTo(clock.instant().plus(SessionImpl.FUTURE_TIME));
    assertThat(capturing.cancelled.get(0).get()).isTrue();
  }

  @Test
  void heartbeatSchedulesDynamicRemainingDelayFloorsToOneMsAndClosesOnExpiry() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(6_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    SessionImpl session =
        startReadySession(clock, stream, capturing, MoreExecutors.directExecutor(), listener);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());

    // Initial schedule uses the full 500ms interval rather than fixed 100ms polling.
    UnaryResponseFuture<SessionFakeScriptedResponse> rpcFuture = startInFlightRpc(session);
    assertThat(capturing.delays).containsExactly(500L);
    assertThat(capturing.units.get(0)).isEqualTo(TimeUnit.MILLISECONDS);

    // Heartbeat at +200ms pushes deadline to +700ms lazily.
    clock.increment(Duration.ofMillis(200));
    stream.deliver(
        SessionResponse.newBuilder().setHeartbeat(HeartbeatResponse.getDefaultInstance()).build());
    assertThat(capturing.delays).containsExactly(500L);

    // First tick fires at +500ms: 200ms remains, so checkHeartbeat re-schedules for 200ms.
    clock.increment(Duration.ofMillis(300));
    capturing.fire(0);
    assertThat(session.getState()).isEqualTo(Session.SessionState.READY);
    assertThat(capturing.delays).containsExactly(500L, 200L).inOrder();

    // Second tick fires 500 microseconds before deadline: sub-ms remaining floors to 1ms.
    clock.increment(Duration.ofMillis(199).plusNanos(500_000));
    capturing.fire(1);
    assertThat(session.getState()).isEqualTo(Session.SessionState.READY);
    assertThat(capturing.delays).containsExactly(500L, 200L, 1L).inOrder();

    // Third tick fires at exact deadline (now == nextHeartbeat): session force-closes UNAVAILABLE.
    clock.increment(Duration.ofNanos(500_000));
    capturing.fire(2);
    assertThat(session.getState()).isEqualTo(Session.SessionState.CLOSED);
    Status closeStatus = listener.popUntil(Status.class);
    assertThat(closeStatus.getCode()).isEqualTo(Status.Code.UNAVAILABLE);
    assertThat(closeStatus.getDescription()).contains("missed heartbeat");
    assertThrows(ExecutionException.class, rpcFuture::get);
  }

  @Test
  void staleHeartbeatTickIgnoredAfterVRpcCompletionAndRestart() throws Exception {
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(7_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    List<Runnable> queuedBackgroundTasks = new ArrayList<>();
    Executor queuingBackgroundExecutor = queuedBackgroundTasks::add;
    SessionImpl session =
        startReadySession(clock, stream, capturing, queuingBackgroundExecutor, listener);

    stream.deliver(
        SessionResponse.newBuilder()
            .setSessionParameters(
                SessionParametersResponse.newBuilder()
                    .setKeepAlive(Durations.fromMillis(500))
                    .build())
            .build());

    // Start vRPC #1 and simulate the wheel hopping tick #0 onto backgroundExecutor before it runs.
    UnaryResponseFuture<SessionFakeScriptedResponse> rpc1 = startInFlightRpc(session);
    long rpc1Id = stream.lastVRpcId();
    capturing.fire(0);
    assertThat(queuedBackgroundTasks).hasSize(1);

    // Complete vRPC #1 while tick #0 is still queued on backgroundExecutor, then run tick #0 while
    // idle. It must be ignored.
    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(rpc1Id).build())
            .build());
    assertThat(rpc1.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());
    clock.increment(Duration.ofSeconds(10));
    queuedBackgroundTasks.remove(0).run();
    assertThat(session.getState()).isEqualTo(Session.SessionState.READY);
    assertThat(capturing.tasks).hasSize(1);

    // Start vRPC #2, hop tick #1 onto backgroundExecutor, complete vRPC #2, start vRPC #3, advance
    // past vRPC #3's deadline, and run stale tick #1. Generation mismatch must make it a no-op.
    capturing.clear();
    UnaryResponseFuture<SessionFakeScriptedResponse> rpc2 = startInFlightRpc(session);
    long rpc2Id = stream.lastVRpcId();
    capturing.fire(0);
    assertThat(queuedBackgroundTasks).hasSize(1);
    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(rpc2Id).build())
            .build());
    assertThat(rpc2.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());

    UnaryResponseFuture<SessionFakeScriptedResponse> rpc3 = startInFlightRpc(session);
    assertThat(capturing.tasks).hasSize(2);
    clock.increment(Duration.ofSeconds(10));
    queuedBackgroundTasks.remove(0).run();
    assertThat(session.getState()).isEqualTo(Session.SessionState.READY);
    assertThat(rpc3.isDone()).isFalse();
    assertThat(capturing.tasks).hasSize(2);
  }

  @Test
  void timersUseBackgroundExecutorAndDoNotBlockHashedWheelThread() throws Exception {
    // Part 1: verify open, heartbeat, and close timers all register with backgroundExecutor.
    FakeClock clock = new FakeClock(Instant.ofEpochSecond(8_000));
    DirectSessionStream stream = new DirectSessionStream();
    CapturingBigtableTimer capturing = new CapturingBigtableTimer(timer);
    FakeSessionListener listener = new FakeSessionListener();
    Executor explicitBgExecutor = Runnable::run;

    SessionImpl session =
        new SessionImpl(metrics, clock, poolInfo, 0, stream, capturing, explicitBgExecutor);
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        listener);
    assertThat(capturing.executors).hasSize(1);
    assertThat(capturing.executors.get(0)).isSameInstanceAs(explicitBgExecutor);

    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    assertThat(listener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);
    capturing.clear();

    UnaryResponseFuture<SessionFakeScriptedResponse> rpcFuture = startInFlightRpc(session);
    long rpcId = stream.lastVRpcId();
    assertThat(capturing.executors).hasSize(1);
    assertThat(capturing.executors.get(0)).isSameInstanceAs(explicitBgExecutor);

    stream.deliver(
        SessionResponse.newBuilder()
            .setVirtualRpc(VirtualRpcResponse.newBuilder().setRpcId(rpcId).build())
            .build());
    assertThat(rpcFuture.get()).isEqualTo(SessionFakeScriptedResponse.getDefaultInstance());
    capturing.clear();

    session.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("verify close timer executor")
            .build());
    assertThat(capturing.executors).hasSize(1);
    assertThat(capturing.executors.get(0)).isSameInstanceAs(explicitBgExecutor);

    // Part 2: on a real HashedWheelTimer, a blocking onClose triggered by missed heartbeat runs on
    // backgroundExecutor and must not stall a sibling timeout scheduled on the same wheel.
    HashedWheelTimer dedicatedWheel = new HashedWheelTimer("nonblocking-wheel-test");
    ExecutorService dedicatedBgExecutor =
        Executors.newSingleThreadExecutor(r -> new Thread(r, "bg-hop-worker"));
    CountDownLatch onCloseEntered = new CountDownLatch(1);
    CountDownLatch releaseOnClose = new CountDownLatch(1);
    CountDownLatch onCloseExited = new CountDownLatch(1);
    AtomicBoolean onCloseReleased = new AtomicBoolean(false);
    AtomicReference<String> onCloseThreadName = new AtomicReference<>();
    try {
      FakeClock wheelClock = new FakeClock(Instant.ofEpochSecond(9_000));
      DirectSessionStream wheelStream = new DirectSessionStream();
      SessionImpl wheelSession =
          new SessionImpl(
              metrics, wheelClock, poolInfo, 1, wheelStream, dedicatedWheel, dedicatedBgExecutor);

      CountDownLatch readyLatch = new CountDownLatch(1);
      wheelSession.start(
          OpenSessionRequest.newBuilder()
              .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
              .build(),
          new Metadata(),
          new Session.Listener() {
            @Override
            public void onReady(OpenSessionResponse msg) {
              readyLatch.countDown();
            }

            @Override
            public void onGoAway(GoAwayResponse msg) {}

            @Override
            public void onClose(Session.SessionState prevState, Status status, Metadata trailers) {
              onCloseThreadName.set(Thread.currentThread().getName());
              onCloseEntered.countDown();
              try {
                onCloseReleased.set(releaseOnClose.await(5, TimeUnit.SECONDS));
              } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
              } finally {
                onCloseExited.countDown();
              }
            }
          });
      wheelStream.deliver(
          SessionResponse.newBuilder()
              .setOpenSession(OpenSessionResponse.getDefaultInstance())
              .build());
      assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();

      wheelStream.deliver(
          SessionResponse.newBuilder()
              .setSessionParameters(
                  SessionParametersResponse.newBuilder()
                      .setKeepAlive(Durations.fromMillis(20))
                      .build())
              .build());
      UnaryResponseFuture<SessionFakeScriptedResponse> wheelRpcFuture =
          startInFlightRpc(wheelSession);
      wheelClock.increment(Duration.ofMillis(25));

      assertWithMessage("missed heartbeat should invoke onClose on backgroundExecutor")
          .that(onCloseEntered.await(5, TimeUnit.SECONDS))
          .isTrue();
      assertThat(onCloseThreadName.get()).isEqualTo("bg-hop-worker");

      // While onClose is still blocked on backgroundExecutor, a sibling timeout on the same wheel
      // must still fire promptly.
      CountDownLatch siblingFired = new CountDownLatch(1);
      dedicatedWheel.newTimeout(
          siblingFired::countDown, MoreExecutors.directExecutor(), 10, TimeUnit.MILLISECONDS);
      assertWithMessage("blocking onClose on backgroundExecutor must not stall the wheel thread")
          .that(siblingFired.await(2, TimeUnit.SECONDS))
          .isTrue();

      releaseOnClose.countDown();
      assertThat(onCloseExited.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(onCloseReleased.get()).isTrue();
      assertThrows(ExecutionException.class, () -> wheelRpcFuture.get(5, TimeUnit.SECONDS));
    } finally {
      releaseOnClose.countDown();
      dedicatedWheel.stop();
      dedicatedBgExecutor.shutdownNow();
    }
  }

  private SessionImpl startReadySession(
      FakeClock clock,
      DirectSessionStream stream,
      CapturingBigtableTimer capturing,
      Executor backgroundExecutor,
      FakeSessionListener listener)
      throws Exception {
    SessionImpl session =
        new SessionImpl(metrics, clock, poolInfo, 0, stream, capturing, backgroundExecutor);
    session.start(
        OpenSessionRequest.newBuilder()
            .setPayload(OpenFakeSessionRequest.getDefaultInstance().toByteString())
            .build(),
        new Metadata(),
        listener);
    stream.deliver(
        SessionResponse.newBuilder()
            .setOpenSession(OpenSessionResponse.getDefaultInstance())
            .build());
    assertThat(listener.popUntil(OpenSessionResponse.class))
        .isInstanceOf(OpenSessionResponse.class);
    capturing.clear();
    return session;
  }

  private UnaryResponseFuture<SessionFakeScriptedResponse> startInFlightRpc(SessionImpl session) {
    VRpc<SessionFakeScriptedRequest, SessionFakeScriptedResponse> rpc =
        session.newCall(FakeDescriptor.SCRIPTED);
    UnaryResponseFuture<SessionFakeScriptedResponse> future = new UnaryResponseFuture<>();
    rpc.start(
        SessionFakeScriptedRequest.newBuilder().setTag(0).build(),
        VRpcCallContext.create(Deadline.after(1, TimeUnit.MINUTES), true, tracer),
        future);
    return future;
  }

  // endregion

  // Lightweight in-process SessionStream that captures its listener so unit tests can inject
  // arbitrary SessionResponse frames synchronously without spinning up a gRPC server.
  private static final class DirectSessionStream implements SessionStream {
    private volatile Listener listener;
    final List<SessionRequest> sentRequests = Collections.synchronizedList(new ArrayList<>());

    @Override
    public PeerInfo getPeerInfo() {
      return SessionStream.DISCONNECTED_PEER_INFO;
    }

    @Override
    public void start(Listener responseListener, Metadata headers) {
      this.listener = responseListener;
    }

    @Override
    public void afterSessionStart() {}

    @Override
    public void sendMessage(SessionRequest request) {
      sentRequests.add(request);
    }

    @Override
    public void halfClose() {}

    @Override
    public void forceClose(@Nullable String message, @Nullable Throwable cause) {}

    void deliver(SessionResponse response) {
      listener.onMessage(response);
    }

    long lastVRpcId() {
      for (int i = sentRequests.size() - 1; i >= 0; i--) {
        SessionRequest req = sentRequests.get(i);
        if (req.hasVirtualRpc()) {
          return req.getVirtualRpc().getRpcId();
        }
      }
      throw new AssertionError("No VirtualRpcRequest sent on DirectSessionStream");
    }
  }

  // Captures newTimeout tasks, executors, delays, and cancellation state so scheduled ticks can be
  // inspected and fired deterministically instead of waiting out real wall-clock delays.
  private static final class CapturingBigtableTimer implements BigtableTimer {
    private final BigtableTimer delegate;
    final List<Runnable> tasks = Collections.synchronizedList(new ArrayList<>());
    final List<Executor> executors = Collections.synchronizedList(new ArrayList<>());
    final List<Long> delays = Collections.synchronizedList(new ArrayList<>());
    final List<TimeUnit> units = Collections.synchronizedList(new ArrayList<>());
    final List<AtomicBoolean> cancelled = Collections.synchronizedList(new ArrayList<>());

    CapturingBigtableTimer(BigtableTimer delegate) {
      this.delegate = delegate;
    }

    void clear() {
      tasks.clear();
      executors.clear();
      delays.clear();
      units.clear();
      cancelled.clear();
    }

    void fire(int index) {
      executors.get(index).execute(tasks.get(index));
    }

    @Override
    public Timeout newTimeout(Runnable task, Executor executor, long delay, TimeUnit unit) {
      AtomicBoolean isCancelled = new AtomicBoolean(false);
      tasks.add(task);
      executors.add(executor);
      delays.add(delay);
      units.add(unit);
      cancelled.add(isCancelled);
      return new Timeout() {
        @Override
        public boolean cancel() {
          return isCancelled.compareAndSet(false, true);
        }

        @Override
        public boolean isCancelled() {
          return isCancelled.get();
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

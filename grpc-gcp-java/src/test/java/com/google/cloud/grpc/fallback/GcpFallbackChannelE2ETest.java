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

package com.google.cloud.grpc.fallback;

import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.cloud.grpc.GcpManagedChannelBuilder;
import com.google.cloud.grpc.GcpManagedChannelOptions;
import com.google.cloud.grpc.GcpManagedChannelOptions.GcpChannelPoolOptions;
import com.google.cloud.grpc.fallback.GcpFallbackChannelTest.DummyMarshaller;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ForwardingChannelBuilder2;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerCallHandler;
import io.grpc.ServerServiceDefinition;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.ClientCalls;
import io.grpc.stub.ServerCalls;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/**
 * End-to-end tests exercising real loopback gRPC servers/channels and {@code GcpManagedChannel}
 * pools backed by {@link GcpFallbackChannel} slots sharing a {@link GcpFallbackState}.
 */
@RunWith(JUnit4.class)
public class GcpFallbackChannelE2ETest {

  private static final DummyMarshaller<Object> MARSHALLER = new DummyMarshaller<>();
  private static final MethodDescriptor<Object, Object> ECHO_METHOD =
      MethodDescriptor.newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("test.EchoService/Echo")
          .setRequestMarshaller(MARSHALLER)
          .setResponseMarshaller(MARSHALLER)
          .build();

  private static Server startServer(String label, AtomicBoolean healthy) throws Exception {
    ServerCallHandler<Object, Object> handler =
        ServerCalls.asyncUnaryCall(
            (request, responseObserver) -> {
              if (!healthy.get()) {
                responseObserver.onError(Status.UNAVAILABLE.withDescription(label).asException());
                return;
              }
              responseObserver.onNext(label);
              responseObserver.onCompleted();
            });
    ServerServiceDefinition service =
        ServerServiceDefinition.builder("test.EchoService").addMethod(ECHO_METHOD, handler).build();
    return ServerBuilder.forPort(0).directExecutor().addService(service).build().start();
  }

  private static ManagedChannelBuilder<?> loopbackChannelBuilder(int port) {
    return ManagedChannelBuilder.forAddress("127.0.0.1", port).usePlaintext().directExecutor();
  }

  private static String probeEcho(Channel channel) {
    try {
      ClientCalls.blockingUnaryCall(
          channel,
          ECHO_METHOD,
          CallOptions.DEFAULT.withDeadlineAfter(2, TimeUnit.SECONDS),
          "probe");
      return "";
    } catch (StatusRuntimeException e) {
      return e.getStatus().getCode().name();
    }
  }

  private static void shutdownAndAwait(ManagedChannel... channels) throws InterruptedException {
    for (ManagedChannel channel : channels) {
      channel.shutdownNow();
    }
    for (ManagedChannel channel : channels) {
      channel.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  private static void shutdownAndAwait(Server... servers) throws InterruptedException {
    for (Server server : servers) {
      server.shutdownNow();
    }
    for (Server server : servers) {
      server.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  @Test
  public void testLoopbackFailoverAndPerChannelProbeRecovery() throws Exception {
    AtomicBoolean primary1Healthy = new AtomicBoolean(true);
    AtomicBoolean primary2Healthy = new AtomicBoolean(true);
    AtomicBoolean fallbackHealthy = new AtomicBoolean(true);

    Server primaryServer1 = startServer("primary-1", primary1Healthy);
    Server primaryServer2 = startServer("primary-2", primary2Healthy);
    Server fallbackServer = startServer("fallback", fallbackHealthy);
    try (GcpFallbackState sharedState = new GcpFallbackState()) {
      GcpFallbackChannelOptions options =
          GcpFallbackChannelOptions.newBuilder()
              .setSharedState(sharedState)
              .setEnableFallback(true)
              .setEnableRecovery(true)
              .setMinFailedCalls(2)
              .setErrorRateThreshold(0.5f)
              .setPeriod(Duration.ofMillis(30))
              .setPrimaryProbingFunction(GcpFallbackChannelE2ETest::probeEcho)
              .setPrimaryProbingInterval(Duration.ofMillis(20))
              .setMinPrimaryProbeSuccessCount(2)
              .setMinPrimaryProbeSuccessDuration(Duration.ofMillis(10))
              .build();

      GcpFallbackChannel channel1 =
          new GcpFallbackChannel(
              options,
              loopbackChannelBuilder(primaryServer1.getPort()),
              loopbackChannelBuilder(fallbackServer.getPort()));
      GcpFallbackChannel channel2 =
          new GcpFallbackChannel(
              options,
              loopbackChannelBuilder(primaryServer2.getPort()),
              loopbackChannelBuilder(fallbackServer.getPort()));
      try {
        assertEquals(
            "primary-1",
            ClientCalls.blockingUnaryCall(channel1, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
        assertEquals(
            "primary-2",
            ClientCalls.blockingUnaryCall(channel2, ECHO_METHOD, CallOptions.DEFAULT, "hi"));

        // Break both primaries and drive failed RPCs until periodic evaluation triggers failover.
        primary1Healthy.set(false);
        primary2Healthy.set(false);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .pollInterval(Duration.ofMillis(10))
            .until(
                () -> {
                  if (channel1.isInFallbackMode() && channel2.isInFallbackMode()) {
                    return true;
                  }
                  for (int i = 0; i < 2; i++) {
                    try {
                      ClientCalls.blockingUnaryCall(
                          channel1, ECHO_METHOD, CallOptions.DEFAULT, "hi");
                    } catch (StatusRuntimeException expected) {
                      assertEquals(Status.Code.UNAVAILABLE, expected.getStatus().getCode());
                    }
                  }
                  return channel1.isInFallbackMode() && channel2.isInFallbackMode();
                });

        // Both channels route real RPCs to the fallback server.
        assertEquals(
            "fallback",
            ClientCalls.blockingUnaryCall(channel1, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
        assertEquals(
            "fallback",
            ClientCalls.blockingUnaryCall(channel2, ECHO_METHOD, CallOptions.DEFAULT, "hi"));

        // Restore only primary 1: channel 1 recovers while channel 2 stays on fallback.
        primary1Healthy.set(true);
        await().atMost(5, TimeUnit.SECONDS).until(() -> !channel1.isInFallbackMode());

        assertFalse(sharedState.isInFallbackMode());
        assertTrue(channel2.isInFallbackMode());
        assertEquals(
            "primary-1",
            ClientCalls.blockingUnaryCall(channel1, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
        assertEquals(
            "fallback",
            ClientCalls.blockingUnaryCall(channel2, ECHO_METHOD, CallOptions.DEFAULT, "hi"));

        // Restore primary 2: channel 2 recovers to its primary.
        primary2Healthy.set(true);
        await().atMost(5, TimeUnit.SECONDS).until(() -> !channel2.isInFallbackMode());

        assertEquals(
            "primary-1",
            ClientCalls.blockingUnaryCall(channel1, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
        assertEquals(
            "primary-2",
            ClientCalls.blockingUnaryCall(channel2, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
      } finally {
        shutdownAndAwait(channel1, channel2);
      }
    } finally {
      shutdownAndAwait(primaryServer1, primaryServer2, fallbackServer);
    }
  }

  private static final class FallbackSlotChannelBuilder
      extends ForwardingChannelBuilder2<FallbackSlotChannelBuilder> {
    private final ManagedChannelBuilder<?> base;
    private final GcpFallbackChannelOptions options;
    private final int primaryPort;
    private final int fallbackPort;
    private final List<GcpFallbackChannel> createdSlots;

    private FallbackSlotChannelBuilder(
        GcpFallbackChannelOptions options,
        int primaryPort,
        int fallbackPort,
        List<GcpFallbackChannel> createdSlots) {
      this.base = loopbackChannelBuilder(primaryPort);
      this.options = options;
      this.primaryPort = primaryPort;
      this.fallbackPort = fallbackPort;
      this.createdSlots = createdSlots;
    }

    @Override
    protected ManagedChannelBuilder<?> delegate() {
      return base;
    }

    @Override
    public ManagedChannel build() {
      GcpFallbackChannel slot =
          new GcpFallbackChannel(
              options, loopbackChannelBuilder(primaryPort), loopbackChannelBuilder(fallbackPort));
      createdSlots.add(slot);
      return slot;
    }
  }

  @Test
  public void testGcpManagedChannelPool_sharedFallbackStateFailoverAndRecovery() throws Exception {
    AtomicBoolean primaryHealthy = new AtomicBoolean(true);
    AtomicBoolean fallbackHealthy = new AtomicBoolean(true);

    Server primaryServer = startServer("primary", primaryHealthy);
    Server fallbackServer = startServer("fallback", fallbackHealthy);
    List<GcpFallbackChannel> createdSlots = new CopyOnWriteArrayList<>();

    try (GcpFallbackState sharedState = new GcpFallbackState()) {
      GcpFallbackChannelOptions fallbackOptions =
          GcpFallbackChannelOptions.newBuilder()
              .setSharedState(sharedState)
              .setEnableFallback(true)
              .setEnableRecovery(true)
              .setMinFailedCalls(2)
              .setErrorRateThreshold(0.5f)
              .setPeriod(Duration.ofMillis(30))
              .setPrimaryProbingFunction(GcpFallbackChannelE2ETest::probeEcho)
              .setPrimaryProbingInterval(Duration.ofMillis(20))
              .setMinPrimaryProbeSuccessCount(2)
              .setMinPrimaryProbeSuccessDuration(Duration.ofMillis(10))
              .build();

      ManagedChannelBuilder<?> fallbackSlotBuilder =
          new FallbackSlotChannelBuilder(
              fallbackOptions, primaryServer.getPort(), fallbackServer.getPort(), createdSlots);

      GcpManagedChannelOptions poolOptions =
          GcpManagedChannelOptions.newBuilder()
              .withChannelPoolOptions(
                  GcpChannelPoolOptions.newBuilder().setMinSize(2).setMaxSize(2).build())
              .build();

      ManagedChannel pool =
          GcpManagedChannelBuilder.forDelegateBuilder(fallbackSlotBuilder)
              .withOptions(poolOptions)
              .build();
      try {
        assertEquals(2, createdSlots.size());
        assertEquals(2, sharedState.getRegisteredChannelCount());

        assertEquals(
            "primary", ClientCalls.blockingUnaryCall(pool, ECHO_METHOD, CallOptions.DEFAULT, "hi"));

        // Fail primary -> drive failed RPCs until the pool fails over all slots together.
        primaryHealthy.set(false);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .pollInterval(Duration.ofMillis(10))
            .until(
                () -> {
                  if (createdSlots.get(0).isInFallbackMode()
                      && createdSlots.get(1).isInFallbackMode()) {
                    return true;
                  }
                  for (int i = 0; i < 2; i++) {
                    try {
                      ClientCalls.blockingUnaryCall(pool, ECHO_METHOD, CallOptions.DEFAULT, "hi");
                    } catch (StatusRuntimeException expected) {
                      assertEquals(Status.Code.UNAVAILABLE, expected.getStatus().getCode());
                    }
                  }
                  return createdSlots.get(0).isInFallbackMode()
                      && createdSlots.get(1).isInFallbackMode();
                });
        assertTrue(sharedState.isInFallbackMode());
        assertEquals(
            "fallback",
            ClientCalls.blockingUnaryCall(pool, ECHO_METHOD, CallOptions.DEFAULT, "hi"));

        // Restore primary -> slots recover back to primary.
        primaryHealthy.set(true);
        await()
            .atMost(5, TimeUnit.SECONDS)
            .until(
                () ->
                    !createdSlots.get(0).isInFallbackMode()
                        && !createdSlots.get(1).isInFallbackMode());
        assertFalse(sharedState.isInFallbackMode());
        assertEquals(
            "primary", ClientCalls.blockingUnaryCall(pool, ECHO_METHOD, CallOptions.DEFAULT, "hi"));
      } finally {
        pool.shutdownNow();
        pool.awaitTermination(5, TimeUnit.SECONDS);
      }
      assertEquals(0, sharedState.getRegisteredChannelCount());
    } finally {
      primaryServer.shutdownNow();
      fallbackServer.shutdownNow();
    }
  }
}

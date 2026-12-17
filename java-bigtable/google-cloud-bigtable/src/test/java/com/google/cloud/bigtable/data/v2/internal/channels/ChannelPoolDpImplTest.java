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

package com.google.cloud.bigtable.data.v2.internal.channels;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.bigtable.v2.FakeSessionGrpc;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import com.google.bigtable.v2.SessionClientConfiguration.ChannelPoolConfiguration;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream.Listener;
import com.google.cloud.bigtable.data.v2.internal.csm.NoopMetrics;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.DebugTagTracer;
import com.google.common.base.Ticker;
import io.grpc.Attributes;
import io.grpc.CallOptions;
import io.grpc.ClientCall;
import io.grpc.ManagedChannel;
import io.grpc.Metadata;
import io.grpc.Status;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChannelPoolDpImplTest {
  @Mock private ScheduledExecutorService bgExecutor;

  @Mock private Supplier<ManagedChannel> channelSupplier;

  @Mock private ClientCall<Object, Object> clientCall;

  @Mock private ManagedChannel channel;

  @Captor private ArgumentCaptor<ClientCall.Listener<Object>> listener;

  private final DebugTagTracer debugTagTracer = NoopMetrics.NoopDebugTracer.INSTANCE;

  private static final ChannelPoolConfiguration defaultConfig =
      ChannelPoolConfiguration.newBuilder()
          .setMinServerCount(2)
          .setMaxServerCount(25)
          .setPerServerSessionCount(10)
          .build();

  @Test
  void testInitialService() {
    when(channelSupplier.get()).thenReturn(channel);

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);
    pool.serviceChannels();

    verify(channelSupplier, times(pool.minGroups)).get();

    pool.close();
  }

  @Test
  void testNewStreamStartsASingleChannel() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);

    ChannelPool pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    SessionStream ignored =
        pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);

    // Only 1 channel created
    verify(channelSupplier, times(1)).get();
    // And that channel was asked to create a new session
    verify(channel, times(1)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testSecondChannelCreatedWhenFirstIsFull() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // Starting channels are half-filled.
    for (int i = 0; i < pool.softMaxPerGroup / 2; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }
    // Only 1 channel created.
    verify(channelSupplier, times(1)).get();
    // And that channel was asked to create all the sessions on until max
    verify(channel, times(pool.softMaxPerGroup / 2)).newCall(any(), any());

    // Next call triggers creation of a new channel.
    ManagedChannel otherChannel = Mockito.mock(ManagedChannel.class);
    doReturn(otherChannel).when(channelSupplier).get();
    when(otherChannel.newCall(any(), any())).thenReturn(clientCall);

    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    verify(channelSupplier, times(2)).get();
    verify(otherChannel, times(1)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testClosingASessionFreesASlot() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // fill up the channel
    for (int i = 0; i < pool.softMaxPerGroup / 2; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(Mockito.mock(Listener.class), new Metadata());
    }

    // release one session
    ClientCall.Listener<Object> value = listener.getValue();
    value.onClose(Status.OK, new Metadata());

    // next call should not trigger creation of another channel
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    // So invocation count should stay at 1 from the first channel
    verify(channelSupplier, times(1)).get();

    pool.close();
  }

  @Test
  void testLeastLoadedChannelGetsNext() {
    ManagedChannel channel1 = mock(ManagedChannel.class);
    when(channel1.newCall(any(), any())).thenReturn(clientCall);

    ManagedChannel channel2 = mock(ManagedChannel.class);
    when(channel2.newCall(any(), any())).thenReturn(clientCall);

    when(channelSupplier.get()).thenReturn(channel1, channel2);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // fill up 2 channels
    for (int i = 0; i < pool.softMaxPerGroup; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(Mockito.mock(Listener.class), new Metadata());
    }
    verify(channelSupplier, times(2)).get();

    List<ClientCall.Listener<Object>> allListeners = listener.getAllValues();

    // release one session
    allListeners.get(0).onClose(Status.OK, new Metadata());

    // next call should be created on the first channel
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    // Now the first channel has an extra call
    verify(channel1, times(pool.softMaxPerGroup / 2 + 1)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testDownsize() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    Clock clock = Mockito.mock(Clock.class);
    when(clock.instant()).thenReturn(Instant.now());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(
            channelSupplier, defaultConfig, "pool", debugTagTracer, bgExecutor, clock);

    int numChannels = 5;
    int numSessions = numChannels * pool.softMaxPerGroup / 2;

    for (int i = 0; i < numSessions; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(Mockito.mock(Listener.class), new Metadata());
    }

    verify(channelSupplier, times(numChannels)).get();

    int i = 0;
    // Start and finish all sessions.
    for (ClientCall.Listener<Object> listener : listener.getAllValues()) {
      // Afe Id of 0 creates an empty protobuf which does not get picks up in
      // onHeaders, this is why we start with 555.
      PeerInfo peerInfo =
          PeerInfo.newBuilder().setApplicationFrontendId(555 + i / numChannels).build();
      Metadata headers = new Metadata();
      headers.put(
          SessionStreamImpl.PEER_INFO_KEY,
          Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
      listener.onHeaders(headers);
      i++;
      listener.onClose(Status.OK, new Metadata());
    }

    pool.serviceChannels();
    verify(channel, times(numChannels - pool.minGroups)).shutdown();

    pool.close();
  }

  @Test
  void testDownsizeToOptimal() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    Clock clock = Mockito.mock(Clock.class);
    when(clock.instant()).thenReturn(Instant.now());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(
            channelSupplier, defaultConfig, "pool", debugTagTracer, bgExecutor, clock);

    int numChannels = 5;
    int numSessions = numChannels * pool.softMaxPerGroup / 2;

    for (int i = 0; i < numSessions; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(Mockito.mock(Listener.class), new Metadata());
    }

    verify(channelSupplier, times(numChannels)).get();

    int i = 0;
    // Start all sessions.
    for (ClientCall.Listener<Object> listener : listener.getAllValues()) {
      // Afe Id of 0 creates an empty protobuf which does not get picks up in
      // onHeaders, this is why we start with 555.
      PeerInfo peerInfo =
          PeerInfo.newBuilder().setApplicationFrontendId(555 + i / numChannels).build();
      Metadata headers = new Metadata();
      headers.put(
          SessionStreamImpl.PEER_INFO_KEY,
          Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
      listener.onHeaders(headers);
      i++;
    }

    // Close all sessions from channel 0 (the first softMaxPerGroup/2 listeners) so ch0 has
    // 0 outstanding. serviceChannels() picks the idle channel as drain candidate and removes it
    // immediately (DRAINING channels with 0 outstanding are removed at drain time, not later).
    for (int j = 0; j < pool.softMaxPerGroup / 2; j++) {
      listener.getAllValues().get(j).onClose(Status.OK, new Metadata());
    }

    // 20 sessions remain across 5 channels; ch0 has 0 outstanding, ch1-4 have 5 each.
    // target = ceil(20 * 2.0 / 10) = 4; ch0 wins drain candidate sort (fewest outstanding).
    pool.serviceChannels();

    // ch0 has 0 outstanding → removed immediately → shutdown() called once.
    verify(channel, times(numChannels - 4)).shutdown();

    pool.close();
  }

  @Test
  void testRecycleChannelOnUnimplemented() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPool pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    // Only 1 channel created initially
    verify(channelSupplier, times(1)).get();

    // Release with UNIMPLEMENTED status
    ClientCall.Listener<Object> value = listener.getValue();
    value.onClose(Status.UNIMPLEMENTED, new Metadata());

    // The channel should be shutdown
    verify(channel, times(1)).shutdown();

    // And a new channel should be requested from the supplier
    verify(channelSupplier, times(2)).get();

    pool.close();
  }

  @Test
  void testRecycleChannelInGroupOnUnimplemented() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    ChannelPool pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    ClientCall.Listener<Object> value = listener.getValue();

    // Assign to a group by providing AFE ID
    PeerInfo peerInfo = PeerInfo.newBuilder().setApplicationFrontendId(555).build();
    Metadata headers = new Metadata();
    headers.put(
        SessionStreamImpl.PEER_INFO_KEY,
        Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
    value.onHeaders(headers);

    // This call is successful
    value.onClose(Status.OK, new Metadata());

    // Another call
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    value = listener.getValue();

    // Release with UNIMPLEMENTED status
    value.onClose(Status.UNIMPLEMENTED, new Metadata());

    // The channel should be shutdown
    verify(channel, times(1)).shutdown();

    // And a new channel should be requested from the supplier
    verify(channelSupplier, times(2)).get();

    pool.close();
  }

  @Test
  void testDoubleRecycleCreatesExtraChannel() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // Create 2 streams on the same channel
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    // Initially 1 channel
    verify(channelSupplier, times(1)).get();

    // Trigger first recycle via first stream
    ClientCall.Listener<Object> listener1 = listener.getAllValues().get(0);
    listener1.onClose(Status.UNIMPLEMENTED, new Metadata());

    // Channel should be recycled (shutdown + addChannel)
    verify(channel, times(1)).shutdown();
    // Now isShutdown returns true for the channel
    when(channel.isShutdown()).thenReturn(true);
    verify(channelSupplier, times(2)).get();

    // Trigger second recycle via second stream on the SAME (already recycled) channel
    ClientCall.Listener<Object> listener2 = listener.getAllValues().get(1);
    listener2.onClose(Status.UNIMPLEMENTED, new Metadata());

    // BUG: This should NOT cause another addChannel() or shutdown()
    // If it fails, times(3) will be true.
    verify(channelSupplier, times(2)).get();
    verify(channel, times(1)).shutdown();

    pool.close();
  }

  @Test
  void testRecycledChannelDoesNotRejoinPool() throws InterruptedException {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // 1. Create stream1 on channel1
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    // 2. Create stream2 on channel1 to trigger recycle
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(Mockito.mock(Listener.class), new Metadata());

    ClientCall.Listener<Object> listener1 = listener.getAllValues().get(0);
    ClientCall.Listener<Object> listener2 = listener.getAllValues().get(1);

    // Prepare channel2 that will be picked up by addChannel during recycling
    ManagedChannel channel2 = Mockito.mock(ManagedChannel.class);
    when(channelSupplier.get()).thenReturn(channel2);
    when(channel2.newCall(any(), any())).thenReturn(clientCall);

    // 3. Recycle channel1 via stream2
    listener2.onClose(Status.UNIMPLEMENTED, new Metadata());
    verify(channel, times(1)).shutdown();
    // channel1 is now removed from the pool's channel list by removeChannel().

    // 4. stream1 (on recycled channel1) receives headers with AFE ID
    PeerInfo peerInfo =
        PeerInfo.newBuilder()
            .setApplicationFrontendId(555)
            .setTransportType(TransportType.TRANSPORT_TYPE_SESSION_UNKNOWN)
            .build();
    Metadata headers = new Metadata();
    headers.put(
        SessionStreamImpl.PEER_INFO_KEY,
        Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
    listener1.onHeaders(headers);

    // 5. Try to create a new stream.
    // It should NOT pick channel1 because it's recycled/shutdown.
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);

    // BUG: If channel1 was re-added to a group, the picker might have picked it.
    // channel.newCall was called 2 times (steps 1 and 2). It should NOT be called a 3rd time.
    verify(channel, times(2)).newCall(any(), any());
    // Instead, it should be called on channel2
    verify(channel2, times(1)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testRecycleChannelOnConsecutiveFailures() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());

      // Should not be recycled yet
      verify(channel, times(0)).shutdown();
      verify(channelSupplier, times(1)).get();
    }

    // 5th failure
    pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
        .start(mock(Listener.class), new Metadata());
    listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());

    // Now it should be recycled
    verify(channel, times(1)).shutdown();
    verify(channelSupplier, times(2)).get();

    pool.close();
  }

  @Test
  void testResetConsecutiveFailuresOnSuccess() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    // 4 failures
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    verify(channel, times(0)).shutdown();

    // A success: onHeaders (which calls onBeforeSessionStart) followed by afterSessionStart()
    SessionStream stream =
        pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    stream.start(mock(Listener.class), new Metadata());

    PeerInfo peerInfo = PeerInfo.newBuilder().setApplicationFrontendId(555).build();
    Metadata headers = new Metadata();
    headers.put(
        SessionStreamImpl.PEER_INFO_KEY,
        Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
    listener.getValue().onHeaders(headers);
    stream.afterSessionStart();
    listener.getValue().onClose(Status.OK, new Metadata());

    // Another 4 failures - should still not recycle because counter was reset
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    verify(channel, times(0)).shutdown();

    pool.close();
  }

  @Test
  void testCancelledDoesNotIncrementFailures() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    for (int i = 0; i < 10; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.CANCELLED, new Metadata());
    }

    // Should never be recycled
    verify(channel, times(0)).shutdown();
    verify(channelSupplier, times(1)).get();

    pool.close();
  }

  @Test
  void testRecycleChannelBackoff() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());

    Ticker ticker = mock(Ticker.class);
    long startNanos = TimeUnit.SECONDS.toNanos(1);
    final AtomicLong time = new AtomicLong(startNanos);
    when(ticker.read()).thenAnswer(invocation -> time.get());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(
            channelSupplier,
            defaultConfig,
            "pool",
            debugTagTracer,
            bgExecutor,
            Clock.systemUTC(),
            ticker);

    // --- First Recycle ---
    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    // Should be recycled once
    verify(channel, times(1)).shutdown();
    verify(channelSupplier, times(2)).get(); // 1 initial + 1 recycle

    // --- Second Recycle (Immediate, same time) ---
    // Time has not advanced. Backoff is now 2ms.
    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    // Should NOT be recycled again because of backoff
    verify(channel, times(1)).shutdown();
    verify(channelSupplier, times(2)).get();

    // --- Third Recycle (After partial backoff, still blocked) ---
    // Advance time by 1ms (backoff is 2ms, so still blocked)
    time.addAndGet(TimeUnit.MILLISECONDS.toNanos(1));

    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    // Should still NOT be recycled
    verify(channel, times(1)).shutdown();
    verify(channelSupplier, times(2)).get();

    // --- Fourth Recycle (After full backoff) ---
    // Advance time by another 2ms (total 3ms from last recycle, which is > 2ms backoff)
    time.addAndGet(TimeUnit.MILLISECONDS.toNanos(2));

    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onClose(Status.UNAVAILABLE, new Metadata());
    }
    // Now it should be recycled again
    verify(channel, times(2)).shutdown();
    verify(channelSupplier, times(3)).get();

    pool.close();
  }

  @Test
  void testPreOpenSessionFailureWithPeerInfoIncrementsFailures() {
    when(channelSupplier.get()).thenReturn(channel);
    when(channel.newCall(any(), any())).thenReturn(clientCall);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, defaultConfig, debugTagTracer, bgExecutor);

    PeerInfo peerInfo = PeerInfo.newBuilder().setApplicationFrontendId(555).build();
    Metadata headers = new Metadata();
    headers.put(
        SessionStreamImpl.PEER_INFO_KEY,
        Base64.getEncoder().encodeToString(peerInfo.toByteArray()));

    // 5 pre-OpenSessionResponse rejections (onHeaders with PeerInfo followed by onClose(!OK)
    // without OpenSessionResponse) must count as consecutive failures and recycle the channel.
    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onHeaders(headers);
      listener.getValue().onClose(Status.RESOURCE_EXHAUSTED, new Metadata());
    }

    verify(channel, times(1)).shutdown();
    verify(channelSupplier, times(2)).get();

    pool.close();
  }

  @Test
  void testNewStreamCapsActiveChannelsAtMaxGroups() {
    ChannelPoolConfiguration config =
        ChannelPoolConfiguration.newBuilder()
            .setMinServerCount(2)
            .setMaxServerCount(3)
            .setPerServerSessionCount(5)
            .build();
    ManagedChannel channel1 = mockChannel();
    ManagedChannel channel2 = mockChannel();
    ManagedChannel channel3 = mockChannel();
    when(channelSupplier.get()).thenReturn(channel1, channel2, channel3);

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, config, debugTagTracer, bgExecutor);

    for (int i = 0; i < 30; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }

    verify(channelSupplier, times(3)).get();
    verify(channel1, times(10)).newCall(any(), any());
    verify(channel2, times(10)).newCall(any(), any());
    verify(channel3, times(10)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testNewStreamCapsAtMaxGroupsWhenAllAfesAtSoftMax() {
    ChannelPoolConfiguration config =
        ChannelPoolConfiguration.newBuilder()
            .setMinServerCount(1)
            .setMaxServerCount(2)
            .setPerServerSessionCount(4)
            .build();
    ManagedChannel channel1 = mockChannel();
    ManagedChannel channel2 = mockChannel();
    when(channelSupplier.get()).thenReturn(channel1, channel2);
    doNothing().when(clientCall).start(listener.capture(), any());
    doReturn(Attributes.EMPTY).when(clientCall).getAttributes();

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, config, debugTagTracer, bgExecutor);

    Metadata afe1Headers = peerInfoHeaders(100);
    Metadata afe2Headers = peerInfoHeaders(200);

    // Fill AFE 100 on channel1 and AFE 200 on channel2 up to softMaxPerGroup (4).
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onHeaders(afe1Headers);
    }
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
      listener.getValue().onHeaders(afe2Headers);
    }

    // All AFEs are at cap and activeCount == maxGroups (2); reuse existing ACTIVE channels.
    for (int i = 0; i < 6; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
    }

    verify(channelSupplier, times(2)).get();
    verify(channel1, times(7)).newCall(any(), any());
    verify(channel2, times(7)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testDrainingChannelsExcludedAndActiveCappedAtMaxGroups() {
    ChannelPoolConfiguration config =
        ChannelPoolConfiguration.newBuilder()
            .setMinServerCount(1)
            .setMaxServerCount(4)
            .setPerServerSessionCount(4)
            .build();
    ManagedChannel channel1 = mockChannel();
    ManagedChannel channel2 = mockChannel();
    ManagedChannel channel3 = mockChannel();
    ManagedChannel channel4 = mockChannel();
    ManagedChannel channel5 = mockChannel();
    when(channelSupplier.get()).thenReturn(channel1, channel2, channel3, channel4);

    Clock clock = mock(Clock.class);
    AtomicLong epochSeconds = new AtomicLong(1000);
    when(clock.instant()).thenAnswer(inv -> Instant.ofEpochSecond(epochSeconds.incrementAndGet()));

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, config, "pool", debugTagTracer, bgExecutor, clock);

    // Fill 4 channels to diversityReuseThreshold (2 each).
    for (int i = 0; i < 8; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }
    verify(channelSupplier, times(4)).get();

    // Lower maxGroups to 2; streams before serviceChannels() must not create a 5th channel.
    pool.updateConfig(config.toBuilder().setMaxServerCount(2).build());
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }
    verify(channelSupplier, times(4)).get();

    // serviceChannels() marks the 2 oldest channels (channel1, channel2) DRAINING.
    pool.serviceChannels();

    // New streams must only go to ACTIVE channels (channel3, channel4), staying at maxGroups (2).
    for (int i = 0; i < 4; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }
    verify(channelSupplier, times(4)).get();
    verify(channel1, times(3)).newCall(any(), any());
    verify(channel2, times(3)).newCall(any(), any());
    verify(channel3, times(5)).newCall(any(), any());
    verify(channel4, times(5)).newCall(any(), any());

    // Raising maxGroups to 3 while 2 channels are DRAINING allows 1 new ACTIVE channel, then stops.
    pool.updateConfig(config.toBuilder().setMaxServerCount(3).build());
    when(channelSupplier.get()).thenReturn(channel5);
    for (int i = 0; i < 5; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT);
    }
    verify(channelSupplier, times(5)).get();
    verify(channel1, times(3)).newCall(any(), any());
    verify(channel2, times(3)).newCall(any(), any());
    verify(channel5, times(5)).newCall(any(), any());

    pool.close();
  }

  @Test
  void testRecycleChannelDoesNotExceedLoweredMaxGroups() {
    ChannelPoolConfiguration config =
        ChannelPoolConfiguration.newBuilder()
            .setMinServerCount(1)
            .setMaxServerCount(3)
            .setPerServerSessionCount(2)
            .build();
    ManagedChannel channel1 = mockChannel();
    ManagedChannel channel2 = mockChannel();
    ManagedChannel channel3 = mockChannel();
    when(channelSupplier.get()).thenReturn(channel1, channel2, channel3);
    doNothing().when(clientCall).start(listener.capture(), any());

    ChannelPoolDpImpl pool =
        new ChannelPoolDpImpl(channelSupplier, config, debugTagTracer, bgExecutor);

    for (int i = 0; i < 3; i++) {
      pool.newStream(FakeSessionGrpc.getOpenSessionMethod(), CallOptions.DEFAULT)
          .start(mock(Listener.class), new Metadata());
    }
    verify(channelSupplier, times(3)).get();

    // Lower maxGroups below remaining active channels before recycling channel1.
    pool.updateConfig(config.toBuilder().setMaxServerCount(1).build());
    listener.getAllValues().get(0).onClose(Status.UNIMPLEMENTED, new Metadata());

    verify(channel1, times(1)).shutdown();
    // 2 ACTIVE channels still remain (>= maxGroups 1), so no replacement channel is created.
    verify(channelSupplier, times(3)).get();

    pool.close();
  }

  private ManagedChannel mockChannel() {
    ManagedChannel ch = mock(ManagedChannel.class);
    when(ch.newCall(any(), any())).thenReturn(clientCall);
    return ch;
  }

  private static Metadata peerInfoHeaders(long afeId) {
    PeerInfo peerInfo = PeerInfo.newBuilder().setApplicationFrontendId(afeId).build();
    Metadata headers = new Metadata();
    headers.put(
        SessionStreamImpl.PEER_INFO_KEY,
        Base64.getEncoder().encodeToString(peerInfo.toByteArray()));
    return headers;
  }
}

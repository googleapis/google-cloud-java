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

import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.PeerInfo.TransportType;
import com.google.bigtable.v2.SessionRequest;
import com.google.bigtable.v2.SessionResponse;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import io.grpc.Metadata;
import io.grpc.Status;
import javax.annotation.Nullable;

public interface SessionStream {
  public static final PeerInfo DISCONNECTED_PEER_INFO =
      PeerInfo.newBuilder().setTransportType(TransportType.TRANSPORT_TYPE_SESSION_UNKNOWN).build();
  public static final TransportInfo DISCONNECTED_TRANSPORT_INFO =
      TransportInfo.from(DISCONNECTED_PEER_INFO);

  public PeerInfo getPeerInfo();

  public TransportInfo getTransportInfo();

  public void start(Listener responseListener, Metadata headers);

  public void afterSessionStart();

  public void sendMessage(SessionRequest request);

  public void halfClose();

  public void forceClose(@Nullable String message, @Nullable Throwable cause);

  /**
   * Callbacks for session stream events.
   *
   * <p><b>Invariant:</b> callbacks are delivered on Netty I/O threads via {@code DirectExecutor}.
   * All work must be fast and non-blocking — any user-facing or potentially blocking work must be
   * dispatched onto the session {@code SynchronizationContext} (which then forwards to the op
   * executor) before returning. Violating this stalls the channel.
   */
  public interface Listener {
    void onBeforeSessionStart(PeerInfo peerInfo);

    void onMessage(SessionResponse msg);

    void onClose(Status status, Metadata trailers);
  }

  public static class ForwardingListener implements Listener {
    private final Listener delegate;

    public ForwardingListener(Listener delegate) {
      this.delegate = delegate;
    }

    @Override
    public void onBeforeSessionStart(PeerInfo peerInfo) {
      delegate.onBeforeSessionStart(peerInfo);
    }

    @Override
    public void onMessage(SessionResponse msg) {
      delegate.onMessage(msg);
    }

    @Override
    public void onClose(Status status, Metadata trailers) {
      delegate.onClose(status, trailers);
    }
  }
}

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
package com.google.cloud.bigtable.data.v2.internal.session.fake;

import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.SessionRequest;
import com.google.bigtable.v2.SessionResponse;
import com.google.cloud.bigtable.data.v2.internal.channels.SessionStream;
import io.grpc.Metadata;
import io.grpc.Status;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;

public final class DirectSessionStream implements SessionStream {
  private final PeerInfo peerInfo;
  private volatile Listener listener;
  private final List<SessionRequest> sentRequests = Collections.synchronizedList(new ArrayList<>());
  private final AtomicInteger forceCloseCount = new AtomicInteger();
  private final AtomicReference<String> forceCloseMessage = new AtomicReference<>();

  public DirectSessionStream() {
    this(SessionStream.DISCONNECTED_PEER_INFO);
  }

  public DirectSessionStream(PeerInfo peerInfo) {
    this.peerInfo = peerInfo;
  }

  @Override
  public PeerInfo getPeerInfo() {
    return peerInfo;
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
  public void forceClose(@Nullable String message, @Nullable Throwable cause) {
    forceCloseCount.incrementAndGet();
    forceCloseMessage.set(message);
  }

  public void deliver(SessionResponse response) {
    listener.onMessage(response);
  }

  public void close(Status status, Metadata trailers) {
    listener.onClose(status, trailers);
  }

  public int getForceCloseCount() {
    return forceCloseCount.get();
  }

  @Nullable
  public String getForceCloseMessage() {
    return forceCloseMessage.get();
  }

  public boolean hasVirtualRpcRequest() {
    synchronized (sentRequests) {
      for (SessionRequest req : sentRequests) {
        if (req.hasVirtualRpc()) {
          return true;
        }
      }
    }
    return false;
  }
}

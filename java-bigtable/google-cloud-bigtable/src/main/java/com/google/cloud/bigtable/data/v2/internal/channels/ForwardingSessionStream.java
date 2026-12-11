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
import com.google.bigtable.v2.SessionRequest;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import io.grpc.Metadata;
import javax.annotation.Nullable;

public class ForwardingSessionStream implements SessionStream {
  private final SessionStream delegate;

  public ForwardingSessionStream(SessionStream delegate) {
    this.delegate = delegate;
  }

  @Override
  public PeerInfo getPeerInfo() {
    return delegate.getPeerInfo();
  }

  @Override
  public TransportInfo getTransportInfo() {
    return delegate.getTransportInfo();
  }

  @Override
  public void start(Listener responseListener, Metadata headers) {
    delegate.start(responseListener, headers);
  }

  @Override
  public void afterSessionStart() {
    delegate.afterSessionStart();
  }

  @Override
  public void sendMessage(SessionRequest request) {
    delegate.sendMessage(request);
  }

  @Override
  public void halfClose() {
    delegate.halfClose();
  }

  @Override
  public void forceClose(@Nullable String message, @Nullable Throwable cause) {
    delegate.forceClose(message, cause);
  }
}

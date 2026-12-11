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
package com.google.cloud.bigtable.data.v2.internal.api;

import com.google.bigtable.v2.CloseSessionRequest;
import com.google.bigtable.v2.FeatureFlags;
import com.google.bigtable.v2.SessionCheckAndMutateRowRequest;
import com.google.bigtable.v2.SessionCheckAndMutateRowResponse;
import com.google.bigtable.v2.SessionMutateRowRequest;
import com.google.bigtable.v2.SessionMutateRowResponse;
import com.google.bigtable.v2.SessionReadModifyWriteRowRequest;
import com.google.bigtable.v2.SessionReadModifyWriteRowResponse;
import com.google.bigtable.v2.SessionReadRowRequest;
import com.google.bigtable.v2.SessionReadRowResponse;
import com.google.cloud.bigtable.data.v2.internal.channels.ChannelPool;
import com.google.cloud.bigtable.data.v2.internal.channels.ChannelPoolOptions;
import com.google.cloud.bigtable.data.v2.internal.channels.TenantKey;
import com.google.cloud.bigtable.data.v2.internal.csm.Metrics;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.VRpcTracer;
import com.google.cloud.bigtable.data.v2.internal.csm.tracers.VRpcTracerFactory;
import com.google.cloud.bigtable.data.v2.internal.middleware.RetryingVRpc;
import com.google.cloud.bigtable.data.v2.internal.middleware.VOperationImpl;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcListener;
import com.google.cloud.bigtable.data.v2.internal.session.BigtableTimer;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPool;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolImpl;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.cloud.bigtable.data.v2.internal.session.VRpcDescriptor;
import com.google.cloud.bigtable.data.v2.internal.util.ClientConfigurationManager;
import com.google.common.annotations.VisibleForTesting;
import com.google.protobuf.Message;
import io.grpc.CallOptions;
import io.grpc.Context;
import io.grpc.Deadline;
import io.grpc.Metadata;
import java.util.concurrent.Executor;

class TableBase implements AutoCloseable {
  private final SessionPool<?> sessionPool;
  private final BigtableTimer timer;
  private final Executor userCallbackExecutor;
  private final VRpcTracerFactory readRowTracerFactory;
  private final VRpcTracerFactory mutateRowTracerFactory;
  private final VRpcTracerFactory checkAndMutateRowTracerFactory;
  private final VRpcTracerFactory readModifyWriteRowTracerFactory;
  private final VRpcDescriptor<?, SessionReadRowRequest, SessionReadRowResponse> readRowDescriptor;
  private final VRpcDescriptor<?, SessionMutateRowRequest, SessionMutateRowResponse>
      mutateRowDescriptor;
  private final VRpcDescriptor<?, SessionCheckAndMutateRowRequest, SessionCheckAndMutateRowResponse>
      checkAndMutateRowDescriptor;
  private final VRpcDescriptor<
          ?, SessionReadModifyWriteRowRequest, SessionReadModifyWriteRowResponse>
      readModifyWriteRowDescriptor;

  static <ReqT extends Message> TableBase createAndStart(
      ReqT openReq,
      VRpcDescriptor.SessionDescriptor<ReqT> sessionDescriptor,
      VRpcDescriptor<?, SessionReadRowRequest, SessionReadRowResponse> readRowDescriptor,
      VRpcDescriptor<?, SessionMutateRowRequest, SessionMutateRowResponse> mutateRowDescriptor,
      VRpcDescriptor<?, SessionCheckAndMutateRowRequest, SessionCheckAndMutateRowResponse>
          checkAndMutateRowDescriptor,
      VRpcDescriptor<?, SessionReadModifyWriteRowRequest, SessionReadModifyWriteRowResponse>
          readModifyWriteRowDescriptor,
      FeatureFlags featureFlags,
      ClientInfo clientInfo,
      ClientConfigurationManager configManager,
      ChannelPool channelPool,
      CallOptions callOptions,
      String sessionPoolName,
      Metrics metrics,
      BigtableTimer timer,
      Executor backgroundExecutor,
      Executor userCallbackExecutor) {

    // Stamp the tenant key so ChannelPoolDpImpl can make tenant-aware placement decisions.
    CallOptions stamped =
        callOptions.withOption(
            ChannelPoolOptions.TENANT_KEY_OPTION,
            new TenantKey(clientInfo.getInstanceName(), clientInfo.getAppProfileId()));

    SessionPool<ReqT> sessionPool =
        new SessionPoolImpl<>(
            metrics,
            featureFlags,
            clientInfo,
            configManager,
            channelPool,
            stamped,
            sessionDescriptor,
            sessionPoolName,
            timer,
            backgroundExecutor);

    sessionPool.start(openReq, new Metadata());

    return new TableBase(
        sessionPool,
        readRowDescriptor,
        mutateRowDescriptor,
        checkAndMutateRowDescriptor,
        readModifyWriteRowDescriptor,
        metrics,
        timer,
        userCallbackExecutor);
  }

  @VisibleForTesting
  TableBase(
      SessionPool<?> sessionPool,
      VRpcDescriptor<?, SessionReadRowRequest, SessionReadRowResponse> readRowDescriptor,
      VRpcDescriptor<?, SessionMutateRowRequest, SessionMutateRowResponse> mutateRowDescriptor,
      VRpcDescriptor<?, SessionCheckAndMutateRowRequest, SessionCheckAndMutateRowResponse>
          checkAndMutateRowDescriptor,
      VRpcDescriptor<?, SessionReadModifyWriteRowRequest, SessionReadModifyWriteRowResponse>
          readModifyWriteRowDescriptor,
      Metrics metrics,
      BigtableTimer timer,
      Executor userCallbackExecutor) {
    this.sessionPool = sessionPool;
    this.readRowDescriptor = readRowDescriptor;
    this.mutateRowDescriptor = mutateRowDescriptor;
    this.checkAndMutateRowDescriptor = checkAndMutateRowDescriptor;
    this.readModifyWriteRowDescriptor = readModifyWriteRowDescriptor;
    SessionPoolInfo poolInfo = sessionPool.getInfo();
    this.readRowTracerFactory = metrics.newTableTracerFactory(poolInfo, readRowDescriptor);
    this.mutateRowTracerFactory = metrics.newTableTracerFactory(poolInfo, mutateRowDescriptor);
    this.checkAndMutateRowTracerFactory =
        metrics.newTableTracerFactory(poolInfo, checkAndMutateRowDescriptor);
    this.readModifyWriteRowTracerFactory =
        metrics.newTableTracerFactory(poolInfo, readModifyWriteRowDescriptor);
    this.timer = timer;
    this.userCallbackExecutor = userCallbackExecutor;
  }

  @Override
  public void close() {
    sessionPool.close(
        CloseSessionRequest.newBuilder()
            .setReason(CloseSessionRequest.CloseSessionReason.CLOSE_SESSION_REASON_USER)
            .setDescription("user closed session")
            .build());
  }

  public SessionPool<?> getSessionPool() {
    return sessionPool;
  }

  public void readRow(
      SessionReadRowRequest req, VRpcListener<SessionReadRowResponse> listener, Deadline deadline) {
    RetryingVRpc<SessionReadRowRequest, SessionReadRowResponse> retry =
        new RetryingVRpc<>(() -> sessionPool.newCall(readRowDescriptor), timer);
    VRpcTracer tracer = readRowTracerFactory.newTracer(deadline);

    new VOperationImpl<>(retry, Context.current(), userCallbackExecutor, tracer, deadline, true)
        .start(req, listener);
  }

  public void mutateRow(
      SessionMutateRowRequest req,
      VRpcListener<SessionMutateRowResponse> listener,
      Deadline deadline) {
    RetryingVRpc<SessionMutateRowRequest, SessionMutateRowResponse> retry =
        new RetryingVRpc<>(() -> sessionPool.newCall(mutateRowDescriptor), timer);
    boolean idempotent = Util.isIdempotent(req.getMutationsList());
    VRpcTracer tracer = mutateRowTracerFactory.newTracer(deadline);

    new VOperationImpl<>(
            retry, Context.current(), userCallbackExecutor, tracer, deadline, idempotent)
        .start(req, listener);
  }

  public void checkAndMutateRow(
      SessionCheckAndMutateRowRequest req,
      VRpcListener<SessionCheckAndMutateRowResponse> listener,
      Deadline deadline) {
    // RetryingVRpc is still needed even for non-idempotent ops: the idempotent=false flag prevents
    // client-initiated retries on application-level errors, but the server may still direct a retry
    // via response status.
    RetryingVRpc<SessionCheckAndMutateRowRequest, SessionCheckAndMutateRowResponse> retry =
        new RetryingVRpc<>(() -> sessionPool.newCall(checkAndMutateRowDescriptor), timer);
    VRpcTracer tracer = checkAndMutateRowTracerFactory.newTracer(deadline);
    new VOperationImpl<>(retry, Context.current(), userCallbackExecutor, tracer, deadline, false)
        .start(req, listener);
  }

  public void readModifyWriteRow(
      SessionReadModifyWriteRowRequest req,
      VRpcListener<SessionReadModifyWriteRowResponse> listener,
      Deadline deadline) {
    // RetryingVRpc is still needed even for non-idempotent ops: the idempotent=false flag prevents
    // client-initiated retries on application-level errors, but the server may still direct a retry
    // via response status.
    RetryingVRpc<SessionReadModifyWriteRowRequest, SessionReadModifyWriteRowResponse> retry =
        new RetryingVRpc<>(() -> sessionPool.newCall(readModifyWriteRowDescriptor), timer);
    VRpcTracer tracer = readModifyWriteRowTracerFactory.newTracer(deadline);
    new VOperationImpl<>(retry, Context.current(), userCallbackExecutor, tracer, deadline, false)
        .start(req, listener);
  }
}

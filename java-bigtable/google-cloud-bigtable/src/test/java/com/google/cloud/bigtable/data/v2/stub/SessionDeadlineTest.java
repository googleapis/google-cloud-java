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
package com.google.cloud.bigtable.data.v2.stub;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.fail;

import com.google.api.core.ApiFuture;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.auth.Credentials;
import com.google.bigtable.v2.BigtableGrpc;
import com.google.bigtable.v2.ClientConfiguration;
import com.google.bigtable.v2.GetClientConfigurationRequest;
import com.google.bigtable.v2.OpenSessionResponse;
import com.google.bigtable.v2.PeerInfo;
import com.google.bigtable.v2.SessionDiversionConfiguration;
import com.google.bigtable.v2.SessionMutateRowResponse;
import com.google.bigtable.v2.SessionReadRowResponse;
import com.google.bigtable.v2.SessionRequest;
import com.google.bigtable.v2.SessionResponse;
import com.google.bigtable.v2.SessionScopeDiversionConfiguration;
import com.google.bigtable.v2.TableRequest;
import com.google.bigtable.v2.TableResponse;
import com.google.bigtable.v2.VirtualRpcResponse;
import com.google.cloud.bigtable.data.v2.BigtableDataSettings;
import com.google.cloud.bigtable.data.v2.internal.util.ClientConfigurationManager;
import com.google.cloud.bigtable.data.v2.models.BulkMutation;
import com.google.cloud.bigtable.data.v2.models.Mutation;
import com.google.cloud.bigtable.data.v2.models.Query;
import com.google.cloud.bigtable.data.v2.models.Row;
import com.google.cloud.bigtable.data.v2.models.RowMutation;
import com.google.cloud.bigtable.data.v2.models.TableId;
import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.util.Durations;
import io.grpc.Context;
import io.grpc.ForwardingServerCall;
import io.grpc.Metadata;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SessionDeadlineTest {

  private Server server;
  private EnhancedBigtableStubSettings defaultSettings;
  private FakeDataService fakeDataService;
  private ScheduledExecutorService contextScheduler;

  @Before
  public void setUp() throws IOException {
    contextScheduler = Executors.newSingleThreadScheduledExecutor();
    fakeDataService = new FakeDataService();
    server =
        NettyServerBuilder.forPort(0)
            .addService(fakeDataService)
            .intercept(new ResponseHeaderInterceptor())
            .build()
            .start();

    defaultSettings =
        BigtableDataSettings.newBuilderForEmulator(server.getPort())
            .setProjectId("fake-project")
            .setInstanceId("fake-instance")
            .setAppProfileId("fake-app-profile")
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build()
            .getStubSettings();
  }

  @After
  public void tearDown() throws InterruptedException {
    if (contextScheduler != null) {
      contextScheduler.shutdownNow();
    }
    if (fakeDataService != null) {
      fakeDataService.shutdown();
    }
    if (server != null) {
      server.shutdownNow();
      server.awaitTermination();
    }
  }

  @Test(timeout = 1000)
  public void testShortDeadlineCancellation() throws Exception {
    EnhancedBigtableStubSettings settings =
        defaultSettings.toBuilder().setSessionsEnabled(true).build();

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settings)) {
      Query request = Query.create(TableId.of("fake-table")).rowKey("row-key");

      try (io.grpc.Context.CancellableContext ctx =
          io.grpc.Context.current().withDeadlineAfter(5, TimeUnit.MILLISECONDS, contextScheduler)) {

        ctx.run(
            () -> {
              ApiFuture<Row> future = stub.readRowCallable().futureCall(request);
              try {
                future.get();
                fail("Should throw exception");
              } catch (ExecutionException e) {
                assertThat(e).hasMessageThat().contains("DEADLINE_EXCEEDED");
              } catch (InterruptedException e) {
                fail("Should not throw interrupted exception");
              }
            });
      }
    }
  }

  @Test(timeout = 10000)
  public void testMissedHeartbeat() throws Exception {
    EnhancedBigtableStubSettings settings =
        defaultSettings.toBuilder().setSessionsEnabled(true).build();

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settings)) {
      Query request = Query.create(TableId.of("fake-table")).rowKey("row-key");

      try (Context.CancellableContext ctx =
          Context.current().withDeadlineAfter(1, TimeUnit.SECONDS, contextScheduler)) {
        ctx.run(
            () -> {
              ApiFuture<Row> future = stub.readRowCallable().futureCall(request);
              try {
                future.get();
                fail("Should throw exception");
              } catch (ExecutionException e) {
                assertThat(e).hasMessageThat().contains("missed heartbeat");
              } catch (InterruptedException e) {
                fail("Should not throw interrupted exception");
              }
            });
      }
    }
  }

  @Test
  public void testRetrySettingsDeadlinePropagatedToSessionChannel() throws Exception {
    RetrySettings readRowRetrySettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofSeconds(1))
            .setInitialRpcTimeoutDuration(Duration.ofMillis(10))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(10))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofMinutes(1))
            .setMaxAttempts(1)
            .build();
    RetrySettings readRowsRetrySettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofSeconds(1))
            .setInitialRpcTimeoutDuration(Duration.ofMillis(10))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(10))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofMinutes(1))
            .setMaxAttempts(1)
            .build();
    RetrySettings mutateRowRetrySettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofSeconds(1))
            .setInitialRpcTimeoutDuration(Duration.ofMillis(10))
            .setMaxRpcTimeoutDuration(Duration.ofMillis(10))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofMinutes(1))
            .setMaxAttempts(1)
            .build();
    EnhancedBigtableStubSettings.Builder settingsBuilder =
        defaultSettings.toBuilder()
            .setSessionsEnabled(true)
            .setCredentialsProvider(FixedCredentialsProvider.create(new FakeCredentials()));
    settingsBuilder.readRowSettings().setRetrySettings(readRowRetrySettings);
    settingsBuilder.mutateRowSettings().setRetrySettings(mutateRowRetrySettings);
    settingsBuilder.readRowsSettings().setRetrySettings(readRowsRetrySettings);
    EnhancedBigtableStubSettings settings = settingsBuilder.build();

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settings);
        Context.CancellableContext ambientCtx =
            Context.current().withDeadlineAfter(30, TimeUnit.SECONDS, contextScheduler)) {
      ambientCtx.run(
          () -> {
            try {
              stub.readRowCallable().futureCall(Query.create("fake-table").rowKey("row-key")).get();
            } catch (Exception e) {
              // client would throw missed heartbeat exception which is expected.
              // but the deadline should still be captured.
            }

            assertThat(fakeDataService.capturedDeadlines).isNotEmpty();
            com.google.protobuf.Duration captured = fakeDataService.capturedDeadlines.poll();
            assertThat(captured).isNotNull();
            assertThat(Durations.toMillis(captured)).isAtMost(Duration.ofSeconds(10).toMillis());
            assertThat(Durations.toMillis(captured)).isGreaterThan(10);

            try {
              stub.mutateRowCallable()
                  .call(RowMutation.create("fake-table", "row-key").setCell("cf", "q", "v"));
            } catch (Exception e) {
              // client would throw missed heartbeat exception which is expected.
              // but the deadline should still be captured.
            }

            assertThat(fakeDataService.capturedDeadlines).isNotEmpty();
            captured = fakeDataService.capturedDeadlines.poll();
            assertThat(captured).isNotNull();
            assertThat(Durations.toMillis(captured)).isAtMost(Duration.ofSeconds(10).toMillis());
            assertThat(Durations.toMillis(captured)).isGreaterThan(10);

            try {
              stub.readRowsCallable().call(Query.create("fake-table").rowKey("row-key")).stream()
                  .iterator()
                  .next();
            } catch (Exception e) {
              // client would throw missed heartbeat exception which is expected.
              // but the deadline should still be captured.
            }

            assertThat(fakeDataService.capturedDeadlines).isNotEmpty();
            captured = fakeDataService.capturedDeadlines.poll();
            assertThat(captured).isNotNull();
            assertThat(Durations.toMillis(captured)).isAtMost(Duration.ofSeconds(10).toMillis());
            assertThat(Durations.toMillis(captured)).isGreaterThan(10);
          });
    }
  }

  @Test(timeout = 10000)
  public void testReadRowSucceedsWithZeroTotalTimeoutAndInitialRpcTimeout() throws Exception {
    RetrySettings readRowRetrySettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(5))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(5))
            .build();
    EnhancedBigtableStubSettings.Builder settingsBuilder =
        defaultSettings.toBuilder().setSessionsEnabled(true);
    settingsBuilder.readRowSettings().setRetrySettings(readRowRetrySettings);
    fakeDataService.respondToVirtualRpcs = true;

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settingsBuilder.build())) {
      long beforeNanos = System.nanoTime();
      Row row =
          stub.readRowCallable().call(Query.create(TableId.of("fake-table")).rowKey("row-key"));
      long elapsedNanos = System.nanoTime() - beforeNanos;
      assertThat(row).isNotNull();
      assertThat(row.getKey()).isEqualTo(ByteString.copyFromUtf8("row-key"));
      assertCapturedDeadline(Duration.ofSeconds(5), elapsedNanos);
    }
  }

  @Test(timeout = 10000)
  public void testMutateRowMultiAttemptExceedingOpDefaultNotShrunk() throws Exception {
    RetrySettings mutateRowRetrySettings =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(5)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setRpcTimeoutMultiplier(1.0)
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .setInitialRetryDelayDuration(Duration.ofMillis(10))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofSeconds(60))
            .build();
    EnhancedBigtableStubSettings.Builder settingsBuilder =
        defaultSettings.toBuilder().setSessionsEnabled(true);
    settingsBuilder.mutateRowSettings().setRetrySettings(mutateRowRetrySettings);
    fakeDataService.respondToVirtualRpcs = true;

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settingsBuilder.build())) {
      long beforeNanos = System.nanoTime();
      stub.mutateRowCallable()
          .call(RowMutation.create(TableId.of("fake-table"), "row-key").setCell("cf", "q", "v"));
      long elapsedNanos = System.nanoTime() - beforeNanos;
      // 5 * 20s + (10 + 20 + 40 + 80)ms = 100_150ms (must not be shrunk to mutateRow's 60s
      // default)
      assertCapturedDeadline(Duration.ofMillis(100_150), elapsedNanos);
    }
  }

  @Test(timeout = 10000)
  public void testPointReadRowsAndPointBulkMutateFallbackToOpDefaults() throws Exception {
    RetrySettings unsetTimeouts =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(Duration.ZERO)
            .setMaxRpcTimeoutDuration(Duration.ZERO)
            .build();
    EnhancedBigtableStubSettings.Builder settingsBuilder =
        defaultSettings.toBuilder().setSessionsEnabled(true);
    settingsBuilder.readRowsSettings().setRetrySettings(unsetTimeouts);
    settingsBuilder.bulkMutateRowsSettings().setRetrySettings(unsetTimeouts);
    fakeDataService.respondToVirtualRpcs = true;

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settingsBuilder.build())) {
      long beforeReadNanos = System.nanoTime();
      Row row =
          stub
              .readRowsCallable()
              .call(Query.create(TableId.of("fake-table")).rowKey("row-key"))
              .stream()
              .iterator()
              .next();
      long readElapsedNanos = System.nanoTime() - beforeReadNanos;
      assertThat(row).isNotNull();
      assertThat(row.getKey()).isEqualTo(ByteString.copyFromUtf8("row-key"));
      assertCapturedDeadline(Duration.ofHours(12), readElapsedNanos);

      long beforeMutateNanos = System.nanoTime();
      stub.bulkMutateRowsCallable()
          .call(
              BulkMutation.create(TableId.of("fake-table"))
                  .add("row-key", Mutation.create().setCell("cf", "q", "v")));
      long mutateElapsedNanos = System.nanoTime() - beforeMutateNanos;
      assertCapturedDeadline(Duration.ofMinutes(10), mutateElapsedNanos);
    }
  }

  @Test(timeout = 10000)
  public void testPerCallRetrySettingsOverrideEndToEnd() throws Exception {
    RetrySettings stub5s =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ofSeconds(5))
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(5))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(5))
            .build();
    EnhancedBigtableStubSettings.Builder settingsBuilder =
        defaultSettings.toBuilder().setSessionsEnabled(true);
    settingsBuilder.readRowSettings().setRetrySettings(stub5s);
    fakeDataService.respondToVirtualRpcs = true;

    RetrySettings perCall1s =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(1))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(1))
            .build();
    RetrySettings perCall20s =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setMaxAttempts(0)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(20))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(20))
            .build();
    RetrySettings perCallUnset =
        RetrySettings.newBuilder()
            .setTotalTimeoutDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(Duration.ZERO)
            .setMaxRpcTimeoutDuration(Duration.ZERO)
            .build();

    try (EnhancedBigtableStub stub = EnhancedBigtableStub.create(settingsBuilder.build())) {
      // Shorter derived per-call timeout overrides 5s stub
      long before1Nanos = System.nanoTime();
      Row row1 =
          stub.readRowCallable()
              .call(
                  Query.create(TableId.of("fake-table")).rowKey("row-key"),
                  GrpcCallContext.createDefault().withRetrySettings(perCall1s));
      long elapsed1Nanos = System.nanoTime() - before1Nanos;
      assertThat(row1).isNotNull();
      assertCapturedDeadline(Duration.ofSeconds(1), elapsed1Nanos);

      // Longer derived per-call timeout replaces 5s stub instead of taking min(5s, 20s)
      long before2Nanos = System.nanoTime();
      Row row2 =
          stub.readRowCallable()
              .call(
                  Query.create(TableId.of("fake-table")).rowKey("row-key"),
                  GrpcCallContext.createDefault().withRetrySettings(perCall20s));
      long elapsed2Nanos = System.nanoTime() - before2Nanos;
      assertThat(row2).isNotNull();
      assertCapturedDeadline(Duration.ofSeconds(20), elapsed2Nanos);

      // Unset per-call RetrySettings clears 5s stub and uses longer 20s ambient deadline
      long before3Nanos = System.nanoTime();
      try (Context.CancellableContext ambient20s =
          Context.current().withDeadlineAfter(20, TimeUnit.SECONDS, contextScheduler)) {
        ambient20s.run(
            () -> {
              Row row3 =
                  stub.readRowCallable()
                      .call(
                          Query.create(TableId.of("fake-table")).rowKey("row-key"),
                          GrpcCallContext.createDefault().withRetrySettings(perCallUnset));
              assertThat(row3).isNotNull();
            });
      }
      long elapsed3Nanos = System.nanoTime() - before3Nanos;
      assertCapturedDeadline(Duration.ofSeconds(20), elapsed3Nanos);
    }
  }

  private void assertCapturedDeadline(Duration expected, long elapsedNanos) {
    com.google.protobuf.Duration captured = fakeDataService.capturedDeadlines.poll();
    assertThat(captured).isNotNull();
    long capturedMs = Durations.toMillis(captured);
    long expectedMs = expected.toMillis();
    long elapsedMs = TimeUnit.NANOSECONDS.toMillis(elapsedNanos);
    assertThat(capturedMs).isAtLeast(Math.max(1L, expectedMs - elapsedMs - 100));
    assertThat(capturedMs).isAtMost(expectedMs);
  }

  @Test
  public void testDefaultTotalTimeouts() {
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.READ_ROW)
        .isEqualTo(Duration.ofMinutes(10));
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.READ_ROWS)
        .isEqualTo(Duration.ofHours(12));
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.MUTATE_ROW)
        .isEqualTo(Duration.ofSeconds(60));
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.BULK_MUTATE_ROWS)
        .isEqualTo(Duration.ofMinutes(10));
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.CHECK_AND_MUTATE_ROW)
        .isEqualTo(Duration.ofSeconds(20));
    assertThat(ClientOperationSettings.DefaultTotalTimeouts.READ_MODIFY_WRITE_ROW)
        .isEqualTo(Duration.ofSeconds(20));
  }

  private static class FakeCredentials extends Credentials {
    @Override
    public String getAuthenticationType() {
      return "fake";
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) {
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

  private static class FakeDataService extends BigtableGrpc.BigtableImplBase {
    private final ScheduledExecutorService serverExecutor = Executors.newScheduledThreadPool(4);
    private final Queue<com.google.protobuf.Duration> capturedDeadlines =
        new ConcurrentLinkedQueue<>();
    private volatile boolean respondToVirtualRpcs;

    public void shutdown() {
      serverExecutor.shutdownNow();
    }

    @Override
    public void getClientConfiguration(
        GetClientConfigurationRequest request,
        StreamObserver<ClientConfiguration> responseObserver) {
      ClientConfiguration.Builder builder;
      try {
        builder = ClientConfigurationManager.loadDefault().toBuilder();
      } catch (IOException e) {
        responseObserver.onError(e);
        return;
      }
      builder
          .getSessionConfigurationBuilder()
          .setSessionDiversionConfiguration(
              SessionDiversionConfiguration.newBuilder()
                  .setGlobalDiversion(
                      SessionScopeDiversionConfiguration.newBuilder().setSessionLoad(1)));
      responseObserver.onNext(builder.build());
      responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<SessionRequest> openTable(
        StreamObserver<SessionResponse> responseObserver) {
      return new StreamObserver<SessionRequest>() {
        @Override
        public void onNext(SessionRequest sessionRequest) {
          if (sessionRequest.hasOpenSession()) {
            responseObserver.onNext(
                SessionResponse.newBuilder()
                    .setOpenSession(OpenSessionResponse.getDefaultInstance())
                    .build());
          } else if (sessionRequest.hasVirtualRpc()) {
            capturedDeadlines.add(sessionRequest.getVirtualRpc().getDeadline());
            if (respondToVirtualRpcs) {
              try {
                TableRequest tableRequest =
                    TableRequest.parseFrom(sessionRequest.getVirtualRpc().getPayload());
                TableResponse.Builder respBuilder = TableResponse.newBuilder();
                if (tableRequest.hasReadRow()) {
                  respBuilder.setReadRow(
                      SessionReadRowResponse.newBuilder()
                          .setRow(
                              com.google.bigtable.v2.Row.newBuilder()
                                  .setKey(ByteString.copyFromUtf8("row-key"))));
                } else if (tableRequest.hasMutateRow()) {
                  respBuilder.setMutateRow(SessionMutateRowResponse.getDefaultInstance());
                } else {
                  return;
                }
                responseObserver.onNext(
                    SessionResponse.newBuilder()
                        .setVirtualRpc(
                            VirtualRpcResponse.newBuilder()
                                .setRpcId(sessionRequest.getVirtualRpc().getRpcId())
                                .setPayload(respBuilder.build().toByteString()))
                        .build());
              } catch (InvalidProtocolBufferException e) {
                responseObserver.onError(e);
              }
            }
          }
        }

        @Override
        public void onError(Throwable t) {}

        @Override
        public void onCompleted() {
          responseObserver.onCompleted();
        }
      };
    }
  }

  private static class ResponseHeaderInterceptor implements ServerInterceptor {
    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> serverCall,
        Metadata metadata,
        ServerCallHandler<ReqT, RespT> serverCallHandler) {
      return serverCallHandler.startCall(
          new ForwardingServerCall.SimpleForwardingServerCall<ReqT, RespT>(serverCall) {
            @Override
            public void sendHeaders(Metadata headers) {
              Metadata.Key<String> peerInfoKey =
                  Metadata.Key.of("bigtable-peer-info", Metadata.ASCII_STRING_MARSHALLER);
              String encoded =
                  Base64.getUrlEncoder()
                      .encodeToString(
                          PeerInfo.newBuilder()
                              .setApplicationFrontendRegion("us-east1")
                              .build()
                              .toByteArray());
              headers.put(peerInfoKey, encoded);
              super.sendHeaders(headers);
            }

            @Override
            public void close(io.grpc.Status status, Metadata trailers) {
              super.close(status, trailers);
            }
          },
          metadata);
    }
  }
}

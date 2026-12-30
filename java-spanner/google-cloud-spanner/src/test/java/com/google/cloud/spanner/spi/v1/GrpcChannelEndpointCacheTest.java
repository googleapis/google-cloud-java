/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner.spi.v1;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.MockSpannerServiceImpl;
import com.google.cloud.spanner.MockSpannerServiceImpl.StatementResult;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerOptions;
import com.google.cloud.spanner.Statement;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ListValue;
import com.google.protobuf.Value;
import com.google.spanner.v1.CreateSessionRequest;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ResultSet;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.Session;
import com.google.spanner.v1.SpannerGrpc;
import com.google.spanner.v1.SpannerGrpc.SpannerBlockingStub;
import com.google.spanner.v1.StructType;
import com.google.spanner.v1.StructType.Field;
import com.google.spanner.v1.Type;
import com.google.spanner.v1.TypeCode;
import io.grpc.BindableService;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ChannelCredentials;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingServerCall.SimpleForwardingServerCall;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.Status;
import io.grpc.TlsChannelCredentials;
import io.grpc.alts.AltsChannelCredentials;
import io.grpc.alts.internal.HandshakeProtocol;
import io.grpc.alts.internal.HandshakerReq;
import io.grpc.alts.internal.HandshakerResp;
import io.grpc.alts.internal.HandshakerServiceGrpc.HandshakerServiceImplBase;
import io.grpc.internal.GrpcUtil;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.netty.shaded.io.netty.channel.EventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.MultiThreadIoEventLoopGroup;
import io.grpc.netty.shaded.io.netty.channel.nio.NioIoHandler;
import io.grpc.netty.shaded.io.netty.channel.socket.nio.NioServerSocketChannel;
import io.grpc.netty.shaded.io.netty.util.NetUtil;
import io.grpc.netty.shaded.io.netty.util.concurrent.DefaultThreadFactory;
import io.grpc.stub.MetadataUtils;
import io.grpc.stub.StreamObserver;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.junit.After;
import org.junit.Test;

public class GrpcChannelEndpointCacheTest {
  private static final String DEFAULT_ENDPOINT = "default.invalid:1234";
  private static final String ROUTED_ENDPOINT_A = "replica-a.invalid:1111";
  private static final String ROUTED_ENDPOINT_B = "replica-b.invalid:2222";
  private static final String ROUTED_GOOGLEAPIS_ENDPOINT = "replica.googleapis.com:443";
  private static final String DIRECT_PATH_ENDPOINT = "spanner.googleapis.com:443";
  private static final String DATABASE =
      "projects/test-project/instances/test-instance/databases/test-database";
  private static final long RPC_TIMEOUT_SECONDS = 30;

  /**
   * Length of a query result value that is larger than gRPC's default inbound message limit, so
   * that a routed channel without the provider's maxInboundMessageSize rejects the result.
   */
  private static final int LARGE_VALUE_LENGTH = GrpcUtil.DEFAULT_MAX_MESSAGE_SIZE + 1024 * 1024;

  /**
   * Length of a response header value that is larger than gRPC's default inbound metadata limit, so
   * that a routed channel without the provider's maxInboundMetadataSize rejects the response.
   */
  private static final int LARGE_HEADER_LENGTH = GrpcUtil.DEFAULT_MAX_HEADER_LIST_SIZE + 1024;

  private static final Metadata.Key<String> API_CLIENT_KEY =
      Metadata.Key.of("x-goog-api-client", Metadata.ASCII_STRING_MARSHALLER);
  private static final String API_CLIENT = "gl-java/17.0.2 gccl/6.121.0 gax/2.92.0 grpc/1.86.0";

  private static final Metadata.Key<String> LARGE_HEADER_KEY =
      Metadata.Key.of("x-large-header", Metadata.ASCII_STRING_MARSHALLER);

  private static InstantiatingGrpcChannelProvider createProvider(String endpoint) {
    return InstantiatingGrpcChannelProvider.newBuilder()
        .setEndpoint(endpoint)
        .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
        .build();
  }

  /**
   * Returns a provider for which {@code canUseDirectPath()} is true on any machine. DirectPath over
   * Interconnect skips the Compute Engine check in {@code canUseDirectPath()}, so tests that use
   * this provider do not need to run on Google Cloud.
   */
  private static InstantiatingGrpcChannelProvider createDirectPathProvider() {
    InstantiatingGrpcChannelProvider provider =
        InstantiatingGrpcChannelProvider.newBuilder()
            .setEndpoint(DIRECT_PATH_ENDPOINT)
            .setAttemptDirectPath(true)
            .setAttemptDirectPathXdsOverInterconnect(true)
            // canUseDirectPath() is false while the provider still needs credentials.
            .setCredentials(GoogleCredentials.create(new AccessToken("token", null)))
            .setMaxInboundMessageSize(2 * LARGE_VALUE_LENGTH)
            .setMaxInboundMetadataSize(2 * LARGE_HEADER_LENGTH)
            .build();
    assertTrue(provider.canUseDirectPath());
    return provider;
  }

  private final List<Server> servers = new ArrayList<>();
  private final List<EventLoopGroup> eventLoopGroups = new ArrayList<>();

  @After
  public void stopServers() throws InterruptedException {
    try {
      for (Server server : servers) {
        server.shutdownNow();
      }
      for (Server server : servers) {
        server.awaitTermination(5, TimeUnit.SECONDS);
      }
    } finally {
      for (EventLoopGroup eventLoopGroup : eventLoopGroups) {
        eventLoopGroup.shutdownGracefully(0, 5, TimeUnit.SECONDS);
      }
      for (EventLoopGroup eventLoopGroup : eventLoopGroups) {
        eventLoopGroup.awaitTermination(5, TimeUnit.SECONDS);
      }
    }
  }

  private Server startSpannerServer(BindableService spanner, ServerInterceptor... interceptors)
      throws IOException {
    return startSpannerServer(new InetSocketAddress("localhost", 0), spanner, interceptors);
  }

  private Server startSpannerServer(
      InetSocketAddress address, BindableService spanner, ServerInterceptor... interceptors)
      throws IOException {
    Server server =
        NettyServerBuilder.forAddress(address)
            .addService(ServerInterceptors.intercept(spanner, interceptors))
            .build();
    servers.add(server);
    return server.start();
  }

  private Server startHandshakerServer(RecordingHandshaker handshaker) throws IOException {
    // ALTS channels block their Netty worker event loop until the handshaker responds. Give the
    // in-process handshaker server its own event loop so it cannot deadlock against gRPC's shared
    // default worker event loops (in production, the handshaker runs in a separate process).
    EventLoopGroup eventLoopGroup =
        new MultiThreadIoEventLoopGroup(
            1,
            new DefaultThreadFactory("alts-handshaker-server", /* daemon= */ true),
            NioIoHandler.newFactory());
    eventLoopGroups.add(eventLoopGroup);
    Server server =
        NettyServerBuilder.forAddress(new InetSocketAddress("localhost", 0))
            .channelType(NioServerSocketChannel.class)
            .bossEventLoopGroup(eventLoopGroup)
            .workerEventLoopGroup(eventLoopGroup)
            .addService(handshaker)
            .build();
    servers.add(server);
    return server.start();
  }

  private static boolean canListenOnIpv6Loopback() {
    // The test server uses Netty, which reads java.net.preferIPv4Stack independently of the JDK
    // socket implementation. Check Netty's view first, as the JDK may have initialized networking
    // before the property was set (e.g. by a Java agent), in which case only Netty honors it.
    if (NetUtil.isIpV4StackPreferred()) {
      return false;
    }
    try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("::1"))) {
      return true;
    } catch (IOException e) {
      return false;
    }
  }

  private static String addressOf(Server server) {
    return "localhost:" + server.getPort();
  }

  private static SpannerBlockingStub spannerStub(ChannelEndpoint endpoint) {
    return SpannerGrpc.newBlockingStub(endpoint.getChannel())
        .withDeadlineAfter(RPC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
  }

  /**
   * A fake ALTS handshaker service that records the first request of each handshake, so that a test
   * can tell whether a channel started an ALTS handshake and which target it named.
   */
  private static final class RecordingHandshaker extends HandshakerServiceImplBase {
    private final BlockingQueue<HandshakerReq> requests = new LinkedBlockingQueue<>();

    @Override
    public StreamObserver<HandshakerReq> doHandshake(StreamObserver<HandshakerResp> responses) {
      return new StreamObserver<HandshakerReq>() {
        @Override
        public void onNext(HandshakerReq request) {
          requests.add(request);
          // The error ends the handshake, so the client sends no further requests. The tests only
          // read the first request.
          responses.onError(Status.UNIMPLEMENTED.asRuntimeException());
        }

        @Override
        public void onError(Throwable t) {}

        @Override
        public void onCompleted() {}
      };
    }
  }

  /**
   * Records the log records of {@link GrpcChannelEndpointCache} from the creation of this handler
   * until {@link #close()} is called.
   */
  private static final class RecordingLogHandler extends Handler implements AutoCloseable {
    private final Logger cacheLogger = Logger.getLogger(GrpcChannelEndpointCache.class.getName());
    private final Level previousLevel = cacheLogger.getLevel();
    private final List<LogRecord> records = new CopyOnWriteArrayList<>();

    RecordingLogHandler() {
      // Record every level, so that a record at a level below the default INFO is not missed.
      cacheLogger.setLevel(Level.ALL);
      cacheLogger.addHandler(this);
    }

    /** Returns the records whose message names {@code address}. */
    List<LogRecord> recordsFor(String address) {
      return records.stream()
          .filter(record -> record.getMessage().contains(address))
          .collect(Collectors.toList());
    }

    @Override
    public void publish(LogRecord record) {
      records.add(record);
    }

    @Override
    public void flush() {}

    @Override
    public void close() {
      cacheLogger.removeHandler(this);
      cacheLogger.setLevel(previousLevel);
    }
  }

  private static ChannelCredentials altsCredentialsUsing(Server handshaker) {
    return AltsChannelCredentials.newBuilder()
        // Without enableUntrustedAltsForTesting(), ALTS refuses to connect outside Google Cloud
        // and never calls the handshaker.
        .enableUntrustedAltsForTesting()
        .setHandshakerAddressForTesting(addressOf(handshaker))
        .build();
  }

  private static ClientInterceptor recordingMethodNames(BlockingQueue<String> interceptedMethods) {
    return new ClientInterceptor() {
      @Override
      public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
          MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
        interceptedMethods.add(method.getFullMethodName());
        return next.newCall(method, callOptions);
      }
    };
  }

  private static ServerInterceptor addingResponseHeader(Metadata.Key<String> key, String value) {
    return new ServerInterceptor() {
      @Override
      public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
          ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
        return next.startCall(
            new SimpleForwardingServerCall<ReqT, RespT>(call) {
              @Override
              public void sendHeaders(Metadata responseHeaders) {
                responseHeaders.put(key, value);
                super.sendHeaders(responseHeaders);
              }
            },
            headers);
      }
    };
  }

  private static ResultSet singleStringRow(String column, String value) {
    return ResultSet.newBuilder()
        .setMetadata(
            ResultSetMetadata.newBuilder()
                .setRowType(
                    StructType.newBuilder()
                        .addFields(
                            Field.newBuilder()
                                .setName(column)
                                .setType(Type.newBuilder().setCode(TypeCode.STRING)))))
        .addRows(ListValue.newBuilder().addValues(Value.newBuilder().setStringValue(value)))
        .build();
  }

  @Test
  public void routedChannelUsesAltsWhenBaseProviderCanUseDirectPath() throws Exception {
    RecordingHandshaker handshaker = new RecordingHandshaker();
    Server handshakerServer = startHandshakerServer(handshaker);
    Server routedServer = startSpannerServer(new MockSpannerServiceImpl());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, () -> altsCredentialsUsing(handshakerServer));
    try {
      // getState(true) makes the channel connect, which starts the ALTS handshake.
      cache.get(addressOf(routedServer)).getChannel().getState(true);

      HandshakerReq request = handshaker.requests.poll(RPC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
      assertNotNull("The routed channel started no ALTS handshake", request);
      assertEquals(HandshakeProtocol.ALTS, request.getClientStart().getHandshakeSecurityProtocol());
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedAltsHandshakeNamesDefaultChannelAuthorityAsTarget() throws Exception {
    RecordingHandshaker handshaker = new RecordingHandshaker();
    Server handshakerServer = startHandshakerServer(handshaker);
    Server routedServer = startSpannerServer(new MockSpannerServiceImpl());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, () -> altsCredentialsUsing(handshakerServer));
    try {
      cache.get(addressOf(routedServer)).getChannel().getState(true);

      HandshakerReq request = handshaker.requests.poll(RPC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
      assertNotNull("The routed channel started no ALTS handshake", request);
      assertEquals(
          cache.defaultChannel().getChannel().authority(),
          request.getClientStart().getTargetName());
    } finally {
      cache.shutdown();
    }
  }

  /**
   * gax creates a DirectPath channel with ChannelCredentials for a routed address that contains
   * googleapis.com. The cache must leave that channel as gax created it, because replacing its
   * builder would drop the google-c2p target, interceptors and headers that gax set.
   */
  @Test
  public void routedChannelToGoogleapisAddressKeepsDirectPathChannelOfGax() throws Exception {
    AtomicInteger directPathCredentialsRequests = new AtomicInteger();
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(),
            null,
            () -> {
              directPathCredentialsRequests.incrementAndGet();
              return InsecureChannelCredentials.create();
            });
    try {
      cache.get(ROUTED_GOOGLEAPIS_ENDPOINT);

      assertEquals(0, directPathCredentialsRequests.get());
    } finally {
      cache.shutdown();
    }
  }

  /**
   * Spanner sends the addresses of DirectPath servers as IPv6 addresses in brackets, such as
   * [2001:4860:8040:2d7:0:686:484c:534d]:8102.
   */
  @Test
  public void routedDirectPathChannelConnectsToIpv6Address() throws Exception {
    assumeTrue("This machine has no IPv6 loopback address", canListenOnIpv6Loopback());
    Server routedServer =
        startSpannerServer(new InetSocketAddress("::1", 0), new MockSpannerServiceImpl());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, InsecureChannelCredentials::create);
    try {
      Session session =
          spannerStub(cache.get("[::1]:" + routedServer.getPort()))
              .createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      assertTrue(session.getName(), session.getName().startsWith(DATABASE + "/sessions/"));
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedChannelSkipsAltsWhenBaseProviderCannotUseDirectPath() throws Exception {
    RecordingHandshaker handshaker = new RecordingHandshaker();
    Server handshakerServer = startHandshakerServer(handshaker);
    Server routedServer = startSpannerServer(new MockSpannerServiceImpl());
    InstantiatingGrpcChannelProvider provider = createProvider(DEFAULT_ENDPOINT);
    assertFalse(provider.canUseDirectPath());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(provider, null, () -> altsCredentialsUsing(handshakerServer));
    try {
      Session session =
          spannerStub(cache.get(addressOf(routedServer)))
              .createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      assertTrue(session.getName(), session.getName().startsWith(DATABASE + "/sessions/"));
      assertEquals(ImmutableList.of(), ImmutableList.copyOf(handshaker.requests));
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedDirectPathChannelReusesDefaultAuthority() throws Exception {
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, InsecureChannelCredentials::create);
    try {
      ChannelEndpoint routed = cache.get(ROUTED_ENDPOINT_A);

      assertEquals(
          cache.defaultChannel().getChannel().authority(), routed.getChannel().authority());
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedDirectPathChannelKeepsInboundMessageSizeLimit() throws Exception {
    MockSpannerServiceImpl mockSpanner = new MockSpannerServiceImpl();
    Statement query = Statement.of("SELECT Bio FROM Singers WHERE SingerId = 1");
    String bio = Strings.repeat("x", LARGE_VALUE_LENGTH);
    mockSpanner.putStatementResult(StatementResult.query(query, singleStringRow("Bio", bio)));
    Server routedServer = startSpannerServer(mockSpanner);
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, InsecureChannelCredentials::create);
    try {
      SpannerBlockingStub stub = spannerStub(cache.get(addressOf(routedServer)));
      Session session =
          stub.createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      ResultSet resultSet =
          stub.executeSql(
              ExecuteSqlRequest.newBuilder()
                  .setSession(session.getName())
                  .setSql(query.getSql())
                  .build());

      assertEquals(LARGE_VALUE_LENGTH, resultSet.getRows(0).getValues(0).getStringValue().length());
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedDirectPathChannelKeepsInboundMetadataSizeLimit() throws Exception {
    String largeHeaderValue = Strings.repeat("x", LARGE_HEADER_LENGTH);
    Server routedServer =
        startSpannerServer(
            new MockSpannerServiceImpl(), addingResponseHeader(LARGE_HEADER_KEY, largeHeaderValue));
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            createDirectPathProvider(), null, InsecureChannelCredentials::create);
    try {
      AtomicReference<Metadata> responseHeaders = new AtomicReference<>();
      AtomicReference<Metadata> responseTrailers = new AtomicReference<>();
      spannerStub(cache.get(addressOf(routedServer)))
          .withInterceptors(
              MetadataUtils.newCaptureMetadataInterceptor(responseHeaders, responseTrailers))
          .createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      assertEquals(largeHeaderValue, responseHeaders.get().get(LARGE_HEADER_KEY));
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedDirectPathChannelRunsBaseChannelConfigurator() throws Exception {
    BlockingQueue<String> interceptedMethods = new LinkedBlockingQueue<>();
    InstantiatingGrpcChannelProvider provider =
        createDirectPathProvider().toBuilder()
            .setChannelConfigurator(
                channelBuilder ->
                    channelBuilder.intercept(recordingMethodNames(interceptedMethods)))
            .build();
    Server routedServer = startSpannerServer(new MockSpannerServiceImpl());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(provider, null, InsecureChannelCredentials::create);
    try {
      spannerStub(cache.get(addressOf(routedServer)))
          .createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      assertEquals(
          ImmutableList.of(SpannerGrpc.getCreateSessionMethod().getFullMethodName()),
          ImmutableList.copyOf(interceptedMethods));
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedDirectPathChannelRunsProviderInterceptorsAndSendsProviderHeaders()
      throws Exception {
    AtomicReference<String> receivedApiClient = new AtomicReference<>();
    ServerInterceptor apiClientCapture =
        new ServerInterceptor() {
          @Override
          public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
              ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
            receivedApiClient.set(headers.get(API_CLIENT_KEY));
            return next.startCall(call, headers);
          }
        };
    Server routedServer = startSpannerServer(new MockSpannerServiceImpl(), apiClientCapture);
    BlockingQueue<String> interceptedMethods = new LinkedBlockingQueue<>();
    InstantiatingGrpcChannelProvider.Builder providerBuilder =
        createDirectPathProvider().toBuilder()
            .setInterceptorProvider(
                () -> ImmutableList.of(recordingMethodNames(interceptedMethods)))
            .setHeaderProvider(FixedHeaderProvider.create(API_CLIENT_KEY.name(), API_CLIENT));
    // GapicSpannerRpc passes this configurator to GrpcChannelEndpointCache when grpc-gcp is on,
    // which is the default in SpannerOptions.
    GrpcGcpEndpointChannelConfigurator grpcGcpConfigurator =
        GapicSpannerRpc.createGrpcGcpEndpointChannelConfigurator(
            providerBuilder,
            SpannerOptions.newBuilder()
                .setProjectId("test-project")
                .setCredentials(NoCredentials.getInstance())
                .build());
    GrpcChannelEndpointCache cache =
        new GrpcChannelEndpointCache(
            providerBuilder.build(), grpcGcpConfigurator, InsecureChannelCredentials::create);
    try {
      spannerStub(cache.get(addressOf(routedServer)))
          .createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());

      assertEquals(
          ImmutableList.of(SpannerGrpc.getCreateSessionMethod().getFullMethodName()),
          ImmutableList.copyOf(interceptedMethods));
      assertEquals(API_CLIENT, receivedApiClient.get());
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void directPathCredentialsReplaceBuilderCreatedWithChannelCredentials() throws Exception {
    MockSpannerServiceImpl mockSpanner = new MockSpannerServiceImpl();
    Statement query = Statement.of("SELECT Bio FROM Singers WHERE SingerId = 1");
    String bio = Strings.repeat("x", LARGE_VALUE_LENGTH);
    mockSpanner.putStatementResult(StatementResult.query(query, singleStringRow("Bio", bio)));
    String largeHeaderValue = Strings.repeat("x", LARGE_HEADER_LENGTH);
    Server routedServer =
        startSpannerServer(mockSpanner, addingResponseHeader(LARGE_HEADER_KEY, largeHeaderValue));
    // gax creates its builder with ChannelCredentials for mTLS, as this test does with TLS
    // credentials. gRPC does not let useDirectPathCredentials change the security of such a
    // builder.
    ManagedChannelBuilder<?> mtlsBuilder =
        Grpc.newChannelBuilder(addressOf(routedServer), TlsChannelCredentials.create());
    assertTrue(mtlsBuilder.getClass().getName(), mtlsBuilder instanceof NettyChannelBuilder);
    ManagedChannel channel =
        GrpcChannelEndpointCache.useDirectPathCredentials(
                mtlsBuilder,
                addressOf(routedServer),
                InsecureChannelCredentials.create(),
                2 * LARGE_VALUE_LENGTH,
                2 * LARGE_HEADER_LENGTH)
            .build();
    try {
      AtomicReference<Metadata> responseHeaders = new AtomicReference<>();
      AtomicReference<Metadata> responseTrailers = new AtomicReference<>();
      SpannerBlockingStub stub =
          SpannerGrpc.newBlockingStub(channel)
              .withDeadlineAfter(RPC_TIMEOUT_SECONDS, TimeUnit.SECONDS)
              .withInterceptors(
                  MetadataUtils.newCaptureMetadataInterceptor(responseHeaders, responseTrailers));
      Session session =
          stub.createSession(CreateSessionRequest.newBuilder().setDatabase(DATABASE).build());
      ResultSet resultSet =
          stub.executeSql(
              ExecuteSqlRequest.newBuilder()
                  .setSession(session.getName())
                  .setSql(query.getSql())
                  .build());

      assertEquals(largeHeaderValue, responseHeaders.get().get(LARGE_HEADER_KEY));
      assertEquals(LARGE_VALUE_LENGTH, resultSet.getRows(0).getValues(0).getStringValue().length());
    } finally {
      channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  /**
   * The replacement builder drops the interceptors, headers and executor that gax adds, so the
   * cache logs the replacement as a warning, with the exception that setProtocolNegotiatorFactory
   * threw.
   */
  @Test
  public void replacingBuilderCreatedWithChannelCredentialsLogsWarningWithCause() {
    ManagedChannelBuilder<?> mtlsBuilder =
        Grpc.newChannelBuilder(ROUTED_ENDPOINT_A, TlsChannelCredentials.create());
    List<LogRecord> records;
    try (RecordingLogHandler logHandler = new RecordingLogHandler()) {
      GrpcChannelEndpointCache.useDirectPathCredentials(
          mtlsBuilder, ROUTED_ENDPOINT_A, InsecureChannelCredentials.create(), null, null);
      records = logHandler.recordsFor(ROUTED_ENDPOINT_A);
    }

    assertEquals(1, records.size());
    assertEquals(Level.WARNING, records.get(0).getLevel());
    Throwable cause = records.get(0).getThrown();
    assertNotNull("The warning has no exception", cause);
    assertEquals(IllegalStateException.class, cause.getClass());
  }

  @Test
  public void defaultChannelIsCached() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint defaultChannel = cache.defaultChannel();
      ChannelEndpoint server = cache.get(defaultChannel.getAddress());
      assertThat(server).isSameInstanceAs(defaultChannel);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void getCachesPerAddress() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint first = cache.get(ROUTED_ENDPOINT_A);
      ChannelEndpoint second = cache.get(ROUTED_ENDPOINT_A);
      ChannelEndpoint third = cache.get(ROUTED_ENDPOINT_B);

      assertThat(second).isSameInstanceAs(first);
      assertThat(third).isNotSameInstanceAs(first);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedChannelsReuseDefaultAuthority() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint routed = cache.get(ROUTED_ENDPOINT_A);

      assertThat(routed.getChannel().authority()).isEqualTo(DEFAULT_ENDPOINT);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedChannelsUseSingleUnderlyingChannel() throws Exception {
    InstantiatingGrpcChannelProvider provider =
        InstantiatingGrpcChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setPoolSize(4)
            .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
            .build();
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(provider);
    try {
      InstantiatingGrpcChannelProvider routedProvider =
          cache.createProviderWithAuthorityOverride(ROUTED_ENDPOINT_A);

      assertThat(provider.toBuilder().getPoolSize()).isEqualTo(4);
      assertThat(routedProvider.getChannelPoolSettings().getInitialChannelCount()).isEqualTo(1);
      assertThat(routedProvider.getChannelPoolSettings().getMinChannelCount()).isEqualTo(1);
      assertThat(routedProvider.getChannelPoolSettings().getMaxChannelCount()).isEqualTo(1);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void routedChannelsOverrideKeepAliveSettingsOnlyForEndpointProvider() throws Exception {
    InstantiatingGrpcChannelProvider provider =
        InstantiatingGrpcChannelProvider.newBuilder()
            .setEndpoint(DEFAULT_ENDPOINT)
            .setPoolSize(4)
            .setKeepAliveTimeDuration(java.time.Duration.ofSeconds(120))
            .setKeepAliveTimeoutDuration(java.time.Duration.ofSeconds(60))
            .setKeepAliveWithoutCalls(Boolean.FALSE)
            .setChannelConfigurator(ManagedChannelBuilder::usePlaintext)
            .build();
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(provider);
    try {
      InstantiatingGrpcChannelProvider routedProvider =
          cache.createProviderWithAuthorityOverride(ROUTED_ENDPOINT_A);

      assertThat(provider.getKeepAliveWithoutCalls()).isFalse();
      assertThat(provider.getKeepAliveTimeDuration()).isEqualTo(java.time.Duration.ofSeconds(120));
      assertThat(provider.getKeepAliveTimeoutDuration())
          .isEqualTo(java.time.Duration.ofSeconds(60));
      assertThat(routedProvider.getKeepAliveWithoutCalls()).isTrue();
      assertThat(routedProvider.getKeepAliveTimeDuration())
          .isEqualTo(GrpcChannelEndpointCache.ROUTED_KEEPALIVE_TIME);
      assertThat(routedProvider.getKeepAliveTimeoutDuration())
          .isEqualTo(GrpcChannelEndpointCache.ROUTED_KEEPALIVE_TIMEOUT);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void evictRemovesNonDefaultServer() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint first = cache.get(ROUTED_ENDPOINT_A);
      cache.evict(ROUTED_ENDPOINT_A);
      ChannelEndpoint second = cache.get(ROUTED_ENDPOINT_A);

      assertThat(second).isNotSameInstanceAs(first);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void evictIgnoresDefaultChannel() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint defaultChannel = cache.defaultChannel();
      cache.evict(defaultChannel.getAddress());
      ChannelEndpoint server = cache.get(defaultChannel.getAddress());

      assertThat(server).isSameInstanceAs(defaultChannel);
    } finally {
      cache.shutdown();
    }
  }

  @Test
  public void shutdownPreventsNewServers() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    cache.shutdown();

    assertThrows(SpannerException.class, () -> cache.get(ROUTED_ENDPOINT_A));
    assertThat(cache.defaultChannel().getChannel().isShutdown()).isTrue();
  }

  @Test
  public void healthReflectsChannelShutdown() throws Exception {
    GrpcChannelEndpointCache cache = new GrpcChannelEndpointCache(createProvider(DEFAULT_ENDPOINT));
    try {
      ChannelEndpoint server = cache.get(ROUTED_ENDPOINT_A);
      // Newly created channel is not READY (likely IDLE), so isHealthy is false for location aware.
      // isHealthy now requires READY state for location aware routing.
      assertThat(server.isHealthy()).isFalse();

      server.getChannel().shutdownNow();
      assertThat(server.isHealthy()).isFalse();
      assertThat(server.isTransientFailure()).isFalse();
    } finally {
      cache.shutdown();
    }
  }
}

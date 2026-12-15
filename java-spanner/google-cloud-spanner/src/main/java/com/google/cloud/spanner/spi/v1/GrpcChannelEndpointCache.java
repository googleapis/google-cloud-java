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

import com.google.api.core.InternalApi;
import com.google.api.gax.grpc.ChannelPoolSettings;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider.Builder;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.common.annotations.VisibleForTesting;
import io.grpc.ChannelCredentials;
import io.grpc.ConnectivityState;
import io.grpc.Grpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.alts.AltsChannelCredentials;
import io.grpc.netty.shaded.io.grpc.netty.InternalNettyChannelBuilder;
import io.grpc.netty.shaded.io.grpc.netty.InternalNettyChannelCredentials;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Nullable;

/**
 * gRPC implementation of {@link ChannelEndpointCache}.
 *
 * <p>This cache creates and caches gRPC channels per address. It uses {@link
 * InstantiatingGrpcChannelProvider#withEndpoint(String)} to create a provider for each address from
 * the settings of the base provider, avoiding race conditions. Routed channels use their own
 * keepalive settings and the authority of the default channel. When the base provider can use
 * DirectPath, routed channels use ALTS. A routed address that contains googleapis.com keeps the
 * DirectPath channel that gax creates for it.
 */
@InternalApi
class GrpcChannelEndpointCache implements ChannelEndpointCache {

  private static final Logger logger = Logger.getLogger(GrpcChannelEndpointCache.class.getName());

  /** Timeout for graceful channel shutdown. */
  private static final long SHUTDOWN_TIMEOUT_SECONDS = 5;

  @VisibleForTesting static final Duration ROUTED_KEEPALIVE_TIME = Duration.ofSeconds(2);
  @VisibleForTesting static final Duration ROUTED_KEEPALIVE_TIMEOUT = Duration.ofSeconds(20);

  private final InstantiatingGrpcChannelProvider baseProvider;
  private final Map<String, GrpcChannelEndpoint> servers = new ConcurrentHashMap<>();
  private final GrpcChannelEndpoint defaultEndpoint;
  private final String defaultAuthority;
  @Nullable private final GrpcGcpEndpointChannelConfigurator endpointChannelConfigurator;
  private final Supplier<ChannelCredentials> directPathCredentials;

  /**
   * Whether the base provider can use DirectPath, read once by the constructor. {@link
   * InstantiatingGrpcChannelProvider#canUseDirectPath()} can read /sys/class/dmi/id/product_name on
   * Linux, and gax does not cache that read. Reading it once also makes every routed channel follow
   * the decision that gax made for the default channel. The provider of a routed channel cannot be
   * asked instead, because canUseDirectPath() returns false for a server address such as
   * 10.0.0.1:443 that does not contain googleapis.com.
   */
  private final boolean baseProviderCanUseDirectPath;

  private final AtomicBoolean isShutdown = new AtomicBoolean(false);

  /**
   * Creates a new cache with the given channel provider.
   *
   * @param channelProvider the base provider used to create channels. New channels for different
   *     endpoints are created using {@link InstantiatingGrpcChannelProvider#withEndpoint(String)}.
   * @throws IOException if the default channel cannot be created
   */
  public GrpcChannelEndpointCache(InstantiatingGrpcChannelProvider channelProvider)
      throws IOException {
    this(channelProvider, null);
  }

  public GrpcChannelEndpointCache(
      InstantiatingGrpcChannelProvider channelProvider,
      @Nullable GrpcGcpEndpointChannelConfigurator endpointChannelConfigurator)
      throws IOException {
    this(channelProvider, endpointChannelConfigurator, AltsChannelCredentials::create);
  }

  /**
   * Creates a cache that builds routed DirectPath channels with {@code directPathCredentials}. The
   * other constructors pass {@link AltsChannelCredentials#create()}. Tests pass their own
   * credentials, so that they can point ALTS at a local handshaker service or connect to a
   * plaintext test server.
   */
  @VisibleForTesting
  GrpcChannelEndpointCache(
      InstantiatingGrpcChannelProvider channelProvider,
      @Nullable GrpcGcpEndpointChannelConfigurator endpointChannelConfigurator,
      Supplier<ChannelCredentials> directPathCredentials)
      throws IOException {
    this.baseProvider = channelProvider;
    this.endpointChannelConfigurator = endpointChannelConfigurator;
    this.directPathCredentials = directPathCredentials;
    this.baseProviderCanUseDirectPath = channelProvider.canUseDirectPath();
    String defaultEndpoint = channelProvider.getEndpoint();
    this.defaultEndpoint = new GrpcChannelEndpoint(defaultEndpoint, channelProvider);
    this.defaultAuthority = this.defaultEndpoint.getChannel().authority();
    this.servers.put(defaultEndpoint, this.defaultEndpoint);
  }

  @Override
  public ChannelEndpoint defaultChannel() {
    return defaultEndpoint;
  }

  @Override
  public ChannelEndpoint get(String address) {
    if (isShutdown.get()) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.FAILED_PRECONDITION, "ChannelEndpointCache has been shut down");
    }

    return servers.computeIfAbsent(
        address,
        addr -> {
          try {
            // Create a new provider for addr from the settings of the base provider.
            // This is thread-safe as withEndpoint() returns a new provider instance.
            InstantiatingGrpcChannelProvider newProvider =
                createProviderWithAuthorityOverride(addr);
            GrpcChannelEndpoint endpoint = new GrpcChannelEndpoint(addr, newProvider);
            logger.log(Level.FINE, "Location-aware endpoint created for address: {0}", addr);
            return endpoint;
          } catch (IOException e) {
            logger.log(
                Level.FINE, "Failed to create location-aware endpoint for address: " + addr, e);
            throw SpannerExceptionFactory.newSpannerException(
                ErrorCode.INTERNAL, "Failed to create channel for address: " + addr, e);
          }
        });
  }

  @Override
  @Nullable
  public ChannelEndpoint getIfPresent(String address) {
    return servers.get(address);
  }

  @VisibleForTesting
  InstantiatingGrpcChannelProvider createProviderWithAuthorityOverride(String address) {
    InstantiatingGrpcChannelProvider endpointProvider =
        (InstantiatingGrpcChannelProvider) baseProvider.withEndpoint(address);
    if (Objects.equals(defaultAuthority, address)) {
      return endpointProvider;
    }
    // gax creates a DirectPath channel with ChannelCredentials for a routed address that contains
    // googleapis.com. useDirectPathCredentials cannot change the security of that builder, and
    // would replace it with a builder without the google-c2p target, interceptors and headers that
    // gax set. baseProviderCanUseDirectPath is checked first, so that
    // endpointProvider.canUseDirectPath() can read /sys/class/dmi/id/product_name only when routed
    // channels would use DirectPath.
    final boolean applyDirectPathCredentials =
        baseProviderCanUseDirectPath && !endpointProvider.canUseDirectPath();
    Builder builder = endpointProvider.toBuilder();
    builder.setChannelPoolSettings(ChannelPoolSettings.staticallySized(1));
    builder.setKeepAliveTimeDuration(ROUTED_KEEPALIVE_TIME);
    builder.setKeepAliveTimeoutDuration(ROUTED_KEEPALIVE_TIMEOUT);
    builder.setKeepAliveWithoutCalls(Boolean.TRUE);
    final Integer maxInboundMessageSize = builder.getMaxInboundMessageSize();
    final Integer maxInboundMetadataSize = builder.getMaxInboundMetadataSize();
    final com.google.api.core.ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder>
        baseConfigurator =
            endpointChannelConfigurator == null ? builder.getChannelConfigurator() : null;
    builder.setChannelConfigurator(
        channelBuilder -> {
          ManagedChannelBuilder effectiveBuilder = channelBuilder;
          if (applyDirectPathCredentials) {
            // Call useDirectPathCredentials before the configurators below. The grpc-gcp
            // configurator wraps channelBuilder in a builder that is not a NettyChannelBuilder.
            // useDirectPathCredentials would replace that builder, so the routed channel would
            // lose grpc-gcp and the settings that gax set on channelBuilder.
            effectiveBuilder =
                useDirectPathCredentials(
                    channelBuilder,
                    address,
                    directPathCredentials.get(),
                    maxInboundMessageSize,
                    maxInboundMetadataSize);
          }
          if (endpointChannelConfigurator != null) {
            effectiveBuilder = endpointChannelConfigurator.configure(effectiveBuilder);
          } else if (baseConfigurator != null) {
            effectiveBuilder = baseConfigurator.apply(effectiveBuilder);
          }
          return effectiveBuilder.overrideAuthority(defaultAuthority);
        });
    return builder.build();
  }

  /**
   * Returns a builder for channels to {@code address} that connect with {@code credentials}.
   *
   * <p>gax builds {@code channelBuilder} without DirectPath, because the address of a Spanner
   * server does not contain googleapis.com. When {@code channelBuilder} is a {@link
   * NettyChannelBuilder} that gax created without {@link ChannelCredentials}, this method sets
   * {@code credentials} as the security of {@code channelBuilder} and returns {@code
   * channelBuilder}. Its channels then keep the interceptors, header provider headers, user agent,
   * executor, keepalive settings and size limits that gax set.
   *
   * <p>Otherwise this method logs a warning, leaves {@code channelBuilder} unchanged and returns a
   * new builder with {@link #ROUTED_KEEPALIVE_TIME}, {@link #ROUTED_KEEPALIVE_TIMEOUT}, {@code
   * maxInboundMessageSize} and {@code maxInboundMetadataSize}. The new builder does not get the
   * other settings of {@code channelBuilder}, so its channels run without the interceptors and
   * headers that gax added.
   */
  @VisibleForTesting
  static ManagedChannelBuilder<?> useDirectPathCredentials(
      ManagedChannelBuilder<?> channelBuilder,
      String address,
      ChannelCredentials credentials,
      @Nullable Integer maxInboundMessageSize,
      @Nullable Integer maxInboundMetadataSize) {
    // TODO: Move the creation of routed DirectPath channels into gax-grpc before this is used in
    //  production. The internal Netty APIs and the replacement builder in this method are a
    //  temporary workaround for testing.
    IllegalStateException securityChangeError = null;
    if (channelBuilder instanceof NettyChannelBuilder) {
      try {
        // gRPC has no public API that changes the security of an existing builder.
        InternalNettyChannelBuilder.setProtocolNegotiatorFactory(
            (NettyChannelBuilder) channelBuilder,
            InternalNettyChannelCredentials.toNegotiator(credentials));
        return channelBuilder;
      } catch (IllegalStateException e) {
        // setProtocolNegotiatorFactory throws IllegalStateException when channelBuilder was
        // created with ChannelCredentials. gax creates channelBuilder that way for mTLS and S2A.
        securityChangeError = e;
      }
    }
    logger.log(
        Level.WARNING,
        "Routed DirectPath channel for "
            + address
            + " runs without the interceptors, headers and executor that gax adds",
        securityChangeError);
    ManagedChannelBuilder<?> replacement =
        Grpc.newChannelBuilder(address, credentials)
            .keepAliveTime(ROUTED_KEEPALIVE_TIME.toMillis(), TimeUnit.MILLISECONDS)
            .keepAliveTimeout(ROUTED_KEEPALIVE_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
            .keepAliveWithoutCalls(true)
            .disableServiceConfigLookUp();
    if (maxInboundMessageSize != null) {
      replacement.maxInboundMessageSize(maxInboundMessageSize);
    }
    if (maxInboundMetadataSize != null) {
      replacement.maxInboundMetadataSize(maxInboundMetadataSize);
    }
    return replacement;
  }

  @Override
  public void evict(String address) {
    if (defaultEndpoint.getAddress().equals(address)) {
      return;
    }
    GrpcChannelEndpoint server = servers.remove(address);
    if (server != null) {
      shutdownChannel(server, false);
    }
  }

  @Override
  public void shutdown() {
    if (!isShutdown.compareAndSet(false, true)) {
      return;
    }
    for (GrpcChannelEndpoint server : servers.values()) {
      shutdownChannel(server, true);
    }
    servers.clear();
  }

  /**
   * Shuts down a server's channel.
   *
   * <p>First attempts a graceful shutdown. When awaitTermination is true, waits for in-flight RPCs
   * to complete and forces shutdown on timeout.
   */
  private void shutdownChannel(GrpcChannelEndpoint server, boolean awaitTermination) {
    ManagedChannel channel = server.getChannel();
    if (channel.isShutdown()) {
      return;
    }

    channel.shutdown();
    if (!awaitTermination) {
      return;
    }
    try {
      if (!channel.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        channel.shutdownNow();
      }
    } catch (InterruptedException e) {
      channel.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  /** gRPC implementation of {@link ChannelEndpoint}. */
  static class GrpcChannelEndpoint implements ChannelEndpoint {
    private final String address;
    private final ManagedChannel channel;
    private final AtomicInteger activeRequests = new AtomicInteger();

    /**
     * Creates a server from a channel provider.
     *
     * @param address the server address
     * @param provider the channel provider (must be a gRPC provider)
     * @throws IOException if the channel cannot be created
     */
    GrpcChannelEndpoint(String address, InstantiatingGrpcChannelProvider provider)
        throws IOException {
      this.address = address;
      // Build a raw ManagedChannel directly instead of going through getTransportChannel(),
      // which wraps the channel in a ChannelPool that does not support getState().
      // Location-aware routing needs getState() to check channel connectivity.
      InstantiatingGrpcChannelProvider readyProvider = provider;
      if (provider.needsHeaders()) {
        readyProvider =
            (InstantiatingGrpcChannelProvider)
                provider.withHeaders(java.util.Collections.emptyMap());
      }
      this.channel = readyProvider.createDecoratedChannelBuilder().build();
    }

    /**
     * Creates a server with an existing channel. Primarily for testing.
     *
     * @param address the server address
     * @param channel the managed channel
     */
    @VisibleForTesting
    GrpcChannelEndpoint(String address, ManagedChannel channel) {
      this.address = address;
      this.channel = channel;
    }

    @Override
    public String getAddress() {
      return address;
    }

    @Override
    public boolean isHealthy() {
      if (channel.isShutdown() || channel.isTerminated()) {
        return false;
      }
      // Check connectivity state without triggering a connection attempt.
      // Only READY channels are considered healthy for location-aware routing.
      // Some channel implementations don't support getState(), in which case
      // we treat the endpoint as not ready for location-aware routing (defensive).
      try {
        ConnectivityState state = channel.getState(false);
        boolean ready = state == ConnectivityState.READY;
        if (!ready) {
          logger.log(
              Level.FINE,
              "Location-aware endpoint {0} is not ready for location-aware routing, state: {1}",
              new Object[] {address, state});
        }
        return ready;
      } catch (UnsupportedOperationException e) {
        logger.log(
            Level.FINE,
            "getState(false) unsupported for location-aware endpoint {0}, treating as not ready",
            address);
        return false;
      }
    }

    @Override
    public boolean isTransientFailure() {
      if (channel.isShutdown() || channel.isTerminated()) {
        return false;
      }
      try {
        ConnectivityState state = channel.getState(false);
        return state == ConnectivityState.TRANSIENT_FAILURE;
      } catch (UnsupportedOperationException e) {
        return false;
      }
    }

    @Override
    public ManagedChannel getChannel() {
      return channel;
    }

    @Override
    public void incrementActiveRequests() {
      activeRequests.incrementAndGet();
    }

    @Override
    public void decrementActiveRequests() {
      activeRequests.updateAndGet(current -> current > 0 ? current - 1 : 0);
    }

    @Override
    public int getActiveRequestCount() {
      return Math.max(0, activeRequests.get());
    }
  }
}

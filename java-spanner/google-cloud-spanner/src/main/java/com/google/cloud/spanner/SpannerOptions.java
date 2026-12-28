/*
 * Copyright 2017 Google LLC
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

package com.google.cloud.spanner;

import static com.google.api.gax.util.TimeConversionUtils.toJavaTimeDuration;
import static com.google.api.gax.util.TimeConversionUtils.toThreetenDuration;
import static com.google.cloud.spanner.spi.v1.GapicSpannerRpc.EXPERIMENTAL_LOCATION_API_ENV_VAR;

import com.google.api.core.ApiFunction;
import com.google.api.core.BetaApi;
import com.google.api.core.InternalApi;
import com.google.api.core.ObsoleteApi;
import com.google.api.gax.core.ExecutorProvider;
import com.google.api.gax.core.GaxProperties;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.grpc.GrpcInterceptorProvider;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.longrunning.OperationTimedPollAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.TransportChannelProvider;
import com.google.api.gax.tracing.ApiTracerFactory;
import com.google.api.gax.tracing.BaseApiTracerFactory;
import com.google.api.gax.tracing.OpencensusTracerFactory;
import com.google.auth.ApiKeyCredentials;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.ComputeEngineCredentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ImpersonatedCredentials;
import com.google.cloud.NoCredentials;
import com.google.cloud.ServiceDefaults;
import com.google.cloud.ServiceOptions;
import com.google.cloud.ServiceRpc;
import com.google.cloud.TransportOptions;
import com.google.cloud.grpc.GcpManagedChannelOptions;
import com.google.cloud.grpc.GcpManagedChannelOptions.GcpChannelPoolOptions;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.cloud.spanner.Options.DirectedReadOption;
import com.google.cloud.spanner.Options.QueryOption;
import com.google.cloud.spanner.Options.UpdateOption;
import com.google.cloud.spanner.admin.database.v1.DatabaseAdminSettings;
import com.google.cloud.spanner.admin.database.v1.stub.DatabaseAdminStubSettings;
import com.google.cloud.spanner.admin.instance.v1.InstanceAdminSettings;
import com.google.cloud.spanner.admin.instance.v1.stub.InstanceAdminStubSettings;
import com.google.cloud.spanner.omni.DynamicKeyManager;
import com.google.cloud.spanner.omni.DynamicTrustManager;
import com.google.cloud.spanner.omni.SpannerOmniCredentials;
import com.google.cloud.spanner.spi.SpannerRpcFactory;
import com.google.cloud.spanner.spi.v1.ChannelEndpointCacheFactory;
import com.google.cloud.spanner.spi.v1.GapicSpannerRpc;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.cloud.spanner.v1.SpannerSettings;
import com.google.cloud.spanner.v1.stub.SpannerStubSettings;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Ascii;
import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.crypto.tink.util.SecretBytes;
import com.google.spanner.v1.DirectedReadOptions;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ExecuteSqlRequest.QueryOptions;
import com.google.spanner.v1.RequestOptions;
import com.google.spanner.v1.SpannerGrpc;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import io.grpc.CallCredentials;
import io.grpc.CompressorRegistry;
import io.grpc.Context;
import io.grpc.ExperimentalApi;
import io.grpc.ManagedChannelBuilder;
import io.grpc.MethodDescriptor;
import io.grpc.netty.shaded.io.grpc.netty.GrpcSslContexts;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContext;
import io.grpc.netty.shaded.io.netty.handler.ssl.SslContextBuilder;
import io.opencensus.trace.Tracing;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.TracerProvider;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.annotation.Nonnull;
import javax.annotation.concurrent.GuardedBy;
import org.jspecify.annotations.Nullable;

/** Options for the Cloud Spanner service. */
public class SpannerOptions extends ServiceOptions<Spanner, SpannerOptions> {
  private static final long serialVersionUID = 2789571558532701170L;
  private static final Logger logger = Logger.getLogger(SpannerOptions.class.getName());
  private static SpannerEnvironment environment = SpannerEnvironmentImpl.INSTANCE;
  private static boolean enableOpenCensusMetrics = true;
  private static boolean enableOpenTelemetryMetrics = false;

  private static final String JDBC_API_CLIENT_LIB_TOKEN = "sp-jdbc";
  private static final String HIBERNATE_API_CLIENT_LIB_TOKEN = "sp-hib";
  private static final String LIQUIBASE_API_CLIENT_LIB_TOKEN = "sp-liq";
  private static final String PG_ADAPTER_CLIENT_LIB_TOKEN = "pg-adapter";

  private static final String API_SHORT_NAME = "Spanner";
  private static final String SPANNER_SERVICE_NAME = "spanner";
  private static final String GOOGLE_DEFAULT_UNIVERSE = "googleapis.com";
  private static final String GOOGLE_CLOUD_UNIVERSE_DOMAIN_ENV_VAR = "GOOGLE_CLOUD_UNIVERSE_DOMAIN";
  private static final int MAX_DNS_HOSTNAME_LENGTH = 253;
  private static final Pattern VALID_UNIVERSE_DOMAIN_PATTERN =
      Pattern.compile(
          "^[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?"
              + "(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$");
  public static final String SPANNER_OMNI_PROJECT_ID = "default";
  public static final String DEFAULT_SPANNER_OMNI_INSTANCE_ID = "default";

  /** Returns {@code true} if an emulator host is configured for a non-Omni Spanner instance. */
  private static boolean isEmulatorConfigured(
      @Nullable String emulatorHost, InstanceType instanceType) {
    return !Strings.isNullOrEmpty(emulatorHost) && instanceType != InstanceType.OMNI;
  }

  static final ImmutableSet<String> SCOPES =
      ImmutableSet.of(
          "https://www.googleapis.com/auth/spanner.admin",
          "https://www.googleapis.com/auth/spanner.data");
  static final int MAX_CHANNELS = 256;
  @VisibleForTesting static final int DEFAULT_CHANNELS = 4;
  // Set the default number of channels to GRPC_GCP_ENABLED_DEFAULT_CHANNELS when gRPC-GCP extension
  // is enabled, to make sure there are sufficient channels available to move the sessions to a
  // different channel if a network connection in a particular channel fails.
  @VisibleForTesting static final int GRPC_GCP_ENABLED_DEFAULT_CHANNELS = 8;

  // Dynamic Channel Pool (DCP) default values and bounds
  /** Default max concurrent RPCs per channel before triggering scale up. */
  public static final int DEFAULT_DYNAMIC_POOL_MAX_RPC = 25;

  /** Default min concurrent RPCs per channel for scale down check. */
  public static final int DEFAULT_DYNAMIC_POOL_MIN_RPC = 15;

  /** Default scale down check interval. */
  public static final Duration DEFAULT_DYNAMIC_POOL_SCALE_DOWN_INTERVAL = Duration.ofMinutes(3);

  /** Default initial number of channels for dynamic pool. */
  public static final int DEFAULT_DYNAMIC_POOL_INITIAL_SIZE = 4;

  /** Default max number of channels for dynamic pool. */
  public static final int DEFAULT_DYNAMIC_POOL_MAX_CHANNELS = 10;

  /** Default min number of channels for dynamic pool. */
  public static final int DEFAULT_DYNAMIC_POOL_MIN_CHANNELS = 2;

  /**
   * Default affinity key lifetime for dynamic channel pool. This is how long to keep an affinity
   * key after its last use. Zero means keeping keys forever. Default is 10 minutes, which is
   * sufficient to ensure that requests within a single transaction use the same channel.
   */
  public static final Duration DEFAULT_DYNAMIC_POOL_AFFINITY_KEY_LIFETIME = Duration.ofMinutes(10);

  /**
   * Default cleanup interval for dynamic channel pool affinity keys. This is how frequently the
   * affinity key cleanup process runs. Default is 1 minute (1/10 of default affinity key lifetime).
   */
  public static final Duration DEFAULT_DYNAMIC_POOL_CLEANUP_INTERVAL = Duration.ofMinutes(1);

  /**
   * Default maximum time for one attempt to prime a channel that the dynamic channel pool adds
   * during scale-up. Scaled-up channels are primed by executing {@code SELECT 1} with a multiplexed
   * session before they are published to the pool.
   */
  public static final Duration DEFAULT_DYNAMIC_POOL_CHANNEL_PRIME_TIMEOUT = Duration.ofSeconds(10);

  /**
   * Default maximum number of attempts to prime a channel that the dynamic channel pool adds during
   * scale-up before the channel is discarded.
   */
  public static final int DEFAULT_DYNAMIC_POOL_CHANNEL_PRIME_MAX_ATTEMPTS = 3;

  /**
   * Creates a {@link GcpChannelPoolOptions} instance with Spanner-specific defaults for dynamic
   * channel pooling. These defaults are optimized for typical Spanner workloads.
   *
   * <p>Default values:
   *
   * <ul>
   *   <li>Max size: {@value #DEFAULT_DYNAMIC_POOL_MAX_CHANNELS}
   *   <li>Min size: {@value #DEFAULT_DYNAMIC_POOL_MIN_CHANNELS}
   *   <li>Initial size: {@value #DEFAULT_DYNAMIC_POOL_INITIAL_SIZE}
   *   <li>Max RPC per channel: {@value #DEFAULT_DYNAMIC_POOL_MAX_RPC}
   *   <li>Min RPC per channel: {@value #DEFAULT_DYNAMIC_POOL_MIN_RPC}
   *   <li>Scale down interval: 3 minutes
   *   <li>Affinity key lifetime: 10 minutes
   *   <li>Cleanup interval: 1 minute
   *   <li>Channel prime timeout: 10 seconds
   *   <li>Channel prime max attempts: {@value #DEFAULT_DYNAMIC_POOL_CHANNEL_PRIME_MAX_ATTEMPTS}
   * </ul>
   *
   * <p>Channels that the pool adds during scale-up are primed with {@code SELECT 1} on a
   * multiplexed session before they are published. The primer is registered by the Spanner client
   * when dynamic channel pooling is enabled, unless these options already contain a primer. Priming
   * rotates across available multiplexed sessions owned by live database clients of the {@link
   * Spanner} instance. Closed or invalid database clients do not supply sessions for priming.
   *
   * @return a new {@link GcpChannelPoolOptions} instance with Spanner defaults
   */
  public static GcpChannelPoolOptions createDefaultDynamicChannelPoolOptions() {
    return GcpChannelPoolOptions.newBuilder()
        .setMaxSize(DEFAULT_DYNAMIC_POOL_MAX_CHANNELS)
        .setMinSize(DEFAULT_DYNAMIC_POOL_MIN_CHANNELS)
        .setInitSize(DEFAULT_DYNAMIC_POOL_INITIAL_SIZE)
        .setDynamicScaling(
            DEFAULT_DYNAMIC_POOL_MIN_RPC,
            DEFAULT_DYNAMIC_POOL_MAX_RPC,
            DEFAULT_DYNAMIC_POOL_SCALE_DOWN_INTERVAL)
        .setAffinityKeyLifetime(DEFAULT_DYNAMIC_POOL_AFFINITY_KEY_LIFETIME)
        .setCleanupInterval(DEFAULT_DYNAMIC_POOL_CLEANUP_INTERVAL)
        .setChannelPrimeTimeout(DEFAULT_DYNAMIC_POOL_CHANNEL_PRIME_TIMEOUT)
        .setChannelPrimeMaxAttempts(DEFAULT_DYNAMIC_POOL_CHANNEL_PRIME_MAX_ATTEMPTS)
        .build();
  }

  /**
   * Merges user-provided {@link GcpChannelPoolOptions} with Spanner-specific defaults. Any value
   * that the user has not explicitly set (i.e. left at the builder's default of 0 or null) will be
   * filled in from {@link #createDefaultDynamicChannelPoolOptions()}. A user-provided channel
   * primer, prime timeout, and prime attempt count are always preserved.
   */
  static GcpChannelPoolOptions mergeWithDefaultChannelPoolOptions(
      GcpChannelPoolOptions userOptions) {
    GcpChannelPoolOptions defaults = createDefaultDynamicChannelPoolOptions();
    GcpChannelPoolOptions.Builder merged = GcpChannelPoolOptions.newBuilder(userOptions);
    if (userOptions.getMaxSize() <= 0) {
      merged.setMaxSize(defaults.getMaxSize());
    }
    if (userOptions.getMinSize() <= 0) {
      merged.setMinSize(defaults.getMinSize());
    }
    if (userOptions.getInitSize() <= 0) {
      merged.setInitSize(defaults.getInitSize());
    }
    if (userOptions.getMinRpcPerChannel() <= 0
        || userOptions.getMaxRpcPerChannel() <= 0
        || userOptions.getScaleDownInterval() == null
        || userOptions.getScaleDownInterval().isZero()) {
      merged.setDynamicScaling(
          userOptions.getMinRpcPerChannel() > 0
              ? userOptions.getMinRpcPerChannel()
              : defaults.getMinRpcPerChannel(),
          userOptions.getMaxRpcPerChannel() > 0
              ? userOptions.getMaxRpcPerChannel()
              : defaults.getMaxRpcPerChannel(),
          userOptions.getScaleDownInterval() != null && !userOptions.getScaleDownInterval().isZero()
              ? userOptions.getScaleDownInterval()
              : defaults.getScaleDownInterval());
    }
    if (userOptions.getAffinityKeyLifetime() == null
        || userOptions.getAffinityKeyLifetime().isZero()) {
      merged.setAffinityKeyLifetime(defaults.getAffinityKeyLifetime());
    }
    if (userOptions.getCleanupInterval() == null || userOptions.getCleanupInterval().isZero()) {
      merged.setCleanupInterval(defaults.getCleanupInterval());
    }
    if (userOptions.getChannelPrimeTimeout() == null
        || userOptions.getChannelPrimeTimeout().isZero()) {
      merged.setChannelPrimeTimeout(defaults.getChannelPrimeTimeout());
    }
    if (userOptions.getChannelPrimeMaxAttempts() <= 0) {
      merged.setChannelPrimeMaxAttempts(defaults.getChannelPrimeMaxAttempts());
    }
    return merged.build();
  }

  private final TransportChannelProvider channelProvider;
  private final ChannelEndpointCacheFactory channelEndpointCacheFactory;

  @SuppressWarnings("rawtypes")
  private final ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> channelConfigurator;

  private final GrpcInterceptorProvider interceptorProvider;
  private final SessionPoolOptions sessionPoolOptions;
  private final int prefetchChunks;
  private final DecodeMode decodeMode;
  private final int numChannels;
  private final String transportChannelExecutorThreadNameFormat;
  private final String databaseRole;
  private final ImmutableMap<String, String> sessionLabels;
  private final SpannerStubSettings spannerStubSettings;
  private final InstanceAdminStubSettings instanceAdminStubSettings;
  private final DatabaseAdminStubSettings databaseAdminStubSettings;
  private final Duration partitionedDmlTimeout;
  private final Duration grpcKeepAliveTime;
  private final Duration grpcKeepAliveTimeout;
  private final boolean grpcGcpExtensionEnabled;
  private final GcpManagedChannelOptions grpcGcpOptions;
  private final boolean dynamicChannelPoolEnabled;
  private final GcpChannelPoolOptions gcpChannelPoolOptions;
  private final boolean autoThrottleAdministrativeRequests;
  private final RetrySettings retryAdministrativeRequestsSettings;
  private final boolean trackTransactionStarter;
  private final boolean enableGrpcGcpOtelMetrics;
  private final boolean enableChannelPoolBuiltInMetrics;

  // Per-options metrics provider; non-final so tests can inject doubles or observe arguments.
  @VisibleForTesting BuiltInMetricsProvider builtInMetricsProvider = new BuiltInMetricsProvider();

  /**
   * These are the default {@link QueryOptions} defined by the user on this {@link SpannerOptions}.
   */
  private final Map<DatabaseId, QueryOptions> defaultQueryOptions;

  /** These are the default {@link QueryOptions} defined in environment variables on this system. */
  private final QueryOptions envQueryOptions;

  /**
   * These are the merged query options of the {@link QueryOptions} set on this {@link
   * SpannerOptions} and the {@link QueryOptions} in the environment variables. Options specified in
   * environment variables take precedence above options specified in the {@link SpannerOptions}
   * instance.
   */
  private final Map<DatabaseId, QueryOptions> mergedQueryOptions;

  private final CallCredentialsProvider callCredentialsProvider;
  private final CallContextConfigurator callContextConfigurator;
  private final CloseableExecutorProvider asyncExecutorProvider;
  private final String compressorName;
  private final String configuredHost;
  private final String emulatorHost;
  private final boolean leaderAwareRoutingEnabled;
  private final boolean localReadYourWritesEnabled;
  private final boolean enableDirectAccess;
  private final boolean enableGcpFallback;
  private final boolean enableGcpFallbackRecovery;
  private final DirectedReadOptions directedReadOptions;
  private final boolean useVirtualThreads;
  private final OpenTelemetry openTelemetry;
  private final boolean enableApiTracing;
  private final boolean rawEnableBuiltInMetrics;
  private final boolean enableBuiltInMetrics;
  private final MetricsProvider metricsProvider;
  private final MetricsProvider resolvedMetricsProvider;
  private final boolean enableLocationApi;
  private final boolean enableExtendedTracing;
  private final boolean enableEndToEndTracing;
  private final boolean enableBuiltInTracing;
  private final double builtInTracingSamplingRate;
  @Nullable private final String builtInTracingNotUsedReason;

  private enum BuiltInTracingState {
    NOT_CREATED,
    IN_USE,
    FAILED,
    CLOSED
  }

  private static final class BuiltInTracingLock implements Serializable {
    private static final long serialVersionUID = 1L;
  }

  private final Object builtInTracingLock = new BuiltInTracingLock();

  @GuardedBy("builtInTracingLock")
  @Nullable
  private transient BuiltInTracingState builtInTracingState = BuiltInTracingState.NOT_CREATED;

  @GuardedBy("builtInTracingLock")
  @Nullable
  private transient OpenTelemetrySdk builtInTracing;

  private final String monitoringHost;
  private final TransactionOptions defaultTransactionOptions;
  private final RequestOptions.ClientContext clientContext;
  private final boolean autoTaggingEnabled;
  private final List<String> autoTaggingPackages;
  private final int autoTaggingTracerLimit;
  private final String clientCertificate;
  private final String clientCertificateKey;
  private final String caCertificate;
  private final InstanceType instanceType;
  private final boolean usePlainText;

  enum TracingFramework {
    OPEN_CENSUS,
    OPEN_TELEMETRY
  }

  /**
   * Specifies the type of Spanner instance to connect to (CLOUD or OMNI). Setting it to OMNI is
   * mandatory when connecting to a Spanner Omni instance.
   */
  public enum InstanceType {
    CLOUD,
    OMNI
  }

  private static final Object lock = new Object();

  private static volatile TracingFramework activeTracingFramework;

  static final double DEFAULT_BUILT_IN_TRACING_SAMPLING_RATE = 0.01;

  @Nullable
  static Double parseBuiltInTracingSamplingRate(@Nullable String value) {
    if (Strings.isNullOrEmpty(value)) {
      return null;
    }
    try {
      double samplingRate = Double.parseDouble(value);
      return samplingRate >= 0.0 && samplingRate <= 1.0 ? samplingRate : null;
    } catch (NumberFormatException exception) {
      return null;
    }
  }

  private static double getEnvironmentBuiltInTracingSamplingRate(boolean enableBuiltInTracing) {
    String value = environment.getBuiltInTracingSamplingRate();
    Double samplingRate = parseBuiltInTracingSamplingRate(value);
    if (samplingRate != null) {
      return samplingRate;
    }
    if (enableBuiltInTracing && !Strings.isNullOrEmpty(value)) {
      BuiltInTracingProvider.INSTANCE.logInvalidSamplingRateOnce(value);
    }
    return DEFAULT_BUILT_IN_TRACING_SAMPLING_RATE;
  }

  /** Interface that can be used to provide {@link CallCredentials} to {@link SpannerOptions}. */
  public interface CallCredentialsProvider {
    /** Return the {@link CallCredentials} to use for a gRPC call. */
    CallCredentials getCallCredentials();
  }

  /** Context key for the {@link CallContextConfigurator} to use. */
  public static final Context.Key<CallContextConfigurator> CALL_CONTEXT_CONFIGURATOR_KEY =
      Context.key("call-context-configurator");

  /**
   * {@link CallContextConfigurator} can be used to modify the {@link ApiCallContext} for one or
   * more specific RPCs. This can be used to set specific timeout values for RPCs or use specific
   * {@link CallCredentials} for an RPC. The {@link CallContextConfigurator} can be configured at
   * the client level using {@link Builder#setCallContextConfigurator(CallContextConfigurator)}, or
   * on a per-call basis as a value on the {@link Context} using the {@link
   * SpannerOptions#CALL_CONTEXT_CONFIGURATOR_KEY} key.
   *
   * <p>This API is meant for advanced users. Most users should instead use the {@link
   * SpannerCallContextTimeoutConfigurator} for setting timeouts per RPC.
   *
   * <p>Example usage:
   *
   * <pre>{@code
   * CallContextConfigurator configurator =
   *     new CallContextConfigurator() {
   *       public <ReqT, RespT> ApiCallContext configure(
   *           ApiCallContext context, ReqT request, MethodDescriptor<ReqT, RespT> method) {
   *         if (method == SpannerGrpc.getExecuteBatchDmlMethod()) {
   *           return GrpcCallContext.createDefault()
   *               .withCallOptions(CallOptions.DEFAULT.withDeadlineAfter(60L, TimeUnit.SECONDS));
   *         }
   *         return null;
   *       }
   *     };
   * Context context =
   *     Context.current().withValue(SpannerOptions.CALL_CONTEXT_CONFIGURATOR_KEY, configurator);
   * context.run(
   *     () -> {
   *       try {
   *         client
   *             .readWriteTransaction()
   *             .run(
   *                 new TransactionCallable<long[]>() {
   *                   public long[] run(TransactionContext transaction) throws Exception {
   *                     return transaction.batchUpdate(
   *                         ImmutableList.of(statement1, statement2));
   *                   }
   *                 });
   *       } catch (SpannerException e) {
   *         if (e.getErrorCode() == ErrorCode.DEADLINE_EXCEEDED) {
   *           // handle timeout exception.
   *         }
   *       }
   *     }
   * }</pre>
   */
  public interface CallContextConfigurator {
    /**
     * Configure a {@link ApiCallContext} for a specific RPC call.
     *
     * @param context The default context. This can be used to inspect the current values.
     * @param request The request that will be sent.
     * @param method The method that is being called.
     * @return An {@link ApiCallContext} that will be merged with the default {@link
     *     ApiCallContext}. If <code>null</code> is returned, no changes to the default {@link
     *     ApiCallContext} will be made.
     */
    @Nullable <ReqT, RespT> ApiCallContext configure(
        ApiCallContext context, ReqT request, MethodDescriptor<ReqT, RespT> method);
  }

  private enum SpannerMethod {
    COMMIT {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getCommitMethod();
      }
    },
    ROLLBACK {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getRollbackMethod();
      }
    },

    EXECUTE_QUERY {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        // This also matches with Partitioned DML calls, but that call will override any timeout
        // settings anyway.
        return method == SpannerGrpc.getExecuteStreamingSqlMethod();
      }
    },
    READ {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getStreamingReadMethod();
      }
    },
    EXECUTE_UPDATE {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        if (method == SpannerGrpc.getExecuteSqlMethod()) {
          ExecuteSqlRequest sqlRequest = (ExecuteSqlRequest) request;
          return sqlRequest.getSeqno() != 0L;
        }
        return false;
      }
    },
    BATCH_UPDATE {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getExecuteBatchDmlMethod();
      }
    },
    BATCH_WRITE {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getBatchWriteMethod();
      }
    },

    PARTITION_QUERY {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getPartitionQueryMethod();
      }
    },
    PARTITION_READ {
      @Override
      <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method) {
        return method == SpannerGrpc.getPartitionReadMethod();
      }
    };

    abstract <ReqT, RespT> boolean isMethod(ReqT request, MethodDescriptor<ReqT, RespT> method);

    static <ReqT, RespT> SpannerMethod valueOf(ReqT request, MethodDescriptor<ReqT, RespT> method) {
      for (SpannerMethod m : SpannerMethod.values()) {
        if (m.isMethod(request, method)) {
          return m;
        }
      }
      return null;
    }
  }

  /**
   * Helper class to configure timeouts for specific Spanner RPCs. The {@link
   * SpannerCallContextTimeoutConfigurator} can be set client-wide via {@link
   * Builder#setCallContextConfigurator(CallContextConfigurator)} or on individual requests as a
   * value on the {@link Context} using the {@link SpannerOptions#CALL_CONTEXT_CONFIGURATOR_KEY}
   * key.
   *
   * <p>Example usage:
   *
   * <pre>{@code
   * // Create a context with a ExecuteQuery timeout of 10 seconds.
   * Context context =
   *     Context.current()
   *         .withValue(
   *             SpannerOptions.CALL_CONTEXT_CONFIGURATOR_KEY,
   *             SpannerCallContextTimeoutConfigurator.create()
   *                 .withExecuteQueryTimeout(Duration.ofSeconds(10L)));
   * context.run(
   *     () -> {
   *       try (ResultSet rs =
   *           client
   *               .singleUse()
   *               .executeQuery(
   *                   Statement.of(
   *                       "SELECT SingerId, FirstName, LastName FROM Singers ORDER BY LastName"))) {
   *         while (rs.next()) {
   *           System.out.printf("%d %s %s%n", rs.getLong(0), rs.getString(1), rs.getString(2));
   *         }
   *       } catch (SpannerException e) {
   *         if (e.getErrorCode() == ErrorCode.DEADLINE_EXCEEDED) {
   *           // Handle timeout.
   *         }
   *       }
   *     }
   * }</pre>
   */
  public static class SpannerCallContextTimeoutConfigurator implements CallContextConfigurator {
    private Duration commitTimeout;
    private Duration rollbackTimeout;

    private Duration executeQueryTimeout;
    private Duration executeUpdateTimeout;
    private Duration batchUpdateTimeout;
    private Duration batchWriteTimeout;
    private Duration readTimeout;

    private Duration partitionQueryTimeout;
    private Duration partitionReadTimeout;

    public static SpannerCallContextTimeoutConfigurator create() {
      return new SpannerCallContextTimeoutConfigurator();
    }

    private SpannerCallContextTimeoutConfigurator() {}

    @Override
    public <ReqT, RespT> ApiCallContext configure(
        ApiCallContext context, ReqT request, MethodDescriptor<ReqT, RespT> method) {
      SpannerMethod spannerMethod = SpannerMethod.valueOf(request, method);
      if (spannerMethod == null) {
        return null;
      }
      ApiCallContext callContext = context == null ? GrpcCallContext.createDefault() : context;
      switch (spannerMethod) {
        case BATCH_UPDATE:
          return batchUpdateTimeout == null
              ? null
              : callContext.withTimeoutDuration(batchUpdateTimeout);
        case BATCH_WRITE:
          return batchWriteTimeout == null
              ? null
              : callContext
                  .withTimeoutDuration(batchWriteTimeout)
                  .withStreamWaitTimeoutDuration(batchWriteTimeout);
        case COMMIT:
          return commitTimeout == null ? null : callContext.withTimeoutDuration(commitTimeout);
        case EXECUTE_QUERY:
          return executeQueryTimeout == null
              ? null
              : callContext
                  .withTimeoutDuration(executeQueryTimeout)
                  .withStreamWaitTimeoutDuration(executeQueryTimeout);
        case EXECUTE_UPDATE:
          return executeUpdateTimeout == null
              ? null
              : callContext.withTimeoutDuration(executeUpdateTimeout);
        case PARTITION_QUERY:
          return partitionQueryTimeout == null
              ? null
              : callContext.withTimeoutDuration(partitionQueryTimeout);
        case PARTITION_READ:
          return partitionReadTimeout == null
              ? null
              : callContext.withTimeoutDuration(partitionReadTimeout);
        case READ:
          return readTimeout == null
              ? null
              : callContext
                  .withTimeoutDuration(readTimeout)
                  .withStreamWaitTimeoutDuration(readTimeout);
        case ROLLBACK:
          return rollbackTimeout == null ? null : callContext.withTimeoutDuration(rollbackTimeout);
        default:
      }
      return null;
    }

    /** This method is obsolete. Use {@link #getCommitTimeoutDuration()} instead. */
    @ObsoleteApi("Use getCommitTimeoutDuration() instead.")
    public org.threeten.bp.Duration getCommitTimeout() {
      return toThreetenDuration(getCommitTimeoutDuration());
    }

    public Duration getCommitTimeoutDuration() {
      return commitTimeout;
    }

    /** This method is obsolete. Use {@link #withCommitTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withCommitTimeoutDuration() instead.")
    public SpannerCallContextTimeoutConfigurator withCommitTimeout(
        org.threeten.bp.Duration commitTimeout) {
      return withCommitTimeoutDuration(toJavaTimeDuration(commitTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withCommitTimeoutDuration(Duration commitTimeout) {
      this.commitTimeout = commitTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getRollbackTimeoutDuration()} instead. */
    @ObsoleteApi("Use getRollbackTimeoutDuration() instead.")
    public org.threeten.bp.Duration getRollbackTimeout() {
      return toThreetenDuration(getRollbackTimeoutDuration());
    }

    public Duration getRollbackTimeoutDuration() {
      return rollbackTimeout;
    }

    /** This method is obsolete. Use {@link #withRollbackTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withRollbackTimeoutDuration() instead.")
    public SpannerCallContextTimeoutConfigurator withRollbackTimeout(
        org.threeten.bp.Duration rollbackTimeout) {
      return withRollbackTimeoutDuration(toJavaTimeDuration(rollbackTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withRollbackTimeoutDuration(
        Duration rollbackTimeout) {
      this.rollbackTimeout = rollbackTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getExecuteQueryTimeoutDuration()} instead. */
    @ObsoleteApi("Use getExecuteQueryTimeoutDuration() instead.")
    public org.threeten.bp.Duration getExecuteQueryTimeout() {
      return toThreetenDuration(getExecuteQueryTimeoutDuration());
    }

    public Duration getExecuteQueryTimeoutDuration() {
      return executeQueryTimeout;
    }

    /** This method is obsolete. Use {@link #withExecuteQueryTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withExecuteQueryTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withExecuteQueryTimeout(
        org.threeten.bp.Duration executeQueryTimeout) {
      return withExecuteQueryTimeoutDuration(toJavaTimeDuration(executeQueryTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withExecuteQueryTimeoutDuration(
        Duration executeQueryTimeout) {
      this.executeQueryTimeout = executeQueryTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getExecuteUpdateTimeoutDuration()} instead. */
    @ObsoleteApi("Use getExecuteUpdateTimeoutDuration() instead")
    public org.threeten.bp.Duration getExecuteUpdateTimeout() {
      return toThreetenDuration(getExecuteUpdateTimeoutDuration());
    }

    public Duration getExecuteUpdateTimeoutDuration() {
      return executeUpdateTimeout;
    }

    /** This method is obsolete. Use {@link #withExecuteUpdateTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withExecuteUpdateTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withExecuteUpdateTimeout(
        org.threeten.bp.Duration executeUpdateTimeout) {
      return withExecuteUpdateTimeoutDuration(toJavaTimeDuration(executeUpdateTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withExecuteUpdateTimeoutDuration(
        Duration executeUpdateTimeout) {
      this.executeUpdateTimeout = executeUpdateTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getBatchUpdateTimeoutDuration()} instead. */
    @ObsoleteApi("Use getBatchUpdateTimeoutDuration() instead")
    public org.threeten.bp.Duration getBatchUpdateTimeout() {
      return toThreetenDuration(getBatchUpdateTimeoutDuration());
    }

    public Duration getBatchUpdateTimeoutDuration() {
      return batchUpdateTimeout;
    }

    /** This method is obsolete. Use {@link #withBatchUpdateTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withBatchUpdateTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withBatchUpdateTimeout(
        org.threeten.bp.Duration batchUpdateTimeout) {
      return withBatchUpdateTimeoutDuration(toJavaTimeDuration(batchUpdateTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withBatchUpdateTimeoutDuration(
        Duration batchUpdateTimeout) {
      this.batchUpdateTimeout = batchUpdateTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getReadTimeoutDuration()} instead. */
    @ObsoleteApi("Use getReadTimeoutDuration() instead")
    public org.threeten.bp.Duration getReadTimeout() {
      return toThreetenDuration(getReadTimeoutDuration());
    }

    public Duration getReadTimeoutDuration() {
      return readTimeout;
    }

    /** This method is obsolete. Use {@link #withReadTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withReadTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withReadTimeout(
        org.threeten.bp.Duration readTimeout) {
      return withReadTimeoutDuration(toJavaTimeDuration(readTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withReadTimeoutDuration(Duration readTimeout) {
      this.readTimeout = readTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getPartitionQueryTimeoutDuration()} instead. */
    @ObsoleteApi("Use getPartitionQueryTimeoutDuration() instead")
    public org.threeten.bp.Duration getPartitionQueryTimeout() {
      return toThreetenDuration(getPartitionQueryTimeoutDuration());
    }

    public Duration getPartitionQueryTimeoutDuration() {
      return partitionQueryTimeout;
    }

    /**
     * This method is obsolete. Use {@link #withPartitionQueryTimeoutDuration(Duration)} instead.
     */
    @ObsoleteApi("Use withPartitionQueryTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withPartitionQueryTimeout(
        org.threeten.bp.Duration partitionQueryTimeout) {
      return withPartitionQueryTimeoutDuration(toJavaTimeDuration(partitionQueryTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withPartitionQueryTimeoutDuration(
        Duration partitionQueryTimeout) {
      this.partitionQueryTimeout = partitionQueryTimeout;
      return this;
    }

    /** This method is obsolete. Use {@link #getPartitionReadTimeoutDuration()} instead. */
    @ObsoleteApi("Use getPartitionReadTimeoutDuration() instead")
    public org.threeten.bp.Duration getPartitionReadTimeout() {
      return toThreetenDuration(getPartitionReadTimeoutDuration());
    }

    public Duration getPartitionReadTimeoutDuration() {
      return partitionReadTimeout;
    }

    /** This method is obsolete. Use {@link #withPartitionReadTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use withPartitionReadTimeoutDuration() instead")
    public SpannerCallContextTimeoutConfigurator withPartitionReadTimeout(
        org.threeten.bp.Duration partitionReadTimeout) {
      return withPartitionReadTimeoutDuration(toJavaTimeDuration(partitionReadTimeout));
    }

    public SpannerCallContextTimeoutConfigurator withPartitionReadTimeoutDuration(
        Duration partitionReadTimeout) {
      this.partitionReadTimeout = partitionReadTimeout;
      return this;
    }

    public Duration getBatchWriteTimeoutDuration() {
      return batchWriteTimeout;
    }

    public SpannerCallContextTimeoutConfigurator withBatchWriteTimeoutDuration(
        Duration batchWriteTimeout) {
      this.batchWriteTimeout = batchWriteTimeout;
      return this;
    }
  }

  /** Default implementation of {@code SpannerFactory}. */
  private static class DefaultSpannerFactory implements SpannerFactory {
    private static final DefaultSpannerFactory INSTANCE = new DefaultSpannerFactory();

    @Override
    public Spanner create(SpannerOptions serviceOptions) {
      try {
        return new SpannerImpl(serviceOptions);
      } catch (RuntimeException exception) {
        serviceOptions.closeBuiltInTracing();
        throw exception;
      }
    }
  }

  /** Default implementation of {@code SpannerRpcFactory}. */
  private static class DefaultSpannerRpcFactory implements SpannerRpcFactory {
    private static final DefaultSpannerRpcFactory INSTANCE = new DefaultSpannerRpcFactory();

    @Override
    public ServiceRpc create(SpannerOptions options) {
      return new GapicSpannerRpc(options);
    }
  }

  private static final AtomicInteger DEFAULT_POOL_COUNT = new AtomicInteger();

  /** {@link ExecutorProvider} that is used for {@link AsyncResultSet}. */
  public interface CloseableExecutorProvider extends ExecutorProvider, AutoCloseable {
    /** Overridden to suppress the throws declaration of the super interface. */
    @Override
    void close();
  }

  /**
   * Implementation of {@link CloseableExecutorProvider} that uses a fixed single {@link
   * ScheduledExecutorService}.
   */
  public static class FixedCloseableExecutorProvider implements CloseableExecutorProvider {
    private final ScheduledExecutorService executor;

    private FixedCloseableExecutorProvider(ScheduledExecutorService executor) {
      this.executor = Preconditions.checkNotNull(executor);
    }

    @Override
    public void close() {
      executor.shutdown();
    }

    @Override
    public ScheduledExecutorService getExecutor() {
      return executor;
    }

    @Override
    public boolean shouldAutoClose() {
      return false;
    }

    /** Creates a FixedCloseableExecutorProvider. */
    public static FixedCloseableExecutorProvider create(ScheduledExecutorService executor) {
      return new FixedCloseableExecutorProvider(executor);
    }
  }

  /**
   * Default {@link ExecutorProvider} for high-level async calls that need an executor. The default
   * uses a cached thread pool containing a max of 8 threads. The pool is lazily initialized and
   * will not create any threads if the user application does not use any async methods. It will
   * also scale down the thread usage if the async load allows for that.
   */
  @VisibleForTesting
  static CloseableExecutorProvider createDefaultAsyncExecutorProvider() {
    return createAsyncExecutorProvider(
        getDefaultAsyncExecutorProviderCoreThreadCount(), 60L, TimeUnit.SECONDS);
  }

  @VisibleForTesting
  static int getDefaultAsyncExecutorProviderCoreThreadCount() {
    String propertyName = "com.google.cloud.spanner.async_num_core_threads";
    String propertyValue = System.getProperty(propertyName, "8");
    try {
      int corePoolSize = Integer.parseInt(propertyValue);
      if (corePoolSize < 0) {
        throw SpannerExceptionFactory.newSpannerException(
            ErrorCode.INVALID_ARGUMENT,
            String.format(
                "The value for %s must be >=0. Invalid value: %s", propertyName, propertyValue));
      }
      return corePoolSize;
    } catch (NumberFormatException exception) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT,
          String.format(
              "The %s system property must be a valid integer. The value %s could not be parsed as"
                  + " an integer.",
              propertyName, propertyValue));
    }
  }

  /**
   * Creates a {@link CloseableExecutorProvider} that can be used as an {@link ExecutorProvider} for
   * the async API. The {@link ExecutorProvider} will lazily create up to poolSize threads. The
   * backing threads will automatically be shutdown if they have not been used during the keep-alive
   * time. The backing threads are created as daemon threads.
   *
   * @param poolSize the maximum number of threads to create in the pool
   * @param keepAliveTime the time that an unused thread in the pool should be kept alive
   * @param unit the time unit used for the keepAliveTime
   * @return a {@link CloseableExecutorProvider} that can be used for {@link
   *     SpannerOptions.Builder#setAsyncExecutorProvider(CloseableExecutorProvider)}
   */
  public static CloseableExecutorProvider createAsyncExecutorProvider(
      int poolSize, long keepAliveTime, TimeUnit unit) {
    String format =
        String.format("spanner-async-pool-%d-thread-%%d", DEFAULT_POOL_COUNT.incrementAndGet());
    ThreadFactory threadFactory =
        new ThreadFactoryBuilder().setDaemon(true).setNameFormat(format).build();
    ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(poolSize, threadFactory);
    executor.setKeepAliveTime(keepAliveTime, unit);
    executor.allowCoreThreadTimeOut(true);
    executor.setRemoveOnCancelPolicy(true);
    return FixedCloseableExecutorProvider.create(executor);
  }

  protected SpannerOptions(Builder builder) {
    this(builder, /* clearConfiguredHost= */ false);
  }

  @VisibleForTesting
  SpannerOptions(Builder builder, boolean clearConfiguredHost) {
    super(
        SpannerFactory.class,
        SpannerRpcFactory.class,
        Builder.prepareBuilder(builder),
        new SpannerDefaults());
    numChannels = builder.numChannels == null ? DEFAULT_CHANNELS : builder.numChannels;
    Preconditions.checkArgument(
        numChannels >= 1 && numChannels <= MAX_CHANNELS,
        "Number of channels must fall in the range [1, %s], found: %s",
        MAX_CHANNELS,
        numChannels);
    Preconditions.checkArgument(
        builder.instanceType != InstanceType.OMNI || !Strings.isNullOrEmpty(builder.host),
        "Host must be set for connecting to Spanner Omni instances");
    transportChannelExecutorThreadNameFormat = builder.transportChannelExecutorThreadNameFormat;
    channelProvider = builder.channelProvider;
    channelEndpointCacheFactory = builder.channelEndpointCacheFactory;
    clientCertificate = builder.clientCertificate;
    clientCertificateKey = builder.clientCertificateKey;
    caCertificate = builder.caCertificate;
    instanceType = builder.instanceType;
    usePlainText = builder.usePlainText;
    @SuppressWarnings("rawtypes")
    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> baseConfigurator =
        builder.channelConfigurator;
    while (baseConfigurator instanceof OmniSslChannelConfigurator) {
      baseConfigurator = ((OmniSslChannelConfigurator) baseConfigurator).getUserConfigurator();
    }
    if (builder.usePlainText && !(baseConfigurator instanceof PlainTextChannelConfigurator)) {
      baseConfigurator = new PlainTextChannelConfigurator(baseConfigurator);
    }
    if (builder.omniSslContext != null) {
      this.channelConfigurator =
          new OmniSslChannelConfigurator(baseConfigurator, builder.omniSslContext);
    } else {
      this.channelConfigurator = baseConfigurator;
    }
    interceptorProvider = builder.interceptorProvider;
    sessionPoolOptions =
        builder.sessionPoolOptions != null
            ? builder.sessionPoolOptions
            : SessionPoolOptions.newBuilder().build();
    prefetchChunks = builder.prefetchChunks;
    decodeMode = builder.decodeMode;
    databaseRole = builder.databaseRole;
    sessionLabels = builder.sessionLabels;
    try {
      // Resolve and validate the universe domain explicitly so validation does not rely solely on
      // ServiceOptions eagerly evaluating getDefaultHost().
      String resolvedUniverseDomain = getResolvedUniverseDomain();
      spannerStubSettings =
          builder.spannerStubSettingsBuilder.setUniverseDomain(resolvedUniverseDomain).build();
      instanceAdminStubSettings =
          builder
              .instanceAdminStubSettingsBuilder
              .setUniverseDomain(resolvedUniverseDomain)
              .build();
      databaseAdminStubSettings =
          builder
              .databaseAdminStubSettingsBuilder
              .setUniverseDomain(resolvedUniverseDomain)
              .build();
    } catch (IOException e) {
      throw SpannerExceptionFactory.newSpannerException(e);
    }
    partitionedDmlTimeout = builder.partitionedDmlTimeout;
    grpcKeepAliveTime = builder.grpcKeepAliveTime;
    grpcKeepAliveTimeout = builder.grpcKeepAliveTimeout;
    grpcGcpExtensionEnabled = builder.grpcGcpExtensionEnabled;
    grpcGcpOptions = builder.grpcGcpOptions;

    // Dynamic channel pooling is disabled by default.
    // It is only enabled when:
    // 1. enableDynamicChannelPool() was explicitly called (or instance is set to OMNI and DCP was
    //    not explicitly disabled), AND
    // 2. grpc-gcp extension is enabled, AND
    // 3. numChannels was not explicitly set
    boolean dcpRequested =
        builder.dynamicChannelPoolEnabled != null
            ? builder.dynamicChannelPoolEnabled
            : builder.instanceType == InstanceType.OMNI;
    if (dcpRequested) {
      // DCP was enabled (explicitly or via instance type being OMNI), but respect numChannels if
      // set
      dynamicChannelPoolEnabled = grpcGcpExtensionEnabled && !builder.numChannelsExplicitlySet;
    } else {
      // DCP is disabled by default, or was explicitly disabled
      dynamicChannelPoolEnabled = false;
    }

    // Use user-provided GcpChannelPoolOptions merged with Spanner-specific defaults,
    // or create Spanner-specific defaults if no custom options are provided.
    // This ensures that dynamic scaling parameters (minRpcPerChannel, maxRpcPerChannel,
    // scaleDownInterval) retain their defaults even when the user only customizes pool sizing.
    gcpChannelPoolOptions =
        builder.gcpChannelPoolOptions != null
            ? mergeWithDefaultChannelPoolOptions(builder.gcpChannelPoolOptions)
            : createDefaultDynamicChannelPoolOptions();

    autoThrottleAdministrativeRequests = builder.autoThrottleAdministrativeRequests;
    retryAdministrativeRequestsSettings = builder.retryAdministrativeRequestsSettings;
    trackTransactionStarter = builder.trackTransactionStarter;
    enableGrpcGcpOtelMetrics = builder.enableGrpcGcpOtelMetrics;
    enableChannelPoolBuiltInMetrics = environment.isEnableChannelPoolBuiltInMetrics();
    defaultQueryOptions = builder.defaultQueryOptions;
    envQueryOptions = builder.getEnvironmentQueryOptions();
    if (envQueryOptions.equals(QueryOptions.getDefaultInstance())) {
      this.mergedQueryOptions = ImmutableMap.copyOf(builder.defaultQueryOptions);
    } else {
      // Merge all specific database options with the environment options.
      Map<DatabaseId, QueryOptions> merged = new HashMap<>(builder.defaultQueryOptions);
      for (Entry<DatabaseId, QueryOptions> entry : builder.defaultQueryOptions.entrySet()) {
        merged.put(entry.getKey(), entry.getValue().toBuilder().mergeFrom(envQueryOptions).build());
      }
      this.mergedQueryOptions = ImmutableMap.copyOf(merged);
    }
    // Always clear per-call credentials when usePlainText() is active, regardless of builder call
    // order, to avoid sending credentials in cleartext. Emulator mode clears
    // callCredentialsProvider in Builder.build(boolean) alongside plaintext transport.
    callCredentialsProvider = builder.usePlainText ? null : builder.callCredentialsProvider;
    callContextConfigurator = builder.callContextConfigurator;
    asyncExecutorProvider = builder.asyncExecutorProvider;
    compressorName = builder.compressorName;
    configuredHost = clearConfiguredHost ? null : builder.host;
    emulatorHost = builder.emulatorHost;
    leaderAwareRoutingEnabled = builder.leaderAwareRoutingEnabled;
    localReadYourWritesEnabled = builder.localReadYourWritesEnabled;
    enableDirectAccess = builder.enableDirectAccess;
    enableGcpFallback = builder.enableGcpFallback;
    enableGcpFallbackRecovery = builder.enableGcpFallbackRecovery;
    directedReadOptions = builder.directedReadOptions;
    useVirtualThreads = builder.useVirtualThreads;
    openTelemetry = builder.openTelemetry;
    enableApiTracing = builder.enableApiTracing;
    enableExtendedTracing = builder.enableExtendedTracing;
    // Resolve the client-metrics provider and the Cloud Monitoring (GCM) built-in metrics flag
    // independently. The built-in metrics flag/env controls only the GCM sink; the client-metrics
    // provider controls only the caller-owned OpenTelemetry sink.
    // - Non-OMNI: GCM is gated by enableBuiltInMetrics/env. A custom provider records the same
    //   client instruments to the caller-owned spanner/client namespace regardless of that flag.
    // - OMNI: GCM is always off (the backend rejects reserved-namespace writes). The Default
    //   provider is coerced to Noop, while a custom provider records client metrics regardless of
    //   enableBuiltInMetrics/env.
    rawEnableBuiltInMetrics = builder.enableBuiltInMetrics;
    metricsProvider = builder.metricsProvider;
    MetricsProvider resolved = builder.metricsProvider;
    if (builder.instanceType == InstanceType.OMNI) {
      if (resolved instanceof DefaultMetricsProvider) {
        resolved = NoopMetricsProvider.INSTANCE;
      }
      enableBuiltInMetrics = false;
    } else if (isEmulatorEnabled()) {
      // The emulator has no Cloud Monitoring sink; report GCM as off so isEnableBuiltInMetrics()
      // is truthful.
      enableBuiltInMetrics = false;
    } else {
      enableBuiltInMetrics = resolveBuiltInMetricsEnabled(builder);
    }
    resolvedMetricsProvider = resolved;
    // Enable location API when InstanceType is OMNI, unless explicitly disabled
    // via GOOGLE_SPANNER_EXPERIMENTAL_LOCATION_API=false.
    if (builder.instanceType == InstanceType.OMNI) {
      String locationApiEnvValue = System.getenv(EXPERIMENTAL_LOCATION_API_ENV_VAR);
      enableLocationApi = locationApiEnvValue == null || Boolean.parseBoolean(locationApiEnvValue);
    } else {
      enableLocationApi = builder.enableLocationApi;
    }
    enableEndToEndTracing = builder.enableEndToEndTracing;
    enableBuiltInTracing = builder.enableBuiltInTracing;
    builtInTracingSamplingRate =
        builder.builtInTracingSamplingRate == null
            ? getEnvironmentBuiltInTracingSamplingRate(enableBuiltInTracing)
            : builder.builtInTracingSamplingRate;
    builtInTracingNotUsedReason = enableBuiltInTracing ? getBuiltInTracingNotUsedReason() : null;
    if (enableBuiltInTracing) {
      synchronized (lock) {
        if (activeTracingFramework == null) {
          activeTracingFramework =
              builtInTracingNotUsedReason == null
                  ? TracingFramework.OPEN_TELEMETRY
                  : TracingFramework.OPEN_CENSUS;
        }
      }
    }
    monitoringHost = builder.monitoringHost;
    defaultTransactionOptions = builder.defaultTransactionOptions;
    clientContext = builder.clientContext;
    if (environment.isAutoTaggingDisabled()) {
      autoTaggingEnabled = false;
    } else {
      autoTaggingEnabled = builder.autoTaggingEnabled || environment.isAutoTaggingEnabled();
    }
    autoTaggingPackages = builder.autoTaggingPackages;
    autoTaggingTracerLimit = builder.autoTaggingTracerLimit;
  }

  /**
   * Resolves whether built-in Cloud Monitoring metrics should be enabled for non-Omni, non-emulator
   * clients. Precedence mirrors runtime channel selection in {@link GapicSpannerRpc} and GAX {@code
   * ClientContext}: an opaque {@link TransportChannelProvider} or an {@link
   * InstantiatingGrpcChannelProvider} with an explicit endpoint overrides {@code setHost(...)}; an
   * endpoint-less {@link InstantiatingGrpcChannelProvider} checks {@code
   * spannerStubSettings.getEndpoint()} (used by GAX {@code ClientContext} at runtime) and falls
   * through to the resolved {@link #getHost()}. Any non-standard endpoint (anything other than
   * {@code spanner.<resolvedUniverseDomain>[:443]}, including regional, private/restricted,
   * custom-port, or opaque providers) disables built-in Cloud Monitoring metrics unless an explicit
   * {@code monitoringHost} is configured.
   */
  private boolean resolveBuiltInMetricsEnabled(Builder builder) {
    if (!builder.enableBuiltInMetrics) {
      return false;
    }
    if (!isBlank(builder.monitoringHost)) {
      return true;
    }
    if (channelProvider instanceof InstantiatingGrpcChannelProvider) {
      String endpoint = ((InstantiatingGrpcChannelProvider) channelProvider).getEndpoint();
      if (endpoint != null) {
        if (isStandardSpannerEndpoint(endpoint, /* requireHttpsScheme= */ false)) {
          return true;
        }
        warnBuiltInMetricsDisabled(builder, "TransportChannelProvider", endpoint);
        return false;
      }
      String stubEndpoint = spannerStubSettings.getEndpoint();
      if (stubEndpoint != null
          && !isStandardSpannerEndpoint(stubEndpoint, /* requireHttpsScheme= */ false)) {
        warnBuiltInMetricsDisabled(builder, "TransportChannelProvider", stubEndpoint);
        return false;
      }
    } else if (channelProvider != null) {
      warnBuiltInMetricsDisabled(
          builder, "TransportChannelProvider", channelProvider.getClass().getName());
      return false;
    }
    String host = getHost();
    if (Strings.isNullOrEmpty(host)
        || isStandardSpannerEndpoint(host, /* requireHttpsScheme= */ true)) {
      return true;
    }
    warnBuiltInMetricsDisabled(builder, "host", host);
    return false;
  }

  private void warnBuiltInMetricsDisabled(Builder builder, String targetType, String target) {
    if (!builder.usePlainText && !usesNoCredentials()) {
      logger.log(
          Level.WARNING,
          "Disabling built-in Cloud Monitoring metrics because custom {0} ({1}) is configured"
              + " without an explicit monitoringHost.",
          new Object[] {targetType, target});
    }
  }

  /**
   * Returns {@code true} if {@code endpoint} matches the standard Spanner endpoint for the resolved
   * universe domain (case-insensitive): {@code https://spanner.<universeDomain>[:443][/]} when
   * {@code requireHttpsScheme} is {@code true} (for {@link Builder#setHost(String)}), or {@code
   * spanner.<universeDomain>:443} when {@code requireHttpsScheme} is {@code false} (for {@link
   * InstantiatingGrpcChannelProvider#getEndpoint()}). Regional, private/restricted, custom-port,
   * non-HTTPS, and malformed values return {@code false}.
   */
  private boolean isStandardSpannerEndpoint(String endpoint, boolean requireHttpsScheme) {
    String expected =
        Ascii.toLowerCase(
            String.format("%s.%s", SPANNER_SERVICE_NAME, getResolvedUniverseDomain()));
    String normalized = Ascii.toLowerCase(endpoint);
    if (!requireHttpsScheme) {
      return normalized.equals(expected + ":443");
    }
    if (normalized.endsWith("/")) {
      normalized = normalized.substring(0, normalized.length() - 1);
    }
    return normalized.equals("https://" + expected)
        || normalized.equals("https://" + expected + ":443");
  }

  /** Returns {@code true} if {@code value} is null or contains only whitespace characters. */
  private static boolean isBlank(@Nullable String value) {
    return value == null || value.trim().isEmpty();
  }

  /**
   * Validates that a non-empty universe domain is a valid RFC 1123 DNS domain name so it cannot
   * inject URL components (such as userinfo, port, path, query, or fragment) into constructed
   * endpoint URLs.
   */
  @InternalApi
  public static void validateUniverseDomain(@Nullable String universeDomain) {
    if (Strings.isNullOrEmpty(universeDomain)) {
      return;
    }
    Preconditions.checkArgument(
        SPANNER_SERVICE_NAME.length() + 1 + universeDomain.length() <= MAX_DNS_HOSTNAME_LENGTH
            && VALID_UNIVERSE_DOMAIN_PATTERN.matcher(universeDomain).matches(),
        "Invalid universe domain: %s",
        universeDomain);
  }

  /**
   * Resolves the effective universe domain using the precedence: explicit configuration, then
   * {@link SpannerEnvironment#getUniverseDomain()} ({@code GOOGLE_CLOUD_UNIVERSE_DOMAIN}), then
   * {@code "googleapis.com"}. Validates any non-empty domain against RFC 1123 hostname constraints.
   */
  @InternalApi
  public static String resolveUniverseDomain(@Nullable String configuredUniverseDomain) {
    return resolveUniverseDomain(configuredUniverseDomain, environment.getUniverseDomain());
  }

  @VisibleForTesting
  static String resolveUniverseDomain(
      @Nullable String configuredUniverseDomain, @Nullable String envUniverseDomain) {
    String universeDomain =
        !Strings.isNullOrEmpty(configuredUniverseDomain)
            ? configuredUniverseDomain
            : envUniverseDomain;
    if (Strings.isNullOrEmpty(universeDomain)) {
      return GOOGLE_DEFAULT_UNIVERSE;
    }
    validateUniverseDomain(universeDomain);
    return universeDomain;
  }

  @VisibleForTesting
  String getResolvedUniverseDomain() {
    return resolveUniverseDomain(getUniverseDomain());
  }

  /**
   * Validates that the credentials' universe domain matches the resolved universe domain (explicit
   * configuration, {@code GOOGLE_CLOUD_UNIVERSE_DOMAIN}, or {@code "googleapis.com"}). Validation
   * is skipped for {@link ApiKeyCredentials} because API keys carry no universe domain metadata.
   */
  @InternalApi
  @Override
  public boolean hasValidUniverseDomain() throws IOException {
    Credentials credentials = getCredentials();
    // API keys carry no universe domain metadata (mirrors ServiceOptions#hasValidUniverseDomain).
    if (credentials instanceof ApiKeyCredentials) {
      return true;
    }
    String credentialsUniverseDomain =
        credentials != null ? credentials.getUniverseDomain() : GOOGLE_DEFAULT_UNIVERSE;
    return getResolvedUniverseDomain().equals(credentialsUniverseDomain);
  }

  /** Returns the default {@link RequestOptions.ClientContext} for this {@link SpannerOptions}. */
  public RequestOptions.ClientContext getClientContext() {
    return clientContext;
  }

  /**
   * The environment to read configuration values from. The default implementation uses environment
   * variables.
   */
  public interface SpannerEnvironment {
    /**
     * The optimizer version to use. Must return an empty string to indicate that no value has been
     * set.
     */
    @Nonnull
    default String getOptimizerVersion() {
      return "";
    }

    /**
     * The optimizer statistics package to use. Must return an empty string to indicate that no
     * value has been set.
     */
    @Nonnull
    default String getOptimizerStatisticsPackage() {
      return "";
    }

    default boolean isEnableExtendedTracing() {
      return false;
    }

    default boolean isEnableApiTracing() {
      return false;
    }

    default boolean isEnableDirectAccess() {
      return false;
    }

    default boolean isEnableGcpFallback() {
      return true;
    }

    default boolean isEnableGcpFallbackRecovery() {
      return false;
    }

    default boolean isEnableBuiltInMetrics() {
      return true;
    }

    default boolean isEnableGRPCBuiltInMetrics() {
      return false;
    }

    default boolean isEnableGrpcGcpOtelMetrics() {
      return true;
    }

    default boolean isEnableChannelPoolBuiltInMetrics() {
      return true;
    }

    default boolean isEnableEndToEndTracing() {
      return false;
    }

    default boolean isEnableBuiltInTracing() {
      return false;
    }

    @Nullable
    default String getBuiltInTracingSamplingRate() {
      return null;
    }

    @Nullable
    default String getOtelServiceName() {
      return null;
    }

    default boolean isEnableLocationApi() {
      return false;
    }

    default boolean isAutoTaggingDisabled() {
      return false;
    }

    default boolean isAutoTaggingEnabled() {
      return false;
    }

    @Deprecated
    @ObsoleteApi(
        "This will be removed in an upcoming version without a major version bump. You should use"
            + " universalDomain to configure the built-in metrics endpoint for a partner universe.")
    default String getMonitoringHost() {
      return null;
    }

    default GoogleCredentials getDefaultSpannerOmniCredentials() {
      return null;
    }

    /**
     * Returns the universe domain configured in the environment (for example via {@code
     * GOOGLE_CLOUD_UNIVERSE_DOMAIN}), or {@code null} if not set.
     */
    default @Nullable String getUniverseDomain() {
      return null;
    }
  }

  static final String DEFAULT_SPANNER_OMNI_CREDENTIALS = "SPANNER_OMNI_AUTH_TOKEN";

  /**
   * Default implementation of {@link SpannerEnvironment}. Reads all configuration from environment
   * variables.
   */
  private static class SpannerEnvironmentImpl implements SpannerEnvironment {
    private static final SpannerEnvironmentImpl INSTANCE = new SpannerEnvironmentImpl();
    private static final String SPANNER_OPTIMIZER_VERSION_ENV_VAR = "SPANNER_OPTIMIZER_VERSION";
    private static final String SPANNER_OPTIMIZER_STATISTICS_PACKAGE_ENV_VAR =
        "SPANNER_OPTIMIZER_STATISTICS_PACKAGE";
    private static final String SPANNER_ENABLE_EXTENDED_TRACING = "SPANNER_ENABLE_EXTENDED_TRACING";
    private static final String SPANNER_ENABLE_API_TRACING = "SPANNER_ENABLE_API_TRACING";
    private static final String GOOGLE_SPANNER_ENABLE_DIRECT_ACCESS =
        "GOOGLE_SPANNER_ENABLE_DIRECT_ACCESS";
    private static final String GOOGLE_SPANNER_ENABLE_GCP_FALLBACK =
        "GOOGLE_SPANNER_ENABLE_GCP_FALLBACK";
    private static final String GOOGLE_SPANNER_EXPERIMENTAL_GCP_FALLBACK_RECOVERY =
        "GOOGLE_SPANNER_EXPERIMENTAL_GCP_FALLBACK_RECOVERY";
    private static final String SPANNER_ENABLE_END_TO_END_TRACING =
        "SPANNER_ENABLE_END_TO_END_TRACING";
    private static final String SPANNER_ENABLE_BUILTIN_TRACING = "SPANNER_ENABLE_BUILTIN_TRACING";
    private static final String SPANNER_BUILTIN_TRACING_SAMPLING_RATE =
        "SPANNER_BUILTIN_TRACING_SAMPLING_RATE";
    private static final String OTEL_SERVICE_NAME = "OTEL_SERVICE_NAME";
    private static final String SPANNER_DISABLE_BUILTIN_METRICS = "SPANNER_DISABLE_BUILTIN_METRICS";
    private static final String SPANNER_DISABLE_DIRECT_ACCESS_GRPC_BUILTIN_METRICS =
        "SPANNER_DISABLE_DIRECT_ACCESS_GRPC_BUILTIN_METRICS";
    private static final String SPANNER_DISABLE_GRPC_GCP_OTEL_METRICS =
        "SPANNER_DISABLE_GRPC_GCP_OTEL_METRICS";
    // TODO: Remove this once these metrics have been in production without any issues for at least
    // 3 months.
    private static final String SPANNER_DISABLE_CHANNEL_POOL_BUILTIN_METRICS =
        "SPANNER_DISABLE_CHANNEL_POOL_BUILTIN_METRICS";
    private static final String SPANNER_MONITORING_HOST = "SPANNER_MONITORING_HOST";

    private SpannerEnvironmentImpl() {}

    @Nonnull
    @Override
    public String getOptimizerVersion() {
      return MoreObjects.firstNonNull(System.getenv(SPANNER_OPTIMIZER_VERSION_ENV_VAR), "");
    }

    @Nonnull
    @Override
    public String getOptimizerStatisticsPackage() {
      return MoreObjects.firstNonNull(
          System.getenv(SPANNER_OPTIMIZER_STATISTICS_PACKAGE_ENV_VAR), "");
    }

    @Override
    public boolean isEnableExtendedTracing() {
      return Boolean.parseBoolean(System.getenv(SPANNER_ENABLE_EXTENDED_TRACING));
    }

    @Override
    public boolean isEnableApiTracing() {
      return Boolean.parseBoolean(System.getenv(SPANNER_ENABLE_API_TRACING));
    }

    @Override
    public boolean isEnableDirectAccess() {
      return Boolean.parseBoolean(System.getenv(GOOGLE_SPANNER_ENABLE_DIRECT_ACCESS));
    }

    @Override
    public boolean isEnableGcpFallback() {
      String enableGcpFallback = System.getenv(GOOGLE_SPANNER_ENABLE_GCP_FALLBACK);
      return enableGcpFallback == null ? true : Boolean.parseBoolean(enableGcpFallback);
    }

    @Override
    public boolean isEnableGcpFallbackRecovery() {
      return Boolean.parseBoolean(System.getenv(GOOGLE_SPANNER_EXPERIMENTAL_GCP_FALLBACK_RECOVERY));
    }

    @Override
    public boolean isEnableBuiltInMetrics() {
      return !Boolean.parseBoolean(System.getenv(SPANNER_DISABLE_BUILTIN_METRICS));
    }

    @Override
    public boolean isEnableGRPCBuiltInMetrics() {
      // Enable gRPC built-in metrics as default unless explicitly
      // disabled via env.
      return !Boolean.parseBoolean(
          System.getenv(SPANNER_DISABLE_DIRECT_ACCESS_GRPC_BUILTIN_METRICS));
    }

    @Override
    public boolean isEnableGrpcGcpOtelMetrics() {
      return !Boolean.parseBoolean(System.getenv(SPANNER_DISABLE_GRPC_GCP_OTEL_METRICS));
    }

    @Override
    public boolean isEnableChannelPoolBuiltInMetrics() {
      return !Boolean.parseBoolean(System.getenv(SPANNER_DISABLE_CHANNEL_POOL_BUILTIN_METRICS));
    }

    @Override
    public boolean isEnableEndToEndTracing() {
      return Boolean.parseBoolean(System.getenv(SPANNER_ENABLE_END_TO_END_TRACING));
    }

    @Override
    public boolean isEnableBuiltInTracing() {
      return Boolean.parseBoolean(System.getenv(SPANNER_ENABLE_BUILTIN_TRACING));
    }

    @Override
    public String getBuiltInTracingSamplingRate() {
      return System.getenv(SPANNER_BUILTIN_TRACING_SAMPLING_RATE);
    }

    @Override
    public String getOtelServiceName() {
      return System.getenv(OTEL_SERVICE_NAME);
    }

    @Override
    public boolean isEnableLocationApi() {
      return Boolean.parseBoolean(System.getenv(EXPERIMENTAL_LOCATION_API_ENV_VAR));
    }

    @Override
    public boolean isAutoTaggingDisabled() {
      return Boolean.parseBoolean(System.getenv("SPANNER_DISABLE_AUTO_TAGGING"))
          || Boolean.parseBoolean(System.getProperty("spanner.disable_auto_tagging"));
    }

    @Override
    public boolean isAutoTaggingEnabled() {
      return Boolean.parseBoolean(System.getenv("SPANNER_ENABLE_AUTO_TAGGING"))
          || Boolean.getBoolean("spanner.enable_auto_tagging");
    }

    @Override
    public String getMonitoringHost() {
      return System.getenv(SPANNER_MONITORING_HOST);
    }

    @Override
    public GoogleCredentials getDefaultSpannerOmniCredentials() {
      return getOAuthTokenFromFile(System.getenv(DEFAULT_SPANNER_OMNI_CREDENTIALS));
    }

    @Override
    public @Nullable String getUniverseDomain() {
      return System.getenv(GOOGLE_CLOUD_UNIVERSE_DOMAIN_ENV_VAR);
    }
  }

  /** Builder for {@link SpannerOptions} instances. */
  public static class Builder
      extends ServiceOptions.Builder<Spanner, SpannerOptions, SpannerOptions.Builder> {
    private static Builder prepareBuilder(Builder builder) {
      boolean hasClientCert = !Strings.isNullOrEmpty(builder.clientCertificate);
      boolean hasClientKey = !Strings.isNullOrEmpty(builder.clientCertificateKey);
      boolean hasCaCert = !Strings.isNullOrEmpty(builder.caCertificate);

      if (hasClientCert || hasClientKey || hasCaCert) {
        if (hasClientCert != hasClientKey) {
          throw new IllegalArgumentException(
              "Both clientCertificate and clientCertificateKey must be provided together");
        }
        try {
          SslContextBuilder sslContextBuilder = GrpcSslContexts.forClient();
          if (hasClientCert) {
            sslContextBuilder.keyManager(
                new DynamicKeyManager(
                    new File(builder.clientCertificate), new File(builder.clientCertificateKey)));
          }
          if (hasCaCert) {
            sslContextBuilder.trustManager(
                new DynamicTrustManager(new File(builder.caCertificate)));
          }
          builder.omniSslContext = sslContextBuilder.build();
        } catch (Exception e) {
          throw SpannerExceptionFactory.asSpannerException(e);
        }
      }
      if (builder.instanceType == InstanceType.OMNI) {
        builder.enableBuiltInMetrics = false;
        builder.setProjectId(SPANNER_OMNI_PROJECT_ID);
        builder.configureOmniHost();
        if (builder.sessionPoolOptions == null) {
          builder.sessionPoolOptions =
              SessionPoolOptions.newBuilder().setExperimentalHost().build();
        } else {
          builder.sessionPoolOptions =
              builder.sessionPoolOptions.toBuilder().setExperimentalHost().build();
        }
        if (builder.username != null && builder.secretBytes != null) {
          builder.setCredentials(
              new SpannerOmniCredentials(builder.username, builder.secretBytes, builder.host));
        } else if (builder.credentials == null) {
          GoogleCredentials defaultCreds = environment.getDefaultSpannerOmniCredentials();
          if (defaultCreds != null) {
            builder.setCredentials(defaultCreds);
          }
        }
        if (builder.credentials instanceof SpannerOmniCredentials) {
          ((SpannerOmniCredentials) builder.credentials)
              .initChannel(builder.usePlainText, builder.omniSslContext);
        }
      } else {
        if (builder.username != null || builder.secretBytes != null) {
          throw new IllegalStateException("login() can only be used with InstanceType.OMNI.");
        }
      }
      return builder;
    }

    static final int DEFAULT_PREFETCH_CHUNKS = 4;
    static final QueryOptions DEFAULT_QUERY_OPTIONS = QueryOptions.getDefaultInstance();
    static final DecodeMode DEFAULT_DECODE_MODE = DecodeMode.DIRECT;
    static final RetrySettings DEFAULT_ADMIN_REQUESTS_LIMIT_EXCEEDED_RETRY_SETTINGS =
        RetrySettings.newBuilder()
            .setInitialRetryDelayDuration(Duration.ofSeconds(5L))
            .setRetryDelayMultiplier(2.0)
            .setMaxRetryDelayDuration(Duration.ofSeconds(60L))
            .setMaxAttempts(10)
            .build();
    private final ImmutableSet<String> allowedClientLibTokens =
        ImmutableSet.of(
            ServiceOptions.getGoogApiClientLibName(),
            createCustomClientLibToken(JDBC_API_CLIENT_LIB_TOKEN),
            createCustomClientLibToken(HIBERNATE_API_CLIENT_LIB_TOKEN),
            createCustomClientLibToken(LIQUIBASE_API_CLIENT_LIB_TOKEN),
            createCustomClientLibToken(PG_ADAPTER_CLIENT_LIB_TOKEN));
    private TransportChannelProvider channelProvider;
    private ChannelEndpointCacheFactory channelEndpointCacheFactory;

    @SuppressWarnings("rawtypes")
    private ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> channelConfigurator;

    private GrpcInterceptorProvider interceptorProvider;

    private Integer numChannels;
    private boolean numChannelsExplicitlySet = false;

    private String transportChannelExecutorThreadNameFormat = "Cloud-Spanner-TransportChannel-%d";

    private int prefetchChunks = DEFAULT_PREFETCH_CHUNKS;
    private DecodeMode decodeMode = DEFAULT_DECODE_MODE;
    private SessionPoolOptions sessionPoolOptions;
    private String databaseRole;
    private ImmutableMap<String, String> sessionLabels;
    private SpannerStubSettings.Builder spannerStubSettingsBuilder =
        SpannerStubSettings.newBuilder();
    private InstanceAdminStubSettings.Builder instanceAdminStubSettingsBuilder =
        InstanceAdminStubSettings.newBuilder();
    private DatabaseAdminStubSettings.Builder databaseAdminStubSettingsBuilder =
        DatabaseAdminStubSettings.newBuilder();
    private Duration partitionedDmlTimeout = Duration.ofHours(2L);
    private boolean grpcGcpExtensionEnabled = true;
    private GcpManagedChannelOptions grpcGcpOptions;
    private Boolean dynamicChannelPoolEnabled;
    private GcpChannelPoolOptions gcpChannelPoolOptions;
    private RetrySettings retryAdministrativeRequestsSettings =
        DEFAULT_ADMIN_REQUESTS_LIMIT_EXCEEDED_RETRY_SETTINGS;
    private boolean autoThrottleAdministrativeRequests = false;
    private boolean trackTransactionStarter = false;
    private String username;
    private SecretBytes secretBytes;
    private Map<DatabaseId, QueryOptions> defaultQueryOptions = new HashMap<>();
    private boolean enableGrpcGcpOtelMetrics =
        SpannerOptions.environment.isEnableGrpcGcpOtelMetrics();
    private Duration grpcKeepAliveTime = Duration.ofSeconds(120);
    private Duration grpcKeepAliveTimeout = Duration.ofSeconds(20);
    private CallCredentialsProvider callCredentialsProvider;
    private CallContextConfigurator callContextConfigurator;
    private CloseableExecutorProvider asyncExecutorProvider;
    private String compressorName;
    private String emulatorHost = System.getenv("SPANNER_EMULATOR_HOST");
    private boolean leaderAwareRoutingEnabled = true;
    private boolean localReadYourWritesEnabled = false;
    private boolean enableDirectAccess = SpannerOptions.environment.isEnableDirectAccess();
    private boolean enableGcpFallback = SpannerOptions.environment.isEnableGcpFallback();
    private boolean enableGcpFallbackRecovery =
        SpannerOptions.environment.isEnableGcpFallbackRecovery();
    private DirectedReadOptions directedReadOptions;
    private boolean useVirtualThreads = false;
    private OpenTelemetry openTelemetry;
    private boolean enableApiTracing = SpannerOptions.environment.isEnableApiTracing();
    private boolean enableExtendedTracing = SpannerOptions.environment.isEnableExtendedTracing();
    private boolean enableEndToEndTracing = SpannerOptions.environment.isEnableEndToEndTracing();
    private boolean enableBuiltInTracing = SpannerOptions.environment.isEnableBuiltInTracing();
    @Nullable private Double builtInTracingSamplingRate;
    private boolean enableBuiltInMetrics = SpannerOptions.environment.isEnableBuiltInMetrics();
    private MetricsProvider metricsProvider = DefaultMetricsProvider.INSTANCE;
    private boolean enableLocationApi = SpannerOptions.environment.isEnableLocationApi();
    private String monitoringHost = SpannerOptions.environment.getMonitoringHost();
    private String clientCertificate = null;
    private String clientCertificateKey = null;
    private String caCertificate = null;
    private SslContext omniSslContext = null;
    private boolean usePlainText = false;
    private TransactionOptions defaultTransactionOptions = TransactionOptions.getDefaultInstance();
    private RequestOptions.ClientContext clientContext;
    private InstanceType instanceType = InstanceType.CLOUD;
    private String host = null;
    private boolean autoTaggingEnabled = false;
    private List<String> autoTaggingPackages = Collections.emptyList();
    private int autoTaggingTracerLimit = 50;

    private static String createCustomClientLibToken(String token) {
      return token + " " + ServiceOptions.getGoogApiClientLibName();
    }

    protected Builder() {
      // Manually set retry and polling settings that work.
      RetrySettings baseRetrySettings =
          RetrySettings.newBuilder()
              .setInitialRpcTimeoutDuration(Duration.ofSeconds(60L))
              .setMaxRpcTimeoutDuration(Duration.ofSeconds(600L))
              .setMaxRetryDelayDuration(Duration.ofSeconds(45L))
              .setRetryDelayMultiplier(1.5)
              .setRpcTimeoutMultiplier(1.5)
              .setTotalTimeoutDuration(Duration.ofHours(48L))
              .build();

      // The polling setting with a short initial delay as we expect
      // it to return soon.
      OperationTimedPollAlgorithm shortInitialPollingDelayAlgorithm =
          OperationTimedPollAlgorithm.create(
              baseRetrySettings.toBuilder()
                  .setInitialRetryDelayDuration(Duration.ofSeconds(1L))
                  .build());
      databaseAdminStubSettingsBuilder
          .createDatabaseOperationSettings()
          .setPollingAlgorithm(shortInitialPollingDelayAlgorithm);

      // The polling setting with a long initial delay as we expect
      // the operation to take a bit long time to return.
      OperationTimedPollAlgorithm longInitialPollingDelayAlgorithm =
          OperationTimedPollAlgorithm.create(
              baseRetrySettings.toBuilder()
                  .setInitialRetryDelayDuration(Duration.ofSeconds(20L))
                  .build());
      databaseAdminStubSettingsBuilder
          .createBackupOperationSettings()
          .setPollingAlgorithm(longInitialPollingDelayAlgorithm);
      databaseAdminStubSettingsBuilder
          .restoreDatabaseOperationSettings()
          .setPollingAlgorithm(longInitialPollingDelayAlgorithm);

      // updateDatabaseDdl requires a separate setting because
      // it has no existing overrides on RPC timeouts for LRO polling.
      databaseAdminStubSettingsBuilder
          .updateDatabaseDdlOperationSettings()
          .setPollingAlgorithm(
              OperationTimedPollAlgorithm.create(
                  RetrySettings.newBuilder()
                      .setInitialRetryDelayDuration(Duration.ofMillis(1000L))
                      .setRetryDelayMultiplier(1.5)
                      .setMaxRetryDelayDuration(Duration.ofMillis(45000L))
                      .setInitialRpcTimeoutDuration(Duration.ZERO)
                      .setRpcTimeoutMultiplier(1.0)
                      .setMaxRpcTimeoutDuration(Duration.ZERO)
                      .setTotalTimeoutDuration(Duration.ofHours(48L))
                      .build()));
    }

    Builder(SpannerOptions options) {
      super(options);
      // Restore only an explicitly configured host (not a materialized default host), so
      // subsequent setUniverseDomain() calls recompute the default host via getDefaultHost().
      // Fallback preserves a custom host on options deserialized from older versions where
      // configuredHost was not present.
      this.host =
          options.configuredHost != null
              ? options.configuredHost
              : (options.instanceType == InstanceType.OMNI
                      || (options.emulatorHost == null
                          && !Objects.equals(options.getHost(), options.getDefaultHost()))
                  ? options.getHost()
                  : null);
      super.setHost(this.host);
      this.emulatorHost = options.emulatorHost;
      this.numChannels = options.numChannels;
      this.transportChannelExecutorThreadNameFormat =
          options.transportChannelExecutorThreadNameFormat;
      this.sessionPoolOptions = options.sessionPoolOptions;
      this.prefetchChunks = options.prefetchChunks;
      this.decodeMode = options.decodeMode;
      this.databaseRole = options.databaseRole;
      this.sessionLabels = options.sessionLabels;
      this.spannerStubSettingsBuilder = options.spannerStubSettings.toBuilder();
      this.instanceAdminStubSettingsBuilder = options.instanceAdminStubSettings.toBuilder();
      this.databaseAdminStubSettingsBuilder = options.databaseAdminStubSettings.toBuilder();
      this.partitionedDmlTimeout = options.partitionedDmlTimeout;
      this.grpcGcpExtensionEnabled = options.grpcGcpExtensionEnabled;
      this.grpcGcpOptions = options.grpcGcpOptions;
      this.dynamicChannelPoolEnabled = options.dynamicChannelPoolEnabled;
      this.gcpChannelPoolOptions = options.gcpChannelPoolOptions;
      this.autoThrottleAdministrativeRequests = options.autoThrottleAdministrativeRequests;
      this.retryAdministrativeRequestsSettings = options.retryAdministrativeRequestsSettings;
      this.trackTransactionStarter = options.trackTransactionStarter;
      this.enableGrpcGcpOtelMetrics = options.enableGrpcGcpOtelMetrics;
      this.defaultQueryOptions = options.defaultQueryOptions;
      this.callCredentialsProvider = options.callCredentialsProvider;
      this.callContextConfigurator = options.callContextConfigurator;
      this.grpcKeepAliveTime = options.grpcKeepAliveTime;
      this.grpcKeepAliveTimeout = options.grpcKeepAliveTimeout;
      this.asyncExecutorProvider = options.asyncExecutorProvider;
      this.compressorName = options.compressorName;
      this.channelProvider = options.channelProvider;
      this.channelEndpointCacheFactory = options.channelEndpointCacheFactory;
      this.channelConfigurator =
          options.channelConfigurator instanceof PlainTextChannelConfigurator
              ? ((PlainTextChannelConfigurator) options.channelConfigurator).getUserConfigurator()
              : options.channelConfigurator;
      this.interceptorProvider = options.interceptorProvider;
      this.enableDirectAccess = options.enableDirectAccess;
      this.enableGcpFallback = options.enableGcpFallback;
      this.enableGcpFallbackRecovery = options.enableGcpFallbackRecovery;
      this.directedReadOptions = options.directedReadOptions;
      this.useVirtualThreads = options.useVirtualThreads;
      this.enableApiTracing = options.enableApiTracing;
      this.enableExtendedTracing = options.enableExtendedTracing;
      this.enableBuiltInMetrics = options.rawEnableBuiltInMetrics;
      this.metricsProvider = options.metricsProvider;
      this.enableLocationApi = options.enableLocationApi;
      this.localReadYourWritesEnabled = options.localReadYourWritesEnabled;
      this.enableEndToEndTracing = options.enableEndToEndTracing;
      this.enableBuiltInTracing = options.enableBuiltInTracing;
      this.builtInTracingSamplingRate = options.builtInTracingSamplingRate;
      this.monitoringHost = options.monitoringHost;
      this.defaultTransactionOptions = options.defaultTransactionOptions;
      this.clientContext = options.clientContext;
      this.autoTaggingEnabled = options.autoTaggingEnabled;
      this.autoTaggingPackages = options.autoTaggingPackages;
      this.autoTaggingTracerLimit = options.autoTaggingTracerLimit;
      this.clientCertificate = options.clientCertificate;
      this.clientCertificateKey = options.clientCertificateKey;
      this.caCertificate = options.caCertificate;
      this.instanceType = options.instanceType;
      this.usePlainText = options.usePlainText;
    }

    @Override
    public Builder setTransportOptions(TransportOptions transportOptions) {
      if (!(transportOptions instanceof GrpcTransportOptions)) {
        throw new IllegalArgumentException(
            "Only grpc transport is allowed for " + API_SHORT_NAME + ".");
      }
      return super.setTransportOptions(transportOptions);
    }

    @Override
    protected Set<String> getAllowedClientLibTokens() {
      return allowedClientLibTokens;
    }

    @InternalApi
    @Override
    public SpannerOptions.Builder setClientLibToken(String clientLibToken) {
      return super.setClientLibToken(
          clientLibToken + " " + ServiceOptions.getGoogApiClientLibName());
    }

    /**
     * Sets the {@code ChannelProvider}. {@link GapicSpannerRpc} would create a default one if none
     * is provided.
     *
     * <p>Setting a custom {@link TransportChannelProvider} also overrides any other settings that
     * affect the default channel provider. These must be set manually on the custom {@link
     * TransportChannelProvider} instead of on {@link SpannerOptions}. The settings of {@link
     * SpannerOptions} that have no effect if you set a custom {@link TransportChannelProvider} are:
     *
     * <ol>
     *   <li>{@link #setChannelConfigurator(ApiFunction)}
     *   <li>{@link #setHost(String)}
     *   <li>{@link #setNumChannels(int)}
     *   <li>{@link #setInterceptorProvider(GrpcInterceptorProvider)}
     *   <li>{@link #setHeaderProvider(com.google.api.gax.rpc.HeaderProvider)}
     * </ol>
     */
    public Builder setChannelProvider(TransportChannelProvider channelProvider) {
      this.channelProvider = channelProvider;
      return this;
    }

    @InternalApi
    public Builder setChannelEndpointCacheFactory(
        ChannelEndpointCacheFactory channelEndpointCacheFactory) {
      this.channelEndpointCacheFactory = channelEndpointCacheFactory;
      return this;
    }

    /**
     * Sets an {@link ApiFunction} that will be used to configure the transport channel. This will
     * only be used if no custom {@link TransportChannelProvider} has been set.
     */
    public Builder setChannelConfigurator(
        @SuppressWarnings("rawtypes")
            ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> channelConfigurator) {
      this.channelConfigurator = channelConfigurator;
      return this;
    }

    /**
     * Sets the {@code GrpcInterceptorProvider}. {@link GapicSpannerRpc} would create a default one
     * if none is provided.
     */
    public Builder setInterceptorProvider(GrpcInterceptorProvider interceptorProvider) {
      this.interceptorProvider = interceptorProvider;
      return this;
    }

    /**
     * Sets the number of gRPC channels to use. By default 4 channels are created per {@link
     * SpannerOptions}.
     */
    public Builder setNumChannels(int numChannels) {
      this.numChannels = numChannels;
      this.numChannelsExplicitlySet = true;
      return this;
    }

    /** Sets the name format for transport channel threads that should be used by this instance. */
    Builder setTransportChannelExecutorThreadNameFormat(
        String transportChannelExecutorThreadNameFormat) {
      this.transportChannelExecutorThreadNameFormat = transportChannelExecutorThreadNameFormat;
      return this;
    }

    /**
     * Sets the options for managing the session pool. If not specified then the default {@code
     * SessionPoolOptions} is used.
     */
    public Builder setSessionPoolOption(SessionPoolOptions sessionPoolOptions) {
      this.sessionPoolOptions = sessionPoolOptions;
      return this;
    }

    /**
     * Sets the database role that should be used for connections that are created by this instance.
     * The database role that is used determines the access permissions that a connection has. This
     * can for example be used to create connections that are only permitted to access certain
     * tables.
     */
    public Builder setDatabaseRole(String databaseRole) {
      this.databaseRole = databaseRole;
      return this;
    }

    /**
     * Sets the labels to add to all Sessions created in this client.
     *
     * @param sessionLabels Map from label key to label value. Label key and value cannot be null.
     *     For more information on valid syntax see <a
     *     href="https://cloud.google.com/spanner/docs/reference/rpc/google.spanner.v1#google.spanner.v1.Session">
     *     api docs </a>.
     */
    public Builder setSessionLabels(Map<String, String> sessionLabels) {
      Preconditions.checkNotNull(sessionLabels, "Session labels map cannot be null");
      for (String value : sessionLabels.values()) {
        Preconditions.checkNotNull(value, "Null values are not allowed in the labels map.");
      }
      this.sessionLabels = ImmutableMap.copyOf(sessionLabels);
      return this;
    }

    /**
     * {@link SpannerOptions.Builder} does not support global retry settings, as it creates three
     * different gRPC clients: {@link Spanner}, {@link DatabaseAdminClient} and {@link
     * InstanceAdminClient}. Instead of calling this method, you should set specific {@link
     * RetrySettings} for each of the underlying gRPC clients by calling respectively {@link
     * #getSpannerStubSettingsBuilder()}, {@link #getDatabaseAdminStubSettingsBuilder()} or {@link
     * #getInstanceAdminStubSettingsBuilder()}.
     */
    @Override
    public Builder setRetrySettings(RetrySettings retrySettings) {
      throw new UnsupportedOperationException(
          "SpannerOptions does not support setting global retry settings. Call"
              + " spannerStubSettingsBuilder().<method-name>Settings().setRetrySettings(RetrySettings)"
              + " instead.");
    }

    /**
     * Returns the {@link SpannerStubSettings.Builder} that will be used to build the {@link
     * SpannerRpc}. Use this to set custom {@link RetrySettings} for individual gRPC methods.
     *
     * <p>The library will automatically use the defaults defined in {@link SpannerStubSettings} if
     * no custom settings are set. The defaults are the same as the defaults that are used by {@link
     * SpannerSettings}, and are generated from the file <a
     * href="https://github.com/googleapis/googleapis/blob/master/google/spanner/v1/spanner_gapic.yaml">spanner_gapic.yaml</a>.
     * Retries are configured for idempotent methods but not for non-idempotent methods.
     *
     * <p>For streaming queries and reads, configure {@code executeStreamingSqlSettings()} and
     * {@code streamingReadSettings()}, respectively. Set {@code maxAttempts=1} to disable streaming
     * retries; an empty set of retryable codes does not disable retries for intrinsically retryable
     * errors. Defaults allow unlimited streaming resumes. When customizing retry settings, set the
     * total timeout explicitly: calling {@code toBuilder()} on the stub's retry settings copies
     * GAPIC's generated one-hour {@code totalTimeout}; set it to zero explicitly for unlimited
     * resumes. Limits apply to consecutive failures and reset when the stream makes progress by
     * returning a new resume token.
     *
     * <p>You can set the same {@link RetrySettings} for all unary methods by calling this:
     *
     * <pre><code>
     * builder
     *     .getSpannerStubSettingsBuilder()
     *     .applyToAllUnaryMethods(
     *         new ApiFunction&lt;UnaryCallSettings.Builder&lt;?, ?&gt;, Void&gt;() {
     *           public Void apply(Builder&lt;?, ?&gt; input) {
     *             input.setRetrySettings(retrySettings);
     *             return null;
     *           }
     *         });
     * </code></pre>
     */
    public SpannerStubSettings.Builder getSpannerStubSettingsBuilder() {
      return spannerStubSettingsBuilder;
    }

    /**
     * Returns the {@link InstanceAdminStubSettings.Builder} that will be used to build the {@link
     * SpannerRpc}. Use this to set custom {@link RetrySettings} for individual gRPC methods.
     *
     * <p>The library will automatically use the defaults defined in {@link
     * InstanceAdminStubSettings} if no custom settings are set. The defaults are the same as the
     * defaults that are used by {@link InstanceAdminSettings}, and are generated from the file <a
     * href="https://github.com/googleapis/googleapis/blob/master/google/spanner/admin/instance/v1/spanner_admin_instance_gapic.yaml">spanner_admin_instance_gapic.yaml</a>.
     * Retries are configured for idempotent methods but not for non-idempotent methods.
     *
     * <p>You can set the same {@link RetrySettings} for all unary methods by calling this:
     *
     * <pre><code>
     * builder
     *     .getInstanceAdminStubSettingsBuilder()
     *     .applyToAllUnaryMethods(
     *         new ApiFunction&lt;UnaryCallSettings.Builder&lt;?, ?&gt;, Void&gt;() {
     *           public Void apply(Builder&lt;?, ?&gt; input) {
     *             input.setRetrySettings(retrySettings);
     *             return null;
     *           }
     *         });
     * </code></pre>
     */
    public InstanceAdminStubSettings.Builder getInstanceAdminStubSettingsBuilder() {
      return instanceAdminStubSettingsBuilder;
    }

    /**
     * Returns the {@link DatabaseAdminStubSettings.Builder} that will be used to build the {@link
     * SpannerRpc}. Use this to set custom {@link RetrySettings} for individual gRPC methods.
     *
     * <p>The library will automatically use the defaults defined in {@link
     * DatabaseAdminStubSettings} if no custom settings are set. The defaults are the same as the
     * defaults that are used by {@link DatabaseAdminSettings}, and are generated from the file <a
     * href="https://github.com/googleapis/googleapis/blob/master/google/spanner/admin/database/v1/spanner_admin_database_gapic.yaml">spanner_admin_database_gapic.yaml</a>.
     * Retries are configured for idempotent methods but not for non-idempotent methods.
     *
     * <p>You can set the same {@link RetrySettings} for all unary methods by calling this:
     *
     * <pre><code>
     * builder
     *     .getDatabaseAdminStubSettingsBuilder()
     *     .applyToAllUnaryMethods(
     *         new ApiFunction&lt;UnaryCallSettings.Builder&lt;?, ?&gt;, Void&gt;() {
     *           public Void apply(Builder&lt;?, ?&gt; input) {
     *             input.setRetrySettings(retrySettings);
     *             return null;
     *           }
     *         });
     * </code></pre>
     */
    public DatabaseAdminStubSettings.Builder getDatabaseAdminStubSettingsBuilder() {
      return databaseAdminStubSettingsBuilder;
    }

    /** This method is obsolete. Use {@link #setPartitionedDmlTimeoutDuration(Duration)} instead. */
    @ObsoleteApi("Use setPartitionedDmlTimeoutDuration(Duration) instead")
    public Builder setPartitionedDmlTimeout(org.threeten.bp.Duration timeout) {
      return setPartitionedDmlTimeoutDuration(toJavaTimeDuration(timeout));
    }

    /**
     * Sets a timeout specifically for Partitioned DML statements executed through {@link
     * DatabaseClient#executePartitionedUpdate(Statement, UpdateOption...)}. The default is 2 hours.
     */
    public Builder setPartitionedDmlTimeoutDuration(Duration timeout) {
      this.partitionedDmlTimeout = timeout;
      return this;
    }

    /**
     * Sets the keep-alive time for gRPC connections. The default is 120 seconds. Note that the
     * client-side keepalive time is clamped to a minimum of 10 seconds by gRPC.
     */
    public Builder setGrpcKeepAliveTime(Duration grpcKeepAliveTime) {
      Preconditions.checkNotNull(grpcKeepAliveTime, "grpcKeepAliveTime cannot be null");
      Preconditions.checkArgument(
          !grpcKeepAliveTime.isNegative() && !grpcKeepAliveTime.isZero(),
          "grpcKeepAliveTime must be positive");
      this.grpcKeepAliveTime = grpcKeepAliveTime;
      return this;
    }

    /**
     * Sets the keep-alive timeout for gRPC connections. The default is 20 seconds. Note that the
     * client-side keepalive timeout is clamped to a minimum of 20 milliseconds by gRPC.
     */
    public Builder setGrpcKeepAliveTimeout(Duration grpcKeepAliveTimeout) {
      Preconditions.checkNotNull(grpcKeepAliveTimeout, "grpcKeepAliveTimeout cannot be null");
      Preconditions.checkArgument(
          !grpcKeepAliveTimeout.isNegative() && !grpcKeepAliveTimeout.isZero(),
          "grpcKeepAliveTimeout must be positive");
      this.grpcKeepAliveTimeout = grpcKeepAliveTimeout;
      return this;
    }

    /**
     * Instructs the client library to automatically throttle the number of administrative requests
     * if the rate of administrative requests generated by this {@link Spanner} instance will exceed
     * the administrative limits Cloud Spanner. The default behavior is to not throttle any
     * requests. If the limit is exceeded, Cloud Spanner will return a RESOURCE_EXHAUSTED error.
     * More information on the administrative limits can be found here:
     * https://cloud.google.com/spanner/quotas#administrative_limits. Setting this option is not a
     * guarantee that the rate will never be exceeded, as this option will only throttle requests
     * coming from this client. Additional requests from other clients could still cause the limit
     * to be exceeded.
     */
    public Builder setAutoThrottleAdministrativeRequests() {
      this.autoThrottleAdministrativeRequests = true;
      return this;
    }

    /**
     * Disables automatic retries of administrative requests that fail if the <a
     * href="https://cloud.google.com/spanner/quotas#administrative_limits">https://cloud.google.com/spanner/quotas#administrative_limits</a>
     * have been exceeded. You should disable these retries if you intend to handle these errors in
     * your application.
     */
    public Builder disableAdministrativeRequestRetries() {
      this.retryAdministrativeRequestsSettings =
          this.retryAdministrativeRequestsSettings.toBuilder().setMaxAttempts(1).build();
      return this;
    }

    /**
     * Sets the retry settings for retrying administrative requests when the quote of administrative
     * requests per minute has been exceeded.
     */
    Builder setRetryAdministrativeRequestsSettings(
        RetrySettings retryAdministrativeRequestsSettings) {
      this.retryAdministrativeRequestsSettings =
          Preconditions.checkNotNull(retryAdministrativeRequestsSettings);
      return this;
    }

    /**
     * Instructs the client library to track the first request of each read/write transaction. This
     * statement will include a BeginTransaction option and will return a transaction id as part of
     * its result. All other statements in the same transaction must wait for this first statement
     * to finish before they can proceed. By setting this option the client library will throw a
     * {@link SpannerException} with {@link ErrorCode#DEADLINE_EXCEEDED} for any subsequent
     * statement that has waited for at least 60 seconds for the first statement to return a
     * transaction id, including the stacktrace of the initial statement that should have returned a
     * transaction id.
     */
    public Builder setTrackTransactionStarter() {
      this.trackTransactionStarter = true;
      return this;
    }

    /**
     * Sets the default {@link QueryOptions} that will be used for all queries on the specified
     * database. Query options can also be specified on a per-query basis and as environment
     * variables. The precedence of these settings are:
     *
     * <ol>
     *   <li>Query options for a specific query
     *   <li>Environment variables
     *   <li>These default query options
     * </ol>
     *
     * Each {@link QueryOption} value that is used for a query is determined individually based on
     * the above precedence. If for example a value for {@link QueryOptions#getOptimizerVersion()}
     * is specified in an environment variable and a value for {@link
     * QueryOptions#getOptimizerStatisticsPackage()} is specified for a specific query, both values
     * will be used for the specific query. Environment variables are only read during the
     * initialization of a {@link SpannerOptions} instance. Changing an environment variable after
     * initializing a {@link SpannerOptions} instance will not have any effect on that instance.
     */
    public Builder setDefaultQueryOptions(DatabaseId database, QueryOptions defaultQueryOptions) {
      this.defaultQueryOptions.put(database, defaultQueryOptions);
      return this;
    }

    /** Gets the {@link QueryOptions} specified in the {@link SpannerEnvironment}. */
    QueryOptions getEnvironmentQueryOptions() {
      return QueryOptions.newBuilder()
          .setOptimizerVersion(environment.getOptimizerVersion())
          .setOptimizerStatisticsPackage(environment.getOptimizerStatisticsPackage())
          .build();
    }

    /**
     * Sets a {@link CallCredentialsProvider} that can deliver {@link CallCredentials} to use on a
     * per-gRPC basis.
     *
     * <p>Per-call credentials configured here are automatically cleared regardless of builder call
     * order when {@link #usePlainText()} or emulator mode ({@link #setEmulatorHost(String)} or
     * {@code SPANNER_EMULATOR_HOST}) is active to avoid transmitting credentials in cleartext.
     * Callers that intentionally pair plaintext transport with per-call credentials (for example,
     * against a local TLS-terminating proxy) can configure {@link
     * #setChannelConfigurator(ApiFunction)} with {@code ManagedChannelBuilder::usePlaintext}
     * directly.
     */
    public Builder setCallCredentialsProvider(CallCredentialsProvider callCredentialsProvider) {
      this.callCredentialsProvider = callCredentialsProvider;
      return this;
    }

    /**
     * Configures a client-level {@link CallContextConfigurator} to apply custom gRPC options,
     * timeouts, or credentials to RPCs executed by this Spanner client.
     *
     * <p>By default, Spanner clients allow customizing call options on individual requests using
     * gRPC's thread-local {@link io.grpc.Context} with {@link #CALL_CONTEXT_CONFIGURATOR_KEY}.
     * While useful for fine-grained per-RPC overrides, managing thread-local context can be
     * cumbersome or error-prone in asynchronous, reactive, or multi-threaded pipelines where
     * operations jump across threads. Setting a {@link CallContextConfigurator} here applies
     * client-wide across all requests executed by this client instance without requiring
     * thread-local context propagation.
     *
     * <p>This configurator applies to all RPCs executed by {@link DatabaseClient}, {@link Spanner},
     * {@link DatabaseAdminClient}, and {@link InstanceAdminClient} instances obtained from this
     * client library. Note that raw GAPIC generated clients (such as {@link
     * Spanner#createDatabaseAdminClient()} and {@link Spanner#createInstanceAdminClient()}) bypass
     * this configurator and should be configured via {@link #setDatabaseAdminStubSettings} and
     * {@link #setInstanceAdminStubSettings}.
     *
     * <p>Implementations of {@link CallContextConfigurator} configured at the client level must be
     * thread-safe as they are shared across all concurrent operations executed by this client.
     *
     * <p>If both a client-level configurator and a thread-local configurator (via {@link
     * #CALL_CONTEXT_CONFIGURATOR_KEY}) are present when an RPC is executed:
     *
     * <ol>
     *   <li>The client-level configurator is evaluated first to establish the baseline call
     *       context.
     *   <li>The thread-local configurator is evaluated next using that baseline context.
     *   <li>Any options returned by the thread-local configurator are merged on top of the
     *       client-level options, allowing per-call configurations to override or extend
     *       client-level defaults.
     * </ol>
     *
     * <p>Example: Configure a client-level stream wait timeout of 30 seconds for streaming SQL
     * queries to detect stalled streams faster:
     *
     * <pre>{@code
     * SpannerOptions options =
     *     SpannerOptions.newBuilder()
     *         .setProjectId("my-project")
     *         .setCallContextConfigurator(
     *             new CallContextConfigurator() {
     *               @Override
     *               public <ReqT, RespT> ApiCallContext configure(
     *                   ApiCallContext context, ReqT request, MethodDescriptor<ReqT, RespT> method) {
     *                 if (method == SpannerGrpc.getExecuteStreamingSqlMethod()) {
     *                   return context.withStreamWaitTimeoutDuration(Duration.ofSeconds(30));
     *                 }
     *                 return null;
     *               }
     *             })
     *         .build();
     * }</pre>
     *
     * <p>You can also use {@link SpannerCallContextTimeoutConfigurator} if you only need to adjust
     * standard timeouts across RPC types:
     *
     * <pre>{@code
     * SpannerOptions options =
     *     SpannerOptions.newBuilder()
     *         .setProjectId("my-project")
     *         .setCallContextConfigurator(
     *             SpannerCallContextTimeoutConfigurator.create()
     *                 .withExecuteQueryTimeoutDuration(Duration.ofSeconds(30)))
     *         .build();
     * }</pre>
     *
     * @param callContextConfigurator the configurator to apply to all RPCs, or {@code null} to
     *     clear
     * @return this {@link Builder} instance
     */
    public Builder setCallContextConfigurator(
        @Nullable CallContextConfigurator callContextConfigurator) {
      this.callContextConfigurator = callContextConfigurator;
      return this;
    }

    /**
     * Sets the compression to use for all gRPC calls. The compressor must be a valid name known in
     * the {@link CompressorRegistry}. This will enable compression both from the client to the
     * server and from the server to the client.
     *
     * <p>Supported values are:
     *
     * <ul>
     *   <li>gzip: Enable gzip compression
     *   <li>identity: Disable compression
     *   <li><code>null</code>: Use default compression
     * </ul>
     */
    @ExperimentalApi("https://github.com/grpc/grpc-java/issues/1704")
    public Builder setCompressorName(@Nullable String compressorName) {
      Preconditions.checkArgument(
          compressorName == null
              || CompressorRegistry.getDefaultInstance().lookupCompressor(compressorName) != null,
          String.format("%s is not a known compressor", compressorName));
      this.compressorName = compressorName;
      return this;
    }

    /**
     * Sets the {@link ExecutorProvider} to use for high-level async calls that need an executor,
     * such as fetching results for an {@link AsyncResultSet}.
     *
     * <p>Async methods will use a sensible default if no custom {@link ExecutorProvider} has been
     * set. The default {@link ExecutorProvider} uses a cached thread pool containing a maximum of 8
     * threads. The pool is lazily initialized and will not create any threads if the user
     * application does not use any async methods. It will also scale down the thread usage if the
     * async load allows for that.
     *
     * <p>Call {@link SpannerOptions#createAsyncExecutorProvider(int, long, TimeUnit)} to create a
     * provider with a custom pool size or call {@link
     * FixedCloseableExecutorProvider#create(ScheduledExecutorService)} to create a {@link
     * CloseableExecutorProvider} from a standard Java {@link ScheduledExecutorService}.
     */
    public Builder setAsyncExecutorProvider(CloseableExecutorProvider provider) {
      this.asyncExecutorProvider = provider;
      return this;
    }

    /**
     * Sets the {@link DirectedReadOption} that specify which replicas or regions should be used for
     * non-transactional reads or queries.
     *
     * <p>DirectedReadOptions set at the request level will take precedence over the options set
     * using this method.
     *
     * <p>An example below of how {@link DirectedReadOptions} can be constructed by including a
     * replica.
     *
     * <pre><code>
     * DirectedReadOptions.newBuilder()
     *           .setIncludeReplicas(
     *               IncludeReplicas.newBuilder()
     *                   .addReplicaSelections(
     *                       ReplicaSelection.newBuilder().setLocation("us-east1").build()))
     *           .build();
     *           }
     * </code></pre>
     */
    public Builder setDirectedReadOptions(DirectedReadOptions directedReadOptions) {
      this.directedReadOptions =
          Preconditions.checkNotNull(directedReadOptions, "DirectedReadOptions cannot be null");
      return this;
    }

    /**
     * Specifying this will allow the client to prefetch up to {@code prefetchChunks} {@code
     * PartialResultSet} chunks for each read and query. The data size of each chunk depends on the
     * server implementation but a good rule of thumb is that each chunk will be up to 1 MiB. Larger
     * values reduce the likelihood of blocking while consuming results at the cost of greater
     * memory consumption. {@code prefetchChunks} should be greater than 0. To get good performance
     * choose a value that is large enough to allow buffering of chunks for an entire row. Apart
     * from the buffered chunks, there can be at most one more row buffered in the client. This can
     * be overridden on a per read/query basis by {@link Options#prefetchChunks()}. If unspecified,
     * we will use a default value (currently 4).
     */
    public Builder setPrefetchChunks(int prefetchChunks) {
      this.prefetchChunks = prefetchChunks;
      return this;
    }

    /**
     * Specifies how values that are returned from a query should be decoded and converted from
     * protobuf values into plain Java objects.
     */
    public Builder setDecodeMode(DecodeMode decodeMode) {
      this.decodeMode = decodeMode;
      return this;
    }

    private void configureOmniHost() {
      if (this.instanceType == InstanceType.OMNI
          && !Strings.isNullOrEmpty(this.host)
          && this.usePlainText) {
        Preconditions.checkArgument(
            !this.host.startsWith("https:"),
            "Please remove the 'https:' protocol prefix from the host string when using plain text"
                + " communication");
        if (!this.host.startsWith("http")) {
          this.host = "http://" + this.host;
        }
      }
    }

    @Override
    public Builder setHost(String host) {
      this.host = host;
      configureOmniHost();
      super.setHost(this.host);
      // Setting a host should override any SPANNER_EMULATOR_HOST setting.
      setEmulatorHost(null);
      return this;
    }

    /**
     * @deprecated Use {@link #setType(InstanceType)} instead.
     */
    @Deprecated
    @ObsoleteApi("Use setHost(String).setType(InstanceType.OMNI) instead")
    @ExperimentalApi("https://github.com/googleapis/java-spanner/pull/3676")
    public Builder setExperimentalHost(String host) {
      if (!Strings.isNullOrEmpty(host)) {
        setType(InstanceType.OMNI);
      }
      setHost(host);
      return this;
    }

    /**
     * Specifies the type of Spanner instance to connect to (CLOUD or OMNI). Setting it to OMNI is
     * mandatory when connecting to a Spanner Omni instance.
     */
    public Builder setType(InstanceType instanceType) {
      this.instanceType = instanceType;
      return this;
    }

    /**
     * Authenticates to Spanner Omni using the provided username and password, and configures the
     * resulting token for use in subsequent Spanner API calls.
     *
     * <p>Note: The provided {@code password} array will be cleared (zeroed out) by this method for
     * security purposes.
     *
     * @param username The username for login.
     * @param password The password for login.
     * @return this builder
     */
    public Builder login(String username, char[] password) {
      Preconditions.checkArgument(
          username != null && !username.isEmpty(), "username cannot be null or empty");
      Preconditions.checkArgument(
          password != null && password.length > 0, "password cannot be null or empty");

      this.username = username;
      this.secretBytes = SpannerOmniCredentials.convertToSecretBytes(password);
      return this;
    }

    /** Enables gRPC-GCP extension with the default settings. This option is enabled by default. */
    public Builder enableGrpcGcpExtension() {
      return this.enableGrpcGcpExtension(null);
    }

    /**
     * Enables gRPC-GCP extension and uses provided options for configuration. The metric registry
     * and default Spanner metric labels will be added automatically.
     */
    public Builder enableGrpcGcpExtension(GcpManagedChannelOptions options) {
      this.grpcGcpExtensionEnabled = true;
      this.grpcGcpOptions = options;
      return this;
    }

    /** Disables gRPC-GCP extension and uses GAX channel pool instead. */
    public Builder disableGrpcGcpExtension() {
      this.grpcGcpExtensionEnabled = false;
      return this;
    }

    /**
     * Enables dynamic channel pooling. When enabled, the client will automatically scale the number
     * of channels based on load. This requires the gRPC-GCP extension to be enabled.
     *
     * <p>Channels that the pool adds during scale-up are primed before they serve traffic: the
     * client executes {@code SELECT 1} with a multiplexed session on the new channel, and the pool
     * only publishes the channel once that succeeds. See {@link
     * #createDefaultDynamicChannelPoolOptions()} for the prime timeout and attempt defaults, and
     * {@link #setGcpChannelPoolOptions(GcpChannelPoolOptions)} to customize them.
     *
     * <p>Dynamic channel pooling is disabled by default. Use this method to explicitly enable it.
     * Note that calling {@link #setNumChannels(int)} will disable dynamic channel pooling even if
     * this method was called.
     */
    public Builder enableDynamicChannelPool() {
      this.dynamicChannelPoolEnabled = true;
      return this;
    }

    /**
     * Disables dynamic channel pooling. When disabled, the client will use a static number of
     * channels as configured by {@link #setNumChannels(int)}.
     *
     * <p>Dynamic channel pooling is disabled by default, so this method is typically not needed
     * unless you want to explicitly disable it after enabling it.
     */
    public Builder disableDynamicChannelPool() {
      this.dynamicChannelPoolEnabled = false;
      return this;
    }

    /**
     * Sets whether to enable or disable grpc-gcp OpenTelemetry metrics injection. When disabled,
     * Spanner will not automatically inject an OpenTelemetry {@link
     * io.opentelemetry.api.metrics.Meter} into grpc-gcp. If a Meter or MetricRegistry is explicitly
     * provided via {@link GcpManagedChannelOptions}, those settings will still be honored.
     */
    public Builder setGrpcGcpOtelMetricsEnabled(boolean enableGrpcGcpOtelMetrics) {
      this.enableGrpcGcpOtelMetrics = enableGrpcGcpOtelMetrics;
      return this;
    }

    /**
     * Sets the channel pool options for dynamic channel pooling. Use this to configure the dynamic
     * channel pool behavior when {@link #enableDynamicChannelPool()} is enabled.
     *
     * <p>If not set, Spanner-specific defaults will be used (see {@link
     * #createDefaultDynamicChannelPoolOptions()}). Values that are left unset in the given options
     * are filled in from those defaults.
     *
     * <p>Channels that the pool adds during scale-up are primed with {@code SELECT 1} on a
     * multiplexed session before they are published. A channel primer, prime timeout, or prime
     * attempt count that is set in the given options takes precedence over the Spanner primer and
     * its defaults.
     *
     * <p>Example usage:
     *
     * <pre>{@code
     * SpannerOptions options = SpannerOptions.newBuilder()
     *     .setProjectId("my-project")
     *     .enableDynamicChannelPool()
     *     .setGcpChannelPoolOptions(
     *         GcpChannelPoolOptions.newBuilder()
     *             .setMaxSize(15)
     *             .setMinSize(3)
     *             .setInitSize(5)
     *             .setDynamicScaling(10, 30, Duration.ofMinutes(5))
     *             .build())
     *     .build();
     * }</pre>
     *
     * @param gcpChannelPoolOptions the channel pool options to use
     * @return this builder for chaining
     */
    public Builder setGcpChannelPoolOptions(GcpChannelPoolOptions gcpChannelPoolOptions) {
      this.gcpChannelPoolOptions = Preconditions.checkNotNull(gcpChannelPoolOptions);
      return this;
    }

    /**
     * Sets the host of an emulator to use. By default the value is read from an environment
     * variable. If the environment variable is not set, this will be <code>null</code>.
     */
    public Builder setEmulatorHost(String emulatorHost) {
      this.emulatorHost = emulatorHost;
      return this;
    }

    /**
     * Configures mTLS authentication using the provided client certificate and key files. mTLS via
     * useClientCert is only supported for Spanner Omni instances. Certificates and keys are loaded
     * dynamically and reloaded automatically when rotated on disk.
     *
     * @param clientCertificate Path to the client certificate file.
     * @param clientCertificateKey Path to the client private key file.
     */
    public Builder useClientCert(String clientCertificate, String clientCertificateKey) {
      Preconditions.checkArgument(
          !Strings.isNullOrEmpty(clientCertificate), "clientCertificate cannot be null or empty");
      Preconditions.checkArgument(
          !Strings.isNullOrEmpty(clientCertificateKey),
          "clientCertificateKey cannot be null or empty");
      this.clientCertificate = clientCertificate;
      this.clientCertificateKey = clientCertificateKey;
      return this;
    }

    /**
     * Configures the server root CA certificate for SSL/TLS authentication. The CA certificate is
     * loaded dynamically and reloaded automatically when rotated on disk.
     *
     * @param caCertificate Path to the server root CA certificate file.
     */
    public Builder setCaCertificate(String caCertificate) {
      Preconditions.checkArgument(
          !Strings.isNullOrEmpty(caCertificate), "caCertificate cannot be null or empty");
      this.caCertificate = caCertificate;
      return this;
    }

    /**
     * {@code usePlainText} will configure the transport to use plaintext (no TLS), set credentials
     * to {@link com.google.cloud.NoCredentials}, and clear any {@link CallCredentialsProvider}
     * (regardless of builder call order) to avoid sending authentication over an unsecured channel.
     */
    public Builder usePlainText() {
      this.usePlainText = true;
      this.setCredentials(NoCredentials.getInstance());
      if (this.instanceType == InstanceType.OMNI) {
        // Re-apply host settings to ensure http:// is prepended.
        configureOmniHost();
        super.setHost(this.host);
      }
      return this;
    }

    /**
     * Sets OpenTelemetry object to be used for Spanner Metrics and Traces. GlobalOpenTelemetry will
     * be used as fallback if this options is not set.
     */
    public Builder setOpenTelemetry(OpenTelemetry openTelemetry) {
      this.openTelemetry = openTelemetry;
      return this;
    }

    /**
     * Enable leader aware routing. Leader aware routing would route all requests in RW/PDML
     * transactions to the leader region.
     */
    public Builder enableLeaderAwareRouting() {
      this.leaderAwareRoutingEnabled = true;
      return this;
    }

    /**
     * Disable leader aware routing. Disabling leader aware routing would route all requests in
     * RW/PDML transactions to any region.
     */
    public Builder disableLeaderAwareRouting() {
      this.leaderAwareRoutingEnabled = false;
      return this;
    }

    /**
     * Enable Local Read-Your-Writes. With this option, the requests of an optimistic read/write
     * transaction on a multiplexed session are not routed to the leader region, so they can be
     * served by the nearest region. A transaction is optimistic if its read lock mode is {@code
     * OPTIMISTIC}, or if its isolation level is {@code REPEATABLE_READ} and no read lock mode has
     * been set. Both can be set for the transaction, as a default of the client, or as a default of
     * the database. All other transactions are not affected.
     *
     * <p>Two kinds of optimistic transactions are still routed to the leader region, as they gain
     * nothing from the nearest region: transactions that only buffer mutations, and transactions
     * whose first statement is marked as the last statement.
     *
     * <p>This option only changes where requests are sent. It reduces latency only if Local
     * Read-Your-Writes is available for the instance. This option is disabled by default.
     */
    public Builder enableLocalReadYourWrites() {
      this.localReadYourWritesEnabled = true;
      return this;
    }

    /** Disable Local Read-Your-Writes. See {@link #enableLocalReadYourWrites()}. */
    public Builder disableLocalReadYourWrites() {
      this.localReadYourWritesEnabled = false;
      return this;
    }

    @BetaApi
    public Builder setEnableDirectAccess(boolean enableDirectAccess) {
      this.enableDirectAccess = enableDirectAccess;
      return this;
    }

    @ObsoleteApi("Use setEnableDirectAccess(false) instead")
    @Deprecated
    public Builder disableDirectPath() {
      this.enableDirectAccess = false;
      return this;
    }

    /**
     * Enables/disables the use of virtual threads for the gRPC executor. Setting this option only
     * has any effect on Java 21 and higher. In all other cases, the option will be ignored.
     */
    @BetaApi
    protected Builder setUseVirtualThreads(boolean useVirtualThreads) {
      this.useVirtualThreads = useVirtualThreads;
      return this;
    }

    /**
     * Creates and sets an {@link com.google.api.gax.tracing.ApiTracer} for the RPCs that are
     * executed by this client. Enabling this creates traces for each individual RPC execution,
     * including events/annotations when an RPC is retried or fails. The traces are only exported if
     * an OpenTelemetry or OpenCensus trace exporter has been configured for the client.
     */
    public Builder setEnableApiTracing(boolean enableApiTracing) {
      this.enableApiTracing = enableApiTracing;
      return this;
    }

    /**
     * Sets whether to enable or disable the Cloud Monitoring export destination for Spanner
     * built-in client metrics. Built-in metrics are enabled by default.
     *
     * <p>This flag controls only the default Cloud Monitoring (GCM) export destination on non-Omni
     * clients. It has no effect on a client-metrics provider configured with {@link
     * #setClientMetricsProvider(MetricsProvider)}; that caller-owned OpenTelemetry destination is
     * controlled separately by the configured provider.
     *
     * <p>On {@link InstanceType#OMNI} clients the GCM sink is unavailable, so this flag does not
     * enable Cloud Monitoring export there.
     */
    public Builder setBuiltInMetricsEnabled(boolean enableBuiltInMetrics) {
      this.enableBuiltInMetrics = enableBuiltInMetrics;
      return this;
    }

    /**
     * Sets the {@link MetricsProvider} that controls client-metrics export to a caller-owned
     * OpenTelemetry destination. Defaults to {@link DefaultMetricsProvider#INSTANCE}, which does
     * not configure a caller-owned destination. Use {@link NoopMetricsProvider#INSTANCE} to disable
     * caller-owned client metrics explicitly, or {@link CustomOpenTelemetryMetricsProvider} to
     * record the same Spanner client instruments on a caller-provided {@link OpenTelemetry}
     * instance.
     *
     * <p>Client metrics are independent of the built-in Cloud Monitoring (GCM) export controlled by
     * {@link #setBuiltInMetricsEnabled(boolean)} and the {@code SPANNER_DISABLE_BUILTIN_METRICS}
     * environment variable. A custom client-metrics provider keeps recording when the GCM sink is
     * disabled. On non-Omni clients, the GCM and client-metrics destinations can both be active. On
     * {@link InstanceType#OMNI} clients, the GCM sink is unavailable and a custom provider is the
     * way to export client metrics.
     *
     * <p>Client metrics are not recorded when the client runs against the Spanner emulator,
     * regardless of the configured {@link MetricsProvider}.
     */
    public Builder setClientMetricsProvider(MetricsProvider metricsProvider) {
      this.metricsProvider =
          Preconditions.checkNotNull(metricsProvider, "metricsProvider cannot be null");
      return this;
    }

    /** Sets the monitoring host to be used for Built-in client side metrics */
    @Deprecated
    @ObsoleteApi(
        "This will be removed in an upcoming version without a major version bump. You should use"
            + " universalDomain to configure the built-in metrics endpoint for a partner universe.")
    public Builder setMonitoringHost(String monitoringHost) {
      this.monitoringHost = monitoringHost;
      return this;
    }

    /**
     * Sets whether to enable extended OpenTelemetry tracing. Enabling this option will add the
     * following additional attributes to the traces that are generated by the client:
     *
     * <ul>
     *   <li>db.statement: Contains the SQL statement that is being executed.
     *   <li>thread.name: The name of the thread that executes the statement.
     * </ul>
     */
    public Builder setEnableExtendedTracing(boolean enableExtendedTracing) {
      this.enableExtendedTracing = enableExtendedTracing;
      return this;
    }

    /**
     * Sets whether to enable end to end tracing. Enabling this option will create the trace spans
     * at the Spanner layer. By default, end to end tracing is disabled. Enabling end to end tracing
     * requires OpenTelemetry to be set up. Simply enabling this option won't generate traces at
     * Spanner layer.
     */
    public Builder setEnableEndToEndTracing(boolean enableEndToEndTracing) {
      this.enableEndToEndTracing = enableEndToEndTracing;
      return this;
    }

    /**
     * Sets whether to enable built-in tracing. When enabled, the client exports traces to Cloud
     * Trace in the project of the client and enables end to end tracing, without the need to set up
     * OpenTelemetry. If OpenTelemetry tracing has already been configured for the client or the
     * application, then that configuration is used instead, and only end to end tracing is enabled.
     * Built-in tracing is disabled by default, and can also be enabled by setting the environment
     * variable SPANNER_ENABLE_BUILTIN_TRACING to true. Cloud Trace charges for the spans that are
     * exported.
     *
     * <p>Built-in tracing requires the Telemetry API and the Cloud Trace API to be enabled in the
     * project of the client, and the credentials of the client need the telemetry.traces.write
     * permission, for example through the roles/cloudtrace.agent role. User credentials also need a
     * quota project. The credentials need the trace.append or cloud-platform scope. On Compute
     * Engine, the access scopes of the VM must include one of them.
     *
     * <p>Built-in tracing is not used with the emulator, Spanner Omni, a custom host or channel
     * provider (for example a Private Service Connect endpoint), a client without credentials, or a
     * universe domain other than googleapis.com. If the client or the application has an
     * OpenTelemetry instance that only has metrics, OpenTelemetry 1.67 or later is needed for the
     * client to detect this and use built-in tracing.
     */
    public Builder setEnableBuiltInTracing(boolean enableBuiltInTracing) {
      this.enableBuiltInTracing = enableBuiltInTracing;
      return this;
    }

    /**
     * Sets the fraction of requests that are traced by built-in tracing. The value must be between
     * 0.0 and 1.0. The default is the value of the environment variable
     * SPANNER_BUILTIN_TRACING_SAMPLING_RATE if that is set, and otherwise 0.01.
     */
    public Builder setBuiltInTracingSamplingRate(double builtInTracingSamplingRate) {
      Preconditions.checkArgument(
          builtInTracingSamplingRate >= 0.0 && builtInTracingSamplingRate <= 1.0,
          "The sampling rate must be between 0.0 and 1.0");
      this.builtInTracingSamplingRate = builtInTracingSamplingRate;
      return this;
    }

    /**
     * Provides the default read-write transaction options for all databases. These defaults are
     * overridden by any explicit {@link com.google.cloud.spanner.Options.TransactionOption}
     * provided through {@link DatabaseClient}.
     *
     * <p>Example Usage:
     *
     * <pre>{@code
     * DefaultReadWriteTransactionOptions options = DefaultReadWriteTransactionOptions.newBuilder()
     * .setIsolationLevel(IsolationLevel.SERIALIZABLE)
     * .setReadLockMode(ReadLockMode.OPTIMISTIC)
     * .build();
     * }</pre>
     */
    public static class DefaultReadWriteTransactionOptions {
      private final TransactionOptions defaultTransactionOptions;

      private DefaultReadWriteTransactionOptions(TransactionOptions defaultTransactionOptions) {
        this.defaultTransactionOptions = defaultTransactionOptions;
      }

      public static DefaultReadWriteTransactionOptionsBuilder newBuilder() {
        return new DefaultReadWriteTransactionOptionsBuilder();
      }

      public static class DefaultReadWriteTransactionOptionsBuilder {
        private final TransactionOptions.Builder transactionOptionsBuilder =
            TransactionOptions.newBuilder();

        public DefaultReadWriteTransactionOptionsBuilder setIsolationLevel(
            IsolationLevel isolationLevel) {
          transactionOptionsBuilder.setIsolationLevel(isolationLevel);
          return this;
        }

        public DefaultReadWriteTransactionOptionsBuilder setReadLockMode(
            ReadLockMode readLockMode) {
          transactionOptionsBuilder.getReadWriteBuilder().setReadLockMode(readLockMode);
          return this;
        }

        public DefaultReadWriteTransactionOptions build() {
          return new DefaultReadWriteTransactionOptions(transactionOptionsBuilder.build());
        }
      }
    }

    /** Sets the {@link DefaultReadWriteTransactionOptions} for read-write transactions. */
    public Builder setDefaultTransactionOptions(
        DefaultReadWriteTransactionOptions defaultReadWriteTransactionOptions) {
      Preconditions.checkNotNull(
          defaultReadWriteTransactionOptions, "DefaultReadWriteTransactionOptions cannot be null");
      this.defaultTransactionOptions = defaultReadWriteTransactionOptions.defaultTransactionOptions;
      return this;
    }

    /** Sets the default {@link RequestOptions.ClientContext} for all requests. */
    public Builder setDefaultClientContext(RequestOptions.ClientContext clientContext) {
      this.clientContext = clientContext;
      return this;
    }

    public Builder enableAutoTagging() {
      this.autoTaggingEnabled = true;
      return this;
    }

    public Builder disableAutoTagging() {
      this.autoTaggingEnabled = false;
      return this;
    }

    public Builder setAutoTaggingPackages(String... autoTaggingPackages) {
      this.autoTaggingPackages =
          Collections.unmodifiableList(
              new ArrayList<>(
                  java.util.Arrays.asList(Preconditions.checkNotNull(autoTaggingPackages))));
      return this;
    }

    public Builder setAutoTaggingPackages(List<String> autoTaggingPackages) {
      this.autoTaggingPackages =
          Collections.unmodifiableList(
              new ArrayList<>(Preconditions.checkNotNull(autoTaggingPackages)));
      return this;
    }

    public Builder setAutoTaggingTracerLimit(int autoTaggingTracerLimit) {
      this.autoTaggingTracerLimit = autoTaggingTracerLimit;
      return this;
    }

    @SuppressWarnings("rawtypes")
    @Override
    public SpannerOptions build() {
      return build(/* clearConfiguredHost= */ false);
    }

    @SuppressWarnings("rawtypes")
    @VisibleForTesting
    SpannerOptions build(boolean clearConfiguredHost) {
      // Apply emulator host, plaintext configurator, NoCredentials, and cleared
      // callCredentialsProvider for this build only; all four are restored in finally so builder
      // reuse (including via subclass constructors) preserves TLS and original settings.
      boolean isEmulator = isEmulatorConfigured(this.emulatorHost, this.instanceType);
      Credentials originalCredentials = this.credentials;
      ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> originalChannelConfigurator =
          this.channelConfigurator;
      CallCredentialsProvider originalCallCredentialsProvider = this.callCredentialsProvider;
      if (isEmulator) {
        String effectiveEmulatorHost =
            emulatorHost.startsWith("http") ? emulatorHost : "http://" + emulatorHost;
        super.setHost(effectiveEmulatorHost);
        // Channels are secure by default (via SSL/TLS). Wrap any user channelConfigurator so custom
        // channel settings are preserved while usePlaintext() is always applied last.
        this.setChannelConfigurator(new PlainTextChannelConfigurator(originalChannelConfigurator));
        // As we are using plain text, we should never send any credentials.
        this.setCredentials(NoCredentials.getInstance());
        this.setCallCredentialsProvider(null);
      } else {
        super.setHost(this.host);
      }
      if (this.numChannels == null) {
        this.numChannels =
            this.grpcGcpExtensionEnabled ? GRPC_GCP_ENABLED_DEFAULT_CHANNELS : DEFAULT_CHANNELS;
      }

      if (!enableBuiltInTracing) {
        synchronized (lock) {
          if (activeTracingFramework == null) {
            activeTracingFramework = TracingFramework.OPEN_CENSUS;
          }
        }
      }
      try {
        return new SpannerOptions(this, clearConfiguredHost);
      } finally {
        if (isEmulator) {
          super.setHost(this.host);
          // Restore protected field directly because ServiceOptions.Builder.setCredentials rejects
          // null.
          this.credentials = originalCredentials;
          this.channelConfigurator = originalChannelConfigurator;
          this.callCredentialsProvider = originalCallCredentialsProvider;
        }
      }
    }
  }

  /** Returns default instance of {@code SpannerOptions}. */
  public static SpannerOptions getDefaultInstance() {
    return newBuilder().build();
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  /**
   * Sets the environment to use to read configuration. The default will read configuration from
   * environment variables.
   */
  public static void useEnvironment(SpannerEnvironment environment) {
    SpannerOptions.environment = environment;
  }

  /**
   * Sets the environment to use to read configuration to the default environment. This will read
   * configuration from environment variables.
   */
  public static void useDefaultEnvironment() {
    SpannerOptions.environment = SpannerEnvironmentImpl.INSTANCE;
  }

  @InternalApi
  public static GoogleCredentials getDefaultSpannerOmniCredentialsFromSysEnv() {
    return getOAuthTokenFromFile(System.getenv(DEFAULT_SPANNER_OMNI_CREDENTIALS));
  }

  private static @Nullable GoogleCredentials getOAuthTokenFromFile(@Nullable String file) {
    if (!Strings.isNullOrEmpty(file)) {
      String token;
      try {
        token = Base64.getEncoder().encodeToString(Files.readAllBytes(Paths.get(file)));
      } catch (IOException e) {
        throw SpannerExceptionFactory.newSpannerException(e);
      }
      return GoogleCredentials.create(new AccessToken(token, null));
    }
    return null;
  }

  /**
   * Enables OpenTelemetry traces. Enabling OpenTelemetry traces will disable OpenCensus traces. By
   * default, OpenCensus traces are enabled.
   */
  public static void enableOpenTelemetryTraces() {
    synchronized (lock) {
      if (activeTracingFramework != null
          && activeTracingFramework != TracingFramework.OPEN_TELEMETRY) {
        throw new IllegalStateException(
            "ActiveTracingFramework is set to OpenCensus and cannot be reset after SpannerOptions"
                + " object is created.");
      }
      activeTracingFramework = TracingFramework.OPEN_TELEMETRY;
    }
  }

  /** Enables OpenCensus traces. Enabling OpenCensus traces will disable OpenTelemetry traces. */
  @ObsoleteApi(
      "The OpenCensus project is deprecated. Use enableOpenTelemetryTraces to switch to"
          + " OpenTelemetry traces")
  public static void enableOpenCensusTraces() {
    synchronized (lock) {
      if (activeTracingFramework != null
          && activeTracingFramework != TracingFramework.OPEN_CENSUS) {
        throw new IllegalStateException(
            "ActiveTracingFramework is set to OpenTelemetry and cannot be reset after"
                + " SpannerOptions object is created.");
      }
      activeTracingFramework = TracingFramework.OPEN_CENSUS;
    }
  }

  /**
   * Always resets the activeTracingFramework. This variable is used for internal testing, and is
   * not a valid production scenario
   */
  @ObsoleteApi(
      "The OpenCensus project is deprecated. Use enableOpenTelemetryTraces to switch to"
          + " OpenTelemetry traces")
  @VisibleForTesting
  static void resetActiveTracingFramework() {
    synchronized (lock) {
      activeTracingFramework = null;
    }
  }

  public static TracingFramework getActiveTracingFramework() {
    TracingFramework framework = activeTracingFramework;
    return framework == null ? TracingFramework.OPEN_CENSUS : framework;
  }

  /** Disables OpenCensus metrics. Disable OpenCensus metrics before creating Spanner client. */
  public static void disableOpenCensusMetrics() {
    SpannerOptions.enableOpenCensusMetrics = false;
  }

  @VisibleForTesting
  static void enableOpenCensusMetrics() {
    SpannerOptions.enableOpenCensusMetrics = true;
  }

  public static boolean isEnabledOpenCensusMetrics() {
    return SpannerOptions.enableOpenCensusMetrics;
  }

  /** Enables OpenTelemetry metrics. Enable OpenTelemetry metrics before creating Spanner client. */
  public static void enableOpenTelemetryMetrics() {
    SpannerOptions.enableOpenTelemetryMetrics = true;
  }

  public static boolean isEnabledOpenTelemetryMetrics() {
    return SpannerOptions.enableOpenTelemetryMetrics;
  }

  @Override
  protected String getDefaultProject() {
    String projectId = getDefaultProjectId();
    // The project id does not matter if we are using the emulator.
    if (projectId == null && System.getenv("SPANNER_EMULATOR_HOST") != null) {
      return "emulator-project";
    }
    return projectId;
  }

  public TransportChannelProvider getChannelProvider() {
    return channelProvider;
  }

  @InternalApi
  public ChannelEndpointCacheFactory getChannelEndpointCacheFactory() {
    return channelEndpointCacheFactory;
  }

  @SuppressWarnings("rawtypes")
  public ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> getChannelConfigurator() {
    return channelConfigurator;
  }

  @SuppressWarnings("rawtypes")
  private static class OmniSslChannelConfigurator
      implements ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> {
    private final ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> userConfigurator;
    private final SslContext sslContext;

    OmniSslChannelConfigurator(
        ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> userConfigurator,
        SslContext sslContext) {
      this.userConfigurator = userConfigurator;
      this.sslContext = sslContext;
    }

    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> getUserConfigurator() {
      return userConfigurator;
    }

    @Override
    public ManagedChannelBuilder apply(ManagedChannelBuilder channelBuilder) {
      if (userConfigurator != null) {
        channelBuilder = userConfigurator.apply(channelBuilder);
      }
      if (channelBuilder instanceof NettyChannelBuilder) {
        ((NettyChannelBuilder) channelBuilder).sslContext(sslContext);
      }
      return channelBuilder;
    }
  }

  /**
   * Wraps an optional user-provided {@code channelConfigurator} so {@code usePlainText()} and
   * emulator builds preserve custom channel settings while always applying {@link
   * ManagedChannelBuilder#usePlaintext()} last.
   */
  @SuppressWarnings("rawtypes")
  private static class PlainTextChannelConfigurator
      implements ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> {
    private final ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> userConfigurator;

    PlainTextChannelConfigurator(
        ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> userConfigurator) {
      this.userConfigurator = userConfigurator;
    }

    ApiFunction<ManagedChannelBuilder, ManagedChannelBuilder> getUserConfigurator() {
      return userConfigurator;
    }

    @Override
    public ManagedChannelBuilder apply(ManagedChannelBuilder channelBuilder) {
      if (userConfigurator != null) {
        channelBuilder = userConfigurator.apply(channelBuilder);
      }
      return channelBuilder.usePlaintext();
    }
  }

  public GrpcInterceptorProvider getInterceptorProvider() {
    return interceptorProvider;
  }

  public int getNumChannels() {
    return numChannels;
  }

  public String getTransportChannelExecutorThreadNameFormat() {
    return transportChannelExecutorThreadNameFormat;
  }

  public SessionPoolOptions getSessionPoolOptions() {
    return sessionPoolOptions;
  }

  public String getDatabaseRole() {
    return databaseRole;
  }

  public Map<String, String> getSessionLabels() {
    return sessionLabels;
  }

  public SpannerStubSettings getSpannerStubSettings() {
    return spannerStubSettings;
  }

  public InstanceAdminStubSettings getInstanceAdminStubSettings() {
    return instanceAdminStubSettings;
  }

  public DatabaseAdminStubSettings getDatabaseAdminStubSettings() {
    return databaseAdminStubSettings;
  }

  public org.threeten.bp.Duration getPartitionedDmlTimeout() {
    return toThreetenDuration(getPartitionedDmlTimeoutDuration());
  }

  public Duration getPartitionedDmlTimeoutDuration() {
    return partitionedDmlTimeout;
  }

  public Duration getGrpcKeepAliveTime() {
    return grpcKeepAliveTime;
  }

  public Duration getGrpcKeepAliveTimeout() {
    return grpcKeepAliveTimeout;
  }

  public boolean isGrpcGcpExtensionEnabled() {
    return grpcGcpExtensionEnabled;
  }

  public boolean isGrpcGcpOtelMetricsEnabled() {
    return enableGrpcGcpOtelMetrics;
  }

  @InternalApi
  public boolean isEnableChannelPoolBuiltInMetrics() {
    return enableChannelPoolBuiltInMetrics && isEnableBuiltInMetrics() && !usesNoCredentials();
  }

  public GcpManagedChannelOptions getGrpcGcpOptions() {
    return grpcGcpOptions;
  }

  /**
   * Returns whether dynamic channel pooling is enabled. Dynamic channel pooling is disabled by
   * default. Use {@link Builder#enableDynamicChannelPool()} to explicitly enable it. Note that
   * calling {@link Builder#setNumChannels(int)} will disable dynamic channel pooling even if it was
   * explicitly enabled.
   */
  public boolean isDynamicChannelPoolEnabled() {
    return dynamicChannelPoolEnabled;
  }

  /**
   * Returns the channel pool options for dynamic channel pooling. If no options were explicitly
   * set, returns the Spanner-specific defaults.
   *
   * @see #createDefaultDynamicChannelPoolOptions()
   */
  public GcpChannelPoolOptions getGcpChannelPoolOptions() {
    return gcpChannelPoolOptions;
  }

  public boolean isAutoThrottleAdministrativeRequests() {
    return autoThrottleAdministrativeRequests;
  }

  public RetrySettings getRetryAdministrativeRequestsSettings() {
    return retryAdministrativeRequestsSettings;
  }

  public boolean isTrackTransactionStarter() {
    return trackTransactionStarter;
  }

  public CallCredentialsProvider getCallCredentialsProvider() {
    return callCredentialsProvider;
  }

  /**
   * Returns the client-level {@link CallContextConfigurator} configured for this {@link
   * SpannerOptions}, or {@code null} if none is set.
   */
  @Nullable
  public CallContextConfigurator getCallContextConfigurator() {
    return callContextConfigurator;
  }

  private boolean usesNoCredentials() {
    // When JMH is enabled, we need to enable built-in metrics
    if (System.getProperty("jmh.enabled") != null
        && System.getProperty("jmh.enabled").equals("true")) {
      return false;
    }
    Credentials credentials = getCredentials();
    return credentials == null || credentials instanceof NoCredentials;
  }

  public String getCompressorName() {
    return compressorName;
  }

  public boolean isLeaderAwareRoutingEnabled() {
    return leaderAwareRoutingEnabled;
  }

  /**
   * Returns whether Local Read-Your-Writes is enabled. See {@link
   * Builder#enableLocalReadYourWrites()}.
   */
  public boolean isLocalReadYourWritesEnabled() {
    return localReadYourWritesEnabled;
  }

  public DirectedReadOptions getDirectedReadOptions() {
    return directedReadOptions;
  }

  @BetaApi
  public Boolean isEnableDirectAccess() {
    return enableDirectAccess;
  }

  public Boolean isEnableGcpFallback() {
    return enableGcpFallback;
  }

  /**
   * Returns whether experimental GCP fallback behavior is enabled through the {@code
   * GOOGLE_SPANNER_EXPERIMENTAL_GCP_FALLBACK_RECOVERY} environment variable. When enabled, the
   * fallback channels are wrapped in the grpc-gcp pool, instead of wrapping one pool per path.
   */
  @InternalApi
  public boolean isEnableGcpFallbackRecovery() {
    return enableGcpFallbackRecovery;
  }

  @ObsoleteApi("Use isEnableDirectAccess() instead")
  @Deprecated
  public boolean isAttemptDirectPath() {
    return enableDirectAccess;
  }

  /**
   * Returns an instance of OpenTelemetry. If OpenTelemetry object is not set via SpannerOptions
   * then GlobalOpenTelemetry will be used as fallback.
   */
  public OpenTelemetry getOpenTelemetry() {
    if (this.openTelemetry != null) {
      return this.openTelemetry;
    } else {
      return GlobalOpenTelemetry.get();
    }
  }

  /**
   * Returns the OpenTelemetry instance that is used for tracing. This is the built-in tracing
   * instance if built-in tracing is enabled and no OpenTelemetry tracing has been configured for
   * the client or the application, and otherwise the same as {@link #getOpenTelemetry()}.
   */
  @InternalApi
  public OpenTelemetry getTracingOpenTelemetry() {
    if (!enableBuiltInTracing) {
      return getOpenTelemetry();
    }
    if (builtInTracingNotUsedReason != null) {
      BuiltInTracingProvider.INSTANCE.logNotUsedOnce(builtInTracingNotUsedReason);
      return getOpenTelemetry();
    }
    if (activeTracingFramework != TracingFramework.OPEN_TELEMETRY) {
      BuiltInTracingProvider.INSTANCE.logOpenCensusWarningOnce();
      return getOpenTelemetry();
    }
    OpenTelemetry openTelemetry = getOpenTelemetry();
    if (isTracingEnabled(openTelemetry)) {
      BuiltInTracingProvider.INSTANCE.logCustomTracingInfoOnce(this.openTelemetry != null);
      return openTelemetry;
    }
    return getOrCreateBuiltInTracing(openTelemetry);
  }

  private OpenTelemetry getOrCreateBuiltInTracing(OpenTelemetry fallback) {
    synchronized (builtInTracingLock) {
      if (builtInTracingState == null || builtInTracingState == BuiltInTracingState.NOT_CREATED) {
        builtInTracing =
            BuiltInTracingProvider.INSTANCE.create(
                getProjectId(),
                getCredentials(),
                builtInTracingSamplingRate,
                environment.getOtelServiceName());
        builtInTracingState =
            builtInTracing == null ? BuiltInTracingState.FAILED : BuiltInTracingState.IN_USE;
      }
      return builtInTracingState == BuiltInTracingState.IN_USE ? builtInTracing : fallback;
    }
  }

  void closeBuiltInTracing() {
    synchronized (builtInTracingLock) {
      if (builtInTracing != null) {
        BuiltInTracingProvider.INSTANCE.close(builtInTracing);
        builtInTracing = null;
      }
      builtInTracingState = BuiltInTracingState.CLOSED;
    }
  }

  private void reopenBuiltInTracing() {
    synchronized (builtInTracingLock) {
      if (builtInTracingState != BuiltInTracingState.IN_USE) {
        builtInTracingState = BuiltInTracingState.NOT_CREATED;
      }
    }
  }

  @Nullable
  private String getBuiltInTracingNotUsedReason() {
    if (emulatorHost != null) {
      return "the emulator";
    }
    if (instanceType == InstanceType.OMNI) {
      return "Spanner Omni";
    }
    if (getChannelProvider() != null) {
      return "a custom channel provider";
    }
    if (!Objects.equals(getHost(), getDefaultHost())
        && !BuiltInTracingProvider.INSTANCE.isHostAllowedForTesting(getHost())) {
      return "a custom host";
    }
    Credentials credentials = getCredentials();
    if (credentials == null || credentials instanceof NoCredentials) {
      return "a client without credentials";
    }
    String universeDomain = getResolvedUniverseDomain();
    if (!GOOGLE_DEFAULT_UNIVERSE.equals(universeDomain)) {
      return "universe domain " + universeDomain;
    }
    return getBuiltInTracingCredentialsNotUsedReason(credentials);
  }

  @Nullable
  private static String getBuiltInTracingCredentialsNotUsedReason(Credentials credentials) {
    Credentials sourceCredentials = credentials;
    while (sourceCredentials instanceof ImpersonatedCredentials) {
      sourceCredentials = ((ImpersonatedCredentials) sourceCredentials).getSourceCredentials();
    }
    // Skip Compute Engine credentials to avoid a metadata server request, the same as GAX.
    if (sourceCredentials instanceof ComputeEngineCredentials) {
      return null;
    }
    try {
      return GOOGLE_DEFAULT_UNIVERSE.equals(credentials.getUniverseDomain())
          ? null
          : "credentials of another universe domain";
    } catch (IOException | RuntimeException exception) {
      return "credentials of an unknown universe domain";
    }
  }

  private boolean isTracingEnabled(OpenTelemetry openTelemetry) {
    try {
      return openTelemetry
          .getTracer(
              MetricRegistryConstants.INSTRUMENTATION_SCOPE,
              GaxProperties.getLibraryVersion(getClass()))
          .isEnabled();
    } catch (Throwable throwable) {
      return this.openTelemetry != null
          || openTelemetry.getTracerProvider() != TracerProvider.noop();
    }
  }

  @Override
  public ApiTracerFactory getApiTracerFactory() {
    return createApiTracerFactory(false, false);
  }

  /**
   * Returns the internal OpenTelemetry instance used for built-in metrics, or {@code null} when
   * Cloud Monitoring built-in metrics are disabled, no credentials are configured, or it could not
   * be initialized.
   */
  @InternalApi
  @Nullable
  public OpenTelemetry getBuiltInOpenTelemetry() {
    if (!isEnableBuiltInMetrics() || usesNoCredentials()) {
      return null;
    }
    return this.builtInMetricsProvider.getOrCreateOpenTelemetry(
        this.getProjectId(), getCredentials(), this.monitoringHost, getResolvedUniverseDomain());
  }

  /**
   * Wires gRPC-layer built-in metrics into the given channel provider builder using the
   * pre-emulator-aware behavior.
   *
   * @deprecated for internal callers only. Use {@link #enablegRPCMetrics(
   *     InstantiatingGrpcChannelProvider.Builder, boolean)}.
   */
  @Deprecated
  @InternalApi
  public void enablegRPCMetrics(InstantiatingGrpcChannelProvider.Builder channelProviderBuilder) {
    enablegRPCMetrics(channelProviderBuilder, /* isEmulatorEnabled= */ false);
  }

  /**
   * Wires gRPC-layer built-in metrics into the given channel provider builder for each active
   * metrics sink: the Cloud Monitoring (GCM) sink when {@link #isEnableBuiltInMetrics()} is true
   * and credentials are configured, and the caller-owned OpenTelemetry sink when a {@link
   * CustomOpenTelemetryMetricsProvider} is configured. Does nothing when {@code isEmulatorEnabled}
   * is true or gRPC built-in metrics are disabled via the environment.
   */
  @InternalApi
  public void enablegRPCMetrics(
      InstantiatingGrpcChannelProvider.Builder channelProviderBuilder, boolean isEmulatorEnabled) {
    if (isEmulatorEnabled || !SpannerOptions.environment.isEnableGRPCBuiltInMetrics()) {
      return;
    }
    // The GCM and client-metrics sinks are independent; wire each active sink onto the channel.
    // grpc-java
    // records each instrument once per GrpcOpenTelemetry instance, so wiring two instances onto one
    // channel does not double-count attempt/operation metrics (verified by
    // GrpcMetricsDualWireTest).
    if (isEnableBuiltInMetrics() && !usesNoCredentials()) {
      this.builtInMetricsProvider.enableGrpcMetrics(
          channelProviderBuilder,
          this.getProjectId(),
          getCredentials(),
          this.monitoringHost,
          getResolvedUniverseDomain());
    }
    if (usesCustomMetricsProvider()) {
      OpenTelemetry customOpenTelemetry =
          ((CustomOpenTelemetryMetricsProvider) resolvedMetricsProvider).getOpenTelemetry();
      // GrpcOpenTelemetry can only record metrics on an SDK instance.
      if (customOpenTelemetry instanceof OpenTelemetrySdk) {
        this.builtInMetricsProvider.enableGrpcMetrics(channelProviderBuilder, customOpenTelemetry);
      } else {
        logger.log(
            Level.FINE,
            "Skipping gRPC-layer built-in metrics: the OpenTelemetry instance of the"
                + " CustomOpenTelemetryMetricsProvider is not an OpenTelemetrySdk.");
      }
    }
  }

  void initializeBuiltInMetrics(DatabaseId databaseId) {
    if (isEnableBuiltInMetrics() && !usesNoCredentials()) {
      this.builtInMetricsProvider.setProjectIdIfAbsent(databaseId.getInstanceId().getProject());
    }
  }

  /** Closes the built-in metrics provider with the default bounded shutdown timeout. */
  void closeBuiltInMetrics() {
    this.builtInMetricsProvider.close();
  }

  /** Closes the built-in metrics provider, waiting at most {@code timeout} for the final flush. */
  void closeBuiltInMetrics(long timeout, TimeUnit unit) {
    this.builtInMetricsProvider.close(timeout, unit);
  }

  public ApiTracerFactory getApiTracerFactory(boolean isAdminClient, boolean isEmulatorEnabled) {
    return createApiTracerFactory(isAdminClient, isEmulatorEnabled);
  }

  private ApiTracerFactory createApiTracerFactory(
      boolean isAdminClient, boolean isEmulatorEnabled) {
    List<ApiTracerFactory> apiTracerFactories = new ArrayList<>();
    // Prefer any direct ApiTracerFactory that might have been set on the builder.
    apiTracerFactories.add(
        MoreObjects.firstNonNull(super.getApiTracerFactory(), getDefaultApiTracerFactory()));

    // Add built-in metrics tracer factories for a data client (never admin/emulator). The Cloud
    // Monitoring (GCM) sink and a caller-provided client-metrics sink are independent and may both
    // be
    // active, so each active sink gets its own tracer factory recording into its own OpenTelemetry
    // and namespace. The credentials guard only applies to the GCM sink: a client-metrics sink
    // needs no
    // Google credentials to export (e.g. Spanner Omni clients).
    if (!isAdminClient && !isEmulatorEnabled) {
      if (isEnableBuiltInMetrics() && !usesNoCredentials()) {
        ApiTracerFactory cloudMonitoringTracerFactory = createCloudMonitoringMetricsTracerFactory();
        if (cloudMonitoringTracerFactory != null) {
          apiTracerFactories.add(cloudMonitoringTracerFactory);
        }
      }
      if (usesCustomMetricsProvider()) {
        apiTracerFactories.add(createCustomMetricsTracerFactory());
      }
    }

    return new CompositeTracerFactory(apiTracerFactories);
  }

  private ApiTracerFactory getDefaultApiTracerFactory() {
    if (isEnableApiTracing()) {
      if (activeTracingFramework == TracingFramework.OPEN_TELEMETRY) {
        return new OpenTelemetryApiTracerFactory(
            getTracingOpenTelemetry()
                .getTracer(
                    MetricRegistryConstants.INSTRUMENTATION_SCOPE,
                    GaxProperties.getLibraryVersion(getClass())),
            Attributes.empty());
      } else if (activeTracingFramework == TracingFramework.OPEN_CENSUS) {
        return new OpencensusTracerFactory();
      }
    }
    return BaseApiTracerFactory.getInstance();
  }

  /**
   * Records client metrics on the caller-provided OpenTelemetry with the custom-export namespace.
   * Only reads this client's {@code client_name}/{@code client_uid} from its own {@link
   * BuiltInMetricsProvider}, so it never creates the Cloud Monitoring exporter.
   */
  private ApiTracerFactory createCustomMetricsTracerFactory() {
    OpenTelemetry customOpenTelemetry =
        ((CustomOpenTelemetryMetricsProvider) resolvedMetricsProvider).getOpenTelemetry();
    // The Cloud Monitoring exporter adds client_name/client_uid at export time; on the custom
    // path they must be recorded as metric attributes instead.
    Map<String, String> clientAttributes = this.builtInMetricsProvider.createClientAttributes();
    return new BuiltInMetricsTracerFactory(
        new BuiltInMetricsRecorder(
            customOpenTelemetry, BuiltInMetricsConstant.CUSTOM_EXPORT_METER_NAME),
        clientAttributes,
        createTraceWrapper());
  }

  /**
   * Records built-in metrics on this client's Cloud Monitoring OpenTelemetry (owned by its {@link
   * BuiltInMetricsProvider}) with the reserved {@code spanner.googleapis.com} namespace. Returns
   * {@code null} when the Cloud Monitoring OpenTelemetry could not be created.
   */
  private ApiTracerFactory createCloudMonitoringMetricsTracerFactory() {
    OpenTelemetry openTelemetry =
        this.builtInMetricsProvider.getOrCreateOpenTelemetry(
            this.getProjectId(),
            getCredentials(),
            this.monitoringHost,
            getResolvedUniverseDomain());

    return openTelemetry != null
        ? new BuiltInMetricsTracerFactory(
            new BuiltInMetricsRecorder(openTelemetry, BuiltInMetricsConstant.METER_NAME),
            new HashMap<>(),
            createTraceWrapper())
        : null;
  }

  private TraceWrapper createTraceWrapper() {
    return new TraceWrapper(
        Tracing.getTracer(),
        // Using the OpenTelemetry object set in Spanner Options, will be NoOp if not set
        this.getOpenTelemetry()
            .getTracer(
                MetricRegistryConstants.INSTRUMENTATION_SCOPE,
                GaxProperties.getLibraryVersion(getClass())),
        true);
  }

  /**
   * Returns true if an {@link com.google.api.gax.tracing.ApiTracer} should be created and set on
   * the Spanner client. Enabling this only has effect if an OpenTelemetry or OpenCensus trace
   * exporter has been configured.
   */
  public boolean isEnableApiTracing() {
    return enableApiTracing;
  }

  /**
   * Returns true if built-in metrics are exported to the default Cloud Monitoring (GCM)
   * destination. Always false for {@link InstanceType#OMNI} clients and when the emulator is
   * enabled, where the GCM sink is unavailable. Automatically disabled when:
   *
   * <ul>
   *   <li>A non-standard host is configured via {@link Builder#setHost(String)} — anything other
   *       than {@code https://spanner.<universeDomain>[:443]} for the resolved universe domain
   *       (including regional, private/restricted, custom-port, or scheme-less hosts) — unless an
   *       explicit {@code monitoringHost} is configured via {@link
   *       Builder#setMonitoringHost(String)} or {@code SPANNER_MONITORING_HOST}.
   *   <li>A custom {@link TransportChannelProvider} is configured via {@link
   *       Builder#setChannelProvider(TransportChannelProvider)} — either an {@link
   *       InstantiatingGrpcChannelProvider} whose endpoint does not match {@code
   *       spanner.<universeDomain>:443} (including regional, private/restricted, or custom-port
   *       endpoints) or an arbitrary {@link TransportChannelProvider} whose endpoint cannot be
   *       inspected — unless an explicit {@code monitoringHost} is configured via {@link
   *       Builder#setMonitoringHost(String)} or {@code SPANNER_MONITORING_HOST} (note that {@code
   *       setMonitoringHost} is currently deprecated/{@code @ObsoleteApi} and remains the explicit
   *       opt-in for non-standard endpoints and custom channel providers).
   * </ul>
   *
   * <p>This flag does not affect a caller-owned client-metrics destination configured with {@link
   * Builder#setClientMetricsProvider(MetricsProvider)}.
   */
  public boolean isEnableBuiltInMetrics() {
    return enableBuiltInMetrics;
  }

  /**
   * Returns the effective {@link MetricsProvider} used for client metrics. This is the provider set
   * with {@link Builder#setClientMetricsProvider(MetricsProvider)} after applying instance type
   * rules: {@link NoopMetricsProvider} is returned when the {@link DefaultMetricsProvider} is used
   * with an {@link InstanceType#OMNI} client. A {@link CustomOpenTelemetryMetricsProvider} records
   * the same client instruments to an independent caller-owned OpenTelemetry destination on all
   * instance types, including Omni, and is not affected by {@link
   * Builder#setBuiltInMetricsEnabled(boolean)} or the {@code SPANNER_DISABLE_BUILTIN_METRICS}
   * environment variable. {@link #toBuilder()} preserves the provider as originally set, so
   * rebuilding the options re-applies these rules against the new configuration.
   */
  public MetricsProvider getClientMetricsProvider() {
    return resolvedMetricsProvider;
  }

  /** Returns true if client metrics are recorded on a caller-provided OpenTelemetry. */
  private boolean usesCustomMetricsProvider() {
    return resolvedMetricsProvider instanceof CustomOpenTelemetryMetricsProvider;
  }

  @InternalApi
  public boolean isEnableLocationApi() {
    return enableLocationApi;
  }

  /** Returns the override metrics Host. */
  String getMonitoringHost() {
    return monitoringHost;
  }

  public TransactionOptions getDefaultTransactionOptions() {
    return defaultTransactionOptions;
  }

  public boolean isAutoTaggingEnabled() {
    return autoTaggingEnabled;
  }

  public List<String> getAutoTaggingPackages() {
    return autoTaggingPackages;
  }

  public int getAutoTaggingTracerLimit() {
    return autoTaggingTracerLimit;
  }

  @BetaApi
  public boolean isUseVirtualThreads() {
    return useVirtualThreads;
  }

  /**
   * Returns whether extended OpenTelemetry tracing is enabled. Enabling this option will add the
   * following additional attributes to the traces that are generated by the client:
   *
   * <ul>
   *   <li>db.statement: Contains the SQL statement that is being executed.
   *   <li>thread.name: The name of the thread that executes the statement.
   * </ul>
   */
  public boolean isEnableExtendedTracing() {
    return enableExtendedTracing;
  }

  /**
   * Returns whether end to end tracing is enabled. If this option is enabled then trace spans will
   * be created at the Spanner layer. End to end tracing is also enabled when built-in tracing is
   * enabled and OpenTelemetry tracing is used, unless built-in tracing could not be created.
   */
  public boolean isEndToEndTracingEnabled() {
    if (enableEndToEndTracing) {
      return true;
    }
    if (!enableBuiltInTracing
        || builtInTracingNotUsedReason != null
        || activeTracingFramework != TracingFramework.OPEN_TELEMETRY) {
      return false;
    }
    synchronized (builtInTracingLock) {
      return builtInTracingState != BuiltInTracingState.FAILED;
    }
  }

  /** Returns whether built-in tracing is enabled. */
  public boolean isEnableBuiltInTracing() {
    return enableBuiltInTracing;
  }

  /** Returns the fraction of requests that are traced by built-in tracing. */
  public double getBuiltInTracingSamplingRate() {
    return builtInTracingSamplingRate;
  }

  /** Returns the default query options to use for the specific database. */
  public QueryOptions getDefaultQueryOptions(DatabaseId databaseId) {
    // Use the specific query options for the database if any have been specified. These have
    // already been merged with the query options specified in the environment variables.
    QueryOptions options = this.mergedQueryOptions.get(databaseId);
    if (options == null) {
      // Use the generic environment query options. These are initialized as a default instance of
      // query options and appended with any options specified in the environment variables.
      options = this.envQueryOptions;
    }
    return options;
  }

  public CloseableExecutorProvider getAsyncExecutorProvider() {
    return asyncExecutorProvider;
  }

  public int getPrefetchChunks() {
    return prefetchChunks;
  }

  public DecodeMode getDecodeMode() {
    return decodeMode;
  }

  public static GrpcTransportOptions getDefaultGrpcTransportOptions() {
    return GrpcTransportOptions.newBuilder().build();
  }

  @Override
  protected String getDefaultHost() {
    return String.format("https://%s.%s", SPANNER_SERVICE_NAME, getResolvedUniverseDomain());
  }

  private static class SpannerDefaults implements ServiceDefaults<Spanner, SpannerOptions> {

    @Override
    public SpannerFactory getDefaultServiceFactory() {
      return DefaultSpannerFactory.INSTANCE;
    }

    @Override
    public SpannerRpcFactory getDefaultRpcFactory() {
      return DefaultSpannerRpcFactory.INSTANCE;
    }

    @Override
    public TransportOptions getDefaultTransportOptions() {
      return getDefaultGrpcTransportOptions();
    }
  }

  @Override
  public Set<String> getScopes() {
    return SCOPES;
  }

  protected SpannerRpc getSpannerRpcV1() {
    return (SpannerRpc) getRpc();
  }

  /**
   * @return <code>true</code> if the cached Spanner service instance is <code>null</code> or
   *     closed. This will cause the method {@link #getService()} to create a new {@link SpannerRpc}
   *     instance when one is requested.
   */
  @Override
  protected boolean shouldRefreshService(Spanner cachedService) {
    boolean refresh = cachedService == null || cachedService.isClosed();
    if (refresh) {
      reopenBuiltInTracing();
    }
    return refresh;
  }

  /**
   * @return <code>true</code> if the cached {@link ServiceRpc} instance is <code>null</code> or
   *     closed. This will cause the method {@link #getRpc()} to create a new {@link Spanner}
   *     instance when one is requested.
   */
  @Override
  protected boolean shouldRefreshRpc(ServiceRpc cachedRpc) {
    return cachedRpc == null || ((SpannerRpc) cachedRpc).isClosed();
  }

  @Nullable
  public String getClientCertificate() {
    return clientCertificate;
  }

  @Nullable
  public String getClientCertificateKey() {
    return clientCertificateKey;
  }

  @Nullable
  public String getCaCertificate() {
    return caCertificate;
  }

  public InstanceType getInstanceType() {
    return instanceType;
  }

  public boolean isUsePlainText() {
    return usePlainText;
  }

  @SuppressWarnings("unchecked")
  @Override
  public Builder toBuilder() {
    return new Builder(this);
  }

  public String getEndpoint() {
    URL url;
    try {
      url = new URL(getHost());
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException("Invalid host: " + getHost(), e);
    }
    return String.format(
        "%s:%s", url.getHost(), url.getPort() < 0 ? url.getDefaultPort() : url.getPort());
  }

  @InternalApi
  public boolean isEmulatorEnabled() {
    if (getChannelProvider() != null || Strings.isNullOrEmpty(emulatorHost) || getHost() == null) {
      return false;
    }
    // The builder prepends a scheme to the host when the emulator is configured, while the
    // emulator host may have been set without one, so compare the two without their schemes.
    return stripScheme(getHost()).equals(stripScheme(emulatorHost));
  }

  private static String stripScheme(String host) {
    if (host.startsWith("http://")) {
      return host.substring("http://".length());
    }
    if (host.startsWith("https://")) {
      return host.substring("https://".length());
    }
    return host;
  }
}

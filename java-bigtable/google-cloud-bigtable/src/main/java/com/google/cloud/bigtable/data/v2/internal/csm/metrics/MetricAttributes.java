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
package com.google.cloud.bigtable.data.v2.internal.csm.metrics;

import com.google.bigtable.v2.ClusterInformation;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.TransportInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.MetricLabels;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.ClientSchema;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.TableSchema;
import com.google.cloud.bigtable.data.v2.internal.middleware.VRpc.VRpcResult;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import javax.annotation.Nullable;

/**
 * Layered, bounded cache of immutable OpenTelemetry {@link Attributes} keyed directly by existing
 * domain value objects ({@link ClientInfo}, {@link MethodInfo}, table ID, normalized {@link
 * ClusterInformation}, {@link TransportInfo}, {@link SessionPoolInfo}, and {@link Status.Code}).
 *
 * <p>Each level appends only its own labels on a cache miss via {@code parent.toBuilder()}. Steady-
 * state hits perform zero allocations and no locking; once a map layer hits its cap, misses return
 * an uncached value without locking so datapoints are never dropped.
 */
public final class MetricAttributes {
  static final int DEFAULT_MAX_METHODS = 64;
  static final int DEFAULT_MAX_TABLES_PER_METHOD = 512;
  static final int DEFAULT_MAX_CLUSTERS_PER_TABLE = 64;
  static final int DEFAULT_MAX_TRANSPORTS = 64;

  private static final int STATUS_COUNT = Status.Code.values().length;

  private MetricAttributes() {}

  /** Creates a client-scoped root layer (used by {@code BuiltinMetricsTracerFactory}). */
  public static ClientAttributes forClient(ClientInfo clientInfo) {
    return new ClientAttributes(
        clientInfo,
        DEFAULT_MAX_METHODS,
        DEFAULT_MAX_TABLES_PER_METHOD,
        DEFAULT_MAX_CLUSTERS_PER_TABLE,
        DEFAULT_MAX_TRANSPORTS);
  }

  /** Creates a standalone table+method layer owned by a session {@code VRpcTracerFactory}. */
  public static TableAttributes forTable(
      ClientInfo clientInfo, MethodInfo methodInfo, String tableId) {
    return forTable(
        clientInfo, methodInfo, tableId, DEFAULT_MAX_CLUSTERS_PER_TABLE, DEFAULT_MAX_TRANSPORTS);
  }

  @VisibleForTesting
  static TableAttributes forTable(
      ClientInfo clientInfo,
      MethodInfo methodInfo,
      String tableId,
      int maxClusters,
      int maxTransports) {
    Attributes base =
        ClientSchema.INSTANCE
            .createResourceAttrs(clientInfo)
            .put(MetricLabels.METHOD_KEY, methodInfo.getName())
            .put(TableSchema.TABLE_ID_KEY, tableId)
            .build();
    return new TableAttributes(base, methodInfo.getStreaming(), maxClusters, maxTransports);
  }

  /** Creates a standalone pool+method layer for {@link ClientTransportLatency}. */
  public static SessionTransportAttributes forSessionTransport(
      SessionPoolInfo poolInfo, MethodInfo methodInfo) {
    return new SessionTransportAttributes(poolInfo, methodInfo, DEFAULT_MAX_TRANSPORTS);
  }

  public static final class ClientAttributes {
    private final Attributes base;
    private final int maxTablesPerMethod;
    private final int maxClustersPerTable;
    private final int maxTransports;
    private final BoundedMap<MethodInfo, MethodAttributes> byMethod;

    @VisibleForTesting
    ClientAttributes(
        ClientInfo clientInfo,
        int maxMethods,
        int maxTablesPerMethod,
        int maxClustersPerTable,
        int maxTransports) {
      this.base = ClientSchema.INSTANCE.createResourceAttrs(clientInfo).build();
      this.maxTablesPerMethod = maxTablesPerMethod;
      this.maxClustersPerTable = maxClustersPerTable;
      this.maxTransports = maxTransports;
      this.byMethod = new BoundedMap<>(maxMethods);
    }

    public MethodAttributes forMethod(MethodInfo methodInfo) {
      MethodAttributes cached = byMethod.get(methodInfo);
      if (cached != null) {
        return cached;
      }
      Attributes methodBase =
          base.toBuilder().put(MetricLabels.METHOD_KEY, methodInfo.getName()).build();
      return byMethod.putIfNotFull(
          methodInfo,
          new MethodAttributes(
              methodBase,
              methodInfo.getStreaming(),
              maxTablesPerMethod,
              maxClustersPerTable,
              maxTransports));
    }
  }

  public static final class MethodAttributes {
    private final Attributes base;
    private final boolean streaming;
    private final int maxClustersPerTable;
    private final int maxTransports;
    private final BoundedMap<String, TableAttributes> byTable;

    private MethodAttributes(
        Attributes base,
        boolean streaming,
        int maxTables,
        int maxClustersPerTable,
        int maxTransports) {
      this.base = base;
      this.streaming = streaming;
      this.maxClustersPerTable = maxClustersPerTable;
      this.maxTransports = maxTransports;
      this.byTable = new BoundedMap<>(maxTables);
    }

    public TableAttributes forTable(String tableId) {
      TableAttributes cached = byTable.get(tableId);
      if (cached != null) {
        return cached;
      }
      Attributes tableBase = base.toBuilder().put(TableSchema.TABLE_ID_KEY, tableId).build();
      return byTable.putIfNotFull(
          tableId, new TableAttributes(tableBase, streaming, maxClustersPerTable, maxTransports));
    }
  }

  public static final class TableAttributes {
    private final Attributes base;
    private final boolean streaming;
    private final int maxTransports;
    private final BoundedMap<ClusterInformation, ClusterAttributes> byCluster;

    private TableAttributes(
        Attributes base, boolean streaming, int maxClusters, int maxTransports) {
      this.base = base;
      this.streaming = streaming;
      this.maxTransports = maxTransports;
      this.byCluster = new BoundedMap<>(maxClusters);
    }

    public ClusterAttributes forCluster(@Nullable ClusterInformation clusterInfo) {
      ClusterInformation normalized = VRpcResult.normalizeClusterInfo(clusterInfo);
      ClusterAttributes cached = byCluster.get(normalized);
      if (cached != null) {
        return cached;
      }
      Attributes clusterBase =
          base.toBuilder()
              .put(TableSchema.CLUSTER_ID_KEY, normalized.getClusterId())
              .put(TableSchema.ZONE_ID_KEY, normalized.getZoneId())
              .build();
      return byCluster.putIfNotFull(
          normalized, new ClusterAttributes(clusterBase, streaming, maxTransports));
    }
  }

  public static final class ClusterAttributes {
    private final Attributes base;
    private final boolean streaming;
    private final AtomicReferenceArray<Attributes> byStatus =
        new AtomicReferenceArray<>(STATUS_COUNT);
    private final AtomicReferenceArray<Attributes> byStatusStreaming =
        new AtomicReferenceArray<>(STATUS_COUNT);
    private final BoundedMap<TransportInfo, TransportAttributes> byTransport;

    private ClusterAttributes(Attributes base, boolean streaming, int maxTransports) {
      this.base = base;
      this.streaming = streaming;
      this.byTransport = new BoundedMap<>(maxTransports);
    }

    public Attributes base() {
      return base;
    }

    public Attributes status(Status.Code code) {
      int idx = code.ordinal();
      Attributes cached = byStatus.get(idx);
      if (cached != null) {
        return cached;
      }
      return casStatus(
          byStatus, idx, base.toBuilder().put(MetricLabels.STATUS_KEY, code.name()).build());
    }

    public Attributes statusStreaming(Status.Code code) {
      int idx = code.ordinal();
      Attributes cached = byStatusStreaming.get(idx);
      if (cached != null) {
        return cached;
      }
      Attributes built =
          status(code).toBuilder().put(MetricLabels.STREAMING_KEY, streaming).build();
      return casStatus(byStatusStreaming, idx, built);
    }

    public TransportAttributes forTransport(TransportInfo transportInfo) {
      TransportAttributes cached = byTransport.get(transportInfo);
      if (cached != null) {
        return cached;
      }
      Attributes transportBase =
          base.toBuilder()
              .put(MetricLabels.STREAMING_KEY, streaming)
              .put(MetricLabels.TRANSPORT_TYPE, transportInfo.getType())
              .put(MetricLabels.TRANSPORT_REGION, transportInfo.getRegion())
              .put(MetricLabels.TRANSPORT_ZONE, transportInfo.getZone())
              .put(MetricLabels.TRANSPORT_SUBZONE, transportInfo.getSubzone())
              .build();
      return byTransport.putIfNotFull(transportInfo, new TransportAttributes(transportBase));
    }
  }

  public static final class TransportAttributes {
    private final Attributes base;
    private final AtomicReferenceArray<Attributes> byStatus =
        new AtomicReferenceArray<>(STATUS_COUNT);

    private TransportAttributes(Attributes base) {
      this.base = base;
    }

    public Attributes status(Status.Code code) {
      int idx = code.ordinal();
      Attributes cached = byStatus.get(idx);
      if (cached != null) {
        return cached;
      }
      return casStatus(
          byStatus, idx, base.toBuilder().put(MetricLabels.STATUS_KEY, code.name()).build());
    }
  }

  public static final class SessionTransportAttributes {
    private final Attributes base;
    private final BoundedMap<TransportInfo, Attributes> byTransport;

    @VisibleForTesting
    SessionTransportAttributes(SessionPoolInfo poolInfo, MethodInfo methodInfo, int maxTransports) {
      this.base =
          ClientSchema.INSTANCE
              .createResourceAttrs(poolInfo.getClientInfo())
              .put(MetricLabels.SESSION_TYPE_KEY, poolInfo.getTypeLabel())
              .put(MetricLabels.SESSION_NAME, poolInfo.getName())
              .put(MetricLabels.METHOD_KEY, methodInfo.getName())
              .build();
      this.byTransport = new BoundedMap<>(maxTransports);
    }

    public Attributes forTransport(TransportInfo transportInfo) {
      Attributes cached = byTransport.get(transportInfo);
      if (cached != null) {
        return cached;
      }
      Attributes built =
          base.toBuilder()
              .put(MetricLabels.TRANSPORT_TYPE, transportInfo.getType())
              .put(MetricLabels.AFE_LOCATION_KEY, transportInfo.getSubzone())
              .build();
      return byTransport.putIfNotFull(transportInfo, built);
    }
  }

  private static Attributes casStatus(
      AtomicReferenceArray<Attributes> array, int idx, Attributes built) {
    return array.compareAndSet(idx, null, built) ? built : array.get(idx);
  }

  private static final class BoundedMap<K, V> {
    private final int maxEntries;
    private final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>(4);
    private volatile boolean full;

    BoundedMap(int maxEntries) {
      Preconditions.checkArgument(maxEntries >= 0, "maxEntries must be >= 0");
      this.maxEntries = maxEntries;
      this.full = maxEntries == 0;
    }

    @Nullable
    V get(K key) {
      return map.get(key);
    }

    V putIfNotFull(K key, V value) {
      if (full) {
        return value;
      }
      synchronized (this) {
        if (full) {
          return value;
        }
        V existing = map.get(key);
        if (existing != null) {
          return existing;
        }
        if (map.size() >= maxEntries) {
          full = true;
          return value;
        }
        map.put(key, value);
        if (map.size() >= maxEntries) {
          full = true;
        }
        return value;
      }
    }
  }
}

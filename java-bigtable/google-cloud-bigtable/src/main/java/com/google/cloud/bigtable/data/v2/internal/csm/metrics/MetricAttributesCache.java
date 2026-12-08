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
import com.google.bigtable.v2.PeerInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.Util;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.Constants.MetricLabels;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.ClientSchema;
import com.google.cloud.bigtable.data.v2.internal.csm.schema.TableSchema;
import com.google.cloud.bigtable.data.v2.internal.session.SessionPoolInfo;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import io.grpc.Status;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributesBuilder;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;

/**
 * Bounded, thread-safe cache of immutable OpenTelemetry {@link Attributes} shared across hot-path
 * table and transport metrics.
 *
 * <p>Table metrics are grouped into four {@link TableAttrShape}s so metrics with identical label
 * sets reuse a single cached {@link Attributes} instance (reusing its memoized hash code and
 * enabling identity hits in the OTel SDK). {@link ClientInfo} is included in every cache key
 * because {@code BigtableDataClientFactory} shares one {@code MetricRegistry} across multiple
 * client instances/app profiles.
 *
 * <p>Once a cache reaches its configured entry cap, new misses bypass insertion without acquiring
 * any lock and return freshly built uncached {@link Attributes} so datapoints are never dropped.
 */
public final class MetricAttributesCache {
  public static final int DEFAULT_MAX_TABLE_ENTRIES = 4096;
  public static final int DEFAULT_MAX_TRANSPORT_ENTRIES = 4096;

  /** Attribute label shapes shared across {@link TableSchema} metrics. */
  public enum TableAttrShape {
    /** project_id, instance, table, cluster, zone, method, app_profile, client_name. */
    BASE,
    /** {@link #BASE} + status. */
    STATUS,
    /** {@link #STATUS} + streaming. */
    STATUS_STREAMING,
    /** {@link #STATUS_STREAMING} + transport_type, transport_region, transport_zone, subzone. */
    STATUS_STREAMING_TRANSPORT
  }

  final BoundedCache<TableAttrKey> tableCache;
  final BoundedCache<TransportAttrKey> transportCache;

  public MetricAttributesCache() {
    this(DEFAULT_MAX_TABLE_ENTRIES, DEFAULT_MAX_TRANSPORT_ENTRIES);
  }

  @VisibleForTesting
  public MetricAttributesCache(int maxTableEntries, int maxTransportEntries) {
    this.tableCache = new BoundedCache<>(maxTableEntries);
    this.transportCache = new BoundedCache<>(maxTransportEntries);
  }

  public Attributes getTableBase(
      ClientInfo clientInfo,
      String tableId,
      @Nullable ClusterInformation clusterInfo,
      MethodInfo methodInfo) {
    return getTableBase(
        clientInfo,
        tableId,
        Util.formatClusterIdMetricLabel(clusterInfo),
        Util.formatZoneIdMetricLabel(clusterInfo),
        methodInfo);
  }

  public Attributes getTableBase(
      ClientInfo clientInfo,
      String tableId,
      String clusterId,
      String zoneId,
      MethodInfo methodInfo) {
    TableAttrKey key =
        new TableAttrKey(
            TableAttrShape.BASE,
            clientInfo,
            tableId,
            clusterId,
            zoneId,
            methodInfo.getName(),
            false,
            null,
            null,
            null,
            null,
            null);
    return getOrBuildTable(key);
  }

  public Attributes getTableStatus(
      ClientInfo clientInfo,
      String tableId,
      @Nullable ClusterInformation clusterInfo,
      MethodInfo methodInfo,
      Status.Code code) {
    return getTableStatus(
        clientInfo,
        tableId,
        Util.formatClusterIdMetricLabel(clusterInfo),
        Util.formatZoneIdMetricLabel(clusterInfo),
        methodInfo,
        code);
  }

  public Attributes getTableStatus(
      ClientInfo clientInfo,
      String tableId,
      String clusterId,
      String zoneId,
      MethodInfo methodInfo,
      Status.Code code) {
    TableAttrKey key =
        new TableAttrKey(
            TableAttrShape.STATUS,
            clientInfo,
            tableId,
            clusterId,
            zoneId,
            methodInfo.getName(),
            false,
            code,
            null,
            null,
            null,
            null);
    return getOrBuildTable(key);
  }

  public Attributes getTableStatusStreaming(
      ClientInfo clientInfo,
      String tableId,
      @Nullable ClusterInformation clusterInfo,
      MethodInfo methodInfo,
      Status.Code code) {
    return getTableStatusStreaming(
        clientInfo,
        tableId,
        Util.formatClusterIdMetricLabel(clusterInfo),
        Util.formatZoneIdMetricLabel(clusterInfo),
        methodInfo,
        code);
  }

  public Attributes getTableStatusStreaming(
      ClientInfo clientInfo,
      String tableId,
      String clusterId,
      String zoneId,
      MethodInfo methodInfo,
      Status.Code code) {
    TableAttrKey key =
        new TableAttrKey(
            TableAttrShape.STATUS_STREAMING,
            clientInfo,
            tableId,
            clusterId,
            zoneId,
            methodInfo.getName(),
            methodInfo.getStreaming(),
            code,
            null,
            null,
            null,
            null);
    return getOrBuildTable(key);
  }

  public Attributes getTableStatusStreamingTransport(
      ClientInfo clientInfo,
      String tableId,
      @Nullable ClusterInformation clusterInfo,
      @Nullable PeerInfo peerInfo,
      MethodInfo methodInfo,
      Status.Code code) {
    return getTableStatusStreamingTransport(
        clientInfo,
        tableId,
        Util.formatClusterIdMetricLabel(clusterInfo),
        Util.formatZoneIdMetricLabel(clusterInfo),
        peerInfo,
        methodInfo,
        code);
  }

  public Attributes getTableStatusStreamingTransport(
      ClientInfo clientInfo,
      String tableId,
      String clusterId,
      String zoneId,
      @Nullable PeerInfo peerInfo,
      MethodInfo methodInfo,
      Status.Code code) {
    TableAttrKey key =
        new TableAttrKey(
            TableAttrShape.STATUS_STREAMING_TRANSPORT,
            clientInfo,
            tableId,
            clusterId,
            zoneId,
            methodInfo.getName(),
            methodInfo.getStreaming(),
            code,
            Util.formatTransportType(peerInfo),
            Util.formatTransportRegion(peerInfo),
            Util.formatTransportZone(peerInfo),
            Util.formatTransportSubzone(peerInfo));
    return getOrBuildTable(key);
  }

  public Attributes getClientTransport(
      SessionPoolInfo poolInfo, @Nullable PeerInfo peerInfo, MethodInfo methodInfo) {
    TransportAttrKey key =
        new TransportAttrKey(
            poolInfo.getClientInfo(),
            poolInfo.getTypeLabel(),
            poolInfo.getName(),
            Util.formatTransportType(peerInfo),
            Util.formatTransportSubzone(peerInfo),
            methodInfo.getName());
    Attributes cached = transportCache.get(key);
    if (cached != null) {
      return cached;
    }
    return transportCache.putIfNotFull(key, buildTransportAttributes(key));
  }

  private Attributes getOrBuildTable(TableAttrKey key) {
    Attributes cached = tableCache.get(key);
    if (cached != null) {
      return cached;
    }
    return tableCache.putIfNotFull(key, buildTableAttributes(key));
  }

  private static Attributes buildTableAttributes(TableAttrKey key) {
    AttributesBuilder builder =
        Attributes.builder()
            .put(
                TableSchema.BIGTABLE_PROJECT_ID_KEY,
                key.clientInfo.getInstanceName().getProjectId())
            .put(TableSchema.INSTANCE_ID_KEY, key.clientInfo.getInstanceName().getInstanceId())
            .put(TableSchema.TABLE_ID_KEY, key.tableId)
            .put(TableSchema.CLUSTER_ID_KEY, key.clusterId)
            .put(TableSchema.ZONE_ID_KEY, key.zoneId)
            .put(MetricLabels.METHOD_KEY, key.methodName)
            .put(MetricLabels.APP_PROFILE_KEY, key.clientInfo.getAppProfileId())
            .put(MetricLabels.CLIENT_NAME, key.clientInfo.getClientName());

    switch (key.shape) {
      case BASE:
        break;
      case STATUS:
        builder.put(MetricLabels.STATUS_KEY, key.statusCode.name());
        break;
      case STATUS_STREAMING:
        builder
            .put(MetricLabels.STATUS_KEY, key.statusCode.name())
            .put(MetricLabels.STREAMING_KEY, key.streaming);
        break;
      case STATUS_STREAMING_TRANSPORT:
        builder
            .put(MetricLabels.STATUS_KEY, key.statusCode.name())
            .put(MetricLabels.STREAMING_KEY, key.streaming)
            .put(MetricLabels.TRANSPORT_TYPE, key.transportType)
            .put(MetricLabels.TRANSPORT_REGION, key.transportRegion)
            .put(MetricLabels.TRANSPORT_ZONE, key.transportZone)
            .put(MetricLabels.TRANSPORT_SUBZONE, key.transportSubzone);
        break;
    }
    return builder.build();
  }

  private static Attributes buildTransportAttributes(TransportAttrKey key) {
    return ClientSchema.INSTANCE
        .createResourceAttrs(key.clientInfo)
        .put(MetricLabels.SESSION_TYPE_KEY, key.sessionType)
        .put(MetricLabels.SESSION_NAME, key.sessionName)
        .put(MetricLabels.TRANSPORT_TYPE, key.transportType)
        .put(MetricLabels.AFE_LOCATION_KEY, key.afeLocation)
        .put(MetricLabels.METHOD_KEY, key.methodName)
        .build();
  }

  @VisibleForTesting
  public int getTableCacheSize() {
    return tableCache.size();
  }

  @VisibleForTesting
  public boolean isTableCacheFull() {
    return tableCache.isFull();
  }

  @VisibleForTesting
  public int getTransportCacheSize() {
    return transportCache.size();
  }

  @VisibleForTesting
  public boolean isTransportCacheFull() {
    return transportCache.isFull();
  }

  /**
   * Fixed-cap concurrent cache with lock-free reads and lock-free uncached fallback once full.
   *
   * <p>Insertions synchronize only while {@code !full} (at most {@code maxEntries} times over the
   * lifetime of the cache). Once {@code full} becomes {@code true}, misses return the freshly built
   * value immediately without acquiring any monitor or mutating the map.
   */
  static final class BoundedCache<K> {
    private final int maxEntries;
    private final ConcurrentHashMap<K, Attributes> map;
    private volatile boolean full;

    BoundedCache(int maxEntries) {
      Preconditions.checkArgument(maxEntries >= 0, "maxEntries must be >= 0");
      this.maxEntries = maxEntries;
      this.map = new ConcurrentHashMap<>();
      this.full = maxEntries == 0;
    }

    @Nullable
    Attributes get(K key) {
      return map.get(key);
    }

    Attributes putIfNotFull(K key, Attributes built) {
      if (full) {
        return built;
      }
      synchronized (this) {
        if (full) {
          return built;
        }
        Attributes existing = map.get(key);
        if (existing != null) {
          return existing;
        }
        if (map.size() >= maxEntries) {
          full = true;
          return built;
        }
        map.put(key, built);
        if (map.size() >= maxEntries) {
          full = true;
        }
        return built;
      }
    }

    int size() {
      return map.size();
    }

    boolean isFull() {
      return full;
    }
  }

  static final class TableAttrKey {
    final TableAttrShape shape;
    final ClientInfo clientInfo;
    final String tableId;
    final String clusterId;
    final String zoneId;
    final String methodName;
    final boolean streaming;
    @Nullable final Status.Code statusCode;
    @Nullable final String transportType;
    @Nullable final String transportRegion;
    @Nullable final String transportZone;
    @Nullable final String transportSubzone;

    TableAttrKey(
        TableAttrShape shape,
        ClientInfo clientInfo,
        String tableId,
        String clusterId,
        String zoneId,
        String methodName,
        boolean streaming,
        @Nullable Status.Code statusCode,
        @Nullable String transportType,
        @Nullable String transportRegion,
        @Nullable String transportZone,
        @Nullable String transportSubzone) {
      this.shape = shape;
      this.clientInfo = clientInfo;
      this.tableId = tableId;
      this.clusterId = clusterId;
      this.zoneId = zoneId;
      this.methodName = methodName;
      this.streaming = streaming;
      this.statusCode = statusCode;
      this.transportType = transportType;
      this.transportRegion = transportRegion;
      this.transportZone = transportZone;
      this.transportSubzone = transportSubzone;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof TableAttrKey)) {
        return false;
      }
      TableAttrKey other = (TableAttrKey) o;
      return shape == other.shape
          && streaming == other.streaming
          && statusCode == other.statusCode
          && (tableId == other.tableId || Objects.equals(tableId, other.tableId))
          && (methodName == other.methodName || Objects.equals(methodName, other.methodName))
          && (clusterId == other.clusterId || Objects.equals(clusterId, other.clusterId))
          && (zoneId == other.zoneId || Objects.equals(zoneId, other.zoneId))
          && (clientInfo == other.clientInfo || clientInfo.equals(other.clientInfo))
          && (transportType == other.transportType
              || Objects.equals(transportType, other.transportType))
          && (transportRegion == other.transportRegion
              || Objects.equals(transportRegion, other.transportRegion))
          && (transportZone == other.transportZone
              || Objects.equals(transportZone, other.transportZone))
          && (transportSubzone == other.transportSubzone
              || Objects.equals(transportSubzone, other.transportSubzone));
    }

    @Override
    public int hashCode() {
      int h = shape.ordinal();
      h = 31 * h + clientInfo.hashCode();
      h = 31 * h + (tableId != null ? tableId.hashCode() : 0);
      h = 31 * h + (clusterId != null ? clusterId.hashCode() : 0);
      h = 31 * h + (zoneId != null ? zoneId.hashCode() : 0);
      h = 31 * h + (methodName != null ? methodName.hashCode() : 0);
      h = 31 * h + (streaming ? 1231 : 1237);
      h = 31 * h + (statusCode != null ? statusCode.ordinal() : 0);
      if (shape == TableAttrShape.STATUS_STREAMING_TRANSPORT) {
        h = 31 * h + (transportType != null ? transportType.hashCode() : 0);
        h = 31 * h + (transportRegion != null ? transportRegion.hashCode() : 0);
        h = 31 * h + (transportZone != null ? transportZone.hashCode() : 0);
        h = 31 * h + (transportSubzone != null ? transportSubzone.hashCode() : 0);
      }
      return h;
    }
  }

  static final class TransportAttrKey {
    final ClientInfo clientInfo;
    final String sessionType;
    final String sessionName;
    final String transportType;
    final String afeLocation;
    final String methodName;

    TransportAttrKey(
        ClientInfo clientInfo,
        String sessionType,
        String sessionName,
        String transportType,
        String afeLocation,
        String methodName) {
      this.clientInfo = clientInfo;
      this.sessionType = sessionType;
      this.sessionName = sessionName;
      this.transportType = transportType;
      this.afeLocation = afeLocation;
      this.methodName = methodName;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof TransportAttrKey)) {
        return false;
      }
      TransportAttrKey other = (TransportAttrKey) o;
      return (sessionName == other.sessionName || Objects.equals(sessionName, other.sessionName))
          && (methodName == other.methodName || Objects.equals(methodName, other.methodName))
          && (afeLocation == other.afeLocation || Objects.equals(afeLocation, other.afeLocation))
          && (transportType == other.transportType
              || Objects.equals(transportType, other.transportType))
          && (sessionType == other.sessionType || Objects.equals(sessionType, other.sessionType))
          && (clientInfo == other.clientInfo || clientInfo.equals(other.clientInfo));
    }

    @Override
    public int hashCode() {
      int h = clientInfo.hashCode();
      h = 31 * h + (sessionType != null ? sessionType.hashCode() : 0);
      h = 31 * h + (sessionName != null ? sessionName.hashCode() : 0);
      h = 31 * h + (transportType != null ? transportType.hashCode() : 0);
      h = 31 * h + (afeLocation != null ? afeLocation.hashCode() : 0);
      h = 31 * h + (methodName != null ? methodName.hashCode() : 0);
      return h;
    }
  }
}

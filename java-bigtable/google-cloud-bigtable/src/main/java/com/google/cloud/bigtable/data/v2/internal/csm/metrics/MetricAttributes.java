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

import com.google.auto.value.AutoValue;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;

/**
 * A tree of cached, immutable OpenTelemetry {@link Attributes}. Fixed per-RPC labels (client,
 * method, table or session pool) are looked up once via {@link #forTable} or {@link #forSession},
 * and per-attempt dimensions (cluster, status, streaming, transport) are added via {@link #with}.
 *
 * <p>The whole tree shares one entry budget. Once it is used up, lookups that miss return an
 * uncached node without locking, so datapoints are never dropped.
 */
public final class MetricAttributes {
  static final int DEFAULT_MAX_ENTRIES = 4096;

  static final ClusterInformation UNKNOWN_CLUSTER =
      ClusterInformation.newBuilder().setClusterId("<unspecified>").setZoneId("global").build();

  private static final Label<TableKey> TABLE_BASE =
      new Label<TableKey>() {
        @Override
        void addAttributes(AttributesBuilder builder, TableKey key) {
          builder.putAll(ClientSchema.INSTANCE.createResourceAttrs(key.clientInfo()).build());
          builder.put(MetricLabels.METHOD_KEY, key.methodInfo().getName());
          builder.put(TableSchema.TABLE_ID_KEY, key.tableId());
        }
      };

  private static final Label<SessionKey> SESSION_BASE =
      new Label<SessionKey>() {
        @Override
        void addAttributes(AttributesBuilder builder, SessionKey key) {
          builder.putAll(
              ClientSchema.INSTANCE.createResourceAttrs(key.poolInfo().getClientInfo()).build());
          builder.put(MetricLabels.SESSION_TYPE_KEY, key.poolInfo().getTypeLabel());
          builder.put(MetricLabels.SESSION_NAME, key.poolInfo().getName());
          builder.put(MetricLabels.METHOD_KEY, key.methodInfo().getName());
        }
      };

  /** Accepts null or partially populated cluster info and fills in the defaults. */
  public static final Label<ClusterInformation> CLUSTER =
      new Label<ClusterInformation>() {
        @Override
        ClusterInformation normalize(@Nullable ClusterInformation cluster) {
          return normalizeClusterInfo(cluster);
        }

        @Override
        void addAttributes(AttributesBuilder builder, ClusterInformation cluster) {
          builder.put(TableSchema.CLUSTER_ID_KEY, cluster.getClusterId());
          builder.put(TableSchema.ZONE_ID_KEY, cluster.getZoneId());
        }
      };

  public static final Label<Status.Code> STATUS =
      new Label<Status.Code>() {
        @Override
        void addAttributes(AttributesBuilder builder, Status.Code code) {
          builder.put(MetricLabels.STATUS_KEY, code.name());
        }
      };

  public static final Label<Boolean> STREAMING =
      new Label<Boolean>() {
        @Override
        void addAttributes(AttributesBuilder builder, Boolean streaming) {
          builder.put(MetricLabels.STREAMING_KEY, streaming);
        }
      };

  /** Transport labels used by table metrics. */
  public static final Label<TransportInfo> TRANSPORT =
      new Label<TransportInfo>() {
        @Override
        void addAttributes(AttributesBuilder builder, TransportInfo transport) {
          builder.put(MetricLabels.TRANSPORT_TYPE, transport.getType());
          builder.put(MetricLabels.TRANSPORT_REGION, transport.getRegion());
          builder.put(MetricLabels.TRANSPORT_ZONE, transport.getZone());
          builder.put(MetricLabels.TRANSPORT_SUBZONE, transport.getSubzone());
        }
      };

  /** Transport labels used by session pool metrics. */
  public static final Label<TransportInfo> SESSION_TRANSPORT =
      new Label<TransportInfo>() {
        @Override
        void addAttributes(AttributesBuilder builder, TransportInfo transport) {
          builder.put(MetricLabels.TRANSPORT_TYPE, transport.getType());
          builder.put(MetricLabels.AFE_LOCATION_KEY, transport.getSubzone());
        }
      };

  @Nullable private final Label<?> label;
  private final Attributes attributes;
  private final Budget budget;
  private final ConcurrentHashMap<Object, MetricAttributes> children = new ConcurrentHashMap<>(4);

  /** Creates an empty root with the default entry budget. */
  public MetricAttributes() {
    this(DEFAULT_MAX_ENTRIES);
  }

  @VisibleForTesting
  MetricAttributes(int maxEntries) {
    this(null, Attributes.empty(), new Budget(maxEntries));
  }

  private MetricAttributes(@Nullable Label<?> label, Attributes attributes, Budget budget) {
    this.label = label;
    this.attributes = attributes;
    this.budget = budget;
  }

  /** Returns the attributes accumulated from the root down to this node. */
  public Attributes get() {
    return attributes;
  }

  /** Returns the base node for table metrics with fixed client, method, and table labels. */
  public MetricAttributes forTable(ClientInfo clientInfo, MethodInfo methodInfo, String tableId) {
    Preconditions.checkState(label == null, "forTable must be called on a root MetricAttributes");
    return with(
        TABLE_BASE, new AutoValue_MetricAttributes_TableKey(clientInfo, methodInfo, tableId));
  }

  /** Returns the base node for session metrics with fixed session pool and method labels. */
  public MetricAttributes forSession(SessionPoolInfo poolInfo, MethodInfo methodInfo) {
    Preconditions.checkState(label == null, "forSession must be called on a root MetricAttributes");
    return with(SESSION_BASE, new AutoValue_MetricAttributes_SessionKey(poolInfo, methodInfo));
  }

  /** Returns the child node that adds {@code label}'s attributes for {@code key}. */
  public <K> MetricAttributes with(Label<K> label, K key) {
    K normalized = label.normalize(key);
    MetricAttributes cached = children.get(normalized);
    if (cached != null && cached.label == label) {
      return cached;
    }
    AttributesBuilder builder = attributes.toBuilder();
    label.addAttributes(builder, normalized);
    MetricAttributes built = new MetricAttributes(label, builder.build(), budget);
    // A different label already owns this key, or the budget is used up: don't cache.
    if (cached != null || !budget.tryAcquire()) {
      return built;
    }
    MetricAttributes raced = children.putIfAbsent(normalized, built);
    if (raced == null) {
      return built;
    }
    budget.release();
    return raced.label == label ? raced : built;
  }

  /** One mutable layer of the tree: which attributes to add for a key. */
  public abstract static class Label<K> {
    private Label() {}

    /** Adds this layer's attributes for {@code key} to {@code builder}. */
    abstract void addAttributes(AttributesBuilder builder, K key);

    /** Cleans up the key before it is looked up. Returns it unchanged unless overridden. */
    K normalize(K key) {
      return key;
    }
  }

  @AutoValue
  abstract static class TableKey {
    abstract ClientInfo clientInfo();

    abstract MethodInfo methodInfo();

    abstract String tableId();
  }

  @AutoValue
  abstract static class SessionKey {
    abstract SessionPoolInfo poolInfo();

    abstract MethodInfo methodInfo();
  }

  /** Transport topology from {@link PeerInfo} without the high-cardinality {@code afe_id}. */
  @AutoValue
  public abstract static class TransportInfo {
    public static final TransportInfo UNKNOWN =
        new AutoValue_MetricAttributes_TransportInfo("unknown", "", "", "");

    public abstract String getType();

    public abstract String getRegion();

    public abstract String getZone();

    public abstract String getSubzone();

    public static TransportInfo from(@Nullable PeerInfo peerInfo) {
      if (peerInfo == null) {
        return UNKNOWN;
      }
      String type = Util.formatTransportType(peerInfo);
      String region = Util.formatTransportRegion(peerInfo);
      String zone = Util.formatTransportZone(peerInfo);
      String subzone = Util.formatTransportSubzone(peerInfo);
      if (UNKNOWN.getType().equals(type)
          && region.isEmpty()
          && zone.isEmpty()
          && subzone.isEmpty()) {
        return UNKNOWN;
      }
      return new AutoValue_MetricAttributes_TransportInfo(type, region, zone, subzone);
    }
  }

  static ClusterInformation normalizeClusterInfo(@Nullable ClusterInformation clusterInfo) {
    if (clusterInfo == null) {
      return UNKNOWN_CLUSTER;
    }
    boolean hasCluster = !clusterInfo.getClusterId().isEmpty();
    boolean hasZone = !clusterInfo.getZoneId().isEmpty();
    if (hasCluster && hasZone) {
      return clusterInfo;
    }
    if (!hasCluster && !hasZone) {
      return UNKNOWN_CLUSTER;
    }
    return ClusterInformation.newBuilder()
        .setClusterId(hasCluster ? clusterInfo.getClusterId() : "<unspecified>")
        .setZoneId(hasZone ? clusterInfo.getZoneId() : "global")
        .build();
  }

  /** Counts cached nodes across the whole tree. */
  private static final class Budget {
    private final int maxEntries;
    private final AtomicInteger used = new AtomicInteger();

    Budget(int maxEntries) {
      Preconditions.checkArgument(maxEntries >= 0, "maxEntries must be >= 0");
      this.maxEntries = maxEntries;
    }

    boolean tryAcquire() {
      while (true) {
        int current = used.get();
        if (current >= maxEntries) {
          return false;
        }
        if (used.compareAndSet(current, current + 1)) {
          return true;
        }
      }
    }

    void release() {
      used.decrementAndGet();
    }
  }
}

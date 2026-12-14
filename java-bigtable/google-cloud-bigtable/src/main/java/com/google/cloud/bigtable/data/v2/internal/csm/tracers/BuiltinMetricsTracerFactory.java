/*
 * Copyright 2022 Google LLC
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
package com.google.cloud.bigtable.data.v2.internal.csm.tracers;

import com.google.api.core.InternalApi;
import com.google.api.gax.tracing.ApiTracer;
import com.google.api.gax.tracing.ApiTracerFactory;
import com.google.api.gax.tracing.BaseApiTracerFactory;
import com.google.api.gax.tracing.SpanName;
import com.google.cloud.bigtable.data.v2.internal.csm.MetricRegistry.PublicRecorderRegistry;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.ClientInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.attributes.MethodInfo;
import com.google.cloud.bigtable.data.v2.internal.csm.metrics.MetricAttributes;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@link ApiTracerFactory} that will generate OpenTelemetry metrics by using the {@link ApiTracer}
 * api.
 */
@InternalApi("For internal use only")
public class BuiltinMetricsTracerFactory extends BaseApiTracerFactory {

  private static final int MAX_METHOD_INFO_CACHE_ENTRIES = 128;

  private final PublicRecorderRegistry recorder;
  private final ClientInfo clientInfo;
  private final MetricAttributes metricAttributes = new MetricAttributes();
  private final ConcurrentHashMap<SpanName, MethodInfo> unaryMethods = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<SpanName, MethodInfo> streamingMethods =
      new ConcurrentHashMap<>();
  private volatile boolean unaryCacheFull;
  private volatile boolean streamingCacheFull;

  public static BuiltinMetricsTracerFactory create(
      PublicRecorderRegistry recorder, ClientInfo clientInfo) {
    return new BuiltinMetricsTracerFactory(recorder, clientInfo);
  }

  BuiltinMetricsTracerFactory(PublicRecorderRegistry recorder, ClientInfo clientInfo) {
    this.recorder = recorder;
    this.clientInfo = clientInfo;
  }

  @Override
  public ApiTracer newTracer(ApiTracer parent, SpanName spanName, OperationType operationType) {
    boolean streaming = operationType == OperationType.ServerStreaming;
    MethodInfo methodInfo = resolveMethodInfo(spanName, streaming);
    return new BuiltinMetricsTracer(recorder, clientInfo, methodInfo, metricAttributes);
  }

  private MethodInfo resolveMethodInfo(SpanName spanName, boolean streaming) {
    ConcurrentHashMap<SpanName, MethodInfo> cache = streaming ? streamingMethods : unaryMethods;
    MethodInfo cached = cache.get(spanName);
    if (cached != null) {
      return cached;
    }
    MethodInfo built = MethodInfo.of(spanName.toString(), streaming);
    if (streaming ? streamingCacheFull : unaryCacheFull) {
      return built;
    }
    synchronized (cache) {
      if (streaming ? streamingCacheFull : unaryCacheFull) {
        return built;
      }
      MethodInfo existing = cache.get(spanName);
      if (existing != null) {
        return existing;
      }
      if (cache.size() >= MAX_METHOD_INFO_CACHE_ENTRIES) {
        if (streaming) {
          streamingCacheFull = true;
        } else {
          unaryCacheFull = true;
        }
        return built;
      }
      cache.put(spanName, built);
      if (cache.size() >= MAX_METHOD_INFO_CACHE_ENTRIES) {
        if (streaming) {
          streamingCacheFull = true;
        } else {
          unaryCacheFull = true;
        }
      }
      return built;
    }
  }
}

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.agentregistryendpoint.v1.stub;

import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationAgentsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationEndpointsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationMcpServersPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationEndpointRequest;
import com.google.cloud.agentregistryendpoint.v1.GetAiApplicationMcpServerRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationAgentsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationEndpointsResponse;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersRequest;
import com.google.cloud.agentregistryendpoint.v1.ListAiApplicationMcpServersResponse;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the AgentRegistryEndpoint service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class AgentRegistryEndpointStub implements BackgroundResource {

  public UnaryCallable<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerCallable() {
    throw new UnsupportedOperationException("Not implemented: getAiApplicationMcpServerCallable()");
  }

  public UnaryCallable<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointCallable() {
    throw new UnsupportedOperationException("Not implemented: getAiApplicationEndpointCallable()");
  }

  public UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listAiApplicationAgentsPagedCallable()");
  }

  public UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsCallable() {
    throw new UnsupportedOperationException("Not implemented: listAiApplicationAgentsCallable()");
  }

  public UnaryCallable<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listAiApplicationMcpServersPagedCallable()");
  }

  public UnaryCallable<ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listAiApplicationMcpServersCallable()");
  }

  public UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listAiApplicationEndpointsPagedCallable()");
  }

  public UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listAiApplicationEndpointsCallable()");
  }

  @Override
  public abstract void close();
}

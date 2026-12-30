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

package com.google.cloud.agentregistryendpoint.v1;

import com.google.api.core.BetaApi;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointGrpc.AgentRegistryEndpointImplBase;
import com.google.protobuf.AbstractMessage;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import javax.annotation.Generated;

@BetaApi
@Generated("by gapic-generator-java")
public class MockAgentRegistryEndpointImpl extends AgentRegistryEndpointImplBase {
  private List<AbstractMessage> requests;
  private Queue<Object> responses;

  public MockAgentRegistryEndpointImpl() {
    requests = new ArrayList<>();
    responses = new LinkedList<>();
  }

  public List<AbstractMessage> getRequests() {
    return requests;
  }

  public void addResponse(AbstractMessage response) {
    responses.add(response);
  }

  public void setResponses(List<AbstractMessage> responses) {
    this.responses = new LinkedList<Object>(responses);
  }

  public void addException(Exception exception) {
    responses.add(exception);
  }

  public void reset() {
    requests = new ArrayList<>();
    responses = new LinkedList<>();
  }

  @Override
  public void getAiApplicationMcpServer(
      GetAiApplicationMcpServerRequest request, StreamObserver<McpServer> responseObserver) {
    Object response = responses.poll();
    if (response instanceof McpServer) {
      requests.add(request);
      responseObserver.onNext(((McpServer) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method GetAiApplicationMcpServer, expected %s"
                      + " or %s",
                  response == null ? "null" : response.getClass().getName(),
                  McpServer.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void getAiApplicationEndpoint(
      GetAiApplicationEndpointRequest request, StreamObserver<Endpoint> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Endpoint) {
      requests.add(request);
      responseObserver.onNext(((Endpoint) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method GetAiApplicationEndpoint, expected %s"
                      + " or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Endpoint.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listAiApplicationAgents(
      ListAiApplicationAgentsRequest request,
      StreamObserver<ListAiApplicationAgentsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListAiApplicationAgentsResponse) {
      requests.add(request);
      responseObserver.onNext(((ListAiApplicationAgentsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListAiApplicationAgents, expected %s or"
                      + " %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListAiApplicationAgentsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listAiApplicationMcpServers(
      ListAiApplicationMcpServersRequest request,
      StreamObserver<ListAiApplicationMcpServersResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListAiApplicationMcpServersResponse) {
      requests.add(request);
      responseObserver.onNext(((ListAiApplicationMcpServersResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListAiApplicationMcpServers, expected"
                      + " %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListAiApplicationMcpServersResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listAiApplicationEndpoints(
      ListAiApplicationEndpointsRequest request,
      StreamObserver<ListAiApplicationEndpointsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListAiApplicationEndpointsResponse) {
      requests.add(request);
      responseObserver.onNext(((ListAiApplicationEndpointsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListAiApplicationEndpoints, expected %s"
                      + " or %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListAiApplicationEndpointsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }
}

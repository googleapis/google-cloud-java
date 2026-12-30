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

import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationAgentsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationEndpointsPagedResponse;
import static com.google.cloud.agentregistryendpoint.v1.AgentRegistryEndpointClient.ListAiApplicationMcpServersPagedResponse;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.cloud.agentregistry.v1.Agent;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.Interface;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.common.collect.Lists;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Struct;
import com.google.protobuf.Timestamp;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class AgentRegistryEndpointClientTest {
  private static MockAgentRegistryEndpoint mockAgentRegistryEndpoint;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private AgentRegistryEndpointClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockAgentRegistryEndpoint = new MockAgentRegistryEndpoint();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(),
            Arrays.<MockGrpcService>asList(mockAgentRegistryEndpoint));
    mockServiceHelper.start();
  }

  @AfterClass
  public static void stopServer() {
    mockServiceHelper.stop();
  }

  @Before
  public void setUp() throws IOException {
    mockServiceHelper.reset();
    channelProvider = mockServiceHelper.createChannelProvider();
    AgentRegistryEndpointSettings settings =
        AgentRegistryEndpointSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = AgentRegistryEndpointClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void getAiApplicationMcpServerTest() throws Exception {
    McpServer expectedResponse =
        McpServer.newBuilder()
            .setName("name3373707")
            .setMcpServerId("mcpServerId298140536")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .addAllInterfaces(new ArrayList<Interface>())
            .addAllTools(new ArrayList<McpServer.Tool>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .putAllAttributes(new HashMap<String, Struct>())
            .build();
    mockAgentRegistryEndpoint.addResponse(expectedResponse);

    String name = "name3373707";

    McpServer actualResponse = client.getAiApplicationMcpServer(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockAgentRegistryEndpoint.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAiApplicationMcpServerRequest actualRequest =
        ((GetAiApplicationMcpServerRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAiApplicationMcpServerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockAgentRegistryEndpoint.addException(exception);

    try {
      String name = "name3373707";
      client.getAiApplicationMcpServer(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAiApplicationEndpointTest() throws Exception {
    Endpoint expectedResponse =
        Endpoint.newBuilder()
            .setName("name3373707")
            .setEndpointId("endpointId-1837754992")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .addAllInterfaces(new ArrayList<Interface>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .putAllAttributes(new HashMap<String, Struct>())
            .build();
    mockAgentRegistryEndpoint.addResponse(expectedResponse);

    String name = "name3373707";

    Endpoint actualResponse = client.getAiApplicationEndpoint(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockAgentRegistryEndpoint.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetAiApplicationEndpointRequest actualRequest =
        ((GetAiApplicationEndpointRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getAiApplicationEndpointExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockAgentRegistryEndpoint.addException(exception);

    try {
      String name = "name3373707";
      client.getAiApplicationEndpoint(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAiApplicationAgentsTest() throws Exception {
    Agent responsesElement = Agent.newBuilder().build();
    ListAiApplicationAgentsResponse expectedResponse =
        ListAiApplicationAgentsResponse.newBuilder()
            .setNextPageToken("")
            .addAllAgents(Arrays.asList(responsesElement))
            .build();
    mockAgentRegistryEndpoint.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListAiApplicationAgentsPagedResponse pagedListResponse = client.listAiApplicationAgents(parent);

    List<Agent> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getAgentsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockAgentRegistryEndpoint.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListAiApplicationAgentsRequest actualRequest =
        ((ListAiApplicationAgentsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listAiApplicationAgentsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockAgentRegistryEndpoint.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listAiApplicationAgents(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAiApplicationMcpServersTest() throws Exception {
    McpServer responsesElement = McpServer.newBuilder().build();
    ListAiApplicationMcpServersResponse expectedResponse =
        ListAiApplicationMcpServersResponse.newBuilder()
            .setNextPageToken("")
            .addAllMcpServers(Arrays.asList(responsesElement))
            .build();
    mockAgentRegistryEndpoint.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListAiApplicationMcpServersPagedResponse pagedListResponse =
        client.listAiApplicationMcpServers(parent);

    List<McpServer> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getMcpServersList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockAgentRegistryEndpoint.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListAiApplicationMcpServersRequest actualRequest =
        ((ListAiApplicationMcpServersRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listAiApplicationMcpServersExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockAgentRegistryEndpoint.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listAiApplicationMcpServers(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAiApplicationEndpointsTest() throws Exception {
    Endpoint responsesElement = Endpoint.newBuilder().build();
    ListAiApplicationEndpointsResponse expectedResponse =
        ListAiApplicationEndpointsResponse.newBuilder()
            .setNextPageToken("")
            .addAllEndpoints(Arrays.asList(responsesElement))
            .build();
    mockAgentRegistryEndpoint.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListAiApplicationEndpointsPagedResponse pagedListResponse =
        client.listAiApplicationEndpoints(parent);

    List<Endpoint> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getEndpointsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockAgentRegistryEndpoint.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListAiApplicationEndpointsRequest actualRequest =
        ((ListAiApplicationEndpointsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listAiApplicationEndpointsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockAgentRegistryEndpoint.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listAiApplicationEndpoints(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

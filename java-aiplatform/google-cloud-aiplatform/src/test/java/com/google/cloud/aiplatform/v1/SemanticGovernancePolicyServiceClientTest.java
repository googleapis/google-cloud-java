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

package com.google.cloud.aiplatform.v1;

import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListLocationsPagedResponse;
import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListSemanticGovernancePoliciesPagedResponse;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.common.collect.Lists;
import com.google.iam.v1.AuditConfig;
import com.google.iam.v1.Binding;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.GetPolicyOptions;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.protobuf.Timestamp;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class SemanticGovernancePolicyServiceClientTest {
  private static MockIAMPolicy mockIAMPolicy;
  private static MockLocations mockLocations;
  private static MockSemanticGovernancePolicyService mockSemanticGovernancePolicyService;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private SemanticGovernancePolicyServiceClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockSemanticGovernancePolicyService = new MockSemanticGovernancePolicyService();
    mockLocations = new MockLocations();
    mockIAMPolicy = new MockIAMPolicy();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(),
            Arrays.<MockGrpcService>asList(
                mockSemanticGovernancePolicyService, mockLocations, mockIAMPolicy));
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
    SemanticGovernancePolicyServiceSettings settings =
        SemanticGovernancePolicyServiceSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = SemanticGovernancePolicyServiceClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void createSemanticGovernancePolicyTest() throws Exception {
    SemanticGovernancePolicy expectedResponse =
        SemanticGovernancePolicy.newBuilder()
            .setName(
                SemanticGovernancePolicyName.of(
                        "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
                    .toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .setNaturalLanguageConstraint("naturalLanguageConstraint1662104414")
            .setAgent("agent92750597")
            .addAllMcpTools(new ArrayList<SemanticGovernancePolicy.McpTool>())
            .setAgentIdentity("agentIdentity1487749859")
            .setAgentResponseCustomization(AgentResponseCustomization.newBuilder().build())
            .setDryRun(true)
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createSemanticGovernancePolicyTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSemanticGovernancePolicyService.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
    SemanticGovernancePolicy semanticGovernancePolicy =
        SemanticGovernancePolicy.newBuilder().build();
    String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";

    SemanticGovernancePolicy actualResponse =
        client
            .createSemanticGovernancePolicyAsync(
                parent, semanticGovernancePolicy, semanticGovernancePolicyId)
            .get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSemanticGovernancePolicyRequest actualRequest =
        ((CreateSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(semanticGovernancePolicy, actualRequest.getSemanticGovernancePolicy());
    Assert.assertEquals(semanticGovernancePolicyId, actualRequest.getSemanticGovernancePolicyId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSemanticGovernancePolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      SemanticGovernancePolicy semanticGovernancePolicy =
          SemanticGovernancePolicy.newBuilder().build();
      String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";
      client
          .createSemanticGovernancePolicyAsync(
              parent, semanticGovernancePolicy, semanticGovernancePolicyId)
          .get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createSemanticGovernancePolicyTest2() throws Exception {
    SemanticGovernancePolicy expectedResponse =
        SemanticGovernancePolicy.newBuilder()
            .setName(
                SemanticGovernancePolicyName.of(
                        "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
                    .toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .setNaturalLanguageConstraint("naturalLanguageConstraint1662104414")
            .setAgent("agent92750597")
            .addAllMcpTools(new ArrayList<SemanticGovernancePolicy.McpTool>())
            .setAgentIdentity("agentIdentity1487749859")
            .setAgentResponseCustomization(AgentResponseCustomization.newBuilder().build())
            .setDryRun(true)
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createSemanticGovernancePolicyTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSemanticGovernancePolicyService.addResponse(resultOperation);

    String parent = "parent-995424086";
    SemanticGovernancePolicy semanticGovernancePolicy =
        SemanticGovernancePolicy.newBuilder().build();
    String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";

    SemanticGovernancePolicy actualResponse =
        client
            .createSemanticGovernancePolicyAsync(
                parent, semanticGovernancePolicy, semanticGovernancePolicyId)
            .get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSemanticGovernancePolicyRequest actualRequest =
        ((CreateSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(semanticGovernancePolicy, actualRequest.getSemanticGovernancePolicy());
    Assert.assertEquals(semanticGovernancePolicyId, actualRequest.getSemanticGovernancePolicyId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSemanticGovernancePolicyExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      String parent = "parent-995424086";
      SemanticGovernancePolicy semanticGovernancePolicy =
          SemanticGovernancePolicy.newBuilder().build();
      String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";
      client
          .createSemanticGovernancePolicyAsync(
              parent, semanticGovernancePolicy, semanticGovernancePolicyId)
          .get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getSemanticGovernancePolicyTest() throws Exception {
    SemanticGovernancePolicy expectedResponse =
        SemanticGovernancePolicy.newBuilder()
            .setName(
                SemanticGovernancePolicyName.of(
                        "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
                    .toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .setNaturalLanguageConstraint("naturalLanguageConstraint1662104414")
            .setAgent("agent92750597")
            .addAllMcpTools(new ArrayList<SemanticGovernancePolicy.McpTool>())
            .setAgentIdentity("agentIdentity1487749859")
            .setAgentResponseCustomization(AgentResponseCustomization.newBuilder().build())
            .setDryRun(true)
            .build();
    mockSemanticGovernancePolicyService.addResponse(expectedResponse);

    SemanticGovernancePolicyName name =
        SemanticGovernancePolicyName.of("[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");

    SemanticGovernancePolicy actualResponse = client.getSemanticGovernancePolicy(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSemanticGovernancePolicyRequest actualRequest =
        ((GetSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSemanticGovernancePolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      SemanticGovernancePolicyName name =
          SemanticGovernancePolicyName.of(
              "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");
      client.getSemanticGovernancePolicy(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSemanticGovernancePolicyTest2() throws Exception {
    SemanticGovernancePolicy expectedResponse =
        SemanticGovernancePolicy.newBuilder()
            .setName(
                SemanticGovernancePolicyName.of(
                        "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
                    .toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .setNaturalLanguageConstraint("naturalLanguageConstraint1662104414")
            .setAgent("agent92750597")
            .addAllMcpTools(new ArrayList<SemanticGovernancePolicy.McpTool>())
            .setAgentIdentity("agentIdentity1487749859")
            .setAgentResponseCustomization(AgentResponseCustomization.newBuilder().build())
            .setDryRun(true)
            .build();
    mockSemanticGovernancePolicyService.addResponse(expectedResponse);

    String name = "name3373707";

    SemanticGovernancePolicy actualResponse = client.getSemanticGovernancePolicy(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSemanticGovernancePolicyRequest actualRequest =
        ((GetSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSemanticGovernancePolicyExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      String name = "name3373707";
      client.getSemanticGovernancePolicy(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSemanticGovernancePoliciesTest() throws Exception {
    SemanticGovernancePolicy responsesElement = SemanticGovernancePolicy.newBuilder().build();
    ListSemanticGovernancePoliciesResponse expectedResponse =
        ListSemanticGovernancePoliciesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSemanticGovernancePolicies(Arrays.asList(responsesElement))
            .build();
    mockSemanticGovernancePolicyService.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    ListSemanticGovernancePoliciesPagedResponse pagedListResponse =
        client.listSemanticGovernancePolicies(parent);

    List<SemanticGovernancePolicy> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSemanticGovernancePoliciesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSemanticGovernancePoliciesRequest actualRequest =
        ((ListSemanticGovernancePoliciesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSemanticGovernancePoliciesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.listSemanticGovernancePolicies(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSemanticGovernancePoliciesTest2() throws Exception {
    SemanticGovernancePolicy responsesElement = SemanticGovernancePolicy.newBuilder().build();
    ListSemanticGovernancePoliciesResponse expectedResponse =
        ListSemanticGovernancePoliciesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSemanticGovernancePolicies(Arrays.asList(responsesElement))
            .build();
    mockSemanticGovernancePolicyService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListSemanticGovernancePoliciesPagedResponse pagedListResponse =
        client.listSemanticGovernancePolicies(parent);

    List<SemanticGovernancePolicy> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSemanticGovernancePoliciesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSemanticGovernancePoliciesRequest actualRequest =
        ((ListSemanticGovernancePoliciesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSemanticGovernancePoliciesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listSemanticGovernancePolicies(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateSemanticGovernancePolicyTest() throws Exception {
    SemanticGovernancePolicy expectedResponse =
        SemanticGovernancePolicy.newBuilder()
            .setName(
                SemanticGovernancePolicyName.of(
                        "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
                    .toString())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .setDisplayName("displayName1714148973")
            .setDescription("description-1724546052")
            .setNaturalLanguageConstraint("naturalLanguageConstraint1662104414")
            .setAgent("agent92750597")
            .addAllMcpTools(new ArrayList<SemanticGovernancePolicy.McpTool>())
            .setAgentIdentity("agentIdentity1487749859")
            .setAgentResponseCustomization(AgentResponseCustomization.newBuilder().build())
            .setDryRun(true)
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("updateSemanticGovernancePolicyTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSemanticGovernancePolicyService.addResponse(resultOperation);

    SemanticGovernancePolicy semanticGovernancePolicy =
        SemanticGovernancePolicy.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    SemanticGovernancePolicy actualResponse =
        client.updateSemanticGovernancePolicyAsync(semanticGovernancePolicy, updateMask).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateSemanticGovernancePolicyRequest actualRequest =
        ((UpdateSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(semanticGovernancePolicy, actualRequest.getSemanticGovernancePolicy());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateSemanticGovernancePolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      SemanticGovernancePolicy semanticGovernancePolicy =
          SemanticGovernancePolicy.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateSemanticGovernancePolicyAsync(semanticGovernancePolicy, updateMask).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteSemanticGovernancePolicyTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteSemanticGovernancePolicyTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSemanticGovernancePolicyService.addResponse(resultOperation);

    SemanticGovernancePolicyName name =
        SemanticGovernancePolicyName.of("[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");

    client.deleteSemanticGovernancePolicyAsync(name).get();

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSemanticGovernancePolicyRequest actualRequest =
        ((DeleteSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSemanticGovernancePolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      SemanticGovernancePolicyName name =
          SemanticGovernancePolicyName.of(
              "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");
      client.deleteSemanticGovernancePolicyAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteSemanticGovernancePolicyTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteSemanticGovernancePolicyTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSemanticGovernancePolicyService.addResponse(resultOperation);

    String name = "name3373707";

    client.deleteSemanticGovernancePolicyAsync(name).get();

    List<AbstractMessage> actualRequests = mockSemanticGovernancePolicyService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSemanticGovernancePolicyRequest actualRequest =
        ((DeleteSemanticGovernancePolicyRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSemanticGovernancePolicyExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSemanticGovernancePolicyService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteSemanticGovernancePolicyAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void listLocationsTest() throws Exception {
    Location responsesElement = Location.newBuilder().build();
    ListLocationsResponse expectedResponse =
        ListLocationsResponse.newBuilder()
            .setNextPageToken("")
            .addAllLocations(Arrays.asList(responsesElement))
            .build();
    mockLocations.addResponse(expectedResponse);

    ListLocationsRequest request =
        ListLocationsRequest.newBuilder()
            .setName("name3373707")
            .setFilter("filter-1274492040")
            .setPageSize(883849137)
            .setPageToken("pageToken873572522")
            .build();

    ListLocationsPagedResponse pagedListResponse = client.listLocations(request);

    List<Location> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getLocationsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockLocations.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListLocationsRequest actualRequest = ((ListLocationsRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getFilter(), actualRequest.getFilter());
    Assert.assertEquals(request.getPageSize(), actualRequest.getPageSize());
    Assert.assertEquals(request.getPageToken(), actualRequest.getPageToken());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listLocationsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLocations.addException(exception);

    try {
      ListLocationsRequest request =
          ListLocationsRequest.newBuilder()
              .setName("name3373707")
              .setFilter("filter-1274492040")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      client.listLocations(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getLocationTest() throws Exception {
    Location expectedResponse =
        Location.newBuilder()
            .setName("name3373707")
            .setLocationId("locationId1541836720")
            .setDisplayName("displayName1714148973")
            .putAllLabels(new HashMap<String, String>())
            .setMetadata(Any.newBuilder().build())
            .build();
    mockLocations.addResponse(expectedResponse);

    GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();

    Location actualResponse = client.getLocation(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLocations.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetLocationRequest actualRequest = ((GetLocationRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getLocationExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLocations.addException(exception);

    try {
      GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
      client.getLocation(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void setIamPolicyTest() throws Exception {
    Policy expectedResponse =
        Policy.newBuilder()
            .setVersion(351608024)
            .addAllBindings(new ArrayList<Binding>())
            .addAllAuditConfigs(new ArrayList<AuditConfig>())
            .setEtag(ByteString.EMPTY)
            .build();
    mockIAMPolicy.addResponse(expectedResponse);

    SetIamPolicyRequest request =
        SetIamPolicyRequest.newBuilder()
            .setResource(
                EndpointName.ofProjectLocationEndpointName("[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                    .toString())
            .setPolicy(Policy.newBuilder().build())
            .setUpdateMask(FieldMask.newBuilder().build())
            .build();

    Policy actualResponse = client.setIamPolicy(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockIAMPolicy.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SetIamPolicyRequest actualRequest = ((SetIamPolicyRequest) actualRequests.get(0));

    Assert.assertEquals(request.getResource(), actualRequest.getResource());
    Assert.assertEquals(request.getPolicy(), actualRequest.getPolicy());
    Assert.assertEquals(request.getUpdateMask(), actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void setIamPolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockIAMPolicy.addException(exception);

    try {
      SetIamPolicyRequest request =
          SetIamPolicyRequest.newBuilder()
              .setResource(
                  EndpointName.ofProjectLocationEndpointName(
                          "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                      .toString())
              .setPolicy(Policy.newBuilder().build())
              .setUpdateMask(FieldMask.newBuilder().build())
              .build();
      client.setIamPolicy(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getIamPolicyTest() throws Exception {
    Policy expectedResponse =
        Policy.newBuilder()
            .setVersion(351608024)
            .addAllBindings(new ArrayList<Binding>())
            .addAllAuditConfigs(new ArrayList<AuditConfig>())
            .setEtag(ByteString.EMPTY)
            .build();
    mockIAMPolicy.addResponse(expectedResponse);

    GetIamPolicyRequest request =
        GetIamPolicyRequest.newBuilder()
            .setResource(
                EndpointName.ofProjectLocationEndpointName("[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                    .toString())
            .setOptions(GetPolicyOptions.newBuilder().build())
            .build();

    Policy actualResponse = client.getIamPolicy(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockIAMPolicy.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetIamPolicyRequest actualRequest = ((GetIamPolicyRequest) actualRequests.get(0));

    Assert.assertEquals(request.getResource(), actualRequest.getResource());
    Assert.assertEquals(request.getOptions(), actualRequest.getOptions());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getIamPolicyExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockIAMPolicy.addException(exception);

    try {
      GetIamPolicyRequest request =
          GetIamPolicyRequest.newBuilder()
              .setResource(
                  EndpointName.ofProjectLocationEndpointName(
                          "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                      .toString())
              .setOptions(GetPolicyOptions.newBuilder().build())
              .build();
      client.getIamPolicy(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void testIamPermissionsTest() throws Exception {
    TestIamPermissionsResponse expectedResponse =
        TestIamPermissionsResponse.newBuilder().addAllPermissions(new ArrayList<String>()).build();
    mockIAMPolicy.addResponse(expectedResponse);

    TestIamPermissionsRequest request =
        TestIamPermissionsRequest.newBuilder()
            .setResource(
                EndpointName.ofProjectLocationEndpointName("[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                    .toString())
            .addAllPermissions(new ArrayList<String>())
            .build();

    TestIamPermissionsResponse actualResponse = client.testIamPermissions(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockIAMPolicy.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    TestIamPermissionsRequest actualRequest = ((TestIamPermissionsRequest) actualRequests.get(0));

    Assert.assertEquals(request.getResource(), actualRequest.getResource());
    Assert.assertEquals(request.getPermissionsList(), actualRequest.getPermissionsList());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void testIamPermissionsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockIAMPolicy.addException(exception);

    try {
      TestIamPermissionsRequest request =
          TestIamPermissionsRequest.newBuilder()
              .setResource(
                  EndpointName.ofProjectLocationEndpointName(
                          "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
                      .toString())
              .addAllPermissions(new ArrayList<String>())
              .build();
      client.testIamPermissions(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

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

package com.google.ads.admanager.v1;

import static com.google.ads.admanager.v1.ProposalLineItemServiceClient.ListProposalLineItemsPagedResponse;

import com.google.ads.admanager.v1.stub.HttpJsonProposalLineItemServiceStub;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.testing.MockHttpService;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.testing.FakeStatusCode;
import com.google.common.collect.Lists;
import com.google.protobuf.Duration;
import com.google.protobuf.FieldMask;
import com.google.protobuf.Timestamp;
import com.google.type.Money;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class ProposalLineItemServiceClientTest {
  private static MockHttpService mockService;
  private static ProposalLineItemServiceClient client;

  @BeforeClass
  public static void startStaticServer() throws IOException {
    mockService =
        new MockHttpService(
            HttpJsonProposalLineItemServiceStub.getMethodDescriptors(),
            ProposalLineItemServiceSettings.getDefaultEndpoint());
    ProposalLineItemServiceSettings settings =
        ProposalLineItemServiceSettings.newBuilder()
            .setTransportChannelProvider(
                ProposalLineItemServiceSettings.defaultHttpJsonTransportProviderBuilder()
                    .setHttpTransport(mockService)
                    .build())
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = ProposalLineItemServiceClient.create(settings);
  }

  @AfterClass
  public static void stopServer() {
    client.close();
  }

  @Before
  public void setUp() {}

  @After
  public void tearDown() throws Exception {
    mockService.reset();
  }

  @Test
  public void getProposalLineItemTest() throws Exception {
    ProposalLineItem expectedResponse =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    ProposalLineItemName name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]");

    ProposalLineItem actualResponse = client.getProposalLineItem(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void getProposalLineItemExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      ProposalLineItemName name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]");
      client.getProposalLineItem(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getProposalLineItemTest2() throws Exception {
    ProposalLineItem expectedResponse =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name = "networks/network-3809/proposalLineItems/proposalLineItem-3809";

    ProposalLineItem actualResponse = client.getProposalLineItem(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void getProposalLineItemExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name = "networks/network-3809/proposalLineItems/proposalLineItem-3809";
      client.getProposalLineItem(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listProposalLineItemsTest() throws Exception {
    ProposalLineItem responsesElement = ProposalLineItem.newBuilder().build();
    ListProposalLineItemsResponse expectedResponse =
        ListProposalLineItemsResponse.newBuilder()
            .setNextPageToken("")
            .addAllProposalLineItems(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");

    ListProposalLineItemsPagedResponse pagedListResponse = client.listProposalLineItems(parent);

    List<ProposalLineItem> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getProposalLineItemsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void listProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      client.listProposalLineItems(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listProposalLineItemsTest2() throws Exception {
    ProposalLineItem responsesElement = ProposalLineItem.newBuilder().build();
    ListProposalLineItemsResponse expectedResponse =
        ListProposalLineItemsResponse.newBuilder()
            .setNextPageToken("")
            .addAllProposalLineItems(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";

    ListProposalLineItemsPagedResponse pagedListResponse = client.listProposalLineItems(parent);

    List<ProposalLineItem> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getProposalLineItemsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void listProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      client.listProposalLineItems(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createProposalLineItemTest() throws Exception {
    ProposalLineItem expectedResponse =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();

    ProposalLineItem actualResponse = client.createProposalLineItem(parent, proposalLineItem);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void createProposalLineItemExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();
      client.createProposalLineItem(parent, proposalLineItem);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createProposalLineItemTest2() throws Exception {
    ProposalLineItem expectedResponse =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();

    ProposalLineItem actualResponse = client.createProposalLineItem(parent, proposalLineItem);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void createProposalLineItemExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();
      client.createProposalLineItem(parent, proposalLineItem);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchCreateProposalLineItemsTest() throws Exception {
    BatchCreateProposalLineItemsResponse expectedResponse =
        BatchCreateProposalLineItemsResponse.newBuilder()
            .addAllProposalLineItems(new ArrayList<ProposalLineItem>())
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<CreateProposalLineItemRequest> requests = new ArrayList<>();

    BatchCreateProposalLineItemsResponse actualResponse =
        client.batchCreateProposalLineItems(parent, requests);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchCreateProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<CreateProposalLineItemRequest> requests = new ArrayList<>();
      client.batchCreateProposalLineItems(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchCreateProposalLineItemsTest2() throws Exception {
    BatchCreateProposalLineItemsResponse expectedResponse =
        BatchCreateProposalLineItemsResponse.newBuilder()
            .addAllProposalLineItems(new ArrayList<ProposalLineItem>())
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<CreateProposalLineItemRequest> requests = new ArrayList<>();

    BatchCreateProposalLineItemsResponse actualResponse =
        client.batchCreateProposalLineItems(parent, requests);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchCreateProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<CreateProposalLineItemRequest> requests = new ArrayList<>();
      client.batchCreateProposalLineItems(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateProposalLineItemTest() throws Exception {
    ProposalLineItem expectedResponse =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    ProposalLineItem proposalLineItem =
        ProposalLineItem.newBuilder()
            .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
            .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
            .setDisplayName("displayName1714148973")
            .setStartTime(Timestamp.newBuilder().build())
            .setEndTime(Timestamp.newBuilder().build())
            .setNotes("notes105008833")
            .setArchived(true)
            .setGoal(Goal.newBuilder().build())
            .addAllSecondaryGoals(new ArrayList<Goal>())
            .setContractedUnitsBought(-424175607)
            .setMaxVideoCreativeDuration(Duration.newBuilder().build())
            .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
            .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
            .setLineItemPriority(107838533)
            .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
            .setTargeting(Targeting.newBuilder().build())
            .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .setEnabledForSameAdvertiserException(true)
            .setSold(true)
            .setNetRate(Money.newBuilder().build())
            .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
            .setStats(ProposalLineItemStats.newBuilder().build())
            .setLastReservationTime(Timestamp.newBuilder().build())
            .addAllAllowedFormats(new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
            .setAdditionalTerms("additionalTerms-128556640")
            .setGrpSettings(GrpSettings.newBuilder().build())
            .setEstimatedMinimumImpressions(-1341091754)
            .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
            .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
            .setPauseReason("pauseReason-1848650790")
            .setUpdateTime(Timestamp.newBuilder().build())
            .build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    ProposalLineItem actualResponse = client.updateProposalLineItem(proposalLineItem, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void updateProposalLineItemExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      ProposalLineItem proposalLineItem =
          ProposalLineItem.newBuilder()
              .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
              .setProposal(ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]").toString())
              .setDisplayName("displayName1714148973")
              .setStartTime(Timestamp.newBuilder().build())
              .setEndTime(Timestamp.newBuilder().build())
              .setNotes("notes105008833")
              .setArchived(true)
              .setGoal(Goal.newBuilder().build())
              .addAllSecondaryGoals(new ArrayList<Goal>())
              .setContractedUnitsBought(-424175607)
              .setMaxVideoCreativeDuration(Duration.newBuilder().build())
              .addAllFrequencyCaps(new ArrayList<FrequencyCap>())
              .setLineItem(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
              .setLineItemPriority(107838533)
              .addAllCreativePlaceholders(new ArrayList<CreativePlaceholder>())
              .setTargeting(Targeting.newBuilder().build())
              .addAllCustomFieldValues(new ArrayList<CustomFieldValue>())
              .addAllAppliedLabels(new ArrayList<AppliedLabel>())
              .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
              .setEnabledForSameAdvertiserException(true)
              .setSold(true)
              .setNetRate(Money.newBuilder().build())
              .setDeliveryIndicator(DeliveryIndicator.newBuilder().build())
              .setStats(ProposalLineItemStats.newBuilder().build())
              .setLastReservationTime(Timestamp.newBuilder().build())
              .addAllAllowedFormats(
                  new ArrayList<LineItemAllowedFormatEnum.LineItemAllowedFormat>())
              .setAdditionalTerms("additionalTerms-128556640")
              .setGrpSettings(GrpSettings.newBuilder().build())
              .setEstimatedMinimumImpressions(-1341091754)
              .setThirdPartyMeasurementSettings(ThirdPartyMeasurementSettings.newBuilder().build())
              .setMakegoodInfo(ProposalLineItemMakegoodInfo.newBuilder().build())
              .setPauseReason("pauseReason-1848650790")
              .setUpdateTime(Timestamp.newBuilder().build())
              .build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateProposalLineItem(proposalLineItem, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUpdateProposalLineItemsTest() throws Exception {
    BatchUpdateProposalLineItemsResponse expectedResponse =
        BatchUpdateProposalLineItemsResponse.newBuilder()
            .addAllProposalLineItems(new ArrayList<ProposalLineItem>())
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<UpdateProposalLineItemRequest> requests = new ArrayList<>();

    BatchUpdateProposalLineItemsResponse actualResponse =
        client.batchUpdateProposalLineItems(parent, requests);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchUpdateProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<UpdateProposalLineItemRequest> requests = new ArrayList<>();
      client.batchUpdateProposalLineItems(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUpdateProposalLineItemsTest2() throws Exception {
    BatchUpdateProposalLineItemsResponse expectedResponse =
        BatchUpdateProposalLineItemsResponse.newBuilder()
            .addAllProposalLineItems(new ArrayList<ProposalLineItem>())
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<UpdateProposalLineItemRequest> requests = new ArrayList<>();

    BatchUpdateProposalLineItemsResponse actualResponse =
        client.batchUpdateProposalLineItems(parent, requests);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchUpdateProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<UpdateProposalLineItemRequest> requests = new ArrayList<>();
      client.batchUpdateProposalLineItems(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchArchiveProposalLineItemsTest() throws Exception {
    BatchArchiveProposalLineItemsResponse expectedResponse =
        BatchArchiveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchArchiveProposalLineItemsResponse actualResponse =
        client.batchArchiveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchArchiveProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchArchiveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchArchiveProposalLineItemsTest2() throws Exception {
    BatchArchiveProposalLineItemsResponse expectedResponse =
        BatchArchiveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchArchiveProposalLineItemsResponse actualResponse =
        client.batchArchiveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchArchiveProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchArchiveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUnarchiveProposalLineItemsTest() throws Exception {
    BatchUnarchiveProposalLineItemsResponse expectedResponse =
        BatchUnarchiveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchUnarchiveProposalLineItemsResponse actualResponse =
        client.batchUnarchiveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchUnarchiveProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchUnarchiveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUnarchiveProposalLineItemsTest2() throws Exception {
    BatchUnarchiveProposalLineItemsResponse expectedResponse =
        BatchUnarchiveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchUnarchiveProposalLineItemsResponse actualResponse =
        client.batchUnarchiveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchUnarchiveProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchUnarchiveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchReleaseProposalLineItemsTest() throws Exception {
    BatchReleaseProposalLineItemsResponse expectedResponse =
        BatchReleaseProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchReleaseProposalLineItemsResponse actualResponse =
        client.batchReleaseProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchReleaseProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchReleaseProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchReleaseProposalLineItemsTest2() throws Exception {
    BatchReleaseProposalLineItemsResponse expectedResponse =
        BatchReleaseProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchReleaseProposalLineItemsResponse actualResponse =
        client.batchReleaseProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchReleaseProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchReleaseProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchPauseProposalLineItemsTest() throws Exception {
    BatchPauseProposalLineItemsResponse expectedResponse =
        BatchPauseProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();
    String reason = "reason-934964668";

    BatchPauseProposalLineItemsResponse actualResponse =
        client.batchPauseProposalLineItems(parent, names, reason);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchPauseProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      String reason = "reason-934964668";
      client.batchPauseProposalLineItems(parent, names, reason);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchPauseProposalLineItemsTest2() throws Exception {
    BatchPauseProposalLineItemsResponse expectedResponse =
        BatchPauseProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();
    String reason = "reason-934964668";

    BatchPauseProposalLineItemsResponse actualResponse =
        client.batchPauseProposalLineItems(parent, names, reason);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchPauseProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      String reason = "reason-934964668";
      client.batchPauseProposalLineItems(parent, names, reason);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchResumeProposalLineItemsTest() throws Exception {
    BatchResumeProposalLineItemsResponse expectedResponse =
        BatchResumeProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchResumeProposalLineItemsResponse actualResponse =
        client.batchResumeProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchResumeProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchResumeProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchResumeProposalLineItemsTest2() throws Exception {
    BatchResumeProposalLineItemsResponse expectedResponse =
        BatchResumeProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchResumeProposalLineItemsResponse actualResponse =
        client.batchResumeProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchResumeProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchResumeProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchReserveProposalLineItemsTest() throws Exception {
    BatchReserveProposalLineItemsResponse expectedResponse =
        BatchReserveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchReserveProposalLineItemsResponse actualResponse =
        client.batchReserveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchReserveProposalLineItemsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchReserveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchReserveProposalLineItemsTest2() throws Exception {
    BatchReserveProposalLineItemsResponse expectedResponse =
        BatchReserveProposalLineItemsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchReserveProposalLineItemsResponse actualResponse =
        client.batchReserveProposalLineItems(parent, names);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void batchReserveProposalLineItemsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchReserveProposalLineItems(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

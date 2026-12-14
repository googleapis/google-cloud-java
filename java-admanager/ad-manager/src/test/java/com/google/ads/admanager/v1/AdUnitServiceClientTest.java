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

import static com.google.ads.admanager.v1.AdUnitServiceClient.ListAdUnitSizesPagedResponse;
import static com.google.ads.admanager.v1.AdUnitServiceClient.ListAdUnitsPagedResponse;

import com.google.ads.admanager.v1.stub.HttpJsonAdUnitServiceStub;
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
public class AdUnitServiceClientTest {
  private static MockHttpService mockService;
  private static AdUnitServiceClient client;

  @BeforeClass
  public static void startStaticServer() throws IOException {
    mockService =
        new MockHttpService(
            HttpJsonAdUnitServiceStub.getMethodDescriptors(),
            AdUnitServiceSettings.getDefaultEndpoint());
    AdUnitServiceSettings settings =
        AdUnitServiceSettings.newBuilder()
            .setTransportChannelProvider(
                AdUnitServiceSettings.defaultHttpJsonTransportProviderBuilder()
                    .setHttpTransport(mockService)
                    .build())
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = AdUnitServiceClient.create(settings);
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
  public void getAdUnitTest() throws Exception {
    AdUnit expectedResponse =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    mockService.addResponse(expectedResponse);

    AdUnitName name = AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]");

    AdUnit actualResponse = client.getAdUnit(name);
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
  public void getAdUnitExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      AdUnitName name = AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]");
      client.getAdUnit(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getAdUnitTest2() throws Exception {
    AdUnit expectedResponse =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    mockService.addResponse(expectedResponse);

    String name = "networks/network-1315/adUnits/adUnit-1315";

    AdUnit actualResponse = client.getAdUnit(name);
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
  public void getAdUnitExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name = "networks/network-1315/adUnits/adUnit-1315";
      client.getAdUnit(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAdUnitsTest() throws Exception {
    AdUnit responsesElement = AdUnit.newBuilder().build();
    ListAdUnitsResponse expectedResponse =
        ListAdUnitsResponse.newBuilder()
            .setNextPageToken("")
            .addAllAdUnits(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");

    ListAdUnitsPagedResponse pagedListResponse = client.listAdUnits(parent);

    List<AdUnit> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getAdUnitsList().get(0), resources.get(0));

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
  public void listAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      client.listAdUnits(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAdUnitsTest2() throws Exception {
    AdUnit responsesElement = AdUnit.newBuilder().build();
    ListAdUnitsResponse expectedResponse =
        ListAdUnitsResponse.newBuilder()
            .setNextPageToken("")
            .addAllAdUnits(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";

    ListAdUnitsPagedResponse pagedListResponse = client.listAdUnits(parent);

    List<AdUnit> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getAdUnitsList().get(0), resources.get(0));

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
  public void listAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      client.listAdUnits(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAdUnitSizesTest() throws Exception {
    AdUnitSize responsesElement = AdUnitSize.newBuilder().build();
    ListAdUnitSizesResponse expectedResponse =
        ListAdUnitSizesResponse.newBuilder()
            .setNextPageToken("")
            .addAllAdUnitSizes(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");

    ListAdUnitSizesPagedResponse pagedListResponse = client.listAdUnitSizes(parent);

    List<AdUnitSize> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getAdUnitSizesList().get(0), resources.get(0));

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
  public void listAdUnitSizesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      client.listAdUnitSizes(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listAdUnitSizesTest2() throws Exception {
    AdUnitSize responsesElement = AdUnitSize.newBuilder().build();
    ListAdUnitSizesResponse expectedResponse =
        ListAdUnitSizesResponse.newBuilder()
            .setNextPageToken("")
            .addAllAdUnitSizes(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";

    ListAdUnitSizesPagedResponse pagedListResponse = client.listAdUnitSizes(parent);

    List<AdUnitSize> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getAdUnitSizesList().get(0), resources.get(0));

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
  public void listAdUnitSizesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      client.listAdUnitSizes(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createAdUnitTest() throws Exception {
    AdUnit expectedResponse =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    AdUnit adUnit = AdUnit.newBuilder().build();

    AdUnit actualResponse = client.createAdUnit(parent, adUnit);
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
  public void createAdUnitExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      AdUnit adUnit = AdUnit.newBuilder().build();
      client.createAdUnit(parent, adUnit);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createAdUnitTest2() throws Exception {
    AdUnit expectedResponse =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    AdUnit adUnit = AdUnit.newBuilder().build();

    AdUnit actualResponse = client.createAdUnit(parent, adUnit);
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
  public void createAdUnitExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      AdUnit adUnit = AdUnit.newBuilder().build();
      client.createAdUnit(parent, adUnit);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateAdUnitTest() throws Exception {
    AdUnit expectedResponse =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    mockService.addResponse(expectedResponse);

    AdUnit adUnit =
        AdUnit.newBuilder()
            .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
            .addAllParentPath(new ArrayList<AdUnitParent>())
            .setDisplayName("displayName1714148973")
            .setAdUnitCode("adUnitCode1827682004")
            .addAllAppliedTeams(new ArrayList<String>())
            .addAllTeams(new ArrayList<String>())
            .setDescription("description-1724546052")
            .setExplicitlyTargeted(true)
            .setHasChildren(true)
            .setUpdateTime(Timestamp.newBuilder().build())
            .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
            .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
            .setRefreshDelay(Duration.newBuilder().build())
            .addAllAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
            .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
            .setAppliedAdsenseEnabled(true)
            .setEffectiveAdsenseEnabled(true)
            .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
            .build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    AdUnit actualResponse = client.updateAdUnit(adUnit, updateMask);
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
  public void updateAdUnitExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      AdUnit adUnit =
          AdUnit.newBuilder()
              .setName(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
              .setParentAdUnit(AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]").toString())
              .addAllParentPath(new ArrayList<AdUnitParent>())
              .setDisplayName("displayName1714148973")
              .setAdUnitCode("adUnitCode1827682004")
              .addAllAppliedTeams(new ArrayList<String>())
              .addAllTeams(new ArrayList<String>())
              .setDescription("description-1724546052")
              .setExplicitlyTargeted(true)
              .setHasChildren(true)
              .setUpdateTime(Timestamp.newBuilder().build())
              .addAllAdUnitSizes(new ArrayList<AdUnitSize>())
              .setExternalSetTopBoxChannelId("externalSetTopBoxChannelId1711101009")
              .setRefreshDelay(Duration.newBuilder().build())
              .addAllAppliedLabels(new ArrayList<AppliedLabel>())
              .addAllEffectiveAppliedLabels(new ArrayList<AppliedLabel>())
              .addAllAppliedLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
              .addAllEffectiveLabelFrequencyCaps(new ArrayList<LabelFrequencyCap>())
              .setAppliedAdsenseEnabled(true)
              .setEffectiveAdsenseEnabled(true)
              .setCtvApplication(ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]").toString())
              .build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateAdUnit(adUnit, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchCreateAdUnitsTest() throws Exception {
    BatchCreateAdUnitsResponse expectedResponse =
        BatchCreateAdUnitsResponse.newBuilder().addAllAdUnits(new ArrayList<AdUnit>()).build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<CreateAdUnitRequest> requests = new ArrayList<>();

    BatchCreateAdUnitsResponse actualResponse = client.batchCreateAdUnits(parent, requests);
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
  public void batchCreateAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<CreateAdUnitRequest> requests = new ArrayList<>();
      client.batchCreateAdUnits(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchCreateAdUnitsTest2() throws Exception {
    BatchCreateAdUnitsResponse expectedResponse =
        BatchCreateAdUnitsResponse.newBuilder().addAllAdUnits(new ArrayList<AdUnit>()).build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<CreateAdUnitRequest> requests = new ArrayList<>();

    BatchCreateAdUnitsResponse actualResponse = client.batchCreateAdUnits(parent, requests);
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
  public void batchCreateAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<CreateAdUnitRequest> requests = new ArrayList<>();
      client.batchCreateAdUnits(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUpdateAdUnitsTest() throws Exception {
    BatchUpdateAdUnitsResponse expectedResponse =
        BatchUpdateAdUnitsResponse.newBuilder().addAllAdUnits(new ArrayList<AdUnit>()).build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<UpdateAdUnitRequest> requests = new ArrayList<>();

    BatchUpdateAdUnitsResponse actualResponse = client.batchUpdateAdUnits(parent, requests);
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
  public void batchUpdateAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<UpdateAdUnitRequest> requests = new ArrayList<>();
      client.batchUpdateAdUnits(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchUpdateAdUnitsTest2() throws Exception {
    BatchUpdateAdUnitsResponse expectedResponse =
        BatchUpdateAdUnitsResponse.newBuilder().addAllAdUnits(new ArrayList<AdUnit>()).build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<UpdateAdUnitRequest> requests = new ArrayList<>();

    BatchUpdateAdUnitsResponse actualResponse = client.batchUpdateAdUnits(parent, requests);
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
  public void batchUpdateAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<UpdateAdUnitRequest> requests = new ArrayList<>();
      client.batchUpdateAdUnits(parent, requests);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchActivateAdUnitsTest() throws Exception {
    BatchActivateAdUnitsResponse expectedResponse =
        BatchActivateAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchActivateAdUnitsResponse actualResponse = client.batchActivateAdUnits(parent, names);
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
  public void batchActivateAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchActivateAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchActivateAdUnitsTest2() throws Exception {
    BatchActivateAdUnitsResponse expectedResponse =
        BatchActivateAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchActivateAdUnitsResponse actualResponse = client.batchActivateAdUnits(parent, names);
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
  public void batchActivateAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchActivateAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchDeactivateAdUnitsTest() throws Exception {
    BatchDeactivateAdUnitsResponse expectedResponse =
        BatchDeactivateAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchDeactivateAdUnitsResponse actualResponse = client.batchDeactivateAdUnits(parent, names);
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
  public void batchDeactivateAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchDeactivateAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchDeactivateAdUnitsTest2() throws Exception {
    BatchDeactivateAdUnitsResponse expectedResponse =
        BatchDeactivateAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchDeactivateAdUnitsResponse actualResponse = client.batchDeactivateAdUnits(parent, names);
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
  public void batchDeactivateAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchDeactivateAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchArchiveAdUnitsTest() throws Exception {
    BatchArchiveAdUnitsResponse expectedResponse = BatchArchiveAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    NetworkName parent = NetworkName.of("[NETWORK_CODE]");
    List<String> names = new ArrayList<>();

    BatchArchiveAdUnitsResponse actualResponse = client.batchArchiveAdUnits(parent, names);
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
  public void batchArchiveAdUnitsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<String> names = new ArrayList<>();
      client.batchArchiveAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchArchiveAdUnitsTest2() throws Exception {
    BatchArchiveAdUnitsResponse expectedResponse = BatchArchiveAdUnitsResponse.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String parent = "networks/network-5450";
    List<String> names = new ArrayList<>();

    BatchArchiveAdUnitsResponse actualResponse = client.batchArchiveAdUnits(parent, names);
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
  public void batchArchiveAdUnitsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "networks/network-5450";
      List<String> names = new ArrayList<>();
      client.batchArchiveAdUnits(parent, names);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

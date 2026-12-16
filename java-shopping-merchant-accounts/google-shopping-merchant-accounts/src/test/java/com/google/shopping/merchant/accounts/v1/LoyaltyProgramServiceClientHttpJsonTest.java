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

package com.google.shopping.merchant.accounts.v1;

import static com.google.shopping.merchant.accounts.v1.LoyaltyProgramServiceClient.ListLoyaltyProgramsPagedResponse;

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
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.shopping.merchant.accounts.v1.stub.HttpJsonLoyaltyProgramServiceStub;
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
public class LoyaltyProgramServiceClientHttpJsonTest {
  private static MockHttpService mockService;
  private static LoyaltyProgramServiceClient client;

  @BeforeClass
  public static void startStaticServer() throws IOException {
    mockService =
        new MockHttpService(
            HttpJsonLoyaltyProgramServiceStub.getMethodDescriptors(),
            LoyaltyProgramServiceSettings.getDefaultEndpoint());
    LoyaltyProgramServiceSettings settings =
        LoyaltyProgramServiceSettings.newHttpJsonBuilder()
            .setTransportChannelProvider(
                LoyaltyProgramServiceSettings.defaultHttpJsonTransportProviderBuilder()
                    .setHttpTransport(mockService)
                    .build())
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = LoyaltyProgramServiceClient.create(settings);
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
  public void createLoyaltyProgramTest() throws Exception {
    LoyaltyProgram expectedResponse =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
    LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
    String programLabel = "programLabel1255138000";

    LoyaltyProgram actualResponse =
        client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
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
  public void createLoyaltyProgramExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
      LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
      String programLabel = "programLabel1255138000";
      client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createLoyaltyProgramTest2() throws Exception {
    LoyaltyProgram expectedResponse =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "accounts/account-7358/programs/program-7358";
    LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
    String programLabel = "programLabel1255138000";

    LoyaltyProgram actualResponse =
        client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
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
  public void createLoyaltyProgramExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "accounts/account-7358/programs/program-7358";
      LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
      String programLabel = "programLabel1255138000";
      client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getLoyaltyProgramTest() throws Exception {
    LoyaltyProgram expectedResponse =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    LoyaltyProgramName name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");

    LoyaltyProgram actualResponse = client.getLoyaltyProgram(name);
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
  public void getLoyaltyProgramExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      LoyaltyProgramName name =
          LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");
      client.getLoyaltyProgram(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getLoyaltyProgramTest2() throws Exception {
    LoyaltyProgram expectedResponse =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name = "accounts/account-5106/programs/program-5106/loyaltyPrograms/loyaltyProgram-5106";

    LoyaltyProgram actualResponse = client.getLoyaltyProgram(name);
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
  public void getLoyaltyProgramExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "accounts/account-5106/programs/program-5106/loyaltyPrograms/loyaltyProgram-5106";
      client.getLoyaltyProgram(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listLoyaltyProgramsTest() throws Exception {
    LoyaltyProgram responsesElement = LoyaltyProgram.newBuilder().build();
    ListLoyaltyProgramsResponse expectedResponse =
        ListLoyaltyProgramsResponse.newBuilder()
            .setNextPageToken("")
            .addAllLoyaltyPrograms(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");

    ListLoyaltyProgramsPagedResponse pagedListResponse = client.listLoyaltyPrograms(parent);

    List<LoyaltyProgram> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getLoyaltyProgramsList().get(0), resources.get(0));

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
  public void listLoyaltyProgramsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
      client.listLoyaltyPrograms(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listLoyaltyProgramsTest2() throws Exception {
    LoyaltyProgram responsesElement = LoyaltyProgram.newBuilder().build();
    ListLoyaltyProgramsResponse expectedResponse =
        ListLoyaltyProgramsResponse.newBuilder()
            .setNextPageToken("")
            .addAllLoyaltyPrograms(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "accounts/account-7358/programs/program-7358";

    ListLoyaltyProgramsPagedResponse pagedListResponse = client.listLoyaltyPrograms(parent);

    List<LoyaltyProgram> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getLoyaltyProgramsList().get(0), resources.get(0));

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
  public void listLoyaltyProgramsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "accounts/account-7358/programs/program-7358";
      client.listLoyaltyPrograms(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateLoyaltyProgramTest() throws Exception {
    LoyaltyProgram expectedResponse =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    LoyaltyProgram loyaltyProgram =
        LoyaltyProgram.newBuilder()
            .setName(
                LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
            .setProgramName("programName1010379567")
            .addAllTiers(new ArrayList<LoyaltyProgramTier>())
            .addAllProgramDescriptions(new ArrayList<String>())
            .setSignupUrl("signupUrl1091904823")
            .setReviewResult(ReviewResult.newBuilder().build())
            .addAllRegionCodes(new ArrayList<String>())
            .setAdvancedSettings(AdvancedSettings.newBuilder().build())
            .build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    LoyaltyProgram actualResponse = client.updateLoyaltyProgram(loyaltyProgram, updateMask);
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
  public void updateLoyaltyProgramExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      LoyaltyProgram loyaltyProgram =
          LoyaltyProgram.newBuilder()
              .setName(
                  LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
              .setProgramName("programName1010379567")
              .addAllTiers(new ArrayList<LoyaltyProgramTier>())
              .addAllProgramDescriptions(new ArrayList<String>())
              .setSignupUrl("signupUrl1091904823")
              .setReviewResult(ReviewResult.newBuilder().build())
              .addAllRegionCodes(new ArrayList<String>())
              .setAdvancedSettings(AdvancedSettings.newBuilder().build())
              .build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateLoyaltyProgram(loyaltyProgram, updateMask);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteLoyaltyProgramTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockService.addResponse(expectedResponse);

    LoyaltyProgramName name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");

    client.deleteLoyaltyProgram(name);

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
  public void deleteLoyaltyProgramExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      LoyaltyProgramName name =
          LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");
      client.deleteLoyaltyProgram(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteLoyaltyProgramTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String name = "accounts/account-5106/programs/program-5106/loyaltyPrograms/loyaltyProgram-5106";

    client.deleteLoyaltyProgram(name);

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
  public void deleteLoyaltyProgramExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "accounts/account-5106/programs/program-5106/loyaltyPrograms/loyaltyProgram-5106";
      client.deleteLoyaltyProgram(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

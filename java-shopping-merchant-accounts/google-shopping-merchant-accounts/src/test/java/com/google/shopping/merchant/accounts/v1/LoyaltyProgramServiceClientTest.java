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
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.common.collect.Lists;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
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
public class LoyaltyProgramServiceClientTest {
  private static MockLoyaltyProgramService mockLoyaltyProgramService;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private LoyaltyProgramServiceClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockLoyaltyProgramService = new MockLoyaltyProgramService();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(),
            Arrays.<MockGrpcService>asList(mockLoyaltyProgramService));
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
    LoyaltyProgramServiceSettings settings =
        LoyaltyProgramServiceSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = LoyaltyProgramServiceClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
    LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
    String programLabel = "programLabel1255138000";

    LoyaltyProgram actualResponse =
        client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateLoyaltyProgramRequest actualRequest =
        ((CreateLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(loyaltyProgram, actualRequest.getLoyaltyProgram());
    Assert.assertEquals(programLabel, actualRequest.getProgramLabel());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createLoyaltyProgramExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    String parent = "parent-995424086";
    LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
    String programLabel = "programLabel1255138000";

    LoyaltyProgram actualResponse =
        client.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateLoyaltyProgramRequest actualRequest =
        ((CreateLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(loyaltyProgram, actualRequest.getLoyaltyProgram());
    Assert.assertEquals(programLabel, actualRequest.getProgramLabel());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createLoyaltyProgramExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

    try {
      String parent = "parent-995424086";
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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    LoyaltyProgramName name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");

    LoyaltyProgram actualResponse = client.getLoyaltyProgram(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetLoyaltyProgramRequest actualRequest = ((GetLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getLoyaltyProgramExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    String name = "name3373707";

    LoyaltyProgram actualResponse = client.getLoyaltyProgram(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetLoyaltyProgramRequest actualRequest = ((GetLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getLoyaltyProgramExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

    try {
      String name = "name3373707";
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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");

    ListLoyaltyProgramsPagedResponse pagedListResponse = client.listLoyaltyPrograms(parent);

    List<LoyaltyProgram> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getLoyaltyProgramsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListLoyaltyProgramsRequest actualRequest = ((ListLoyaltyProgramsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listLoyaltyProgramsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListLoyaltyProgramsPagedResponse pagedListResponse = client.listLoyaltyPrograms(parent);

    List<LoyaltyProgram> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getLoyaltyProgramsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListLoyaltyProgramsRequest actualRequest = ((ListLoyaltyProgramsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listLoyaltyProgramsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

    try {
      String parent = "parent-995424086";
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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    LoyaltyProgram actualResponse = client.updateLoyaltyProgram(loyaltyProgram, updateMask);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateLoyaltyProgramRequest actualRequest =
        ((UpdateLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(loyaltyProgram, actualRequest.getLoyaltyProgram());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateLoyaltyProgramExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

    try {
      LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    LoyaltyProgramName name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");

    client.deleteLoyaltyProgram(name);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteLoyaltyProgramRequest actualRequest =
        ((DeleteLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteLoyaltyProgramExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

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
    mockLoyaltyProgramService.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteLoyaltyProgram(name);

    List<AbstractMessage> actualRequests = mockLoyaltyProgramService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteLoyaltyProgramRequest actualRequest =
        ((DeleteLoyaltyProgramRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteLoyaltyProgramExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockLoyaltyProgramService.addException(exception);

    try {
      String name = "name3373707";
      client.deleteLoyaltyProgram(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

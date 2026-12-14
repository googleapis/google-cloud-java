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

package com.google.cloud.chronicle.v1;

import static com.google.cloud.chronicle.v1.FeaturedContentRuleServiceClient.ListFeaturedContentRulesPagedResponse;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.common.collect.Lists;
import com.google.protobuf.AbstractMessage;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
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
public class FeaturedContentRuleServiceClientTest {
  private static MockFeaturedContentRuleService mockFeaturedContentRuleService;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private FeaturedContentRuleServiceClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockFeaturedContentRuleService = new MockFeaturedContentRuleService();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(),
            Arrays.<MockGrpcService>asList(mockFeaturedContentRuleService));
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
    FeaturedContentRuleServiceSettings settings =
        FeaturedContentRuleServiceSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = FeaturedContentRuleServiceClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void listFeaturedContentRulesTest() throws Exception {
    FeaturedContentRule responsesElement = FeaturedContentRule.newBuilder().build();
    ListFeaturedContentRulesResponse expectedResponse =
        ListFeaturedContentRulesResponse.newBuilder()
            .setNextPageToken("")
            .addAllFeaturedContentRules(Arrays.asList(responsesElement))
            .build();
    mockFeaturedContentRuleService.addResponse(expectedResponse);

    ContentHubName parent = ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]");

    ListFeaturedContentRulesPagedResponse pagedListResponse =
        client.listFeaturedContentRules(parent);

    List<FeaturedContentRule> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getFeaturedContentRulesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockFeaturedContentRuleService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListFeaturedContentRulesRequest actualRequest =
        ((ListFeaturedContentRulesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listFeaturedContentRulesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockFeaturedContentRuleService.addException(exception);

    try {
      ContentHubName parent = ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]");
      client.listFeaturedContentRules(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listFeaturedContentRulesTest2() throws Exception {
    FeaturedContentRule responsesElement = FeaturedContentRule.newBuilder().build();
    ListFeaturedContentRulesResponse expectedResponse =
        ListFeaturedContentRulesResponse.newBuilder()
            .setNextPageToken("")
            .addAllFeaturedContentRules(Arrays.asList(responsesElement))
            .build();
    mockFeaturedContentRuleService.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListFeaturedContentRulesPagedResponse pagedListResponse =
        client.listFeaturedContentRules(parent);

    List<FeaturedContentRule> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getFeaturedContentRulesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockFeaturedContentRuleService.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListFeaturedContentRulesRequest actualRequest =
        ((ListFeaturedContentRulesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listFeaturedContentRulesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockFeaturedContentRuleService.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listFeaturedContentRules(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}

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

package com.google.cloud.dataproc.v1;

import static com.google.cloud.dataproc.v1.SessionControllerClient.ListSessionsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationExecutorStageSummaryPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationExecutorsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationJobsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationNativeSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStageAttemptTasksPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStageAttemptsPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationStagesPagedResponse;
import static com.google.cloud.dataproc.v1.SessionControllerClient.SearchSessionSparkApplicationsPagedResponse;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.StatusCode;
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
public class SessionControllerClientTest {
  private static MockIAMPolicy mockIAMPolicy;
  private static MockServiceHelper mockServiceHelper;
  private static MockSessionController mockSessionController;
  private LocalChannelProvider channelProvider;
  private SessionControllerClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockSessionController = new MockSessionController();
    mockIAMPolicy = new MockIAMPolicy();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(),
            Arrays.<MockGrpcService>asList(mockSessionController, mockIAMPolicy));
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
    SessionControllerSettings settings =
        SessionControllerSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = SessionControllerClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void createSessionTest() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
    Session session = Session.newBuilder().build();
    String sessionId = "sessionId607796817";

    Session actualResponse = client.createSessionAsync(parent, session, sessionId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSessionRequest actualRequest = ((CreateSessionRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(session, actualRequest.getSession());
    Assert.assertEquals(sessionId, actualRequest.getSessionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSessionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      Session session = Session.newBuilder().build();
      String sessionId = "sessionId607796817";
      client.createSessionAsync(parent, session, sessionId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createSessionTest2() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    String parent = "parent-995424086";
    Session session = Session.newBuilder().build();
    String sessionId = "sessionId607796817";

    Session actualResponse = client.createSessionAsync(parent, session, sessionId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateSessionRequest actualRequest = ((CreateSessionRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(session, actualRequest.getSession());
    Assert.assertEquals(sessionId, actualRequest.getSessionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createSessionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String parent = "parent-995424086";
      Session session = Session.newBuilder().build();
      String sessionId = "sessionId607796817";
      client.createSessionAsync(parent, session, sessionId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getSessionTest() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    Session actualResponse = client.getSession(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSessionRequest actualRequest = ((GetSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSessionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.getSession(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getSessionTest2() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";

    Session actualResponse = client.getSession(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetSessionRequest actualRequest = ((GetSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getSessionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      client.getSession(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSessionsTest() throws Exception {
    Session responsesElement = Session.newBuilder().build();
    ListSessionsResponse expectedResponse =
        ListSessionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSessions(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    ListSessionsPagedResponse pagedListResponse = client.listSessions(parent);

    List<Session> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSessionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSessionsRequest actualRequest = ((ListSessionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSessionsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.listSessions(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listSessionsTest2() throws Exception {
    Session responsesElement = Session.newBuilder().build();
    ListSessionsResponse expectedResponse =
        ListSessionsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSessions(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListSessionsPagedResponse pagedListResponse = client.listSessions(parent);

    List<Session> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSessionsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListSessionsRequest actualRequest = ((ListSessionsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listSessionsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listSessions(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void terminateSessionTest() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("terminateSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    Session actualResponse = client.terminateSessionAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    TerminateSessionRequest actualRequest = ((TerminateSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void terminateSessionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.terminateSessionAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void terminateSessionTest2() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("terminateSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    String name = "name3373707";

    Session actualResponse = client.terminateSessionAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    TerminateSessionRequest actualRequest = ((TerminateSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void terminateSessionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      client.terminateSessionAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteSessionTest() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    Session actualResponse = client.deleteSessionAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSessionRequest actualRequest = ((DeleteSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSessionExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.deleteSessionAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteSessionTest2() throws Exception {
    Session expectedResponse =
        Session.newBuilder()
            .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setUser("user3599307")
            .addAllStateHistory(new ArrayList<Session.SessionStateHistory>())
            .setSessionTemplate(
                SessionTemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteSessionTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockSessionController.addResponse(resultOperation);

    String name = "name3373707";

    Session actualResponse = client.deleteSessionAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteSessionRequest actualRequest = ((DeleteSessionRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteSessionExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      client.deleteSessionAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void searchSessionSparkApplicationsTest() throws Exception {
    SparkApplication responsesElement = SparkApplication.newBuilder().build();
    SearchSessionSparkApplicationsResponse expectedResponse =
        SearchSessionSparkApplicationsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplications(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationsPagedResponse pagedListResponse =
        client.searchSessionSparkApplications(parent);

    List<SparkApplication> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationsRequest actualRequest =
        ((SearchSessionSparkApplicationsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplications(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationsTest2() throws Exception {
    SparkApplication responsesElement = SparkApplication.newBuilder().build();
    SearchSessionSparkApplicationsResponse expectedResponse =
        SearchSessionSparkApplicationsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplications(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String parent = "parent-995424086";

    SearchSessionSparkApplicationsPagedResponse pagedListResponse =
        client.searchSessionSparkApplications(parent);

    List<SparkApplication> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationsRequest actualRequest =
        ((SearchSessionSparkApplicationsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String parent = "parent-995424086";
      client.searchSessionSparkApplications(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationTest() throws Exception {
    AccessSessionSparkApplicationResponse expectedResponse =
        AccessSessionSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationResponse actualResponse =
        client.accessSessionSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationRequest actualRequest =
        ((AccessSessionSparkApplicationRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationTest2() throws Exception {
    AccessSessionSparkApplicationResponse expectedResponse =
        AccessSessionSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSessionSparkApplicationResponse actualResponse =
        client.accessSessionSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationRequest actualRequest =
        ((AccessSessionSparkApplicationRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSessionSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationTest3() throws Exception {
    AccessSessionSparkApplicationResponse expectedResponse =
        AccessSessionSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationResponse actualResponse =
        client.accessSessionSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationRequest actualRequest =
        ((AccessSessionSparkApplicationRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationTest4() throws Exception {
    AccessSessionSparkApplicationResponse expectedResponse =
        AccessSessionSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    AccessSessionSparkApplicationResponse actualResponse =
        client.accessSessionSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationRequest actualRequest =
        ((AccessSessionSparkApplicationRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.accessSessionSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationJobsTest() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSessionSparkApplicationJobsResponse expectedResponse =
        SearchSessionSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationJobsRequest actualRequest =
        ((SearchSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationJobsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationJobsTest2() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSessionSparkApplicationJobsResponse expectedResponse =
        SearchSessionSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSessionSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationJobsRequest actualRequest =
        ((SearchSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationJobsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationJobsTest3() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSessionSparkApplicationJobsResponse expectedResponse =
        SearchSessionSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationJobsRequest actualRequest =
        ((SearchSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationJobsExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationJobsTest4() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSessionSparkApplicationJobsResponse expectedResponse =
        SearchSessionSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SearchSessionSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationJobsRequest actualRequest =
        ((SearchSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationJobsExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationJobTest() throws Exception {
    AccessSessionSparkApplicationJobResponse expectedResponse =
        AccessSessionSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long jobId = -1154752291;

    AccessSessionSparkApplicationJobResponse actualResponse =
        client.accessSessionSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationJobRequest actualRequest =
        ((AccessSessionSparkApplicationJobRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(jobId, actualRequest.getJobId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationJobExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long jobId = -1154752291;
      client.accessSessionSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationJobTest2() throws Exception {
    AccessSessionSparkApplicationJobResponse expectedResponse =
        AccessSessionSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long jobId = -1154752291;

    AccessSessionSparkApplicationJobResponse actualResponse =
        client.accessSessionSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationJobRequest actualRequest =
        ((AccessSessionSparkApplicationJobRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(jobId, actualRequest.getJobId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationJobExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long jobId = -1154752291;
      client.accessSessionSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationJobTest3() throws Exception {
    AccessSessionSparkApplicationJobResponse expectedResponse =
        AccessSessionSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long jobId = -1154752291;

    AccessSessionSparkApplicationJobResponse actualResponse =
        client.accessSessionSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationJobRequest actualRequest =
        ((AccessSessionSparkApplicationJobRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(jobId, actualRequest.getJobId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationJobExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long jobId = -1154752291;
      client.accessSessionSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationJobTest4() throws Exception {
    AccessSessionSparkApplicationJobResponse expectedResponse =
        AccessSessionSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long jobId = -1154752291;

    AccessSessionSparkApplicationJobResponse actualResponse =
        client.accessSessionSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationJobRequest actualRequest =
        ((AccessSessionSparkApplicationJobRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(jobId, actualRequest.getJobId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationJobExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long jobId = -1154752291;
      client.accessSessionSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStagesTest() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStagesResponse expectedResponse =
        SearchSessionSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStagesRequest actualRequest =
        ((SearchSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStagesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStagesTest2() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStagesResponse expectedResponse =
        SearchSessionSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSessionSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStagesRequest actualRequest =
        ((SearchSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStagesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStagesTest3() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStagesResponse expectedResponse =
        SearchSessionSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStagesRequest actualRequest =
        ((SearchSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStagesExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStagesTest4() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStagesResponse expectedResponse =
        SearchSessionSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SearchSessionSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStagesRequest actualRequest =
        ((SearchSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStagesExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsTest() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;

    SearchSessionSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptsRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsTest2() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;

    SearchSessionSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptsRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsTest3() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;

    SearchSessionSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptsRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsTest4() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;

    SearchSessionSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptsRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptsExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.searchSessionSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptTest() throws Exception {
    AccessSessionSparkApplicationStageAttemptResponse expectedResponse =
        AccessSessionSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSessionSparkApplicationStageAttemptResponse actualResponse =
        client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageAttemptRequest actualRequest =
        ((AccessSessionSparkApplicationStageAttemptRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptTest2() throws Exception {
    AccessSessionSparkApplicationStageAttemptResponse expectedResponse =
        AccessSessionSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSessionSparkApplicationStageAttemptResponse actualResponse =
        client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageAttemptRequest actualRequest =
        ((AccessSessionSparkApplicationStageAttemptRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptTest3() throws Exception {
    AccessSessionSparkApplicationStageAttemptResponse expectedResponse =
        AccessSessionSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSessionSparkApplicationStageAttemptResponse actualResponse =
        client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageAttemptRequest actualRequest =
        ((AccessSessionSparkApplicationStageAttemptRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptTest4() throws Exception {
    AccessSessionSparkApplicationStageAttemptResponse expectedResponse =
        AccessSessionSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSessionSparkApplicationStageAttemptResponse actualResponse =
        client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageAttemptRequest actualRequest =
        ((AccessSessionSparkApplicationStageAttemptRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageAttemptExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSessionSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksTest() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksTest2() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksTest3() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksTest4() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SearchSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationStageAttemptTasksExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorsTest() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorsResponse expectedResponse =
        SearchSessionSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorsRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorsTest2() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorsResponse expectedResponse =
        SearchSessionSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSessionSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorsRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorsTest3() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorsResponse expectedResponse =
        SearchSessionSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorsRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorsExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorsTest4() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorsResponse expectedResponse =
        SearchSessionSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SearchSessionSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorsRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorsExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryTest() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSessionSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutorStageSummary(
            name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorStageSummaryRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorStageSummaryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationExecutorStageSummary(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryTest2() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSessionSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutorStageSummary(
            name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorStageSummaryRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorStageSummaryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationExecutorStageSummary(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryTest3() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSessionSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutorStageSummary(
            name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorStageSummaryRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorStageSummaryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationExecutorStageSummary(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryTest4() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSessionSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSessionSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSessionSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationExecutorStageSummary(
            name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationExecutorStageSummaryRequest actualRequest =
        ((SearchSessionSparkApplicationExecutorStageSummaryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationExecutorStageSummaryExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSessionSparkApplicationExecutorStageSummary(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesTest() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesTest2() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSessionSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesTest3() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesTest4() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SearchSessionSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationSqlQueriesExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryTest() throws Exception {
    AccessSessionSparkApplicationSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryTest2() throws Exception {
    AccessSessionSparkApplicationSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryTest3() throws Exception {
    AccessSessionSparkApplicationSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryTest4() throws Exception {
    AccessSessionSparkApplicationSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlQueryExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphTest() throws Exception {
    AccessSessionSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSessionSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest actualRequest =
        ((AccessSessionSparkApplicationSqlSparkPlanGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphTest2() throws Exception {
    AccessSessionSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSessionSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest actualRequest =
        ((AccessSessionSparkApplicationSqlSparkPlanGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphTest3() throws Exception {
    AccessSessionSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSessionSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest actualRequest =
        ((AccessSessionSparkApplicationSqlSparkPlanGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphTest4() throws Exception {
    AccessSessionSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSessionSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest actualRequest =
        ((AccessSessionSparkApplicationSqlSparkPlanGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationSqlSparkPlanGraphExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphTest() throws Exception {
    AccessSessionSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSessionSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;

    AccessSessionSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageRddOperationGraphRequest actualRequest =
        ((AccessSessionSparkApplicationStageRddOperationGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphTest2() throws Exception {
    AccessSessionSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSessionSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;

    AccessSessionSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageRddOperationGraphRequest actualRequest =
        ((AccessSessionSparkApplicationStageRddOperationGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphTest3() throws Exception {
    AccessSessionSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSessionSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;

    AccessSessionSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageRddOperationGraphRequest actualRequest =
        ((AccessSessionSparkApplicationStageRddOperationGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphTest4() throws Exception {
    AccessSessionSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSessionSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;

    AccessSessionSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationStageRddOperationGraphRequest actualRequest =
        ((AccessSessionSparkApplicationStageRddOperationGraphRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationStageRddOperationGraphExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.accessSessionSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoTest() throws Exception {
    AccessSessionSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSessionSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationEnvironmentInfoRequest actualRequest =
        ((AccessSessionSparkApplicationEnvironmentInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoTest2() throws Exception {
    AccessSessionSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSessionSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSessionSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationEnvironmentInfoRequest actualRequest =
        ((AccessSessionSparkApplicationEnvironmentInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoTest3() throws Exception {
    AccessSessionSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSessionSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationEnvironmentInfoRequest actualRequest =
        ((AccessSessionSparkApplicationEnvironmentInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoTest4() throws Exception {
    AccessSessionSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSessionSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    AccessSessionSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationEnvironmentInfoRequest actualRequest =
        ((AccessSessionSparkApplicationEnvironmentInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationEnvironmentInfoExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.accessSessionSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationJobsTest() throws Exception {
    SummarizeSessionSparkApplicationJobsResponse expectedResponse =
        SummarizeSessionSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationJobsResponse actualResponse =
        client.summarizeSessionSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationJobsRequest actualRequest =
        ((SummarizeSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationJobsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationJobsTest2() throws Exception {
    SummarizeSessionSparkApplicationJobsResponse expectedResponse =
        SummarizeSessionSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationJobsResponse actualResponse =
        client.summarizeSessionSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationJobsRequest actualRequest =
        ((SummarizeSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationJobsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationJobsTest3() throws Exception {
    SummarizeSessionSparkApplicationJobsResponse expectedResponse =
        SummarizeSessionSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationJobsResponse actualResponse =
        client.summarizeSessionSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationJobsRequest actualRequest =
        ((SummarizeSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationJobsExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationJobsTest4() throws Exception {
    SummarizeSessionSparkApplicationJobsResponse expectedResponse =
        SummarizeSessionSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationJobsResponse actualResponse =
        client.summarizeSessionSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationJobsRequest actualRequest =
        ((SummarizeSessionSparkApplicationJobsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationJobsExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStagesTest() throws Exception {
    SummarizeSessionSparkApplicationStagesResponse expectedResponse =
        SummarizeSessionSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationStagesResponse actualResponse =
        client.summarizeSessionSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStagesRequest actualRequest =
        ((SummarizeSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStagesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStagesTest2() throws Exception {
    SummarizeSessionSparkApplicationStagesResponse expectedResponse =
        SummarizeSessionSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationStagesResponse actualResponse =
        client.summarizeSessionSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStagesRequest actualRequest =
        ((SummarizeSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStagesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStagesTest3() throws Exception {
    SummarizeSessionSparkApplicationStagesResponse expectedResponse =
        SummarizeSessionSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationStagesResponse actualResponse =
        client.summarizeSessionSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStagesRequest actualRequest =
        ((SummarizeSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStagesExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStagesTest4() throws Exception {
    SummarizeSessionSparkApplicationStagesResponse expectedResponse =
        SummarizeSessionSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationStagesResponse actualResponse =
        client.summarizeSessionSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStagesRequest actualRequest =
        ((SummarizeSessionSparkApplicationStagesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStagesExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksTest() throws Exception {
    SummarizeSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSessionSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SummarizeSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSessionSparkApplicationStageAttemptTasks(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksTest2() throws Exception {
    SummarizeSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSessionSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SummarizeSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSessionSparkApplicationStageAttemptTasks(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksTest3() throws Exception {
    SummarizeSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSessionSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SummarizeSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSessionSparkApplicationStageAttemptTasks(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksTest4() throws Exception {
    SummarizeSessionSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSessionSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSessionSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSessionSparkApplicationStageAttemptTasks(
            name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationStageAttemptTasksRequest actualRequest =
        ((SummarizeSessionSparkApplicationStageAttemptTasksRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(stageId, actualRequest.getStageId());
    Assert.assertEquals(stageAttemptId, actualRequest.getStageAttemptId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationStageAttemptTasksExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSessionSparkApplicationStageAttemptTasks(
          name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsTest() throws Exception {
    SummarizeSessionSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSessionSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSessionSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationExecutorsRequest actualRequest =
        ((SummarizeSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsTest2() throws Exception {
    SummarizeSessionSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSessionSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSessionSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationExecutorsRequest actualRequest =
        ((SummarizeSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsTest3() throws Exception {
    SummarizeSessionSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSessionSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SummarizeSessionSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSessionSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationExecutorsRequest actualRequest =
        ((SummarizeSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.summarizeSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsTest4() throws Exception {
    SummarizeSessionSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSessionSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SummarizeSessionSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSessionSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SummarizeSessionSparkApplicationExecutorsRequest actualRequest =
        ((SummarizeSessionSparkApplicationExecutorsRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void summarizeSessionSparkApplicationExecutorsExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.summarizeSessionSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesTest() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationNativeSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationNativeSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesTest2() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSessionSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationNativeSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationNativeSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesTest3() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    SearchSessionSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationNativeSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationNativeSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.searchSessionSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesTest4() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSessionSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSessionSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    SearchSessionSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSessionSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    SearchSessionSparkApplicationNativeSqlQueriesRequest actualRequest =
        ((SearchSessionSparkApplicationNativeSqlQueriesRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void searchSessionSparkApplicationNativeSqlQueriesExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.searchSessionSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryTest() throws Exception {
    AccessSessionSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationNativeSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryTest2() throws Exception {
    AccessSessionSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationNativeSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryTest3() throws Exception {
    AccessSessionSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
    long executionId = -1217171550;

    AccessSessionSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationNativeSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      long executionId = -1217171550;
      client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryTest4() throws Exception {
    AccessSessionSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSessionSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSessionSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeSqlQueryRequest actualRequest =
        ((AccessSessionSparkApplicationNativeSqlQueryRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(executionId, actualRequest.getExecutionId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeSqlQueryExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSessionSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoTest() throws Exception {
    AccessSessionSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSessionSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setExecutionData(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeBuildInfoRequest actualRequest =
        ((AccessSessionSparkApplicationNativeBuildInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoTest2() throws Exception {
    AccessSessionSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSessionSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setExecutionData(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationSessionApplicationName(
            "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSessionSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeBuildInfoRequest actualRequest =
        ((AccessSessionSparkApplicationNativeBuildInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationSessionApplicationName(
              "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoTest3() throws Exception {
    AccessSessionSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSessionSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setExecutionData(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");

    AccessSessionSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeBuildInfoRequest actualRequest =
        ((AccessSessionSparkApplicationNativeBuildInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
      client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoTest4() throws Exception {
    AccessSessionSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSessionSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setExecutionData(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockSessionController.addResponse(expectedResponse);

    String name = "name3373707";
    String parent = "parent-995424086";

    AccessSessionSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockSessionController.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    AccessSessionSparkApplicationNativeBuildInfoRequest actualRequest =
        ((AccessSessionSparkApplicationNativeBuildInfoRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void accessSessionSparkApplicationNativeBuildInfoExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockSessionController.addException(exception);

    try {
      String name = "name3373707";
      String parent = "parent-995424086";
      client.accessSessionSparkApplicationNativeBuildInfo(name, parent);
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
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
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

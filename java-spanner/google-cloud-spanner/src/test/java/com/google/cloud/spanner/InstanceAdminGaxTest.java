/*
 * Copyright 2019 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.admin.instance.v1.MockInstanceAdminImpl;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Any;
import com.google.protobuf.Empty;
import com.google.spanner.admin.instance.v1.CreateInstanceMetadata;
import com.google.spanner.admin.instance.v1.CreateInstanceRequest;
import com.google.spanner.admin.instance.v1.DeleteInstanceRequest;
import com.google.spanner.admin.instance.v1.GetInstanceConfigRequest;
import com.google.spanner.admin.instance.v1.GetInstanceRequest;
import com.google.spanner.admin.instance.v1.InstanceAdminGrpc;
import com.google.spanner.admin.instance.v1.InstanceConfigName;
import com.google.spanner.admin.instance.v1.InstanceName;
import com.google.spanner.admin.instance.v1.ListInstanceConfigsRequest;
import com.google.spanner.admin.instance.v1.ListInstanceConfigsResponse;
import com.google.spanner.admin.instance.v1.ListInstancesRequest;
import com.google.spanner.admin.instance.v1.ListInstancesResponse;
import com.google.spanner.admin.instance.v1.ProjectName;
import com.google.spanner.admin.instance.v1.UpdateInstanceMetadata;
import com.google.spanner.admin.instance.v1.UpdateInstanceRequest;
import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.Deadline;
import io.grpc.ManagedChannel;
import io.grpc.MethodDescriptor;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class InstanceAdminGaxTest {
  private static final String PROJECT = "PROJECT";
  private static final String INSTANCE = "INSTANCE";
  private static final String INSTANCE_CONFIG = "INSTANCE_CONFIG";
  private static final String DISPLAY_NAME = "displayName1615086568";
  private static final int NODE_COUNT = 3;
  private static final List<String> LEADER_OPTIONS =
      Arrays.asList("leader option 1", "leader option 2");
  private static final int MAX_ATTEMPTS = 3;
  // Distinctly shorter than InstanceAdminStubSettings defaults (3600s for all tested methods) so
  // tests can verify custom timeout settings are propagated to gRPC CallOptions without sleeping.
  private static final Duration CONFIGURED_RPC_TIMEOUT = Duration.ofSeconds(10L);
  private static final StatusRuntimeException UNAVAILABLE =
      Status.UNAVAILABLE.withDescription("Retryable test exception.").asRuntimeException();
  private static final StatusRuntimeException DEADLINE_EXCEEDED =
      Status.DEADLINE_EXCEEDED
          .withDescription("Retryable deadline test exception.")
          .asRuntimeException();
  private static final StatusRuntimeException FAILED_PRECONDITION =
      Status.FAILED_PRECONDITION
          .withDescription("Non-retryable test exception.")
          .asRuntimeException();

  private static MockInstanceAdminImpl mockInstanceAdmin;
  private static Server server;
  private static ManagedChannel channel;
  private static CallRecordingInterceptor callRecordingInterceptor;
  private static Spanner spanner;
  private static InstanceAdminClient client;

  private static final class RecordedCall {
    private final String fullMethodName;
    private final @Nullable Long remainingDeadlineMillis;

    private RecordedCall(String fullMethodName, @Nullable Long remainingDeadlineMillis) {
      this.fullMethodName = fullMethodName;
      this.remainingDeadlineMillis = remainingDeadlineMillis;
    }
  }

  /**
   * Records every RPC method and gRPC {@link Deadline} attached by GAX on the shared channel so
   * tests can verify exact attempt counts and configured timeout propagation without sleeps.
   */
  private static final class CallRecordingInterceptor implements ClientInterceptor {
    private final List<RecordedCall> recordedCalls =
        Collections.synchronizedList(new ArrayList<>());

    void reset() {
      recordedCalls.clear();
    }

    List<RecordedCall> getRecordedCalls() {
      synchronized (recordedCalls) {
        return new ArrayList<>(recordedCalls);
      }
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
      Deadline deadline = callOptions.getDeadline();
      Long remainingMillis =
          deadline == null ? null : deadline.timeRemaining(TimeUnit.MILLISECONDS);
      recordedCalls.add(new RecordedCall(method.getFullMethodName(), remainingMillis));
      return next.newCall(method, callOptions);
    }
  }

  @BeforeClass
  public static void startStaticServer() throws IOException {
    mockInstanceAdmin = new MockInstanceAdminImpl();
    String serverName = InProcessServerBuilder.generateName();
    server =
        InProcessServerBuilder.forName(serverName).addService(mockInstanceAdmin).build().start();

    callRecordingInterceptor = new CallRecordingInterceptor();
    channel =
        InProcessChannelBuilder.forName(serverName).intercept(callRecordingInterceptor).build();

    RetrySettings retrySettings =
        RetrySettings.newBuilder()
            .setInitialRetryDelayDuration(Duration.ZERO)
            .setMaxRetryDelayDuration(Duration.ZERO)
            .setInitialRpcTimeoutDuration(CONFIGURED_RPC_TIMEOUT)
            .setMaxRpcTimeoutDuration(CONFIGURED_RPC_TIMEOUT)
            .setMaxAttempts(MAX_ATTEMPTS)
            .setTotalTimeoutDuration(Duration.ofSeconds(30L))
            .build();
    SpannerOptions.Builder builder =
        SpannerOptions.newBuilder()
            .setProjectId(PROJECT)
            .setChannelProvider(
                FixedTransportChannelProvider.create(GrpcTransportChannel.create(channel)))
            .setCredentials(NoCredentials.getInstance());
    builder
        .getInstanceAdminStubSettingsBuilder()
        .applyToAllUnaryMethods(
            input -> {
              input.setRetrySettings(retrySettings);
              return null;
            });
    // Non-retryable calls (empty retryableCodes) derive their gRPC Deadline from
    // totalTimeoutDuration rather than initialRpcTimeoutDuration. Keeping maxAttempts > 1 without
    // modifying retryableCodes verifies createInstance/updateInstance remain non-retryable.
    RetrySettings nonRetryableOperationRetrySettings =
        retrySettings.toBuilder().setTotalTimeoutDuration(CONFIGURED_RPC_TIMEOUT).build();
    builder
        .getInstanceAdminStubSettingsBuilder()
        .createInstanceOperationSettings()
        .setInitialCallSettings(
            builder
                .getInstanceAdminStubSettingsBuilder()
                .createInstanceOperationSettings()
                .getInitialCallSettings()
                .toBuilder()
                .setRetrySettings(nonRetryableOperationRetrySettings)
                .build());
    builder
        .getInstanceAdminStubSettingsBuilder()
        .updateInstanceOperationSettings()
        .setInitialCallSettings(
            builder
                .getInstanceAdminStubSettingsBuilder()
                .updateInstanceOperationSettings()
                .getInitialCallSettings()
                .toBuilder()
                .setRetrySettings(nonRetryableOperationRetrySettings)
                .build());
    spanner = builder.build().getService();
    client = spanner.getInstanceAdminClient();
  }

  @AfterClass
  public static void stopServer() {
    try {
      if (spanner != null) {
        spanner.close();
      }
    } finally {
      if (channel != null) {
        channel.shutdownNow();
      }
      if (server != null) {
        server.shutdownNow();
      }
      try {
        if (channel != null) {
          channel.awaitTermination(5, TimeUnit.SECONDS);
        }
        if (server != null) {
          server.awaitTermination(5, TimeUnit.SECONDS);
        }
      } catch (InterruptedException interruptedException) {
        Thread.currentThread().interrupt();
      }
    }
  }

  @Before
  public void setUp() {
    mockInstanceAdmin.reset();
    callRecordingInterceptor.reset();
  }

  private static void addExceptions(Exception exception, int count) {
    for (int index = 0; index < count; index++) {
      mockInstanceAdmin.addException(exception);
    }
  }

  private static void assertRecordedCalls(
      MethodDescriptor<?, ?> expectedMethod, int expectedCount) {
    List<RecordedCall> calls = callRecordingInterceptor.getRecordedCalls();
    assertEquals(expectedCount, calls.size());
    String expectedMethodName = expectedMethod.getFullMethodName();
    long maxRemainingMillis = CONFIGURED_RPC_TIMEOUT.toMillis();
    for (int index = 0; index < calls.size(); index++) {
      RecordedCall call = calls.get(index);
      assertEquals(
          "Unexpected RPC method at attempt " + index, expectedMethodName, call.fullMethodName);
      assertNotNull(
          "Expected GAX to attach a gRPC Deadline at attempt " + index,
          call.remainingDeadlineMillis);
      assertTrue(
          "Expected remaining deadline in (0, "
              + maxRemainingMillis
              + "ms] at attempt "
              + index
              + ", got "
              + call.remainingDeadlineMillis
              + "ms",
          call.remainingDeadlineMillis > 0 && call.remainingDeadlineMillis <= maxRemainingMillis);
    }
  }

  private static ListInstanceConfigsResponse createListInstanceConfigsResponse(
      int configIndex, @Nullable String nextPageToken) {
    com.google.spanner.admin.instance.v1.InstanceConfig config =
        com.google.spanner.admin.instance.v1.InstanceConfig.newBuilder()
            .setDisplayName("TEST" + configIndex)
            .setName(InstanceConfigName.of(PROJECT, "test" + configIndex).toString())
            .build();
    ListInstanceConfigsResponse.Builder builder =
        ListInstanceConfigsResponse.newBuilder()
            .addAllInstanceConfigs(Collections.singletonList(config));
    if (nextPageToken != null) {
      builder.setNextPageToken(nextPageToken);
    }
    return builder.build();
  }

  private static com.google.spanner.admin.instance.v1.InstanceConfig createInstanceConfigProto(
      InstanceConfigName configName) {
    return com.google.spanner.admin.instance.v1.InstanceConfig.newBuilder()
        .setName(configName.toString())
        .setDisplayName(DISPLAY_NAME)
        .addAllLeaderOptions(LEADER_OPTIONS)
        .build();
  }

  private static ListInstancesResponse createListInstancesResponse(
      int instanceIndex, @Nullable String nextPageToken) {
    com.google.spanner.admin.instance.v1.Instance instance =
        com.google.spanner.admin.instance.v1.Instance.newBuilder()
            .setDisplayName("TEST" + instanceIndex)
            .setName(InstanceName.of(PROJECT, "test" + instanceIndex).toString())
            .setConfig(InstanceConfigName.of(PROJECT, "test" + instanceIndex).toString())
            .build();
    ListInstancesResponse.Builder builder =
        ListInstancesResponse.newBuilder().addAllInstances(Collections.singletonList(instance));
    if (nextPageToken != null) {
      builder.setNextPageToken(nextPageToken);
    }
    return builder.build();
  }

  private static com.google.spanner.admin.instance.v1.Instance createInstanceProto(
      InstanceName instanceName) {
    return com.google.spanner.admin.instance.v1.Instance.newBuilder()
        .setName(instanceName.toString())
        .setConfig(InstanceConfigName.of(PROJECT, INSTANCE_CONFIG).toString())
        .setDisplayName(DISPLAY_NAME)
        .setNodeCount(NODE_COUNT)
        .build();
  }

  private static InstanceInfo createInstanceInfo() {
    return InstanceInfo.newBuilder(InstanceId.of(PROJECT, INSTANCE))
        .setInstanceConfigId(InstanceConfigId.of(PROJECT, INSTANCE_CONFIG))
        .setDisplayName(DISPLAY_NAME)
        .setNodeCount(NODE_COUNT)
        .build();
  }

  private static Operation createCompletedInstanceOperation(String operationName) {
    return Operation.newBuilder()
        .setName(operationName)
        .setDone(true)
        .setResponse(Any.pack(createInstanceProto(InstanceName.of(PROJECT, INSTANCE))))
        .build();
  }

  private static void assertTwoPageListInstanceConfigsResult(List<InstanceConfig> configs) {
    assertEquals(2, configs.size());
    assertEquals(
        InstanceConfigName.of(PROJECT, "test0").toString(), configs.get(0).getId().getName());
    assertEquals("TEST0", configs.get(0).getDisplayName());
    assertEquals(
        InstanceConfigName.of(PROJECT, "test1").toString(), configs.get(1).getId().getName());
    assertEquals("TEST1", configs.get(1).getDisplayName());

    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(2, actualRequests.size());
    ListInstanceConfigsRequest firstRequest = (ListInstanceConfigsRequest) actualRequests.get(0);
    ListInstanceConfigsRequest secondRequest = (ListInstanceConfigsRequest) actualRequests.get(1);
    assertEquals(ProjectName.of(PROJECT), ProjectName.parse(firstRequest.getParent()));
    assertEquals("", firstRequest.getPageToken());
    assertEquals(ProjectName.of(PROJECT), ProjectName.parse(secondRequest.getParent()));
    assertEquals("token0", secondRequest.getPageToken());
  }

  private static void assertGetInstanceConfigRequest(InstanceConfigName configName) {
    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    assertEquals(
        configName.toString(), ((GetInstanceConfigRequest) actualRequests.get(0)).getName());
  }

  private static void assertTwoPageListInstancesResult(List<Instance> instances) {
    assertEquals(2, instances.size());
    assertEquals(InstanceName.of(PROJECT, "test0").toString(), instances.get(0).getId().getName());
    assertEquals("TEST0", instances.get(0).getDisplayName());
    assertEquals(InstanceName.of(PROJECT, "test1").toString(), instances.get(1).getId().getName());
    assertEquals("TEST1", instances.get(1).getDisplayName());

    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(2, actualRequests.size());
    ListInstancesRequest firstRequest = (ListInstancesRequest) actualRequests.get(0);
    ListInstancesRequest secondRequest = (ListInstancesRequest) actualRequests.get(1);
    assertEquals(ProjectName.of(PROJECT), ProjectName.parse(firstRequest.getParent()));
    assertEquals("", firstRequest.getPageToken());
    assertEquals(ProjectName.of(PROJECT), ProjectName.parse(secondRequest.getParent()));
    assertEquals("token0", secondRequest.getPageToken());
  }

  private static void assertGetInstanceRequest(InstanceName instanceName) {
    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    assertEquals(instanceName.toString(), ((GetInstanceRequest) actualRequests.get(0)).getName());
  }

  private static void assertCreateInstanceRequest() {
    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    CreateInstanceRequest request = (CreateInstanceRequest) actualRequests.get(0);
    assertEquals(ProjectName.of(PROJECT).toString(), request.getParent());
    assertEquals(INSTANCE, request.getInstanceId());
    assertEquals(
        InstanceConfigName.of(PROJECT, INSTANCE_CONFIG).toString(),
        request.getInstance().getConfig());
    assertEquals(DISPLAY_NAME, request.getInstance().getDisplayName());
    assertEquals(NODE_COUNT, request.getInstance().getNodeCount());
  }

  private static void assertUpdateInstanceRequest() {
    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    UpdateInstanceRequest request = (UpdateInstanceRequest) actualRequests.get(0);
    assertEquals(InstanceName.of(PROJECT, INSTANCE).toString(), request.getInstance().getName());
    assertEquals(DISPLAY_NAME, request.getInstance().getDisplayName());
    assertEquals(NODE_COUNT, request.getInstance().getNodeCount());
    assertFalse(request.getFieldMask().getPathsList().isEmpty());
  }

  private static void assertDeleteInstanceRequest() {
    List<AbstractMessage> actualRequests = mockInstanceAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    assertEquals(
        InstanceName.of(PROJECT, INSTANCE).toString(),
        ((DeleteInstanceRequest) actualRequests.get(0)).getName());
  }

  private static void assertInstanceFields(Instance actualInstance, InstanceName expectedName) {
    assertEquals(expectedName.toString(), actualInstance.getId().getName());
    assertEquals(
        InstanceConfigId.of(PROJECT, INSTANCE_CONFIG), actualInstance.getInstanceConfigId());
    assertEquals(DISPLAY_NAME, actualInstance.getDisplayName());
    assertEquals(NODE_COUNT, actualInstance.getNodeCount());
  }

  private static void assertUnaryCallFails(
      AbstractMessage canaryResponse,
      StatusRuntimeException exception,
      int failureCount,
      ErrorCode expectedErrorCode,
      MethodDescriptor<?, ?> expectedMethod,
      Runnable action) {
    addExceptions(exception, failureCount);
    // Queue a trailing response on failure/exhaustion tests so an unexpected retry succeeds and
    // fails the assertThrows check.
    mockInstanceAdmin.addResponse(canaryResponse);

    SpannerException actualException = assertThrows(SpannerException.class, action::run);

    assertEquals(expectedErrorCode, actualException.getErrorCode());
    assertRecordedCalls(expectedMethod, failureCount);
    assertEquals(0, mockInstanceAdmin.getRequests().size());
  }

  private static void assertSecondPageFails(
      AbstractMessage firstPageResponse,
      AbstractMessage canarySecondPageResponse,
      StatusRuntimeException exception,
      int failureCount,
      ErrorCode expectedErrorCode,
      MethodDescriptor<?, ?> expectedMethod,
      Supplier<Page<?>> listAction) {
    mockInstanceAdmin.addResponse(firstPageResponse);
    addExceptions(exception, failureCount);
    mockInstanceAdmin.addResponse(canarySecondPageResponse);

    Page<?> pagedListResponse = listAction.get();
    SpannerException actualException =
        assertThrows(
            SpannerException.class, () -> Lists.newArrayList(pagedListResponse.iterateAll()));

    assertEquals(expectedErrorCode, actualException.getErrorCode());
    assertRecordedCalls(expectedMethod, 1 + failureCount);
    assertEquals(1, mockInstanceAdmin.getRequests().size());
  }

  private static void assertOperationDoesNotRetry(
      String operationName,
      StatusRuntimeException exception,
      ErrorCode expectedErrorCode,
      MethodDescriptor<?, ?> expectedMethod,
      Supplier<OperationFuture<?, ?>> operationAction) {
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createCompletedInstanceOperation(operationName));

    ExecutionException executionException =
        assertThrows(ExecutionException.class, () -> operationAction.get().get());

    assertTrue(executionException.getCause() instanceof SpannerException);
    assertEquals(
        expectedErrorCode, ((SpannerException) executionException.getCause()).getErrorCode());
    assertRecordedCalls(expectedMethod, 1);
    assertEquals(0, mockInstanceAdmin.getRequests().size());
  }

  private static void assertListInstanceConfigsRetriesFirstPage(StatusRuntimeException exception) {
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createListInstanceConfigsResponse(0, "token0"));
    mockInstanceAdmin.addResponse(createListInstanceConfigsResponse(1, null));

    Page<InstanceConfig> pagedListResponse = client.listInstanceConfigs();
    List<InstanceConfig> configs = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListInstanceConfigsResult(configs);
    assertRecordedCalls(InstanceAdminGrpc.getListInstanceConfigsMethod(), 3);
  }

  private static void assertListInstanceConfigsRetriesSecondPage(StatusRuntimeException exception) {
    mockInstanceAdmin.addResponse(createListInstanceConfigsResponse(0, "token0"));
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createListInstanceConfigsResponse(1, null));

    Page<InstanceConfig> pagedListResponse = client.listInstanceConfigs();
    List<InstanceConfig> configs = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListInstanceConfigsResult(configs);
    assertRecordedCalls(InstanceAdminGrpc.getListInstanceConfigsMethod(), 3);
  }

  private static void assertGetInstanceConfigRetriesOn(StatusRuntimeException exception) {
    InstanceConfigName configName = InstanceConfigName.of(PROJECT, INSTANCE_CONFIG);
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createInstanceConfigProto(configName));

    InstanceConfig actualResponse = client.getInstanceConfig(INSTANCE_CONFIG);

    assertEquals(configName.toString(), actualResponse.getId().getName());
    assertEquals(DISPLAY_NAME, actualResponse.getDisplayName());
    assertEquals(LEADER_OPTIONS, actualResponse.getLeaderOptions());
    assertRecordedCalls(InstanceAdminGrpc.getGetInstanceConfigMethod(), 2);
    assertGetInstanceConfigRequest(configName);
  }

  private static void assertListInstancesRetriesFirstPage(StatusRuntimeException exception) {
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createListInstancesResponse(0, "token0"));
    mockInstanceAdmin.addResponse(createListInstancesResponse(1, null));

    Page<Instance> pagedListResponse = client.listInstances();
    List<Instance> instances = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListInstancesResult(instances);
    assertRecordedCalls(InstanceAdminGrpc.getListInstancesMethod(), 3);
  }

  private static void assertListInstancesRetriesSecondPage(StatusRuntimeException exception) {
    mockInstanceAdmin.addResponse(createListInstancesResponse(0, "token0"));
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createListInstancesResponse(1, null));

    Page<Instance> pagedListResponse = client.listInstances();
    List<Instance> instances = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListInstancesResult(instances);
    assertRecordedCalls(InstanceAdminGrpc.getListInstancesMethod(), 3);
  }

  private static void assertGetInstanceRetriesOn(StatusRuntimeException exception) {
    InstanceName instanceName = InstanceName.of(PROJECT, INSTANCE);
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(createInstanceProto(instanceName));

    Instance actualResponse = client.getInstance(INSTANCE);

    assertInstanceFields(actualResponse, instanceName);
    assertRecordedCalls(InstanceAdminGrpc.getGetInstanceMethod(), 2);
    assertGetInstanceRequest(instanceName);
  }

  private static void assertDeleteInstanceRetriesOn(StatusRuntimeException exception) {
    mockInstanceAdmin.addException(exception);
    mockInstanceAdmin.addResponse(Empty.getDefaultInstance());

    client.deleteInstance(INSTANCE);

    assertRecordedCalls(InstanceAdminGrpc.getDeleteInstanceMethod(), 2);
    assertDeleteInstanceRequest();
  }

  @Test
  public void listInstanceConfigsRetriesOnUnavailableFirstPage() {
    assertListInstanceConfigsRetriesFirstPage(UNAVAILABLE);
  }

  @Test
  public void listInstanceConfigsRetriesOnUnavailableSecondPage() {
    assertListInstanceConfigsRetriesSecondPage(UNAVAILABLE);
  }

  @Test
  public void listInstanceConfigsRetriesOnDeadlineExceededFirstPage() {
    assertListInstanceConfigsRetriesFirstPage(DEADLINE_EXCEEDED);
  }

  @Test
  public void listInstanceConfigsRetriesOnDeadlineExceededSecondPage() {
    assertListInstanceConfigsRetriesSecondPage(DEADLINE_EXCEEDED);
  }

  @Test
  public void listInstanceConfigsDoesNotRetryNonRetryableFirstPage() {
    assertUnaryCallFails(
        createListInstanceConfigsResponse(0, null),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getListInstanceConfigsMethod(),
        () -> client.listInstanceConfigs());
  }

  @Test
  public void listInstanceConfigsDoesNotRetryNonRetryableSecondPage() {
    assertSecondPageFails(
        createListInstanceConfigsResponse(0, "token0"),
        createListInstanceConfigsResponse(1, null),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getListInstanceConfigsMethod(),
        () -> client.listInstanceConfigs());
  }

  @Test
  public void listInstanceConfigsFailsWhenDeadlineExceededExhaustsRetriesFirstPage() {
    assertUnaryCallFails(
        createListInstanceConfigsResponse(0, null),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getListInstanceConfigsMethod(),
        () -> client.listInstanceConfigs());
  }

  @Test
  public void listInstanceConfigsFailsWhenDeadlineExceededExhaustsRetriesSecondPage() {
    assertSecondPageFails(
        createListInstanceConfigsResponse(0, "token0"),
        createListInstanceConfigsResponse(1, null),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getListInstanceConfigsMethod(),
        () -> client.listInstanceConfigs());
  }

  @Test
  public void getInstanceConfigRetriesOnUnavailable() {
    assertGetInstanceConfigRetriesOn(UNAVAILABLE);
  }

  @Test
  public void getInstanceConfigRetriesOnDeadlineExceeded() {
    assertGetInstanceConfigRetriesOn(DEADLINE_EXCEEDED);
  }

  @Test
  public void getInstanceConfigDoesNotRetryNonRetryable() {
    assertUnaryCallFails(
        createInstanceConfigProto(InstanceConfigName.of(PROJECT, INSTANCE_CONFIG)),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getGetInstanceConfigMethod(),
        () -> client.getInstanceConfig(INSTANCE_CONFIG));
  }

  @Test
  public void getInstanceConfigFailsWhenDeadlineExceededExhaustsRetries() {
    assertUnaryCallFails(
        createInstanceConfigProto(InstanceConfigName.of(PROJECT, INSTANCE_CONFIG)),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getGetInstanceConfigMethod(),
        () -> client.getInstanceConfig(INSTANCE_CONFIG));
  }

  @Test
  public void listInstancesRetriesOnUnavailableFirstPage() {
    assertListInstancesRetriesFirstPage(UNAVAILABLE);
  }

  @Test
  public void listInstancesRetriesOnUnavailableSecondPage() {
    assertListInstancesRetriesSecondPage(UNAVAILABLE);
  }

  @Test
  public void listInstancesRetriesOnDeadlineExceededFirstPage() {
    assertListInstancesRetriesFirstPage(DEADLINE_EXCEEDED);
  }

  @Test
  public void listInstancesRetriesOnDeadlineExceededSecondPage() {
    assertListInstancesRetriesSecondPage(DEADLINE_EXCEEDED);
  }

  @Test
  public void listInstancesDoesNotRetryNonRetryableFirstPage() {
    assertUnaryCallFails(
        createListInstancesResponse(0, null),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getListInstancesMethod(),
        () -> client.listInstances());
  }

  @Test
  public void listInstancesDoesNotRetryNonRetryableSecondPage() {
    assertSecondPageFails(
        createListInstancesResponse(0, "token0"),
        createListInstancesResponse(1, null),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getListInstancesMethod(),
        () -> client.listInstances());
  }

  @Test
  public void listInstancesFailsWhenDeadlineExceededExhaustsRetriesFirstPage() {
    assertUnaryCallFails(
        createListInstancesResponse(0, null),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getListInstancesMethod(),
        () -> client.listInstances());
  }

  @Test
  public void listInstancesFailsWhenDeadlineExceededExhaustsRetriesSecondPage() {
    assertSecondPageFails(
        createListInstancesResponse(0, "token0"),
        createListInstancesResponse(1, null),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getListInstancesMethod(),
        () -> client.listInstances());
  }

  @Test
  public void getInstanceRetriesOnUnavailable() {
    assertGetInstanceRetriesOn(UNAVAILABLE);
  }

  @Test
  public void getInstanceRetriesOnDeadlineExceeded() {
    assertGetInstanceRetriesOn(DEADLINE_EXCEEDED);
  }

  @Test
  public void getInstanceDoesNotRetryNonRetryable() {
    assertUnaryCallFails(
        createInstanceProto(InstanceName.of(PROJECT, INSTANCE)),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getGetInstanceMethod(),
        () -> client.getInstance(INSTANCE));
  }

  @Test
  public void getInstanceFailsWhenDeadlineExceededExhaustsRetries() {
    assertUnaryCallFails(
        createInstanceProto(InstanceName.of(PROJECT, INSTANCE)),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getGetInstanceMethod(),
        () -> client.getInstance(INSTANCE));
  }

  @Test
  public void createInstanceSucceeds() throws Exception {
    mockInstanceAdmin.addResponse(createCompletedInstanceOperation("createInstanceTest"));

    OperationFuture<Instance, CreateInstanceMetadata> operationFuture =
        client.createInstance(createInstanceInfo());
    Instance returnedInstance = operationFuture.get();

    assertInstanceFields(returnedInstance, InstanceName.of(PROJECT, INSTANCE));
    assertRecordedCalls(InstanceAdminGrpc.getCreateInstanceMethod(), 1);
    assertCreateInstanceRequest();
  }

  @Test
  public void createInstanceDoesNotRetryUnavailable() {
    assertOperationDoesNotRetry(
        "createInstanceTest",
        UNAVAILABLE,
        ErrorCode.UNAVAILABLE,
        InstanceAdminGrpc.getCreateInstanceMethod(),
        () -> client.createInstance(createInstanceInfo()));
  }

  @Test
  public void createInstanceDoesNotRetryDeadlineExceeded() {
    assertOperationDoesNotRetry(
        "createInstanceTest",
        DEADLINE_EXCEEDED,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getCreateInstanceMethod(),
        () -> client.createInstance(createInstanceInfo()));
  }

  @Test
  public void createInstanceDoesNotRetryNonRetryable() {
    assertOperationDoesNotRetry(
        "createInstanceTest",
        FAILED_PRECONDITION,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getCreateInstanceMethod(),
        () -> client.createInstance(createInstanceInfo()));
  }

  @Test
  public void updateInstanceSucceeds() throws Exception {
    mockInstanceAdmin.addResponse(createCompletedInstanceOperation("updateInstanceTest"));

    OperationFuture<Instance, UpdateInstanceMetadata> operationFuture =
        client.updateInstance(createInstanceInfo());
    Instance returnedInstance = operationFuture.get();

    assertInstanceFields(returnedInstance, InstanceName.of(PROJECT, INSTANCE));
    assertRecordedCalls(InstanceAdminGrpc.getUpdateInstanceMethod(), 1);
    assertUpdateInstanceRequest();
  }

  @Test
  public void updateInstanceDoesNotRetryUnavailable() {
    assertOperationDoesNotRetry(
        "updateInstanceTest",
        UNAVAILABLE,
        ErrorCode.UNAVAILABLE,
        InstanceAdminGrpc.getUpdateInstanceMethod(),
        () -> client.updateInstance(createInstanceInfo()));
  }

  @Test
  public void updateInstanceDoesNotRetryDeadlineExceeded() {
    assertOperationDoesNotRetry(
        "updateInstanceTest",
        DEADLINE_EXCEEDED,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getUpdateInstanceMethod(),
        () -> client.updateInstance(createInstanceInfo()));
  }

  @Test
  public void updateInstanceDoesNotRetryNonRetryable() {
    assertOperationDoesNotRetry(
        "updateInstanceTest",
        FAILED_PRECONDITION,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getUpdateInstanceMethod(),
        () -> client.updateInstance(createInstanceInfo()));
  }

  @Test
  public void deleteInstanceRetriesOnUnavailable() {
    assertDeleteInstanceRetriesOn(UNAVAILABLE);
  }

  @Test
  public void deleteInstanceRetriesOnDeadlineExceeded() {
    assertDeleteInstanceRetriesOn(DEADLINE_EXCEEDED);
  }

  @Test
  public void deleteInstanceDoesNotRetryNonRetryable() {
    assertUnaryCallFails(
        Empty.getDefaultInstance(),
        FAILED_PRECONDITION,
        1,
        ErrorCode.FAILED_PRECONDITION,
        InstanceAdminGrpc.getDeleteInstanceMethod(),
        () -> client.deleteInstance(INSTANCE));
  }

  @Test
  public void deleteInstanceFailsWhenDeadlineExceededExhaustsRetries() {
    assertUnaryCallFails(
        Empty.getDefaultInstance(),
        DEADLINE_EXCEEDED,
        MAX_ATTEMPTS,
        ErrorCode.DEADLINE_EXCEEDED,
        InstanceAdminGrpc.getDeleteInstanceMethod(),
        () -> client.deleteInstance(INSTANCE));
  }
}

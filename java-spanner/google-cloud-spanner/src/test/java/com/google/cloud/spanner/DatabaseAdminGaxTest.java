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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.Page;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.FixedTransportChannelProvider;
import com.google.cloud.NoCredentials;
import com.google.cloud.spanner.admin.database.v1.MockDatabaseAdminImpl;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Any;
import com.google.protobuf.Empty;
import com.google.spanner.admin.database.v1.DatabaseAdminGrpc;
import com.google.spanner.admin.database.v1.DatabaseName;
import com.google.spanner.admin.database.v1.DropDatabaseRequest;
import com.google.spanner.admin.database.v1.GetDatabaseRequest;
import com.google.spanner.admin.database.v1.ListDatabasesRequest;
import com.google.spanner.admin.database.v1.ListDatabasesResponse;
import com.google.spanner.admin.database.v1.UpdateDatabaseDdlMetadata;
import com.google.spanner.admin.database.v1.UpdateDatabaseDdlRequest;
import com.google.spanner.admin.instance.v1.InstanceName;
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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.jspecify.annotations.Nullable;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class DatabaseAdminGaxTest {
  private static final String PROJECT = "PROJECT";
  private static final String INSTANCE = "INSTANCE";
  private static final String DATABASE = "DATABASE";
  private static final String UPDATE_DDL_OPERATION_ID = "updateDatabaseDdlTest";
  private static final String UPDATE_DDL_STATEMENT = "CREATE TABLE FOO";
  private static final int MAX_ATTEMPTS = 3;
  // Distinctly shorter than DatabaseAdminStubSettings defaults (3600s) so tests can verify custom
  // timeout settings are propagated to gRPC CallOptions without sleeping.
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

  private static MockDatabaseAdminImpl mockDatabaseAdmin;
  private static Server server;
  private static ManagedChannel channel;
  private static CallRecordingInterceptor callRecordingInterceptor;
  private static Spanner spanner;
  private static DatabaseAdminClient client;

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
    mockDatabaseAdmin = new MockDatabaseAdminImpl();
    String serverName = InProcessServerBuilder.generateName();
    server =
        InProcessServerBuilder.forName(serverName).addService(mockDatabaseAdmin).build().start();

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
        .getDatabaseAdminStubSettingsBuilder()
        .applyToAllUnaryMethods(
            input -> {
              input.setRetrySettings(retrySettings);
              return null;
            });
    builder
        .getDatabaseAdminStubSettingsBuilder()
        .updateDatabaseDdlOperationSettings()
        .setInitialCallSettings(
            builder
                .getDatabaseAdminStubSettingsBuilder()
                .updateDatabaseDdlOperationSettings()
                .getInitialCallSettings()
                .toBuilder()
                .setRetrySettings(retrySettings)
                .build());
    spanner = builder.build().getService();
    client = spanner.getDatabaseAdminClient();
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
    mockDatabaseAdmin.reset();
    callRecordingInterceptor.reset();
  }

  private static void addExceptions(Exception exception, int count) {
    for (int index = 0; index < count; index++) {
      mockDatabaseAdmin.addException(exception);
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

  private static ListDatabasesResponse createListDatabasesResponse(
      int databaseIndex, @Nullable String nextPageToken) {
    com.google.spanner.admin.database.v1.Database database =
        com.google.spanner.admin.database.v1.Database.newBuilder()
            .setName(DatabaseName.of(PROJECT, INSTANCE, "test" + databaseIndex).toString())
            .build();
    ListDatabasesResponse.Builder builder =
        ListDatabasesResponse.newBuilder().addAllDatabases(Collections.singletonList(database));
    if (nextPageToken != null) {
      builder.setNextPageToken(nextPageToken);
    }
    return builder.build();
  }

  private static com.google.spanner.admin.database.v1.Database createDatabaseProto(
      DatabaseName databaseName) {
    return com.google.spanner.admin.database.v1.Database.newBuilder()
        .setName(databaseName.toString())
        .build();
  }

  private static Operation createCompletedUpdateDdlOperation() {
    return Operation.newBuilder()
        .setName(UPDATE_DDL_OPERATION_ID)
        .setDone(true)
        .setResponse(Any.pack(Empty.getDefaultInstance()))
        .build();
  }

  private static void assertTwoPageListDatabasesResult(List<Database> databases) {
    assertEquals(2, databases.size());
    assertEquals(
        DatabaseName.of(PROJECT, INSTANCE, "test0").toString(), databases.get(0).getId().getName());
    assertEquals(
        DatabaseName.of(PROJECT, INSTANCE, "test1").toString(), databases.get(1).getId().getName());

    List<AbstractMessage> actualRequests = mockDatabaseAdmin.getRequests();
    assertEquals(2, actualRequests.size());
    ListDatabasesRequest firstRequest = (ListDatabasesRequest) actualRequests.get(0);
    ListDatabasesRequest secondRequest = (ListDatabasesRequest) actualRequests.get(1);
    assertEquals(InstanceName.of(PROJECT, INSTANCE), InstanceName.parse(firstRequest.getParent()));
    assertEquals("", firstRequest.getPageToken());
    assertEquals(InstanceName.of(PROJECT, INSTANCE), InstanceName.parse(secondRequest.getParent()));
    assertEquals("token0", secondRequest.getPageToken());
  }

  private static void assertGetDatabaseRequest(DatabaseName databaseName) {
    List<AbstractMessage> actualRequests = mockDatabaseAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    assertEquals(databaseName.toString(), ((GetDatabaseRequest) actualRequests.get(0)).getName());
  }

  private static void assertUpdateDatabaseDdlRequest() {
    List<AbstractMessage> actualRequests = mockDatabaseAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    UpdateDatabaseDdlRequest request = (UpdateDatabaseDdlRequest) actualRequests.get(0);
    assertEquals(DatabaseName.of(PROJECT, INSTANCE, DATABASE).toString(), request.getDatabase());
    assertEquals(Collections.singletonList(UPDATE_DDL_STATEMENT), request.getStatementsList());
    assertEquals(UPDATE_DDL_OPERATION_ID, request.getOperationId());
  }

  private static void assertDropDatabaseRequest() {
    List<AbstractMessage> actualRequests = mockDatabaseAdmin.getRequests();
    assertEquals(1, actualRequests.size());
    assertEquals(
        DatabaseName.of(PROJECT, INSTANCE, DATABASE).toString(),
        ((DropDatabaseRequest) actualRequests.get(0)).getDatabase());
  }

  @Test
  public void listDatabasesRetriesOnUnavailableFirstPage() {
    mockDatabaseAdmin.addException(UNAVAILABLE);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    List<Database> databases = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListDatabasesResult(databases);
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 3);
  }

  @Test
  public void listDatabasesRetriesOnUnavailableSecondPage() {
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    mockDatabaseAdmin.addException(UNAVAILABLE);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    List<Database> databases = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListDatabasesResult(databases);
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 3);
  }

  @Test
  public void listDatabasesRetriesOnDeadlineExceededFirstPage() {
    mockDatabaseAdmin.addException(DEADLINE_EXCEEDED);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    List<Database> databases = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListDatabasesResult(databases);
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 3);
  }

  @Test
  public void listDatabasesRetriesOnDeadlineExceededSecondPage() {
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    mockDatabaseAdmin.addException(DEADLINE_EXCEEDED);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    List<Database> databases = Lists.newArrayList(pagedListResponse.iterateAll());

    assertTwoPageListDatabasesResult(databases);
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 3);
  }

  @Test
  public void listDatabasesDoesNotRetryNonRetryableFirstPage() {
    mockDatabaseAdmin.addException(FAILED_PRECONDITION);
    // Queue a trailing response on failure/exhaustion tests so an unexpected retry succeeds and
    // fails the assertThrows check.
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, null));

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.listDatabases(INSTANCE));

    assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 1);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void listDatabasesDoesNotRetryNonRetryableSecondPage() {
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    mockDatabaseAdmin.addException(FAILED_PRECONDITION);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    SpannerException exception =
        assertThrows(
            SpannerException.class, () -> Lists.newArrayList(pagedListResponse.iterateAll()));

    assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 2);
    assertEquals(1, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void listDatabasesFailsWhenDeadlineExceededExhaustsRetriesFirstPage() {
    addExceptions(DEADLINE_EXCEEDED, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, null));

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.listDatabases(INSTANCE));

    assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), MAX_ATTEMPTS);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void listDatabasesFailsWhenDeadlineExceededExhaustsRetriesSecondPage() {
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(0, "token0"));
    addExceptions(DEADLINE_EXCEEDED, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(createListDatabasesResponse(1, null));

    Page<Database> pagedListResponse = client.listDatabases(INSTANCE);
    SpannerException exception =
        assertThrows(
            SpannerException.class, () -> Lists.newArrayList(pagedListResponse.iterateAll()));

    assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getListDatabasesMethod(), 1 + MAX_ATTEMPTS);
    assertEquals(1, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void getDatabaseRetriesOnUnavailable() {
    DatabaseName databaseName = DatabaseName.of(PROJECT, INSTANCE, DATABASE);
    mockDatabaseAdmin.addException(UNAVAILABLE);
    mockDatabaseAdmin.addResponse(createDatabaseProto(databaseName));

    Database actualResponse = client.getDatabase(INSTANCE, DATABASE);

    assertEquals(databaseName.toString(), actualResponse.getId().getName());
    assertRecordedCalls(DatabaseAdminGrpc.getGetDatabaseMethod(), 2);
    assertGetDatabaseRequest(databaseName);
  }

  @Test
  public void getDatabaseRetriesOnDeadlineExceeded() {
    DatabaseName databaseName = DatabaseName.of(PROJECT, INSTANCE, DATABASE);
    mockDatabaseAdmin.addException(DEADLINE_EXCEEDED);
    mockDatabaseAdmin.addResponse(createDatabaseProto(databaseName));

    Database actualResponse = client.getDatabase(INSTANCE, DATABASE);

    assertEquals(databaseName.toString(), actualResponse.getId().getName());
    assertRecordedCalls(DatabaseAdminGrpc.getGetDatabaseMethod(), 2);
    assertGetDatabaseRequest(databaseName);
  }

  @Test
  public void getDatabaseDoesNotRetryNonRetryable() {
    DatabaseName databaseName = DatabaseName.of(PROJECT, INSTANCE, DATABASE);
    mockDatabaseAdmin.addException(FAILED_PRECONDITION);
    mockDatabaseAdmin.addResponse(createDatabaseProto(databaseName));

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.getDatabase(INSTANCE, DATABASE));

    assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getGetDatabaseMethod(), 1);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void getDatabaseFailsWhenUnavailableExhaustsRetries() {
    DatabaseName databaseName = DatabaseName.of(PROJECT, INSTANCE, DATABASE);
    addExceptions(UNAVAILABLE, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(createDatabaseProto(databaseName));

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.getDatabase(INSTANCE, DATABASE));

    assertEquals(ErrorCode.UNAVAILABLE, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getGetDatabaseMethod(), MAX_ATTEMPTS);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void getDatabaseFailsWhenDeadlineExceededExhaustsRetries() {
    DatabaseName databaseName = DatabaseName.of(PROJECT, INSTANCE, DATABASE);
    addExceptions(DEADLINE_EXCEEDED, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(createDatabaseProto(databaseName));

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.getDatabase(INSTANCE, DATABASE));

    assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getGetDatabaseMethod(), MAX_ATTEMPTS);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void updateDatabaseDdlRetriesOnUnavailable() throws Exception {
    mockDatabaseAdmin.addException(UNAVAILABLE);
    mockDatabaseAdmin.addResponse(createCompletedUpdateDdlOperation());

    OperationFuture<Void, UpdateDatabaseDdlMetadata> operationFuture =
        client.updateDatabaseDdl(
            INSTANCE,
            DATABASE,
            Collections.singletonList(UPDATE_DDL_STATEMENT),
            UPDATE_DDL_OPERATION_ID);
    operationFuture.get();

    assertRecordedCalls(DatabaseAdminGrpc.getUpdateDatabaseDdlMethod(), 2);
    assertUpdateDatabaseDdlRequest();
  }

  @Test
  public void updateDatabaseDdlRetriesOnDeadlineExceeded() throws Exception {
    mockDatabaseAdmin.addException(DEADLINE_EXCEEDED);
    mockDatabaseAdmin.addResponse(createCompletedUpdateDdlOperation());

    OperationFuture<Void, UpdateDatabaseDdlMetadata> operationFuture =
        client.updateDatabaseDdl(
            INSTANCE,
            DATABASE,
            Collections.singletonList(UPDATE_DDL_STATEMENT),
            UPDATE_DDL_OPERATION_ID);
    operationFuture.get();

    assertRecordedCalls(DatabaseAdminGrpc.getUpdateDatabaseDdlMethod(), 2);
    assertUpdateDatabaseDdlRequest();
  }

  @Test
  public void updateDatabaseDdlDoesNotRetryNonRetryable() {
    mockDatabaseAdmin.addException(FAILED_PRECONDITION);
    mockDatabaseAdmin.addResponse(createCompletedUpdateDdlOperation());

    OperationFuture<Void, UpdateDatabaseDdlMetadata> operationFuture =
        client.updateDatabaseDdl(
            INSTANCE,
            DATABASE,
            Collections.singletonList(UPDATE_DDL_STATEMENT),
            UPDATE_DDL_OPERATION_ID);
    ExecutionException executionException =
        assertThrows(ExecutionException.class, operationFuture::get);

    assertTrue(executionException.getCause() instanceof SpannerException);
    assertEquals(
        ErrorCode.FAILED_PRECONDITION,
        ((SpannerException) executionException.getCause()).getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getUpdateDatabaseDdlMethod(), 1);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void updateDatabaseDdlFailsWhenDeadlineExceededExhaustsRetries() {
    addExceptions(DEADLINE_EXCEEDED, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(createCompletedUpdateDdlOperation());

    OperationFuture<Void, UpdateDatabaseDdlMetadata> operationFuture =
        client.updateDatabaseDdl(
            INSTANCE,
            DATABASE,
            Collections.singletonList(UPDATE_DDL_STATEMENT),
            UPDATE_DDL_OPERATION_ID);
    ExecutionException executionException =
        assertThrows(ExecutionException.class, operationFuture::get);

    assertTrue(executionException.getCause() instanceof SpannerException);
    assertEquals(
        ErrorCode.DEADLINE_EXCEEDED,
        ((SpannerException) executionException.getCause()).getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getUpdateDatabaseDdlMethod(), MAX_ATTEMPTS);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void dropDatabaseRetriesOnUnavailable() {
    mockDatabaseAdmin.addException(UNAVAILABLE);
    mockDatabaseAdmin.addResponse(Empty.getDefaultInstance());

    client.dropDatabase(INSTANCE, DATABASE);

    assertRecordedCalls(DatabaseAdminGrpc.getDropDatabaseMethod(), 2);
    assertDropDatabaseRequest();
  }

  @Test
  public void dropDatabaseRetriesOnDeadlineExceeded() {
    mockDatabaseAdmin.addException(DEADLINE_EXCEEDED);
    mockDatabaseAdmin.addResponse(Empty.getDefaultInstance());

    client.dropDatabase(INSTANCE, DATABASE);

    assertRecordedCalls(DatabaseAdminGrpc.getDropDatabaseMethod(), 2);
    assertDropDatabaseRequest();
  }

  @Test
  public void dropDatabaseDoesNotRetryNonRetryable() {
    mockDatabaseAdmin.addException(FAILED_PRECONDITION);
    mockDatabaseAdmin.addResponse(Empty.getDefaultInstance());

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.dropDatabase(INSTANCE, DATABASE));

    assertEquals(ErrorCode.FAILED_PRECONDITION, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getDropDatabaseMethod(), 1);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }

  @Test
  public void dropDatabaseFailsWhenDeadlineExceededExhaustsRetries() {
    addExceptions(DEADLINE_EXCEEDED, MAX_ATTEMPTS);
    mockDatabaseAdmin.addResponse(Empty.getDefaultInstance());

    SpannerException exception =
        assertThrows(SpannerException.class, () -> client.dropDatabase(INSTANCE, DATABASE));

    assertEquals(ErrorCode.DEADLINE_EXCEEDED, exception.getErrorCode());
    assertRecordedCalls(DatabaseAdminGrpc.getDropDatabaseMethod(), MAX_ATTEMPTS);
    assertEquals(0, mockDatabaseAdmin.getRequests().size());
  }
}

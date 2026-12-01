/*
 * Copyright 2026 Google LLC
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
package com.google.cloud.bigtable.testproxy;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.ServerStreamingCallable;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.bigtable.v2.Mutation;
import com.google.bigtable.v2.ReadModifyWriteRule;
import com.google.cloud.bigtable.data.v2.BigtableDataClient;
import com.google.cloud.bigtable.data.v2.BigtableDataSettings;
import com.google.cloud.bigtable.data.v2.models.Query;
import com.google.cloud.bigtable.data.v2.models.ReadModifyWriteRow;
import com.google.cloud.bigtable.data.v2.models.Row;
import com.google.cloud.bigtable.data.v2.models.RowCell;
import com.google.cloud.bigtable.data.v2.stub.EnhancedBigtableStubSettings;
import com.google.cloud.bigtable.testproxy.CbtTestProxy.CbtClient;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.protobuf.util.Durations;
import com.google.rpc.Code;
import io.grpc.stub.StreamObserver;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.ArgumentCaptor;

@RunWith(JUnit4.class)
public class CbtTestProxyTest {

  private static final String CLIENT_ID = "test-client";
  private static final String TABLE_NAME =
      "projects/my-project/instances/my-instance/tables/my-table";

  private BigtableDataSettings settings;
  private BigtableDataClient mockDataClient;
  private CbtTestProxy proxy;

  @Before
  public void setUp() {
    mockDataClient = mock(BigtableDataClient.class);
    settings =
        BigtableDataSettings.newBuilderForEmulator(8080)
            .setProjectId("my-project")
            .setInstanceId("my-instance")
            .build();
    proxy = CbtTestProxy.create();
    proxy.idClientMap.put(CLIENT_ID, CbtClient.create(settings, mockDataClient));
  }

  @Test
  public void testReadRowNotFoundEmitsEmptyRowResultWithOkStatus() {
    @SuppressWarnings("unchecked")
    UnaryCallable<Query, Row> readRowCallable = mock(UnaryCallable.class);
    when(mockDataClient.readRowCallable()).thenReturn(readRowCallable);
    when(readRowCallable.call(any(Query.class), any(ApiCallContext.class))).thenReturn(null);

    @SuppressWarnings("unchecked")
    StreamObserver<RowResult> responseObserver = mock(StreamObserver.class);
    ReadRowRequest request =
        ReadRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setTableName(TABLE_NAME)
            .setRowKey("missing-row")
            .build();

    proxy.readRow(request, responseObserver);

    ArgumentCaptor<RowResult> resultCaptor = ArgumentCaptor.forClass(RowResult.class);
    verify(responseObserver).onNext(resultCaptor.capture());
    verify(responseObserver).onCompleted();

    RowResult result = resultCaptor.getValue();
    assertThat(result.getStatus().getCode()).isEqualTo(Code.OK.getNumber());
    assertThat(result.hasRow()).isFalse();
  }

  @Test
  public void testReadRowFoundEmitsPopulatedRowResultWithOkStatus() {
    Row row =
        Row.create(
            ByteString.copyFromUtf8("row-1"),
            ImmutableList.of(
                RowCell.create(
                    "cf",
                    ByteString.copyFromUtf8("col"),
                    1000L,
                    ImmutableList.of(),
                    ByteString.copyFromUtf8("val"))));
    @SuppressWarnings("unchecked")
    UnaryCallable<Query, Row> readRowCallable = mock(UnaryCallable.class);
    when(mockDataClient.readRowCallable()).thenReturn(readRowCallable);
    when(readRowCallable.call(any(Query.class), any(ApiCallContext.class))).thenReturn(row);

    @SuppressWarnings("unchecked")
    StreamObserver<RowResult> responseObserver = mock(StreamObserver.class);
    ReadRowRequest request =
        ReadRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setTableName(TABLE_NAME)
            .setRowKey("row-1")
            .build();

    proxy.readRow(request, responseObserver);

    ArgumentCaptor<RowResult> resultCaptor = ArgumentCaptor.forClass(RowResult.class);
    verify(responseObserver).onNext(resultCaptor.capture());
    verify(responseObserver).onCompleted();

    RowResult result = resultCaptor.getValue();
    assertThat(result.getStatus().getCode()).isEqualTo(Code.OK.getNumber());
    assertThat(result.hasRow()).isTrue();
    assertThat(result.getRow().getKey()).isEqualTo(ByteString.copyFromUtf8("row-1"));
  }

  @Test
  public void testReadModifyWriteRowNullEmitsEmptyRowResultWithOkStatus() {
    @SuppressWarnings("unchecked")
    UnaryCallable<ReadModifyWriteRow, Row> rmwCallable = mock(UnaryCallable.class);
    when(mockDataClient.readModifyWriteRowCallable()).thenReturn(rmwCallable);
    when(rmwCallable.call(any(ReadModifyWriteRow.class), any(ApiCallContext.class)))
        .thenReturn(null);

    @SuppressWarnings("unchecked")
    StreamObserver<RowResult> responseObserver = mock(StreamObserver.class);
    ReadModifyWriteRowRequest request =
        ReadModifyWriteRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.ReadModifyWriteRowRequest.newBuilder()
                    .setTableName(TABLE_NAME)
                    .setRowKey(ByteString.copyFromUtf8("rmw-row"))
                    .addRules(
                        ReadModifyWriteRule.newBuilder()
                            .setFamilyName("cf")
                            .setColumnQualifier(ByteString.copyFromUtf8("col"))
                            .setAppendValue(ByteString.copyFromUtf8("v"))))
            .build();

    proxy.readModifyWriteRow(request, responseObserver);

    ArgumentCaptor<RowResult> resultCaptor = ArgumentCaptor.forClass(RowResult.class);
    verify(responseObserver).onNext(resultCaptor.capture());
    verify(responseObserver).onCompleted();

    RowResult result = resultCaptor.getValue();
    assertThat(result.getStatus().getCode()).isEqualTo(Code.OK.getNumber());
    assertThat(result.hasRow()).isFalse();
  }

  @Test
  public void testClientLevelPerOperationTimeoutAppliedPerCall() {
    assertAllOperationsTimeout(Optional.empty(), Optional.empty(), Optional.empty());
    assertAllOperationsTimeout(
        Optional.of(Duration.ofMillis(50)), Optional.empty(), Optional.of(Duration.ofMillis(50)));
    assertAllOperationsTimeout(
        Optional.of(Duration.ofMinutes(10)), Optional.empty(), Optional.of(Duration.ofMinutes(10)));
  }

  @Test
  public void testPerOperationTimeoutSupersedesClientTimeout() {
    // Longer request timeout supersedes shorter client timeout without inheriting its RPC clamping.
    assertAllOperationsTimeout(
        Optional.of(Duration.ofMillis(50)),
        Optional.of(Durations.fromMinutes(10)),
        Optional.of(Duration.ofMinutes(10)));
    // Shorter request timeout supersedes longer client timeout and clamps RPC timeouts.
    assertAllOperationsTimeout(
        Optional.of(Duration.ofMinutes(10)),
        Optional.of(Durations.fromMillis(50)),
        Optional.of(Duration.ofMillis(50)));
    // Non-positive request timeout falls back to the client timeout.
    assertAllOperationsTimeout(
        Optional.of(Duration.ofMillis(50)),
        Optional.of(Durations.ZERO),
        Optional.of(Duration.ofMillis(50)));
  }

  private void assertAllOperationsTimeout(
      Optional<Duration> clientTimeout,
      Optional<com.google.protobuf.Duration> requestTimeout,
      Optional<Duration> expectedTimeout) {
    proxy.idClientMap.put(CLIENT_ID, CbtClient.create(settings, mockDataClient, clientTimeout));
    AtomicReference<ApiCallContext> captured = new AtomicReference<>();
    when(mockDataClient.readRowCallable()).thenReturn(recordingUnary(null, captured));
    when(mockDataClient.readRowsCallable()).thenReturn(recordingStreaming(captured));
    when(mockDataClient.mutateRowCallable()).thenReturn(recordingUnary(null, captured));
    when(mockDataClient.bulkMutationCallable()).thenReturn(recordingUnary(null, captured));
    when(mockDataClient.sampleRowKeysCallable())
        .thenReturn(recordingUnary(ImmutableList.of(), captured));
    when(mockDataClient.checkAndMutateRowCallable()).thenReturn(recordingUnary(true, captured));
    when(mockDataClient.readModifyWriteRowCallable()).thenReturn(recordingUnary(null, captured));

    EnhancedBigtableStubSettings stub = settings.getStubSettings();
    ByteString rowKey = ByteString.copyFromUtf8("row-1");
    Mutation setCell =
        Mutation.newBuilder()
            .setSetCell(
                Mutation.SetCell.newBuilder()
                    .setFamilyName("cf")
                    .setColumnQualifier(ByteString.copyFromUtf8("q"))
                    .setTimestampMicros(1000L)
                    .setValue(ByteString.copyFromUtf8("v")))
            .build();

    ReadRowRequest.Builder readRow =
        ReadRowRequest.newBuilder().setClientId(CLIENT_ID).setTableName(TABLE_NAME).setRowKey("r");
    requestTimeout.ifPresent(readRow::setPerOperationTimeout);
    proxy.readRow(readRow.build(), noopObserver());
    assertTimeout(captured, stub.readRowSettings().getRetrySettings(), expectedTimeout);

    ReadRowsRequest.Builder readRows =
        ReadRowsRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.ReadRowsRequest.newBuilder().setTableName(TABLE_NAME));
    requestTimeout.ifPresent(readRows::setPerOperationTimeout);
    proxy.readRows(readRows.build(), noopObserver());
    assertTimeout(captured, stub.readRowsSettings().getRetrySettings(), expectedTimeout);

    MutateRowRequest.Builder mutateRow =
        MutateRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.MutateRowRequest.newBuilder()
                    .setTableName(TABLE_NAME)
                    .setRowKey(rowKey)
                    .addMutations(setCell));
    requestTimeout.ifPresent(mutateRow::setPerOperationTimeout);
    proxy.mutateRow(mutateRow.build(), noopObserver());
    assertTimeout(captured, stub.mutateRowSettings().getRetrySettings(), expectedTimeout);

    MutateRowsRequest.Builder mutateRows =
        MutateRowsRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.MutateRowsRequest.newBuilder()
                    .setTableName(TABLE_NAME)
                    .addEntries(
                        com.google.bigtable.v2.MutateRowsRequest.Entry.newBuilder()
                            .setRowKey(rowKey)
                            .addMutations(setCell)));
    requestTimeout.ifPresent(mutateRows::setPerOperationTimeout);
    proxy.bulkMutateRows(mutateRows.build(), noopObserver());
    assertTimeout(captured, stub.bulkMutateRowsSettings().getRetrySettings(), expectedTimeout);

    SampleRowKeysRequest.Builder sampleKeys =
        SampleRowKeysRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.SampleRowKeysRequest.newBuilder().setTableName(TABLE_NAME));
    requestTimeout.ifPresent(sampleKeys::setPerOperationTimeout);
    proxy.sampleRowKeys(sampleKeys.build(), noopObserver());
    assertTimeout(captured, stub.sampleRowKeysSettings().getRetrySettings(), expectedTimeout);

    CheckAndMutateRowRequest.Builder checkAndMutate =
        CheckAndMutateRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.CheckAndMutateRowRequest.newBuilder()
                    .setTableName(TABLE_NAME)
                    .setRowKey(rowKey)
                    .addTrueMutations(setCell));
    requestTimeout.ifPresent(checkAndMutate::setPerOperationTimeout);
    proxy.checkAndMutateRow(checkAndMutate.build(), noopObserver());
    assertTimeout(captured, stub.checkAndMutateRowSettings().getRetrySettings(), expectedTimeout);

    ReadModifyWriteRowRequest.Builder rmw =
        ReadModifyWriteRowRequest.newBuilder()
            .setClientId(CLIENT_ID)
            .setRequest(
                com.google.bigtable.v2.ReadModifyWriteRowRequest.newBuilder()
                    .setTableName(TABLE_NAME)
                    .setRowKey(rowKey)
                    .addRules(
                        ReadModifyWriteRule.newBuilder()
                            .setFamilyName("cf")
                            .setColumnQualifier(ByteString.copyFromUtf8("q"))
                            .setAppendValue(ByteString.copyFromUtf8("v"))));
    requestTimeout.ifPresent(rmw::setPerOperationTimeout);
    proxy.readModifyWriteRow(rmw.build(), noopObserver());
    assertTimeout(captured, stub.readModifyWriteRowSettings().getRetrySettings(), expectedTimeout);
  }

  private static void assertTimeout(
      AtomicReference<ApiCallContext> captured,
      RetrySettings defaults,
      Optional<Duration> expected) {
    RetrySettings actual = ((GrpcCallContext) captured.getAndSet(null)).getRetrySettings();
    if (!expected.isPresent()) {
      assertThat(actual).isNull();
      return;
    }
    Duration timeout = expected.get();
    assertThat(actual.getTotalTimeoutDuration()).isEqualTo(timeout);
    assertThat(actual.getInitialRpcTimeoutDuration())
        .isEqualTo(minDuration(defaults.getInitialRpcTimeoutDuration(), timeout));
    assertThat(actual.getMaxRpcTimeoutDuration())
        .isEqualTo(minDuration(defaults.getMaxRpcTimeoutDuration(), timeout));
  }

  private static Duration minDuration(Duration a, Duration b) {
    return a.compareTo(b) <= 0 ? a : b;
  }

  private static <ReqT, RespT> UnaryCallable<ReqT, RespT> recordingUnary(
      RespT response, AtomicReference<ApiCallContext> captured) {
    return new UnaryCallable<ReqT, RespT>() {
      @Override
      public ApiFuture<RespT> futureCall(ReqT request, ApiCallContext context) {
        captured.set(context);
        return ApiFutures.immediateFuture(response);
      }
    };
  }

  private static <ReqT, RespT> ServerStreamingCallable<ReqT, RespT> recordingStreaming(
      AtomicReference<ApiCallContext> captured) {
    return new ServerStreamingCallable<ReqT, RespT>() {
      @Override
      public void call(
          ReqT request, ResponseObserver<RespT> responseObserver, ApiCallContext context) {
        captured.set(context);
        responseObserver.onComplete();
      }
    };
  }

  @SuppressWarnings("unchecked")
  private static <T> StreamObserver<T> noopObserver() {
    return mock(StreamObserver.class);
  }
}

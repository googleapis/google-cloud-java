/*
 * Copyright 2017 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFutures;
import com.google.api.core.NanoClock;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.cloud.Timestamp;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.cloud.grpc.GrpcTransportOptions.ExecutorFactory;
import com.google.cloud.spanner.XGoogSpannerRequestId.NoopRequestIdCreator;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.cloud.spanner.v1.stub.SpannerStubSettings;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.protobuf.ListValue;
import com.google.protobuf.util.Timestamps;
import com.google.spanner.v1.BeginTransactionRequest;
import com.google.spanner.v1.CommitRequest;
import com.google.spanner.v1.CommitResponse;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.Mutation.Write;
import com.google.spanner.v1.PartialResultSet;
import com.google.spanner.v1.ReadRequest;
import com.google.spanner.v1.RequestOptions;
import com.google.spanner.v1.ResultSetMetadata;
import com.google.spanner.v1.RollbackRequest;
import com.google.spanner.v1.Session;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionOptions;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.context.Scope;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/** Unit tests for {@link com.google.cloud.spanner.SessionImpl}. */
@RunWith(JUnit4.class)
public class SessionImplTest {
  @Mock private SpannerRpc rpc;
  @Mock private SpannerOptions spannerOptions;
  private com.google.cloud.spanner.Session session;
  @Captor private ArgumentCaptor<Map<SpannerRpc.Option, Object>> optionsCaptor;
  private Map<SpannerRpc.Option, Object> options;

  @BeforeClass
  public static void setupOpenTelemetry() {
    SpannerOptions.resetActiveTracingFramework();
    SpannerOptions.enableOpenTelemetryTraces();
  }

  @AfterClass
  public static void resetOpenTelemetry() {
    SpannerOptions.resetActiveTracingFramework();
  }

  @SuppressWarnings("unchecked")
  @Before
  public void setUp() {
    MockitoAnnotations.initMocks(this);
    when(spannerOptions.getNumChannels()).thenReturn(4);
    when(spannerOptions.getDefaultTransactionOptions())
        .thenReturn(TransactionOptions.getDefaultInstance());
    when(spannerOptions.getDefaultQueryOptions(Mockito.any(DatabaseId.class)))
        .thenReturn(ExecuteSqlRequest.QueryOptions.getDefaultInstance());
    when(spannerOptions.getPrefetchChunks()).thenReturn(1);
    when(spannerOptions.getDatabaseRole()).thenReturn("role");
    when(spannerOptions.getRetrySettings()).thenReturn(RetrySettings.newBuilder().build());
    when(spannerOptions.getClock()).thenReturn(NanoClock.getDefaultClock());
    when(spannerOptions.getSessionLabels()).thenReturn(Collections.emptyMap());
    GrpcTransportOptions transportOptions = mock(GrpcTransportOptions.class);
    when(transportOptions.getExecutorFactory()).thenReturn(mock(ExecutorFactory.class));
    when(spannerOptions.getTransportOptions()).thenReturn(transportOptions);
    SessionPoolOptions sessionPoolOptions = mock(SessionPoolOptions.class);
    when(sessionPoolOptions.getPoolMaintainerClock()).thenReturn(Clock.INSTANCE);
    when(spannerOptions.getSessionPoolOptions()).thenReturn(sessionPoolOptions);
    when(spannerOptions.getOpenTelemetry()).thenReturn(OpenTelemetry.noop());
    when(spannerOptions.getTracingOpenTelemetry()).thenReturn(OpenTelemetry.noop());
    @SuppressWarnings("resource")
    SpannerImpl spanner = new SpannerImpl(rpc, spannerOptions);
    String dbName = "projects/p1/instances/i1/databases/d1";
    String sessionName = dbName + "/sessions/s1";
    DatabaseId db = DatabaseId.of(dbName);

    Session sessionProto = Session.newBuilder().setName(sessionName).build();
    Mockito.when(
            rpc.createSession(
                Mockito.eq(dbName), Mockito.anyString(), Mockito.anyMap(), optionsCaptor.capture()))
        .thenReturn(sessionProto);
    Transaction txn = Transaction.newBuilder().setId(ByteString.copyFromUtf8("TEST")).build();
    Mockito.when(
            rpc.beginTransactionAsync(
                Mockito.any(BeginTransactionRequest.class),
                Mockito.any(Map.class),
                Mockito.anyBoolean()))
        .thenReturn(ApiFutures.immediateFuture(txn));
    CommitResponse commitResponse =
        CommitResponse.newBuilder()
            .setCommitTimestamp(com.google.protobuf.Timestamp.getDefaultInstance())
            .build();
    Mockito.when(
            rpc.commitAsync(Mockito.any(CommitRequest.class), Mockito.any(Map.class), eq(true)))
        .thenReturn(ApiFutures.immediateFuture(commitResponse));
    Mockito.when(rpc.rollbackAsync(Mockito.any(RollbackRequest.class), Mockito.anyMap(), eq(true)))
        .thenReturn(ApiFutures.immediateFuture(Empty.getDefaultInstance()));
    when(rpc.getReadRetrySettings())
        .thenReturn(SpannerStubSettings.newBuilder().streamingReadSettings().getRetrySettings());
    when(rpc.getReadRetryableCodes())
        .thenReturn(SpannerStubSettings.newBuilder().streamingReadSettings().getRetryableCodes());
    when(rpc.getExecuteQueryRetrySettings())
        .thenReturn(
            SpannerStubSettings.newBuilder().executeStreamingSqlSettings().getRetrySettings());
    when(rpc.getExecuteQueryRetryableCodes())
        .thenReturn(
            SpannerStubSettings.newBuilder().executeStreamingSqlSettings().getRetryableCodes());
    when(rpc.getCommitRetrySettings())
        .thenReturn(SpannerStubSettings.newBuilder().commitSettings().getRetrySettings());
    when(rpc.getRequestIdCreator()).thenReturn(NoopRequestIdCreator.INSTANCE);
    session = spanner.getSessionClient(db).createSession();
    Span oTspan = mock(Span.class);
    ISpan span = new OpenTelemetrySpan(oTspan);
    when(oTspan.makeCurrent()).thenReturn(mock(Scope.class));
    ((SessionImpl) session).setCurrentSpan(span);
    // We expect the same options, "options", on all calls on "session".
    options = optionsCaptor.getValue();
  }

  private void doNestedRwTransaction() {
    session
        .readWriteTransaction()
        .run(
            transaction -> {
              session.readWriteTransaction().run(transaction1 -> null);

              return null;
            });
  }

  @Test
  public void testBeginTransactionWithClientContext() {
    RequestOptions.ClientContext clientContext =
        RequestOptions.ClientContext.newBuilder()
            .putSecureContext(
                "key", com.google.protobuf.Value.newBuilder().setStringValue("value").build())
            .build();
    Mockito.when(
            rpc.beginTransactionAsync(
                Mockito.any(BeginTransactionRequest.class), anyMap(), eq(true)))
        .thenReturn(
            ApiFutures.immediateFuture(
                Transaction.newBuilder().setId(ByteString.copyFromUtf8("tx")).build()));

    ((SessionImpl) session)
        .beginTransactionAsync(
            Options.fromTransactionOptions(
                Options.priority(Options.RpcPriority.HIGH),
                Options.tag("tag"),
                Options.clientContext(clientContext)),
            true,
            Collections.emptyMap(),
            null,
            null);

    ArgumentCaptor<BeginTransactionRequest> requestCaptor =
        ArgumentCaptor.forClass(BeginTransactionRequest.class);
    Mockito.verify(rpc).beginTransactionAsync(requestCaptor.capture(), anyMap(), eq(true));
    BeginTransactionRequest request = requestCaptor.getValue();
    RequestOptions requestOptions = request.getRequestOptions();
    assertEquals(RequestOptions.Priority.PRIORITY_HIGH, requestOptions.getPriority());
    // TransactionTag should NOT be set because session is not multiplexed.
    assertEquals("", requestOptions.getTransactionTag());
    assertEquals(clientContext, requestOptions.getClientContext());
  }

  @Test
  public void nestedReadWriteTxnThrows() {
    SpannerException e = assertThrows(SpannerException.class, () -> doNestedRwTransaction());
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
    assertThat(e.getMessage()).contains("not supported");
  }

  @Test
  public void nestedReadOnlyTxnThrows() {
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () ->
                session
                    .readWriteTransaction()
                    .run(
                        transaction -> {
                          session.readOnlyTransaction().getReadTimestamp();
                          return null;
                        }));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
    assertThat(e.getMessage()).contains("not supported");
  }

  @Test
  public void nestedSingleUseReadTxnThrows() {
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () ->
                session
                    .readWriteTransaction()
                    .run(
                        transaction -> {
                          session.singleUseReadOnlyTransaction();
                          return null;
                        }));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
    assertThat(e.getMessage()).contains("not supported");
  }

  @Test
  public void nestedTxnSucceedsWhenAllowed() {
    session
        .readWriteTransaction()
        .allowNestedTransaction()
        .run(
            transaction -> {
              session.singleUseReadOnlyTransaction();
              return null;
            });
  }

  @Test
  public void writeAtLeastOnce() throws ParseException {
    String timestampString = "2015-10-01T10:54:20.021Z";
    com.google.protobuf.Timestamp t = Timestamps.parse(timestampString);
    Transaction txnMetadata = Transaction.newBuilder().setReadTimestamp(t).build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), Mockito.eq(options), eq(false)))
        .thenReturn(txnMetadata);
    ArgumentCaptor<CommitRequest> commit = ArgumentCaptor.forClass(CommitRequest.class);
    CommitResponse response =
        CommitResponse.newBuilder().setCommitTimestamp(Timestamps.parse(timestampString)).build();
    Mockito.when(rpc.commit(commit.capture(), anyMap(), eq(true))).thenReturn(response);

    Timestamp timestamp =
        session.writeAtLeastOnce(
            Collections.singletonList(Mutation.newInsertBuilder("T").set("C").to("x").build()));
    assertThat(timestamp.getSeconds())
        .isEqualTo(utcTimeSeconds(2015, Calendar.OCTOBER, 1, 10, 54, 20));
    assertThat(timestamp.getNanos()).isEqualTo(TimeUnit.MILLISECONDS.toNanos(21));

    CommitRequest request = commit.getValue();
    assertThat(request.getSingleUseTransaction()).isNotNull();
    assertThat(request.getSingleUseTransaction().getReadWrite()).isNotNull();
    com.google.spanner.v1.Mutation mutation =
        com.google.spanner.v1.Mutation.newBuilder()
            .setInsert(
                Write.newBuilder()
                    .setTable("T")
                    .addColumns("C")
                    .addValues(
                        ListValue.newBuilder()
                            .addValues(com.google.protobuf.Value.newBuilder().setStringValue("x"))))
            .build();
    assertThat(request.getMutationsList()).containsExactly(mutation);
  }

  @Test
  public void writeAtLeastOnceWithOptions() throws ParseException {
    String tag = "app=spanner,env=test";
    String timestampString = "2015-10-01T10:54:20.021Z";
    ArgumentCaptor<CommitRequest> commit = ArgumentCaptor.forClass(CommitRequest.class);
    CommitResponse response =
        CommitResponse.newBuilder().setCommitTimestamp(Timestamps.parse(timestampString)).build();
    Mockito.when(rpc.commit(commit.capture(), anyMap(), eq(true))).thenReturn(response);
    session.writeAtLeastOnceWithOptions(
        Collections.singletonList(Mutation.newInsertBuilder("T").set("C").to("x").build()),
        Options.tag(tag));

    CommitRequest request = commit.getValue();
    assertThat(request.getRequestOptions().getTransactionTag()).isEqualTo(tag);
    com.google.spanner.v1.Mutation mutation =
        com.google.spanner.v1.Mutation.newBuilder()
            .setInsert(
                Write.newBuilder()
                    .setTable("T")
                    .addColumns("C")
                    .addValues(
                        ListValue.newBuilder()
                            .addValues(com.google.protobuf.Value.newBuilder().setStringValue("x"))))
            .build();
    assertThat(request.getMutationsList()).containsExactly(mutation);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void singleUseReadUsesChannelIdAffinityWhenGrpcGcpEnabled() {
    when(spannerOptions.isGrpcGcpExtensionEnabled()).thenReturn(true);
    ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    ArgumentCaptor<Map<SpannerRpc.Option, Object>> readOptionsCaptor =
        ArgumentCaptor.forClass((Class) Map.class);
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build();
    Mockito.when(
            rpc.read(
                Mockito.any(), consumer.capture(), readOptionsCaptor.capture(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onPartialResultSet(resultSet);
              consumer.getValue().onCompleted();
              return new NoOpStreamingCall();
            });

    session
        .singleUse(TimestampBound.strong())
        .readRow("Dummy", Key.of(), Collections.singletonList("C"));

    Map<SpannerRpc.Option, Object> readOptions = readOptionsCaptor.getValue();
    assertThat(readOptions).isNotSameInstanceAs(options);
    assertThat(readOptions).containsKey(SpannerRpc.Option.CHANNEL_ID_AFFINITY);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void multiUseReadOnlyTransactionUsesChannelIdAffinityWhenGrpcGcpEnabled()
      throws ParseException {
    when(spannerOptions.isGrpcGcpExtensionEnabled()).thenReturn(true);
    ArgumentCaptor<Map<SpannerRpc.Option, Object>> beginOptionsCaptor =
        ArgumentCaptor.forClass((Class) Map.class);
    Transaction txnMetadata =
        Transaction.newBuilder()
            .setId(ByteString.copyFromUtf8("x"))
            .setReadTimestamp(Timestamps.parse("2015-10-01T10:54:20.021Z"))
            .build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), beginOptionsCaptor.capture(), eq(false)))
        .thenReturn(txnMetadata);
    mockRead(
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build());

    session
        .readOnlyTransaction(TimestampBound.strong())
        .readRow("Dummy", Key.of(), Collections.singletonList("C"));

    Map<SpannerRpc.Option, Object> beginOptions = beginOptionsCaptor.getValue();
    assertThat(beginOptions).isNotSameInstanceAs(options);
    assertThat(beginOptions).containsKey(SpannerRpc.Option.CHANNEL_ID_AFFINITY);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void
      multiUseReadOnlyTransactionCloseDoesNotClearGrpcGcpAffinityWhenUsingChannelIdAffinity()
          throws ParseException {
    when(spannerOptions.isGrpcGcpExtensionEnabled()).thenReturn(true);
    ArgumentCaptor<Map<SpannerRpc.Option, Object>> beginOptionsCaptor =
        ArgumentCaptor.forClass((Class) Map.class);
    Transaction txnMetadata =
        Transaction.newBuilder()
            .setId(ByteString.copyFromUtf8("x"))
            .setReadTimestamp(Timestamps.parse("2015-10-01T10:54:20.021Z"))
            .build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), beginOptionsCaptor.capture(), eq(false)))
        .thenReturn(txnMetadata);
    mockRead(
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build());

    ReadOnlyTransaction txn = session.readOnlyTransaction(TimestampBound.strong());
    txn.readRow("Dummy", Key.of(), Collections.singletonList("C"));
    txn.close();

    assertThat(beginOptionsCaptor.getValue()).containsKey(SpannerRpc.Option.CHANNEL_ID_AFFINITY);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void readWriteTransactionUsesChannelIdAffinityWhenGrpcGcpEnabled() {
    when(spannerOptions.isGrpcGcpExtensionEnabled()).thenReturn(true);
    ArgumentCaptor<Map<SpannerRpc.Option, Object>> beginOptionsCaptor =
        ArgumentCaptor.forClass((Class) Map.class);
    Mockito.when(
            rpc.beginTransactionAsync(
                Mockito.any(BeginTransactionRequest.class), beginOptionsCaptor.capture(), eq(true)))
        .thenReturn(
            ApiFutures.immediateFuture(
                Transaction.newBuilder().setId(ByteString.copyFromUtf8("TEST")).build()));

    session
        .readWriteTransaction()
        .run(
            transaction -> {
              transaction.buffer(Mutation.newInsertBuilder("T").set("C").to("x").build());
              return null;
            });

    Map<SpannerRpc.Option, Object> beginOptions = beginOptionsCaptor.getValue();
    assertThat(beginOptions).isNotSameInstanceAs(options);
    assertThat(beginOptions).containsKey(SpannerRpc.Option.CHANNEL_ID_AFFINITY);
  }

  @SuppressWarnings("unchecked")
  @Test
  public void writeAtLeastOnceUsesChannelIdAffinityWhenGrpcGcpEnabled() throws ParseException {
    when(spannerOptions.isGrpcGcpExtensionEnabled()).thenReturn(true);
    ArgumentCaptor<Map<SpannerRpc.Option, Object>> commitOptionsCaptor =
        ArgumentCaptor.forClass((Class) Map.class);
    CommitResponse response =
        CommitResponse.newBuilder()
            .setCommitTimestamp(Timestamps.parse("2015-10-01T10:54:20.021Z"))
            .build();
    Mockito.when(rpc.commit(Mockito.any(), commitOptionsCaptor.capture(), eq(true)))
        .thenReturn(response);

    session.writeAtLeastOnce(
        Collections.singletonList(Mutation.newInsertBuilder("T").set("C").to("x").build()));

    Map<SpannerRpc.Option, Object> commitOptions = commitOptionsCaptor.getValue();
    assertThat(commitOptions).isNotSameInstanceAs(options);
    assertThat(commitOptions).containsKey(SpannerRpc.Option.CHANNEL_ID_AFFINITY);
  }

  private static long utcTimeSeconds(int year, int month, int day, int hour, int min, int secs) {
    GregorianCalendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
    calendar.set(year, month, day, hour, min, secs);
    return calendar.getTimeInMillis() / 1000;
  }

  @Test
  public void newSingleUseContextClosesOldSingleUseContext() {
    ReadContext ctx = session.singleUse(TimestampBound.strong());
    session.singleUse(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void newSingleUseContextClosesOldSingleUseReadOnlyTransactionContext() {
    ReadContext ctx = session.singleUseReadOnlyTransaction(TimestampBound.strong());
    session.singleUse(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void newSingleUseContextClosesOldMultiUseReadOnlyTransactionContext() {
    ReadContext ctx = session.singleUseReadOnlyTransaction(TimestampBound.strong());
    session.singleUse(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void newSingleUseReadOnlyTransactionContextClosesOldSingleUseContext() {
    ReadContext ctx = session.singleUse(TimestampBound.strong());
    session.singleUseReadOnlyTransaction(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void newMultiUseReadOnlyTransactionContextClosesOldSingleUseContext() {
    ReadContext ctx = session.singleUse(TimestampBound.strong());
    session.readOnlyTransaction(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void writeClosesOldSingleUseContext() throws ParseException {
    ReadContext ctx = session.singleUse(TimestampBound.strong());

    Mockito.when(rpc.commit(Mockito.any(), anyMap(), eq(true)))
        .thenReturn(
            CommitResponse.newBuilder()
                .setCommitTimestamp(Timestamps.parse("2015-10-01T10:54:20.021Z"))
                .build());
    session.writeAtLeastOnce(Collections.emptyList());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void transactionClosesOldSingleUseContext() {
    ReadContext ctx = session.singleUse(TimestampBound.strong());

    // Note that we don't even run the transaction - just preparing the runner is sufficient.
    session.readWriteTransaction();
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> ctx.read("Dummy", KeySet.all(), Collections.singletonList("C")));
    assertThat(e.getMessage()).contains("invalidated");
  }

  @Test
  public void singleUseContextClosesTransaction() {
    TransactionRunner runner = session.readWriteTransaction();

    session.singleUse(TimestampBound.strong());
    IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () ->
                runner.run(
                    transaction -> {
                      fail("Unexpected call to transaction body");
                      return null;
                    }));
    assertThat(e.getMessage()).contains("invalidated");
  }

  private static ResultSetMetadata newMetadata(Type type) {
    return ResultSetMetadata.newBuilder().setRowType(type.toProto().getStructType()).build();
  }

  @Test
  public void singleUseReadOnlyTransactionDoesntReturnTransactionMetadata() {
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build();
    mockRead(resultSet);

    ReadOnlyTransaction txn = session.singleUseReadOnlyTransaction(TimestampBound.strong());
    assertThat(txn.readRow("Dummy", Key.of(), Collections.singletonList("C"))).isNull();

    // For now, getReadTimestamp() will raise an ISE because it hasn't seen a timestamp.  It would
    // be better for the read to fail with an INTERNAL error, but we can't do that until txn
    // metadata is returned for failed reads (e.g., table-not-found) as well as successful ones.
    // TODO(user): Fix this.
    IllegalStateException e =
        assertThrows(IllegalStateException.class, () -> txn.getReadTimestamp());
    assertNotNull(e.getMessage());
  }

  @Test
  public void singleUseReadOnlyTransactionReturnsEmptyTransactionMetadata() {
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(
                newMetadata(Type.struct(Type.StructField.of("C", Type.string()))).toBuilder()
                    .setTransaction(Transaction.getDefaultInstance()))
            .build();
    mockRead(resultSet);

    ReadOnlyTransaction txn = session.singleUseReadOnlyTransaction(TimestampBound.strong());
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
  }

  private static class NoOpStreamingCall implements SpannerRpc.StreamingCall {
    @Override
    public ApiCallContext getCallContext() {
      return GrpcCallContext.createDefault();
    }

    @Override
    public void cancel(@Nullable String message) {}

    @Override
    public void request(int numMessages) {}
  }

  private void mockRead(final PartialResultSet myResultSet) {
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    Mockito.when(rpc.read(Mockito.any(), consumer.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onPartialResultSet(myResultSet);
              consumer.getValue().onCompleted();
              return new NoOpStreamingCall();
            });
  }

  private static PartialResultSet inlineBeginResultSet(String transactionId) throws ParseException {
    com.google.protobuf.Timestamp timestamp = Timestamps.parse("2015-10-01T10:54:20.021Z");
    return PartialResultSet.newBuilder()
        .setMetadata(
            newMetadata(Type.struct(Type.StructField.of("C", Type.string()))).toBuilder()
                .setTransaction(
                    Transaction.newBuilder()
                        .setId(ByteString.copyFromUtf8(transactionId))
                        .setReadTimestamp(timestamp)))
        .build();
  }

  private static PartialResultSet resultSetWithoutTransaction() {
    return PartialResultSet.newBuilder()
        .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
        .build();
  }

  private ReadOnlyTransaction inlineReadOnlyTransaction() {
    return session.readOnlyTransaction(
        TimestampBound.strong(),
        Options.beginTransactionOption(Options.BeginTransactionOption.INLINE));
  }

  @Test
  public void multiUseReadOnlyTransactionCanUseInlineBegin() throws ParseException {
    PartialResultSet resultSet = inlineBeginResultSet("inline-tx");
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    final ArgumentCaptor<ReadRequest> request = ArgumentCaptor.forClass(ReadRequest.class);
    Mockito.when(rpc.read(request.capture(), consumer.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onPartialResultSet(resultSet);
              consumer.getValue().onCompleted();
              return new NoOpStreamingCall();
            });

    try (ReadOnlyTransaction txn = inlineReadOnlyTransaction()) {
      txn.readRow("Dummy", Key.of(), Collections.singletonList("C"));
      txn.readRow("Dummy", Key.of(), Collections.singletonList("C"));
      assertEquals(
          Timestamp.fromProto(Timestamps.parse("2015-10-01T10:54:20.021Z")),
          txn.getReadTimestamp());
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(2, request.getAllValues().size());
    assertThat(request.getAllValues().get(0).getTransaction().hasBegin()).isTrue();
    assertEquals(
        ByteString.copyFromUtf8("inline-tx"),
        request.getAllValues().get(1).getTransaction().getId());
  }

  @Test
  public void multiUseReadOnlyTransactionCanUseInlineBeginForQuery() throws ParseException {
    PartialResultSet resultSet = inlineBeginResultSet("inline-query-tx");
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    final ArgumentCaptor<ExecuteSqlRequest> request =
        ArgumentCaptor.forClass(ExecuteSqlRequest.class);
    Mockito.when(
            rpc.executeQuery(request.capture(), consumer.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onPartialResultSet(resultSet);
              consumer.getValue().onCompleted();
              return new NoOpStreamingCall();
            });

    try (ReadOnlyTransaction txn = inlineReadOnlyTransaction()) {
      try (ResultSet rs = txn.executeQuery(Statement.of("SELECT 1"))) {
        while (rs.next()) {}
      }
      try (ResultSet rs = txn.executeQuery(Statement.of("SELECT 1"))) {
        while (rs.next()) {}
      }
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(2, request.getAllValues().size());
    assertThat(request.getAllValues().get(0).getTransaction().hasBegin()).isTrue();
    assertEquals(
        ByteString.copyFromUtf8("inline-query-tx"),
        request.getAllValues().get(1).getTransaction().getId());
  }

  @Test
  public void multiUseReadOnlyTransactionInlineBeginFirstQueryErrorPropagates() {
    SpannerException error =
        SpannerExceptionFactory.newSpannerException(ErrorCode.INVALID_ARGUMENT, "bad query");
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    final ArgumentCaptor<ExecuteSqlRequest> request =
        ArgumentCaptor.forClass(ExecuteSqlRequest.class);
    Mockito.when(
            rpc.executeQuery(request.capture(), consumer.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onError(error);
              return new NoOpStreamingCall();
            });

    try (ReadOnlyTransaction txn = inlineReadOnlyTransaction()) {
      try (ResultSet rs = txn.executeQuery(Statement.of("SELECT BAD"))) {
        SpannerException e = assertThrows(SpannerException.class, () -> rs.next());
        assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
      }
      SpannerException e =
          assertThrows(
              SpannerException.class,
              () -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
      assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(1, request.getAllValues().size());
    assertThat(request.getAllValues().get(0).getTransaction().hasBegin()).isTrue();
    Mockito.verify(rpc, Mockito.never())
        .read(Mockito.any(), Mockito.any(), anyMap(), any(), eq(false));
  }

  @Test
  public void multiUseReadOnlyTransactionInlineBeginConcurrentStartWaitsForTransactionId()
      throws Exception {
    PartialResultSet beginResultSet = inlineBeginResultSet("concurrent-inline-tx");
    PartialResultSet secondResultSet = resultSetWithoutTransaction();
    final List<ReadRequest> requests = Collections.synchronizedList(new ArrayList<>());
    final List<SpannerRpc.ResultStreamConsumer> consumers =
        Collections.synchronizedList(new ArrayList<>());
    final AtomicInteger callCount = new AtomicInteger();
    final CountDownLatch firstRpcStarted = new CountDownLatch(1);
    Mockito.when(rpc.read(Mockito.any(), Mockito.any(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              int call = callCount.incrementAndGet();
              ReadRequest readRequest = invocation.getArgument(0);
              SpannerRpc.ResultStreamConsumer consumer = invocation.getArgument(1);
              requests.add(readRequest);
              consumers.add(consumer);
              if (call == 1) {
                firstRpcStarted.countDown();
              } else {
                consumer.onPartialResultSet(secondResultSet);
                consumer.onCompleted();
              }
              return new NoOpStreamingCall();
            });

    ExecutorService executor = Executors.newFixedThreadPool(2);
    try (ReadOnlyTransaction txn = inlineReadOnlyTransaction()) {
      Future<Struct> first =
          executor.submit(() -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
      assertThat(firstRpcStarted.await(5, TimeUnit.SECONDS)).isTrue();

      Future<Struct> second =
          executor.submit(() -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
      Thread.sleep(100L);
      assertThat(callCount.get()).isEqualTo(1);
      assertThat(second.isDone()).isFalse();

      consumers.get(0).onPartialResultSet(beginResultSet);
      consumers.get(0).onCompleted();

      assertThat(first.get(5, TimeUnit.SECONDS)).isNull();
      assertThat(second.get(5, TimeUnit.SECONDS)).isNull();
    } finally {
      executor.shutdownNow();
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(2, requests.size());
    assertThat(requests.get(0).getTransaction().hasBegin()).isTrue();
    assertEquals(
        ByteString.copyFromUtf8("concurrent-inline-tx"), requests.get(1).getTransaction().getId());
  }

  @Test
  public void multiUseReadOnlyTransactionCanUseInlineBeginForReadAsync() throws Exception {
    PartialResultSet resultSet = inlineBeginResultSet("async-inline-tx");
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumerCaptor =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    final ArgumentCaptor<ReadRequest> requestCaptor = ArgumentCaptor.forClass(ReadRequest.class);

    Mockito.when(
            rpc.read(requestCaptor.capture(), consumerCaptor.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              SpannerRpc.ResultStreamConsumer consumer = invocation.getArgument(1);
              return new SpannerRpc.StreamingCall() {
                private final AtomicBoolean requested = new AtomicBoolean();

                @Override
                public ApiCallContext getCallContext() {
                  return GrpcCallContext.createDefault();
                }

                @Override
                public void request(int numMessages) {
                  if (requested.compareAndSet(false, true)) {
                    consumer.onPartialResultSet(resultSet);
                    consumer.onCompleted();
                  }
                }

                @Override
                public void cancel(@Nullable String message) {}
              };
            });

    try (ReadOnlyTransaction transaction = inlineReadOnlyTransaction()) {
      try (AsyncResultSet resultSetAsync =
          transaction.readAsync("Dummy", KeySet.all(), Collections.singletonList("C"))) {
        resultSetAsync
            .setCallback(
                Runnable::run,
                asyncResultSet -> {
                  while (asyncResultSet.tryNext() == AsyncResultSet.CursorState.OK) {}
                  return AsyncResultSet.CallbackResponse.CONTINUE;
                })
            .get(5, TimeUnit.SECONDS);
      }
      assertEquals(
          Timestamp.fromProto(Timestamps.parse("2015-10-01T10:54:20.021Z")),
          transaction.getReadTimestamp());
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(1, requestCaptor.getAllValues().size());
    assertThat(requestCaptor.getValue().getTransaction().hasBegin()).isTrue();
  }

  @Test
  public void multiUseReadOnlyTransactionInlineBeginQueryCloseWithoutReadingDoesNotStartRpc()
      throws ParseException {
    PartialResultSet resultSet = inlineBeginResultSet("close-inline-tx");
    final ArgumentCaptor<SpannerRpc.ResultStreamConsumer> consumer =
        ArgumentCaptor.forClass(SpannerRpc.ResultStreamConsumer.class);
    final ArgumentCaptor<ReadRequest> request = ArgumentCaptor.forClass(ReadRequest.class);
    Mockito.when(rpc.read(request.capture(), consumer.capture(), anyMap(), any(), eq(false)))
        .then(
            invocation -> {
              consumer.getValue().onPartialResultSet(resultSet);
              consumer.getValue().onCompleted();
              return new NoOpStreamingCall();
            });

    try (ReadOnlyTransaction txn = inlineReadOnlyTransaction()) {
      ResultSet rs = txn.executeQuery(Statement.of("SELECT 1"));
      rs.close();
      Mockito.verify(rpc, Mockito.never())
          .executeQuery(
              Mockito.any(ExecuteSqlRequest.class), Mockito.any(), anyMap(), any(), eq(false));

      txn.readRow("Dummy", Key.of(), Collections.singletonList("C"));
    }

    Mockito.verify(rpc, Mockito.never()).beginTransaction(Mockito.any(), anyMap(), eq(false));
    assertEquals(1, request.getAllValues().size());
    assertThat(request.getValue().getTransaction().hasBegin()).isTrue();
  }

  @Test
  public void multiUseReadOnlyTransactionReturnsEmptyTransactionMetadata() {
    Transaction txnMetadata = Transaction.newBuilder().setId(ByteString.copyFromUtf8("x")).build();
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), anyMap(), eq(false))).thenReturn(txnMetadata);
    mockRead(resultSet);

    ReadOnlyTransaction txn = session.readOnlyTransaction(TimestampBound.strong());
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
  }

  @Test
  public void multiUseReadOnlyTransactionReturnsMissingTimestamp() {
    Transaction txnMetadata = Transaction.newBuilder().setId(ByteString.copyFromUtf8("x")).build();
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), anyMap(), eq(false))).thenReturn(txnMetadata);
    mockRead(resultSet);

    ReadOnlyTransaction txn = session.readOnlyTransaction(TimestampBound.strong());
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
  }

  @Test
  public void multiUseReadOnlyTransactionReturnsMissingTransactionId() throws ParseException {
    com.google.protobuf.Timestamp t = Timestamps.parse("2015-10-01T10:54:20.021Z");
    Transaction txnMetadata = Transaction.newBuilder().setReadTimestamp(t).build();
    PartialResultSet resultSet =
        PartialResultSet.newBuilder()
            .setMetadata(newMetadata(Type.struct(Type.StructField.of("C", Type.string()))))
            .build();
    Mockito.when(rpc.beginTransaction(Mockito.any(), anyMap(), eq(false))).thenReturn(txnMetadata);
    mockRead(resultSet);

    ReadOnlyTransaction txn = session.readOnlyTransaction(TimestampBound.strong());
    SpannerException e =
        assertThrows(
            SpannerException.class,
            () -> txn.readRow("Dummy", Key.of(), Collections.singletonList("C")));
    assertEquals(ErrorCode.INTERNAL, e.getErrorCode());
  }
}

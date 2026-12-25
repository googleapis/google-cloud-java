/*
 * Copyright 2019 Google LLC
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

import static com.google.cloud.spanner.SessionClient.optionMap;
import static com.google.cloud.spanner.SpannerExceptionFactory.newSpannerException;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutureCallback;
import com.google.api.core.ApiFutureToListenableFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.ListenableFutureToApiFuture;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.core.ExecutorProvider;
import com.google.cloud.grpc.GcpManagedChannel.ChannelAffinityRef;
import com.google.cloud.spanner.AbstractResultSet.CloseableIterator;
import com.google.cloud.spanner.AsyncResultSet.CallbackResponse;
import com.google.cloud.spanner.AsyncResultSet.ReadyCallback;
import com.google.cloud.spanner.AsyncResultSet.StreamMessageListener;
import com.google.cloud.spanner.Options.QueryOption;
import com.google.cloud.spanner.Options.ReadOption;
import com.google.cloud.spanner.SessionClient.SessionOption;
import com.google.cloud.spanner.SessionImpl.SessionTransaction;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Throwables;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.ByteString;
import com.google.spanner.v1.DirectedReadOptions;
import com.google.spanner.v1.ExecuteBatchDmlRequest;
import com.google.spanner.v1.ExecuteSqlRequest;
import com.google.spanner.v1.ExecuteSqlRequest.QueryMode;
import com.google.spanner.v1.ExecuteSqlRequest.QueryOptions;
import com.google.spanner.v1.MultiplexedSessionPrecommitToken;
import com.google.spanner.v1.PartialResultSet;
import com.google.spanner.v1.ReadRequest;
import com.google.spanner.v1.RequestOptions;
import com.google.spanner.v1.RequestOptions.ClientContext;
import com.google.spanner.v1.Transaction;
import com.google.spanner.v1.TransactionSelector;
import io.grpc.Context;
import io.opentelemetry.api.common.Attributes;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;
import javax.annotation.concurrent.GuardedBy;
import org.jspecify.annotations.Nullable;

/**
 * Abstract base class for all {@link ReadContext}s + concrete implementations of read-only {@link
 * ReadContext}s.
 */
abstract class AbstractReadContext
    implements ReadContext, AbstractResultSet.Listener, SessionTransaction {
  private static final Logger logger = Logger.getLogger(AbstractReadContext.class.getName());

  abstract static class Builder<B extends Builder<?, T>, T extends AbstractReadContext> {
    private SessionImpl session;
    private boolean cancelQueryWhenClientIsClosed;
    private SpannerRpc rpc;
    private ISpan span;
    private TraceWrapper tracer;
    private int defaultPrefetchChunks = SpannerOptions.Builder.DEFAULT_PREFETCH_CHUNKS;
    private QueryOptions defaultQueryOptions = SpannerOptions.Builder.DEFAULT_QUERY_OPTIONS;
    private DecodeMode defaultDecodeMode = SpannerOptions.Builder.DEFAULT_DECODE_MODE;
    private DirectedReadOptions defaultDirectedReadOption;
    private ExecutorProvider executorProvider;
    private Clock clock = Clock.INSTANCE;

    Builder() {}

    @SuppressWarnings("unchecked")
    B self() {
      return (B) this;
    }

    B setSession(SessionImpl session) {
      this.session = session;
      return self();
    }

    B setCancelQueryWhenClientIsClosed(boolean cancelQueryWhenClientIsClosed) {
      this.cancelQueryWhenClientIsClosed = cancelQueryWhenClientIsClosed;
      return self();
    }

    B setRpc(SpannerRpc rpc) {
      this.rpc = rpc;
      return self();
    }

    B setSpan(ISpan span) {
      this.span = span;
      return self();
    }

    B setTracer(TraceWrapper tracer) {
      this.tracer = tracer;
      return self();
    }

    B setDefaultPrefetchChunks(int defaultPrefetchChunks) {
      this.defaultPrefetchChunks = defaultPrefetchChunks;
      return self();
    }

    B setDefaultQueryOptions(QueryOptions defaultQueryOptions) {
      this.defaultQueryOptions = defaultQueryOptions;
      return self();
    }

    B setDefaultDecodeMode(DecodeMode defaultDecodeMode) {
      this.defaultDecodeMode = defaultDecodeMode;
      return self();
    }

    B setExecutorProvider(ExecutorProvider executorProvider) {
      this.executorProvider = executorProvider;
      return self();
    }

    B setClock(Clock clock) {
      this.clock = checkNotNull(clock);
      return self();
    }

    B setDefaultDirectedReadOptions(DirectedReadOptions directedReadOptions) {
      this.defaultDirectedReadOption = directedReadOptions;
      return self();
    }

    abstract T build();
  }

  /**
   * {@link AsyncResultSet} that supports adding listeners that are called when all rows from the
   * underlying result stream have been fetched.
   */
  interface ListenableAsyncResultSet extends AsyncResultSet {
    /** Adds a listener to this {@link AsyncResultSet}. */
    void addListener(Runnable listener);

    void removeListener(Runnable listener);
  }

  static void assertTimestampAvailable(boolean available) {
    checkState(available, "Method can only be called after read has returned data or finished");
  }

  final Object lock = new Object();
  final SessionImpl session;
  final boolean cancelQueryWhenClientIsClosed;
  final SpannerRpc rpc;
  final ExecutorProvider executorProvider;
  ISpan span;
  TraceWrapper tracer;
  private final int defaultPrefetchChunks;
  private final QueryOptions defaultQueryOptions;
  final DirectedReadOptions defaultDirectedReadOptions;
  private final DecodeMode defaultDecodeMode;
  private final Clock clock;
  private volatile String cachedRequestTag;

  @GuardedBy("lock")
  private boolean isValid = true;

  @GuardedBy("lock")
  protected boolean isClosed = false;

  // A per-transaction sequence number used to identify this ExecuteSqlRequests. Required for DML,
  // ignored for query by the server.
  private final AtomicLong seqNo = new AtomicLong();

  // Allow up to 512MB to be buffered (assuming 1MB chunks). In practice, restart tokens are sent
  // much more frequently.
  private static final int MAX_BUFFERED_CHUNKS = 512;

  protected static final String NO_TRANSACTION_RETURNED_MSG =
      "The statement did not return a transaction even though one was requested";

  protected static final String RESULT_SET_CLOSED_BEFORE_ID_RETURNED_MESSAGE =
      "ResultSet was closed before a transaction id was returned";

  /**
   * Default maximum time a concurrent statement waits for the first statement carrying an inlined
   * {@code BeginTransaction} option to return a transaction ID.
   */
  static final long DEFAULT_WAIT_FOR_TRANSACTION_TIMEOUT_MILLIS = 60_000L;

  AbstractReadContext(Builder<?, ?> builder) {
    this.session = builder.session;
    this.cancelQueryWhenClientIsClosed = builder.cancelQueryWhenClientIsClosed;
    this.rpc = builder.rpc;
    this.defaultPrefetchChunks = builder.defaultPrefetchChunks;
    this.defaultQueryOptions = builder.defaultQueryOptions;
    this.defaultDirectedReadOptions = builder.defaultDirectedReadOption;
    this.defaultDecodeMode = builder.defaultDecodeMode;
    this.span = builder.span;
    this.executorProvider = builder.executorProvider;
    this.clock = builder.clock;
    this.tracer = builder.tracer;
  }

  @Override
  public void setSpan(ISpan span) {
    this.span = span;
  }

  long getSeqNo() {
    return seqNo.incrementAndGet();
  }

  protected boolean isReadOnly() {
    return true;
  }

  protected boolean isRouteToLeader() {
    return false;
  }

  @Override
  public final ResultSet read(
      String table, KeySet keys, Iterable<String> columns, ReadOption... options) {
    return readInternal(table, null, keys, columns, options);
  }

  @Override
  public ListenableAsyncResultSet readAsync(
      String table, KeySet keys, Iterable<String> columns, ReadOption... options) {
    Options readOptions = Options.fromReadOptions(options);
    final int bufferRows =
        readOptions.hasBufferRows()
            ? readOptions.bufferRows()
            : AsyncResultSetImpl.DEFAULT_BUFFER_SIZE;
    return new AsyncResultSetImpl(
        executorProvider, readInternal(table, null, keys, columns, options), bufferRows);
  }

  @Override
  public final ResultSet readUsingIndex(
      String table, String index, KeySet keys, Iterable<String> columns, ReadOption... options) {
    return readInternal(table, checkNotNull(index), keys, columns, options);
  }

  @Override
  public ListenableAsyncResultSet readUsingIndexAsync(
      String table, String index, KeySet keys, Iterable<String> columns, ReadOption... options) {
    Options readOptions = Options.fromReadOptions(options);
    final int bufferRows =
        readOptions.hasBufferRows()
            ? readOptions.bufferRows()
            : AsyncResultSetImpl.DEFAULT_BUFFER_SIZE;
    return new AsyncResultSetImpl(
        executorProvider,
        readInternal(table, checkNotNull(index), keys, columns, options),
        bufferRows);
  }

  @Nullable
  @Override
  public final Struct readRow(String table, Key key, Iterable<String> columns) {
    try (ResultSet resultSet = read(table, KeySet.singleKey(key), columns)) {
      return consumeSingleRow(resultSet);
    }
  }

  @Override
  public final ApiFuture<Struct> readRowAsync(String table, Key key, Iterable<String> columns) {
    try (AsyncResultSet resultSet = readAsync(table, KeySet.singleKey(key), columns)) {
      return consumeSingleRowAsync(resultSet);
    }
  }

  @Nullable
  @Override
  public final Struct readRowUsingIndex(
      String table, String index, Key key, Iterable<String> columns) {
    try (ResultSet resultSet = readUsingIndex(table, index, KeySet.singleKey(key), columns)) {
      return consumeSingleRow(resultSet);
    }
  }

  @Override
  public final ApiFuture<Struct> readRowUsingIndexAsync(
      String table, String index, Key key, Iterable<String> columns) {
    try (AsyncResultSet resultSet =
        readUsingIndexAsync(table, index, KeySet.singleKey(key), columns)) {
      return consumeSingleRowAsync(resultSet);
    }
  }

  @Override
  public final ResultSet executeQuery(Statement statement, QueryOption... options) {
    return executeQueryInternal(
        statement, com.google.spanner.v1.ExecuteSqlRequest.QueryMode.NORMAL, options);
  }

  @Override
  public ListenableAsyncResultSet executeQueryAsync(Statement statement, QueryOption... options) {
    Options readOptions = Options.fromQueryOptions(options);
    final int bufferRows =
        readOptions.hasBufferRows()
            ? readOptions.bufferRows()
            : AsyncResultSetImpl.DEFAULT_BUFFER_SIZE;
    return new AsyncResultSetImpl(
        executorProvider,
        executeQueryInternal(
            statement, com.google.spanner.v1.ExecuteSqlRequest.QueryMode.NORMAL, options),
        bufferRows);
  }

  @Override
  public final ResultSet analyzeQuery(Statement statement, QueryAnalyzeMode readContextQueryMode) {
    switch (readContextQueryMode) {
      case PROFILE:
        return executeQueryInternal(
            statement, com.google.spanner.v1.ExecuteSqlRequest.QueryMode.PROFILE);
      case PLAN:
        return executeQueryInternal(
            statement, com.google.spanner.v1.ExecuteSqlRequest.QueryMode.PLAN);
      default:
        throw new IllegalStateException(
            "Unknown value for QueryAnalyzeMode : " + readContextQueryMode);
    }
  }

  ResultSet executeQueryInternal(
      Statement statement,
      com.google.spanner.v1.ExecuteSqlRequest.QueryMode queryMode,
      QueryOption... options) {
    Options queryOptions = Options.fromQueryOptions(options);
    return executeQueryInternalWithOptions(
        statement, queryMode, queryOptions, null /*partitionToken*/);
  }

  /**
   * Determines the {@link QueryOptions} to use for a query. This is determined using the following
   * precedence:
   *
   * <ol>
   *   <li>Specific {@link QueryOptions} passed in for this query.
   *   <li>Any value specified in a valid environment variable when the {@link SpannerOptions}
   *       instance was created.
   *   <li>The default {@link SpannerOptions#getDefaultQueryOptions(DatabaseId)} ()} specified for
   *       the database where the query is executed.
   * </ol>
   */
  @VisibleForTesting
  QueryOptions buildQueryOptions(QueryOptions requestOptions) {
    // Shortcut for the most common return value.
    if (requestOptions == null) {
      return defaultQueryOptions;
    }
    return defaultQueryOptions.toBuilder().mergeFrom(requestOptions).build();
  }

  RequestOptions buildRequestOptions(Options options) {
    return buildRequestOptions(options, false, null);
  }

  RequestOptions buildRequestOptions(
      Options options,
      boolean hasPreexistingRequestTag,
      @Nullable ClientContext preexistingClientContext) {
    RequestOptions.Builder builder = options.toRequestOptionsProto(false).toBuilder();
    ClientContext defaultClientContext = session.getSpanner().getOptions().getClientContext();
    if (defaultClientContext != null || preexistingClientContext != null) {
      ClientContext.Builder clientContextBuilder =
          defaultClientContext == null
              ? RequestOptions.ClientContext.newBuilder()
              : defaultClientContext.toBuilder();
      if (preexistingClientContext != null) {
        clientContextBuilder.mergeFrom(preexistingClientContext);
      }
      if (builder.hasClientContext()) {
        clientContextBuilder.mergeFrom(builder.getClientContext());
      }
      builder.setClientContext(clientContextBuilder.build());
    }
    if (getTransactionTag() != null) {
      // Read-write transactions support transaction-level tags only. We populate the
      // transaction tag on the builder if it is non-empty.
      if (!getTransactionTag().isEmpty()) {
        builder.setTransactionTag(getTransactionTag());
      }
    } else if (!hasPreexistingRequestTag
        && session.getSpanner().getOptions().isAutoTaggingEnabled()
        && builder.getRequestTag().isEmpty()) {
      // Read-only contexts (both single-use and multi-use) do not support transaction-level tags.
      // We lazily resolve and populate the request tag instead.
      if (this.cachedRequestTag == null) {
        String autoTag = AutoTagHelper.getAutoTag(session.getSpanner().getOptions());
        this.cachedRequestTag = autoTag == null ? "" : autoTag;
      }
      if (!this.cachedRequestTag.isEmpty()) {
        builder.setRequestTag(this.cachedRequestTag);
      }
    }
    return builder.build();
  }

  ExecuteSqlRequest.Builder getExecuteSqlRequestBuilder(
      Statement statement, QueryMode queryMode, Options options, boolean withTransactionSelector) {
    return getExecuteSqlRequest(
            statement, queryMode, options, /* partitionToken= */ null, withTransactionSelector)
        .getBuilder();
  }

  private ReadOrQueryRequest.Query getExecuteSqlRequest(
      Statement statement,
      QueryMode queryMode,
      Options options,
      @Nullable ByteString partitionToken,
      boolean withTransactionSelector) {
    ExecuteSqlRequest.Builder builder =
        statement.toExecuteSqlRequestBuilder().setQueryMode(queryMode);
    if (withTransactionSelector) {
      TransactionSelector selector = getTransactionSelector();
      if (selector != null) {
        builder.setTransaction(selector);
      }
    }
    if (!isReadOnly()) {
      builder.setSeqno(getSeqNo());
    }
    if (options.hasLastStatement()) {
      builder.setLastStatement(options.isLastStatement());
    }
    builder.setQueryOptions(buildQueryOptions(statement.getQueryOptions()));
    return ReadOrQueryRequest.forQuery(this, builder, statement, options, partitionToken);
  }

  static void addParameters(ExecuteSqlRequest.Builder builder, Map<String, Value> stmtParameters) {
    if (!stmtParameters.isEmpty()) {
      com.google.protobuf.Struct.Builder paramsBuilder = builder.getParamsBuilder();
      for (Map.Entry<String, Value> param : stmtParameters.entrySet()) {
        paramsBuilder.putFields(param.getKey(), Value.toProto(param.getValue()));
        if (param.getValue() != null && param.getValue().getType() != null) {
          builder.putParamTypes(param.getKey(), param.getValue().getType().toProto());
        }
      }
    }
  }

  ExecuteBatchDmlRequest.Builder getExecuteBatchDmlRequestBuilder(
      Iterable<Statement> statements, Options options) {
    ExecuteBatchDmlRequest.Builder builder =
        ExecuteBatchDmlRequest.newBuilder().setSession(session.getName());
    int idx = 0;
    for (Statement stmt : statements) {
      builder.addStatementsBuilder();
      builder.getStatementsBuilder(idx).setSql(stmt.getSql());
      Map<String, Value> stmtParameters = stmt.getParameters();
      if (!stmtParameters.isEmpty()) {
        com.google.protobuf.Struct.Builder paramsBuilder =
            builder.getStatementsBuilder(idx).getParamsBuilder();
        for (Map.Entry<String, Value> param : stmtParameters.entrySet()) {
          paramsBuilder.putFields(param.getKey(), Value.toProto(param.getValue()));
          if (param.getValue() != null && param.getValue().getType() != null) {
            builder
                .getStatementsBuilder(idx)
                .putParamTypes(param.getKey(), param.getValue().getType().toProto());
          }
        }
      }
      idx++;
    }

    TransactionSelector selector = getTransactionSelector();
    if (selector != null) {
      builder.setTransaction(selector);
    }
    if (options.hasLastStatement()) {
      builder.setLastStatements(options.isLastStatement());
    }
    builder.setSeqno(getSeqNo());
    builder.setRequestOptions(buildRequestOptions(options));
    return builder;
  }

  private ResultSet createStreamingResultSet(
      ReadOrQueryRequest request, Attributes attributes, Options options) {
    final int prefetchChunks =
        options.hasPrefetchChunks() ? options.prefetchChunks() : this.defaultPrefetchChunks;
    final boolean lastStatement = options.hasLastStatement() && options.isLastStatement();
    ResumableStreamIterator stream =
        new ResumableStreamIterator(
            MAX_BUFFERED_CHUNKS,
            request.getOperationName(),
            this.span,
            this.tracer,
            attributes,
            request.getRetrySettings(this.rpc),
            request.getRetryableCodes(this.rpc),
            this.session.getRequestIdCreator()) {
          private volatile boolean closed;
          private boolean transactionSelectorResolved;

          @Override
          @Nullable ApiFuture<@Nullable TransactionSelector> resolveTransactionSelectorAsync(
              ScheduledExecutorService scheduler) {
            if (request.hasTransaction() || transactionSelectorResolved) {
              return null;
            }
            return getTransactionSelectorAsync(scheduler);
          }

          @Override
          void applyResolvedTransactionSelector(@Nullable TransactionSelector selector) {
            transactionSelectorResolved = true;
            if (selector != null) {
              request.setTransaction(selector);
            }
          }

          @Override
          CloseableIterator<PartialResultSet> startStream(
              @Nullable ByteString resumeToken,
              @Nullable StreamMessageListener streamListener,
              XGoogSpannerRequestId requestId) {
            if (resumeToken != null) {
              request.setResumeToken(resumeToken);
            }
            // 1. When starting the stream for the first time (resumeToken == null and
            //    !request.hasTransaction()), look up and set the TransactionSelector.
            //    If the stream is retried before receiving a resumeToken (resumeToken == null)
            //    and already has a TransactionSelector, we reuse the existing selector. In
            //    particular, if the initial request included an inlined BeginTransaction, the
            //    retry must still send BeginTransaction, and calling getTransactionSelector()
            //    again before the transaction ID has been received would block waiting on its
            //    own transactionIdFuture.
            // 2. When resuming a stream after receiving a resumeToken (resumeToken != null),
            //    the TransactionSelector only changes if the initial request included an
            //    inlined BeginTransaction (request.isWithBeginTransaction()): receiving a
            //    resumeToken means the first response chunk (and its Transaction metadata) has
            //    already been processed, so we replace the BeginTransaction selector with the
            //    transaction ID selector for the resumed stream.
            if ((resumeToken == null && !request.hasTransaction() && !transactionSelectorResolved)
                || (resumeToken != null && request.isWithBeginTransaction())) {
              TransactionSelector selector = getTransactionSelector();
              transactionSelectorResolved = true;
              if (selector != null) {
                request.setTransaction(selector);
              }
            }
            boolean withBeginTransaction = request.isWithBeginTransaction();
            GrpcStreamIterator stream =
                new GrpcStreamIterator(
                    request.getStatement(),
                    lastStatement,
                    prefetchChunks,
                    cancelQueryWhenClientIsClosed,
                    withBeginTransaction);
            if (streamListener != null) {
              stream.registerListener(streamListener);
            }
            // setStream() returns false if this ResumableStreamIterator was already closed
            // concurrently (e.g., via resultSet.close() or transaction.close()). In that case,
            // setStream() has already invoked stream.close() out-of-lock to prevent leaks. We skip
            // issuing the RPC call (avoiding unnecessary network I/O) and fail any inlined-begin
            // future via onClosedBeforeStreamStarted(). We still return the (now closed) stream
            // instance because startStream() requires a non-null return value to satisfy
            // checkNotNull() in ResumableStreamIterator.startGrpcStreaming(), which then cleanly
            // completes stream teardown and wakes any threads waiting on streamLock.
            if (!setStream(stream)) {
              onClosedBeforeStreamStarted(withBeginTransaction);
              return stream;
            }
            SpannerRpc.StreamingCall call;
            try {
              call =
                  request.start(
                      rpc,
                      stream.consumer(),
                      getTransactionChannelHint(),
                      requestId,
                      isRouteToLeader());
            } catch (Throwable throwable) {
              onStartFailed(withBeginTransaction, lastStatement, throwable);
              throw throwable;
            }
            session.markUsed(clock.instant());
            stream.setCall(call);
            return stream;
          }

          @Override
          public void close(@Nullable String message) {
            // Mark closed before super.close() cancels the underlying gRPC call so that a consumer
            // thread woken by the cancellation never reports an inlined-begin failure for a closed
            // result set.
            this.closed = true;
            super.close(message);
          }

          @Override
          public boolean isWithBeginTransaction() {
            return !this.closed && request.isWithBeginTransaction();
          }

          @Override
          public boolean isLastStatement() {
            return lastStatement;
          }
        };
    return new GrpcResultSet(
        stream, this, options.hasDecodeMode() ? options.decodeMode() : this.defaultDecodeMode);
  }

  ResultSet executeQueryInternalWithOptions(
      final Statement statement,
      final QueryMode queryMode,
      final Options options,
      final ByteString partitionToken) {
    beforeReadOrQuery();
    return createStreamingResultSet(
        getExecuteSqlRequest(
            statement, queryMode, options, partitionToken, /* withTransactionSelector= */ false),
        this.tracer.createStatementAttributes(statement, options),
        options);
  }

  ResultSet executeQueryInternalWithOptions(
      final ExecuteSqlRequest executeSqlRequest,
      final @Nullable Options options,
      final ByteString partitionToken) {
    beforeReadOrQuery();
    // Parameters are already serialized in executeSqlRequest for RPC execution. This Statement is
    // created with only the SQL text to provide context for tracing and error logs.
    Statement statement = Statement.of(executeSqlRequest.getSql());
    ExecuteSqlRequest.Builder builder = executeSqlRequest.toBuilder();
    builder.setQueryMode(QueryMode.NORMAL);
    builder.setQueryOptions(buildQueryOptions(executeSqlRequest.getQueryOptions()));
    Options effectiveOptions = options == null ? Options.fromQueryOptions() : options;
    ReadOrQueryRequest.Query request =
        ReadOrQueryRequest.forQuery(this, builder, statement, effectiveOptions, partitionToken);
    return createStreamingResultSet(
        request,
        this.tracer.createStatementAttributes(statement, effectiveOptions),
        effectiveOptions);
  }

  static Map<SpannerRpc.Option, ?> getChannelHintOptions(
      Map<SpannerRpc.Option, ?> channelHintForSession, Long channelHintForTransaction) {
    return getChannelHintOptions(
        channelHintForSession, channelHintForTransaction, /* useTransactionHint= */ false);
  }

  static Map<SpannerRpc.Option, ?> getChannelHintOptions(
      Map<SpannerRpc.Option, ?> channelHintForSession,
      Long channelHintForTransaction,
      boolean grpcGcpEnabled) {
    // grpc-gcp uses a per-operation/per-transaction random hint instead of reusing the session
    // hint so requests distribute independently from session affinity. Use direct channel-ref
    // affinity so grpc-gcp does not need affinity-key map entries for Spanner operations.
    if (grpcGcpEnabled && channelHintForTransaction != null) {
      return optionMap(SessionOption.channelAffinityRef(new ChannelAffinityRef()));
    }
    if (channelHintForSession != null) {
      return channelHintForSession;
    } else if (channelHintForTransaction != null) {
      return optionMap(SessionOption.channelHint(channelHintForTransaction));
    }
    return null;
  }

  /**
   * Called before any read or query is started to perform state checks and initializations.
   * Subclasses should call {@code super.beforeReadOrQuery()} if overriding.
   */
  void beforeReadOrQuery() {
    synchronized (lock) {
      beforeReadOrQueryLocked();
    }
  }

  /** Called as part of {@link #beforeReadOrQuery()} under {@link #lock}. */
  @GuardedBy("lock")
  void beforeReadOrQueryLocked() {
    // Note that transactions are invalidated under some circumstances on the backend, but we
    // implement the check more strictly here to encourage coding to contract rather than the
    // implementation.
    checkState(isValid, "Context has been invalidated by a new operation on the session");
    checkState(!isClosed, "Context has been closed");
  }

  /** Invalidates the context since another context has been created more recently. */
  @Override
  public final void invalidate() {
    synchronized (lock) {
      isValid = false;
    }
  }

  @Override
  public void close() {
    session.onTransactionDone();
    span.end();
    synchronized (lock) {
      isClosed = true;
    }
  }

  /**
   * Returns the {@link TransactionSelector} that should be used for a statement that is executed on
   * this read context. This could be a reference to an existing transaction ID, or it could be a
   * BeginTransaction option that should be included with the statement.
   */
  @Nullable
  abstract TransactionSelector getTransactionSelector();

  /**
   * Returns a future resolving to the {@link TransactionSelector} for a statement on this context
   * without blocking the calling thread when another statement's inlined {@code BeginTransaction}
   * is still in flight.
   *
   * <p><b>Claimant contract:</b> if the returned selector has {@link
   * TransactionSelector#hasBegin()}, the caller claimed the inlined {@code BeginTransaction} and
   * must settle the transaction ID future via {@link #onTransactionMetadata}, {@link #onError},
   * {@link #onDone}, {@link #onStartFailed}, or {@link #onClosedBeforeStreamStarted}. Failing to do
   * so leaves waiting sibling statements stalled until the timeout expires.
   *
   * <p><b>Completion thread:</b> when awaiting another statement's inlined {@code
   * BeginTransaction}, the returned future completes on whichever thread settles the claimant (for
   * example, a gRPC callback thread or a consumer thread inside {@code next()}), or on {@code
   * scheduler} if the wait times out. Callers chaining expensive or blocking work should provide an
   * explicit executor rather than {@code MoreExecutors.directExecutor()}.
   */
  ApiFuture<@Nullable TransactionSelector> getTransactionSelectorAsync(
      ScheduledExecutorService scheduler) {
    checkNotNull(scheduler);
    return ApiFutures.immediateFuture(getTransactionSelector());
  }

  static TransactionSelector transactionSelectorForId(ByteString transactionId) {
    return TransactionSelector.newBuilder().setId(transactionId).build();
  }

  /**
   * Awaits {@code transactionIdFuture} synchronously with a timeout, translating failures and
   * timeouts consistently with {@link #awaitTransactionSelectorAsync}.
   */
  static TransactionSelector awaitTransactionSelector(
      ApiFuture<ByteString> transactionIdFuture,
      long timeoutMillis,
      Function<Throwable, SpannerException> errorTranslator,
      Function<TimeoutException, SpannerException> timeoutTranslator) {
    try {
      return transactionSelectorForId(
          transactionIdFuture.get(timeoutMillis, TimeUnit.MILLISECONDS));
    } catch (ExecutionException executionException) {
      throw errorTranslator.apply(executionException.getCause());
    } catch (TimeoutException timeoutException) {
      throw timeoutTranslator.apply(timeoutException);
    } catch (InterruptedException interruptedException) {
      Thread.currentThread().interrupt();
      throw SpannerExceptionFactory.newSpannerExceptionForCancellation(null, interruptedException);
    } catch (CancellationException cancellationException) {
      throw errorTranslator.apply(cancellationException);
    }
  }

  /**
   * Awaits {@code transactionIdFuture} non-blockingly with a timeout scheduled on {@code
   * scheduler}, without cancelling {@code transactionIdFuture} if this wait times out or is
   * cancelled.
   */
  static ApiFuture<ByteString> awaitTransactionIdAsync(
      ApiFuture<ByteString> transactionIdFuture,
      long timeoutMillis,
      ScheduledExecutorService scheduler,
      Function<Throwable, SpannerException> errorTranslator,
      Function<TimeoutException, SpannerException> timeoutTranslator) {
    checkNotNull(transactionIdFuture);
    checkNotNull(scheduler);
    checkNotNull(errorTranslator);
    checkNotNull(timeoutTranslator);
    ListenableFuture<ByteString> nonCancellableSource =
        Futures.nonCancellationPropagating(new ApiFutureToListenableFuture<>(transactionIdFuture));
    ListenableFuture<ByteString> withTimeout;
    try {
      withTimeout =
          Futures.withTimeout(
              nonCancellableSource, timeoutMillis, TimeUnit.MILLISECONDS, scheduler);
    } catch (RejectedExecutionException rejectedExecutionException) {
      return ApiFutures.immediateFailedFuture(
          SpannerExceptionFactory.asSpannerException(rejectedExecutionException));
    }
    return new ListenableFutureToApiFuture<>(
        Futures.catching(
            withTimeout,
            Throwable.class,
            throwable -> {
              throw throwable instanceof TimeoutException
                  ? timeoutTranslator.apply((TimeoutException) throwable)
                  : errorTranslator.apply(throwable);
            },
            MoreExecutors.directExecutor()));
  }

  /**
   * Awaits {@code transactionIdFuture} non-blockingly with a timeout scheduled on {@code
   * scheduler}, wrapping the resolved transaction ID in a {@link TransactionSelector}.
   */
  static ApiFuture<TransactionSelector> awaitTransactionSelectorAsync(
      ApiFuture<ByteString> transactionIdFuture,
      long timeoutMillis,
      ScheduledExecutorService scheduler,
      Function<Throwable, SpannerException> errorTranslator,
      Function<TimeoutException, SpannerException> timeoutTranslator) {
    return ApiFutures.transform(
        awaitTransactionIdAsync(
            transactionIdFuture, timeoutMillis, scheduler, errorTranslator, timeoutTranslator),
        AbstractReadContext::transactionSelectorForId,
        MoreExecutors.directExecutor());
  }

  /**
   * Runs {@code task} on {@code executor} with {@code callerContext} active during both submission
   * and execution.
   *
   * <p>Callers use this instead of passing {@code executor} directly to {@link
   * ApiFuture#addListener(Runnable, Executor)}: {@code addListener} catches and logs {@link
   * RejectedExecutionException}, which would leave waiting futures unresolved if {@code executor}
   * shuts down. Any throwable raised after {@code task} has started running (for example, on an
   * inline executor) is rethrown instead of passed to {@code onRejected}.
   */
  static void executeOnScheduler(
      Executor executor, Context callerContext, Runnable task, Consumer<Throwable> onRejected) {
    AtomicBoolean started = new AtomicBoolean(false);
    Runnable trackedTask =
        callerContext.wrap(
            () -> {
              started.set(true);
              task.run();
            });
    callerContext.run(
        () -> {
          try {
            executor.execute(trackedTask);
          } catch (Throwable throwable) {
            if (started.get()) {
              Throwables.throwIfUnchecked(throwable);
              throw new AssertionError(throwable);
            }
            onRejected.accept(throwable);
          }
        });
  }

  /**
   * Channel hint to be used for a transaction. This enables soft-stickiness per transaction by
   * ensuring all RPCs within a transaction land up on the same channel.
   */
  abstract Map<SpannerRpc.Option, ?> getTransactionChannelHint();

  /**
   * Returns the transaction tag for this {@link AbstractReadContext} or <code>null</code> if this
   * {@link AbstractReadContext} does not have a transaction tag.
   */
  @Nullable String getTransactionTag() {
    return null;
  }

  /** This method is called when a statement returned a new transaction as part of its results. */
  @Override
  public void onTransactionMetadata(Transaction transaction, boolean shouldIncludeId) {}

  @Override
  public SpannerException onError(
      SpannerException e, boolean withBeginTransaction, boolean lastStatement) {
    this.session.onError(e);
    return e;
  }

  @Override
  public void onDone(boolean withBeginTransaction) {
    this.session.onReadDone();
  }

  void onStartFailed(boolean withBeginTransaction, boolean lastStatement, Throwable throwable) {}

  void onClosedBeforeStreamStarted(boolean withBeginTransaction) {}

  /**
   * For transactions other than read-write, the MultiplexedSessionPrecommitToken will not be
   * present in the RPC response. In such cases, this method will be a no-op.
   */
  @Override
  public void onPrecommitToken(MultiplexedSessionPrecommitToken token) {}

  ResultSet readInternal(
      String table,
      @Nullable String index,
      KeySet keys,
      Iterable<String> columns,
      ReadOption... options) {
    Options readOptions = Options.fromReadOptions(options);
    return readInternalWithOptions(
        table, index, keys, columns, readOptions, null /*partitionToken*/);
  }

  ResultSet readInternalWithOptions(
      String table,
      @Nullable String index,
      KeySet keys,
      Iterable<String> columns,
      final Options readOptions,
      ByteString partitionToken) {
    beforeReadOrQuery();
    final ReadRequest.Builder builder =
        ReadRequest.newBuilder().setTable(checkNotNull(table)).addAllColumns(columns);
    if (readOptions.hasLimit()) {
      builder.setLimit(readOptions.limit());
    }
    keys.appendToProto(builder.getKeySetBuilder());
    if (index != null) {
      builder.setIndex(index);
    }
    if (readOptions.hasOrderBy()) {
      builder.setOrderBy(readOptions.orderBy());
    }
    if (readOptions.hasLockHint()) {
      if (isReadOnly()) {
        logger.warning(
            "Lock hint is only supported for ReadWrite transactions. "
                + "Overriding lock hint to default unspecified.");
      } else {
        builder.setLockHint(readOptions.lockHint());
      }
    }
    return createStreamingResultSet(
        ReadOrQueryRequest.forRead(this, builder, readOptions, partitionToken),
        this.tracer.createTableAttributes(table, readOptions),
        readOptions);
  }

  private Struct consumeSingleRow(ResultSet resultSet) {
    if (!resultSet.next()) {
      return null;
    }
    Struct row = resultSet.getCurrentRowAsStruct();
    if (resultSet.next()) {
      throw newSpannerException(ErrorCode.INTERNAL, "Multiple rows returned for single key");
    }
    return row;
  }

  static ApiFuture<Struct> consumeSingleRowAsync(AsyncResultSet resultSet) {
    final SettableApiFuture<Struct> result = SettableApiFuture.create();
    // We can safely use a directExecutor here, as we will only be consuming one row, and we will
    // not be doing any blocking stuff in the handler.
    final SettableApiFuture<Struct> row = SettableApiFuture.create();
    ApiFutures.addCallback(
        resultSet.setCallback(MoreExecutors.directExecutor(), ConsumeSingleRowCallback.create(row)),
        new ApiFutureCallback<Void>() {
          @Override
          public void onFailure(Throwable t) {
            result.setException(t);
          }

          @Override
          public void onSuccess(Void input) {
            try {
              result.set(row.get());
            } catch (Throwable t) {
              result.setException(t);
            }
          }
        },
        MoreExecutors.directExecutor());
    return result;
  }

  /**
   * {@link ReadyCallback} for returning the first row in a result set as a future {@link Struct}.
   */
  private static class ConsumeSingleRowCallback implements ReadyCallback {
    private final SettableApiFuture<Struct> result;
    private Struct row;

    static ConsumeSingleRowCallback create(SettableApiFuture<Struct> result) {
      return new ConsumeSingleRowCallback(result);
    }

    private ConsumeSingleRowCallback(SettableApiFuture<Struct> result) {
      this.result = result;
    }

    @Override
    public CallbackResponse cursorReady(AsyncResultSet resultSet) {
      try {
        switch (resultSet.tryNext()) {
          case DONE:
            result.set(row);
            return CallbackResponse.DONE;
          case NOT_READY:
            return CallbackResponse.CONTINUE;
          case OK:
            if (row != null) {
              throw newSpannerException(
                  ErrorCode.INTERNAL, "Multiple rows returned for single key");
            }
            row = resultSet.getCurrentRowAsStruct();
            return CallbackResponse.CONTINUE;
          default:
            throw new IllegalStateException();
        }
      } catch (Throwable t) {
        result.setException(t);
        return CallbackResponse.DONE;
      }
    }
  }
}

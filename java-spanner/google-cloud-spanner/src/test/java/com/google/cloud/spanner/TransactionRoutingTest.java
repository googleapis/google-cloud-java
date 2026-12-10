/*
 * Copyright 2026 Google LLC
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.cloud.spanner.Options.TransactionOption;
import com.google.cloud.spanner.TransactionRunnerImpl.TransactionContextImpl;
import com.google.cloud.spanner.spi.v1.SpannerRpc;
import com.google.common.collect.ImmutableList;
import com.google.protobuf.ByteString;
import com.google.spanner.v1.TransactionOptions;
import com.google.spanner.v1.TransactionOptions.IsolationLevel;
import com.google.spanner.v1.TransactionOptions.ReadWrite.ReadLockMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/**
 * Tests the Leader-Aware Routing decision of read/write transactions, which depends on the
 * effective read lock mode that is resolved from the transaction options, the client defaults, and
 * the database defaults.
 */
@RunWith(JUnit4.class)
public class TransactionRoutingTest {
  private static final Type OPTIONS_TYPE =
      Type.struct(
          Type.StructField.of("option_name", Type.string()),
          Type.StructField.of("option_value", Type.string()));

  private SpannerRpc rpc;
  private SessionImpl session;
  private SessionReference sessionReference;
  private SpannerOptions spannerOptions;

  @Before
  public void setUp() {
    rpc = mock(SpannerRpc.class);
    session = mock(SessionImpl.class);
    sessionReference = mock(SessionReference.class);
    SpannerImpl spanner = mock(SpannerImpl.class);
    spannerOptions = mock(SpannerOptions.class);

    when(session.getSessionReference()).thenReturn(sessionReference);
    when(session.getIsMultiplexed()).thenReturn(true);
    when(session.getSpanner()).thenReturn(spanner);
    when(spanner.getOptions()).thenReturn(spannerOptions);
    when(spannerOptions.getDefaultTransactionOptions())
        .thenReturn(TransactionOptions.getDefaultInstance());

    TraceWrapper tracer = mock(TraceWrapper.class);
    ISpan span = mock(ISpan.class);
    when(session.getTracer()).thenReturn(tracer);
    when(tracer.getCurrentSpan()).thenReturn(span);
  }

  private void setClientDefaults(IsolationLevel isolationLevel, ReadLockMode readLockMode) {
    when(spannerOptions.getDefaultTransactionOptions())
        .thenReturn(
            TransactionOptions.newBuilder()
                .setIsolationLevel(isolationLevel)
                .setReadWrite(
                    TransactionOptions.ReadWrite.newBuilder().setReadLockMode(readLockMode))
                .build());
  }

  /** Sets the database defaults. A null value means that the database option has not been set. */
  private void setDatabaseDefaults(
      @Nullable String defaultIsolationLevel, @Nullable String defaultReadLockMode) {
    List<Struct> rows = new ArrayList<>();
    rows.add(
        Struct.newBuilder()
            .set("option_name")
            .to(DatabaseMetadata.DATABASE_DIALECT_OPTION)
            .set("option_value")
            .to(Dialect.GOOGLE_STANDARD_SQL.toString())
            .build());
    if (defaultIsolationLevel != null) {
      rows.add(
          Struct.newBuilder()
              .set("option_name")
              .to(DatabaseMetadata.DEFAULT_TRANSACTION_ISOLATION_OPTION)
              .set("option_value")
              .to(defaultIsolationLevel)
              .build());
    }
    if (defaultReadLockMode != null) {
      rows.add(
          Struct.newBuilder()
              .set("option_name")
              .to(DatabaseMetadata.DEFAULT_READ_LOCK_MODE_OPTION)
              .set("option_value")
              .to(defaultReadLockMode)
              .build());
    }
    DatabaseMetadata metadata =
        DatabaseMetadata.fromResultSet(
            ResultSets.forRows(OPTIONS_TYPE, ImmutableList.copyOf(rows)));
    when(sessionReference.getDatabaseMetadata()).thenReturn(metadata);
  }

  private TransactionContextImpl createContext(TransactionOption... options) {
    return TransactionContextImpl.newBuilder()
        .setSession(session)
        .setTransactionId(ByteString.copyFromUtf8(UUID.randomUUID().toString()))
        .setOptions(Options.fromTransactionOptions(options))
        .setRpc(rpc)
        .setTracer(session.getTracer())
        .setSpan(session.getTracer().getCurrentSpan())
        .build();
  }

  @Test
  public void testSpannerDefaults_routeToLeader() {
    // Nothing has been set anywhere, and the database metadata is not (yet) available.
    TransactionContextImpl context = createContext();
    assertEquals(ReadLockMode.PESSIMISTIC, context.resolveEffectiveReadLockMode());
    assertTrue(context.isRouteToLeader());
  }

  @Test
  public void testDatabaseDefaultRepeatableRead_doesNotRouteToLeader() {
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, null);
    TransactionContextImpl context = createContext();
    assertEquals(ReadLockMode.OPTIMISTIC, context.resolveEffectiveReadLockMode());
    assertFalse(context.isRouteToLeader());
  }

  @Test
  public void testDatabaseDefaultRepeatableReadAndOptimistic_doesNotRouteToLeader() {
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, DatabaseMetadata.OPTIMISTIC_VALUE);
    assertFalse(createContext().isRouteToLeader());
  }

  @Test
  public void testDatabaseDefaultRepeatableReadAndPessimistic_routesToLeader() {
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, DatabaseMetadata.PESSIMISTIC_VALUE);
    assertTrue(createContext().isRouteToLeader());
  }

  @Test
  public void testDatabaseDefaultSerializable_routesToLeader() {
    setDatabaseDefaults(DatabaseMetadata.SERIALIZABLE_VALUE, null);
    assertTrue(createContext().isRouteToLeader());
  }

  @Test
  public void testDatabaseDefaultSerializableAndOptimistic_doesNotRouteToLeader() {
    setDatabaseDefaults(DatabaseMetadata.SERIALIZABLE_VALUE, DatabaseMetadata.OPTIMISTIC_VALUE);
    assertFalse(createContext().isRouteToLeader());
  }

  @Test
  public void testUnknownDatabaseDefaults_routeToLeader() {
    // Values that this version of the client does not know are never treated as optimistic.
    setDatabaseDefaults("some new isolation level", "some new read lock mode");
    assertTrue(createContext().isRouteToLeader());
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, "some new read lock mode");
    assertTrue(createContext().isRouteToLeader());
  }

  @Test
  public void testClientDefaultsOverrideDatabaseDefaults() {
    setClientDefaults(IsolationLevel.REPEATABLE_READ, ReadLockMode.OPTIMISTIC);
    setDatabaseDefaults(DatabaseMetadata.SERIALIZABLE_VALUE, DatabaseMetadata.PESSIMISTIC_VALUE);
    assertFalse(createContext().isRouteToLeader());

    setClientDefaults(IsolationLevel.SERIALIZABLE, ReadLockMode.PESSIMISTIC);
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, DatabaseMetadata.OPTIMISTIC_VALUE);
    assertTrue(createContext().isRouteToLeader());
  }

  @Test
  public void testClientDefaultIsolationLevelCombinesWithDatabaseDefaultReadLockMode() {
    // The client only sets the isolation level, so the read lock mode comes from the database.
    setClientDefaults(IsolationLevel.REPEATABLE_READ, ReadLockMode.READ_LOCK_MODE_UNSPECIFIED);
    setDatabaseDefaults(null, DatabaseMetadata.PESSIMISTIC_VALUE);
    assertTrue(createContext().isRouteToLeader());

    setDatabaseDefaults(null, null);
    assertFalse(createContext().isRouteToLeader());
  }

  @Test
  public void testTransactionOptionsOverrideEverything() {
    setClientDefaults(IsolationLevel.SERIALIZABLE, ReadLockMode.PESSIMISTIC);
    setDatabaseDefaults(DatabaseMetadata.SERIALIZABLE_VALUE, DatabaseMetadata.PESSIMISTIC_VALUE);
    assertFalse(
        createContext(
                Options.isolationLevel(IsolationLevel.REPEATABLE_READ),
                Options.readLockMode(ReadLockMode.OPTIMISTIC))
            .isRouteToLeader());
    assertFalse(createContext(Options.readLockMode(ReadLockMode.OPTIMISTIC)).isRouteToLeader());
    // The client default read lock mode (PESSIMISTIC) still applies if only the isolation level is
    // set for the transaction.
    assertTrue(
        createContext(Options.isolationLevel(IsolationLevel.REPEATABLE_READ)).isRouteToLeader());

    setClientDefaults(IsolationLevel.REPEATABLE_READ, ReadLockMode.OPTIMISTIC);
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, DatabaseMetadata.OPTIMISTIC_VALUE);
    assertTrue(
        createContext(
                Options.isolationLevel(IsolationLevel.SERIALIZABLE),
                Options.readLockMode(ReadLockMode.PESSIMISTIC))
            .isRouteToLeader());
    assertTrue(createContext(Options.readLockMode(ReadLockMode.PESSIMISTIC)).isRouteToLeader());
  }

  @Test
  public void testClientDefaultWithoutReadWriteOptions() {
    // The client only sets a default isolation level. The default transaction options do not
    // contain a ReadWrite message, so the read lock mode comes from the database or from Spanner.
    when(spannerOptions.getDefaultTransactionOptions())
        .thenReturn(
            TransactionOptions.newBuilder()
                .setIsolationLevel(IsolationLevel.REPEATABLE_READ)
                .build());
    assertFalse(createContext().isRouteToLeader());

    setDatabaseDefaults(null, DatabaseMetadata.PESSIMISTIC_VALUE);
    assertTrue(createContext().isRouteToLeader());
  }

  @Test
  public void testRoutingIsResolvedAgainForEachAttempt() {
    // The database metadata is not yet available for the first attempt.
    TransactionContextImpl firstAttempt = createContext();
    assertTrue(firstAttempt.isRouteToLeader());

    // A retry creates a new context, which picks up the metadata that has since been read.
    setDatabaseDefaults(null, DatabaseMetadata.OPTIMISTIC_VALUE);
    TransactionContextImpl secondAttempt = createContext();
    assertFalse(secondAttempt.isRouteToLeader());
    // The routing of an attempt does not change after it has been created.
    assertTrue(firstAttempt.isRouteToLeader());
  }

  @Test
  public void testRegularSession_alwaysRoutesToLeader() {
    when(session.getIsMultiplexed()).thenReturn(false);
    setDatabaseDefaults(DatabaseMetadata.REPEATABLE_READ_VALUE, DatabaseMetadata.OPTIMISTIC_VALUE);
    assertTrue(createContext(Options.readLockMode(ReadLockMode.OPTIMISTIC)).isRouteToLeader());
  }
}

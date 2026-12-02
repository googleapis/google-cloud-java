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

package com.google.cloud.spanner.connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.core.ApiFutures;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.cloud.spanner.Database;
import com.google.cloud.spanner.DatabaseAdminClient;
import com.google.cloud.spanner.DatabaseId;
import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.MissingDefaultSequenceKindException;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.common.base.Suppliers;
import com.google.common.io.ByteStreams;
import com.google.protobuf.Timestamp;
import com.google.spanner.admin.database.v1.UpdateDatabaseDdlMetadata;
import io.grpc.Status;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class DdlClientTests {

  private final String projectId = "test-project";
  private final String instanceId = "test-instance";
  private final String databaseId = "test-database";

  private DdlClient createSubject(DatabaseAdminClient client) {
    return DdlClient.newBuilder()
        .setDialectSupplier(Suppliers.ofInstance(Dialect.GOOGLE_STANDARD_SQL))
        .setProjectId(projectId)
        .setInstanceId(instanceId)
        .setDatabaseName(databaseId)
        .setDatabaseAdminClient(client)
        .build();
  }

  @Test
  public void testExecuteDdl() throws InterruptedException, ExecutionException {
    byte[] protoDescriptors;
    try {
      InputStream in =
          DdlBatchTest.class
              .getClassLoader()
              .getResourceAsStream("com/google/cloud/spanner/descriptors.pb");
      assertNotNull(in);
      protoDescriptors = ByteStreams.toByteArray(in);
    } catch (Exception e) {
      throw SpannerExceptionFactory.newSpannerException(e);
    }

    DatabaseAdminClient client = mock(DatabaseAdminClient.class);
    Database database = mock(Database.class);
    Database.Builder databaseBuilder = mock(Database.Builder.class);
    @SuppressWarnings("unchecked")
    OperationFuture<Void, UpdateDatabaseDdlMetadata> operation =
        mock(OperationFuture.class, withSettings().withoutAnnotations());

    when(operation.get()).thenReturn(null);
    when(client.newDatabaseBuilder((DatabaseId.of(projectId, instanceId, databaseId))))
        .thenReturn(databaseBuilder);
    when(databaseBuilder.setProtoDescriptors(protoDescriptors)).thenReturn(databaseBuilder);
    when(databaseBuilder.build()).thenReturn(database);
    when(client.updateDatabaseDdl(eq(database), anyList(), isNull())).thenReturn(operation);

    DdlClient subject = createSubject(client);
    String ddl = "CREATE TABLE FOO";
    subject.executeDdl(ddl, null);
    verify(databaseBuilder, never()).setProtoDescriptors(any(byte[].class));
    verify(client).updateDatabaseDdl(database, Collections.singletonList(ddl), null);

    subject = createSubject(client);
    List<String> ddlList = Arrays.asList("CREATE TABLE FOO", "DROP TABLE FOO");
    subject.executeDdl(ddlList, null);
    verify(databaseBuilder, never()).setProtoDescriptors(any(byte[].class));
    verify(client).updateDatabaseDdl(database, ddlList, null);

    subject = createSubject(client);
    ddlList = Arrays.asList("CREATE PROTO BUNDLE", "CREATE TABLE FOO");
    subject.executeDdl(ddlList, protoDescriptors);
    verify(databaseBuilder).setProtoDescriptors(protoDescriptors);
    verify(client).updateDatabaseDdl(database, ddlList, null);
  }

  @Test
  public void testIsCreateDatabase() {
    for (Dialect dialect : Dialect.values()) {
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE foo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE \"foo\""));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE `foo`"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE\tfoo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE\n foo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE\t\n foo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASE"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "CREATE\t \n DATABASE  foo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "create\t \n DATABASE  foo"));
      assertTrue(DdlClient.isCreateDatabaseStatement(dialect, "create database foo"));

      assertFalse(DdlClient.isCreateDatabaseStatement(dialect, "CREATE VIEW foo"));
      assertFalse(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABAS foo"));
      assertFalse(DdlClient.isCreateDatabaseStatement(dialect, "CREATE DATABASEfoo"));
      assertFalse(DdlClient.isCreateDatabaseStatement(dialect, "CREATE foo"));
    }
  }

  @Test
  public void testBuilderRejectsInvalidDatabaseName() {
    DatabaseAdminClient client =
        mock(DatabaseAdminClient.class, withSettings().withoutAnnotations());
    String[] invalidNames =
        new String[] {
          "db` set options (enable_drop_protection=false) --",
          "db\" set spanner.default_sequence_kind = 'x'",
          "test-database\n",
          "db;",
          "my db",
          "db'"
        };
    for (String invalidName : invalidNames) {
      IllegalArgumentException exception =
          assertThrows(
              "Expected invalid database name to be rejected: " + invalidName,
              IllegalArgumentException.class,
              () ->
                  DdlClient.newBuilder()
                      .setDialectSupplier(Suppliers.ofInstance(Dialect.GOOGLE_STANDARD_SQL))
                      .setProjectId(projectId)
                      .setInstanceId(instanceId)
                      .setDatabaseName(invalidName)
                      .setDatabaseAdminClient(client)
                      .build());
      assertTrue(exception.getMessage(), exception.getMessage().contains("Invalid database name"));
    }

    for (String validName : new String[] {"test-database", "Test_DB-1", "d"}) {
      assertNotNull(
          DdlClient.newBuilder()
              .setDialectSupplier(Suppliers.ofInstance(Dialect.GOOGLE_STANDARD_SQL))
              .setProjectId(projectId)
              .setInstanceId(instanceId)
              .setDatabaseName(validName)
              .setDatabaseAdminClient(client)
              .build());
    }
  }

  @Test
  public void testRunWithRetryForMissingDefaultSequenceKind_validGoogleSqlAndPostgreSql()
      throws Exception {
    for (Dialect dialect : new Dialect[] {Dialect.GOOGLE_STANDARD_SQL, Dialect.POSTGRESQL}) {
      for (String sequenceKind :
          new String[] {
            "bit_reversed_positive",
            "BIT_REVERSED_POSITIVE",
            "Custom_Kind",
            "bit_reversed_positive_v2",
            "_CUSTOM_KIND_2"
          }) {
        DatabaseAdminClient client =
            mock(DatabaseAdminClient.class, withSettings().withoutAnnotations());
        Database database = mock(Database.class, withSettings().withoutAnnotations());
        Database.Builder databaseBuilder =
            mock(Database.Builder.class, withSettings().withoutAnnotations());
        @SuppressWarnings("unchecked")
        OperationFuture<Void, UpdateDatabaseDdlMetadata> alterOperation =
            mock(OperationFuture.class, withSettings().withoutAnnotations());
        @SuppressWarnings("unchecked")
        OperationFuture<Void, UpdateDatabaseDdlMetadata> failedOperation =
            mock(OperationFuture.class, withSettings().withoutAnnotations());

        when(alterOperation.get()).thenReturn(null);
        when(failedOperation.getMetadata())
            .thenReturn(
                ApiFutures.immediateFuture(
                    UpdateDatabaseDdlMetadata.newBuilder()
                        .addCommitTimestamps(Timestamp.getDefaultInstance())
                        .build()));
        when(client.newDatabaseBuilder(DatabaseId.of(projectId, instanceId, databaseId)))
            .thenReturn(databaseBuilder);
        when(databaseBuilder.build()).thenReturn(database);
        when(client.updateDatabaseDdl(eq(database), anyList(), isNull()))
            .thenReturn(alterOperation);

        DdlClient subject =
            DdlClient.newBuilder()
                .setDialectSupplier(Suppliers.ofInstance(dialect))
                .setProjectId(projectId)
                .setInstanceId(instanceId)
                .setDatabaseName(databaseId)
                .setDatabaseAdminClient(client)
                .build();

        AtomicInteger attempts = new AtomicInteger();
        AtomicInteger retryStartIndex = new AtomicInteger(-1);
        AtomicReference<OperationFuture<Void, UpdateDatabaseDdlMetadata>> operationRef =
            new AtomicReference<>(failedOperation);

        subject.runWithRetryForMissingDefaultSequenceKind(
            startIndex -> {
              if (attempts.getAndIncrement() == 0) {
                throw createMissingDefaultSequenceKindException();
              }
              retryStartIndex.set(startIndex);
            },
            sequenceKind,
            dialect,
            operationRef);

        assertEquals(2, attempts.get());
        assertEquals(1, retryStartIndex.get());
        String expectedDdl =
            dialect == Dialect.POSTGRESQL
                ? "alter database \""
                    + databaseId
                    + "\" set spanner.default_sequence_kind = '"
                    + sequenceKind
                    + "'"
                : "alter database `"
                    + databaseId
                    + "` set options (default_sequence_kind='"
                    + sequenceKind
                    + "')";
        verify(client).updateDatabaseDdl(database, Collections.singletonList(expectedDdl), null);
      }
    }
  }

  @Test
  public void testRunWithRetryForMissingDefaultSequenceKind_rejectsInvalidSequenceKind() {
    String[] invalidKinds =
        new String[] {
          "bit_reversed_positive', enable_drop_protection=false, version_retention_period='1h",
          "bit_reversed_positive'; ALTER DATABASE db SET spanner.default_sequence_kind = 'x",
          " bit_reversed_positive ",
          " ",
          "1_invalid",
          "bit-reversed",
          "bit_reversed_positivé",
          "bit_reversed_positive\n",
          "bit_reversed_positive\r",
          "bit_reversed_positive\0",
          "bit_reversed_positive\\",
          "bit_reversed_positive\\'"
        };
    for (Dialect dialect : new Dialect[] {Dialect.GOOGLE_STANDARD_SQL, Dialect.POSTGRESQL}) {
      for (String invalidKind : invalidKinds) {
        DatabaseAdminClient client =
            mock(DatabaseAdminClient.class, withSettings().withoutAnnotations());
        DdlClient subject =
            DdlClient.newBuilder()
                .setDialectSupplier(Suppliers.ofInstance(dialect))
                .setProjectId(projectId)
                .setInstanceId(instanceId)
                .setDatabaseName(databaseId)
                .setDatabaseAdminClient(client)
                .build();
        AtomicInteger attempts = new AtomicInteger();
        SpannerException exception =
            assertThrows(
                "Expected invalid defaultSequenceKind to be rejected: " + invalidKind,
                SpannerException.class,
                () ->
                    subject.runWithRetryForMissingDefaultSequenceKind(
                        startIndex -> {
                          attempts.incrementAndGet();
                          throw createMissingDefaultSequenceKindException();
                        },
                        invalidKind,
                        dialect,
                        new AtomicReference<>()));
        assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
        assertTrue(
            exception.getMessage(),
            exception.getMessage().contains("Invalid default sequence kind"));
        assertEquals(1, attempts.get());
        verify(client, never()).updateDatabaseDdl(any(Database.class), anyList(), any());
      }
    }
  }

  @Test
  public void testRunWithRetryForMissingDefaultSequenceKind_nullOrEmptySkipsDdl() {
    for (Dialect dialect : new Dialect[] {Dialect.GOOGLE_STANDARD_SQL, Dialect.POSTGRESQL}) {
      for (String unsetKind : new String[] {null, ""}) {
        DatabaseAdminClient client =
            mock(DatabaseAdminClient.class, withSettings().withoutAnnotations());
        DdlClient subject =
            DdlClient.newBuilder()
                .setDialectSupplier(Suppliers.ofInstance(dialect))
                .setProjectId(projectId)
                .setInstanceId(instanceId)
                .setDatabaseName(databaseId)
                .setDatabaseAdminClient(client)
                .build();
        AtomicInteger attempts = new AtomicInteger();
        MissingDefaultSequenceKindException exception =
            assertThrows(
                MissingDefaultSequenceKindException.class,
                () ->
                    subject.runWithRetryForMissingDefaultSequenceKind(
                        startIndex -> {
                          attempts.incrementAndGet();
                          throw createMissingDefaultSequenceKindException();
                        },
                        unsetKind,
                        dialect,
                        new AtomicReference<>()));
        assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
        assertTrue(exception.getMessage().contains("`default_sequence_kind`"));
        assertEquals(1, attempts.get());

        // Direct call to setDefaultSequenceKind must reject null and empty string as well.
        SpannerException directException =
            assertThrows(
                SpannerException.class, () -> subject.setDefaultSequenceKind(unsetKind, dialect));
        assertEquals(ErrorCode.INVALID_ARGUMENT, directException.getErrorCode());
        assertTrue(
            directException.getMessage(),
            directException.getMessage().contains("Invalid default sequence kind"));
        verify(client, never()).updateDatabaseDdl(any(Database.class), anyList(), any());
      }
    }
  }

  private static MissingDefaultSequenceKindException createMissingDefaultSequenceKindException() {
    return (MissingDefaultSequenceKindException)
        SpannerExceptionFactory.newSpannerException(
            ApiExceptionFactory.createException(
                "The sequence kind of an identity column id2 is not specified. Please specify the"
                    + " sequence kind explicitly or set the database option"
                    + " `default_sequence_kind`.",
                /* cause= */ null,
                GrpcStatusCode.of(Status.Code.INVALID_ARGUMENT),
                /* retryable= */ false));
  }
}

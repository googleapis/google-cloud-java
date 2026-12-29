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

package com.google.cloud.bigquery.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.core.ApiFutures;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidation;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.storage.v1.AppendRowsResponse;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteSettings;
import com.google.cloud.bigquery.storage.v1.CreateWriteStreamRequest;
import com.google.cloud.bigquery.storage.v1.FinalizeWriteStreamResponse;
import com.google.cloud.bigquery.storage.v1.ProtoRows;
import com.google.cloud.bigquery.storage.v1.StreamWriter;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableName;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.cloud.bigquery.storage.v1.WriteStream;
import com.google.rpc.Status;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.mockito.MockedStatic;

public class BigQueryJdbcBulkInsertWriterTest {

  @Test
  @ResourceLock(Resources.LOCALE)
  public void testInitializePassesClientAndRetrySettingsToStreamWriter() throws Exception {
    BigQueryWriteClient mockClient = mock(BigQueryWriteClient.class);
    BigQueryWriteSettings mockSettings =
        BigQueryWriteSettings.newBuilder()
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    when(mockClient.getSettings()).thenReturn(mockSettings);

    WriteStream stream =
        WriteStream.newBuilder()
            .setName(
                "projects/test-project/datasets/test_dataset/tables/test_table/streams/_default")
            .setTableSchema(
                TableSchema.newBuilder()
                    .addFields(
                        TableFieldSchema.newBuilder()
                            .setName("ID")
                            .setType(TableFieldSchema.Type.INT64)
                            .setMode(TableFieldSchema.Mode.NULLABLE)
                            .build())
                    .build())
            .build();
    when(mockClient.createWriteStream(any(CreateWriteStreamRequest.class))).thenReturn(stream);

    TableName tableName = TableName.of("test-project", "test_dataset", "test_table");
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      WriteApiProtoEncoder.PreparedSchema prepared =
          WriteApiProtoEncoderTest.singleIntPreparedSchema("ID");
      RetrySettings retrySettings = RetrySettings.newBuilder().setMaxAttempts(2).build();
      BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter();
      try {
        assertEquals(
            StreamValidationResult.COMPATIBLE,
            writer.initialize(
                tableName,
                mockClient,
                retrySettings,
                schema -> StreamValidation.compatible(prepared)));
        assertNotNull(writer.getStreamName());
        assertSame(prepared, writer.getPreparedSchema());
        verify(mockClient).getSettings();
        assertFalse(writer.streamWriter.isUserClosed());

        writer.closeQuietly(null);
        assertTrue(writer.streamWriter.isUserClosed());
      } finally {
        writer.closeQuietly(null);
      }

      BigQueryJdbcBulkInsertWriter defaultWriter = new BigQueryJdbcBulkInsertWriter();
      try {
        assertEquals(
            StreamValidationResult.COMPATIBLE,
            defaultWriter.initialize(
                tableName, mockClient, null, schema -> StreamValidation.compatible(prepared)));
      } finally {
        defaultWriter.closeQuietly(null);
      }
      StreamWriter.Builder mockBuilder = mock(StreamWriter.Builder.class, RETURNS_SELF);
      when(mockBuilder.build())
          .thenReturn(mock(StreamWriter.class, withSettings().withoutAnnotations()));
      try (MockedStatic<StreamWriter> swStatic = mockStatic(StreamWriter.class)) {
        swStatic
            .when(() -> StreamWriter.newBuilder(anyString(), eq(mockClient)))
            .thenReturn(mockBuilder);
        new BigQueryJdbcBulkInsertWriter()
            .initialize(
                tableName,
                mockClient,
                retrySettings,
                schema -> StreamValidation.compatible(prepared));
        verify(mockBuilder).setRetrySettings(retrySettings);

        new BigQueryJdbcBulkInsertWriter()
            .initialize(
                tableName, mockClient, null, schema -> StreamValidation.compatible(prepared));
        verify(mockBuilder, times(1)).setRetrySettings(any());
      }
    } finally {
      Locale.setDefault(prev);
    }
    verify(mockClient, never()).close();
  }

  @Test
  public void testInitialize_skipsWriterConstructionWhenSchemaRejectedOrAbsent() throws Exception {
    BigQueryWriteClient mockClient = mock(BigQueryWriteClient.class);
    WriteStream stream =
        WriteStream.newBuilder().setName("projects/p/datasets/ds/tables/t/streams/s1").build();
    when(mockClient.createWriteStream(any(CreateWriteStreamRequest.class))).thenReturn(stream);

    AtomicReference<TableSchema> seenSchema =
        new AtomicReference<>(TableSchema.getDefaultInstance());
    TableName tableName = TableName.of("p", "ds", "t");
    BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter();
    try {
      StreamValidationResult result =
          writer.initialize(
              tableName,
              mockClient,
              null,
              schema -> {
                seenSchema.set(schema);
                return StreamValidation.structuralMismatch();
              });
      assertEquals(StreamValidationResult.STRUCTURAL_MISMATCH, result);
      assertNull(seenSchema.get());
      assertNull(writer.streamWriter);
    } finally {
      writer.closeQuietly(null);
    }
    verify(mockClient, never()).getSettings();
  }

  @Test
  public void testCloseQuietly_idempotentSuppressesDistinctSecondaryAndPropagatesError() {
    StreamWriter mockStreamWriter = mock(StreamWriter.class, withSettings().withoutAnnotations());
    when(mockStreamWriter.isUserClosed()).thenReturn(false);
    RuntimeException closeBoom = new RuntimeException("close boom");
    doThrow(closeBoom).when(mockStreamWriter).close();

    BigQueryJdbcBulkInsertWriter beforeInit = new BigQueryJdbcBulkInsertWriter();
    beforeInit.closeQuietly(null);

    BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter();
    writer.streamWriter = mockStreamWriter;
    IOException primary = new IOException("primary");
    writer.closeQuietly(primary);
    writer.closeQuietly(primary);
    verify(mockStreamWriter, times(1)).close();
    assertEquals(1, primary.getSuppressed().length);
    assertSame(closeBoom, primary.getSuppressed()[0]);

    StreamWriter errorWriter = mock(StreamWriter.class, withSettings().withoutAnnotations());
    Error fatal = new AssertionError("fatal close");
    doThrow(fatal).when(errorWriter).close();
    BigQueryJdbcBulkInsertWriter errorHolder = new BigQueryJdbcBulkInsertWriter();
    errorHolder.streamWriter = errorWriter;
    assertSame(fatal, assertThrows(AssertionError.class, () -> errorHolder.closeQuietly(null)));
  }

  private static BigQueryJdbcBulkInsertWriter initializedWriter(
      String streamName, StreamWriter delegate, BigQueryWriteClient client) throws Exception {
    WriteStream stream =
        WriteStream.newBuilder()
            .setName(streamName)
            .setTableSchema(TableSchema.getDefaultInstance())
            .build();
    when(client.createWriteStream(any(CreateWriteStreamRequest.class))).thenReturn(stream);
    WriteApiProtoEncoder.PreparedSchema prepared =
        WriteApiProtoEncoderTest.singleIntPreparedSchema("ID");
    BigQueryJdbcBulkInsertWriter writer =
        new BigQueryJdbcBulkInsertWriter() {
          @Override
          StreamWriter buildStreamWriter(StreamWriter.Builder builder) {
            return delegate;
          }
        };
    assertEquals(
        StreamValidationResult.COMPATIBLE,
        writer.initialize(
            TableName.of("p", "ds", "t"),
            client,
            null,
            s -> StreamValidation.compatible(prepared)));
    return writer;
  }

  @Test
  public void testAppendAndCleanup_syncThrowDeregistersAndCancelIsWaitFree() throws Exception {
    String streamName = "projects/p/datasets/ds/tables/t/streams/s1";
    BigQueryWriteClient client =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    StreamWriter delegate = mock(StreamWriter.class, withSettings().withoutAnnotations());
    when(delegate.append(any(ProtoRows.class), anyLong()))
        .thenThrow(new IllegalStateException("sync fail"));
    when(client.finalizeWriteStream(streamName))
        .thenReturn(FinalizeWriteStreamResponse.newBuilder().setRowCount(0L).build());

    BigQueryJdbcBulkInsertWriter writer = initializedWriter(streamName, delegate, client);
    assertThrows(
        IllegalStateException.class, () -> writer.append(ProtoRows.getDefaultInstance(), 0L));
    // Synchronous throw must have deregistered its Phaser party so cleanup completes immediately.
    assertEquals(0L, writer.cleanup(client));

    // Wait-free cancel unblocks cleanup awaiting an in-flight append without calling close().
    BigQueryWriteClient cancelClient =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    StreamWriter cancelDelegate = mock(StreamWriter.class, withSettings().withoutAnnotations());
    SettableApiFuture<AppendRowsResponse> pending = SettableApiFuture.create();
    when(cancelDelegate.append(any(ProtoRows.class), anyLong())).thenReturn(pending);
    BigQueryJdbcBulkInsertWriter cancelWriter =
        initializedWriter(streamName, cancelDelegate, cancelClient);
    cancelWriter.append(ProtoRows.getDefaultInstance(), 0L);

    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      CountDownLatch entered = new CountDownLatch(1);
      Future<Throwable> outcome =
          executor.submit(
              () -> {
                entered.countDown();
                try {
                  cancelWriter.cleanup(cancelClient);
                  return null;
                } catch (Throwable t) {
                  return t;
                }
              });
      assertTrue(entered.await(5, TimeUnit.SECONDS));
      cancelWriter.cancel();
      verify(cancelDelegate, never()).close();
      Throwable thrown = outcome.get(5, TimeUnit.SECONDS);
      assertTrue(thrown instanceof BigQueryJdbcException);
      assertTrue(thrown.getMessage().contains("Query was cancelled."));
      assertThrows(
          BigQueryJdbcException.class,
          () -> cancelWriter.append(ProtoRows.getDefaultInstance(), 1L));
      verify(cancelClient, never()).finalizeWriteStream(anyString());
      cancelWriter.closeQuietly(thrown);
      verify(cancelDelegate, times(1)).close();
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  public void testCallbacks_redactionErrorPrecedenceAndResponseError() throws Exception {
    String streamName = "projects/p/datasets/ds/tables/t/streams/s-err";
    Logger logger = BigQueryJdbcRootLogger.getRootLogger();
    List<String> messages = new ArrayList<>();
    AtomicBoolean throwOnPublish = new AtomicBoolean();
    long threadId = Thread.currentThread().getId();
    Level previousLevel = logger.getLevel();
    Handler handler =
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getThreadID() == threadId && record.getMessage() != null) {
              messages.add(record.getMessage());
              if (throwOnPublish.get() && record.getMessage().contains("Append failed")) {
                throw new RuntimeException("log handler failure");
              }
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    logger.setLevel(Level.ALL);
    logger.addHandler(handler);
    try {
      BigQueryWriteClient client =
          mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
      StreamWriter delegate = mock(StreamWriter.class, withSettings().withoutAnnotations());
      SettableApiFuture<AppendRowsResponse> failedFuture = SettableApiFuture.create();
      ApiException apiEx =
          ApiExceptionFactory.createException(
              "SECRET_ROW_VALUE_123",
              io.grpc.Status.INVALID_ARGUMENT
                  .withDescription("SECRET_ROW_VALUE_123")
                  .asRuntimeException(),
              GrpcStatusCode.of(io.grpc.Status.Code.INVALID_ARGUMENT),
              false);
      failedFuture.setException(apiEx);
      when(delegate.append(any(ProtoRows.class), anyLong())).thenReturn(failedFuture);

      BigQueryJdbcBulkInsertWriter writer = initializedWriter(streamName, delegate, client);
      writer.append(ProtoRows.getDefaultInstance(), 0L);
      writer.cancel();
      // First recorded append error wins over subsequent cancel() in both append() and cleanup().
      RuntimeException appendErr =
          assertThrows(
              RuntimeException.class, () -> writer.append(ProtoRows.getDefaultInstance(), 1L));
      assertSame(apiEx, appendErr.getCause());
      RuntimeException cleanupErr =
          assertThrows(RuntimeException.class, () -> writer.cleanup(client));
      assertSame(appendErr, cleanupErr);
      verify(client, never()).finalizeWriteStream(anyString());
      assertTrue(
          messages.stream()
              .anyMatch(m -> m.contains(streamName) && m.contains("INVALID_ARGUMENT")));
      assertTrue(messages.stream().noneMatch(m -> m.contains("SECRET_ROW_VALUE_123")));

      // onSuccess with AppendRowsResponse.hasError() records error without logging raw message.
      messages.clear();
      StreamWriter respDelegate = mock(StreamWriter.class, withSettings().withoutAnnotations());
      SettableApiFuture<AppendRowsResponse> respErrFuture = SettableApiFuture.create();
      respErrFuture.set(
          AppendRowsResponse.newBuilder()
              .setError(
                  Status.newBuilder()
                      .setCode(io.grpc.Status.Code.INVALID_ARGUMENT.value())
                      .setMessage("SECRET_RESP_456")
                      .build())
              .build());
      when(respDelegate.append(any(ProtoRows.class), anyLong())).thenReturn(respErrFuture);
      BigQueryJdbcBulkInsertWriter respWriter = initializedWriter(streamName, respDelegate, client);
      respWriter.append(ProtoRows.getDefaultInstance(), 0L);
      assertThrows(RuntimeException.class, () -> respWriter.cleanup(client));
      assertTrue(messages.stream().noneMatch(m -> m.contains("SECRET_RESP_456")));

      // A throwing log handler must not prevent recording the append failure before deregistering.
      StreamWriter handlerFailDelegate =
          mock(StreamWriter.class, withSettings().withoutAnnotations());
      SettableApiFuture<AppendRowsResponse> handlerFailFuture = SettableApiFuture.create();
      IllegalStateException root = new IllegalStateException("append boom");
      handlerFailFuture.setException(root);
      when(handlerFailDelegate.append(any(ProtoRows.class), anyLong()))
          .thenReturn(handlerFailFuture);
      BigQueryJdbcBulkInsertWriter handlerFailWriter =
          initializedWriter(streamName, handlerFailDelegate, client);
      throwOnPublish.set(true);
      try {
        try {
          handlerFailWriter.append(ProtoRows.getDefaultInstance(), 0L);
        } catch (RuntimeException expectedFromHandler) {
          // directExecutor may propagate or swallow the handler's exception.
        }
      } finally {
        throwOnPublish.set(false);
      }
      RuntimeException recorded =
          assertThrows(RuntimeException.class, () -> handlerFailWriter.cleanup(client));
      assertSame(root, recorded.getCause());

      // Healthy cleanup propagates closeWriter() failure and re-checks canceled before finalize.
      StreamWriter closeFailDelegate =
          mock(StreamWriter.class, withSettings().withoutAnnotations());
      RuntimeException closeFail = new RuntimeException("healthy close fail");
      doThrow(closeFail).when(closeFailDelegate).close();
      BigQueryJdbcBulkInsertWriter closeFailWriter =
          initializedWriter(streamName, closeFailDelegate, client);
      assertSame(
          closeFail, assertThrows(RuntimeException.class, () -> closeFailWriter.cleanup(client)));
      closeFailWriter.closeQuietly(closeFail);
      verify(closeFailDelegate, times(1)).close();

      StreamWriter lateCancelDelegate =
          mock(StreamWriter.class, withSettings().withoutAnnotations());
      BigQueryJdbcBulkInsertWriter lateCancelWriter =
          initializedWriter(streamName, lateCancelDelegate, client);
      doAnswer(
              inv -> {
                lateCancelWriter.cancel();
                return null;
              })
          .when(lateCancelDelegate)
          .close();
      assertThrows(BigQueryJdbcException.class, () -> lateCancelWriter.cleanup(client));
      verify(client, never()).finalizeWriteStream(anyString());
    } finally {
      logger.removeHandler(handler);
      logger.setLevel(previousLevel);
    }
  }

  @Test
  public void testAppend_immediateSuccessDoesNotTerminatePhaserBeforePendingAppend()
      throws Exception {
    String streamName = "projects/p/datasets/ds/tables/t/streams/s-imm";
    BigQueryWriteClient client =
        mock(BigQueryWriteClient.class, withSettings().withoutAnnotations());
    StreamWriter delegate = mock(StreamWriter.class, withSettings().withoutAnnotations());
    SettableApiFuture<AppendRowsResponse> pending = SettableApiFuture.create();
    when(delegate.append(any(ProtoRows.class), anyLong()))
        .thenReturn(ApiFutures.immediateFuture(AppendRowsResponse.getDefaultInstance()))
        .thenReturn(pending);
    when(client.finalizeWriteStream(streamName))
        .thenReturn(FinalizeWriteStreamResponse.newBuilder().setRowCount(2L).build());

    BigQueryJdbcBulkInsertWriter writer = initializedWriter(streamName, delegate, client);
    writer.append(ProtoRows.getDefaultInstance(), 0L);
    writer.append(ProtoRows.getDefaultInstance(), 1L);

    ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      Future<Long> cleanupFuture = executor.submit(() -> writer.cleanup(client));
      assertThrows(TimeoutException.class, () -> cleanupFuture.get(150, TimeUnit.MILLISECONDS));
      verify(client, never()).finalizeWriteStream(anyString());
      pending.set(AppendRowsResponse.getDefaultInstance());
      assertEquals(2L, cleanupFuture.get(5, TimeUnit.SECONDS).longValue());
      verify(client, times(1)).finalizeWriteStream(streamName);
    } finally {
      pending.set(AppendRowsResponse.getDefaultInstance());
      executor.shutdownNow();
    }
  }
}

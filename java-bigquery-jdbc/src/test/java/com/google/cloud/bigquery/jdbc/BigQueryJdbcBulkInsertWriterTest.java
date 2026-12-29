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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.cloud.bigquery.jdbc.BigQueryJdbcBulkInsertWriter.StreamValidationResult;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteClient;
import com.google.cloud.bigquery.storage.v1.BigQueryWriteSettings;
import com.google.cloud.bigquery.storage.v1.CreateWriteStreamRequest;
import com.google.cloud.bigquery.storage.v1.JsonStreamWriter;
import com.google.cloud.bigquery.storage.v1.TableName;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.cloud.bigquery.storage.v1.WriteStream;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

public class BigQueryJdbcBulkInsertWriterTest {

  @Test
  public void testInitializePassesClientToJsonStreamWriter() throws Exception {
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
            .setTableSchema(TableSchema.newBuilder().build())
            .build();
    when(mockClient.createWriteStream(any(CreateWriteStreamRequest.class))).thenReturn(stream);

    TableName tableName = TableName.of("test-project", "test_dataset", "test_table");
    try (BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter()) {
      assertEquals(
          StreamValidationResult.COMPATIBLE,
          writer.initialize(
              tableName, mockClient, null, schema -> StreamValidationResult.COMPATIBLE));
      assertNotNull(writer.getStreamName());
      verify(mockClient).getSettings();
      assertFalse(writer.jsonStreamWriter.isUserClosed());

      writer.close();
      assertTrue(writer.jsonStreamWriter.isUserClosed());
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
    try (BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter()) {
      StreamValidationResult result =
          writer.initialize(
              tableName,
              mockClient,
              null,
              schema -> {
                seenSchema.set(schema);
                return StreamValidationResult.STRUCTURAL_MISMATCH;
              });
      assertEquals(StreamValidationResult.STRUCTURAL_MISMATCH, result);
      assertNull(seenSchema.get());
      assertNull(writer.jsonStreamWriter);
    }
    verify(mockClient, never()).getSettings();
  }

  @Test
  public void testClose_beforeInitializeIsNoOpAndClosesUnderlyingWriterOnce() {
    JsonStreamWriter mockStreamWriter =
        mock(JsonStreamWriter.class, withSettings().withoutAnnotations());
    when(mockStreamWriter.isUserClosed()).thenReturn(false, true);

    try (BigQueryJdbcBulkInsertWriter writer = new BigQueryJdbcBulkInsertWriter()) {
      writer.close();

      writer.jsonStreamWriter = mockStreamWriter;
      writer.close();
      writer.close();
    }
    verify(mockStreamWriter, times(1)).close();
  }
}

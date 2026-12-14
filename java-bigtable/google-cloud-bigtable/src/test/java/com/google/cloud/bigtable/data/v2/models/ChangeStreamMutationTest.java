/*
 * Copyright 2022 Google LLC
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
package com.google.cloud.bigtable.data.v2.models;

import static com.google.api.gax.util.TimeConversionUtils.toThreetenInstant;
import static com.google.common.truth.Truth.assertThat;

import com.google.bigtable.v2.MutateRowRequest;
import com.google.bigtable.v2.MutateRowsRequest;
import com.google.bigtable.v2.Mutation;
import com.google.cloud.bigtable.data.v2.internal.NameUtil;
import com.google.cloud.bigtable.data.v2.internal.RequestContext;
import com.google.common.primitives.Longs;
import com.google.protobuf.ByteString;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Instant;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ChangeStreamMutationTest {
  private static final String PROJECT_ID = "fake-project";
  private static final String INSTANCE_ID = "fake-instance";
  private static final String TABLE_ID = "fake-table";
  private static final String APP_PROFILE_ID = "fake-profile";
  private static final RequestContext REQUEST_CONTEXT =
      RequestContext.create(PROJECT_ID, INSTANCE_ID, APP_PROFILE_ID);
  private static final Instant FAKE_COMMIT_TIMESTAMP = Instant.ofEpochSecond(0, 1000L);
  private static final Instant FAKE_LOW_WATERMARK = Instant.ofEpochSecond(0, 2000L);
  private static final org.threeten.bp.Instant FAKE_COMMIT_TIMESTAMP_THREETEN =
      toThreetenInstant(FAKE_COMMIT_TIMESTAMP);
  private static final org.threeten.bp.Instant FAKE_LOW_WATERMARK_THREETEN =
      toThreetenInstant(FAKE_LOW_WATERMARK);

  @Test
  public void userInitiatedMutationTest() throws IOException, ClassNotFoundException {
    // Create a user initiated logical mutation.
    ChangeStreamMutation changeStreamMutation =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .setCell(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                1000,
                ByteString.copyFromUtf8("fake-value"))
            .deleteFamily("fake-family")
            .deleteCells(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                Range.TimestampRange.create(1000L, 2000L))
            .addToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("col1")),
                Value.rawTimestamp(1000),
                Value.intValue(1234))
            .mergeToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("col2")),
                Value.rawTimestamp(1000),
                Value.bytesValue(ByteString.copyFrom(Longs.toByteArray(1234L))))
            .setToken("fake-token")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK)
            .build();

    // Test the getters.
    assertThat(changeStreamMutation.getRowKey()).isEqualTo(ByteString.copyFromUtf8("key"));
    assertThat(changeStreamMutation.getType()).isEqualTo(ChangeStreamMutation.MutationType.USER);
    assertThat(changeStreamMutation.getSourceClusterId()).isEqualTo("fake-source-cluster-id");
    assertThat(changeStreamMutation.getCommitTime()).isEqualTo(FAKE_COMMIT_TIMESTAMP);
    assertThat(changeStreamMutation.getCommitTimestamp()).isEqualTo(FAKE_COMMIT_TIMESTAMP_THREETEN);
    assertThat(changeStreamMutation.getTieBreaker()).isEqualTo(0);
    assertThat(changeStreamMutation.getToken()).isEqualTo("fake-token");
    assertThat(changeStreamMutation.getEstimatedLowWatermarkTime()).isEqualTo(FAKE_LOW_WATERMARK);
    assertThat(changeStreamMutation.getEstimatedLowWatermark())
        .isEqualTo(FAKE_LOW_WATERMARK_THREETEN);

    // Test serialization.
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(bos);
    oos.writeObject(changeStreamMutation);
    oos.close();
    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
    ChangeStreamMutation actual = (ChangeStreamMutation) ois.readObject();
    assertThat(actual).isEqualTo(changeStreamMutation);
  }

  @Test
  public void gcMutationTest() throws IOException, ClassNotFoundException {
    // Create a GC mutation.
    ChangeStreamMutation changeStreamMutation =
        ChangeStreamMutation.createGcMutation(
                ByteString.copyFromUtf8("key"), FAKE_COMMIT_TIMESTAMP, 0)
            .setCell(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                1000,
                ByteString.copyFromUtf8("fake-value"))
            .deleteFamily("fake-family")
            .deleteCells(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                Range.TimestampRange.create(1000L, 2000L))
            .setToken("fake-token")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK)
            .build();

    // Test the getters.
    assertThat(changeStreamMutation.getRowKey()).isEqualTo(ByteString.copyFromUtf8("key"));
    assertThat(changeStreamMutation.getType())
        .isEqualTo(ChangeStreamMutation.MutationType.GARBAGE_COLLECTION);
    Assert.assertTrue(changeStreamMutation.getSourceClusterId().isEmpty());
    assertThat(changeStreamMutation.getCommitTime()).isEqualTo(FAKE_COMMIT_TIMESTAMP);
    assertThat(changeStreamMutation.getCommitTimestamp()).isEqualTo(FAKE_COMMIT_TIMESTAMP_THREETEN);
    assertThat(changeStreamMutation.getTieBreaker()).isEqualTo(0);
    assertThat(changeStreamMutation.getToken()).isEqualTo("fake-token");
    assertThat(changeStreamMutation.getEstimatedLowWatermarkTime()).isEqualTo(FAKE_LOW_WATERMARK);
    assertThat(changeStreamMutation.getEstimatedLowWatermark())
        .isEqualTo(FAKE_LOW_WATERMARK_THREETEN);

    // Test serialization.
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(bos);
    oos.writeObject(changeStreamMutation);
    oos.close();
    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
    ChangeStreamMutation actual = (ChangeStreamMutation) ois.readObject();
    assertThat(actual).isEqualTo(changeStreamMutation);
  }

  @Test
  public void toRowMutationTest() {
    ChangeStreamMutation changeStreamMutation =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .setCell(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                1000,
                ByteString.copyFromUtf8("fake-value"))
            .deleteFamily("fake-family")
            .deleteCells(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                Range.TimestampRange.create(1000L, 2000L))
            .addToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("qual1")),
                Value.rawTimestamp(1000),
                Value.intValue(1234))
            .mergeToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("qual2")),
                Value.rawTimestamp(1000),
                Value.bytesValue(ByteString.copyFrom(Longs.toByteArray(1234L))))
            .setToken("fake-token")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK)
            .build();

    // Convert it to a rowMutation and construct a MutateRowRequest.
    RowMutation rowMutation = changeStreamMutation.toRowMutation(TABLE_ID);
    MutateRowRequest mutateRowRequest = rowMutation.toProto(REQUEST_CONTEXT);
    String tableName =
        NameUtil.formatTableName(
            REQUEST_CONTEXT.getProjectId(), REQUEST_CONTEXT.getInstanceId(), TABLE_ID);
    assertThat(mutateRowRequest.getTableName()).isEqualTo(tableName);
    assertThat(mutateRowRequest.getMutationsList()).hasSize(5);
    assertThat(mutateRowRequest.getMutations(0).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value"));
    assertThat(mutateRowRequest.getMutations(1).getDeleteFromFamily().getFamilyName())
        .isEqualTo("fake-family");
    assertThat(mutateRowRequest.getMutations(2).getDeleteFromColumn().getFamilyName())
        .isEqualTo("fake-family");
    assertThat(mutateRowRequest.getMutations(2).getDeleteFromColumn().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier"));
    assertThat(mutateRowRequest.getMutations(3).getAddToCell())
        .isEqualTo(
            Mutation.AddToCell.newBuilder()
                .setFamilyName("agg-family")
                .setColumnQualifier(Value.rawValue(ByteString.copyFromUtf8("qual1")).toProto())
                .setTimestamp(Value.rawTimestamp(1000).toProto())
                .setInput(Value.intValue(1234).toProto())
                .build());
    assertThat(mutateRowRequest.getMutations(4).getMergeToCell())
        .isEqualTo(
            Mutation.MergeToCell.newBuilder()
                .setFamilyName("agg-family")
                .setColumnQualifier(Value.rawValue(ByteString.copyFromUtf8("qual2")).toProto())
                .setTimestamp(Value.rawTimestamp(1000).toProto())
                .setInput(Value.bytesValue(ByteString.copyFrom(Longs.toByteArray(1234L))).toProto())
                .build());
  }

  @Test
  public void toRowMutationWithoutTokenShouldFailTest() {
    ChangeStreamMutation.Builder builder =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .deleteFamily("fake-family")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK);
    Assert.assertThrows(IllegalStateException.class, builder::build);
  }

  @Test
  public void toRowMutationWithoutLowWatermarkShouldFailTest() {
    ChangeStreamMutation.Builder builder =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .deleteFamily("fake-family")
            .setToken("fake-token");
    Assert.assertThrows(IllegalStateException.class, builder::build);
  }

  @Test
  public void toRowMutationEntryTest() {
    ChangeStreamMutation changeStreamMutation =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .setCell(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                1000,
                ByteString.copyFromUtf8("fake-value"))
            .deleteFamily("fake-family")
            .deleteCells(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                Range.TimestampRange.create(1000L, 2000L))
            .addToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("qual1")),
                Value.rawTimestamp(1000),
                Value.intValue(1234))
            .mergeToCell(
                "agg-family",
                Value.rawValue(ByteString.copyFromUtf8("qual2")),
                Value.rawTimestamp(1000),
                Value.bytesValue(ByteString.copyFrom(Longs.toByteArray(1234L))))
            .setToken("fake-token")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK)
            .build();

    // Convert it to a rowMutationEntry and construct a MutateRowRequest.
    RowMutationEntry rowMutationEntry = changeStreamMutation.toRowMutationEntry();
    MutateRowsRequest.Entry mutateRowsRequestEntry = rowMutationEntry.toProto();
    assertThat(mutateRowsRequestEntry.getRowKey()).isEqualTo(ByteString.copyFromUtf8("key"));
    assertThat(mutateRowsRequestEntry.getMutationsList()).hasSize(5);
    assertThat(mutateRowsRequestEntry.getMutations(0).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value"));
    assertThat(mutateRowsRequestEntry.getMutations(1).getDeleteFromFamily().getFamilyName())
        .isEqualTo("fake-family");
    assertThat(mutateRowsRequestEntry.getMutations(2).getDeleteFromColumn().getFamilyName())
        .isEqualTo("fake-family");
    assertThat(mutateRowsRequestEntry.getMutations(2).getDeleteFromColumn().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier"));
    assertThat(mutateRowsRequestEntry.getMutations(3).getAddToCell())
        .isEqualTo(
            Mutation.AddToCell.newBuilder()
                .setFamilyName("agg-family")
                .setColumnQualifier(Value.rawValue(ByteString.copyFromUtf8("qual1")).toProto())
                .setTimestamp(Value.rawTimestamp(1000).toProto())
                .setInput(Value.intValue(1234).toProto())
                .build());
    assertThat(mutateRowsRequestEntry.getMutations(4).getMergeToCell())
        .isEqualTo(
            Mutation.MergeToCell.newBuilder()
                .setFamilyName("agg-family")
                .setColumnQualifier(Value.rawValue(ByteString.copyFromUtf8("qual2")).toProto())
                .setTimestamp(Value.rawTimestamp(1000).toProto())
                .setInput(Value.bytesValue(ByteString.copyFrom(Longs.toByteArray(1234L))).toProto())
                .build());
  }

  @Test
  public void toRowMutationEntryWithoutTokenShouldFailTest() {
    ChangeStreamMutation.Builder builder =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .deleteFamily("fake-family")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK);
    Assert.assertThrows(IllegalStateException.class, builder::build);
  }

  @Test
  public void toRowMutationEntryWithoutLowWatermarkShouldFailTest() {
    ChangeStreamMutation.Builder builder =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .deleteFamily("fake-family")
            .setToken("fake-token");
    Assert.assertThrows(IllegalStateException.class, builder::build);
  }

  @Test
  public void testWithLongValue() {
    ChangeStreamMutation changeStreamMutation =
        ChangeStreamMutation.createUserMutation(
                ByteString.copyFromUtf8("key"), "fake-source-cluster-id", FAKE_COMMIT_TIMESTAMP, 0)
            .setCell(
                "fake-family",
                ByteString.copyFromUtf8("fake-qualifier"),
                1000L,
                ByteString.copyFrom(Longs.toByteArray(1L)))
            .setToken("fake-token")
            .setEstimatedLowWatermarkTime(FAKE_LOW_WATERMARK)
            .build();

    RowMutation rowMutation = changeStreamMutation.toRowMutation(TABLE_ID);
    MutateRowRequest mutateRowRequest = rowMutation.toProto(REQUEST_CONTEXT);
    String tableName =
        NameUtil.formatTableName(
            REQUEST_CONTEXT.getProjectId(), REQUEST_CONTEXT.getInstanceId(), TABLE_ID);
    assertThat(mutateRowRequest.getTableName()).isEqualTo(tableName);
    assertThat(mutateRowRequest.getMutationsList()).hasSize(1);
    assertThat(mutateRowRequest.getMutations(0).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("\000\000\000\000\000\000\000\001"));
  }
}

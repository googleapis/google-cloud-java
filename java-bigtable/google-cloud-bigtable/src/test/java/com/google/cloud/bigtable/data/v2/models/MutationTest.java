/*
 * Copyright 2018 Google LLC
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

import static com.google.common.truth.Truth.assertThat;

import com.google.bigtable.v2.Mutation.AddToCell;
import com.google.bigtable.v2.Mutation.DeleteFromColumn;
import com.google.bigtable.v2.Mutation.DeleteFromFamily;
import com.google.bigtable.v2.Mutation.DeleteFromRow;
import com.google.bigtable.v2.Mutation.MergeToCell;
import com.google.bigtable.v2.Mutation.TimestampOrigin;
import com.google.cloud.bigtable.data.v2.models.Range.TimestampRange;
import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Longs;
import com.google.protobuf.ByteString;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class MutationTest {

  private Mutation mutation;

  @Before
  public void setUp() {
    mutation = Mutation.create();
  }

  @Test
  public void setCellTest() {
    Instant minInstant = Instant.now();
    long minTimestamp = minInstant.getEpochSecond() * 1_000_000L + minInstant.getNano() / 1_000;

    mutation
        .setCell(
            "fake-family",
            ByteString.copyFromUtf8("fake-qualifier"),
            1_000,
            ByteString.copyFromUtf8("fake-value"))
        .setCell(
            "fake-family",
            ByteString.copyFromUtf8("fake-qualifier"),
            ByteString.copyFromUtf8("fake-value"))
        .setCell("fake-family2", "fake-qualifier2", 1_000, "fake-value2")
        .setCell("fake-family2", "fake-qualifier2", "fake-value2");

    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    Instant maxInstant = Instant.now();
    long maxTimestamp = maxInstant.getEpochSecond() * 1_000_000L + maxInstant.getNano() / 1_000;
    com.google.common.collect.Range<Long> expectedTimestampRange =
        com.google.common.collect.Range.closed(minTimestamp, maxTimestamp);

    assertThat(actual).hasSize(4);

    assertThat(actual.get(0).getSetCell().getFamilyName()).isEqualTo("fake-family");
    assertThat(actual.get(0).getSetCell().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier"));
    assertThat(actual.get(0).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value"));
    assertThat(actual.get(0).getSetCell().getTimestampMicros()).isEqualTo(1_000);
    assertThat(actual.get(0).getTimestampOrigin()).isEqualTo(TimestampOrigin.USER_SPECIFIED);

    assertThat(actual.get(1).getSetCell().getFamilyName()).isEqualTo("fake-family");
    assertThat(actual.get(1).getSetCell().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier"));
    assertThat(actual.get(1).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value"));
    assertThat(actual.get(1).getSetCell().getTimestampMicros()).isIn(expectedTimestampRange);
    assertThat(actual.get(1).getTimestampOrigin()).isEqualTo(TimestampOrigin.CLIENT_AUTO_GENERATED);

    assertThat(actual.get(2).getSetCell().getFamilyName()).isEqualTo("fake-family2");
    assertThat(actual.get(2).getSetCell().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier2"));
    assertThat(actual.get(2).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value2"));
    assertThat(actual.get(2).getSetCell().getTimestampMicros()).isEqualTo(1_000);
    assertThat(actual.get(2).getTimestampOrigin()).isEqualTo(TimestampOrigin.USER_SPECIFIED);

    assertThat(actual.get(3).getSetCell().getFamilyName()).isEqualTo("fake-family2");
    assertThat(actual.get(3).getSetCell().getColumnQualifier())
        .isEqualTo(ByteString.copyFromUtf8("fake-qualifier2"));
    assertThat(actual.get(3).getSetCell().getValue())
        .isEqualTo(ByteString.copyFromUtf8("fake-value2"));
    assertThat(actual.get(3).getSetCell().getTimestampMicros()).isIn(expectedTimestampRange);
    assertThat(actual.get(3).getTimestampOrigin()).isEqualTo(TimestampOrigin.CLIENT_AUTO_GENERATED);

    assertThat(Mutation.fromProtoUnsafe(actual).getMutations()).isEqualTo(actual);
  }

  @Test
  public void setCellWithServerSideTimestamp() {
    Mutation mutation = Mutation.createUnsafe();
    mutation.setCell(
        "fake-family",
        ByteString.copyFromUtf8("fake-qualifier"),
        Mutation.SERVER_SIDE_TIMESTAMP,
        ByteString.copyFromUtf8("fake-value"));
    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();
    assertThat(actual.get(0).getSetCell().getTimestampMicros())
        .isEqualTo(Mutation.SERVER_SIDE_TIMESTAMP);
    assertThat(actual.get(0).getTimestampOrigin()).isEqualTo(TimestampOrigin.USER_SPECIFIED);
  }

  @Test
  public void deleteColumnTest() {
    mutation
        .deleteCells("fake-family", "fake-qualifier")
        .deleteCells("fake-family2", ByteString.copyFromUtf8("fake-qualifier2"))
        .deleteCells(
            "fake-family3",
            ByteString.copyFromUtf8("fake-qualifier3"),
            TimestampRange.create(1000L, 2000L));

    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    assertThat(actual)
        .containsExactly(
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromColumn(
                    DeleteFromColumn.newBuilder()
                        .setFamilyName("fake-family")
                        .setColumnQualifier(ByteString.copyFromUtf8("fake-qualifier")))
                .build(),
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromColumn(
                    DeleteFromColumn.newBuilder()
                        .setFamilyName("fake-family2")
                        .setColumnQualifier(ByteString.copyFromUtf8("fake-qualifier2")))
                .build(),
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromColumn(
                    DeleteFromColumn.newBuilder()
                        .setFamilyName("fake-family3")
                        .setColumnQualifier(ByteString.copyFromUtf8("fake-qualifier3"))
                        .setTimeRange(
                            com.google.bigtable.v2.TimestampRange.newBuilder()
                                .setStartTimestampMicros(1000)
                                .setEndTimestampMicros(2000)))
                .build());
  }

  @Test
  public void deleteFamilyTest() {
    mutation.deleteFamily("fake-family1").deleteFamily("fake-family2");

    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    assertThat(actual)
        .containsExactly(
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromFamily(DeleteFromFamily.newBuilder().setFamilyName("fake-family1"))
                .build(),
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromFamily(DeleteFromFamily.newBuilder().setFamilyName("fake-family2"))
                .build());
  }

  @Test
  public void deleteRowTest() {
    mutation.deleteRow();
    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    assertThat(actual)
        .containsExactly(
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromRow(DeleteFromRow.getDefaultInstance())
                .build());
  }

  @Test
  public void addToCellTest() {
    mutation.addToCell("cf1", "q", 10000, 1234);
    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    com.google.bigtable.v2.Mutation.Builder builder = com.google.bigtable.v2.Mutation.newBuilder();
    AddToCell.Builder addToCellBuilder = builder.getAddToCellBuilder();
    addToCellBuilder.setFamilyName("cf1");
    addToCellBuilder.getColumnQualifierBuilder().setRawValue(ByteString.copyFromUtf8("q"));
    addToCellBuilder.getTimestampBuilder().setRawTimestampMicros(10000);
    addToCellBuilder.getInputBuilder().setIntValue(1234);

    assertThat(actual).containsExactly(builder.build());
  }

  @Test
  public void mergeToCellTest() {
    mutation.mergeToCell("cf1", "q", 10000, ByteString.copyFrom(Longs.toByteArray(1234L)));
    List<com.google.bigtable.v2.Mutation> actual = mutation.getMutations();

    com.google.bigtable.v2.Mutation.Builder builder = com.google.bigtable.v2.Mutation.newBuilder();
    MergeToCell.Builder mergeToCellBuilder = builder.getMergeToCellBuilder();
    mergeToCellBuilder.setFamilyName("cf1");
    mergeToCellBuilder.getColumnQualifierBuilder().setRawValue(ByteString.copyFromUtf8("q"));
    mergeToCellBuilder.getTimestampBuilder().setRawTimestampMicros(10000);
    mergeToCellBuilder
        .getInputBuilder()
        .setBytesValue(ByteString.copyFrom(Longs.toByteArray(1234L)));

    assertThat(actual).containsExactly(builder.build());
  }

  @Test
  public void serializationTest() throws IOException, ClassNotFoundException {
    Mutation expected = Mutation.create().setCell("cf", "q", "val");

    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(bos);
    oos.writeObject(expected);
    oos.close();

    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));

    Mutation actual = (Mutation) ois.readObject();
    assertThat(actual.getMutations()).isEqualTo(expected.getMutations());
  }

  @Test
  public void tooManyMutationsTest() {
    Mutation mutation = Mutation.create();

    for (int i = 0; i < Mutation.MAX_MUTATIONS; i++) {
      mutation.setCell("f", "", "");
    }

    Exception actualError = null;

    try {
      mutation.setCell("f", "", "");
    } catch (Exception e) {
      actualError = e;
    }

    assertThat(actualError).isInstanceOf(IllegalStateException.class);
  }

  @Test
  public void tooLargeRequest() {
    Mutation mutation = Mutation.create();

    Exception actualError = null;

    try {
      mutation.setCell(
          "f", ByteString.copyFromUtf8(""), ByteString.copyFrom(new byte[Mutation.MAX_BYTE_SIZE]));
    } catch (Exception e) {
      actualError = e;
    }

    assertThat(actualError).isInstanceOf(IllegalStateException.class);
  }

  @Test
  public void tooManyMutationsCountsWrappedProtosTest() {
    Mutation mutation =
        Mutation.fromProtoUnsafe(
            ImmutableList.of(
                com.google.bigtable.v2.Mutation.newBuilder()
                    .setDeleteFromRow(com.google.bigtable.v2.Mutation.DeleteFromRow.newBuilder())
                    .build()));

    for (int i = 0; i < Mutation.MAX_MUTATIONS - 1; i++) {
      mutation.setCell("f", "", "");
    }

    Exception actualError = null;
    try {
      mutation.setCell("f", "", "");
    } catch (Exception e) {
      actualError = e;
    }

    assertThat(actualError).isInstanceOf(IllegalStateException.class);
    assertThat(mutation.getMutations()).hasSize(Mutation.MAX_MUTATIONS);
  }

  @Test
  public void tooLargeRequestCountsWrappedProtosTest() {
    Mutation mutation =
        Mutation.fromProtoUnsafe(
            ImmutableList.of(
                com.google.bigtable.v2.Mutation.newBuilder()
                    .setSetCell(
                        com.google.bigtable.v2.Mutation.SetCell.newBuilder()
                            .setFamilyName("f")
                            .setValue(ByteString.copyFrom(new byte[Mutation.MAX_BYTE_SIZE / 2])))
                    .build(),
                com.google.bigtable.v2.Mutation.newBuilder()
                    .setSetCell(
                        com.google.bigtable.v2.Mutation.SetCell.newBuilder()
                            .setFamilyName("f")
                            .setValue(ByteString.copyFrom(new byte[Mutation.MAX_BYTE_SIZE / 2])))
                    .build()));

    Exception actualError = null;
    try {
      mutation.setCell("f", "", "");
    } catch (Exception e) {
      actualError = e;
    }

    assertThat(actualError).isInstanceOf(IllegalStateException.class);
  }

  @Test
  public void fromProtoUnsafeTraversesTheIterableOnceTest() {
    Iterable<com.google.bigtable.v2.Mutation> oneShot =
        oneShot(
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromRow(com.google.bigtable.v2.Mutation.DeleteFromRow.newBuilder())
                .build(),
            com.google.bigtable.v2.Mutation.newBuilder()
                .setDeleteFromRow(com.google.bigtable.v2.Mutation.DeleteFromRow.newBuilder())
                .build());

    Mutation mutation = Mutation.fromProtoUnsafe(oneShot);

    assertThat(mutation.getMutations()).hasSize(2);

    for (int i = 0; i < Mutation.MAX_MUTATIONS - 2; i++) {
      mutation.setCell("f", "", "");
    }

    Exception actualError = null;
    try {
      mutation.setCell("f", "", "");
    } catch (Exception e) {
      actualError = e;
    }

    assertThat(actualError).isInstanceOf(IllegalStateException.class);
  }

  /** An Iterable that refuses a second traversal. */
  private static Iterable<com.google.bigtable.v2.Mutation> oneShot(
      com.google.bigtable.v2.Mutation... protos) {
    List<com.google.bigtable.v2.Mutation> source = ImmutableList.copyOf(protos);
    return new Iterable<com.google.bigtable.v2.Mutation>() {
      private boolean consumed;

      @Override
      public Iterator<com.google.bigtable.v2.Mutation> iterator() {
        if (consumed) {
          throw new IllegalStateException("Iterable traversed more than once");
        }
        consumed = true;
        return source.iterator();
      }
    };
  }

  @Test
  public void testWithLongValue() {
    Mutation mutation =
        Mutation.create()
            .setCell("fake-family", "fake-qualifier", 100_000L)
            .setCell("fake-family", ByteString.copyFromUtf8("test-qualifier"), 100_000L)
            .setCell("fake-family", "fake-qualifier", 30_000L, 20000L);

    List<com.google.bigtable.v2.Mutation> mutations = mutation.getMutations();

    assertThat(mutations.size()).isEqualTo(3);
    com.google.bigtable.v2.Mutation actualMutation = mutations.get(0);

    assertThat(actualMutation.getSetCell().getValue())
        .isEqualTo(ByteString.copyFrom(Longs.toByteArray(100_000L)));
    assertThat(mutations.get(0).getTimestampOrigin())
        .isEqualTo(TimestampOrigin.CLIENT_AUTO_GENERATED);
    assertThat(mutations.get(1).getTimestampOrigin())
        .isEqualTo(TimestampOrigin.CLIENT_AUTO_GENERATED);

    assertThat(mutations.get(2).getSetCell())
        .isEqualTo(
            com.google.bigtable.v2.Mutation.SetCell.newBuilder()
                .setFamilyName("fake-family")
                .setColumnQualifier(ByteString.copyFromUtf8("fake-qualifier"))
                .setTimestampMicros(30_000L)
                .setValue(ByteString.copyFrom(Longs.toByteArray(20_000L)))
                .build());
    assertThat(mutations.get(2).getTimestampOrigin()).isEqualTo(TimestampOrigin.USER_SPECIFIED);
  }

  @Test
  public void fromProtoTest() {
    mutation
        .setCell(
            "fake-family",
            ByteString.copyFromUtf8("fake-qualifier"),
            1_000,
            ByteString.copyFromUtf8("fake-value"))
        .deleteCells("fake-family", ByteString.copyFromUtf8("fake-qualifier"))
        .deleteFamily("fake-family2")
        .addToCell("agg-family", "qual1", 1000, 1234)
        .mergeToCell("agg-family", "qual2", 1000, ByteString.copyFrom(Longs.toByteArray(1234L)));

    List<com.google.bigtable.v2.Mutation> protoMutation = mutation.getMutations();

    assertThat(Mutation.fromProto(protoMutation).getMutations()).isEqualTo(protoMutation);
  }
}

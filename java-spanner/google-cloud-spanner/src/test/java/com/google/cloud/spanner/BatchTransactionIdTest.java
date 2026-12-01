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

import static com.google.common.testing.SerializableTester.reserializeAndAssert;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import com.google.cloud.Timestamp;
import com.google.common.testing.EqualsTester;
import com.google.protobuf.ByteString;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/** Unit tests for {@link com.google.cloud.spanner.BatchTransactionId}. */
@RunWith(JUnit4.class)
public class BatchTransactionIdTest {

  @Test
  public void equalAndHashCode() {
    new EqualsTester()
        .addEqualityGroup(
            new BatchTransactionId(
                "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MIN_VALUE),
            new BatchTransactionId(
                "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MIN_VALUE))
        .addEqualityGroup(
            new BatchTransactionId(
                "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MAX_VALUE),
            new BatchTransactionId(
                "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MAX_VALUE))
        .testEquals();
  }

  @Test
  public void serialization() {
    reserializeAndAssert(
        new BatchTransactionId(
            "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MIN_VALUE));
    reserializeAndAssert(
        new BatchTransactionId(
            "testSession", ByteString.copyFromUtf8("testTxn"), Timestamp.MIN_VALUE));
  }

  @Test
  public void internalApiCreateAndGetters() {
    ByteString txnId = ByteString.copyFromUtf8("txn-123");
    Timestamp timestamp = Timestamp.ofTimeSecondsAndNanos(1700000000L, 123456789);
    BatchTransactionId created =
        BatchTransactionId.create(
            "projects/p/instances/i/databases/d/sessions/s", txnId, timestamp);

    assertEquals("projects/p/instances/i/databases/d/sessions/s", created.getSessionId());
    assertEquals(txnId, created.getTransactionId());
    assertEquals(timestamp, created.getTimestamp());
    assertEquals(
        new BatchTransactionId("projects/p/instances/i/databases/d/sessions/s", txnId, timestamp),
        created);

    NullPointerException nullSessionEx =
        assertThrows(
            NullPointerException.class, () -> BatchTransactionId.create(null, txnId, timestamp));
    assertNull(nullSessionEx.getMessage());
    NullPointerException nullTxnIdEx =
        assertThrows(
            NullPointerException.class,
            () -> BatchTransactionId.create("session", null, timestamp));
    assertNull(nullTxnIdEx.getMessage());
    NullPointerException nullTimestampEx =
        assertThrows(
            NullPointerException.class, () -> BatchTransactionId.create("session", txnId, null));
    assertNull(nullTimestampEx.getMessage());
  }
}

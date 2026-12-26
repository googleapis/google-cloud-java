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

package com.google.cloud.firestore;

import static com.google.cloud.firestore.LocalFirestoreHelper.DATABASE_NAME;
import static com.google.cloud.firestore.LocalFirestoreHelper.IMMEDIATE_RETRY_SETTINGS;
import static com.google.cloud.firestore.LocalFirestoreHelper.SINGLE_FIELD_MAP;
import static com.google.cloud.firestore.LocalFirestoreHelper.SINGLE_FIELD_PROTO;
import static com.google.cloud.firestore.LocalFirestoreHelper.UPDATED_FIELD_MAP;
import static com.google.cloud.firestore.LocalFirestoreHelper.UPDATED_FIELD_PROTO;
import static com.google.cloud.firestore.LocalFirestoreHelper.map;
import static com.google.cloud.firestore.LocalFirestoreHelper.string;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import com.google.api.gax.grpc.GrpcStatusCode;
import com.google.api.gax.rpc.BidiStreamObserver;
import com.google.api.gax.rpc.BidiStreamingCallable;
import com.google.api.gax.rpc.ClientStream;
import com.google.api.gax.rpc.InternalException;
import com.google.cloud.firestore.Query.Direction;
import com.google.cloud.firestore.WatchTest.SnapshotDocument.ChangeType;
import com.google.cloud.firestore.spi.v1.FirestoreRpc;
import com.google.firestore.v1.Document;
import com.google.firestore.v1.DocumentChange;
import com.google.firestore.v1.DocumentDelete;
import com.google.firestore.v1.DocumentRemove;
import com.google.firestore.v1.ExistenceFilter;
import com.google.firestore.v1.ListenRequest;
import com.google.firestore.v1.ListenResponse;
import com.google.firestore.v1.TargetChange;
import com.google.firestore.v1.TargetChange.TargetChangeType;
import com.google.firestore.v1.Value;
import com.google.protobuf.ByteString;
import com.google.protobuf.Timestamp;
import com.google.rpc.Status;
import io.grpc.Status.Code;
import io.grpc.StatusException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

@RunWith(MockitoJUnitRunner.class)
public class WatchTest {

  @Rule public Timeout timeout = new Timeout(1, TimeUnit.SECONDS);

  /** The Target ID used by the Java Firestore SDK. */
  private static final int TARGET_ID = 0x1;

  /** The resume token used by this test harness. */
  private static final ByteString RESUME_TOKEN = ByteString.copyFromUtf8("token");

  /** A counter of all document sent. Used to generate a unique update time. */
  private static int documentCount;

  @Spy private final FirestoreRpc firestoreRpc = Mockito.mock(FirestoreRpc.class);

  @Spy
  private final FirestoreImpl firestoreMock =
      new FirestoreImpl(
          FirestoreOptions.newBuilder()
              .setProjectId("test-project")
              .setRetrySettings(IMMEDIATE_RETRY_SETTINGS)
              .build(),
          firestoreRpc);

  @Captor
  private ArgumentCaptor<BidiStreamObserver<ListenRequest, ListenResponse>> streamObserverCapture;

  /** Executor that executes delayed tasks without delay. */
  private final ScheduledExecutorService immediateExecutor =
      new ScheduledThreadPoolExecutor(1) {
        @Override
        @Nonnull
        public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
          return super.schedule(command, 0, TimeUnit.MILLISECONDS);
        }
      };

  private final BlockingQueue<ListenRequest> requests = new LinkedBlockingDeque<>();
  private final BlockingQueue<FirestoreException> exceptions = new LinkedBlockingDeque<>();
  private final BlockingQueue<DocumentSnapshot> documentSnapshots = new LinkedBlockingDeque<>();
  private final BlockingQueue<QuerySnapshot> querySnapshots = new LinkedBlockingDeque<>();
  private final Semaphore closes = new Semaphore(0);
  private QuerySnapshot lastSnapshot = null;

  private ListenerRegistration listenerRegistration;

  /** Holder class for the expected state of a document in a snapshot. */
  static class SnapshotDocument {
    enum ChangeType {
      UNCHANGED,
      ADDED,
      REMOVED,
      MODIFIED
    }

    ChangeType type;
    String name;
    Map<String, Object> data;

    SnapshotDocument(ChangeType type, String name, Map<String, Object> data) {
      this.type = type;
      this.name = name;
      this.data = data;
    }
  }

  @Before
  public void before() {
    requests.clear();
    documentSnapshots.clear();
    exceptions.clear();
    querySnapshots.clear();
    closes.drainPermits();
    lastSnapshot = null;

    lenient().doReturn(immediateExecutor).when(firestoreRpc).getExecutor();
    lenient()
        .doAnswer(newRequestObserver())
        .when(firestoreMock)
        .streamRequest(
            streamObserverCapture.capture(), ArgumentMatchers.<BidiStreamingCallable>any());
  }

  @After
  public void after() {
    Object[] emptyArray = new Object[0];
    assertArrayEquals(exceptions.toArray(), emptyArray);
    // TODO(b/460778179): Re-enable, this line is flaky
    // assertArrayEquals(requests.toArray(), emptyArray);
    assertArrayEquals(documentSnapshots.toArray(), emptyArray);
    assertArrayEquals(querySnapshots.toArray(), emptyArray);
    listenerRegistration.remove();
  }

  /** Initializes a document listener at 'coll/doc'. */
  private void addDocumentListener() {
    listenerRegistration =
        firestoreMock
            .document("coll/doc")
            .addSnapshotListener(
                (value, error) -> {
                  if (value != null) {
                    documentSnapshots.add(value);
                  } else {
                    exceptions.add(error);
                  }
                });
  }

  /** Initializes a collection listener at 'coll'. */
  private void addQueryListener() {
    listenerRegistration =
        firestoreMock
            .collection("coll")
            .addSnapshotListener(
                (value, error) -> {
                  if (value != null) {
                    querySnapshots.add(value);
                  } else {
                    exceptions.add(error);
                  }
                });
  }

  @Test
  public void documentWatchChange() throws InterruptedException {
    addDocumentListener();

    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());

    awaitDocumentSnapshot();

    send(doc("coll/doc", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitDocumentSnapshot("coll/doc", SINGLE_FIELD_MAP);

    send(doc("coll/doc", UPDATED_FIELD_PROTO));
    send(snapshot());

    awaitDocumentSnapshot("coll/doc", UPDATED_FIELD_MAP);

    send(docDelete("coll/doc"));
    send(snapshot());

    awaitDocumentSnapshot();
  }

  @Test
  public void documentWatchIgnoresNonMatchingDocument() throws InterruptedException {
    addDocumentListener();

    awaitAddTarget();
    send(addTarget());
    send(current());
    send(doc("coll/nondoc", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitDocumentSnapshot();
  }

  @Test
  public void documentWatchCombinesEventsForDocument() throws InterruptedException {
    addDocumentListener();

    awaitAddTarget();
    send(addTarget());
    send(current());
    send(doc("coll/doc", SINGLE_FIELD_PROTO));
    send(doc("coll/doc", UPDATED_FIELD_PROTO));
    send(snapshot());

    awaitDocumentSnapshot("coll/doc", UPDATED_FIELD_MAP);
  }

  @Test
  public void queryWatchRemoveTarget() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(removeTarget(null));

    awaitException(null);
  }

  @Test
  public void queryWatchRemoveTargetWithStatus() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(removeTarget(Code.ABORTED));

    awaitException(Code.ABORTED);
  }

  @Test
  public void queryWatchShutsDownStreamOnPermissionDenied() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(removeTarget(Code.PERMISSION_DENIED));
    awaitClose();

    awaitException(Code.PERMISSION_DENIED);
  }

  @Test
  public void queryWatchReopensOnUnexceptedStreamEnd() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();

    send(addTarget());
    send(current());
    send(snapshot());

    awaitQuerySnapshot();

    close();
    awaitClose();
    awaitAddTarget();

    send(addTarget());
    send(current());
    send(doc("coll/doc", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchDoesntSendRaiseSnapshotOnReset() throws InterruptedException {
    // This test is meant to reproduce https://github.com/googleapis/google-cloud-dotnet/issues/2542
    addQueryListener();

    awaitAddTarget();

    send(addTarget());
    send(current());
    send(snapshot());

    awaitQuerySnapshot();

    close();
    awaitClose();
    awaitAddTarget();

    send(addTarget());
    send(current());
    // This should not raise a snapshot, since nothing has changed since the last snapshot.
    send(snapshot());

    send(doc("coll/doc", SINGLE_FIELD_PROTO));
    send(snapshot());

    // Verify that we only receveived one snapshot.
    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchDoesntReopenInactiveStream() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();

    send(addTarget());
    send(current());
    send(snapshot());

    awaitQuerySnapshot();

    close();
    listenerRegistration.remove();
  }

  @Test
  public void queryWatchRetriesBasedOnErrorCode() throws InterruptedException {
    Map<Code, Boolean> expectRetry = new HashMap<>();
    expectRetry.put(Code.CANCELLED, true);
    expectRetry.put(Code.UNKNOWN, true);
    expectRetry.put(Code.INVALID_ARGUMENT, false);
    expectRetry.put(Code.DEADLINE_EXCEEDED, true);
    expectRetry.put(Code.NOT_FOUND, false);
    expectRetry.put(Code.ALREADY_EXISTS, false);
    expectRetry.put(Code.PERMISSION_DENIED, false);
    expectRetry.put(Code.RESOURCE_EXHAUSTED, true);
    expectRetry.put(Code.FAILED_PRECONDITION, false);
    expectRetry.put(Code.ABORTED, false);
    expectRetry.put(Code.OUT_OF_RANGE, false);
    expectRetry.put(Code.UNIMPLEMENTED, false);
    expectRetry.put(Code.INTERNAL, true);
    expectRetry.put(Code.UNAVAILABLE, true);
    expectRetry.put(Code.DATA_LOSS, false);
    expectRetry.put(Code.UNAUTHENTICATED, true);

    for (Entry<Code, Boolean> entry : expectRetry.entrySet()) {
      addQueryListener();
      awaitAddTarget();
      send(addTarget());
      send(current());
      destroy(entry.getKey());

      if (entry.getValue()) {
        awaitAddTarget();
        send(addTarget());
        send(current());
        send(snapshot());
        awaitQuerySnapshot();
        listenerRegistration.remove();
      } else {
        awaitException(null);
      }
    }
  }

  @Test
  public void queryWatchRetriesOnInternalException() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    destroy(new InternalException(null, GrpcStatusCode.of(Code.INTERNAL), true));
    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());
    awaitQuerySnapshot();
  }

  @Test
  public void queryWatchHandlesDocumentChange() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();

    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));

    send(doc("coll/doc1", UPDATED_FIELD_PROTO));
    send(doc("coll/doc3", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.MODIFIED, "coll/doc1", UPDATED_FIELD_MAP),
        new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc2", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc3", SINGLE_FIELD_MAP));

    send(docDelete("coll/doc1"));
    send(docRemove("coll/doc3"));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.REMOVED, "coll/doc1", null),
        new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc2", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.REMOVED, "coll/doc3", null));
  }

  @Test
  public void queryWatchWithImplicitOrderBy() throws InterruptedException {
    listenerRegistration =
        firestoreMock
            .collection("coll")
            .whereGreaterThan("foo", "bar")
            .addSnapshotListener((value, error) -> querySnapshots.add(value));

    ListenRequest listenRequest = requests.take();
    assertEquals(DATABASE_NAME, listenRequest.getDatabase());
    assertEquals(TARGET_ID, listenRequest.getAddTarget().getTargetId());

    // Verify the query includes the implicit order bys
    com.google.firestore.v1.StructuredQuery query =
        listenRequest.getAddTarget().getQuery().getStructuredQuery();

    assertEquals(2, query.getOrderByCount());
    assertEquals("foo", query.getOrderBy(0).getField().getFieldPath());
    assertEquals("__name__", query.getOrderBy(1).getField().getFieldPath());
  }

  @Test
  public void queryWatchReconnectsWithResumeToken() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();

    send(addTarget());
    send(current());
    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    // This update gets ignored.
    send(doc("coll/doc1", UPDATED_FIELD_PROTO));
    close();

    awaitResumeToken();
    send(addTarget());
    send(current());
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchSortsDocuments() throws InterruptedException {
    listenerRegistration =
        firestoreMock
            .collection("coll")
            .orderBy("foo")
            .orderBy("bar", Direction.DESCENDING)
            .addSnapshotListener((value, error) -> querySnapshots.add(value));

    ListenResponse[] documents =
        new ListenResponse[] {
          doc("coll/doc1", map("foo", string("a"), "bar", string("b"))),
          doc("coll/doc2", map("foo", string("a"), "bar", string("a"))),
          doc("coll/doc3", map("foo", string("b"), "bar", string("b"))),
          doc("coll/doc5", map("foo", string("b"), "bar", string("a"))),
          // doc4 sorts after doc5 because __name__ uses the last specified sort direction.
          doc("coll/doc4", map("foo", string("b"), "bar", string("a")))
        };

    awaitAddTarget();

    send(addTarget());
    send(current());

    // Send document in any order
    send(documents[4]);
    send(documents[3]);
    send(documents[2]);
    send(documents[0]);
    send(documents[1]);

    send(snapshot());

    QuerySnapshot querySnapshot = querySnapshots.take();
    verifyOrder(
        Arrays.asList("coll/doc1", "coll/doc2", "coll/doc3", "coll/doc5", "coll/doc4"),
        querySnapshot.getDocuments());
  }

  @Test
  public void queryWatchCombinesChangesForSameDocument() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(doc("coll/doc1", UPDATED_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", UPDATED_FIELD_MAP));

    send(doc("coll/doc1", UPDATED_FIELD_PROTO));
    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.MODIFIED, "coll/doc1", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesDeletingNonExistingDocument() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(docDelete("coll/doc2"));
    send(doc("coll/doc1", UPDATED_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.MODIFIED, "coll/doc1", UPDATED_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesDeletesAndAddInSingleSnapshot() throws InterruptedException {
    ListenResponse document = doc("coll/doc1", SINGLE_FIELD_PROTO);

    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());

    send(document);
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(docDelete("coll/doc1"));
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(document);

    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesAddAndDeleteInSingleSnapshot() throws InterruptedException {
    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());

    send(snapshot());

    awaitQuerySnapshot();

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(docDelete("coll/doc1"));

    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesReset() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(reset());

    send(current());
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.REMOVED, "coll/doc1", null),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesFilterMatch() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(filter(1));
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesFilterMismatch() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(filter(2));
    awaitClose();

    awaitAddTarget();
    send(doc("coll/doc2", SINGLE_FIELD_PROTO));
    send(current());
    send(snapshot());

    awaitQuerySnapshot(
        new SnapshotDocument(ChangeType.REMOVED, "coll/doc1", null),
        new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
  }

  @Test
  public void queryWatchHandlesTargetRemoval() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());

    send(doc("coll/doc1", SINGLE_FIELD_PROTO));
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    ListenResponse.Builder request = doc("coll/doc1", SINGLE_FIELD_PROTO).toBuilder();
    request.getDocumentChangeBuilder().clearTargetIds();
    request.getDocumentChangeBuilder().addRemovedTargetIds(TARGET_ID);

    send(request.build());
    send(snapshot());

    awaitQuerySnapshot(new SnapshotDocument(ChangeType.REMOVED, "coll/doc1", null));
  }

  @Test
  public void queryWatchHandlesIgnoresDifferentTarget() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());

    ListenResponse.Builder request = doc("coll/doc1", SINGLE_FIELD_PROTO).toBuilder();
    request.getDocumentChangeBuilder().clearTargetIds();
    request.getDocumentChangeBuilder().addTargetIds(0x2);

    send(request.build());
    send(snapshot());

    awaitQuerySnapshot();
  }

  @Test
  public void emptySnapshotEquals() throws InterruptedException {
    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());
    QuerySnapshot firstSnapshot = awaitQuerySnapshot();

    restartWatch();

    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());
    QuerySnapshot secondSnapshot = awaitQuerySnapshot();

    assertEquals(firstSnapshot, firstSnapshot);
    assertEquals(firstSnapshot, secondSnapshot);
  }

  @Test
  public void snapshotWithChangesEquals() throws InterruptedException {
    ListenResponse doc1 = doc("coll/doc1", SINGLE_FIELD_PROTO);
    ListenResponse doc2 = doc("coll/doc2", SINGLE_FIELD_PROTO);
    ListenResponse doc3 = doc("coll/doc3", SINGLE_FIELD_PROTO);

    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(doc1);
    send(current());
    send(snapshot());
    QuerySnapshot firstSnapshot =
        awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

    send(doc2);
    send(doc3);
    send(snapshot());
    QuerySnapshot secondSnapshot =
        awaitQuerySnapshot(
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.ADDED, "coll/doc3", SINGLE_FIELD_MAP));
    assertNotEquals(secondSnapshot, firstSnapshot);

    send(docDelete("coll/doc3"));
    send(snapshot());
    QuerySnapshot thirdSnapshot =
        awaitQuerySnapshot(
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc2", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.REMOVED, "coll/doc3", null));
    assertNotEquals(thirdSnapshot, firstSnapshot);
    assertNotEquals(thirdSnapshot, secondSnapshot);

    restartWatch();

    addQueryListener();
    awaitAddTarget();
    send(addTarget());
    send(doc2);
    send(current());
    send(snapshot());
    QuerySnapshot currentSnapshot =
        awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc2", SINGLE_FIELD_MAP));
    assertNotEquals(currentSnapshot, firstSnapshot);

    send(doc3);
    send(doc1);
    send(snapshot());
    currentSnapshot =
        awaitQuerySnapshot(
            new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc2", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.ADDED, "coll/doc3", SINGLE_FIELD_MAP));
    assertNotEquals(currentSnapshot, secondSnapshot);

    send(docDelete("coll/doc3"));
    send(snapshot());
    currentSnapshot =
        awaitQuerySnapshot(
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc1", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.UNCHANGED, "coll/doc2", SINGLE_FIELD_MAP),
            new SnapshotDocument(ChangeType.REMOVED, "coll/doc3", null));
    assertEquals(currentSnapshot, thirdSnapshot);
  }

  @Test
  public void doesNotReopenOnRetryableErrorWhenFirestoreClosed() throws Exception {
    doAnswer(
            invocationOnMock ->
                new ClientStream<ListenRequest>() {
                  @Override
                  public void send(ListenRequest listenRequest) {
                    requests.add(listenRequest);
                  }

                  @Override
                  public void closeSendWithError(Throwable throwable) {}

                  @Override
                  public void closeSend() {
                    closes.release();
                    throw new IllegalStateException("call is closed");
                  }

                  @Override
                  public boolean isSendReady() {
                    return true;
                  }
                })
        .when(firestoreMock)
        .streamRequest(
            streamObserverCapture.capture(), ArgumentMatchers.<BidiStreamingCallable>any());

    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());
    awaitQuerySnapshot();

    firestoreMock.shutdownNow();
    destroy(Code.UNAVAILABLE);

    awaitClose();
    awaitException(Code.UNAVAILABLE);
    immediateExecutor.schedule(() -> {}, 0, TimeUnit.MILLISECONDS).get();
    assertTrue(requests.isEmpty());
    verify(firestoreMock, times(1))
        .streamRequest(
            ArgumentMatchers.<BidiStreamObserver<ListenRequest, ListenResponse>>any(),
            ArgumentMatchers.<BidiStreamingCallable<ListenRequest, ListenResponse>>any());
  }

  @Test
  public void doesNotReopenOnCompleteWhenFirestoreClosed() throws Exception {
    addQueryListener();

    awaitAddTarget();
    send(addTarget());
    send(current());
    send(snapshot());
    awaitQuerySnapshot();

    firestoreMock.shutdownNow();
    close();

    awaitClose();
    awaitException(Code.UNKNOWN);
    immediateExecutor.schedule(() -> {}, 0, TimeUnit.MILLISECONDS).get();
    assertTrue(requests.isEmpty());
    verify(firestoreMock, times(1))
        .streamRequest(
            ArgumentMatchers.<BidiStreamObserver<ListenRequest, ListenResponse>>any(),
            ArgumentMatchers.<BidiStreamingCallable<ListenRequest, ListenResponse>>any());
  }

  @Test
  public void deliversErrorWhenScheduleRejectedOnInit() throws InterruptedException {
    ScheduledExecutorService shutdownExecutor = Executors.newSingleThreadScheduledExecutor();
    shutdownExecutor.shutdownNow();
    doReturn(shutdownExecutor).when(firestoreRpc).getExecutor();

    addQueryListener();

    FirestoreException exception = exceptions.take();
    assertEquals(Code.UNKNOWN, exception.getStatus().getCode());
    assertNotNull(exception.getCause());
    assertTrue(exception.getCause().getCause() instanceof RejectedExecutionException);
  }

  @Test
  public void deliversErrorInlineOutsideWatchLockWhenCallbackExecutorRejects()
      throws InterruptedException {
    Executor rejectingExecutor =
        command -> {
          throw new RejectedExecutionException("callback executor shut down");
        };
    Thread testThread = Thread.currentThread();
    AtomicReference<Thread> callbackThread = new AtomicReference<>();
    AtomicBoolean removeCompletedWithoutDeadlock = new AtomicBoolean(false);
    AtomicReference<Throwable> callbackFailure = new AtomicReference<>();

    listenerRegistration =
        firestoreMock
            .collection("coll")
            .addSnapshotListener(
                rejectingExecutor,
                (value, error) -> {
                  if (error != null) {
                    callbackThread.set(Thread.currentThread());
                    exceptions.add(error);
                    try {
                      listenerRegistration.remove();
                      immediateExecutor.submit(() -> {}).get(500, TimeUnit.MILLISECONDS);
                      removeCompletedWithoutDeadlock.set(true);
                    } catch (Throwable t) {
                      callbackFailure.set(t);
                    }
                  } else {
                    querySnapshots.add(value);
                  }
                });

    awaitAddTarget();
    destroy(Code.PERMISSION_DENIED);

    awaitClose();
    awaitException(Code.PERMISSION_DENIED);
    assertNull(callbackFailure.get());
    assertEquals(testThread, callbackThread.get());
    assertTrue(removeCompletedWithoutDeadlock.get());
  }

  @Test
  public void removeDoesNotThrowWhenStreamNullOrExecutorRejected() throws InterruptedException {
    // Part 1: Calling remove() after closeStream (when stream == null) executes closeAction
    // without throwing NullPointerException.
    addQueryListener();
    awaitAddTarget();
    destroy(Code.PERMISSION_DENIED);
    awaitClose();
    awaitException(Code.PERMISSION_DENIED);

    ScheduledExecutorService directExecutor = Mockito.mock(ScheduledExecutorService.class);
    doAnswer(
            invocation -> {
              Runnable action = invocation.getArgument(0);
              action.run();
              return null;
            })
        .when(directExecutor)
        .execute(any(Runnable.class));
    doReturn(directExecutor).when(firestoreRpc).getExecutor();

    listenerRegistration.remove();
    verify(directExecutor, times(1)).execute(any(Runnable.class));
    assertFalse(closes.tryAcquire());

    // Part 2: Calling remove() when executor rejects execute() falls back inline and closes the
    // active stream without throwing RejectedExecutionException.
    doReturn(immediateExecutor).when(firestoreRpc).getExecutor();
    addQueryListener();
    awaitAddTarget();

    ScheduledExecutorService shutdownExecutor = Executors.newSingleThreadScheduledExecutor();
    shutdownExecutor.shutdownNow();
    doReturn(shutdownExecutor).when(firestoreRpc).getExecutor();

    listenerRegistration.remove();
    assertTrue(closes.tryAcquire());

    // Calling remove() again when stream is now null and executor rejects also does not throw.
    listenerRegistration.remove();
    assertFalse(closes.tryAcquire());
  }

  @Test
  public void doesNotSendRequestWhenStreamFailsSynchronouslyOnOpen() throws InterruptedException {
    doAnswer(
            invocationOnMock -> {
              BidiStreamObserver<ListenRequest, ListenResponse> observer =
                  invocationOnMock.getArgument(0);
              observer.onError(new StatusException(io.grpc.Status.PERMISSION_DENIED));
              return newRequestObserver().answer(invocationOnMock);
            })
        .when(firestoreMock)
        .streamRequest(
            streamObserverCapture.capture(), ArgumentMatchers.<BidiStreamingCallable>any());

    addQueryListener();

    awaitClose();
    awaitException(Code.PERMISSION_DENIED);
    assertTrue(requests.isEmpty());
  }

  @Test
  public void synchronousPermanentErrorOnOpenDeliversInlineWithoutHoldingWatchLock()
      throws Exception {
    RecordingClientStream deadStream = new RecordingClientStream();
    AtomicReference<BidiStreamObserver<ListenRequest, ListenResponse>> observerRef =
        new AtomicReference<>();
    doAnswer(
            invocationOnMock -> {
              BidiStreamObserver<ListenRequest, ListenResponse> observer =
                  invocationOnMock.getArgument(0);
              observerRef.set(observer);
              observer.onError(new StatusException(io.grpc.Status.PERMISSION_DENIED));
              return deadStream;
            })
        .when(firestoreMock)
        .streamRequest(
            streamObserverCapture.capture(), ArgumentMatchers.<BidiStreamingCallable>any());

    Executor rejectingExecutor =
        command -> {
          throw new RejectedExecutionException("callback executor shut down");
        };
    AtomicReference<ListenerRegistration> regRef = new AtomicReference<>();
    CountDownLatch registrationSet = new CountDownLatch(1);
    AtomicBoolean watchLockWasFree = new AtomicBoolean(false);
    AtomicReference<Throwable> callbackFailure = new AtomicReference<>();

    listenerRegistration =
        firestoreMock
            .collection("coll")
            .addSnapshotListener(
                rejectingExecutor,
                (value, error) -> {
                  if (error != null) {
                    try {
                      assertTrue(registrationSet.await(500, TimeUnit.MILLISECONDS));
                      CountDownLatch watchLockFree = new CountDownLatch(1);
                      Thread helper =
                          new Thread(
                              () -> {
                                observerRef.get().onComplete();
                                watchLockFree.countDown();
                              });
                      helper.start();
                      boolean lockFree = watchLockFree.await(500, TimeUnit.MILLISECONDS);
                      if (lockFree) {
                        helper.join(500);
                      }
                      watchLockWasFree.set(lockFree);
                      regRef.get().remove();
                    } catch (Throwable t) {
                      callbackFailure.set(t);
                    } finally {
                      exceptions.add(error);
                    }
                  } else {
                    querySnapshots.add(value);
                  }
                });
    regRef.set(listenerRegistration);
    registrationSet.countDown();

    awaitException(Code.PERMISSION_DENIED);
    immediateExecutor.submit(() -> {}).get(500, TimeUnit.MILLISECONDS);

    assertNull(callbackFailure.get());
    assertTrue(watchLockWasFree.get());
    assertEquals(1, deadStream.closeSendCount.get());
    assertEquals(0, deadStream.sendCount.get());
  }

  @Test
  public void synchronousRetryableErrorOnOpenRetriesAndSucceeds() throws InterruptedException {
    RecordingClientStream deadStream1 = new RecordingClientStream();
    AtomicInteger attempts = new AtomicInteger(0);
    doAnswer(
            invocationOnMock -> {
              if (attempts.incrementAndGet() == 1) {
                BidiStreamObserver<ListenRequest, ListenResponse> observer =
                    invocationOnMock.getArgument(0);
                observer.onError(new StatusException(io.grpc.Status.UNAVAILABLE));
                return deadStream1;
              }
              return newRequestObserver().answer(invocationOnMock);
            })
        .when(firestoreMock)
        .streamRequest(
            streamObserverCapture.capture(), ArgumentMatchers.<BidiStreamingCallable>any());

    addDocumentListener();

    awaitAddTarget();
    assertEquals(1, deadStream1.closeSendCount.get());
    assertEquals(0, deadStream1.sendCount.get());
    assertEquals(2, attempts.get());

    send(addTarget());
    send(current());
    send(snapshot());

    awaitDocumentSnapshot();
  }

  @Test
  public void removeCancelsPendingDelayedRetryFuture() throws InterruptedException {
    AtomicInteger scheduleCalls = new AtomicInteger(0);
    AtomicReference<ScheduledFuture<?>> retryFuture = new AtomicReference<>();
    CountDownLatch retryScheduled = new CountDownLatch(1);
    ScheduledThreadPoolExecutor testExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public void execute(Runnable command) {
            super.schedule(command, 0, TimeUnit.NANOSECONDS);
          }

          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (scheduleCalls.incrementAndGet() == 2) {
              ScheduledFuture<?> future = super.schedule(command, 60, TimeUnit.SECONDS);
              retryFuture.set(future);
              retryScheduled.countDown();
              return future;
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };
    doReturn(testExecutor).when(firestoreRpc).getExecutor();

    try {
      addDocumentListener();
      awaitAddTarget();

      destroy(Code.UNAVAILABLE);
      awaitClose();
      assertTrue(retryScheduled.await(500, TimeUnit.MILLISECONDS));

      ScheduledFuture<?> capturedFuture = retryFuture.get();
      assertNotNull(capturedFuture);
      assertFalse(capturedFuture.isCancelled());

      listenerRegistration.remove();

      CountDownLatch closeCompleted = new CountDownLatch(1);
      testExecutor.execute(closeCompleted::countDown);
      assertTrue(closeCompleted.await(500, TimeUnit.MILLISECONDS));

      assertTrue(capturedFuture.isCancelled());
    } finally {
      testExecutor.shutdownNow();
    }
  }

  @Test
  public void deliversErrorWhenFilterMismatchScheduleRejected() throws InterruptedException {
    AtomicInteger scheduleCalls = new AtomicInteger(0);
    ScheduledThreadPoolExecutor testExecutor =
        new ScheduledThreadPoolExecutor(1) {
          @Override
          public void execute(Runnable command) {
            super.schedule(command, 0, TimeUnit.NANOSECONDS);
          }

          @Override
          @Nonnull
          public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
            if (scheduleCalls.incrementAndGet() >= 2) {
              throw new RejectedExecutionException("executor shut down");
            }
            return super.schedule(command, 0, TimeUnit.MILLISECONDS);
          }
        };
    doReturn(testExecutor).when(firestoreRpc).getExecutor();

    try {
      addQueryListener();
      awaitAddTarget();
      send(addTarget());
      send(doc("coll/doc1", SINGLE_FIELD_PROTO));
      send(current());
      send(snapshot());

      awaitQuerySnapshot(new SnapshotDocument(ChangeType.ADDED, "coll/doc1", SINGLE_FIELD_MAP));

      send(filter(999));

      awaitClose();
      FirestoreException exception = exceptions.take();
      assertEquals(Code.UNKNOWN, exception.getStatus().getCode());
      assertNotNull(exception.getCause());
      assertTrue(exception.getCause().getCause() instanceof RejectedExecutionException);
    } finally {
      testExecutor.shutdownNow();
    }
  }

  private void restartWatch() {
    after();
    before();
  }

  private void awaitException(Code expectedCode) throws InterruptedException {
    FirestoreException exception = exceptions.take();

    if (expectedCode != null) {
      assertEquals(expectedCode, exception.getStatus().getCode());
    }
  }

  /** Awaits a DocumentSnapshot and validates its contents based on the provided document. */
  private void awaitDocumentSnapshot(String docPath, Map<String, Object> data)
      throws InterruptedException {
    DocumentSnapshot documentSnapshot = documentSnapshots.take();
    assertEquals(docPath, documentSnapshot.getReference().getPath());
    assertEquals(data, documentSnapshot.getData());
  }

  /** Awaits a QuerySnapshot and validates its contents based on the provided documents. */
  private QuerySnapshot awaitQuerySnapshot(SnapshotDocument... documents)
      throws InterruptedException {
    QuerySnapshot querySnapshot = querySnapshots.take();

    // List of documents to use a base to replay all changes. Verifies oldIndex and newIndex.
    List<QueryDocumentSnapshot> updatedDocuments = new ArrayList<>();

    if (lastSnapshot != null) {
      updatedDocuments.addAll(lastSnapshot.getDocuments());
    }

    // List of document names in the expected sorted order.
    List<String> expectedOrder = new ArrayList<>();

    Iterator<QueryDocumentSnapshot> snapshotIterator = querySnapshot.getDocuments().iterator();

    for (SnapshotDocument expected : documents) {
      if (expected.type != ChangeType.REMOVED) {
        DocumentSnapshot actual = snapshotIterator.next();
        assertEquals(expected.name, actual.getReference().getPath());
        assertEquals(expected.data, actual.getData());
        assertNotNull(actual.getReadTime());
        expectedOrder.add(expected.name);
      }

      boolean found = false;

      for (com.google.cloud.firestore.DocumentChange change : querySnapshot.getDocumentChanges()) {
        if (change.getDocument().getReference().getPath().equals(expected.name)) {
          if (change.getOldIndex() != -1) {
            updatedDocuments.remove(change.getOldIndex());
          }
          if (change.getNewIndex() != -1) {
            updatedDocuments.add(change.getNewIndex(), change.getDocument());
          }
          assertEquals(expected.type.name(), change.getType().name());
          found = true;
          break;
        }
      }

      if (!found) {
        assertEquals(ChangeType.UNCHANGED, expected.type);
      }
    }

    assertFalse(snapshotIterator.hasNext());

    lastSnapshot = querySnapshot;

    verifyOrder(expectedOrder, updatedDocuments);

    return querySnapshot;
  }

  private void verifyOrder(
      List<String> expectedOrder, List<QueryDocumentSnapshot> updatedDocuments) {
    assertEquals(expectedOrder.size(), updatedDocuments.size());

    for (int i = 0; i < expectedOrder.size(); ++i) {
      assertEquals(expectedOrder.get(i), updatedDocuments.get(i).getReference().getPath());
    }
  }

  private void awaitDocumentSnapshot() throws InterruptedException {
    DocumentSnapshot documentSnapshot = documentSnapshots.take();
    assertFalse(documentSnapshot.exists());
  }

  private void awaitClose() throws InterruptedException {
    closes.acquire();
  }

  private void awaitAddTarget() throws InterruptedException {
    ListenRequest listenRequest = requests.take();
    assertEquals(DATABASE_NAME, listenRequest.getDatabase());
    assertEquals(TARGET_ID, listenRequest.getAddTarget().getTargetId());
  }

  private void awaitResumeToken() throws InterruptedException {
    ListenRequest listenRequest = requests.take();
    assertEquals(DATABASE_NAME, listenRequest.getDatabase());
    assertEquals(TARGET_ID, listenRequest.getAddTarget().getTargetId());
    assertEquals(RESUME_TOKEN, listenRequest.getAddTarget().getResumeToken());
  }

  private ListenResponse removeTarget(@Nullable Code code) {
    TargetChange.Builder targetChange =
        TargetChange.newBuilder()
            .setTargetChangeType(TargetChangeType.REMOVE)
            .addTargetIds(TARGET_ID);

    if (code != null) {
      targetChange.setCause(Status.newBuilder().setCode(code.value()));
    }

    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setTargetChange(targetChange);
    return response.build();
  }

  private ListenResponse addTarget() {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setTargetChange(
        TargetChange.newBuilder()
            .setTargetChangeType(TargetChangeType.ADD)
            .addTargetIds(TARGET_ID));
    return response.build();
  }

  private ListenResponse current() {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setTargetChange(
        TargetChange.newBuilder()
            .setTargetChangeType(TargetChangeType.CURRENT)
            .addTargetIds(TARGET_ID));
    return response.build();
  }

  private ListenResponse reset() {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setTargetChange(
        TargetChange.newBuilder()
            .setTargetChangeType(TargetChangeType.RESET)
            .addTargetIds(TARGET_ID));
    return response.build();
  }

  private ListenResponse filter(int documentCount) {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setFilter(ExistenceFilter.newBuilder().setCount(documentCount).build());
    return response.build();
  }

  private ListenResponse snapshot() {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setTargetChange(
        TargetChange.newBuilder()
            .setTargetChangeType(TargetChangeType.NO_CHANGE)
            .setReadTime(Timestamp.getDefaultInstance())
            .setResumeToken(RESUME_TOKEN));
    return response.build();
  }

  private ListenResponse doc(String docPath, Map<String, Value> singleFieldProto) {
    DocumentChange.Builder documentChange = DocumentChange.newBuilder();
    documentChange.addTargetIds(TARGET_ID);
    documentChange.setDocument(
        Document.newBuilder()
            .setName(String.format("%s/documents/%s", DATABASE_NAME, docPath))
            .putAllFields(singleFieldProto)
            .setUpdateTime(updateTime()));

    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setDocumentChange(documentChange);

    return response.build();
  }

  private Timestamp updateTime() {
    return Timestamp.newBuilder().setSeconds(++documentCount).build();
  }

  private ListenResponse docDelete(String docPath) {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setDocumentDelete(
        DocumentDelete.newBuilder()
            .addRemovedTargetIds(TARGET_ID)
            .setDocument(String.format("%s/documents/%s", DATABASE_NAME, docPath)));

    return response.build();
  }

  private ListenResponse docRemove(String docPath) {
    ListenResponse.Builder response = ListenResponse.newBuilder();
    response.setDocumentRemove(
        DocumentRemove.newBuilder()
            .addRemovedTargetIds(TARGET_ID)
            .setDocument(String.format("%s/documents/%s", DATABASE_NAME, docPath)));

    return response.build();
  }

  private void send(ListenResponse response) {
    streamObserverCapture.getValue().onResponse(response);
  }

  private void destroy(Code code) {
    destroy(new StatusException(io.grpc.Status.fromCode(code)));
  }

  private void destroy(Exception e) {
    streamObserverCapture.getValue().onError(e);
  }

  private void close() {
    streamObserverCapture.getValue().onComplete();
  }

  /** Returns a new request observer that persists its input. */
  private Answer<ClientStream<ListenRequest>> newRequestObserver() {
    return invocationOnMock ->
        new ClientStream<ListenRequest>() {
          @Override
          public void send(ListenRequest listenRequest) {
            requests.add(listenRequest);
          }

          @Override
          public void closeSendWithError(Throwable throwable) {}

          @Override
          public void closeSend() {
            closes.release();
          }

          @Override
          public boolean isSendReady() {
            return true;
          }
        };
  }

  private static final class RecordingClientStream implements ClientStream<ListenRequest> {
    private final AtomicInteger sendCount = new AtomicInteger(0);
    private final AtomicInteger closeSendCount = new AtomicInteger(0);

    @Override
    public void send(ListenRequest request) {
      sendCount.incrementAndGet();
    }

    @Override
    public void closeSendWithError(Throwable t) {}

    @Override
    public void closeSend() {
      closeSendCount.incrementAndGet();
    }

    @Override
    public boolean isSendReady() {
      return true;
    }
  }
}

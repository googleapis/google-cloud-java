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

package com.google.cloud.firestore.it;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFutures;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.EventListener;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreException;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.WriteBatch;
import com.google.cloud.firestore.WriteResult;
import io.grpc.Status;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class BaseTestHelperTest {

  private static final class FakeITBase extends ITBaseTest {
    FakeITBase(Firestore firestore) {
      this.firestore = firestore;
    }
  }

  @Before
  public void setUp() {
    ITBaseTest.resetBackendPrimedForTest();
  }

  @After
  public void tearDown() {
    ITBaseTest.resetBackendPrimedForTest();
  }

  @Test
  public void primeBackend_retriesFailedTransactionAndCleansUpEachListener() throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    List<ListenerRegistration> registrations = new ArrayList<>();
    List<String> collectionIds = new ArrayList<>();
    AtomicInteger attemptCounter = new AtomicInteger(0);

    when(mockFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              collectionIds.add(invocation.getArgument(0));
              int attempt = attemptCounter.incrementAndGet();
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              registrations.add(mockReg);
              AtomicReference<EventListener<DocumentSnapshot>> listenerRef =
                  new AtomicReference<>();

              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.getFirestore()).thenReturn(mockFirestore);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        listenerRef.set(listener);
                        DocumentSnapshot initialSnapshot = mock(DocumentSnapshot.class);
                        when(initialSnapshot.get("value")).thenReturn(null);
                        listener.onEvent(initialSnapshot, null);
                        return mockReg;
                      });
              when(mockFirestore.runTransaction(any()))
                  .thenAnswer(
                      txInvocation -> {
                        if (attempt == 1) {
                          return ApiFutures.immediateFailedFuture(
                              new RuntimeException("transient transaction failure"));
                        }
                        DocumentSnapshot updatedSnapshot = mock(DocumentSnapshot.class);
                        when(updatedSnapshot.get("value")).thenReturn("done");
                        listenerRef.get().onEvent(updatedSnapshot, null);
                        return ApiFutures.immediateFuture(null);
                      });
              return mockCollection;
            });

    FakeITBase test = new FakeITBase(mockFirestore);
    test.primeBackend(5000L, 0L);

    assertThat(ITBaseTest.isBackendPrimedForTest()).isTrue();
    assertThat(collectionIds).hasSize(2);
    assertThat(collectionIds.get(0)).isNotEqualTo(collectionIds.get(1));
    assertThat(registrations).hasSize(2);
    verify(registrations.get(0)).remove();
    verify(registrations.get(1)).remove();

    // Subsequent call short-circuits without touching Firestore.
    Firestore secondFirestore = mock(Firestore.class);
    new FakeITBase(secondFirestore).primeBackend(5000L, 0L);
    verifyNoInteractions(secondFirestore);
  }

  @Test
  public void primeBackend_exhaustsRetriesOnTransactionFailure() {
    Firestore mockFirestore = mock(Firestore.class);
    List<ListenerRegistration> registrations = new ArrayList<>();

    when(mockFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              registrations.add(mockReg);
              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.getFirestore()).thenReturn(mockFirestore);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        DocumentSnapshot initialSnapshot = mock(DocumentSnapshot.class);
                        when(initialSnapshot.get("value")).thenReturn(null);
                        listener.onEvent(initialSnapshot, null);
                        return mockReg;
                      });
              when(mockFirestore.runTransaction(any()))
                  .thenReturn(
                      ApiFutures.immediateFailedFuture(new IllegalStateException("tx boom")));
              return mockCollection;
            });

    FakeITBase test = new FakeITBase(mockFirestore);
    ExecutionException thrown =
        assertThrows(ExecutionException.class, () -> test.primeBackend(5000L, 0L));
    assertThat(thrown.getCause()).hasMessageThat().isEqualTo("tx boom");

    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    assertThat(registrations).hasSize(3);
    for (ListenerRegistration registration : registrations) {
      verify(registration).remove();
    }
  }

  @Test
  public void primeBackend_exhaustsRetriesOnWatchTimeoutAndRemovesAllListeners() {
    Firestore mockFirestore = mock(Firestore.class);
    List<ListenerRegistration> registrations = new ArrayList<>();

    when(mockFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              registrations.add(mockReg);
              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.addSnapshotListener(any())).thenReturn(mockReg);
              return mockCollection;
            });

    FakeITBase test = new FakeITBase(mockFirestore);
    assertThrows(TimeoutException.class, () -> test.primeBackend(20L, 0L));

    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    assertThat(registrations).hasSize(3);
    for (ListenerRegistration registration : registrations) {
      verify(registration).remove();
    }
  }

  @Test
  public void primeBackend_exhaustsRetriesOnWatchUpdateTimeoutAfterTransaction() {
    Firestore mockFirestore = mock(Firestore.class);
    List<ListenerRegistration> registrations = new ArrayList<>();

    when(mockFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              registrations.add(mockReg);
              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.getFirestore()).thenReturn(mockFirestore);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        DocumentSnapshot initialSnapshot = mock(DocumentSnapshot.class);
                        when(initialSnapshot.get("value")).thenReturn(null);
                        listener.onEvent(initialSnapshot, null);
                        return mockReg;
                      });
              when(mockFirestore.runTransaction(any()))
                  .thenReturn(ApiFutures.immediateFuture(null));
              return mockCollection;
            });

    FakeITBase test = new FakeITBase(mockFirestore);
    assertThrows(TimeoutException.class, () -> test.primeBackend(20L, 0L));

    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    verify(mockFirestore, times(3)).runTransaction(any());
    assertThat(registrations).hasSize(3);
    for (ListenerRegistration registration : registrations) {
      verify(registration).remove();
    }
  }

  @Test
  public void primeBackend_retriesSnapshotListenerErrorsBeforeAndAfterInitialization()
      throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    List<ListenerRegistration> registrations = new ArrayList<>();
    AtomicInteger attemptCounter = new AtomicInteger(0);

    when(mockFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              int attempt = attemptCounter.incrementAndGet();
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              registrations.add(mockReg);
              AtomicReference<EventListener<DocumentSnapshot>> listenerRef =
                  new AtomicReference<>();

              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.getFirestore()).thenReturn(mockFirestore);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        listenerRef.set(listener);
                        if (attempt == 1) {
                          listener.onEvent(
                              null,
                              FirestoreException.forServerRejection(
                                  Status.UNAVAILABLE, "transient init watch error"));
                        } else {
                          DocumentSnapshot initialSnapshot = mock(DocumentSnapshot.class);
                          when(initialSnapshot.get("value")).thenReturn(null);
                          listener.onEvent(initialSnapshot, null);
                        }
                        return mockReg;
                      });
              when(mockFirestore.runTransaction(any()))
                  .thenAnswer(
                      txInvocation -> {
                        if (attempt == 2) {
                          listenerRef
                              .get()
                              .onEvent(
                                  null,
                                  FirestoreException.forServerRejection(
                                      Status.UNAVAILABLE, "transient update watch error"));
                        } else {
                          DocumentSnapshot updatedSnapshot = mock(DocumentSnapshot.class);
                          when(updatedSnapshot.get("value")).thenReturn("done");
                          listenerRef.get().onEvent(updatedSnapshot, null);
                        }
                        return ApiFutures.immediateFuture(null);
                      });
              return mockCollection;
            });

    FakeITBase test = new FakeITBase(mockFirestore);
    test.primeBackend(5000L, 0L);

    assertThat(ITBaseTest.isBackendPrimedForTest()).isTrue();
    verify(mockFirestore, times(2)).runTransaction(any());
    assertThat(registrations).hasSize(3);
    for (ListenerRegistration registration : registrations) {
      verify(registration).remove();
    }
  }

  @Test
  public void primeBackend_exhaustsRetriesOnSnapshotListenerErrorsBeforeAndAfterInitialization() {
    // Exhaustion on error before watchInitialized completes.
    Firestore preInitFirestore = mock(Firestore.class);
    List<ListenerRegistration> preInitRegistrations = new ArrayList<>();
    when(preInitFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              preInitRegistrations.add(mockReg);
              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        listener.onEvent(
                            null,
                            FirestoreException.forServerRejection(
                                Status.UNAVAILABLE, "init watch error"));
                        return mockReg;
                      });
              return mockCollection;
            });

    ExecutionException preInitThrown =
        assertThrows(
            ExecutionException.class,
            () -> new FakeITBase(preInitFirestore).primeBackend(5000L, 0L));
    assertThat(preInitThrown.getCause()).isInstanceOf(FirestoreException.class);
    assertThat(preInitThrown.getCause()).hasMessageThat().isEqualTo("init watch error");
    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    verify(preInitFirestore, never()).runTransaction(any());
    assertThat(preInitRegistrations).hasSize(3);
    for (ListenerRegistration registration : preInitRegistrations) {
      verify(registration).remove();
    }

    // Exhaustion on error after watchInitialized completes.
    Firestore postInitFirestore = mock(Firestore.class);
    List<ListenerRegistration> postInitRegistrations = new ArrayList<>();
    when(postInitFirestore.collection(anyString()))
        .thenAnswer(
            invocation -> {
              CollectionReference mockCollection = mock(CollectionReference.class);
              DocumentReference mockDoc = mock(DocumentReference.class);
              ListenerRegistration mockReg = mock(ListenerRegistration.class);
              postInitRegistrations.add(mockReg);
              AtomicReference<EventListener<DocumentSnapshot>> listenerRef =
                  new AtomicReference<>();
              when(mockCollection.document()).thenReturn(mockDoc);
              when(mockDoc.getFirestore()).thenReturn(postInitFirestore);
              when(mockDoc.addSnapshotListener(any()))
                  .thenAnswer(
                      listenerInvocation -> {
                        EventListener<DocumentSnapshot> listener =
                            listenerInvocation.getArgument(0);
                        listenerRef.set(listener);
                        DocumentSnapshot initialSnapshot = mock(DocumentSnapshot.class);
                        when(initialSnapshot.get("value")).thenReturn(null);
                        listener.onEvent(initialSnapshot, null);
                        return mockReg;
                      });
              when(postInitFirestore.runTransaction(any()))
                  .thenAnswer(
                      txInvocation -> {
                        listenerRef
                            .get()
                            .onEvent(
                                null,
                                FirestoreException.forServerRejection(
                                    Status.UNAVAILABLE, "update watch error"));
                        return ApiFutures.immediateFuture(null);
                      });
              return mockCollection;
            });

    ExecutionException postInitThrown =
        assertThrows(
            ExecutionException.class,
            () -> new FakeITBase(postInitFirestore).primeBackend(5000L, 0L));
    assertThat(postInitThrown.getCause()).isInstanceOf(FirestoreException.class);
    assertThat(postInitThrown.getCause()).hasMessageThat().isEqualTo("update watch error");
    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    verify(postInitFirestore, times(3)).runTransaction(any());
    assertThat(postInitRegistrations).hasSize(3);
    for (ListenerRegistration registration : postInitRegistrations) {
      verify(registration).remove();
    }
  }

  @Test
  public void primeBackend_doesNotRetryOnInterruptedExceptionAndClearsInterruptFlag() {
    Firestore mockFirestore = mock(Firestore.class);
    ListenerRegistration mockReg = mock(ListenerRegistration.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    DocumentReference mockDoc = mock(DocumentReference.class);
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);
    when(mockCollection.document()).thenReturn(mockDoc);
    when(mockDoc.addSnapshotListener(any())).thenReturn(mockReg);

    FakeITBase test = new FakeITBase(mockFirestore);
    Thread.currentThread().interrupt();
    assertThrows(InterruptedException.class, () -> test.primeBackend(5000L, 0L));

    assertThat(Thread.currentThread().isInterrupted()).isFalse();
    assertThat(ITBaseTest.isBackendPrimedForTest()).isFalse();
    verify(mockFirestore, times(1)).collection(anyString());
    verify(mockReg, times(1)).remove();
  }

  @Test
  public void createCollectionWithDocs_emptyMapSkipsBatchCommit() throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);

    FakeITBase test = new FakeITBase(mockFirestore);
    CollectionReference result = test.createCollectionWithDocs(Collections.emptyMap());

    assertThat(result).isSameInstanceAs(mockCollection);
    verify(mockFirestore, never()).batch();
  }

  @Test
  public void createCollectionWithDocs_singleBatchWritesDistinctDocsAndValues() throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    WriteBatch mockBatch = mock(WriteBatch.class);
    DocumentReference docAlpha = mock(DocumentReference.class);
    DocumentReference docBeta = mock(DocumentReference.class);
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);
    when(mockFirestore.batch()).thenReturn(mockBatch);
    when(mockCollection.document("alpha")).thenReturn(docAlpha);
    when(mockCollection.document("beta")).thenReturn(docBeta);
    when(mockBatch.commit())
        .thenReturn(ApiFutures.immediateFuture(Collections.<WriteResult>emptyList()));

    Map<String, Object> alphaData = Collections.singletonMap("title", "Alpha Book");
    Map<String, Object> betaData = Collections.singletonMap("title", "Beta Book");
    Map<String, Map<String, Object>> docs = new LinkedHashMap<>();
    docs.put("alpha", alphaData);
    docs.put("beta", betaData);

    FakeITBase test = new FakeITBase(mockFirestore);
    CollectionReference result = test.createCollectionWithDocs(docs);

    assertThat(result).isSameInstanceAs(mockCollection);
    verify(mockFirestore, times(1)).batch();
    verify(mockBatch).set(docAlpha, alphaData);
    verify(mockBatch).set(docBeta, betaData);
    verify(mockBatch, times(1)).commit();
  }

  @Test
  public void createCollectionWithDocs_exactBatchLimitCommitsOnce() throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    WriteBatch mockBatch = mock(WriteBatch.class);
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);
    when(mockFirestore.batch()).thenReturn(mockBatch);
    when(mockCollection.document(anyString())).thenAnswer(inv -> mock(DocumentReference.class));
    when(mockBatch.commit())
        .thenReturn(ApiFutures.immediateFuture(Collections.<WriteResult>emptyList()));

    Map<String, Map<String, Object>> docs = new LinkedHashMap<>();
    for (int i = 0; i < 500; i++) {
      docs.put("doc-" + i, Collections.singletonMap("index", i));
    }

    FakeITBase test = new FakeITBase(mockFirestore);
    test.createCollectionWithDocs(docs);

    verify(mockFirestore, times(1)).batch();
    verify(mockBatch, times(500)).set(any(DocumentReference.class), anyMap());
    verify(mockBatch, times(1)).commit();
  }

  @Test
  public void createCollectionWithDocs_exceedsBatchLimitChunksIntoMultipleBatches()
      throws Exception {
    Firestore mockFirestore = mock(Firestore.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    List<WriteBatch> createdBatches = new ArrayList<>();
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);
    when(mockCollection.document(anyString())).thenAnswer(inv -> mock(DocumentReference.class));
    when(mockFirestore.batch())
        .thenAnswer(
            inv -> {
              WriteBatch batch = mock(WriteBatch.class);
              when(batch.commit())
                  .thenReturn(ApiFutures.immediateFuture(Collections.<WriteResult>emptyList()));
              createdBatches.add(batch);
              return batch;
            });

    Map<String, Map<String, Object>> docs = new LinkedHashMap<>();
    for (int i = 0; i < 1002; i++) {
      docs.put("doc-" + i, Collections.singletonMap("value", "item-" + i));
    }

    FakeITBase test = new FakeITBase(mockFirestore);
    test.createCollectionWithDocs(docs);

    assertThat(createdBatches).hasSize(3);
    verify(createdBatches.get(0), times(500)).set(any(DocumentReference.class), anyMap());
    verify(createdBatches.get(0), times(1)).commit();
    verify(createdBatches.get(1), times(500)).set(any(DocumentReference.class), anyMap());
    verify(createdBatches.get(1), times(1)).commit();
    verify(createdBatches.get(2), times(2)).set(any(DocumentReference.class), anyMap());
    verify(createdBatches.get(2), times(1)).commit();
  }

  @Test
  public void createCollectionWithDocs_propagatesFailedChunkCommitWithoutStartingNextChunk() {
    Firestore mockFirestore = mock(Firestore.class);
    CollectionReference mockCollection = mock(CollectionReference.class);
    WriteBatch firstBatch = mock(WriteBatch.class);
    when(mockFirestore.collection(anyString())).thenReturn(mockCollection);
    when(mockCollection.document(anyString())).thenAnswer(inv -> mock(DocumentReference.class));
    when(mockFirestore.batch()).thenReturn(firstBatch);
    when(firstBatch.commit())
        .thenReturn(ApiFutures.immediateFailedFuture(new IllegalStateException("chunk 1 failed")));

    Map<String, Map<String, Object>> docs = new LinkedHashMap<>();
    for (int i = 0; i < 501; i++) {
      docs.put("doc-" + i, Collections.singletonMap("value", "item-" + i));
    }

    FakeITBase test = new FakeITBase(mockFirestore);
    ExecutionException thrown =
        assertThrows(ExecutionException.class, () -> test.createCollectionWithDocs(docs));

    assertThat(thrown.getCause()).hasMessageThat().isEqualTo("chunk 1 failed");
    verify(mockFirestore, times(1)).batch();
    verify(firstBatch, times(500)).set(any(DocumentReference.class), anyMap());
    verify(firstBatch, times(1)).commit();
  }
}

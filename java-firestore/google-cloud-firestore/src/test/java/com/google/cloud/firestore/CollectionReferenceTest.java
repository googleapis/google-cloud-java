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

import static com.google.cloud.firestore.LocalFirestoreHelper.executionOptionsWithTags;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.doReturn;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.firestore.spi.v1.FirestoreRpc;
import com.google.cloud.firestore.v1.FirestoreClient.ListDocumentsPagedResponse;
import com.google.firestore.v1.CommitRequest;
import com.google.firestore.v1.CommitResponse;
import com.google.firestore.v1.ListDocumentsRequest;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CollectionReferenceTest {

  @Spy
  private final FirestoreImpl firestoreMock =
      new FirestoreImpl(
          FirestoreOptions.newBuilder().setProjectId("test-project").build(),
          Mockito.mock(FirestoreRpc.class));

  @Captor private ArgumentCaptor<CommitRequest> argCaptor;

  private CollectionReference collectionReference;

  @Before
  public void before() {
    collectionReference = firestoreMock.collection("coll");
  }

  public boolean matchesIgnoresName(CommitRequest o) {
    CommitRequest.Builder actual = o.toBuilder();
    actual.getWritesBuilder(0).getUpdateBuilder().clearName().build();
    CommitRequest.Builder expected = LocalFirestoreHelper.SINGLE_CREATE_COMMIT_REQUEST.toBuilder();
    expected.getWritesBuilder(0).getUpdateBuilder().clearName().build();
    return actual.build().equals(expected.build());
  }

  @Test
  public void getDocument() {
    DocumentReference documentReference = collectionReference.document("doc");
    assertEquals("doc", documentReference.getId());
    documentReference = collectionReference.document();
    assertEquals(20, documentReference.getId().length());

    try {
      collectionReference.document("");
      fail();
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().endsWith("'path' must be a non-empty String"));
    }
  }

  @Test
  public void getParent() {
    DocumentReference documentReference = collectionReference.getParent();
    assertNull(documentReference);
    CollectionReference subcollection = collectionReference.document("doc").collection("subcoll");
    assertEquals("subcoll", subcollection.getId());
    assertEquals("coll/doc/subcoll", subcollection.getPath());
    documentReference = subcollection.getParent();
    assertEquals("doc", documentReference.getId());
  }

  @Test
  public void addDocument() throws Exception {
    doReturn(LocalFirestoreHelper.SINGLE_WRITE_COMMIT_RESPONSE)
        .when(firestoreMock)
        .sendRequest(
            argCaptor.capture(),
            ArgumentMatchers.<UnaryCallable<CommitRequest, CommitResponse>>any());

    ApiFuture<DocumentReference> future =
        collectionReference.add(LocalFirestoreHelper.SINGLE_FIELD_MAP);
    DocumentReference documentReference = future.get();
    assertEquals(20, documentReference.getId().length());

    future = collectionReference.add(LocalFirestoreHelper.SINGLE_FIELD_OBJECT);
    documentReference = future.get();
    assertEquals(20, documentReference.getId().length());

    assertTrue(matchesIgnoresName(argCaptor.getValue()));
  }

  @Test
  public void listDocumentsSendsClientLevelRequestTags() {
    doReturn(
            firestoreMock.getOptions().toBuilder()
                .setRequestTags(Collections.singletonList("client-tag"))
                .build())
        .when(firestoreMock)
        .getOptions();
    ArgumentCaptor<ListDocumentsRequest> requestCapture =
        ArgumentCaptor.forClass(ListDocumentsRequest.class);
    doReturn(ApiFutures.immediateFuture(Mockito.mock(ListDocumentsPagedResponse.class)))
        .when(firestoreMock)
        .sendRequest(
            requestCapture.capture(),
            ArgumentMatchers
                .<UnaryCallable<ListDocumentsRequest, ListDocumentsPagedResponse>>any());

    collectionReference.listDocuments();

    assertEquals(
        Collections.singletonList("client-tag"),
        requestCapture.getValue().getRequestOptions().getRequestTagsList());
  }

  @Test
  public void addDocumentWithExecutionOptions() throws Exception {
    doReturn(LocalFirestoreHelper.SINGLE_WRITE_COMMIT_RESPONSE)
        .when(firestoreMock)
        .sendRequest(
            argCaptor.capture(),
            ArgumentMatchers.<UnaryCallable<CommitRequest, CommitResponse>>any());

    collectionReference
        .add(LocalFirestoreHelper.SINGLE_FIELD_MAP, executionOptionsWithTags("add-tag"))
        .get();

    assertEquals(
        Collections.singletonList("add-tag"),
        argCaptor.getValue().getRequestOptions().getRequestTagsList());
  }

  @Test
  public void listDocumentsWithExecutionOptions() {
    ArgumentCaptor<ListDocumentsRequest> requestCapture =
        ArgumentCaptor.forClass(ListDocumentsRequest.class);
    doReturn(ApiFutures.immediateFuture(Mockito.mock(ListDocumentsPagedResponse.class)))
        .when(firestoreMock)
        .sendRequest(
            requestCapture.capture(),
            ArgumentMatchers
                .<UnaryCallable<ListDocumentsRequest, ListDocumentsPagedResponse>>any());

    collectionReference.listDocuments(executionOptionsWithTags("list-tag"));

    assertEquals(
        Collections.singletonList("list-tag"),
        requestCapture.getValue().getRequestOptions().getRequestTagsList());
  }
}

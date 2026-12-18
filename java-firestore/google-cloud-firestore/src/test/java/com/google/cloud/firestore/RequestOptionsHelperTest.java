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

package com.google.cloud.firestore;

import static com.google.common.truth.Truth.assertThat;

import com.google.cloud.firestore.models.RequestOptions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class RequestOptionsHelperTest {

  private static final FirestoreOptions OPTIONS_WITHOUT_TAGS =
      FirestoreOptions.newBuilder().setProjectId("test-project").build();

  private static final FirestoreOptions OPTIONS_WITH_TAGS =
      FirestoreOptions.newBuilder()
          .setProjectId("test-project")
          .setRequestTags(Arrays.asList("client-tag1", "client-tag2"))
          .build();

  private static final FirestoreExecutionOptions EXECUTION_OPTIONS_WITH_TAGS =
      FirestoreExecutionOptions.newBuilder()
          .setRequestOptions(
              RequestOptions.newBuilder()
                  .addRequestTag("req-tag1")
                  .addRequestTag("req-tag2")
                  .build())
          .build();

  @Test
  public void noOptionsReturnsDefaultInstance() {
    assertThat(RequestOptionsHelper.createRequestOptions(null, null))
        .isEqualTo(com.google.firestore.v1.RequestOptions.getDefaultInstance());
    assertThat(RequestOptionsHelper.createRequestOptions(OPTIONS_WITHOUT_TAGS, null))
        .isEqualTo(com.google.firestore.v1.RequestOptions.getDefaultInstance());
    assertThat(
            RequestOptionsHelper.createRequestOptions(
                OPTIONS_WITHOUT_TAGS, FirestoreExecutionOptions.getDefaultInstance()))
        .isEqualTo(com.google.firestore.v1.RequestOptions.getDefaultInstance());
  }

  @Test
  public void clientTagsOnly() {
    com.google.firestore.v1.RequestOptions requestOptions =
        RequestOptionsHelper.createRequestOptions(OPTIONS_WITH_TAGS, null);

    assertThat(requestOptions.getRequestTagsList())
        .containsExactly("client-tag1", "client-tag2")
        .inOrder();
  }

  @Test
  public void requestTagsOnly() {
    com.google.firestore.v1.RequestOptions requestOptions =
        RequestOptionsHelper.createRequestOptions(
            OPTIONS_WITHOUT_TAGS, EXECUTION_OPTIONS_WITH_TAGS);

    assertThat(requestOptions.getRequestTagsList())
        .containsExactly("req-tag1", "req-tag2")
        .inOrder();
  }

  @Test
  public void requestTagsComeBeforeClientTags() {
    com.google.firestore.v1.RequestOptions requestOptions =
        RequestOptionsHelper.createRequestOptions(OPTIONS_WITH_TAGS, EXECUTION_OPTIONS_WITH_TAGS);

    assertThat(requestOptions.getRequestTagsList())
        .containsExactly("req-tag1", "req-tag2", "client-tag1", "client-tag2")
        .inOrder();
  }

  @Test
  public void setRequestOptionsPassesMergedOptionsToSetter() {
    List<com.google.firestore.v1.RequestOptions> captured = new ArrayList<>();

    RequestOptionsHelper.setRequestOptions(
        OPTIONS_WITH_TAGS, EXECUTION_OPTIONS_WITH_TAGS, captured::add);

    assertThat(captured).hasSize(1);
    assertThat(captured.get(0).getRequestTagsList())
        .containsExactly("req-tag1", "req-tag2", "client-tag1", "client-tag2")
        .inOrder();
  }

  @Test
  public void setRequestOptionsDoesNotCallSetterWithoutTags() {
    List<com.google.firestore.v1.RequestOptions> captured = new ArrayList<>();

    RequestOptionsHelper.setRequestOptions(null, null, captured::add);
    RequestOptionsHelper.setRequestOptions(
        OPTIONS_WITHOUT_TAGS, FirestoreExecutionOptions.getDefaultInstance(), captured::add);

    assertThat(captured).isEmpty();
  }
}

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
import static org.junit.Assert.assertThrows;

import com.google.cloud.firestore.models.RequestOptions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class FirestoreExecutionOptionsTest {

  private static final RequestOptions REQUEST_OPTIONS =
      RequestOptions.newBuilder().addRequestTag("tag1").build();

  @Test
  public void defaultInstanceHasDefaultRequestOptions() {
    FirestoreExecutionOptions options = FirestoreExecutionOptions.getDefaultInstance();

    assertThat(options.getRequestOptions()).isEqualTo(RequestOptions.getDefaultInstance());
    assertThat(FirestoreExecutionOptions.newBuilder().build()).isEqualTo(options);
  }

  @Test
  public void setRequestOptions() {
    FirestoreExecutionOptions options =
        FirestoreExecutionOptions.newBuilder().setRequestOptions(REQUEST_OPTIONS).build();

    assertThat(options.getRequestOptions()).isEqualTo(REQUEST_OPTIONS);
  }

  @Test
  public void setRequestOptionsRejectsNull() {
    assertThrows(
        NullPointerException.class,
        () -> FirestoreExecutionOptions.newBuilder().setRequestOptions(null));
  }

  @Test
  public void toBuilderKeepsRequestOptions() {
    FirestoreExecutionOptions options =
        FirestoreExecutionOptions.newBuilder().setRequestOptions(REQUEST_OPTIONS).build();

    assertThat(options.toBuilder().build()).isEqualTo(options);
  }

  @Test
  public void equalsAndHashCode() {
    FirestoreExecutionOptions options1 =
        FirestoreExecutionOptions.newBuilder().setRequestOptions(REQUEST_OPTIONS).build();
    FirestoreExecutionOptions options2 =
        FirestoreExecutionOptions.newBuilder()
            .setRequestOptions(RequestOptions.newBuilder().addRequestTag("tag1").build())
            .build();

    assertThat(options1).isEqualTo(options2);
    assertThat(options1.hashCode()).isEqualTo(options2.hashCode());
    assertThat(options1).isNotEqualTo(FirestoreExecutionOptions.getDefaultInstance());
  }

  @Test
  public void toStringContainsRequestTags() {
    FirestoreExecutionOptions options =
        FirestoreExecutionOptions.newBuilder().setRequestOptions(REQUEST_OPTIONS).build();

    assertThat(options.toString()).contains("tag1");
  }
}

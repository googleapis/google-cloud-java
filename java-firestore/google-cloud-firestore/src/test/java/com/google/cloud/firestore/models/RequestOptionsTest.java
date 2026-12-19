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

package com.google.cloud.firestore.models;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class RequestOptionsTest {

  @Test
  public void defaultInstanceHasNoTags() {
    RequestOptions options = RequestOptions.getDefaultInstance();

    assertThat(options.getRequestTags()).isEmpty();
    assertThat(options.toPb())
        .isEqualTo(com.google.firestore.v1.RequestOptions.getDefaultInstance());
    assertThat(RequestOptions.newBuilder().build()).isEqualTo(options);
  }

  @Test
  public void setRequestTags() {
    RequestOptions options =
        RequestOptions.newBuilder().setRequestTags(Arrays.asList("tag1", "tag2")).build();

    assertThat(options.getRequestTags()).containsExactly("tag1", "tag2").inOrder();
    assertThat(options.toPb().getRequestTagsList()).containsExactly("tag1", "tag2").inOrder();
  }

  @Test
  public void setRequestTagsReplacesExistingTags() {
    RequestOptions options =
        RequestOptions.newBuilder()
            .addRequestTag("tag1")
            .setRequestTags(Arrays.asList("tag2", "tag3"))
            .build();

    assertThat(options.getRequestTags()).containsExactly("tag2", "tag3").inOrder();
  }

  @Test
  public void addRequestTag() {
    RequestOptions options =
        RequestOptions.newBuilder().addRequestTag("tag1").addRequestTag("tag2").build();

    assertThat(options.getRequestTags()).containsExactly("tag1", "tag2").inOrder();
  }

  @Test
  public void requestTagsAreCopied() {
    List<String> tags = new ArrayList<>(Arrays.asList("tag1"));
    RequestOptions options = RequestOptions.newBuilder().setRequestTags(tags).build();

    tags.add("tag2");

    assertThat(options.getRequestTags()).containsExactly("tag1");
  }

  @Test
  public void toBuilderKeepsExistingTags() {
    RequestOptions options = RequestOptions.newBuilder().addRequestTag("tag1").build();

    RequestOptions updated = options.toBuilder().addRequestTag("tag2").build();

    assertThat(updated.getRequestTags()).containsExactly("tag1", "tag2").inOrder();
    assertThat(options.getRequestTags()).containsExactly("tag1");
  }

  @Test
  public void nullTagsAreRejected() {
    assertThrows(
        NullPointerException.class, () -> RequestOptions.newBuilder().setRequestTags(null));
    assertThrows(NullPointerException.class, () -> RequestOptions.newBuilder().addRequestTag(null));
    assertThrows(
        NullPointerException.class,
        () -> RequestOptions.newBuilder().setRequestTags(Arrays.asList("tag1", null)));
  }

  @Test
  public void setRequestTagsWithNullElementKeepsExistingTags() {
    RequestOptions.Builder builder = RequestOptions.newBuilder().addRequestTag("existing-tag");

    assertThrows(
        NullPointerException.class, () -> builder.setRequestTags(Arrays.asList("tag1", null)));

    assertThat(builder.build().getRequestTags()).containsExactly("existing-tag");
  }

  @Test
  public void equalsAndHashCode() {
    RequestOptions options1 =
        RequestOptions.newBuilder().addRequestTag("tag1").addRequestTag("tag2").build();
    RequestOptions options2 =
        RequestOptions.newBuilder().setRequestTags(Arrays.asList("tag1", "tag2")).build();
    RequestOptions options3 = RequestOptions.newBuilder().addRequestTag("tag3").build();

    assertThat(options1).isEqualTo(options2);
    assertThat(options1.hashCode()).isEqualTo(options2.hashCode());
    assertThat(options1).isNotEqualTo(options3);
  }

  @Test
  public void toStringContainsTags() {
    RequestOptions options = RequestOptions.newBuilder().addRequestTag("tag1").build();

    assertThat(options.toString()).contains("tag1");
  }
}

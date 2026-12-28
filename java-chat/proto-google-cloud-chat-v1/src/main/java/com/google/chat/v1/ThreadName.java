/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.chat.v1;

import com.google.api.pathtemplate.PathTemplate;
import com.google.api.resourcenames.ResourceName;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
@NullMarked
@Generated("by gapic-generator-java")
public class ThreadName implements ResourceName {
  private static final PathTemplate SPACE_THREAD =
      PathTemplate.createWithoutUrlEncoding("spaces/{space}/threads/{thread}");
  private volatile Map<String, String> fieldValuesMap;
  private final String space;
  private final String thread;

  @Deprecated
  protected ThreadName() {
    space = null;
    thread = null;
  }

  private ThreadName(Builder builder) {
    space = Preconditions.checkNotNull(builder.getSpace());
    thread = Preconditions.checkNotNull(builder.getThread());
  }

  public String getSpace() {
    return space;
  }

  public String getThread() {
    return thread;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static ThreadName of(String space, String thread) {
    return newBuilder().setSpace(space).setThread(thread).build();
  }

  public static String format(String space, String thread) {
    return newBuilder().setSpace(space).setThread(thread).build().toString();
  }

  public static @Nullable ThreadName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        SPACE_THREAD.validatedMatch(
            formattedString, "ThreadName.parse: formattedString not in valid format");
    return of(matchMap.get("space"), matchMap.get("thread"));
  }

  public static List<ThreadName> parseList(List<String> formattedStrings) {
    List<ThreadName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable ThreadName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (ThreadName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return SPACE_THREAD.matches(formattedString);
  }

  @Override
  public Map<String, String> getFieldValuesMap() {
    if (fieldValuesMap == null) {
      synchronized (this) {
        if (fieldValuesMap == null) {
          ImmutableMap.Builder<String, String> fieldMapBuilder = ImmutableMap.builder();
          if (space != null) {
            fieldMapBuilder.put("space", space);
          }
          if (thread != null) {
            fieldMapBuilder.put("thread", thread);
          }
          fieldValuesMap = fieldMapBuilder.build();
        }
      }
    }
    return fieldValuesMap;
  }

  public String getFieldValue(String fieldName) {
    return getFieldValuesMap().get(fieldName);
  }

  @Override
  public String toString() {
    return SPACE_THREAD.instantiate("space", space, "thread", thread);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      ThreadName that = ((ThreadName) o);
      return Objects.equals(this.space, that.space) && Objects.equals(this.thread, that.thread);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(space);
    h *= 1000003;
    h ^= Objects.hashCode(thread);
    return h;
  }

  /** Builder for spaces/{space}/threads/{thread}. */
  public static class Builder {
    private String space;
    private String thread;

    protected Builder() {}

    public String getSpace() {
      return space;
    }

    public String getThread() {
      return thread;
    }

    public Builder setSpace(String space) {
      this.space = space;
      return this;
    }

    public Builder setThread(String thread) {
      this.thread = thread;
      return this;
    }

    private Builder(ThreadName threadName) {
      this.space = threadName.space;
      this.thread = threadName.thread;
    }

    public ThreadName build() {
      return new ThreadName(this);
    }
  }
}

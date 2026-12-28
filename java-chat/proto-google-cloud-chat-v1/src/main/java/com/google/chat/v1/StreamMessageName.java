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
public class StreamMessageName implements ResourceName {
  private static final PathTemplate SPACE_STREAM_MESSAGE =
      PathTemplate.createWithoutUrlEncoding("spaces/{space}/streamMessages/{stream_message}");
  private volatile Map<String, String> fieldValuesMap;
  private final String space;
  private final String streamMessage;

  @Deprecated
  protected StreamMessageName() {
    space = null;
    streamMessage = null;
  }

  private StreamMessageName(Builder builder) {
    space = Preconditions.checkNotNull(builder.getSpace());
    streamMessage = Preconditions.checkNotNull(builder.getStreamMessage());
  }

  public String getSpace() {
    return space;
  }

  public String getStreamMessage() {
    return streamMessage;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static StreamMessageName of(String space, String streamMessage) {
    return newBuilder().setSpace(space).setStreamMessage(streamMessage).build();
  }

  public static String format(String space, String streamMessage) {
    return newBuilder().setSpace(space).setStreamMessage(streamMessage).build().toString();
  }

  public static @Nullable StreamMessageName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        SPACE_STREAM_MESSAGE.validatedMatch(
            formattedString, "StreamMessageName.parse: formattedString not in valid format");
    return of(matchMap.get("space"), matchMap.get("stream_message"));
  }

  public static List<StreamMessageName> parseList(List<String> formattedStrings) {
    List<StreamMessageName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable StreamMessageName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (StreamMessageName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return SPACE_STREAM_MESSAGE.matches(formattedString);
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
          if (streamMessage != null) {
            fieldMapBuilder.put("stream_message", streamMessage);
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
    return SPACE_STREAM_MESSAGE.instantiate("space", space, "stream_message", streamMessage);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      StreamMessageName that = ((StreamMessageName) o);
      return Objects.equals(this.space, that.space)
          && Objects.equals(this.streamMessage, that.streamMessage);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(space);
    h *= 1000003;
    h ^= Objects.hashCode(streamMessage);
    return h;
  }

  /** Builder for spaces/{space}/streamMessages/{stream_message}. */
  public static class Builder {
    private String space;
    private String streamMessage;

    protected Builder() {}

    public String getSpace() {
      return space;
    }

    public String getStreamMessage() {
      return streamMessage;
    }

    public Builder setSpace(String space) {
      this.space = space;
      return this;
    }

    public Builder setStreamMessage(String streamMessage) {
      this.streamMessage = streamMessage;
      return this;
    }

    private Builder(StreamMessageName streamMessageName) {
      this.space = streamMessageName.space;
      this.streamMessage = streamMessageName.streamMessage;
    }

    public StreamMessageName build() {
      return new StreamMessageName(this);
    }
  }
}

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

package com.google.cloud.chronicle.v1;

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
public class FeaturedContentRuleName implements ResourceName {
  private static final PathTemplate PROJECT_LOCATION_INSTANCE_FEATURED_CONTENT_RULE =
      PathTemplate.createWithoutUrlEncoding(
          "projects/{project}/locations/{location}/instances/{instance}/contentHub/featuredContentRules/{featured_content_rule}");
  private volatile Map<String, String> fieldValuesMap;
  private final String project;
  private final String location;
  private final String instance;
  private final String featuredContentRule;

  @Deprecated
  protected FeaturedContentRuleName() {
    project = null;
    location = null;
    instance = null;
    featuredContentRule = null;
  }

  private FeaturedContentRuleName(Builder builder) {
    project = Preconditions.checkNotNull(builder.getProject());
    location = Preconditions.checkNotNull(builder.getLocation());
    instance = Preconditions.checkNotNull(builder.getInstance());
    featuredContentRule = Preconditions.checkNotNull(builder.getFeaturedContentRule());
  }

  public String getProject() {
    return project;
  }

  public String getLocation() {
    return location;
  }

  public String getInstance() {
    return instance;
  }

  public String getFeaturedContentRule() {
    return featuredContentRule;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static FeaturedContentRuleName of(
      String project, String location, String instance, String featuredContentRule) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setInstance(instance)
        .setFeaturedContentRule(featuredContentRule)
        .build();
  }

  public static String format(
      String project, String location, String instance, String featuredContentRule) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setInstance(instance)
        .setFeaturedContentRule(featuredContentRule)
        .build()
        .toString();
  }

  public static @Nullable FeaturedContentRuleName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        PROJECT_LOCATION_INSTANCE_FEATURED_CONTENT_RULE.validatedMatch(
            formattedString, "FeaturedContentRuleName.parse: formattedString not in valid format");
    return of(
        matchMap.get("project"),
        matchMap.get("location"),
        matchMap.get("instance"),
        matchMap.get("featured_content_rule"));
  }

  public static List<FeaturedContentRuleName> parseList(List<String> formattedStrings) {
    List<FeaturedContentRuleName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable FeaturedContentRuleName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (FeaturedContentRuleName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return PROJECT_LOCATION_INSTANCE_FEATURED_CONTENT_RULE.matches(formattedString);
  }

  @Override
  public Map<String, String> getFieldValuesMap() {
    if (fieldValuesMap == null) {
      synchronized (this) {
        if (fieldValuesMap == null) {
          ImmutableMap.Builder<String, String> fieldMapBuilder = ImmutableMap.builder();
          if (project != null) {
            fieldMapBuilder.put("project", project);
          }
          if (location != null) {
            fieldMapBuilder.put("location", location);
          }
          if (instance != null) {
            fieldMapBuilder.put("instance", instance);
          }
          if (featuredContentRule != null) {
            fieldMapBuilder.put("featured_content_rule", featuredContentRule);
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
    return PROJECT_LOCATION_INSTANCE_FEATURED_CONTENT_RULE.instantiate(
        "project",
        project,
        "location",
        location,
        "instance",
        instance,
        "featured_content_rule",
        featuredContentRule);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      FeaturedContentRuleName that = ((FeaturedContentRuleName) o);
      return Objects.equals(this.project, that.project)
          && Objects.equals(this.location, that.location)
          && Objects.equals(this.instance, that.instance)
          && Objects.equals(this.featuredContentRule, that.featuredContentRule);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(project);
    h *= 1000003;
    h ^= Objects.hashCode(location);
    h *= 1000003;
    h ^= Objects.hashCode(instance);
    h *= 1000003;
    h ^= Objects.hashCode(featuredContentRule);
    return h;
  }

  /**
   * Builder for
   * projects/{project}/locations/{location}/instances/{instance}/contentHub/featuredContentRules/{featured_content_rule}.
   */
  public static class Builder {
    private String project;
    private String location;
    private String instance;
    private String featuredContentRule;

    protected Builder() {}

    public String getProject() {
      return project;
    }

    public String getLocation() {
      return location;
    }

    public String getInstance() {
      return instance;
    }

    public String getFeaturedContentRule() {
      return featuredContentRule;
    }

    public Builder setProject(String project) {
      this.project = project;
      return this;
    }

    public Builder setLocation(String location) {
      this.location = location;
      return this;
    }

    public Builder setInstance(String instance) {
      this.instance = instance;
      return this;
    }

    public Builder setFeaturedContentRule(String featuredContentRule) {
      this.featuredContentRule = featuredContentRule;
      return this;
    }

    private Builder(FeaturedContentRuleName featuredContentRuleName) {
      this.project = featuredContentRuleName.project;
      this.location = featuredContentRuleName.location;
      this.instance = featuredContentRuleName.instance;
      this.featuredContentRule = featuredContentRuleName.featuredContentRule;
    }

    public FeaturedContentRuleName build() {
      return new FeaturedContentRuleName(this);
    }
  }
}

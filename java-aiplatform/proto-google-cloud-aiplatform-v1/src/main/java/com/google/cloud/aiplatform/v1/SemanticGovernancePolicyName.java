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

package com.google.cloud.aiplatform.v1;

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
public class SemanticGovernancePolicyName implements ResourceName {
  private static final PathTemplate PROJECT_LOCATION_SEMANTIC_GOVERNANCE_POLICY =
      PathTemplate.createWithoutUrlEncoding(
          "projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}");
  private volatile Map<String, String> fieldValuesMap;
  private final String project;
  private final String location;
  private final String semanticGovernancePolicy;

  @Deprecated
  protected SemanticGovernancePolicyName() {
    project = null;
    location = null;
    semanticGovernancePolicy = null;
  }

  private SemanticGovernancePolicyName(Builder builder) {
    project = Preconditions.checkNotNull(builder.getProject());
    location = Preconditions.checkNotNull(builder.getLocation());
    semanticGovernancePolicy = Preconditions.checkNotNull(builder.getSemanticGovernancePolicy());
  }

  public String getProject() {
    return project;
  }

  public String getLocation() {
    return location;
  }

  public String getSemanticGovernancePolicy() {
    return semanticGovernancePolicy;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static SemanticGovernancePolicyName of(
      String project, String location, String semanticGovernancePolicy) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setSemanticGovernancePolicy(semanticGovernancePolicy)
        .build();
  }

  public static String format(String project, String location, String semanticGovernancePolicy) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setSemanticGovernancePolicy(semanticGovernancePolicy)
        .build()
        .toString();
  }

  public static @Nullable SemanticGovernancePolicyName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        PROJECT_LOCATION_SEMANTIC_GOVERNANCE_POLICY.validatedMatch(
            formattedString,
            "SemanticGovernancePolicyName.parse: formattedString not in valid format");
    return of(
        matchMap.get("project"),
        matchMap.get("location"),
        matchMap.get("semantic_governance_policy"));
  }

  public static List<SemanticGovernancePolicyName> parseList(List<String> formattedStrings) {
    List<SemanticGovernancePolicyName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable SemanticGovernancePolicyName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (SemanticGovernancePolicyName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return PROJECT_LOCATION_SEMANTIC_GOVERNANCE_POLICY.matches(formattedString);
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
          if (semanticGovernancePolicy != null) {
            fieldMapBuilder.put("semantic_governance_policy", semanticGovernancePolicy);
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
    return PROJECT_LOCATION_SEMANTIC_GOVERNANCE_POLICY.instantiate(
        "project",
        project,
        "location",
        location,
        "semantic_governance_policy",
        semanticGovernancePolicy);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      SemanticGovernancePolicyName that = ((SemanticGovernancePolicyName) o);
      return Objects.equals(this.project, that.project)
          && Objects.equals(this.location, that.location)
          && Objects.equals(this.semanticGovernancePolicy, that.semanticGovernancePolicy);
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
    h ^= Objects.hashCode(semanticGovernancePolicy);
    return h;
  }

  /**
   * Builder for
   * projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}.
   */
  public static class Builder {
    private String project;
    private String location;
    private String semanticGovernancePolicy;

    protected Builder() {}

    public String getProject() {
      return project;
    }

    public String getLocation() {
      return location;
    }

    public String getSemanticGovernancePolicy() {
      return semanticGovernancePolicy;
    }

    public Builder setProject(String project) {
      this.project = project;
      return this;
    }

    public Builder setLocation(String location) {
      this.location = location;
      return this;
    }

    public Builder setSemanticGovernancePolicy(String semanticGovernancePolicy) {
      this.semanticGovernancePolicy = semanticGovernancePolicy;
      return this;
    }

    private Builder(SemanticGovernancePolicyName semanticGovernancePolicyName) {
      this.project = semanticGovernancePolicyName.project;
      this.location = semanticGovernancePolicyName.location;
      this.semanticGovernancePolicy = semanticGovernancePolicyName.semanticGovernancePolicy;
    }

    public SemanticGovernancePolicyName build() {
      return new SemanticGovernancePolicyName(this);
    }
  }
}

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

package com.google.cloud.dataproc.v1;

import com.google.api.pathtemplate.PathTemplate;
import com.google.api.pathtemplate.ValidationException;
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
public class SparkApplicationName implements ResourceName {
  private static final PathTemplate PROJECT_LOCATION_BATCH_APPLICATION =
      PathTemplate.createWithoutUrlEncoding(
          "projects/{project}/locations/{location}/batches/{batch}/sparkApplications/{application}");
  private static final PathTemplate PROJECT_LOCATION_SESSION_APPLICATION =
      PathTemplate.createWithoutUrlEncoding(
          "projects/{project}/locations/{location}/sessions/{session}/sparkApplications/{application}");
  private volatile Map<String, String> fieldValuesMap;
  private PathTemplate pathTemplate;
  private String fixedValue;
  private final String project;
  private final String location;
  private final String batch;
  private final String application;
  private final String session;

  @Deprecated
  protected SparkApplicationName() {
    project = null;
    location = null;
    batch = null;
    application = null;
    session = null;
  }

  private SparkApplicationName(Builder builder) {
    project = Preconditions.checkNotNull(builder.getProject());
    location = Preconditions.checkNotNull(builder.getLocation());
    batch = Preconditions.checkNotNull(builder.getBatch());
    application = Preconditions.checkNotNull(builder.getApplication());
    session = null;
    pathTemplate = PROJECT_LOCATION_BATCH_APPLICATION;
  }

  private SparkApplicationName(ProjectLocationSessionApplicationBuilder builder) {
    project = Preconditions.checkNotNull(builder.getProject());
    location = Preconditions.checkNotNull(builder.getLocation());
    session = Preconditions.checkNotNull(builder.getSession());
    application = Preconditions.checkNotNull(builder.getApplication());
    batch = null;
    pathTemplate = PROJECT_LOCATION_SESSION_APPLICATION;
  }

  public String getProject() {
    return project;
  }

  public String getLocation() {
    return location;
  }

  public String getBatch() {
    return batch;
  }

  public String getApplication() {
    return application;
  }

  public String getSession() {
    return session;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static Builder newProjectLocationBatchApplicationBuilder() {
    return new Builder();
  }

  public static ProjectLocationSessionApplicationBuilder
      newProjectLocationSessionApplicationBuilder() {
    return new ProjectLocationSessionApplicationBuilder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static SparkApplicationName of(
      String project, String location, String batch, String application) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setBatch(batch)
        .setApplication(application)
        .build();
  }

  public static SparkApplicationName ofProjectLocationBatchApplicationName(
      String project, String location, String batch, String application) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setBatch(batch)
        .setApplication(application)
        .build();
  }

  public static SparkApplicationName ofProjectLocationSessionApplicationName(
      String project, String location, String session, String application) {
    return newProjectLocationSessionApplicationBuilder()
        .setProject(project)
        .setLocation(location)
        .setSession(session)
        .setApplication(application)
        .build();
  }

  public static String format(String project, String location, String batch, String application) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setBatch(batch)
        .setApplication(application)
        .build()
        .toString();
  }

  public static String formatProjectLocationBatchApplicationName(
      String project, String location, String batch, String application) {
    return newBuilder()
        .setProject(project)
        .setLocation(location)
        .setBatch(batch)
        .setApplication(application)
        .build()
        .toString();
  }

  public static String formatProjectLocationSessionApplicationName(
      String project, String location, String session, String application) {
    return newProjectLocationSessionApplicationBuilder()
        .setProject(project)
        .setLocation(location)
        .setSession(session)
        .setApplication(application)
        .build()
        .toString();
  }

  public static @Nullable SparkApplicationName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    if (PROJECT_LOCATION_BATCH_APPLICATION.matches(formattedString)) {
      Map<String, String> matchMap = PROJECT_LOCATION_BATCH_APPLICATION.match(formattedString);
      return ofProjectLocationBatchApplicationName(
          matchMap.get("project"),
          matchMap.get("location"),
          matchMap.get("batch"),
          matchMap.get("application"));
    } else if (PROJECT_LOCATION_SESSION_APPLICATION.matches(formattedString)) {
      Map<String, String> matchMap = PROJECT_LOCATION_SESSION_APPLICATION.match(formattedString);
      return ofProjectLocationSessionApplicationName(
          matchMap.get("project"),
          matchMap.get("location"),
          matchMap.get("session"),
          matchMap.get("application"));
    }
    throw new ValidationException(
        "SparkApplicationName.parse: formattedString not in valid format");
  }

  public static List<SparkApplicationName> parseList(List<String> formattedStrings) {
    List<SparkApplicationName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable SparkApplicationName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (SparkApplicationName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return PROJECT_LOCATION_BATCH_APPLICATION.matches(formattedString)
        || PROJECT_LOCATION_SESSION_APPLICATION.matches(formattedString);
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
          if (batch != null) {
            fieldMapBuilder.put("batch", batch);
          }
          if (application != null) {
            fieldMapBuilder.put("application", application);
          }
          if (session != null) {
            fieldMapBuilder.put("session", session);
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
    return fixedValue != null ? fixedValue : pathTemplate.instantiate(getFieldValuesMap());
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      SparkApplicationName that = ((SparkApplicationName) o);
      return Objects.equals(this.project, that.project)
          && Objects.equals(this.location, that.location)
          && Objects.equals(this.batch, that.batch)
          && Objects.equals(this.application, that.application)
          && Objects.equals(this.session, that.session);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(fixedValue);
    h *= 1000003;
    h ^= Objects.hashCode(project);
    h *= 1000003;
    h ^= Objects.hashCode(location);
    h *= 1000003;
    h ^= Objects.hashCode(batch);
    h *= 1000003;
    h ^= Objects.hashCode(application);
    h *= 1000003;
    h ^= Objects.hashCode(session);
    return h;
  }

  /**
   * Builder for
   * projects/{project}/locations/{location}/batches/{batch}/sparkApplications/{application}.
   */
  public static class Builder {
    private String project;
    private String location;
    private String batch;
    private String application;

    protected Builder() {}

    public String getProject() {
      return project;
    }

    public String getLocation() {
      return location;
    }

    public String getBatch() {
      return batch;
    }

    public String getApplication() {
      return application;
    }

    public Builder setProject(String project) {
      this.project = project;
      return this;
    }

    public Builder setLocation(String location) {
      this.location = location;
      return this;
    }

    public Builder setBatch(String batch) {
      this.batch = batch;
      return this;
    }

    public Builder setApplication(String application) {
      this.application = application;
      return this;
    }

    private Builder(SparkApplicationName sparkApplicationName) {
      Preconditions.checkArgument(
          Objects.equals(sparkApplicationName.pathTemplate, PROJECT_LOCATION_BATCH_APPLICATION),
          "toBuilder is only supported when SparkApplicationName has the pattern of"
              + " projects/{project}/locations/{location}/batches/{batch}/sparkApplications/{application}");
      this.project = sparkApplicationName.project;
      this.location = sparkApplicationName.location;
      this.batch = sparkApplicationName.batch;
      this.application = sparkApplicationName.application;
    }

    public SparkApplicationName build() {
      return new SparkApplicationName(this);
    }
  }

  /**
   * Builder for
   * projects/{project}/locations/{location}/sessions/{session}/sparkApplications/{application}.
   */
  public static class ProjectLocationSessionApplicationBuilder {
    private String project;
    private String location;
    private String session;
    private String application;

    protected ProjectLocationSessionApplicationBuilder() {}

    public String getProject() {
      return project;
    }

    public String getLocation() {
      return location;
    }

    public String getSession() {
      return session;
    }

    public String getApplication() {
      return application;
    }

    public ProjectLocationSessionApplicationBuilder setProject(String project) {
      this.project = project;
      return this;
    }

    public ProjectLocationSessionApplicationBuilder setLocation(String location) {
      this.location = location;
      return this;
    }

    public ProjectLocationSessionApplicationBuilder setSession(String session) {
      this.session = session;
      return this;
    }

    public ProjectLocationSessionApplicationBuilder setApplication(String application) {
      this.application = application;
      return this;
    }

    public SparkApplicationName build() {
      return new SparkApplicationName(this);
    }
  }
}

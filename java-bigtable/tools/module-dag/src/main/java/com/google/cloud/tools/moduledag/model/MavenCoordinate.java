/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.tools.moduledag.model;

import java.util.Objects;

/** Immutable versionless Maven coordinate ({@code groupId:artifactId}). */
public final class MavenCoordinate implements Comparable<MavenCoordinate> {
  private final String groupId;
  private final String artifactId;

  public MavenCoordinate(String groupId, String artifactId) {
    this.groupId = validatePart("groupId", groupId);
    this.artifactId = validatePart("artifactId", artifactId);
  }

  private static String validatePart(String fieldName, String value) {
    Objects.requireNonNull(value, fieldName);
    if (value.trim().isEmpty() || !value.equals(value.trim()) || value.indexOf(':') >= 0) {
      throw new IllegalArgumentException(
          "Maven "
              + fieldName
              + " must be non-blank, trimmed, and must not contain ':': '"
              + value
              + "'");
    }
    return value;
  }

  /** Parses a {@code groupId:artifactId} coordinate string. */
  public static MavenCoordinate parse(String formatted) {
    Objects.requireNonNull(formatted, "formatted");
    int colonIndex = formatted.indexOf(':');
    if (colonIndex <= 0
        || colonIndex == formatted.length() - 1
        || formatted.indexOf(':', colonIndex + 1) >= 0) {
      throw new IllegalArgumentException(
          "Expected Maven coordinate in 'groupId:artifactId' form, got: " + formatted);
    }
    return new MavenCoordinate(
        formatted.substring(0, colonIndex), formatted.substring(colonIndex + 1));
  }

  public String groupId() {
    return groupId;
  }

  public String artifactId() {
    return artifactId;
  }

  @Override
  public int compareTo(MavenCoordinate other) {
    int groupComparison = groupId.compareTo(other.groupId);
    return groupComparison != 0 ? groupComparison : artifactId.compareTo(other.artifactId);
  }

  @Override
  public boolean equals(Object otherObject) {
    if (this == otherObject) {
      return true;
    }
    if (!(otherObject instanceof MavenCoordinate)) {
      return false;
    }
    MavenCoordinate other = (MavenCoordinate) otherObject;
    return groupId.equals(other.groupId) && artifactId.equals(other.artifactId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(groupId, artifactId);
  }

  @Override
  public String toString() {
    return groupId + ":" + artifactId;
  }
}

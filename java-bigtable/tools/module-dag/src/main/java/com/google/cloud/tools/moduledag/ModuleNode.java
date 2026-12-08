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

package com.google.cloud.tools.moduledag;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Immutable representation of a single Maven module in the monorepo dependency DAG. */
public final class ModuleNode {
  private final String path;
  private final String ga;
  private final String packaging;
  private final List<String> children;
  private final Set<String> deps;
  private final Set<String> pinnedExternal;

  public ModuleNode(
      String path,
      String ga,
      String packaging,
      Collection<String> children,
      Collection<String> deps,
      Collection<String> pinnedExternal) {
    this.path = Objects.requireNonNull(path, "path");
    this.ga = Objects.requireNonNull(ga, "ga");
    this.packaging = Objects.requireNonNull(packaging, "packaging");

    List<String> sortedChildren = new ArrayList<String>(new TreeSet<String>(children));
    this.children = Collections.unmodifiableList(sortedChildren);

    Set<String> sortedDeps = new TreeSet<String>(deps);
    this.deps = Collections.unmodifiableSet(sortedDeps);

    Set<String> sortedPinned = new TreeSet<String>(pinnedExternal);
    sortedPinned.removeAll(sortedDeps);
    this.pinnedExternal = Collections.unmodifiableSet(sortedPinned);
  }

  /** Relative directory path from repo root (empty string "" for the root aggregator POM). */
  public String path() {
    return path;
  }

  /** Versionless Maven coordinate: {@code groupId:artifactId}. */
  public String ga() {
    return ga;
  }

  /** Maven packaging type (e.g. {@code jar}, {@code pom}). */
  public String packaging() {
    return packaging;
  }

  /** Direct child module paths declared in {@code <modules>}, sorted. */
  public List<String> children() {
    return children;
  }

  /** Direct intra-monorepo dependencies (parent, BOM imports, dependencies, plugins), sorted. */
  public Set<String> deps() {
    return deps;
  }

  /**
   * Direct references to monorepo {@code groupId:artifactId} coordinates whose resolved version
   * differs from the monorepo module's version (resolved externally from Maven Central).
   */
  public Set<String> pinnedExternal() {
    return pinnedExternal;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ModuleNode)) {
      return false;
    }
    ModuleNode other = (ModuleNode) o;
    return path.equals(other.path)
        && ga.equals(other.ga)
        && packaging.equals(other.packaging)
        && children.equals(other.children)
        && deps.equals(other.deps)
        && pinnedExternal.equals(other.pinnedExternal);
  }

  @Override
  public int hashCode() {
    return Objects.hash(path, ga, packaging, children, deps, pinnedExternal);
  }

  @Override
  public String toString() {
    return "ModuleNode{path='" + path + "', ga='" + ga + "', packaging='" + packaging + "'}";
  }
}

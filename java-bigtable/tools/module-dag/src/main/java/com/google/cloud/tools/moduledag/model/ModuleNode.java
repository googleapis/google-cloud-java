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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Immutable representation of a single Maven module in the monorepo dependency DAG. */
public final class ModuleNode {
  private final Path moduleDir;
  private final MavenCoordinate coordinate;
  private final String packaging;
  private final List<Path> children;
  private final Set<Path> dependencies;
  private final Set<Path> pinnedExternal;

  public ModuleNode(
      Path moduleDir,
      MavenCoordinate coordinate,
      String packaging,
      Collection<Path> children,
      Collection<Path> dependencies,
      Collection<Path> pinnedExternal) {
    this.moduleDir = ModuleDag.normalizeModuleDir(moduleDir);
    this.coordinate = Objects.requireNonNull(coordinate, "coordinate");
    this.packaging = Objects.requireNonNull(packaging, "packaging");
    if (packaging.trim().isEmpty()) {
      throw new IllegalArgumentException("packaging must be non-blank");
    }
    Objects.requireNonNull(children, "children");
    Objects.requireNonNull(dependencies, "dependencies");
    Objects.requireNonNull(pinnedExternal, "pinnedExternal");

    Set<Path> sortedChildren = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (Path child : children) {
      sortedChildren.add(ModuleDag.normalizeModuleDir(child));
    }
    this.children = Collections.unmodifiableList(new ArrayList<>(sortedChildren));

    Set<Path> sortedDependencies = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (Path dependency : dependencies) {
      sortedDependencies.add(ModuleDag.normalizeModuleDir(dependency));
    }
    this.dependencies = Collections.unmodifiableSet(sortedDependencies);

    Set<Path> sortedPinnedExternal = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (Path pinned : pinnedExternal) {
      sortedPinnedExternal.add(ModuleDag.normalizeModuleDir(pinned));
    }
    sortedPinnedExternal.removeAll(sortedDependencies);
    this.pinnedExternal = Collections.unmodifiableSet(sortedPinnedExternal);
  }

  /** Relative directory from repo root ({@link ModuleDag#ROOT_MODULE_DIR} for root aggregator). */
  public Path moduleDir() {
    return moduleDir;
  }

  /** Versionless Maven coordinate ({@code groupId:artifactId}). */
  public MavenCoordinate coordinate() {
    return coordinate;
  }

  /** Maven packaging type (e.g. {@code jar}, {@code pom}). */
  public String packaging() {
    return packaging;
  }

  /** Direct child module directories declared in {@code <modules>}, sorted. */
  public List<Path> children() {
    return children;
  }

  /** Direct intra-monorepo dependencies (parent, BOM imports, dependencies, plugins), sorted. */
  public Set<Path> dependencies() {
    return dependencies;
  }

  /**
   * Direct references to monorepo coordinates whose resolved version differs from the monorepo
   * module's version (resolved externally from Maven Central).
   */
  public Set<Path> pinnedExternal() {
    return pinnedExternal;
  }

  @Override
  public boolean equals(Object otherObject) {
    if (this == otherObject) {
      return true;
    }
    if (!(otherObject instanceof ModuleNode)) {
      return false;
    }
    ModuleNode other = (ModuleNode) otherObject;
    return moduleDir.equals(other.moduleDir)
        && coordinate.equals(other.coordinate)
        && packaging.equals(other.packaging)
        && children.equals(other.children)
        && dependencies.equals(other.dependencies)
        && pinnedExternal.equals(other.pinnedExternal);
  }

  @Override
  public int hashCode() {
    return Objects.hash(moduleDir, coordinate, packaging, children, dependencies, pinnedExternal);
  }

  @Override
  public String toString() {
    return "ModuleNode{moduleDir='"
        + ModuleDag.toUnixPathString(moduleDir)
        + "', coordinate='"
        + coordinate
        + "', packaging='"
        + packaging
        + "'}";
  }
}

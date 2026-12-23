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

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Immutable monorepo module dependency DAG. */
public final class ModuleDag {
  /** Relative module directory representing the repository root aggregator POM. */
  public static final Path ROOT_MODULE_DIR = Paths.get("");

  /** OS-independent comparator ordering normalized module paths by forward-slash string. */
  public static final Comparator<Path> UNIX_PATH_COMPARATOR =
      Comparator.comparing(path -> path.toString().replace(File.separatorChar, '/'));

  private final Map<Path, ModuleNode> modulesByDir;
  private final Map<MavenCoordinate, Path> moduleDirByCoordinate;

  public ModuleDag(Map<Path, ModuleNode> modulesByDir) {
    Objects.requireNonNull(modulesByDir, "modulesByDir");
    Map<Path, ModuleNode> sortedModules = new TreeMap<>(UNIX_PATH_COMPARATOR);
    for (Map.Entry<Path, ModuleNode> entry : modulesByDir.entrySet()) {
      Path normalizedDir = normalizeModuleDir(entry.getKey());
      ModuleNode node = Objects.requireNonNull(entry.getValue(), "moduleNode");
      if (!node.moduleDir().equals(normalizedDir)) {
        throw new IllegalArgumentException(
            "Module map key '"
                + displayPath(normalizedDir)
                + "' does not match node moduleDir '"
                + displayPath(node.moduleDir())
                + "'");
      }
      if (sortedModules.put(normalizedDir, node) != null) {
        throw new IllegalArgumentException(
            "Duplicate normalized module directory: " + displayPath(normalizedDir));
      }
    }

    Map<MavenCoordinate, Path> dirByCoordinate = new HashMap<>(sortedModules.size() * 2);
    for (ModuleNode node : sortedModules.values()) {
      Path existingDir = dirByCoordinate.put(node.coordinate(), node.moduleDir());
      if (existingDir != null) {
        throw new IllegalArgumentException(
            "Duplicate Maven coordinate "
                + node.coordinate()
                + " at "
                + displayPath(existingDir)
                + " and "
                + displayPath(node.moduleDir()));
      }
      validateReferencedModules(sortedModules, node, "children", node.children());
      validateReferencedModules(sortedModules, node, "dependencies", node.dependencies());
      validateReferencedModules(sortedModules, node, "pinnedExternal", node.pinnedExternal());
    }

    this.modulesByDir = Collections.unmodifiableMap(sortedModules);
    this.moduleDirByCoordinate = Collections.unmodifiableMap(dirByCoordinate);
  }

  private static void validateReferencedModules(
      Map<Path, ModuleNode> modulesByDir,
      ModuleNode node,
      String fieldName,
      Collection<Path> referencedDirs) {
    for (Path referencedDir : referencedDirs) {
      if (!modulesByDir.containsKey(referencedDir)) {
        throw new IllegalArgumentException(
            "Module '"
                + displayPath(node.moduleDir())
                + "' references unknown module '"
                + displayPath(referencedDir)
                + "' in "
                + fieldName);
      }
    }
  }

  public Map<Path, ModuleNode> modules() {
    return modulesByDir;
  }

  public ModuleNode get(Path moduleDir) {
    return modulesByDir.get(normalizeModuleDir(moduleDir));
  }

  /** Maps each versionless Maven coordinate to its relative module directory. */
  public Map<MavenCoordinate, Path> moduleDirByCoordinate() {
    return moduleDirByCoordinate;
  }

  /** Parses and normalizes a relative module directory string into a relative {@link Path}. */
  public static Path normalizeModuleDir(String rawPath) {
    Objects.requireNonNull(rawPath, "rawPath");
    String cleaned = rawPath.trim().replace('\\', '/');
    if (cleaned.isEmpty() || ".".equals(cleaned)) {
      return ROOT_MODULE_DIR;
    }
    return normalizeModuleDir(Paths.get(cleaned));
  }

  /**
   * Normalizes a relative module directory {@link Path}, rejecting absolute or parent-escaping
   * paths.
   */
  public static Path normalizeModuleDir(Path moduleDir) {
    Objects.requireNonNull(moduleDir, "moduleDir");
    Path normalized = moduleDir.normalize();
    if (normalized.isAbsolute() || normalized.getRoot() != null) {
      throw new IllegalArgumentException(
          "Module directory must be relative to repo root: " + moduleDir);
    }
    if (normalized.startsWith("..")) {
      throw new IllegalArgumentException(
          "Module directory must not escape repo root: " + moduleDir);
    }
    String text = normalized.toString();
    return (text.isEmpty() || ".".equals(text)) ? ROOT_MODULE_DIR : normalized;
  }

  /** Formats a relative module directory path with forward slashes for CLI and JSON output. */
  public static String toUnixPathString(Path moduleDir) {
    return normalizeModuleDir(moduleDir).toString().replace(File.separatorChar, '/');
  }

  /** Formats a relative module directory for human-readable messages ({@code <root>} for root). */
  public static String displayPath(Path moduleDir) {
    Path normalized = normalizeModuleDir(moduleDir);
    return normalized.equals(ROOT_MODULE_DIR) ? "<root>" : toUnixPathString(normalized);
  }
}

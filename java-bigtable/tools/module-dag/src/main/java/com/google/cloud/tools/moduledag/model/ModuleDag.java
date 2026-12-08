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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

/** Immutable monorepo module dependency DAG with forward and reverse graph queries. */
public final class ModuleDag {
  /** Relative module directory representing the repository root aggregator POM. */
  public static final Path ROOT_MODULE_DIR = Paths.get("");

  /** OS-independent comparator ordering normalized module paths by forward-slash string. */
  public static final Comparator<Path> UNIX_PATH_COMPARATOR =
      Comparator.comparing(path -> path.toString().replace(File.separatorChar, '/'));

  private final Map<Path, ModuleNode> modulesByDir;
  private final Map<MavenCoordinate, Path> moduleDirByCoordinate;
  private volatile Map<Path, Set<Path>> cachedDependentsByModuleDir;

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

  /** Returns the top-level directory segment of a module path, or {@link #ROOT_MODULE_DIR}. */
  public static Path topLevelDir(Path moduleDir) {
    Path normalized = normalizeModuleDir(moduleDir);
    if (normalized.equals(ROOT_MODULE_DIR)) {
      return ROOT_MODULE_DIR;
    }
    return normalized.getName(0);
  }

  /** Expands each target module recursively through its declared {@code children}. */
  public Set<Path> expandTargets(Collection<Path> targetModuleDirs) {
    Objects.requireNonNull(targetModuleDirs, "targetModuleDirs");
    List<Path> initialTargets = new ArrayList<>(targetModuleDirs.size());
    for (Path rawTarget : targetModuleDirs) {
      Path targetDir = normalizeModuleDir(rawTarget);
      if (!modulesByDir.containsKey(targetDir)) {
        throw new IllegalArgumentException(
            "Unknown module in DAG: '" + displayPath(targetDir) + "'");
      }
      initialTargets.add(targetDir);
    }
    return traverseBfs(
        initialTargets,
        dir -> {
          ModuleNode node = modulesByDir.get(dir);
          return node == null ? Collections.emptyList() : node.children();
        });
  }

  /**
   * Returns all modules transitively required to build {@code targetModuleDirs}.
   *
   * @param includeSelf whether to include {@code targetModuleDirs} and their own submodules.
   */
  public Set<Path> dependencies(Collection<Path> targetModuleDirs, boolean includeSelf) {
    Set<Path> seedModuleDirs = expandTargets(targetModuleDirs);
    Set<Path> visitedModuleDirs =
        traverseBfs(
            seedModuleDirs,
            dir -> {
              ModuleNode node = modulesByDir.get(dir);
              return node == null ? Collections.emptySet() : node.dependencies();
            });
    if (!includeSelf) {
      visitedModuleDirs.removeAll(seedModuleDirs);
    }
    return visitedModuleDirs;
  }

  /**
   * Returns all modules that transitively depend on any module under {@code targetModuleDirs}.
   *
   * @param includeSelf whether to include {@code targetModuleDirs} and their own submodules.
   */
  public Set<Path> dependents(Collection<Path> targetModuleDirs, boolean includeSelf) {
    Map<Path, Set<Path>> dependentsByModuleDir = getDependentsByModuleDir();
    Set<Path> seedModuleDirs = expandTargets(targetModuleDirs);
    Set<Path> visitedModuleDirs =
        traverseBfs(
            seedModuleDirs, dir -> dependentsByModuleDir.getOrDefault(dir, Collections.emptySet()));
    if (!includeSelf) {
      visitedModuleDirs.removeAll(seedModuleDirs);
    }
    return visitedModuleDirs;
  }

  private Map<Path, Set<Path>> getDependentsByModuleDir() {
    Map<Path, Set<Path>> reverseMap = cachedDependentsByModuleDir;
    if (reverseMap == null) {
      reverseMap = new HashMap<>();
      for (ModuleNode node : modulesByDir.values()) {
        for (Path dependencyDir : node.dependencies()) {
          reverseMap
              .computeIfAbsent(dependencyDir, ignored -> new HashSet<>())
              .add(node.moduleDir());
        }
      }
      cachedDependentsByModuleDir = reverseMap;
    }
    return reverseMap;
  }

  private static Set<Path> traverseBfs(
      Collection<Path> seedModuleDirs, Function<Path, Collection<Path>> neighborLookup) {
    Set<Path> visitedModuleDirs = new TreeSet<>(UNIX_PATH_COMPARATOR);
    Deque<Path> pendingModuleDirs = new ArrayDeque<>(seedModuleDirs);
    while (!pendingModuleDirs.isEmpty()) {
      Path currentDir = pendingModuleDirs.removeFirst();
      if (!visitedModuleDirs.add(currentDir)) {
        continue;
      }
      for (Path neighborDir : neighborLookup.apply(currentDir)) {
        if (!visitedModuleDirs.contains(neighborDir)) {
          pendingModuleDirs.addLast(neighborDir);
        }
      }
    }
    return visitedModuleDirs;
  }

  /** Collapses module paths to their unique non-empty top-level directories, sorted. */
  public static Set<Path> toTopLevelDirs(Collection<Path> moduleDirs) {
    Objects.requireNonNull(moduleDirs, "moduleDirs");
    Set<Path> topLevelDirs = new TreeSet<>(UNIX_PATH_COMPARATOR);
    for (Path moduleDir : moduleDirs) {
      Path topLevel = topLevelDir(moduleDir);
      if (!topLevel.equals(ROOT_MODULE_DIR)) {
        topLevelDirs.add(topLevel);
      }
    }
    return topLevelDirs;
  }
}

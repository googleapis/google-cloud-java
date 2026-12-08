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

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Immutable monorepo module dependency DAG with forward and reverse graph queries. */
public final class ModuleDag {
  private final Map<String, ModuleNode> modules;
  private final Map<String, String> gaToPath;

  public ModuleDag(Map<String, ModuleNode> modules) {
    Map<String, ModuleNode> sorted = new TreeMap<String, ModuleNode>(modules);
    this.modules = Collections.unmodifiableMap(sorted);

    Map<String, String> byGa = new HashMap<String, String>(sorted.size() * 2);
    for (ModuleNode node : sorted.values()) {
      String prev = byGa.put(node.ga(), node.path());
      if (prev != null) {
        throw new IllegalArgumentException(
            "Duplicate Maven coordinate " + node.ga() + " at " + prev + " and " + node.path());
      }
    }
    this.gaToPath = Collections.unmodifiableMap(byGa);
  }

  public Map<String, ModuleNode> modules() {
    return modules;
  }

  public ModuleNode get(String path) {
    return modules.get(normalizeTarget(path));
  }

  public Map<String, String> gaToPath() {
    return gaToPath;
  }

  public static String normalizeTarget(String target) {
    String normalized = target.trim().replace('\\', '/');
    while (normalized.startsWith("./")) {
      normalized = normalized.substring(2);
    }
    while (normalized.endsWith("/")) {
      normalized = normalized.substring(0, normalized.length() - 1);
    }
    return normalized.equals(".") ? "" : normalized;
  }

  public static String topLevelDir(String modulePath) {
    if (modulePath == null || modulePath.isEmpty()) {
      return "";
    }
    int slash = modulePath.indexOf('/');
    return slash < 0 ? modulePath : modulePath.substring(0, slash);
  }

  /** Expands each target module recursively through its declared {@code children}. */
  public Set<String> expandTargets(Collection<String> targets) {
    Set<String> expanded = new TreeSet<String>();
    Deque<String> queue = new ArrayDeque<String>();
    for (String raw : targets) {
      String target = normalizeTarget(raw);
      if (!modules.containsKey(target)) {
        throw new IllegalArgumentException("Unknown module in DAG: '" + raw + "'");
      }
      queue.addLast(target);
    }
    while (!queue.isEmpty()) {
      String current = queue.removeFirst();
      if (!expanded.add(current)) {
        continue;
      }
      ModuleNode node = modules.get(current);
      if (node != null) {
        for (String child : node.children()) {
          if (!expanded.contains(child)) {
            queue.addLast(child);
          }
        }
      }
    }
    return expanded;
  }

  /**
   * Returns all modules transitively required to build {@code targets}.
   *
   * @param includeSelf whether to include {@code targets} and their own submodules in the result.
   */
  public Set<String> dependencies(Collection<String> targets, boolean includeSelf) {
    Set<String> seeds = expandTargets(targets);
    Set<String> visited = new TreeSet<String>();
    Deque<String> queue = new ArrayDeque<String>(seeds);
    while (!queue.isEmpty()) {
      String current = queue.removeFirst();
      if (!visited.add(current)) {
        continue;
      }
      ModuleNode node = modules.get(current);
      if (node != null) {
        for (String dep : node.deps()) {
          if (!visited.contains(dep)) {
            queue.addLast(dep);
          }
        }
      }
    }
    if (!includeSelf) {
      visited.removeAll(seeds);
    }
    return visited;
  }

  /**
   * Returns all modules that transitively depend on any module under {@code targets}.
   *
   * @param includeSelf whether to include {@code targets} and their own submodules in the result.
   */
  public Set<String> dependents(Collection<String> targets, boolean includeSelf) {
    Map<String, Set<String>> reverseEdges = new HashMap<String, Set<String>>();
    for (ModuleNode node : modules.values()) {
      for (String dep : node.deps()) {
        Set<String> rdeps = reverseEdges.get(dep);
        if (rdeps == null) {
          rdeps = new HashSet<String>();
          reverseEdges.put(dep, rdeps);
        }
        rdeps.add(node.path());
      }
    }

    Set<String> seeds = expandTargets(targets);
    Set<String> visited = new TreeSet<String>();
    Deque<String> queue = new ArrayDeque<String>(seeds);
    while (!queue.isEmpty()) {
      String current = queue.removeFirst();
      if (!visited.add(current)) {
        continue;
      }
      Set<String> rdeps = reverseEdges.get(current);
      if (rdeps != null) {
        for (String dependent : rdeps) {
          if (!visited.contains(dependent)) {
            queue.addLast(dependent);
          }
        }
      }
    }
    if (!includeSelf) {
      visited.removeAll(seeds);
    }
    return visited;
  }

  /** Collapses module paths to their unique non-empty top-level directories, sorted. */
  public static Set<String> toTopLevelDirs(Collection<String> modulePaths) {
    Set<String> dirs = new TreeSet<String>();
    for (String path : modulePaths) {
      String top = topLevelDir(path);
      if (!top.isEmpty()) {
        dirs.add(top);
      }
    }
    return dirs;
  }
}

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

import com.google.cloud.tools.moduledag.OfflineModelResolver.InMemoryModelCache;
import com.google.cloud.tools.moduledag.PomGraphBuilder.LoadedPom;
import com.google.cloud.tools.moduledag.PomGraphBuilder.MonorepoReference;
import com.google.cloud.tools.moduledag.model.MavenCoordinate;
import com.google.cloud.tools.moduledag.model.ModuleDag;
import com.google.cloud.tools.moduledag.model.ModuleNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.apache.maven.model.Model;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;

/**
 * Verifies a checked-in {@code module-dag.json} against POMs on disk (full repo or scoped to a
 * sparse target closure) and enforces acyclicity.
 */
final class DagVerifier {
  private final ModelBuilder modelBuilder;

  private enum VisitState {
    VISITING,
    VISITED
  }

  DagVerifier(ModelBuilder modelBuilder) {
    this.modelBuilder = modelBuilder;
  }

  List<String> verify(Path repoRoot, Path dagFile, Collection<Path> targetModuleDirs)
      throws IOException {
    Path normalizedRoot = repoRoot.toAbsolutePath().normalize();
    if (!Files.isRegularFile(dagFile)) {
      return Collections.singletonList("DAG file does not exist: " + dagFile);
    }
    String rawJson = new String(Files.readAllBytes(dagFile), StandardCharsets.UTF_8);
    ModuleDag expectedDag;
    try {
      expectedDag = DagJsonCodec.fromJson(rawJson);
    } catch (IllegalArgumentException e) {
      return Collections.singletonList("Invalid DAG file " + dagFile + ": " + e.getMessage());
    }

    if (targetModuleDirs == null || targetModuleDirs.isEmpty()) {
      return verifyFull(normalizedRoot, expectedDag, rawJson);
    }
    return verifyScoped(normalizedRoot, expectedDag, targetModuleDirs, rawJson);
  }

  private List<String> verifyFull(Path repoRoot, ModuleDag expectedDag, String rawJson)
      throws IOException {
    List<String> errors = new ArrayList<>();
    checkExpectedDagPreconditions(expectedDag, errors);
    if (!expectedDag.modules().containsKey(ModuleDag.ROOT_MODULE_DIR)) {
      return errors;
    }

    LoadedClosure closure =
        loadClosureBfs(
            repoRoot,
            expectedDag,
            Collections.singletonList(ModuleDag.ROOT_MODULE_DIR),
            /* followExpectedDependencies= */ false,
            errors);
    if (closure.missingOnDisk.isEmpty()) {
      verifyLoadedClosure(repoRoot, expectedDag, closure, closure.diskCoordinates, errors);
    }

    // Full verify visits every live module from root, so any unvisited DAG entry was removed.
    for (Map.Entry<Path, ModuleNode> entry : expectedDag.modules().entrySet()) {
      if (!closure.visitedModuleDirs.contains(entry.getKey())) {
        errors.add(
            "Removed module still present in DAG: "
                + ModuleDag.displayPath(entry.getKey())
                + " ("
                + entry.getValue().coordinate()
                + ")");
      }
    }
    checkCanonicalFormatting(expectedDag, rawJson, errors);
    return errors;
  }

  private List<String> verifyScoped(
      Path repoRoot, ModuleDag expectedDag, Collection<Path> targetModuleDirs, String rawJson)
      throws IOException {
    List<String> errors = new ArrayList<>();
    checkExpectedDagPreconditions(expectedDag, errors);
    if (!expectedDag.modules().containsKey(ModuleDag.ROOT_MODULE_DIR)) {
      return errors;
    }

    LoadedClosure closure =
        loadClosureBfs(
            repoRoot,
            expectedDag,
            targetModuleDirs,
            /* followExpectedDependencies= */ true,
            errors);
    if (closure.missingOnDisk.isEmpty()) {
      Map<MavenCoordinate, Path> knownCoordinates =
          new HashMap<>(expectedDag.moduleDirByCoordinate());
      knownCoordinates.putAll(closure.diskCoordinates);
      verifyLoadedClosure(repoRoot, expectedDag, closure, knownCoordinates, errors);
    }
    checkCanonicalFormatting(expectedDag, rawJson, errors);
    return errors;
  }

  private static void checkExpectedDagPreconditions(ModuleDag expectedDag, List<String> errors) {
    try {
      assertAcyclic(expectedDag);
    } catch (IllegalStateException e) {
      errors.add(e.getMessage());
    }
    if (!expectedDag.modules().containsKey(ModuleDag.ROOT_MODULE_DIR)) {
      errors.add("DAG file missing root '' entry");
    }
  }

  private static void checkCanonicalFormatting(
      ModuleDag expectedDag, String rawJson, List<String> errors) {
    if (errors.isEmpty() && !DagJsonCodec.toJson(expectedDag).equals(rawJson)) {
      errors.add("DAG JSON formatting differs from canonical output; run `update`");
    }
  }

  private LoadedClosure loadClosureBfs(
      Path repoRoot,
      ModuleDag expectedDag,
      Collection<Path> seedTargets,
      boolean followExpectedDependencies,
      List<String> errors)
      throws IOException {
    MavenXpp3Reader pomReader = new MavenXpp3Reader();
    LoadedClosure closure = new LoadedClosure();

    Deque<Path> pendingTargetDirs = new ArrayDeque<>();
    Deque<Path> pendingDependencyDirs = new ArrayDeque<>();
    Set<Path> queuedTargetDirs = new HashSet<>();

    for (Path rawTarget : seedTargets) {
      Path normalizedTarget;
      try {
        normalizedTarget = ModuleDag.normalizeModuleDir(rawTarget);
      } catch (IllegalArgumentException e) {
        errors.add(e.getMessage());
        continue;
      }
      if (!expectedDag.modules().containsKey(normalizedTarget)
          && !Files.isRegularFile(PomGraphBuilder.pomFileFor(repoRoot, normalizedTarget))) {
        errors.add(
            "Unknown target module (not in DAG): " + ModuleDag.displayPath(normalizedTarget));
        continue;
      }
      if (queuedTargetDirs.add(normalizedTarget)) {
        pendingTargetDirs.addLast(normalizedTarget);
      }
    }
    // Always include root pom.xml (without expanding all children) so root <modules> drift is
    // caught even on a sparse checkout.
    if (!queuedTargetDirs.contains(ModuleDag.ROOT_MODULE_DIR)) {
      pendingDependencyDirs.addLast(ModuleDag.ROOT_MODULE_DIR);
    }

    while (!pendingTargetDirs.isEmpty() || !pendingDependencyDirs.isEmpty()) {
      boolean expandChildren = !pendingTargetDirs.isEmpty();
      Path moduleDir =
          expandChildren ? pendingTargetDirs.removeFirst() : pendingDependencyDirs.removeFirst();
      if (!closure.visitedModuleDirs.add(moduleDir)) {
        continue;
      }

      Path pomFile = PomGraphBuilder.pomFileFor(repoRoot, moduleDir);
      if (!Files.isRegularFile(pomFile)) {
        closure.missingOnDisk.add(moduleDir);
        String missingRelativePom =
            moduleDir.equals(ModuleDag.ROOT_MODULE_DIR)
                ? "pom.xml"
                : ModuleDag.toUnixPathString(moduleDir) + "/pom.xml";
        errors.add("Required module POM missing on disk: " + missingRelativePom);
        continue;
      }

      LoadedPom loadedPom;
      try {
        loadedPom = PomGraphBuilder.loadPom(pomReader, moduleDir, pomFile);
      } catch (IllegalStateException | IllegalArgumentException e) {
        errors.add(e.getMessage());
        continue;
      }
      closure.loadedPomsByDir.put(moduleDir, loadedPom);
      closure.pomFileByVersionedCoordinate.put(loadedPom.versionedKey(), pomFile);
      Path duplicateDir = closure.diskCoordinates.put(loadedPom.coordinate, moduleDir);
      if (duplicateDir != null) {
        errors.add(
            "Duplicate Maven coordinate "
                + loadedPom.coordinate
                + " at "
                + ModuleDag.displayPath(duplicateDir)
                + " and "
                + ModuleDag.displayPath(moduleDir));
      }

      ModuleNode expectedNode = expectedDag.modules().get(moduleDir);
      if (expectedNode == null) {
        errors.add(
            "Added module missing from DAG: "
                + ModuleDag.displayPath(moduleDir)
                + " ("
                + loadedPom.coordinate
                + ")");
      } else if (followExpectedDependencies) {
        for (Path dependencyDir : expectedNode.dependencies()) {
          if (!closure.visitedModuleDirs.contains(dependencyDir)) {
            pendingDependencyDirs.addLast(dependencyDir);
          }
        }
      }

      if (expandChildren) {
        try {
          for (Path childModuleDir :
              PomGraphBuilder.declaredChildren(repoRoot, moduleDir, loadedPom.rawModel)) {
            if (queuedTargetDirs.add(childModuleDir)) {
              pendingTargetDirs.addLast(childModuleDir);
            }
          }
        } catch (IllegalArgumentException e) {
          closure.invalidChildrenModules.add(moduleDir);
          errors.add(
              "Invalid <module> in " + ModuleDag.displayPath(moduleDir) + ": " + e.getMessage());
        }
      }
    }
    return closure;
  }

  private void verifyLoadedClosure(
      Path repoRoot,
      ModuleDag expectedDag,
      LoadedClosure closure,
      Map<MavenCoordinate, Path> coordinateLookup,
      List<String> errors)
      throws IOException {
    MavenXpp3Reader pomReader = new MavenXpp3Reader();
    ModelCache modelCache = new InMemoryModelCache();
    OfflineModelResolver modelResolver =
        new OfflineModelResolver(closure.pomFileByVersionedCoordinate);
    Map<Path, Model> effectiveModelsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Map<Path, String> onDiskVersionByDir = new HashMap<>();

    for (LoadedPom loadedPom : closure.loadedPomsByDir.values()) {
      try {
        Model effectiveModel =
            PomGraphBuilder.buildEffectiveModel(
                modelBuilder, loadedPom.pomFile, modelResolver, modelCache);
        effectiveModelsByDir.put(loadedPom.moduleDir, effectiveModel);
        onDiskVersionByDir.put(loadedPom.moduleDir, effectiveModel.getVersion());
      } catch (IllegalStateException e) {
        errors.add(e.getMessage());
      }
    }

    for (LoadedPom loadedPom : closure.loadedPomsByDir.values()) {
      ModuleNode expectedNode = expectedDag.modules().get(loadedPom.moduleDir);
      Model effectiveModel = effectiveModelsByDir.get(loadedPom.moduleDir);
      if (expectedNode == null
          || effectiveModel == null
          || closure.invalidChildrenModules.contains(loadedPom.moduleDir)) {
        continue;
      }

      List<Path> actualChildren;
      try {
        actualChildren =
            PomGraphBuilder.declaredChildren(repoRoot, loadedPom.moduleDir, loadedPom.rawModel);
      } catch (IllegalArgumentException e) {
        errors.add(
            "Invalid <module> in "
                + ModuleDag.displayPath(loadedPom.moduleDir)
                + ": "
                + e.getMessage());
        continue;
      }

      Set<Path> observedDependencies = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      Set<Path> observedPinned = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      for (MonorepoReference reference :
          PomGraphBuilder.collectDirectReferences(
              loadedPom.moduleDir, loadedPom.rawModel, effectiveModel, coordinateLookup)) {
        Path targetModuleDir = reference.targetModuleDir;
        String onDiskVersion =
            resolveOnDiskVersionIfPresent(repoRoot, pomReader, targetModuleDir, onDiskVersionByDir);
        if (onDiskVersion != null) {
          if (reference.resolvedVersion != null
              && reference.resolvedVersion.equals(onDiskVersion)) {
            observedDependencies.add(targetModuleDir);
          } else {
            observedPinned.add(targetModuleDir);
          }
        } else if (expectedNode.pinnedExternal().contains(targetModuleDir)) {
          observedPinned.add(targetModuleDir);
        } else {
          errors.add(
              "Undeclared monorepo dependency in "
                  + ModuleDag.displayPath(loadedPom.moduleDir)
                  + " -("
                  + reference.kind
                  + ")-> "
                  + ModuleDag.displayPath(targetModuleDir)
                  + " (version="
                  + reference.resolvedVersion
                  + "); run `update`");
        }
      }

      ModuleNode observedNode =
          PomGraphBuilder.createModuleNode(
              loadedPom.moduleDir,
              effectiveModel,
              actualChildren,
              observedDependencies,
              observedPinned);
      if (!expectedNode.equals(observedNode)) {
        diffNode(ModuleDag.displayPath(loadedPom.moduleDir), expectedNode, observedNode, errors);
      }
    }
  }

  private static String resolveOnDiskVersionIfPresent(
      Path repoRoot,
      MavenXpp3Reader pomReader,
      Path targetModuleDir,
      Map<Path, String> onDiskVersionByDir)
      throws IOException {
    if (onDiskVersionByDir.containsKey(targetModuleDir)) {
      return onDiskVersionByDir.get(targetModuleDir);
    }
    Path targetPomFile = PomGraphBuilder.pomFileFor(repoRoot, targetModuleDir);
    if (!Files.isRegularFile(targetPomFile)) {
      return null;
    }
    String version = PomGraphBuilder.loadPom(pomReader, targetModuleDir, targetPomFile).version;
    onDiskVersionByDir.put(targetModuleDir, version);
    return version;
  }

  static void assertAcyclic(ModuleDag dag) {
    Map<Path, VisitState> visitStates = new HashMap<>();
    List<Path> currentPath = new ArrayList<>();
    for (Path moduleDir : dag.modules().keySet()) {
      if (!visitStates.containsKey(moduleDir)) {
        dfsCycleCheck(dag, moduleDir, visitStates, currentPath);
      }
    }
  }

  private static void dfsCycleCheck(
      ModuleDag dag, Path moduleDir, Map<Path, VisitState> visitStates, List<Path> currentPath) {
    visitStates.put(moduleDir, VisitState.VISITING);
    currentPath.add(moduleDir);
    ModuleNode moduleNode = dag.modules().get(moduleDir);
    if (moduleNode != null) {
      for (Path dependencyDir : moduleNode.dependencies()) {
        VisitState state = visitStates.get(dependencyDir);
        if (state == VisitState.VISITING) {
          int start = currentPath.indexOf(dependencyDir);
          List<String> cycle = new ArrayList<>();
          for (int i = start; i < currentPath.size(); i++) {
            cycle.add(ModuleDag.displayPath(currentPath.get(i)));
          }
          cycle.add(ModuleDag.displayPath(dependencyDir));
          throw new IllegalStateException("Cycle detected in module DAG: " + cycle);
        }
        if (state == null) {
          dfsCycleCheck(dag, dependencyDir, visitStates, currentPath);
        }
      }
    }
    currentPath.remove(currentPath.size() - 1);
    visitStates.put(moduleDir, VisitState.VISITED);
  }

  private static void diffNode(
      String label, ModuleNode expected, ModuleNode actual, List<String> errors) {
    if (!expected.coordinate().equals(actual.coordinate())) {
      errors.add(
          label
              + " coordinate changed: expected="
              + expected.coordinate()
              + ", actual="
              + actual.coordinate());
    }
    if (!expected.packaging().equals(actual.packaging())) {
      errors.add(
          label
              + " packaging changed: expected="
              + expected.packaging()
              + ", actual="
              + actual.packaging());
    }
    if (!expected.children().equals(actual.children())) {
      diffPaths(label + " children", expected.children(), actual.children(), errors);
    }
    if (!expected.dependencies().equals(actual.dependencies())) {
      diffPaths(label + " dependencies", expected.dependencies(), actual.dependencies(), errors);
    }
    if (!expected.pinnedExternal().equals(actual.pinnedExternal())) {
      diffPaths(
          label + " pinnedExternal", expected.pinnedExternal(), actual.pinnedExternal(), errors);
    }
  }

  private static void diffPaths(
      String label, Collection<Path> expected, Collection<Path> actual, List<String> errors) {
    Set<String> expectedStrings = toSortedUnixStrings(expected);
    Set<String> actualStrings = toSortedUnixStrings(actual);
    Set<String> added = new TreeSet<>(actualStrings);
    added.removeAll(expectedStrings);
    Set<String> removed = new TreeSet<>(expectedStrings);
    removed.removeAll(actualStrings);
    if (!added.isEmpty()) {
      errors.add(label + " added: " + added);
    }
    if (!removed.isEmpty()) {
      errors.add(label + " removed: " + removed);
    }
  }

  private static Set<String> toSortedUnixStrings(Collection<Path> paths) {
    Set<String> strings = new TreeSet<>();
    for (Path path : paths) {
      strings.add(ModuleDag.toUnixPathString(path));
    }
    return strings;
  }

  private static final class LoadedClosure {
    final Set<Path> visitedModuleDirs = new HashSet<>();
    final Map<Path, LoadedPom> loadedPomsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    final Map<List<String>, Path> pomFileByVersionedCoordinate = new HashMap<>();
    final Map<MavenCoordinate, Path> diskCoordinates = new HashMap<>();
    final Set<Path> missingOnDisk = new HashSet<>();
    final Set<Path> invalidChildrenModules = new HashSet<>();
  }
}

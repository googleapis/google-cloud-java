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
import com.google.cloud.tools.moduledag.PomGraphBuilder.ResolvedModels;
import com.google.cloud.tools.moduledag.PomReferenceExtractor.MonorepoReference;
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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.apache.maven.model.Model;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;

/**
 * Verifies a checked-in {@code module-dag.json} against POMs on disk (full repo or scoped to a
 * sparse target closure) and enforces acyclicity.
 */
final class DagVerifier {
  private final PomGraphBuilder graphBuilder;
  private final ModelBuilder modelBuilder;

  private enum VisitState {
    VISITING,
    VISITED
  }

  DagVerifier(PomGraphBuilder graphBuilder, ModelBuilder modelBuilder) {
    this.graphBuilder = graphBuilder;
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
    return verifyScoped(normalizedRoot, expectedDag, targetModuleDirs);
  }

  private List<String> verifyFull(Path repoRoot, ModuleDag expectedDag, String rawJson)
      throws IOException {
    ModuleDag actualDag;
    try {
      actualDag = graphBuilder.buildFull(repoRoot);
    } catch (IllegalStateException | IllegalArgumentException e) {
      return Collections.singletonList(e.getMessage());
    }

    List<String> errors = new ArrayList<>();
    Set<Path> allModuleDirs = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    allModuleDirs.addAll(expectedDag.modules().keySet());
    allModuleDirs.addAll(actualDag.modules().keySet());

    for (Path moduleDir : allModuleDirs) {
      String label = ModuleDag.displayPath(moduleDir);
      ModuleNode expectedNode = expectedDag.modules().get(moduleDir);
      ModuleNode actualNode = actualDag.modules().get(moduleDir);
      if (expectedNode == null) {
        errors.add(
            "Added module missing from DAG: " + label + " (" + actualNode.coordinate() + ")");
      } else if (actualNode == null) {
        errors.add(
            "Removed module still present in DAG: "
                + label
                + " ("
                + expectedNode.coordinate()
                + ")");
      } else if (!expectedNode.equals(actualNode)) {
        diffNode(label, expectedNode, actualNode, errors);
      }
    }

    if (errors.isEmpty() && !DagJsonCodec.toJson(actualDag).equals(rawJson)) {
      errors.add("DAG JSON formatting differs from canonical output; run `update`");
    }
    return errors;
  }

  private List<String> verifyScoped(
      Path repoRoot, ModuleDag expectedDag, Collection<Path> targetModuleDirs) throws IOException {
    List<String> errors = new ArrayList<>();
    try {
      assertAcyclic(expectedDag);
    } catch (IllegalStateException e) {
      errors.add(e.getMessage());
    }

    if (!expectedDag.modules().containsKey(ModuleDag.ROOT_MODULE_DIR)) {
      errors.add("DAG file missing root '' entry");
      return errors;
    }

    // BFS starting from targets + root pom.xml:
    // - For explicit target modules (and their submodules): recurse into declared <modules>.
    // - Always include root pom.xml (without expanding all its children) so root metadata,
    //   dependencies, and top-level <modules> additions/removals are verified.
    // - For all visited nodes: follow expected dependencies transitively and require each POM.
    MavenXpp3Reader pomReader = new MavenXpp3Reader();
    Map<Path, LoadedPom> loadedPomsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Set<Path> missingOnDisk = new HashSet<>();
    Set<Path> invalidChildrenModules = new HashSet<>();

    Deque<Path> pendingTargetDirs = new ArrayDeque<>();
    Deque<Path> pendingDependencyDirs = new ArrayDeque<>();
    Set<Path> queuedTargetDirs = new HashSet<>();
    Set<Path> visitedModuleDirs = new HashSet<>();

    for (Path rawTarget : targetModuleDirs) {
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
    if (!queuedTargetDirs.contains(ModuleDag.ROOT_MODULE_DIR)) {
      pendingDependencyDirs.addLast(ModuleDag.ROOT_MODULE_DIR);
    }

    while (!pendingTargetDirs.isEmpty() || !pendingDependencyDirs.isEmpty()) {
      boolean expandChildren = !pendingTargetDirs.isEmpty();
      Path moduleDir =
          expandChildren ? pendingTargetDirs.removeFirst() : pendingDependencyDirs.removeFirst();
      if (!visitedModuleDirs.add(moduleDir)) {
        continue;
      }

      Path pomFile = PomGraphBuilder.pomFileFor(repoRoot, moduleDir);
      if (!Files.isRegularFile(pomFile)) {
        missingOnDisk.add(moduleDir);
        String missingRelativePom =
            moduleDir.equals(ModuleDag.ROOT_MODULE_DIR)
                ? "pom.xml"
                : ModuleDag.toUnixPathString(moduleDir) + "/pom.xml";
        errors.add(
            "Incomplete sparse checkout: required module POM missing on disk: "
                + missingRelativePom);
        continue;
      }

      LoadedPom loadedPom;
      try {
        loadedPom = PomGraphBuilder.loadPom(pomReader, moduleDir, pomFile);
      } catch (IllegalStateException | IllegalArgumentException e) {
        errors.add(e.getMessage());
        continue;
      }
      loadedPomsByDir.put(moduleDir, loadedPom);

      ModuleNode expectedNode = expectedDag.modules().get(moduleDir);
      if (expectedNode == null) {
        errors.add(
            "Undeclared module on disk (missing from DAG): "
                + ModuleDag.displayPath(moduleDir)
                + " ("
                + loadedPom.coordinate
                + ")");
      } else {
        for (Path dependencyDir : expectedNode.dependencies()) {
          if (!visitedModuleDirs.contains(dependencyDir)) {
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
          invalidChildrenModules.add(moduleDir);
          errors.add(
              "Invalid <module> in " + ModuleDag.displayPath(moduleDir) + ": " + e.getMessage());
        }
      }
    }

    // If any required closure POM is absent on disk, stop before building effective models so
    // missing parents/BOMs do not emit misleading cascading diff errors.
    if (!missingOnDisk.isEmpty()) {
      return errors;
    }

    ResolvedModels resolved =
        PomGraphBuilder.resolveEffectiveModels(loadedPomsByDir, modelBuilder, errors);
    Map<MavenCoordinate, Path> knownModuleDirsByCoordinate = expectedDag.moduleDirByCoordinate();
    Map<Path, String> onDiskVersionByDir = new HashMap<>(resolved.effectiveVersionByDir);

    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      ModuleNode expectedNode = expectedDag.modules().get(loadedPom.moduleDir);
      Model effectiveModel = resolved.effectiveModelsByDir.get(loadedPom.moduleDir);
      if (expectedNode == null
          || effectiveModel == null
          || invalidChildrenModules.contains(loadedPom.moduleDir)) {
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

      Model parentEffectiveModel =
          PomGraphBuilder.findParentEffectiveModel(
              loadedPom.rawModel, knownModuleDirsByCoordinate, resolved.effectiveModelsByDir);

      Set<Path> observedDependencies = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      Set<Path> observedPinned = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      List<MonorepoReference> references;
      try {
        references =
            PomReferenceExtractor.collectDirectReferences(
                loadedPom.moduleDir,
                loadedPom.rawModel,
                effectiveModel,
                parentEffectiveModel,
                knownModuleDirsByCoordinate,
                resolved.effectiveModelsByDir,
                modelBuilder,
                resolved.modelResolver,
                resolved.modelCache);
      } catch (IllegalStateException | IllegalArgumentException e) {
        errors.add(e.getMessage());
        continue;
      }

      for (MonorepoReference reference : references) {
        Path targetModuleDir = reference.targetModuleDir;
        String onDiskVersion;
        try {
          onDiskVersion =
              resolveOnDiskVersionIfPresent(
                  repoRoot, pomReader, targetModuleDir, onDiskVersionByDir, resolved);
        } catch (IllegalStateException | IllegalArgumentException e) {
          errors.add(e.getMessage());
          continue;
        }
        if (onDiskVersion != null) {
          if (reference.resolvedVersion != null
              && reference.resolvedVersion.equals(onDiskVersion)) {
            observedDependencies.add(targetModuleDir);
          } else {
            observedPinned.add(targetModuleDir);
          }
        } else if (expectedNode.pinnedExternal().contains(targetModuleDir)) {
          // On a sparse checkout, pinnedExternal target POMs are intentionally absent on disk;
          // full `verify` catches pinnedExternal -> dependency transitions for un-checked-out dirs.
          observedPinned.add(targetModuleDir);
        } else {
          errors.add(
              "Undeclared monorepo dependency in "
                  + ModuleDag.displayPath(loadedPom.moduleDir)
                  + " -("
                  + reference.kind.name().toLowerCase(Locale.ROOT)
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

    return errors;
  }

  private String resolveOnDiskVersionIfPresent(
      Path repoRoot,
      MavenXpp3Reader pomReader,
      Path targetModuleDir,
      Map<Path, String> onDiskVersionByDir,
      ResolvedModels resolved)
      throws IOException {
    if (onDiskVersionByDir.containsKey(targetModuleDir)) {
      return onDiskVersionByDir.get(targetModuleDir);
    }
    Path targetPomFile = PomGraphBuilder.pomFileFor(repoRoot, targetModuleDir);
    if (!Files.isRegularFile(targetPomFile)) {
      return null;
    }
    LoadedPom targetPom = PomGraphBuilder.loadPom(pomReader, targetModuleDir, targetPomFile);
    String version = targetPom.version;
    if (PomGraphBuilder.hasPlaceholder(version)) {
      Model effectiveTarget =
          PomReferenceExtractor.buildEffectiveModel(
              modelBuilder, targetPomFile, resolved.modelResolver, new InMemoryModelCache());
      version = effectiveTarget.getVersion();
    }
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
        VisitState dependencyState = visitStates.get(dependencyDir);
        if (dependencyState == VisitState.VISITING) {
          int cycleStartIndex = currentPath.indexOf(dependencyDir);
          List<String> cycle = new ArrayList<>();
          for (int i = cycleStartIndex; i < currentPath.size(); i++) {
            cycle.add(ModuleDag.displayPath(currentPath.get(i)));
          }
          cycle.add(ModuleDag.displayPath(dependencyDir));
          throw new IllegalStateException("Cycle detected in module DAG: " + cycle);
        }
        if (dependencyState == null) {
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
}

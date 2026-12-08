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
import com.google.cloud.tools.moduledag.OfflineModelResolver.VersionedCoordinate;
import com.google.cloud.tools.moduledag.PomReferenceExtractor.MonorepoReference;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.apache.maven.model.Model;
import org.apache.maven.model.Parent;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.interpolation.PrefixedObjectValueSource;
import org.codehaus.plexus.interpolation.PropertiesBasedValueSource;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;

/**
 * Offline Maven POM graph builder and verifier backed by {@code maven-model-builder}.
 *
 * <p>Resolves parent inheritance, property interpolation, and monorepo BOM imports without network
 * or {@code ~/.m2} access by serving monorepo POMs from disk and lightweight stubs for external
 * BOMs/parents. Reactor child discovery reads top-level {@code <project>/<modules>} declarations.
 */
public final class PomGraphBuilder {
  private final ModelBuilder modelBuilder = PomReferenceExtractor.createOfflineModelBuilder();

  /** Builds the complete monorepo {@link ModuleDag} starting from {@code <repoRoot>/pom.xml}. */
  public ModuleDag buildFull(Path repoRoot) throws IOException {
    Path normalizedRoot = repoRoot.toAbsolutePath().normalize();
    MavenXpp3Reader pomReader = new MavenXpp3Reader();

    Map<Path, LoadedPom> loadedPomsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Deque<Path> pendingModuleDirs = new ArrayDeque<>();
    Set<Path> discoveredModuleDirs = new HashSet<>();
    pendingModuleDirs.addLast(ModuleDag.ROOT_MODULE_DIR);
    discoveredModuleDirs.add(ModuleDag.ROOT_MODULE_DIR);

    while (!pendingModuleDirs.isEmpty()) {
      Path moduleDir = pendingModuleDirs.removeFirst();
      Path pomFile = pomFileFor(normalizedRoot, moduleDir);
      if (!Files.isRegularFile(pomFile)) {
        throw new IllegalStateException("Missing declared module POM: " + pomFile);
      }
      LoadedPom loadedPom = loadPom(pomReader, moduleDir, pomFile);
      loadedPomsByDir.put(moduleDir, loadedPom);

      for (Path childModuleDir : declaredChildren(normalizedRoot, moduleDir, loadedPom.rawModel)) {
        if (discoveredModuleDirs.add(childModuleDir)) {
          pendingModuleDirs.addLast(childModuleDir);
        }
      }
    }

    ResolvedModels resolved = resolveEffectiveModels(loadedPomsByDir, modelBuilder, null);

    Map<Path, ModuleNode> nodesByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      Model effectiveModel = resolved.effectiveModelsByDir.get(loadedPom.moduleDir);
      Model parentEffectiveModel =
          findParentEffectiveModel(
              loadedPom.rawModel, resolved.moduleDirByCoordinate, resolved.effectiveModelsByDir);
      List<Path> children =
          declaredChildren(normalizedRoot, loadedPom.moduleDir, loadedPom.rawModel);

      Set<Path> dependencies = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      Set<Path> pinnedExternal = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      for (MonorepoReference reference :
          PomReferenceExtractor.collectDirectReferences(
              loadedPom.moduleDir,
              loadedPom.rawModel,
              effectiveModel,
              parentEffectiveModel,
              resolved.moduleDirByCoordinate,
              resolved.effectiveModelsByDir,
              modelBuilder,
              resolved.modelResolver,
              resolved.modelCache)) {
        String monorepoVersion = resolved.effectiveVersionByDir.get(reference.targetModuleDir);
        if (reference.resolvedVersion != null
            && reference.resolvedVersion.equals(monorepoVersion)) {
          dependencies.add(reference.targetModuleDir);
        } else {
          pinnedExternal.add(reference.targetModuleDir);
        }
      }

      nodesByDir.put(
          loadedPom.moduleDir,
          createModuleNode(
              loadedPom.moduleDir, effectiveModel, children, dependencies, pinnedExternal));
    }

    ModuleDag dag = new ModuleDag(nodesByDir);
    DagVerifier.assertAcyclic(dag);
    return dag;
  }

  /**
   * Verifies {@code dagFile} against POMs on disk.
   *
   * <p>When {@code targetModuleDirs} is empty, performs full-repo verification starting from root
   * {@link ModuleDag#ROOT_MODULE_DIR} (requiring every declared module on disk and exact JSON
   * equality). When {@code targetModuleDirs} is non-empty, starts BFS from those target modules and
   * verifies their transitive closure on disk (works on sparse checkouts).
   *
   * @return list of human-readable verification errors (empty if valid).
   */
  public List<String> verify(Path repoRoot, Path dagFile, Collection<Path> targetModuleDirs)
      throws IOException {
    return new DagVerifier(this, modelBuilder).verify(repoRoot, dagFile, targetModuleDirs);
  }

  /**
   * Writes a sparse root aggregator POM copied from {@code <repoRoot>/pom.xml}, retaining only
   * {@code <project>/<modules>} declarations whose top-level directory is in {@code
   * keepTopLevelDirs}.
   */
  public static void writeSparsePom(Path repoRoot, Path outputPom, Set<Path> keepTopLevelDirs)
      throws IOException {
    SparsePomWriter.write(repoRoot, outputPom, keepTopLevelDirs);
  }

  /**
   * Builds effective models for all loaded POMs, first pre-resolving any POMs whose raw coordinate
   * or version still contains {@code ${...}} (e.g. parent-defined version properties) so dependent
   * POMs and BOM imports find them by exact resolved coordinate.
   *
   * @param errorSink if non-null, per-POM errors are appended instead of aborting immediately.
   */
  static ResolvedModels resolveEffectiveModels(
      Map<Path, LoadedPom> loadedPomsByDir, ModelBuilder modelBuilder, List<String> errorSink) {
    Map<VersionedCoordinate, Path> pomFileByVersionedCoordinate = new HashMap<>();
    List<LoadedPom> deferredPoms = new ArrayList<>();
    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      if (hasPlaceholder(loadedPom.coordinate) || hasPlaceholder(loadedPom.version)) {
        deferredPoms.add(loadedPom);
      } else {
        pomFileByVersionedCoordinate.put(loadedPom.versionedCoordinate(), loadedPom.pomFile);
      }
    }

    OfflineModelResolver modelResolver = new OfflineModelResolver(pomFileByVersionedCoordinate);

    // Pre-resolve POMs with parent-inherited property placeholders in coordinate/version before
    // resolving consumers that import them as BOMs or inherit from them without <relativePath>.
    // Use a fresh throwaway ModelCache per iteration and do NOT keep these preliminary effective
    // models, so early stubbed lookups cannot poison later iterations or the main pass.
    while (!deferredPoms.isEmpty()) {
      boolean madeProgress = false;
      ModelCache iterationCache = new InMemoryModelCache();
      Iterator<LoadedPom> iterator = deferredPoms.iterator();
      while (iterator.hasNext()) {
        LoadedPom candidate = iterator.next();
        try {
          Model effectiveModel =
              PomReferenceExtractor.buildEffectiveModel(
                  modelBuilder, candidate.pomFile, modelResolver, iterationCache);
          if (!hasPlaceholder(effectiveModel.getGroupId())
              && !hasPlaceholder(effectiveModel.getArtifactId())
              && !hasPlaceholder(effectiveModel.getVersion())) {
            MavenCoordinate resolvedCoord =
                new MavenCoordinate(effectiveModel.getGroupId(), effectiveModel.getArtifactId());
            modelResolver.register(
                new VersionedCoordinate(resolvedCoord, effectiveModel.getVersion()),
                candidate.pomFile);
            iterator.remove();
            madeProgress = true;
          }
        } catch (IllegalStateException ignored) {
          // Will be retried after other deferred POMs resolve, or reported in the main loop below.
        }
      }
      if (!madeProgress) {
        break;
      }
    }

    ModelCache modelCache = new InMemoryModelCache();
    Map<Path, Model> effectiveModelsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Map<MavenCoordinate, Path> moduleDirByCoordinate = new HashMap<>();
    Map<Path, String> effectiveVersionByDir = new HashMap<>();
    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      Model effectiveModel;
      try {
        effectiveModel =
            PomReferenceExtractor.buildEffectiveModel(
                modelBuilder, loadedPom.pomFile, modelResolver, modelCache);
        effectiveModelsByDir.put(loadedPom.moduleDir, effectiveModel);
      } catch (IllegalStateException e) {
        if (errorSink != null) {
          errorSink.add(e.getMessage());
          continue;
        }
        throw e;
      }

      MavenCoordinate effectiveCoordinate =
          new MavenCoordinate(effectiveModel.getGroupId(), effectiveModel.getArtifactId());
      Path existingDir = moduleDirByCoordinate.put(effectiveCoordinate, loadedPom.moduleDir);
      if (existingDir != null) {
        String duplicateMessage =
            "Duplicate Maven coordinate "
                + effectiveCoordinate
                + " at "
                + ModuleDag.displayPath(existingDir)
                + " and "
                + ModuleDag.displayPath(loadedPom.moduleDir);
        if (errorSink != null) {
          errorSink.add(duplicateMessage);
        } else {
          throw new IllegalStateException(duplicateMessage);
        }
      }
      effectiveVersionByDir.put(loadedPom.moduleDir, effectiveModel.getVersion());
      modelResolver.register(
          new VersionedCoordinate(effectiveCoordinate, effectiveModel.getVersion()),
          loadedPom.pomFile);
    }

    return new ResolvedModels(
        modelCache,
        modelResolver,
        effectiveModelsByDir,
        moduleDirByCoordinate,
        effectiveVersionByDir);
  }

  static Model findParentEffectiveModel(
      Model rawModel,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      Map<Path, Model> effectiveModelsByDir) {
    Parent parent = rawModel.getParent();
    if (parent == null
        || parent.getGroupId() == null
        || parent.getGroupId().trim().isEmpty()
        || parent.getArtifactId() == null
        || parent.getArtifactId().trim().isEmpty()) {
      return null;
    }
    Path parentDir =
        moduleDirByCoordinate.get(new MavenCoordinate(parent.getGroupId(), parent.getArtifactId()));
    return parentDir == null ? null : effectiveModelsByDir.get(parentDir);
  }

  static ModuleNode createModuleNode(
      Path moduleDir,
      Model effectiveModel,
      List<Path> children,
      Set<Path> dependencies,
      Set<Path> pinnedExternal) {
    MavenCoordinate coordinate =
        new MavenCoordinate(effectiveModel.getGroupId(), effectiveModel.getArtifactId());
    String packaging =
        effectiveModel.getPackaging() == null ? "jar" : effectiveModel.getPackaging();
    return new ModuleNode(moduleDir, coordinate, packaging, children, dependencies, pinnedExternal);
  }

  static Path pomFileFor(Path repoRoot, Path moduleDir) {
    return repoRoot.resolve(moduleDir).resolve("pom.xml");
  }

  static LoadedPom loadPom(MavenXpp3Reader reader, Path moduleDir, Path pomFile)
      throws IOException {
    Model rawModel = readRawPom(reader, pomFile);
    StringSearchInterpolator rawInterpolator = createRawInterpolator(rawModel);
    MavenCoordinate coordinate = coordinateOf(rawModel, rawInterpolator, pomFile);
    String version = versionOf(rawModel, rawInterpolator);
    return new LoadedPom(moduleDir, pomFile, rawModel, coordinate, version);
  }

  private static Model readRawPom(MavenXpp3Reader reader, Path pomFile) throws IOException {
    try (InputStream input = Files.newInputStream(pomFile)) {
      return reader.read(input);
    } catch (XmlPullParserException e) {
      throw new IOException("Failed to parse XML in " + pomFile, e);
    }
  }

  static List<Path> declaredChildren(Path repoRoot, Path moduleDir, Model rawModel) {
    Set<Path> uniqueChildren = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Path baseDir = repoRoot.resolve(moduleDir);
    for (String child : rawModel.getModules()) {
      String normalizedChild = child.trim().replace('\\', '/');
      Path childDir = baseDir.resolve(normalizedChild).normalize();
      Path relativeChildDir = ModuleDag.normalizeModuleDir(repoRoot.relativize(childDir));
      uniqueChildren.add(relativeChildDir);
    }
    return new ArrayList<>(uniqueChildren);
  }

  private static StringSearchInterpolator createRawInterpolator(Model rawModel) {
    StringSearchInterpolator interpolator = new StringSearchInterpolator();
    if (rawModel.getProperties() != null) {
      interpolator.addValueSource(new PropertiesBasedValueSource(rawModel.getProperties()));
    }
    interpolator.addValueSource(
        new PrefixedObjectValueSource(Arrays.asList("project.", "pom."), rawModel, false));
    if (rawModel.getParent() != null) {
      interpolator.addValueSource(
          new PrefixedObjectValueSource(Arrays.asList("parent."), rawModel.getParent(), false));
    }
    return interpolator;
  }

  private static MavenCoordinate coordinateOf(
      Model rawModel, StringSearchInterpolator rawInterpolator, Path pomFile) {
    String groupId = PomReferenceExtractor.interpolate(rawInterpolator, rawModel.getGroupId());
    if ((groupId == null || groupId.isEmpty()) && rawModel.getParent() != null) {
      groupId =
          PomReferenceExtractor.interpolate(rawInterpolator, rawModel.getParent().getGroupId());
    }
    String artifactId =
        PomReferenceExtractor.interpolate(rawInterpolator, rawModel.getArtifactId());
    if (groupId == null || groupId.isEmpty() || artifactId == null || artifactId.isEmpty()) {
      throw new IllegalStateException("Missing groupId or artifactId in " + pomFile);
    }
    return new MavenCoordinate(groupId, artifactId);
  }

  private static String versionOf(Model rawModel, StringSearchInterpolator rawInterpolator) {
    String version = PomReferenceExtractor.interpolate(rawInterpolator, rawModel.getVersion());
    if ((version == null || version.isEmpty()) && rawModel.getParent() != null) {
      version =
          PomReferenceExtractor.interpolate(rawInterpolator, rawModel.getParent().getVersion());
    }
    return version;
  }

  static boolean hasPlaceholder(MavenCoordinate coordinate) {
    return hasPlaceholder(coordinate.groupId()) || hasPlaceholder(coordinate.artifactId());
  }

  static boolean hasPlaceholder(String value) {
    return value == null || value.contains("${");
  }

  static final class ResolvedModels {
    final ModelCache modelCache;
    final OfflineModelResolver modelResolver;
    final Map<Path, Model> effectiveModelsByDir;
    final Map<MavenCoordinate, Path> moduleDirByCoordinate;
    final Map<Path, String> effectiveVersionByDir;

    ResolvedModels(
        ModelCache modelCache,
        OfflineModelResolver modelResolver,
        Map<Path, Model> effectiveModelsByDir,
        Map<MavenCoordinate, Path> moduleDirByCoordinate,
        Map<Path, String> effectiveVersionByDir) {
      this.modelCache = modelCache;
      this.modelResolver = modelResolver;
      this.effectiveModelsByDir = effectiveModelsByDir;
      this.moduleDirByCoordinate = moduleDirByCoordinate;
      this.effectiveVersionByDir = effectiveVersionByDir;
    }
  }

  static final class LoadedPom {
    final Path moduleDir;
    final Path pomFile;
    final Model rawModel;
    final MavenCoordinate coordinate;
    final String version;

    LoadedPom(
        Path moduleDir, Path pomFile, Model rawModel, MavenCoordinate coordinate, String version) {
      this.moduleDir = moduleDir;
      this.pomFile = pomFile;
      this.rawModel = rawModel;
      this.coordinate = coordinate;
      this.version = version;
    }

    VersionedCoordinate versionedCoordinate() {
      return new VersionedCoordinate(coordinate, version);
    }
  }
}

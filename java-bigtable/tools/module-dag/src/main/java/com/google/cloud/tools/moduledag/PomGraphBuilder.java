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
import com.google.cloud.tools.moduledag.model.MavenCoordinate;
import com.google.cloud.tools.moduledag.model.ModuleDag;
import com.google.cloud.tools.moduledag.model.ModuleNode;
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
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.apache.maven.model.Build;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Extension;
import org.apache.maven.model.Model;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.Profile;
import org.apache.maven.model.building.DefaultModelBuildingRequest;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelBuildingException;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.codehaus.plexus.interpolation.PrefixedObjectValueSource;
import org.codehaus.plexus.interpolation.PropertiesBasedValueSource;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;

/**
 * Offline Maven POM graph builder and verifier backed by {@code maven-model-builder}.
 *
 * <p>Resolves parent inheritance, property interpolation, and monorepo BOM imports without network
 * or {@code ~/.m2} access. Reactor discovery follows top-level {@code <project>/<modules>}
 * declarations.
 */
public final class PomGraphBuilder {
  private static final String DEFAULT_PLUGIN_GROUP_ID = "org.apache.maven.plugins";

  private final ModelBuilder modelBuilder = OfflineModelResolver.createOfflineModelBuilder();

  /** Builds the complete monorepo {@link ModuleDag} starting from {@code <repoRoot>/pom.xml}. */
  public ModuleDag buildFull(Path repoRoot) throws IOException {
    Path normalizedRoot = repoRoot.toAbsolutePath().normalize();
    MavenXpp3Reader pomReader = new MavenXpp3Reader();

    Map<Path, LoadedPom> loadedPomsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Map<MavenCoordinate, Path> moduleDirByCoordinate = new HashMap<>();
    Map<List<String>, Path> pomFileByVersionedCoordinate = new HashMap<>();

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

      Path existingDir = moduleDirByCoordinate.put(loadedPom.coordinate, moduleDir);
      if (existingDir != null) {
        throw new IllegalStateException(
            "Duplicate Maven coordinate "
                + loadedPom.coordinate
                + " at "
                + ModuleDag.displayPath(existingDir)
                + " and "
                + ModuleDag.displayPath(moduleDir));
      }
      pomFileByVersionedCoordinate.put(loadedPom.versionedKey(), pomFile);

      for (Path childDir : declaredChildren(normalizedRoot, moduleDir, loadedPom.rawModel)) {
        if (discoveredModuleDirs.add(childDir)) {
          pendingModuleDirs.addLast(childDir);
        }
      }
    }

    ModelCache modelCache = new InMemoryModelCache();
    OfflineModelResolver modelResolver = new OfflineModelResolver(pomFileByVersionedCoordinate);
    Map<Path, Model> effectiveModelsByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Map<Path, String> effectiveVersionByDir = new HashMap<>();
    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      Model effectiveModel =
          buildEffectiveModel(modelBuilder, loadedPom.pomFile, modelResolver, modelCache);
      effectiveModelsByDir.put(loadedPom.moduleDir, effectiveModel);
      effectiveVersionByDir.put(loadedPom.moduleDir, effectiveModel.getVersion());
    }

    Map<Path, ModuleNode> nodesByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (LoadedPom loadedPom : loadedPomsByDir.values()) {
      Model effectiveModel = effectiveModelsByDir.get(loadedPom.moduleDir);
      List<Path> children =
          declaredChildren(normalizedRoot, loadedPom.moduleDir, loadedPom.rawModel);

      Set<Path> dependencies = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      Set<Path> pinnedExternal = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
      for (MonorepoReference ref :
          collectDirectReferences(
              loadedPom.moduleDir, loadedPom.rawModel, effectiveModel, moduleDirByCoordinate)) {
        if (ref.resolvedVersion != null
            && ref.resolvedVersion.equals(effectiveVersionByDir.get(ref.targetModuleDir))) {
          dependencies.add(ref.targetModuleDir);
        } else {
          pinnedExternal.add(ref.targetModuleDir);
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
   * Verifies {@code dagFile} against POMs on disk (full repo if {@code targetModuleDirs} is empty,
   * or target closure on sparse checkouts when non-empty).
   */
  public List<String> verify(Path repoRoot, Path dagFile, Collection<Path> targetModuleDirs)
      throws IOException {
    return new DagVerifier(modelBuilder).verify(repoRoot, dagFile, targetModuleDirs);
  }

  /** Writes a sparse root aggregator POM retaining only {@code keepTopLevelDirs}. */
  public static void writeSparsePom(Path repoRoot, Path outputPom, Set<Path> keepTopLevelDirs)
      throws IOException {
    SparsePomWriter.write(repoRoot, outputPom, keepTopLevelDirs);
  }

  static Model buildEffectiveModel(
      ModelBuilder modelBuilder,
      Path pomFile,
      OfflineModelResolver modelResolver,
      ModelCache modelCache) {
    DefaultModelBuildingRequest request = new DefaultModelBuildingRequest();
    request.setPomFile(pomFile.toFile());
    request.setValidationLevel(ModelBuildingRequest.VALIDATION_LEVEL_MINIMAL);
    request.setProcessPlugins(false);
    request.setTwoPhaseBuilding(false);
    request.setSystemProperties(new Properties());
    request.setModelResolver(modelResolver);
    request.setModelCache(modelCache);
    try {
      return modelBuilder.build(request).getEffectiveModel();
    } catch (ModelBuildingException e) {
      StringBuilder details = new StringBuilder();
      for (ModelProblem problem : e.getProblems()) {
        if (problem.getSeverity() != ModelProblem.Severity.WARNING) {
          if (details.length() > 0) {
            details.append("; ");
          }
          details.append(problem.getSeverity()).append(": ").append(problem.getMessage());
        }
      }
      throw new IllegalStateException(
          "Failed to build effective Maven model for "
              + pomFile
              + (details.length() > 0 ? " (" + details + ")" : ""),
          e);
    }
  }

  static List<MonorepoReference> collectDirectReferences(
      Path selfModuleDir,
      Model rawModel,
      Model effectiveModel,
      Map<MavenCoordinate, Path> moduleDirByCoordinate) {
    return new ReferenceCollector(selfModuleDir, effectiveModel, moduleDirByCoordinate)
        .collect(rawModel);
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
    Model rawModel;
    try (InputStream input = Files.newInputStream(pomFile)) {
      rawModel = reader.read(input);
    } catch (XmlPullParserException e) {
      throw new IOException("Failed to parse XML in " + pomFile, e);
    }
    StringSearchInterpolator interpolator = createInterpolator(rawModel, null);
    String groupId = interpolate(interpolator, rawModel.getGroupId());
    if (isBlank(groupId) && rawModel.getParent() != null) {
      groupId = interpolate(interpolator, rawModel.getParent().getGroupId());
    }
    String artifactId = interpolate(interpolator, rawModel.getArtifactId());
    if (isBlank(groupId) || isBlank(artifactId)) {
      throw new IllegalStateException("Missing groupId or artifactId in " + pomFile);
    }
    String version = interpolate(interpolator, rawModel.getVersion());
    if (isBlank(version) && rawModel.getParent() != null) {
      version = interpolate(interpolator, rawModel.getParent().getVersion());
    }
    return new LoadedPom(
        moduleDir, pomFile, rawModel, new MavenCoordinate(groupId, artifactId), version);
  }

  static List<Path> declaredChildren(Path repoRoot, Path moduleDir, Model rawModel) {
    Set<Path> uniqueChildren = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    Path baseDir = repoRoot.resolve(moduleDir);
    for (String child : rawModel.getModules()) {
      Path childDir = baseDir.resolve(child.trim().replace('\\', '/')).normalize();
      uniqueChildren.add(ModuleDag.normalizeModuleDir(repoRoot.relativize(childDir)));
    }
    return new ArrayList<>(uniqueChildren);
  }

  private static StringSearchInterpolator createInterpolator(
      Model model, Properties overrideProperties) {
    StringSearchInterpolator interpolator = new StringSearchInterpolator();
    if (overrideProperties != null && !overrideProperties.isEmpty()) {
      interpolator.addValueSource(new PropertiesBasedValueSource(overrideProperties));
    }
    if (model.getProperties() != null) {
      interpolator.addValueSource(new PropertiesBasedValueSource(model.getProperties()));
    }
    interpolator.addValueSource(
        new PrefixedObjectValueSource(Arrays.asList("project.", "pom."), model, false));
    if (model.getParent() != null) {
      interpolator.addValueSource(
          new PrefixedObjectValueSource(Arrays.asList("parent."), model.getParent(), false));
    }
    interpolator.setCacheAnswers(true);
    return interpolator;
  }

  private static String interpolate(StringSearchInterpolator interpolator, String value) {
    if (value == null || !value.contains("${")) {
      return value;
    }
    try {
      return interpolator.interpolate(value);
    } catch (InterpolationException e) {
      throw new IllegalStateException(
          "Failed to interpolate Maven expression '" + value + "': " + e.getMessage(), e);
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  /**
   * Collects direct intra-monorepo references from a raw POM using its resolved effective model.
   */
  private static final class ReferenceCollector {
    private final Path selfModuleDir;
    private final Model effectiveModel;
    private final Map<MavenCoordinate, Path> moduleDirByCoordinate;
    private final Map<List<String>, String> managedVersions = new HashMap<>();
    private final Map<MavenCoordinate, String> managedPluginVersions = new HashMap<>();
    private final List<MonorepoReference> references = new ArrayList<>();

    ReferenceCollector(
        Path selfModuleDir,
        Model effectiveModel,
        Map<MavenCoordinate, Path> moduleDirByCoordinate) {
      this.selfModuleDir = selfModuleDir;
      this.effectiveModel = effectiveModel;
      this.moduleDirByCoordinate = moduleDirByCoordinate;

      DependencyManagement dependencyManagement = effectiveModel.getDependencyManagement();
      if (dependencyManagement != null && dependencyManagement.getDependencies() != null) {
        for (Dependency dependency : dependencyManagement.getDependencies()) {
          if (!isBlank(dependency.getGroupId())
              && !isBlank(dependency.getArtifactId())
              && !isBlank(dependency.getVersion())) {
            managedVersions.putIfAbsent(
                managementKey(
                    dependency.getGroupId(),
                    dependency.getArtifactId(),
                    dependency.getType(),
                    dependency.getClassifier()),
                dependency.getVersion());
          }
        }
      }
      Build build = effectiveModel.getBuild();
      if (build != null
          && build.getPluginManagement() != null
          && build.getPluginManagement().getPlugins() != null) {
        StringSearchInterpolator baseInterpolator = createInterpolator(effectiveModel, null);
        for (Plugin plugin : build.getPluginManagement().getPlugins()) {
          String groupId =
              isBlank(plugin.getGroupId())
                  ? DEFAULT_PLUGIN_GROUP_ID
                  : interpolate(baseInterpolator, plugin.getGroupId());
          String artifactId = interpolate(baseInterpolator, plugin.getArtifactId());
          String version = interpolate(baseInterpolator, plugin.getVersion());
          if (!isBlank(groupId) && !isBlank(artifactId) && !isBlank(version)) {
            managedPluginVersions.putIfAbsent(new MavenCoordinate(groupId, artifactId), version);
          }
        }
      }
    }

    List<MonorepoReference> collect(Model rawModel) {
      StringSearchInterpolator baseInterpolator = createInterpolator(effectiveModel, null);
      if (rawModel.getParent() != null) {
        Parent parent = rawModel.getParent();
        addIfMonorepo(
            interpolate(baseInterpolator, parent.getGroupId()),
            interpolate(baseInterpolator, parent.getArtifactId()),
            interpolate(baseInterpolator, parent.getVersion()),
            "parent");
      }
      collectBoms(rawModel.getDependencyManagement(), baseInterpolator);
      collectDependencies(rawModel.getDependencies(), baseInterpolator);
      collectBuild(rawModel.getBuild(), baseInterpolator);

      if (rawModel.getProfiles() != null) {
        for (Profile profile : rawModel.getProfiles()) {
          StringSearchInterpolator profileInterpolator =
              createInterpolator(effectiveModel, profile.getProperties());
          collectBoms(profile.getDependencyManagement(), profileInterpolator);
          collectDependencies(profile.getDependencies(), profileInterpolator);
          collectPlugins(profile.getBuild(), profileInterpolator);
        }
      }
      return references;
    }

    private void collectBoms(
        DependencyManagement dependencyManagement, StringSearchInterpolator interpolator) {
      if (dependencyManagement == null || dependencyManagement.getDependencies() == null) {
        return;
      }
      for (Dependency dependency : dependencyManagement.getDependencies()) {
        if ("pom".equals(dependency.getType()) && "import".equals(dependency.getScope())) {
          addIfMonorepo(
              interpolate(interpolator, dependency.getGroupId()),
              interpolate(interpolator, dependency.getArtifactId()),
              interpolate(interpolator, dependency.getVersion()),
              "bom");
        }
      }
    }

    private void collectDependencies(
        List<Dependency> dependencies, StringSearchInterpolator interpolator) {
      if (dependencies == null) {
        return;
      }
      for (Dependency dependency : dependencies) {
        String groupId = interpolate(interpolator, dependency.getGroupId());
        String artifactId = interpolate(interpolator, dependency.getArtifactId());
        if (isBlank(groupId) || isBlank(artifactId)) {
          continue;
        }
        String explicitVersion = interpolate(interpolator, dependency.getVersion());
        String version =
            !isBlank(explicitVersion)
                ? explicitVersion
                : managedVersions.get(
                    managementKey(
                        groupId,
                        artifactId,
                        interpolate(interpolator, dependency.getType()),
                        interpolate(interpolator, dependency.getClassifier())));
        addIfMonorepo(groupId, artifactId, version, "dependency");
      }
    }

    private void collectBuild(Build build, StringSearchInterpolator interpolator) {
      if (build == null) {
        return;
      }
      collectPlugins(build, interpolator);
      if (build.getExtensions() != null) {
        for (Extension extension : build.getExtensions()) {
          addIfMonorepo(
              interpolate(interpolator, extension.getGroupId()),
              interpolate(interpolator, extension.getArtifactId()),
              interpolate(interpolator, extension.getVersion()),
              "extension");
        }
      }
    }

    private void collectPlugins(BuildBase build, StringSearchInterpolator interpolator) {
      if (build == null || build.getPlugins() == null) {
        return;
      }
      for (Plugin plugin : build.getPlugins()) {
        String groupId =
            isBlank(plugin.getGroupId())
                ? DEFAULT_PLUGIN_GROUP_ID
                : interpolate(interpolator, plugin.getGroupId());
        String artifactId = interpolate(interpolator, plugin.getArtifactId());
        if (isBlank(groupId) || isBlank(artifactId)) {
          continue;
        }
        String explicitVersion = interpolate(interpolator, plugin.getVersion());
        String version =
            !isBlank(explicitVersion)
                ? explicitVersion
                : managedPluginVersions.get(new MavenCoordinate(groupId, artifactId));
        addIfMonorepo(groupId, artifactId, version, "plugin");
        if (plugin.getDependencies() != null) {
          for (Dependency dependency : plugin.getDependencies()) {
            addIfMonorepo(
                interpolate(interpolator, dependency.getGroupId()),
                interpolate(interpolator, dependency.getArtifactId()),
                interpolate(interpolator, dependency.getVersion()),
                "dependency");
          }
        }
      }
    }

    private void addIfMonorepo(String groupId, String artifactId, String version, String kind) {
      if (isBlank(groupId) || isBlank(artifactId)) {
        return;
      }
      Path targetDir = moduleDirByCoordinate.get(new MavenCoordinate(groupId, artifactId));
      if (targetDir != null && !targetDir.equals(selfModuleDir)) {
        references.add(new MonorepoReference(targetDir, version, kind));
      }
    }

    private static List<String> managementKey(
        String groupId, String artifactId, String type, String classifier) {
      return Arrays.asList(
          groupId, artifactId, isBlank(type) ? "jar" : type, classifier == null ? "" : classifier);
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

    List<String> versionedKey() {
      return OfflineModelResolver.versionedKey(coordinate, version);
    }
  }

  static final class MonorepoReference {
    final Path targetModuleDir;
    final String resolvedVersion;
    final String kind;

    MonorepoReference(Path targetModuleDir, String resolvedVersion, String kind) {
      this.targetModuleDir = targetModuleDir;
      this.resolvedVersion = resolvedVersion;
      this.kind = kind;
    }
  }
}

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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import org.apache.maven.model.Build;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Extension;
import org.apache.maven.model.Model;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Profile;
import org.apache.maven.model.building.DefaultModelBuilderFactory;
import org.apache.maven.model.building.DefaultModelBuildingRequest;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelBuildingException;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.profile.ProfileSelector;
import org.apache.maven.model.validation.DefaultModelValidator;
import org.apache.maven.model.validation.ModelValidator;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.codehaus.plexus.interpolation.PrefixedObjectValueSource;
import org.codehaus.plexus.interpolation.PropertiesBasedValueSource;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;

/**
 * Builds effective Maven models deterministically offline and extracts direct intra-monorepo
 * references (parents, BOM imports, dependencies, active/inactive profiles, plugins, extensions).
 */
final class PomReferenceExtractor {
  private static final String DEFAULT_PLUGIN_GROUP_ID = "org.apache.maven.plugins";
  private static final String DEFAULT_DEPENDENCY_TYPE = "jar";

  private PomReferenceExtractor() {}

  enum ReferenceKind {
    PARENT,
    BOM,
    DEPENDENCY,
    PLUGIN,
    EXTENSION
  }

  static final class MonorepoReference {
    final Path targetModuleDir;
    final String resolvedVersion;
    final ReferenceKind kind;

    MonorepoReference(Path targetModuleDir, String resolvedVersion, ReferenceKind kind) {
      this.targetModuleDir = targetModuleDir;
      this.resolvedVersion = resolvedVersion;
      this.kind = kind;
    }
  }

  /**
   * Creates a {@link ModelBuilder} configured for deterministic offline graph extraction:
   *
   * <ul>
   *   <li>Disables {@code validateDependencyVersion} so unversioned external dependencies (whose
   *       versions live in stubbed external BOMs) do not abort effective-model building or cause
   *       {@code importDependencyManagement} to discard an imported monorepo BOM.
   *   <li>Disables automatic profile activation so effective models represent the pure base POM
   *       independent of host JDK/OS; all {@code <profiles>} are evaluated explicitly below.
   * </ul>
   */
  static ModelBuilder createOfflineModelBuilder() {
    return new DefaultModelBuilderFactory() {
      @Override
      protected ModelValidator newModelValidator() {
        return new DefaultModelValidator(newModelVersionPropertiesProcessor()) {
          @Override
          protected void validateDependencyVersion(
              org.apache.maven.model.building.ModelProblemCollector problems,
              Dependency dependency,
              String prefix) {
            // External BOMs are stubbed offline, so unversioned external dependencies are expected.
          }
        };
      }

      @Override
      protected ProfileSelector newProfileSelector() {
        return (profiles, context, problems) -> Collections.emptyList();
      }
    }.newInstance();
  }

  /** Builds the pure base effective Maven model for {@code pomFile} deterministically offline. */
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
        if (problem.getSeverity() == ModelProblem.Severity.WARNING) {
          continue;
        }
        if (details.length() > 0) {
          details.append("; ");
        }
        details.append(problem.getSeverity()).append(": ").append(problem.getMessage());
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
      Model parentEffectiveModel,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      Map<Path, Model> effectiveModelsByDir,
      ModelBuilder modelBuilder,
      OfflineModelResolver modelResolver,
      ModelCache modelCache) {
    List<MonorepoReference> references = new ArrayList<>();
    StringSearchInterpolator baseInterpolator = createInterpolator(effectiveModel, null);
    Map<DependencyKey, String> baseManagedVersions =
        buildManagedVersions(effectiveModel.getDependencyManagement());
    Map<MavenCoordinate, ManagedPlugin> baseManagedPlugins =
        buildManagedPlugins(effectiveModel.getBuild(), baseInterpolator);

    if (rawModel.getParent() != null) {
      Parent parent = rawModel.getParent();
      addReferenceIfMonorepo(
          selfModuleDir,
          interpolate(baseInterpolator, parent.getGroupId()),
          interpolate(baseInterpolator, parent.getArtifactId()),
          interpolate(baseInterpolator, parent.getVersion()),
          ReferenceKind.PARENT,
          moduleDirByCoordinate,
          references);
    }

    collectTopLevelDeclarations(
        selfModuleDir,
        rawModel,
        baseInterpolator,
        baseManagedVersions,
        baseManagedPlugins,
        moduleDirByCoordinate,
        references);

    // If a child overrides the version of an inherited dependency (via its own
    // <dependencyManagement> or <properties>) without redeclaring <dependency>, capture the
    // newly overridden effective dependency.
    collectOverriddenInheritedDependencies(
        selfModuleDir, effectiveModel, parentEffectiveModel, moduleDirByCoordinate, references);

    if (rawModel.getProfiles() != null) {
      for (Profile profile : rawModel.getProfiles()) {
        boolean hasProfileProperties =
            profile.getProperties() != null && !profile.getProperties().isEmpty();
        StringSearchInterpolator profileInterpolator =
            createInterpolator(effectiveModel, profile.getProperties());
        // If the profile defines <properties>, re-interpolate rawModel's <dependencyManagement>
        // (including property-versioned BOM imports) and <pluginManagement> before overlaying the
        // profile's own management entries.
        Map<DependencyKey, String> profileManagedVersions =
            hasProfileProperties
                ? overlayManagedVersions(
                    baseManagedVersions,
                    rawModel.getDependencyManagement(),
                    profileInterpolator,
                    moduleDirByCoordinate,
                    effectiveModelsByDir,
                    modelBuilder,
                    modelResolver,
                    modelCache)
                : baseManagedVersions;
        profileManagedVersions =
            overlayManagedVersions(
                profileManagedVersions,
                profile.getDependencyManagement(),
                profileInterpolator,
                moduleDirByCoordinate,
                effectiveModelsByDir,
                modelBuilder,
                modelResolver,
                modelCache);
        Map<MavenCoordinate, ManagedPlugin> profileManagedPlugins =
            hasProfileProperties
                ? overlayManagedPlugins(
                    baseManagedPlugins, rawModel.getBuild(), profileInterpolator)
                : baseManagedPlugins;
        profileManagedPlugins =
            overlayManagedPlugins(profileManagedPlugins, profile.getBuild(), profileInterpolator);

        collectBomReferences(
            selfModuleDir,
            profile.getDependencyManagement(),
            profileInterpolator,
            moduleDirByCoordinate,
            references);
        collectDependencyReferences(
            selfModuleDir,
            profile.getDependencies(),
            profileInterpolator,
            profileManagedVersions,
            moduleDirByCoordinate,
            references);
        collectBuildBaseReferences(
            selfModuleDir,
            profile.getBuild(),
            profileInterpolator,
            profileManagedPlugins,
            moduleDirByCoordinate,
            references);

        // If the profile defines properties, dependencyManagement, or pluginManagement, re-evaluate
        // top-level declarations under the profile's overlays so property/management overrides on
        // top-level dependencies, BOMs, plugins, or extensions are captured.
        if (hasProfileOverrides(profile)) {
          collectTopLevelDeclarations(
              selfModuleDir,
              rawModel,
              profileInterpolator,
              profileManagedVersions,
              profileManagedPlugins,
              moduleDirByCoordinate,
              references);
        }
      }
    }
    return references;
  }

  private static boolean hasProfileOverrides(Profile profile) {
    boolean hasProperties = profile.getProperties() != null && !profile.getProperties().isEmpty();
    boolean hasDepManagement =
        profile.getDependencyManagement() != null
            && profile.getDependencyManagement().getDependencies() != null
            && !profile.getDependencyManagement().getDependencies().isEmpty();
    boolean hasPluginManagement =
        profile.getBuild() != null
            && profile.getBuild().getPluginManagement() != null
            && profile.getBuild().getPluginManagement().getPlugins() != null
            && !profile.getBuild().getPluginManagement().getPlugins().isEmpty();
    return hasProperties || hasDepManagement || hasPluginManagement;
  }

  private static void collectTopLevelDeclarations(
      Path selfModuleDir,
      Model rawModel,
      StringSearchInterpolator interpolator,
      Map<DependencyKey, String> managedVersions,
      Map<MavenCoordinate, ManagedPlugin> managedPlugins,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    collectBomReferences(
        selfModuleDir,
        rawModel.getDependencyManagement(),
        interpolator,
        moduleDirByCoordinate,
        references);
    collectDependencyReferences(
        selfModuleDir,
        rawModel.getDependencies(),
        interpolator,
        managedVersions,
        moduleDirByCoordinate,
        references);
    collectBuildReferences(
        selfModuleDir,
        rawModel.getBuild(),
        interpolator,
        managedPlugins,
        moduleDirByCoordinate,
        references);
  }

  private static void collectOverriddenInheritedDependencies(
      Path selfModuleDir,
      Model effectiveModel,
      Model parentEffectiveModel,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    if (parentEffectiveModel == null
        || effectiveModel.getDependencies() == null
        || parentEffectiveModel.getDependencies() == null
        || parentEffectiveModel.getDependencies().isEmpty()) {
      return;
    }
    Map<DependencyKey, String> parentVersionsByKey = new HashMap<>();
    for (Dependency parentDep : parentEffectiveModel.getDependencies()) {
      DependencyKey key = dependencyKeyOrNull(parentDep, null);
      if (key != null) {
        parentVersionsByKey.putIfAbsent(key, parentDep.getVersion());
      }
    }
    for (Dependency effectiveDep : effectiveModel.getDependencies()) {
      DependencyKey key = dependencyKeyOrNull(effectiveDep, null);
      if (key == null || !parentVersionsByKey.containsKey(key)) {
        continue;
      }
      String parentVersion = parentVersionsByKey.get(key);
      if (!Objects.equals(parentVersion, effectiveDep.getVersion())) {
        addReferenceIfMonorepo(
            selfModuleDir,
            key.coordinate,
            effectiveDep.getVersion(),
            ReferenceKind.DEPENDENCY,
            moduleDirByCoordinate,
            references);
      }
    }
  }

  private static void collectBuildReferences(
      Path selfModuleDir,
      Build build,
      StringSearchInterpolator interpolator,
      Map<MavenCoordinate, ManagedPlugin> managedPlugins,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    if (build == null) {
      return;
    }
    collectBuildBaseReferences(
        selfModuleDir, build, interpolator, managedPlugins, moduleDirByCoordinate, references);
    if (build.getExtensions() != null) {
      for (Extension extension : build.getExtensions()) {
        addReferenceIfMonorepo(
            selfModuleDir,
            interpolate(interpolator, extension.getGroupId()),
            interpolate(interpolator, extension.getArtifactId()),
            interpolate(interpolator, extension.getVersion()),
            ReferenceKind.EXTENSION,
            moduleDirByCoordinate,
            references);
      }
    }
  }

  private static void collectBuildBaseReferences(
      Path selfModuleDir,
      BuildBase build,
      StringSearchInterpolator interpolator,
      Map<MavenCoordinate, ManagedPlugin> managedPlugins,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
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
      MavenCoordinate pluginCoordinate = new MavenCoordinate(groupId, artifactId);
      ManagedPlugin managedPlugin = managedPlugins.get(pluginCoordinate);
      String explicitVersion = interpolate(interpolator, plugin.getVersion());
      String version =
          !isBlank(explicitVersion)
              ? explicitVersion
              : (managedPlugin == null ? null : managedPlugin.version);
      addReferenceIfMonorepo(
          selfModuleDir,
          pluginCoordinate,
          version,
          ReferenceKind.PLUGIN,
          moduleDirByCoordinate,
          references);

      // Plugin <dependencies> override managed plugin dependencies by (groupId, artifactId, type,
      // classifier) rather than blindly unioning.
      Map<DependencyKey, String> effectivePluginDeps = new LinkedHashMap<>();
      if (managedPlugin != null) {
        effectivePluginDeps.putAll(managedPlugin.dependencyVersions);
      }
      if (plugin.getDependencies() != null) {
        Map<DependencyKey, String> declaredPluginDeps = new LinkedHashMap<>();
        for (Dependency dependency : plugin.getDependencies()) {
          DependencyKey key = dependencyKeyOrNull(dependency, interpolator);
          if (key != null) {
            String depVersion = interpolate(interpolator, dependency.getVersion());
            declaredPluginDeps.putIfAbsent(key, isBlank(depVersion) ? null : depVersion);
          }
        }
        for (Map.Entry<DependencyKey, String> entry : declaredPluginDeps.entrySet()) {
          if (entry.getValue() != null || !effectivePluginDeps.containsKey(entry.getKey())) {
            effectivePluginDeps.put(entry.getKey(), entry.getValue());
          }
        }
      }
      for (Map.Entry<DependencyKey, String> entry : effectivePluginDeps.entrySet()) {
        addReferenceIfMonorepo(
            selfModuleDir,
            entry.getKey().coordinate,
            entry.getValue(),
            ReferenceKind.DEPENDENCY,
            moduleDirByCoordinate,
            references);
      }
    }
  }

  private static void collectBomReferences(
      Path selfModuleDir,
      DependencyManagement dependencyManagement,
      StringSearchInterpolator interpolator,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    if (dependencyManagement == null || dependencyManagement.getDependencies() == null) {
      return;
    }
    for (Dependency dependency : dependencyManagement.getDependencies()) {
      if (isBomImport(dependency)) {
        addReferenceIfMonorepo(
            selfModuleDir,
            interpolate(interpolator, dependency.getGroupId()),
            interpolate(interpolator, dependency.getArtifactId()),
            interpolate(interpolator, dependency.getVersion()),
            ReferenceKind.BOM,
            moduleDirByCoordinate,
            references);
      }
    }
  }

  private static void collectDependencyReferences(
      Path selfModuleDir,
      List<Dependency> dependencies,
      StringSearchInterpolator interpolator,
      Map<DependencyKey, String> managedVersions,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    if (dependencies == null) {
      return;
    }
    for (Dependency dependency : dependencies) {
      DependencyKey key = dependencyKeyOrNull(dependency, interpolator);
      if (key == null) {
        continue;
      }
      String explicitVersion = interpolate(interpolator, dependency.getVersion());
      String version = !isBlank(explicitVersion) ? explicitVersion : managedVersions.get(key);
      addReferenceIfMonorepo(
          selfModuleDir,
          key.coordinate,
          version,
          ReferenceKind.DEPENDENCY,
          moduleDirByCoordinate,
          references);
    }
  }

  private static DependencyKey dependencyKeyOrNull(
      Dependency dependency, StringSearchInterpolator interpolator) {
    String groupId =
        interpolator == null
            ? dependency.getGroupId()
            : interpolate(interpolator, dependency.getGroupId());
    String artifactId =
        interpolator == null
            ? dependency.getArtifactId()
            : interpolate(interpolator, dependency.getArtifactId());
    if (isBlank(groupId) || isBlank(artifactId)) {
      return null;
    }
    String type =
        interpolator == null
            ? dependency.getType()
            : interpolate(interpolator, dependency.getType());
    String classifier =
        interpolator == null
            ? dependency.getClassifier()
            : interpolate(interpolator, dependency.getClassifier());
    return new DependencyKey(new MavenCoordinate(groupId, artifactId), type, classifier);
  }

  private static void addReferenceIfMonorepo(
      Path selfModuleDir,
      String groupId,
      String artifactId,
      String version,
      ReferenceKind kind,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    if (isBlank(groupId) || isBlank(artifactId)) {
      return;
    }
    addReferenceIfMonorepo(
        selfModuleDir,
        new MavenCoordinate(groupId, artifactId),
        version,
        kind,
        moduleDirByCoordinate,
        references);
  }

  private static void addReferenceIfMonorepo(
      Path selfModuleDir,
      MavenCoordinate coordinate,
      String version,
      ReferenceKind kind,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      List<MonorepoReference> references) {
    Path targetModuleDir = moduleDirByCoordinate.get(coordinate);
    if (targetModuleDir != null && !targetModuleDir.equals(selfModuleDir)) {
      references.add(new MonorepoReference(targetModuleDir, version, kind));
    }
  }

  private static Map<DependencyKey, String> buildManagedVersions(
      DependencyManagement dependencyManagement) {
    Map<DependencyKey, String> managedVersions = new HashMap<>();
    if (dependencyManagement == null || dependencyManagement.getDependencies() == null) {
      return managedVersions;
    }
    for (Dependency dependency : dependencyManagement.getDependencies()) {
      DependencyKey key = dependencyKeyOrNull(dependency, null);
      if (key == null || isBlank(dependency.getVersion())) {
        continue;
      }
      managedVersions.putIfAbsent(key, dependency.getVersion());
    }
    return managedVersions;
  }

  private static Map<DependencyKey, String> overlayManagedVersions(
      Map<DependencyKey, String> baseManagedVersions,
      DependencyManagement overlayDependencyManagement,
      StringSearchInterpolator interpolator,
      Map<MavenCoordinate, Path> moduleDirByCoordinate,
      Map<Path, Model> effectiveModelsByDir,
      ModelBuilder modelBuilder,
      OfflineModelResolver modelResolver,
      ModelCache modelCache) {
    if (overlayDependencyManagement == null
        || overlayDependencyManagement.getDependencies() == null
        || overlayDependencyManagement.getDependencies().isEmpty()) {
      return baseManagedVersions;
    }
    Map<DependencyKey, String> overlayEntries = new HashMap<>();
    List<Dependency> importedBoms = new ArrayList<>();
    for (Dependency dependency : overlayDependencyManagement.getDependencies()) {
      if (isBomImport(dependency)) {
        importedBoms.add(dependency);
        continue;
      }
      DependencyKey key = dependencyKeyOrNull(dependency, interpolator);
      String version = interpolate(interpolator, dependency.getVersion());
      if (key == null || isBlank(version)) {
        continue;
      }
      overlayEntries.putIfAbsent(key, version);
    }
    for (Dependency bom : importedBoms) {
      String groupId = interpolate(interpolator, bom.getGroupId());
      String artifactId = interpolate(interpolator, bom.getArtifactId());
      String version = interpolate(interpolator, bom.getVersion());
      Path bomPomFile = modelResolver.findMonorepoPom(groupId, artifactId, version);
      if (bomPomFile != null) {
        Model effectiveBom = null;
        if (!isBlank(groupId) && !isBlank(artifactId)) {
          Path bomDir = moduleDirByCoordinate.get(new MavenCoordinate(groupId, artifactId));
          if (bomDir != null) {
            effectiveBom = effectiveModelsByDir.get(bomDir);
          }
        }
        if (effectiveBom == null) {
          effectiveBom = buildEffectiveModel(modelBuilder, bomPomFile, modelResolver, modelCache);
        }
        for (Map.Entry<DependencyKey, String> entry :
            buildManagedVersions(effectiveBom.getDependencyManagement()).entrySet()) {
          overlayEntries.putIfAbsent(entry.getKey(), entry.getValue());
        }
      }
    }
    if (overlayEntries.isEmpty()) {
      return baseManagedVersions;
    }
    Map<DependencyKey, String> merged = new HashMap<>(baseManagedVersions);
    merged.putAll(overlayEntries);
    return merged;
  }

  private static Map<MavenCoordinate, ManagedPlugin> buildManagedPlugins(
      BuildBase build, StringSearchInterpolator interpolator) {
    Map<MavenCoordinate, ManagedPlugin> managedPlugins = new HashMap<>();
    if (build == null) {
      return managedPlugins;
    }
    PluginManagement pluginManagement = build.getPluginManagement();
    if (pluginManagement == null || pluginManagement.getPlugins() == null) {
      return managedPlugins;
    }
    for (Plugin plugin : pluginManagement.getPlugins()) {
      String groupId =
          isBlank(plugin.getGroupId())
              ? DEFAULT_PLUGIN_GROUP_ID
              : interpolate(interpolator, plugin.getGroupId());
      String artifactId = interpolate(interpolator, plugin.getArtifactId());
      if (isBlank(groupId) || isBlank(artifactId)) {
        continue;
      }
      MavenCoordinate coordinate = new MavenCoordinate(groupId, artifactId);
      ManagedPlugin parsed = ManagedPlugin.from(plugin, interpolator);
      managedPlugins.merge(coordinate, parsed, (existing, ignored) -> existing);
    }
    return managedPlugins;
  }

  private static Map<MavenCoordinate, ManagedPlugin> overlayManagedPlugins(
      Map<MavenCoordinate, ManagedPlugin> baseManagedPlugins,
      BuildBase overlayBuild,
      StringSearchInterpolator interpolator) {
    Map<MavenCoordinate, ManagedPlugin> overlayPlugins =
        buildManagedPlugins(overlayBuild, interpolator);
    if (overlayPlugins.isEmpty()) {
      return baseManagedPlugins;
    }
    Map<MavenCoordinate, ManagedPlugin> merged = new HashMap<>(baseManagedPlugins);
    for (Map.Entry<MavenCoordinate, ManagedPlugin> entry : overlayPlugins.entrySet()) {
      ManagedPlugin existing = merged.get(entry.getKey());
      merged.put(
          entry.getKey(),
          existing == null ? entry.getValue() : existing.overlayWith(entry.getValue()));
    }
    return merged;
  }

  private static boolean isBomImport(Dependency dependency) {
    return "pom".equals(dependency.getType()) && "import".equals(dependency.getScope());
  }

  private static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  private static StringSearchInterpolator createInterpolator(
      Model effectiveModel, Properties overrideProperties) {
    StringSearchInterpolator interpolator = new StringSearchInterpolator();
    if (overrideProperties != null && !overrideProperties.isEmpty()) {
      interpolator.addValueSource(new PropertiesBasedValueSource(overrideProperties));
    }
    if (effectiveModel.getProperties() != null) {
      interpolator.addValueSource(new PropertiesBasedValueSource(effectiveModel.getProperties()));
    }
    interpolator.addValueSource(
        new PrefixedObjectValueSource(Arrays.asList("project.", "pom."), effectiveModel, false));
    if (effectiveModel.getParent() != null) {
      interpolator.addValueSource(
          new PrefixedObjectValueSource(
              Arrays.asList("parent."), effectiveModel.getParent(), false));
    }
    interpolator.setCacheAnswers(true);
    return interpolator;
  }

  static String interpolate(StringSearchInterpolator interpolator, String value) {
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

  /** Field-by-field mergeable view of a {@code <pluginManagement>} entry. */
  private static final class ManagedPlugin {
    final String version;
    final Map<DependencyKey, String> dependencyVersions;

    ManagedPlugin(String version, Map<DependencyKey, String> dependencyVersions) {
      this.version = version;
      this.dependencyVersions = dependencyVersions;
    }

    static ManagedPlugin from(Plugin plugin, StringSearchInterpolator interpolator) {
      String version = interpolate(interpolator, plugin.getVersion());
      if (isBlank(version)) {
        version = null;
      }
      Map<DependencyKey, String> deps = new LinkedHashMap<>();
      if (plugin.getDependencies() != null) {
        for (Dependency dep : plugin.getDependencies()) {
          DependencyKey key = dependencyKeyOrNull(dep, interpolator);
          if (key != null) {
            String depVersion = interpolate(interpolator, dep.getVersion());
            deps.putIfAbsent(key, isBlank(depVersion) ? null : depVersion);
          }
        }
      }
      return new ManagedPlugin(version, deps);
    }

    ManagedPlugin overlayWith(ManagedPlugin override) {
      String mergedVersion = override.version != null ? override.version : this.version;
      Map<DependencyKey, String> mergedDeps = new LinkedHashMap<>(this.dependencyVersions);
      for (Map.Entry<DependencyKey, String> entry : override.dependencyVersions.entrySet()) {
        if (entry.getValue() != null || !mergedDeps.containsKey(entry.getKey())) {
          mergedDeps.put(entry.getKey(), entry.getValue());
        }
      }
      return new ManagedPlugin(mergedVersion, mergedDeps);
    }
  }

  /** Maven dependencyManagement key: {@code groupId:artifactId:type[:classifier]}. */
  private static final class DependencyKey {
    final MavenCoordinate coordinate;
    final String type;
    final String classifier;

    DependencyKey(MavenCoordinate coordinate, String type, String classifier) {
      this.coordinate = Objects.requireNonNull(coordinate, "coordinate");
      this.type = (type == null || type.isEmpty()) ? DEFAULT_DEPENDENCY_TYPE : type;
      this.classifier = classifier == null ? "" : classifier;
    }

    @Override
    public boolean equals(Object otherObject) {
      if (this == otherObject) {
        return true;
      }
      if (!(otherObject instanceof DependencyKey)) {
        return false;
      }
      DependencyKey other = (DependencyKey) otherObject;
      return coordinate.equals(other.coordinate)
          && type.equals(other.type)
          && classifier.equals(other.classifier);
    }

    @Override
    public int hashCode() {
      return Objects.hash(coordinate, type, classifier);
    }
  }
}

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

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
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
import org.apache.maven.model.Build;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.DependencyManagement;
import org.apache.maven.model.Extension;
import org.apache.maven.model.Model;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Repository;
import org.apache.maven.model.building.DefaultModelBuilderFactory;
import org.apache.maven.model.building.DefaultModelBuildingRequest;
import org.apache.maven.model.building.FileModelSource;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelBuildingException;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.building.ModelSource;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.apache.maven.model.resolution.ModelResolver;
import org.codehaus.plexus.interpolation.InterpolationException;
import org.codehaus.plexus.interpolation.PrefixedObjectValueSource;
import org.codehaus.plexus.interpolation.PropertiesBasedValueSource;
import org.codehaus.plexus.interpolation.StringSearchInterpolator;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;

/**
 * Offline Maven POM graph builder and verifier backed by {@code maven-model-builder}.
 *
 * <p>Resolves parent inheritance, property interpolation, and monorepo BOM imports without network
 * or {@code ~/.m2} access by serving monorepo POMs from disk and lightweight stubs for external
 * BOMs/parents.
 */
public final class PomGraphBuilder {
  private final ModelBuilder modelBuilder = new DefaultModelBuilderFactory().newInstance();

  /** Builds the complete monorepo {@link ModuleDag} starting from {@code <repoRoot>/pom.xml}. */
  public ModuleDag buildFull(Path repoRoot) throws IOException {
    Path root = repoRoot.toAbsolutePath().normalize();
    MavenXpp3Reader reader = new MavenXpp3Reader();

    Map<String, Model> rawModels = new TreeMap<String, Model>();
    Map<String, Path> pathToPom = new TreeMap<String, Path>();
    Map<String, String> gaToPath = new HashMap<String, String>();
    Map<String, String> pathToVersion = new HashMap<String, String>();
    Map<String, Path> gavToPom = new HashMap<String, Path>();

    Deque<String> queue = new ArrayDeque<String>();
    Set<String> seen = new HashSet<String>();
    queue.addLast("");
    seen.add("");

    while (!queue.isEmpty()) {
      String relDir = queue.removeFirst();
      Path pom = pomFile(root, relDir);
      if (!Files.isRegularFile(pom)) {
        throw new IllegalStateException("Missing declared module POM: " + pom);
      }
      Model raw = readRawPom(reader, pom);
      rawModels.put(relDir, raw);
      pathToPom.put(relDir, pom);

      String ga = rawGa(raw);
      String version = rawVersion(raw);
      String prev = gaToPath.put(ga, relDir);
      if (prev != null) {
        throw new IllegalStateException(
            "Duplicate Maven coordinate " + ga + " at " + prev + " and " + relDir);
      }
      pathToVersion.put(relDir, version);
      gavToPom.put(ga + ":" + version, pom);

      for (String childRel : declaredChildren(root, relDir, raw)) {
        if (seen.add(childRel)) {
          queue.addLast(childRel);
        }
      }
    }

    ModelCache cache = new InMemoryModelCache();
    OfflineModelResolver resolver = new OfflineModelResolver(gavToPom);
    Map<String, ModuleNode> nodes = new TreeMap<String, ModuleNode>();

    for (Map.Entry<String, Model> entry : rawModels.entrySet()) {
      String relDir = entry.getKey();
      Model raw = entry.getValue();
      Model effective = buildEffectiveModel(pathToPom.get(relDir), raw, resolver, cache);

      String ga = effective.getGroupId() + ":" + effective.getArtifactId();
      String packaging = effective.getPackaging() == null ? "jar" : effective.getPackaging();
      List<String> children = declaredChildren(root, relDir, raw);

      Set<String> deps = new TreeSet<String>();
      Set<String> pinnedExternal = new TreeSet<String>();
      for (MonorepoRef ref : collectDirectRefs(relDir, raw, effective, gaToPath)) {
        String repoVersion = pathToVersion.get(ref.targetPath);
        if (ref.resolvedVersion != null && ref.resolvedVersion.equals(repoVersion)) {
          deps.add(ref.targetPath);
        } else {
          pinnedExternal.add(ref.targetPath);
        }
      }

      nodes.put(relDir, new ModuleNode(relDir, ga, packaging, children, deps, pinnedExternal));
    }

    ModuleDag dag = new ModuleDag(nodes);
    assertAcyclic(dag);
    return dag;
  }

  /**
   * Verifies {@code dagFile} against POMs on disk.
   *
   * <p>When {@code targets} is empty, performs full-repo verification starting from root {@code ""}
   * (requiring every declared module on disk and exact JSON equality). When {@code targets} is
   * non-empty, starts BFS from those target modules and verifies their transitive closure on disk
   * (works on sparse checkouts).
   *
   * @return list of human-readable verification errors (empty if valid).
   */
  public List<String> verify(Path repoRoot, Path dagFile, Collection<String> targets)
      throws IOException {
    Path root = repoRoot.toAbsolutePath().normalize();
    if (!Files.isRegularFile(dagFile)) {
      return Collections.singletonList("DAG file does not exist: " + dagFile);
    }
    String rawJson = new String(Files.readAllBytes(dagFile), StandardCharsets.UTF_8);
    ModuleDag expected = DagJsonCodec.fromJson(rawJson);

    if (targets == null || targets.isEmpty()) {
      return verifyFull(root, expected, rawJson);
    }
    return verifyScoped(root, expected, targets);
  }

  private List<String> verifyFull(Path repoRoot, ModuleDag expected, String rawJson)
      throws IOException {
    ModuleDag actual = buildFull(repoRoot);
    List<String> errors = new ArrayList<String>();

    Set<String> allPaths = new TreeSet<String>();
    allPaths.addAll(expected.modules().keySet());
    allPaths.addAll(actual.modules().keySet());

    for (String path : allPaths) {
      String label = path.isEmpty() ? "<root>" : path;
      ModuleNode exp = expected.modules().get(path);
      ModuleNode act = actual.modules().get(path);
      if (exp == null) {
        errors.add("Added module missing from DAG: " + label + " (" + act.ga() + ")");
      } else if (act == null) {
        errors.add("Removed module still present in DAG: " + label + " (" + exp.ga() + ")");
      } else if (!exp.equals(act)) {
        diffNode(label, exp, act, errors);
      }
    }

    if (errors.isEmpty() && !DagJsonCodec.toJson(actual).equals(rawJson)) {
      errors.add("DAG JSON formatting differs from canonical output; run `update`");
    }
    return errors;
  }

  private List<String> verifyScoped(Path repoRoot, ModuleDag expected, Collection<String> targets)
      throws IOException {
    List<String> errors = new ArrayList<String>();
    MavenXpp3Reader reader = new MavenXpp3Reader();

    // Always verify root pom.xml's <modules> list so newly added/removed top-level dirs are caught.
    Path rootPom = pomFile(repoRoot, "");
    if (!Files.isRegularFile(rootPom)) {
      errors.add("Missing root pom.xml at " + rootPom);
      return errors;
    }
    Model rootRaw = readRawPom(reader, rootPom);
    ModuleNode expectedRoot = expected.modules().get("");
    if (expectedRoot == null) {
      errors.add("DAG file missing root '' entry");
      return errors;
    }
    List<String> actualRootChildren = declaredChildren(repoRoot, "", rootRaw);
    if (!actualRootChildren.equals(expectedRoot.children())) {
      diffList("<root> children", expectedRoot.children(), actualRootChildren, errors);
    }

    // BFS starting from targets:
    // - For seed targets (and their submodules): recurse into declared <modules> on disk.
    // - For all visited nodes: follow expected deps transitively and require each POM on disk.
    Map<String, Model> rawModels = new TreeMap<String, Model>();
    Map<String, Path> pathToPom = new TreeMap<String, Path>();
    Map<String, String> onDiskVersions = new HashMap<String, String>();
    Map<String, Path> gavToPom = new HashMap<String, Path>();

    Deque<String> seedQueue = new ArrayDeque<String>();
    Deque<String> depQueue = new ArrayDeque<String>();
    Set<String> visitedSeeds = new HashSet<String>();
    Set<String> visitedAll = new HashSet<String>();

    for (String rawTarget : targets) {
      String norm = ModuleDag.normalizeTarget(rawTarget);
      if (visitedSeeds.add(norm)) {
        seedQueue.addLast(norm);
      }
    }

    while (!seedQueue.isEmpty() || !depQueue.isEmpty()) {
      boolean expandChildren = !seedQueue.isEmpty();
      String relDir = expandChildren ? seedQueue.removeFirst() : depQueue.removeFirst();
      if (!visitedAll.add(relDir)) {
        continue;
      }

      Path pom = pomFile(repoRoot, relDir);
      if (!Files.isRegularFile(pom)) {
        errors.add(
            "Incomplete sparse checkout: required module POM missing on disk: "
                + (relDir.isEmpty() ? "pom.xml" : relDir + "/pom.xml"));
        continue;
      }

      Model raw = readRawPom(reader, pom);
      rawModels.put(relDir, raw);
      pathToPom.put(relDir, pom);
      String ga = rawGa(raw);
      String version = rawVersion(raw);
      onDiskVersions.put(relDir, version);
      gavToPom.put(ga + ":" + version, pom);

      ModuleNode exp = expected.modules().get(relDir);
      if (exp == null) {
        errors.add("Undeclared module on disk (missing from DAG): " + relDir + " (" + ga + ")");
      } else {
        for (String dep : exp.deps()) {
          if (!visitedAll.contains(dep)) {
            depQueue.addLast(dep);
          }
        }
      }

      if (expandChildren) {
        for (String childRel : declaredChildren(repoRoot, relDir, raw)) {
          if (visitedSeeds.add(childRel)) {
            seedQueue.addLast(childRel);
          }
        }
      }
    }

    // Build effective models for the visited closure only and verify exact edges.
    ModelCache cache = new InMemoryModelCache();
    OfflineModelResolver resolver = new OfflineModelResolver(gavToPom);
    Map<String, String> globalGaToPath = expected.gaToPath();

    for (Map.Entry<String, Model> entry : rawModels.entrySet()) {
      String relDir = entry.getKey();
      Model raw = entry.getValue();
      ModuleNode exp = expected.modules().get(relDir);
      if (exp == null) {
        continue;
      }

      Model effective = buildEffectiveModel(pathToPom.get(relDir), raw, resolver, cache);
      String actualGa = effective.getGroupId() + ":" + effective.getArtifactId();
      String actualPackaging = effective.getPackaging() == null ? "jar" : effective.getPackaging();
      List<String> actualChildren = declaredChildren(repoRoot, relDir, raw);

      Set<String> observedDeps = new TreeSet<String>();
      Set<String> observedPinned = new TreeSet<String>();
      for (MonorepoRef ref : collectDirectRefs(relDir, raw, effective, globalGaToPath)) {
        String targetPath = ref.targetPath;
        if (onDiskVersions.containsKey(targetPath)) {
          if (ref.resolvedVersion != null
              && ref.resolvedVersion.equals(onDiskVersions.get(targetPath))) {
            observedDeps.add(targetPath);
          } else {
            observedPinned.add(targetPath);
          }
        } else if (exp.pinnedExternal().contains(targetPath)) {
          observedPinned.add(targetPath);
        } else {
          errors.add(
              "Undeclared monorepo dependency in "
                  + relDir
                  + " -("
                  + ref.kind
                  + ")-> "
                  + targetPath
                  + " (version="
                  + ref.resolvedVersion
                  + "); run `update`");
        }
      }

      ModuleNode observed =
          new ModuleNode(
              relDir, actualGa, actualPackaging, actualChildren, observedDeps, observedPinned);
      if (!exp.equals(observed)) {
        diffNode(relDir.isEmpty() ? "<root>" : relDir, exp, observed, errors);
      }
    }

    return errors;
  }

  /**
   * Writes a sparse root aggregator POM copied from {@code <repoRoot>/pom.xml}, retaining only
   * {@code <module>} declarations present in {@code keepTopLevelDirs}.
   */
  public static void writeSparsePom(Path repoRoot, Path outputPom, Set<String> keepTopLevelDirs)
      throws IOException {
    Path rootPom = repoRoot.toAbsolutePath().normalize().resolve("pom.xml");
    List<String> lines = Files.readAllLines(rootPom, StandardCharsets.UTF_8);
    StringBuilder out = new StringBuilder();
    boolean inProfiles = false;
    for (String line : lines) {
      String trimmed = line.trim();
      if (trimmed.contains("<profiles>")) {
        inProfiles = true;
      } else if (trimmed.contains("</profiles>")) {
        inProfiles = false;
      }
      if (!inProfiles && trimmed.startsWith("<module>") && trimmed.endsWith("</module>")) {
        String mod =
            trimmed.substring("<module>".length(), trimmed.length() - "</module>".length()).trim();
        if (!keepTopLevelDirs.contains(mod)) {
          continue;
        }
      }
      out.append(line).append('\n');
    }
    if (outputPom.getParent() != null) {
      Files.createDirectories(outputPom.getParent());
    }
    Files.write(outputPom, out.toString().getBytes(StandardCharsets.UTF_8));
  }

  private Model buildEffectiveModel(
      Path pomFile, Model rawFallback, ModelResolver resolver, ModelCache cache) {
    DefaultModelBuildingRequest req = new DefaultModelBuildingRequest();
    req.setPomFile(pomFile.toFile());
    req.setValidationLevel(ModelBuildingRequest.VALIDATION_LEVEL_MINIMAL);
    req.setProcessPlugins(false);
    req.setTwoPhaseBuilding(false);
    req.setSystemProperties(System.getProperties());
    req.setModelResolver(resolver);
    req.setModelCache(cache);
    try {
      return modelBuilder.build(req).getEffectiveModel();
    } catch (ModelBuildingException e) {
      if (e.getResult() != null && e.getResult().getEffectiveModel() != null) {
        return e.getResult().getEffectiveModel();
      }
      return rawFallback;
    }
  }

  private static List<MonorepoRef> collectDirectRefs(
      String selfPath, Model raw, Model effective, Map<String, String> gaToPath) {
    List<MonorepoRef> refs = new ArrayList<MonorepoRef>();
    Map<String, String> managedVersions = buildManagedVersions(effective);
    StringSearchInterpolator interpolator = createInterpolator(effective);

    if (raw.getParent() != null) {
      Parent parent = raw.getParent();
      addRefIfMonorepo(
          selfPath,
          interpolate(interpolator, parent.getGroupId()),
          interpolate(interpolator, parent.getArtifactId()),
          interpolate(interpolator, parent.getVersion()),
          "parent",
          gaToPath,
          refs);
    }

    collectBomRefs(selfPath, raw.getDependencyManagement(), interpolator, gaToPath, refs);
    collectDepRefs(selfPath, raw.getDependencies(), interpolator, managedVersions, gaToPath, refs);
    collectBuildRefs(selfPath, raw.getBuild(), interpolator, managedVersions, gaToPath, refs);

    if (raw.getProfiles() != null) {
      for (Profile profile : raw.getProfiles()) {
        collectBomRefs(selfPath, profile.getDependencyManagement(), interpolator, gaToPath, refs);
        collectDepRefs(
            selfPath, profile.getDependencies(), interpolator, managedVersions, gaToPath, refs);
        collectBuildBaseRefs(
            selfPath, profile.getBuild(), interpolator, managedVersions, gaToPath, refs);
      }
    }
    return refs;
  }

  private static void collectBuildRefs(
      String selfPath,
      Build build,
      StringSearchInterpolator interpolator,
      Map<String, String> managedVersions,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    if (build == null) {
      return;
    }
    collectBuildBaseRefs(selfPath, build, interpolator, managedVersions, gaToPath, refs);
    if (build.getExtensions() != null) {
      for (Extension ext : build.getExtensions()) {
        addRefIfMonorepo(
            selfPath,
            interpolate(interpolator, ext.getGroupId()),
            interpolate(interpolator, ext.getArtifactId()),
            interpolate(interpolator, ext.getVersion()),
            "extension",
            gaToPath,
            refs);
      }
    }
  }

  private static void collectBuildBaseRefs(
      String selfPath,
      BuildBase build,
      StringSearchInterpolator interpolator,
      Map<String, String> managedVersions,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    if (build == null) {
      return;
    }
    collectPluginRefs(selfPath, build.getPlugins(), interpolator, managedVersions, gaToPath, refs);
    if (build.getPluginManagement() != null) {
      collectPluginRefs(
          selfPath,
          build.getPluginManagement().getPlugins(),
          interpolator,
          managedVersions,
          gaToPath,
          refs);
    }
  }

  private static void collectPluginRefs(
      String selfPath,
      List<Plugin> plugins,
      StringSearchInterpolator interpolator,
      Map<String, String> managedVersions,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    if (plugins == null) {
      return;
    }
    for (Plugin plugin : plugins) {
      String g =
          plugin.getGroupId() == null
              ? "org.apache.maven.plugins"
              : interpolate(interpolator, plugin.getGroupId());
      String a = interpolate(interpolator, plugin.getArtifactId());
      String v = interpolate(interpolator, plugin.getVersion());
      addRefIfMonorepo(selfPath, g, a, v, "plugin", gaToPath, refs);
      collectDepRefs(
          selfPath, plugin.getDependencies(), interpolator, managedVersions, gaToPath, refs);
    }
  }

  private static void collectBomRefs(
      String selfPath,
      DependencyManagement dm,
      StringSearchInterpolator interpolator,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    if (dm == null || dm.getDependencies() == null) {
      return;
    }
    for (Dependency dep : dm.getDependencies()) {
      if ("pom".equals(dep.getType()) && "import".equals(dep.getScope())) {
        addRefIfMonorepo(
            selfPath,
            interpolate(interpolator, dep.getGroupId()),
            interpolate(interpolator, dep.getArtifactId()),
            interpolate(interpolator, dep.getVersion()),
            "bom",
            gaToPath,
            refs);
      }
    }
  }

  private static void collectDepRefs(
      String selfPath,
      List<Dependency> deps,
      StringSearchInterpolator interpolator,
      Map<String, String> managedVersions,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    if (deps == null) {
      return;
    }
    for (Dependency dep : deps) {
      String g = interpolate(interpolator, dep.getGroupId());
      String a = interpolate(interpolator, dep.getArtifactId());
      String v =
          dep.getVersion() != null
              ? interpolate(interpolator, dep.getVersion())
              : managedVersions.get(g + ":" + a);
      addRefIfMonorepo(selfPath, g, a, v, "dependency", gaToPath, refs);
    }
  }

  private static void addRefIfMonorepo(
      String selfPath,
      String groupId,
      String artifactId,
      String version,
      String kind,
      Map<String, String> gaToPath,
      List<MonorepoRef> refs) {
    String target = gaToPath.get(groupId + ":" + artifactId);
    if (target != null && !target.equals(selfPath)) {
      refs.add(new MonorepoRef(target, version, kind));
    }
  }

  private static Map<String, String> buildManagedVersions(Model effective) {
    Map<String, String> managed = new HashMap<String, String>();
    DependencyManagement dm = effective.getDependencyManagement();
    if (dm != null && dm.getDependencies() != null) {
      for (Dependency dep : dm.getDependencies()) {
        String key = dep.getGroupId() + ":" + dep.getArtifactId();
        if (!managed.containsKey(key) && dep.getVersion() != null) {
          managed.put(key, dep.getVersion());
        }
      }
    }
    return managed;
  }

  private static StringSearchInterpolator createInterpolator(Model effective) {
    StringSearchInterpolator interpolator = new StringSearchInterpolator();
    if (effective.getProperties() != null) {
      interpolator.addValueSource(new PropertiesBasedValueSource(effective.getProperties()));
    }
    interpolator.addValueSource(
        new PrefixedObjectValueSource(Arrays.asList("project.", "pom."), effective, false));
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
      return value;
    }
  }

  private static void assertAcyclic(ModuleDag dag) {
    Map<String, Integer> state = new HashMap<String, Integer>(); // 0=unvisited, 1=visiting, 2=done
    List<String> stack = new ArrayList<String>();
    for (String node : dag.modules().keySet()) {
      if (!state.containsKey(node)) {
        dfsCycleCheck(dag, node, state, stack);
      }
    }
  }

  private static void dfsCycleCheck(
      ModuleDag dag, String node, Map<String, Integer> state, List<String> stack) {
    state.put(node, 1);
    stack.add(node);
    ModuleNode moduleNode = dag.modules().get(node);
    if (moduleNode != null) {
      for (String dep : moduleNode.deps()) {
        Integer depState = state.get(dep);
        if (depState != null && depState == 1) {
          int idx = stack.indexOf(dep);
          List<String> cycle = new ArrayList<String>(stack.subList(idx, stack.size()));
          cycle.add(dep);
          throw new IllegalStateException("Cycle detected in module DAG: " + cycle);
        }
        if (depState == null) {
          dfsCycleCheck(dag, dep, state, stack);
        }
      }
    }
    stack.remove(stack.size() - 1);
    state.put(node, 2);
  }

  private static void diffNode(
      String label, ModuleNode expected, ModuleNode actual, List<String> errors) {
    if (!expected.ga().equals(actual.ga())) {
      errors.add(label + " ga changed: expected=" + expected.ga() + ", actual=" + actual.ga());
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
      diffList(label + " children", expected.children(), actual.children(), errors);
    }
    if (!expected.deps().equals(actual.deps())) {
      diffList(label + " deps", expected.deps(), actual.deps(), errors);
    }
    if (!expected.pinnedExternal().equals(actual.pinnedExternal())) {
      diffList(
          label + " pinnedExternal", expected.pinnedExternal(), actual.pinnedExternal(), errors);
    }
  }

  private static void diffList(
      String label, Collection<String> expected, Collection<String> actual, List<String> errors) {
    Set<String> added = new TreeSet<String>(actual);
    added.removeAll(expected);
    Set<String> removed = new TreeSet<String>(expected);
    removed.removeAll(actual);
    if (!added.isEmpty()) {
      errors.add(label + " added: " + added);
    }
    if (!removed.isEmpty()) {
      errors.add(label + " removed: " + removed);
    }
  }

  private static Path pomFile(Path repoRoot, String relDir) {
    return relDir.isEmpty()
        ? repoRoot.resolve("pom.xml")
        : repoRoot.resolve(relDir).resolve("pom.xml");
  }

  private static Model readRawPom(MavenXpp3Reader reader, Path pom) throws IOException {
    try (InputStream in = Files.newInputStream(pom)) {
      return reader.read(in);
    } catch (XmlPullParserException e) {
      throw new IOException("Failed to parse XML in " + pom, e);
    }
  }

  private static List<String> declaredChildren(Path repoRoot, String relDir, Model raw) {
    List<String> children = new ArrayList<String>();
    Path base = relDir.isEmpty() ? repoRoot : repoRoot.resolve(relDir);
    for (String module : raw.getModules()) {
      Path childDir = base.resolve(module).normalize();
      Path rel = repoRoot.relativize(childDir);
      String norm = rel.toString().replace(File.separatorChar, '/');
      children.add(norm.equals(".") ? "" : norm);
    }
    Collections.sort(children);
    return children;
  }

  private static String rawGa(Model raw) {
    String g = raw.getGroupId();
    if ((g == null || g.isEmpty()) && raw.getParent() != null) {
      g = raw.getParent().getGroupId();
    }
    return g + ":" + raw.getArtifactId();
  }

  private static String rawVersion(Model raw) {
    String v = raw.getVersion();
    if ((v == null || v.isEmpty()) && raw.getParent() != null) {
      v = raw.getParent().getVersion();
    }
    return v;
  }

  private static final class MonorepoRef {
    final String targetPath;
    final String resolvedVersion;
    final String kind;

    MonorepoRef(String targetPath, String resolvedVersion, String kind) {
      this.targetPath = targetPath;
      this.resolvedVersion = resolvedVersion;
      this.kind = kind;
    }
  }

  private static final class InMemoryModelCache implements ModelCache {
    private final Map<String, Object> map = new HashMap<String, Object>();

    @Override
    public void put(String groupId, String artifactId, String version, String tag, Object data) {
      map.put(groupId + ":" + artifactId + ":" + version + ":" + tag, data);
    }

    @Override
    public Object get(String groupId, String artifactId, String version, String tag) {
      return map.get(groupId + ":" + artifactId + ":" + version + ":" + tag);
    }
  }

  private static final class StubModelSource implements ModelSource {
    private final String id;
    private final byte[] bytes;

    StubModelSource(String groupId, String artifactId, String version) {
      this.id = groupId + ":" + artifactId + ":" + version;
      String xml =
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
              + "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
              + "  <modelVersion>4.0.0</modelVersion>\n"
              + "  <groupId>"
              + escapeXml(groupId)
              + "</groupId>\n"
              + "  <artifactId>"
              + escapeXml(artifactId)
              + "</artifactId>\n"
              + "  <version>"
              + escapeXml(version == null ? "0" : version)
              + "</version>\n"
              + "  <packaging>pom</packaging>\n"
              + "</project>\n";
      this.bytes = xml.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public InputStream getInputStream() {
      return new ByteArrayInputStream(bytes);
    }

    @Override
    public String getLocation() {
      return "stub://" + id;
    }

    private static String escapeXml(String s) {
      return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
  }

  private static final class OfflineModelResolver implements ModelResolver {
    private final Map<String, Path> gavToPom;

    OfflineModelResolver(Map<String, Path> gavToPom) {
      this.gavToPom = gavToPom;
    }

    @Override
    public ModelSource resolveModel(String groupId, String artifactId, String version) {
      Path pom = gavToPom.get(groupId + ":" + artifactId + ":" + version);
      if (pom != null && Files.isRegularFile(pom)) {
        return new FileModelSource(pom.toFile());
      }
      return new StubModelSource(groupId, artifactId, version);
    }

    @Override
    public ModelSource resolveModel(Parent parent) {
      return resolveModel(parent.getGroupId(), parent.getArtifactId(), parent.getVersion());
    }

    @Override
    public ModelSource resolveModel(Dependency dependency) {
      return resolveModel(
          dependency.getGroupId(), dependency.getArtifactId(), dependency.getVersion());
    }

    @Override
    public void addRepository(Repository repository) {}

    @Override
    public void addRepository(Repository repository, boolean replace) {}

    @Override
    public ModelResolver newCopy() {
      return this;
    }
  }
}

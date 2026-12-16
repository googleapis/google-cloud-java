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

import com.google.cloud.tools.moduledag.model.MavenCoordinate;
import com.google.cloud.tools.moduledag.model.ModuleDag;
import com.google.cloud.tools.moduledag.model.ModuleNode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Deterministic JSON serializer and parser for {@link ModuleDag} backed by Gson. */
public final class DagJsonCodec {
  private static final int FORMAT_VERSION = 1;
  private static final Gson GSON =
      new GsonBuilder()
          .setStrictness(Strictness.STRICT)
          .setPrettyPrinting()
          .disableHtmlEscaping()
          .create();

  private DagJsonCodec() {}

  public static String toJson(ModuleDag dag) {
    Objects.requireNonNull(dag, "dag");
    DagJson dagJson = new DagJson();
    dagJson.version = FORMAT_VERSION;
    dagJson.modules = new TreeMap<>();
    for (ModuleNode node : dag.modules().values()) {
      ModuleJson moduleJson = new ModuleJson();
      moduleJson.coordinate = node.coordinate().toString();
      moduleJson.packaging = node.packaging();
      moduleJson.children = node.children().isEmpty() ? null : toPathStringList(node.children());
      moduleJson.dependencies =
          node.dependencies().isEmpty() ? null : toPathStringSet(node.dependencies());
      moduleJson.pinnedExternal =
          node.pinnedExternal().isEmpty() ? null : toPathStringSet(node.pinnedExternal());
      dagJson.modules.put(ModuleDag.toUnixPathString(node.moduleDir()), moduleJson);
    }
    return GSON.toJson(dagJson) + "\n";
  }

  public static void write(ModuleDag dag, Path outputFile) throws IOException {
    if (outputFile.getParent() != null) {
      Files.createDirectories(outputFile.getParent());
    }
    Files.write(outputFile, toJson(dag).getBytes(StandardCharsets.UTF_8));
  }

  public static ModuleDag read(Path inputFile) throws IOException {
    return fromJson(new String(Files.readAllBytes(inputFile), StandardCharsets.UTF_8));
  }

  public static ModuleDag fromJson(String json) {
    if (json == null || json.trim().isEmpty()) {
      throw new IllegalArgumentException("Empty DAG JSON");
    }
    DagJson dagJson;
    try {
      dagJson = GSON.fromJson(json, DagJson.class);
    } catch (JsonParseException e) {
      throw new IllegalArgumentException("Invalid DAG JSON: " + e.getMessage(), e);
    }
    if (dagJson == null || dagJson.version == null) {
      throw new IllegalArgumentException("Missing 'version' field in DAG JSON");
    }
    if (dagJson.version != FORMAT_VERSION) {
      throw new IllegalArgumentException("Unsupported DAG JSON version: " + dagJson.version);
    }
    if (dagJson.modules == null) {
      throw new IllegalArgumentException("Missing 'modules' field in DAG JSON");
    }

    Map<Path, ModuleNode> modulesByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    for (Map.Entry<String, ModuleJson> entry : dagJson.modules.entrySet()) {
      String rawKey = entry.getKey();
      Path moduleDir = ModuleDag.normalizeModuleDir(rawKey);
      ModuleJson moduleJson = entry.getValue();
      if (moduleJson == null
          || moduleJson.coordinate == null
          || moduleJson.coordinate.trim().isEmpty()
          || moduleJson.packaging == null
          || moduleJson.packaging.trim().isEmpty()) {
        throw new IllegalArgumentException(
            "Module '" + rawKey + "' missing required coordinate/packaging");
      }
      List<Path> dependencies = toModulePaths(rawKey, "dependencies", moduleJson.dependencies);
      List<Path> pinnedExternal =
          toModulePaths(rawKey, "pinnedExternal", moduleJson.pinnedExternal);
      Set<Path> dependencySet = new HashSet<>(dependencies);
      for (Path pinned : pinnedExternal) {
        if (dependencySet.contains(pinned)) {
          throw new IllegalArgumentException(
              "Module '"
                  + rawKey
                  + "' lists '"
                  + ModuleDag.displayPath(pinned)
                  + "' in both dependencies and pinnedExternal");
        }
      }
      ModuleNode node =
          new ModuleNode(
              moduleDir,
              MavenCoordinate.parse(moduleJson.coordinate),
              moduleJson.packaging,
              toModulePaths(rawKey, "children", moduleJson.children),
              dependencies,
              pinnedExternal);
      if (modulesByDir.put(moduleDir, node) != null) {
        throw new IllegalArgumentException(
            "Duplicate normalized module key in DAG JSON: '"
                + ModuleDag.displayPath(moduleDir)
                + "'");
      }
    }
    return new ModuleDag(modulesByDir);
  }

  private static List<String> toPathStringList(Collection<Path> paths) {
    List<String> formatted = new ArrayList<>(paths.size());
    for (Path path : paths) {
      formatted.add(ModuleDag.toUnixPathString(path));
    }
    Collections.sort(formatted);
    return formatted;
  }

  private static Set<String> toPathStringSet(Collection<Path> paths) {
    Set<String> formatted = new TreeSet<>();
    for (Path path : paths) {
      formatted.add(ModuleDag.toUnixPathString(path));
    }
    return formatted;
  }

  private static List<Path> toModulePaths(
      String moduleKey, String fieldName, Collection<String> rawPaths) {
    if (rawPaths == null || rawPaths.isEmpty()) {
      return Collections.emptyList();
    }
    List<Path> paths = new ArrayList<>(rawPaths.size());
    for (String rawPath : rawPaths) {
      if (rawPath == null) {
        throw new IllegalArgumentException(
            "Module '" + moduleKey + "' contains null entry in '" + fieldName + "'");
      }
      paths.add(ModuleDag.normalizeModuleDir(rawPath));
    }
    return paths;
  }

  private static final class DagJson {
    Integer version;
    Map<String, ModuleJson> modules;
  }

  private static final class ModuleJson {
    String coordinate;
    String packaging;
    List<String> children;
    Set<String> dependencies;
    Set<String> pinnedExternal;
  }
}

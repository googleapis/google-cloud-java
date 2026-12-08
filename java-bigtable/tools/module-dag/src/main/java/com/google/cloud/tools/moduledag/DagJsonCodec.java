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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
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

/** Strict, deterministic JSON serializer and parser for {@link ModuleDag} backed by Gson. */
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
    String content = new String(Files.readAllBytes(inputFile), StandardCharsets.UTF_8);
    return fromJson(content);
  }

  public static ModuleDag fromJson(String json) {
    if (json == null) {
      throw new IllegalArgumentException("DAG JSON must not be null");
    }
    try (JsonReader reader = new JsonReader(new StringReader(json))) {
      reader.setStrictness(Strictness.STRICT);
      if (reader.peek() == JsonToken.END_DOCUMENT) {
        throw new IllegalArgumentException("Empty DAG JSON");
      }
      ModuleDag dag = readDagObject(reader);
      if (reader.peek() != JsonToken.END_DOCUMENT) {
        throw new IllegalArgumentException("Unexpected trailing content in DAG JSON");
      }
      return dag;
    } catch (IOException | IllegalStateException | NumberFormatException e) {
      throw new IllegalArgumentException("Invalid DAG JSON: " + e.getMessage(), e);
    }
  }

  private static ModuleDag readDagObject(JsonReader reader) throws IOException {
    if (reader.peek() != JsonToken.BEGIN_OBJECT) {
      throw new IllegalArgumentException("DAG JSON root must be a JSON object");
    }
    reader.beginObject();
    Set<String> seenKeys = new HashSet<>();
    boolean hasVersion = false;
    int version = 0;
    Map<Path, ModuleNode> modulesByDir = null;

    while (reader.hasNext()) {
      String key = reader.nextName();
      if (!seenKeys.add(key)) {
        throw new IllegalArgumentException("Duplicate top-level field in DAG JSON: '" + key + "'");
      }
      switch (key) {
        case "version":
          if (reader.peek() != JsonToken.NUMBER) {
            throw new IllegalArgumentException("Field 'version' must be an integer");
          }
          version = reader.nextInt();
          hasVersion = true;
          break;
        case "modules":
          modulesByDir = readModulesObject(reader);
          break;
        default:
          throw new IllegalArgumentException("Unknown top-level field in DAG JSON: '" + key + "'");
      }
    }
    reader.endObject();

    if (!hasVersion) {
      throw new IllegalArgumentException("Missing 'version' field in DAG JSON");
    }
    if (version != FORMAT_VERSION) {
      throw new IllegalArgumentException("Unsupported DAG JSON version: " + version);
    }
    if (modulesByDir == null) {
      throw new IllegalArgumentException("Missing 'modules' field in DAG JSON");
    }
    return new ModuleDag(modulesByDir);
  }

  private static Map<Path, ModuleNode> readModulesObject(JsonReader reader) throws IOException {
    if (reader.peek() != JsonToken.BEGIN_OBJECT) {
      throw new IllegalArgumentException("Field 'modules' must be a JSON object");
    }
    reader.beginObject();
    Map<Path, ModuleNode> modulesByDir = new TreeMap<>(ModuleDag.UNIX_PATH_COMPARATOR);
    while (reader.hasNext()) {
      String rawKey = reader.nextName();
      Path moduleDir = ModuleDag.normalizeModuleDir(rawKey);
      ModuleNode node = readModuleNode(reader, rawKey, moduleDir);
      if (modulesByDir.put(moduleDir, node) != null) {
        throw new IllegalArgumentException(
            "Duplicate normalized module key in DAG JSON: '"
                + ModuleDag.displayPath(moduleDir)
                + "'");
      }
    }
    reader.endObject();
    return modulesByDir;
  }

  private static ModuleNode readModuleNode(JsonReader reader, String rawKey, Path moduleDir)
      throws IOException {
    if (reader.peek() != JsonToken.BEGIN_OBJECT) {
      throw new IllegalArgumentException("Module '" + rawKey + "' must be a JSON object");
    }
    reader.beginObject();
    Set<String> seenFields = new HashSet<>();
    String coordinateText = null;
    String packaging = null;
    List<Path> children = Collections.emptyList();
    List<Path> dependencies = Collections.emptyList();
    List<Path> pinnedExternal = Collections.emptyList();

    while (reader.hasNext()) {
      String field = reader.nextName();
      if (!seenFields.add(field)) {
        throw new IllegalArgumentException(
            "Duplicate field '" + field + "' in module '" + rawKey + "'");
      }
      switch (field) {
        case "coordinate":
          coordinateText = readRequiredString(reader, rawKey, "coordinate");
          break;
        case "packaging":
          packaging = readRequiredString(reader, rawKey, "packaging");
          break;
        case "children":
          children = readPathArray(reader, rawKey, "children");
          break;
        case "dependencies":
          dependencies = readPathArray(reader, rawKey, "dependencies");
          break;
        case "pinnedExternal":
          pinnedExternal = readPathArray(reader, rawKey, "pinnedExternal");
          break;
        default:
          throw new IllegalArgumentException(
              "Unknown field '" + field + "' in module '" + rawKey + "'");
      }
    }
    reader.endObject();

    if (coordinateText == null
        || coordinateText.trim().isEmpty()
        || packaging == null
        || packaging.trim().isEmpty()) {
      throw new IllegalArgumentException(
          "Module '" + rawKey + "' missing required coordinate/packaging");
    }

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

    return new ModuleNode(
        moduleDir,
        MavenCoordinate.parse(coordinateText),
        packaging,
        children,
        dependencies,
        pinnedExternal);
  }

  private static String readRequiredString(JsonReader reader, String moduleKey, String fieldName)
      throws IOException {
    if (reader.peek() != JsonToken.STRING) {
      throw new IllegalArgumentException(
          "Field '" + fieldName + "' in module '" + moduleKey + "' must be a string");
    }
    return reader.nextString();
  }

  private static List<Path> readPathArray(JsonReader reader, String moduleKey, String fieldName)
      throws IOException {
    if (reader.peek() != JsonToken.BEGIN_ARRAY) {
      throw new IllegalArgumentException(
          "Field '" + fieldName + "' in module '" + moduleKey + "' must be an array");
    }
    reader.beginArray();
    List<Path> paths = new ArrayList<>();
    while (reader.hasNext()) {
      if (reader.peek() != JsonToken.STRING) {
        throw new IllegalArgumentException(
            "Field '" + fieldName + "' in module '" + moduleKey + "' must contain only strings");
      }
      paths.add(ModuleDag.normalizeModuleDir(reader.nextString()));
    }
    reader.endArray();
    return paths;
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

  private static final class DagJson {
    int version;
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

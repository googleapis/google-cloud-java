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
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Deterministic JSON serializer and parser for {@link ModuleDag} backed by Gson. */
public final class DagJsonCodec {
  private static final int FORMAT_VERSION = 1;
  private static final Gson GSON =
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

  private DagJsonCodec() {}

  public static String toJson(ModuleDag dag) {
    DagDto dto = new DagDto();
    dto.version = FORMAT_VERSION;
    dto.modules = new TreeMap<String, NodeDto>();
    for (ModuleNode node : dag.modules().values()) {
      NodeDto nodeDto = new NodeDto();
      nodeDto.ga = node.ga();
      nodeDto.packaging = node.packaging();
      nodeDto.children = node.children().isEmpty() ? null : node.children();
      nodeDto.deps = node.deps().isEmpty() ? null : node.deps();
      nodeDto.pinnedExternal = node.pinnedExternal().isEmpty() ? null : node.pinnedExternal();
      dto.modules.put(node.path(), nodeDto);
    }
    return GSON.toJson(dto) + "\n";
  }

  public static void write(ModuleDag dag, Path path) throws IOException {
    if (path.getParent() != null) {
      Files.createDirectories(path.getParent());
    }
    Files.write(path, toJson(dag).getBytes(StandardCharsets.UTF_8));
  }

  public static ModuleDag read(Path path) throws IOException {
    String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    return fromJson(content);
  }

  public static ModuleDag fromJson(String json) {
    DagDto dto = GSON.fromJson(json, DagDto.class);
    if (dto == null) {
      throw new IllegalArgumentException("Empty DAG JSON");
    }
    if (dto.version != FORMAT_VERSION) {
      throw new IllegalArgumentException("Unsupported DAG JSON version: " + dto.version);
    }
    if (dto.modules == null) {
      throw new IllegalArgumentException("Missing 'modules' field in DAG JSON");
    }

    Map<String, ModuleNode> modules = new TreeMap<String, ModuleNode>();
    for (Map.Entry<String, NodeDto> entry : dto.modules.entrySet()) {
      String path = entry.getKey();
      NodeDto nodeDto = entry.getValue();
      if (nodeDto == null || nodeDto.ga == null || nodeDto.packaging == null) {
        throw new IllegalArgumentException("Module '" + path + "' missing required ga/packaging");
      }
      modules.put(
          path,
          new ModuleNode(
              path,
              nodeDto.ga,
              nodeDto.packaging,
              nodeDto.children == null ? Collections.<String>emptyList() : nodeDto.children,
              nodeDto.deps == null ? Collections.<String>emptySet() : nodeDto.deps,
              nodeDto.pinnedExternal == null
                  ? Collections.<String>emptySet()
                  : nodeDto.pinnedExternal));
    }
    return new ModuleDag(modules);
  }

  private static final class DagDto {
    int version;
    Map<String, NodeDto> modules;
  }

  private static final class NodeDto {
    String ga;
    String packaging;
    List<String> children;
    Set<String> deps;
    Set<String> pinnedExternal;
  }
}

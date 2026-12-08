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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Zero-dependency deterministic JSON serializer and strict parser for {@link ModuleDag}.
 *
 * <p>Uses multi-line sorted arrays so single-edge PR edits produce minimal, conflict-free diffs.
 */
public final class DagJsonCodec {
  private static final int FORMAT_VERSION = 1;

  private DagJsonCodec() {}

  public static String toJson(ModuleDag dag) {
    StringBuilder sb = new StringBuilder(512 * 1024);
    sb.append("{\n");
    sb.append("  \"version\": ").append(FORMAT_VERSION).append(",\n");
    sb.append("  \"modules\": {\n");

    int moduleIndex = 0;
    int moduleCount = dag.modules().size();
    for (ModuleNode node : dag.modules().values()) {
      sb.append("    ").append(quote(node.path())).append(": {\n");
      sb.append("      \"ga\": ").append(quote(node.ga())).append(",\n");
      sb.append("      \"packaging\": ").append(quote(node.packaging()));
      appendStringArray(sb, "children", node.children());
      appendStringArray(sb, "deps", node.deps());
      appendStringArray(sb, "pinnedExternal", node.pinnedExternal());
      sb.append("\n    }");
      if (++moduleIndex < moduleCount) {
        sb.append(",");
      }
      sb.append("\n");
    }
    sb.append("  }\n");
    sb.append("}\n");
    return sb.toString();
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
    return new Parser(json).parseDag();
  }

  private static void appendStringArray(StringBuilder sb, String field, Collection<String> values) {
    if (values.isEmpty()) {
      return;
    }
    sb.append(",\n      ").append(quote(field)).append(": [\n");
    int i = 0;
    int size = values.size();
    for (String value : values) {
      sb.append("        ").append(quote(value));
      if (++i < size) {
        sb.append(",");
      }
      sb.append("\n");
    }
    sb.append("      ]");
  }

  private static String quote(String s) {
    StringBuilder sb = new StringBuilder(s.length() + 2);
    sb.append('"');
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      switch (c) {
        case '"':
          sb.append("\\\"");
          break;
        case '\\':
          sb.append("\\\\");
          break;
        case '\n':
          sb.append("\\n");
          break;
        case '\r':
          sb.append("\\r");
          break;
        case '\t':
          sb.append("\\t");
          break;
        default:
          sb.append(c);
      }
    }
    sb.append('"');
    return sb.toString();
  }

  private static final class Parser {
    private final String input;
    private int pos;

    Parser(String input) {
      this.input = input;
    }

    ModuleDag parseDag() {
      expect('{');
      Map<String, ModuleNode> modules = null;
      skipWhitespace();
      while (peek() != '}') {
        String key = readString();
        expect(':');
        if ("version".equals(key)) {
          int version = readInt();
          if (version != FORMAT_VERSION) {
            throw new IllegalArgumentException("Unsupported DAG JSON version: " + version);
          }
        } else if ("modules".equals(key)) {
          modules = readModulesMap();
        } else {
          throw new IllegalArgumentException("Unknown top-level field: " + key);
        }
        skipWhitespace();
        if (peek() == ',') {
          pos++;
          skipWhitespace();
        }
      }
      expect('}');
      skipWhitespace();
      if (pos != input.length()) {
        throw new IllegalArgumentException("Trailing content at position " + pos);
      }
      if (modules == null) {
        throw new IllegalArgumentException("Missing 'modules' field");
      }
      return new ModuleDag(modules);
    }

    private Map<String, ModuleNode> readModulesMap() {
      expect('{');
      Map<String, ModuleNode> map = new TreeMap<String, ModuleNode>();
      skipWhitespace();
      while (peek() != '}') {
        String path = readString();
        expect(':');
        ModuleNode node = readModuleNode(path);
        map.put(path, node);
        skipWhitespace();
        if (peek() == ',') {
          pos++;
          skipWhitespace();
        }
      }
      expect('}');
      return map;
    }

    private ModuleNode readModuleNode(String path) {
      expect('{');
      String ga = null;
      String packaging = null;
      List<String> children = Collections.emptyList();
      List<String> deps = Collections.emptyList();
      List<String> pinnedExternal = Collections.emptyList();

      skipWhitespace();
      while (peek() != '}') {
        String field = readString();
        expect(':');
        if ("ga".equals(field)) {
          ga = readString();
        } else if ("packaging".equals(field)) {
          packaging = readString();
        } else if ("children".equals(field)) {
          children = readStringArray();
        } else if ("deps".equals(field)) {
          deps = readStringArray();
        } else if ("pinnedExternal".equals(field)) {
          pinnedExternal = readStringArray();
        } else {
          throw new IllegalArgumentException("Unknown module field '" + field + "' on " + path);
        }
        skipWhitespace();
        if (peek() == ',') {
          pos++;
          skipWhitespace();
        }
      }
      expect('}');
      if (ga == null || packaging == null) {
        throw new IllegalArgumentException("Module '" + path + "' missing required ga/packaging");
      }
      return new ModuleNode(path, ga, packaging, children, deps, pinnedExternal);
    }

    private List<String> readStringArray() {
      expect('[');
      List<String> list = new ArrayList<String>();
      skipWhitespace();
      while (peek() != ']') {
        list.add(readString());
        skipWhitespace();
        if (peek() == ',') {
          pos++;
          skipWhitespace();
        }
      }
      expect(']');
      return list;
    }

    private int readInt() {
      skipWhitespace();
      int start = pos;
      while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
        pos++;
      }
      if (pos == start) {
        throw new IllegalArgumentException("Expected integer at position " + pos);
      }
      return Integer.parseInt(input.substring(start, pos));
    }

    private String readString() {
      expect('"');
      StringBuilder sb = new StringBuilder();
      while (pos < input.length()) {
        char c = input.charAt(pos++);
        if (c == '"') {
          return sb.toString();
        }
        if (c == '\\') {
          if (pos >= input.length()) {
            throw new IllegalArgumentException("Unterminated escape at position " + pos);
          }
          char esc = input.charAt(pos++);
          switch (esc) {
            case '"':
            case '\\':
            case '/':
              sb.append(esc);
              break;
            case 'n':
              sb.append('\n');
              break;
            case 'r':
              sb.append('\r');
              break;
            case 't':
              sb.append('\t');
              break;
            default:
              throw new IllegalArgumentException("Unsupported escape \\" + esc);
          }
        } else {
          sb.append(c);
        }
      }
      throw new IllegalArgumentException("Unterminated string literal");
    }

    private void expect(char expected) {
      skipWhitespace();
      if (pos >= input.length() || input.charAt(pos) != expected) {
        throw new IllegalArgumentException("Expected '" + expected + "' at position " + pos);
      }
      pos++;
    }

    private char peek() {
      skipWhitespace();
      if (pos >= input.length()) {
        throw new IllegalArgumentException("Unexpected end of JSON at position " + pos);
      }
      return input.charAt(pos);
    }

    private void skipWhitespace() {
      while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
        pos++;
      }
    }
  }
}

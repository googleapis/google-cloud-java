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

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.cloud.tools.moduledag.model.MavenCoordinate;
import com.google.cloud.tools.moduledag.model.ModuleDag;
import com.google.cloud.tools.moduledag.model.ModuleNode;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link MavenCoordinate}, {@link ModuleDag}, and {@link DagJsonCodec}. */
public class ModuleDagAndCodecTest {

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @Test
  public void dependenciesAndDependents_queriesMatchGraph() throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);

    assertThat(dag.dependencies(Collections.singletonList(Paths.get("svc-a")), false))
        .containsExactly(
            Paths.get("core-lib"), Paths.get("shared-bom"), Paths.get("shared-parent"));
    assertThat(dag.dependencies(Collections.singletonList(Paths.get("svc-a")), true))
        .containsExactly(
            Paths.get("core-lib"),
            Paths.get("shared-bom"),
            Paths.get("shared-parent"),
            Paths.get("svc-a"),
            Paths.get("svc-a/client"));
    assertThat(
            ModuleDag.toTopLevelDirs(
                dag.dependencies(Collections.singletonList(Paths.get("svc-a")), true)))
        .containsExactly(
            Paths.get("core-lib"),
            Paths.get("shared-bom"),
            Paths.get("shared-parent"),
            Paths.get("svc-a"));

    assertThat(dag.dependents(Collections.singletonList(Paths.get("svc-a")), false))
        .containsExactly(Paths.get("svc-b/client"));
    assertThat(
            ModuleDag.toTopLevelDirs(
                dag.dependents(Collections.singletonList(Paths.get("svc-a")), false)))
        .containsExactly(Paths.get("svc-b"));
  }

  @Test
  public void mavenCoordinateAndNormalizeModuleDir_validateInputs() {
    MavenCoordinate parsed = MavenCoordinate.parse("com.google.cloud:google-cloud-bigtable");
    assertThat(parsed.groupId()).isEqualTo("com.google.cloud");
    assertThat(parsed.artifactId()).isEqualTo("google-cloud-bigtable");
    assertThat(parsed.toString()).isEqualTo("com.google.cloud:google-cloud-bigtable");

    assertThrows(IllegalArgumentException.class, () -> MavenCoordinate.parse("missing-colon"));
    assertThrows(IllegalArgumentException.class, () -> new MavenCoordinate("bad:group", "art"));
    assertThrows(IllegalArgumentException.class, () -> new MavenCoordinate("   ", "art"));

    assertThat(ModuleDag.normalizeModuleDir("./java-bigtable/"))
        .isEqualTo(Paths.get("java-bigtable"));
    assertThat(ModuleDag.normalizeModuleDir("a\\b//c")).isEqualTo(Paths.get("a/b/c"));
    assertThat(ModuleDag.normalizeModuleDir("..foo")).isEqualTo(Paths.get("..foo"));
    assertThat(ModuleDag.normalizeModuleDir(".")).isEqualTo(ModuleDag.ROOT_MODULE_DIR);
    assertThat(ModuleDag.normalizeModuleDir("")).isEqualTo(ModuleDag.ROOT_MODULE_DIR);

    assertThrows(
        IllegalArgumentException.class,
        () -> ModuleDag.normalizeModuleDir(Paths.get("/absolute/path")));
    assertThrows(IllegalArgumentException.class, () -> ModuleDag.normalizeModuleDir("../outside"));
    assertThrows(
        IllegalArgumentException.class, () -> ModuleDag.normalizeModuleDir("a/../../outside"));
  }

  @Test
  public void moduleDagAndCodec_validateGraphAndJsonInvariants() {
    Map<Path, ModuleNode> danglingMap = new HashMap<>();
    danglingMap.put(
        Paths.get("a"),
        new ModuleNode(
            Paths.get("a"),
            new MavenCoordinate("com.example", "a"),
            "jar",
            Collections.emptyList(),
            Collections.singletonList(Paths.get("missing")),
            Collections.emptySet()));
    assertThrows(IllegalArgumentException.class, () -> new ModuleDag(danglingMap));

    assertThrows(IllegalArgumentException.class, () -> DagJsonCodec.fromJson(null));
    assertThrows(IllegalArgumentException.class, () -> DagJsonCodec.fromJson(""));
    assertThrows(IllegalArgumentException.class, () -> DagJsonCodec.fromJson("{\"modules\":{}}"));
    assertThrows(
        IllegalArgumentException.class,
        () -> DagJsonCodec.fromJson("{\"version\": 99, \"modules\":{}}"));
    assertThrows(
        IllegalArgumentException.class,
        () -> DagJsonCodec.fromJson("/* comment */ {\"version\":1,\"modules\":{}}"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DagJsonCodec.fromJson(
                "{\"version\":1,\"modules\":{\"a\":{\"coordinate\":\"g:a\",\"packaging\":\"jar\","
                    + "\"dependencies\":[null]}}}"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DagJsonCodec.fromJson(
                "{\"version\":1,\"modules\":{"
                    + "\"a\":{\"coordinate\":\"g:a\",\"packaging\":\"jar\"},"
                    + "\"./a\":{\"coordinate\":\"g:a\",\"packaging\":\"jar\"}}}"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DagJsonCodec.fromJson(
                "{\"version\":1,\"modules\":{"
                    + "\"a\":{\"coordinate\":\"g:a\",\"packaging\":\"jar\","
                    + "\"dependencies\":[\"b\"],\"pinnedExternal\":[\"b\"]},"
                    + "\"b\":{\"coordinate\":\"g:b\",\"packaging\":\"jar\"}}}"));
  }
}

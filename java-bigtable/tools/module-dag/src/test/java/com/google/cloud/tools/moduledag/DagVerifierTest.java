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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link DagVerifier} (via {@link PomGraphBuilder#verify}). */
public class DagVerifierTest {

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @Test
  public void verifyScoped_succeedsOnSparseCheckoutAndCatchesDriftWithoutCascade()
      throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    Path dagFile = repoRoot.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();
    DagJsonCodec.write(builder.buildFull(repoRoot), dagFile);

    assertThat(builder.verify(repoRoot, dagFile, Collections.emptyList())).isEmpty();
    assertThat(
            builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a/client"))))
        .isEmpty();
    assertThat(
            builder.verify(
                repoRoot, dagFile, Arrays.asList(Paths.get("svc-a"), Paths.get("svc-b"))))
        .isEmpty();
    assertThat(
            builder.verify(repoRoot, dagFile, Collections.singletonList(ModuleDag.ROOT_MODULE_DIR)))
        .isEmpty();

    // Bumping pinnedExternal pubsub-bom version to match on-disk 1.5.0-SNAPSHOT is caught
    Path sharedParentPom = repoRoot.resolve("shared-parent/pom.xml");
    String originalSharedParent =
        new String(Files.readAllBytes(sharedParentPom), StandardCharsets.UTF_8);
    Files.write(
        sharedParentPom,
        originalSharedParent
            .replace("<version>1.0.0</version>", "<version>1.5.0-SNAPSHOT</version>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> unpinnedErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(unpinnedErrors).isNotEmpty();
    assertThat(unpinnedErrors.toString()).contains("pubsub-bom");
    Files.write(sharedParentPom, originalSharedParent.getBytes(StandardCharsets.UTF_8));

    // Simulate sparse checkout for svc-a: delete pubsub-bom and svc-b from disk
    Files.delete(repoRoot.resolve("pubsub-bom/pom.xml"));
    Files.delete(repoRoot.resolve("svc-b/client/pom.xml"));
    Files.delete(repoRoot.resolve("svc-b/pom.xml"));
    assertThat(builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a"))))
        .isEmpty();

    // Inject an undeclared dependency on svc-b/client into svc-a/client/pom.xml
    Path svcAClientPom = repoRoot.resolve("svc-a/client/pom.xml");
    String originalClientPom =
        new String(Files.readAllBytes(svcAClientPom), StandardCharsets.UTF_8);
    Files.write(
        svcAClientPom,
        originalClientPom
            .replace(
                "</dependencies>",
                "  <dependency><groupId>com.example</groupId><artifactId>svc-b-client</artifactId>"
                    + "<version>4.0.0-SNAPSHOT</version></dependency>\n  </dependencies>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> driftErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(driftErrors).isNotEmpty();
    assertThat(driftErrors.toString()).contains("svc-b/client");

    // Restore svc-a/client, then remove required shared-bom/pom.xml -> reports ONLY the missing
    // sparse POM, without misleading cascading "Undeclared monorepo dependency" errors.
    Files.write(svcAClientPom, originalClientPom.getBytes(StandardCharsets.UTF_8));
    Files.delete(repoRoot.resolve("shared-bom/pom.xml"));

    List<String> missingErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(missingErrors).hasSize(1);
    assertThat(missingErrors.get(0)).contains("Incomplete sparse checkout");
    assertThat(missingErrors.get(0)).contains("shared-bom/pom.xml");
  }

  @Test
  public void verifyScoped_catchesRootChangesPackagingEscapingModuleUnknownTargetAndCycles()
      throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    Path dagFile = repoRoot.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();
    DagJsonCodec.write(builder.buildFull(repoRoot), dagFile);

    // 1. Added top-level module in root pom.xml
    Path rootPom = repoRoot.resolve("pom.xml");
    String originalRootPom = new String(Files.readAllBytes(rootPom), StandardCharsets.UTF_8);
    Files.write(
        rootPom,
        originalRootPom
            .replace("</modules>", "    <module>svc-new</module>\n  </modules>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> rootErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(rootErrors.toString()).contains("svc-new");

    // 2. Escaping <module>../outside</module> returns error cleanly instead of throwing
    Files.write(
        rootPom,
        originalRootPom
            .replace("</modules>", "    <module>../outside</module>\n  </modules>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> escapeErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(escapeErrors).isNotEmpty();
    assertThat(escapeErrors.toString()).contains("escape repo root");
    Files.write(rootPom, originalRootPom.getBytes(StandardCharsets.UTF_8));

    // 3. Removed dependency and changed packaging on svc-a/client
    Path svcAClientPom = repoRoot.resolve("svc-a/client/pom.xml");
    String originalClientPom =
        new String(Files.readAllBytes(svcAClientPom), StandardCharsets.UTF_8);
    Files.write(
        svcAClientPom,
        originalClientPom
            .replaceAll("(?s)<dependencies>.*</dependencies>", "<packaging>pom</packaging>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> clientErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(clientErrors.toString()).contains("core-lib");
    assertThat(clientErrors.toString()).contains("packaging changed");
    Files.write(svcAClientPom, originalClientPom.getBytes(StandardCharsets.UTF_8));

    // 4. Unknown target reports clear error
    List<String> unknownErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("does-not-exist")));
    assertThat(unknownErrors).hasSize(1);
    assertThat(unknownErrors.get(0)).contains("Unknown target module");

    // 5. Cycle manually introduced in module-dag.json is rejected by scoped verify
    String dagJson = new String(Files.readAllBytes(dagFile), StandardCharsets.UTF_8);
    String cyclicJson =
        dagJson.replace(
            "\"shared-bom\": {\n"
                + "      \"coordinate\": \"com.example:shared-bom\",\n"
                + "      \"packaging\": \"pom\"\n"
                + "    }",
            "\"shared-bom\": {\n"
                + "      \"coordinate\": \"com.example:shared-bom\",\n"
                + "      \"packaging\": \"pom\",\n"
                + "      \"dependencies\": [\n"
                + "        \"shared-parent\"\n"
                + "      ]\n"
                + "    }");
    Files.write(dagFile, cyclicJson.getBytes(StandardCharsets.UTF_8));
    List<String> cycleErrors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(cycleErrors.toString()).contains("Cycle detected");
  }

  @Test
  public void verifyScoped_resolvesParentPropertyVersionForOnDiskPinnedTarget() throws IOException {
    // Regression test: pinnedExternal target POM declares <version>${shared.prop}</version>
    // defined in its parent; verifyScoped must resolve it before deciding if it matches.
    Path repoRoot = tempFolder.newFolder("pinned-prop-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>parent-pom</module>\n"
            + "    <module>pinned-lib</module>\n"
            + "    <module>svc-a</module>\n"
            + "  </modules>\n"
            + "</project>\n");
    TestFixtures.writePom(
        repoRoot.resolve("parent-pom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>parent-pom</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <properties>\n"
            + "    <pinned.lib.version>3.0.0-SNAPSHOT</pinned.lib.version>\n"
            + "  </properties>\n"
            + "</project>\n");
    TestFixtures.writePom(
        repoRoot.resolve("pinned-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>pinned-lib</artifactId>\n"
            + "  <version>${pinned.lib.version}</version>\n"
            + "</project>\n");
    Path svcAPom = repoRoot.resolve("svc-a/pom.xml");
    TestFixtures.writePom(
        svcAPom,
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>svc-a</artifactId>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>pinned-lib</artifactId>\n"
            + "      <version>2.0.0</version>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    Path dagFile = repoRoot.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();
    DagJsonCodec.write(builder.buildFull(repoRoot), dagFile);
    assertThat(builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a"))))
        .isEmpty();

    // Bump svc-a's dependency from 2.0.0 to 3.0.0-SNAPSHOT -> must detect transition from
    // pinnedExternal to dependency even though pinned-lib uses ${pinned.lib.version}!
    String originalSvcA = new String(Files.readAllBytes(svcAPom), StandardCharsets.UTF_8);
    Files.write(
        svcAPom,
        originalSvcA
            .replace("<version>2.0.0</version>", "<version>3.0.0-SNAPSHOT</version>")
            .getBytes(StandardCharsets.UTF_8));
    List<String> errors =
        builder.verify(repoRoot, dagFile, Collections.singletonList(Paths.get("svc-a")));
    assertThat(errors).isNotEmpty();
    assertThat(errors.toString()).contains("pinned-lib");
  }

  @Test
  public void verifyFull_catchesFormattingMismatchMissingFileAndInvalidJson() throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    Path dagFile = repoRoot.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();

    assertThat(builder.verify(repoRoot, dagFile, Collections.emptyList()).toString())
        .contains("does not exist");

    DagJsonCodec.write(builder.buildFull(repoRoot), dagFile);
    String canonicalJson = new String(Files.readAllBytes(dagFile), StandardCharsets.UTF_8);
    Files.write(dagFile, (canonicalJson + "\n").getBytes(StandardCharsets.UTF_8));
    assertThat(builder.verify(repoRoot, dagFile, Collections.emptyList()).toString())
        .contains("formatting differs");

    Files.write(dagFile, "{not valid json".getBytes(StandardCharsets.UTF_8));
    assertThat(builder.verify(repoRoot, dagFile, Collections.emptyList()).toString())
        .contains("Invalid DAG file");
  }
}

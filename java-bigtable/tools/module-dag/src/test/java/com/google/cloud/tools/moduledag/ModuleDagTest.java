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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link PomGraphBuilder}, {@link ModuleDag}, {@link DagJsonCodec}, and CLI. */
public class ModuleDagTest {

  @Rule public TemporaryFolder tmp = new TemporaryFolder();

  /**
   * Creates a realistic miniature monorepo with: - root aggregator pom.xml - shared-parent
   * (packaging=pom) importing shared-bom (SNAPSHOT) and pinned external pubsub-bom - shared-bom
   * (packaging=pom) managing core-lib (SNAPSHOT) via property interpolation - core-lib (jar) with
   * parent=shared-parent - pubsub-bom (pom, at newer SNAPSHOT than the pinned release imported by
   * shared-parent) - svc-a (aggregator) -> svc-a/client (jar) depending on core-lib (unversioned,
   * from BOM) - svc-b (aggregator) -> svc-b/client (jar) depending on svc-a/client (in a profile)
   */
  private Path createFixtureRepo() throws IOException {
    Path root = tmp.newFolder("repo").toPath();

    writePom(
        root.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>mono-root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>shared-parent</module>\n"
            + "    <module>shared-bom</module>\n"
            + "    <module>core-lib</module>\n"
            + "    <module>pubsub-bom</module>\n"
            + "    <module>svc-a</module>\n"
            + "    <module>svc-b</module>\n"
            + "  </modules>\n"
            + "</project>\n");

    writePom(
        root.resolve("shared-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>shared-bom</artifactId>\n"
            + "  <version>2.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <properties>\n"
            + "    <core.version>2.1.0-SNAPSHOT</core.version>\n"
            + "  </properties>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>core-lib</artifactId>\n"
            + "        <version>${core.version}</version>\n"
            + "      </dependency>\n"
            + "      <dependency>\n"
            + "        <groupId>org.external</groupId>\n"
            + "        <artifactId>external-bom</artifactId>\n"
            + "        <version>9.9.9</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    writePom(
        root.resolve("shared-parent/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>shared-parent</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>shared-bom</artifactId>\n"
            + "        <version>2.0.0-SNAPSHOT</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>pubsub-bom</artifactId>\n"
            + "        <version>1.0.0</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    writePom(
        root.resolve("pubsub-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>pubsub-bom</artifactId>\n"
            + "  <version>1.5.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "</project>\n");

    writePom(
        root.resolve("core-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>shared-parent</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../shared-parent/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>core-lib</artifactId>\n"
            + "  <version>2.1.0-SNAPSHOT</version>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>org.external</groupId>\n"
            + "      <artifactId>some-lib</artifactId>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    writePom(
        root.resolve("svc-a/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>shared-parent</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../shared-parent/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>svc-a-parent</artifactId>\n"
            + "  <version>3.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>client</module>\n"
            + "  </modules>\n"
            + "</project>\n");

    writePom(
        root.resolve("svc-a/client/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>svc-a-parent</artifactId>\n"
            + "    <version>3.0.0-SNAPSHOT</version>\n"
            + "  </parent>\n"
            + "  <artifactId>svc-a-client</artifactId>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>core-lib</artifactId>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    writePom(
        root.resolve("svc-b/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>shared-parent</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../shared-parent/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>svc-b-parent</artifactId>\n"
            + "  <version>4.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>client</module>\n"
            + "  </modules>\n"
            + "</project>\n");

    writePom(
        root.resolve("svc-b/client/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>svc-b-parent</artifactId>\n"
            + "    <version>4.0.0-SNAPSHOT</version>\n"
            + "  </parent>\n"
            + "  <artifactId>svc-b-client</artifactId>\n"
            + "  <profiles>\n"
            + "    <profile>\n"
            + "      <id>enable-it</id>\n"
            + "      <dependencies>\n"
            + "        <dependency>\n"
            + "          <groupId>com.example</groupId>\n"
            + "          <artifactId>svc-a-client</artifactId>\n"
            + "          <version>3.0.0-SNAPSHOT</version>\n"
            + "        </dependency>\n"
            + "      </dependencies>\n"
            + "    </profile>\n"
            + "  </profiles>\n"
            + "</project>\n");

    return root;
  }

  private static void writePom(Path path, String content) throws IOException {
    Files.createDirectories(path.getParent());
    Files.write(path, content.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  public void buildFull_tracksParentsBomsProfileDepsAndPinnedExternals() throws IOException {
    Path repo = createFixtureRepo();
    ModuleDag dag = new PomGraphBuilder().buildFull(repo);

    // shared-parent imports shared-bom (matching version) and pins pubsub-bom (external release)
    assertThat(dag.get("shared-parent").deps()).containsExactly("shared-bom");
    assertThat(dag.get("shared-parent").pinnedExternal()).containsExactly("pubsub-bom");

    // svc-a/client resolves unversioned core-lib through shared-parent -> shared-bom
    // (${core.version})
    assertThat(dag.get("svc-a/client").deps()).containsExactly("core-lib", "svc-a");

    // svc-b/client picks up profile-scoped dependency on svc-a/client
    assertThat(dag.get("svc-b/client").deps()).containsExactly("svc-a/client", "svc-b");

    // JSON round-trip is lossless and deterministic
    String json = DagJsonCodec.toJson(dag);
    assertThat(DagJsonCodec.fromJson(json).modules()).isEqualTo(dag.modules());
  }

  @Test
  public void dependenciesAndDependents_queriesMatchGraph() throws IOException {
    Path repo = createFixtureRepo();
    ModuleDag dag = new PomGraphBuilder().buildFull(repo);

    assertThat(dag.dependencies(Collections.singletonList("svc-a"), false))
        .containsExactly("core-lib", "shared-bom", "shared-parent");
    assertThat(dag.dependencies(Collections.singletonList("svc-a"), true))
        .containsExactly("core-lib", "shared-bom", "shared-parent", "svc-a", "svc-a/client");
    assertThat(ModuleDag.toTopLevelDirs(dag.dependencies(Collections.singletonList("svc-a"), true)))
        .containsExactly("core-lib", "shared-bom", "shared-parent", "svc-a");

    // Reverse dependencies (dependents) of svc-a includes svc-b/client
    assertThat(dag.dependents(Collections.singletonList("svc-a"), false))
        .containsExactly("svc-b/client");
    assertThat(ModuleDag.toTopLevelDirs(dag.dependents(Collections.singletonList("svc-a"), false)))
        .containsExactly("svc-b");
  }

  @Test
  public void verifyScoped_succeedsOnSparseCheckoutAndCatchesDrift() throws IOException {
    Path repo = createFixtureRepo();
    Path dagFile = repo.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();
    DagJsonCodec.write(builder.buildFull(repo), dagFile);

    // Full verify succeeds
    assertThat(builder.verify(repo, dagFile, Collections.<String>emptyList())).isEmpty();

    // Simulate a sparse checkout for svc-a: delete pubsub-bom and svc-b from disk!
    Files.delete(repo.resolve("pubsub-bom/pom.xml"));
    Files.delete(repo.resolve("svc-b/client/pom.xml"));
    Files.delete(repo.resolve("svc-b/pom.xml"));

    // Scoped verify for svc-a succeeds (pubsub-bom is pinnedExternal, svc-b is unrelated)
    assertThat(builder.verify(repo, dagFile, Collections.singletonList("svc-a"))).isEmpty();

    // Inject an undeclared dependency on svc-b/client into svc-a/client/pom.xml
    Path svcAClient = repo.resolve("svc-a/client/pom.xml");
    String orig = new String(Files.readAllBytes(svcAClient), StandardCharsets.UTF_8);
    Files.write(
        svcAClient,
        orig.replace(
                "</dependencies>",
                "  <dependency><groupId>com.example</groupId><artifactId>svc-b-client</artifactId>"
                    + "<version>4.0.0-SNAPSHOT</version></dependency>\n  </dependencies>")
            .getBytes(StandardCharsets.UTF_8));

    List<String> driftErrors = builder.verify(repo, dagFile, Collections.singletonList("svc-a"));
    assertThat(driftErrors).isNotEmpty();
    assertThat(driftErrors.toString()).contains("svc-b/client");

    // Restore svc-a/client, then remove a required dependency POM (shared-bom) -> incomplete sparse
    Files.write(svcAClient, orig.getBytes(StandardCharsets.UTF_8));
    Files.delete(repo.resolve("shared-bom/pom.xml"));

    List<String> missingErrors = builder.verify(repo, dagFile, Collections.singletonList("svc-a"));
    assertThat(missingErrors).isNotEmpty();
    assertThat(missingErrors.toString()).contains("shared-bom/pom.xml");
  }

  @Test
  public void cli_updateVerifyQueryAndWriteSparsePom() throws IOException {
    Path repo = createFixtureRepo();
    Path dagFile = repo.resolve("module-dag.json");
    Path sparsePom = repo.resolve(".sparse-pom.xml");

    assertThat(runCli("--repo-root", repo.toString(), "--dag-file", dagFile.toString(), "update"))
        .isEqualTo(0);
    assertThat(runCli("--repo-root", repo.toString(), "--dag-file", dagFile.toString(), "verify"))
        .isEqualTo(0);
    assertThat(
            runCli(
                "--repo-root",
                repo.toString(),
                "--dag-file",
                dagFile.toString(),
                "verify",
                "svc-a"))
        .isEqualTo(0);

    ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
    int rc =
        new ModuleDagCli(new PrintStream(outBuf), new PrintStream(new ByteArrayOutputStream()))
            .run(
                new String[] {
                  "--repo-root",
                  repo.toString(),
                  "--dag-file",
                  dagFile.toString(),
                  "dependencies",
                  "--comma",
                  "svc-a"
                });
    assertThat(rc).isEqualTo(0);
    assertThat(outBuf.toString("UTF-8").trim()).isEqualTo("core-lib,shared-bom,shared-parent");

    assertThat(
            runCli(
                "--repo-root",
                repo.toString(),
                "--dag-file",
                dagFile.toString(),
                "write-sparse-pom",
                sparsePom.toString(),
                "svc-a"))
        .isEqualTo(0);
    String sparseContent = new String(Files.readAllBytes(sparsePom), StandardCharsets.UTF_8);
    assertThat(sparseContent).contains("<module>svc-a</module>");
    assertThat(sparseContent).contains("<module>shared-bom</module>");
    assertThat(sparseContent).doesNotContain("<module>svc-b</module>");
    assertThat(sparseContent).doesNotContain("<module>pubsub-bom</module>");
  }

  @Test
  public void verifyScoped_catchesAddedTopLevelModuleAndRemovedDependency() throws IOException {
    Path repo = createFixtureRepo();
    Path dagFile = repo.resolve("module-dag.json");
    PomGraphBuilder builder = new PomGraphBuilder();
    DagJsonCodec.write(builder.buildFull(repo), dagFile);

    // Add a new top-level module to root pom.xml without updating module-dag.json
    Path rootPom = repo.resolve("pom.xml");
    String origRoot = new String(Files.readAllBytes(rootPom), StandardCharsets.UTF_8);
    Files.write(
        rootPom,
        origRoot
            .replace("</modules>", "    <module>svc-new</module>\n  </modules>")
            .getBytes(StandardCharsets.UTF_8));

    List<String> rootErrors = builder.verify(repo, dagFile, Collections.singletonList("svc-a"));
    assertThat(rootErrors).isNotEmpty();
    assertThat(rootErrors.toString()).contains("svc-new");

    // Restore root pom.xml and remove core-lib dep from svc-a/client
    Files.write(rootPom, origRoot.getBytes(StandardCharsets.UTF_8));
    Path svcAClient = repo.resolve("svc-a/client/pom.xml");
    String origClient = new String(Files.readAllBytes(svcAClient), StandardCharsets.UTF_8);
    Files.write(
        svcAClient,
        origClient
            .replaceAll("(?s)<dependencies>.*</dependencies>", "")
            .getBytes(StandardCharsets.UTF_8));

    List<String> removedErrors = builder.verify(repo, dagFile, Collections.singletonList("svc-a"));
    assertThat(removedErrors).isNotEmpty();
    assertThat(removedErrors.toString()).contains("core-lib");
  }

  @Test
  public void buildFull_rejectsModuleCycle() throws IOException {
    Path repo = tmp.newFolder("cyclic-repo").toPath();
    writePom(
        repo.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules><module>a</module><module>b</module></modules>\n"
            + "</project>\n");
    writePom(
        repo.resolve("a/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>a</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <dependencies>\n"
            + "    <dependency><groupId>com.example</groupId><artifactId>b</artifactId>"
            + "<version>1.0.0-SNAPSHOT</version></dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");
    writePom(
        repo.resolve("b/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>b</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <dependencies>\n"
            + "    <dependency><groupId>com.example</groupId><artifactId>a</artifactId>"
            + "<version>1.0.0-SNAPSHOT</version></dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    try {
      new PomGraphBuilder().buildFull(repo);
      throw new AssertionError("Expected cycle detection exception");
    } catch (IllegalStateException expected) {
      assertThat(expected.getMessage()).contains("Cycle detected");
    }
  }

  private int runCli(String... args) throws IOException {
    return new ModuleDagCli(
            new PrintStream(new ByteArrayOutputStream()),
            new PrintStream(new ByteArrayOutputStream()))
        .run(args);
  }
}

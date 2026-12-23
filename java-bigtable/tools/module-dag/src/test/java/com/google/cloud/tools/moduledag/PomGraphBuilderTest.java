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
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link PomGraphBuilder}. */
public class PomGraphBuilderTest {

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @Test
  public void buildFull_tracksParentsBomsProfileDepsAndPinnedExternals() throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);

    assertThat(dag.get(Paths.get("shared-parent")).coordinate())
        .isEqualTo(new MavenCoordinate("com.example", "shared-parent"));
    assertThat(dag.get(Paths.get("shared-parent")).dependencies())
        .containsExactly(Paths.get("shared-bom"));
    assertThat(dag.get(Paths.get("shared-parent")).pinnedExternal())
        .containsExactly(Paths.get("pubsub-bom"));

    assertThat(dag.get(Paths.get("svc-a/client")).dependencies())
        .containsExactly(Paths.get("core-lib"), Paths.get("svc-a"));
    assertThat(dag.get(Paths.get("svc-b/client")).dependencies())
        .containsExactly(Paths.get("svc-a/client"), Paths.get("svc-b"));

    String json = DagJsonCodec.toJson(dag);
    assertThat(DagJsonCodec.fromJson(json).modules()).isEqualTo(dag.modules());
  }

  @Test
  public void buildFull_retainsImportedBomContainingUnversionedExternalDependency()
      throws IOException {
    Path repoRoot = tempFolder.newFolder("bom-ext-dep-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>bom-with-ext-dep</module>\n"
            + "    <module>mono-lib</module>\n"
            + "    <module>consumer</module>\n"
            + "  </modules>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("bom-with-ext-dep/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>bom-with-ext-dep</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>org.external</groupId>\n"
            + "        <artifactId>external-bom</artifactId>\n"
            + "        <version>9.9.9</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>mono-lib</artifactId>\n"
            + "        <version>1.0.0-SNAPSHOT</version>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>org.external</groupId>\n"
            + "      <artifactId>unversioned-ext-lib</artifactId>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("mono-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>mono-lib</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("consumer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>consumer</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>bom-with-ext-dep</artifactId>\n"
            + "        <version>1.0.0-SNAPSHOT</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>mono-lib</artifactId>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "</project>\n");

    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    assertThat(dag.get(Paths.get("consumer")).dependencies())
        .containsExactly(Paths.get("bom-with-ext-dep"), Paths.get("mono-lib"));
    assertThat(dag.get(Paths.get("consumer")).pinnedExternal()).isEmpty();
  }

  @Test
  public void buildFull_resolvesTransitiveBomsClassifiersManagedPluginsAndExtensions()
      throws IOException {
    Path repoRoot = tempFolder.newFolder("advanced-repo").toPath();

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
            + "    <module>bom-outer</module>\n"
            + "    <module>bom-inner</module>\n"
            + "    <module>lib-base</module>\n"
            + "    <module>custom-plugin</module>\n"
            + "    <module>custom-ext</module>\n"
            + "    <module>consumer</module>\n"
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
            + "    <bom.outer.version>1.0.0-SNAPSHOT</bom.outer.version>\n"
            + "  </properties>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>bom-outer</artifactId>\n"
            + "        <version>${bom.outer.version}</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "  <build>\n"
            + "    <pluginManagement>\n"
            + "      <plugins>\n"
            + "        <plugin>\n"
            + "          <groupId>com.example</groupId>\n"
            + "          <artifactId>custom-plugin</artifactId>\n"
            + "          <version>1.0.0-SNAPSHOT</version>\n"
            + "        </plugin>\n"
            + "      </plugins>\n"
            + "    </pluginManagement>\n"
            + "  </build>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("bom-outer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>bom-outer</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>bom-inner</artifactId>\n"
            + "        <version>1.0.0-SNAPSHOT</version>\n"
            + "        <type>pom</type>\n"
            + "        <scope>import</scope>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("bom-inner/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>bom-inner</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>lib-base</artifactId>\n"
            + "        <version>0.9.0</version>\n"
            + "      </dependency>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>lib-base</artifactId>\n"
            + "        <classifier>testlib</classifier>\n"
            + "        <version>1.0.0-SNAPSHOT</version>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("lib-base/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath/>\n"
            + "  </parent>\n"
            + "  <artifactId>lib-base</artifactId>\n"
            + "  <version>${project.parent.version}</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("custom-plugin/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>custom-plugin</artifactId>\n"
            + "  <packaging>maven-plugin</packaging>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("custom-ext/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>custom-ext</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("consumer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>consumer</artifactId>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>lib-base</artifactId>\n"
            + "      <classifier>testlib</classifier>\n"
            + "    </dependency>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>consumer</artifactId>\n"
            + "      <version>1.0.0-SNAPSHOT</version>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "  <build>\n"
            + "    <extensions>\n"
            + "      <extension>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>custom-ext</artifactId>\n"
            + "        <version>1.0.0-SNAPSHOT</version>\n"
            + "      </extension>\n"
            + "    </extensions>\n"
            + "    <plugins>\n"
            + "      <plugin>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>custom-plugin</artifactId>\n"
            + "      </plugin>\n"
            + "    </plugins>\n"
            + "  </build>\n"
            + "  <profiles>\n"
            + "    <profile>\n"
            + "      <id>jdk-activated</id>\n"
            + "      <activation><jdk>[11,)</jdk></activation>\n"
            + "    </profile>\n"
            + "  </profiles>\n"
            + "</project>\n");

    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);

    // parent-pom manages custom-plugin without forming a cycle with custom-plugin -> parent-pom
    assertThat(dag.get(Paths.get("parent-pom")).dependencies())
        .containsExactly(Paths.get("bom-outer"));
    assertThat(dag.get(Paths.get("consumer")).dependencies())
        .containsExactly(
            Paths.get("custom-ext"),
            Paths.get("custom-plugin"),
            Paths.get("lib-base"),
            Paths.get("parent-pom"));
    assertThat(dag.get(Paths.get("consumer")).pinnedExternal()).isEmpty();
  }

  @Test
  public void buildFull_rejectsModuleCycleAndDuplicateCoordinates() throws IOException {
    Path cyclicRepo = tempFolder.newFolder("cyclic-repo").toPath();
    TestFixtures.writePom(
        cyclicRepo.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules><module>a</module><module>b</module></modules>\n"
            + "</project>\n");
    TestFixtures.writePom(
        cyclicRepo.resolve("a/pom.xml"),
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
    TestFixtures.writePom(
        cyclicRepo.resolve("b/pom.xml"),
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

    IllegalStateException cycleException =
        assertThrows(
            IllegalStateException.class, () -> new PomGraphBuilder().buildFull(cyclicRepo));
    assertThat(cycleException.getMessage()).contains("Cycle detected");

    Path dupRepo = tempFolder.newFolder("dup-repo").toPath();
    TestFixtures.writePom(
        dupRepo.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules><module>one</module><module>two</module></modules>\n"
            + "</project>\n");
    TestFixtures.writePom(
        dupRepo.resolve("one/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>same</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");
    TestFixtures.writePom(
        dupRepo.resolve("two/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>same</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    IllegalStateException dupException =
        assertThrows(IllegalStateException.class, () -> new PomGraphBuilder().buildFull(dupRepo));
    assertThat(dupException.getMessage()).contains("Duplicate Maven coordinate");
  }
}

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

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link PomGraphBuilder} and {@link PomReferenceExtractor}. */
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
    // Regression test: Maven's DefaultModelValidator aborts importDependencyManagement if an
    // imported BOM (or its parent) has an unversioned external <dependency> whose version lives in
    // a stubbed external BOM. Our offline validator override must preserve the BOM's entries.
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
  public void buildFull_resolvesParentPropertyBomVersionBeforeConsumerAlphabetically()
      throws IOException {
    // Regression test: zzz-bom declares <version>${shared.bom.version}</version> defined only in
    // parent-pom, while aaa-consumer (alphabetically earlier!) imports zzz-bom:2.5.0-SNAPSHOT.
    Path repoRoot = tempFolder.newFolder("deferred-prop-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>aaa-consumer</module>\n"
            + "    <module>mono-lib</module>\n"
            + "    <module>parent-pom</module>\n"
            + "    <module>zzz-bom</module>\n"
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
            + "    <shared.bom.version>2.5.0-SNAPSHOT</shared.bom.version>\n"
            + "  </properties>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("zzz-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>zzz-bom</artifactId>\n"
            + "  <version>${shared.bom.version}</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>mono-lib</artifactId>\n"
            + "        <version>2.5.0-SNAPSHOT</version>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("mono-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>mono-lib</artifactId>\n"
            + "  <version>2.5.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("aaa-consumer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>aaa-consumer</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>zzz-bom</artifactId>\n"
            + "        <version>2.5.0-SNAPSHOT</version>\n"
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
    assertThat(dag.get(Paths.get("aaa-consumer")).dependencies())
        .containsExactly(Paths.get("mono-lib"), Paths.get("zzz-bom"));
    assertThat(dag.get(Paths.get("aaa-consumer")).pinnedExternal()).isEmpty();
  }

  @Test
  public void
      buildFull_resolvesTransitiveBomsClassifiersManagedPluginsExtensionsAndProfileOverrides()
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
            + "    <module>profile-bom</module>\n"
            + "    <module>lib-base</module>\n"
            + "    <module>lib-profile</module>\n"
            + "    <module>lib-top-override</module>\n"
            + "    <module>custom-plugin</module>\n"
            + "    <module>plugin-helper</module>\n"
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
            + "    <top.override.version>0.1.0</top.override.version>\n"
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
            + "          <dependencies>\n"
            + "            <dependency>\n"
            + "              <groupId>com.example</groupId>\n"
            + "              <artifactId>plugin-helper</artifactId>\n"
            + "              <version>1.0.0-SNAPSHOT</version>\n"
            + "            </dependency>\n"
            + "          </dependencies>\n"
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
        repoRoot.resolve("profile-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>profile-bom</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>lib-profile</artifactId>\n"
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
        repoRoot.resolve("lib-profile/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>lib-profile</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("lib-top-override/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>lib-top-override</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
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
        repoRoot.resolve("plugin-helper/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>plugin-helper</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("custom-ext/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>custom-ext</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    // consumer tests:
    // - classifier-sensitive BOM lookup (lib-base:testlib -> 1.0.0-SNAPSHOT vs jar 0.9.0)
    // - self-dependency ignored
    // - pluginManagement version + plugin dep inherited AND partial profile <pluginManagement>
    //   configuring custom-plugin without repeating <version> does not drop managed version
    // - profile property overriding top-level lib-top-override from 0.1.0 to 1.0.0-SNAPSHOT
    // - profile-local BOM import resolving lib-profile
    // - JDK-activated profile does not fail or leak into base model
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
            + "      <artifactId>lib-top-override</artifactId>\n"
            + "      <version>${top.override.version}</version>\n"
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
            + "      <id>inactive-profile</id>\n"
            + "      <properties>\n"
            + "        <profile.bom.version>1.0.0-SNAPSHOT</profile.bom.version>\n"
            + "        <top.override.version>1.0.0-SNAPSHOT</top.override.version>\n"
            + "      </properties>\n"
            + "      <dependencyManagement>\n"
            + "        <dependencies>\n"
            + "          <dependency>\n"
            + "            <groupId>com.example</groupId>\n"
            + "            <artifactId>profile-bom</artifactId>\n"
            + "            <version>${profile.bom.version}</version>\n"
            + "            <type>pom</type>\n"
            + "            <scope>import</scope>\n"
            + "          </dependency>\n"
            + "        </dependencies>\n"
            + "      </dependencyManagement>\n"
            + "      <dependencies>\n"
            + "        <dependency>\n"
            + "          <groupId>com.example</groupId>\n"
            + "          <artifactId>lib-profile</artifactId>\n"
            + "        </dependency>\n"
            + "      </dependencies>\n"
            + "      <build>\n"
            + "        <pluginManagement>\n"
            + "          <plugins>\n"
            + "            <plugin>\n"
            + "              <groupId>com.example</groupId>\n"
            + "              <artifactId>custom-plugin</artifactId>\n"
            + "            </plugin>\n"
            + "          </plugins>\n"
            + "        </pluginManagement>\n"
            + "      </build>\n"
            + "    </profile>\n"
            + "    <profile>\n"
            + "      <id>jdk-activated</id>\n"
            + "      <activation>\n"
            + "        <jdk>[11,)</jdk>\n"
            + "      </activation>\n"
            + "    </profile>\n"
            + "  </profiles>\n"
            + "</project>\n");

    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);

    assertThat(dag.get(Paths.get("parent-pom")).dependencies())
        .containsExactly(Paths.get("bom-outer"));
    assertThat(dag.get(Paths.get("bom-outer")).dependencies())
        .containsExactly(Paths.get("bom-inner"));
    assertThat(dag.get(Paths.get("consumer")).dependencies())
        .containsExactly(
            Paths.get("custom-ext"),
            Paths.get("custom-plugin"),
            Paths.get("lib-base"),
            Paths.get("lib-profile"),
            Paths.get("lib-top-override"),
            Paths.get("parent-pom"),
            Paths.get("plugin-helper"),
            Paths.get("profile-bom"));
    assertThat(dag.get(Paths.get("consumer")).pinnedExternal()).isEmpty();
  }

  @Test
  public void buildFull_pluginDependencyOverrideReplacesManagedPluginDependency()
      throws IOException {
    Path repoRoot = tempFolder.newFolder("plugin-dep-override").toPath();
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
            + "    <module>helper-lib</module>\n"
            + "    <module>child</module>\n"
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
            + "  <build>\n"
            + "    <pluginManagement>\n"
            + "      <plugins>\n"
            + "        <plugin>\n"
            + "          <groupId>org.external</groupId>\n"
            + "          <artifactId>ext-plugin</artifactId>\n"
            + "          <version>1.0.0</version>\n"
            + "          <dependencies>\n"
            + "            <dependency>\n"
            + "              <groupId>com.example</groupId>\n"
            + "              <artifactId>helper-lib</artifactId>\n"
            + "              <version>1.0.0-SNAPSHOT</version>\n"
            + "            </dependency>\n"
            + "          </dependencies>\n"
            + "        </plugin>\n"
            + "      </plugins>\n"
            + "    </pluginManagement>\n"
            + "  </build>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("helper-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>helper-lib</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");

    // child overrides ext-plugin's helper-lib dependency to a pinned release 0.5.0
    TestFixtures.writePom(
        repoRoot.resolve("child/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>child</artifactId>\n"
            + "  <build>\n"
            + "    <plugins>\n"
            + "      <plugin>\n"
            + "        <groupId>org.external</groupId>\n"
            + "        <artifactId>ext-plugin</artifactId>\n"
            + "        <dependencies>\n"
            + "          <dependency>\n"
            + "            <groupId>com.example</groupId>\n"
            + "            <artifactId>helper-lib</artifactId>\n"
            + "            <version>0.5.0</version>\n"
            + "          </dependency>\n"
            + "        </dependencies>\n"
            + "      </plugin>\n"
            + "    </plugins>\n"
            + "  </build>\n"
            + "</project>\n");

    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    assertThat(dag.get(Paths.get("child")).dependencies()).containsExactly(Paths.get("parent-pom"));
    assertThat(dag.get(Paths.get("child")).pinnedExternal())
        .containsExactly(Paths.get("helper-lib"));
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

  @Test
  public void buildFull_deferredConsumerImportingDeferredBomDoesNotPoisonModelCache()
      throws IOException {
    // Regression test: BOTH aaa-consumer and zzz-bom use parent-defined ${...} versions.
    // aaa-consumer runs before zzz-bom in the deferred loop, so it initially stubs zzz-bom;
    // the main pass must use a fresh ModelCache and rebuild aaa-consumer cleanly once zzz-bom
    // registers its resolved coordinate.
    Path repoRoot = tempFolder.newFolder("deferred-cache-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>aaa-consumer</module>\n"
            + "    <module>mono-lib</module>\n"
            + "    <module>parent-pom</module>\n"
            + "    <module>zzz-bom</module>\n"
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
            + "    <shared.version>2.5.0-SNAPSHOT</shared.version>\n"
            + "  </properties>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("zzz-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>zzz-bom</artifactId>\n"
            + "  <version>${shared.version}</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>mono-lib</artifactId>\n"
            + "        <version>2.5.0-SNAPSHOT</version>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("mono-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>mono-lib</artifactId>\n"
            + "  <version>2.5.0-SNAPSHOT</version>\n"
            + "</project>\n");

    TestFixtures.writePom(
        repoRoot.resolve("aaa-consumer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <parent>\n"
            + "    <groupId>com.example</groupId>\n"
            + "    <artifactId>parent-pom</artifactId>\n"
            + "    <version>1.0.0-SNAPSHOT</version>\n"
            + "    <relativePath>../parent-pom/pom.xml</relativePath>\n"
            + "  </parent>\n"
            + "  <artifactId>aaa-consumer</artifactId>\n"
            + "  <version>${shared.version}</version>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>zzz-bom</artifactId>\n"
            + "        <version>${shared.version}</version>\n"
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
    assertThat(dag.get(Paths.get("aaa-consumer")).dependencies())
        .containsExactly(Paths.get("mono-lib"), Paths.get("parent-pom"), Paths.get("zzz-bom"));
    assertThat(dag.get(Paths.get("aaa-consumer")).pinnedExternal()).isEmpty();
  }

  @Test
  public void buildFull_profilePropertyReinterpolatesTopLevelDependencyManagement()
      throws IOException {
    // Regression test: profile overrides <managed.lib.version> used inside top-level
    // <dependencyManagement>, switching an unversioned top-level <dependency> from pinned external
    // 0.1.0 to monorepo 1.0.0-SNAPSHOT.
    Path repoRoot = tempFolder.newFolder("profile-prop-dm-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>managed-lib</module>\n"
            + "    <module>consumer</module>\n"
            + "  </modules>\n"
            + "</project>\n");
    TestFixtures.writePom(
        repoRoot.resolve("managed-lib/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>managed-lib</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "</project>\n");
    TestFixtures.writePom(
        repoRoot.resolve("consumer/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>consumer</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <properties>\n"
            + "    <managed.lib.version>0.1.0</managed.lib.version>\n"
            + "  </properties>\n"
            + "  <dependencyManagement>\n"
            + "    <dependencies>\n"
            + "      <dependency>\n"
            + "        <groupId>com.example</groupId>\n"
            + "        <artifactId>managed-lib</artifactId>\n"
            + "        <version>${managed.lib.version}</version>\n"
            + "      </dependency>\n"
            + "    </dependencies>\n"
            + "  </dependencyManagement>\n"
            + "  <dependencies>\n"
            + "    <dependency>\n"
            + "      <groupId>com.example</groupId>\n"
            + "      <artifactId>managed-lib</artifactId>\n"
            + "    </dependency>\n"
            + "  </dependencies>\n"
            + "  <profiles>\n"
            + "    <profile>\n"
            + "      <id>use-snapshot</id>\n"
            + "      <properties>\n"
            + "        <managed.lib.version>1.0.0-SNAPSHOT</managed.lib.version>\n"
            + "      </properties>\n"
            + "    </profile>\n"
            + "  </profiles>\n"
            + "</project>\n");

    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    assertThat(dag.get(Paths.get("consumer")).dependencies())
        .containsExactly(Paths.get("managed-lib"));
    assertThat(dag.get(Paths.get("consumer")).pinnedExternal()).isEmpty();
  }
}

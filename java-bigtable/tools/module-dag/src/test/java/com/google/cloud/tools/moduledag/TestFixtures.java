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

/** Shared miniature monorepo fixtures for module-dag unit tests. */
final class TestFixtures {
  private TestFixtures() {}

  static void writePom(Path path, String content) throws IOException {
    Files.createDirectories(path.getParent());
    Files.write(path, content.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Creates a realistic miniature monorepo with:
   *
   * <ul>
   *   <li>root aggregator pom.xml
   *   <li>shared-parent (packaging=pom) importing shared-bom (SNAPSHOT) and pinned external
   *       pubsub-bom
   *   <li>shared-bom (packaging=pom) managing core-lib (SNAPSHOT) via property interpolation
   *   <li>core-lib (jar) with parent=shared-parent and an unversioned external dependency
   *   <li>pubsub-bom (pom, at newer SNAPSHOT than the pinned release imported by shared-parent)
   *   <li>svc-a (aggregator) -&gt; svc-a/client (jar) depending on core-lib (unversioned, from BOM)
   *   <li>svc-b (aggregator) -&gt; svc-b/client (jar) depending on svc-a/client (in a profile)
   * </ul>
   */
  static Path createMiniMonorepo(Path repoRoot) throws IOException {
    writePom(
        repoRoot.resolve("pom.xml"),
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
        repoRoot.resolve("shared-bom/pom.xml"),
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
        repoRoot.resolve("shared-parent/pom.xml"),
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
        repoRoot.resolve("pubsub-bom/pom.xml"),
        "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>pubsub-bom</artifactId>\n"
            + "  <version>1.5.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "</project>\n");

    writePom(
        repoRoot.resolve("core-lib/pom.xml"),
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
        repoRoot.resolve("svc-a/pom.xml"),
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
        repoRoot.resolve("svc-a/client/pom.xml"),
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
        repoRoot.resolve("svc-b/pom.xml"),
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
        repoRoot.resolve("svc-b/client/pom.xml"),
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

    return repoRoot;
  }
}

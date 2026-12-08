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

import com.google.cloud.tools.moduledag.model.ModuleDag;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link SparsePomWriter}. */
public class SparsePomWriterTest {

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @Test
  public void writeSparsePom_handlesCommentsSingleLineMultiLineAndProfiles() throws IOException {
    Path repoRoot = tempFolder.newFolder("xml-edge-repo").toPath();
    TestFixtures.writePom(
        repoRoot.resolve("pom.xml"),
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <profiles></profiles>\n"
            + "  <modules>\n"
            + "    <module>svc-a</module> <!-- kept with comment -->\n"
            + "    <module>svc-b</module> <!-- dropped despite trailing comment -->\n"
            + "    <module>\n"
            + "      svc-c\n"
            + "    </module>\n"
            + "    <module>svc-d/sub</module><module>svc-e</module>\n"
            + "  </modules>\n"
            + "  <profiles>\n"
            + "    <profile>\n"
            + "      <id>extra</id>\n"
            + "      <modules>\n"
            + "        <module>profile-only</module>\n"
            + "      </modules>\n"
            + "    </profile>\n"
            + "  </profiles>\n"
            + "</project>\n");

    Set<Path> keepDirs = new TreeSet<>(ModuleDag.UNIX_PATH_COMPARATOR);
    keepDirs.add(Paths.get("svc-a"));
    keepDirs.add(Paths.get("svc-c"));
    keepDirs.add(Paths.get("svc-d"));

    Path sparsePom = repoRoot.resolve(".sparse-pom.xml");
    PomGraphBuilder.writeSparsePom(repoRoot, sparsePom, keepDirs);

    String output = new String(Files.readAllBytes(sparsePom), StandardCharsets.UTF_8);
    assertThat(output).contains("<module>svc-a</module> <!-- kept with comment -->");
    assertThat(output).contains("svc-c");
    assertThat(output).contains("<module>svc-d/sub</module>");
    assertThat(output).contains("<module>profile-only</module>");
    assertThat(output).doesNotContain("<module>svc-b</module>");
    assertThat(output).doesNotContain("dropped despite trailing comment");
    assertThat(output).doesNotContain("<module>svc-e</module>");
  }

  @Test
  public void writeSparsePom_supportsInPlaceRewriteAndEmptyModules() throws IOException {
    Path repoRoot = tempFolder.newFolder("in-place-repo").toPath();
    Path rootPom = repoRoot.resolve("pom.xml");
    TestFixtures.writePom(
        rootPom,
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
            + "  <modelVersion>4.0.0</modelVersion>\n"
            + "  <groupId>com.example</groupId>\n"
            + "  <artifactId>root</artifactId>\n"
            + "  <version>1.0.0-SNAPSHOT</version>\n"
            + "  <packaging>pom</packaging>\n"
            + "  <modules>\n"
            + "    <module>svc-a</module>\n"
            + "    <module>svc-b</module>\n"
            + "  </modules>\n"
            + "</project>\n");

    // In-place rewrite: outputPom == rootPom must NOT truncate pom.xml before reading
    PomGraphBuilder.writeSparsePom(repoRoot, rootPom, Collections.singleton(Paths.get("svc-a")));
    String rewritten = new String(Files.readAllBytes(rootPom), StandardCharsets.UTF_8);
    assertThat(rewritten).contains("<module>svc-a</module>");
    assertThat(rewritten).doesNotContain("<module>svc-b</module>");

    // Dropping all modules leaves valid XML with no <module> entries
    PomGraphBuilder.writeSparsePom(repoRoot, rootPom, Collections.emptySet());
    String emptyModules = new String(Files.readAllBytes(rootPom), StandardCharsets.UTF_8);
    assertThat(emptyModules).contains("<modules>");
    assertThat(emptyModules).doesNotContain("<module>");
  }
}

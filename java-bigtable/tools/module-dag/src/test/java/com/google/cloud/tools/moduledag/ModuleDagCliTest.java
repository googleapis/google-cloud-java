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
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Unit tests for {@link ModuleDagCli}. */
public class ModuleDagCliTest {

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @Test
  public void cli_helpAndInvalidFlagHandling() throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    Path dagFile = repoRoot.resolve("module-dag.json");
    Path sparsePom = repoRoot.resolve(".sparse-pom.xml");

    for (String[] helpArgs :
        new String[][] {
          {"-h"},
          {"--help"},
          {"update", "--help"},
          {"verify", "-h"},
          {"dependencies", "--help"},
          {"write-sparse-pom", "-h"}
        }) {
      CliResult result = runCli(helpArgs);
      assertThat(result.exitCode).isEqualTo(0);
      assertThat(result.stdout).contains("Usage:");
    }

    assertThat(runCli("--repo-root").exitCode).isEqualTo(2);
    assertThat(runCli("--repo-root", "").exitCode).isEqualTo(2);
    assertThat(runCli("--repo-root=").exitCode).isEqualTo(2);
    assertThat(runCli("--dag-file", "").exitCode).isEqualTo(2);
    assertThat(runCli("--repo-root", "--dag-file", dagFile.toString(), "update").exitCode)
        .isEqualTo(2);
    assertThat(runCli("verify", "--unknown-flag").exitCode).isEqualTo(2);
    assertThat(runCli("verify", "").exitCode).isEqualTo(2);
    assertThat(runCli("update", "--unknown").exitCode).isEqualTo(2);
    assertThat(runCli("update", "unexpected").exitCode).isEqualTo(2);
    assertThat(runCli("write-sparse-pom", "", "svc-a").exitCode).isEqualTo(2);
    assertThat(
            runCli(
                    "--repo-root",
                    repoRoot.toString(),
                    "--dag-file",
                    dagFile.toString(),
                    "write-sparse-pom",
                    sparsePom.toString(),
                    ",")
                .exitCode)
        .isEqualTo(2);
  }

  @Test
  public void cli_updateVerifyQueryWriteSparsePomAndRuntimeErrors() throws IOException {
    Path repoRoot = TestFixtures.createMiniMonorepo(tempFolder.newFolder("repo").toPath());
    Path defaultDagFile = repoRoot.resolve("module-dag.json");
    Path sparsePom = repoRoot.resolve(".sparse-pom.xml");

    // Missing DAG file returns exit 1 with friendly File not found message
    CliResult missingDag = runCli("--repo-root=" + repoRoot, "dependencies", "svc-a");
    assertThat(missingDag.exitCode).isEqualTo(1);
    assertThat(missingDag.stderr).contains("File not found");

    // Default --dag-file resolves under --repo-root
    assertThat(runCli("--repo-root=" + repoRoot, "update").exitCode).isEqualTo(0);
    assertThat(Files.isRegularFile(defaultDagFile)).isTrue();
    assertThat(runCli("--repo-root", repoRoot.toString(), "verify").exitCode).isEqualTo(0);
    assertThat(runCli("--repo-root", repoRoot.toString(), "verify", "--", "svc-a").exitCode)
        .isEqualTo(0);

    // Unknown verify target returns exit 1 without misleading `Run update` hint
    CliResult unknownVerify =
        runCli("--repo-root", repoRoot.toString(), "verify", "does-not-exist");
    assertThat(unknownVerify.exitCode).isEqualTo(1);
    assertThat(unknownVerify.stdout).isEmpty();
    assertThat(unknownVerify.stderr).contains("Unknown target module");
    assertThat(unknownVerify.stderr).doesNotContain("Run `update`");

    // dependencies --comma, --include-self, --top-level, comma-separated targets
    CliResult depsResult =
        runCli("--repo-root", repoRoot.toString(), "dependencies", "--comma", "svc-a");
    assertThat(depsResult.exitCode).isEqualTo(0);
    assertThat(depsResult.stdout.trim()).isEqualTo("core-lib,shared-bom,shared-parent");

    CliResult includeSelfResult =
        runCli(
            "--repo-root",
            repoRoot.toString(),
            "dependencies",
            "--include-self",
            "--top-level",
            "--comma",
            "svc-a,pubsub-bom");
    assertThat(includeSelfResult.exitCode).isEqualTo(0);
    assertThat(includeSelfResult.stdout.trim())
        .isEqualTo("core-lib,pubsub-bom,shared-bom,shared-parent,svc-a");

    // Empty --comma result prints nothing (no blank line)
    CliResult emptyDepsResult =
        runCli("--repo-root", repoRoot.toString(), "dependencies", "--comma", "pubsub-bom");
    assertThat(emptyDepsResult.exitCode).isEqualTo(0);
    assertThat(emptyDepsResult.stdout).isEmpty();

    CliResult dependentsResult =
        runCli("--repo-root", repoRoot.toString(), "dependents", "--top-level", "svc-a");
    assertThat(dependentsResult.exitCode).isEqualTo(0);
    assertThat(dependentsResult.stdout.trim()).isEqualTo("svc-b");

    // Unknown module query returns exit 2
    CliResult unknownQuery = runCli("--repo-root", repoRoot.toString(), "dependencies", "missing");
    assertThat(unknownQuery.exitCode).isEqualTo(2);
    assertThat(unknownQuery.stderr).contains("Unknown module");

    // write-sparse-pom
    assertThat(
            runCli(
                    "--repo-root",
                    repoRoot.toString(),
                    "write-sparse-pom",
                    sparsePom.toString(),
                    "svc-a")
                .exitCode)
        .isEqualTo(0);
    String sparseContent = new String(Files.readAllBytes(sparsePom), StandardCharsets.UTF_8);
    assertThat(sparseContent).contains("<module>svc-a</module>");
    assertThat(sparseContent).contains("<module>shared-bom</module>");
    assertThat(sparseContent).doesNotContain("<module>svc-b</module>");

    // Corrupt DAG file during query returns exit 1 (data error, not usage error 2)
    Files.write(defaultDagFile, "{corrupt".getBytes(StandardCharsets.UTF_8));
    CliResult corruptQuery = runCli("--repo-root", repoRoot.toString(), "dependencies", "svc-a");
    assertThat(corruptQuery.exitCode).isEqualTo(1);
    assertThat(corruptQuery.stderr).contains("Invalid DAG file");
  }

  private CliResult runCli(String... args) {
    ByteArrayOutputStream stdoutBuffer = new ByteArrayOutputStream();
    ByteArrayOutputStream stderrBuffer = new ByteArrayOutputStream();
    try {
      int exitCode =
          new ModuleDagCli(
                  new PrintStream(stdoutBuffer, true, "UTF-8"),
                  new PrintStream(stderrBuffer, true, "UTF-8"))
              .run(args);
      return new CliResult(
          exitCode, stdoutBuffer.toString("UTF-8"), stderrBuffer.toString("UTF-8"));
    } catch (UnsupportedEncodingException e) {
      throw new AssertionError(e);
    }
  }

  private static final class CliResult {
    final int exitCode;
    final String stdout;
    final String stderr;

    CliResult(int exitCode, String stdout, String stderr) {
      this.exitCode = exitCode;
      this.stdout = stdout;
      this.stderr = stderr;
    }
  }
}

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
import java.io.PrintStream;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

/**
 * CLI entrypoint for managing and querying {@code module-dag.json}.
 *
 * <pre>
 * Usage:
 *   module-dag [--repo-root DIR] [--dag-file FILE] &lt;command&gt; [options] [targets...]
 *
 * Commands:
 *   update                                                          Regenerate module-dag.json
 *   verify [targets...]                                             Verify full repo or closure
 *   dependencies [--include-self] [--top-level] [--comma] &lt;t...&gt;   Print transitive dependencies
 *   dependents   [--include-self] [--top-level] [--comma] &lt;t...&gt;   Print transitive dependents
 *   write-sparse-pom &lt;out-file&gt; &lt;targets...&gt;                       Write filtered root pom.xml
 * </pre>
 *
 * <p>Note: Query stdout omits the repository root entry ({@code ""}) so outputs can be passed
 * directly to {@code mvn --projects} and {@code git sparse-checkout}.
 */
public final class ModuleDagCli {
  private final PrintStream stdout;
  private final PrintStream stderr;

  public ModuleDagCli(PrintStream stdout, PrintStream stderr) {
    this.stdout = Objects.requireNonNull(stdout, "stdout");
    this.stderr = Objects.requireNonNull(stderr, "stderr");
  }

  public static void main(String[] args) {
    int exitCode = new ModuleDagCli(System.out, System.err).run(args);
    if (exitCode != 0) {
      System.exit(exitCode);
    }
  }

  public int run(String[] args) {
    try {
      return runInternal(args);
    } catch (IllegalArgumentException e) {
      stderr.println("Error: " + e.getMessage());
      return 2;
    } catch (NoSuchFileException e) {
      stderr.println("Error: File not found: " + e.getMessage());
      return 1;
    } catch (IllegalStateException | IOException e) {
      stderr.println("Error: " + e.getMessage());
      return 1;
    }
  }

  private int runInternal(String[] args) throws IOException {
    Path repoRoot = Paths.get(".").toAbsolutePath().normalize();
    Path dagFile = null;

    int argIndex = 0;
    while (argIndex < args.length && args[argIndex].startsWith("-")) {
      String flag = args[argIndex++];
      if ("--".equals(flag)) {
        break;
      } else if ("--repo-root".equals(flag)) {
        if (argIndex >= args.length || args[argIndex].isEmpty() || args[argIndex].startsWith("-")) {
          stderr.println("Option --repo-root requires a directory value");
          return 2;
        }
        repoRoot = Paths.get(args[argIndex++]).toAbsolutePath().normalize();
      } else if (flag.startsWith("--repo-root=")) {
        String value = flag.substring("--repo-root=".length());
        if (value.isEmpty()) {
          stderr.println("Option --repo-root requires a directory value");
          return 2;
        }
        repoRoot = Paths.get(value).toAbsolutePath().normalize();
      } else if ("--dag-file".equals(flag)) {
        if (argIndex >= args.length || args[argIndex].isEmpty() || args[argIndex].startsWith("-")) {
          stderr.println("Option --dag-file requires a file path value");
          return 2;
        }
        dagFile = Paths.get(args[argIndex++]).toAbsolutePath().normalize();
      } else if (flag.startsWith("--dag-file=")) {
        String value = flag.substring("--dag-file=".length());
        if (value.isEmpty()) {
          stderr.println("Option --dag-file requires a file path value");
          return 2;
        }
        dagFile = Paths.get(value).toAbsolutePath().normalize();
      } else if (isHelpFlag(flag)) {
        printUsage(stdout);
        return 0;
      } else {
        stderr.println("Unknown global option: " + flag);
        printUsage(stderr);
        return 2;
      }
    }

    if (argIndex >= args.length) {
      printUsage(stderr);
      return 2;
    }
    if (dagFile == null) {
      dagFile = repoRoot.resolve("module-dag.json");
    }

    String command = args[argIndex++];
    List<String> commandArgs = Arrays.asList(args).subList(argIndex, args.length);

    switch (command) {
      case "update":
        return runUpdate(repoRoot, dagFile, commandArgs);
      case "verify":
        return runVerify(repoRoot, dagFile, commandArgs);
      case "dependencies":
        return runQuery(dagFile, commandArgs, true);
      case "dependents":
        return runQuery(dagFile, commandArgs, false);
      case "write-sparse-pom":
        return runWriteSparsePom(repoRoot, dagFile, commandArgs);
      default:
        stderr.println("Unknown command: " + command);
        printUsage(stderr);
        return 2;
    }
  }

  private int runUpdate(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    for (String arg : args) {
      if (isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (arg.startsWith("-")) {
        stderr.println("Unknown option for `update`: " + arg);
        return 2;
      }
    }
    if (!args.isEmpty()) {
      stderr.println("`update` takes no positional arguments");
      return 2;
    }
    long startTimeMillis = System.currentTimeMillis();
    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    DagJsonCodec.write(dag, dagFile);
    stderr.printf(
        "Updated %s (%d modules) in %dms%n",
        dagFile, dag.modules().size(), System.currentTimeMillis() - startTimeMillis);
    return 0;
  }

  private int runVerify(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    List<String> rawTargets = new ArrayList<>();
    boolean endOfOptions = false;
    for (String arg : args) {
      if (!endOfOptions && "--".equals(arg)) {
        endOfOptions = true;
      } else if (!endOfOptions && isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (!endOfOptions && arg.startsWith("-")) {
        stderr.println("Unknown option for `verify`: " + arg);
        return 2;
      } else {
        rawTargets.add(arg);
      }
    }

    List<Path> targetModuleDirs = parseTargetModuleDirs(rawTargets);
    if (!rawTargets.isEmpty() && targetModuleDirs.isEmpty()) {
      stderr.println("Empty target argument provided to `verify`");
      return 2;
    }

    long startTimeMillis = System.currentTimeMillis();
    List<String> errors = new PomGraphBuilder().verify(repoRoot, dagFile, targetModuleDirs);
    long elapsedMillis = System.currentTimeMillis() - startTimeMillis;
    if (!errors.isEmpty()) {
      stderr.printf("DAG verification failed (%d error(s), %dms):%n", errors.size(), elapsedMillis);
      for (String error : errors) {
        stderr.println("  - " + error);
      }
      if (suggestUpdateForErrors(errors)) {
        stderr.println("Run `update` to regenerate " + dagFile);
      }
      return 1;
    }
    if (targetModuleDirs.isEmpty()) {
      stderr.printf("OK: verified full DAG (%s) in %dms%n", dagFile, elapsedMillis);
    } else {
      stderr.printf(
          "OK: verified DAG closure for [%s] in %dms%n",
          formatDisplayPaths(targetModuleDirs), elapsedMillis);
    }
    return 0;
  }

  private static boolean suggestUpdateForErrors(List<String> errors) {
    for (String error : errors) {
      if (!error.startsWith("Unknown target module")
          && !error.startsWith("Incomplete sparse checkout:")) {
        return true;
      }
    }
    return false;
  }

  private int runQuery(Path dagFile, List<String> args, boolean queryDependencies)
      throws IOException {
    boolean includeSelf = false;
    boolean topLevelOnly = false;
    boolean commaSeparated = false;
    boolean endOfOptions = false;
    List<String> rawTargets = new ArrayList<>();

    for (String arg : args) {
      if (!endOfOptions && "--".equals(arg)) {
        endOfOptions = true;
      } else if (!endOfOptions && isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (!endOfOptions && "--include-self".equals(arg)) {
        includeSelf = true;
      } else if (!endOfOptions && "--top-level".equals(arg)) {
        topLevelOnly = true;
      } else if (!endOfOptions && "--comma".equals(arg)) {
        commaSeparated = true;
      } else if (!endOfOptions && arg.startsWith("-")) {
        stderr.println("Unknown option: " + arg);
        return 2;
      } else {
        rawTargets.add(arg);
      }
    }

    List<Path> targetModuleDirs = parseTargetModuleDirs(rawTargets);
    if (targetModuleDirs.isEmpty()) {
      stderr.println("At least one target module is required");
      return 2;
    }

    ModuleDag dag = readDagFile(dagFile);
    Set<Path> resultModuleDirs =
        queryDependencies
            ? dag.dependencies(targetModuleDirs, includeSelf)
            : dag.dependents(targetModuleDirs, includeSelf);

    Collection<Path> outputDirs =
        topLevelOnly ? ModuleDag.toTopLevelDirs(resultModuleDirs) : resultModuleDirs;
    if (commaSeparated) {
      String joined = joinUnixPaths(outputDirs, ",");
      if (!joined.isEmpty()) {
        stdout.println(joined);
      }
    } else {
      for (Path moduleDir : outputDirs) {
        String formatted = ModuleDag.toUnixPathString(moduleDir);
        if (!formatted.isEmpty()) {
          stdout.println(formatted);
        }
      }
    }
    return 0;
  }

  private int runWriteSparsePom(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    List<String> positional = new ArrayList<>();
    boolean endOfOptions = false;
    for (String arg : args) {
      if (!endOfOptions && "--".equals(arg)) {
        endOfOptions = true;
      } else if (!endOfOptions && isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (!endOfOptions && arg.startsWith("-")) {
        stderr.println("Unknown option for `write-sparse-pom`: " + arg);
        return 2;
      } else {
        positional.add(arg);
      }
    }
    if (positional.size() < 2) {
      stderr.println("Usage: write-sparse-pom <output-pom> <targets...>");
      return 2;
    }
    String rawOutputPom = positional.get(0).trim();
    if (rawOutputPom.isEmpty()) {
      stderr.println("Output POM path must not be empty");
      return 2;
    }
    Path outputPom = Paths.get(rawOutputPom);
    List<Path> targetModuleDirs = parseTargetModuleDirs(positional.subList(1, positional.size()));
    if (targetModuleDirs.isEmpty()) {
      stderr.println("At least one target module is required");
      return 2;
    }
    ModuleDag dag = readDagFile(dagFile);
    Set<Path> dependencyClosure = dag.dependencies(targetModuleDirs, true);
    Set<Path> topLevelDirs = ModuleDag.toTopLevelDirs(dependencyClosure);
    PomGraphBuilder.writeSparsePom(repoRoot, outputPom, topLevelDirs);
    return 0;
  }

  private static ModuleDag readDagFile(Path dagFile) throws IOException {
    try {
      return DagJsonCodec.read(dagFile);
    } catch (IllegalArgumentException e) {
      // Malformed DAG data on disk is a runtime/data failure (exit 1), not a CLI usage error.
      throw new IllegalStateException("Invalid DAG file " + dagFile + ": " + e.getMessage(), e);
    }
  }

  private static boolean isHelpFlag(String arg) {
    return "--help".equals(arg) || "-h".equals(arg);
  }

  private static List<Path> parseTargetModuleDirs(List<String> rawArgs) {
    List<Path> targetModuleDirs = new ArrayList<>();
    for (String arg : rawArgs) {
      for (String part : arg.split(",")) {
        String trimmed = part.trim();
        if (!trimmed.isEmpty()) {
          targetModuleDirs.add(ModuleDag.normalizeModuleDir(trimmed));
        }
      }
    }
    return targetModuleDirs;
  }

  private static String joinUnixPaths(Collection<Path> paths, String delimiter) {
    StringJoiner joiner = new StringJoiner(delimiter);
    for (Path path : paths) {
      String formatted = ModuleDag.toUnixPathString(path);
      if (!formatted.isEmpty()) {
        joiner.add(formatted);
      }
    }
    return joiner.toString();
  }

  private static String formatDisplayPaths(Collection<Path> paths) {
    StringJoiner joiner = new StringJoiner(", ");
    for (Path path : paths) {
      joiner.add(ModuleDag.displayPath(path));
    }
    return joiner.toString();
  }

  private static void printUsage(PrintStream stream) {
    stream.println(
        "Usage: module-dag [--repo-root DIR] [--dag-file FILE] <command> [options] [targets...]");
    stream.println("Commands:");
    stream.println(
        "  update                                               Regenerate module-dag.json");
    stream.println(
        "  verify [targets...]                                  Verify full repo or target"
            + " closure");
    stream.println("  dependencies [--include-self] [--top-level] [--comma] <targets...>");
    stream.println("  dependents   [--include-self] [--top-level] [--comma] <targets...>");
    stream.println("  write-sparse-pom <out-file> <targets...>");
  }
}

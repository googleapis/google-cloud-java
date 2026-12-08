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

import com.google.cloud.tools.moduledag.model.ModuleDag;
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

/** CLI entrypoint for managing and querying {@code module-dag.json}. */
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
      if ("--repo-root".equals(flag)) {
        String value = nextFlagValue(args, argIndex++, flag);
        if (value == null) {
          return 2;
        }
        repoRoot = Paths.get(value).toAbsolutePath().normalize();
      } else if ("--dag-file".equals(flag)) {
        String value = nextFlagValue(args, argIndex++, flag);
        if (value == null) {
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

  private String nextFlagValue(String[] args, int valueIndex, String flag) {
    if (valueIndex >= args.length
        || args[valueIndex].isEmpty()
        || args[valueIndex].startsWith("-")) {
      stderr.println("Option " + flag + " requires a value");
      return null;
    }
    return args[valueIndex];
  }

  private int runUpdate(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    for (String arg : args) {
      if (isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      }
      stderr.println("`update` takes no arguments: " + arg);
      return 2;
    }
    long startMs = System.currentTimeMillis();
    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    DagJsonCodec.write(dag, dagFile);
    stderr.printf(
        "Updated %s (%d modules) in %dms%n",
        dagFile, dag.modules().size(), System.currentTimeMillis() - startMs);
    return 0;
  }

  private int runVerify(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    List<String> rawTargets = new ArrayList<>();
    for (String arg : args) {
      if (isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (arg.startsWith("-")) {
        stderr.println("Unknown option for `verify`: " + arg);
        return 2;
      }
      rawTargets.add(arg);
    }

    List<Path> targetDirs = parseTargetModuleDirs(rawTargets);
    if (!rawTargets.isEmpty() && targetDirs.isEmpty()) {
      stderr.println("Empty target argument provided to `verify`");
      return 2;
    }

    long startMs = System.currentTimeMillis();
    List<String> errors = new PomGraphBuilder().verify(repoRoot, dagFile, targetDirs);
    long elapsedMs = System.currentTimeMillis() - startMs;
    if (!errors.isEmpty()) {
      stderr.printf("DAG verification failed (%d error(s), %dms):%n", errors.size(), elapsedMs);
      for (String error : errors) {
        stderr.println("  - " + error);
      }
      if (shouldSuggestUpdate(errors)) {
        stderr.println("Run `update` to regenerate " + dagFile);
      }
      return 1;
    }
    if (targetDirs.isEmpty()) {
      stderr.printf("OK: verified full DAG (%s) in %dms%n", dagFile, elapsedMs);
    } else {
      stderr.printf(
          "OK: verified DAG closure for [%s] in %dms%n", formatDisplayPaths(targetDirs), elapsedMs);
    }
    return 0;
  }

  private static boolean shouldSuggestUpdate(List<String> errors) {
    for (String error : errors) {
      if (!error.startsWith("Unknown target module")
          && !error.startsWith("Required module POM missing on disk:")) {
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
    List<String> rawTargets = new ArrayList<>();

    for (String arg : args) {
      if (isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if ("--include-self".equals(arg)) {
        includeSelf = true;
      } else if ("--top-level".equals(arg)) {
        topLevelOnly = true;
      } else if ("--comma".equals(arg)) {
        commaSeparated = true;
      } else if (arg.startsWith("-")) {
        stderr.println("Unknown option: " + arg);
        return 2;
      } else {
        rawTargets.add(arg);
      }
    }

    List<Path> targetDirs = parseTargetModuleDirs(rawTargets);
    if (targetDirs.isEmpty()) {
      stderr.println("At least one target module is required");
      return 2;
    }

    ModuleDag dag = readDagFile(dagFile);
    Set<Path> resultDirs =
        queryDependencies
            ? dag.dependencies(targetDirs, includeSelf)
            : dag.dependents(targetDirs, includeSelf);

    Collection<Path> outputDirs = topLevelOnly ? ModuleDag.toTopLevelDirs(resultDirs) : resultDirs;
    if (commaSeparated) {
      StringJoiner joiner = new StringJoiner(",");
      for (Path dir : outputDirs) {
        String formatted = ModuleDag.toUnixPathString(dir);
        if (!formatted.isEmpty()) {
          joiner.add(formatted);
        }
      }
      if (joiner.length() > 0) {
        stdout.println(joiner);
      }
    } else {
      for (Path dir : outputDirs) {
        String formatted = ModuleDag.toUnixPathString(dir);
        if (!formatted.isEmpty()) {
          stdout.println(formatted);
        }
      }
    }
    return 0;
  }

  private int runWriteSparsePom(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    for (String arg : args) {
      if (isHelpFlag(arg)) {
        printUsage(stdout);
        return 0;
      } else if (arg.startsWith("-")) {
        stderr.println("Unknown option for `write-sparse-pom`: " + arg);
        return 2;
      }
    }
    if (args.size() < 2 || args.get(0).trim().isEmpty()) {
      stderr.println("Usage: write-sparse-pom <output-pom> <targets...>");
      return 2;
    }
    Path outputPom = Paths.get(args.get(0).trim());
    List<Path> targetDirs = parseTargetModuleDirs(args.subList(1, args.size()));
    if (targetDirs.isEmpty()) {
      stderr.println("At least one target module is required");
      return 2;
    }
    ModuleDag dag = readDagFile(dagFile);
    Set<Path> topLevelDirs = ModuleDag.toTopLevelDirs(dag.dependencies(targetDirs, true));
    PomGraphBuilder.writeSparsePom(repoRoot, outputPom, topLevelDirs);
    return 0;
  }

  private static ModuleDag readDagFile(Path dagFile) throws IOException {
    try {
      return DagJsonCodec.read(dagFile);
    } catch (IllegalArgumentException e) {
      throw new IllegalStateException("Invalid DAG file " + dagFile + ": " + e.getMessage(), e);
    }
  }

  private static boolean isHelpFlag(String arg) {
    return "--help".equals(arg) || "-h".equals(arg);
  }

  private static List<Path> parseTargetModuleDirs(List<String> rawArgs) {
    List<Path> targetDirs = new ArrayList<>();
    for (String arg : rawArgs) {
      for (String part : arg.split(",")) {
        String trimmed = part.trim();
        if (!trimmed.isEmpty()) {
          targetDirs.add(ModuleDag.normalizeModuleDir(trimmed));
        }
      }
    }
    return targetDirs;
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

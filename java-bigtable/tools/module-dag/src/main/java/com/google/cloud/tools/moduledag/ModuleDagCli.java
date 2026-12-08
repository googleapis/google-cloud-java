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
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * CLI entrypoint for managing and querying {@code module-dag.json}.
 *
 * <pre>
 * Usage:
 *   module-dag [--repo-root DIR] [--dag-file FILE] &lt;command&gt; [options] [targets...]
 *
 * Commands:
 *   update                                             Regenerate module-dag.json from POMs
 *   verify [targets...]                                Verify full repo (no args) or target closure
 *   dependencies [--include-self] [--top-level] <t...> Print transitive dependencies
 *   dependents   [--include-self] [--top-level] <t...> Print transitive dependents (rdeps)
 *   write-sparse-pom <out-file> <targets...>           Write root pom.xml filtered to closure dirs
 * </pre>
 */
public final class ModuleDagCli {
  private final PrintStream out;
  private final PrintStream err;

  public ModuleDagCli(PrintStream out, PrintStream err) {
    this.out = out;
    this.err = err;
  }

  public static void main(String[] args) throws Exception {
    int code = new ModuleDagCli(System.out, System.err).run(args);
    if (code != 0) {
      System.exit(code);
    }
  }

  public int run(String[] args) throws IOException {
    Path repoRoot = Paths.get(".").toAbsolutePath().normalize();
    Path dagFile = null;

    int idx = 0;
    while (idx < args.length && args[idx].startsWith("--")) {
      String flag = args[idx++];
      if ("--repo-root".equals(flag) && idx < args.length) {
        repoRoot = Paths.get(args[idx++]).toAbsolutePath().normalize();
      } else if ("--dag-file".equals(flag) && idx < args.length) {
        dagFile = Paths.get(args[idx++]).toAbsolutePath().normalize();
      } else if ("--help".equals(flag) || "-h".equals(flag)) {
        printUsage();
        return 0;
      } else {
        err.println("Unknown global option: " + flag);
        printUsage();
        return 2;
      }
    }

    if (idx >= args.length) {
      printUsage();
      return 2;
    }
    if (dagFile == null) {
      dagFile = repoRoot.resolve("module-dag.json");
    }

    String command = args[idx++];
    List<String> rest = new ArrayList<String>();
    for (int i = idx; i < args.length; i++) {
      rest.add(args[i]);
    }

    if ("update".equals(command)) {
      return runUpdate(repoRoot, dagFile, rest);
    } else if ("verify".equals(command)) {
      return runVerify(repoRoot, dagFile, rest);
    } else if ("dependencies".equals(command)) {
      return runQuery(dagFile, rest, true);
    } else if ("dependents".equals(command)) {
      return runQuery(dagFile, rest, false);
    } else if ("write-sparse-pom".equals(command)) {
      return runWriteSparsePom(repoRoot, dagFile, rest);
    } else {
      err.println("Unknown command: " + command);
      printUsage();
      return 2;
    }
  }

  private int runUpdate(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    if (!args.isEmpty()) {
      err.println("`update` takes no positional arguments");
      return 2;
    }
    long start = System.currentTimeMillis();
    ModuleDag dag = new PomGraphBuilder().buildFull(repoRoot);
    DagJsonCodec.write(dag, dagFile);
    err.printf(
        "Updated %s (%d modules) in %dms%n",
        dagFile, dag.modules().size(), System.currentTimeMillis() - start);
    return 0;
  }

  private int runVerify(Path repoRoot, Path dagFile, List<String> targets) throws IOException {
    long start = System.currentTimeMillis();
    List<String> flatTargets = splitCommaSeparated(targets);
    List<String> errors = new PomGraphBuilder().verify(repoRoot, dagFile, flatTargets);
    long elapsed = System.currentTimeMillis() - start;
    if (!errors.isEmpty()) {
      err.printf("DAG verification failed (%d error(s), %dms):%n", errors.size(), elapsed);
      for (String error : errors) {
        err.println("  - " + error);
      }
      err.println("Run `update` to regenerate " + dagFile);
      return 1;
    }
    if (flatTargets.isEmpty()) {
      err.printf("OK: verified full DAG (%s) in %dms%n", dagFile, elapsed);
    } else {
      err.printf("OK: verified DAG closure for %s in %dms%n", flatTargets, elapsed);
    }
    return 0;
  }

  private int runQuery(Path dagFile, List<String> args, boolean forward) throws IOException {
    boolean includeSelf = false;
    boolean topLevel = false;
    boolean commaSeparated = false;
    List<String> targets = new ArrayList<String>();

    for (String arg : args) {
      if ("--include-self".equals(arg)) {
        includeSelf = true;
      } else if ("--top-level".equals(arg)) {
        topLevel = true;
      } else if ("--comma".equals(arg)) {
        commaSeparated = true;
      } else if (arg.startsWith("--")) {
        err.println("Unknown option: " + arg);
        return 2;
      } else {
        targets.add(arg);
      }
    }

    List<String> flatTargets = splitCommaSeparated(targets);
    if (flatTargets.isEmpty()) {
      err.println("At least one target module is required");
      return 2;
    }

    ModuleDag dag = DagJsonCodec.read(dagFile);
    Set<String> result =
        forward
            ? dag.dependencies(flatTargets, includeSelf)
            : dag.dependents(flatTargets, includeSelf);

    Collection<String> output = topLevel ? ModuleDag.toTopLevelDirs(result) : result;
    if (commaSeparated) {
      out.println(join(output, ","));
    } else {
      for (String item : output) {
        if (!item.isEmpty()) {
          out.println(item);
        }
      }
    }
    return 0;
  }

  private int runWriteSparsePom(Path repoRoot, Path dagFile, List<String> args) throws IOException {
    if (args.size() < 2) {
      err.println("Usage: write-sparse-pom <output-pom> <targets...>");
      return 2;
    }
    Path outputPom = Paths.get(args.get(0));
    List<String> flatTargets = splitCommaSeparated(args.subList(1, args.size()));
    ModuleDag dag = DagJsonCodec.read(dagFile);
    Set<String> closure = dag.dependencies(flatTargets, true);
    Set<String> topDirs = ModuleDag.toTopLevelDirs(closure);
    PomGraphBuilder.writeSparsePom(repoRoot, outputPom, topDirs);
    return 0;
  }

  private static List<String> splitCommaSeparated(List<String> rawArgs) {
    List<String> result = new ArrayList<String>();
    for (String arg : rawArgs) {
      for (String part : arg.split(",")) {
        String trimmed = part.trim();
        if (!trimmed.isEmpty()) {
          result.add(trimmed);
        }
      }
    }
    return result;
  }

  private static String join(Collection<String> items, String delimiter) {
    StringBuilder sb = new StringBuilder();
    for (String item : items) {
      if (item.isEmpty()) {
        continue;
      }
      if (sb.length() > 0) {
        sb.append(delimiter);
      }
      sb.append(item);
    }
    return sb.toString();
  }

  private void printUsage() {
    err.println(
        "Usage: module-dag [--repo-root DIR] [--dag-file FILE] <command> [options] [targets...]");
    err.println("Commands:");
    err.println(
        "  update                                               Regenerate module-dag.json");
    err.println(
        "  verify [targets...]                                  Verify full repo or target"
            + " closure");
    err.println("  dependencies [--include-self] [--top-level] [--comma] <targets...>");
    err.println("  dependents   [--include-self] [--top-level] [--comma] <targets...>");
    err.println("  write-sparse-pom <out-file> <targets...>");
  }
}

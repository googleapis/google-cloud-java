# Module DAG Tool

Precomputes, verifies, and queries the intra-monorepo Maven module dependency
graph (`module-dag.json`) for `google-cloud-java` offline, with no network or
`~/.m2` access required.

## Why this exists

`google-cloud-java` contains ~1,600 Maven modules across ~160 top-level
directories. At that scale, full checkouts and whole-repo Maven invocations are
slow, and Maven's built-in `-pl <module> --also-make` misses intra-monorepo BOM
imports (`<scope>import</scope>`), forcing CI scripts and developer guides to
hardcode dependency lists by hand.

This tool parses the repository's POMs (including parents, BOM imports,
dependencies, plugins/extensions, and profiles) into a single version-free
`module-dag.json` file so scripts and developers can answer graph queries in
milliseconds instead of scanning or building the entire monorepo.

## Intended use cases

- **Sparse git checkouts**: Compute the minimal set of top-level directories
  required to build and test a single library (`dependencies --include-self
  --top-level`), and generate a matching filtered root POM (`write-sparse-pom`)
  so Maven runs cleanly without the rest of the monorepo on disk.
- **Minimizing Maven build work**: Pass the exact transitive dependency list
  (`dependencies --comma`) to `mvn --projects` so local builds and CI jobs
  compile and install only the modules a target actually needs.
- **Targeted PR test triggering**: Query downstream reverse dependencies
  (`dependents --top-level`) to determine which libraries are affected by a
  change.
- **Drift detection in CI and sparse workspaces**: Run `verify` on full
  checkouts (or `verify <target>` on sparse checkouts in <1s) to ensure
  `module-dag.json` stays in sync with `pom.xml` changes.

## Usage

Invoke via `run.sh`, which compiles once into a content-hashed per-user cache
under `${TMPDIR:-/tmp}/module-dag-<uid>/` and launches `java` directly on
subsequent runs. Global options `--repo-root DIR` (default `.`) and
`--dag-file FILE` (default `<repo-root>/module-dag.json`) precede the command;
targets may be space- or comma-separated:

```bash
# Regenerate module-dag.json from all POMs reachable from root pom.xml (~5s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json update

# Verify the entire repository against module-dag.json (~5s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify

# Verify only a target module's transitive closure (works on sparse checkouts, <1s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify java-bigtable

# List top-level directories to include in a sparse git checkout
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --include-self --top-level java-bigtable

# Write a filtered root aggregator POM matching that sparse checkout
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json write-sparse-pom .sparse-pom.xml java-bigtable

# List exact upstream prerequisites to pre-install with `mvn --projects`
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --comma java-bigtable

# List the full build set including the target and its submodules
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --include-self --comma java-bigtable

# List downstream libraries that depend on a changed module
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependents --top-level java-bigquerystorage
```

## Running unit tests

```bash
cd java-bigtable/tools/module-dag
mvn test
```

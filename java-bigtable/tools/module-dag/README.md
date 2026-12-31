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

This tool splits the problem in two:
- **Generation and verification (`run.sh`, Java + `maven-model-builder`)**:
  Parses the repository's POMs (including parents, BOM imports, dependencies,
  plugins/extensions, and profiles) into a single version-free `module-dag.json`
  file and verifies it against POMs on disk.
- **Querying (`query.py`, stdlib Python)**: Reads `module-dag.json` directly in
  tens of milliseconds with no JVM or Maven startup, so CI scripts and sparse
  checkout tooling can query the graph cheaply.

## Intended use cases

- **Sparse git checkouts**: Compute the minimal set of top-level directories
  required to build and test a single library (`query.py dependencies
  --include-self --top-level`).
- **Minimizing Maven build work**: Pass the exact transitive dependency list
  (`query.py dependencies --comma`) to `mvn --projects` so local builds and CI
  jobs compile and install only the modules a target actually needs.
- **Targeted PR test triggering**: Query reverse dependencies (`query.py
  dependents --top-level`) to determine which libraries are affected by a
  change.
- **Drift detection in CI and sparse workspaces**: Run `run.sh verify` on full
  checkouts (or `run.sh verify <target>` on sparse checkouts) to ensure
  `module-dag.json` stays in sync with `pom.xml` changes.

## Usage

### Generating and verifying `module-dag.json` (`run.sh`)

`run.sh` invokes `mvn -q -B -ntp compile exec:java`. Global options
`--repo-root DIR` (default `.`) and `--dag-file FILE` (default
`<repo-root>/module-dag.json`) precede the command:

```bash
# Regenerate module-dag.json from all POMs reachable from root pom.xml (~5s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json update

# Verify the entire repository against module-dag.json (~5s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify

# Verify only a target module's transitive closure (works on sparse checkouts)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify java-bigtable
```

### Querying `module-dag.json` (`query.py`)

`query.py` uses only the Python 3 standard library. `--dag-file FILE` defaults
to `module-dag.json`, and targets may be space- or comma-separated:

```bash
# List top-level directories to include in a sparse git checkout
java-bigtable/tools/module-dag/query.py --dag-file module-dag.json dependencies --include-self --top-level java-bigtable

# List exact dependencies to pre-install with `mvn --projects`
java-bigtable/tools/module-dag/query.py --dag-file module-dag.json dependencies --comma java-bigtable

# List the full build set including the target and its submodules
java-bigtable/tools/module-dag/query.py --dag-file module-dag.json dependencies --include-self --comma java-bigtable

# List libraries that depend on a changed module
java-bigtable/tools/module-dag/query.py --dag-file module-dag.json dependents --top-level java-bigquerystorage
```

## Running unit tests

```bash
cd java-bigtable/tools/module-dag
mvn test
python3 -m unittest discover -s . -p '*_test.py'
```

# Module DAG Tool

Generates, verifies, and queries the intra-monorepo Maven module dependency DAG
for `google-cloud-java` using Maven's own `maven-model-builder` (offline, no
network or `~/.m2` access).

## Why this exists

Maven 3's reactor `ProjectSorter` ignores `<dependencyManagement>` BOM imports
(`<type>pom</type><scope>import</scope>`), so `mvn -pl <module> --also-make`
omits intra-monorepo BOMs (such as `google-cloud-shared-dependencies`, `gax-bom`,
and `google-cloud-monitoring-bom`). This tool builds the complete direct-edge
DAG — including `<parent>`, BOM `<scope>import</scope>`, `<dependencies>`,
plugins/extensions, and `<profiles>` — into a version-free JSON file so both
local sparse checkouts and CI jobs can query exact build/checkout sets in
milliseconds.

## Usage

Run directly via `run.sh` (builds once into a content-hashed per-user cache
under `${TMPDIR:-/tmp}/module-dag-<uid>/` via Maven, then launches `java`
directly on subsequent invocations). Global options `--repo-root DIR` (defaults
to `.`) and `--dag-file FILE` (defaults to `<repo-root>/module-dag.json`) may
precede the command; target arguments may be space- or comma-separated:

```bash
# Regenerate module-dag.json from all POMs reachable from root pom.xml (~6s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json update

# Verify full repo against module-dag.json (~6s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify

# Verify only a target module's transitive closure (works on sparse checkouts, <1s)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json verify java-bigtable

# Query upstream prerequisites only (without java-bigtable itself, e.g. for pre-installing deps)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --comma java-bigtable

# Query full build set including target and its submodules (e.g. for mvn --projects)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --include-self --comma java-bigtable

# Query top-level checkout directories (for git sparse-checkout add)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependencies --include-self --top-level java-bigtable

# Query downstream dependents (reverse dependencies, for PR test triggering)
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json dependents --top-level java-bigquerystorage

# Generate a filtered root aggregator POM for a sparse checkout
java-bigtable/tools/module-dag/run.sh --dag-file module-dag.json write-sparse-pom .sparse-pom.xml java-bigtable
```

## Running unit tests

```bash
cd java-bigtable/tools/module-dag
mvn test
```

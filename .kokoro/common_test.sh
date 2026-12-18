#!/bin/bash
# Copyright 2023 Google LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

scriptDir=$(realpath "$(dirname "${BASH_SOURCE[0]}")")
cd "${scriptDir}/.." # cd to the root of this repo
source "$scriptDir/common.sh"
mkdir -p target
cd target

# Mock get_modified_files for unit testing to avoid running Git commands.
# Individual tests set TEST_MODIFIED_FILES to simulate changed files.
function get_modified_files() {
  printf '%s\n' "${TEST_MODIFIED_FILES:-}"
}

function test_find_all_poms_with_versioned_dependency {
  mkdir -p test_find_all_poms_with_dependency
  pushd test_find_all_poms_with_dependency
  cp ../../java-showcase/gapic-showcase/pom.xml pom.xml

  find_all_poms_with_versioned_dependency 'truth'
  if [ "${#POMS[@]}" != 1 ]; then
    echo 'find_all_poms_with_versioned_dependency did not find the expected pom'
    exit 1
  elif [ "${POMS[0]}" != './pom.xml' ]; then
    echo "find_all_poms_with_versioned_dependency found ${POMS[0]} instead of expected ./pom.xml"
    exit 1
  fi

  find_all_poms_with_versioned_dependency 'gax-grpc' # Versioned by shared-deps
  if [ "${#POMS[@]}" != 0 ]; then
    echo 'find_all_poms_with_versioned_dependency found unexpected pom'
    exit 1
  fi

  popd
}

function test_update_pom_dependency {
  mkdir -p test_update_pom_dependency
  pushd test_update_pom_dependency
  cp ../../java-showcase/gapic-showcase/pom.xml pom.xml

  update_pom_dependency . truth "99.88.77"

  xmllint --shell pom.xml &>/dev/null <<EOF
setns x=http://maven.apache.org/POM/4.0.0
cd .//x:artifactId[text()="truth"]
cd ../x:version
write found-version.txt
EOF
  if ! grep 99.88.77 found-version.txt &>/dev/null; then
    echo "update_pom_dependency failed to change version to expected value."
    exit 1
  fi
  rm found-version.txt
  popd
}

function test_parse_pom_version {
  mkdir -p test_parse_pom_version
  pushd test_parse_pom_version
  cp ../../java-showcase/gapic-showcase/pom.xml pom.xml

  VERSION=$(parse_pom_version .)
  if [ "$VERSION" != "0.0.1-SNAPSHOT" ]; then
    echo "parse_pom_version failed to read expected version of gapic-showcase."
  fi
  popd
}

# Test that extract_pom_modules correctly extracts modules from root pom.xml
# in pure Bash without launching Maven, and handles non-existent files safely.
function test_extract_pom_modules {
  local -a modules
  read -r -a modules <<< "$(extract_pom_modules "${scriptDir}/../pom.xml")"
  if (( ${#modules[@]} < 200 )); then
    echo "extract_pom_modules failed: expected at least 200 modules, got ${#modules[@]}"
    exit 1
  fi
  if [[ ! " ${modules[*]} " =~ " java-bigquery " ]]; then
    echo "extract_pom_modules missing java-bigquery"
    exit 1
  fi
  if [[ ! " ${modules[*]} " =~ " java-bigquerystorage " ]]; then
    echo "extract_pom_modules missing java-bigquerystorage"
    exit 1
  fi
  if [[ ! " ${modules[*]} " =~ " sdk-platform-java " ]]; then
    echo "extract_pom_modules missing sdk-platform-java"
    exit 1
  fi

  # Verify non-existent file returns 1 and empty output
  if extract_pom_modules "non_existent_pom.xml" &>/dev/null; then
    echo "extract_pom_modules should return non-zero for non-existent pom"
    exit 1
  fi
}

# Tests that is_module_modified strictly matches the module directory prefix,
# preventing prefix collisions (e.g. java-bigquery vs java-bigquerystorage).
function test_is_module_modified {
  if is_module_modified ""; then
    echo "is_module_modified should return non-zero for empty module name"
    exit 1
  fi

  # Touching 'java-bigquery' should not match 'java-bigquerystorage', 'java-bigquery-jdbc', etc.
  TEST_MODIFIED_FILES="java-bigquery/google-cloud-bigquery/src/main/java/com/google/cloud/bigquery/BigQuery.java
java-bigquery/pom.xml"

  if ! is_module_modified "java-bigquery"; then
    echo "is_module_modified failed to detect java-bigquery modification"
    exit 1
  fi
  if is_module_modified "java-bigquerystorage"; then
    echo "is_module_modified incorrectly matched java-bigquerystorage for java-bigquery"
    exit 1
  fi
  if is_module_modified "java-bigquery-jdbc"; then
    echo "is_module_modified incorrectly matched java-bigquery-jdbc for java-bigquery"
    exit 1
  fi
  if is_module_modified "java-bigqueryconnection"; then
    echo "is_module_modified incorrectly matched java-bigqueryconnection for java-bigquery"
    exit 1
  fi

  # Touching 'java-bigquerystorage' should match only java-bigquerystorage
  TEST_MODIFIED_FILES="java-bigquerystorage/google-cloud-bigquerystorage/src/main/java/Foo.java"
  if is_module_modified "java-bigquery"; then
    echo "is_module_modified incorrectly matched java-bigquery for java-bigquerystorage"
    exit 1
  fi
  if ! is_module_modified "java-bigquerystorage"; then
    echo "is_module_modified failed to detect java-bigquerystorage modification"
    exit 1
  fi

  # External / root files should not be considered module modifications
  TEST_MODIFIED_FILES="google-cloud-jar-parent/pom.xml
sdk-platform-java/java-shared-dependencies/pom.xml"
  if is_module_modified "java-bigquery"; then
    echo "is_module_modified should return false for java-bigquery when only external files changed"
    exit 1
  fi

  unset TEST_MODIFIED_FILES
}

# Test should_test_all_modules triggers properly on global changes.
function test_should_test_all_modules {
  # When only a normal library is modified, should return false (1)
  TEST_MODIFIED_FILES="java-bigquery/pom.xml"
  if should_test_all_modules; then
    echo "should_test_all_modules should return false for single module change"
    exit 1
  fi

  # Root jar parent pom
  TEST_MODIFIED_FILES="google-cloud-jar-parent/pom.xml"
  if ! should_test_all_modules; then
    echo "should_test_all_modules should return true for google-cloud-jar-parent change"
    exit 1
  fi

  # Root pom parent
  TEST_MODIFIED_FILES="google-cloud-pom-parent/pom.xml"
  if ! should_test_all_modules; then
    echo "should_test_all_modules should return true for google-cloud-pom-parent change"
    exit 1
  fi

  # Shared config
  TEST_MODIFIED_FILES="java-shared-config/java-shared-config/pom.xml"
  if ! should_test_all_modules; then
    echo "should_test_all_modules should return true for java-shared-config change"
    exit 1
  fi

  # Prefix collision check: sibling paths starting with java-shared-config must not match
  TEST_MODIFIED_FILES="java-shared-config-extra/pom.xml"
  if should_test_all_modules; then
    echo "should_test_all_modules should return false for java-shared-config prefix match"
    exit 1
  fi

  # Core SDK platform
  TEST_MODIFIED_FILES="sdk-platform-java/gapic-generator/src/main/Foo.java"
  if ! should_test_all_modules; then
    echo "should_test_all_modules should return true for sdk-platform-java change"
    exit 1
  fi

  # Prefix collision check: sibling paths starting with sdk-platform-java must not match
  TEST_MODIFIED_FILES="sdk-platform-java-extra/pom.xml"
  if should_test_all_modules; then
    echo "should_test_all_modules should return false for sdk-platform-java prefix match"
    exit 1
  fi

  # Core auth library
  TEST_MODIFIED_FILES="google-auth-library-java/oauth2_http/src/main/Foo.java"
  if ! should_test_all_modules; then
    echo "should_test_all_modules should return true for google-auth-library-java change"
    exit 1
  fi

  # Prefix collision check: sibling paths starting with google-auth-library-java must not match
  TEST_MODIFIED_FILES="google-auth-library-java-extra/pom.xml"
  if should_test_all_modules; then
    echo "should_test_all_modules should return false for google-auth-library-java prefix match"
    exit 1
  fi

  # TEST_ALL_MODULES=true
  TEST_MODIFIED_FILES=""
  if ! TEST_ALL_MODULES="true" should_test_all_modules; then
    echo "should_test_all_modules should return true when TEST_ALL_MODULES is true"
    exit 1
  fi

  unset TEST_MODIFIED_FILES
}

# Test is_upstream_module_modified triggers correctly for downstream components.
function test_is_upstream_module_modified {
  # Empty input should return false (1)
  if is_upstream_module_modified ""; then
    echo "is_upstream_module_modified should return false for empty input"
    exit 1
  fi

  # 1. java-bigquerystorage modified:
  #    - java-bigquery should trigger
  #    - java-bigquery-jdbc should trigger
  #    - java-bigquerystorage itself should NOT have upstream trigger
  TEST_MODIFIED_FILES="java-bigquerystorage/src/main/Foo.java"
  if ! is_upstream_module_modified "java-bigquery"; then
    echo "is_upstream_module_modified should return true for java-bigquery when java-bigquerystorage is modified"
    exit 1
  fi
  if ! is_upstream_module_modified "java-bigquery-jdbc"; then
    echo "is_upstream_module_modified should return true for java-bigquery-jdbc when java-bigquerystorage is modified"
    exit 1
  fi
  if is_upstream_module_modified "java-bigquerystorage"; then
    echo "is_upstream_module_modified should return false for java-bigquerystorage when java-bigquerystorage is modified"
    exit 1
  fi

  # 2. java-bigquery modified:
  #    - java-bigquery-jdbc should trigger
  #    - java-bigquerystorage should NOT trigger
  TEST_MODIFIED_FILES="java-bigquery/src/main/Foo.java"
  if ! is_upstream_module_modified "java-bigquery-jdbc"; then
    echo "is_upstream_module_modified should return true for java-bigquery-jdbc when java-bigquery is modified"
    exit 1
  fi
  if is_upstream_module_modified "java-bigquerystorage"; then
    echo "is_upstream_module_modified should return false for java-bigquerystorage when java-bigquery is modified"
    exit 1
  fi

  # 3. grpc-gcp-java modified:
  #    - java-spanner should trigger
  #    - java-spanner-jdbc should trigger
  TEST_MODIFIED_FILES="grpc-gcp-java/src/main/Foo.java"
  if ! is_upstream_module_modified "java-spanner"; then
    echo "is_upstream_module_modified should return true for java-spanner when grpc-gcp-java is modified"
    exit 1
  fi
  if ! is_upstream_module_modified "java-spanner-jdbc"; then
    echo "is_upstream_module_modified should return true for java-spanner-jdbc when grpc-gcp-java is modified"
    exit 1
  fi

  # 4. java-spanner modified:
  #    - java-spanner-jdbc should trigger
  #    - java-spanner itself should NOT have upstream trigger
  TEST_MODIFIED_FILES="java-spanner/src/main/Foo.java"
  if ! is_upstream_module_modified "java-spanner-jdbc"; then
    echo "is_upstream_module_modified should return true for java-spanner-jdbc when java-spanner is modified"
    exit 1
  fi
  if is_upstream_module_modified "java-spanner"; then
    echo "is_upstream_module_modified should return false for java-spanner when java-spanner is modified"
    exit 1
  fi

  # 5. java-storage modified:
  #    - java-storage-nio should trigger
  #    - java-storage itself should NOT have upstream trigger
  TEST_MODIFIED_FILES="java-storage/src/main/Foo.java"
  if ! is_upstream_module_modified "java-storage-nio"; then
    echo "is_upstream_module_modified should return true for java-storage-nio when java-storage is modified"
    exit 1
  fi
  if is_upstream_module_modified "java-storage"; then
    echo "is_upstream_module_modified should return false for java-storage when java-storage is modified"
    exit 1
  fi

  # 6. java-logging modified:
  #    - java-logging-logback should trigger
  #    - java-logging itself should NOT have upstream trigger
  TEST_MODIFIED_FILES="java-logging/src/main/Foo.java"
  if ! is_upstream_module_modified "java-logging-logback"; then
    echo "is_upstream_module_modified should return true for java-logging-logback when java-logging is modified"
    exit 1
  fi
  if is_upstream_module_modified "java-logging"; then
    echo "is_upstream_module_modified should return false for java-logging when java-logging is modified"
    exit 1
  fi

  # 7. Unrelated module modified:
  TEST_MODIFIED_FILES="java-asset/src/main/Foo.java"
  if is_upstream_module_modified "java-asset" || \
     is_upstream_module_modified "java-spanner" || \
     is_upstream_module_modified "java-bigquery"; then
    echo "is_upstream_module_modified should return false when only an unrelated module is modified"
    exit 1
  fi

  unset TEST_MODIFIED_FILES
}

# Test mock get_modified_files returns simulated files.
function test_mock_get_modified_files {
  TEST_MODIFIED_FILES="dummy/file.txt"
  local files
  files=$(get_modified_files)
  if [[ "${files}" != "dummy/file.txt" ]]; then
    echo "mock get_modified_files failed to return expected files"
    exit 1
  fi
  unset TEST_MODIFIED_FILES
}

# Test that parse_submodules expands multi-module directories to child modules
# and preserves single-module/flat components.
function test_parse_submodules {
  pushd "${scriptDir}/.." >/dev/null

  parse_submodules "java-bigquery"
  if [[ "${submodules}" != "java-bigquery/google-cloud-bigquery,java-bigquery/google-cloud-bigquery-bom" ]]; then
    echo "parse_submodules failed for java-bigquery: got ${submodules}"
    exit 1
  fi

  parse_submodules "google-cloud-jar-parent"
  if [[ "${submodules}" != "google-cloud-jar-parent" ]]; then
    echo "parse_submodules failed for google-cloud-jar-parent: got ${submodules}"
    exit 1
  fi

  popd >/dev/null
}

# Test that generate_modified_modules_list correctly maps modified files to
# their top-level module names without requiring mvn help:evaluate, and verifies
# both exclusion list enabled (default) and disabled modes.
function test_generate_modified_modules_list {
  pushd "${scriptDir}/.." >/dev/null
  TEST_MODIFIED_FILES="java-bigquery/google-cloud-bigquery/src/main/java/Foo.java
java-asset/google-cloud-asset/pom.xml"
  generate_modified_modules_list false >/dev/null

  local has_bigquery="false"
  local has_asset="false"
  local has_bigquerystorage="false"

  if [[ " ${modified_module_list[*]} " =~ " java-bigquery " ]]; then
    has_bigquery="true"
  fi
  if [[ " ${modified_module_list[*]} " =~ " java-asset " ]]; then
    has_asset="true"
  fi
  if [[ " ${modified_module_list[*]} " =~ " java-bigquerystorage " ]]; then
    has_bigquerystorage="true"
  fi

  if [[ "${has_bigquery}" != "true" ]]; then
    echo "generate_modified_modules_list missing java-bigquery"
    exit 1
  fi
  if [[ "${has_asset}" != "true" ]]; then
    echo "generate_modified_modules_list missing java-asset"
    exit 1
  fi
  if [[ "${has_bigquerystorage}" == "true" ]]; then
    echo "generate_modified_modules_list incorrectly included java-bigquerystorage"
    exit 1
  fi

  # Test default exclusion list behavior: java-bigquery is excluded, while java-asset is included
  TEST_MODIFIED_FILES="java-asset/google-cloud-asset/Foo.java
java-bigquery/google-cloud-bigquery/Bar.java"
  generate_modified_modules_list true >/dev/null

  if [[ " ${modified_module_list[*]} " =~ " java-bigquery " ]]; then
    echo "generate_modified_modules_list should exclude java-bigquery when exclusion list is true"
    exit 1
  fi
  if [[ ! " ${modified_module_list[*]} " =~ " java-asset " ]]; then
    echo "generate_modified_modules_list missing java-asset when exclusion list is true"
    exit 1
  fi

  popd >/dev/null
  unset TEST_MODIFIED_FILES
}

# Test that the nightly GraalVM jobs can test every module in
# graalvm_nightly_modules: each one is a module of the root pom.xml and has
# tests that the 'native' Maven profile runs (IT*.java or *ClientTest.java).
function test_graalvm_nightly_modules {
  pushd "${scriptDir}/.." >/dev/null

  if (( ${#graalvm_nightly_modules[@]} == 0 )); then
    echo "graalvm_nightly_modules is empty"
    exit 1
  fi

  local root_modules
  root_modules=$(extract_pom_modules pom.xml)
  local module
  for module in "${graalvm_nightly_modules[@]}"; do
    if [[ ! " ${root_modules} " == *" ${module} "* ]]; then
      echo "graalvm_nightly_modules has ${module}, which is not a module of the root pom.xml"
      exit 1
    fi
    if ! find "${module}" -path '*/src/test/java/*' \( -name 'IT*.java' -o -name '*ClientTest.java' \) -print -quit 2>/dev/null | grep -q .; then
      echo "graalvm_nightly_modules has ${module}, which has no tests that the native profile runs"
      exit 1
    fi
  done

  generate_graalvm_nightly_modules_list
  local expected
  expected=$(printf '%s,' "${graalvm_nightly_modules[@]}")
  if [[ "${module_list}" != "${expected%,}" ]]; then
    echo "generate_graalvm_nightly_modules_list failed: got ${module_list}"
    exit 1
  fi

  popd >/dev/null
}

# Test that cleanup_non_report_targets deletes compiled build outputs under
# **/target/ while preserving pre- and post-coerced sponge logs and non-target files.
function test_cleanup_non_report_targets {
  local tmp_root
  tmp_root=$(mktemp -d)

  mkdir -p \
    "${tmp_root}/mod-a/target/classes/com/example" \
    "${tmp_root}/mod-a/target/failsafe-reports/job/MyIT" \
    "${tmp_root}/mod-b/sub/target/classes" \
    "${tmp_root}/mod-a/src/main/java" \
    "${tmp_root}/mod-a/my-target" \
    "${tmp_root}/.git/target" \
    "${tmp_root}/mod-c"

  touch \
    "${tmp_root}/mod-a/target/classes/com/example/Foo.class" \
    "${tmp_root}/mod-a/target/mod-a-1.0.jar" \
    "${tmp_root}/mod-a/target/.flattened-pom.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/job/MyIT/sponge_log.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/job/MyIT/sponge_log.txt" \
    "${tmp_root}/mod-a/target/failsafe-reports/TEST-MyIT-sponge_log.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/MyIT-sponge_log.txt" \
    "${tmp_root}/mod-a/target/failsafe-reports/failsafe-summary.xml" \
    "${tmp_root}/mod-b/sub/target/classes/Bar.class" \
    "${tmp_root}/mod-a/src/main/java/Foo.java" \
    "${tmp_root}/mod-a/my-target/keep.txt" \
    "${tmp_root}/.git/target/keep-git.txt" \
    "${tmp_root}/mod-c/target"

  if ! (set -eo pipefail; cleanup_non_report_targets "${tmp_root}") >/dev/null; then
    echo "cleanup_non_report_targets failed under set -eo pipefail"
    rm -rf "${tmp_root}"
    exit 1
  fi

  local p
  for p in \
    "${tmp_root}/mod-a/target/classes" \
    "${tmp_root}/mod-a/target/mod-a-1.0.jar" \
    "${tmp_root}/mod-a/target/.flattened-pom.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/failsafe-summary.xml" \
    "${tmp_root}/mod-b/sub/target"; do
    if [[ -e "${p}" ]]; then
      echo "cleanup_non_report_targets failed to remove ${p}"
      rm -rf "${tmp_root}"
      exit 1
    fi
  done

  for p in \
    "${tmp_root}/mod-a/target/failsafe-reports/job/MyIT/sponge_log.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/job/MyIT/sponge_log.txt" \
    "${tmp_root}/mod-a/target/failsafe-reports/TEST-MyIT-sponge_log.xml" \
    "${tmp_root}/mod-a/target/failsafe-reports/MyIT-sponge_log.txt" \
    "${tmp_root}/mod-a/src/main/java/Foo.java" \
    "${tmp_root}/mod-a/my-target/keep.txt" \
    "${tmp_root}/.git/target/keep-git.txt" \
    "${tmp_root}/mod-c/target"; do
    if [[ ! -f "${p}" ]]; then
      echo "cleanup_non_report_targets unexpectedly removed ${p}"
      rm -rf "${tmp_root}"
      exit 1
    fi
  done
  rm -rf "${tmp_root}"

  # Verify no target/ directories and default '.' argument both succeed cleanly
  local empty_root
  empty_root=$(mktemp -d)
  mkdir -p "${empty_root}/mod-a/src/main/java"
  touch "${empty_root}/mod-a/src/main/java/Keep.java"
  if ! (set -eo pipefail; cleanup_non_report_targets "${empty_root}") >/dev/null || \
     [[ ! -f "${empty_root}/mod-a/src/main/java/Keep.java" ]]; then
    echo "cleanup_non_report_targets failed on tree without target/ dirs"
    rm -rf "${empty_root}"
    exit 1
  fi

  mkdir -p "${empty_root}/mod-default/target/classes"
  touch "${empty_root}/mod-default/target/classes/Default.class"
  if ! (set -eo pipefail; cd "${empty_root}" && cleanup_non_report_targets) >/dev/null || \
     [[ -e "${empty_root}/mod-default/target" ]]; then
    echo "cleanup_non_report_targets failed with default '.' root"
    rm -rf "${empty_root}"
    exit 1
  fi
  rm -rf "${empty_root}"

  # Verify root and empty paths are refused safely
  local unsafe_root
  for unsafe_root in "" "/" "/.."; do
    if (cleanup_non_report_targets "${unsafe_root}") >/dev/null 2>&1; then
      echo "cleanup_non_report_targets should refuse unsafe root '${unsafe_root}'"
      exit 1
    fi
  done
}

# Test has_maven_project_filter accurately detects -pl and --projects flags
# without false positives from property values or empty arguments.
function test_has_maven_project_filter {
  if has_maven_project_filter ""; then
    echo "has_maven_project_filter should return false for empty args"
    exit 1
  fi
  if has_maven_project_filter "-P bigtable-emulator-it"; then
    echo "has_maven_project_filter should return false without -pl/--projects"
    exit 1
  fi
  if has_maven_project_filter "-P bigtable-prod-it -Dbigtable.project=gcloud-devel -Dfoo=-pl -Dit.test=IT*"; then
    echo "has_maven_project_filter should return false when -pl only appears inside a property value"
    exit 1
  fi
  if ! has_maven_project_filter "-pl google-cloud-bigtable -P bigtable-prod-it"; then
    echo "has_maven_project_filter failed to detect '-pl <module>'"
    exit 1
  fi
  if ! has_maven_project_filter "-P bigtable-prod-it -pl=google-cloud-bigtable"; then
    echo "has_maven_project_filter failed to detect '-pl=<module>'"
    exit 1
  fi
  if ! has_maven_project_filter "--projects google-cloud-bigtable"; then
    echo "has_maven_project_filter failed to detect '--projects <module>'"
    exit 1
  fi
  if ! has_maven_project_filter "--projects=google-cloud-bigtable"; then
    echo "has_maven_project_filter failed to detect '--projects=<module>'"
    exit 1
  fi
}

# Test build_upstream_deps_list computes the exact monorepo upstream dependency
# list for install_upstream_deps without including the target module itself or
# unconditionally pulling in grpc-gcp-java.
function test_build_upstream_deps_list {
  pushd "${scriptDir}/.." >/dev/null

  # 1. java-bigtable: excludes java-bigtable/* and grpc-gcp-java, includes core deps.
  local bt_deps
  bt_deps=$(build_upstream_deps_list "java-bigtable")
  if [[ ",${bt_deps}," == *",java-bigtable"* ]]; then
    echo "build_upstream_deps_list for java-bigtable should exclude java-bigtable: got ${bt_deps}"
    exit 1
  fi
  if [[ ",${bt_deps}," == *",grpc-gcp-java,"* ]]; then
    echo "build_upstream_deps_list for java-bigtable should exclude grpc-gcp-java: got ${bt_deps}"
    exit 1
  fi
  if [[ ",${bt_deps}," != *",java-monitoring/google-cloud-monitoring,"* ]] || \
     [[ ",${bt_deps}," != *",sdk-platform-java/gax-java/gax,"* ]] || \
     [[ ",${bt_deps}," != *",google-auth-library-java/oauth2_http,"* ]] || \
     [[ ",${bt_deps}," != *",gapic-libraries-bom,"* ]]; then
    echo "build_upstream_deps_list for java-bigtable missing core deps: got ${bt_deps}"
    exit 1
  fi

  # 2. java-spanner: includes grpc-gcp-java, excludes java-spanner/*.
  local spanner_deps
  spanner_deps=$(build_upstream_deps_list "java-spanner")
  if [[ ",${spanner_deps}," != *",grpc-gcp-java,"* ]]; then
    echo "build_upstream_deps_list for java-spanner should include grpc-gcp-java: got ${spanner_deps}"
    exit 1
  fi
  if [[ ",${spanner_deps}," == *",java-spanner"* ]]; then
    echo "build_upstream_deps_list for java-spanner should exclude java-spanner: got ${spanner_deps}"
    exit 1
  fi

  # 3. java-bigquery: includes java-bigquerystorage submodules, excludes java-bigquery/* and grpc-gcp-java.
  local bq_deps
  bq_deps=$(build_upstream_deps_list "java-bigquery")
  if [[ ",${bq_deps}," != *",java-bigquerystorage/google-cloud-bigquerystorage,"* ]]; then
    echo "build_upstream_deps_list for java-bigquery should include java-bigquerystorage submodules: got ${bq_deps}"
    exit 1
  fi
  if [[ ",${bq_deps}," == *",java-bigquery/"* || ",${bq_deps}," == *",java-bigquery,"* ]]; then
    echo "build_upstream_deps_list for java-bigquery should exclude java-bigquery: got ${bq_deps}"
    exit 1
  fi
  if [[ ",${bq_deps}," == *",grpc-gcp-java,"* ]]; then
    echo "build_upstream_deps_list for java-bigquery should exclude grpc-gcp-java: got ${bq_deps}"
    exit 1
  fi

  # 4. java-spanner-jdbc: includes java-spanner submodules and grpc-gcp-java, excludes java-spanner-jdbc.
  local spanner_jdbc_deps
  spanner_jdbc_deps=$(build_upstream_deps_list "java-spanner-jdbc")
  if [[ ",${spanner_jdbc_deps}," != *",java-spanner/google-cloud-spanner,"* ]] || \
     [[ ",${spanner_jdbc_deps}," != *",grpc-gcp-java,"* ]]; then
    echo "build_upstream_deps_list for java-spanner-jdbc should include java-spanner submodules and grpc-gcp-java: got ${spanner_jdbc_deps}"
    exit 1
  fi
  if [[ ",${spanner_jdbc_deps}," == *",java-spanner-jdbc"* ]]; then
    echo "build_upstream_deps_list for java-spanner-jdbc should exclude java-spanner-jdbc: got ${spanner_jdbc_deps}"
    exit 1
  fi

  popd >/dev/null
}

# Test that install_modules preserves its exact existing behavior (including
# target submodules and grpc-gcp-java) and install_upstream_deps passes
# -P=-clirr-compatibility-check without target submodules or grpc-gcp-java.
function test_install_modules_and_upstream_deps {
  pushd "${scriptDir}/.." >/dev/null

  local captured_args
  captured_args=$(
    function mvn() {
      printf 'MVN_ARG:%s\n' "$@" >&3
    }
    exec 3>&1
    install_modules "java-bigtable" >/dev/null
  )
  if ! grep -q '^MVN_ARG:.*java-bigtable/google-cloud-bigtable' <<< "${captured_args}"; then
    echo "install_modules should still include java-bigtable submodules"
    exit 1
  fi
  if ! grep -q '^MVN_ARG:.*grpc-gcp-java' <<< "${captured_args}"; then
    echo "install_modules should still include grpc-gcp-java for backward compatibility"
    exit 1
  fi
  if ! grep -q '^MVN_ARG:--also-make$' <<< "${captured_args}"; then
    echo "install_modules should pass --also-make"
    exit 1
  fi
  if grep -q '^MVN_ARG:-P=-clirr-compatibility-check$' <<< "${captured_args}"; then
    echo "install_modules should preserve existing flags without -P=-clirr-compatibility-check"
    exit 1
  fi

  local upstream_args
  upstream_args=$(
    function mvn() {
      printf 'MVN_ARG:%s\n' "$@" >&3
    }
    exec 3>&1
    install_upstream_deps "java-bigtable" >/dev/null
  )
  if grep -q '^MVN_ARG:.*java-bigtable' <<< "${upstream_args}"; then
    echo "install_upstream_deps should not include java-bigtable submodules"
    exit 1
  fi
  if grep -q '^MVN_ARG:.*grpc-gcp-java' <<< "${upstream_args}"; then
    echo "install_upstream_deps for java-bigtable should not include grpc-gcp-java"
    exit 1
  fi
  if ! grep -q '^MVN_ARG:-P=-clirr-compatibility-check$' <<< "${upstream_args}"; then
    echo "install_upstream_deps should pass -P=-clirr-compatibility-check"
    exit 1
  fi
  if ! grep -q '^MVN_ARG:-Dgcloud.download.skip=true$' <<< "${upstream_args}"; then
    echo "install_upstream_deps should pass -Dgcloud.download.skip=true"
    exit 1
  fi
  if ! grep -q '^MVN_ARG:--also-make$' <<< "${upstream_args}"; then
    echo "install_upstream_deps should pass --also-make"
    exit 1
  fi

  popd >/dev/null
}

# Test that .kokoro/build.sh runs coerce_logs.sh, flakybot, codecov.sh (on
# passing builds only), and setup_cloud() teardown under set -eo pipefail,
# preserves exact exit codes even when hooks fail, does not swallow failing
# destroy.sh (set -eo pipefail + trailing popd), and preserves standalone
# setup_cloud() behavior.
function test_build_sh_failure_exit_path {
  (
    local tmp_repo exit_code output
    tmp_repo=$(mktemp -d)
    trap 'rm -rf "${tmp_repo}"' EXIT

    mkdir -p \
      "${tmp_repo}/.kokoro" \
      "${tmp_repo}/.cloud/helpers" \
      "${tmp_repo}/mod-a/src/test/java" \
      "${tmp_repo}/mock-bin" \
      "${tmp_repo}/fake-home" \
      "${tmp_repo}/gfile/linux_amd64"

    cp "${scriptDir}/build.sh" "${scriptDir}/common.sh" "${scriptDir}/coerce_logs.sh" "${tmp_repo}/.kokoro/"
    printf '<project>\n  <modules>\n    <module>mod-a</module>\n  </modules>\n</project>\n' > "${tmp_repo}/pom.xml"
    printf '<project>\n  <artifactId>mod-a</artifactId>\n</project>\n' > "${tmp_repo}/mod-a/pom.xml"
    touch "${tmp_repo}/mod-a/src/test/java/MyIT.java"

    cat > "${tmp_repo}/mock-bin/git" <<'EOF'
#!/bin/bash
[[ "$1" == "diff" && "$2" == "--name-only" ]] && echo "mod-a/src/test/java/MyIT.java"
exit 0
EOF
    printf '#!/bin/bash\nexit 0\n' > "${tmp_repo}/mock-bin/sleep"
    printf '#!/bin/bash\nexit 0\n' > "${tmp_repo}/mock-bin/gcloud"
    printf '#!/bin/bash\nexit 0\n' > "${tmp_repo}/mock-bin/terraform"
    cat > "${tmp_repo}/mock-bin/mvn" <<'EOF'
#!/bin/bash
if [[ "$1" == "verify" ]]; then
  mkdir -p "${MOCK_REPO_ROOT}/mod-a/target/failsafe-reports"
  touch "${MOCK_REPO_ROOT}/mod-a/target/failsafe-reports/TEST-MyIT-sponge_log.xml"
  if [[ "${MOCK_OMIT_TXT_LOG:-false}" != "true" ]]; then
    touch "${MOCK_REPO_ROOT}/mod-a/target/failsafe-reports/MyIT-sponge_log.txt"
  fi
  exit "${MOCK_MVN_VERIFY_EXIT:-0}"
fi
exit "${MOCK_MVN_INSTALL_EXIT:-0}"
EOF
    chmod +x "${tmp_repo}/mock-bin/"*

    local helper
    for helper in init plan apply populate-env; do
      echo ":" > "${tmp_repo}/.cloud/helpers/${helper}.sh"
    done
    # Mirrors real .cloud/helpers/destroy.sh (set -eo pipefail + failing cmd + trailing popd)
    cat > "${tmp_repo}/.cloud/helpers/destroy.sh" <<EOF
set -eo pipefail
pushd "${tmp_repo}" >/dev/null
touch "${tmp_repo}/destroy.ran"
if [[ "\${MOCK_DESTROY_EXIT:-0}" -ne 0 ]]; then
  (exit "\${MOCK_DESTROY_EXIT}")
fi
popd >/dev/null
EOF
    cat > "${tmp_repo}/gfile/codecov.sh" <<EOF
touch "${tmp_repo}/codecov.ran"
exit "\${MOCK_CODECOV_EXIT:-0}"
EOF
    # Intentionally NOT chmod +x so build.sh's own chmod +x is verified.
    cat > "${tmp_repo}/gfile/linux_amd64/flakybot" <<EOF
#!/bin/bash
if [[ "\${MOCK_REQUIRE_COERCED:-true}" == "true" ]]; then
  [[ -f "${tmp_repo}/mod-a/target/failsafe-reports/test-job/MyIT/sponge_log.xml" ]] || exit 1
fi
touch "${tmp_repo}/flakybot.ran"
EOF

    # 1. Failing mvn verify (exit 42): skips codecov.sh, runs coerce_logs + flakybot, preserves 42.
    exit_code=0
    (
      unset GOOGLE_APPLICATION_CREDENTIALS TEST_ALL_MODULES INTEGRATION_TEST_ARGS SUREFIRE_JVM_OPT
      export HOME="${tmp_repo}/fake-home" PATH="${tmp_repo}/mock-bin:${PATH}"
      export KOKORO_GFILE_DIR="${tmp_repo}/gfile" KOKORO_JOB_NAME="prefix/test-job"
      export JOB_TYPE="integration-single" BUILD_SUBDIR="mod-a"
      export ENABLE_FLAKYBOT="true" REPORT_COVERAGE="true"
      export MOCK_REPO_ROOT="${tmp_repo}" MOCK_MVN_VERIFY_EXIT="42"
      bash "${tmp_repo}/.kokoro/build.sh"
    ) >/dev/null 2>&1 || exit_code=$?

    if [[ "${exit_code}" -ne 42 ]] || \
       [[ -f "${tmp_repo}/codecov.ran" ]] || \
       [[ ! -f "${tmp_repo}/flakybot.ran" ]] || \
       [[ ! -f "${tmp_repo}/mod-a/target/failsafe-reports/test-job/MyIT/sponge_log.xml" ]]; then
      echo "build.sh failing run failed expectations (exit=${exit_code})"
      exit 1
    fi

    # 2. Passing mvn verify + failing codecov.sh (exit 17): exits 17, still runs coerce_logs + flakybot.
    rm -rf "${tmp_repo}/mod-a/target" "${tmp_repo}/codecov.ran" "${tmp_repo}/flakybot.ran"
    exit_code=0
    (
      unset GOOGLE_APPLICATION_CREDENTIALS TEST_ALL_MODULES INTEGRATION_TEST_ARGS SUREFIRE_JVM_OPT
      export HOME="${tmp_repo}/fake-home" PATH="${tmp_repo}/mock-bin:${PATH}"
      export KOKORO_GFILE_DIR="${tmp_repo}/gfile" KOKORO_JOB_NAME="prefix/test-job"
      export JOB_TYPE="integration-single" BUILD_SUBDIR="mod-a"
      export ENABLE_FLAKYBOT="true" REPORT_COVERAGE="true"
      export MOCK_REPO_ROOT="${tmp_repo}" MOCK_MVN_VERIFY_EXIT="0" MOCK_CODECOV_EXIT="17"
      bash "${tmp_repo}/.kokoro/build.sh"
    ) >/dev/null 2>&1 || exit_code=$?

    if [[ "${exit_code}" -ne 17 ]] || \
       [[ ! -f "${tmp_repo}/codecov.ran" ]] || \
       [[ ! -f "${tmp_repo}/flakybot.ran" ]]; then
      echo "build.sh passing run + failing codecov.sh failed expectations (exit=${exit_code})"
      exit 1
    fi

    # 3. Failing mvn verify (exit 42) + failing coerce_logs.sh (missing .txt): still runs flakybot, preserves 42.
    rm -rf "${tmp_repo}/mod-a/target" "${tmp_repo}/flakybot.ran"
    exit_code=0
    (
      unset GOOGLE_APPLICATION_CREDENTIALS TEST_ALL_MODULES INTEGRATION_TEST_ARGS SUREFIRE_JVM_OPT REPORT_COVERAGE
      export HOME="${tmp_repo}/fake-home" PATH="${tmp_repo}/mock-bin:${PATH}"
      export KOKORO_GFILE_DIR="${tmp_repo}/gfile" KOKORO_JOB_NAME="prefix/test-job"
      export JOB_TYPE="integration-single" BUILD_SUBDIR="mod-a" ENABLE_FLAKYBOT="true"
      export MOCK_REPO_ROOT="${tmp_repo}" MOCK_MVN_VERIFY_EXIT="42"
      export MOCK_OMIT_TXT_LOG="true" MOCK_REQUIRE_COERCED="false"
      bash "${tmp_repo}/.kokoro/build.sh"
    ) >/dev/null 2>&1 || exit_code=$?

    if [[ "${exit_code}" -ne 42 ]] || [[ ! -f "${tmp_repo}/flakybot.ran" ]]; then
      echo "build.sh failing run + failing coerce_logs.sh failed expectations (exit=${exit_code})"
      exit 1
    fi

    # 4. JOB_TYPE=integration + setup_cloud() + failing destroy.sh (exit 9, with trailing popd):
    #    4a. On failing mvn (exit 42): warns about destroy failure (9) and preserves 42.
    rm -rf "${tmp_repo}/mod-a/target" "${tmp_repo}/destroy.ran"
    exit_code=0
    output=$(
      unset GOOGLE_APPLICATION_CREDENTIALS TEST_ALL_MODULES INTEGRATION_TEST_ARGS SUREFIRE_JVM_OPT \
            ENABLE_FLAKYBOT REPORT_COVERAGE
      export HOME="${tmp_repo}/fake-home" PATH="${tmp_repo}/mock-bin:${PATH}"
      export KOKORO_GFILE_DIR="${tmp_repo}/gfile" KOKORO_JOB_NAME="prefix/test-job"
      export GOOGLE_CLOUD_PROJECT="test-project" JOB_TYPE="integration"
      export MOCK_REPO_ROOT="${tmp_repo}" MOCK_MVN_VERIFY_EXIT="42" MOCK_DESTROY_EXIT="9"
      bash "${tmp_repo}/.kokoro/build.sh" 2>&1
    ) || exit_code=$?

    if [[ "${exit_code}" -ne 42 ]] || \
       [[ ! -f "${tmp_repo}/destroy.ran" ]] || \
       [[ ! -f "${tmp_repo}/mod-a/target/failsafe-reports/test-job/MyIT/sponge_log.xml" ]] || \
       [[ "${output}" != *"Warning: destroy_cloud failed with exit code 9"* ]]; then
      echo "build.sh integration failure + failing destroy.sh failed expectations (exit=${exit_code})"
      exit 1
    fi

    #    4b. On passing mvn (exit 0) + failing destroy.sh (exit 9): promotes 9 instead of exiting 0.
    rm -rf "${tmp_repo}/mod-a/target" "${tmp_repo}/destroy.ran"
    exit_code=0
    output=$(
      unset GOOGLE_APPLICATION_CREDENTIALS TEST_ALL_MODULES INTEGRATION_TEST_ARGS SUREFIRE_JVM_OPT \
            ENABLE_FLAKYBOT REPORT_COVERAGE
      export HOME="${tmp_repo}/fake-home" PATH="${tmp_repo}/mock-bin:${PATH}"
      export KOKORO_GFILE_DIR="${tmp_repo}/gfile" KOKORO_JOB_NAME="prefix/test-job"
      export GOOGLE_CLOUD_PROJECT="test-project" JOB_TYPE="integration"
      export MOCK_REPO_ROOT="${tmp_repo}" MOCK_MVN_VERIFY_EXIT="0" MOCK_DESTROY_EXIT="9"
      bash "${tmp_repo}/.kokoro/build.sh" 2>&1
    ) || exit_code=$?

    if [[ "${exit_code}" -ne 9 ]] || \
       [[ ! -f "${tmp_repo}/destroy.ran" ]] || \
       [[ "${output}" != *"Warning: destroy_cloud failed with exit code 9"* ]]; then
      echo "build.sh passing run + failing destroy.sh should exit 9 (got exit=${exit_code})"
      exit 1
    fi

    # 5. Standalone setup_cloud() under set -eo pipefail (simulating downstream-build.sh).
    rm -f "${tmp_repo}/destroy.ran"
    exit_code=0
    (
      set -eo pipefail
      unset SETUP_CLOUD_DEFER_TRAP SETUP_CLOUD_DESTROY_REGISTERED
      export PATH="${tmp_repo}/mock-bin:${PATH}" GOOGLE_CLOUD_PROJECT="test-project"
      cd "${tmp_repo}"
      source ./.kokoro/common.sh
      setup_cloud "mod-a"
      cd "${tmp_repo}/mod-a"
      (exit 3)
    ) >/dev/null 2>&1 || exit_code=$?

    if [[ "${exit_code}" -ne 3 ]] || [[ ! -f "${tmp_repo}/destroy.ran" ]]; then
      echo "standalone setup_cloud() failed to run destroy.sh or preserve exit code (exit=${exit_code})"
      exit 1
    fi
  ) || exit 1
}

function test_setup_maven_mirror_noop {
  (
    local tmp_home
    tmp_home=$(mktemp -d)
    trap 'rm -rf "${tmp_home}"' EXIT
    HOME="${tmp_home}" setup_maven_mirror >/dev/null
    if [[ -e "${tmp_home}/.m2/settings.xml" ]]; then
      echo "setup_maven_mirror should be a no-op and not write settings.xml"
      exit 1
    fi
  ) || exit 1
}

test_find_all_poms_with_versioned_dependency
test_update_pom_dependency
test_parse_pom_version
test_mock_get_modified_files
test_extract_pom_modules
test_parse_submodules
test_should_test_all_modules
test_is_module_modified
test_is_upstream_module_modified
test_generate_modified_modules_list
test_graalvm_nightly_modules
test_cleanup_non_report_targets
test_has_maven_project_filter
test_build_upstream_deps_list
test_install_modules_and_upstream_deps
test_build_sh_failure_exit_path
test_setup_maven_mirror_noop

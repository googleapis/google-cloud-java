#!/usr/bin/env bash
# Copyright 2026 Google LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# Compiles (with content-hashed /tmp caching) and runs ModuleDagCli directly
# against $MAVEN_HOME/lib/* — no Maven boot, no prebuilt JARs, no network.

set -euo pipefail

TOOL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${TOOL_DIR}/src/main/java"

resolve_maven_lib() {
  if [[ -n "${MAVEN_HOME:-}" && -d "${MAVEN_HOME}/lib" ]]; then
    echo "${MAVEN_HOME}/lib"
    return
  fi
  local mvn_bin
  mvn_bin="$(readlink -f "$(command -v mvn)")"
  local maven_home
  maven_home="$(cd "$(dirname "${mvn_bin}")/.." && pwd)"
  if [[ -d "${maven_home}/lib" ]]; then
    echo "${maven_home}/lib"
    return
  fi
  echo "Unable to locate Maven lib directory (set MAVEN_HOME or put mvn on PATH)" >&2
  exit 1
}

MAVEN_LIB="$(resolve_maven_lib)"

# Cache compiled classes in /tmp keyed by source content hash + Java version.
JAVA_VER="$(javac -version 2>&1 | head -n1)"
SRC_HASH="$({ echo "${JAVA_VER}"; find "${SRC_DIR}" -name '*.java' | sort | xargs cat; } | sha256sum | cut -c1-16)"
CACHE_DIR="${TMPDIR:-/tmp}/module-dag-classes-${SRC_HASH}"

if [[ ! -f "${CACHE_DIR}/.ready" ]]; then
  TMP_DIR="${CACHE_DIR}.tmp.$$"
  rm -rf "${TMP_DIR}"
  mkdir -p "${TMP_DIR}"
  # shellcheck disable=SC2046
  javac -proc:none -cp "${MAVEN_LIB}/*" -d "${TMP_DIR}" $(find "${SRC_DIR}" -name '*.java' | sort)
  touch "${TMP_DIR}/.ready"
  mv -T "${TMP_DIR}" "${CACHE_DIR}" 2>/dev/null || rm -rf "${TMP_DIR}"
fi

exec java -cp "${CACHE_DIR}:${MAVEN_LIB}/*" com.google.cloud.tools.moduledag.ModuleDagCli "$@"

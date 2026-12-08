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
# Builds module-dag once into a content-hashed /tmp cache via Maven and runs
# ModuleDagCli directly on subsequent invocations without re-invoking Maven.

set -euo pipefail

TOOL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${TOOL_DIR}/src/main/java"

JAVA_VER="$(java -version 2>&1 | head -n1)"
SRC_HASH="$({
  echo "${JAVA_VER}"
  cat "${TOOL_DIR}/pom.xml"
  find "${SRC_DIR}" -name '*.java' | sort | xargs cat
} | sha256sum | cut -c1-16)"
CACHE_DIR="${TMPDIR:-/tmp}/module-dag-${SRC_HASH}"

if [[ ! -f "${CACHE_DIR}/.ready" ]]; then
  TMP_DIR="${CACHE_DIR}.tmp.$$"
  rm -rf "${TMP_DIR}"
  mkdir -p "${TMP_DIR}"
  mvn -q -B -ntp \
    -f "${TOOL_DIR}/pom.xml" \
    -Dbuild.dir="${TMP_DIR}" \
    compile dependency:build-classpath \
    -Dmdep.outputFile="${TMP_DIR}/deps.cp"
  touch "${TMP_DIR}/.ready"
  mv -T "${TMP_DIR}" "${CACHE_DIR}" 2>/dev/null || rm -rf "${TMP_DIR}"
fi

DEPS_CP="$(cat "${CACHE_DIR}/deps.cp")"
exec java -cp "${CACHE_DIR}/classes:${DEPS_CP}" com.google.cloud.tools.moduledag.ModuleDagCli "$@"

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
# Builds module-dag once into a content-hashed per-user cache via Maven and
# runs ModuleDagCli directly on subsequent invocations without re-invoking Maven.

set -euo pipefail

TOOL_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${TOOL_DIR}/src/main/java"
JAVA_BIN="${JAVA_HOME:+${JAVA_HOME}/bin/}java"

hash_stdin() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum | cut -c1-16
  elif command -v shasum >/dev/null 2>&1; then
    shasum -a 256 | cut -c1-16
  else
    echo "Neither sha256sum nor shasum found in PATH" >&2
    exit 1
  fi
}

if ! JAVA_VER="$("${JAVA_BIN}" -version 2>&1)"; then
  printf '%s\n' "${JAVA_VER}" >&2
  exit 1
fi

SRC_HASH="$({
  printf '%s\0%s\0%s\0%s\0' "${JAVA_VER}" "${HOME:-}" "${MAVEN_OPTS:-}" "${MAVEN_ARGS:-}"
  cat "${TOOL_DIR}/run.sh"
  printf '\0'
  cat "${TOOL_DIR}/pom.xml"
  if [[ -r "${HOME:-}/.m2/settings.xml" ]]; then
    printf '\0'
    cat "${HOME}/.m2/settings.xml"
  fi
  (
    cd "${SRC_DIR}"
    LC_ALL=C find . -type f -name '*.java' | LC_ALL=C sort | while IFS= read -r rel_file; do
      printf '\0%s\0' "${rel_file}"
      cat "${rel_file}"
    done
  )
} | hash_stdin)"

TMP_ROOT="${TMPDIR:-/tmp}"
CACHE_BASE="${TMP_ROOT%/}/module-dag-$(id -u)"
if [[ -e "${CACHE_BASE}" || -L "${CACHE_BASE}" ]]; then
  if [[ -L "${CACHE_BASE}" || ! -d "${CACHE_BASE}" || ! -O "${CACHE_BASE}" ]]; then
    echo "Refusing to use unsafe cache directory: ${CACHE_BASE}" >&2
    exit 1
  fi
else
  mkdir -p "${CACHE_BASE}"
  chmod 700 "${CACHE_BASE}"
fi
CACHE_DIR="${CACHE_BASE}/${SRC_HASH}"

cache_is_valid() {
  [[ -f "${CACHE_DIR}/.ready" && -f "${CACHE_DIR}/deps.cp" && -d "${CACHE_DIR}/classes" ]] || return 1
  local deps_cp
  deps_cp="$(cat "${CACHE_DIR}/deps.cp" 2>/dev/null)" || return 1
  [[ -n "${deps_cp}" ]] || return 1
  local jar_paths=()
  IFS=':' read -r -a jar_paths <<< "${deps_cp}"
  local jar_path
  for jar_path in "${jar_paths[@]}"; do
    [[ -f "${jar_path}" ]] || return 1
  done
  return 0
}

if ! cache_is_valid; then
  TMP_DIR="$(mktemp -d "${CACHE_BASE}/build.${SRC_HASH}.XXXXXX")"
  LOCK_DIR="${CACHE_BASE}/lock.${SRC_HASH}"
  HELD_LOCK=0
  cleanup() {
    rm -rf "${TMP_DIR}"
    if [[ "${HELD_LOCK}" -eq 1 ]]; then
      rm -rf "${LOCK_DIR}" 2>/dev/null || true
    fi
  }
  trap cleanup EXIT
  trap 'exit 130' INT
  trap 'exit 143' TERM

  mvn -q -B -ntp \
    -f "${TOOL_DIR}/pom.xml" \
    -Dbuild.dir="${TMP_DIR}" \
    compile dependency:build-classpath \
    -DincludeScope=runtime \
    -Dmdep.outputFile="${TMP_DIR}/deps.cp" >&2
  touch "${TMP_DIR}/.ready"

  # Serialize atomic publish across concurrent invocations (portable to Linux and macOS),
  # with bounded wait and automatic recovery if a previous holder was SIGKILLed.
  ATTEMPTS=0
  MISSING_PID_ATTEMPTS=0
  while ! mkdir "${LOCK_DIR}" 2>/dev/null; do
    if [[ -f "${LOCK_DIR}/pid" ]]; then
      MISSING_PID_ATTEMPTS=0
      LOCK_PID="$(cat "${LOCK_DIR}/pid" 2>/dev/null || true)"
      if [[ "${LOCK_PID}" =~ ^[0-9]+$ ]] && ! kill -0 "${LOCK_PID}" 2>/dev/null; then
        rm -rf "${LOCK_DIR}" 2>/dev/null || true
      fi
    else
      MISSING_PID_ATTEMPTS=$((MISSING_PID_ATTEMPTS + 1))
      if [[ "${MISSING_PID_ATTEMPTS}" -ge 20 ]]; then
        rm -rf "${LOCK_DIR}" 2>/dev/null || true
        MISSING_PID_ATTEMPTS=0
      fi
    fi
    ATTEMPTS=$((ATTEMPTS + 1))
    if [[ "${ATTEMPTS}" -ge 100 ]]; then
      echo "Timed out waiting for module-dag cache lock: ${LOCK_DIR}" >&2
      exit 1
    fi
    sleep 0.05
  done
  HELD_LOCK=1
  printf '%s\n' "$$" > "${LOCK_DIR}/pid"
  if ! cache_is_valid; then
    rm -rf "${CACHE_DIR}"
    mv "${TMP_DIR}" "${CACHE_DIR}"
  fi
  rm -rf "${LOCK_DIR}" 2>/dev/null || true
  HELD_LOCK=0
  rm -rf "${TMP_DIR}"
  trap - EXIT INT TERM
fi

DEPS_CP="$(cat "${CACHE_DIR}/deps.cp")"
exec "${JAVA_BIN}" -cp "${CACHE_DIR}/classes:${DEPS_CP}" com.google.cloud.tools.moduledag.ModuleDagCli "$@"

#!/bin/bash

# This script sets the "current-version" written in versions.txt applied to all
# pom.xml files in this monorepo, and to the other files Release Please updates
# (Java files with version blocks and the extra-files in release-please-config.json).
# This script plays supplemental role just in case Release Please pull request
# fails to update all files.

# Usage:
# # Run this script at the root of the monorepo
# bash generation/apply_current_versions.sh

set -e

versions_file=$1
column_name=$2
if [[ -z "$versions_file" || -z "$column_name" ]]; then
  echo "Replaces the versions annotated with the x-version-update tag in"
  echo "all pom.xml files in the current working directory and its subdirectories"
  echo "with the versions specified in the versions.txt file (current or released)."
  echo
  echo "Usage: $0 path/to/versions.txt (released|current)"
  exit 1
fi
if [[ "$column_name" == "released" ]]; then 
  column_index=2
elif [[ "$column_name" == "current" ]]; then
  column_index=3
elif [[ "$column_name" != "current" ]]; then
  echo "Error: column_name must be either 'released' or 'current'"
  exit 1
fi


SED_SCRIPT_FILE=$(mktemp) || exit 1
trap 'rm -f "$SED_SCRIPT_FILE"' EXIT

# Same rules as Release Please's JavaUpdate updater. Files mark versions in one of two ways:
#   Inline marker, on the same line as the version. The first version on that line is replaced.
#     <version>1.2.3</version><!-- {x-version-update:google-cloud-foo:current} -->
#   Block markers, on the lines around the version. The first version on each line in between is
#   replaced. Used where a trailing comment does not fit, such as generated Version.java files.
#     // {x-version-update-start:google-cloud-foo:current}
#     static final String VERSION = "1.2.3";
#     // {x-version-update-end}
# In both, google-cloud-foo is the artifact name in versions.txt and current means its current version.
VERSION_REGEX='[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9_]+(\.[0-9]+)?)?(-SNAPSHOT)?'

# The second column is 
for KV in $(cut -f1,"${column_index}" -d: $versions_file |grep -v "#"); do
  K=${KV%:*}; V=${KV#*:}
  echo Key:$K, Value:$V;
  echo "/x-version-update:$K:current/s/$VERSION_REGEX/$V/" >> "$SED_SCRIPT_FILE"
  echo "/x-version-update-start:$K:current/,/x-version-update-end/s/$VERSION_REGEX/$V/" >> "$SED_SCRIPT_FILE"
done

echo "Running sed command. It may take few minutes."
find . -maxdepth 3 -name pom.xml |sort --dictionary-order |xargs sed -E -i.bak -f "$SED_SCRIPT_FILE"
find . -maxdepth 3 -name pom.xml.bak |xargs rm
# Skip when no Java files match instead of using `xargs -r`, which macOS/BSD xargs does not support.
java_files=$(grep -rl --include='*.java' 'x-version-update-start' . | sort --dictionary-order)
if [ -n "$java_files" ]; then
  echo "$java_files" | xargs sed -E -i.bak -f "$SED_SCRIPT_FILE"
  find . -name '*.java.bak' -exec rm -f {} +
fi

# Update the same extra-files Release Please updates. pom.xml and Java files are handled above.
# extra-files paths are relative to the repo root. Only files under the current directory are
# updated, so running this from a library folder stays scoped to that library.
repo_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd -P)
current_dir=$(pwd -P)
extra_files=$(sed -n '/"extra-files"/,/]/p' "$repo_root/release-please-config.json" | grep -o '"[^"]*"' \
  | tr -d '"' | grep -v -e '^extra-files$' -e '\.java$' -e 'pom\.xml$' || true)
for extra_file in $extra_files; do
  extra_file="$repo_root/$extra_file"
  case "$extra_file" in
    "$current_dir"/*) ;;
    *) continue ;;
  esac
  if [ -f "$extra_file" ]; then
    sed -E -i.bak -f "$SED_SCRIPT_FILE" "$extra_file"
    rm -f "$extra_file.bak"
  fi
done


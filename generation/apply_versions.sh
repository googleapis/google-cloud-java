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
# Register cleanup right away so this file is removed even if the next mktemp fails.
trap 'rm -f "$SED_SCRIPT_FILE"' EXIT
JAVA_SED_SCRIPT_FILE=$(mktemp) || exit 1
trap 'rm -f "$SED_SCRIPT_FILE" "$JAVA_SED_SCRIPT_FILE"' EXIT
EXTRA_SED_SCRIPT_FILE=$(mktemp) || exit 1
trap 'rm -f "$SED_SCRIPT_FILE" "$JAVA_SED_SCRIPT_FILE" "$EXTRA_SED_SCRIPT_FILE"' EXIT

# The second column is 
for KV in $(cut -f1,"${column_index}" -d: $versions_file |grep -v "#"); do
  K=${KV%:*}; V=${KV#*:}
  echo Key:$K, Value:$V;
  echo "/x-version-update:$K:current/{s|<version>.*<\/version>|<version>$V<\/version>|;}" >> "$SED_SCRIPT_FILE"
  # Generated Version.java files mark the version line with a start/end block.
  echo "/x-version-update-start:$K:current/,/x-version-update-end/{s|\"[^\"]*\"|\"$V\"|;}" >> "$JAVA_SED_SCRIPT_FILE"
  # Other files have an inline marker. Replace the first version on that line, like Release Please does.
  echo "/x-version-update:$K:current/{s/[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9_]+(\.[0-9]+)?)?(-SNAPSHOT)?/$V/;}" >> "$EXTRA_SED_SCRIPT_FILE"
done

echo "Running sed command. It may take few minutes."
find . -maxdepth 3 -name pom.xml |sort --dictionary-order |xargs sed -i.bak -f "$SED_SCRIPT_FILE"
find . -maxdepth 3 -name pom.xml.bak |xargs rm
# Skip when no Java files match instead of using `xargs -r`, which macOS/BSD xargs does not support.
java_files=$(grep -rl --include='*.java' 'x-version-update-start' . | sort --dictionary-order)
if [ -n "$java_files" ]; then
  echo "$java_files" | xargs sed -i.bak -f "$JAVA_SED_SCRIPT_FILE"
  find . -name '*.java.bak' -exec rm -f {} +
fi

# Update the same extra-files Release Please updates. pom.xml and Java files are handled above.
extra_files=$(sed -n '/"extra-files"/,/]/p' release-please-config.json | grep -o '"[^"]*"' | tr -d '"' \
  | grep -v -e '^extra-files$' -e '\.java$' -e 'pom\.xml$' || true)
for extra_file in $extra_files; do
  if [ -f "$extra_file" ]; then
    sed -E -i.bak -f "$EXTRA_SED_SCRIPT_FILE" "$extra_file"
    rm -f "$extra_file.bak"
  fi
done


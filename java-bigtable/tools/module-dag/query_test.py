#!/usr/bin/env python3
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
"""Unit tests for query.py."""

import contextlib
import io
import json
from pathlib import Path
import tempfile
import unittest

import query


SAMPLE_DAG = {
    "version": 1,
    "modules": {
        "": {
            "coordinate": "com.example:root",
            "packaging": "pom",
            "children": [
                "core-lib",
                "pubsub-bom",
                "shared-bom",
                "shared-parent",
                "svc-a",
                "svc-b",
            ],
        },
        "core-lib": {
            "coordinate": "com.example:core-lib",
            "packaging": "jar",
            "dependencies": ["shared-parent"],
        },
        "pubsub-bom": {
            "coordinate": "com.example:pubsub-bom",
            "packaging": "pom",
        },
        "shared-bom": {
            "coordinate": "com.example:shared-bom",
            "packaging": "pom",
        },
        "shared-parent": {
            "coordinate": "com.example:shared-parent",
            "packaging": "pom",
            "dependencies": ["shared-bom"],
        },
        "svc-a": {
            "coordinate": "com.example:svc-a-parent",
            "packaging": "pom",
            "children": ["svc-a/client"],
            "dependencies": ["shared-parent"],
        },
        "svc-a/client": {
            "coordinate": "com.example:svc-a-client",
            "packaging": "jar",
            "dependencies": ["core-lib", "svc-a"],
        },
        "svc-b": {
            "coordinate": "com.example:svc-b-parent",
            "packaging": "pom",
            "children": ["svc-b/client"],
            "dependencies": ["shared-parent"],
        },
        "svc-b/client": {
            "coordinate": "com.example:svc-b-client",
            "packaging": "jar",
            "dependencies": ["svc-a/client", "svc-b"],
        },
    },
}


class QueryTest(unittest.TestCase):

  def setUp(self):
    self._tmpdir = tempfile.TemporaryDirectory()
    self.tmp_path = Path(self._tmpdir.name)
    self.dag_file = self.tmp_path / "module-dag.json"
    self.dag_file.write_text(json.dumps(SAMPLE_DAG, indent=2) + "\n", encoding="utf-8")

  def tearDown(self):
    self._tmpdir.cleanup()

  def _run(self, *argv: str):
    stdout = io.StringIO()
    stderr = io.StringIO()
    with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
      code = query.main(list(argv))
    return code, stdout.getvalue(), stderr.getvalue()

  def test_normalize_module_dir(self):
    self.assertEqual(query.normalize_module_dir("./java-bigtable/"), "java-bigtable")
    self.assertEqual(query.normalize_module_dir("a\\b//c"), "a/b/c")
    self.assertEqual(query.normalize_module_dir("..foo"), "..foo")
    self.assertEqual(query.normalize_module_dir("."), "")
    self.assertEqual(query.normalize_module_dir(""), "")
    for bad in ("/absolute/path", "../outside", "a/../../outside"):
      with self.assertRaises(ValueError):
        query.normalize_module_dir(bad)

  def test_dependencies_queries(self):
    code, out, err = self._run("--dag-file", str(self.dag_file), "dependencies", "--comma", "svc-a")
    self.assertEqual(code, 0)
    self.assertEqual(err, "")
    self.assertEqual(out.strip(), "core-lib,shared-bom,shared-parent")

    code, out, err = self._run(
        "--dag-file",
        str(self.dag_file),
        "dependencies",
        "--include-self",
        "svc-a",
    )
    self.assertEqual(code, 0)
    self.assertEqual(
        out.splitlines(),
        ["core-lib", "shared-bom", "shared-parent", "svc-a", "svc-a/client"],
    )

    code, out, _ = self._run(
        "dependencies",
        "--dag-file",
        str(self.dag_file),
        "--include-self",
        "--top-level",
        "--comma",
        "svc-a,pubsub-bom",
    )
    self.assertEqual(code, 0)
    self.assertEqual(out.strip(), "core-lib,pubsub-bom,shared-bom,shared-parent,svc-a")

    code, out, _ = self._run(
        "--dag-file", str(self.dag_file), "dependencies", "--comma", "pubsub-bom"
    )
    self.assertEqual(code, 0)
    self.assertEqual(out, "")

  def test_dependents_queries(self):
    code, out, err = self._run("--dag-file", str(self.dag_file), "dependents", "svc-a")
    self.assertEqual(code, 0)
    self.assertEqual(err, "")
    self.assertEqual(out.splitlines(), ["svc-b/client"])

    code, out, _ = self._run(
        "--dag-file", str(self.dag_file), "dependents", "--top-level", "svc-a"
    )
    self.assertEqual(code, 0)
    self.assertEqual(out.splitlines(), ["svc-b"])

    code, out, _ = self._run(
        "--dag-file", str(self.dag_file), "dependents", "--include-self", "--top-level", "core-lib"
    )
    self.assertEqual(code, 0)
    self.assertEqual(out.splitlines(), ["core-lib", "svc-a", "svc-b"])

  def test_error_handling(self):
    code, _, err = self._run("--dag-file", str(self.tmp_path / "missing.json"), "dependencies", "svc-a")
    self.assertEqual(code, 1)
    self.assertIn("DAG file not found", err)

    code, _, err = self._run("--dag-file", str(self.dag_file), "dependencies", "does-not-exist")
    self.assertEqual(code, 2)
    self.assertIn("Unknown module", err)

    code, _, err = self._run("--dag-file", str(self.dag_file), "dependencies", ",,")
    self.assertEqual(code, 2)
    self.assertIn("At least one target", err)

    corrupt = self.tmp_path / "corrupt.json"
    corrupt.write_text("{corrupt", encoding="utf-8")
    code, _, err = self._run("--dag-file", str(corrupt), "dependencies", "svc-a")
    self.assertEqual(code, 1)
    self.assertIn("Invalid DAG file", err)

    bad_version = self.tmp_path / "v99.json"
    bad_version.write_text('{"version": 99, "modules": {}}', encoding="utf-8")
    code, _, err = self._run("--dag-file", str(bad_version), "dependencies", "svc-a")
    self.assertEqual(code, 1)
    self.assertIn("unsupported version", err)


if __name__ == "__main__":
  unittest.main()

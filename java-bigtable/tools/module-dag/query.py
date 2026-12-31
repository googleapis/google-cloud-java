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
"""Stdlib-only query helper for precomputed module-dag.json files."""

import argparse
from collections import deque
import json
from pathlib import Path
import posixpath
import sys
from typing import Callable, Dict, Iterable, List, Optional, Sequence, Set

FORMAT_VERSION = 1


class DagError(Exception):
  """Raised when module-dag.json is missing, malformed, or unsupported."""


def normalize_module_dir(raw_path: str) -> str:
  """Normalizes a repo-relative module directory path to forward-slash form."""
  cleaned = raw_path.strip().replace("\\", "/")
  if not cleaned or cleaned == ".":
    return ""
  if cleaned.startswith("/") or (len(cleaned) >= 2 and cleaned[1] == ":"):
    raise ValueError(f"Module directory must be relative to repo root: {raw_path}")
  normalized = posixpath.normpath(cleaned)
  if normalized == ".":
    return ""
  if normalized == ".." or normalized.startswith("../"):
    raise ValueError(f"Module directory must not escape repo root: {raw_path}")
  return normalized


def _display_path(module_dir: str) -> str:
  return "<root>" if not module_dir else module_dir


def _normalize_path_list(module_key: str, field_name: str, raw_value: object) -> List[str]:
  if raw_value is None:
    return []
  if not isinstance(raw_value, list) or not all(isinstance(item, str) for item in raw_value):
    raise DagError(f"Module '{module_key}' has invalid '{field_name}' field")
  try:
    return [normalize_module_dir(item) for item in raw_value]
  except ValueError as exc:
    raise DagError(f"Module '{module_key}' has invalid path in '{field_name}': {exc}") from exc


def load_dag(dag_file: Path) -> Dict[str, Dict[str, List[str]]]:
  """Loads and validates module-dag.json into {dir: {children, dependencies}}."""
  try:
    raw_text = dag_file.read_text(encoding="utf-8")
  except FileNotFoundError as exc:
    raise DagError(f"DAG file not found: {dag_file}") from exc
  except OSError as exc:
    raise DagError(f"Unable to read DAG file {dag_file}: {exc}") from exc

  try:
    data = json.loads(raw_text)
  except json.JSONDecodeError as exc:
    raise DagError(f"Invalid DAG file {dag_file}: {exc}") from exc

  if not isinstance(data, dict):
    raise DagError(f"Invalid DAG file {dag_file}: top-level JSON must be an object")
  version = data.get("version")
  if version != FORMAT_VERSION:
    raise DagError(f"Invalid DAG file {dag_file}: unsupported version {version!r}")
  raw_modules = data.get("modules")
  if not isinstance(raw_modules, dict):
    raise DagError(f"Invalid DAG file {dag_file}: missing 'modules' object")

  modules: Dict[str, Dict[str, List[str]]] = {}
  for raw_key, node in raw_modules.items():
    if not isinstance(raw_key, str) or not isinstance(node, dict):
      raise DagError(f"Invalid DAG file {dag_file}: malformed module entry {raw_key!r}")
    try:
      module_dir = normalize_module_dir(raw_key)
    except ValueError as exc:
      raise DagError(f"Invalid DAG file {dag_file}: {exc}") from exc
    if module_dir in modules:
      raise DagError(
          f"Invalid DAG file {dag_file}: duplicate normalized module key '{_display_path(module_dir)}'"
      )
    modules[module_dir] = {
        "children": _normalize_path_list(raw_key, "children", node.get("children")),
        "dependencies": _normalize_path_list(raw_key, "dependencies", node.get("dependencies")),
    }
  return modules


def _bfs(seeds: Iterable[str], neighbors_fn: Callable[[str], Iterable[str]]) -> Set[str]:
  visited: Set[str] = set()
  queue: deque = deque(seeds)
  while queue:
    current = queue.popleft()
    if current in visited:
      continue
    visited.add(current)
    for neighbor in neighbors_fn(current):
      if neighbor not in visited:
        queue.append(neighbor)
  return visited


def expand_targets(modules: Dict[str, Dict[str, List[str]]], targets: Sequence[str]) -> Set[str]:
  """Validates targets and expands each recursively through its declared children."""
  normalized_targets: List[str] = []
  for raw_target in targets:
    target = normalize_module_dir(raw_target)
    if target not in modules:
      raise ValueError(f"Unknown module in DAG: '{_display_path(target)}'")
    normalized_targets.append(target)
  return _bfs(normalized_targets, lambda d: modules.get(d, {}).get("children", ()))


def query_dependencies(
    modules: Dict[str, Dict[str, List[str]]],
    targets: Sequence[str],
    include_self: bool = False,
) -> List[str]:
  """Returns all modules transitively required to build targets."""
  seeds = expand_targets(modules, targets)
  visited = _bfs(seeds, lambda d: modules.get(d, {}).get("dependencies", ()))
  if not include_self:
    visited -= seeds
  return sorted(d for d in visited if d)


def query_dependents(
    modules: Dict[str, Dict[str, List[str]]],
    targets: Sequence[str],
    include_self: bool = False,
) -> List[str]:
  """Returns all modules that transitively depend on any module under targets."""
  reverse_graph: Dict[str, Set[str]] = {}
  for module_dir, node in modules.items():
    for dep in node["dependencies"]:
      reverse_graph.setdefault(dep, set()).add(module_dir)

  seeds = expand_targets(modules, targets)
  visited = _bfs(seeds, lambda d: reverse_graph.get(d, ()))
  if not include_self:
    visited -= seeds
  return sorted(d for d in visited if d)


def to_top_level_dirs(module_dirs: Iterable[str]) -> List[str]:
  """Collapses module paths to their unique non-empty top-level directories, sorted."""
  return sorted({d.split("/", 1)[0] for d in module_dirs if d})


def _parse_targets(raw_args: Sequence[str]) -> List[str]:
  targets: List[str] = []
  for arg in raw_args:
    for part in arg.split(","):
      trimmed = part.strip()
      if trimmed:
        targets.append(trimmed)
  return targets


def _build_parser() -> argparse.ArgumentParser:
  parser = argparse.ArgumentParser(
      prog="query.py",
      description="Query a precomputed module-dag.json file without starting a JVM.",
  )
  parser.add_argument(
      "--dag-file",
      default="module-dag.json",
      help="Path to module-dag.json (default: module-dag.json)",
  )
  subparsers = parser.add_subparsers(dest="command", required=True)

  for name, help_text in (
      ("dependencies", "List modules transitively required to build the given targets"),
      ("dependents", "List modules that transitively depend on the given targets"),
  ):
    sub = subparsers.add_parser(name, help=help_text)
    sub.add_argument("--dag-file", default=argparse.SUPPRESS, help=argparse.SUPPRESS)
    sub.add_argument(
        "--include-self",
        action="store_true",
        help="Include the target modules and their submodules in the output",
    )
    sub.add_argument(
        "--top-level",
        action="store_true",
        help="Collapse output paths to unique top-level directories",
    )
    sub.add_argument(
        "--comma",
        action="store_true",
        help="Print a single comma-separated line (for `mvn --projects`)",
    )
    sub.add_argument(
        "targets",
        nargs="+",
        help="Target module directory paths (space- or comma-separated)",
    )
  return parser


def main(argv: Optional[Sequence[str]] = None) -> int:
  parser = _build_parser()
  args = parser.parse_args(argv)

  targets = _parse_targets(args.targets)
  if not targets:
    print("Error: At least one target module is required", file=sys.stderr)
    return 2

  try:
    modules = load_dag(Path(args.dag_file))
    if args.command == "dependencies":
      result = query_dependencies(modules, targets, include_self=args.include_self)
    else:
      result = query_dependents(modules, targets, include_self=args.include_self)
  except ValueError as exc:
    print(f"Error: {exc}", file=sys.stderr)
    return 2
  except DagError as exc:
    print(f"Error: {exc}", file=sys.stderr)
    return 1

  if args.top_level:
    result = to_top_level_dirs(result)

  if result:
    if args.comma:
      print(",".join(result))
    else:
      for path in result:
        print(path)
  return 0


if __name__ == "__main__":
  sys.exit(main())

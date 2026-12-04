# Agents Guide for java-bigquery-jdbc

Applies to everything under `java-bigquery-jdbc/`, on top of the repo-wide
[AGENTS.md](../AGENTS.md).

Read [DEVELOPMENT.md](DEVELOPMENT.md) before you change code. It has the
architecture, the build and test commands, the logging conventions and the
pre-PR checklist. The guardrails below are the short form of its section 2;
DEVELOPMENT.md is the full text.

## Guardrails

1. **Visibility**: default to `private` or package-private. Make something
   `public` only when a JDBC interface requires it.
2. **Imports**: explicit imports only. No wildcard imports and no inline fully
   qualified names.
3. **Logging**: use `BigQueryJdbcCustomLogger`, not `java.util.logging.Logger`,
   and `BigQueryJdbcResultSetLogger` in result sets, arrays, structs and the
   classes that work for them. Pass a format and its arguments
   (`LOG.fine("x=%s", x)`) or a supplier. Don't build the message before the
   call.
4. **Exceptions**: throw types from `com.google.cloud.bigquery.exception`, and
   translate library exceptions into them before they leave a JDBC method.
5. **Tests**: don't mock final JDK types (`BigDecimal`, `LocalDate`, `Instant`,
   `UUID`) with Mockito. Construct real instances.

Apply the next ten to the code you add or change, while you write it and not
only when a reviewer asks for them.

6. **Early return**: return, `continue` or throw as soon as a case is settled,
   instead of nesting `if`/`else`. Braces on every `if`, `else` and loop, even
   for one statement.
7. **Real failures only**: add a null check, a `try`/`catch` or a validation
   only for a failure that can happen and that the callee doesn't already
   reject. This doesn't relax the SQL `NULL` handling that JDBC requires.
8. **No sentinel values**: a value that can be absent inside the driver gets a
   nullable type, not a magic constant. A JDBC method still returns what its
   specification defines.
9. **Final fields**: initialize fields in the constructor and keep them
   `final`. No lazy initialization and no mutable field without a measured
   reason. State that JDBC defines as changeable is exempt.
10. **Results, not side effects**: a method returns its result or throws. It
    doesn't update state it doesn't own, and it doesn't hand out an internal
    mutable collection.
11. **Reuse before you write**: search this module, the JDK and the libraries
    already on the classpath before you add a helper. Extract logic you would
    otherwise write twice.
12. **Root cause**: don't work around an existing signature. Audit the callers,
    change the abstraction, and remove the overload or factory you replace.
    Putting logic where it belongs doesn't mean putting all of it in one method.
13. **Concurrency and resources**: an executor instead of a raw thread,
    background tasks cancelled in `finally`, try-with-resources for every
    `AutoCloseable` that a method opens and doesn't hand on.
14. **Reflection**: only when nothing else works, and say why in the PR.
15. **Why before how**: before you add a behaviour, or copy one from existing
    code, ask why the driver needs it. If you can't say, ask the user instead
    of implementing it.

The last three are about the change as a whole. Settle them before you write
code, and again whenever a review comment asks for more.

16. **Right place**: ask what the bug or request needs, and whether the driver
    is where to solve it. A cause in a library the driver uses, or in the
    BigQuery service, is better fixed there, where the fix helps every client.
    Tell the user and propose an issue there instead of working around it here.
17. **One change per PR**: one functionality, one logical change. Aim for about
    300 changed lines of main code, not counting tests and docs. Split what is
    bigger or does two things.
18. **Stay on the problem**: keep your solution, and your answers to review
    comments, to what the problem needs. Push back on a request that isn't
    about this PR, and move what is worth doing into a PR or an issue of its
    own.

## Commands

Run these from `java-bigquery-jdbc/`:

- `make lint` formats the code in place.
- `make unittest` runs all unit tests. `make unittest test=<TestClass>` runs one
  class.
- `make integration-test test=<ITClass>` runs one integration test class. It
  needs `GOOGLE_APPLICATION_CREDENTIALS`.

## Skills

| Skill | Use it when |
| --- | --- |
| `bigquery-jdbc-testing` | Adding, reviewing or refactoring tests under `src/test`. |
| `bigquery-jdbc-prepare-pr` | About to open, update or finish a PR that touches this module. |
| `bigquery-jdbc-review-pr` | Reviewing a PR, a branch or a diff that touches this module. |

Shared skills live in `.agents/skills/<name>/SKILL.md`. To add one, create that
directory with a `SKILL.md` whose front matter has a `name` (the directory name,
prefixed `bigquery-jdbc-`) and a `description` (what the skill does and when to
use it), then add a row to the table above. Scripts and reference files that a
skill needs go in `scripts/` and `references/` next to its `SKILL.md`.

- `.claude/skills` is a symlink to `.agents/skills`, so Claude Code finds the
  same skills. On a Windows checkout without symlink support it is a plain text
  file and Claude Code will not see them.
- Only the skills are tracked. `.gitignore` ignores everything else under
  `.agents/` and `.claude/`, so personal rules and local settings stay local.

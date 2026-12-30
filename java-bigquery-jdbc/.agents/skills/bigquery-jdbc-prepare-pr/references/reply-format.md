Review the diff below with the method above, and check the PR description
against the diff: it must say what changed, why, and how it was tested.

From round 2 on, the ledger below shows what the author did with the earlier
findings:

- If the ledger lists something that an earlier reviewer did not check, check
  that first.
- For each finding marked FIXED, check the fix in the code. Don't repeat the
  finding unless the fix is wrong or incomplete.
- For each finding marked PUSHBACK, say whether you ACCEPT the author's reason
  (the finding is then closed) or MAINTAIN it, with a new argument.
- Findings marked WONTFIX are closed nits. Don't repeat them.
- Concentrate on what the ledger says changed since the previous round. Raise a
  new finding on code that has not changed since then only if it is blocking or
  major.

Reply in exactly this format, after the READ-CHECK line that the end of this
file asks for. Write `none` under a heading that has no entries.

VERDICT: APPROVE | CHANGES_REQUESTED
FINDINGS:
- id: R<round>-<n>
  severity: blocking | major | minor | nit
  location: <file>:<line> | PR description
  issue: <what is wrong, when it happens and why it matters>
  suggestion: <concrete fix>
QUESTIONS:
- <something only the author or the owners of the driver can settle: why a
  behaviour exists, or which of two designs they want>
NOT_CHECKED:
- <a changed file, a claim or a kind of check that you did not get to, for
  example because the tool calls ran out>
PUSHBACK_RESPONSES:
- id: <earlier finding id>
  decision: ACCEPT | MAINTAIN
  reason: <why>

APPROVE only if no blocking or major finding is open.

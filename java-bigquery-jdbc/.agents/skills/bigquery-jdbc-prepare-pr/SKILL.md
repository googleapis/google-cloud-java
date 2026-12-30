---
name: bigquery-jdbc-prepare-pr
description: Prepare a pull request for the BigQuery JDBC driver (java-bigquery-jdbc) and get it independently reviewed. Before a PR is created, pushed, or marked ready for review, the author reviews its own diff against the pre-PR checklist, and fresh reviewer agents that have not seen the author's work check the diff and the PR description, one on the author's own model every round and one on a different model on the first diff. The author fixes or argues against each finding, and the loop repeats until both the author and the reviewer are satisfied. Changes without Java code or scripts get a single review round, and small fixes for comments on an already approved PR get none. Use this skill whenever you are about to open, update, or finish a PR that touches java-bigquery-jdbc.
---

# Preparing a PR with independent review

When you (the **author agent**) finish a change, you aren't done when your own
tests pass. Review your own diff, then get it reviewed by agents that have not
seen your work, and repeat until you and the reviewer agree the PR is ready.

- This skill never pushes or opens a PR by itself, and it doesn't commit, merge
  or rebase unless the user has said that you may.
- If a commit fails because your shell can't sign it, don't bypass the signing.
  Stage the change and give the user a Conventional Commits message.
- If this procedure started you as a reviewer, it is not for you. Follow
  `bigquery-jdbc-review-pr` and start no reviewers of your own.

```mermaid
flowchart TD
    A["1. Sync with main, finish the change, review it yourself, run local checks"] --> B["2. Write the PR description, build the review bundle"]
    B --> C["3. Start fresh reviewers, check their replies"]
    C -->|"the check that a cross-model reviewer changed nothing failed"| S["Discard the review, stop and tell the user"]
    C --> D["4. Answer every finding: FIXED, PUSHBACK or WONTFIX"]
    D --> E["5. Re-run local checks, update description and ledger"]
    E --> F{"Has the loop ended successfully, by step 6?"}
    F -->|"yes"| H["6. Report to the user. Commit, push or open the PR only if asked"]
    F -->|"no"| L{"5 rounds done, or a pushback maintained twice?"}
    L -->|"yes"| U["6. Report the unresolved items to the user"]
    L -->|"no"| G["Rebuild the bundle"]
    G --> C
```

The diagram leaves out two things: a reply that fails one of the other checks
and is replaced by a new reviewer (step 3), and the second run of the
cross-model reviewer (step 6).

## How much review the change needs

| The change | Review |
| --- | --- |
| Edits any `.java` file under `src/` or any script, beyond comments or formatting | **Full loop**: steps 1 to 6. |
| Anything else: docs, Markdown, skill text, build or CI config, dependency bumps, comment-only or formatting-only edits | **Single round**: steps 1 to 6 with one review round. Go one more round only if the reviewer raised a `blocking` finding, to confirm the fix, or left a part of the change unchecked. |
| Answers a comment on an open PR whose code already went through this loop and ended with `APPROVE` | See [Changes for PR comments](#changes-for-pr-comments-after-the-loop-has-ended). |

If you aren't sure which row applies, use the full loop. In a single-round
change, run only the local checks the change can affect.

## 1. Sync with main, finish the change, review it yourself, run local checks

Before you ask anyone to review, the branch must be current, you must have
reviewed the diff yourself, and the change must build and pass its tests:

- **Sync**: `git fetch origin main`, then see how far behind the branch is:
  `git rev-list --count HEAD..origin/main`. (`origin` here means the remote for
  `googleapis/google-cloud-java`.)
  - If the fetch fails, for example because your shell can't use the SSH key,
    continue with the local `origin/main` and say in the report that it may be
    stale.
  - If the branch is behind and the user lets you commit, commit your change
    and then bring `origin/main` in. Merge instead of rebasing if the branch is
    already pushed, so nobody has to force-push.
  - If the branch is behind and you may not commit, don't merge. Tell the user
    how many commits it is behind. Then:
    - If the change edits Java code and `origin/main` changed this module since
      the merge base
      (`git diff --stat "$(git merge-base origin/main HEAD)" origin/main -- .`),
      ask the user to merge before the first round. The tests would otherwise
      run against old code.
    - In every other case go on, but check the names you use against
      `origin/main` instead of the working tree
      (`git grep -n <name> origin/main -- .`), and base your edit of any file
      that `origin/main` also changed on its `origin/main` version.
- **Self-review**: go through the checklist in section 5 of
  [DEVELOPMENT.md](../../../DEVELOPMENT.md) against your own diff,
  `git diff "$(git merge-base origin/main HEAD)"`. A reviewer's round is not
  the place to find a nested `if` or a helper that already exists. Start with
  the scope group of that checklist: a PR that does two things, or that solves
  in the driver what belongs in a library, is cheaper to split or to redirect
  before a review than after one.
- **Format**: `make lint` from `java-bigquery-jdbc/`. It rewrites files in place.
- **Unit tests**: the full suite, `make unittest`, before the first round and
  again on the final code. Between rounds the classes you touched are enough:
  `make unittest test=<TestClass>`.
- **Integration tests** compile at least:
  `mvn -q -Denforcer.skip=true -Dclirr.skip=true test-compile`.
- **Scripts**: if you changed a script of this skill, run `bash -n` on it and
  run the subcommands you changed. The scripts have no tests in the repository.
- **Docs, skills and comments**: search for every class, method, constant, make
  target and path that you name. Where a doc has a diagram and prose for the
  same steps, compare them node by node.
- Follow the repo and module `AGENTS.md` and, for test changes, the
  `bigquery-jdbc-testing` skill.

## 2. Write the PR description and build the review bundle

Write the PR description now, not after the review. The reviewer checks it too.
It has:

- **Title** in Conventional Commits form: `fix(bigquery-jdbc): ...`.
- **What** changed and **why** (the bug, the issue link, or the requirement).
- **How it was tested**: the commands you ran, new tests, and anything you
  couldn't run (for example integration tests that need credentials).
- **Risks / follow-ups**, if any. This is also where you list what you moved
  to a follow-up PR or issue, and say why something stays that a reader would
  expect to go, such as an overload you replaced.

**Untracked files are in no diff.** Run `git status --short`. For every `??`
file that belongs to the change, run `git add -N <file>` so the reviewer sees
it.

Save the description to a file and build the bundle. `$SCRATCH` is a directory
**outside the repository**: the agent's scratch or artifact directory, or one
under `/tmp`. Never commit the bundle or the ledger.

```bash
.agents/skills/bigquery-jdbc-prepare-pr/scripts/review.sh bundle \
    --description "$SCRATCH/description.md" --round 1 --out "$SCRATCH"
# From round 2 on, add: --ledger "$SCRATCH/ledger.md"
```

The script prints `prompt_file`, the path of the prompt file (`$PROMPT_FILE`
below), and with it the path of a start prompt, the check word of this round,
the number of tool calls the reviewer is given, and a fingerprint of the
checkout. The prompt file holds, in this order:

1. The reviewer's instructions: the review method of `bigquery-jdbc-review-pr`,
   then the rules for this round and the reply format from
   [references/reply-format.md](references/reply-format.md).
2. The PR description, word for word.
3. The review ledger of the earlier rounds (see step 4).
4. The changed files and the full diff from the merge base to your working
   tree. One diff covers committed, staged and unstaged changes.
5. A last line that asks the reviewer to start its reply with a check word. A
   reply without it comes from a reviewer that didn't reach the end of the
   file. The word doesn't show that the reviewer read everything before it:
   the files it opened show that.

The instructions come first and the diff last, so that a reviewer never judges
the diff before it knows what to look for. If you can't run the script, build
the same file by hand, in the same order.

## 3. Start fresh reviewers

| Reviewer | Model | Rounds | Time |
| --- | --- | --- | --- |
| **Own-model** | The same model as yours | Every round | About 10 minutes for a typical diff, more than 20 for a large one |
| **Cross-model** | A model of another vendor than yours | Round 1 of a full loop. Once more on the final code if any round raised a `blocking` or `major` finding. Never a third time | Stopped after 30 minutes |

A reviewer on your own model that starts without your context is fast, and in a
test here it found 11 of 12 planted defects, so it does the loop. A different
model has different blind spots, and they matter most on the first diff.

- Start a **new** reviewer every round. Don't continue an old reviewer
  conversation, because it is already anchored on its earlier opinions. The
  ledger gives the new reviewer the history it needs.
- In round 1 start both reviewers on the same prompt file, and don't edit the
  working tree until both have ended, so that both review the same code. Use
  the wait to check the first findings against the code and to draft your
  answers.
- While a cross-model reviewer runs, don't edit, stage, commit or switch
  branches in the checkout. The check that it changed nothing can't tell a
  change of yours from one of its own, and fails.
- A single-round change gets the own-model reviewer only.
- If the tool offers no model of another vendor, or none can be started, go on
  with the own-model reviewer and say so in the report. If you can't tell which
  model you are running on, say that too.
- Choose a model and service permitted by your repository or organization
  policy; do not send unpublished or restricted changes to disallowed
  third-party models or external services.

How to start them, depending on your harness:

| Harness | Own-model reviewer | Cross-model reviewer |
| --- | --- | --- |
| Antigravity (IDE / App) | `invoke_subagent` on a type without file-edit and shell tools, such as `research`, with `Model: inherit`. Its prompt is the start prompt that `review.sh bundle` wrote. | `scripts/cross-review.sh run --prompt-file "$PROMPT_FILE"`, which needs the conversation CLI. Without that CLI, `invoke_subagent` with a `Model` of another vendor. If the harness offers none, the own-model reviewer only. |
| Antigravity CLI (`agy`) or terminal-based agents | A read-only subagent in your harness, with the same start prompt. | Antigravity CLI from the shell: `agy --sandbox --model "<model>" -p "Review as instructed on stdin. Do not modify any files." < "$PROMPT_FILE"` (`--sandbox` isolates shell execution; run `agy models` to list available model slugs). If `agy` isn't installed, use a read-only subagent in your harness pinned to a model of another vendor. If the harness offers none, the own-model reviewer only. |

- Pass the prompt on stdin as shown, not as a command-line argument. Linux
  limits a single argument to 128 KiB, and a large diff plus the instructions
  exceeds that.
- Don't pick the cross-model reviewer from memory of which model is good. Model
  names say little, and the list changes. Take it from what the tool offers
  now. The rules for that, and the setup and output of `cross-review.sh`, are
  in [references/cross-model-reviewer.md](references/cross-model-reviewer.md).

### Check every reply before you use it

| Check | How | If it fails |
| --- | --- | --- |
| The reviewer reached the end of the prompt | The reply starts with `READ-CHECK` and the check word of this round. | Discard the reply. Start one new own-model reviewer in its place, and go on without the cross-model one. |
| The reviewer looked at the code | It opened repository files. Count them in the subagent's transcript, whose path `invoke_subagent` returns. `cross-review.sh run` prints the count. | The same. |
| The reviewer got to everything | `NOT_CHECKED` in the reply is `none`. | Copy what it lists to the ledger, so that the next reviewer starts there. If it lists a part of the change, go another round, even after an `APPROVE` and even for a single-round change. |
| A cross-model reviewer changed nothing | It may be a full agent with write tools. `review.sh fingerprint` gives the same hash before and after it ran, and every tool step in its transcript is a file read or a search. `cross-review.sh run` checks both, and exits with status 3 if either fails, if it can't read the transcript, or if it can't stop the reviewer. | Discard the review, stop and tell the user. |

The fingerprint covers `HEAD`, the local branches, the repository's own git
config (also the per-worktree one), its hooks, its exclude, attributes and
sparse-checkout files, the tracked and the untracked files, and the ignored
files in the agent directories (`.agents`, `.claude`). It doesn't see other
ignored files, tags and remote-tracking refs, the rest of `.git`, or anything
outside the repository.

## 4. Answer every finding

Answer **every** finding in the ledger with exactly one of:

- **FIXED**: say what you changed and where (file and lines). The next reviewer
  uses this to find the change.
- **PUSHBACK**: you disagree. You **must** give a concrete reason backed by
  evidence: a code reference, the JDBC spec, an existing convention in the repo,
  a test result, or scope ("out of scope for this PR; tracked in <issue>").
  "I prefer it this way" is not a reason.
- **WONTFIX**: for `nit` findings only, with a short reason. It closes the
  finding.

Rules:

- Take the findings seriously. Push back only when you are confident the
  reviewer is wrong or the request is out of scope. Don't push back to save
  effort.
- Keep the fix on the problem the PR solves. A finding that asks for something
  else, however good the idea, gets PUSHBACK with the scope as its reason and
  the follow-up PR or issue that you propose for it. Don't widen the PR to
  close a finding.
- If the reviewer maintains a pushback, you may answer it once more. If it is
  maintained a second time, fix it, or stop and escalate to the user (see
  step 6). Don't argue a third round.
- You may also add your **own** open concerns to the ledger, things you are
  still unsure about. The loop doesn't end while any of them are open.
- An `APPROVE` can still carry `minor` or `nit` findings. Answer them like any
  others. If an answer changes behaviour (anything beyond renames, comments,
  formatting, or the PR description), that code has not been reviewed: go
  another round. Otherwise re-run the checks and finish.
- A reviewer's **questions** are not findings. Answer one in the ledger if the
  code or the issue settles it. If it asks what the driver should do, or why it
  does something, don't settle it yourself: pass it to the user in the report.

### Ledger format

Keep one ledger file for the whole loop and append to it every round. A
cross-model reviewer's findings go in the same ledger, renumbered
`X<round>-<n>`:

```markdown
## Round <n>, reviewer model: <model>, verdict: <APPROVE|CHANGES_REQUESTED>

| id | severity | finding | author response | status |
| --- | --- | --- | --- | --- |
| R1-1 | blocking | ResultSet leaked on error path in Foo.java:120 | FIXED: try-with-resources in Foo.java:118-131 | closed |
| R1-2 | major | Missing test for default universe | FIXED: added testXForDefaultUniverse in FooTest.java:210-240 | closed |
| R1-3 | minor | Rename helper to assertY | PUSHBACK: name matches existing assertX convention in BarTest | open, awaiting reviewer |
| R1-4 | nit | Blank line before return | WONTFIX: formatter output | closed |
| X1-1 | major | Fallback also runs when the property is set to an empty string | FIXED: Foo.java:88-92, test in FooTest.java:250-262 | closed |

Not checked by this round's reviewers: <none | list>
Questions for the user: <none | list>
Author open concerns: <none | list>
```

## 5. Re-run checks and loop

After you address the findings:

1. Re-run the local checks from step 1. Every round, not just the first.
2. Update the PR description if the change or the testing changed.
3. If by step 6 the loop has neither ended successfully nor reached the
   safety limit, rebuild the bundle (new diff, updated ledger) and go back to
   step 3 with **new** reviewers.

## 6. When to stop

A **single-round change** ends successfully after its one round and your
answers to it. It gets one more round only if that round raised a `blocking`
finding or left a part of the change unchecked.

The **full loop** ends successfully only when all of these are true:

- The latest own-model reviewer's verdict is `APPROVE`.
- No `blocking` or `major` finding is open, and every pushback is either
  ACCEPTED or resolved by a fix.
- The latest own-model reviewer left no part of the change unchecked.
- If any round raised a `blocking` or `major` finding, the second cross-model
  run (below) is done and its findings are answered. This condition falls away
  if no cross-model reviewer could be started in round 1, or if the second run
  gave no usable review.
- You (the author) have no open concerns.
- Nothing that changes behaviour was edited after the last review.
- The local checks, including the full unit suite, pass on the final code.

**The second cross-model run.** It happens once, when the own-model reviewer
approves and an earlier round raised a `blocking` or `major` finding:

- Start it right after that approval and before you edit anything, on the
  prompt file of the approved round. The diff in that file is then the code
  that the reviewer opens. If you have edited since, first rebuild the bundle
  with the same round number.
- Leave the checkout alone until it has ended, as in step 3. Answer the
  approving reviewer's findings after that.
- Its findings get that round's number: `X<round>-<n>`.
- It is not a round of its own and doesn't count toward the limit below.
- If answering it changes behaviour, one more own-model round reviews that
  change. The cross-model reviewer doesn't run a third time, so the last change
  is seen by the own-model reviewer only. That is intended.
- It doesn't happen if no cross-model reviewer could be started in round 1.
- If it gives no usable review, also after what the exit table of
  `cross-review.sh` tells you to try, don't repeat it. Say so in the report.

**Safety limit:** stop after **5 rounds** without agreement, or when a pushback
has been maintained twice and you are not going to fix it. Report the
unresolved items to the user with both sides' arguments and let them decide.
Don't loop forever, and don't declare agreement that didn't happen.

When you stop, report to the user:

- The number of rounds and, for each reviewer in each round: how it was
  started, its model, the minutes it took, its tool calls, whether it repeated
  the check word, and how many repository files it read. In Antigravity a
  subagent's model is in `agentapi get-conversation-metadata <reviewer id>`,
  field `subagentSpec.model`.
- The findings of round 1 that only one of the two reviewers raised.
- What changed because of review, any accepted pushbacks, anything you changed
  after the last review, and any finding left unfixed.
- What a reviewer listed under `NOT_CHECKED` that no later reviewer checked.
- The reviewers' questions that are the user's to answer.
- Whether the cross-model reviewer was missing, and whether `origin/main` may be
  stale or the branch is behind it.
- The final PR description.

Commit, push or open the PR only if the user asked you to.

## Changes for PR comments, after the loop has ended

Check a comment against the code before you act on it. If it is wrong, answer
it with the evidence instead of changing the code. If it is right and asks for
something that the PR's problem doesn't need, don't fold it in: answer that it
belongs in a follow-up, and propose the PR or issue to the user.

A full round on a small fix costs as much as a round on the whole PR. The one
such round we measured, on a one-line fix, took 8 minutes and found no defect
in the fix. The author of the comment sees the fix as well. So this section
replaces the rule that a behaviour change after the last review gets another
round. It applies only when both of these hold:

- The PR is open, and its code went through this loop and ended with `APPROVE`.
- The change answers a comment on that PR, from a person or a bot.

Everything else gets the normal procedure: a new PR, a PR that skipped the
loop, and work that no comment asked for.

| The change | Review |
| --- | --- |
| Minor | None. |
| Big | One round, own-model reviewer only. No second round for its findings. |

A change is big if either of these holds. Otherwise it is minor.

- It adds and deletes more than 30 lines of main code in total. Tests and docs
  don't count.
- It changes threading or locking, or when a resource is closed or cancelled.

Count from the code the last review saw, not from the previous fix, so that
several minor fixes add up.

Without a review, these still apply:

- A test for new logic. For a bug fix, see the test fail first.
- `make lint` and the full `make unittest`.
- Update the PR description if the change makes any of it wrong.
- In the report, write "Not reviewed" and give the lines of main code and of
  test code that changed.

After the one round for a big change: answer the findings, re-run the checks
and stop. In the report, list what you changed after that round and any finding
you didn't fix.

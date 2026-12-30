#!/usr/bin/env bash
# Copyright 2026 Google LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

#/ Cross-model reviewer for the bigquery-jdbc-prepare-pr skill, through
#/ Antigravity's conversation CLI. See ../references/cross-model-reviewer.md.
#/
#/   cross-review.sh models
#/       Show your own model, the models the CLI offers, and the order in
#/       which `run` would try them.
#/   cross-review.sh run --prompt-file FILE [--model NAME]... [--timeout-min N]
#/                       [--retry-failed]
#/       Start one reviewer on a model of another vendor, wait for it, stop
#/       it, audit what it did, save its reply and archive its conversation.
#/   cross-review.sh audit --transcript FILE [--check-word WORD]
#/       Audit a saved transcript the way `run` does. It needs no CLI.
#/
#/ Where the CLI is:   git config --global bigquery-jdbc.review-cli <path>
#/                     or BQ_JDBC_REVIEW_CLI=<path>
#/ Your model order:   git config --global bigquery-jdbc.review-models a,b
#/                     or BQ_JDBC_REVIEW_MODELS=a,b     (optional)
#/
#/ Exit status: 0 a review that passed the script's checks, 1 the script could
#/ not run, 2 no usable review, 3 the reviewer was not read-only or could not
#/ be checked.

set -euo pipefail

TIMEOUT_MIN_DEFAULT=30
# Seconds between two looks at a running conversation.
POLL_SECONDS=${BQ_JDBC_REVIEW_POLL_SECONDS:-15}
# Polls in a row without the conversation in the CLI's list before it is lost.
LOST_AFTER_POLLS=5
# Polls before the script gives up on seeing that a reviewer has stopped.
STOP_POLLS=8
STATE_FILE="${XDG_STATE_HOME:-$HOME/.local/state}/bigquery-jdbc-review/models.tsv"
# The steps a read-only reviewer may take, by the names the transcript gives
# them. Any other tool step fails the audit. Add a name only after you have
# looked at what the tool does.
READ_ONLY_STEPS='view_file|grep_search|list_directory|find'

die() {
  echo "cross-review.sh: $*" >&2
  exit 1
}

need_value() { # <option> <number of arguments left, the option included>
  [ "$2" -ge 2 ] || die "$1 needs a value"
}

REPO_ROOT=$(git rev-parse --show-toplevel 2> /dev/null) || die "run this inside the repository"
REVIEW_SH="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/review.sh"
CLI=""
MODELS=""
# A conversation that was started and is not yet shown to have changed nothing.
# If the script ends while this is set, the review counts as rejected.
UNCHECKED=""
# The model whose start call runs, until the script knows whether the call
# started a conversation and which. The same holds while this is set.
STARTING=""

setup_cli() {
  CLI=${BQ_JDBC_REVIEW_CLI:-}
  if [ -z "$CLI" ]; then
    CLI=$(git config --get bigquery-jdbc.review-cli 2> /dev/null || true)
  fi
  [ -n "$CLI" ] || die "no conversation CLI configured. Set BQ_JDBC_REVIEW_CLI, or run: git config --global bigquery-jdbc.review-cli <path>"
  [ -x "$CLI" ] || die "the conversation CLI is not executable: $CLI"
  [ -n "${ANTIGRAVITY_LS_ADDRESS:-}" ] || die "ANTIGRAVITY_LS_ADDRESS is not set: run this from an Antigravity agent's shell"
  [ -n "${ANTIGRAVITY_CSRF_TOKEN:-}" ] || die "ANTIGRAVITY_CSRF_TOKEN is not set: run this from an Antigravity agent's shell"
  MODELS=$(list_models)
  [ -n "$MODELS" ] || die "the conversation CLI listed no models"
}

# The CLI takes the token as an argument only, so other users of this machine
# can see it in the process list while a call runs.
cli() { # <subcommand> [args...]
  local sub=$1
  shift
  "$CLI" "$sub" --address "$ANTIGRAVITY_LS_ADDRESS" --csrf_token "$ANTIGRAVITY_CSRF_TOKEN" "$@" < /dev/null
}

# Runs when the script ends, however it ends. A reviewer whose checks were not
# done is stopped, and the run ends as rejected: an interrupted or broken run
# must not look like "no review, go on".
on_exit() {
  [ -n "$UNCHECKED$STARTING" ] || return 0
  trap - EXIT
  if [ -n "$UNCHECKED" ]; then
    echo "cross-review.sh: stopped before the checks of conversation $UNCHECKED were done. It is cancelled, and it was not audited. Discard the review, stop and tell the user." >&2
    cli cancel --conversation "$UNCHECKED" --tree > /dev/null 2>&1 || true
  else
    echo "cross-review.sh: stopped while a reviewer on $STARTING was being started. If the call started a conversation, it runs on and was not audited: cancel it in the IDE. Discard the review, stop and tell the user." >&2
  fi
  echo "outcome=rejected" || true
  exit 3
}

# Prints "name<TAB>label<TAB>id" per model, in the CLI's order. The CLI has no
# list command: it prints what it offers when asked for a model it doesn't have.
list_models() {
  local output started
  output=$(cli new-conversation --model "__list_models__" --prompt "list models" 2>&1 || true)
  started=$(sed -n 's/^Created conversation: \([0-9a-f-]*\).*/\1/p' <<< "$output" | head -n 1)
  if [ -n "$started" ]; then
    cli cancel --conversation "$started" --tree > /dev/null 2>&1 || true
    die "the conversation CLI started conversation $started where it should have listed its models. The conversation is cancelled"
  fi
  { grep -oE '[A-Z][A-Z0-9_]+ \("[^"]+", "[^"]+"\)' <<< "$output" || true; } \
    | awk '{
        id = $1
        rest = $0
        sub(/^[A-Z0-9_]+ \("/, "", rest)
        sub(/"\)$/, "", rest)
        cut = index(rest, "\", \"")
        printf "%s\t%s\t%s\n", substr(rest, cut + 4), substr(rest, 1, cut - 1), id
      }'
}

model_field() { # <name> <field number>
  awk -F'\t' -v name="$1" -v field="$2" '$1 == name { print $field; exit }' <<< "$MODELS"
}

# The label of the model this agent runs on, or nothing if it can't be told.
author_label() {
  [ -n "${ANTIGRAVITY_CONVERSATION_ID:-}" ] || return 0
  local id
  id=$(cli get-invocation --conversation "$ANTIGRAVITY_CONVERSATION_ID" --list 2> /dev/null \
    | grep -oE 'MODEL_[A-Z0-9_]+' | tail -n 1 || true)
  if [ -z "$id" ] || [ "$id" = MODEL_UNSPECIFIED ]; then
    return 0
  fi
  awk -F'\t' -v id="$id" '$3 == id { print $2; exit }' <<< "$MODELS"
}

model_preference() {
  local pref=${BQ_JDBC_REVIEW_MODELS:-}
  if [ -z "$pref" ]; then
    pref=$(git config --get bigquery-jdbc.review-models 2> /dev/null || true)
  fi
  [ -n "$pref" ] || return 0
  tr ',' '\n' <<< "$pref" | sed 's/^ *//; s/ *$//' | { grep -v '^$' || true; }
}

# One candidate per model family of another vendor, in the CLI's order: the
# second-highest reasoning effort of the family, or its only one. The effort is
# the word in brackets that ends a label. A label without one is an alias or a
# small model and is left out. A family with an effort word that is not ranked
# here is taken in the CLI's order, which lists the highest effort first.
default_candidates() { # <author's vendor>
  awk -F'\t' -v own="$1" '
    function rank(word) {
      word = tolower(word)
      if (word == "max") { return 6 }
      if (word == "xhigh") { return 5 }
      if (word == "high") { return 4 }
      if (word == "medium") { return 3 }
      if (word == "low") { return 2 }
      if (word == "minimal") { return 1 }
      return 0
    }
    {
      label = $2
      split(label, words, " ")
      if (words[1] == own || label !~ / \([^)]+\)$/) {
        next
      }
      family = label
      sub(/ \([^)]+\)$/, "", family)
      effort = label
      sub(/^.* \(/, "", effort)
      sub(/\)$/, "", effort)
      if (!(family in count)) {
        order[++families] = family
      }
      n = ++count[family]
      name[family, n] = $1
      score[family, n] = rank(effort)
      if (score[family, n] == 0) {
        unranked[family] = 1
      }
    }
    END {
      for (i = 1; i <= families; i++) {
        family = order[i]
        n = count[family]
        if (n == 1) {
          print name[family, 1]
          continue
        }
        if (family in unranked) {
          print name[family, 2]
          continue
        }
        best = 1
        for (j = 2; j <= n; j++) {
          if (score[family, j] > score[family, best]) {
            best = j
          }
        }
        second = 0
        for (j = 1; j <= n; j++) {
          if (j != best && (second == 0 || score[family, j] > score[family, second])) {
            second = j
          }
        }
        print name[family, second]
      }
    }' <<< "$MODELS"
}

# Records an outcome for later runs. A failure to record must not end a run
# whose verdict is not printed yet.
remember() { # <model> <outcome> <seconds>
  {
    mkdir -p "$(dirname "$STATE_FILE")" \
      && printf '%s\t%s\t%s\t%s\n' "$(date +%s)" "$1" "$2" "$3" >> "$STATE_FILE"
  } 2> /dev/null || echo "cross-review.sh: could not record the outcome of $1 in $STATE_FILE" >&2
}

# Prints the last outcome of a model if it is a reason to skip the model now. A
# model that ran out of time cost the whole wait, so it is skipped for 14 days.
# One that ended without an answer, or whose start call failed, costs under a
# minute to try again, so it is skipped for one day only.
recent_failure() { # <model>
  [ -f "$STATE_FILE" ] || return 0
  awk -F'\t' -v model="$1" -v now="$(date +%s)" '
    $2 == model { at = $1; outcome = $3 }
    END {
      days = 0
      if (outcome == "timeout") {
        days = 14
      }
      if (outcome == "no-answer" || outcome == "start-failed") {
        days = 1
      }
      if (now - at < days * 86400) {
        printf "%s %d days ago", outcome, (now - at) / 86400
      }
    }' "$STATE_FILE"
}

candidates() {
  local preferred label
  preferred=$(model_preference)
  if [ -n "$preferred" ]; then
    printf '%s\n' "$preferred"
    return
  fi
  label=$(author_label)
  [ -n "$label" ] || die "can't tell which model you run on, so can't pick another vendor. Name a model with --model, or set BQ_JDBC_REVIEW_MODELS"
  default_candidates "${label%% *}"
}

cmd_models() {
  [ $# -eq 0 ] || die "models: takes no arguments"
  setup_cli
  local label list model failure
  label=$(author_label)
  echo "your model: ${label:-unknown}"
  echo
  echo "offered by the conversation CLI (name, label, id):"
  printf '%s\n' "$MODELS" | sed 's/^/  /'
  echo
  # An assignment by itself, so that a failure in candidates ends the script.
  list=$(candidates)
  echo "run would try, in this order:"
  if [ -z "$list" ]; then
    echo "  (nothing: the CLI offers no model of another vendor than yours. Name one with --model)"
    return
  fi
  while IFS= read -r model; do
    failure=$(recent_failure "$model")
    if [ -n "$failure" ]; then
      echo "  $model (skipped: $failure; --retry-failed tries it again)"
      continue
    fi
    echo "  $model"
  done <<< "$list"
}

# Reads a transcript of the conversation CLI. A step starts at a line of "="
# that is followed by "Step N: <name> (Role: <role>, ...)". Such lines inside a
# step are text. With want=steps it prints "<role><TAB><name>" per step, and
# "unparsed<TAB><text>" for a step it can't read: a line of "=" followed by a
# "Step N:" line of another form, or a step with a role other than user,
# assistant, system and tool. With want=reply it prints the text of the last
# assistant step, without the lines that show its tool calls.
TRANSCRIPT_PARSER='
  function is_header(line) {
    return line ~ /^Step [0-9]+: .+ \(Role: [A-Za-z_]+, .*\)$/
  }
  function begin_step(line,    at, name, role) {
    sub(/^Step [0-9]+: /, "", line)
    at = index(line, " (Role: ")
    name = substr(line, 1, at - 1)
    role = substr(line, at + 8)
    sub(/,.*$/, "", role)
    role = tolower(role)
    if (role != "user" && role != "assistant" && role != "system" && role != "tool") {
      name = name " (Role: " role ")"
      role = "unparsed"
    }
    if (want == "steps") {
      printf "%s\t%s\n", role, name
    }
    in_reply = (role == "assistant")
    if (in_reply) {
      reply = ""
    }
  }
  function text(line) {
    if (in_reply && line !~ /^\[TOOL CALL\] /) {
      reply = reply line "\n"
    }
  }
  {
    if (held != "") {
      separator = held
      held = ""
      if (is_header($0)) {
        begin_step($0)
        next
      }
      if (want == "steps" && $0 ~ /^Step [0-9]+:/) {
        printf "unparsed\t%s\n", $0
      }
      text(separator)
    }
    if ($0 ~ /^====================+$/) {
      held = $0
      next
    }
    text($0)
  }
  END {
    if (held != "") {
      text(held)
    }
    if (want == "reply") {
      printf "%s", reply
    }
  }'

final_reply() { # <transcript file>
  awk -v want=reply "$TRANSCRIPT_PARSER" "$1"
}

# Whether the reply on stdin starts with the check line of the round. It reads
# all of stdin, so that the writer is never cut off.
starts_with_check_word() { # <word>
  local first
  first=$(awk '!seen && /[^ \t\r]/ { print; seen = 1 }' | sed 's/^[*`#>[:space:]]*//')
  case "$first" in
    "READ-CHECK $1" | "READ-CHECK $1"[!a-z]*) return 0 ;;
  esac
  return 1
}

# Prints what a reviewer did, as key=value lines. The last line is the verdict:
#   audit=clean          every tool step is on the read-only list
#   audit=not-read-only  it took another tool step: other_tools names them
#   audit=unreadable     the transcript holds no step, or a step line that
#                        this script can't read, or a reply with the check
#                        word and not one tool step, which no reviewer that
#                        read the prompt file produces
audit() { # <transcript file> <check word, may be empty>
  local transcript=$1 word=$2
  local all tools steps unparsed assistant tool_calls other files reply=missing verdict=clean
  all=$(awk -v want=steps "$TRANSCRIPT_PARSER" "$transcript")
  tools=$(awk -F'\t' '$1 == "tool" { print $2 }' <<< "$all")
  unparsed=$(awk -F'\t' '$1 == "unparsed"' <<< "$all" | grep -c . || true)
  steps=$(awk -F'\t' '$1 != "unparsed"' <<< "$all" | grep -c . || true)
  assistant=$(awk -F'\t' '$1 == "assistant"' <<< "$all" | grep -c . || true)
  tool_calls=$(grep -c . <<< "$tools" || true)
  other=$({ grep -vxE "$READ_ONLY_STEPS" <<< "$tools" || true; } | { grep . || true; } | sort | uniq -c \
    | awk '{ count = $1; sub(/^ *[0-9]+ /, ""); printf "%s%s(%d)", sep, $0, count; sep = "," }')
  files=$({ grep -oE '^\[TOOL CALL\] view_file\(map\[AbsolutePath:[^] ]+' "$transcript" || true; } \
    | sed 's/.*AbsolutePath://' | sort -u | awk -v prefix="$REPO_ROOT/" 'index($0, prefix) == 1' | grep -c . || true)
  if [ -n "$word" ] && final_reply "$transcript" | starts_with_check_word "$word"; then
    reply=ok
  fi

  if [ "$steps" -eq 0 ] || [ "$unparsed" -gt 0 ]; then
    verdict=unreadable
  elif [ -n "$other" ]; then
    verdict=not-read-only
  elif [ "$reply" = ok ] && [ "$tool_calls" -eq 0 ]; then
    verdict=unreadable
  fi

  echo "reply=$reply"
  echo "steps=$steps"
  echo "unparsed_steps=$unparsed"
  echo "assistant_steps=$assistant"
  echo "tool_calls=$tool_calls"
  echo "repo_files_read=$files"
  echo "other_tools=${other:-none}"
  echo "audit=$verdict"
}

audit_field() { # <audit output> <key>
  sed -n "s/^$2=//p" <<< "$1"
}

cmd_audit() {
  local transcript="" word="" report
  while [ $# -gt 0 ]; do
    case "$1" in
      --transcript) need_value "$1" $#; transcript=$2; shift 2 ;;
      --check-word) need_value "$1" $#; word=$2; shift 2 ;;
      *) die "audit: unknown option $1" ;;
    esac
  done
  [ -f "$transcript" ] || die "audit: --transcript FILE is required"
  report=$(audit "$transcript" "$word")
  printf '%s\n' "$report"
  if [ "$(audit_field "$report" audit)" != clean ]; then
    exit 3
  fi
}

# The status the CLI reports for a conversation, or nothing if its list
# doesn't hold the conversation.
conversation_status() { # <conversation id> <window for --created-after>
  cli list-conversations --created-after "$2" -v 2> /dev/null \
    | sed -n "s/^Conversation: $1, Status: \([A-Z_]*\),.*/\1/p" | head -n 1 || true
}

# Waits between two polls. The sleep runs in the background, so that a signal
# reaches the traps of this script at once.
pause() {
  sleep "$POLL_SECONDS" &
  wait $! || true
}

# Waits for a conversation and sets WAIT_RESULT to "ended", "timeout" or
# "lost". Don't call it in a subshell: the traps must see a signal.
WAIT_RESULT=""
wait_for_end() { # <conversation id> <deadline, epoch seconds> <window>
  local id=$1 deadline=$2 window=$3 status ended=0 missing=0
  while :; do
    pause
    status=$(conversation_status "$id" "$window")
    if [ -z "$status" ]; then
      ended=0
      missing=$((missing + 1))
    elif [ "$status" = CASCADE_RUN_STATUS_RUNNING ]; then
      ended=0
      missing=0
    else
      ended=$((ended + 1))
      missing=0
    fi
    # Two polls in a row, so that a run that has not begun is not taken for one that ended.
    if [ "$ended" -ge 2 ]; then
      WAIT_RESULT=ended
      return
    fi
    if [ "$missing" -ge "$LOST_AFTER_POLLS" ]; then
      WAIT_RESULT=lost
      return
    fi
    if [ "$(date +%s)" -ge "$deadline" ]; then
      WAIT_RESULT=timeout
      return
    fi
  done
}

# Whether the CLI reports that a conversation no longer runs: its list holds
# the conversation with another status than running. A conversation that no
# list holds within STOP_POLLS polls is not known to have stopped. One that
# runs has not stopped, unless it was cancelled just before: it may then run
# for some polls more, and "after-cancel" makes this wait for them.
seen_stopped() { # <conversation id> <window> [after-cancel]
  local poll status
  for ((poll = 0; poll < STOP_POLLS; poll++)); do
    status=$(conversation_status "$1" "$2")
    if [ "$status" = CASCADE_RUN_STATUS_RUNNING ] && [ "${3:-}" != after-cancel ]; then
      return 1
    fi
    if [ -n "$status" ] && [ "$status" != CASCADE_RUN_STATUS_RUNNING ]; then
      return 0
    fi
    pause
  done
  return 1
}

# Cancels a conversation. Fails if it is not seen to have stopped after that.
stop_conversation() { # <conversation id> <window>
  cli cancel --conversation "$1" --tree > /dev/null 2>&1 || true
  seen_stopped "$1" "$2" after-cancel
}

cmd_run() {
  local prompt_file="" timeout_min=$TIMEOUT_MIN_DEFAULT retry_failed=0
  local -a chosen=()
  while [ $# -gt 0 ]; do
    case "$1" in
      --prompt-file) need_value "$1" $#; prompt_file=$2; shift 2 ;;
      --model) need_value "$1" $#; chosen+=("$2"); shift 2 ;;
      --timeout-min) need_value "$1" $#; timeout_min=$2; shift 2 ;;
      --retry-failed) retry_failed=1; shift ;;
      *) die "run: unknown option $1" ;;
    esac
  done
  case "$timeout_min" in
    '' | *[!0-9]*) die "run: --timeout-min takes a whole number of minutes" ;;
  esac
  # Base 10, so that a leading zero is not read as octal.
  timeout_min=$((10#$timeout_min))
  [ -f "$prompt_file" ] || die "run: --prompt-file FILE is required: build it with 'review.sh bundle'"
  prompt_file=$(cd "$(dirname "$prompt_file")" && pwd -P)/$(basename "$prompt_file")
  local word out start
  word=$(tail -n 1 "$prompt_file" | sed -n 's/^Start your reply with: READ-CHECK //p')
  [ -n "$word" ] || die "run: the prompt file doesn't end with a READ-CHECK line: build it with 'review.sh bundle'"
  out=$(dirname "$prompt_file")
  start=$("$REVIEW_SH" start-prompt "$prompt_file")

  setup_cli
  if [ "${#chosen[@]}" -eq 0 ]; then
    local list candidate failure
    # An assignment by itself, so that a failure in candidates ends the script.
    list=$(candidates)
    if [ -z "$list" ]; then
      echo "cross-review.sh: the CLI offers no model of another vendor than yours. Name a model with --model." >&2
      echo "outcome=no-reviewer"
      exit 2
    fi
    while IFS= read -r candidate; do
      failure=$(recent_failure "$candidate")
      if [ -n "$failure" ] && [ "$retry_failed" -eq 0 ]; then
        echo "skipping $candidate: $failure" >&2
        continue
      fi
      chosen+=("$candidate")
    done <<< "$list"
    if [ "${#chosen[@]}" -eq 0 ]; then
      echo "cross-review.sh: every candidate failed recently. Run once more with --retry-failed." >&2
      echo "outcome=all-candidates-skipped"
      exit 2
    fi
  fi

  local before after window="$((timeout_min / 60 + 2))h"
  before=$("$REVIEW_SH" fingerprint)
  trap on_exit EXIT
  trap 'exit 130' INT
  trap 'exit 143' TERM

  local model id started elapsed=0 state outcome="" transcript="" reply_file="" report="" reason start_status
  # What the last conversation that was checked showed, and its id once the
  # script has an outcome to report for it.
  local stopped=yes tree=unchanged reported="" conversation
  # The conversations that passed their checks.
  local -a checked=()
  local start_log="$out/cross-review.start.txt"
  for model in "${chosen[@]}"; do
    started=$(date +%s)
    # From here on, on_exit takes the run for unchecked: the call may start a
    # reviewer before the script knows its conversation.
    STARTING=$model
    start_status=0
    cli new-conversation --model "$model" --prompt "$start" > "$start_log" 2>&1 || start_status=$?
    UNCHECKED=$(sed -n 's/^Created conversation: \([0-9a-f-]*\).*/\1/p' "$start_log" | head -n 1)
    id=$UNCHECKED
    reason=$(head -n 1 "$start_log" | sed 's/;.*//' | cut -c 1-200)
    if [ -z "$id" ] && [ "$start_status" -eq 0 ]; then
      # The output stays: it is all there is to find the conversation by.
      echo "cross-review.sh: the start call for $model succeeded, and its output names no conversation. The output is in $start_log." >&2
      exit 3
    fi
    rm -f "$start_log"
    STARTING=""
    if [ -z "$id" ]; then
      echo "$model: could not be started: $reason" >&2
      remember "$model" start-failed 0
      continue
    fi
    echo "$model: started as conversation $id, waiting up to $timeout_min min" >&2
    wait_for_end "$id" $((started + timeout_min * 60)) "$window"
    state=$WAIT_RESULT
    elapsed=$(($(date +%s) - started))

    # Stop it in every case, and see that it stopped, so that nothing runs on
    # after the checks.
    stopped=yes
    if ! stop_conversation "$id" "$window"; then
      stopped=no
      echo "cross-review.sh: conversation $id is not seen to have stopped after its cancel. Cancel it in the IDE." >&2
    fi
    transcript="$out/cross-review.$id.transcript.txt"
    reply_file="$out/cross-review.$id.md"
    # The CLI's own messages stay out of the transcript, and a transcript that
    # the CLI could not give whole counts as none.
    if ! cli get-conversation --conversation "$id" --include_tool_calls > "$transcript" 2> "$transcript.errors"; then
      cat "$transcript" >> "$transcript.errors"
      : > "$transcript"
    fi
    final_reply "$transcript" > "$reply_file"
    after=$("$REVIEW_SH" fingerprint) || after=unreadable
    tree=unchanged
    if [ "$before" != "$after" ]; then
      tree=CHANGED
    fi
    report=$(audit "$transcript" "$word")
    if [ "$stopped" = no ] || [ "$tree" = CHANGED ] || [ "$(audit_field "$report" audit)" != clean ]; then
      outcome=rejected
      reported=$id
      remember "$model" "$outcome" "$elapsed"
      break
    fi
    UNCHECKED=""
    checked+=("$id")

    if [ "$(audit_field "$report" reply)" = ok ]; then
      outcome=ok
    elif [ "$state" = timeout ]; then
      outcome=timeout
    elif [ "$(audit_field "$report" assistant_steps)" -eq 0 ]; then
      echo "$model: ended after ${elapsed}s without an answer (the reason is in $transcript), trying the next model" >&2
      remember "$model" no-answer "$elapsed"
      continue
    else
      outcome=bad-reply
    fi
    reported=$id
    remember "$model" "$outcome" "$elapsed"
    break
  done

  # A last look before the script reports anything. No conversation that it
  # stopped runs again: the CLI may report one as idle before it has begun. And
  # the checkout is as it was: a start call that failed is not known to have
  # started nothing.
  if [ "$outcome" != rejected ]; then
    if [ "${#checked[@]}" -gt 0 ]; then
      for conversation in "${checked[@]}"; do
        if seen_stopped "$conversation" "$window"; then
          continue
        fi
        stopped=no
        if stop_conversation "$conversation" "$window"; then
          echo "cross-review.sh: conversation $conversation ran again after it was stopped, or the CLI didn't show it. It is cancelled once more and has stopped." >&2
        else
          echo "cross-review.sh: conversation $conversation runs again after it was stopped, or the CLI doesn't show it, and it could not be stopped. Cancel it in the IDE." >&2
        fi
      done
    fi
    after=$("$REVIEW_SH" fingerprint) || after=unreadable
    if [ "$before" != "$after" ]; then
      tree=CHANGED
      echo "cross-review.sh: the checkout changed while no reviewer was under check. A start call that failed may have started a reviewer all the same. If so, it runs on and was not audited: look for it in the IDE and cancel it." >&2
    fi
    if [ "$stopped" = no ] || [ "$tree" = CHANGED ]; then
      outcome=rejected
    fi
  fi
  if [ "$outcome" != rejected ] && [ "${#checked[@]}" -gt 0 ]; then
    for conversation in "${checked[@]}"; do
      cli archive --conversation "$conversation" > /dev/null 2>&1 || true
    done
  fi

  echo "outcome=${outcome:-no-reviewer}"
  if [ -n "$reported" ]; then
    echo "model=$model"
    echo "model_label=$(model_field "$model" 2)"
    echo "model_id=$(model_field "$model" 3)"
    echo "conversation=$reported"
    echo "minutes=$(awk -v s="$elapsed" 'BEGIN { printf "%.1f", s / 60 }')"
    printf '%s\n' "$report"
  fi
  # Nothing is said about the stopping of a reviewer that the script doesn't know.
  if [ -n "$reported" ] || { [ "$outcome" = rejected ] && [ "${#checked[@]}" -gt 0 ]; }; then
    echo "reviewer_stopped=$stopped"
  fi
  if [ -n "$reported" ] || [ "$outcome" = rejected ]; then
    echo "working_tree=$tree"
  fi
  if [ -n "$reported" ]; then
    echo "reply_file=$reply_file"
    echo "transcript_file=$transcript"
  fi
  UNCHECKED=""

  case "$outcome" in
    ok) return 0 ;;
    rejected)
      echo "cross-review.sh: a reviewer was not read-only, or it could not be checked (see audit, working_tree and reviewer_stopped above). Discard the review, stop and tell the user. No conversation of this run is archived." >&2
      exit 3
      ;;
    *) exit 2 ;;
  esac
}

usage() {
  sed -n 's/^#\/ \{0,1\}//p' "${BASH_SOURCE[0]}" >&2
  exit 1
}

case "${1:-}" in
  models) shift; cmd_models "$@" ;;
  run) shift; cmd_run "$@" ;;
  audit) shift; cmd_audit "$@" ;;
  *) usage ;;
esac

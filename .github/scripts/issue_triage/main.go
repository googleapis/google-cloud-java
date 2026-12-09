// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     https://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

// Command issue_triage deterministically routes vertical-library GitHub issues
// in googleapis/google-cloud-java by adding a [java-<library>] title prefix,
// applying the matching GitHub label, and assigning vertical library POCs when
// the issue is unassigned. Ambiguous or Cloud-Java-owned issues are left
// untouched for human triage.
package main

import (
	"bytes"
	"context"
	"encoding/json"
	"flag"
	"fmt"
	"io"
	"net/http"
	"os"
	"regexp"
	"strings"
	"time"
)

const (
	defaultAPIBaseURL = "https://api.github.com"
	githubAPIVersion  = "2022-11-28"
	httpTimeout       = 30 * time.Second
)

// verticalRule defines deterministic routing metadata for a vertical-owned
// library hosted in the google-cloud-java monorepo.
type verticalRule struct {
	// Name is the canonical module directory and title prefix token (without brackets).
	Name string
	// Parent is the optional parent vertical library name (e.g., java-spanner for
	// java-spanner-jdbc) so child-specific signals refine parent matches cleanly.
	Parent string
	// Label is the GitHub label ensured on matching issues.
	Label string
	// LabelTriggers lists GitHub labels (lowercase) that route to this rule.
	LabelTriggers []string
	// Assignees lists GitHub usernames assigned when the issue is unassigned.
	Assignees []string
	// Patterns matches unambiguous module, Maven artifact, or Java package tokens.
	Patterns []*regexp.Regexp
}

// verticalRules maps vertical libraries hosted in this monorepo to their
// canonical title prefixes, GitHub labels, and library owner GitHub handles.
var verticalRules = []verticalRule{
	{
		Name:      "java-spanner-jdbc",
		Parent:    "java-spanner",
		Label:     "api: spanner",
		Assignees: []string{"olavloite"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-spanner-jdbc|google-cloud-spanner-jdbc)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.spanner\.jdbc\b`),
		},
	},
	{
		Name:      "java-spanneradapter",
		Parent:    "java-spanner",
		Label:     "api: spanner",
		Assignees: []string{"sakthivelmanii", "rahul2393"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-spanneradapter|google-cloud-spanneradapter)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.spanner\.adapter\b`),
		},
	},
	{
		Name:      "java-storage-nio",
		Parent:    "java-storage",
		Label:     "api: storage",
		Assignees: []string{"ShreyasSinha"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-storage-nio|google-cloud-nio)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.storage\.contrib\.nio\b`),
		},
	},
	{
		Name:          "java-bigquery-jdbc",
		Label:         "bigquery-jdbc",
		LabelTriggers: []string{"bigquery-jdbc"},
		Assignees:     []string{"logachev"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-bigquery-jdbc|google-cloud-bigquery-jdbc)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.bigquery\.jdbc\b`),
		},
	},
	{
		Name:          "java-spanner",
		Label:         "api: spanner",
		LabelTriggers: []string{"api: spanner"},
		Assignees:     []string{"sakthivelmanii", "rahul2393"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-spanner|google-cloud-spanner)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.spanner\b`),
		},
	},
	{
		Name:          "java-storage",
		Label:         "api: storage",
		LabelTriggers: []string{"api: storage"},
		Assignees:     []string{"ShreyasSinha"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-storage|google-cloud-storage)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.storage\b`),
		},
	},
	{
		Name:          "java-bigtable",
		Label:         "api: bigtable",
		LabelTriggers: []string{"api: bigtable", "api: bigtableadmin"},
		Assignees:     []string{"mutianf", "igorbernstein2"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-bigtable|google-cloud-bigtable)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.bigtable\b`),
		},
	},
	{
		Name:          "java-pubsub",
		Label:         "api: pubsub",
		LabelTriggers: []string{"api: pubsub"},
		Assignees:     []string{"tonyyyycui"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-pubsub|google-cloud-pubsub)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.pubsub\b`),
		},
	},
	{
		Name:          "java-firestore",
		Label:         "api: firestore",
		LabelTriggers: []string{"api: firestore"},
		Assignees:     []string{"wu-hui"},
		Patterns: []*regexp.Regexp{
			regexp.MustCompile(`(?i)(?:^|[^a-z0-9_-])(?:java-firestore|google-cloud-firestore)(?:$|[^a-z0-9_-])`),
			regexp.MustCompile(`(?i)\bcom\.google\.cloud\.firestore\b`),
		},
	},
}

// existingJavaPrefixRegex detects any existing [java-...] title tag so the
// workflow never double-prefixes or overrides a human-applied library prefix.
var existingJavaPrefixRegex = regexp.MustCompile(`(?i)\[java-[a-z0-9-]+\]`)

// githubIssue captures the subset of GitHub REST issue fields needed for triage.
type githubIssue struct {
	Number      int              `json:"number"`
	State       string           `json:"state"`
	Title       string           `json:"title"`
	Body        string           `json:"body"`
	Labels      []githubLabel    `json:"labels"`
	Assignees   []githubUser     `json:"assignees"`
	PullRequest *json.RawMessage `json:"pull_request,omitempty"`
}

// githubLabel represents a single label attached to a GitHub issue.
type githubLabel struct {
	Name string `json:"name"`
}

// githubUser represents a GitHub account assigned to an issue.
type githubUser struct {
	Login string `json:"login"`
}

// githubEventPayload extracts the issue number from a GitHub Actions event JSON.
type githubEventPayload struct {
	Issue *struct {
		Number int `json:"number"`
	} `json:"issue"`
}

// triagePlan holds the exact idempotent mutations to apply to an issue.
type triagePlan struct {
	Rule         *verticalRule
	NewTitle     string
	AddLabel     string
	AddAssignees []string
}

// HasChanges reports whether applying the plan requires any GitHub API writes.
func (p *triagePlan) HasChanges() bool {
	return p != nil && (p.NewTitle != "" || p.AddLabel != "" || len(p.AddAssignees) > 0)
}

// githubClient wraps minimal GitHub REST v3 calls using a scoped GITHUB_TOKEN.
type githubClient struct {
	baseURL    string
	token      string
	httpClient *http.Client
}

// getIssue fetches the live issue state to avoid acting on stale webhook data.
func (c *githubClient) getIssue(ctx context.Context, repo string, number int) (*githubIssue, error) {
	url := fmt.Sprintf("%s/repos/%s/issues/%d", strings.TrimRight(c.baseURL, "/"), repo, number)
	body, err := c.doRequest(ctx, http.MethodGet, url, nil)
	if err != nil {
		return nil, err
	}
	var iss githubIssue
	if err := json.Unmarshal(body, &iss); err != nil {
		return nil, fmt.Errorf("decoding issue #%d: %w", number, err)
	}
	return &iss, nil
}

// patchIssue updates only the changed title and/or assignees fields on an issue.
func (c *githubClient) patchIssue(ctx context.Context, repo string, number int, newTitle string, assignees []string) error {
	payload := map[string]any{}
	if newTitle != "" {
		payload["title"] = newTitle
	}
	if len(assignees) > 0 {
		payload["assignees"] = assignees
	}
	if len(payload) == 0 {
		return nil
	}
	url := fmt.Sprintf("%s/repos/%s/issues/%d", strings.TrimRight(c.baseURL, "/"), repo, number)
	_, err := c.doRequest(ctx, http.MethodPatch, url, payload)
	return err
}

// addLabels appends labels via the dedicated labels endpoint so concurrent
// label updates on the issue are preserved.
func (c *githubClient) addLabels(ctx context.Context, repo string, number int, labels []string) error {
	if len(labels) == 0 {
		return nil
	}
	url := fmt.Sprintf("%s/repos/%s/issues/%d/labels", strings.TrimRight(c.baseURL, "/"), repo, number)
	_, err := c.doRequest(ctx, http.MethodPost, url, map[string]any{"labels": labels})
	return err
}

// doRequest executes an authenticated GitHub REST API call and returns the body.
func (c *githubClient) doRequest(ctx context.Context, method, url string, body any) ([]byte, error) {
	var reqBody io.Reader
	if body != nil {
		encoded, err := json.Marshal(body)
		if err != nil {
			return nil, fmt.Errorf("encoding request body: %w", err)
		}
		reqBody = bytes.NewReader(encoded)
	}
	req, err := http.NewRequestWithContext(ctx, method, url, reqBody)
	if err != nil {
		return nil, err
	}
	req.Header.Set("Accept", "application/vnd.github+json")
	req.Header.Set("X-GitHub-Api-Version", githubAPIVersion)
	req.Header.Set("User-Agent", "google-cloud-java-issue-triage")
	if c.token != "" {
		req.Header.Set("Authorization", "Bearer "+c.token)
	}
	if body != nil {
		req.Header.Set("Content-Type", "application/json")
	}
	resp, err := c.httpClient.Do(req)
	if err != nil {
		return nil, err
	}
	defer resp.Body.Close()
	respBytes, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil, fmt.Errorf("reading response from %s %s: %w", method, url, err)
	}
	if resp.StatusCode < 200 || resp.StatusCode >= 300 {
		return nil, fmt.Errorf("github API %s %s returned %d: %s", method, url, resp.StatusCode, strings.TrimSpace(string(respBytes)))
	}
	return respBytes, nil
}

// matchVerticalRule resolves an open issue to a single verticalRule using
// deterministic tiers: (1) explicit [java-<lib>] title prefix, (2) vertical
// GitHub labels (refined by child-library signals when present), and (3)
// unambiguous module/artifact/package mentions in title or body. Returns nil
// when the issue is closed, a PR, Cloud-Java-owned, or ambiguous.
func matchVerticalRule(iss *githubIssue) *verticalRule {
	if iss == nil || strings.ToLower(iss.State) != "open" || iss.PullRequest != nil {
		return nil
	}

	// Tier 1: Explicit [java-<lib>] prefix already in the issue title.
	if r, decided := matchExplicitTitlePrefix(iss.Title); decided {
		return r
	}

	// Tier 2: Existing vertical GitHub labels (e.g., api: spanner, bigquery-jdbc).
	if r, decided := matchVerticalLabels(iss); decided {
		return r
	}

	// Tier 3: Unambiguous artifact/module/package signals in title first, then body.
	if r, decided := matchSingleRuleInText(iss.Title); decided {
		return r
	}
	if r, decided := matchSingleRuleInText(iss.Body); decided {
		return r
	}
	return nil
}

// matchExplicitTitlePrefix matches an existing [java-<lib>] prefix in title.
// Returns (rule, true) if one or more vertical prefixes are present (with
// rule == nil if multiple conflicting vertical prefixes appear).
func matchExplicitTitlePrefix(title string) (*verticalRule, bool) {
	lowerTitle := strings.ToLower(title)
	var matches []*verticalRule
	for i := range verticalRules {
		tag := "[" + strings.ToLower(verticalRules[i].Name) + "]"
		if strings.Contains(lowerTitle, tag) {
			matches = append(matches, &verticalRules[i])
		}
	}
	if len(matches) == 0 {
		return nil, false
	}
	if len(matches) == 1 {
		return matches[0], true
	}
	return nil, true
}

// matchVerticalLabels matches configured vertical GitHub labels. When a single
// parent family label matches (e.g., api: spanner), child-specific signals in
// the title or body (e.g., google-cloud-spanner-jdbc) refine the match.
func matchVerticalLabels(iss *githubIssue) (*verticalRule, bool) {
	labelSet := make(map[string]bool, len(iss.Labels))
	for _, l := range iss.Labels {
		labelSet[strings.ToLower(strings.TrimSpace(l.Name))] = true
	}

	var matched []*verticalRule
	for i := range verticalRules {
		for _, trigger := range verticalRules[i].LabelTriggers {
			if labelSet[trigger] {
				matched = append(matched, &verticalRules[i])
				break
			}
		}
	}
	if len(matched) == 0 {
		return nil, false
	}
	if len(matched) > 1 {
		// Multiple distinct vertical labels are ambiguous; leave for human review.
		return nil, true
	}

	base := matched[0]
	// Refine parent label (e.g., api: spanner -> java-spanner-jdbc) only when a
	// single child library under the same parent matches title or body.
	combined := iss.Title + "\n" + iss.Body
	var children []*verticalRule
	for i := range verticalRules {
		if verticalRules[i].Parent == base.Name && ruleMatchesText(&verticalRules[i], combined) {
			children = append(children, &verticalRules[i])
		}
	}
	if len(children) == 1 {
		return children[0], true
	}
	if len(children) > 1 {
		return nil, true
	}
	return base, true
}

// matchSingleRuleInText matches unambiguous module, artifact, or package tokens
// in text. A parent match (e.g., java-spanner) collapses into its child match
// (e.g., java-spanner-jdbc) because child libraries transitively depend on
// their parent in stack traces and dependency trees.
func matchSingleRuleInText(text string) (*verticalRule, bool) {
	if strings.TrimSpace(text) == "" {
		return nil, false
	}
	var matched []*verticalRule
	for i := range verticalRules {
		if ruleMatchesText(&verticalRules[i], text) {
			matched = append(matched, &verticalRules[i])
		}
	}
	if len(matched) == 0 {
		return nil, false
	}

	// Drop any parent rule whose child also matched in the same text.
	parentsToDrop := make(map[string]bool)
	for _, r := range matched {
		if r.Parent != "" {
			parentsToDrop[r.Parent] = true
		}
	}
	var narrowed []*verticalRule
	for _, r := range matched {
		if !parentsToDrop[r.Name] {
			narrowed = append(narrowed, r)
		}
	}
	if len(narrowed) == 1 {
		return narrowed[0], true
	}
	// Multiple unrelated vertical libraries matched; treat as ambiguous.
	return nil, true
}

// ruleMatchesText reports whether any compiled signal pattern for rule matches text.
func ruleMatchesText(rule *verticalRule, text string) bool {
	for _, re := range rule.Patterns {
		if re.MatchString(text) {
			return true
		}
	}
	return false
}

// buildTriagePlan computes the minimal idempotent set of updates for an issue.
func buildTriagePlan(iss *githubIssue) *triagePlan {
	rule := matchVerticalRule(iss)
	if rule == nil {
		return nil
	}
	plan := &triagePlan{Rule: rule}

	// Only prepend [java-<lib>] when no [java-...] prefix already exists.
	if !existingJavaPrefixRegex.MatchString(iss.Title) {
		plan.NewTitle = fmt.Sprintf("[%s] %s", rule.Name, strings.TrimSpace(iss.Title))
	}

	// Ensure the matching GitHub label is attached without duplicating it.
	if rule.Label != "" && !hasLabel(iss.Labels, rule.Label) {
		plan.AddLabel = rule.Label
	}

	// Only assign vertical POCs when the issue is currently unassigned.
	if len(iss.Assignees) == 0 && len(rule.Assignees) > 0 {
		plan.AddAssignees = append([]string(nil), rule.Assignees...)
	}

	return plan
}

// hasLabel reports whether labels contains target (case-insensitive).
func hasLabel(labels []githubLabel, target string) bool {
	for _, l := range labels {
		if strings.EqualFold(strings.TrimSpace(l.Name), target) {
			return true
		}
	}
	return false
}

// resolveIssueNumber determines the target issue number from an explicit CLI
// flag or the GitHub Actions event JSON file.
func resolveIssueNumber(flagNumber int, eventPath string) (int, error) {
	if flagNumber > 0 {
		return flagNumber, nil
	}
	if strings.TrimSpace(eventPath) == "" {
		return 0, fmt.Errorf("either --issue or --event-path (GITHUB_EVENT_PATH) is required")
	}
	raw, err := os.ReadFile(eventPath)
	if err != nil {
		return 0, fmt.Errorf("reading event payload %q: %w", eventPath, err)
	}
	var payload githubEventPayload
	if err := json.Unmarshal(raw, &payload); err != nil {
		return 0, fmt.Errorf("parsing event payload %q: %w", eventPath, err)
	}
	if payload.Issue == nil || payload.Issue.Number <= 0 {
		return 0, fmt.Errorf("event payload %q does not contain an issue number", eventPath)
	}
	return payload.Issue.Number, nil
}

// run fetches the issue, computes its deterministic triage plan, and applies
// any needed updates unless dryRun is true.
func run(ctx context.Context, client *githubClient, repo string, issueNumber int, dryRun bool, out io.Writer) error {
	iss, err := client.getIssue(ctx, repo, issueNumber)
	if err != nil {
		return err
	}
	plan := buildTriagePlan(iss)
	if plan == nil {
		fmt.Fprintf(out, "Issue #%d: no unambiguous vertical library match; leaving for human triage.\n", iss.Number)
		return nil
	}
	if !plan.HasChanges() {
		fmt.Fprintf(out, "Issue #%d: matched %s; already has prefix, label, and assignee (no-op).\n", iss.Number, plan.Rule.Name)
		return nil
	}
	if dryRun {
		fmt.Fprintf(out, "[DRY-RUN] Issue #%d matched %s -> title=%q add_label=%q assignees=%v\n",
			iss.Number, plan.Rule.Name, plan.NewTitle, plan.AddLabel, plan.AddAssignees)
		return nil
	}
	if err := client.patchIssue(ctx, repo, iss.Number, plan.NewTitle, plan.AddAssignees); err != nil {
		return fmt.Errorf("updating issue #%d title/assignees: %w", iss.Number, err)
	}
	if plan.AddLabel != "" {
		if err := client.addLabels(ctx, repo, iss.Number, []string{plan.AddLabel}); err != nil {
			return fmt.Errorf("adding label %q to issue #%d: %w", plan.AddLabel, iss.Number, err)
		}
	}
	fmt.Fprintf(out, "Triaged issue #%d as %s (title_updated=%t, label_added=%q, assignees=%v).\n",
		iss.Number, plan.Rule.Name, plan.NewTitle != "", plan.AddLabel, plan.AddAssignees)
	return nil
}

func main() {
	repo := flag.String("repo", os.Getenv("GITHUB_REPOSITORY"), "GitHub owner/repo (defaults to GITHUB_REPOSITORY)")
	issueNum := flag.Int("issue", 0, "GitHub issue number (optional; falls back to GITHUB_EVENT_PATH)")
	eventPath := flag.String("event-path", os.Getenv("GITHUB_EVENT_PATH"), "Path to GitHub Actions event JSON")
	apiBaseURL := flag.String("api-base-url", defaultAPIBaseURL, "GitHub REST API base URL")
	dryRun := flag.Bool("dry-run", false, "Log planned triage updates without modifying GitHub")
	flag.Parse()

	if strings.TrimSpace(*repo) == "" {
		fmt.Fprintln(os.Stderr, "error: --repo or GITHUB_REPOSITORY is required")
		os.Exit(1)
	}
	token := strings.TrimSpace(os.Getenv("GITHUB_TOKEN"))
	if token == "" {
		fmt.Fprintln(os.Stderr, "error: GITHUB_TOKEN environment variable is required")
		os.Exit(1)
	}
	number, err := resolveIssueNumber(*issueNum, *eventPath)
	if err != nil {
		fmt.Fprintf(os.Stderr, "error: %v\n", err)
		os.Exit(1)
	}

	client := &githubClient{
		baseURL:    *apiBaseURL,
		token:      token,
		httpClient: &http.Client{Timeout: httpTimeout},
	}
	if err := run(context.Background(), client, *repo, number, *dryRun, os.Stdout); err != nil {
		fmt.Fprintf(os.Stderr, "error: %v\n", err)
		os.Exit(1)
	}
}

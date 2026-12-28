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

package main

import (
	"bytes"
	"context"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"reflect"
	"strings"
	"testing"
)

func loadRepoRules(t *testing.T) []verticalRule {
	t.Helper()
	rules, err := loadRules(filepath.Join("..", "..", "issue_triage_config.json"))
	if err != nil {
		t.Fatalf("loadRules(repo config) failed: %v", err)
	}
	return rules
}

func TestLoadRulesValidation(t *testing.T) {
	dir := t.TempDir()
	cases := []struct {
		name string
		body string
	}{
		{name: "empty rules", body: `{"rules":[]}`},
		{name: "invalid name", body: `{"rules":[{"name":"spanner","label":"api: spanner","assignees":["a"]}]}`},
		{name: "duplicate name", body: `{"rules":[{"name":"java-spanner","label":"api: spanner","assignees":["a"]},{"name":"java-spanner","label":"api: spanner","assignees":["b"]}]}`},
		{name: "empty assignees", body: `{"rules":[{"name":"java-spanner","label":"api: spanner","assignees":[]}]}`},
		{name: "unknown parent", body: `{"rules":[{"name":"java-spanner-jdbc","parent":"java-missing","label":"api: spanner","assignees":["a"]}]}`},
	}
	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			p := filepath.Join(dir, tc.name+".json")
			if err := os.WriteFile(p, []byte(tc.body), 0o600); err != nil {
				t.Fatalf("write temp config: %v", err)
			}
			if _, err := loadRules(p); err == nil {
				t.Fatalf("loadRules(%s) = nil error, want validation error", tc.name)
			}
		})
	}
}

func TestBuildTriagePlan(t *testing.T) {
	rules := loadRepoRules(t)
	prMarker := json.RawMessage(`{}`)

	tests := []struct {
		name          string
		issue         *githubIssue
		wantRule      string
		wantTitle     string
		wantLabel     string
		wantAssignees []string
	}{
		{
			name: "spanner via api label",
			issue: &githubIssue{
				Number: 101,
				State:  "open",
				Title:  "Session pool leak under load",
				Labels: []githubLabel{{Name: "api: spanner"}},
			},
			wantRule:      "java-spanner",
			wantTitle:     "[java-spanner] Session pool leak under load",
			wantLabel:     "",
			wantAssignees: []string{"sakthivelmanii", "rahul2393"},
		},
		{
			name: "spanner label refined to spanner-jdbc from body",
			issue: &githubIssue{
				Number: 102,
				State:  "open",
				Title:  "PreparedStatement fails on array parameter",
				Body:   "Using com.google.cloud:google-cloud-spanner-jdbc:2.30.0",
				Labels: []githubLabel{{Name: "api: spanner"}},
			},
			wantRule:      "java-spanner-jdbc",
			wantTitle:     "[java-spanner-jdbc] PreparedStatement fails on array parameter",
			wantLabel:     "",
			wantAssignees: []string{"olavloite"},
		},
		{
			name: "spanner-jdbc in title mentioning parent spanner collapses to jdbc",
			issue: &githubIssue{
				Number: 103,
				State:  "open",
				Title:  "com.google.cloud.spanner.jdbc timeout with google-cloud-spanner",
			},
			wantRule:      "java-spanner-jdbc",
			wantTitle:     "[java-spanner-jdbc] com.google.cloud.spanner.jdbc timeout with google-cloud-spanner",
			wantLabel:     "api: spanner",
			wantAssignees: []string{"olavloite"},
		},
		{
			name: "spanneradapter via v1 package name in title",
			issue: &githubIssue{
				Number: 104,
				State:  "open",
				Title:  "Error in com.google.spanner.adapter.v1.AdapterClient",
			},
			wantRule:      "java-spanneradapter",
			wantTitle:     "[java-spanneradapter] Error in com.google.spanner.adapter.v1.AdapterClient",
			wantLabel:     "api: spanner",
			wantAssignees: []string{"sakthivelmanii", "rahul2393"},
		},
		{
			name: "storage via artifact id in title",
			issue: &githubIssue{
				Number: 105,
				State:  "open",
				Title:  "google-cloud-storage upload retry fails on 503",
			},
			wantRule:      "java-storage",
			wantTitle:     "[java-storage] google-cloud-storage upload retry fails on 503",
			wantLabel:     "api: storage",
			wantAssignees: []string{"ShreyasSinha"},
		},
		{
			name: "storage label refined to storage-nio",
			issue: &githubIssue{
				Number: 106,
				State:  "open",
				Title:  "Files.walk throws on empty prefix",
				Body:   "Dependency: com.google.cloud:google-cloud-nio:0.127.0",
				Labels: []githubLabel{{Name: "api: storage"}},
			},
			wantRule:      "java-storage-nio",
			wantTitle:     "[java-storage-nio] Files.walk throws on empty prefix",
			wantLabel:     "",
			wantAssignees: []string{"ShreyasSinha"},
		},
		{
			name: "bigtable via bigtableadmin label",
			issue: &githubIssue{
				Number: 107,
				State:  "open",
				Title:  "CreateTable timeout",
				Labels: []githubLabel{{Name: "api: bigtableadmin"}},
			},
			wantRule:      "java-bigtable",
			wantTitle:     "[java-bigtable] CreateTable timeout",
			wantLabel:     "api: bigtable",
			wantAssignees: []string{"mutianf", "igorbernstein2"},
		},
		{
			name: "pubsub via package name in title",
			issue: &githubIssue{
				Number: 108,
				State:  "open",
				Title:  "com.google.cloud.pubsub.v1.Subscriber stops pulling",
			},
			wantRule:      "java-pubsub",
			wantTitle:     "[java-pubsub] com.google.cloud.pubsub.v1.Subscriber stops pulling",
			wantLabel:     "api: pubsub",
			wantAssignees: []string{"tonyyyycui"},
		},
		{
			name: "firestore via api label",
			issue: &githubIssue{
				Number: 109,
				State:  "open",
				Title:  "Query snapshot listener error",
				Labels: []githubLabel{{Name: "api: firestore"}},
			},
			wantRule:      "java-firestore",
			wantTitle:     "[java-firestore] Query snapshot listener error",
			wantLabel:     "",
			wantAssignees: []string{"wu-hui"},
		},
		{
			name: "bigquery-jdbc via label",
			issue: &githubIssue{
				Number: 110,
				State:  "open",
				Title:  "ResultSet metadata returns wrong precision",
				Labels: []githubLabel{{Name: "bigquery-jdbc"}},
			},
			wantRule:      "java-bigquery-jdbc",
			wantTitle:     "[java-bigquery-jdbc] ResultSet metadata returns wrong precision",
			wantLabel:     "",
			wantAssignees: []string{"logachev"},
		},
		{
			name: "existing prefix and assignee preserved while adding missing label",
			issue: &githubIssue{
				Number:    111,
				State:     "open",
				Title:     "[java-spanner] Already prefixed title",
				Assignees: []githubUser{{Login: "existing-owner"}},
			},
			wantRule:      "java-spanner",
			wantTitle:     "",
			wantLabel:     "api: spanner",
			wantAssignees: nil,
		},
		{
			name: "already triaged issue produces no changes",
			issue: &githubIssue{
				Number:    112,
				State:     "open",
				Title:     "[java-pubsub] Message ack delay",
				Labels:    []githubLabel{{Name: "api: pubsub"}},
				Assignees: []githubUser{{Login: "tonyyyycui"}},
			},
			wantRule:      "java-pubsub",
			wantTitle:     "",
			wantLabel:     "",
			wantAssignees: nil,
		},
		{
			name: "ambiguous multi-library dependency tree skipped",
			issue: &githubIssue{
				Number: 113,
				State:  "open",
				Title:  "Dependency conflict after upgrading libraries-bom",
				Body:   "- com.google.cloud:google-cloud-spanner:6.80.0\n- com.google.cloud:google-cloud-storage:2.45.0",
			},
			wantRule: "",
		},
		{
			name: "ambiguous multiple vertical labels skipped",
			issue: &githubIssue{
				Number: 114,
				State:  "open",
				Title:  "Cross-library issue",
				Labels: []githubLabel{{Name: "api: spanner"}, {Name: "api: storage"}},
			},
			wantRule: "",
		},
		{
			name: "non-vertical leading prefix skips even if body mentions vertical library",
			issue: &githubIssue{
				Number: 119,
				State:  "open",
				Title:  "[sdk-platform-java] A unary call allocates 19-28 KB client-side",
				Body:   "Observed when calling google-cloud-bigtable in a loop.",
			},
			wantRule: "",
		},
		{
			name: "non-vertical leading prefix skips even if vertical label exists",
			issue: &githubIssue{
				Number: 120,
				State:  "open",
				Title:  "[java-bigquery] Query failure when reading from storage",
				Labels: []githubLabel{{Name: "api: storage"}},
			},
			wantRule: "",
		},
		{
			name: "generic leading tag does not block vertical label matching",
			issue: &githubIssue{
				Number: 121,
				State:  "open",
				Title:  "[BUG] Session leak on shutdown",
				Labels: []githubLabel{{Name: "api: spanner"}},
			},
			wantRule:      "java-spanner",
			wantTitle:     "[java-spanner] [BUG] Session leak on shutdown",
			wantLabel:     "",
			wantAssignees: []string{"sakthivelmanii", "rahul2393"},
		},
		{
			name: "non-vertical api label skips even if title mentions vertical library",
			issue: &githubIssue{
				Number: 122,
				State:  "open",
				Title:  "google-cloud-storage interop issue with BigQuery",
				Labels: []githubLabel{{Name: "api: bigquery"}},
			},
			wantRule: "",
		},
		{
			name: "mixed vertical and non-vertical api labels skip",
			issue: &githubIssue{
				Number: 123,
				State:  "open",
				Title:  "Cross-API integration bug",
				Labels: []githubLabel{{Name: "api: bigquery"}, {Name: "api: storage"}},
			},
			wantRule: "",
		},
		{
			name: "body-only vertical mention without label or title match skips",
			issue: &githubIssue{
				Number: 124,
				State:  "open",
				Title:  "gax-httpjson: global opt-out from Conscrypt for HTTP/JSON TLS",
				Body:   "Example using com.google.cloud:google-cloud-storage:2.50.0",
			},
			wantRule: "",
		},
		{
			name: "spanner label refined to spanneradapter via v1 package in body",
			issue: &githubIssue{
				Number: 125,
				State:  "open",
				Title:  "Proxy session error",
				Body:   "at com.google.spanner.adapter.v1.AdapterClient.createSession",
				Labels: []githubLabel{{Name: "api: spanner"}},
			},
			wantRule:      "java-spanneradapter",
			wantTitle:     "[java-spanneradapter] Proxy session error",
			wantLabel:     "",
			wantAssignees: []string{"sakthivelmanii", "rahul2393"},
		},
		{
			name: "cloud java owned library skipped",
			issue: &githubIssue{
				Number: 115,
				State:  "open",
				Title:  "BigQuery load job fails",
				Body:   "Using com.google.cloud:google-cloud-bigquery:2.40.0",
				Labels: []githubLabel{{Name: "api: bigquery"}},
			},
			wantRule: "",
		},
		{
			name: "closed issue skipped",
			issue: &githubIssue{
				Number: 116,
				State:  "closed",
				Title:  "Spanner bug",
				Labels: []githubLabel{{Name: "api: spanner"}},
			},
			wantRule: "",
		},
		{
			name: "pull request skipped",
			issue: &githubIssue{
				Number:      117,
				State:       "open",
				Title:       "fix(spanner): handle retry",
				Labels:      []githubLabel{{Name: "api: spanner"}},
				PullRequest: &prMarker,
			},
			wantRule: "",
		},
		{
			name: "title match takes precedence over unrelated dependency tree in body",
			issue: &githubIssue{
				Number: 118,
				State:  "open",
				Title:  "java-pubsub publisher hangs on shutdown",
				Body:   "mvn dependency:tree:\n- com.google.cloud:google-cloud-pubsub:1.135.0\n- com.google.cloud:google-cloud-storage:2.45.0",
			},
			wantRule:      "java-pubsub",
			wantTitle:     "[java-pubsub] java-pubsub publisher hangs on shutdown",
			wantLabel:     "api: pubsub",
			wantAssignees: []string{"tonyyyycui"},
		},
	}

	for _, tc := range tests {
		t.Run(tc.name, func(t *testing.T) {
			plan := buildTriagePlan(tc.issue, rules)
			if tc.wantRule == "" {
				if plan != nil {
					t.Fatalf("buildTriagePlan() = rule %q, want nil", plan.Rule.Name)
				}
				return
			}
			if plan == nil {
				t.Fatalf("buildTriagePlan() = nil, want rule %q", tc.wantRule)
			}
			if plan.Rule.Name != tc.wantRule {
				t.Errorf("Rule.Name = %q, want %q", plan.Rule.Name, tc.wantRule)
			}
			if plan.NewTitle != tc.wantTitle {
				t.Errorf("NewTitle = %q, want %q", plan.NewTitle, tc.wantTitle)
			}
			if plan.AddLabel != tc.wantLabel {
				t.Errorf("AddLabel = %q, want %q", plan.AddLabel, tc.wantLabel)
			}
			if !reflect.DeepEqual(plan.AddAssignees, tc.wantAssignees) {
				t.Errorf("AddAssignees = %v, want %v", plan.AddAssignees, tc.wantAssignees)
			}
		})
	}
}

func TestRunAppliesUpdatesAndRespectsDryRun(t *testing.T) {
	rules := loadRepoRules(t)
	var patchedPayload map[string]any
	var addedLabels []string

	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		switch {
		case r.Method == http.MethodGet && r.URL.Path == "/repos/googleapis/google-cloud-java/issues/42":
			_ = json.NewEncoder(w).Encode(githubIssue{
				Number: 42,
				State:  "open",
				Title:  "NPE in google-cloud-firestore",
			})
		case r.Method == http.MethodPatch && r.URL.Path == "/repos/googleapis/google-cloud-java/issues/42":
			if err := json.NewDecoder(r.Body).Decode(&patchedPayload); err != nil {
				t.Fatalf("decode patch payload: %v", err)
			}
			w.WriteHeader(http.StatusOK)
			_, _ = w.Write([]byte(`{}`))
		case r.Method == http.MethodPost && r.URL.Path == "/repos/googleapis/google-cloud-java/issues/42/labels":
			var body struct {
				Labels []string `json:"labels"`
			}
			if err := json.NewDecoder(r.Body).Decode(&body); err != nil {
				t.Fatalf("decode labels payload: %v", err)
			}
			addedLabels = body.Labels
			w.WriteHeader(http.StatusOK)
			_, _ = w.Write([]byte(`[]`))
		default:
			t.Fatalf("unexpected request: %s %s", r.Method, r.URL.Path)
		}
	}))
	defer srv.Close()

	client := &githubClient{
		baseURL:    srv.URL,
		token:      "test-token",
		httpClient: srv.Client(),
	}

	var dryOut bytes.Buffer
	if err := run(context.Background(), client, "googleapis/google-cloud-java", 42, rules, true, &dryOut); err != nil {
		t.Fatalf("dry-run failed: %v", err)
	}
	if patchedPayload != nil || addedLabels != nil {
		t.Fatalf("dry-run performed mutations: patch=%v labels=%v", patchedPayload, addedLabels)
	}
	if !strings.Contains(dryOut.String(), "[DRY-RUN]") {
		t.Errorf("dry-run output = %q, want [DRY-RUN]", dryOut.String())
	}

	var liveOut bytes.Buffer
	if err := run(context.Background(), client, "googleapis/google-cloud-java", 42, rules, false, &liveOut); err != nil {
		t.Fatalf("live run failed: %v", err)
	}
	if got := patchedPayload["title"]; got != "[java-firestore] NPE in google-cloud-firestore" {
		t.Errorf("patched title = %v, want [java-firestore] NPE in google-cloud-firestore", got)
	}
	if got := patchedPayload["assignees"]; !reflect.DeepEqual(got, []any{"wu-hui"}) {
		t.Errorf("patched assignees = %v, want [wu-hui]", got)
	}
	if !reflect.DeepEqual(addedLabels, []string{"api: firestore"}) {
		t.Errorf("addedLabels = %v, want [api: firestore]", addedLabels)
	}
}

func TestResolveIssueNumber(t *testing.T) {
	dir := t.TempDir()
	eventFile := filepath.Join(dir, "event.json")
	if err := os.WriteFile(eventFile, []byte(`{"issue":{"number":15482}}`), 0o600); err != nil {
		t.Fatalf("write event file: %v", err)
	}

	if got, err := resolveIssueNumber(99, eventFile); err != nil || got != 99 {
		t.Fatalf("resolveIssueNumber(99, ...) = (%d, %v), want (99, nil)", got, err)
	}
	if got, err := resolveIssueNumber(0, eventFile); err != nil || got != 15482 {
		t.Fatalf("resolveIssueNumber(0, eventFile) = (%d, %v), want (15482, nil)", got, err)
	}
	if _, err := resolveIssueNumber(0, ""); err == nil {
		t.Fatal("resolveIssueNumber(0, \"\") = nil error, want error")
	}
}

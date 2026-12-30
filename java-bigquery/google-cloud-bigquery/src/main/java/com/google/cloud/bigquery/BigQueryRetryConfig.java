/*
 * Copyright 2021 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigquery;

import static com.google.common.base.Preconditions.checkNotNull;

import com.google.common.collect.ImmutableSet;

/**
 * Configures error-message and regular-expression retry rules for job creation, initial query
 * submission ({@link BigQuery.JobOption#bigQueryRetryConfig(BigQueryRetryConfig)}), and query
 * polling ({@link Job#waitFor(BigQueryRetryConfig, com.google.cloud.RetryOption...)}).
 *
 * <p>This class controls only which BigQuery error messages match. See {@link BigQueryOptions} for
 * retry timing, attempt limits, and how client-wide, per-call, and polling retry layers combine.
 *
 * <p>BigQuery surfaces some transient errors (such as rate limits) with non-5xx HTTP status codes
 * or inside job error payloads that default HTTP retries do not cover (see {@link
 * BigQueryException#isRetryable()} and <a
 * href="https://docs.cloud.google.com/bigquery/docs/errors">BigQuery error codes</a>). Job
 * creation, initial query submission, and query polling enable rate-limit rules from {@link
 * BigQueryErrorMessages} by default. Supplying a {@code BigQueryRetryConfig} replaces those
 * defaults.
 *
 * <p>Rules match case-insensitively against error message text rather than {@link
 * BigQueryError#getReason()}. Pass {@code BigQueryRetryConfig.newBuilder().build()} to disable
 * message-based retries on job creation or initial query submission, or to disable them in {@code
 * Job.waitFor()}'s outer polling loop (inner {@code jobs.getQueryResults} RPCs still retry
 * transient rate limits under {@link BigQueryOptions#getRetrySettings()}).
 *
 * @see BigQueryErrorMessages
 */
public class BigQueryRetryConfig {
  private final ImmutableSet<String> retriableErrorMessages;
  private final ImmutableSet<String> retriableRegExes;

  private BigQueryRetryConfig(Builder builder) {
    retriableErrorMessages = builder.retriableErrorMessages.build();
    retriableRegExes = builder.retriableRegExes.build();
  }

  /** Returns the configured error message substrings that trigger a retry. */
  public ImmutableSet<String> getRetriableErrorMessages() {
    return retriableErrorMessages;
  }

  /** Returns the configured full-string regular expression patterns that trigger a retry. */
  public ImmutableSet<String> getRetriableRegExes() {
    return retriableRegExes;
  }

  // BigQueryRetryConfig builder
  public static class Builder {
    private final ImmutableSet.Builder<String> retriableErrorMessages = ImmutableSet.builder();
    private final ImmutableSet.Builder<String> retriableRegExes = ImmutableSet.builder();

    private Builder() {}

    /**
     * Adds error message substrings to retry on using a case-insensitive substring match against
     * the exception or response error message text.
     */
    public final Builder retryOnMessage(String... errorMessages) {
      for (String errorMessage : errorMessages) {
        retriableErrorMessages.add(checkNotNull(errorMessage));
      }
      return this;
    }

    /**
     * Adds regular expression patterns to retry on. Both pattern and error message are lowercased
     * and matched against the full message via {@link java.util.regex.Pattern#matches(String,
     * CharSequence)}, so avoid uppercase escapes like {@code \D} or {@code \S}. Prefix with {@code
     * (?s)} (for example, {@code "(?s).*rate limit.*"}) when matching multiline HTTP error
     * messages.
     */
    public final Builder retryOnRegEx(String... regExPatterns) {
      for (String regExPattern : regExPatterns) {
        retriableRegExes.add(checkNotNull(regExPattern));
      }
      return this;
    }

    public BigQueryRetryConfig build() {
      return new BigQueryRetryConfig(this);
    }
  }

  public static Builder newBuilder() {
    return new Builder();
  }
}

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

/**
 * Error message substrings and regular expression patterns for use with {@link
 * BigQueryRetryConfig}.
 *
 * <p>BigQuery surfaces rate-limit and quota errors with varying phrasing across APIs, job types,
 * and resource limits (for example, {@code "Exceeded rate limits: ..."}, {@code "Job exceeded rate
 * limits: ..."}, or messages with variable text between keywords). Use substring constants for
 * known fixed error prefixes, and use {@link RetryRegExPatterns} when a single pattern is needed to
 * match multiple error-message variants whose exact wording differs.
 */
public class BigQueryErrorMessages {
  /**
   * Enabled by default on job creation and query job polling. Matches both transient API-level rate
   * limits and terminal job-level rate limits.
   */
  public static final String RATE_LIMIT_EXCEEDED_MSG =
      "Exceeded rate limits:"; // Error Message for RateLimitExceeded Error

  /**
   * Terminal job-level rate-limit error prefix. Avoid configuring this message on {@link
   * Job#waitFor(BigQueryRetryConfig, com.google.cloud.RetryOption...)}, because polling a failed
   * {@link JobId} again returns the same error.
   */
  public static final String JOB_RATE_LIMIT_EXCEEDED_MSG = "Job exceeded rate limits:";

  /** Regular expression patterns for use with {@link BigQueryRetryConfig.Builder#retryOnRegEx}. */
  public class RetryRegExPatterns {
    /** Pattern matching rate-limit error messages across lowercase single-line text. */
    public static final String RATE_LIMIT_EXCEEDED_REGEX = ".*exceed.*rate.*limit.*";
  }
}

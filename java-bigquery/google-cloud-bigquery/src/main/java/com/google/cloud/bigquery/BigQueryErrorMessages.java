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
 * and resource limits (for example, {@code "Exceeded rate limits: ..."} or {@code "Job exceeded
 * rate limits: ..."}). Use substring constants with {@link
 * BigQueryRetryConfig.Builder#retryOnMessage(String...)} for known fixed phrases, or supply a
 * full-string pattern to {@link BigQueryRetryConfig.Builder#retryOnRegEx(String...)} when matching
 * multiple error-message variants whose wording differs.
 */
public class BigQueryErrorMessages {
  /**
   * Rate-limit error substring enabled by default on job creation and query job polling.
   *
   * <p>Because {@link BigQueryRetryConfig} uses case-insensitive substring matching, this constant
   * matches both transient API-level rate limits ({@code "Exceeded rate limits: ..."}) and
   * job-level rate limits ({@code "Job exceeded rate limits: ..."}).
   */
  public static final String RATE_LIMIT_EXCEEDED_MSG =
      "Exceeded rate limits:"; // Error Message for RateLimitExceeded Error

  /**
   * Job-level rate-limit error prefix enabled by default on job creation.
   *
   * <p>For asynchronous jobs, a job-level rate-limit failure is terminal for that {@link JobId}.
   * Avoid configuring this constant on {@link Job#waitFor(BigQueryRetryConfig,
   * com.google.cloud.RetryOption...)}, because polling the failed {@link JobId} again returns the
   * same error. Note that omitting only this constant while keeping {@link
   * #RATE_LIMIT_EXCEEDED_MSG} still matches {@code "Job exceeded rate limits:"} via
   * case-insensitive substring matching.
   */
  public static final String JOB_RATE_LIMIT_EXCEEDED_MSG = "Job exceeded rate limits:";

  /**
   * Regular expression patterns for use with {@link
   * BigQueryRetryConfig.Builder#retryOnRegEx(String...)}.
   */
  public class RetryRegExPatterns {
    /**
     * Full-string pattern matching rate-limit error messages across lowercase single-line text.
     *
     * <p>Because {@link java.util.regex.Pattern#matches(String, CharSequence)} does not match line
     * terminators with {@code .} by default, this pattern matches single-line error messages (such
     * as {@code JobStatus.errorResult.message} or translated {@link BigQueryException} messages)
     * and does not match multiline HTTP exception messages such as {@code
     * GoogleJsonResponseException}. For custom patterns matching multiline HTTP errors, prefix the
     * pattern with {@code (?s)} (for example, {@code "(?s).*exceed.*rate.*limit.*"}).
     */
    public static final String RATE_LIMIT_EXCEEDED_REGEX = ".*exceed.*rate.*limit.*";
  }
}

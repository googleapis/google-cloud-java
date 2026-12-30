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
 * Error message substrings and regular expression patterns for {@link BigQueryRetryConfig}.
 *
 * <p>Use substring constants with {@link BigQueryRetryConfig.Builder#retryOnMessage(String...)} for
 * fixed phrases, or full-string patterns with {@link
 * BigQueryRetryConfig.Builder#retryOnRegEx(String...)} for variable wording.
 */
public class BigQueryErrorMessages {
  /**
   * Rate-limit substring enabled by default on job creation and query polling. Because matching is
   * a case-insensitive substring check, this matches both API-level ({@code "Exceeded rate
   * limits:"}) and job-level ({@code "Job exceeded rate limits:"}) rate limits.
   */
  public static final String RATE_LIMIT_EXCEEDED_MSG =
      "Exceeded rate limits:"; // Error Message for RateLimitExceeded Error

  /**
   * Job-level rate-limit prefix enabled by default on job creation. A job-level failure is terminal
   * for that {@link JobId}. Avoid adding this to {@link Job#waitFor(BigQueryRetryConfig,
   * com.google.cloud.RetryOption...)}, and note that {@link #RATE_LIMIT_EXCEEDED_MSG} also matches
   * it by substring.
   */
  public static final String JOB_RATE_LIMIT_EXCEEDED_MSG = "Job exceeded rate limits:";

  /**
   * Regular expression patterns for {@link BigQueryRetryConfig.Builder#retryOnRegEx(String...)}.
   */
  public class RetryRegExPatterns {
    /**
     * Full-string pattern matching single-line lowercase rate-limit messages. Because {@code .}
     * does not match newlines by default, this does not match multiline HTTP exception messages.
     * Prefix custom patterns with {@code (?s)} to match across newlines.
     */
    public static final String RATE_LIMIT_EXCEEDED_REGEX = ".*exceed.*rate.*limit.*";
  }
}

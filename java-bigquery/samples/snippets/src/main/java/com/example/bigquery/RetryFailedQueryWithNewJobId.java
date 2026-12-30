/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.bigquery;

// [START bigquery_retry_failed_query_with_new_job_id]
import com.google.cloud.RetryOption;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.JobOption;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.BigQueryRetryConfig;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobId;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatus;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.TableResult;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

// Sample demonstrating application-level recovery when a query job fails during execution.
//
// When to use this sample:
// - A query job was created, executed in BigQuery, and finished with a transient error (such as
//   "backendError", "internalError", "jobBackendError", or "jobRateLimitExceeded").
//
// Key distinction: Once a BigQuery job finishes with an error, its JobId is terminal and cannot be
// re-executed. Retrying waitFor() on the failed Job never recovers it. Instead, inspect
// BigQueryException.getReason(), back off with jitter, and submit a brand-new JobId.
public class RetryFailedQueryWithNewJobId {

  private static final Set<String> TRANSIENT_ERROR_REASONS =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  "backendError",
                  "internalError",
                  "jobBackendError",
                  "jobInternalError",
                  "rateLimitExceeded",
                  "jobRateLimitExceeded")));

  public static void main(String[] args) {
    // TODO(developer): Replace this query before running the sample.
    String query =
        "SELECT name, gender, SUM(number) AS total FROM "
            + "`bigquery-public-data.usa_names.usa_1910_2013` GROUP BY "
            + "name, gender ORDER BY total DESC LIMIT 10";
    retryFailedQueryWithNewJobId(query);
  }

  public static void retryFailedQueryWithNewJobId(String query) {
    // Initialize client that will be used to send requests. This client only needs to be created
    // once, and can be reused for multiple requests.
    BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();
    QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();

    int maxAttempts = 5;
    long deadlineNanos = System.nanoTime() + Duration.ofMinutes(2).toNanos();
    long backoffMillis = 1_000L;
    long maxBackoffMillis = 16_000L;

    // Disable outer waitFor() message retries so a terminally failed job stops polling promptly
    // and returns control to this loop.
    BigQueryRetryConfig noOuterMessageRetries = BigQueryRetryConfig.newBuilder().build();

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      long remainingMillis = Duration.ofNanos(deadlineNanos - System.nanoTime()).toMillis();
      if (remainingMillis <= 0) {
        System.out.println("Query retry deadline exceeded.");
        return;
      }

      // 1. Generate a brand-new JobId for every attempt. Failed JobIds are terminal in BigQuery.
      // For queries outside "US" or "EU", also set .setLocation("your-location") on JobId.
      JobId attemptJobId = JobId.of();

      try {
        // 2. Submit this attempt with maxAttempts(1) so the outer loop owns the total retry budget
        // instead of stacking nested client retries on top of application retries.
        Job queryJob =
            bigquery.create(
                JobInfo.of(attemptJobId, queryConfig),
                JobOption.retryOptions(
                    RetryOption.maxAttempts(1),
                    RetryOption.totalTimeoutDuration(Duration.ofMillis(remainingMillis))));

        // 3. Poll within the remaining overall deadline. For query jobs, waitFor() returns a
        // still-running Job when totalTimeoutDuration expires, so check DONE and cancel on timeout.
        Job completedJob =
            queryJob.waitFor(
                noOuterMessageRetries,
                RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
                RetryOption.maxRetryDelayDuration(Duration.ofSeconds(10)),
                RetryOption.totalTimeoutDuration(Duration.ofMillis(remainingMillis)));

        if (completedJob == null) {
          System.out.println("Job no longer exists.");
          return;
        }
        if (!JobStatus.State.DONE.equals(completedJob.getStatus().getState())) {
          try {
            completedJob.cancel();
            System.out.println("Job did not finish within the deadline and was cancelled.");
          } catch (BigQueryException cancelException) {
            System.out.printf(
                "Job did not finish within the deadline and cancel failed: %s%n",
                cancelException.getMessage());
          }
          return;
        }

        TableResult results = completedJob.getQueryResults();
        results
            .iterateAll()
            .forEach(
                row ->
                    System.out.printf(
                        "name: %s, gender: %s, total: %d%n",
                        row.get("name").getStringValue(),
                        row.get("gender").getStringValue(),
                        row.get("total").getLongValue()));
        System.out.println("Query ran successfully with resubmission retry handling.");
        return;
      } catch (BigQueryException e) {
        // 4. Separate transient failures (retry with a new JobId) from permanent errors (stop now).
        boolean isLastAttempt = attempt == maxAttempts;
        if (!isTransientFailure(e) || isLastAttempt) {
          System.out.printf(
              "Query failed permanently (attempt=%d, jobId=%s, code=%d, reason=%s): %s%n",
              attempt, attemptJobId.getJob(), e.getCode(), e.getReason(), e);
          return;
        }

        System.out.printf(
            "Attempt %d (jobId=%s) failed with transient reason=%s. Resubmitting with a new"
                + " JobId.%n",
            attempt, attemptJobId.getJob(), e.getReason());

        long remainingBeforeSleep = Duration.ofNanos(deadlineNanos - System.nanoTime()).toMillis();
        long sleepMillis = ThreadLocalRandom.current().nextLong(backoffMillis + 1);
        if (sleepMillis >= remainingBeforeSleep) {
          System.out.println("Query retry deadline exceeded before next backoff attempt.");
          return;
        }
        try {
          Thread.sleep(sleepMillis);
        } catch (InterruptedException interrupted) {
          Thread.currentThread().interrupt();
          System.out.println("Query retry backoff was interrupted \n" + interrupted);
          return;
        }
        backoffMillis = Math.min(backoffMillis * 2, maxBackoffMillis);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        System.out.println("Query was interrupted \n" + e);
        return;
      }
    }
  }

  private static boolean isTransientFailure(BigQueryException e) {
    // BigQuery often surfaces transient rate-limit errors with HTTP 403 or 400 and job execution
    // errors with code 0, so inspect e.getReason() alongside e.isRetryable() and HTTP 429.
    if (e.isRetryable() || e.getCode() == 429) {
      return true;
    }
    String reason = e.getReason();
    return reason != null && TRANSIENT_ERROR_REASONS.contains(reason);
  }
}
// [END bigquery_retry_failed_query_with_new_job_id]

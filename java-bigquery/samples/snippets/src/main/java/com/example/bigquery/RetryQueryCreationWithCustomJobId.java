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

// [START bigquery_retry_query_creation_with_custom_job_id]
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
import java.util.UUID;

// Sample demonstrating idempotent job creation retries using a single caller-generated JobId.
//
// When to use this sample:
// - You want bigquery.create() transport retries to avoid launching duplicate jobs (important for
//   DML or write-append queries where a dropped HTTP response might hide a job that was created).
//
// Key distinction: When JobId is omitted, bigquery.create() generates a new random JobId on each
// retry. Supplying one custom JobId forces creation retries to reuse that exact JobId and recover
// automatically from HTTP 409 "Already Exists" (for jobs created within the past 24 hours).
// Unlike RetryFailedQueryWithNewJobId, this only deduplicates job creation. If the job runs and
// fails during execution, generate a brand-new JobId before resubmitting.
public class RetryQueryCreationWithCustomJobId {

  public static void main(String[] args) {
    // TODO(developer): Replace this query before running the sample.
    String query =
        "SELECT name, gender, SUM(number) AS total FROM "
            + "`bigquery-public-data.usa_names.usa_1910_2013` GROUP BY "
            + "name, gender ORDER BY total DESC LIMIT 10";
    retryQueryCreationWithCustomJobId(query);
  }

  public static void retryQueryCreationWithCustomJobId(String query) {
    try {
      // Initialize client that will be used to send requests. This client only needs to be created
      // once, and can be reused for multiple requests.
      BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();

      QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();

      // 1. Generate ONE client-owned JobId before calling bigquery.create().
      // All creation retries reuse this exact JobId so BigQuery will not create duplicate jobs.
      // For jobs outside "US" or "EU", also call .setLocation("your-location") on JobId.
      JobId customJobId =
          JobId.newBuilder().setJob("idempotent_query_" + UUID.randomUUID()).build();

      // 2. Submit with the custom JobId and bounded creation retries.
      // Passing an empty BigQueryRetryConfig disables message-based retries on create() so
      // creation fails fast on rate-limit payloads rather than reusing the same JobId against a
      // job that already reached a terminal error, while transport retries still reuse customJobId.
      BigQueryRetryConfig noMessageRetries = BigQueryRetryConfig.newBuilder().build();
      Job queryJob =
          bigquery.create(
              JobInfo.of(customJobId, queryConfig),
              JobOption.bigQueryRetryConfig(noMessageRetries),
              JobOption.retryOptions(
                  RetryOption.maxAttempts(5),
                  RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
                  RetryOption.totalTimeoutDuration(Duration.ofSeconds(30))));

      // 3. Poll until completion using bounded wait options.
      Job completedJob =
          queryJob.waitFor(
              noMessageRetries,
              RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
              RetryOption.maxRetryDelayDuration(Duration.ofSeconds(10)),
              RetryOption.totalTimeoutDuration(Duration.ofMinutes(5)));

      if (completedJob == null) {
        System.out.println("Job no longer exists.");
        return;
      }
      if (!JobStatus.State.DONE.equals(completedJob.getStatus().getState())) {
        System.out.println("Job did not finish within the wait timeout.");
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
      System.out.printf(
          "Query job %s ran successfully with custom JobId creation retry configuration.%n",
          completedJob.getJobId().getJob());
    } catch (BigQueryException e) {
      // 4. Custom JobId deduplication applies only while creating the job. If the job ran and
      // failed during execution, its JobId is terminal and cannot be reused. Generate a brand-new
      // JobId before calling bigquery.create() again (see RetryFailedQueryWithNewJobId).
      System.out.printf("Query did not run (reason=%s): %s%n", e.getReason(), e);
    } catch (InterruptedException e) {
      System.out.println("Query was interrupted \n" + e.toString());
      Thread.currentThread().interrupt();
    }
  }
}
// [END bigquery_retry_query_creation_with_custom_job_id]

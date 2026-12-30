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

// [START bigquery_query_job_retry_config]
import com.google.cloud.RetryOption;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.JobOption;
import com.google.cloud.bigquery.BigQueryErrorMessages;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.BigQueryRetryConfig;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.JobStatus;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.TableResult;
import java.time.Duration;

// Sample to configure BigQueryRetryConfig and RetryOption for creating and polling a query job.
public class QueryJobRetryConfig {

  public static void main(String[] args) {
    // TODO(developer): Replace this query before running the sample.
    String query =
        "SELECT name, gender, SUM(number) AS total FROM "
            + "`bigquery-public-data.usa_names.usa_1910_2013` GROUP BY "
            + "name, gender ORDER BY total DESC LIMIT 10";
    queryJobRetryConfig(query);
  }

  public static void queryJobRetryConfig(String query) {
    try {
      // Initialize client that will be used to send requests. This client only needs to be created
      // once, and can be reused for multiple requests.
      BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();

      QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();

      // By default, bigquery.create() retries rate-limit errors using BigQueryErrorMessages
      // defaults under BigQueryOptions.getRetrySettings(). Passing JobOption.bigQueryRetryConfig()
      // replaces those default message rules. Include "(?s)" in custom regex patterns so "."
      // matches across multiline HTTP error responses, or pass
      // BigQueryRetryConfig.newBuilder().build() to disable message-based retries on job creation.
      // Omitting an explicit JobId lets the client generate a new JobId on each retry attempt.
      BigQueryRetryConfig createRetryConfig =
          BigQueryRetryConfig.newBuilder()
              .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
              .retryOnRegEx("(?s).*exceed.*rate.*limit.*")
              .build();
      // Submit via create() + waitFor() rather than bigquery.query() when you need per-call
      // control over creation and polling retry bounds (bigquery.query() ignores JobOption retry
      // settings on the fast path and uses a 12-hour polling default).
      Job queryJob =
          bigquery.create(
              JobInfo.of(queryConfig),
              JobOption.bigQueryRetryConfig(createRetryConfig),
              JobOption.retryOptions(
                  RetryOption.maxAttempts(5),
                  RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
                  RetryOption.totalTimeoutDuration(Duration.ofSeconds(30))));

      // Disable message-based retries in waitFor()'s outer 12-hour polling loop and bound total
      // wait time so a terminally failed query job stops polling instead of waiting up to 12 hours.
      // Individual jobs.getQueryResults RPCs inside waitFor() still retry transient rate limits
      // under BigQueryOptions.getRetrySettings() (up to 6 attempts or 50 seconds by default).
      BigQueryRetryConfig waitRetryConfig = BigQueryRetryConfig.newBuilder().build();
      Job completedJob =
          queryJob.waitFor(
              waitRetryConfig,
              RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
              RetryOption.maxRetryDelayDuration(Duration.ofSeconds(10)),
              RetryOption.totalTimeoutDuration(Duration.ofMinutes(5)));

      if (completedJob == null) {
        System.out.println("Job no longer exists.");
        return;
      }
      if (!JobStatus.State.DONE.equals(completedJob.getStatus().getState())) {
        // Query waitFor() returns a still-running Job when totalTimeoutDuration expires.
        // The job continues running in BigQuery unless you call completedJob.cancel().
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
      System.out.println("Query ran successfully with retry configuration.");
    } catch (BigQueryException e) {
      // Inspect e.getReason() to distinguish transient execution failures (such as
      // "jobRateLimitExceeded" or "backendError") from permanent errors. For transient failures,
      // back off and resubmit the query with a new JobId rather than polling the failed job again.
      System.out.printf("Query did not run (reason=%s): %s%n", e.getReason(), e);
    } catch (InterruptedException e) {
      System.out.println("Query was interrupted \n" + e.toString());
      Thread.currentThread().interrupt();
    }
  }
}
// [END bigquery_query_job_retry_config]

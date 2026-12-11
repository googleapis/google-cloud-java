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

      // Retry rate-limit errors during job creation with bounded attempts and timeout.
      // Omitting an explicit JobId lets the client generate a new JobId on each retry.
      BigQueryRetryConfig createRetryConfig =
          BigQueryRetryConfig.newBuilder()
              .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
              .build();
      Job queryJob =
          bigquery.create(
              JobInfo.of(queryConfig),
              JobOption.bigQueryRetryConfig(createRetryConfig),
              JobOption.retryOptions(
                  RetryOption.maxAttempts(5),
                  RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
                  RetryOption.totalTimeoutDuration(Duration.ofSeconds(30))));

      // Disable message-based retries on waitFor() and bound the wait timeout so a terminally
      // failed query job fails promptly instead of polling the same JobId for up to 12 hours.
      BigQueryRetryConfig waitRetryConfig = BigQueryRetryConfig.newBuilder().build();
      Job completedJob =
          queryJob.waitFor(
              waitRetryConfig,
              RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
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
          .forEach(row ->
              System.out.printf(
                  "name: %s, gender: %s, total: %d%n",
                  row.get("name").getStringValue(),
                  row.get("gender").getStringValue(),
                  row.get("total").getLongValue()));
      System.out.println("Query ran successfully with retry configuration.");
    } catch (BigQueryException e) {
      // For transient job execution rate-limit failures, back off and resubmit with a new JobId.
      System.out.println("Query did not run \n" + e.toString());
    } catch (InterruptedException e) {
      System.out.println("Query was interrupted \n" + e.toString());
      Thread.currentThread().interrupt();
    }
  }
}
// [END bigquery_query_job_retry_config]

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

// [START bigquery_retry_load_job_with_timeout]
import com.google.api.gax.retrying.PollException;
import com.google.cloud.RetryOption;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQuery.JobOption;
import com.google.cloud.bigquery.BigQueryErrorMessages;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.BigQueryRetryConfig;
import com.google.cloud.bigquery.CsvOptions;
import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.Job;
import com.google.cloud.bigquery.JobInfo;
import com.google.cloud.bigquery.LoadJobConfiguration;
import com.google.cloud.bigquery.Schema;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.TableId;
import java.time.Duration;

// Sample demonstrating creation retries and wait-timeout handling for non-query (load) jobs.
//
// When to use this sample:
// - You are running a load, copy, or extract job rather than a query job.
//
// Key distinctions from query jobs:
// 1. bigquery.create() accepts JobOption.bigQueryRetryConfig() and JobOption.retryOptions() for
//    all job types, including load, copy, and extract jobs.
// 2. loadJob.waitFor() ignores BigQueryRetryConfig and polls jobs.get using RetryOption only.
// 3. When totalTimeoutDuration expires on a non-query job, waitFor() throws BigQueryException
//    wrapping PollException (unlike query jobs, which return a still-running Job).
public class RetryLoadJobWithTimeout {

  public static void main(String[] args) {
    // TODO(developer): Replace these variables before running the sample.
    String datasetName = "MY_DATASET_NAME";
    String tableName = "MY_TABLE_NAME";
    String sourceUri = "gs://cloud-samples-data/bigquery/us-states/us-states.csv";
    Schema schema =
        Schema.of(
            Field.of("name", StandardSQLTypeName.STRING),
            Field.of("post_abbr", StandardSQLTypeName.STRING));
    retryLoadJobWithTimeout(datasetName, tableName, sourceUri, schema);
  }

  public static void retryLoadJobWithTimeout(
      String datasetName, String tableName, String sourceUri, Schema schema) {
    Job loadJob = null;
    try {
      // Initialize client that will be used to send requests. This client only needs to be created
      // once, and can be reused for multiple requests.
      BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();

      CsvOptions csvOptions = CsvOptions.newBuilder().setSkipLeadingRows(1).build();
      TableId tableId = TableId.of(datasetName, tableName);
      LoadJobConfiguration loadConfig =
          LoadJobConfiguration.newBuilder(tableId, sourceUri, csvOptions).setSchema(schema).build();

      // 1. Configure creation retries on bigquery.create(). Passing JobOption.bigQueryRetryConfig()
      // replaces the default rate-limit rules from BigQueryErrorMessages (prefix regexes with
      // "(?s)" to match multiline HTTP error messages).
      BigQueryRetryConfig createRetryConfig =
          BigQueryRetryConfig.newBuilder()
              .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
              .retryOnRegEx("(?s).*exceed.*rate.*limit.*")
              .build();
      loadJob =
          bigquery.create(
              JobInfo.of(loadConfig),
              JobOption.bigQueryRetryConfig(createRetryConfig),
              JobOption.retryOptions(
                  RetryOption.maxAttempts(5),
                  RetryOption.initialRetryDelayDuration(Duration.ofSeconds(1)),
                  RetryOption.totalTimeoutDuration(Duration.ofSeconds(30))));

      // 2. Poll completion using RetryOption only (non-query waitFor() ignores
      // BigQueryRetryConfig). If totalTimeoutDuration expires before the load finishes, waitFor()
      // throws BigQueryException wrapping PollException instead of returning a running Job.
      Job completedJob =
          loadJob.waitFor(
              RetryOption.initialRetryDelayDuration(Duration.ofSeconds(2)),
              RetryOption.maxRetryDelayDuration(Duration.ofSeconds(10)),
              RetryOption.totalTimeoutDuration(Duration.ofMinutes(5)));

      if (completedJob == null) {
        System.out.println("Load job no longer exists.");
        return;
      }

      System.out.println("Load job completed successfully with retry configuration.");
    } catch (BigQueryException e) {
      // 3. Distinguish a non-query waitFor() timeout (PollException) from a job execution or RPC
      // failure. The timed-out load job continues running in BigQuery unless you cancel it.
      if (loadJob != null && e.getCause() instanceof PollException) {
        try {
          loadJob.cancel();
          System.out.println("Load job did not finish within the wait timeout and was cancelled.");
        } catch (BigQueryException cancelException) {
          System.out.printf(
              "Load job did not finish within the wait timeout and cancel failed: %s%n",
              cancelException.getMessage());
        }
        return;
      }
      // For transient execution errors, back off and resubmit the load with a brand-new JobId.
      System.out.printf("Load job did not complete (reason=%s): %s%n", e.getReason(), e);
    } catch (InterruptedException e) {
      System.out.println("Load job wait was interrupted \n" + e.toString());
      Thread.currentThread().interrupt();
    }
  }
}
// [END bigquery_retry_load_job_with_timeout]

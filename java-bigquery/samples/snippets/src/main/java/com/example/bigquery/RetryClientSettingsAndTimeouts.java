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

// [START bigquery_retry_client_settings_and_timeouts]
import com.google.api.gax.retrying.RetrySettings;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.http.HttpTransportOptions;
import java.time.Duration;

// Sample demonstrating client-wide retry bounds and per-attempt HTTP socket timeouts.
//
// When to use this sample:
// - You want every RPC on a BigQuery client to inherit custom retry limits and backoff defaults.
// - You need to cap how long a single hanging HTTP request can wait on the socket.
//
// Key distinction: RetrySettings.totalTimeoutDuration is checked between retry attempts and does
// not interrupt an in-flight HTTP read. Configure both RetrySettings and HttpTransportOptions on
// BigQueryOptions.
public class RetryClientSettingsAndTimeouts {

  public static void main(String[] args) {
    // TODO(developer): Replace this query before running the sample.
    String query =
        "SELECT name, gender, SUM(number) AS total FROM "
            + "`bigquery-public-data.usa_names.usa_1910_2013` GROUP BY "
            + "name, gender ORDER BY total DESC LIMIT 10";
    retryClientSettingsAndTimeouts(query);
  }

  public static void retryClientSettingsAndTimeouts(String query) {
    try {
      // 1. Configure client-wide retry attempts, exponential backoff, and overall retry window.
      // These defaults apply to bigquery.query(), inner jobs.getQueryResults RPCs during
      // Job.waitFor(), and serve as the base settings merged with JobOption.retryOptions().
      RetrySettings clientRetrySettings =
          RetrySettings.newBuilder()
              .setMaxAttempts(5)
              .setInitialRetryDelayDuration(Duration.ofSeconds(1))
              .setRetryDelayMultiplier(2.0)
              .setMaxRetryDelayDuration(Duration.ofSeconds(16))
              .setTotalTimeoutDuration(Duration.ofSeconds(45))
              .build();

      // 2. Bound per-attempt HTTP connect and read timeouts independently of RetrySettings
      // (overrides BigQueryOptions.getDefaultHttpTransportOptions()).
      HttpTransportOptions httpTimeouts =
          HttpTransportOptions.newBuilder()
              .setConnectTimeout(20_000)
              .setReadTimeout(30_000)
              .build();

      // 3. Build one reusable BigQuery client with both client-wide retry settings and socket
      // timeouts applied.
      BigQuery bigquery =
          BigQueryOptions.newBuilder()
              .setRetrySettings(clientRetrySettings)
              .setTransportOptions(httpTimeouts)
              .build()
              .getService();

      // 4. Subsequent RPCs on this client inherit both RetrySettings and HttpTransportOptions.
      QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();
      TableResult results = bigquery.query(queryConfig);

      results
          .iterateAll()
          .forEach(
              row ->
                  System.out.printf(
                      "name: %s, gender: %s, total: %d%n",
                      row.get("name").getStringValue(),
                      row.get("gender").getStringValue(),
                      row.get("total").getLongValue()));
      System.out.println("Query ran successfully with client retry settings and HTTP timeouts.");
    } catch (BigQueryException e) {
      System.out.printf("Query did not run (reason=%s): %s%n", e.getReason(), e);
    } catch (InterruptedException e) {
      System.out.println("Query was interrupted \n" + e.toString());
      Thread.currentThread().interrupt();
    }
  }
}
// [END bigquery_retry_client_settings_and_timeouts]

/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.dataproc.v1.samples;

// [START dataproc_v1_generated_BatchController_SearchSparkApplicationExecutors_Paged_async]
import com.google.cloud.dataproc.v1.BatchControllerClient;
import com.google.cloud.dataproc.v1.BatchName;
import com.google.cloud.dataproc.v1.ExecutorStatus;
import com.google.cloud.dataproc.v1.ExecutorSummary;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse;
import com.google.cloud.dataproc.v1.SparkApplicationName;
import com.google.common.base.Strings;

public class AsyncSearchSparkApplicationExecutorsPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchSparkApplicationExecutorsPaged();
  }

  public static void asyncSearchSparkApplicationExecutorsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
      SearchSparkApplicationExecutorsRequest request =
          SearchSparkApplicationExecutorsRequest.newBuilder()
              .setName(
                  SparkApplicationName.ofProjectLocationBatchApplicationName(
                          "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
                      .toString())
              .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
              .setExecutorStatus(ExecutorStatus.forNumber(0))
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        SearchSparkApplicationExecutorsResponse response =
            batchControllerClient.searchSparkApplicationExecutorsCallable().call(request);
        for (ExecutorSummary element : response.getSparkApplicationExecutorsList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END dataproc_v1_generated_BatchController_SearchSparkApplicationExecutors_Paged_async]

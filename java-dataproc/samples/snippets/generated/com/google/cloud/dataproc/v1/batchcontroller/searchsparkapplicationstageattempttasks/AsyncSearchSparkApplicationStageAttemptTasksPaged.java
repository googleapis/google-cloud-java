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

// [START dataproc_v1_generated_BatchController_SearchSparkApplicationStageAttemptTasks_Paged_async]
import com.google.cloud.dataproc.v1.BatchControllerClient;
import com.google.cloud.dataproc.v1.BatchName;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest;
import com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse;
import com.google.cloud.dataproc.v1.SparkApplicationName;
import com.google.cloud.dataproc.v1.TaskData;
import com.google.common.base.Strings;

public class AsyncSearchSparkApplicationStageAttemptTasksPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchSparkApplicationStageAttemptTasksPaged();
  }

  public static void asyncSearchSparkApplicationStageAttemptTasksPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
      SearchSparkApplicationStageAttemptTasksRequest request =
          SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
              .setName(
                  SparkApplicationName.ofProjectLocationBatchApplicationName(
                          "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
                      .toString())
              .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
              .setStageId(1306191356)
              .setStageAttemptId(1371338670)
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        SearchSparkApplicationStageAttemptTasksResponse response =
            batchControllerClient.searchSparkApplicationStageAttemptTasksCallable().call(request);
        for (TaskData element : response.getSparkApplicationStageAttemptTasksList()) {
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
// [END dataproc_v1_generated_BatchController_SearchSparkApplicationStageAttemptTasks_Paged_async]

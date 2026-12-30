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

package com.google.cloud.tasks.v2beta3.samples;

// [START cloudtasks_v2beta3_generated_CloudTasks_BatchDeleteTasks_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.tasks.v2beta3.BatchDeleteTasksMetadata;
import com.google.cloud.tasks.v2beta3.BatchDeleteTasksRequest;
import com.google.cloud.tasks.v2beta3.CloudTasksClient;
import com.google.cloud.tasks.v2beta3.QueueName;
import com.google.protobuf.Empty;
import java.util.ArrayList;

public class AsyncBatchDeleteTasksLRO {

  public static void main(String[] args) throws Exception {
    asyncBatchDeleteTasksLRO();
  }

  public static void asyncBatchDeleteTasksLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CloudTasksClient cloudTasksClient = CloudTasksClient.create()) {
      BatchDeleteTasksRequest request =
          BatchDeleteTasksRequest.newBuilder()
              .setParent(QueueName.of("[PROJECT]", "[LOCATION]", "[QUEUE]").toString())
              .addAllNames(new ArrayList<String>())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<Empty, BatchDeleteTasksMetadata> future =
          cloudTasksClient.batchDeleteTasksOperationCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END cloudtasks_v2beta3_generated_CloudTasks_BatchDeleteTasks_LRO_async]

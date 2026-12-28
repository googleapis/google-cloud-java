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

package com.google.cloud.securesourcemanager.v1.samples;

// [START securesourcemanager_v1_generated_SecureSourceManager_BatchCreatePullRequestComments_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.securesourcemanager.v1.BatchCreatePullRequestCommentsRequest;
import com.google.cloud.securesourcemanager.v1.BatchCreatePullRequestCommentsResponse;
import com.google.cloud.securesourcemanager.v1.CreatePullRequestCommentRequest;
import com.google.cloud.securesourcemanager.v1.OperationMetadata;
import com.google.cloud.securesourcemanager.v1.PullRequestName;
import com.google.cloud.securesourcemanager.v1.SecureSourceManagerClient;
import java.util.ArrayList;

public class AsyncBatchCreatePullRequestCommentsLRO {

  public static void main(String[] args) throws Exception {
    asyncBatchCreatePullRequestCommentsLRO();
  }

  public static void asyncBatchCreatePullRequestCommentsLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SecureSourceManagerClient secureSourceManagerClient = SecureSourceManagerClient.create()) {
      BatchCreatePullRequestCommentsRequest request =
          BatchCreatePullRequestCommentsRequest.newBuilder()
              .setParent(
                  PullRequestName.of("[PROJECT]", "[LOCATION]", "[REPOSITORY]", "[PULL_REQUEST]")
                      .toString())
              .addAllRequests(new ArrayList<CreatePullRequestCommentRequest>())
              .build();
      OperationFuture<BatchCreatePullRequestCommentsResponse, OperationMetadata> future =
          secureSourceManagerClient
              .batchCreatePullRequestCommentsOperationCallable()
              .futureCall(request);
      // Do something.
      BatchCreatePullRequestCommentsResponse response = future.get();
    }
  }
}
// [END securesourcemanager_v1_generated_SecureSourceManager_BatchCreatePullRequestComments_LRO_async]

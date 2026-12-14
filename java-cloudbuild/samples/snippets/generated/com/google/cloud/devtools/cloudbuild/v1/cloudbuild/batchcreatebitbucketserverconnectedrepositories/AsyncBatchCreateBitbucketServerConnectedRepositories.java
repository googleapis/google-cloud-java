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

package com.google.cloud.devtools.cloudbuild.v1.samples;

// [START cloudbuild_v1_generated_CloudBuild_BatchCreateBitbucketServerConnectedRepositories_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest;
import com.google.cloudbuild.v1.BitbucketServerConfigName;
import com.google.cloudbuild.v1.CreateBitbucketServerConnectedRepositoryRequest;
import com.google.longrunning.Operation;
import java.util.ArrayList;

public class AsyncBatchCreateBitbucketServerConnectedRepositories {

  public static void main(String[] args) throws Exception {
    asyncBatchCreateBitbucketServerConnectedRepositories();
  }

  public static void asyncBatchCreateBitbucketServerConnectedRepositories() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CloudBuildClient cloudBuildClient = CloudBuildClient.create()) {
      BatchCreateBitbucketServerConnectedRepositoriesRequest request =
          BatchCreateBitbucketServerConnectedRepositoriesRequest.newBuilder()
              .setParent(
                  BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
              .addAllRequests(new ArrayList<CreateBitbucketServerConnectedRepositoryRequest>())
              .build();
      ApiFuture<Operation> future =
          cloudBuildClient
              .batchCreateBitbucketServerConnectedRepositoriesCallable()
              .futureCall(request);
      // Do something.
      Operation response = future.get();
    }
  }
}
// [END cloudbuild_v1_generated_CloudBuild_BatchCreateBitbucketServerConnectedRepositories_async]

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

package com.google.cloud.apihub.v1.samples;

// [START apihub_v1_generated_ApiHub_ConfigureAndDeployServer_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.apihub.v1.ApiHubClient;
import com.google.cloud.apihub.v1.ConfigureAndDeployServerRequest;
import com.google.cloud.apihub.v1.ConfigureAndDeployServerResponse;
import com.google.cloud.apihub.v1.LocationName;
import com.google.cloud.apihub.v1.OperationMetadata;

public class AsyncConfigureAndDeployServerLRO {

  public static void main(String[] args) throws Exception {
    asyncConfigureAndDeployServerLRO();
  }

  public static void asyncConfigureAndDeployServerLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ApiHubClient apiHubClient = ApiHubClient.create()) {
      ConfigureAndDeployServerRequest request =
          ConfigureAndDeployServerRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .build();
      OperationFuture<ConfigureAndDeployServerResponse, OperationMetadata> future =
          apiHubClient.configureAndDeployServerOperationCallable().futureCall(request);
      // Do something.
      ConfigureAndDeployServerResponse response = future.get();
    }
  }
}
// [END apihub_v1_generated_ApiHub_ConfigureAndDeployServer_LRO_async]

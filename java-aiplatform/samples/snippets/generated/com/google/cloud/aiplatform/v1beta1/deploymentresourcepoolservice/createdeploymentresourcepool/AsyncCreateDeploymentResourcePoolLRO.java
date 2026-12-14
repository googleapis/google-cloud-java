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

package com.google.cloud.aiplatform.v1beta1.samples;

// [START aiplatform_v1beta1_generated_DeploymentResourcePoolService_CreateDeploymentResourcePool_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.aiplatform.v1beta1.CreateDeploymentResourcePoolOperationMetadata;
import com.google.cloud.aiplatform.v1beta1.CreateDeploymentResourcePoolRequest;
import com.google.cloud.aiplatform.v1beta1.DeploymentResourcePool;
import com.google.cloud.aiplatform.v1beta1.DeploymentResourcePoolServiceClient;
import com.google.cloud.aiplatform.v1beta1.LocationName;

public class AsyncCreateDeploymentResourcePoolLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateDeploymentResourcePoolLRO();
  }

  public static void asyncCreateDeploymentResourcePoolLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DeploymentResourcePoolServiceClient deploymentResourcePoolServiceClient =
        DeploymentResourcePoolServiceClient.create()) {
      CreateDeploymentResourcePoolRequest request =
          CreateDeploymentResourcePoolRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setDeploymentResourcePool(DeploymentResourcePool.newBuilder().build())
              .setDeploymentResourcePoolId("deploymentResourcePoolId1805697578")
              .build();
      OperationFuture<DeploymentResourcePool, CreateDeploymentResourcePoolOperationMetadata>
          future =
              deploymentResourcePoolServiceClient
                  .createDeploymentResourcePoolOperationCallable()
                  .futureCall(request);
      // Do something.
      DeploymentResourcePool response = future.get();
    }
  }
}
// [END aiplatform_v1beta1_generated_DeploymentResourcePoolService_CreateDeploymentResourcePool_LRO_async]

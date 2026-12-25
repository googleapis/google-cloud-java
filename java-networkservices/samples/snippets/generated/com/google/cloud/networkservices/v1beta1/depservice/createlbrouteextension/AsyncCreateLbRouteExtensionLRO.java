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

package com.google.cloud.networkservices.v1beta1.samples;

// [START networkservices_v1beta1_generated_DepService_CreateLbRouteExtension_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.networkservices.v1beta1.CreateLbRouteExtensionRequest;
import com.google.cloud.networkservices.v1beta1.DepServiceClient;
import com.google.cloud.networkservices.v1beta1.LbRouteExtension;
import com.google.cloud.networkservices.v1beta1.LocationName;
import com.google.cloud.networkservices.v1beta1.OperationMetadata;

public class AsyncCreateLbRouteExtensionLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateLbRouteExtensionLRO();
  }

  public static void asyncCreateLbRouteExtensionLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DepServiceClient depServiceClient = DepServiceClient.create()) {
      CreateLbRouteExtensionRequest request =
          CreateLbRouteExtensionRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setLbRouteExtensionId("lbRouteExtensionId-1336830649")
              .setLbRouteExtension(LbRouteExtension.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<LbRouteExtension, OperationMetadata> future =
          depServiceClient.createLbRouteExtensionOperationCallable().futureCall(request);
      // Do something.
      LbRouteExtension response = future.get();
    }
  }
}
// [END networkservices_v1beta1_generated_DepService_CreateLbRouteExtension_LRO_async]

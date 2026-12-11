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

package com.google.cloud.networkconnectivity.v1.samples;

// [START networkconnectivity_v1_generated_CrossNetworkAutomationService_CreateServiceConnectionMap_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.networkconnectivity.v1.CreateServiceConnectionMapRequest;
import com.google.cloud.networkconnectivity.v1.CrossNetworkAutomationServiceClient;
import com.google.cloud.networkconnectivity.v1.LocationName;
import com.google.cloud.networkconnectivity.v1.OperationMetadata;
import com.google.cloud.networkconnectivity.v1.ServiceConnectionMap;

public class AsyncCreateServiceConnectionMapLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateServiceConnectionMapLRO();
  }

  public static void asyncCreateServiceConnectionMapLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CrossNetworkAutomationServiceClient crossNetworkAutomationServiceClient =
        CrossNetworkAutomationServiceClient.create()) {
      CreateServiceConnectionMapRequest request =
          CreateServiceConnectionMapRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setServiceConnectionMapId("serviceConnectionMapId407176164")
              .setServiceConnectionMap(ServiceConnectionMap.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<ServiceConnectionMap, OperationMetadata> future =
          crossNetworkAutomationServiceClient
              .createServiceConnectionMapOperationCallable()
              .futureCall(request);
      // Do something.
      ServiceConnectionMap response = future.get();
    }
  }
}
// [END networkconnectivity_v1_generated_CrossNetworkAutomationService_CreateServiceConnectionMap_LRO_async]

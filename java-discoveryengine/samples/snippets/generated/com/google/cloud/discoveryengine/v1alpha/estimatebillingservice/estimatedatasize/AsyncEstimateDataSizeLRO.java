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

package com.google.cloud.discoveryengine.v1alpha.samples;

// [START discoveryengine_v1alpha_generated_EstimateBillingService_EstimateDataSize_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.discoveryengine.v1alpha.EstimateBillingServiceClient;
import com.google.cloud.discoveryengine.v1alpha.EstimateDataSizeMetadata;
import com.google.cloud.discoveryengine.v1alpha.EstimateDataSizeRequest;
import com.google.cloud.discoveryengine.v1alpha.EstimateDataSizeResponse;
import com.google.cloud.discoveryengine.v1alpha.LocationName;

public class AsyncEstimateDataSizeLRO {

  public static void main(String[] args) throws Exception {
    asyncEstimateDataSizeLRO();
  }

  public static void asyncEstimateDataSizeLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (EstimateBillingServiceClient estimateBillingServiceClient =
        EstimateBillingServiceClient.create()) {
      EstimateDataSizeRequest request =
          EstimateDataSizeRequest.newBuilder()
              .setLocation(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .build();
      OperationFuture<EstimateDataSizeResponse, EstimateDataSizeMetadata> future =
          estimateBillingServiceClient.estimateDataSizeOperationCallable().futureCall(request);
      // Do something.
      EstimateDataSizeResponse response = future.get();
    }
  }
}
// [END discoveryengine_v1alpha_generated_EstimateBillingService_EstimateDataSize_LRO_async]

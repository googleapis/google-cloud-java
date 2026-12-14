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

package com.google.cloud.networkconnectivity.v1beta.samples;

// [START networkconnectivity_v1beta_generated_DataTransferService_GetDestination_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.networkconnectivity.v1beta.DataTransferServiceClient;
import com.google.cloud.networkconnectivity.v1beta.Destination;
import com.google.cloud.networkconnectivity.v1beta.DestinationName;
import com.google.cloud.networkconnectivity.v1beta.GetDestinationRequest;

public class AsyncGetDestination {

  public static void main(String[] args) throws Exception {
    asyncGetDestination();
  }

  public static void asyncGetDestination() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataTransferServiceClient dataTransferServiceClient = DataTransferServiceClient.create()) {
      GetDestinationRequest request =
          GetDestinationRequest.newBuilder()
              .setName(
                  DestinationName.of(
                          "[PROJECT]",
                          "[LOCATION]",
                          "[MULTICLOUD_DATA_TRANSFER_CONFIG]",
                          "[DESTINATION]")
                      .toString())
              .build();
      ApiFuture<Destination> future =
          dataTransferServiceClient.getDestinationCallable().futureCall(request);
      // Do something.
      Destination response = future.get();
    }
  }
}
// [END networkconnectivity_v1beta_generated_DataTransferService_GetDestination_async]

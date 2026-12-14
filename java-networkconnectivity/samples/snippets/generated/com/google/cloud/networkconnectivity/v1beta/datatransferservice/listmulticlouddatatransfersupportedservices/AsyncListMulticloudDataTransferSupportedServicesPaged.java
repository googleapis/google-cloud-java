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

// [START networkconnectivity_v1beta_generated_DataTransferService_ListMulticloudDataTransferSupportedServices_Paged_async]
import com.google.cloud.networkconnectivity.v1beta.DataTransferServiceClient;
import com.google.cloud.networkconnectivity.v1beta.ListMulticloudDataTransferSupportedServicesRequest;
import com.google.cloud.networkconnectivity.v1beta.ListMulticloudDataTransferSupportedServicesResponse;
import com.google.cloud.networkconnectivity.v1beta.LocationName;
import com.google.cloud.networkconnectivity.v1beta.MulticloudDataTransferSupportedService;
import com.google.common.base.Strings;

public class AsyncListMulticloudDataTransferSupportedServicesPaged {

  public static void main(String[] args) throws Exception {
    asyncListMulticloudDataTransferSupportedServicesPaged();
  }

  public static void asyncListMulticloudDataTransferSupportedServicesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataTransferServiceClient dataTransferServiceClient = DataTransferServiceClient.create()) {
      ListMulticloudDataTransferSupportedServicesRequest request =
          ListMulticloudDataTransferSupportedServicesRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListMulticloudDataTransferSupportedServicesResponse response =
            dataTransferServiceClient
                .listMulticloudDataTransferSupportedServicesCallable()
                .call(request);
        for (MulticloudDataTransferSupportedService element :
            response.getMulticloudDataTransferSupportedServicesList()) {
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
// [END networkconnectivity_v1beta_generated_DataTransferService_ListMulticloudDataTransferSupportedServices_Paged_async]

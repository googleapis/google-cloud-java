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

package com.google.devicesandservices.health.v4beta.samples;

// [START health_v4beta_generated_HealthProfileService_ListPairedDevices_Paged_async]
import com.google.common.base.Strings;
import com.google.devicesandservices.health.v4beta.HealthProfileServiceClient;
import com.google.devicesandservices.health.v4beta.ListPairedDevicesRequest;
import com.google.devicesandservices.health.v4beta.ListPairedDevicesResponse;
import com.google.devicesandservices.health.v4beta.PairedDevice;
import com.google.devicesandservices.health.v4beta.UserName;

public class AsyncListPairedDevicesPaged {

  public static void main(String[] args) throws Exception {
    asyncListPairedDevicesPaged();
  }

  public static void asyncListPairedDevicesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (HealthProfileServiceClient healthProfileServiceClient =
        HealthProfileServiceClient.create()) {
      ListPairedDevicesRequest request =
          ListPairedDevicesRequest.newBuilder()
              .setParent(UserName.of("[USER]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListPairedDevicesResponse response =
            healthProfileServiceClient.listPairedDevicesCallable().call(request);
        for (PairedDevice element : response.getPairedDevicesList()) {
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
// [END health_v4beta_generated_HealthProfileService_ListPairedDevices_Paged_async]

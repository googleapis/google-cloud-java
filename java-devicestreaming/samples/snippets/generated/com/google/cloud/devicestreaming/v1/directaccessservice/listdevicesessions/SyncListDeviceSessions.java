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

package com.google.cloud.devicestreaming.v1.samples;

// [START devicestreaming_v1_generated_DirectAccessService_ListDeviceSessions_sync]
import com.google.cloud.devicestreaming.v1.DeviceSession;
import com.google.cloud.devicestreaming.v1.DirectAccessServiceClient;
import com.google.cloud.devicestreaming.v1.ListDeviceSessionsRequest;
import com.google.cloud.devicestreaming.v1.ProjectName;

public class SyncListDeviceSessions {

  public static void main(String[] args) throws Exception {
    syncListDeviceSessions();
  }

  public static void syncListDeviceSessions() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DirectAccessServiceClient directAccessServiceClient = DirectAccessServiceClient.create()) {
      ListDeviceSessionsRequest request =
          ListDeviceSessionsRequest.newBuilder()
              .setParent(ProjectName.of("[PROJECT]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      for (DeviceSession element :
          directAccessServiceClient.listDeviceSessions(request).iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END devicestreaming_v1_generated_DirectAccessService_ListDeviceSessions_sync]

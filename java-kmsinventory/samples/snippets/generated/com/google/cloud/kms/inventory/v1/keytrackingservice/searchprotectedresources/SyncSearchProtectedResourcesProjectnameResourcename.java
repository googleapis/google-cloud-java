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

package com.google.cloud.kms.inventory.v1.samples;

// [START kmsinventory_v1_generated_KeyTrackingService_SearchProtectedResources_ProjectnameResourcename_sync]
import com.google.api.resourcenames.ResourceName;
import com.google.cloud.kms.inventory.v1.KeyTrackingServiceClient;
import com.google.cloud.kms.inventory.v1.OrganizationName;
import com.google.cloud.kms.inventory.v1.ProjectName;
import com.google.cloud.kms.inventory.v1.ProtectedResource;

public class SyncSearchProtectedResourcesProjectnameResourcename {

  public static void main(String[] args) throws Exception {
    syncSearchProtectedResourcesProjectnameResourcename();
  }

  public static void syncSearchProtectedResourcesProjectnameResourcename() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (KeyTrackingServiceClient keyTrackingServiceClient = KeyTrackingServiceClient.create()) {
      ProjectName scope = ProjectName.of("[PROJECT]");
      ResourceName cryptoKey = OrganizationName.of("[ORGANIZATION]");
      for (ProtectedResource element :
          keyTrackingServiceClient.searchProtectedResources(scope, cryptoKey).iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END kmsinventory_v1_generated_KeyTrackingService_SearchProtectedResources_ProjectnameResourcename_sync]

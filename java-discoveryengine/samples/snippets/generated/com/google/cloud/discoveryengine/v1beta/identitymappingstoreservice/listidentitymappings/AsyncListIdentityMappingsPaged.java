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

package com.google.cloud.discoveryengine.v1beta.samples;

// [START discoveryengine_v1beta_generated_IdentityMappingStoreService_ListIdentityMappings_Paged_async]
import com.google.cloud.discoveryengine.v1beta.IdentityMappingEntry;
import com.google.cloud.discoveryengine.v1beta.IdentityMappingStoreName;
import com.google.cloud.discoveryengine.v1beta.IdentityMappingStoreServiceClient;
import com.google.cloud.discoveryengine.v1beta.ListIdentityMappingsRequest;
import com.google.cloud.discoveryengine.v1beta.ListIdentityMappingsResponse;
import com.google.common.base.Strings;

public class AsyncListIdentityMappingsPaged {

  public static void main(String[] args) throws Exception {
    asyncListIdentityMappingsPaged();
  }

  public static void asyncListIdentityMappingsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (IdentityMappingStoreServiceClient identityMappingStoreServiceClient =
        IdentityMappingStoreServiceClient.create()) {
      ListIdentityMappingsRequest request =
          ListIdentityMappingsRequest.newBuilder()
              .setIdentityMappingStore(
                  IdentityMappingStoreName.of("[PROJECT]", "[LOCATION]", "[IDENTITY_MAPPING_STORE]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListIdentityMappingsResponse response =
            identityMappingStoreServiceClient.listIdentityMappingsCallable().call(request);
        for (IdentityMappingEntry element : response.getIdentityMappingEntriesList()) {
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
// [END discoveryengine_v1beta_generated_IdentityMappingStoreService_ListIdentityMappings_Paged_async]

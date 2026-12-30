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

// [START discoveryengine_v1beta_generated_IdentityMappingStoreService_ListIdentityMappingStores_Paged_async]
import com.google.cloud.discoveryengine.v1beta.IdentityMappingStore;
import com.google.cloud.discoveryengine.v1beta.IdentityMappingStoreServiceClient;
import com.google.cloud.discoveryengine.v1beta.ListIdentityMappingStoresRequest;
import com.google.cloud.discoveryengine.v1beta.ListIdentityMappingStoresResponse;
import com.google.cloud.discoveryengine.v1beta.LocationName;
import com.google.common.base.Strings;

public class AsyncListIdentityMappingStoresPaged {

  public static void main(String[] args) throws Exception {
    asyncListIdentityMappingStoresPaged();
  }

  public static void asyncListIdentityMappingStoresPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (IdentityMappingStoreServiceClient identityMappingStoreServiceClient =
        IdentityMappingStoreServiceClient.create()) {
      ListIdentityMappingStoresRequest request =
          ListIdentityMappingStoresRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListIdentityMappingStoresResponse response =
            identityMappingStoreServiceClient.listIdentityMappingStoresCallable().call(request);
        for (IdentityMappingStore element : response.getIdentityMappingStoresList()) {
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
// [END discoveryengine_v1beta_generated_IdentityMappingStoreService_ListIdentityMappingStores_Paged_async]

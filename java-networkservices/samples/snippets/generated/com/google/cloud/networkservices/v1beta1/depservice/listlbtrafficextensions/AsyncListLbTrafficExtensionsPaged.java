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

// [START networkservices_v1beta1_generated_DepService_ListLbTrafficExtensions_Paged_async]
import com.google.cloud.networkservices.v1beta1.DepServiceClient;
import com.google.cloud.networkservices.v1beta1.LbTrafficExtension;
import com.google.cloud.networkservices.v1beta1.ListLbTrafficExtensionsRequest;
import com.google.cloud.networkservices.v1beta1.ListLbTrafficExtensionsResponse;
import com.google.cloud.networkservices.v1beta1.LocationName;
import com.google.common.base.Strings;

public class AsyncListLbTrafficExtensionsPaged {

  public static void main(String[] args) throws Exception {
    asyncListLbTrafficExtensionsPaged();
  }

  public static void asyncListLbTrafficExtensionsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DepServiceClient depServiceClient = DepServiceClient.create()) {
      ListLbTrafficExtensionsRequest request =
          ListLbTrafficExtensionsRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setOrderBy("orderBy-1207110587")
              .build();
      while (true) {
        ListLbTrafficExtensionsResponse response =
            depServiceClient.listLbTrafficExtensionsCallable().call(request);
        for (LbTrafficExtension element : response.getLbTrafficExtensionsList()) {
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
// [END networkservices_v1beta1_generated_DepService_ListLbTrafficExtensions_Paged_async]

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

package com.google.maps.mapmanagement.v2beta.samples;

// [START mapmanagement_v2beta_generated_MapManagement_ListStyleConfigs_Paged_async]
import com.google.common.base.Strings;
import com.google.maps.mapmanagement.v2beta.ListStyleConfigsRequest;
import com.google.maps.mapmanagement.v2beta.ListStyleConfigsResponse;
import com.google.maps.mapmanagement.v2beta.MapManagementClient;
import com.google.maps.mapmanagement.v2beta.ProjectName;
import com.google.maps.mapmanagement.v2beta.StyleConfig;
import com.google.maps.mapmanagement.v2beta.StyleConfigView;

public class AsyncListStyleConfigsPaged {

  public static void main(String[] args) throws Exception {
    asyncListStyleConfigsPaged();
  }

  public static void asyncListStyleConfigsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (MapManagementClient mapManagementClient = MapManagementClient.create()) {
      ListStyleConfigsRequest request =
          ListStyleConfigsRequest.newBuilder()
              .setParent(ProjectName.of("[PROJECT]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setView(StyleConfigView.forNumber(0))
              .build();
      while (true) {
        ListStyleConfigsResponse response =
            mapManagementClient.listStyleConfigsCallable().call(request);
        for (StyleConfig element : response.getStyleConfigsList()) {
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
// [END mapmanagement_v2beta_generated_MapManagement_ListStyleConfigs_Paged_async]

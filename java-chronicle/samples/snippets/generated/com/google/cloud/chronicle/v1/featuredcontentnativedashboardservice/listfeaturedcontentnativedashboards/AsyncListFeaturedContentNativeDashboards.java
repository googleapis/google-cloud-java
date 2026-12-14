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

package com.google.cloud.chronicle.v1.samples;

// [START chronicle_v1_generated_FeaturedContentNativeDashboardService_ListFeaturedContentNativeDashboards_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.chronicle.v1.ContentHubName;
import com.google.cloud.chronicle.v1.FeaturedContentNativeDashboard;
import com.google.cloud.chronicle.v1.FeaturedContentNativeDashboardServiceClient;
import com.google.cloud.chronicle.v1.ListFeaturedContentNativeDashboardsRequest;

public class AsyncListFeaturedContentNativeDashboards {

  public static void main(String[] args) throws Exception {
    asyncListFeaturedContentNativeDashboards();
  }

  public static void asyncListFeaturedContentNativeDashboards() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FeaturedContentNativeDashboardServiceClient featuredContentNativeDashboardServiceClient =
        FeaturedContentNativeDashboardServiceClient.create()) {
      ListFeaturedContentNativeDashboardsRequest request =
          ListFeaturedContentNativeDashboardsRequest.newBuilder()
              .setParent(ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      ApiFuture<FeaturedContentNativeDashboard> future =
          featuredContentNativeDashboardServiceClient
              .listFeaturedContentNativeDashboardsPagedCallable()
              .futureCall(request);
      // Do something.
      for (FeaturedContentNativeDashboard element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END chronicle_v1_generated_FeaturedContentNativeDashboardService_ListFeaturedContentNativeDashboards_async]

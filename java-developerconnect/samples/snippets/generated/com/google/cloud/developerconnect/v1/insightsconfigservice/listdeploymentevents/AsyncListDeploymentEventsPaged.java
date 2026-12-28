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

package com.google.cloud.developerconnect.v1.samples;

// [START developerconnect_v1_generated_InsightsConfigService_ListDeploymentEvents_Paged_async]
import com.google.cloud.developerconnect.v1.DeploymentEvent;
import com.google.cloud.developerconnect.v1.InsightsConfigName;
import com.google.cloud.developerconnect.v1.InsightsConfigServiceClient;
import com.google.cloud.developerconnect.v1.ListDeploymentEventsRequest;
import com.google.cloud.developerconnect.v1.ListDeploymentEventsResponse;
import com.google.common.base.Strings;

public class AsyncListDeploymentEventsPaged {

  public static void main(String[] args) throws Exception {
    asyncListDeploymentEventsPaged();
  }

  public static void asyncListDeploymentEventsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (InsightsConfigServiceClient insightsConfigServiceClient =
        InsightsConfigServiceClient.create()) {
      ListDeploymentEventsRequest request =
          ListDeploymentEventsRequest.newBuilder()
              .setParent(
                  InsightsConfigName.of("[PROJECT]", "[LOCATION]", "[INSIGHTS_CONFIG]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      while (true) {
        ListDeploymentEventsResponse response =
            insightsConfigServiceClient.listDeploymentEventsCallable().call(request);
        for (DeploymentEvent element : response.getDeploymentEventsList()) {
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
// [END developerconnect_v1_generated_InsightsConfigService_ListDeploymentEvents_Paged_async]

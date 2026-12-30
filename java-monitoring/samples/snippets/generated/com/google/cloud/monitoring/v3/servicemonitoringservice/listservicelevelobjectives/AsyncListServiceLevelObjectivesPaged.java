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

package com.google.cloud.monitoring.v3.samples;

// [START monitoring_v3_generated_ServiceMonitoringService_ListServiceLevelObjectives_Paged_async]
import com.google.cloud.monitoring.v3.ServiceMonitoringServiceClient;
import com.google.common.base.Strings;
import com.google.monitoring.v3.ListServiceLevelObjectivesRequest;
import com.google.monitoring.v3.ListServiceLevelObjectivesResponse;
import com.google.monitoring.v3.ServiceLevelObjective;
import com.google.monitoring.v3.ServiceName;

public class AsyncListServiceLevelObjectivesPaged {

  public static void main(String[] args) throws Exception {
    asyncListServiceLevelObjectivesPaged();
  }

  public static void asyncListServiceLevelObjectivesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ServiceMonitoringServiceClient serviceMonitoringServiceClient =
        ServiceMonitoringServiceClient.create()) {
      ListServiceLevelObjectivesRequest request =
          ListServiceLevelObjectivesRequest.newBuilder()
              .setParent(ServiceName.ofProjectServiceName("[PROJECT]", "[SERVICE]").toString())
              .setFilter("filter-1274492040")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListServiceLevelObjectivesResponse response =
            serviceMonitoringServiceClient.listServiceLevelObjectivesCallable().call(request);
        for (ServiceLevelObjective element : response.getServiceLevelObjectivesList()) {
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
// [END monitoring_v3_generated_ServiceMonitoringService_ListServiceLevelObjectives_Paged_async]

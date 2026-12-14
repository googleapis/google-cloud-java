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

package com.google.cloud.apihub.v1.samples;

// [START apihub_v1_generated_ApiHubDiscovery_GetDiscoveredApiObservation_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.apihub.v1.ApiHubDiscoveryClient;
import com.google.cloud.apihub.v1.DiscoveredApiObservation;
import com.google.cloud.apihub.v1.DiscoveredApiObservationName;
import com.google.cloud.apihub.v1.GetDiscoveredApiObservationRequest;

public class AsyncGetDiscoveredApiObservation {

  public static void main(String[] args) throws Exception {
    asyncGetDiscoveredApiObservation();
  }

  public static void asyncGetDiscoveredApiObservation() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ApiHubDiscoveryClient apiHubDiscoveryClient = ApiHubDiscoveryClient.create()) {
      GetDiscoveredApiObservationRequest request =
          GetDiscoveredApiObservationRequest.newBuilder()
              .setName(
                  DiscoveredApiObservationName.of(
                          "[PROJECT]", "[LOCATION]", "[DISCOVERED_API_OBSERVATION]")
                      .toString())
              .build();
      ApiFuture<DiscoveredApiObservation> future =
          apiHubDiscoveryClient.getDiscoveredApiObservationCallable().futureCall(request);
      // Do something.
      DiscoveredApiObservation response = future.get();
    }
  }
}
// [END apihub_v1_generated_ApiHubDiscovery_GetDiscoveredApiObservation_async]

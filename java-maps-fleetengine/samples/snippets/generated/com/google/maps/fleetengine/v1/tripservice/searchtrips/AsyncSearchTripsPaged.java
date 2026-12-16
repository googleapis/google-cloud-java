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

package com.google.maps.fleetengine.v1.samples;

// [START fleetengine_v1_generated_TripService_SearchTrips_Paged_async]
import com.google.common.base.Strings;
import com.google.maps.fleetengine.v1.RequestHeader;
import com.google.maps.fleetengine.v1.SearchTripsRequest;
import com.google.maps.fleetengine.v1.SearchTripsResponse;
import com.google.maps.fleetengine.v1.Trip;
import com.google.maps.fleetengine.v1.TripServiceClient;
import com.google.protobuf.Duration;

public class AsyncSearchTripsPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchTripsPaged();
  }

  public static void asyncSearchTripsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (TripServiceClient tripServiceClient = TripServiceClient.create()) {
      SearchTripsRequest request =
          SearchTripsRequest.newBuilder()
              .setHeader(RequestHeader.newBuilder().build())
              .setParent("parent-995424086")
              .setVehicleId("vehicleId-1984135833")
              .setActiveTripsOnly(true)
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setMinimumStaleness(Duration.newBuilder().build())
              .build();
      while (true) {
        SearchTripsResponse response = tripServiceClient.searchTripsCallable().call(request);
        for (Trip element : response.getTripsList()) {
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
// [END fleetengine_v1_generated_TripService_SearchTrips_Paged_async]

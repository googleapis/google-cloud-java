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

package com.google.cloud.networkconnectivity.v1beta.samples;

// [START networkconnectivity_v1beta_generated_HubService_GetGatewayAdvertisedRoute_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.networkconnectivity.v1beta.GatewayAdvertisedRoute;
import com.google.cloud.networkconnectivity.v1beta.GatewayAdvertisedRouteName;
import com.google.cloud.networkconnectivity.v1beta.GetGatewayAdvertisedRouteRequest;
import com.google.cloud.networkconnectivity.v1beta.HubServiceClient;

public class AsyncGetGatewayAdvertisedRoute {

  public static void main(String[] args) throws Exception {
    asyncGetGatewayAdvertisedRoute();
  }

  public static void asyncGetGatewayAdvertisedRoute() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (HubServiceClient hubServiceClient = HubServiceClient.create()) {
      GetGatewayAdvertisedRouteRequest request =
          GetGatewayAdvertisedRouteRequest.newBuilder()
              .setName(
                  GatewayAdvertisedRouteName.of(
                          "[PROJECT]", "[LOCATION]", "[SPOKE]", "[GATEWAY_ADVERTISED_ROUTE]")
                      .toString())
              .build();
      ApiFuture<GatewayAdvertisedRoute> future =
          hubServiceClient.getGatewayAdvertisedRouteCallable().futureCall(request);
      // Do something.
      GatewayAdvertisedRoute response = future.get();
    }
  }
}
// [END networkconnectivity_v1beta_generated_HubService_GetGatewayAdvertisedRoute_async]

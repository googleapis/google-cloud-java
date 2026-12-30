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

package com.google.cloud.networksecurity.v1.samples;

// [START networksecurity_v1_generated_FirewallActivation_CreateFirewallEndpointAssociation_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.networksecurity.v1.CreateFirewallEndpointAssociationRequest;
import com.google.cloud.networksecurity.v1.FirewallActivationClient;
import com.google.cloud.networksecurity.v1.FirewallEndpointAssociation;
import com.google.cloud.networksecurity.v1.LocationName;
import com.google.longrunning.Operation;

public class AsyncCreateFirewallEndpointAssociation {

  public static void main(String[] args) throws Exception {
    asyncCreateFirewallEndpointAssociation();
  }

  public static void asyncCreateFirewallEndpointAssociation() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FirewallActivationClient firewallActivationClient = FirewallActivationClient.create()) {
      CreateFirewallEndpointAssociationRequest request =
          CreateFirewallEndpointAssociationRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setFirewallEndpointAssociationId("firewallEndpointAssociationId-891991865")
              .setFirewallEndpointAssociation(FirewallEndpointAssociation.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      ApiFuture<Operation> future =
          firewallActivationClient.createFirewallEndpointAssociationCallable().futureCall(request);
      // Do something.
      Operation response = future.get();
    }
  }
}
// [END networksecurity_v1_generated_FirewallActivation_CreateFirewallEndpointAssociation_async]

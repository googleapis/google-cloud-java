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

// [START networksecurity_v1_generated_FirewallActivation_UpdateProjectFirewallEndpoint_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.networksecurity.v1.FirewallActivationClient;
import com.google.cloud.networksecurity.v1.FirewallEndpoint;
import com.google.cloud.networksecurity.v1.OperationMetadata;
import com.google.cloud.networksecurity.v1.UpdateFirewallEndpointRequest;
import com.google.protobuf.FieldMask;

public class AsyncUpdateProjectFirewallEndpointLRO {

  public static void main(String[] args) throws Exception {
    asyncUpdateProjectFirewallEndpointLRO();
  }

  public static void asyncUpdateProjectFirewallEndpointLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FirewallActivationClient firewallActivationClient = FirewallActivationClient.create()) {
      UpdateFirewallEndpointRequest request =
          UpdateFirewallEndpointRequest.newBuilder()
              .setUpdateMask(FieldMask.newBuilder().build())
              .setFirewallEndpoint(FirewallEndpoint.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<FirewallEndpoint, OperationMetadata> future =
          firewallActivationClient
              .updateProjectFirewallEndpointOperationCallable()
              .futureCall(request);
      // Do something.
      FirewallEndpoint response = future.get();
    }
  }
}
// [END networksecurity_v1_generated_FirewallActivation_UpdateProjectFirewallEndpoint_LRO_async]

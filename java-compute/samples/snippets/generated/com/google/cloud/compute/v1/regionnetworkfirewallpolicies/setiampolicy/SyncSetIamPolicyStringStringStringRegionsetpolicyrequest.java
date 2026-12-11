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

package com.google.cloud.compute.v1.samples;

// [START compute_v1_generated_RegionNetworkFirewallPolicies_SetIamPolicy_StringStringStringRegionsetpolicyrequest_sync]
import com.google.cloud.compute.v1.Policy;
import com.google.cloud.compute.v1.RegionNetworkFirewallPoliciesClient;
import com.google.cloud.compute.v1.RegionSetPolicyRequest;

public class SyncSetIamPolicyStringStringStringRegionsetpolicyrequest {

  public static void main(String[] args) throws Exception {
    syncSetIamPolicyStringStringStringRegionsetpolicyrequest();
  }

  public static void syncSetIamPolicyStringStringStringRegionsetpolicyrequest() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (RegionNetworkFirewallPoliciesClient regionNetworkFirewallPoliciesClient =
        RegionNetworkFirewallPoliciesClient.create()) {
      String project = "project-309310695";
      String region = "region-934795532";
      String resource = "resource-341064690";
      RegionSetPolicyRequest regionSetPolicyRequestResource =
          RegionSetPolicyRequest.newBuilder().build();
      Policy response =
          regionNetworkFirewallPoliciesClient.setIamPolicy(
              project, region, resource, regionSetPolicyRequestResource);
    }
  }
}
// [END compute_v1_generated_RegionNetworkFirewallPolicies_SetIamPolicy_StringStringStringRegionsetpolicyrequest_sync]

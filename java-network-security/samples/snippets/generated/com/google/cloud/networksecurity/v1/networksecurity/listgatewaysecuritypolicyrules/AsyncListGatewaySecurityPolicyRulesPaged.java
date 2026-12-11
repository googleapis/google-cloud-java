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

// [START networksecurity_v1_generated_NetworkSecurity_ListGatewaySecurityPolicyRules_Paged_async]
import com.google.cloud.networksecurity.v1.GatewaySecurityPolicyName;
import com.google.cloud.networksecurity.v1.GatewaySecurityPolicyRule;
import com.google.cloud.networksecurity.v1.ListGatewaySecurityPolicyRulesRequest;
import com.google.cloud.networksecurity.v1.ListGatewaySecurityPolicyRulesResponse;
import com.google.cloud.networksecurity.v1.NetworkSecurityClient;
import com.google.common.base.Strings;

public class AsyncListGatewaySecurityPolicyRulesPaged {

  public static void main(String[] args) throws Exception {
    asyncListGatewaySecurityPolicyRulesPaged();
  }

  public static void asyncListGatewaySecurityPolicyRulesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NetworkSecurityClient networkSecurityClient = NetworkSecurityClient.create()) {
      ListGatewaySecurityPolicyRulesRequest request =
          ListGatewaySecurityPolicyRulesRequest.newBuilder()
              .setParent(
                  GatewaySecurityPolicyName.of(
                          "[PROJECT]", "[LOCATION]", "[GATEWAY_SECURITY_POLICY]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListGatewaySecurityPolicyRulesResponse response =
            networkSecurityClient.listGatewaySecurityPolicyRulesCallable().call(request);
        for (GatewaySecurityPolicyRule element : response.getGatewaySecurityPolicyRulesList()) {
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
// [END networksecurity_v1_generated_NetworkSecurity_ListGatewaySecurityPolicyRules_Paged_async]

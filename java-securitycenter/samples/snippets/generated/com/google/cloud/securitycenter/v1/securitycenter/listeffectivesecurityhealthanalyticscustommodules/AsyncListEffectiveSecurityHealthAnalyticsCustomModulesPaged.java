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

package com.google.cloud.securitycenter.v1.samples;

// [START securitycenter_v1_generated_SecurityCenter_ListEffectiveSecurityHealthAnalyticsCustomModules_Paged_async]
import com.google.cloud.securitycenter.v1.EffectiveSecurityHealthAnalyticsCustomModule;
import com.google.cloud.securitycenter.v1.ListEffectiveSecurityHealthAnalyticsCustomModulesRequest;
import com.google.cloud.securitycenter.v1.ListEffectiveSecurityHealthAnalyticsCustomModulesResponse;
import com.google.cloud.securitycenter.v1.SecurityCenterClient;
import com.google.cloud.securitycenter.v1.SecurityHealthAnalyticsSettingsName;
import com.google.common.base.Strings;

public class AsyncListEffectiveSecurityHealthAnalyticsCustomModulesPaged {

  public static void main(String[] args) throws Exception {
    asyncListEffectiveSecurityHealthAnalyticsCustomModulesPaged();
  }

  public static void asyncListEffectiveSecurityHealthAnalyticsCustomModulesPaged()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SecurityCenterClient securityCenterClient = SecurityCenterClient.create()) {
      ListEffectiveSecurityHealthAnalyticsCustomModulesRequest request =
          ListEffectiveSecurityHealthAnalyticsCustomModulesRequest.newBuilder()
              .setParent(
                  SecurityHealthAnalyticsSettingsName.ofOrganizationName("[ORGANIZATION]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListEffectiveSecurityHealthAnalyticsCustomModulesResponse response =
            securityCenterClient
                .listEffectiveSecurityHealthAnalyticsCustomModulesCallable()
                .call(request);
        for (EffectiveSecurityHealthAnalyticsCustomModule element :
            response.getEffectiveSecurityHealthAnalyticsCustomModulesList()) {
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
// [END securitycenter_v1_generated_SecurityCenter_ListEffectiveSecurityHealthAnalyticsCustomModules_Paged_async]

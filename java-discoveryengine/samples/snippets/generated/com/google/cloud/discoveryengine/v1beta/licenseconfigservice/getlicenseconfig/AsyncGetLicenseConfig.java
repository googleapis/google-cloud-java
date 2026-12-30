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

package com.google.cloud.discoveryengine.v1beta.samples;

// [START discoveryengine_v1beta_generated_LicenseConfigService_GetLicenseConfig_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.discoveryengine.v1beta.GetLicenseConfigRequest;
import com.google.cloud.discoveryengine.v1beta.LicenseConfig;
import com.google.cloud.discoveryengine.v1beta.LicenseConfigName;
import com.google.cloud.discoveryengine.v1beta.LicenseConfigServiceClient;

public class AsyncGetLicenseConfig {

  public static void main(String[] args) throws Exception {
    asyncGetLicenseConfig();
  }

  public static void asyncGetLicenseConfig() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LicenseConfigServiceClient licenseConfigServiceClient =
        LicenseConfigServiceClient.create()) {
      GetLicenseConfigRequest request =
          GetLicenseConfigRequest.newBuilder()
              .setName(
                  LicenseConfigName.of("[PROJECT]", "[LOCATION]", "[LICENSE_CONFIG]").toString())
              .build();
      ApiFuture<LicenseConfig> future =
          licenseConfigServiceClient.getLicenseConfigCallable().futureCall(request);
      // Do something.
      LicenseConfig response = future.get();
    }
  }
}
// [END discoveryengine_v1beta_generated_LicenseConfigService_GetLicenseConfig_async]

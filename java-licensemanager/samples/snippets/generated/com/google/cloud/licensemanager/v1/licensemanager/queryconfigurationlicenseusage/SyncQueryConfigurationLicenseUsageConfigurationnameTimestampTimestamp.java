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

package com.google.cloud.licensemanager.v1.samples;

// [START licensemanager_v1_generated_LicenseManager_QueryConfigurationLicenseUsage_ConfigurationnameTimestampTimestamp_sync]
import com.google.cloud.licensemanager.v1.ConfigurationName;
import com.google.cloud.licensemanager.v1.LicenseManagerClient;
import com.google.cloud.licensemanager.v1.QueryConfigurationLicenseUsageResponse;
import com.google.protobuf.Timestamp;

public class SyncQueryConfigurationLicenseUsageConfigurationnameTimestampTimestamp {

  public static void main(String[] args) throws Exception {
    syncQueryConfigurationLicenseUsageConfigurationnameTimestampTimestamp();
  }

  public static void syncQueryConfigurationLicenseUsageConfigurationnameTimestampTimestamp()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LicenseManagerClient licenseManagerClient = LicenseManagerClient.create()) {
      ConfigurationName name = ConfigurationName.of("[PROJECT]", "[LOCATION]", "[CONFIGURATION]");
      Timestamp startTime = Timestamp.newBuilder().build();
      Timestamp endTime = Timestamp.newBuilder().build();
      QueryConfigurationLicenseUsageResponse response =
          licenseManagerClient.queryConfigurationLicenseUsage(name, startTime, endTime);
    }
  }
}
// [END licensemanager_v1_generated_LicenseManager_QueryConfigurationLicenseUsage_ConfigurationnameTimestampTimestamp_sync]

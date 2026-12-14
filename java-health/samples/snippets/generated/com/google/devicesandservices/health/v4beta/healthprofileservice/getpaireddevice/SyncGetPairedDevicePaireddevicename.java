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

package com.google.devicesandservices.health.v4beta.samples;

// [START health_v4beta_generated_HealthProfileService_GetPairedDevice_Paireddevicename_sync]
import com.google.devicesandservices.health.v4beta.HealthProfileServiceClient;
import com.google.devicesandservices.health.v4beta.PairedDevice;
import com.google.devicesandservices.health.v4beta.PairedDeviceName;

public class SyncGetPairedDevicePaireddevicename {

  public static void main(String[] args) throws Exception {
    syncGetPairedDevicePaireddevicename();
  }

  public static void syncGetPairedDevicePaireddevicename() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (HealthProfileServiceClient healthProfileServiceClient =
        HealthProfileServiceClient.create()) {
      PairedDeviceName name = PairedDeviceName.of("[USER]", "[PAIRED_DEVICE]");
      PairedDevice response = healthProfileServiceClient.getPairedDevice(name);
    }
  }
}
// [END health_v4beta_generated_HealthProfileService_GetPairedDevice_Paireddevicename_sync]

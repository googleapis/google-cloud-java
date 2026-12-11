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

package com.google.cloud.configdelivery.v1beta.samples;

// [START configdelivery_v1beta_generated_ConfigDelivery_CreateResourceBundle_LocationnameResourcebundleString_sync]
import com.google.cloud.configdelivery.v1beta.ConfigDeliveryClient;
import com.google.cloud.configdelivery.v1beta.LocationName;
import com.google.cloud.configdelivery.v1beta.ResourceBundle;

public class SyncCreateResourceBundleLocationnameResourcebundleString {

  public static void main(String[] args) throws Exception {
    syncCreateResourceBundleLocationnameResourcebundleString();
  }

  public static void syncCreateResourceBundleLocationnameResourcebundleString() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ConfigDeliveryClient configDeliveryClient = ConfigDeliveryClient.create()) {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      ResourceBundle resourceBundle = ResourceBundle.newBuilder().build();
      String resourceBundleId = "resourceBundleId1209359211";
      ResourceBundle response =
          configDeliveryClient
              .createResourceBundleAsync(parent, resourceBundle, resourceBundleId)
              .get();
    }
  }
}
// [END configdelivery_v1beta_generated_ConfigDelivery_CreateResourceBundle_LocationnameResourcebundleString_sync]

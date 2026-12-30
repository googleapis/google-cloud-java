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

package com.google.cloud.securitycenter.v2.samples;

// [START securitycenter_v2_generated_SecurityCenter_DeleteNotificationConfig_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.securitycenter.v2.DeleteNotificationConfigRequest;
import com.google.cloud.securitycenter.v2.NotificationConfigName;
import com.google.cloud.securitycenter.v2.SecurityCenterClient;
import com.google.protobuf.Empty;

public class AsyncDeleteNotificationConfig {

  public static void main(String[] args) throws Exception {
    asyncDeleteNotificationConfig();
  }

  public static void asyncDeleteNotificationConfig() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SecurityCenterClient securityCenterClient = SecurityCenterClient.create()) {
      DeleteNotificationConfigRequest request =
          DeleteNotificationConfigRequest.newBuilder()
              .setName(
                  NotificationConfigName.ofOrganizationLocationNotificationConfigName(
                          "[ORGANIZATION]", "[LOCATION]", "[NOTIFICATION_CONFIG]")
                      .toString())
              .build();
      ApiFuture<Empty> future =
          securityCenterClient.deleteNotificationConfigCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END securitycenter_v2_generated_SecurityCenter_DeleteNotificationConfig_async]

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

package com.google.shopping.merchant.notifications.v1.samples;

// [START merchantapi_v1_generated_NotificationsApiService_GetNotificationSubscriptionHealthMetrics_async]
import com.google.api.core.ApiFuture;
import com.google.shopping.merchant.notifications.v1.GetNotificationSubscriptionHealthMetricsRequest;
import com.google.shopping.merchant.notifications.v1.NotificationSubscriptionHealthMetrics;
import com.google.shopping.merchant.notifications.v1.NotificationSubscriptionHealthMetricsName;
import com.google.shopping.merchant.notifications.v1.NotificationsApiServiceClient;

public class AsyncGetNotificationSubscriptionHealthMetrics {

  public static void main(String[] args) throws Exception {
    asyncGetNotificationSubscriptionHealthMetrics();
  }

  public static void asyncGetNotificationSubscriptionHealthMetrics() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NotificationsApiServiceClient notificationsApiServiceClient =
        NotificationsApiServiceClient.create()) {
      GetNotificationSubscriptionHealthMetricsRequest request =
          GetNotificationSubscriptionHealthMetricsRequest.newBuilder()
              .setName(
                  NotificationSubscriptionHealthMetricsName.of(
                          "[ACCOUNT]", "[NOTIFICATION_SUBSCRIPTION]")
                      .toString())
              .build();
      ApiFuture<NotificationSubscriptionHealthMetrics> future =
          notificationsApiServiceClient
              .getNotificationSubscriptionHealthMetricsCallable()
              .futureCall(request);
      // Do something.
      NotificationSubscriptionHealthMetrics response = future.get();
    }
  }
}
// [END merchantapi_v1_generated_NotificationsApiService_GetNotificationSubscriptionHealthMetrics_async]

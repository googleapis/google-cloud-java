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

// [START configdelivery_v1beta_generated_ConfigDelivery_GetRollout_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.configdelivery.v1beta.ConfigDeliveryClient;
import com.google.cloud.configdelivery.v1beta.GetRolloutRequest;
import com.google.cloud.configdelivery.v1beta.Rollout;
import com.google.cloud.configdelivery.v1beta.RolloutName;

public class AsyncGetRollout {

  public static void main(String[] args) throws Exception {
    asyncGetRollout();
  }

  public static void asyncGetRollout() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ConfigDeliveryClient configDeliveryClient = ConfigDeliveryClient.create()) {
      GetRolloutRequest request =
          GetRolloutRequest.newBuilder()
              .setName(
                  RolloutName.of("[PROJECT]", "[LOCATION]", "[FLEET_PACKAGE]", "[ROLLOUT]")
                      .toString())
              .build();
      ApiFuture<Rollout> future = configDeliveryClient.getRolloutCallable().futureCall(request);
      // Do something.
      Rollout response = future.get();
    }
  }
}
// [END configdelivery_v1beta_generated_ConfigDelivery_GetRollout_async]

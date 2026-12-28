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

package com.google.cloud.networkservices.v1beta1.samples;

// [START networkservices_v1beta1_generated_DepService_GetLbTrafficExtension_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.networkservices.v1beta1.DepServiceClient;
import com.google.cloud.networkservices.v1beta1.GetLbTrafficExtensionRequest;
import com.google.cloud.networkservices.v1beta1.LbTrafficExtension;
import com.google.cloud.networkservices.v1beta1.LbTrafficExtensionName;

public class AsyncGetLbTrafficExtension {

  public static void main(String[] args) throws Exception {
    asyncGetLbTrafficExtension();
  }

  public static void asyncGetLbTrafficExtension() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DepServiceClient depServiceClient = DepServiceClient.create()) {
      GetLbTrafficExtensionRequest request =
          GetLbTrafficExtensionRequest.newBuilder()
              .setName(
                  LbTrafficExtensionName.of("[PROJECT]", "[LOCATION]", "[LB_TRAFFIC_EXTENSION]")
                      .toString())
              .build();
      ApiFuture<LbTrafficExtension> future =
          depServiceClient.getLbTrafficExtensionCallable().futureCall(request);
      // Do something.
      LbTrafficExtension response = future.get();
    }
  }
}
// [END networkservices_v1beta1_generated_DepService_GetLbTrafficExtension_async]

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

package com.google.ads.admanager.v1.samples;

// [START admanager_v1_generated_OperatingSystemVersionService_GetOperatingSystemVersion_async]
import com.google.ads.admanager.v1.GetOperatingSystemVersionRequest;
import com.google.ads.admanager.v1.OperatingSystemVersion;
import com.google.ads.admanager.v1.OperatingSystemVersionName;
import com.google.ads.admanager.v1.OperatingSystemVersionServiceClient;
import com.google.api.core.ApiFuture;

public class AsyncGetOperatingSystemVersion {

  public static void main(String[] args) throws Exception {
    asyncGetOperatingSystemVersion();
  }

  public static void asyncGetOperatingSystemVersion() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (OperatingSystemVersionServiceClient operatingSystemVersionServiceClient =
        OperatingSystemVersionServiceClient.create()) {
      GetOperatingSystemVersionRequest request =
          GetOperatingSystemVersionRequest.newBuilder()
              .setName(
                  OperatingSystemVersionName.of("[NETWORK_CODE]", "[OPERATING_SYSTEM_VERSION]")
                      .toString())
              .build();
      ApiFuture<OperatingSystemVersion> future =
          operatingSystemVersionServiceClient
              .getOperatingSystemVersionCallable()
              .futureCall(request);
      // Do something.
      OperatingSystemVersion response = future.get();
    }
  }
}
// [END admanager_v1_generated_OperatingSystemVersionService_GetOperatingSystemVersion_async]

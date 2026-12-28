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

package com.google.cloud.networkservices.v1.samples;

// [START networkservices_v1_generated_NetworkServices_GetWasmPluginVersion_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.networkservices.v1.GetWasmPluginVersionRequest;
import com.google.cloud.networkservices.v1.NetworkServicesClient;
import com.google.cloud.networkservices.v1.WasmPluginVersion;
import com.google.cloud.networkservices.v1.WasmPluginVersionName;

public class AsyncGetWasmPluginVersion {

  public static void main(String[] args) throws Exception {
    asyncGetWasmPluginVersion();
  }

  public static void asyncGetWasmPluginVersion() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NetworkServicesClient networkServicesClient = NetworkServicesClient.create()) {
      GetWasmPluginVersionRequest request =
          GetWasmPluginVersionRequest.newBuilder()
              .setName(
                  WasmPluginVersionName.of(
                          "[PROJECT]", "[LOCATION]", "[WASM_PLUGIN]", "[WASM_PLUGIN_VERSION]")
                      .toString())
              .build();
      ApiFuture<WasmPluginVersion> future =
          networkServicesClient.getWasmPluginVersionCallable().futureCall(request);
      // Do something.
      WasmPluginVersion response = future.get();
    }
  }
}
// [END networkservices_v1_generated_NetworkServices_GetWasmPluginVersion_async]

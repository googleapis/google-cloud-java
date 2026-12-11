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

// [START discoveryengine_v1beta_generated_CmekConfigService_DeleteCmekConfig_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.discoveryengine.v1beta.CmekConfigName;
import com.google.cloud.discoveryengine.v1beta.CmekConfigServiceClient;
import com.google.cloud.discoveryengine.v1beta.DeleteCmekConfigMetadata;
import com.google.cloud.discoveryengine.v1beta.DeleteCmekConfigRequest;
import com.google.protobuf.Empty;

public class AsyncDeleteCmekConfigLRO {

  public static void main(String[] args) throws Exception {
    asyncDeleteCmekConfigLRO();
  }

  public static void asyncDeleteCmekConfigLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CmekConfigServiceClient cmekConfigServiceClient = CmekConfigServiceClient.create()) {
      DeleteCmekConfigRequest request =
          DeleteCmekConfigRequest.newBuilder()
              .setName(
                  CmekConfigName.ofProjectLocationCmekConfigName(
                          "[PROJECT]", "[LOCATION]", "[CMEK_CONFIG]")
                      .toString())
              .build();
      OperationFuture<Empty, DeleteCmekConfigMetadata> future =
          cmekConfigServiceClient.deleteCmekConfigOperationCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END discoveryengine_v1beta_generated_CmekConfigService_DeleteCmekConfig_LRO_async]

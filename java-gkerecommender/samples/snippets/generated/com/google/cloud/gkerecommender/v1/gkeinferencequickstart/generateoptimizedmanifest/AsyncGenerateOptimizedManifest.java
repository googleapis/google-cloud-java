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

package com.google.cloud.gkerecommender.v1.samples;

// [START gkerecommender_v1_generated_GkeInferenceQuickstart_GenerateOptimizedManifest_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.gkerecommender.v1.GenerateOptimizedManifestRequest;
import com.google.cloud.gkerecommender.v1.GenerateOptimizedManifestResponse;
import com.google.cloud.gkerecommender.v1.GkeInferenceQuickstartClient;
import com.google.cloud.gkerecommender.v1.ModelServerInfo;
import com.google.cloud.gkerecommender.v1.PerformanceRequirements;
import com.google.cloud.gkerecommender.v1.StorageConfig;

public class AsyncGenerateOptimizedManifest {

  public static void main(String[] args) throws Exception {
    asyncGenerateOptimizedManifest();
  }

  public static void asyncGenerateOptimizedManifest() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (GkeInferenceQuickstartClient gkeInferenceQuickstartClient =
        GkeInferenceQuickstartClient.create()) {
      GenerateOptimizedManifestRequest request =
          GenerateOptimizedManifestRequest.newBuilder()
              .setModelServerInfo(ModelServerInfo.newBuilder().build())
              .setAcceleratorType("acceleratorType-82462651")
              .setKubernetesNamespace("kubernetesNamespace-1862862667")
              .setPerformanceRequirements(PerformanceRequirements.newBuilder().build())
              .setStorageConfig(StorageConfig.newBuilder().build())
              .build();
      ApiFuture<GenerateOptimizedManifestResponse> future =
          gkeInferenceQuickstartClient.generateOptimizedManifestCallable().futureCall(request);
      // Do something.
      GenerateOptimizedManifestResponse response = future.get();
    }
  }
}
// [END gkerecommender_v1_generated_GkeInferenceQuickstart_GenerateOptimizedManifest_async]

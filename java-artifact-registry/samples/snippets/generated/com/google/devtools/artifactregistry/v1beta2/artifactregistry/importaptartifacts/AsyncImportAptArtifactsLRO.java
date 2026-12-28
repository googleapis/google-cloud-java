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

package com.google.devtools.artifactregistry.v1beta2.samples;

// [START artifactregistry_v1beta2_generated_ArtifactRegistry_ImportAptArtifacts_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.devtools.artifactregistry.v1beta2.ArtifactRegistryClient;
import com.google.devtools.artifactregistry.v1beta2.ImportAptArtifactsMetadata;
import com.google.devtools.artifactregistry.v1beta2.ImportAptArtifactsRequest;
import com.google.devtools.artifactregistry.v1beta2.ImportAptArtifactsResponse;

public class AsyncImportAptArtifactsLRO {

  public static void main(String[] args) throws Exception {
    asyncImportAptArtifactsLRO();
  }

  public static void asyncImportAptArtifactsLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ArtifactRegistryClient artifactRegistryClient = ArtifactRegistryClient.create()) {
      ImportAptArtifactsRequest request =
          ImportAptArtifactsRequest.newBuilder().setParent("parent-995424086").build();
      OperationFuture<ImportAptArtifactsResponse, ImportAptArtifactsMetadata> future =
          artifactRegistryClient.importAptArtifactsOperationCallable().futureCall(request);
      // Do something.
      ImportAptArtifactsResponse response = future.get();
    }
  }
}
// [END artifactregistry_v1beta2_generated_ArtifactRegistry_ImportAptArtifacts_LRO_async]

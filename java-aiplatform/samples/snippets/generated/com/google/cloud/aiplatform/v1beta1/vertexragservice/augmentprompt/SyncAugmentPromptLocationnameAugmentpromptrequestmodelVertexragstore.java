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

package com.google.cloud.aiplatform.v1beta1.samples;

// [START aiplatform_v1beta1_generated_VertexRagService_AugmentPrompt_LocationnameAugmentpromptrequestmodelVertexragstore_sync]
import com.google.cloud.aiplatform.v1beta1.AugmentPromptRequest;
import com.google.cloud.aiplatform.v1beta1.AugmentPromptResponse;
import com.google.cloud.aiplatform.v1beta1.LocationName;
import com.google.cloud.aiplatform.v1beta1.VertexRagServiceClient;
import com.google.cloud.aiplatform.v1beta1.VertexRagStore;

public class SyncAugmentPromptLocationnameAugmentpromptrequestmodelVertexragstore {

  public static void main(String[] args) throws Exception {
    syncAugmentPromptLocationnameAugmentpromptrequestmodelVertexragstore();
  }

  public static void syncAugmentPromptLocationnameAugmentpromptrequestmodelVertexragstore()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (VertexRagServiceClient vertexRagServiceClient = VertexRagServiceClient.create()) {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      AugmentPromptRequest.Model model = AugmentPromptRequest.Model.newBuilder().build();
      VertexRagStore vertexRagStore = VertexRagStore.newBuilder().build();
      AugmentPromptResponse response =
          vertexRagServiceClient.augmentPrompt(parent, model, vertexRagStore);
    }
  }
}
// [END aiplatform_v1beta1_generated_VertexRagService_AugmentPrompt_LocationnameAugmentpromptrequestmodelVertexragstore_sync]

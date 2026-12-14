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

package com.google.cloud.notebooks.v2.samples;

// [START notebooks_v2_generated_NotebookService_CheckInstanceUpgradability_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.notebooks.v2.CheckInstanceUpgradabilityRequest;
import com.google.cloud.notebooks.v2.CheckInstanceUpgradabilityResponse;
import com.google.cloud.notebooks.v2.NotebookServiceClient;

public class AsyncCheckInstanceUpgradability {

  public static void main(String[] args) throws Exception {
    asyncCheckInstanceUpgradability();
  }

  public static void asyncCheckInstanceUpgradability() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NotebookServiceClient notebookServiceClient = NotebookServiceClient.create()) {
      CheckInstanceUpgradabilityRequest request =
          CheckInstanceUpgradabilityRequest.newBuilder()
              .setNotebookInstance("notebookInstance-544239728")
              .build();
      ApiFuture<CheckInstanceUpgradabilityResponse> future =
          notebookServiceClient.checkInstanceUpgradabilityCallable().futureCall(request);
      // Do something.
      CheckInstanceUpgradabilityResponse response = future.get();
    }
  }
}
// [END notebooks_v2_generated_NotebookService_CheckInstanceUpgradability_async]

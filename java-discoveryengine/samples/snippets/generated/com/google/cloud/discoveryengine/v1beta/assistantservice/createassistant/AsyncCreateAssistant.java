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

// [START discoveryengine_v1beta_generated_AssistantService_CreateAssistant_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.discoveryengine.v1beta.Assistant;
import com.google.cloud.discoveryengine.v1beta.AssistantServiceClient;
import com.google.cloud.discoveryengine.v1beta.CreateAssistantRequest;
import com.google.cloud.discoveryengine.v1beta.EngineName;

public class AsyncCreateAssistant {

  public static void main(String[] args) throws Exception {
    asyncCreateAssistant();
  }

  public static void asyncCreateAssistant() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AssistantServiceClient assistantServiceClient = AssistantServiceClient.create()) {
      CreateAssistantRequest request =
          CreateAssistantRequest.newBuilder()
              .setParent(
                  EngineName.of("[PROJECT]", "[LOCATION]", "[COLLECTION]", "[ENGINE]").toString())
              .setAssistant(Assistant.newBuilder().build())
              .setAssistantId("assistantId-324518759")
              .build();
      ApiFuture<Assistant> future =
          assistantServiceClient.createAssistantCallable().futureCall(request);
      // Do something.
      Assistant response = future.get();
    }
  }
}
// [END discoveryengine_v1beta_generated_AssistantService_CreateAssistant_async]

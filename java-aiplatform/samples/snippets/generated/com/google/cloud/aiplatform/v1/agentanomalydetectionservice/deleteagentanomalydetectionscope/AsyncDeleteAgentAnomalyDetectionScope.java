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

package com.google.cloud.aiplatform.v1.samples;

// [START aiplatform_v1_generated_AgentAnomalyDetectionService_DeleteAgentAnomalyDetectionScope_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.aiplatform.v1.AgentAnomalyDetectionScopeName;
import com.google.cloud.aiplatform.v1.AgentAnomalyDetectionServiceClient;
import com.google.cloud.aiplatform.v1.DeleteAgentAnomalyDetectionScopeRequest;
import com.google.longrunning.Operation;

public class AsyncDeleteAgentAnomalyDetectionScope {

  public static void main(String[] args) throws Exception {
    asyncDeleteAgentAnomalyDetectionScope();
  }

  public static void asyncDeleteAgentAnomalyDetectionScope() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AgentAnomalyDetectionServiceClient agentAnomalyDetectionServiceClient =
        AgentAnomalyDetectionServiceClient.create()) {
      DeleteAgentAnomalyDetectionScopeRequest request =
          DeleteAgentAnomalyDetectionScopeRequest.newBuilder()
              .setName(
                  AgentAnomalyDetectionScopeName.of(
                          "[PROJECT]", "[LOCATION]", "[AGENT_ANOMALY_DETECTION_SCOPE]")
                      .toString())
              .build();
      ApiFuture<Operation> future =
          agentAnomalyDetectionServiceClient
              .deleteAgentAnomalyDetectionScopeCallable()
              .futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END aiplatform_v1_generated_AgentAnomalyDetectionService_DeleteAgentAnomalyDetectionScope_async]

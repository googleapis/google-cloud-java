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

// [START aiplatform_v1_generated_AgentAnomalyDetectionService_ListAnalyzedInvocations_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.aiplatform.v1.AgentAnomalyDetectionServiceClient;
import com.google.cloud.aiplatform.v1.AnalyzedInvocation;
import com.google.cloud.aiplatform.v1.AnalyzedSessionName;
import com.google.cloud.aiplatform.v1.ListAnalyzedInvocationsRequest;

public class AsyncListAnalyzedInvocations {

  public static void main(String[] args) throws Exception {
    asyncListAnalyzedInvocations();
  }

  public static void asyncListAnalyzedInvocations() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AgentAnomalyDetectionServiceClient agentAnomalyDetectionServiceClient =
        AgentAnomalyDetectionServiceClient.create()) {
      ListAnalyzedInvocationsRequest request =
          ListAnalyzedInvocationsRequest.newBuilder()
              .setParent(
                  AnalyzedSessionName.of(
                          "[PROJECT]", "[LOCATION]", "[MONITORED_AGENT]", "[ANALYZED_SESSION]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      ApiFuture<AnalyzedInvocation> future =
          agentAnomalyDetectionServiceClient
              .listAnalyzedInvocationsPagedCallable()
              .futureCall(request);
      // Do something.
      for (AnalyzedInvocation element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END aiplatform_v1_generated_AgentAnomalyDetectionService_ListAnalyzedInvocations_async]

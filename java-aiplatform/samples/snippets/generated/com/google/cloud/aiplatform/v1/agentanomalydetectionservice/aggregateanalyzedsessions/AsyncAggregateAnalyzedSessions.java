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

// [START aiplatform_v1_generated_AgentAnomalyDetectionService_AggregateAnalyzedSessions_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.aiplatform.v1.AgentAnomalyDetectionServiceClient;
import com.google.cloud.aiplatform.v1.AggregateAnalyzedSessionsRequest;
import com.google.cloud.aiplatform.v1.AggregateAnalyzedSessionsResponse;
import com.google.cloud.aiplatform.v1.MonitoredAgentName;

public class AsyncAggregateAnalyzedSessions {

  public static void main(String[] args) throws Exception {
    asyncAggregateAnalyzedSessions();
  }

  public static void asyncAggregateAnalyzedSessions() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AgentAnomalyDetectionServiceClient agentAnomalyDetectionServiceClient =
        AgentAnomalyDetectionServiceClient.create()) {
      AggregateAnalyzedSessionsRequest request =
          AggregateAnalyzedSessionsRequest.newBuilder()
              .setParent(
                  MonitoredAgentName.of("[PROJECT]", "[LOCATION]", "[MONITORED_AGENT]").toString())
              .setFilter("filter-1274492040")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      ApiFuture<AggregateAnalyzedSessionsResponse.AgentAggregate> future =
          agentAnomalyDetectionServiceClient
              .aggregateAnalyzedSessionsPagedCallable()
              .futureCall(request);
      // Do something.
      for (AggregateAnalyzedSessionsResponse.AgentAggregate element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END aiplatform_v1_generated_AgentAnomalyDetectionService_AggregateAnalyzedSessions_async]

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

// [START aiplatform_v1_generated_AgentAnomalyDetectionService_ListAnalyzedSessions_Paged_async]
import com.google.cloud.aiplatform.v1.AgentAnomalyDetectionServiceClient;
import com.google.cloud.aiplatform.v1.AnalyzedSession;
import com.google.cloud.aiplatform.v1.AnalyzedSessionView;
import com.google.cloud.aiplatform.v1.ListAnalyzedSessionsRequest;
import com.google.cloud.aiplatform.v1.ListAnalyzedSessionsResponse;
import com.google.cloud.aiplatform.v1.MonitoredAgentName;
import com.google.common.base.Strings;

public class AsyncListAnalyzedSessionsPaged {

  public static void main(String[] args) throws Exception {
    asyncListAnalyzedSessionsPaged();
  }

  public static void asyncListAnalyzedSessionsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AgentAnomalyDetectionServiceClient agentAnomalyDetectionServiceClient =
        AgentAnomalyDetectionServiceClient.create()) {
      ListAnalyzedSessionsRequest request =
          ListAnalyzedSessionsRequest.newBuilder()
              .setParent(
                  MonitoredAgentName.of("[PROJECT]", "[LOCATION]", "[MONITORED_AGENT]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setView(AnalyzedSessionView.forNumber(0))
              .setOrderBy("orderBy-1207110587")
              .build();
      while (true) {
        ListAnalyzedSessionsResponse response =
            agentAnomalyDetectionServiceClient.listAnalyzedSessionsCallable().call(request);
        for (AnalyzedSession element : response.getAnalyzedSessionsList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END aiplatform_v1_generated_AgentAnomalyDetectionService_ListAnalyzedSessions_Paged_async]

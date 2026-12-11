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

package com.google.cloud.agentregistry.v1.samples;

// [START agentregistry_v1_generated_AgentRegistry_ListAiApplicationMcpServers_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.agentregistry.v1.AgentRegistryClient;
import com.google.cloud.agentregistry.v1.AiApplicationName;
import com.google.cloud.agentregistry.v1.ListAiApplicationMcpServersRequest;
import com.google.cloud.agentregistry.v1.McpServer;

public class AsyncListAiApplicationMcpServers {

  public static void main(String[] args) throws Exception {
    asyncListAiApplicationMcpServers();
  }

  public static void asyncListAiApplicationMcpServers() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AgentRegistryClient agentRegistryClient = AgentRegistryClient.create()) {
      ListAiApplicationMcpServersRequest request =
          ListAiApplicationMcpServersRequest.newBuilder()
              .setParent(
                  AiApplicationName.of("[PROJECT]", "[LOCATION]", "[AI_APPLICATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      ApiFuture<McpServer> future =
          agentRegistryClient.listAiApplicationMcpServersPagedCallable().futureCall(request);
      // Do something.
      for (McpServer element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END agentregistry_v1_generated_AgentRegistry_ListAiApplicationMcpServers_async]

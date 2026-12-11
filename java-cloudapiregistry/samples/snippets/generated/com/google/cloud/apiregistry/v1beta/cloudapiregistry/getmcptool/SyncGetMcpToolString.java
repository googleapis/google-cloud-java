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

package com.google.cloud.apiregistry.v1beta.samples;

// [START cloudapiregistry_v1beta_generated_CloudApiRegistry_GetMcpTool_String_sync]
import com.google.cloud.apiregistry.v1beta.CloudApiRegistryClient;
import com.google.cloud.apiregistry.v1beta.McpTool;
import com.google.cloud.apiregistry.v1beta.McpToolName;

public class SyncGetMcpToolString {

  public static void main(String[] args) throws Exception {
    syncGetMcpToolString();
  }

  public static void syncGetMcpToolString() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CloudApiRegistryClient cloudApiRegistryClient = CloudApiRegistryClient.create()) {
      String name =
          McpToolName.ofProjectLocationApiNamespaceMcpServerMcpToolName(
                  "[PROJECT]", "[LOCATION]", "[API_NAMESPACE]", "[MCP_SERVER]", "[MCP_TOOL]")
              .toString();
      McpTool response = cloudApiRegistryClient.getMcpTool(name);
    }
  }
}
// [END cloudapiregistry_v1beta_generated_CloudApiRegistry_GetMcpTool_String_sync]

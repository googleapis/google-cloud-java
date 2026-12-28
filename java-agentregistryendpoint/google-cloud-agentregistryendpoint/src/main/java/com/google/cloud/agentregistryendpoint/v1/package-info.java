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

/**
 * A client to Agent Registry Endpoint API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= AgentRegistryEndpointClient =======================
 *
 * <p>Service Description: The localized dataplane API for Agent Registry.
 *
 * <p>This service provides access to the local catalog of agents and tools, allowing agents at
 * runtime to quickly and securely look up peer agents or tools without querying the global control
 * plane.
 *
 * <p>Sample for AgentRegistryEndpointClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
 *     AgentRegistryEndpointClient.create()) {
 *   String name = "name3373707";
 *   McpServer response = agentRegistryEndpointClient.getAiApplicationMcpServer(name);
 * }
 * }</pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.agentregistryendpoint.v1;

import javax.annotation.Generated;

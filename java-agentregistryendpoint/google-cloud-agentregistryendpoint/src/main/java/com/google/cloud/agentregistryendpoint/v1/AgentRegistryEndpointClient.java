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

package com.google.cloud.agentregistryendpoint.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.agentregistry.v1.Agent;
import com.google.cloud.agentregistry.v1.Endpoint;
import com.google.cloud.agentregistry.v1.McpServer;
import com.google.cloud.agentregistryendpoint.v1.stub.AgentRegistryEndpointStub;
import com.google.cloud.agentregistryendpoint.v1.stub.AgentRegistryEndpointStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: The localized dataplane API for Agent Registry.
 *
 * <p>This service provides access to the local catalog of agents and tools, allowing agents at
 * runtime to quickly and securely look up peer agents or tools without querying the global control
 * plane.
 *
 * <p>This class provides the ability to make remote calls to the backing service through method
 * calls that map to API methods. Sample code to get started:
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
 *
 * <p>Note: close() needs to be called on the AgentRegistryEndpointClient object to clean up
 * resources such as threads. In the example above, try-with-resources is used, which automatically
 * calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> GetAiApplicationMcpServer</td>
 *      <td><p> Gets an MCP server active within the localized dataplane of the AI Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAiApplicationMcpServer(GetAiApplicationMcpServerRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAiApplicationMcpServer(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAiApplicationMcpServerCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAiApplicationEndpoint</td>
 *      <td><p> Gets an endpoint active within the localized dataplane of the AI Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAiApplicationEndpoint(GetAiApplicationEndpointRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAiApplicationEndpoint(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAiApplicationEndpointCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAiApplicationAgents</td>
 *      <td><p> Lists agents active within the localized dataplane of the AI Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAiApplicationAgents(ListAiApplicationAgentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAiApplicationAgents(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAiApplicationAgentsPagedCallable()
 *           <li><p> listAiApplicationAgentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAiApplicationMcpServers</td>
 *      <td><p> Lists MCP servers active within the localized dataplane of the AI Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAiApplicationMcpServers(ListAiApplicationMcpServersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAiApplicationMcpServers(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAiApplicationMcpServersPagedCallable()
 *           <li><p> listAiApplicationMcpServersCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAiApplicationEndpoints</td>
 *      <td><p> Lists endpoints active within the localized dataplane of the AI Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAiApplicationEndpoints(ListAiApplicationEndpointsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAiApplicationEndpoints(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAiApplicationEndpointsPagedCallable()
 *           <li><p> listAiApplicationEndpointsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *  </table>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. To assist with
 * these names, generated resource name classes (ending in {@code Name}) provide static {@code of},
 * {@code format}, {@code parse}, and {@code isParsableFrom} methods to construct, validate, and
 * extract individual identifiers from resource names.
 *
 * <p>This class can be customized by passing in a custom instance of AgentRegistryEndpointSettings
 * to create(). For example:
 *
 * <p>To customize credentials:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * GoogleCredentials myCredentials = GoogleCredentials.getApplicationDefault();
 * AgentRegistryEndpointSettings agentRegistryEndpointSettings =
 *     AgentRegistryEndpointSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AgentRegistryEndpointClient agentRegistryEndpointClient =
 *     AgentRegistryEndpointClient.create(agentRegistryEndpointSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * agentRegistryEndpointClient.close();
 * }</pre>
 *
 * <p>To customize the endpoint:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * String myEndpoint = "my-endpoint:443";
 * AgentRegistryEndpointSettings agentRegistryEndpointSettings =
 *     AgentRegistryEndpointSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AgentRegistryEndpointClient agentRegistryEndpointClient =
 *     AgentRegistryEndpointClient.create(agentRegistryEndpointSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * agentRegistryEndpointClient.close();
 * }</pre>
 *
 * <p>To use REST (HTTP1.1/JSON) transport (instead of gRPC) for sending and receiving requests over
 * the wire:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * AgentRegistryEndpointSettings agentRegistryEndpointSettings =
 *     AgentRegistryEndpointSettings.newHttpJsonBuilder().build();
 * AgentRegistryEndpointClient agentRegistryEndpointClient =
 *     AgentRegistryEndpointClient.create(agentRegistryEndpointSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * agentRegistryEndpointClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AgentRegistryEndpointClient implements BackgroundResource {
  private final @Nullable AgentRegistryEndpointSettings settings;
  private final AgentRegistryEndpointStub stub;

  /** Constructs an instance of AgentRegistryEndpointClient with default settings. */
  public static final AgentRegistryEndpointClient create() throws IOException {
    return create(AgentRegistryEndpointSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AgentRegistryEndpointClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AgentRegistryEndpointClient create(AgentRegistryEndpointSettings settings)
      throws IOException {
    return new AgentRegistryEndpointClient(settings);
  }

  /**
   * Constructs an instance of AgentRegistryEndpointClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(AgentRegistryEndpointSettings).
   */
  public static final AgentRegistryEndpointClient create(AgentRegistryEndpointStub stub) {
    return new AgentRegistryEndpointClient(stub);
  }

  /**
   * Constructs an instance of AgentRegistryEndpointClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected AgentRegistryEndpointClient(AgentRegistryEndpointSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AgentRegistryEndpointStubSettings) settings.getStubSettings()).createStub();
  }

  protected AgentRegistryEndpointClient(AgentRegistryEndpointStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable AgentRegistryEndpointSettings getSettings() {
    return settings;
  }

  public AgentRegistryEndpointStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets an MCP server active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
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
   *
   * @param name Required. The resource name of the MCP server, in the format
   *     `projects/{project}/locations/{location}/aiApplications/{ai_application}/mcpServers/{mcp_server}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final McpServer getAiApplicationMcpServer(String name) {
    GetAiApplicationMcpServerRequest request =
        GetAiApplicationMcpServerRequest.newBuilder().setName(name).build();
    return getAiApplicationMcpServer(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets an MCP server active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   GetAiApplicationMcpServerRequest request =
   *       GetAiApplicationMcpServerRequest.newBuilder().setName("name3373707").build();
   *   McpServer response = agentRegistryEndpointClient.getAiApplicationMcpServer(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final McpServer getAiApplicationMcpServer(GetAiApplicationMcpServerRequest request) {
    return getAiApplicationMcpServerCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getAiApplicationMcpServer(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AgentRegistryEndpointSettings}.
   *
   * <p>Gets an MCP server active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   GetAiApplicationMcpServerRequest request =
   *       GetAiApplicationMcpServerRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<McpServer> future =
   *       agentRegistryEndpointClient.getAiApplicationMcpServerCallable().futureCall(request);
   *   // Do something.
   *   McpServer response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAiApplicationMcpServerRequest, McpServer>
      getAiApplicationMcpServerCallable() {
    return stub.getAiApplicationMcpServerCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets an endpoint active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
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
   *   Endpoint response = agentRegistryEndpointClient.getAiApplicationEndpoint(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the endpoint, in the format
   *     `projects/{project}/locations/{location}/aiApplications/{ai_application}/endpoints/{endpoint}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Endpoint getAiApplicationEndpoint(String name) {
    GetAiApplicationEndpointRequest request =
        GetAiApplicationEndpointRequest.newBuilder().setName(name).build();
    return getAiApplicationEndpoint(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets an endpoint active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   GetAiApplicationEndpointRequest request =
   *       GetAiApplicationEndpointRequest.newBuilder().setName("name3373707").build();
   *   Endpoint response = agentRegistryEndpointClient.getAiApplicationEndpoint(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Endpoint getAiApplicationEndpoint(GetAiApplicationEndpointRequest request) {
    return getAiApplicationEndpointCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getAiApplicationEndpoint(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AgentRegistryEndpointSettings}.
   *
   * <p>Gets an endpoint active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   GetAiApplicationEndpointRequest request =
   *       GetAiApplicationEndpointRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Endpoint> future =
   *       agentRegistryEndpointClient.getAiApplicationEndpointCallable().futureCall(request);
   *   // Do something.
   *   Endpoint response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAiApplicationEndpointRequest, Endpoint>
      getAiApplicationEndpointCallable() {
    return stub.getAiApplicationEndpointCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists agents active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   String parent = "parent-995424086";
   *   for (Agent element :
   *       agentRegistryEndpointClient.listAiApplicationAgents(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name, in the format
   *     `projects/{project}/locations/{location}/aiApplications/{ai_application}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationAgentsPagedResponse listAiApplicationAgents(String parent) {
    ListAiApplicationAgentsRequest request =
        ListAiApplicationAgentsRequest.newBuilder().setParent(parent).build();
    return listAiApplicationAgents(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists agents active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationAgentsRequest request =
   *       ListAiApplicationAgentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Agent element :
   *       agentRegistryEndpointClient.listAiApplicationAgents(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationAgentsPagedResponse listAiApplicationAgents(
      ListAiApplicationAgentsRequest request) {
    return listAiApplicationAgentsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists agents active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationAgentsRequest request =
   *       ListAiApplicationAgentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Agent> future =
   *       agentRegistryEndpointClient.listAiApplicationAgentsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Agent element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsPagedResponse>
      listAiApplicationAgentsPagedCallable() {
    return stub.listAiApplicationAgentsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAiApplicationAgents(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AgentRegistryEndpointSettings}.
   *
   * <p>Lists agents active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationAgentsRequest request =
   *       ListAiApplicationAgentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAiApplicationAgentsResponse response =
   *         agentRegistryEndpointClient.listAiApplicationAgentsCallable().call(request);
   *     for (Agent element : response.getAgentsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse>
      listAiApplicationAgentsCallable() {
    return stub.listAiApplicationAgentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists MCP servers active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   String parent = "parent-995424086";
   *   for (McpServer element :
   *       agentRegistryEndpointClient.listAiApplicationMcpServers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name, in the format
   *     `projects/{project}/locations/{location}/aiApplications/{ai_application}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationMcpServersPagedResponse listAiApplicationMcpServers(String parent) {
    ListAiApplicationMcpServersRequest request =
        ListAiApplicationMcpServersRequest.newBuilder().setParent(parent).build();
    return listAiApplicationMcpServers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists MCP servers active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationMcpServersRequest request =
   *       ListAiApplicationMcpServersRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (McpServer element :
   *       agentRegistryEndpointClient.listAiApplicationMcpServers(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationMcpServersPagedResponse listAiApplicationMcpServers(
      ListAiApplicationMcpServersRequest request) {
    return listAiApplicationMcpServersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists MCP servers active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationMcpServersRequest request =
   *       ListAiApplicationMcpServersRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<McpServer> future =
   *       agentRegistryEndpointClient
   *           .listAiApplicationMcpServersPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (McpServer element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersPagedResponse>
      listAiApplicationMcpServersPagedCallable() {
    return stub.listAiApplicationMcpServersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAiApplicationMcpServers(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AgentRegistryEndpointSettings}.
   *
   * <p>Lists MCP servers active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationMcpServersRequest request =
   *       ListAiApplicationMcpServersRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAiApplicationMcpServersResponse response =
   *         agentRegistryEndpointClient.listAiApplicationMcpServersCallable().call(request);
   *     for (McpServer element : response.getMcpServersList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse>
      listAiApplicationMcpServersCallable() {
    return stub.listAiApplicationMcpServersCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists endpoints active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   String parent = "parent-995424086";
   *   for (Endpoint element :
   *       agentRegistryEndpointClient.listAiApplicationEndpoints(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name, in the format
   *     `projects/{project}/locations/{location}/aiApplications/{ai_application}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationEndpointsPagedResponse listAiApplicationEndpoints(String parent) {
    ListAiApplicationEndpointsRequest request =
        ListAiApplicationEndpointsRequest.newBuilder().setParent(parent).build();
    return listAiApplicationEndpoints(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists endpoints active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationEndpointsRequest request =
   *       ListAiApplicationEndpointsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Endpoint element :
   *       agentRegistryEndpointClient.listAiApplicationEndpoints(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAiApplicationEndpointsPagedResponse listAiApplicationEndpoints(
      ListAiApplicationEndpointsRequest request) {
    return listAiApplicationEndpointsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists endpoints active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationEndpointsRequest request =
   *       ListAiApplicationEndpointsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Endpoint> future =
   *       agentRegistryEndpointClient.listAiApplicationEndpointsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Endpoint element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsPagedResponse>
      listAiApplicationEndpointsPagedCallable() {
    return stub.listAiApplicationEndpointsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAiApplicationEndpoints(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AgentRegistryEndpointSettings}.
   *
   * <p>Lists endpoints active within the localized dataplane of the AI Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AgentRegistryEndpointClient agentRegistryEndpointClient =
   *     AgentRegistryEndpointClient.create()) {
   *   ListAiApplicationEndpointsRequest request =
   *       ListAiApplicationEndpointsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAiApplicationEndpointsResponse response =
   *         agentRegistryEndpointClient.listAiApplicationEndpointsCallable().call(request);
   *     for (Endpoint element : response.getEndpointsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse>
      listAiApplicationEndpointsCallable() {
    return stub.listAiApplicationEndpointsCallable();
  }

  @Override
  public final void close() {
    stub.close();
  }

  @Override
  public void shutdown() {
    stub.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return stub.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return stub.isTerminated();
  }

  @Override
  public void shutdownNow() {
    stub.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return stub.awaitTermination(duration, unit);
  }

  public static class ListAiApplicationAgentsPagedResponse
      extends AbstractPagedListResponse<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          Agent,
          ListAiApplicationAgentsPage,
          ListAiApplicationAgentsFixedSizeCollection> {

    public static ApiFuture<ListAiApplicationAgentsPagedResponse> createAsync(
        PageContext<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent> context,
        ApiFuture<ListAiApplicationAgentsResponse> futureResponse) {
      ApiFuture<ListAiApplicationAgentsPage> futurePage =
          ListAiApplicationAgentsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAiApplicationAgentsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAiApplicationAgentsPagedResponse(ListAiApplicationAgentsPage page) {
      super(page, ListAiApplicationAgentsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAiApplicationAgentsPage
      extends AbstractPage<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          Agent,
          ListAiApplicationAgentsPage> {

    private ListAiApplicationAgentsPage(
        @Nullable
            PageContext<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>
            context,
        @Nullable ListAiApplicationAgentsResponse response) {
      super(context, response);
    }

    private static ListAiApplicationAgentsPage createEmptyPage() {
      return new ListAiApplicationAgentsPage(null, null);
    }

    @Override
    protected ListAiApplicationAgentsPage createPage(
        @Nullable
            PageContext<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>
            context,
        @Nullable ListAiApplicationAgentsResponse response) {
      return new ListAiApplicationAgentsPage(context, response);
    }

    @Override
    public ApiFuture<ListAiApplicationAgentsPage> createPageAsync(
        @Nullable
            PageContext<ListAiApplicationAgentsRequest, ListAiApplicationAgentsResponse, Agent>
            context,
        ApiFuture<ListAiApplicationAgentsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAiApplicationAgentsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAiApplicationAgentsRequest,
          ListAiApplicationAgentsResponse,
          Agent,
          ListAiApplicationAgentsPage,
          ListAiApplicationAgentsFixedSizeCollection> {

    private ListAiApplicationAgentsFixedSizeCollection(
        @Nullable List<ListAiApplicationAgentsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAiApplicationAgentsFixedSizeCollection createEmptyCollection() {
      return new ListAiApplicationAgentsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAiApplicationAgentsFixedSizeCollection createCollection(
        @Nullable List<ListAiApplicationAgentsPage> pages, int collectionSize) {
      return new ListAiApplicationAgentsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAiApplicationMcpServersPagedResponse
      extends AbstractPagedListResponse<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          McpServer,
          ListAiApplicationMcpServersPage,
          ListAiApplicationMcpServersFixedSizeCollection> {

    public static ApiFuture<ListAiApplicationMcpServersPagedResponse> createAsync(
        PageContext<
                ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse, McpServer>
            context,
        ApiFuture<ListAiApplicationMcpServersResponse> futureResponse) {
      ApiFuture<ListAiApplicationMcpServersPage> futurePage =
          ListAiApplicationMcpServersPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAiApplicationMcpServersPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAiApplicationMcpServersPagedResponse(ListAiApplicationMcpServersPage page) {
      super(page, ListAiApplicationMcpServersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAiApplicationMcpServersPage
      extends AbstractPage<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          McpServer,
          ListAiApplicationMcpServersPage> {

    private ListAiApplicationMcpServersPage(
        @Nullable
            PageContext<
                ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse, McpServer>
            context,
        @Nullable ListAiApplicationMcpServersResponse response) {
      super(context, response);
    }

    private static ListAiApplicationMcpServersPage createEmptyPage() {
      return new ListAiApplicationMcpServersPage(null, null);
    }

    @Override
    protected ListAiApplicationMcpServersPage createPage(
        @Nullable
            PageContext<
                ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse, McpServer>
            context,
        @Nullable ListAiApplicationMcpServersResponse response) {
      return new ListAiApplicationMcpServersPage(context, response);
    }

    @Override
    public ApiFuture<ListAiApplicationMcpServersPage> createPageAsync(
        @Nullable
            PageContext<
                ListAiApplicationMcpServersRequest, ListAiApplicationMcpServersResponse, McpServer>
            context,
        ApiFuture<ListAiApplicationMcpServersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAiApplicationMcpServersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAiApplicationMcpServersRequest,
          ListAiApplicationMcpServersResponse,
          McpServer,
          ListAiApplicationMcpServersPage,
          ListAiApplicationMcpServersFixedSizeCollection> {

    private ListAiApplicationMcpServersFixedSizeCollection(
        @Nullable List<ListAiApplicationMcpServersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAiApplicationMcpServersFixedSizeCollection createEmptyCollection() {
      return new ListAiApplicationMcpServersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAiApplicationMcpServersFixedSizeCollection createCollection(
        @Nullable List<ListAiApplicationMcpServersPage> pages, int collectionSize) {
      return new ListAiApplicationMcpServersFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAiApplicationEndpointsPagedResponse
      extends AbstractPagedListResponse<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          Endpoint,
          ListAiApplicationEndpointsPage,
          ListAiApplicationEndpointsFixedSizeCollection> {

    public static ApiFuture<ListAiApplicationEndpointsPagedResponse> createAsync(
        PageContext<ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>
            context,
        ApiFuture<ListAiApplicationEndpointsResponse> futureResponse) {
      ApiFuture<ListAiApplicationEndpointsPage> futurePage =
          ListAiApplicationEndpointsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAiApplicationEndpointsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAiApplicationEndpointsPagedResponse(ListAiApplicationEndpointsPage page) {
      super(page, ListAiApplicationEndpointsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAiApplicationEndpointsPage
      extends AbstractPage<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          Endpoint,
          ListAiApplicationEndpointsPage> {

    private ListAiApplicationEndpointsPage(
        @Nullable
            PageContext<
                ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>
            context,
        @Nullable ListAiApplicationEndpointsResponse response) {
      super(context, response);
    }

    private static ListAiApplicationEndpointsPage createEmptyPage() {
      return new ListAiApplicationEndpointsPage(null, null);
    }

    @Override
    protected ListAiApplicationEndpointsPage createPage(
        @Nullable
            PageContext<
                ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>
            context,
        @Nullable ListAiApplicationEndpointsResponse response) {
      return new ListAiApplicationEndpointsPage(context, response);
    }

    @Override
    public ApiFuture<ListAiApplicationEndpointsPage> createPageAsync(
        @Nullable
            PageContext<
                ListAiApplicationEndpointsRequest, ListAiApplicationEndpointsResponse, Endpoint>
            context,
        ApiFuture<ListAiApplicationEndpointsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAiApplicationEndpointsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAiApplicationEndpointsRequest,
          ListAiApplicationEndpointsResponse,
          Endpoint,
          ListAiApplicationEndpointsPage,
          ListAiApplicationEndpointsFixedSizeCollection> {

    private ListAiApplicationEndpointsFixedSizeCollection(
        @Nullable List<ListAiApplicationEndpointsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAiApplicationEndpointsFixedSizeCollection createEmptyCollection() {
      return new ListAiApplicationEndpointsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAiApplicationEndpointsFixedSizeCollection createCollection(
        @Nullable List<ListAiApplicationEndpointsPage> pages, int collectionSize) {
      return new ListAiApplicationEndpointsFixedSizeCollection(pages, collectionSize);
    }
  }
}

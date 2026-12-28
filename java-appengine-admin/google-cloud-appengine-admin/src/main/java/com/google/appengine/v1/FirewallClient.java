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

package com.google.appengine.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.appengine.v1.firewall.FirewallRule;
import com.google.appengine.v1.stub.FirewallStub;
import com.google.appengine.v1.stub.FirewallStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Firewall resources are used to define a collection of access control rules
 * for an Application. Each rule is defined with a position which specifies the rule's order in the
 * sequence of rules, an IP range to be matched against requests, and an action to take upon
 * matching requests.
 *
 * <p>Every request is evaluated against the Firewall rules in priority order. Processesing stops at
 * the first rule which matches the request's IP address. A final rule always specifies an action
 * that applies to all remaining IP addresses. The default final rule for a newly-created
 * application will be set to "allow" if not otherwise specified by the user.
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
 * try (FirewallClient firewallClient = FirewallClient.create()) {
 *   BatchUpdateIngressRulesRequest request =
 *       BatchUpdateIngressRulesRequest.newBuilder()
 *           .setName("name3373707")
 *           .addAllIngressRules(new ArrayList<FirewallRule>())
 *           .build();
 *   BatchUpdateIngressRulesResponse response = firewallClient.batchUpdateIngressRules(request);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the FirewallClient object to clean up resources such as
 * threads. In the example above, try-with-resources is used, which automatically calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> ListIngressRules</td>
 *      <td><p> Lists the firewall rules of an application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listIngressRules(ListIngressRulesRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listIngressRulesPagedCallable()
 *           <li><p> listIngressRulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUpdateIngressRules</td>
 *      <td><p> Replaces the entire firewall ruleset in one bulk operation. This overrides and replaces the rules of an existing firewall with the new rules.
 * <p>  If the final rule does not match traffic with the '&#42;' wildcard IP range, then an "allow all" rule is explicitly added to the end of the list.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUpdateIngressRules(BatchUpdateIngressRulesRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUpdateIngressRulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateIngressRule</td>
 *      <td><p> Creates a firewall rule for the application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createIngressRule(CreateIngressRuleRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createIngressRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetIngressRule</td>
 *      <td><p> Gets the specified firewall rule.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getIngressRule(GetIngressRuleRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getIngressRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateIngressRule</td>
 *      <td><p> Updates the specified firewall rule.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateIngressRule(UpdateIngressRuleRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateIngressRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteIngressRule</td>
 *      <td><p> Deletes the specified firewall rule.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteIngressRule(DeleteIngressRuleRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteIngressRuleCallable()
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
 * <p>This class can be customized by passing in a custom instance of FirewallSettings to create().
 * For example:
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
 * FirewallSettings firewallSettings =
 *     FirewallSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * FirewallClient firewallClient = FirewallClient.create(firewallSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * firewallClient.close();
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
 * FirewallSettings firewallSettings =
 *     FirewallSettings.newBuilder().setEndpoint(myEndpoint).build();
 * FirewallClient firewallClient = FirewallClient.create(firewallSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * firewallClient.close();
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
 * FirewallSettings firewallSettings = FirewallSettings.newHttpJsonBuilder().build();
 * FirewallClient firewallClient = FirewallClient.create(firewallSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * firewallClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class FirewallClient implements BackgroundResource {
  private final @Nullable FirewallSettings settings;
  private final FirewallStub stub;

  /** Constructs an instance of FirewallClient with default settings. */
  public static final FirewallClient create() throws IOException {
    return create(FirewallSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of FirewallClient, using the given settings. The channels are created
   * based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final FirewallClient create(FirewallSettings settings) throws IOException {
    return new FirewallClient(settings);
  }

  /**
   * Constructs an instance of FirewallClient, using the given stub for making calls. This is for
   * advanced usage - prefer using create(FirewallSettings).
   */
  public static final FirewallClient create(FirewallStub stub) {
    return new FirewallClient(stub);
  }

  /**
   * Constructs an instance of FirewallClient, using the given settings. This is protected so that
   * it is easy to make a subclass, but otherwise, the static factory methods should be preferred.
   */
  protected FirewallClient(FirewallSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((FirewallStubSettings) settings.getStubSettings()).createStub();
  }

  protected FirewallClient(FirewallStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable FirewallSettings getSettings() {
    return settings;
  }

  public FirewallStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the firewall rules of an application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   ListIngressRulesRequest request =
   *       ListIngressRulesRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setMatchingAddress("matchingAddress861962551")
   *           .build();
   *   for (FirewallRule element : firewallClient.listIngressRules(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListIngressRulesPagedResponse listIngressRules(ListIngressRulesRequest request) {
    return listIngressRulesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the firewall rules of an application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   ListIngressRulesRequest request =
   *       ListIngressRulesRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setMatchingAddress("matchingAddress861962551")
   *           .build();
   *   ApiFuture<FirewallRule> future =
   *       firewallClient.listIngressRulesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (FirewallRule element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListIngressRulesRequest, ListIngressRulesPagedResponse>
      listIngressRulesPagedCallable() {
    return stub.listIngressRulesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listIngressRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FirewallSettings}.
   *
   * <p>Lists the firewall rules of an application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   ListIngressRulesRequest request =
   *       ListIngressRulesRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setMatchingAddress("matchingAddress861962551")
   *           .build();
   *   while (true) {
   *     ListIngressRulesResponse response = firewallClient.listIngressRulesCallable().call(request);
   *     for (FirewallRule element : response.getIngressRulesList()) {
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
  public final UnaryCallable<ListIngressRulesRequest, ListIngressRulesResponse>
      listIngressRulesCallable() {
    return stub.listIngressRulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Replaces the entire firewall ruleset in one bulk operation. This overrides and replaces the
   * rules of an existing firewall with the new rules.
   *
   * <p>If the final rule does not match traffic with the '&#42;' wildcard IP range, then an "allow
   * all" rule is explicitly added to the end of the list.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   BatchUpdateIngressRulesRequest request =
   *       BatchUpdateIngressRulesRequest.newBuilder()
   *           .setName("name3373707")
   *           .addAllIngressRules(new ArrayList<FirewallRule>())
   *           .build();
   *   BatchUpdateIngressRulesResponse response = firewallClient.batchUpdateIngressRules(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateIngressRulesResponse batchUpdateIngressRules(
      BatchUpdateIngressRulesRequest request) {
    return batchUpdateIngressRulesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code batchUpdateIngressRules(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FirewallSettings}.
   *
   * <p>Replaces the entire firewall ruleset in one bulk operation. This overrides and replaces the
   * rules of an existing firewall with the new rules.
   *
   * <p>If the final rule does not match traffic with the '&#42;' wildcard IP range, then an "allow
   * all" rule is explicitly added to the end of the list.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   BatchUpdateIngressRulesRequest request =
   *       BatchUpdateIngressRulesRequest.newBuilder()
   *           .setName("name3373707")
   *           .addAllIngressRules(new ArrayList<FirewallRule>())
   *           .build();
   *   ApiFuture<BatchUpdateIngressRulesResponse> future =
   *       firewallClient.batchUpdateIngressRulesCallable().futureCall(request);
   *   // Do something.
   *   BatchUpdateIngressRulesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchUpdateIngressRulesRequest, BatchUpdateIngressRulesResponse>
      batchUpdateIngressRulesCallable() {
    return stub.batchUpdateIngressRulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a firewall rule for the application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   CreateIngressRuleRequest request =
   *       CreateIngressRuleRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setRule(FirewallRule.newBuilder().build())
   *           .build();
   *   FirewallRule response = firewallClient.createIngressRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FirewallRule createIngressRule(CreateIngressRuleRequest request) {
    return createIngressRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createIngressRule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FirewallSettings}.
   *
   * <p>Creates a firewall rule for the application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   CreateIngressRuleRequest request =
   *       CreateIngressRuleRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setRule(FirewallRule.newBuilder().build())
   *           .build();
   *   ApiFuture<FirewallRule> future =
   *       firewallClient.createIngressRuleCallable().futureCall(request);
   *   // Do something.
   *   FirewallRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateIngressRuleRequest, FirewallRule> createIngressRuleCallable() {
    return stub.createIngressRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   GetIngressRuleRequest request =
   *       GetIngressRuleRequest.newBuilder().setName("name3373707").build();
   *   FirewallRule response = firewallClient.getIngressRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FirewallRule getIngressRule(GetIngressRuleRequest request) {
    return getIngressRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getIngressRule(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link FirewallSettings}.
   *
   * <p>Gets the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   GetIngressRuleRequest request =
   *       GetIngressRuleRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<FirewallRule> future = firewallClient.getIngressRuleCallable().futureCall(request);
   *   // Do something.
   *   FirewallRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetIngressRuleRequest, FirewallRule> getIngressRuleCallable() {
    return stub.getIngressRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   UpdateIngressRuleRequest request =
   *       UpdateIngressRuleRequest.newBuilder()
   *           .setName("name3373707")
   *           .setRule(FirewallRule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   FirewallRule response = firewallClient.updateIngressRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FirewallRule updateIngressRule(UpdateIngressRuleRequest request) {
    return updateIngressRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateIngressRule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FirewallSettings}.
   *
   * <p>Updates the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   UpdateIngressRuleRequest request =
   *       UpdateIngressRuleRequest.newBuilder()
   *           .setName("name3373707")
   *           .setRule(FirewallRule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<FirewallRule> future =
   *       firewallClient.updateIngressRuleCallable().futureCall(request);
   *   // Do something.
   *   FirewallRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateIngressRuleRequest, FirewallRule> updateIngressRuleCallable() {
    return stub.updateIngressRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   DeleteIngressRuleRequest request =
   *       DeleteIngressRuleRequest.newBuilder().setName("name3373707").build();
   *   firewallClient.deleteIngressRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteIngressRule(DeleteIngressRuleRequest request) {
    deleteIngressRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteIngressRule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FirewallSettings}.
   *
   * <p>Deletes the specified firewall rule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FirewallClient firewallClient = FirewallClient.create()) {
   *   DeleteIngressRuleRequest request =
   *       DeleteIngressRuleRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Empty> future = firewallClient.deleteIngressRuleCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteIngressRuleRequest, Empty> deleteIngressRuleCallable() {
    return stub.deleteIngressRuleCallable();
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

  public static class ListIngressRulesPagedResponse
      extends AbstractPagedListResponse<
          ListIngressRulesRequest,
          ListIngressRulesResponse,
          FirewallRule,
          ListIngressRulesPage,
          ListIngressRulesFixedSizeCollection> {

    public static ApiFuture<ListIngressRulesPagedResponse> createAsync(
        PageContext<ListIngressRulesRequest, ListIngressRulesResponse, FirewallRule> context,
        ApiFuture<ListIngressRulesResponse> futureResponse) {
      ApiFuture<ListIngressRulesPage> futurePage =
          ListIngressRulesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListIngressRulesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListIngressRulesPagedResponse(ListIngressRulesPage page) {
      super(page, ListIngressRulesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListIngressRulesPage
      extends AbstractPage<
          ListIngressRulesRequest, ListIngressRulesResponse, FirewallRule, ListIngressRulesPage> {

    private ListIngressRulesPage(
        @Nullable PageContext<ListIngressRulesRequest, ListIngressRulesResponse, FirewallRule>
            context,
        @Nullable ListIngressRulesResponse response) {
      super(context, response);
    }

    private static ListIngressRulesPage createEmptyPage() {
      return new ListIngressRulesPage(null, null);
    }

    @Override
    protected ListIngressRulesPage createPage(
        @Nullable PageContext<ListIngressRulesRequest, ListIngressRulesResponse, FirewallRule>
            context,
        @Nullable ListIngressRulesResponse response) {
      return new ListIngressRulesPage(context, response);
    }

    @Override
    public ApiFuture<ListIngressRulesPage> createPageAsync(
        @Nullable PageContext<ListIngressRulesRequest, ListIngressRulesResponse, FirewallRule>
            context,
        ApiFuture<ListIngressRulesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListIngressRulesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListIngressRulesRequest,
          ListIngressRulesResponse,
          FirewallRule,
          ListIngressRulesPage,
          ListIngressRulesFixedSizeCollection> {

    private ListIngressRulesFixedSizeCollection(
        @Nullable List<ListIngressRulesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListIngressRulesFixedSizeCollection createEmptyCollection() {
      return new ListIngressRulesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListIngressRulesFixedSizeCollection createCollection(
        @Nullable List<ListIngressRulesPage> pages, int collectionSize) {
      return new ListIngressRulesFixedSizeCollection(pages, collectionSize);
    }
  }
}

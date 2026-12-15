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

package com.google.ads.admanager.v1;

import com.google.ads.admanager.v1.stub.PricingRuleServiceStub;
import com.google.ads.admanager.v1.stub.PricingRuleServiceStubSettings;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.FieldMask;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Provides methods for handling `PricingRule` objects.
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
 * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
 *   PricingRuleName name = PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]");
 *   PricingRule response = pricingRuleServiceClient.getPricingRule(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the PricingRuleServiceClient object to clean up resources
 * such as threads. In the example above, try-with-resources is used, which automatically calls
 * close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> GetPricingRule</td>
 *      <td><p> API to retrieve a `PricingRule` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getPricingRule(GetPricingRuleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getPricingRule(PricingRuleName name)
 *           <li><p> getPricingRule(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getPricingRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListPricingRules</td>
 *      <td><p> API to retrieve a list of `PricingRule` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listPricingRules(ListPricingRulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listPricingRules(NetworkName parent)
 *           <li><p> listPricingRules(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listPricingRulesPagedCallable()
 *           <li><p> listPricingRulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreatePricingRule</td>
 *      <td><p> API to create a `PricingRule` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createPricingRule(CreatePricingRuleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createPricingRule(NetworkName parent, PricingRule pricingRule)
 *           <li><p> createPricingRule(String parent, PricingRule pricingRule)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createPricingRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdatePricingRule</td>
 *      <td><p> API to update a `PricingRule` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updatePricingRule(UpdatePricingRuleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updatePricingRule(PricingRule pricingRule, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updatePricingRuleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchActivatePricingRules</td>
 *      <td><p> Activates a list of `PricingRule` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchActivatePricingRules(BatchActivatePricingRulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchActivatePricingRules(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchActivatePricingRules(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchActivatePricingRulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchDeactivatePricingRules</td>
 *      <td><p> Deactivates a list of `PricingRule` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchDeactivatePricingRules(BatchDeactivatePricingRulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchDeactivatePricingRules(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchDeactivatePricingRules(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchDeactivatePricingRulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchEnableTargetCpmPricingRules</td>
 *      <td><p> Enables target CPM for a list of `PricingRule` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchEnableTargetCpmPricingRules(BatchEnableTargetCpmPricingRulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchEnableTargetCpmPricingRules(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchEnableTargetCpmPricingRules(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchEnableTargetCpmPricingRulesCallable()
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
 * <p>This class can be customized by passing in a custom instance of PricingRuleServiceSettings to
 * create(). For example:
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
 * PricingRuleServiceSettings pricingRuleServiceSettings =
 *     PricingRuleServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * PricingRuleServiceClient pricingRuleServiceClient =
 *     PricingRuleServiceClient.create(pricingRuleServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * pricingRuleServiceClient.close();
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
 * PricingRuleServiceSettings pricingRuleServiceSettings =
 *     PricingRuleServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * PricingRuleServiceClient pricingRuleServiceClient =
 *     PricingRuleServiceClient.create(pricingRuleServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * pricingRuleServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class PricingRuleServiceClient implements BackgroundResource {
  private final @Nullable PricingRuleServiceSettings settings;
  private final PricingRuleServiceStub stub;

  /** Constructs an instance of PricingRuleServiceClient with default settings. */
  public static final PricingRuleServiceClient create() throws IOException {
    return create(PricingRuleServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of PricingRuleServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final PricingRuleServiceClient create(PricingRuleServiceSettings settings)
      throws IOException {
    return new PricingRuleServiceClient(settings);
  }

  /**
   * Constructs an instance of PricingRuleServiceClient, using the given stub for making calls. This
   * is for advanced usage - prefer using create(PricingRuleServiceSettings).
   */
  public static final PricingRuleServiceClient create(PricingRuleServiceStub stub) {
    return new PricingRuleServiceClient(stub);
  }

  /**
   * Constructs an instance of PricingRuleServiceClient, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected PricingRuleServiceClient(PricingRuleServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((PricingRuleServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected PricingRuleServiceClient(PricingRuleServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable PricingRuleServiceSettings getSettings() {
    return settings;
  }

  public PricingRuleServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   PricingRuleName name = PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]");
   *   PricingRule response = pricingRuleServiceClient.getPricingRule(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the PricingRule. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule getPricingRule(@Nullable PricingRuleName name) {
    GetPricingRuleRequest request =
        GetPricingRuleRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getPricingRule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String name = PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]").toString();
   *   PricingRule response = pricingRuleServiceClient.getPricingRule(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the PricingRule. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule getPricingRule(String name) {
    GetPricingRuleRequest request = GetPricingRuleRequest.newBuilder().setName(name).build();
    return getPricingRule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   GetPricingRuleRequest request =
   *       GetPricingRuleRequest.newBuilder()
   *           .setName(PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]").toString())
   *           .build();
   *   PricingRule response = pricingRuleServiceClient.getPricingRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule getPricingRule(GetPricingRuleRequest request) {
    return getPricingRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getPricingRule(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link PricingRuleServiceSettings}.
   *
   * <p>API to retrieve a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   GetPricingRuleRequest request =
   *       GetPricingRuleRequest.newBuilder()
   *           .setName(PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]").toString())
   *           .build();
   *   ApiFuture<PricingRule> future =
   *       pricingRuleServiceClient.getPricingRuleCallable().futureCall(request);
   *   // Do something.
   *   PricingRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetPricingRuleRequest, PricingRule> getPricingRuleCallable() {
    return stub.getPricingRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (PricingRule element : pricingRuleServiceClient.listPricingRules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPricingRulesPagedResponse listPricingRules(@Nullable NetworkName parent) {
    ListPricingRulesRequest request =
        ListPricingRulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listPricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (PricingRule element : pricingRuleServiceClient.listPricingRules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPricingRulesPagedResponse listPricingRules(String parent) {
    ListPricingRulesRequest request =
        ListPricingRulesRequest.newBuilder().setParent(parent).build();
    return listPricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   ListPricingRulesRequest request =
   *       ListPricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (PricingRule element : pricingRuleServiceClient.listPricingRules(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPricingRulesPagedResponse listPricingRules(ListPricingRulesRequest request) {
    return listPricingRulesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to retrieve a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   ListPricingRulesRequest request =
   *       ListPricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<PricingRule> future =
   *       pricingRuleServiceClient.listPricingRulesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (PricingRule element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListPricingRulesRequest, ListPricingRulesPagedResponse>
      listPricingRulesPagedCallable() {
    return stub.listPricingRulesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listPricingRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>API to retrieve a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   ListPricingRulesRequest request =
   *       ListPricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListPricingRulesResponse response =
   *         pricingRuleServiceClient.listPricingRulesCallable().call(request);
   *     for (PricingRule element : response.getPricingRulesList()) {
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
  public final UnaryCallable<ListPricingRulesRequest, ListPricingRulesResponse>
      listPricingRulesCallable() {
    return stub.listPricingRulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to create a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   PricingRule pricingRule = PricingRule.newBuilder().build();
   *   PricingRule response = pricingRuleServiceClient.createPricingRule(parent, pricingRule);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `PricingRule` will be created. Format:
   *     `networks/{network_code}`
   * @param pricingRule Required. The `PricingRule` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule createPricingRule(
      @Nullable NetworkName parent, PricingRule pricingRule) {
    CreatePricingRuleRequest request =
        CreatePricingRuleRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setPricingRule(pricingRule)
            .build();
    return createPricingRule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to create a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   PricingRule pricingRule = PricingRule.newBuilder().build();
   *   PricingRule response = pricingRuleServiceClient.createPricingRule(parent, pricingRule);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `PricingRule` will be created. Format:
   *     `networks/{network_code}`
   * @param pricingRule Required. The `PricingRule` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule createPricingRule(String parent, PricingRule pricingRule) {
    CreatePricingRuleRequest request =
        CreatePricingRuleRequest.newBuilder().setParent(parent).setPricingRule(pricingRule).build();
    return createPricingRule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to create a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   CreatePricingRuleRequest request =
   *       CreatePricingRuleRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPricingRule(PricingRule.newBuilder().build())
   *           .build();
   *   PricingRule response = pricingRuleServiceClient.createPricingRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule createPricingRule(CreatePricingRuleRequest request) {
    return createPricingRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createPricingRule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>API to create a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   CreatePricingRuleRequest request =
   *       CreatePricingRuleRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPricingRule(PricingRule.newBuilder().build())
   *           .build();
   *   ApiFuture<PricingRule> future =
   *       pricingRuleServiceClient.createPricingRuleCallable().futureCall(request);
   *   // Do something.
   *   PricingRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreatePricingRuleRequest, PricingRule> createPricingRuleCallable() {
    return stub.createPricingRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to update a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   PricingRule pricingRule = PricingRule.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   PricingRule response = pricingRuleServiceClient.updatePricingRule(pricingRule, updateMask);
   * }
   * }</pre>
   *
   * @param pricingRule Required. The `PricingRule` to update.
   *     <p>The `PricingRule`'s `name` is used to identify the `PricingRule` to update.
   * @param updateMask Optional. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule updatePricingRule(PricingRule pricingRule, FieldMask updateMask) {
    UpdatePricingRuleRequest request =
        UpdatePricingRuleRequest.newBuilder()
            .setPricingRule(pricingRule)
            .setUpdateMask(updateMask)
            .build();
    return updatePricingRule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * API to update a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   UpdatePricingRuleRequest request =
   *       UpdatePricingRuleRequest.newBuilder()
   *           .setPricingRule(PricingRule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   PricingRule response = pricingRuleServiceClient.updatePricingRule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PricingRule updatePricingRule(UpdatePricingRuleRequest request) {
    return updatePricingRuleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updatePricingRule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>API to update a `PricingRule` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   UpdatePricingRuleRequest request =
   *       UpdatePricingRuleRequest.newBuilder()
   *           .setPricingRule(PricingRule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<PricingRule> future =
   *       pricingRuleServiceClient.updatePricingRuleCallable().futureCall(request);
   *   // Do something.
   *   PricingRule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdatePricingRuleRequest, PricingRule> updatePricingRuleCallable() {
    return stub.updatePricingRuleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchActivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchActivatePricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to activate. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivatePricingRulesResponse batchActivatePricingRules(
      @Nullable NetworkName parent, List<String> names) {
    BatchActivatePricingRulesRequest request =
        BatchActivatePricingRulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchActivatePricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchActivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchActivatePricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to activate. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivatePricingRulesResponse batchActivatePricingRules(
      String parent, List<String> names) {
    BatchActivatePricingRulesRequest request =
        BatchActivatePricingRulesRequest.newBuilder().setParent(parent).addAllNames(names).build();
    return batchActivatePricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchActivatePricingRulesRequest request =
   *       BatchActivatePricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchActivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchActivatePricingRules(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivatePricingRulesResponse batchActivatePricingRules(
      BatchActivatePricingRulesRequest request) {
    return batchActivatePricingRulesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchActivatePricingRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>Activates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchActivatePricingRulesRequest request =
   *       BatchActivatePricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchActivatePricingRulesResponse> future =
   *       pricingRuleServiceClient.batchActivatePricingRulesCallable().futureCall(request);
   *   // Do something.
   *   BatchActivatePricingRulesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesCallable() {
    return stub.batchActivatePricingRulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchDeactivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchDeactivatePricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to deactivate. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivatePricingRulesResponse batchDeactivatePricingRules(
      @Nullable NetworkName parent, List<String> names) {
    BatchDeactivatePricingRulesRequest request =
        BatchDeactivatePricingRulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchDeactivatePricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchDeactivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchDeactivatePricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to deactivate. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivatePricingRulesResponse batchDeactivatePricingRules(
      String parent, List<String> names) {
    BatchDeactivatePricingRulesRequest request =
        BatchDeactivatePricingRulesRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchDeactivatePricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchDeactivatePricingRulesRequest request =
   *       BatchDeactivatePricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchDeactivatePricingRulesResponse response =
   *       pricingRuleServiceClient.batchDeactivatePricingRules(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivatePricingRulesResponse batchDeactivatePricingRules(
      BatchDeactivatePricingRulesRequest request) {
    return batchDeactivatePricingRulesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchDeactivatePricingRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>Deactivates a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchDeactivatePricingRulesRequest request =
   *       BatchDeactivatePricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchDeactivatePricingRulesResponse> future =
   *       pricingRuleServiceClient.batchDeactivatePricingRulesCallable().futureCall(request);
   *   // Do something.
   *   BatchDeactivatePricingRulesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesCallable() {
    return stub.batchDeactivatePricingRulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Enables target CPM for a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchEnableTargetCpmPricingRulesResponse response =
   *       pricingRuleServiceClient.batchEnableTargetCpmPricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to enable target CPM for. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchEnableTargetCpmPricingRulesResponse batchEnableTargetCpmPricingRules(
      @Nullable NetworkName parent, List<String> names) {
    BatchEnableTargetCpmPricingRulesRequest request =
        BatchEnableTargetCpmPricingRulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchEnableTargetCpmPricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Enables target CPM for a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchEnableTargetCpmPricingRulesResponse response =
   *       pricingRuleServiceClient.batchEnableTargetCpmPricingRules(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of PricingRules. Format:
   *     `networks/{network_code}`
   * @param names Required. The resource names of the PricingRules to enable target CPM for. Format:
   *     `networks/{network_code}/pricingRules/{pricing_rule}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchEnableTargetCpmPricingRulesResponse batchEnableTargetCpmPricingRules(
      String parent, List<String> names) {
    BatchEnableTargetCpmPricingRulesRequest request =
        BatchEnableTargetCpmPricingRulesRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchEnableTargetCpmPricingRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Enables target CPM for a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchEnableTargetCpmPricingRulesRequest request =
   *       BatchEnableTargetCpmPricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchEnableTargetCpmPricingRulesResponse response =
   *       pricingRuleServiceClient.batchEnableTargetCpmPricingRules(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchEnableTargetCpmPricingRulesResponse batchEnableTargetCpmPricingRules(
      BatchEnableTargetCpmPricingRulesRequest request) {
    return batchEnableTargetCpmPricingRulesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchEnableTargetCpmPricingRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link PricingRuleServiceSettings}.
   *
   * <p>Enables target CPM for a list of `PricingRule` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
   *   BatchEnableTargetCpmPricingRulesRequest request =
   *       BatchEnableTargetCpmPricingRulesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchEnableTargetCpmPricingRulesResponse> future =
   *       pricingRuleServiceClient.batchEnableTargetCpmPricingRulesCallable().futureCall(request);
   *   // Do something.
   *   BatchEnableTargetCpmPricingRulesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesCallable() {
    return stub.batchEnableTargetCpmPricingRulesCallable();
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

  public static class ListPricingRulesPagedResponse
      extends AbstractPagedListResponse<
          ListPricingRulesRequest,
          ListPricingRulesResponse,
          PricingRule,
          ListPricingRulesPage,
          ListPricingRulesFixedSizeCollection> {

    public static ApiFuture<ListPricingRulesPagedResponse> createAsync(
        PageContext<ListPricingRulesRequest, ListPricingRulesResponse, PricingRule> context,
        ApiFuture<ListPricingRulesResponse> futureResponse) {
      ApiFuture<ListPricingRulesPage> futurePage =
          ListPricingRulesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListPricingRulesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListPricingRulesPagedResponse(ListPricingRulesPage page) {
      super(page, ListPricingRulesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListPricingRulesPage
      extends AbstractPage<
          ListPricingRulesRequest, ListPricingRulesResponse, PricingRule, ListPricingRulesPage> {

    private ListPricingRulesPage(
        @Nullable PageContext<ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>
            context,
        @Nullable ListPricingRulesResponse response) {
      super(context, response);
    }

    private static ListPricingRulesPage createEmptyPage() {
      return new ListPricingRulesPage(null, null);
    }

    @Override
    protected ListPricingRulesPage createPage(
        @Nullable PageContext<ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>
            context,
        @Nullable ListPricingRulesResponse response) {
      return new ListPricingRulesPage(context, response);
    }

    @Override
    public ApiFuture<ListPricingRulesPage> createPageAsync(
        @Nullable PageContext<ListPricingRulesRequest, ListPricingRulesResponse, PricingRule>
            context,
        ApiFuture<ListPricingRulesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListPricingRulesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListPricingRulesRequest,
          ListPricingRulesResponse,
          PricingRule,
          ListPricingRulesPage,
          ListPricingRulesFixedSizeCollection> {

    private ListPricingRulesFixedSizeCollection(
        @Nullable List<ListPricingRulesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListPricingRulesFixedSizeCollection createEmptyCollection() {
      return new ListPricingRulesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListPricingRulesFixedSizeCollection createCollection(
        @Nullable List<ListPricingRulesPage> pages, int collectionSize) {
      return new ListPricingRulesFixedSizeCollection(pages, collectionSize);
    }
  }
}

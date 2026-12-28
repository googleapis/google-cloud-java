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

import com.google.ads.admanager.v1.stub.ProposalLineItemServiceStub;
import com.google.ads.admanager.v1.stub.ProposalLineItemServiceStubSettings;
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
 * Service Description: Provides methods for handling `ProposalLineItem` objects.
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
 * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
 *     ProposalLineItemServiceClient.create()) {
 *   ProposalLineItemName name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]");
 *   ProposalLineItem response = proposalLineItemServiceClient.getProposalLineItem(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ProposalLineItemServiceClient object to clean up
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
 *      <td><p> GetProposalLineItem</td>
 *      <td><p> Retrieves a `ProposalLineItem` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getProposalLineItem(GetProposalLineItemRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getProposalLineItem(ProposalLineItemName name)
 *           <li><p> getProposalLineItem(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getProposalLineItemCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListProposalLineItems</td>
 *      <td><p> Lists `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listProposalLineItems(ListProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listProposalLineItems(NetworkName parent)
 *           <li><p> listProposalLineItems(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listProposalLineItemsPagedCallable()
 *           <li><p> listProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateProposalLineItem</td>
 *      <td><p> Creates a `ProposalLineItem` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createProposalLineItem(CreateProposalLineItemRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createProposalLineItem(NetworkName parent, ProposalLineItem proposalLineItem)
 *           <li><p> createProposalLineItem(String parent, ProposalLineItem proposalLineItem)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createProposalLineItemCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchCreateProposalLineItems</td>
 *      <td><p> Creates `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchCreateProposalLineItems(NetworkName parent, List&lt;CreateProposalLineItemRequest&gt; requests)
 *           <li><p> batchCreateProposalLineItems(String parent, List&lt;CreateProposalLineItemRequest&gt; requests)
 *           <li><p> batchCreateProposalLineItems(BatchCreateProposalLineItemsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchCreateProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateProposalLineItem</td>
 *      <td><p> Updates a `ProposalLineItem` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateProposalLineItem(UpdateProposalLineItemRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateProposalLineItem(ProposalLineItem proposalLineItem, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateProposalLineItemCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUpdateProposalLineItems</td>
 *      <td><p> Batch updates `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUpdateProposalLineItems(NetworkName parent, List&lt;UpdateProposalLineItemRequest&gt; requests)
 *           <li><p> batchUpdateProposalLineItems(String parent, List&lt;UpdateProposalLineItemRequest&gt; requests)
 *           <li><p> batchUpdateProposalLineItems(BatchUpdateProposalLineItemsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUpdateProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchArchiveProposalLineItems</td>
 *      <td><p> Batch archives `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchArchiveProposalLineItems(BatchArchiveProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchArchiveProposalLineItems(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchArchiveProposalLineItems(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchArchiveProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUnarchiveProposalLineItems</td>
 *      <td><p> Batch unarchives `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUnarchiveProposalLineItems(BatchUnarchiveProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchUnarchiveProposalLineItems(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchUnarchiveProposalLineItems(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUnarchiveProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchReleaseProposalLineItems</td>
 *      <td><p> Batch releases `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchReleaseProposalLineItems(BatchReleaseProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchReleaseProposalLineItems(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchReleaseProposalLineItems(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchReleaseProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchPauseProposalLineItems</td>
 *      <td><p> Batch pauses `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchPauseProposalLineItems(BatchPauseProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchPauseProposalLineItems(NetworkName parent, List&lt;String&gt; names, String reason)
 *           <li><p> batchPauseProposalLineItems(String parent, List&lt;String&gt; names, String reason)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchPauseProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchResumeProposalLineItems</td>
 *      <td><p> Batch resumes `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchResumeProposalLineItems(BatchResumeProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchResumeProposalLineItems(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchResumeProposalLineItems(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchResumeProposalLineItemsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchReserveProposalLineItems</td>
 *      <td><p> Batch reserves `ProposalLineItem` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchReserveProposalLineItems(BatchReserveProposalLineItemsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchReserveProposalLineItems(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchReserveProposalLineItems(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchReserveProposalLineItemsCallable()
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
 * <p>This class can be customized by passing in a custom instance of
 * ProposalLineItemServiceSettings to create(). For example:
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
 * ProposalLineItemServiceSettings proposalLineItemServiceSettings =
 *     ProposalLineItemServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ProposalLineItemServiceClient proposalLineItemServiceClient =
 *     ProposalLineItemServiceClient.create(proposalLineItemServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * proposalLineItemServiceClient.close();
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
 * ProposalLineItemServiceSettings proposalLineItemServiceSettings =
 *     ProposalLineItemServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ProposalLineItemServiceClient proposalLineItemServiceClient =
 *     ProposalLineItemServiceClient.create(proposalLineItemServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * proposalLineItemServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ProposalLineItemServiceClient implements BackgroundResource {
  private final @Nullable ProposalLineItemServiceSettings settings;
  private final ProposalLineItemServiceStub stub;

  /** Constructs an instance of ProposalLineItemServiceClient with default settings. */
  public static final ProposalLineItemServiceClient create() throws IOException {
    return create(ProposalLineItemServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ProposalLineItemServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final ProposalLineItemServiceClient create(ProposalLineItemServiceSettings settings)
      throws IOException {
    return new ProposalLineItemServiceClient(settings);
  }

  /**
   * Constructs an instance of ProposalLineItemServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(ProposalLineItemServiceSettings).
   */
  public static final ProposalLineItemServiceClient create(ProposalLineItemServiceStub stub) {
    return new ProposalLineItemServiceClient(stub);
  }

  /**
   * Constructs an instance of ProposalLineItemServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected ProposalLineItemServiceClient(ProposalLineItemServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((ProposalLineItemServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected ProposalLineItemServiceClient(ProposalLineItemServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable ProposalLineItemServiceSettings getSettings() {
    return settings;
  }

  public ProposalLineItemServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   ProposalLineItemName name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]");
   *   ProposalLineItem response = proposalLineItemServiceClient.getProposalLineItem(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ProposalLineItem. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem getProposalLineItem(@Nullable ProposalLineItemName name) {
    GetProposalLineItemRequest request =
        GetProposalLineItemRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getProposalLineItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString();
   *   ProposalLineItem response = proposalLineItemServiceClient.getProposalLineItem(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ProposalLineItem. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem getProposalLineItem(String name) {
    GetProposalLineItemRequest request =
        GetProposalLineItemRequest.newBuilder().setName(name).build();
    return getProposalLineItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   GetProposalLineItemRequest request =
   *       GetProposalLineItemRequest.newBuilder()
   *           .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
   *           .build();
   *   ProposalLineItem response = proposalLineItemServiceClient.getProposalLineItem(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem getProposalLineItem(GetProposalLineItemRequest request) {
    return getProposalLineItemCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getProposalLineItem(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Retrieves a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   GetProposalLineItemRequest request =
   *       GetProposalLineItemRequest.newBuilder()
   *           .setName(ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]").toString())
   *           .build();
   *   ApiFuture<ProposalLineItem> future =
   *       proposalLineItemServiceClient.getProposalLineItemCallable().futureCall(request);
   *   // Do something.
   *   ProposalLineItem response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetProposalLineItemRequest, ProposalLineItem>
      getProposalLineItemCallable() {
    return stub.getProposalLineItemCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (ProposalLineItem element :
   *       proposalLineItemServiceClient.listProposalLineItems(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ProposalLineItems. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProposalLineItemsPagedResponse listProposalLineItems(
      @Nullable NetworkName parent) {
    ListProposalLineItemsRequest request =
        ListProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (ProposalLineItem element :
   *       proposalLineItemServiceClient.listProposalLineItems(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ProposalLineItems. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProposalLineItemsPagedResponse listProposalLineItems(String parent) {
    ListProposalLineItemsRequest request =
        ListProposalLineItemsRequest.newBuilder().setParent(parent).build();
    return listProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   ListProposalLineItemsRequest request =
   *       ListProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (ProposalLineItem element :
   *       proposalLineItemServiceClient.listProposalLineItems(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProposalLineItemsPagedResponse listProposalLineItems(
      ListProposalLineItemsRequest request) {
    return listProposalLineItemsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   ListProposalLineItemsRequest request =
   *       ListProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<ProposalLineItem> future =
   *       proposalLineItemServiceClient.listProposalLineItemsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ProposalLineItem element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsPagedResponse>
      listProposalLineItemsPagedCallable() {
    return stub.listProposalLineItemsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Lists `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   ListProposalLineItemsRequest request =
   *       ListProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListProposalLineItemsResponse response =
   *         proposalLineItemServiceClient.listProposalLineItemsCallable().call(request);
   *     for (ProposalLineItem element : response.getProposalLineItemsList()) {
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
  public final UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsResponse>
      listProposalLineItemsCallable() {
    return stub.listProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();
   *   ProposalLineItem response =
   *       proposalLineItemServiceClient.createProposalLineItem(parent, proposalLineItem);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `ProposalLineItem` will be created.
   *     Format: `networks/{network_code}`
   * @param proposalLineItem Required. The `ProposalLineItem` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem createProposalLineItem(
      @Nullable NetworkName parent, ProposalLineItem proposalLineItem) {
    CreateProposalLineItemRequest request =
        CreateProposalLineItemRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setProposalLineItem(proposalLineItem)
            .build();
    return createProposalLineItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();
   *   ProposalLineItem response =
   *       proposalLineItemServiceClient.createProposalLineItem(parent, proposalLineItem);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `ProposalLineItem` will be created.
   *     Format: `networks/{network_code}`
   * @param proposalLineItem Required. The `ProposalLineItem` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem createProposalLineItem(
      String parent, ProposalLineItem proposalLineItem) {
    CreateProposalLineItemRequest request =
        CreateProposalLineItemRequest.newBuilder()
            .setParent(parent)
            .setProposalLineItem(proposalLineItem)
            .build();
    return createProposalLineItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   CreateProposalLineItemRequest request =
   *       CreateProposalLineItemRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setProposalLineItem(ProposalLineItem.newBuilder().build())
   *           .build();
   *   ProposalLineItem response = proposalLineItemServiceClient.createProposalLineItem(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem createProposalLineItem(CreateProposalLineItemRequest request) {
    return createProposalLineItemCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createProposalLineItem(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Creates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   CreateProposalLineItemRequest request =
   *       CreateProposalLineItemRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setProposalLineItem(ProposalLineItem.newBuilder().build())
   *           .build();
   *   ApiFuture<ProposalLineItem> future =
   *       proposalLineItemServiceClient.createProposalLineItemCallable().futureCall(request);
   *   // Do something.
   *   ProposalLineItem response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemCallable() {
    return stub.createProposalLineItemCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<CreateProposalLineItemRequest> requests = new ArrayList<>();
   *   BatchCreateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchCreateProposalLineItems(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateProposalLineItemRequest must match
   *     this field.
   * @param requests Required. The `ProposalLineItem` objects to create. A maximum of 100 objects
   *     can be created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateProposalLineItemsResponse batchCreateProposalLineItems(
      @Nullable NetworkName parent, List<CreateProposalLineItemRequest> requests) {
    BatchCreateProposalLineItemsRequest request =
        BatchCreateProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchCreateProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<CreateProposalLineItemRequest> requests = new ArrayList<>();
   *   BatchCreateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchCreateProposalLineItems(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateProposalLineItemRequest must match
   *     this field.
   * @param requests Required. The `ProposalLineItem` objects to create. A maximum of 100 objects
   *     can be created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateProposalLineItemsResponse batchCreateProposalLineItems(
      String parent, List<CreateProposalLineItemRequest> requests) {
    BatchCreateProposalLineItemsRequest request =
        BatchCreateProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchCreateProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchCreateProposalLineItemsRequest request =
   *       BatchCreateProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateProposalLineItemRequest>())
   *           .build();
   *   BatchCreateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchCreateProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateProposalLineItemsResponse batchCreateProposalLineItems(
      BatchCreateProposalLineItemsRequest request) {
    return batchCreateProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchCreateProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Creates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchCreateProposalLineItemsRequest request =
   *       BatchCreateProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateProposalLineItemRequest>())
   *           .build();
   *   ApiFuture<BatchCreateProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchCreateProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchCreateProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsCallable() {
    return stub.batchCreateProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   ProposalLineItem proposalLineItem = ProposalLineItem.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   ProposalLineItem response =
   *       proposalLineItemServiceClient.updateProposalLineItem(proposalLineItem, updateMask);
   * }
   * }</pre>
   *
   * @param proposalLineItem Required. The `ProposalLineItem` to update.
   *     <p>The `ProposalLineItem`'s `name` is used to identify the `ProposalLineItem` to update.
   * @param updateMask Optional. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem updateProposalLineItem(
      ProposalLineItem proposalLineItem, FieldMask updateMask) {
    UpdateProposalLineItemRequest request =
        UpdateProposalLineItemRequest.newBuilder()
            .setProposalLineItem(proposalLineItem)
            .setUpdateMask(updateMask)
            .build();
    return updateProposalLineItem(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   UpdateProposalLineItemRequest request =
   *       UpdateProposalLineItemRequest.newBuilder()
   *           .setProposalLineItem(ProposalLineItem.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ProposalLineItem response = proposalLineItemServiceClient.updateProposalLineItem(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ProposalLineItem updateProposalLineItem(UpdateProposalLineItemRequest request) {
    return updateProposalLineItemCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateProposalLineItem(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Updates a `ProposalLineItem` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   UpdateProposalLineItemRequest request =
   *       UpdateProposalLineItemRequest.newBuilder()
   *           .setProposalLineItem(ProposalLineItem.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<ProposalLineItem> future =
   *       proposalLineItemServiceClient.updateProposalLineItemCallable().futureCall(request);
   *   // Do something.
   *   ProposalLineItem response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemCallable() {
    return stub.updateProposalLineItemCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<UpdateProposalLineItemRequest> requests = new ArrayList<>();
   *   BatchUpdateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUpdateProposalLineItems(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}` The parent field in the UpdateProposalLineItemRequest must match
   *     this field.
   * @param requests Required. The `ProposalLineItem` objects to update. A maximum of 100 objects
   *     can be updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateProposalLineItemsResponse batchUpdateProposalLineItems(
      @Nullable NetworkName parent, List<UpdateProposalLineItemRequest> requests) {
    BatchUpdateProposalLineItemsRequest request =
        BatchUpdateProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchUpdateProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<UpdateProposalLineItemRequest> requests = new ArrayList<>();
   *   BatchUpdateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUpdateProposalLineItems(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}` The parent field in the UpdateProposalLineItemRequest must match
   *     this field.
   * @param requests Required. The `ProposalLineItem` objects to update. A maximum of 100 objects
   *     can be updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateProposalLineItemsResponse batchUpdateProposalLineItems(
      String parent, List<UpdateProposalLineItemRequest> requests) {
    BatchUpdateProposalLineItemsRequest request =
        BatchUpdateProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchUpdateProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchUpdateProposalLineItemsRequest request =
   *       BatchUpdateProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateProposalLineItemRequest>())
   *           .build();
   *   BatchUpdateProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUpdateProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateProposalLineItemsResponse batchUpdateProposalLineItems(
      BatchUpdateProposalLineItemsRequest request) {
    return batchUpdateProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchUpdateProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch updates `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchUpdateProposalLineItemsRequest request =
   *       BatchUpdateProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateProposalLineItemRequest>())
   *           .build();
   *   ApiFuture<BatchUpdateProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchUpdateProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchUpdateProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsCallable() {
    return stub.batchUpdateProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchArchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchArchiveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to archive. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveProposalLineItemsResponse batchArchiveProposalLineItems(
      @Nullable NetworkName parent, List<String> names) {
    BatchArchiveProposalLineItemsRequest request =
        BatchArchiveProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchArchiveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchArchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchArchiveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to archive. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveProposalLineItemsResponse batchArchiveProposalLineItems(
      String parent, List<String> names) {
    BatchArchiveProposalLineItemsRequest request =
        BatchArchiveProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchArchiveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchArchiveProposalLineItemsRequest request =
   *       BatchArchiveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchArchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchArchiveProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveProposalLineItemsResponse batchArchiveProposalLineItems(
      BatchArchiveProposalLineItemsRequest request) {
    return batchArchiveProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchArchiveProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch archives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchArchiveProposalLineItemsRequest request =
   *       BatchArchiveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchArchiveProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchArchiveProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchArchiveProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsCallable() {
    return stub.batchArchiveProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchUnarchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUnarchiveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to unarchive. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveProposalLineItemsResponse batchUnarchiveProposalLineItems(
      @Nullable NetworkName parent, List<String> names) {
    BatchUnarchiveProposalLineItemsRequest request =
        BatchUnarchiveProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchUnarchiveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchUnarchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUnarchiveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to unarchive. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveProposalLineItemsResponse batchUnarchiveProposalLineItems(
      String parent, List<String> names) {
    BatchUnarchiveProposalLineItemsRequest request =
        BatchUnarchiveProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchUnarchiveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchUnarchiveProposalLineItemsRequest request =
   *       BatchUnarchiveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchUnarchiveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchUnarchiveProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveProposalLineItemsResponse batchUnarchiveProposalLineItems(
      BatchUnarchiveProposalLineItemsRequest request) {
    return batchUnarchiveProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchUnarchiveProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch unarchives `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchUnarchiveProposalLineItemsRequest request =
   *       BatchUnarchiveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchUnarchiveProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient
   *           .batchUnarchiveProposalLineItemsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   BatchUnarchiveProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsCallable() {
    return stub.batchUnarchiveProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch releases `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchReleaseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReleaseProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to release. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReleaseProposalLineItemsResponse batchReleaseProposalLineItems(
      @Nullable NetworkName parent, List<String> names) {
    BatchReleaseProposalLineItemsRequest request =
        BatchReleaseProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchReleaseProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch releases `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchReleaseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReleaseProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to release. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReleaseProposalLineItemsResponse batchReleaseProposalLineItems(
      String parent, List<String> names) {
    BatchReleaseProposalLineItemsRequest request =
        BatchReleaseProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchReleaseProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch releases `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchReleaseProposalLineItemsRequest request =
   *       BatchReleaseProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchReleaseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReleaseProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReleaseProposalLineItemsResponse batchReleaseProposalLineItems(
      BatchReleaseProposalLineItemsRequest request) {
    return batchReleaseProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchReleaseProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch releases `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchReleaseProposalLineItemsRequest request =
   *       BatchReleaseProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchReleaseProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchReleaseProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchReleaseProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsCallable() {
    return stub.batchReleaseProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch pauses `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   String reason = "reason-934964668";
   *   BatchPauseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchPauseProposalLineItems(parent, names, reason);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to pause. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @param reason Required. The reason the deal was paused, communicated to the buyer.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPauseProposalLineItemsResponse batchPauseProposalLineItems(
      @Nullable NetworkName parent, List<String> names, String reason) {
    BatchPauseProposalLineItemsRequest request =
        BatchPauseProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .setReason(reason)
            .build();
    return batchPauseProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch pauses `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   String reason = "reason-934964668";
   *   BatchPauseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchPauseProposalLineItems(parent, names, reason);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to pause. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @param reason Required. The reason the deal was paused, communicated to the buyer.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPauseProposalLineItemsResponse batchPauseProposalLineItems(
      String parent, List<String> names, String reason) {
    BatchPauseProposalLineItemsRequest request =
        BatchPauseProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .setReason(reason)
            .build();
    return batchPauseProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch pauses `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchPauseProposalLineItemsRequest request =
   *       BatchPauseProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .setReason("reason-934964668")
   *           .build();
   *   BatchPauseProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchPauseProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPauseProposalLineItemsResponse batchPauseProposalLineItems(
      BatchPauseProposalLineItemsRequest request) {
    return batchPauseProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchPauseProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch pauses `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchPauseProposalLineItemsRequest request =
   *       BatchPauseProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .setReason("reason-934964668")
   *           .build();
   *   ApiFuture<BatchPauseProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchPauseProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchPauseProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsCallable() {
    return stub.batchPauseProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch resumes `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchResumeProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchResumeProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to resume. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchResumeProposalLineItemsResponse batchResumeProposalLineItems(
      @Nullable NetworkName parent, List<String> names) {
    BatchResumeProposalLineItemsRequest request =
        BatchResumeProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchResumeProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch resumes `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchResumeProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchResumeProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to resume. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchResumeProposalLineItemsResponse batchResumeProposalLineItems(
      String parent, List<String> names) {
    BatchResumeProposalLineItemsRequest request =
        BatchResumeProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchResumeProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch resumes `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchResumeProposalLineItemsRequest request =
   *       BatchResumeProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchResumeProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchResumeProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchResumeProposalLineItemsResponse batchResumeProposalLineItems(
      BatchResumeProposalLineItemsRequest request) {
    return batchResumeProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchResumeProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch resumes `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchResumeProposalLineItemsRequest request =
   *       BatchResumeProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchResumeProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchResumeProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchResumeProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsCallable() {
    return stub.batchResumeProposalLineItemsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch reserves `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchReserveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReserveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to reserve. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReserveProposalLineItemsResponse batchReserveProposalLineItems(
      @Nullable NetworkName parent, List<String> names) {
    BatchReserveProposalLineItemsRequest request =
        BatchReserveProposalLineItemsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchReserveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch reserves `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchReserveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReserveProposalLineItems(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `ProposalLineItems` will be updated. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `ProposalLineItem` objects to reserve. Format:
   *     `networks/{network_code}/proposalLineItems/{proposal_line_item}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReserveProposalLineItemsResponse batchReserveProposalLineItems(
      String parent, List<String> names) {
    BatchReserveProposalLineItemsRequest request =
        BatchReserveProposalLineItemsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchReserveProposalLineItems(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch reserves `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchReserveProposalLineItemsRequest request =
   *       BatchReserveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .setAllowOverbook(true)
   *           .build();
   *   BatchReserveProposalLineItemsResponse response =
   *       proposalLineItemServiceClient.batchReserveProposalLineItems(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchReserveProposalLineItemsResponse batchReserveProposalLineItems(
      BatchReserveProposalLineItemsRequest request) {
    return batchReserveProposalLineItemsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchReserveProposalLineItems(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProposalLineItemServiceSettings}.
   *
   * <p>Batch reserves `ProposalLineItem` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
   *     ProposalLineItemServiceClient.create()) {
   *   BatchReserveProposalLineItemsRequest request =
   *       BatchReserveProposalLineItemsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .setAllowOverbook(true)
   *           .build();
   *   ApiFuture<BatchReserveProposalLineItemsResponse> future =
   *       proposalLineItemServiceClient.batchReserveProposalLineItemsCallable().futureCall(request);
   *   // Do something.
   *   BatchReserveProposalLineItemsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsCallable() {
    return stub.batchReserveProposalLineItemsCallable();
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

  public static class ListProposalLineItemsPagedResponse
      extends AbstractPagedListResponse<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ProposalLineItem,
          ListProposalLineItemsPage,
          ListProposalLineItemsFixedSizeCollection> {

    public static ApiFuture<ListProposalLineItemsPagedResponse> createAsync(
        PageContext<ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
            context,
        ApiFuture<ListProposalLineItemsResponse> futureResponse) {
      ApiFuture<ListProposalLineItemsPage> futurePage =
          ListProposalLineItemsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListProposalLineItemsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListProposalLineItemsPagedResponse(ListProposalLineItemsPage page) {
      super(page, ListProposalLineItemsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListProposalLineItemsPage
      extends AbstractPage<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ProposalLineItem,
          ListProposalLineItemsPage> {

    private ListProposalLineItemsPage(
        @Nullable
            PageContext<
                ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
            context,
        @Nullable ListProposalLineItemsResponse response) {
      super(context, response);
    }

    private static ListProposalLineItemsPage createEmptyPage() {
      return new ListProposalLineItemsPage(null, null);
    }

    @Override
    protected ListProposalLineItemsPage createPage(
        @Nullable
            PageContext<
                ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
            context,
        @Nullable ListProposalLineItemsResponse response) {
      return new ListProposalLineItemsPage(context, response);
    }

    @Override
    public ApiFuture<ListProposalLineItemsPage> createPageAsync(
        @Nullable
            PageContext<
                ListProposalLineItemsRequest, ListProposalLineItemsResponse, ProposalLineItem>
            context,
        ApiFuture<ListProposalLineItemsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListProposalLineItemsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListProposalLineItemsRequest,
          ListProposalLineItemsResponse,
          ProposalLineItem,
          ListProposalLineItemsPage,
          ListProposalLineItemsFixedSizeCollection> {

    private ListProposalLineItemsFixedSizeCollection(
        @Nullable List<ListProposalLineItemsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListProposalLineItemsFixedSizeCollection createEmptyCollection() {
      return new ListProposalLineItemsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListProposalLineItemsFixedSizeCollection createCollection(
        @Nullable List<ListProposalLineItemsPage> pages, int collectionSize) {
      return new ListProposalLineItemsFixedSizeCollection(pages, collectionSize);
    }
  }
}

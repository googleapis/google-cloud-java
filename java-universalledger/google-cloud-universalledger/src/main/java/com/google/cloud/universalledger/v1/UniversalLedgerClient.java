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

package com.google.cloud.universalledger.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.universalledger.v1.stub.UniversalLedgerStub;
import com.google.cloud.universalledger.v1.stub.UniversalLedgerStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.ByteString;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: A service for interacting with the Google Cloud Universal Ledger. Endpoints
 * are pre-created and managed by Google and cannot be modified by users. The names of available
 * endpoints will be provided in the public documentation. An endpoint is a regional resource within
 * a Universal Ledger network. Requests sent to an endpoint may be routed to different validators in
 * the given network within the given region.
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
 * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
 *   String endpoint = "endpoint1741102485";
 *   ByteString serializedSignedTransaction = ByteString.EMPTY;
 *   SubmitTransactionResponse response =
 *       universalLedgerClient.submitTransaction(endpoint, serializedSignedTransaction);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the UniversalLedgerClient object to clean up resources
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
 *      <td><p> SubmitTransaction</td>
 *      <td><p> Submits a transaction to the network. The request is first validated for basic correctness. If validation fails, the request will fail immediately. If validation succeeds, this method returns only after the transaction has been replicated across a majority of validators in the network, or until the request fails.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> submitTransaction(SubmitTransactionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> submitTransaction(String endpoint, ByteString serializedSignedTransaction)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> submitTransactionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListEndpoints</td>
 *      <td><p> Lists all endpoints for a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listEndpoints(ListEndpointsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listEndpoints(LocationName parent)
 *           <li><p> listEndpoints(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listEndpointsPagedCallable()
 *           <li><p> listEndpointsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetEndpoint</td>
 *      <td><p> Gets the details of a specific endpoint.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getEndpoint(GetEndpointRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getEndpoint(EndpointName name)
 *           <li><p> getEndpoint(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getEndpointCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SubmitOperationalTransaction</td>
 *      <td><p> Submits an operational transaction to the network. This method returns only after the transaction has been replicated across a majority of validators in the network, or if the transaction fails.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> submitOperationalTransaction(SubmitOperationalTransactionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> submitOperationalTransaction(String endpoint, ByteString serializedSignedOperationalTransaction)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> submitOperationalTransactionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> QueryTransactionState</td>
 *      <td><p> Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData] method instead. Queries the state of a transaction. This method can be called for any transaction submitted to the network. The returned transaction details may vary between calls, because an endpoint may route requests to different validators within the network and region, and the validators may not be at the same round ID at any given time.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> queryTransactionState(QueryTransactionStateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> queryTransactionState(String endpoint, String transactionDigestHex)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> queryTransactionStateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> QueryAccount</td>
 *      <td><p> Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData] method instead. Queries all the information stored about an account in the network. The returned account details may vary between calls, because an endpoint may route requests to different validators within the network and region, and the validators may not be at the same round ID at any given time.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> queryAccount(QueryAccountRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> queryAccount(String endpoint, String accountId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> queryAccountCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> QueryData</td>
 *      <td><p> Queries the network for information stored on the ledger, such as accounts and transactions.
 * <p>  Access to certain sensitive fields, such as account balances, may be restricted based on the identity of the sender derived from the signature in the request. If the sender lacks permission, sensitive fields will be redacted from the response and reported in the `redacted_fields` field.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> queryData(QueryDataRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> queryData(String endpoint, ByteString serializedSignedQueryRequest)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> queryDataCallable()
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
 * <p>This class can be customized by passing in a custom instance of UniversalLedgerSettings to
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
 * UniversalLedgerSettings universalLedgerSettings =
 *     UniversalLedgerSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * UniversalLedgerClient universalLedgerClient =
 *     UniversalLedgerClient.create(universalLedgerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * universalLedgerClient.close();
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
 * UniversalLedgerSettings universalLedgerSettings =
 *     UniversalLedgerSettings.newBuilder().setEndpoint(myEndpoint).build();
 * UniversalLedgerClient universalLedgerClient =
 *     UniversalLedgerClient.create(universalLedgerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * universalLedgerClient.close();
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
 * UniversalLedgerSettings universalLedgerSettings =
 *     UniversalLedgerSettings.newHttpJsonBuilder().build();
 * UniversalLedgerClient universalLedgerClient =
 *     UniversalLedgerClient.create(universalLedgerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * universalLedgerClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class UniversalLedgerClient implements BackgroundResource {
  private final @Nullable UniversalLedgerSettings settings;
  private final UniversalLedgerStub stub;

  /** Constructs an instance of UniversalLedgerClient with default settings. */
  public static final UniversalLedgerClient create() throws IOException {
    return create(UniversalLedgerSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of UniversalLedgerClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final UniversalLedgerClient create(UniversalLedgerSettings settings)
      throws IOException {
    return new UniversalLedgerClient(settings);
  }

  /**
   * Constructs an instance of UniversalLedgerClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(UniversalLedgerSettings).
   */
  public static final UniversalLedgerClient create(UniversalLedgerStub stub) {
    return new UniversalLedgerClient(stub);
  }

  /**
   * Constructs an instance of UniversalLedgerClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected UniversalLedgerClient(UniversalLedgerSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((UniversalLedgerStubSettings) settings.getStubSettings()).createStub();
  }

  protected UniversalLedgerClient(UniversalLedgerStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable UniversalLedgerSettings getSettings() {
    return settings;
  }

  public UniversalLedgerStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Submits a transaction to the network. The request is first validated for basic correctness. If
   * validation fails, the request will fail immediately. If validation succeeds, this method
   * returns only after the transaction has been replicated across a majority of validators in the
   * network, or until the request fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String endpoint = "endpoint1741102485";
   *   ByteString serializedSignedTransaction = ByteString.EMPTY;
   *   SubmitTransactionResponse response =
   *       universalLedgerClient.submitTransaction(endpoint, serializedSignedTransaction);
   * }
   * }</pre>
   *
   * @param endpoint Required. The endpoint to submit the transaction to. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}` The location is a region.
   * @param serializedSignedTransaction Required. A protobuf serialized
   *     [SignedTransaction][google.cloud.universalledger.v1.SignedTransaction] to submit to the
   *     ledger. Using a serialized format ensures that all validators compute the same transaction
   *     ID as the SHA-256 digest of the serialized bytes.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SubmitTransactionResponse submitTransaction(
      String endpoint, ByteString serializedSignedTransaction) {
    SubmitTransactionRequest request =
        SubmitTransactionRequest.newBuilder()
            .setEndpoint(endpoint)
            .setSerializedSignedTransaction(serializedSignedTransaction)
            .build();
    return submitTransaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Submits a transaction to the network. The request is first validated for basic correctness. If
   * validation fails, the request will fail immediately. If validation succeeds, this method
   * returns only after the transaction has been replicated across a majority of validators in the
   * network, or until the request fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   SubmitTransactionRequest request =
   *       SubmitTransactionRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedTransaction(ByteString.EMPTY)
   *           .build();
   *   SubmitTransactionResponse response = universalLedgerClient.submitTransaction(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SubmitTransactionResponse submitTransaction(SubmitTransactionRequest request) {
    return submitTransactionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code submitTransaction(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link UniversalLedgerSettings}.
   *
   * <p>Submits a transaction to the network. The request is first validated for basic correctness.
   * If validation fails, the request will fail immediately. If validation succeeds, this method
   * returns only after the transaction has been replicated across a majority of validators in the
   * network, or until the request fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   SubmitTransactionRequest request =
   *       SubmitTransactionRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedTransaction(ByteString.EMPTY)
   *           .build();
   *   ApiFuture<SubmitTransactionResponse> future =
   *       universalLedgerClient.submitTransactionCallable().futureCall(request);
   *   // Do something.
   *   SubmitTransactionResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionCallable() {
    return stub.submitTransactionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all endpoints for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (Endpoint element : universalLedgerClient.listEndpoints(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of endpoints. Format:
   *     `projects/{project}/locations/{location}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListEndpointsPagedResponse listEndpoints(@Nullable LocationName parent) {
    ListEndpointsRequest request =
        ListEndpointsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listEndpoints(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all endpoints for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (Endpoint element : universalLedgerClient.listEndpoints(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of endpoints. Format:
   *     `projects/{project}/locations/{location}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListEndpointsPagedResponse listEndpoints(String parent) {
    ListEndpointsRequest request = ListEndpointsRequest.newBuilder().setParent(parent).build();
    return listEndpoints(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all endpoints for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   ListEndpointsRequest request =
   *       ListEndpointsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Endpoint element : universalLedgerClient.listEndpoints(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListEndpointsPagedResponse listEndpoints(ListEndpointsRequest request) {
    return listEndpointsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all endpoints for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   ListEndpointsRequest request =
   *       ListEndpointsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Endpoint> future =
   *       universalLedgerClient.listEndpointsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Endpoint element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListEndpointsRequest, ListEndpointsPagedResponse>
      listEndpointsPagedCallable() {
    return stub.listEndpointsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listEndpoints(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link UniversalLedgerSettings}.
   *
   * <p>Lists all endpoints for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   ListEndpointsRequest request =
   *       ListEndpointsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListEndpointsResponse response =
   *         universalLedgerClient.listEndpointsCallable().call(request);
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
  public final UnaryCallable<ListEndpointsRequest, ListEndpointsResponse> listEndpointsCallable() {
    return stub.listEndpointsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the details of a specific endpoint.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   EndpointName name = EndpointName.of("[PROJECT]", "[LOCATION]", "[ENDPOINT]");
   *   Endpoint response = universalLedgerClient.getEndpoint(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the endpoint to retrieve. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Endpoint getEndpoint(@Nullable EndpointName name) {
    GetEndpointRequest request =
        GetEndpointRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getEndpoint(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the details of a specific endpoint.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String name = EndpointName.of("[PROJECT]", "[LOCATION]", "[ENDPOINT]").toString();
   *   Endpoint response = universalLedgerClient.getEndpoint(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the endpoint to retrieve. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Endpoint getEndpoint(String name) {
    GetEndpointRequest request = GetEndpointRequest.newBuilder().setName(name).build();
    return getEndpoint(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the details of a specific endpoint.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   GetEndpointRequest request =
   *       GetEndpointRequest.newBuilder()
   *           .setName(EndpointName.of("[PROJECT]", "[LOCATION]", "[ENDPOINT]").toString())
   *           .build();
   *   Endpoint response = universalLedgerClient.getEndpoint(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Endpoint getEndpoint(GetEndpointRequest request) {
    return getEndpointCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getEndpoint(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link UniversalLedgerSettings}.
   *
   * <p>Gets the details of a specific endpoint.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   GetEndpointRequest request =
   *       GetEndpointRequest.newBuilder()
   *           .setName(EndpointName.of("[PROJECT]", "[LOCATION]", "[ENDPOINT]").toString())
   *           .build();
   *   ApiFuture<Endpoint> future = universalLedgerClient.getEndpointCallable().futureCall(request);
   *   // Do something.
   *   Endpoint response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetEndpointRequest, Endpoint> getEndpointCallable() {
    return stub.getEndpointCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Submits an operational transaction to the network. This method returns only after the
   * transaction has been replicated across a majority of validators in the network, or if the
   * transaction fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String endpoint = "endpoint1741102485";
   *   ByteString serializedSignedOperationalTransaction = ByteString.EMPTY;
   *   SubmitOperationalTransactionResponse response =
   *       universalLedgerClient.submitOperationalTransaction(
   *           endpoint, serializedSignedOperationalTransaction);
   * }
   * }</pre>
   *
   * @param endpoint Required. The endpoint to serve the request. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}` The location is a region.
   * @param serializedSignedOperationalTransaction Required. A protobuf serialized
   *     [SignedTransaction][google.cloud.universalledger.v1.SignedTransaction] to submit to the
   *     ledger. The enclosed client transaction must be an operational transaction, and the sender
   *     must be the platform operator. Using a serialized format ensures that all validators
   *     compute the same transaction ID as the SHA-256 digest of the serialized bytes.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SubmitOperationalTransactionResponse submitOperationalTransaction(
      String endpoint, ByteString serializedSignedOperationalTransaction) {
    SubmitOperationalTransactionRequest request =
        SubmitOperationalTransactionRequest.newBuilder()
            .setEndpoint(endpoint)
            .setSerializedSignedOperationalTransaction(serializedSignedOperationalTransaction)
            .build();
    return submitOperationalTransaction(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Submits an operational transaction to the network. This method returns only after the
   * transaction has been replicated across a majority of validators in the network, or if the
   * transaction fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   SubmitOperationalTransactionRequest request =
   *       SubmitOperationalTransactionRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedOperationalTransaction(ByteString.EMPTY)
   *           .build();
   *   SubmitOperationalTransactionResponse response =
   *       universalLedgerClient.submitOperationalTransaction(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SubmitOperationalTransactionResponse submitOperationalTransaction(
      SubmitOperationalTransactionRequest request) {
    return submitOperationalTransactionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * submitOperationalTransaction(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link UniversalLedgerSettings}.
   *
   * <p>Submits an operational transaction to the network. This method returns only after the
   * transaction has been replicated across a majority of validators in the network, or if the
   * transaction fails.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   SubmitOperationalTransactionRequest request =
   *       SubmitOperationalTransactionRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedOperationalTransaction(ByteString.EMPTY)
   *           .build();
   *   ApiFuture<SubmitOperationalTransactionResponse> future =
   *       universalLedgerClient.submitOperationalTransactionCallable().futureCall(request);
   *   // Do something.
   *   SubmitOperationalTransactionResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionCallable() {
    return stub.submitOperationalTransactionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries the state of a transaction. This method can be called for any
   * transaction submitted to the network. The returned transaction details may vary between calls,
   * because an endpoint may route requests to different validators within the network and region,
   * and the validators may not be at the same round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String endpoint = "endpoint1741102485";
   *   String transactionDigestHex = "transactionDigestHex602545529";
   *   QueryTransactionStateResponse response =
   *       universalLedgerClient.queryTransactionState(endpoint, transactionDigestHex);
   * }
   * }</pre>
   *
   * @param endpoint Required. The endpoint to serve the request. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}` The location is a region.
   * @param transactionDigestHex Required. The transaction ID to get the state of.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final QueryTransactionStateResponse queryTransactionState(
      String endpoint, String transactionDigestHex) {
    QueryTransactionStateRequest request =
        QueryTransactionStateRequest.newBuilder()
            .setEndpoint(endpoint)
            .setTransactionDigestHex(transactionDigestHex)
            .build();
    return queryTransactionState(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries the state of a transaction. This method can be called for any
   * transaction submitted to the network. The returned transaction details may vary between calls,
   * because an endpoint may route requests to different validators within the network and region,
   * and the validators may not be at the same round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryTransactionStateRequest request =
   *       QueryTransactionStateRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setTransactionDigestHex("transactionDigestHex602545529")
   *           .build();
   *   QueryTransactionStateResponse response = universalLedgerClient.queryTransactionState(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final QueryTransactionStateResponse queryTransactionState(
      QueryTransactionStateRequest request) {
    return queryTransactionStateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code queryTransactionState(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link UniversalLedgerSettings}.
   *
   * <p>Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries the state of a transaction. This method can be called for any
   * transaction submitted to the network. The returned transaction details may vary between calls,
   * because an endpoint may route requests to different validators within the network and region,
   * and the validators may not be at the same round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryTransactionStateRequest request =
   *       QueryTransactionStateRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setTransactionDigestHex("transactionDigestHex602545529")
   *           .build();
   *   ApiFuture<QueryTransactionStateResponse> future =
   *       universalLedgerClient.queryTransactionStateCallable().futureCall(request);
   *   // Do something.
   *   QueryTransactionStateResponse response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateCallable() {
    return stub.queryTransactionStateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries all the information stored about an account in the network. The
   * returned account details may vary between calls, because an endpoint may route requests to
   * different validators within the network and region, and the validators may not be at the same
   * round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String endpoint = "endpoint1741102485";
   *   String accountId = "accountId-1827029976";
   *   QueryAccountResponse response = universalLedgerClient.queryAccount(endpoint, accountId);
   * }
   * }</pre>
   *
   * @param endpoint Required. The endpoint to serve the request. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}` The location is a region.
   * @param accountId Required. The account ID to get information about. The value is limited to 60
   *     characters.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final QueryAccountResponse queryAccount(String endpoint, String accountId) {
    QueryAccountRequest request =
        QueryAccountRequest.newBuilder().setEndpoint(endpoint).setAccountId(accountId).build();
    return queryAccount(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries all the information stored about an account in the network. The
   * returned account details may vary between calls, because an endpoint may route requests to
   * different validators within the network and region, and the validators may not be at the same
   * round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryAccountRequest request =
   *       QueryAccountRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setAccountId("accountId-1827029976")
   *           .setRoundId(-152212)
   *           .build();
   *   QueryAccountResponse response = universalLedgerClient.queryAccount(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final QueryAccountResponse queryAccount(QueryAccountRequest request) {
    return queryAccountCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code queryAccount(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link UniversalLedgerSettings}.
   *
   * <p>Deprecated: Use the [QueryData][google.cloud.universalledger.v1.UniversalLedger.QueryData]
   * method instead. Queries all the information stored about an account in the network. The
   * returned account details may vary between calls, because an endpoint may route requests to
   * different validators within the network and region, and the validators may not be at the same
   * round ID at any given time.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryAccountRequest request =
   *       QueryAccountRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setAccountId("accountId-1827029976")
   *           .setRoundId(-152212)
   *           .build();
   *   ApiFuture<QueryAccountResponse> future =
   *       universalLedgerClient.queryAccountCallable().futureCall(request);
   *   // Do something.
   *   QueryAccountResponse response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<QueryAccountRequest, QueryAccountResponse> queryAccountCallable() {
    return stub.queryAccountCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Queries the network for information stored on the ledger, such as accounts and transactions.
   *
   * <p>Access to certain sensitive fields, such as account balances, may be restricted based on the
   * identity of the sender derived from the signature in the request. If the sender lacks
   * permission, sensitive fields will be redacted from the response and reported in the
   * `redacted_fields` field.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   String endpoint = "endpoint1741102485";
   *   ByteString serializedSignedQueryRequest = ByteString.EMPTY;
   *   QueryDataResponse response =
   *       universalLedgerClient.queryData(endpoint, serializedSignedQueryRequest);
   * }
   * }</pre>
   *
   * @param endpoint Required. The endpoint to serve the request. Format:
   *     `projects/{project}/locations/{location}/endpoints/{endpoint}` The location is a region.
   * @param serializedSignedQueryRequest Required. A protobuf serialized
   *     [SignedQueryRequest][google.cloud.universalledger.v1.SignedQueryRequest] to query the
   *     Universal Ledger network.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final QueryDataResponse queryData(
      String endpoint, ByteString serializedSignedQueryRequest) {
    QueryDataRequest request =
        QueryDataRequest.newBuilder()
            .setEndpoint(endpoint)
            .setSerializedSignedQueryRequest(serializedSignedQueryRequest)
            .build();
    return queryData(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Queries the network for information stored on the ledger, such as accounts and transactions.
   *
   * <p>Access to certain sensitive fields, such as account balances, may be restricted based on the
   * identity of the sender derived from the signature in the request. If the sender lacks
   * permission, sensitive fields will be redacted from the response and reported in the
   * `redacted_fields` field.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryDataRequest request =
   *       QueryDataRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedQueryRequest(ByteString.EMPTY)
   *           .build();
   *   QueryDataResponse response = universalLedgerClient.queryData(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final QueryDataResponse queryData(QueryDataRequest request) {
    return queryDataCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code queryData(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link UniversalLedgerSettings}.
   *
   * <p>Queries the network for information stored on the ledger, such as accounts and transactions.
   *
   * <p>Access to certain sensitive fields, such as account balances, may be restricted based on the
   * identity of the sender derived from the signature in the request. If the sender lacks
   * permission, sensitive fields will be redacted from the response and reported in the
   * `redacted_fields` field.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
   *   QueryDataRequest request =
   *       QueryDataRequest.newBuilder()
   *           .setEndpoint("endpoint1741102485")
   *           .setSerializedSignedQueryRequest(ByteString.EMPTY)
   *           .build();
   *   ApiFuture<QueryDataResponse> future =
   *       universalLedgerClient.queryDataCallable().futureCall(request);
   *   // Do something.
   *   QueryDataResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<QueryDataRequest, QueryDataResponse> queryDataCallable() {
    return stub.queryDataCallable();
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

  public static class ListEndpointsPagedResponse
      extends AbstractPagedListResponse<
          ListEndpointsRequest,
          ListEndpointsResponse,
          Endpoint,
          ListEndpointsPage,
          ListEndpointsFixedSizeCollection> {

    public static ApiFuture<ListEndpointsPagedResponse> createAsync(
        PageContext<ListEndpointsRequest, ListEndpointsResponse, Endpoint> context,
        ApiFuture<ListEndpointsResponse> futureResponse) {
      ApiFuture<ListEndpointsPage> futurePage =
          ListEndpointsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListEndpointsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListEndpointsPagedResponse(ListEndpointsPage page) {
      super(page, ListEndpointsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListEndpointsPage
      extends AbstractPage<
          ListEndpointsRequest, ListEndpointsResponse, Endpoint, ListEndpointsPage> {

    private ListEndpointsPage(
        @Nullable PageContext<ListEndpointsRequest, ListEndpointsResponse, Endpoint> context,
        @Nullable ListEndpointsResponse response) {
      super(context, response);
    }

    private static ListEndpointsPage createEmptyPage() {
      return new ListEndpointsPage(null, null);
    }

    @Override
    protected ListEndpointsPage createPage(
        @Nullable PageContext<ListEndpointsRequest, ListEndpointsResponse, Endpoint> context,
        @Nullable ListEndpointsResponse response) {
      return new ListEndpointsPage(context, response);
    }

    @Override
    public ApiFuture<ListEndpointsPage> createPageAsync(
        @Nullable PageContext<ListEndpointsRequest, ListEndpointsResponse, Endpoint> context,
        ApiFuture<ListEndpointsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListEndpointsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListEndpointsRequest,
          ListEndpointsResponse,
          Endpoint,
          ListEndpointsPage,
          ListEndpointsFixedSizeCollection> {

    private ListEndpointsFixedSizeCollection(
        @Nullable List<ListEndpointsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListEndpointsFixedSizeCollection createEmptyCollection() {
      return new ListEndpointsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListEndpointsFixedSizeCollection createCollection(
        @Nullable List<ListEndpointsPage> pages, int collectionSize) {
      return new ListEndpointsFixedSizeCollection(pages, collectionSize);
    }
  }
}

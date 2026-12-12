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

import com.google.ads.admanager.v1.stub.BidderServiceStub;
import com.google.ads.admanager.v1.stub.BidderServiceStubSettings;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.util.concurrent.MoreExecutors;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Provides methods for handling `Bidder` objects.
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
 * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
 *   BidderName name = BidderName.of("[NETWORK_CODE]", "[BIDDER]");
 *   Bidder response = bidderServiceClient.getBidder(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the BidderServiceClient object to clean up resources such
 * as threads. In the example above, try-with-resources is used, which automatically calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> GetBidder</td>
 *      <td><p> Retrieves a `Bidder` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBidder(GetBidderRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBidder(BidderName name)
 *           <li><p> getBidder(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBidderCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBidders</td>
 *      <td><p> Lists `Bidder` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBidders(ListBiddersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBidders(NetworkName parent)
 *           <li><p> listBidders(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBiddersPagedCallable()
 *           <li><p> listBiddersCallable()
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
 * <p>This class can be customized by passing in a custom instance of BidderServiceSettings to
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
 * BidderServiceSettings bidderServiceSettings =
 *     BidderServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * BidderServiceClient bidderServiceClient = BidderServiceClient.create(bidderServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * bidderServiceClient.close();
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
 * BidderServiceSettings bidderServiceSettings =
 *     BidderServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * BidderServiceClient bidderServiceClient = BidderServiceClient.create(bidderServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * bidderServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class BidderServiceClient implements BackgroundResource {
  private final @Nullable BidderServiceSettings settings;
  private final BidderServiceStub stub;

  /** Constructs an instance of BidderServiceClient with default settings. */
  public static final BidderServiceClient create() throws IOException {
    return create(BidderServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of BidderServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final BidderServiceClient create(BidderServiceSettings settings)
      throws IOException {
    return new BidderServiceClient(settings);
  }

  /**
   * Constructs an instance of BidderServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(BidderServiceSettings).
   */
  public static final BidderServiceClient create(BidderServiceStub stub) {
    return new BidderServiceClient(stub);
  }

  /**
   * Constructs an instance of BidderServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected BidderServiceClient(BidderServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((BidderServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected BidderServiceClient(BidderServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable BidderServiceSettings getSettings() {
    return settings;
  }

  public BidderServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Bidder` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   BidderName name = BidderName.of("[NETWORK_CODE]", "[BIDDER]");
   *   Bidder response = bidderServiceClient.getBidder(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Bidder. Format:
   *     `networks/{network_code}/bidders/{bidder_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Bidder getBidder(@Nullable BidderName name) {
    GetBidderRequest request =
        GetBidderRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getBidder(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Bidder` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   String name = BidderName.of("[NETWORK_CODE]", "[BIDDER]").toString();
   *   Bidder response = bidderServiceClient.getBidder(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Bidder. Format:
   *     `networks/{network_code}/bidders/{bidder_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Bidder getBidder(String name) {
    GetBidderRequest request = GetBidderRequest.newBuilder().setName(name).build();
    return getBidder(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Bidder` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   GetBidderRequest request =
   *       GetBidderRequest.newBuilder()
   *           .setName(BidderName.of("[NETWORK_CODE]", "[BIDDER]").toString())
   *           .build();
   *   Bidder response = bidderServiceClient.getBidder(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Bidder getBidder(GetBidderRequest request) {
    return getBidderCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBidder(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BidderServiceSettings}.
   *
   * <p>Retrieves a `Bidder` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   GetBidderRequest request =
   *       GetBidderRequest.newBuilder()
   *           .setName(BidderName.of("[NETWORK_CODE]", "[BIDDER]").toString())
   *           .build();
   *   ApiFuture<Bidder> future = bidderServiceClient.getBidderCallable().futureCall(request);
   *   // Do something.
   *   Bidder response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBidderRequest, Bidder> getBidderCallable() {
    return stub.getBidderCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `Bidder` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (Bidder element : bidderServiceClient.listBidders(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of Bidders. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBiddersPagedResponse listBidders(@Nullable NetworkName parent) {
    ListBiddersRequest request =
        ListBiddersRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBidders(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `Bidder` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (Bidder element : bidderServiceClient.listBidders(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of Bidders. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBiddersPagedResponse listBidders(String parent) {
    ListBiddersRequest request = ListBiddersRequest.newBuilder().setParent(parent).build();
    return listBidders(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `Bidder` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   ListBiddersRequest request =
   *       ListBiddersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (Bidder element : bidderServiceClient.listBidders(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBiddersPagedResponse listBidders(ListBiddersRequest request) {
    return listBiddersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `Bidder` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   ListBiddersRequest request =
   *       ListBiddersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<Bidder> future = bidderServiceClient.listBiddersPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Bidder element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBiddersRequest, ListBiddersPagedResponse>
      listBiddersPagedCallable() {
    return stub.listBiddersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBidders(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BidderServiceSettings}.
   *
   * <p>Lists `Bidder` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
   *   ListBiddersRequest request =
   *       ListBiddersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListBiddersResponse response = bidderServiceClient.listBiddersCallable().call(request);
   *     for (Bidder element : response.getBiddersList()) {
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
  public final UnaryCallable<ListBiddersRequest, ListBiddersResponse> listBiddersCallable() {
    return stub.listBiddersCallable();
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

  public static class ListBiddersPagedResponse
      extends AbstractPagedListResponse<
          ListBiddersRequest,
          ListBiddersResponse,
          Bidder,
          ListBiddersPage,
          ListBiddersFixedSizeCollection> {

    public static ApiFuture<ListBiddersPagedResponse> createAsync(
        PageContext<ListBiddersRequest, ListBiddersResponse, Bidder> context,
        ApiFuture<ListBiddersResponse> futureResponse) {
      ApiFuture<ListBiddersPage> futurePage =
          ListBiddersPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListBiddersPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListBiddersPagedResponse(ListBiddersPage page) {
      super(page, ListBiddersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBiddersPage
      extends AbstractPage<ListBiddersRequest, ListBiddersResponse, Bidder, ListBiddersPage> {

    private ListBiddersPage(
        @Nullable PageContext<ListBiddersRequest, ListBiddersResponse, Bidder> context,
        @Nullable ListBiddersResponse response) {
      super(context, response);
    }

    private static ListBiddersPage createEmptyPage() {
      return new ListBiddersPage(null, null);
    }

    @Override
    protected ListBiddersPage createPage(
        @Nullable PageContext<ListBiddersRequest, ListBiddersResponse, Bidder> context,
        @Nullable ListBiddersResponse response) {
      return new ListBiddersPage(context, response);
    }

    @Override
    public ApiFuture<ListBiddersPage> createPageAsync(
        @Nullable PageContext<ListBiddersRequest, ListBiddersResponse, Bidder> context,
        ApiFuture<ListBiddersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBiddersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBiddersRequest,
          ListBiddersResponse,
          Bidder,
          ListBiddersPage,
          ListBiddersFixedSizeCollection> {

    private ListBiddersFixedSizeCollection(
        @Nullable List<ListBiddersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBiddersFixedSizeCollection createEmptyCollection() {
      return new ListBiddersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBiddersFixedSizeCollection createCollection(
        @Nullable List<ListBiddersPage> pages, int collectionSize) {
      return new ListBiddersFixedSizeCollection(pages, collectionSize);
    }
  }
}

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

import com.google.ads.admanager.v1.stub.ExchangeAdvertiserServiceStub;
import com.google.ads.admanager.v1.stub.ExchangeAdvertiserServiceStubSettings;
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
 * Service Description: Provides methods for handling `ExchangeAdvertiser` objects.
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
 * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
 *     ExchangeAdvertiserServiceClient.create()) {
 *   ExchangeAdvertiserName name =
 *       ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]");
 *   ExchangeAdvertiser response = exchangeAdvertiserServiceClient.getExchangeAdvertiser(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ExchangeAdvertiserServiceClient object to clean up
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
 *      <td><p> GetExchangeAdvertiser</td>
 *      <td><p> Retrieves an `ExchangeAdvertiser` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getExchangeAdvertiser(GetExchangeAdvertiserRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getExchangeAdvertiser(ExchangeAdvertiserName name)
 *           <li><p> getExchangeAdvertiser(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getExchangeAdvertiserCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListExchangeAdvertisers</td>
 *      <td><p> Lists `ExchangeAdvertiser` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listExchangeAdvertisers(ListExchangeAdvertisersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listExchangeAdvertisers(NetworkName parent)
 *           <li><p> listExchangeAdvertisers(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listExchangeAdvertisersPagedCallable()
 *           <li><p> listExchangeAdvertisersCallable()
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
 * ExchangeAdvertiserServiceSettings to create(). For example:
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
 * ExchangeAdvertiserServiceSettings exchangeAdvertiserServiceSettings =
 *     ExchangeAdvertiserServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
 *     ExchangeAdvertiserServiceClient.create(exchangeAdvertiserServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * exchangeAdvertiserServiceClient.close();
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
 * ExchangeAdvertiserServiceSettings exchangeAdvertiserServiceSettings =
 *     ExchangeAdvertiserServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
 *     ExchangeAdvertiserServiceClient.create(exchangeAdvertiserServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * exchangeAdvertiserServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ExchangeAdvertiserServiceClient implements BackgroundResource {
  private final @Nullable ExchangeAdvertiserServiceSettings settings;
  private final ExchangeAdvertiserServiceStub stub;

  /** Constructs an instance of ExchangeAdvertiserServiceClient with default settings. */
  public static final ExchangeAdvertiserServiceClient create() throws IOException {
    return create(ExchangeAdvertiserServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ExchangeAdvertiserServiceClient, using the given settings. The
   * channels are created based on the settings passed in, or defaults for any settings that are not
   * set.
   */
  public static final ExchangeAdvertiserServiceClient create(
      ExchangeAdvertiserServiceSettings settings) throws IOException {
    return new ExchangeAdvertiserServiceClient(settings);
  }

  /**
   * Constructs an instance of ExchangeAdvertiserServiceClient, using the given stub for making
   * calls. This is for advanced usage - prefer using create(ExchangeAdvertiserServiceSettings).
   */
  public static final ExchangeAdvertiserServiceClient create(ExchangeAdvertiserServiceStub stub) {
    return new ExchangeAdvertiserServiceClient(stub);
  }

  /**
   * Constructs an instance of ExchangeAdvertiserServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected ExchangeAdvertiserServiceClient(ExchangeAdvertiserServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((ExchangeAdvertiserServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected ExchangeAdvertiserServiceClient(ExchangeAdvertiserServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable ExchangeAdvertiserServiceSettings getSettings() {
    return settings;
  }

  public ExchangeAdvertiserServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeAdvertiser` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   ExchangeAdvertiserName name =
   *       ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]");
   *   ExchangeAdvertiser response = exchangeAdvertiserServiceClient.getExchangeAdvertiser(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ExchangeAdvertiser. Format:
   *     `networks/{network_code}/exchangeAdvertisers/{exchange_advertiser_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeAdvertiser getExchangeAdvertiser(@Nullable ExchangeAdvertiserName name) {
    GetExchangeAdvertiserRequest request =
        GetExchangeAdvertiserRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getExchangeAdvertiser(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeAdvertiser` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   String name = ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]").toString();
   *   ExchangeAdvertiser response = exchangeAdvertiserServiceClient.getExchangeAdvertiser(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ExchangeAdvertiser. Format:
   *     `networks/{network_code}/exchangeAdvertisers/{exchange_advertiser_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeAdvertiser getExchangeAdvertiser(String name) {
    GetExchangeAdvertiserRequest request =
        GetExchangeAdvertiserRequest.newBuilder().setName(name).build();
    return getExchangeAdvertiser(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeAdvertiser` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   GetExchangeAdvertiserRequest request =
   *       GetExchangeAdvertiserRequest.newBuilder()
   *           .setName(
   *               ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]").toString())
   *           .build();
   *   ExchangeAdvertiser response = exchangeAdvertiserServiceClient.getExchangeAdvertiser(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeAdvertiser getExchangeAdvertiser(GetExchangeAdvertiserRequest request) {
    return getExchangeAdvertiserCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getExchangeAdvertiser(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ExchangeAdvertiserServiceSettings}.
   *
   * <p>Retrieves an `ExchangeAdvertiser` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   GetExchangeAdvertiserRequest request =
   *       GetExchangeAdvertiserRequest.newBuilder()
   *           .setName(
   *               ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]").toString())
   *           .build();
   *   ApiFuture<ExchangeAdvertiser> future =
   *       exchangeAdvertiserServiceClient.getExchangeAdvertiserCallable().futureCall(request);
   *   // Do something.
   *   ExchangeAdvertiser response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
      getExchangeAdvertiserCallable() {
    return stub.getExchangeAdvertiserCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeAdvertiser` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (ExchangeAdvertiser element :
   *       exchangeAdvertiserServiceClient.listExchangeAdvertisers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ExchangeAdvertisers. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeAdvertisersPagedResponse listExchangeAdvertisers(
      @Nullable NetworkName parent) {
    ListExchangeAdvertisersRequest request =
        ListExchangeAdvertisersRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listExchangeAdvertisers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeAdvertiser` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (ExchangeAdvertiser element :
   *       exchangeAdvertiserServiceClient.listExchangeAdvertisers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ExchangeAdvertisers. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeAdvertisersPagedResponse listExchangeAdvertisers(String parent) {
    ListExchangeAdvertisersRequest request =
        ListExchangeAdvertisersRequest.newBuilder().setParent(parent).build();
    return listExchangeAdvertisers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeAdvertiser` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   ListExchangeAdvertisersRequest request =
   *       ListExchangeAdvertisersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (ExchangeAdvertiser element :
   *       exchangeAdvertiserServiceClient.listExchangeAdvertisers(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeAdvertisersPagedResponse listExchangeAdvertisers(
      ListExchangeAdvertisersRequest request) {
    return listExchangeAdvertisersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeAdvertiser` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   ListExchangeAdvertisersRequest request =
   *       ListExchangeAdvertisersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<ExchangeAdvertiser> future =
   *       exchangeAdvertiserServiceClient
   *           .listExchangeAdvertisersPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (ExchangeAdvertiser element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersPagedResponse>
      listExchangeAdvertisersPagedCallable() {
    return stub.listExchangeAdvertisersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listExchangeAdvertisers(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ExchangeAdvertiserServiceSettings}.
   *
   * <p>Lists `ExchangeAdvertiser` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
   *     ExchangeAdvertiserServiceClient.create()) {
   *   ListExchangeAdvertisersRequest request =
   *       ListExchangeAdvertisersRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListExchangeAdvertisersResponse response =
   *         exchangeAdvertiserServiceClient.listExchangeAdvertisersCallable().call(request);
   *     for (ExchangeAdvertiser element : response.getExchangeAdvertisersList()) {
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
  public final UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
      listExchangeAdvertisersCallable() {
    return stub.listExchangeAdvertisersCallable();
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

  public static class ListExchangeAdvertisersPagedResponse
      extends AbstractPagedListResponse<
          ListExchangeAdvertisersRequest,
          ListExchangeAdvertisersResponse,
          ExchangeAdvertiser,
          ListExchangeAdvertisersPage,
          ListExchangeAdvertisersFixedSizeCollection> {

    public static ApiFuture<ListExchangeAdvertisersPagedResponse> createAsync(
        PageContext<
                ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse, ExchangeAdvertiser>
            context,
        ApiFuture<ListExchangeAdvertisersResponse> futureResponse) {
      ApiFuture<ListExchangeAdvertisersPage> futurePage =
          ListExchangeAdvertisersPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListExchangeAdvertisersPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListExchangeAdvertisersPagedResponse(ListExchangeAdvertisersPage page) {
      super(page, ListExchangeAdvertisersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListExchangeAdvertisersPage
      extends AbstractPage<
          ListExchangeAdvertisersRequest,
          ListExchangeAdvertisersResponse,
          ExchangeAdvertiser,
          ListExchangeAdvertisersPage> {

    private ListExchangeAdvertisersPage(
        @Nullable
            PageContext<
                ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse, ExchangeAdvertiser>
            context,
        @Nullable ListExchangeAdvertisersResponse response) {
      super(context, response);
    }

    private static ListExchangeAdvertisersPage createEmptyPage() {
      return new ListExchangeAdvertisersPage(null, null);
    }

    @Override
    protected ListExchangeAdvertisersPage createPage(
        @Nullable
            PageContext<
                ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse, ExchangeAdvertiser>
            context,
        @Nullable ListExchangeAdvertisersResponse response) {
      return new ListExchangeAdvertisersPage(context, response);
    }

    @Override
    public ApiFuture<ListExchangeAdvertisersPage> createPageAsync(
        @Nullable
            PageContext<
                ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse, ExchangeAdvertiser>
            context,
        ApiFuture<ListExchangeAdvertisersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListExchangeAdvertisersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListExchangeAdvertisersRequest,
          ListExchangeAdvertisersResponse,
          ExchangeAdvertiser,
          ListExchangeAdvertisersPage,
          ListExchangeAdvertisersFixedSizeCollection> {

    private ListExchangeAdvertisersFixedSizeCollection(
        @Nullable List<ListExchangeAdvertisersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListExchangeAdvertisersFixedSizeCollection createEmptyCollection() {
      return new ListExchangeAdvertisersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListExchangeAdvertisersFixedSizeCollection createCollection(
        @Nullable List<ListExchangeAdvertisersPage> pages, int collectionSize) {
      return new ListExchangeAdvertisersFixedSizeCollection(pages, collectionSize);
    }
  }
}

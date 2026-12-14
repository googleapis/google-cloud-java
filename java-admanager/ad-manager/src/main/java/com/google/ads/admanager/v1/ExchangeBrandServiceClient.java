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

import com.google.ads.admanager.v1.stub.ExchangeBrandServiceStub;
import com.google.ads.admanager.v1.stub.ExchangeBrandServiceStubSettings;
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
 * Service Description: Provides methods for handling `ExchangeBrand` objects.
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
 * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
 *     ExchangeBrandServiceClient.create()) {
 *   ExchangeBrandName name = ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]");
 *   ExchangeBrand response = exchangeBrandServiceClient.getExchangeBrand(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ExchangeBrandServiceClient object to clean up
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
 *      <td><p> GetExchangeBrand</td>
 *      <td><p> Retrieves an `ExchangeBrand` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getExchangeBrand(GetExchangeBrandRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getExchangeBrand(ExchangeBrandName name)
 *           <li><p> getExchangeBrand(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getExchangeBrandCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListExchangeBrands</td>
 *      <td><p> Lists `ExchangeBrand` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listExchangeBrands(ListExchangeBrandsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listExchangeBrands(NetworkName parent)
 *           <li><p> listExchangeBrands(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listExchangeBrandsPagedCallable()
 *           <li><p> listExchangeBrandsCallable()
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
 * <p>This class can be customized by passing in a custom instance of ExchangeBrandServiceSettings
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
 * ExchangeBrandServiceSettings exchangeBrandServiceSettings =
 *     ExchangeBrandServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ExchangeBrandServiceClient exchangeBrandServiceClient =
 *     ExchangeBrandServiceClient.create(exchangeBrandServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * exchangeBrandServiceClient.close();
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
 * ExchangeBrandServiceSettings exchangeBrandServiceSettings =
 *     ExchangeBrandServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ExchangeBrandServiceClient exchangeBrandServiceClient =
 *     ExchangeBrandServiceClient.create(exchangeBrandServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * exchangeBrandServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ExchangeBrandServiceClient implements BackgroundResource {
  private final @Nullable ExchangeBrandServiceSettings settings;
  private final ExchangeBrandServiceStub stub;

  /** Constructs an instance of ExchangeBrandServiceClient with default settings. */
  public static final ExchangeBrandServiceClient create() throws IOException {
    return create(ExchangeBrandServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ExchangeBrandServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final ExchangeBrandServiceClient create(ExchangeBrandServiceSettings settings)
      throws IOException {
    return new ExchangeBrandServiceClient(settings);
  }

  /**
   * Constructs an instance of ExchangeBrandServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(ExchangeBrandServiceSettings).
   */
  public static final ExchangeBrandServiceClient create(ExchangeBrandServiceStub stub) {
    return new ExchangeBrandServiceClient(stub);
  }

  /**
   * Constructs an instance of ExchangeBrandServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected ExchangeBrandServiceClient(ExchangeBrandServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((ExchangeBrandServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected ExchangeBrandServiceClient(ExchangeBrandServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable ExchangeBrandServiceSettings getSettings() {
    return settings;
  }

  public ExchangeBrandServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeBrand` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   ExchangeBrandName name = ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]");
   *   ExchangeBrand response = exchangeBrandServiceClient.getExchangeBrand(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ExchangeBrand. Format:
   *     `networks/{network_code}/exchangeBrands/{exchange_brand_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeBrand getExchangeBrand(@Nullable ExchangeBrandName name) {
    GetExchangeBrandRequest request =
        GetExchangeBrandRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getExchangeBrand(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeBrand` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   String name = ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]").toString();
   *   ExchangeBrand response = exchangeBrandServiceClient.getExchangeBrand(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the ExchangeBrand. Format:
   *     `networks/{network_code}/exchangeBrands/{exchange_brand_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeBrand getExchangeBrand(String name) {
    GetExchangeBrandRequest request = GetExchangeBrandRequest.newBuilder().setName(name).build();
    return getExchangeBrand(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `ExchangeBrand` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   GetExchangeBrandRequest request =
   *       GetExchangeBrandRequest.newBuilder()
   *           .setName(ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]").toString())
   *           .build();
   *   ExchangeBrand response = exchangeBrandServiceClient.getExchangeBrand(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ExchangeBrand getExchangeBrand(GetExchangeBrandRequest request) {
    return getExchangeBrandCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getExchangeBrand(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ExchangeBrandServiceSettings}.
   *
   * <p>Retrieves an `ExchangeBrand` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   GetExchangeBrandRequest request =
   *       GetExchangeBrandRequest.newBuilder()
   *           .setName(ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]").toString())
   *           .build();
   *   ApiFuture<ExchangeBrand> future =
   *       exchangeBrandServiceClient.getExchangeBrandCallable().futureCall(request);
   *   // Do something.
   *   ExchangeBrand response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetExchangeBrandRequest, ExchangeBrand> getExchangeBrandCallable() {
    return stub.getExchangeBrandCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeBrand` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (ExchangeBrand element :
   *       exchangeBrandServiceClient.listExchangeBrands(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ExchangeBrands. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeBrandsPagedResponse listExchangeBrands(@Nullable NetworkName parent) {
    ListExchangeBrandsRequest request =
        ListExchangeBrandsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listExchangeBrands(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeBrand` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (ExchangeBrand element :
   *       exchangeBrandServiceClient.listExchangeBrands(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of ExchangeBrands. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeBrandsPagedResponse listExchangeBrands(String parent) {
    ListExchangeBrandsRequest request =
        ListExchangeBrandsRequest.newBuilder().setParent(parent).build();
    return listExchangeBrands(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeBrand` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   ListExchangeBrandsRequest request =
   *       ListExchangeBrandsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (ExchangeBrand element :
   *       exchangeBrandServiceClient.listExchangeBrands(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListExchangeBrandsPagedResponse listExchangeBrands(
      ListExchangeBrandsRequest request) {
    return listExchangeBrandsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `ExchangeBrand` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   ListExchangeBrandsRequest request =
   *       ListExchangeBrandsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<ExchangeBrand> future =
   *       exchangeBrandServiceClient.listExchangeBrandsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ExchangeBrand element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsPagedResponse>
      listExchangeBrandsPagedCallable() {
    return stub.listExchangeBrandsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listExchangeBrands(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ExchangeBrandServiceSettings}.
   *
   * <p>Lists `ExchangeBrand` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
   *     ExchangeBrandServiceClient.create()) {
   *   ListExchangeBrandsRequest request =
   *       ListExchangeBrandsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListExchangeBrandsResponse response =
   *         exchangeBrandServiceClient.listExchangeBrandsCallable().call(request);
   *     for (ExchangeBrand element : response.getExchangeBrandsList()) {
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
  public final UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
      listExchangeBrandsCallable() {
    return stub.listExchangeBrandsCallable();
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

  public static class ListExchangeBrandsPagedResponse
      extends AbstractPagedListResponse<
          ListExchangeBrandsRequest,
          ListExchangeBrandsResponse,
          ExchangeBrand,
          ListExchangeBrandsPage,
          ListExchangeBrandsFixedSizeCollection> {

    public static ApiFuture<ListExchangeBrandsPagedResponse> createAsync(
        PageContext<ListExchangeBrandsRequest, ListExchangeBrandsResponse, ExchangeBrand> context,
        ApiFuture<ListExchangeBrandsResponse> futureResponse) {
      ApiFuture<ListExchangeBrandsPage> futurePage =
          ListExchangeBrandsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListExchangeBrandsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListExchangeBrandsPagedResponse(ListExchangeBrandsPage page) {
      super(page, ListExchangeBrandsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListExchangeBrandsPage
      extends AbstractPage<
          ListExchangeBrandsRequest,
          ListExchangeBrandsResponse,
          ExchangeBrand,
          ListExchangeBrandsPage> {

    private ListExchangeBrandsPage(
        @Nullable PageContext<ListExchangeBrandsRequest, ListExchangeBrandsResponse, ExchangeBrand>
            context,
        @Nullable ListExchangeBrandsResponse response) {
      super(context, response);
    }

    private static ListExchangeBrandsPage createEmptyPage() {
      return new ListExchangeBrandsPage(null, null);
    }

    @Override
    protected ListExchangeBrandsPage createPage(
        @Nullable PageContext<ListExchangeBrandsRequest, ListExchangeBrandsResponse, ExchangeBrand>
            context,
        @Nullable ListExchangeBrandsResponse response) {
      return new ListExchangeBrandsPage(context, response);
    }

    @Override
    public ApiFuture<ListExchangeBrandsPage> createPageAsync(
        @Nullable PageContext<ListExchangeBrandsRequest, ListExchangeBrandsResponse, ExchangeBrand>
            context,
        ApiFuture<ListExchangeBrandsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListExchangeBrandsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListExchangeBrandsRequest,
          ListExchangeBrandsResponse,
          ExchangeBrand,
          ListExchangeBrandsPage,
          ListExchangeBrandsFixedSizeCollection> {

    private ListExchangeBrandsFixedSizeCollection(
        @Nullable List<ListExchangeBrandsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListExchangeBrandsFixedSizeCollection createEmptyCollection() {
      return new ListExchangeBrandsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListExchangeBrandsFixedSizeCollection createCollection(
        @Nullable List<ListExchangeBrandsPage> pages, int collectionSize) {
      return new ListExchangeBrandsFixedSizeCollection(pages, collectionSize);
    }
  }
}

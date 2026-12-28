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

import com.google.ads.admanager.v1.stub.AdCategoryServiceStub;
import com.google.ads.admanager.v1.stub.AdCategoryServiceStubSettings;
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
 * Service Description: Provides methods for reading `AdCategory` objects.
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
 * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
 *   AdCategoryName name = AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]");
 *   AdCategory response = adCategoryServiceClient.getAdCategory(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AdCategoryServiceClient object to clean up resources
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
 *      <td><p> GetAdCategory</td>
 *      <td><p> Retrieves an `AdCategory` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAdCategory(GetAdCategoryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAdCategory(AdCategoryName name)
 *           <li><p> getAdCategory(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAdCategoryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAdCategories</td>
 *      <td><p> Lists `AdCategory` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAdCategories(ListAdCategoriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAdCategories(NetworkName parent)
 *           <li><p> listAdCategories(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAdCategoriesPagedCallable()
 *           <li><p> listAdCategoriesCallable()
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
 * <p>This class can be customized by passing in a custom instance of AdCategoryServiceSettings to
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
 * AdCategoryServiceSettings adCategoryServiceSettings =
 *     AdCategoryServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AdCategoryServiceClient adCategoryServiceClient =
 *     AdCategoryServiceClient.create(adCategoryServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adCategoryServiceClient.close();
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
 * AdCategoryServiceSettings adCategoryServiceSettings =
 *     AdCategoryServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AdCategoryServiceClient adCategoryServiceClient =
 *     AdCategoryServiceClient.create(adCategoryServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adCategoryServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AdCategoryServiceClient implements BackgroundResource {
  private final @Nullable AdCategoryServiceSettings settings;
  private final AdCategoryServiceStub stub;

  /** Constructs an instance of AdCategoryServiceClient with default settings. */
  public static final AdCategoryServiceClient create() throws IOException {
    return create(AdCategoryServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AdCategoryServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AdCategoryServiceClient create(AdCategoryServiceSettings settings)
      throws IOException {
    return new AdCategoryServiceClient(settings);
  }

  /**
   * Constructs an instance of AdCategoryServiceClient, using the given stub for making calls. This
   * is for advanced usage - prefer using create(AdCategoryServiceSettings).
   */
  public static final AdCategoryServiceClient create(AdCategoryServiceStub stub) {
    return new AdCategoryServiceClient(stub);
  }

  /**
   * Constructs an instance of AdCategoryServiceClient, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected AdCategoryServiceClient(AdCategoryServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AdCategoryServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected AdCategoryServiceClient(AdCategoryServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable AdCategoryServiceSettings getSettings() {
    return settings;
  }

  public AdCategoryServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdCategory` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   AdCategoryName name = AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]");
   *   AdCategory response = adCategoryServiceClient.getAdCategory(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AdCategory. Format:
   *     `networks/{network_code}/adCategories/{ad_category_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdCategory getAdCategory(@Nullable AdCategoryName name) {
    GetAdCategoryRequest request =
        GetAdCategoryRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAdCategory(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdCategory` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   String name = AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]").toString();
   *   AdCategory response = adCategoryServiceClient.getAdCategory(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AdCategory. Format:
   *     `networks/{network_code}/adCategories/{ad_category_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdCategory getAdCategory(String name) {
    GetAdCategoryRequest request = GetAdCategoryRequest.newBuilder().setName(name).build();
    return getAdCategory(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdCategory` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   GetAdCategoryRequest request =
   *       GetAdCategoryRequest.newBuilder()
   *           .setName(AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]").toString())
   *           .build();
   *   AdCategory response = adCategoryServiceClient.getAdCategory(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdCategory getAdCategory(GetAdCategoryRequest request) {
    return getAdCategoryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAdCategory(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AdCategoryServiceSettings}.
   *
   * <p>Retrieves an `AdCategory` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   GetAdCategoryRequest request =
   *       GetAdCategoryRequest.newBuilder()
   *           .setName(AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]").toString())
   *           .build();
   *   ApiFuture<AdCategory> future =
   *       adCategoryServiceClient.getAdCategoryCallable().futureCall(request);
   *   // Do something.
   *   AdCategory response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAdCategoryRequest, AdCategory> getAdCategoryCallable() {
    return stub.getAdCategoryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdCategory` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (AdCategory element : adCategoryServiceClient.listAdCategories(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdCategories. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdCategoriesPagedResponse listAdCategories(@Nullable NetworkName parent) {
    ListAdCategoriesRequest request =
        ListAdCategoriesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAdCategories(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdCategory` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (AdCategory element : adCategoryServiceClient.listAdCategories(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdCategories. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdCategoriesPagedResponse listAdCategories(String parent) {
    ListAdCategoriesRequest request =
        ListAdCategoriesRequest.newBuilder().setParent(parent).build();
    return listAdCategories(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdCategory` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   ListAdCategoriesRequest request =
   *       ListAdCategoriesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (AdCategory element : adCategoryServiceClient.listAdCategories(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdCategoriesPagedResponse listAdCategories(ListAdCategoriesRequest request) {
    return listAdCategoriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdCategory` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   ListAdCategoriesRequest request =
   *       ListAdCategoriesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<AdCategory> future =
   *       adCategoryServiceClient.listAdCategoriesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AdCategory element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesPagedResponse>
      listAdCategoriesPagedCallable() {
    return stub.listAdCategoriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAdCategories(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdCategoryServiceSettings}.
   *
   * <p>Lists `AdCategory` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
   *   ListAdCategoriesRequest request =
   *       ListAdCategoriesRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListAdCategoriesResponse response =
   *         adCategoryServiceClient.listAdCategoriesCallable().call(request);
   *     for (AdCategory element : response.getAdCategoriesList()) {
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
  public final UnaryCallable<ListAdCategoriesRequest, ListAdCategoriesResponse>
      listAdCategoriesCallable() {
    return stub.listAdCategoriesCallable();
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

  public static class ListAdCategoriesPagedResponse
      extends AbstractPagedListResponse<
          ListAdCategoriesRequest,
          ListAdCategoriesResponse,
          AdCategory,
          ListAdCategoriesPage,
          ListAdCategoriesFixedSizeCollection> {

    public static ApiFuture<ListAdCategoriesPagedResponse> createAsync(
        PageContext<ListAdCategoriesRequest, ListAdCategoriesResponse, AdCategory> context,
        ApiFuture<ListAdCategoriesResponse> futureResponse) {
      ApiFuture<ListAdCategoriesPage> futurePage =
          ListAdCategoriesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAdCategoriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAdCategoriesPagedResponse(ListAdCategoriesPage page) {
      super(page, ListAdCategoriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAdCategoriesPage
      extends AbstractPage<
          ListAdCategoriesRequest, ListAdCategoriesResponse, AdCategory, ListAdCategoriesPage> {

    private ListAdCategoriesPage(
        @Nullable PageContext<ListAdCategoriesRequest, ListAdCategoriesResponse, AdCategory>
            context,
        @Nullable ListAdCategoriesResponse response) {
      super(context, response);
    }

    private static ListAdCategoriesPage createEmptyPage() {
      return new ListAdCategoriesPage(null, null);
    }

    @Override
    protected ListAdCategoriesPage createPage(
        @Nullable PageContext<ListAdCategoriesRequest, ListAdCategoriesResponse, AdCategory>
            context,
        @Nullable ListAdCategoriesResponse response) {
      return new ListAdCategoriesPage(context, response);
    }

    @Override
    public ApiFuture<ListAdCategoriesPage> createPageAsync(
        @Nullable PageContext<ListAdCategoriesRequest, ListAdCategoriesResponse, AdCategory>
            context,
        ApiFuture<ListAdCategoriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAdCategoriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAdCategoriesRequest,
          ListAdCategoriesResponse,
          AdCategory,
          ListAdCategoriesPage,
          ListAdCategoriesFixedSizeCollection> {

    private ListAdCategoriesFixedSizeCollection(
        @Nullable List<ListAdCategoriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAdCategoriesFixedSizeCollection createEmptyCollection() {
      return new ListAdCategoriesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAdCategoriesFixedSizeCollection createCollection(
        @Nullable List<ListAdCategoriesPage> pages, int collectionSize) {
      return new ListAdCategoriesFixedSizeCollection(pages, collectionSize);
    }
  }
}

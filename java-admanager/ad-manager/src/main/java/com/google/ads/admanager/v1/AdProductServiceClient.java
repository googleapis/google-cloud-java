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

import com.google.ads.admanager.v1.stub.AdProductServiceStub;
import com.google.ads.admanager.v1.stub.AdProductServiceStubSettings;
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
 * Service Description: Provides methods for handling `AdProduct` objects.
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
 * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
 *   AdProductName name = AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]");
 *   AdProduct response = adProductServiceClient.getAdProduct(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AdProductServiceClient object to clean up resources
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
 *      <td><p> GetAdProduct</td>
 *      <td><p> Retrieves an `AdProduct` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAdProduct(GetAdProductRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAdProduct(AdProductName name)
 *           <li><p> getAdProduct(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAdProductCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAdProducts</td>
 *      <td><p> Lists `AdProduct` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAdProducts(ListAdProductsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAdProducts(NetworkName parent)
 *           <li><p> listAdProducts(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAdProductsPagedCallable()
 *           <li><p> listAdProductsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAdProduct</td>
 *      <td><p> Creates an `AdProduct` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAdProduct(CreateAdProductRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createAdProduct(NetworkName parent, AdProduct adProduct)
 *           <li><p> createAdProduct(String parent, AdProduct adProduct)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAdProductCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchCreateAdProducts</td>
 *      <td><p> Creates `AdProduct` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchCreateAdProducts(NetworkName parent, List&lt;CreateAdProductRequest&gt; requests)
 *           <li><p> batchCreateAdProducts(String parent, List&lt;CreateAdProductRequest&gt; requests)
 *           <li><p> batchCreateAdProducts(BatchCreateAdProductsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchCreateAdProductsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAdProduct</td>
 *      <td><p> Updates an `AdProduct` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAdProduct(UpdateAdProductRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateAdProduct(AdProduct adProduct, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAdProductCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUpdateAdProducts</td>
 *      <td><p> Batch updates `AdProduct` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUpdateAdProducts(NetworkName parent, List&lt;UpdateAdProductRequest&gt; requests)
 *           <li><p> batchUpdateAdProducts(String parent, List&lt;UpdateAdProductRequest&gt; requests)
 *           <li><p> batchUpdateAdProducts(BatchUpdateAdProductsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUpdateAdProductsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchArchiveAdProducts</td>
 *      <td><p> Batch archives `AdProduct` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchArchiveAdProducts(BatchArchiveAdProductsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchArchiveAdProducts(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchArchiveAdProducts(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchArchiveAdProductsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUnarchiveAdProducts</td>
 *      <td><p> Batch unarchives `AdProduct` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUnarchiveAdProducts(BatchUnarchiveAdProductsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchUnarchiveAdProducts(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchUnarchiveAdProducts(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUnarchiveAdProductsCallable()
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
 * <p>This class can be customized by passing in a custom instance of AdProductServiceSettings to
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
 * AdProductServiceSettings adProductServiceSettings =
 *     AdProductServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AdProductServiceClient adProductServiceClient =
 *     AdProductServiceClient.create(adProductServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adProductServiceClient.close();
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
 * AdProductServiceSettings adProductServiceSettings =
 *     AdProductServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AdProductServiceClient adProductServiceClient =
 *     AdProductServiceClient.create(adProductServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adProductServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AdProductServiceClient implements BackgroundResource {
  private final @Nullable AdProductServiceSettings settings;
  private final AdProductServiceStub stub;

  /** Constructs an instance of AdProductServiceClient with default settings. */
  public static final AdProductServiceClient create() throws IOException {
    return create(AdProductServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AdProductServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AdProductServiceClient create(AdProductServiceSettings settings)
      throws IOException {
    return new AdProductServiceClient(settings);
  }

  /**
   * Constructs an instance of AdProductServiceClient, using the given stub for making calls. This
   * is for advanced usage - prefer using create(AdProductServiceSettings).
   */
  public static final AdProductServiceClient create(AdProductServiceStub stub) {
    return new AdProductServiceClient(stub);
  }

  /**
   * Constructs an instance of AdProductServiceClient, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected AdProductServiceClient(AdProductServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AdProductServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected AdProductServiceClient(AdProductServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable AdProductServiceSettings getSettings() {
    return settings;
  }

  public AdProductServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   AdProductName name = AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]");
   *   AdProduct response = adProductServiceClient.getAdProduct(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AdProduct. Format:
   *     `networks/{network_code}/adProducts/{ad_product_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct getAdProduct(@Nullable AdProductName name) {
    GetAdProductRequest request =
        GetAdProductRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAdProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String name = AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]").toString();
   *   AdProduct response = adProductServiceClient.getAdProduct(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AdProduct. Format:
   *     `networks/{network_code}/adProducts/{ad_product_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct getAdProduct(String name) {
    GetAdProductRequest request = GetAdProductRequest.newBuilder().setName(name).build();
    return getAdProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   GetAdProductRequest request =
   *       GetAdProductRequest.newBuilder()
   *           .setName(AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]").toString())
   *           .build();
   *   AdProduct response = adProductServiceClient.getAdProduct(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct getAdProduct(GetAdProductRequest request) {
    return getAdProductCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAdProduct(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AdProductServiceSettings}.
   *
   * <p>Retrieves an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   GetAdProductRequest request =
   *       GetAdProductRequest.newBuilder()
   *           .setName(AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]").toString())
   *           .build();
   *   ApiFuture<AdProduct> future =
   *       adProductServiceClient.getAdProductCallable().futureCall(request);
   *   // Do something.
   *   AdProduct response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAdProductRequest, AdProduct> getAdProductCallable() {
    return stub.getAdProductCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (AdProduct element : adProductServiceClient.listAdProducts(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdProducts. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdProductsPagedResponse listAdProducts(@Nullable NetworkName parent) {
    ListAdProductsRequest request =
        ListAdProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (AdProduct element : adProductServiceClient.listAdProducts(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdProducts. Format:
   *     `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdProductsPagedResponse listAdProducts(String parent) {
    ListAdProductsRequest request = ListAdProductsRequest.newBuilder().setParent(parent).build();
    return listAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   ListAdProductsRequest request =
   *       ListAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (AdProduct element : adProductServiceClient.listAdProducts(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAdProductsPagedResponse listAdProducts(ListAdProductsRequest request) {
    return listAdProductsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   ListAdProductsRequest request =
   *       ListAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<AdProduct> future =
   *       adProductServiceClient.listAdProductsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AdProduct element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAdProductsRequest, ListAdProductsPagedResponse>
      listAdProductsPagedCallable() {
    return stub.listAdProductsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAdProducts(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdProductServiceSettings}.
   *
   * <p>Lists `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   ListAdProductsRequest request =
   *       ListAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListAdProductsResponse response =
   *         adProductServiceClient.listAdProductsCallable().call(request);
   *     for (AdProduct element : response.getAdProductsList()) {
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
  public final UnaryCallable<ListAdProductsRequest, ListAdProductsResponse>
      listAdProductsCallable() {
    return stub.listAdProductsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   AdProduct adProduct = AdProduct.newBuilder().build();
   *   AdProduct response = adProductServiceClient.createAdProduct(parent, adProduct);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `AdProduct` will be created. Format:
   *     `networks/{network_code}`
   * @param adProduct Required. The `AdProduct` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct createAdProduct(@Nullable NetworkName parent, AdProduct adProduct) {
    CreateAdProductRequest request =
        CreateAdProductRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAdProduct(adProduct)
            .build();
    return createAdProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   AdProduct adProduct = AdProduct.newBuilder().build();
   *   AdProduct response = adProductServiceClient.createAdProduct(parent, adProduct);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `AdProduct` will be created. Format:
   *     `networks/{network_code}`
   * @param adProduct Required. The `AdProduct` to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct createAdProduct(String parent, AdProduct adProduct) {
    CreateAdProductRequest request =
        CreateAdProductRequest.newBuilder().setParent(parent).setAdProduct(adProduct).build();
    return createAdProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   CreateAdProductRequest request =
   *       CreateAdProductRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setAdProduct(AdProduct.newBuilder().build())
   *           .build();
   *   AdProduct response = adProductServiceClient.createAdProduct(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct createAdProduct(CreateAdProductRequest request) {
    return createAdProductCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createAdProduct(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AdProductServiceSettings}.
   *
   * <p>Creates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   CreateAdProductRequest request =
   *       CreateAdProductRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setAdProduct(AdProduct.newBuilder().build())
   *           .build();
   *   ApiFuture<AdProduct> future =
   *       adProductServiceClient.createAdProductCallable().futureCall(request);
   *   // Do something.
   *   AdProduct response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAdProductRequest, AdProduct> createAdProductCallable() {
    return stub.createAdProductCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<CreateAdProductRequest> requests = new ArrayList<>();
   *   BatchCreateAdProductsResponse response =
   *       adProductServiceClient.batchCreateAdProducts(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateAdProductRequest must match this
   *     field.
   * @param requests Required. The `AdProduct` objects to create. A maximum of 100 objects can be
   *     created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAdProductsResponse batchCreateAdProducts(
      @Nullable NetworkName parent, List<CreateAdProductRequest> requests) {
    BatchCreateAdProductsRequest request =
        BatchCreateAdProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchCreateAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<CreateAdProductRequest> requests = new ArrayList<>();
   *   BatchCreateAdProductsResponse response =
   *       adProductServiceClient.batchCreateAdProducts(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateAdProductRequest must match this
   *     field.
   * @param requests Required. The `AdProduct` objects to create. A maximum of 100 objects can be
   *     created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAdProductsResponse batchCreateAdProducts(
      String parent, List<CreateAdProductRequest> requests) {
    BatchCreateAdProductsRequest request =
        BatchCreateAdProductsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchCreateAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchCreateAdProductsRequest request =
   *       BatchCreateAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateAdProductRequest>())
   *           .build();
   *   BatchCreateAdProductsResponse response =
   *       adProductServiceClient.batchCreateAdProducts(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAdProductsResponse batchCreateAdProducts(
      BatchCreateAdProductsRequest request) {
    return batchCreateAdProductsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code batchCreateAdProducts(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdProductServiceSettings}.
   *
   * <p>Creates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchCreateAdProductsRequest request =
   *       BatchCreateAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateAdProductRequest>())
   *           .build();
   *   ApiFuture<BatchCreateAdProductsResponse> future =
   *       adProductServiceClient.batchCreateAdProductsCallable().futureCall(request);
   *   // Do something.
   *   BatchCreateAdProductsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsCallable() {
    return stub.batchCreateAdProductsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   AdProduct adProduct = AdProduct.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AdProduct response = adProductServiceClient.updateAdProduct(adProduct, updateMask);
   * }
   * }</pre>
   *
   * @param adProduct Required. The `AdProduct` to update.
   *     <p>The `AdProduct`'s `name` is used to identify the `AdProduct` to update.
   * @param updateMask Optional. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct updateAdProduct(AdProduct adProduct, FieldMask updateMask) {
    UpdateAdProductRequest request =
        UpdateAdProductRequest.newBuilder()
            .setAdProduct(adProduct)
            .setUpdateMask(updateMask)
            .build();
    return updateAdProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   UpdateAdProductRequest request =
   *       UpdateAdProductRequest.newBuilder()
   *           .setAdProduct(AdProduct.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   AdProduct response = adProductServiceClient.updateAdProduct(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AdProduct updateAdProduct(UpdateAdProductRequest request) {
    return updateAdProductCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateAdProduct(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AdProductServiceSettings}.
   *
   * <p>Updates an `AdProduct` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   UpdateAdProductRequest request =
   *       UpdateAdProductRequest.newBuilder()
   *           .setAdProduct(AdProduct.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<AdProduct> future =
   *       adProductServiceClient.updateAdProductCallable().futureCall(request);
   *   // Do something.
   *   AdProduct response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAdProductRequest, AdProduct> updateAdProductCallable() {
    return stub.updateAdProductCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<UpdateAdProductRequest> requests = new ArrayList<>();
   *   BatchUpdateAdProductsResponse response =
   *       adProductServiceClient.batchUpdateAdProducts(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be updated. Format:
   *     `networks/{network_code}`
   * @param requests Required. The `AdProduct` objects to update. A maximum of 100 objects can be
   *     updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAdProductsResponse batchUpdateAdProducts(
      @Nullable NetworkName parent, List<UpdateAdProductRequest> requests) {
    BatchUpdateAdProductsRequest request =
        BatchUpdateAdProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchUpdateAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<UpdateAdProductRequest> requests = new ArrayList<>();
   *   BatchUpdateAdProductsResponse response =
   *       adProductServiceClient.batchUpdateAdProducts(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be updated. Format:
   *     `networks/{network_code}`
   * @param requests Required. The `AdProduct` objects to update. A maximum of 100 objects can be
   *     updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAdProductsResponse batchUpdateAdProducts(
      String parent, List<UpdateAdProductRequest> requests) {
    BatchUpdateAdProductsRequest request =
        BatchUpdateAdProductsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchUpdateAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchUpdateAdProductsRequest request =
   *       BatchUpdateAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateAdProductRequest>())
   *           .build();
   *   BatchUpdateAdProductsResponse response =
   *       adProductServiceClient.batchUpdateAdProducts(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAdProductsResponse batchUpdateAdProducts(
      BatchUpdateAdProductsRequest request) {
    return batchUpdateAdProductsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code batchUpdateAdProducts(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdProductServiceSettings}.
   *
   * <p>Batch updates `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchUpdateAdProductsRequest request =
   *       BatchUpdateAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateAdProductRequest>())
   *           .build();
   *   ApiFuture<BatchUpdateAdProductsResponse> future =
   *       adProductServiceClient.batchUpdateAdProductsCallable().futureCall(request);
   *   // Do something.
   *   BatchUpdateAdProductsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsCallable() {
    return stub.batchUpdateAdProductsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchArchiveAdProductsResponse response =
   *       adProductServiceClient.batchArchiveAdProducts(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be archived. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `AdProduct` objects to archive. A maximum of 100
   *     objects can be archived in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveAdProductsResponse batchArchiveAdProducts(
      @Nullable NetworkName parent, List<String> names) {
    BatchArchiveAdProductsRequest request =
        BatchArchiveAdProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchArchiveAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchArchiveAdProductsResponse response =
   *       adProductServiceClient.batchArchiveAdProducts(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be archived. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `AdProduct` objects to archive. A maximum of 100
   *     objects can be archived in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveAdProductsResponse batchArchiveAdProducts(
      String parent, List<String> names) {
    BatchArchiveAdProductsRequest request =
        BatchArchiveAdProductsRequest.newBuilder().setParent(parent).addAllNames(names).build();
    return batchArchiveAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch archives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchArchiveAdProductsRequest request =
   *       BatchArchiveAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchArchiveAdProductsResponse response =
   *       adProductServiceClient.batchArchiveAdProducts(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchArchiveAdProductsResponse batchArchiveAdProducts(
      BatchArchiveAdProductsRequest request) {
    return batchArchiveAdProductsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code batchArchiveAdProducts(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdProductServiceSettings}.
   *
   * <p>Batch archives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchArchiveAdProductsRequest request =
   *       BatchArchiveAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchArchiveAdProductsResponse> future =
   *       adProductServiceClient.batchArchiveAdProductsCallable().futureCall(request);
   *   // Do something.
   *   BatchArchiveAdProductsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsCallable() {
    return stub.batchArchiveAdProductsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchUnarchiveAdProductsResponse response =
   *       adProductServiceClient.batchUnarchiveAdProducts(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be unarchived. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `AdProduct` objects to unarchive. A maximum of 100
   *     objects can be unarchived in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveAdProductsResponse batchUnarchiveAdProducts(
      @Nullable NetworkName parent, List<String> names) {
    BatchUnarchiveAdProductsRequest request =
        BatchUnarchiveAdProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchUnarchiveAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchUnarchiveAdProductsResponse response =
   *       adProductServiceClient.batchUnarchiveAdProducts(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AdProducts` will be unarchived. Format:
   *     `networks/{network_code}`
   * @param names Required. The names of the `AdProduct` objects to unarchive. A maximum of 100
   *     objects can be unarchived in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveAdProductsResponse batchUnarchiveAdProducts(
      String parent, List<String> names) {
    BatchUnarchiveAdProductsRequest request =
        BatchUnarchiveAdProductsRequest.newBuilder().setParent(parent).addAllNames(names).build();
    return batchUnarchiveAdProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch unarchives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchUnarchiveAdProductsRequest request =
   *       BatchUnarchiveAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchUnarchiveAdProductsResponse response =
   *       adProductServiceClient.batchUnarchiveAdProducts(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUnarchiveAdProductsResponse batchUnarchiveAdProducts(
      BatchUnarchiveAdProductsRequest request) {
    return batchUnarchiveAdProductsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchUnarchiveAdProducts(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdProductServiceSettings}.
   *
   * <p>Batch unarchives `AdProduct` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
   *   BatchUnarchiveAdProductsRequest request =
   *       BatchUnarchiveAdProductsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchUnarchiveAdProductsResponse> future =
   *       adProductServiceClient.batchUnarchiveAdProductsCallable().futureCall(request);
   *   // Do something.
   *   BatchUnarchiveAdProductsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsCallable() {
    return stub.batchUnarchiveAdProductsCallable();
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

  public static class ListAdProductsPagedResponse
      extends AbstractPagedListResponse<
          ListAdProductsRequest,
          ListAdProductsResponse,
          AdProduct,
          ListAdProductsPage,
          ListAdProductsFixedSizeCollection> {

    public static ApiFuture<ListAdProductsPagedResponse> createAsync(
        PageContext<ListAdProductsRequest, ListAdProductsResponse, AdProduct> context,
        ApiFuture<ListAdProductsResponse> futureResponse) {
      ApiFuture<ListAdProductsPage> futurePage =
          ListAdProductsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAdProductsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAdProductsPagedResponse(ListAdProductsPage page) {
      super(page, ListAdProductsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAdProductsPage
      extends AbstractPage<
          ListAdProductsRequest, ListAdProductsResponse, AdProduct, ListAdProductsPage> {

    private ListAdProductsPage(
        @Nullable PageContext<ListAdProductsRequest, ListAdProductsResponse, AdProduct> context,
        @Nullable ListAdProductsResponse response) {
      super(context, response);
    }

    private static ListAdProductsPage createEmptyPage() {
      return new ListAdProductsPage(null, null);
    }

    @Override
    protected ListAdProductsPage createPage(
        @Nullable PageContext<ListAdProductsRequest, ListAdProductsResponse, AdProduct> context,
        @Nullable ListAdProductsResponse response) {
      return new ListAdProductsPage(context, response);
    }

    @Override
    public ApiFuture<ListAdProductsPage> createPageAsync(
        @Nullable PageContext<ListAdProductsRequest, ListAdProductsResponse, AdProduct> context,
        ApiFuture<ListAdProductsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAdProductsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAdProductsRequest,
          ListAdProductsResponse,
          AdProduct,
          ListAdProductsPage,
          ListAdProductsFixedSizeCollection> {

    private ListAdProductsFixedSizeCollection(
        @Nullable List<ListAdProductsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAdProductsFixedSizeCollection createEmptyCollection() {
      return new ListAdProductsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAdProductsFixedSizeCollection createCollection(
        @Nullable List<ListAdProductsPage> pages, int collectionSize) {
      return new ListAdProductsFixedSizeCollection(pages, collectionSize);
    }
  }
}

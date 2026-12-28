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

package com.google.shopping.merchant.products.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.shopping.merchant.products.v1.stub.ProductsServiceStub;
import com.google.shopping.merchant.products.v1.stub.ProductsServiceStubSettings;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Service to use Product resource.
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
 * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
 *   ProductName name = ProductName.of("[ACCOUNT]", "[PRODUCT]");
 *   Product response = productsServiceClient.getProduct(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ProductsServiceClient object to clean up resources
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
 *      <td><p> GetProduct</td>
 *      <td><p> Retrieves the processed product from your Merchant Center account.
 * <p>  After inserting, updating, or deleting a product input, it may take several minutes before the updated final product can be retrieved.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getProduct(GetProductRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getProduct(ProductName name)
 *           <li><p> getProduct(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getProductCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListProducts</td>
 *      <td><p> Lists the processed products in your Merchant Center account. The response might contain fewer items than specified by `pageSize`. Rely on `pageToken` to determine if there are more items to be requested.
 * <p>  After inserting, updating, or deleting a product input, it may take several minutes before the updated processed product can be retrieved.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listProducts(ListProductsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listProducts(AccountName parent)
 *           <li><p> listProducts(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listProductsPagedCallable()
 *           <li><p> listProductsCallable()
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
 * <p>This class can be customized by passing in a custom instance of ProductsServiceSettings to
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
 * ProductsServiceSettings productsServiceSettings =
 *     ProductsServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ProductsServiceClient productsServiceClient =
 *     ProductsServiceClient.create(productsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * productsServiceClient.close();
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
 * ProductsServiceSettings productsServiceSettings =
 *     ProductsServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ProductsServiceClient productsServiceClient =
 *     ProductsServiceClient.create(productsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * productsServiceClient.close();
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
 * ProductsServiceSettings productsServiceSettings =
 *     ProductsServiceSettings.newHttpJsonBuilder().build();
 * ProductsServiceClient productsServiceClient =
 *     ProductsServiceClient.create(productsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * productsServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ProductsServiceClient implements BackgroundResource {
  private final @Nullable ProductsServiceSettings settings;
  private final ProductsServiceStub stub;

  /** Constructs an instance of ProductsServiceClient with default settings. */
  public static final ProductsServiceClient create() throws IOException {
    return create(ProductsServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ProductsServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final ProductsServiceClient create(ProductsServiceSettings settings)
      throws IOException {
    return new ProductsServiceClient(settings);
  }

  /**
   * Constructs an instance of ProductsServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(ProductsServiceSettings).
   */
  public static final ProductsServiceClient create(ProductsServiceStub stub) {
    return new ProductsServiceClient(stub);
  }

  /**
   * Constructs an instance of ProductsServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected ProductsServiceClient(ProductsServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((ProductsServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected ProductsServiceClient(ProductsServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable ProductsServiceSettings getSettings() {
    return settings;
  }

  public ProductsServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves the processed product from your Merchant Center account.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated final product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   ProductName name = ProductName.of("[ACCOUNT]", "[PRODUCT]");
   *   Product response = productsServiceClient.getProduct(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the product. Format: `accounts/{account}/products/{product}`
   *     <p>The `{product}` segment is a unique identifier for the product. This identifier must be
   *     unique within a merchant account and generally follows the structure:
   *     `content_language~feed_label~offer_id`. Example: `en~US~sku123` For legacy local products,
   *     the structure is: `local~content_language~feed_label~offer_id`. Example:
   *     `local~en~US~sku123`
   *     <p>The format of the `{product}` segment in the URL is automatically detected by the
   *     server, supporting two options:
   *     <p>1. &#42;&#42;Encoded Format&#42;&#42;: The `{product}` segment is an unpadded base64url
   *     encoded string (RFC 4648 Section 5). The decoded string must result in the
   *     `content_language~feed_label~offer_id` structure. This encoding MUST be used if any part of
   *     the product identifier (like `offer_id`) contains characters such as `/`, `%`, or `~`.
   *     &#42; Example: To represent the product ID `en~US~sku/123`, the `{product}` segment must be
   *     the unpadded base64url encoding of this string, which is `ZW5-VVN-c2t1LzEyMw`. The full
   *     resource name for the product would be `accounts/123/products/ZW5-VVN-c2t1LzEyMw`.
   *     <p>2. &#42;&#42;Plain Format&#42;&#42;: The `{product}` segment is the tilde-separated
   *     string `content_language~feed_label~offer_id`. This format is suitable only when
   *     `content_language`, `feed_label`, and `offer_id` do not contain URL-problematic characters
   *     like `/`, `%`, or `~`.
   *     <p>We recommend using the &#42;&#42;Encoded Format&#42;&#42; for all product IDs to ensure
   *     correct parsing, especially those containing special characters. The presence of tilde
   *     (`~`) characters in the `{product}` segment is used to differentiate between the two
   *     formats.
   *     <p>Note: For calls to the v1beta version, the plain format is
   *     `channel~content_language~feed_label~offer_id`, for example:
   *     `accounts/123/products/online~en~US~sku123`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Product getProduct(@Nullable ProductName name) {
    GetProductRequest request =
        GetProductRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves the processed product from your Merchant Center account.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated final product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   String name = ProductName.of("[ACCOUNT]", "[PRODUCT]").toString();
   *   Product response = productsServiceClient.getProduct(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the product. Format: `accounts/{account}/products/{product}`
   *     <p>The `{product}` segment is a unique identifier for the product. This identifier must be
   *     unique within a merchant account and generally follows the structure:
   *     `content_language~feed_label~offer_id`. Example: `en~US~sku123` For legacy local products,
   *     the structure is: `local~content_language~feed_label~offer_id`. Example:
   *     `local~en~US~sku123`
   *     <p>The format of the `{product}` segment in the URL is automatically detected by the
   *     server, supporting two options:
   *     <p>1. &#42;&#42;Encoded Format&#42;&#42;: The `{product}` segment is an unpadded base64url
   *     encoded string (RFC 4648 Section 5). The decoded string must result in the
   *     `content_language~feed_label~offer_id` structure. This encoding MUST be used if any part of
   *     the product identifier (like `offer_id`) contains characters such as `/`, `%`, or `~`.
   *     &#42; Example: To represent the product ID `en~US~sku/123`, the `{product}` segment must be
   *     the unpadded base64url encoding of this string, which is `ZW5-VVN-c2t1LzEyMw`. The full
   *     resource name for the product would be `accounts/123/products/ZW5-VVN-c2t1LzEyMw`.
   *     <p>2. &#42;&#42;Plain Format&#42;&#42;: The `{product}` segment is the tilde-separated
   *     string `content_language~feed_label~offer_id`. This format is suitable only when
   *     `content_language`, `feed_label`, and `offer_id` do not contain URL-problematic characters
   *     like `/`, `%`, or `~`.
   *     <p>We recommend using the &#42;&#42;Encoded Format&#42;&#42; for all product IDs to ensure
   *     correct parsing, especially those containing special characters. The presence of tilde
   *     (`~`) characters in the `{product}` segment is used to differentiate between the two
   *     formats.
   *     <p>Note: For calls to the v1beta version, the plain format is
   *     `channel~content_language~feed_label~offer_id`, for example:
   *     `accounts/123/products/online~en~US~sku123`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Product getProduct(String name) {
    GetProductRequest request = GetProductRequest.newBuilder().setName(name).build();
    return getProduct(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves the processed product from your Merchant Center account.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated final product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   GetProductRequest request =
   *       GetProductRequest.newBuilder()
   *           .setName(ProductName.of("[ACCOUNT]", "[PRODUCT]").toString())
   *           .build();
   *   Product response = productsServiceClient.getProduct(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Product getProduct(GetProductRequest request) {
    return getProductCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getProduct(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ProductsServiceSettings}.
   *
   * <p>Retrieves the processed product from your Merchant Center account.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated final product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   GetProductRequest request =
   *       GetProductRequest.newBuilder()
   *           .setName(ProductName.of("[ACCOUNT]", "[PRODUCT]").toString())
   *           .build();
   *   ApiFuture<Product> future = productsServiceClient.getProductCallable().futureCall(request);
   *   // Do something.
   *   Product response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetProductRequest, Product> getProductCallable() {
    return stub.getProductCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the processed products in your Merchant Center account. The response might contain fewer
   * items than specified by `pageSize`. Rely on `pageToken` to determine if there are more items to
   * be requested.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated processed product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   AccountName parent = AccountName.of("[ACCOUNT]");
   *   for (Product element : productsServiceClient.listProducts(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The account to list processed products for. Format:
   *     `accounts/{account}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProductsPagedResponse listProducts(@Nullable AccountName parent) {
    ListProductsRequest request =
        ListProductsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the processed products in your Merchant Center account. The response might contain fewer
   * items than specified by `pageSize`. Rely on `pageToken` to determine if there are more items to
   * be requested.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated processed product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   String parent = AccountName.of("[ACCOUNT]").toString();
   *   for (Product element : productsServiceClient.listProducts(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The account to list processed products for. Format:
   *     `accounts/{account}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProductsPagedResponse listProducts(String parent) {
    ListProductsRequest request = ListProductsRequest.newBuilder().setParent(parent).build();
    return listProducts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the processed products in your Merchant Center account. The response might contain fewer
   * items than specified by `pageSize`. Rely on `pageToken` to determine if there are more items to
   * be requested.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated processed product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   ListProductsRequest request =
   *       ListProductsRequest.newBuilder()
   *           .setParent(AccountName.of("[ACCOUNT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Product element : productsServiceClient.listProducts(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProductsPagedResponse listProducts(ListProductsRequest request) {
    return listProductsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the processed products in your Merchant Center account. The response might contain fewer
   * items than specified by `pageSize`. Rely on `pageToken` to determine if there are more items to
   * be requested.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated processed product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   ListProductsRequest request =
   *       ListProductsRequest.newBuilder()
   *           .setParent(AccountName.of("[ACCOUNT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Product> future =
   *       productsServiceClient.listProductsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Product element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListProductsRequest, ListProductsPagedResponse>
      listProductsPagedCallable() {
    return stub.listProductsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listProducts(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProductsServiceSettings}.
   *
   * <p>Lists the processed products in your Merchant Center account. The response might contain
   * fewer items than specified by `pageSize`. Rely on `pageToken` to determine if there are more
   * items to be requested.
   *
   * <p>After inserting, updating, or deleting a product input, it may take several minutes before
   * the updated processed product can be retrieved.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProductsServiceClient productsServiceClient = ProductsServiceClient.create()) {
   *   ListProductsRequest request =
   *       ListProductsRequest.newBuilder()
   *           .setParent(AccountName.of("[ACCOUNT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListProductsResponse response = productsServiceClient.listProductsCallable().call(request);
   *     for (Product element : response.getProductsList()) {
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
  public final UnaryCallable<ListProductsRequest, ListProductsResponse> listProductsCallable() {
    return stub.listProductsCallable();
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

  public static class ListProductsPagedResponse
      extends AbstractPagedListResponse<
          ListProductsRequest,
          ListProductsResponse,
          Product,
          ListProductsPage,
          ListProductsFixedSizeCollection> {

    public static ApiFuture<ListProductsPagedResponse> createAsync(
        PageContext<ListProductsRequest, ListProductsResponse, Product> context,
        ApiFuture<ListProductsResponse> futureResponse) {
      ApiFuture<ListProductsPage> futurePage =
          ListProductsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListProductsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListProductsPagedResponse(ListProductsPage page) {
      super(page, ListProductsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListProductsPage
      extends AbstractPage<ListProductsRequest, ListProductsResponse, Product, ListProductsPage> {

    private ListProductsPage(
        @Nullable PageContext<ListProductsRequest, ListProductsResponse, Product> context,
        @Nullable ListProductsResponse response) {
      super(context, response);
    }

    private static ListProductsPage createEmptyPage() {
      return new ListProductsPage(null, null);
    }

    @Override
    protected ListProductsPage createPage(
        @Nullable PageContext<ListProductsRequest, ListProductsResponse, Product> context,
        @Nullable ListProductsResponse response) {
      return new ListProductsPage(context, response);
    }

    @Override
    public ApiFuture<ListProductsPage> createPageAsync(
        @Nullable PageContext<ListProductsRequest, ListProductsResponse, Product> context,
        ApiFuture<ListProductsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListProductsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListProductsRequest,
          ListProductsResponse,
          Product,
          ListProductsPage,
          ListProductsFixedSizeCollection> {

    private ListProductsFixedSizeCollection(
        @Nullable List<ListProductsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListProductsFixedSizeCollection createEmptyCollection() {
      return new ListProductsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListProductsFixedSizeCollection createCollection(
        @Nullable List<ListProductsPage> pages, int collectionSize) {
      return new ListProductsFixedSizeCollection(pages, collectionSize);
    }
  }
}

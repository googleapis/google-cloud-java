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

package com.google.cloud.chronicle.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.chronicle.v1.stub.FeaturedContentRuleServiceStub;
import com.google.cloud.chronicle.v1.stub.FeaturedContentRuleServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: This service provides functionality for managing FeaturedContentRule.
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
 * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
 *     FeaturedContentRuleServiceClient.create()) {
 *   ContentHubName parent = ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]");
 *   for (FeaturedContentRule element :
 *       featuredContentRuleServiceClient.listFeaturedContentRules(parent).iterateAll()) {
 *     // doThingsWith(element);
 *   }
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the FeaturedContentRuleServiceClient object to clean up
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
 *      <td><p> ListFeaturedContentRules</td>
 *      <td><p> Lists FeaturedContentRules</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listFeaturedContentRules(ListFeaturedContentRulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listFeaturedContentRules(ContentHubName parent)
 *           <li><p> listFeaturedContentRules(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listFeaturedContentRulesPagedCallable()
 *           <li><p> listFeaturedContentRulesCallable()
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
 * FeaturedContentRuleServiceSettings to create(). For example:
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
 * FeaturedContentRuleServiceSettings featuredContentRuleServiceSettings =
 *     FeaturedContentRuleServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
 *     FeaturedContentRuleServiceClient.create(featuredContentRuleServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * featuredContentRuleServiceClient.close();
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
 * FeaturedContentRuleServiceSettings featuredContentRuleServiceSettings =
 *     FeaturedContentRuleServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
 *     FeaturedContentRuleServiceClient.create(featuredContentRuleServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * featuredContentRuleServiceClient.close();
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
 * FeaturedContentRuleServiceSettings featuredContentRuleServiceSettings =
 *     FeaturedContentRuleServiceSettings.newHttpJsonBuilder().build();
 * FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
 *     FeaturedContentRuleServiceClient.create(featuredContentRuleServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * featuredContentRuleServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class FeaturedContentRuleServiceClient implements BackgroundResource {
  private final @Nullable FeaturedContentRuleServiceSettings settings;
  private final FeaturedContentRuleServiceStub stub;

  /** Constructs an instance of FeaturedContentRuleServiceClient with default settings. */
  public static final FeaturedContentRuleServiceClient create() throws IOException {
    return create(FeaturedContentRuleServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of FeaturedContentRuleServiceClient, using the given settings. The
   * channels are created based on the settings passed in, or defaults for any settings that are not
   * set.
   */
  public static final FeaturedContentRuleServiceClient create(
      FeaturedContentRuleServiceSettings settings) throws IOException {
    return new FeaturedContentRuleServiceClient(settings);
  }

  /**
   * Constructs an instance of FeaturedContentRuleServiceClient, using the given stub for making
   * calls. This is for advanced usage - prefer using create(FeaturedContentRuleServiceSettings).
   */
  public static final FeaturedContentRuleServiceClient create(FeaturedContentRuleServiceStub stub) {
    return new FeaturedContentRuleServiceClient(stub);
  }

  /**
   * Constructs an instance of FeaturedContentRuleServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected FeaturedContentRuleServiceClient(FeaturedContentRuleServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((FeaturedContentRuleServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected FeaturedContentRuleServiceClient(FeaturedContentRuleServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable FeaturedContentRuleServiceSettings getSettings() {
    return settings;
  }

  public FeaturedContentRuleServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists FeaturedContentRules
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
   *     FeaturedContentRuleServiceClient.create()) {
   *   ContentHubName parent = ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]");
   *   for (FeaturedContentRule element :
   *       featuredContentRuleServiceClient.listFeaturedContentRules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent which owns this collection of FeaturedContentRules. Format:
   *     projects/{project}/locations/{location}/instances/{instance}/contentHub
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListFeaturedContentRulesPagedResponse listFeaturedContentRules(
      @Nullable ContentHubName parent) {
    ListFeaturedContentRulesRequest request =
        ListFeaturedContentRulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listFeaturedContentRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists FeaturedContentRules
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
   *     FeaturedContentRuleServiceClient.create()) {
   *   String parent = ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString();
   *   for (FeaturedContentRule element :
   *       featuredContentRuleServiceClient.listFeaturedContentRules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent which owns this collection of FeaturedContentRules. Format:
   *     projects/{project}/locations/{location}/instances/{instance}/contentHub
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListFeaturedContentRulesPagedResponse listFeaturedContentRules(String parent) {
    ListFeaturedContentRulesRequest request =
        ListFeaturedContentRulesRequest.newBuilder().setParent(parent).build();
    return listFeaturedContentRules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists FeaturedContentRules
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
   *     FeaturedContentRuleServiceClient.create()) {
   *   ListFeaturedContentRulesRequest request =
   *       ListFeaturedContentRulesRequest.newBuilder()
   *           .setParent(ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (FeaturedContentRule element :
   *       featuredContentRuleServiceClient.listFeaturedContentRules(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListFeaturedContentRulesPagedResponse listFeaturedContentRules(
      ListFeaturedContentRulesRequest request) {
    return listFeaturedContentRulesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists FeaturedContentRules
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
   *     FeaturedContentRuleServiceClient.create()) {
   *   ListFeaturedContentRulesRequest request =
   *       ListFeaturedContentRulesRequest.newBuilder()
   *           .setParent(ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<FeaturedContentRule> future =
   *       featuredContentRuleServiceClient
   *           .listFeaturedContentRulesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (FeaturedContentRule element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListFeaturedContentRulesRequest, ListFeaturedContentRulesPagedResponse>
      listFeaturedContentRulesPagedCallable() {
    return stub.listFeaturedContentRulesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listFeaturedContentRules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FeaturedContentRuleServiceSettings}.
   *
   * <p>Lists FeaturedContentRules
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FeaturedContentRuleServiceClient featuredContentRuleServiceClient =
   *     FeaturedContentRuleServiceClient.create()) {
   *   ListFeaturedContentRulesRequest request =
   *       ListFeaturedContentRulesRequest.newBuilder()
   *           .setParent(ContentHubName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListFeaturedContentRulesResponse response =
   *         featuredContentRuleServiceClient.listFeaturedContentRulesCallable().call(request);
   *     for (FeaturedContentRule element : response.getFeaturedContentRulesList()) {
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
  public final UnaryCallable<ListFeaturedContentRulesRequest, ListFeaturedContentRulesResponse>
      listFeaturedContentRulesCallable() {
    return stub.listFeaturedContentRulesCallable();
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

  public static class ListFeaturedContentRulesPagedResponse
      extends AbstractPagedListResponse<
          ListFeaturedContentRulesRequest,
          ListFeaturedContentRulesResponse,
          FeaturedContentRule,
          ListFeaturedContentRulesPage,
          ListFeaturedContentRulesFixedSizeCollection> {

    public static ApiFuture<ListFeaturedContentRulesPagedResponse> createAsync(
        PageContext<
                ListFeaturedContentRulesRequest,
                ListFeaturedContentRulesResponse,
                FeaturedContentRule>
            context,
        ApiFuture<ListFeaturedContentRulesResponse> futureResponse) {
      ApiFuture<ListFeaturedContentRulesPage> futurePage =
          ListFeaturedContentRulesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListFeaturedContentRulesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListFeaturedContentRulesPagedResponse(ListFeaturedContentRulesPage page) {
      super(page, ListFeaturedContentRulesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListFeaturedContentRulesPage
      extends AbstractPage<
          ListFeaturedContentRulesRequest,
          ListFeaturedContentRulesResponse,
          FeaturedContentRule,
          ListFeaturedContentRulesPage> {

    private ListFeaturedContentRulesPage(
        @Nullable
            PageContext<
                ListFeaturedContentRulesRequest,
                ListFeaturedContentRulesResponse,
                FeaturedContentRule>
            context,
        @Nullable ListFeaturedContentRulesResponse response) {
      super(context, response);
    }

    private static ListFeaturedContentRulesPage createEmptyPage() {
      return new ListFeaturedContentRulesPage(null, null);
    }

    @Override
    protected ListFeaturedContentRulesPage createPage(
        @Nullable
            PageContext<
                ListFeaturedContentRulesRequest,
                ListFeaturedContentRulesResponse,
                FeaturedContentRule>
            context,
        @Nullable ListFeaturedContentRulesResponse response) {
      return new ListFeaturedContentRulesPage(context, response);
    }

    @Override
    public ApiFuture<ListFeaturedContentRulesPage> createPageAsync(
        @Nullable
            PageContext<
                ListFeaturedContentRulesRequest,
                ListFeaturedContentRulesResponse,
                FeaturedContentRule>
            context,
        ApiFuture<ListFeaturedContentRulesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListFeaturedContentRulesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListFeaturedContentRulesRequest,
          ListFeaturedContentRulesResponse,
          FeaturedContentRule,
          ListFeaturedContentRulesPage,
          ListFeaturedContentRulesFixedSizeCollection> {

    private ListFeaturedContentRulesFixedSizeCollection(
        @Nullable List<ListFeaturedContentRulesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListFeaturedContentRulesFixedSizeCollection createEmptyCollection() {
      return new ListFeaturedContentRulesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListFeaturedContentRulesFixedSizeCollection createCollection(
        @Nullable List<ListFeaturedContentRulesPage> pages, int collectionSize) {
      return new ListFeaturedContentRulesFixedSizeCollection(pages, collectionSize);
    }
  }
}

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

import com.google.ads.admanager.v1.stub.AdReviewCenterAdServiceStub;
import com.google.ads.admanager.v1.stub.AdReviewCenterAdServiceStubSettings;
import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.httpjson.longrunning.OperationsClient;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.longrunning.Operation;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Provides methods for handling `AdReviewCenterAd` objects.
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
 * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
 *     AdReviewCenterAdServiceClient.create()) {
 *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
 *   FetchAdReviewCenterCustomLabelsResponse response =
 *       adReviewCenterAdServiceClient.fetchAdReviewCenterCustomLabels(parent);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AdReviewCenterAdServiceClient object to clean up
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
 *      <td><p> SearchAdReviewCenterAds</td>
 *      <td><p> Searches for AdReviewCenterAds.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchAdReviewCenterAds(SearchAdReviewCenterAdsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchAdReviewCenterAds(WebPropertyName parent)
 *           <li><p> searchAdReviewCenterAds(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchAdReviewCenterAdsPagedCallable()
 *           <li><p> searchAdReviewCenterAdsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchAllowAdReviewCenterAds</td>
 *      <td><p> Batch allows AdReviewCenterAds. This method supports partial success. Some operations may succeed while others fail. Callers should check the failedRequests field in the response to determine which operations failed.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchAllowAdReviewCenterAdsAsync(BatchAllowAdReviewCenterAdsRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> batchAllowAdReviewCenterAdsAsync(WebPropertyName parent)
 *           <li><p> batchAllowAdReviewCenterAdsAsync(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchAllowAdReviewCenterAdsOperationCallable()
 *           <li><p> batchAllowAdReviewCenterAdsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchBlockAdReviewCenterAds</td>
 *      <td><p> Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may succeed while others fail. Callers should check the failedRequests field in the response to determine which operations failed.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchBlockAdReviewCenterAdsAsync(BatchBlockAdReviewCenterAdsRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> batchBlockAdReviewCenterAdsAsync(WebPropertyName parent)
 *           <li><p> batchBlockAdReviewCenterAdsAsync(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchBlockAdReviewCenterAdsOperationCallable()
 *           <li><p> batchBlockAdReviewCenterAdsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchAdReviewCenterCustomLabels</td>
 *      <td><p> Fetches all custom labels for a publisher. Custom labels can help you filter and find creatives with the associated label. For more information, see https://support.google.com/admanager/answer/13812863.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchAdReviewCenterCustomLabels(FetchAdReviewCenterCustomLabelsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchAdReviewCenterCustomLabels(WebPropertyName parent)
 *           <li><p> fetchAdReviewCenterCustomLabels(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchAdReviewCenterCustomLabelsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchApplyAdReviewCenterCustomLabels</td>
 *      <td><p> Performs batch apply on custom labels associated with Ad review center ads. Custom labels can help you filter and find creatives with the associated label. For more information, see https://support.google.com/admanager/answer/13812863.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchApplyAdReviewCenterCustomLabels(BatchApplyAdReviewCenterCustomLabelsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchApplyAdReviewCenterCustomLabels(WebPropertyName parent)
 *           <li><p> batchApplyAdReviewCenterCustomLabels(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchApplyAdReviewCenterCustomLabelsCallable()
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
 * AdReviewCenterAdServiceSettings to create(). For example:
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
 * AdReviewCenterAdServiceSettings adReviewCenterAdServiceSettings =
 *     AdReviewCenterAdServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
 *     AdReviewCenterAdServiceClient.create(adReviewCenterAdServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adReviewCenterAdServiceClient.close();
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
 * AdReviewCenterAdServiceSettings adReviewCenterAdServiceSettings =
 *     AdReviewCenterAdServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
 *     AdReviewCenterAdServiceClient.create(adReviewCenterAdServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * adReviewCenterAdServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AdReviewCenterAdServiceClient implements BackgroundResource {
  private final @Nullable AdReviewCenterAdServiceSettings settings;
  private final AdReviewCenterAdServiceStub stub;
  private final OperationsClient httpJsonOperationsClient;

  /** Constructs an instance of AdReviewCenterAdServiceClient with default settings. */
  public static final AdReviewCenterAdServiceClient create() throws IOException {
    return create(AdReviewCenterAdServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AdReviewCenterAdServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AdReviewCenterAdServiceClient create(AdReviewCenterAdServiceSettings settings)
      throws IOException {
    return new AdReviewCenterAdServiceClient(settings);
  }

  /**
   * Constructs an instance of AdReviewCenterAdServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(AdReviewCenterAdServiceSettings).
   */
  public static final AdReviewCenterAdServiceClient create(AdReviewCenterAdServiceStub stub) {
    return new AdReviewCenterAdServiceClient(stub);
  }

  /**
   * Constructs an instance of AdReviewCenterAdServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected AdReviewCenterAdServiceClient(AdReviewCenterAdServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((AdReviewCenterAdServiceStubSettings) settings.getStubSettings()).createStub();
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected AdReviewCenterAdServiceClient(AdReviewCenterAdServiceStub stub) {
    this.settings = null;
    this.stub = stub;
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable AdReviewCenterAdServiceSettings getSettings() {
    return settings;
  }

  public AdReviewCenterAdServiceStub getStub() {
    return stub;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  public final OperationsClient getHttpJsonOperationsClient() {
    return httpJsonOperationsClient;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for AdReviewCenterAds.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
   *   for (AdReviewCenterAd element :
   *       adReviewCenterAdServiceClient.searchAdReviewCenterAds(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAdReviewCenterAdsPagedResponse searchAdReviewCenterAds(
      @Nullable WebPropertyName parent) {
    SearchAdReviewCenterAdsRequest request =
        SearchAdReviewCenterAdsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchAdReviewCenterAds(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for AdReviewCenterAds.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   String parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString();
   *   for (AdReviewCenterAd element :
   *       adReviewCenterAdServiceClient.searchAdReviewCenterAds(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAdReviewCenterAdsPagedResponse searchAdReviewCenterAds(String parent) {
    SearchAdReviewCenterAdsRequest request =
        SearchAdReviewCenterAdsRequest.newBuilder().setParent(parent).build();
    return searchAdReviewCenterAds(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for AdReviewCenterAds.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   SearchAdReviewCenterAdsRequest request =
   *       SearchAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAdReviewCenterAdId(new ArrayList<String>())
   *           .addAllAdReviewCenterAds(new ArrayList<String>())
   *           .setDateTimeRange(Interval.newBuilder().build())
   *           .addAllSearchText(new ArrayList<String>())
   *           .addAllBuyerAccountId(new ArrayList<Long>())
   *           .addAllProgrammaticBuyers(new ArrayList<String>())
   *           .addAllAdResponseId(new ArrayList<String>())
   *           .addAllAdvertiserDisplayNames(new ArrayList<String>())
   *           .addAllLanguageCodes(new ArrayList<String>())
   *           .addAllRegionCodes(new ArrayList<String>())
   *           .addAllAdTypes(new ArrayList<ArcCreativeFormatEnum.ArcCreativeFormat>())
   *           .addAllAdvertiserApps(new ArrayList<String>())
   *           .addAllPublisherDomains(new ArrayList<String>())
   *           .setNewInLastDays(575817221)
   *           .addAllLabelIds(new ArrayList<String>())
   *           .build();
   *   for (AdReviewCenterAd element :
   *       adReviewCenterAdServiceClient.searchAdReviewCenterAds(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAdReviewCenterAdsPagedResponse searchAdReviewCenterAds(
      SearchAdReviewCenterAdsRequest request) {
    return searchAdReviewCenterAdsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches for AdReviewCenterAds.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   SearchAdReviewCenterAdsRequest request =
   *       SearchAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAdReviewCenterAdId(new ArrayList<String>())
   *           .addAllAdReviewCenterAds(new ArrayList<String>())
   *           .setDateTimeRange(Interval.newBuilder().build())
   *           .addAllSearchText(new ArrayList<String>())
   *           .addAllBuyerAccountId(new ArrayList<Long>())
   *           .addAllProgrammaticBuyers(new ArrayList<String>())
   *           .addAllAdResponseId(new ArrayList<String>())
   *           .addAllAdvertiserDisplayNames(new ArrayList<String>())
   *           .addAllLanguageCodes(new ArrayList<String>())
   *           .addAllRegionCodes(new ArrayList<String>())
   *           .addAllAdTypes(new ArrayList<ArcCreativeFormatEnum.ArcCreativeFormat>())
   *           .addAllAdvertiserApps(new ArrayList<String>())
   *           .addAllPublisherDomains(new ArrayList<String>())
   *           .setNewInLastDays(575817221)
   *           .addAllLabelIds(new ArrayList<String>())
   *           .build();
   *   ApiFuture<AdReviewCenterAd> future =
   *       adReviewCenterAdServiceClient.searchAdReviewCenterAdsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AdReviewCenterAd element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsPagedResponse>
      searchAdReviewCenterAdsPagedCallable() {
    return stub.searchAdReviewCenterAdsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchAdReviewCenterAds(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdReviewCenterAdServiceSettings}.
   *
   * <p>Searches for AdReviewCenterAds.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   SearchAdReviewCenterAdsRequest request =
   *       SearchAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAdReviewCenterAdId(new ArrayList<String>())
   *           .addAllAdReviewCenterAds(new ArrayList<String>())
   *           .setDateTimeRange(Interval.newBuilder().build())
   *           .addAllSearchText(new ArrayList<String>())
   *           .addAllBuyerAccountId(new ArrayList<Long>())
   *           .addAllProgrammaticBuyers(new ArrayList<String>())
   *           .addAllAdResponseId(new ArrayList<String>())
   *           .addAllAdvertiserDisplayNames(new ArrayList<String>())
   *           .addAllLanguageCodes(new ArrayList<String>())
   *           .addAllRegionCodes(new ArrayList<String>())
   *           .addAllAdTypes(new ArrayList<ArcCreativeFormatEnum.ArcCreativeFormat>())
   *           .addAllAdvertiserApps(new ArrayList<String>())
   *           .addAllPublisherDomains(new ArrayList<String>())
   *           .setNewInLastDays(575817221)
   *           .addAllLabelIds(new ArrayList<String>())
   *           .build();
   *   while (true) {
   *     SearchAdReviewCenterAdsResponse response =
   *         adReviewCenterAdServiceClient.searchAdReviewCenterAdsCallable().call(request);
   *     for (AdReviewCenterAd element : response.getAdReviewCenterAdsList()) {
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
  public final UnaryCallable<SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsResponse>
      searchAdReviewCenterAdsCallable() {
    return stub.searchAdReviewCenterAdsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch allows AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
   *   BatchAllowAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchAllowAdReviewCenterAdsAsync(parent).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   */
  public final OperationFuture<
          BatchAllowAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchAllowAdReviewCenterAdsAsync(@Nullable WebPropertyName parent) {
    BatchAllowAdReviewCenterAdsRequest request =
        BatchAllowAdReviewCenterAdsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return batchAllowAdReviewCenterAdsAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch allows AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   String parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString();
   *   BatchAllowAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchAllowAdReviewCenterAdsAsync(parent).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   */
  public final OperationFuture<
          BatchAllowAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchAllowAdReviewCenterAdsAsync(String parent) {
    BatchAllowAdReviewCenterAdsRequest request =
        BatchAllowAdReviewCenterAdsRequest.newBuilder().setParent(parent).build();
    return batchAllowAdReviewCenterAdsAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch allows AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchAllowAdReviewCenterAdsRequest request =
   *       BatchAllowAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchAllowAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchAllowAdReviewCenterAdsAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<
          BatchAllowAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchAllowAdReviewCenterAdsAsync(BatchAllowAdReviewCenterAdsRequest request) {
    return batchAllowAdReviewCenterAdsOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code batchAllowAdReviewCenterAdsAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AdReviewCenterAdServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Batch allows AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchAllowAdReviewCenterAdsRequest request =
   *       BatchAllowAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   OperationFuture<BatchAllowAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
   *       future =
   *           adReviewCenterAdServiceClient
   *               .batchAllowAdReviewCenterAdsOperationCallable()
   *               .futureCall(request);
   *   // Do something.
   *   BatchAllowAdReviewCenterAdsResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          BatchAllowAdReviewCenterAdsRequest,
          BatchAllowAdReviewCenterAdsResponse,
          BatchAdReviewCenterAdsOperationMetadata>
      batchAllowAdReviewCenterAdsOperationCallable() {
    return stub.batchAllowAdReviewCenterAdsOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code batchAllowAdReviewCenterAdsAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AdReviewCenterAdServiceSettings}.
   *
   * <p>Batch allows AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchAllowAdReviewCenterAdsRequest request =
   *       BatchAllowAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<Operation> future =
   *       adReviewCenterAdServiceClient.batchAllowAdReviewCenterAdsCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchAllowAdReviewCenterAdsRequest, Operation>
      batchAllowAdReviewCenterAdsCallable() {
    return stub.batchAllowAdReviewCenterAdsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
   *   BatchBlockAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchBlockAdReviewCenterAdsAsync(parent).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   */
  public final OperationFuture<
          BatchBlockAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchBlockAdReviewCenterAdsAsync(@Nullable WebPropertyName parent) {
    BatchBlockAdReviewCenterAdsRequest request =
        BatchBlockAdReviewCenterAdsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return batchBlockAdReviewCenterAdsAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   String parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString();
   *   BatchBlockAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchBlockAdReviewCenterAdsAsync(parent).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   */
  public final OperationFuture<
          BatchBlockAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchBlockAdReviewCenterAdsAsync(String parent) {
    BatchBlockAdReviewCenterAdsRequest request =
        BatchBlockAdReviewCenterAdsRequest.newBuilder().setParent(parent).build();
    return batchBlockAdReviewCenterAdsAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchBlockAdReviewCenterAdsRequest request =
   *       BatchBlockAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchBlockAdReviewCenterAdsResponse response =
   *       adReviewCenterAdServiceClient.batchBlockAdReviewCenterAdsAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<
          BatchBlockAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
      batchBlockAdReviewCenterAdsAsync(BatchBlockAdReviewCenterAdsRequest request) {
    return batchBlockAdReviewCenterAdsOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code batchBlockAdReviewCenterAdsAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AdReviewCenterAdServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchBlockAdReviewCenterAdsRequest request =
   *       BatchBlockAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   OperationFuture<BatchBlockAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
   *       future =
   *           adReviewCenterAdServiceClient
   *               .batchBlockAdReviewCenterAdsOperationCallable()
   *               .futureCall(request);
   *   // Do something.
   *   BatchBlockAdReviewCenterAdsResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          BatchBlockAdReviewCenterAdsRequest,
          BatchBlockAdReviewCenterAdsResponse,
          BatchAdReviewCenterAdsOperationMetadata>
      batchBlockAdReviewCenterAdsOperationCallable() {
    return stub.batchBlockAdReviewCenterAdsOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code batchBlockAdReviewCenterAdsAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AdReviewCenterAdServiceSettings}.
   *
   * <p>Batch blocks AdReviewCenterAds. This method supports partial success. Some operations may
   * succeed while others fail. Callers should check the failedRequests field in the response to
   * determine which operations failed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchBlockAdReviewCenterAdsRequest request =
   *       BatchBlockAdReviewCenterAdsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<Operation> future =
   *       adReviewCenterAdServiceClient.batchBlockAdReviewCenterAdsCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchBlockAdReviewCenterAdsRequest, Operation>
      batchBlockAdReviewCenterAdsCallable() {
    return stub.batchBlockAdReviewCenterAdsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches all custom labels for a publisher. Custom labels can help you filter and find creatives
   * with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
   *   FetchAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.fetchAdReviewCenterCustomLabels(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds custom
   *     labels. Format: networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAdReviewCenterCustomLabelsResponse fetchAdReviewCenterCustomLabels(
      @Nullable WebPropertyName parent) {
    FetchAdReviewCenterCustomLabelsRequest request =
        FetchAdReviewCenterCustomLabelsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return fetchAdReviewCenterCustomLabels(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches all custom labels for a publisher. Custom labels can help you filter and find creatives
   * with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   String parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString();
   *   FetchAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.fetchAdReviewCenterCustomLabels(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds custom
   *     labels. Format: networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAdReviewCenterCustomLabelsResponse fetchAdReviewCenterCustomLabels(
      String parent) {
    FetchAdReviewCenterCustomLabelsRequest request =
        FetchAdReviewCenterCustomLabelsRequest.newBuilder().setParent(parent).build();
    return fetchAdReviewCenterCustomLabels(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches all custom labels for a publisher. Custom labels can help you filter and find creatives
   * with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   FetchAdReviewCenterCustomLabelsRequest request =
   *       FetchAdReviewCenterCustomLabelsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .build();
   *   FetchAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.fetchAdReviewCenterCustomLabels(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAdReviewCenterCustomLabelsResponse fetchAdReviewCenterCustomLabels(
      FetchAdReviewCenterCustomLabelsRequest request) {
    return fetchAdReviewCenterCustomLabelsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * fetchAdReviewCenterCustomLabels(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdReviewCenterAdServiceSettings}.
   *
   * <p>Fetches all custom labels for a publisher. Custom labels can help you filter and find
   * creatives with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   FetchAdReviewCenterCustomLabelsRequest request =
   *       FetchAdReviewCenterCustomLabelsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .build();
   *   ApiFuture<FetchAdReviewCenterCustomLabelsResponse> future =
   *       adReviewCenterAdServiceClient
   *           .fetchAdReviewCenterCustomLabelsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   FetchAdReviewCenterCustomLabelsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchAdReviewCenterCustomLabelsRequest, FetchAdReviewCenterCustomLabelsResponse>
      fetchAdReviewCenterCustomLabelsCallable() {
    return stub.fetchAdReviewCenterCustomLabelsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Performs batch apply on custom labels associated with Ad review center ads. Custom labels can
   * help you filter and find creatives with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
   *   BatchApplyAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.batchApplyAdReviewCenterCustomLabels(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApplyAdReviewCenterCustomLabelsResponse batchApplyAdReviewCenterCustomLabels(
      @Nullable WebPropertyName parent) {
    BatchApplyAdReviewCenterCustomLabelsRequest request =
        BatchApplyAdReviewCenterCustomLabelsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return batchApplyAdReviewCenterCustomLabels(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Performs batch apply on custom labels associated with Ad review center ads. Custom labels can
   * help you filter and find creatives with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   String parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString();
   *   BatchApplyAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.batchApplyAdReviewCenterCustomLabels(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of AdReviewCenterAds. Format:
   *     networks/{network_code}/webProperties/{web_property_code}
   *     <p>Since a network can only have a single web property of each
   *     `ExchangeSyndicationProduct`, you can use the `ExchangeSyndicationProduct` as an alias for
   *     the web property code:
   *     <p>`networks/{network_code}/webProperties/display`
   *     <p>`networks/{network_code}/webProperties/videoAndAudio`
   *     <p>`networks/{network_code}/webProperties/mobileApp`
   *     <p>`networks/{network_code}/webProperties/games`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApplyAdReviewCenterCustomLabelsResponse batchApplyAdReviewCenterCustomLabels(
      String parent) {
    BatchApplyAdReviewCenterCustomLabelsRequest request =
        BatchApplyAdReviewCenterCustomLabelsRequest.newBuilder().setParent(parent).build();
    return batchApplyAdReviewCenterCustomLabels(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Performs batch apply on custom labels associated with Ad review center ads. Custom labels can
   * help you filter and find creatives with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchApplyAdReviewCenterCustomLabelsRequest request =
   *       BatchApplyAdReviewCenterCustomLabelsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .setAddLabels(
   *               BatchApplyAdReviewCenterCustomLabelsRequest.BatchLabelAction.newBuilder().build())
   *           .setRemoveLabels(
   *               BatchApplyAdReviewCenterCustomLabelsRequest.BatchLabelAction.newBuilder().build())
   *           .build();
   *   BatchApplyAdReviewCenterCustomLabelsResponse response =
   *       adReviewCenterAdServiceClient.batchApplyAdReviewCenterCustomLabels(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApplyAdReviewCenterCustomLabelsResponse batchApplyAdReviewCenterCustomLabels(
      BatchApplyAdReviewCenterCustomLabelsRequest request) {
    return batchApplyAdReviewCenterCustomLabelsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchApplyAdReviewCenterCustomLabels(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AdReviewCenterAdServiceSettings}.
   *
   * <p>Performs batch apply on custom labels associated with Ad review center ads. Custom labels
   * can help you filter and find creatives with the associated label. For more information, see
   * https://support.google.com/admanager/answer/13812863.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
   *     AdReviewCenterAdServiceClient.create()) {
   *   BatchApplyAdReviewCenterCustomLabelsRequest request =
   *       BatchApplyAdReviewCenterCustomLabelsRequest.newBuilder()
   *           .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
   *           .setAddLabels(
   *               BatchApplyAdReviewCenterCustomLabelsRequest.BatchLabelAction.newBuilder().build())
   *           .setRemoveLabels(
   *               BatchApplyAdReviewCenterCustomLabelsRequest.BatchLabelAction.newBuilder().build())
   *           .build();
   *   ApiFuture<BatchApplyAdReviewCenterCustomLabelsResponse> future =
   *       adReviewCenterAdServiceClient
   *           .batchApplyAdReviewCenterCustomLabelsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   BatchApplyAdReviewCenterCustomLabelsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchApplyAdReviewCenterCustomLabelsRequest, BatchApplyAdReviewCenterCustomLabelsResponse>
      batchApplyAdReviewCenterCustomLabelsCallable() {
    return stub.batchApplyAdReviewCenterCustomLabelsCallable();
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

  public static class SearchAdReviewCenterAdsPagedResponse
      extends AbstractPagedListResponse<
          SearchAdReviewCenterAdsRequest,
          SearchAdReviewCenterAdsResponse,
          AdReviewCenterAd,
          SearchAdReviewCenterAdsPage,
          SearchAdReviewCenterAdsFixedSizeCollection> {

    public static ApiFuture<SearchAdReviewCenterAdsPagedResponse> createAsync(
        PageContext<
                SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsResponse, AdReviewCenterAd>
            context,
        ApiFuture<SearchAdReviewCenterAdsResponse> futureResponse) {
      ApiFuture<SearchAdReviewCenterAdsPage> futurePage =
          SearchAdReviewCenterAdsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchAdReviewCenterAdsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchAdReviewCenterAdsPagedResponse(SearchAdReviewCenterAdsPage page) {
      super(page, SearchAdReviewCenterAdsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchAdReviewCenterAdsPage
      extends AbstractPage<
          SearchAdReviewCenterAdsRequest,
          SearchAdReviewCenterAdsResponse,
          AdReviewCenterAd,
          SearchAdReviewCenterAdsPage> {

    private SearchAdReviewCenterAdsPage(
        @Nullable
            PageContext<
                SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsResponse, AdReviewCenterAd>
            context,
        @Nullable SearchAdReviewCenterAdsResponse response) {
      super(context, response);
    }

    private static SearchAdReviewCenterAdsPage createEmptyPage() {
      return new SearchAdReviewCenterAdsPage(null, null);
    }

    @Override
    protected SearchAdReviewCenterAdsPage createPage(
        @Nullable
            PageContext<
                SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsResponse, AdReviewCenterAd>
            context,
        @Nullable SearchAdReviewCenterAdsResponse response) {
      return new SearchAdReviewCenterAdsPage(context, response);
    }

    @Override
    public ApiFuture<SearchAdReviewCenterAdsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchAdReviewCenterAdsRequest, SearchAdReviewCenterAdsResponse, AdReviewCenterAd>
            context,
        ApiFuture<SearchAdReviewCenterAdsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchAdReviewCenterAdsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchAdReviewCenterAdsRequest,
          SearchAdReviewCenterAdsResponse,
          AdReviewCenterAd,
          SearchAdReviewCenterAdsPage,
          SearchAdReviewCenterAdsFixedSizeCollection> {

    private SearchAdReviewCenterAdsFixedSizeCollection(
        @Nullable List<SearchAdReviewCenterAdsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchAdReviewCenterAdsFixedSizeCollection createEmptyCollection() {
      return new SearchAdReviewCenterAdsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchAdReviewCenterAdsFixedSizeCollection createCollection(
        @Nullable List<SearchAdReviewCenterAdsPage> pages, int collectionSize) {
      return new SearchAdReviewCenterAdsFixedSizeCollection(pages, collectionSize);
    }
  }
}

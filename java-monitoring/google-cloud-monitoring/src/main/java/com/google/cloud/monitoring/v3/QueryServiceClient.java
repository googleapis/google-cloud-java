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

package com.google.cloud.monitoring.v3;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.monitoring.v3.stub.QueryServiceStub;
import com.google.cloud.monitoring.v3.stub.QueryServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.monitoring.v3.QueryTimeSeriesRequest;
import com.google.monitoring.v3.QueryTimeSeriesResponse;
import com.google.monitoring.v3.TimeSeriesData;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: The QueryService API is used to manage time series data in Cloud Monitoring.
 * Time series data is a collection of data points that describes the time-varying values of a
 * metric.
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
 * try (QueryServiceClient queryServiceClient = QueryServiceClient.create()) {
 *   QueryTimeSeriesRequest request =
 *       QueryTimeSeriesRequest.newBuilder()
 *           .setName("name3373707")
 *           .setQuery("query107944136")
 *           .setPageSize(883849137)
 *           .setPageToken("pageToken873572522")
 *           .build();
 *   for (TimeSeriesData element : queryServiceClient.queryTimeSeries(request).iterateAll()) {
 *     // doThingsWith(element);
 *   }
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the QueryServiceClient object to clean up resources such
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
 *      <td><p> QueryTimeSeries</td>
 *      <td><p> Queries time series by using Monitoring Query Language (MQL). We recommend using PromQL instead of MQL. For more information about the status of MQL, see the [MQL deprecation notice](https://cloud.google.com/stackdriver/docs/deprecations/mql).</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> queryTimeSeries(QueryTimeSeriesRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> queryTimeSeriesPagedCallable()
 *           <li><p> queryTimeSeriesCallable()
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
 * <p>This class can be customized by passing in a custom instance of QueryServiceSettings to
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
 * QueryServiceSettings queryServiceSettings =
 *     QueryServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * QueryServiceClient queryServiceClient = QueryServiceClient.create(queryServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * queryServiceClient.close();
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
 * QueryServiceSettings queryServiceSettings =
 *     QueryServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * QueryServiceClient queryServiceClient = QueryServiceClient.create(queryServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * queryServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class QueryServiceClient implements BackgroundResource {
  private final @Nullable QueryServiceSettings settings;
  private final QueryServiceStub stub;

  /** Constructs an instance of QueryServiceClient with default settings. */
  public static final QueryServiceClient create() throws IOException {
    return create(QueryServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of QueryServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final QueryServiceClient create(QueryServiceSettings settings) throws IOException {
    return new QueryServiceClient(settings);
  }

  /**
   * Constructs an instance of QueryServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(QueryServiceSettings).
   */
  public static final QueryServiceClient create(QueryServiceStub stub) {
    return new QueryServiceClient(stub);
  }

  /**
   * Constructs an instance of QueryServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected QueryServiceClient(QueryServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((QueryServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected QueryServiceClient(QueryServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable QueryServiceSettings getSettings() {
    return settings;
  }

  public QueryServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Queries time series by using Monitoring Query Language (MQL). We recommend using PromQL instead
   * of MQL. For more information about the status of MQL, see the [MQL deprecation
   * notice](https://cloud.google.com/stackdriver/docs/deprecations/mql).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (QueryServiceClient queryServiceClient = QueryServiceClient.create()) {
   *   QueryTimeSeriesRequest request =
   *       QueryTimeSeriesRequest.newBuilder()
   *           .setName("name3373707")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (TimeSeriesData element : queryServiceClient.queryTimeSeries(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final QueryTimeSeriesPagedResponse queryTimeSeries(QueryTimeSeriesRequest request) {
    return queryTimeSeriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Queries time series by using Monitoring Query Language (MQL). We recommend using PromQL instead
   * of MQL. For more information about the status of MQL, see the [MQL deprecation
   * notice](https://cloud.google.com/stackdriver/docs/deprecations/mql).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (QueryServiceClient queryServiceClient = QueryServiceClient.create()) {
   *   QueryTimeSeriesRequest request =
   *       QueryTimeSeriesRequest.newBuilder()
   *           .setName("name3373707")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<TimeSeriesData> future =
   *       queryServiceClient.queryTimeSeriesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (TimeSeriesData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<QueryTimeSeriesRequest, QueryTimeSeriesPagedResponse>
      queryTimeSeriesPagedCallable() {
    return stub.queryTimeSeriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code queryTimeSeries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link QueryServiceSettings}.
   *
   * <p>Queries time series by using Monitoring Query Language (MQL). We recommend using PromQL
   * instead of MQL. For more information about the status of MQL, see the [MQL deprecation
   * notice](https://cloud.google.com/stackdriver/docs/deprecations/mql).
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (QueryServiceClient queryServiceClient = QueryServiceClient.create()) {
   *   QueryTimeSeriesRequest request =
   *       QueryTimeSeriesRequest.newBuilder()
   *           .setName("name3373707")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     QueryTimeSeriesResponse response =
   *         queryServiceClient.queryTimeSeriesCallable().call(request);
   *     for (TimeSeriesData element : response.getTimeSeriesDataList()) {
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
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<QueryTimeSeriesRequest, QueryTimeSeriesResponse>
      queryTimeSeriesCallable() {
    return stub.queryTimeSeriesCallable();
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

  public static class QueryTimeSeriesPagedResponse
      extends AbstractPagedListResponse<
          QueryTimeSeriesRequest,
          QueryTimeSeriesResponse,
          TimeSeriesData,
          QueryTimeSeriesPage,
          QueryTimeSeriesFixedSizeCollection> {

    public static ApiFuture<QueryTimeSeriesPagedResponse> createAsync(
        PageContext<QueryTimeSeriesRequest, QueryTimeSeriesResponse, TimeSeriesData> context,
        ApiFuture<QueryTimeSeriesResponse> futureResponse) {
      ApiFuture<QueryTimeSeriesPage> futurePage =
          QueryTimeSeriesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new QueryTimeSeriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private QueryTimeSeriesPagedResponse(QueryTimeSeriesPage page) {
      super(page, QueryTimeSeriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class QueryTimeSeriesPage
      extends AbstractPage<
          QueryTimeSeriesRequest, QueryTimeSeriesResponse, TimeSeriesData, QueryTimeSeriesPage> {

    private QueryTimeSeriesPage(
        @Nullable PageContext<QueryTimeSeriesRequest, QueryTimeSeriesResponse, TimeSeriesData>
            context,
        @Nullable QueryTimeSeriesResponse response) {
      super(context, response);
    }

    private static QueryTimeSeriesPage createEmptyPage() {
      return new QueryTimeSeriesPage(null, null);
    }

    @Override
    protected QueryTimeSeriesPage createPage(
        @Nullable PageContext<QueryTimeSeriesRequest, QueryTimeSeriesResponse, TimeSeriesData>
            context,
        @Nullable QueryTimeSeriesResponse response) {
      return new QueryTimeSeriesPage(context, response);
    }

    @Override
    public ApiFuture<QueryTimeSeriesPage> createPageAsync(
        @Nullable PageContext<QueryTimeSeriesRequest, QueryTimeSeriesResponse, TimeSeriesData>
            context,
        ApiFuture<QueryTimeSeriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class QueryTimeSeriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          QueryTimeSeriesRequest,
          QueryTimeSeriesResponse,
          TimeSeriesData,
          QueryTimeSeriesPage,
          QueryTimeSeriesFixedSizeCollection> {

    private QueryTimeSeriesFixedSizeCollection(
        @Nullable List<QueryTimeSeriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static QueryTimeSeriesFixedSizeCollection createEmptyCollection() {
      return new QueryTimeSeriesFixedSizeCollection(null, 0);
    }

    @Override
    protected QueryTimeSeriesFixedSizeCollection createCollection(
        @Nullable List<QueryTimeSeriesPage> pages, int collectionSize) {
      return new QueryTimeSeriesFixedSizeCollection(pages, collectionSize);
    }
  }
}

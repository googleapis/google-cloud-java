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

import com.google.ads.admanager.v1.stub.AudienceSegmentServiceStub;
import com.google.ads.admanager.v1.stub.AudienceSegmentServiceStubSettings;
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
 * Service Description: Provides methods for handling `AudienceSegment` objects.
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
 * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
 *     AudienceSegmentServiceClient.create()) {
 *   AudienceSegmentName name = AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]");
 *   AudienceSegment response = audienceSegmentServiceClient.getAudienceSegment(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AudienceSegmentServiceClient object to clean up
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
 *      <td><p> GetAudienceSegment</td>
 *      <td><p> Retrieves an `AudienceSegment` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAudienceSegment(GetAudienceSegmentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAudienceSegment(AudienceSegmentName name)
 *           <li><p> getAudienceSegment(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAudienceSegmentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAudienceSegments</td>
 *      <td><p> Lists `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAudienceSegments(ListAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAudienceSegments(NetworkName parent)
 *           <li><p> listAudienceSegments(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAudienceSegmentsPagedCallable()
 *           <li><p> listAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAudienceSegment</td>
 *      <td><p> Creates an `AudienceSegment` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAudienceSegment(CreateAudienceSegmentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createAudienceSegment(NetworkName parent, AudienceSegment audienceSegment)
 *           <li><p> createAudienceSegment(String parent, AudienceSegment audienceSegment)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAudienceSegmentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchCreateAudienceSegments</td>
 *      <td><p> Creates `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchCreateAudienceSegments(NetworkName parent, List&lt;CreateAudienceSegmentRequest&gt; requests)
 *           <li><p> batchCreateAudienceSegments(String parent, List&lt;CreateAudienceSegmentRequest&gt; requests)
 *           <li><p> batchCreateAudienceSegments(BatchCreateAudienceSegmentsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchCreateAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAudienceSegment</td>
 *      <td><p> Updates an `AudienceSegment` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAudienceSegment(UpdateAudienceSegmentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateAudienceSegment(AudienceSegment audienceSegment, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAudienceSegmentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchUpdateAudienceSegments</td>
 *      <td><p> Batch updates `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchUpdateAudienceSegments(NetworkName parent, List&lt;UpdateAudienceSegmentRequest&gt; requests)
 *           <li><p> batchUpdateAudienceSegments(String parent, List&lt;UpdateAudienceSegmentRequest&gt; requests)
 *           <li><p> batchUpdateAudienceSegments(BatchUpdateAudienceSegmentsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchUpdateAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchActivateAudienceSegments</td>
 *      <td><p> Activates `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchActivateAudienceSegments(BatchActivateAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchActivateAudienceSegments(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchActivateAudienceSegments(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchActivateAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchDeactivateAudienceSegments</td>
 *      <td><p> Deactivates `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchDeactivateAudienceSegments(BatchDeactivateAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchDeactivateAudienceSegments(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchDeactivateAudienceSegments(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchDeactivateAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchApproveAudienceSegments</td>
 *      <td><p> Approves `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchApproveAudienceSegments(BatchApproveAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchApproveAudienceSegments(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchApproveAudienceSegments(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchApproveAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchRejectAudienceSegments</td>
 *      <td><p> Rejects `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchRejectAudienceSegments(BatchRejectAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchRejectAudienceSegments(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchRejectAudienceSegments(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchRejectAudienceSegmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchPopulateAudienceSegments</td>
 *      <td><p> Populates `AudienceSegment` objects.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchPopulateAudienceSegments(BatchPopulateAudienceSegmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> batchPopulateAudienceSegments(NetworkName parent, List&lt;String&gt; names)
 *           <li><p> batchPopulateAudienceSegments(String parent, List&lt;String&gt; names)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchPopulateAudienceSegmentsCallable()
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
 * <p>This class can be customized by passing in a custom instance of AudienceSegmentServiceSettings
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
 * AudienceSegmentServiceSettings audienceSegmentServiceSettings =
 *     AudienceSegmentServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AudienceSegmentServiceClient audienceSegmentServiceClient =
 *     AudienceSegmentServiceClient.create(audienceSegmentServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * audienceSegmentServiceClient.close();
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
 * AudienceSegmentServiceSettings audienceSegmentServiceSettings =
 *     AudienceSegmentServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AudienceSegmentServiceClient audienceSegmentServiceClient =
 *     AudienceSegmentServiceClient.create(audienceSegmentServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * audienceSegmentServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AudienceSegmentServiceClient implements BackgroundResource {
  private final @Nullable AudienceSegmentServiceSettings settings;
  private final AudienceSegmentServiceStub stub;

  /** Constructs an instance of AudienceSegmentServiceClient with default settings. */
  public static final AudienceSegmentServiceClient create() throws IOException {
    return create(AudienceSegmentServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AudienceSegmentServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AudienceSegmentServiceClient create(AudienceSegmentServiceSettings settings)
      throws IOException {
    return new AudienceSegmentServiceClient(settings);
  }

  /**
   * Constructs an instance of AudienceSegmentServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(AudienceSegmentServiceSettings).
   */
  public static final AudienceSegmentServiceClient create(AudienceSegmentServiceStub stub) {
    return new AudienceSegmentServiceClient(stub);
  }

  /**
   * Constructs an instance of AudienceSegmentServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected AudienceSegmentServiceClient(AudienceSegmentServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((AudienceSegmentServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected AudienceSegmentServiceClient(AudienceSegmentServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable AudienceSegmentServiceSettings getSettings() {
    return settings;
  }

  public AudienceSegmentServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   AudienceSegmentName name = AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]");
   *   AudienceSegment response = audienceSegmentServiceClient.getAudienceSegment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AudienceSegment. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment getAudienceSegment(@Nullable AudienceSegmentName name) {
    GetAudienceSegmentRequest request =
        GetAudienceSegmentRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getAudienceSegment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String name = AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]").toString();
   *   AudienceSegment response = audienceSegmentServiceClient.getAudienceSegment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the AudienceSegment. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment getAudienceSegment(String name) {
    GetAudienceSegmentRequest request =
        GetAudienceSegmentRequest.newBuilder().setName(name).build();
    return getAudienceSegment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   GetAudienceSegmentRequest request =
   *       GetAudienceSegmentRequest.newBuilder()
   *           .setName(AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]").toString())
   *           .build();
   *   AudienceSegment response = audienceSegmentServiceClient.getAudienceSegment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment getAudienceSegment(GetAudienceSegmentRequest request) {
    return getAudienceSegmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAudienceSegment(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Retrieves an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   GetAudienceSegmentRequest request =
   *       GetAudienceSegmentRequest.newBuilder()
   *           .setName(AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]").toString())
   *           .build();
   *   ApiFuture<AudienceSegment> future =
   *       audienceSegmentServiceClient.getAudienceSegmentCallable().futureCall(request);
   *   // Do something.
   *   AudienceSegment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAudienceSegmentRequest, AudienceSegment>
      getAudienceSegmentCallable() {
    return stub.getAudienceSegmentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   for (AudienceSegment element :
   *       audienceSegmentServiceClient.listAudienceSegments(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent publisher network associated with these audience segments.
   *     Format: `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAudienceSegmentsPagedResponse listAudienceSegments(
      @Nullable NetworkName parent) {
    ListAudienceSegmentsRequest request =
        ListAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   for (AudienceSegment element :
   *       audienceSegmentServiceClient.listAudienceSegments(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent publisher network associated with these audience segments.
   *     Format: `networks/{network_code}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAudienceSegmentsPagedResponse listAudienceSegments(String parent) {
    ListAudienceSegmentsRequest request =
        ListAudienceSegmentsRequest.newBuilder().setParent(parent).build();
    return listAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   ListAudienceSegmentsRequest request =
   *       ListAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   for (AudienceSegment element :
   *       audienceSegmentServiceClient.listAudienceSegments(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAudienceSegmentsPagedResponse listAudienceSegments(
      ListAudienceSegmentsRequest request) {
    return listAudienceSegmentsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   ListAudienceSegmentsRequest request =
   *       ListAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<AudienceSegment> future =
   *       audienceSegmentServiceClient.listAudienceSegmentsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AudienceSegment element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAudienceSegmentsRequest, ListAudienceSegmentsPagedResponse>
      listAudienceSegmentsPagedCallable() {
    return stub.listAudienceSegmentsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Lists `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   ListAudienceSegmentsRequest request =
   *       ListAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListAudienceSegmentsResponse response =
   *         audienceSegmentServiceClient.listAudienceSegmentsCallable().call(request);
   *     for (AudienceSegment element : response.getAudienceSegmentsList()) {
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
  public final UnaryCallable<ListAudienceSegmentsRequest, ListAudienceSegmentsResponse>
      listAudienceSegmentsCallable() {
    return stub.listAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   AudienceSegment audienceSegment = AudienceSegment.newBuilder().build();
   *   AudienceSegment response =
   *       audienceSegmentServiceClient.createAudienceSegment(parent, audienceSegment);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `AudienceSegment` will be created.
   *     Format: `networks/{network_code}`
   * @param audienceSegment Required. The `AudienceSegment` to create. Only first-party segments can
   *     be created.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment createAudienceSegment(
      @Nullable NetworkName parent, AudienceSegment audienceSegment) {
    CreateAudienceSegmentRequest request =
        CreateAudienceSegmentRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAudienceSegment(audienceSegment)
            .build();
    return createAudienceSegment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   AudienceSegment audienceSegment = AudienceSegment.newBuilder().build();
   *   AudienceSegment response =
   *       audienceSegmentServiceClient.createAudienceSegment(parent, audienceSegment);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this `AudienceSegment` will be created.
   *     Format: `networks/{network_code}`
   * @param audienceSegment Required. The `AudienceSegment` to create. Only first-party segments can
   *     be created.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment createAudienceSegment(
      String parent, AudienceSegment audienceSegment) {
    CreateAudienceSegmentRequest request =
        CreateAudienceSegmentRequest.newBuilder()
            .setParent(parent)
            .setAudienceSegment(audienceSegment)
            .build();
    return createAudienceSegment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   CreateAudienceSegmentRequest request =
   *       CreateAudienceSegmentRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setAudienceSegment(AudienceSegment.newBuilder().build())
   *           .build();
   *   AudienceSegment response = audienceSegmentServiceClient.createAudienceSegment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment createAudienceSegment(CreateAudienceSegmentRequest request) {
    return createAudienceSegmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createAudienceSegment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Creates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   CreateAudienceSegmentRequest request =
   *       CreateAudienceSegmentRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .setAudienceSegment(AudienceSegment.newBuilder().build())
   *           .build();
   *   ApiFuture<AudienceSegment> future =
   *       audienceSegmentServiceClient.createAudienceSegmentCallable().futureCall(request);
   *   // Do something.
   *   AudienceSegment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAudienceSegmentRequest, AudienceSegment>
      createAudienceSegmentCallable() {
    return stub.createAudienceSegmentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<CreateAudienceSegmentRequest> requests = new ArrayList<>();
   *   BatchCreateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchCreateAudienceSegments(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AudienceSegments` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateAudienceSegmentRequest must match
   *     this field.
   * @param requests Required. The `AudienceSegment` objects to create. A maximum of 100 objects can
   *     be created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAudienceSegmentsResponse batchCreateAudienceSegments(
      @Nullable NetworkName parent, List<CreateAudienceSegmentRequest> requests) {
    BatchCreateAudienceSegmentsRequest request =
        BatchCreateAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchCreateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<CreateAudienceSegmentRequest> requests = new ArrayList<>();
   *   BatchCreateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchCreateAudienceSegments(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AudienceSegments` will be created. Format:
   *     `networks/{network_code}` The parent field in the CreateAudienceSegmentRequest must match
   *     this field.
   * @param requests Required. The `AudienceSegment` objects to create. A maximum of 100 objects can
   *     be created in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAudienceSegmentsResponse batchCreateAudienceSegments(
      String parent, List<CreateAudienceSegmentRequest> requests) {
    BatchCreateAudienceSegmentsRequest request =
        BatchCreateAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchCreateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchCreateAudienceSegmentsRequest request =
   *       BatchCreateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateAudienceSegmentRequest>())
   *           .build();
   *   BatchCreateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchCreateAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchCreateAudienceSegmentsResponse batchCreateAudienceSegments(
      BatchCreateAudienceSegmentsRequest request) {
    return batchCreateAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchCreateAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Creates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchCreateAudienceSegmentsRequest request =
   *       BatchCreateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<CreateAudienceSegmentRequest>())
   *           .build();
   *   ApiFuture<BatchCreateAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchCreateAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchCreateAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchCreateAudienceSegmentsRequest, BatchCreateAudienceSegmentsResponse>
      batchCreateAudienceSegmentsCallable() {
    return stub.batchCreateAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   AudienceSegment audienceSegment = AudienceSegment.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AudienceSegment response =
   *       audienceSegmentServiceClient.updateAudienceSegment(audienceSegment, updateMask);
   * }
   * }</pre>
   *
   * @param audienceSegment Required. The `AudienceSegment` to update.
   * @param updateMask Optional. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment updateAudienceSegment(
      AudienceSegment audienceSegment, FieldMask updateMask) {
    UpdateAudienceSegmentRequest request =
        UpdateAudienceSegmentRequest.newBuilder()
            .setAudienceSegment(audienceSegment)
            .setUpdateMask(updateMask)
            .build();
    return updateAudienceSegment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   UpdateAudienceSegmentRequest request =
   *       UpdateAudienceSegmentRequest.newBuilder()
   *           .setAudienceSegment(AudienceSegment.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   AudienceSegment response = audienceSegmentServiceClient.updateAudienceSegment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AudienceSegment updateAudienceSegment(UpdateAudienceSegmentRequest request) {
    return updateAudienceSegmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateAudienceSegment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Updates an `AudienceSegment` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   UpdateAudienceSegmentRequest request =
   *       UpdateAudienceSegmentRequest.newBuilder()
   *           .setAudienceSegment(AudienceSegment.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<AudienceSegment> future =
   *       audienceSegmentServiceClient.updateAudienceSegmentCallable().futureCall(request);
   *   // Do something.
   *   AudienceSegment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAudienceSegmentRequest, AudienceSegment>
      updateAudienceSegmentCallable() {
    return stub.updateAudienceSegmentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<UpdateAudienceSegmentRequest> requests = new ArrayList<>();
   *   BatchUpdateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchUpdateAudienceSegments(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AudienceSegments` will be updated. Format:
   *     `networks/{network_code}` The parent field in the
   *     UpdateAudienceSegmentRequest.audienceSegment must match this field.
   * @param requests Required. The `AudienceSegment` objects to update. A maximum of 100 objects can
   *     be updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAudienceSegmentsResponse batchUpdateAudienceSegments(
      @Nullable NetworkName parent, List<UpdateAudienceSegmentRequest> requests) {
    BatchUpdateAudienceSegmentsRequest request =
        BatchUpdateAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllRequests(requests)
            .build();
    return batchUpdateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<UpdateAudienceSegmentRequest> requests = new ArrayList<>();
   *   BatchUpdateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchUpdateAudienceSegments(parent, requests);
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where `AudienceSegments` will be updated. Format:
   *     `networks/{network_code}` The parent field in the
   *     UpdateAudienceSegmentRequest.audienceSegment must match this field.
   * @param requests Required. The `AudienceSegment` objects to update. A maximum of 100 objects can
   *     be updated in a batch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAudienceSegmentsResponse batchUpdateAudienceSegments(
      String parent, List<UpdateAudienceSegmentRequest> requests) {
    BatchUpdateAudienceSegmentsRequest request =
        BatchUpdateAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllRequests(requests)
            .build();
    return batchUpdateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch updates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchUpdateAudienceSegmentsRequest request =
   *       BatchUpdateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateAudienceSegmentRequest>())
   *           .build();
   *   BatchUpdateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchUpdateAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchUpdateAudienceSegmentsResponse batchUpdateAudienceSegments(
      BatchUpdateAudienceSegmentsRequest request) {
    return batchUpdateAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchUpdateAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Batch updates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchUpdateAudienceSegmentsRequest request =
   *       BatchUpdateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllRequests(new ArrayList<UpdateAudienceSegmentRequest>())
   *           .build();
   *   ApiFuture<BatchUpdateAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchUpdateAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchUpdateAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchUpdateAudienceSegmentsRequest, BatchUpdateAudienceSegmentsResponse>
      batchUpdateAudienceSegmentsCallable() {
    return stub.batchUpdateAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchActivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchActivateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivateAudienceSegmentsResponse batchActivateAudienceSegments(
      @Nullable NetworkName parent, List<String> names) {
    BatchActivateAudienceSegmentsRequest request =
        BatchActivateAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchActivateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchActivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchActivateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivateAudienceSegmentsResponse batchActivateAudienceSegments(
      String parent, List<String> names) {
    BatchActivateAudienceSegmentsRequest request =
        BatchActivateAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchActivateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchActivateAudienceSegmentsRequest request =
   *       BatchActivateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchActivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchActivateAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchActivateAudienceSegmentsResponse batchActivateAudienceSegments(
      BatchActivateAudienceSegmentsRequest request) {
    return batchActivateAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchActivateAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Activates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchActivateAudienceSegmentsRequest request =
   *       BatchActivateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchActivateAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchActivateAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchActivateAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchActivateAudienceSegmentsRequest, BatchActivateAudienceSegmentsResponse>
      batchActivateAudienceSegmentsCallable() {
    return stub.batchActivateAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchDeactivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchDeactivateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivateAudienceSegmentsResponse batchDeactivateAudienceSegments(
      @Nullable NetworkName parent, List<String> names) {
    BatchDeactivateAudienceSegmentsRequest request =
        BatchDeactivateAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchDeactivateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchDeactivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchDeactivateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivateAudienceSegmentsResponse batchDeactivateAudienceSegments(
      String parent, List<String> names) {
    BatchDeactivateAudienceSegmentsRequest request =
        BatchDeactivateAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchDeactivateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deactivates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchDeactivateAudienceSegmentsRequest request =
   *       BatchDeactivateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchDeactivateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchDeactivateAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchDeactivateAudienceSegmentsResponse batchDeactivateAudienceSegments(
      BatchDeactivateAudienceSegmentsRequest request) {
    return batchDeactivateAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchDeactivateAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Deactivates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchDeactivateAudienceSegmentsRequest request =
   *       BatchDeactivateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchDeactivateAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient
   *           .batchDeactivateAudienceSegmentsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   BatchDeactivateAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchDeactivateAudienceSegmentsRequest, BatchDeactivateAudienceSegmentsResponse>
      batchDeactivateAudienceSegmentsCallable() {
    return stub.batchDeactivateAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Approves `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchApproveAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchApproveAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApproveAudienceSegmentsResponse batchApproveAudienceSegments(
      @Nullable NetworkName parent, List<String> names) {
    BatchApproveAudienceSegmentsRequest request =
        BatchApproveAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchApproveAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Approves `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchApproveAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchApproveAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApproveAudienceSegmentsResponse batchApproveAudienceSegments(
      String parent, List<String> names) {
    BatchApproveAudienceSegmentsRequest request =
        BatchApproveAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchApproveAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Approves `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchApproveAudienceSegmentsRequest request =
   *       BatchApproveAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchApproveAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchApproveAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchApproveAudienceSegmentsResponse batchApproveAudienceSegments(
      BatchApproveAudienceSegmentsRequest request) {
    return batchApproveAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchApproveAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Approves `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchApproveAudienceSegmentsRequest request =
   *       BatchApproveAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchApproveAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchApproveAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchApproveAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchApproveAudienceSegmentsRequest, BatchApproveAudienceSegmentsResponse>
      batchApproveAudienceSegmentsCallable() {
    return stub.batchApproveAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rejects `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchRejectAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchRejectAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchRejectAudienceSegmentsResponse batchRejectAudienceSegments(
      @Nullable NetworkName parent, List<String> names) {
    BatchRejectAudienceSegmentsRequest request =
        BatchRejectAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchRejectAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rejects `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchRejectAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchRejectAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchRejectAudienceSegmentsResponse batchRejectAudienceSegments(
      String parent, List<String> names) {
    BatchRejectAudienceSegmentsRequest request =
        BatchRejectAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchRejectAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rejects `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchRejectAudienceSegmentsRequest request =
   *       BatchRejectAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchRejectAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchRejectAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchRejectAudienceSegmentsResponse batchRejectAudienceSegments(
      BatchRejectAudienceSegmentsRequest request) {
    return batchRejectAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchRejectAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Rejects `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchRejectAudienceSegmentsRequest request =
   *       BatchRejectAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchRejectAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchRejectAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchRejectAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchRejectAudienceSegmentsRequest, BatchRejectAudienceSegmentsResponse>
      batchRejectAudienceSegmentsCallable() {
    return stub.batchRejectAudienceSegmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Populates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
   *   List<String> names = new ArrayList<>();
   *   BatchPopulateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchPopulateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPopulateAudienceSegmentsResponse batchPopulateAudienceSegments(
      @Nullable NetworkName parent, List<String> names) {
    BatchPopulateAudienceSegmentsRequest request =
        BatchPopulateAudienceSegmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .addAllNames(names)
            .build();
    return batchPopulateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Populates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   String parent = NetworkName.of("[NETWORK_CODE]").toString();
   *   List<String> names = new ArrayList<>();
   *   BatchPopulateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchPopulateAudienceSegments(parent, names);
   * }
   * }</pre>
   *
   * @param parent Required. Format: `networks/{network_code}`
   * @param names Required. Resource names for the AudienceSegments. Format:
   *     `networks/{network_code}/audienceSegments/{audience_segment_id}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPopulateAudienceSegmentsResponse batchPopulateAudienceSegments(
      String parent, List<String> names) {
    BatchPopulateAudienceSegmentsRequest request =
        BatchPopulateAudienceSegmentsRequest.newBuilder()
            .setParent(parent)
            .addAllNames(names)
            .build();
    return batchPopulateAudienceSegments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Populates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchPopulateAudienceSegmentsRequest request =
   *       BatchPopulateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchPopulateAudienceSegmentsResponse response =
   *       audienceSegmentServiceClient.batchPopulateAudienceSegments(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchPopulateAudienceSegmentsResponse batchPopulateAudienceSegments(
      BatchPopulateAudienceSegmentsRequest request) {
    return batchPopulateAudienceSegmentsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchPopulateAudienceSegments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AudienceSegmentServiceSettings}.
   *
   * <p>Populates `AudienceSegment` objects.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
   *     AudienceSegmentServiceClient.create()) {
   *   BatchPopulateAudienceSegmentsRequest request =
   *       BatchPopulateAudienceSegmentsRequest.newBuilder()
   *           .setParent(NetworkName.of("[NETWORK_CODE]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchPopulateAudienceSegmentsResponse> future =
   *       audienceSegmentServiceClient.batchPopulateAudienceSegmentsCallable().futureCall(request);
   *   // Do something.
   *   BatchPopulateAudienceSegmentsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchPopulateAudienceSegmentsRequest, BatchPopulateAudienceSegmentsResponse>
      batchPopulateAudienceSegmentsCallable() {
    return stub.batchPopulateAudienceSegmentsCallable();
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

  public static class ListAudienceSegmentsPagedResponse
      extends AbstractPagedListResponse<
          ListAudienceSegmentsRequest,
          ListAudienceSegmentsResponse,
          AudienceSegment,
          ListAudienceSegmentsPage,
          ListAudienceSegmentsFixedSizeCollection> {

    public static ApiFuture<ListAudienceSegmentsPagedResponse> createAsync(
        PageContext<ListAudienceSegmentsRequest, ListAudienceSegmentsResponse, AudienceSegment>
            context,
        ApiFuture<ListAudienceSegmentsResponse> futureResponse) {
      ApiFuture<ListAudienceSegmentsPage> futurePage =
          ListAudienceSegmentsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAudienceSegmentsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAudienceSegmentsPagedResponse(ListAudienceSegmentsPage page) {
      super(page, ListAudienceSegmentsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAudienceSegmentsPage
      extends AbstractPage<
          ListAudienceSegmentsRequest,
          ListAudienceSegmentsResponse,
          AudienceSegment,
          ListAudienceSegmentsPage> {

    private ListAudienceSegmentsPage(
        @Nullable
            PageContext<ListAudienceSegmentsRequest, ListAudienceSegmentsResponse, AudienceSegment>
            context,
        @Nullable ListAudienceSegmentsResponse response) {
      super(context, response);
    }

    private static ListAudienceSegmentsPage createEmptyPage() {
      return new ListAudienceSegmentsPage(null, null);
    }

    @Override
    protected ListAudienceSegmentsPage createPage(
        @Nullable
            PageContext<ListAudienceSegmentsRequest, ListAudienceSegmentsResponse, AudienceSegment>
            context,
        @Nullable ListAudienceSegmentsResponse response) {
      return new ListAudienceSegmentsPage(context, response);
    }

    @Override
    public ApiFuture<ListAudienceSegmentsPage> createPageAsync(
        @Nullable
            PageContext<ListAudienceSegmentsRequest, ListAudienceSegmentsResponse, AudienceSegment>
            context,
        ApiFuture<ListAudienceSegmentsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAudienceSegmentsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAudienceSegmentsRequest,
          ListAudienceSegmentsResponse,
          AudienceSegment,
          ListAudienceSegmentsPage,
          ListAudienceSegmentsFixedSizeCollection> {

    private ListAudienceSegmentsFixedSizeCollection(
        @Nullable List<ListAudienceSegmentsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAudienceSegmentsFixedSizeCollection createEmptyCollection() {
      return new ListAudienceSegmentsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAudienceSegmentsFixedSizeCollection createCollection(
        @Nullable List<ListAudienceSegmentsPage> pages, int collectionSize) {
      return new ListAudienceSegmentsFixedSizeCollection(pages, collectionSize);
    }
  }
}

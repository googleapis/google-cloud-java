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

package com.google.cloud.assuredworkloads.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.httpjson.longrunning.OperationsClient;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.assuredworkloads.v1.stub.AssuredWorkloadsServiceStub;
import com.google.cloud.assuredworkloads.v1.stub.AssuredWorkloadsServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Service to manage AssuredWorkloads.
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
 * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
 *     AssuredWorkloadsServiceClient.create()) {
 *   Workload workload = Workload.newBuilder().build();
 *   FieldMask updateMask = FieldMask.newBuilder().build();
 *   Workload response = assuredWorkloadsServiceClient.updateWorkload(workload, updateMask);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AssuredWorkloadsServiceClient object to clean up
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
 *      <td><p> CreateWorkload</td>
 *      <td><p> Creates Assured Workload.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createWorkloadAsync(CreateWorkloadRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createWorkloadAsync(LocationName parent, Workload workload)
 *           <li><p> createWorkloadAsync(String parent, Workload workload)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createWorkloadOperationCallable()
 *           <li><p> createWorkloadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateWorkload</td>
 *      <td><p> Updates an existing workload. Currently allows updating of workload display_name and labels. For force updates don't set etag field in the Workload. Only one update operation per workload can be in progress.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateWorkload(UpdateWorkloadRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateWorkload(Workload workload, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateWorkloadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> RestrictAllowedResources</td>
 *      <td><p> Restrict the list of resources allowed in the Workload environment. The current list of allowed products can be found at https://cloud.google.com/assured-workloads/docs/supported-products In addition to assuredworkloads.workload.update permission, the user should also have orgpolicy.policy.set permission on the folder resource to use this functionality.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> restrictAllowedResources(RestrictAllowedResourcesRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> restrictAllowedResourcesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteWorkload</td>
 *      <td><p> Deletes the workload. Make sure that workload's direct children are already in a deleted state, otherwise the request will fail with a FAILED_PRECONDITION error.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteWorkload(DeleteWorkloadRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteWorkload(WorkloadName name)
 *           <li><p> deleteWorkload(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteWorkloadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetWorkload</td>
 *      <td><p> Gets Assured Workload associated with a CRM Node</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getWorkload(GetWorkloadRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getWorkload(WorkloadName name)
 *           <li><p> getWorkload(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getWorkloadCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListWorkloads</td>
 *      <td><p> Lists Assured Workloads under a CRM Node.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listWorkloads(ListWorkloadsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listWorkloads(LocationName parent)
 *           <li><p> listWorkloads(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listWorkloadsPagedCallable()
 *           <li><p> listWorkloadsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListViolations</td>
 *      <td><p> Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read across multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen or dash character) as a wildcard character instead of workload-id in the parent. Format `organizations/{org_id}/locations/{location}/workloads/-`</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listViolations(ListViolationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listViolations(WorkloadName parent)
 *           <li><p> listViolations(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listViolationsPagedCallable()
 *           <li><p> listViolationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetViolation</td>
 *      <td><p> Retrieves Assured Workload Violation based on ID.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getViolation(GetViolationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getViolation(ViolationName name)
 *           <li><p> getViolation(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getViolationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AcknowledgeViolation</td>
 *      <td><p> Acknowledges an existing violation. By acknowledging a violation, users acknowledge the existence of a compliance violation in their workload and decide to ignore it due to a valid business justification. Acknowledgement is a permanent operation and it cannot be reverted.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> acknowledgeViolation(AcknowledgeViolationRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> acknowledgeViolationCallable()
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
 * AssuredWorkloadsServiceSettings to create(). For example:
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
 * AssuredWorkloadsServiceSettings assuredWorkloadsServiceSettings =
 *     AssuredWorkloadsServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
 *     AssuredWorkloadsServiceClient.create(assuredWorkloadsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assuredWorkloadsServiceClient.close();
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
 * AssuredWorkloadsServiceSettings assuredWorkloadsServiceSettings =
 *     AssuredWorkloadsServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
 *     AssuredWorkloadsServiceClient.create(assuredWorkloadsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assuredWorkloadsServiceClient.close();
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
 * AssuredWorkloadsServiceSettings assuredWorkloadsServiceSettings =
 *     AssuredWorkloadsServiceSettings.newHttpJsonBuilder().build();
 * AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
 *     AssuredWorkloadsServiceClient.create(assuredWorkloadsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assuredWorkloadsServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AssuredWorkloadsServiceClient implements BackgroundResource {
  private final @Nullable AssuredWorkloadsServiceSettings settings;
  private final AssuredWorkloadsServiceStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of AssuredWorkloadsServiceClient with default settings. */
  public static final AssuredWorkloadsServiceClient create() throws IOException {
    return create(AssuredWorkloadsServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AssuredWorkloadsServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AssuredWorkloadsServiceClient create(AssuredWorkloadsServiceSettings settings)
      throws IOException {
    return new AssuredWorkloadsServiceClient(settings);
  }

  /**
   * Constructs an instance of AssuredWorkloadsServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(AssuredWorkloadsServiceSettings).
   */
  public static final AssuredWorkloadsServiceClient create(AssuredWorkloadsServiceStub stub) {
    return new AssuredWorkloadsServiceClient(stub);
  }

  /**
   * Constructs an instance of AssuredWorkloadsServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected AssuredWorkloadsServiceClient(AssuredWorkloadsServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((AssuredWorkloadsServiceStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected AssuredWorkloadsServiceClient(AssuredWorkloadsServiceStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable AssuredWorkloadsServiceSettings getSettings() {
    return settings;
  }

  public AssuredWorkloadsServiceStub getStub() {
    return stub;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  public final com.google.longrunning.OperationsClient getOperationsClient() {
    return operationsClient;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  @BetaApi
  public final OperationsClient getHttpJsonOperationsClient() {
    return httpJsonOperationsClient;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates Assured Workload.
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
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   LocationName parent = LocationName.of("[ORGANIZATION]", "[LOCATION]");
   *   Workload workload = Workload.newBuilder().build();
   *   Workload response = assuredWorkloadsServiceClient.createWorkloadAsync(parent, workload).get();
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the new Workload's parent. Must be of the form
   *     `organizations/{org_id}/locations/{location_id}`.
   * @param workload Required. Assured Workload to create
   */
  public final OperationFuture<Workload, CreateWorkloadOperationMetadata> createWorkloadAsync(
      @Nullable LocationName parent, Workload workload) {
    CreateWorkloadRequest request =
        CreateWorkloadRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setWorkload(workload)
            .build();
    return createWorkloadAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates Assured Workload.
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
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String parent = LocationName.of("[ORGANIZATION]", "[LOCATION]").toString();
   *   Workload workload = Workload.newBuilder().build();
   *   Workload response = assuredWorkloadsServiceClient.createWorkloadAsync(parent, workload).get();
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the new Workload's parent. Must be of the form
   *     `organizations/{org_id}/locations/{location_id}`.
   * @param workload Required. Assured Workload to create
   */
  public final OperationFuture<Workload, CreateWorkloadOperationMetadata> createWorkloadAsync(
      String parent, Workload workload) {
    CreateWorkloadRequest request =
        CreateWorkloadRequest.newBuilder().setParent(parent).setWorkload(workload).build();
    return createWorkloadAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates Assured Workload.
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
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   CreateWorkloadRequest request =
   *       CreateWorkloadRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setWorkload(Workload.newBuilder().build())
   *           .setExternalId("externalId-1699764666")
   *           .build();
   *   Workload response = assuredWorkloadsServiceClient.createWorkloadAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Workload, CreateWorkloadOperationMetadata> createWorkloadAsync(
      CreateWorkloadRequest request) {
    return createWorkloadOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createWorkloadAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssuredWorkloadsServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates Assured Workload.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   CreateWorkloadRequest request =
   *       CreateWorkloadRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setWorkload(Workload.newBuilder().build())
   *           .setExternalId("externalId-1699764666")
   *           .build();
   *   OperationFuture<Workload, CreateWorkloadOperationMetadata> future =
   *       assuredWorkloadsServiceClient.createWorkloadOperationCallable().futureCall(request);
   *   // Do something.
   *   Workload response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateWorkloadRequest, Workload, CreateWorkloadOperationMetadata>
      createWorkloadOperationCallable() {
    return stub.createWorkloadOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createWorkloadAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssuredWorkloadsServiceSettings}.
   *
   * <p>Creates Assured Workload.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   CreateWorkloadRequest request =
   *       CreateWorkloadRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setWorkload(Workload.newBuilder().build())
   *           .setExternalId("externalId-1699764666")
   *           .build();
   *   ApiFuture<Operation> future =
   *       assuredWorkloadsServiceClient.createWorkloadCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateWorkloadRequest, Operation> createWorkloadCallable() {
    return stub.createWorkloadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an existing workload. Currently allows updating of workload display_name and labels.
   * For force updates don't set etag field in the Workload. Only one update operation per workload
   * can be in progress.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   Workload workload = Workload.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Workload response = assuredWorkloadsServiceClient.updateWorkload(workload, updateMask);
   * }
   * }</pre>
   *
   * @param workload Required. The workload to update. The workload's `name` field is used to
   *     identify the workload to be updated. Format:
   *     organizations/{org_id}/locations/{location_id}/workloads/{workload_id}
   * @param updateMask Required. The list of fields to be updated.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Workload updateWorkload(Workload workload, FieldMask updateMask) {
    UpdateWorkloadRequest request =
        UpdateWorkloadRequest.newBuilder().setWorkload(workload).setUpdateMask(updateMask).build();
    return updateWorkload(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an existing workload. Currently allows updating of workload display_name and labels.
   * For force updates don't set etag field in the Workload. Only one update operation per workload
   * can be in progress.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   UpdateWorkloadRequest request =
   *       UpdateWorkloadRequest.newBuilder()
   *           .setWorkload(Workload.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Workload response = assuredWorkloadsServiceClient.updateWorkload(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Workload updateWorkload(UpdateWorkloadRequest request) {
    return updateWorkloadCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateWorkload(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Updates an existing workload. Currently allows updating of workload display_name and labels.
   * For force updates don't set etag field in the Workload. Only one update operation per workload
   * can be in progress.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   UpdateWorkloadRequest request =
   *       UpdateWorkloadRequest.newBuilder()
   *           .setWorkload(Workload.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Workload> future =
   *       assuredWorkloadsServiceClient.updateWorkloadCallable().futureCall(request);
   *   // Do something.
   *   Workload response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateWorkloadRequest, Workload> updateWorkloadCallable() {
    return stub.updateWorkloadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restrict the list of resources allowed in the Workload environment. The current list of allowed
   * products can be found at https://cloud.google.com/assured-workloads/docs/supported-products In
   * addition to assuredworkloads.workload.update permission, the user should also have
   * orgpolicy.policy.set permission on the folder resource to use this functionality.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   RestrictAllowedResourcesRequest request =
   *       RestrictAllowedResourcesRequest.newBuilder().setName("name3373707").build();
   *   RestrictAllowedResourcesResponse response =
   *       assuredWorkloadsServiceClient.restrictAllowedResources(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestrictAllowedResourcesResponse restrictAllowedResources(
      RestrictAllowedResourcesRequest request) {
    return restrictAllowedResourcesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * restrictAllowedResources(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Restrict the list of resources allowed in the Workload environment. The current list of
   * allowed products can be found at
   * https://cloud.google.com/assured-workloads/docs/supported-products In addition to
   * assuredworkloads.workload.update permission, the user should also have orgpolicy.policy.set
   * permission on the folder resource to use this functionality.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   RestrictAllowedResourcesRequest request =
   *       RestrictAllowedResourcesRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<RestrictAllowedResourcesResponse> future =
   *       assuredWorkloadsServiceClient.restrictAllowedResourcesCallable().futureCall(request);
   *   // Do something.
   *   RestrictAllowedResourcesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<RestrictAllowedResourcesRequest, RestrictAllowedResourcesResponse>
      restrictAllowedResourcesCallable() {
    return stub.restrictAllowedResourcesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the workload. Make sure that workload's direct children are already in a deleted state,
   * otherwise the request will fail with a FAILED_PRECONDITION error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   WorkloadName name = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]");
   *   assuredWorkloadsServiceClient.deleteWorkload(name);
   * }
   * }</pre>
   *
   * @param name Required. The `name` field is used to identify the workload. Format:
   *     organizations/{org_id}/locations/{location_id}/workloads/{workload_id}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteWorkload(@Nullable WorkloadName name) {
    DeleteWorkloadRequest request =
        DeleteWorkloadRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteWorkload(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the workload. Make sure that workload's direct children are already in a deleted state,
   * otherwise the request will fail with a FAILED_PRECONDITION error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String name = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString();
   *   assuredWorkloadsServiceClient.deleteWorkload(name);
   * }
   * }</pre>
   *
   * @param name Required. The `name` field is used to identify the workload. Format:
   *     organizations/{org_id}/locations/{location_id}/workloads/{workload_id}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteWorkload(String name) {
    DeleteWorkloadRequest request = DeleteWorkloadRequest.newBuilder().setName(name).build();
    deleteWorkload(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the workload. Make sure that workload's direct children are already in a deleted state,
   * otherwise the request will fail with a FAILED_PRECONDITION error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   DeleteWorkloadRequest request =
   *       DeleteWorkloadRequest.newBuilder()
   *           .setName(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .setEtag("etag3123477")
   *           .build();
   *   assuredWorkloadsServiceClient.deleteWorkload(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteWorkload(DeleteWorkloadRequest request) {
    deleteWorkloadCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteWorkload(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Deletes the workload. Make sure that workload's direct children are already in a deleted
   * state, otherwise the request will fail with a FAILED_PRECONDITION error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   DeleteWorkloadRequest request =
   *       DeleteWorkloadRequest.newBuilder()
   *           .setName(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Empty> future =
   *       assuredWorkloadsServiceClient.deleteWorkloadCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteWorkloadRequest, Empty> deleteWorkloadCallable() {
    return stub.deleteWorkloadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets Assured Workload associated with a CRM Node
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   WorkloadName name = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]");
   *   Workload response = assuredWorkloadsServiceClient.getWorkload(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Workload to fetch. This is the workload's
   *     relative path in the API, formatted as
   *     "organizations/{organization_id}/locations/{location_id}/workloads/{workload_id}". For
   *     example, "organizations/123/locations/us-east1/workloads/assured-workload-1".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Workload getWorkload(@Nullable WorkloadName name) {
    GetWorkloadRequest request =
        GetWorkloadRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getWorkload(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets Assured Workload associated with a CRM Node
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String name = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString();
   *   Workload response = assuredWorkloadsServiceClient.getWorkload(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Workload to fetch. This is the workload's
   *     relative path in the API, formatted as
   *     "organizations/{organization_id}/locations/{location_id}/workloads/{workload_id}". For
   *     example, "organizations/123/locations/us-east1/workloads/assured-workload-1".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Workload getWorkload(String name) {
    GetWorkloadRequest request = GetWorkloadRequest.newBuilder().setName(name).build();
    return getWorkload(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets Assured Workload associated with a CRM Node
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   GetWorkloadRequest request =
   *       GetWorkloadRequest.newBuilder()
   *           .setName(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .build();
   *   Workload response = assuredWorkloadsServiceClient.getWorkload(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Workload getWorkload(GetWorkloadRequest request) {
    return getWorkloadCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getWorkload(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Gets Assured Workload associated with a CRM Node
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   GetWorkloadRequest request =
   *       GetWorkloadRequest.newBuilder()
   *           .setName(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .build();
   *   ApiFuture<Workload> future =
   *       assuredWorkloadsServiceClient.getWorkloadCallable().futureCall(request);
   *   // Do something.
   *   Workload response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetWorkloadRequest, Workload> getWorkloadCallable() {
    return stub.getWorkloadCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Assured Workloads under a CRM Node.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   LocationName parent = LocationName.of("[ORGANIZATION]", "[LOCATION]");
   *   for (Workload element : assuredWorkloadsServiceClient.listWorkloads(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent Resource to list workloads from. Must be of the form
   *     `organizations/{org_id}/locations/{location}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListWorkloadsPagedResponse listWorkloads(@Nullable LocationName parent) {
    ListWorkloadsRequest request =
        ListWorkloadsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listWorkloads(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Assured Workloads under a CRM Node.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String parent = LocationName.of("[ORGANIZATION]", "[LOCATION]").toString();
   *   for (Workload element : assuredWorkloadsServiceClient.listWorkloads(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent Resource to list workloads from. Must be of the form
   *     `organizations/{org_id}/locations/{location}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListWorkloadsPagedResponse listWorkloads(String parent) {
    ListWorkloadsRequest request = ListWorkloadsRequest.newBuilder().setParent(parent).build();
    return listWorkloads(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Assured Workloads under a CRM Node.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListWorkloadsRequest request =
   *       ListWorkloadsRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (Workload element : assuredWorkloadsServiceClient.listWorkloads(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListWorkloadsPagedResponse listWorkloads(ListWorkloadsRequest request) {
    return listWorkloadsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Assured Workloads under a CRM Node.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListWorkloadsRequest request =
   *       ListWorkloadsRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<Workload> future =
   *       assuredWorkloadsServiceClient.listWorkloadsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Workload element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListWorkloadsRequest, ListWorkloadsPagedResponse>
      listWorkloadsPagedCallable() {
    return stub.listWorkloadsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listWorkloads(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Lists Assured Workloads under a CRM Node.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListWorkloadsRequest request =
   *       ListWorkloadsRequest.newBuilder()
   *           .setParent(LocationName.of("[ORGANIZATION]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListWorkloadsResponse response =
   *         assuredWorkloadsServiceClient.listWorkloadsCallable().call(request);
   *     for (Workload element : response.getWorkloadsList()) {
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
  public final UnaryCallable<ListWorkloadsRequest, ListWorkloadsResponse> listWorkloadsCallable() {
    return stub.listWorkloadsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read across
   * multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen or
   * dash character) as a wildcard character instead of workload-id in the parent. Format
   * `organizations/{org_id}/locations/{location}/workloads/-`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   WorkloadName parent = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]");
   *   for (Violation element : assuredWorkloadsServiceClient.listViolations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The Workload name. Format
   *     `organizations/{org_id}/locations/{location}/workloads/{workload}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListViolationsPagedResponse listViolations(@Nullable WorkloadName parent) {
    ListViolationsRequest request =
        ListViolationsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listViolations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read across
   * multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen or
   * dash character) as a wildcard character instead of workload-id in the parent. Format
   * `organizations/{org_id}/locations/{location}/workloads/-`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String parent = WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString();
   *   for (Violation element : assuredWorkloadsServiceClient.listViolations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The Workload name. Format
   *     `organizations/{org_id}/locations/{location}/workloads/{workload}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListViolationsPagedResponse listViolations(String parent) {
    ListViolationsRequest request = ListViolationsRequest.newBuilder().setParent(parent).build();
    return listViolations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read across
   * multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen or
   * dash character) as a wildcard character instead of workload-id in the parent. Format
   * `organizations/{org_id}/locations/{location}/workloads/-`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListViolationsRequest request =
   *       ListViolationsRequest.newBuilder()
   *           .setParent(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .setInterval(TimeWindow.newBuilder().build())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (Violation element : assuredWorkloadsServiceClient.listViolations(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListViolationsPagedResponse listViolations(ListViolationsRequest request) {
    return listViolationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read across
   * multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen or
   * dash character) as a wildcard character instead of workload-id in the parent. Format
   * `organizations/{org_id}/locations/{location}/workloads/-`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListViolationsRequest request =
   *       ListViolationsRequest.newBuilder()
   *           .setParent(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .setInterval(TimeWindow.newBuilder().build())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<Violation> future =
   *       assuredWorkloadsServiceClient.listViolationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Violation element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListViolationsRequest, ListViolationsPagedResponse>
      listViolationsPagedCallable() {
    return stub.listViolationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listViolations(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Lists the Violations in the AssuredWorkload Environment. Callers may also choose to read
   * across multiple Workloads as per [AIP-159](https://google.aip.dev/159) by using '-' (the hyphen
   * or dash character) as a wildcard character instead of workload-id in the parent. Format
   * `organizations/{org_id}/locations/{location}/workloads/-`
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ListViolationsRequest request =
   *       ListViolationsRequest.newBuilder()
   *           .setParent(WorkloadName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]").toString())
   *           .setInterval(TimeWindow.newBuilder().build())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListViolationsResponse response =
   *         assuredWorkloadsServiceClient.listViolationsCallable().call(request);
   *     for (Violation element : response.getViolationsList()) {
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
  public final UnaryCallable<ListViolationsRequest, ListViolationsResponse>
      listViolationsCallable() {
    return stub.listViolationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves Assured Workload Violation based on ID.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   ViolationName name =
   *       ViolationName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]", "[VIOLATION]");
   *   Violation response = assuredWorkloadsServiceClient.getViolation(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Violation to fetch (ie. Violation.name). Format:
   *     organizations/{organization}/locations/{location}/workloads/{workload}/violations/{violation}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Violation getViolation(@Nullable ViolationName name) {
    GetViolationRequest request =
        GetViolationRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getViolation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves Assured Workload Violation based on ID.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   String name =
   *       ViolationName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]", "[VIOLATION]").toString();
   *   Violation response = assuredWorkloadsServiceClient.getViolation(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Violation to fetch (ie. Violation.name). Format:
   *     organizations/{organization}/locations/{location}/workloads/{workload}/violations/{violation}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Violation getViolation(String name) {
    GetViolationRequest request = GetViolationRequest.newBuilder().setName(name).build();
    return getViolation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves Assured Workload Violation based on ID.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   GetViolationRequest request =
   *       GetViolationRequest.newBuilder()
   *           .setName(
   *               ViolationName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]", "[VIOLATION]")
   *                   .toString())
   *           .build();
   *   Violation response = assuredWorkloadsServiceClient.getViolation(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Violation getViolation(GetViolationRequest request) {
    return getViolationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getViolation(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Retrieves Assured Workload Violation based on ID.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   GetViolationRequest request =
   *       GetViolationRequest.newBuilder()
   *           .setName(
   *               ViolationName.of("[ORGANIZATION]", "[LOCATION]", "[WORKLOAD]", "[VIOLATION]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Violation> future =
   *       assuredWorkloadsServiceClient.getViolationCallable().futureCall(request);
   *   // Do something.
   *   Violation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetViolationRequest, Violation> getViolationCallable() {
    return stub.getViolationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Acknowledges an existing violation. By acknowledging a violation, users acknowledge the
   * existence of a compliance violation in their workload and decide to ignore it due to a valid
   * business justification. Acknowledgement is a permanent operation and it cannot be reverted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   AcknowledgeViolationRequest request =
   *       AcknowledgeViolationRequest.newBuilder()
   *           .setName("name3373707")
   *           .setComment("comment950398559")
   *           .setNonCompliantOrgPolicy("nonCompliantOrgPolicy-1928466552")
   *           .build();
   *   AcknowledgeViolationResponse response =
   *       assuredWorkloadsServiceClient.acknowledgeViolation(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AcknowledgeViolationResponse acknowledgeViolation(
      AcknowledgeViolationRequest request) {
    return acknowledgeViolationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code acknowledgeViolation(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssuredWorkloadsServiceSettings}.
   *
   * <p>Acknowledges an existing violation. By acknowledging a violation, users acknowledge the
   * existence of a compliance violation in their workload and decide to ignore it due to a valid
   * business justification. Acknowledgement is a permanent operation and it cannot be reverted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssuredWorkloadsServiceClient assuredWorkloadsServiceClient =
   *     AssuredWorkloadsServiceClient.create()) {
   *   AcknowledgeViolationRequest request =
   *       AcknowledgeViolationRequest.newBuilder()
   *           .setName("name3373707")
   *           .setComment("comment950398559")
   *           .setNonCompliantOrgPolicy("nonCompliantOrgPolicy-1928466552")
   *           .build();
   *   ApiFuture<AcknowledgeViolationResponse> future =
   *       assuredWorkloadsServiceClient.acknowledgeViolationCallable().futureCall(request);
   *   // Do something.
   *   AcknowledgeViolationResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AcknowledgeViolationRequest, AcknowledgeViolationResponse>
      acknowledgeViolationCallable() {
    return stub.acknowledgeViolationCallable();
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

  public static class ListWorkloadsPagedResponse
      extends AbstractPagedListResponse<
          ListWorkloadsRequest,
          ListWorkloadsResponse,
          Workload,
          ListWorkloadsPage,
          ListWorkloadsFixedSizeCollection> {

    public static ApiFuture<ListWorkloadsPagedResponse> createAsync(
        PageContext<ListWorkloadsRequest, ListWorkloadsResponse, Workload> context,
        ApiFuture<ListWorkloadsResponse> futureResponse) {
      ApiFuture<ListWorkloadsPage> futurePage =
          ListWorkloadsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListWorkloadsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListWorkloadsPagedResponse(ListWorkloadsPage page) {
      super(page, ListWorkloadsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListWorkloadsPage
      extends AbstractPage<
          ListWorkloadsRequest, ListWorkloadsResponse, Workload, ListWorkloadsPage> {

    private ListWorkloadsPage(
        @Nullable PageContext<ListWorkloadsRequest, ListWorkloadsResponse, Workload> context,
        @Nullable ListWorkloadsResponse response) {
      super(context, response);
    }

    private static ListWorkloadsPage createEmptyPage() {
      return new ListWorkloadsPage(null, null);
    }

    @Override
    protected ListWorkloadsPage createPage(
        @Nullable PageContext<ListWorkloadsRequest, ListWorkloadsResponse, Workload> context,
        @Nullable ListWorkloadsResponse response) {
      return new ListWorkloadsPage(context, response);
    }

    @Override
    public ApiFuture<ListWorkloadsPage> createPageAsync(
        @Nullable PageContext<ListWorkloadsRequest, ListWorkloadsResponse, Workload> context,
        ApiFuture<ListWorkloadsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListWorkloadsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListWorkloadsRequest,
          ListWorkloadsResponse,
          Workload,
          ListWorkloadsPage,
          ListWorkloadsFixedSizeCollection> {

    private ListWorkloadsFixedSizeCollection(
        @Nullable List<ListWorkloadsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListWorkloadsFixedSizeCollection createEmptyCollection() {
      return new ListWorkloadsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListWorkloadsFixedSizeCollection createCollection(
        @Nullable List<ListWorkloadsPage> pages, int collectionSize) {
      return new ListWorkloadsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListViolationsPagedResponse
      extends AbstractPagedListResponse<
          ListViolationsRequest,
          ListViolationsResponse,
          Violation,
          ListViolationsPage,
          ListViolationsFixedSizeCollection> {

    public static ApiFuture<ListViolationsPagedResponse> createAsync(
        PageContext<ListViolationsRequest, ListViolationsResponse, Violation> context,
        ApiFuture<ListViolationsResponse> futureResponse) {
      ApiFuture<ListViolationsPage> futurePage =
          ListViolationsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListViolationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListViolationsPagedResponse(ListViolationsPage page) {
      super(page, ListViolationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListViolationsPage
      extends AbstractPage<
          ListViolationsRequest, ListViolationsResponse, Violation, ListViolationsPage> {

    private ListViolationsPage(
        @Nullable PageContext<ListViolationsRequest, ListViolationsResponse, Violation> context,
        @Nullable ListViolationsResponse response) {
      super(context, response);
    }

    private static ListViolationsPage createEmptyPage() {
      return new ListViolationsPage(null, null);
    }

    @Override
    protected ListViolationsPage createPage(
        @Nullable PageContext<ListViolationsRequest, ListViolationsResponse, Violation> context,
        @Nullable ListViolationsResponse response) {
      return new ListViolationsPage(context, response);
    }

    @Override
    public ApiFuture<ListViolationsPage> createPageAsync(
        @Nullable PageContext<ListViolationsRequest, ListViolationsResponse, Violation> context,
        ApiFuture<ListViolationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListViolationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListViolationsRequest,
          ListViolationsResponse,
          Violation,
          ListViolationsPage,
          ListViolationsFixedSizeCollection> {

    private ListViolationsFixedSizeCollection(
        @Nullable List<ListViolationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListViolationsFixedSizeCollection createEmptyCollection() {
      return new ListViolationsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListViolationsFixedSizeCollection createCollection(
        @Nullable List<ListViolationsPage> pages, int collectionSize) {
      return new ListViolationsFixedSizeCollection(pages, collectionSize);
    }
  }
}

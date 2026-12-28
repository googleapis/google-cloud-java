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

package com.google.cloud.aiplatform.v1beta1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.aiplatform.v1beta1.stub.OnlineEvaluatorServiceStub;
import com.google.cloud.aiplatform.v1beta1.stub.OnlineEvaluatorServiceStubSettings;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.longrunning.OperationsClient;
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
 * Service Description: This service is used to create and manage Vertex AI OnlineEvaluators.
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
 * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
 *     OnlineEvaluatorServiceClient.create()) {
 *   OnlineEvaluatorName name =
 *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]");
 *   OnlineEvaluator response = onlineEvaluatorServiceClient.getOnlineEvaluator(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the OnlineEvaluatorServiceClient object to clean up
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
 *      <td><p> CreateOnlineEvaluator</td>
 *      <td><p> Creates an OnlineEvaluator in the given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createOnlineEvaluatorAsync(CreateOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createOnlineEvaluatorAsync(LocationName parent, OnlineEvaluator onlineEvaluator)
 *           <li><p> createOnlineEvaluatorAsync(String parent, OnlineEvaluator onlineEvaluator)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createOnlineEvaluatorOperationCallable()
 *           <li><p> createOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetOnlineEvaluator</td>
 *      <td><p> Gets details of an OnlineEvaluator.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getOnlineEvaluator(GetOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getOnlineEvaluator(OnlineEvaluatorName name)
 *           <li><p> getOnlineEvaluator(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateOnlineEvaluator</td>
 *      <td><p> Updates the fields of an OnlineEvaluator.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateOnlineEvaluatorAsync(UpdateOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateOnlineEvaluatorAsync(OnlineEvaluator onlineEvaluator, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateOnlineEvaluatorOperationCallable()
 *           <li><p> updateOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteOnlineEvaluator</td>
 *      <td><p> Deletes an OnlineEvaluator.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteOnlineEvaluatorAsync(DeleteOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteOnlineEvaluatorAsync(OnlineEvaluatorName name)
 *           <li><p> deleteOnlineEvaluatorAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteOnlineEvaluatorOperationCallable()
 *           <li><p> deleteOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListOnlineEvaluators</td>
 *      <td><p> Lists the OnlineEvaluators for the given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listOnlineEvaluators(ListOnlineEvaluatorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listOnlineEvaluators(LocationName parent)
 *           <li><p> listOnlineEvaluators(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listOnlineEvaluatorsPagedCallable()
 *           <li><p> listOnlineEvaluatorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ActivateOnlineEvaluator</td>
 *      <td><p> Activates an OnlineEvaluator.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> activateOnlineEvaluatorAsync(ActivateOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> activateOnlineEvaluatorAsync(OnlineEvaluatorName name)
 *           <li><p> activateOnlineEvaluatorAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> activateOnlineEvaluatorOperationCallable()
 *           <li><p> activateOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SuspendOnlineEvaluator</td>
 *      <td><p> Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any evaluations until it is activated again.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> suspendOnlineEvaluatorAsync(SuspendOnlineEvaluatorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> suspendOnlineEvaluatorAsync(OnlineEvaluatorName name)
 *           <li><p> suspendOnlineEvaluatorAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> suspendOnlineEvaluatorOperationCallable()
 *           <li><p> suspendOnlineEvaluatorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListLocations</td>
 *      <td><p> Lists information about the supported locations for this service.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listLocations(ListLocationsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listLocationsPagedCallable()
 *           <li><p> listLocationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetLocation</td>
 *      <td><p> Gets information about a location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getLocation(GetLocationRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getLocationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SetIamPolicy</td>
 *      <td><p> Sets the access control policy on the specified resource. Replacesany existing policy.
 * <p> Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> setIamPolicy(SetIamPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> setIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetIamPolicy</td>
 *      <td><p> Gets the access control policy for a resource. Returns an empty policyif the resource exists and does not have a policy set.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getIamPolicy(GetIamPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TestIamPermissions</td>
 *      <td><p> Returns permissions that a caller has on the specified resource. If theresource does not exist, this will return an empty set ofpermissions, not a `NOT_FOUND` error.
 * <p> Note: This operation is designed to be used for buildingpermission-aware UIs and command-line tools, not for authorizationchecking. This operation may "fail open" without warning.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> testIamPermissions(TestIamPermissionsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> testIamPermissionsCallable()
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
 * <p>This class can be customized by passing in a custom instance of OnlineEvaluatorServiceSettings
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
 * OnlineEvaluatorServiceSettings onlineEvaluatorServiceSettings =
 *     OnlineEvaluatorServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
 *     OnlineEvaluatorServiceClient.create(onlineEvaluatorServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * onlineEvaluatorServiceClient.close();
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
 * OnlineEvaluatorServiceSettings onlineEvaluatorServiceSettings =
 *     OnlineEvaluatorServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
 *     OnlineEvaluatorServiceClient.create(onlineEvaluatorServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * onlineEvaluatorServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class OnlineEvaluatorServiceClient implements BackgroundResource {
  private final @Nullable OnlineEvaluatorServiceSettings settings;
  private final OnlineEvaluatorServiceStub stub;
  private final OperationsClient operationsClient;

  /** Constructs an instance of OnlineEvaluatorServiceClient with default settings. */
  public static final OnlineEvaluatorServiceClient create() throws IOException {
    return create(OnlineEvaluatorServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of OnlineEvaluatorServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final OnlineEvaluatorServiceClient create(OnlineEvaluatorServiceSettings settings)
      throws IOException {
    return new OnlineEvaluatorServiceClient(settings);
  }

  /**
   * Constructs an instance of OnlineEvaluatorServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(OnlineEvaluatorServiceSettings).
   */
  public static final OnlineEvaluatorServiceClient create(OnlineEvaluatorServiceStub stub) {
    return new OnlineEvaluatorServiceClient(stub);
  }

  /**
   * Constructs an instance of OnlineEvaluatorServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected OnlineEvaluatorServiceClient(OnlineEvaluatorServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub = ((OnlineEvaluatorServiceStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient = OperationsClient.create(this.stub.getOperationsStub());
  }

  protected OnlineEvaluatorServiceClient(OnlineEvaluatorServiceStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient = OperationsClient.create(this.stub.getOperationsStub());
  }

  public final @Nullable OnlineEvaluatorServiceSettings getSettings() {
    return settings;
  }

  public OnlineEvaluatorServiceStub getStub() {
    return stub;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  public final OperationsClient getOperationsClient() {
    return operationsClient;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an OnlineEvaluator in the given project and location.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   OnlineEvaluator onlineEvaluator = OnlineEvaluator.newBuilder().build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.createOnlineEvaluatorAsync(parent, onlineEvaluator).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where the OnlineEvaluator will be created. Format:
   *     projects/{project}/locations/{location}.
   * @param onlineEvaluator Required. The OnlineEvaluator to create.
   */
  public final OperationFuture<OnlineEvaluator, CreateOnlineEvaluatorOperationMetadata>
      createOnlineEvaluatorAsync(@Nullable LocationName parent, OnlineEvaluator onlineEvaluator) {
    CreateOnlineEvaluatorRequest request =
        CreateOnlineEvaluatorRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setOnlineEvaluator(onlineEvaluator)
            .build();
    return createOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an OnlineEvaluator in the given project and location.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   OnlineEvaluator onlineEvaluator = OnlineEvaluator.newBuilder().build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.createOnlineEvaluatorAsync(parent, onlineEvaluator).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where the OnlineEvaluator will be created. Format:
   *     projects/{project}/locations/{location}.
   * @param onlineEvaluator Required. The OnlineEvaluator to create.
   */
  public final OperationFuture<OnlineEvaluator, CreateOnlineEvaluatorOperationMetadata>
      createOnlineEvaluatorAsync(String parent, OnlineEvaluator onlineEvaluator) {
    CreateOnlineEvaluatorRequest request =
        CreateOnlineEvaluatorRequest.newBuilder()
            .setParent(parent)
            .setOnlineEvaluator(onlineEvaluator)
            .build();
    return createOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates an OnlineEvaluator in the given project and location.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   CreateOnlineEvaluatorRequest request =
   *       CreateOnlineEvaluatorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.createOnlineEvaluatorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<OnlineEvaluator, CreateOnlineEvaluatorOperationMetadata>
      createOnlineEvaluatorAsync(CreateOnlineEvaluatorRequest request) {
    return createOnlineEvaluatorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createOnlineEvaluatorAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates an OnlineEvaluator in the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   CreateOnlineEvaluatorRequest request =
   *       CreateOnlineEvaluatorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .build();
   *   OperationFuture<OnlineEvaluator, CreateOnlineEvaluatorOperationMetadata> future =
   *       onlineEvaluatorServiceClient.createOnlineEvaluatorOperationCallable().futureCall(request);
   *   // Do something.
   *   OnlineEvaluator response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateOnlineEvaluatorRequest, OnlineEvaluator, CreateOnlineEvaluatorOperationMetadata>
      createOnlineEvaluatorOperationCallable() {
    return stub.createOnlineEvaluatorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createOnlineEvaluatorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}.
   *
   * <p>Creates an OnlineEvaluator in the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   CreateOnlineEvaluatorRequest request =
   *       CreateOnlineEvaluatorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future =
   *       onlineEvaluatorServiceClient.createOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateOnlineEvaluatorRequest, Operation>
      createOnlineEvaluatorCallable() {
    return stub.createOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   OnlineEvaluatorName name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]");
   *   OnlineEvaluator response = onlineEvaluatorServiceClient.getOnlineEvaluator(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to retrieve. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final OnlineEvaluator getOnlineEvaluator(@Nullable OnlineEvaluatorName name) {
    GetOnlineEvaluatorRequest request =
        GetOnlineEvaluatorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getOnlineEvaluator(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]").toString();
   *   OnlineEvaluator response = onlineEvaluatorServiceClient.getOnlineEvaluator(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to retrieve. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final OnlineEvaluator getOnlineEvaluator(String name) {
    GetOnlineEvaluatorRequest request =
        GetOnlineEvaluatorRequest.newBuilder().setName(name).build();
    return getOnlineEvaluator(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetOnlineEvaluatorRequest request =
   *       GetOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OnlineEvaluator response = onlineEvaluatorServiceClient.getOnlineEvaluator(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final OnlineEvaluator getOnlineEvaluator(GetOnlineEvaluatorRequest request) {
    return getOnlineEvaluatorCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getOnlineEvaluator(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Gets details of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetOnlineEvaluatorRequest request =
   *       GetOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<OnlineEvaluator> future =
   *       onlineEvaluatorServiceClient.getOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   OnlineEvaluator response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetOnlineEvaluatorRequest, OnlineEvaluator>
      getOnlineEvaluatorCallable() {
    return stub.getOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the fields of an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   OnlineEvaluator onlineEvaluator = OnlineEvaluator.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient
   *           .updateOnlineEvaluatorAsync(onlineEvaluator, updateMask)
   *           .get();
   * }
   * }</pre>
   *
   * @param onlineEvaluator Required. The OnlineEvaluator to update. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   * @param updateMask Optional. Field mask is used to control which fields get updated. If the mask
   *     is not present, all fields will be updated.
   */
  public final OperationFuture<OnlineEvaluator, UpdateOnlineEvaluatorOperationMetadata>
      updateOnlineEvaluatorAsync(OnlineEvaluator onlineEvaluator, FieldMask updateMask) {
    UpdateOnlineEvaluatorRequest request =
        UpdateOnlineEvaluatorRequest.newBuilder()
            .setOnlineEvaluator(onlineEvaluator)
            .setUpdateMask(updateMask)
            .build();
    return updateOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the fields of an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   UpdateOnlineEvaluatorRequest request =
   *       UpdateOnlineEvaluatorRequest.newBuilder()
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.updateOnlineEvaluatorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<OnlineEvaluator, UpdateOnlineEvaluatorOperationMetadata>
      updateOnlineEvaluatorAsync(UpdateOnlineEvaluatorRequest request) {
    return updateOnlineEvaluatorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateOnlineEvaluatorAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the fields of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   UpdateOnlineEvaluatorRequest request =
   *       UpdateOnlineEvaluatorRequest.newBuilder()
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   OperationFuture<OnlineEvaluator, UpdateOnlineEvaluatorOperationMetadata> future =
   *       onlineEvaluatorServiceClient.updateOnlineEvaluatorOperationCallable().futureCall(request);
   *   // Do something.
   *   OnlineEvaluator response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          UpdateOnlineEvaluatorRequest, OnlineEvaluator, UpdateOnlineEvaluatorOperationMetadata>
      updateOnlineEvaluatorOperationCallable() {
    return stub.updateOnlineEvaluatorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateOnlineEvaluatorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}.
   *
   * <p>Updates the fields of an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   UpdateOnlineEvaluatorRequest request =
   *       UpdateOnlineEvaluatorRequest.newBuilder()
   *           .setOnlineEvaluator(OnlineEvaluator.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future =
   *       onlineEvaluatorServiceClient.updateOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateOnlineEvaluatorRequest, Operation>
      updateOnlineEvaluatorCallable() {
    return stub.updateOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   OnlineEvaluatorName name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]");
   *   onlineEvaluatorServiceClient.deleteOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to delete. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<Empty, DeleteOnlineEvaluatorOperationMetadata>
      deleteOnlineEvaluatorAsync(@Nullable OnlineEvaluatorName name) {
    DeleteOnlineEvaluatorRequest request =
        DeleteOnlineEvaluatorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]").toString();
   *   onlineEvaluatorServiceClient.deleteOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to delete. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<Empty, DeleteOnlineEvaluatorOperationMetadata>
      deleteOnlineEvaluatorAsync(String name) {
    DeleteOnlineEvaluatorRequest request =
        DeleteOnlineEvaluatorRequest.newBuilder().setName(name).build();
    return deleteOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   DeleteOnlineEvaluatorRequest request =
   *       DeleteOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   onlineEvaluatorServiceClient.deleteOnlineEvaluatorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, DeleteOnlineEvaluatorOperationMetadata>
      deleteOnlineEvaluatorAsync(DeleteOnlineEvaluatorRequest request) {
    return deleteOnlineEvaluatorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteOnlineEvaluatorAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   DeleteOnlineEvaluatorRequest request =
   *       DeleteOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OperationFuture<Empty, DeleteOnlineEvaluatorOperationMetadata> future =
   *       onlineEvaluatorServiceClient.deleteOnlineEvaluatorOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          DeleteOnlineEvaluatorRequest, Empty, DeleteOnlineEvaluatorOperationMetadata>
      deleteOnlineEvaluatorOperationCallable() {
    return stub.deleteOnlineEvaluatorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteOnlineEvaluatorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}.
   *
   * <p>Deletes an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   DeleteOnlineEvaluatorRequest request =
   *       DeleteOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Operation> future =
   *       onlineEvaluatorServiceClient.deleteOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteOnlineEvaluatorRequest, Operation>
      deleteOnlineEvaluatorCallable() {
    return stub.deleteOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the OnlineEvaluators for the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (OnlineEvaluator element :
   *       onlineEvaluatorServiceClient.listOnlineEvaluators(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource of the OnlineEvaluators to list. Format:
   *     projects/{project}/locations/{location}.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListOnlineEvaluatorsPagedResponse listOnlineEvaluators(
      @Nullable LocationName parent) {
    ListOnlineEvaluatorsRequest request =
        ListOnlineEvaluatorsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listOnlineEvaluators(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the OnlineEvaluators for the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (OnlineEvaluator element :
   *       onlineEvaluatorServiceClient.listOnlineEvaluators(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource of the OnlineEvaluators to list. Format:
   *     projects/{project}/locations/{location}.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListOnlineEvaluatorsPagedResponse listOnlineEvaluators(String parent) {
    ListOnlineEvaluatorsRequest request =
        ListOnlineEvaluatorsRequest.newBuilder().setParent(parent).build();
    return listOnlineEvaluators(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the OnlineEvaluators for the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListOnlineEvaluatorsRequest request =
   *       ListOnlineEvaluatorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (OnlineEvaluator element :
   *       onlineEvaluatorServiceClient.listOnlineEvaluators(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListOnlineEvaluatorsPagedResponse listOnlineEvaluators(
      ListOnlineEvaluatorsRequest request) {
    return listOnlineEvaluatorsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the OnlineEvaluators for the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListOnlineEvaluatorsRequest request =
   *       ListOnlineEvaluatorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<OnlineEvaluator> future =
   *       onlineEvaluatorServiceClient.listOnlineEvaluatorsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (OnlineEvaluator element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsPagedResponse>
      listOnlineEvaluatorsPagedCallable() {
    return stub.listOnlineEvaluatorsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listOnlineEvaluators(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Lists the OnlineEvaluators for the given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListOnlineEvaluatorsRequest request =
   *       ListOnlineEvaluatorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListOnlineEvaluatorsResponse response =
   *         onlineEvaluatorServiceClient.listOnlineEvaluatorsCallable().call(request);
   *     for (OnlineEvaluator element : response.getOnlineEvaluatorsList()) {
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
  public final UnaryCallable<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsResponse>
      listOnlineEvaluatorsCallable() {
    return stub.listOnlineEvaluatorsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   OnlineEvaluatorName name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]");
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.activateOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to activate. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<OnlineEvaluator, ActivateOnlineEvaluatorOperationMetadata>
      activateOnlineEvaluatorAsync(@Nullable OnlineEvaluatorName name) {
    ActivateOnlineEvaluatorRequest request =
        ActivateOnlineEvaluatorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return activateOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]").toString();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.activateOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to activate. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<OnlineEvaluator, ActivateOnlineEvaluatorOperationMetadata>
      activateOnlineEvaluatorAsync(String name) {
    ActivateOnlineEvaluatorRequest request =
        ActivateOnlineEvaluatorRequest.newBuilder().setName(name).build();
    return activateOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Activates an OnlineEvaluator.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ActivateOnlineEvaluatorRequest request =
   *       ActivateOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.activateOnlineEvaluatorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<OnlineEvaluator, ActivateOnlineEvaluatorOperationMetadata>
      activateOnlineEvaluatorAsync(ActivateOnlineEvaluatorRequest request) {
    return activateOnlineEvaluatorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code activateOnlineEvaluatorAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Activates an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ActivateOnlineEvaluatorRequest request =
   *       ActivateOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OperationFuture<OnlineEvaluator, ActivateOnlineEvaluatorOperationMetadata> future =
   *       onlineEvaluatorServiceClient
   *           .activateOnlineEvaluatorOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   OnlineEvaluator response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          ActivateOnlineEvaluatorRequest, OnlineEvaluator, ActivateOnlineEvaluatorOperationMetadata>
      activateOnlineEvaluatorOperationCallable() {
    return stub.activateOnlineEvaluatorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code activateOnlineEvaluatorAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}.
   *
   * <p>Activates an OnlineEvaluator.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ActivateOnlineEvaluatorRequest request =
   *       ActivateOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Operation> future =
   *       onlineEvaluatorServiceClient.activateOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ActivateOnlineEvaluatorRequest, Operation>
      activateOnlineEvaluatorCallable() {
    return stub.activateOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any evaluations
   * until it is activated again.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   OnlineEvaluatorName name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]");
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.suspendOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to suspend. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<OnlineEvaluator, SuspendOnlineEvaluatorOperationMetadata>
      suspendOnlineEvaluatorAsync(@Nullable OnlineEvaluatorName name) {
    SuspendOnlineEvaluatorRequest request =
        SuspendOnlineEvaluatorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return suspendOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any evaluations
   * until it is activated again.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   String name =
   *       OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]").toString();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.suspendOnlineEvaluatorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the OnlineEvaluator to suspend. Format:
   *     projects/{project}/locations/{location}/onlineEvaluators/{id}.
   */
  public final OperationFuture<OnlineEvaluator, SuspendOnlineEvaluatorOperationMetadata>
      suspendOnlineEvaluatorAsync(String name) {
    SuspendOnlineEvaluatorRequest request =
        SuspendOnlineEvaluatorRequest.newBuilder().setName(name).build();
    return suspendOnlineEvaluatorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any evaluations
   * until it is activated again.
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
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   SuspendOnlineEvaluatorRequest request =
   *       SuspendOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OnlineEvaluator response =
   *       onlineEvaluatorServiceClient.suspendOnlineEvaluatorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<OnlineEvaluator, SuspendOnlineEvaluatorOperationMetadata>
      suspendOnlineEvaluatorAsync(SuspendOnlineEvaluatorRequest request) {
    return suspendOnlineEvaluatorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code suspendOnlineEvaluatorAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any
   * evaluations until it is activated again.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   SuspendOnlineEvaluatorRequest request =
   *       SuspendOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   OperationFuture<OnlineEvaluator, SuspendOnlineEvaluatorOperationMetadata> future =
   *       onlineEvaluatorServiceClient
   *           .suspendOnlineEvaluatorOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   OnlineEvaluator response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          SuspendOnlineEvaluatorRequest, OnlineEvaluator, SuspendOnlineEvaluatorOperationMetadata>
      suspendOnlineEvaluatorOperationCallable() {
    return stub.suspendOnlineEvaluatorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code suspendOnlineEvaluatorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * OnlineEvaluatorServiceSettings}.
   *
   * <p>Suspends an OnlineEvaluator. When an OnlineEvaluator is suspended, it won't run any
   * evaluations until it is activated again.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   SuspendOnlineEvaluatorRequest request =
   *       SuspendOnlineEvaluatorRequest.newBuilder()
   *           .setName(
   *               OnlineEvaluatorName.of("[PROJECT]", "[LOCATION]", "[ONLINE_EVALUATOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Operation> future =
   *       onlineEvaluatorServiceClient.suspendOnlineEvaluatorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SuspendOnlineEvaluatorRequest, Operation>
      suspendOnlineEvaluatorCallable() {
    return stub.suspendOnlineEvaluatorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists information about the supported locations for this service.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Location element : onlineEvaluatorServiceClient.listLocations(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListLocationsPagedResponse listLocations(ListLocationsRequest request) {
    return listLocationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists information about the supported locations for this service.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Location> future =
   *       onlineEvaluatorServiceClient.listLocationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Location element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListLocationsRequest, ListLocationsPagedResponse>
      listLocationsPagedCallable() {
    return stub.listLocationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listLocations(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Lists information about the supported locations for this service.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLocationsResponse response =
   *         onlineEvaluatorServiceClient.listLocationsCallable().call(request);
   *     for (Location element : response.getLocationsList()) {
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
  public final UnaryCallable<ListLocationsRequest, ListLocationsResponse> listLocationsCallable() {
    return stub.listLocationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets information about a location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   Location response = onlineEvaluatorServiceClient.getLocation(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Location getLocation(GetLocationRequest request) {
    return getLocationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getLocation(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Gets information about a location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Location> future =
   *       onlineEvaluatorServiceClient.getLocationCallable().futureCall(request);
   *   // Do something.
   *   Location response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetLocationRequest, Location> getLocationCallable() {
    return stub.getLocationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Sets the access control policy on the specified resource. Replacesany existing policy.
   *
   * <p>Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = onlineEvaluatorServiceClient.setIamPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy setIamPolicy(SetIamPolicyRequest request) {
    return setIamPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code setIamPolicy(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Sets the access control policy on the specified resource. Replacesany existing policy.
   *
   * <p>Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future =
   *       onlineEvaluatorServiceClient.setIamPolicyCallable().futureCall(request);
   *   // Do something.
   *   Policy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    return stub.setIamPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the access control policy for a resource. Returns an empty policyif the resource exists
   * and does not have a policy set.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = onlineEvaluatorServiceClient.getIamPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy getIamPolicy(GetIamPolicyRequest request) {
    return getIamPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getIamPolicy(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Gets the access control policy for a resource. Returns an empty policyif the resource exists
   * and does not have a policy set.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future =
   *       onlineEvaluatorServiceClient.getIamPolicyCallable().futureCall(request);
   *   // Do something.
   *   Policy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    return stub.getIamPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns permissions that a caller has on the specified resource. If theresource does not exist,
   * this will return an empty set ofpermissions, not a `NOT_FOUND` error.
   *
   * <p>Note: This operation is designed to be used for buildingpermission-aware UIs and
   * command-line tools, not for authorizationchecking. This operation may "fail open" without
   * warning.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response =
   *       onlineEvaluatorServiceClient.testIamPermissions(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final TestIamPermissionsResponse testIamPermissions(TestIamPermissionsRequest request) {
    return testIamPermissionsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code testIamPermissions(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OnlineEvaluatorServiceSettings}.
   *
   * <p>Returns permissions that a caller has on the specified resource. If theresource does not
   * exist, this will return an empty set ofpermissions, not a `NOT_FOUND` error.
   *
   * <p>Note: This operation is designed to be used for buildingpermission-aware UIs and
   * command-line tools, not for authorizationchecking. This operation may "fail open" without
   * warning.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OnlineEvaluatorServiceClient onlineEvaluatorServiceClient =
   *     OnlineEvaluatorServiceClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       onlineEvaluatorServiceClient.testIamPermissionsCallable().futureCall(request);
   *   // Do something.
   *   TestIamPermissionsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    return stub.testIamPermissionsCallable();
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

  public static class ListOnlineEvaluatorsPagedResponse
      extends AbstractPagedListResponse<
          ListOnlineEvaluatorsRequest,
          ListOnlineEvaluatorsResponse,
          OnlineEvaluator,
          ListOnlineEvaluatorsPage,
          ListOnlineEvaluatorsFixedSizeCollection> {

    public static ApiFuture<ListOnlineEvaluatorsPagedResponse> createAsync(
        PageContext<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsResponse, OnlineEvaluator>
            context,
        ApiFuture<ListOnlineEvaluatorsResponse> futureResponse) {
      ApiFuture<ListOnlineEvaluatorsPage> futurePage =
          ListOnlineEvaluatorsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListOnlineEvaluatorsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListOnlineEvaluatorsPagedResponse(ListOnlineEvaluatorsPage page) {
      super(page, ListOnlineEvaluatorsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListOnlineEvaluatorsPage
      extends AbstractPage<
          ListOnlineEvaluatorsRequest,
          ListOnlineEvaluatorsResponse,
          OnlineEvaluator,
          ListOnlineEvaluatorsPage> {

    private ListOnlineEvaluatorsPage(
        @Nullable
            PageContext<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsResponse, OnlineEvaluator>
            context,
        @Nullable ListOnlineEvaluatorsResponse response) {
      super(context, response);
    }

    private static ListOnlineEvaluatorsPage createEmptyPage() {
      return new ListOnlineEvaluatorsPage(null, null);
    }

    @Override
    protected ListOnlineEvaluatorsPage createPage(
        @Nullable
            PageContext<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsResponse, OnlineEvaluator>
            context,
        @Nullable ListOnlineEvaluatorsResponse response) {
      return new ListOnlineEvaluatorsPage(context, response);
    }

    @Override
    public ApiFuture<ListOnlineEvaluatorsPage> createPageAsync(
        @Nullable
            PageContext<ListOnlineEvaluatorsRequest, ListOnlineEvaluatorsResponse, OnlineEvaluator>
            context,
        ApiFuture<ListOnlineEvaluatorsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListOnlineEvaluatorsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListOnlineEvaluatorsRequest,
          ListOnlineEvaluatorsResponse,
          OnlineEvaluator,
          ListOnlineEvaluatorsPage,
          ListOnlineEvaluatorsFixedSizeCollection> {

    private ListOnlineEvaluatorsFixedSizeCollection(
        @Nullable List<ListOnlineEvaluatorsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListOnlineEvaluatorsFixedSizeCollection createEmptyCollection() {
      return new ListOnlineEvaluatorsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListOnlineEvaluatorsFixedSizeCollection createCollection(
        @Nullable List<ListOnlineEvaluatorsPage> pages, int collectionSize) {
      return new ListOnlineEvaluatorsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListLocationsPagedResponse
      extends AbstractPagedListResponse<
          ListLocationsRequest,
          ListLocationsResponse,
          Location,
          ListLocationsPage,
          ListLocationsFixedSizeCollection> {

    public static ApiFuture<ListLocationsPagedResponse> createAsync(
        PageContext<ListLocationsRequest, ListLocationsResponse, Location> context,
        ApiFuture<ListLocationsResponse> futureResponse) {
      ApiFuture<ListLocationsPage> futurePage =
          ListLocationsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListLocationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListLocationsPagedResponse(ListLocationsPage page) {
      super(page, ListLocationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListLocationsPage
      extends AbstractPage<
          ListLocationsRequest, ListLocationsResponse, Location, ListLocationsPage> {

    private ListLocationsPage(
        @Nullable PageContext<ListLocationsRequest, ListLocationsResponse, Location> context,
        @Nullable ListLocationsResponse response) {
      super(context, response);
    }

    private static ListLocationsPage createEmptyPage() {
      return new ListLocationsPage(null, null);
    }

    @Override
    protected ListLocationsPage createPage(
        @Nullable PageContext<ListLocationsRequest, ListLocationsResponse, Location> context,
        @Nullable ListLocationsResponse response) {
      return new ListLocationsPage(context, response);
    }

    @Override
    public ApiFuture<ListLocationsPage> createPageAsync(
        @Nullable PageContext<ListLocationsRequest, ListLocationsResponse, Location> context,
        ApiFuture<ListLocationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListLocationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListLocationsRequest,
          ListLocationsResponse,
          Location,
          ListLocationsPage,
          ListLocationsFixedSizeCollection> {

    private ListLocationsFixedSizeCollection(
        @Nullable List<ListLocationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListLocationsFixedSizeCollection createEmptyCollection() {
      return new ListLocationsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListLocationsFixedSizeCollection createCollection(
        @Nullable List<ListLocationsPage> pages, int collectionSize) {
      return new ListLocationsFixedSizeCollection(pages, collectionSize);
    }
  }
}

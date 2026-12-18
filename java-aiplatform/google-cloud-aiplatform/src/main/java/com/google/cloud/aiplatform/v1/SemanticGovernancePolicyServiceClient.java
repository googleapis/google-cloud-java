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

package com.google.cloud.aiplatform.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.aiplatform.v1.stub.SemanticGovernancePolicyServiceStub;
import com.google.cloud.aiplatform.v1.stub.SemanticGovernancePolicyServiceStubSettings;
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
 * Service Description: Manages SemanticGovernancePolicies. A SemanticGovernancePolicy is a resource
 * that represents a user-specified policy applied to an Agent and optionally a specific Tool within
 * that Agent.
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
 * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
 *     SemanticGovernancePolicyServiceClient.create()) {
 *   SemanticGovernancePolicyName name =
 *       SemanticGovernancePolicyName.of(
 *           "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");
 *   SemanticGovernancePolicy response =
 *       semanticGovernancePolicyServiceClient.getSemanticGovernancePolicy(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the SemanticGovernancePolicyServiceClient object to clean
 * up resources such as threads. In the example above, try-with-resources is used, which
 * automatically calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> CreateSemanticGovernancePolicy</td>
 *      <td><p> Creates a SemanticGovernancePolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createSemanticGovernancePolicyAsync(CreateSemanticGovernancePolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createSemanticGovernancePolicyAsync(LocationName parent, SemanticGovernancePolicy semanticGovernancePolicy, String semanticGovernancePolicyId)
 *           <li><p> createSemanticGovernancePolicyAsync(String parent, SemanticGovernancePolicy semanticGovernancePolicy, String semanticGovernancePolicyId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createSemanticGovernancePolicyOperationCallable()
 *           <li><p> createSemanticGovernancePolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSemanticGovernancePolicy</td>
 *      <td><p> Gets a SemanticGovernancePolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSemanticGovernancePolicy(GetSemanticGovernancePolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSemanticGovernancePolicy(SemanticGovernancePolicyName name)
 *           <li><p> getSemanticGovernancePolicy(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSemanticGovernancePolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSemanticGovernancePolicies</td>
 *      <td><p> Lists SemanticGovernancePolicies in a given location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSemanticGovernancePolicies(ListSemanticGovernancePoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSemanticGovernancePolicies(LocationName parent)
 *           <li><p> listSemanticGovernancePolicies(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSemanticGovernancePoliciesPagedCallable()
 *           <li><p> listSemanticGovernancePoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSemanticGovernancePolicy</td>
 *      <td><p> Updates a SemanticGovernancePolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSemanticGovernancePolicyAsync(UpdateSemanticGovernancePolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateSemanticGovernancePolicyAsync(SemanticGovernancePolicy semanticGovernancePolicy, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSemanticGovernancePolicyOperationCallable()
 *           <li><p> updateSemanticGovernancePolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSemanticGovernancePolicy</td>
 *      <td><p> Deletes a SemanticGovernancePolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSemanticGovernancePolicyAsync(DeleteSemanticGovernancePolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteSemanticGovernancePolicyAsync(SemanticGovernancePolicyName name)
 *           <li><p> deleteSemanticGovernancePolicyAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSemanticGovernancePolicyOperationCallable()
 *           <li><p> deleteSemanticGovernancePolicyCallable()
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
 * <p>This class can be customized by passing in a custom instance of
 * SemanticGovernancePolicyServiceSettings to create(). For example:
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
 * SemanticGovernancePolicyServiceSettings semanticGovernancePolicyServiceSettings =
 *     SemanticGovernancePolicyServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
 *     SemanticGovernancePolicyServiceClient.create(semanticGovernancePolicyServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * semanticGovernancePolicyServiceClient.close();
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
 * SemanticGovernancePolicyServiceSettings semanticGovernancePolicyServiceSettings =
 *     SemanticGovernancePolicyServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
 *     SemanticGovernancePolicyServiceClient.create(semanticGovernancePolicyServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * semanticGovernancePolicyServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class SemanticGovernancePolicyServiceClient implements BackgroundResource {
  private final @Nullable SemanticGovernancePolicyServiceSettings settings;
  private final SemanticGovernancePolicyServiceStub stub;
  private final OperationsClient operationsClient;

  /** Constructs an instance of SemanticGovernancePolicyServiceClient with default settings. */
  public static final SemanticGovernancePolicyServiceClient create() throws IOException {
    return create(SemanticGovernancePolicyServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of SemanticGovernancePolicyServiceClient, using the given settings. The
   * channels are created based on the settings passed in, or defaults for any settings that are not
   * set.
   */
  public static final SemanticGovernancePolicyServiceClient create(
      SemanticGovernancePolicyServiceSettings settings) throws IOException {
    return new SemanticGovernancePolicyServiceClient(settings);
  }

  /**
   * Constructs an instance of SemanticGovernancePolicyServiceClient, using the given stub for
   * making calls. This is for advanced usage - prefer using
   * create(SemanticGovernancePolicyServiceSettings).
   */
  public static final SemanticGovernancePolicyServiceClient create(
      SemanticGovernancePolicyServiceStub stub) {
    return new SemanticGovernancePolicyServiceClient(stub);
  }

  /**
   * Constructs an instance of SemanticGovernancePolicyServiceClient, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected SemanticGovernancePolicyServiceClient(SemanticGovernancePolicyServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub =
        ((SemanticGovernancePolicyServiceStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient = OperationsClient.create(this.stub.getOperationsStub());
  }

  protected SemanticGovernancePolicyServiceClient(SemanticGovernancePolicyServiceStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient = OperationsClient.create(this.stub.getOperationsStub());
  }

  public final @Nullable SemanticGovernancePolicyServiceSettings getSettings() {
    return settings;
  }

  public SemanticGovernancePolicyServiceStub getStub() {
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
   * Creates a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   SemanticGovernancePolicy semanticGovernancePolicy =
   *       SemanticGovernancePolicy.newBuilder().build();
   *   String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient
   *           .createSemanticGovernancePolicyAsync(
   *               parent, semanticGovernancePolicy, semanticGovernancePolicyId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the Location into which to create the
   *     SemanticGovernancePolicy. Format: `projects/{project}/locations/{location}`
   * @param semanticGovernancePolicy Required. The SemanticGovernancePolicy to create.
   * @param semanticGovernancePolicyId Required. The ID to use for the SemanticGovernancePolicy,
   *     which will become the final component of the SemanticGovernancePolicy's resource name.
   *     <p>This value may be up to 63 characters, and valid characters are `[a-z0-9-]`. The first
   *     character cannot be a number or hyphen. The last character must be a letter or a number.
   */
  public final OperationFuture<
          SemanticGovernancePolicy, CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyAsync(
          @Nullable LocationName parent,
          SemanticGovernancePolicy semanticGovernancePolicy,
          String semanticGovernancePolicyId) {
    CreateSemanticGovernancePolicyRequest request =
        CreateSemanticGovernancePolicyRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSemanticGovernancePolicy(semanticGovernancePolicy)
            .setSemanticGovernancePolicyId(semanticGovernancePolicyId)
            .build();
    return createSemanticGovernancePolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   SemanticGovernancePolicy semanticGovernancePolicy =
   *       SemanticGovernancePolicy.newBuilder().build();
   *   String semanticGovernancePolicyId = "semanticGovernancePolicyId1855395413";
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient
   *           .createSemanticGovernancePolicyAsync(
   *               parent, semanticGovernancePolicy, semanticGovernancePolicyId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the Location into which to create the
   *     SemanticGovernancePolicy. Format: `projects/{project}/locations/{location}`
   * @param semanticGovernancePolicy Required. The SemanticGovernancePolicy to create.
   * @param semanticGovernancePolicyId Required. The ID to use for the SemanticGovernancePolicy,
   *     which will become the final component of the SemanticGovernancePolicy's resource name.
   *     <p>This value may be up to 63 characters, and valid characters are `[a-z0-9-]`. The first
   *     character cannot be a number or hyphen. The last character must be a letter or a number.
   */
  public final OperationFuture<
          SemanticGovernancePolicy, CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyAsync(
          String parent,
          SemanticGovernancePolicy semanticGovernancePolicy,
          String semanticGovernancePolicyId) {
    CreateSemanticGovernancePolicyRequest request =
        CreateSemanticGovernancePolicyRequest.newBuilder()
            .setParent(parent)
            .setSemanticGovernancePolicy(semanticGovernancePolicy)
            .setSemanticGovernancePolicyId(semanticGovernancePolicyId)
            .build();
    return createSemanticGovernancePolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   CreateSemanticGovernancePolicyRequest request =
   *       CreateSemanticGovernancePolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setSemanticGovernancePolicyId("semanticGovernancePolicyId1855395413")
   *           .setIgnoreConflicts(true)
   *           .build();
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient.createSemanticGovernancePolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<
          SemanticGovernancePolicy, CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyAsync(CreateSemanticGovernancePolicyRequest request) {
    return createSemanticGovernancePolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createSemanticGovernancePolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}, and keep this client open until the operation
   * completes.
   *
   * <p>Creates a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   CreateSemanticGovernancePolicyRequest request =
   *       CreateSemanticGovernancePolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setSemanticGovernancePolicyId("semanticGovernancePolicyId1855395413")
   *           .setIgnoreConflicts(true)
   *           .build();
   *   OperationFuture<SemanticGovernancePolicy, CreateSemanticGovernancePolicyOperationMetadata>
   *       future =
   *           semanticGovernancePolicyServiceClient
   *               .createSemanticGovernancePolicyOperationCallable()
   *               .futureCall(request);
   *   // Do something.
   *   SemanticGovernancePolicy response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationCallable() {
    return stub.createSemanticGovernancePolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createSemanticGovernancePolicyAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}.
   *
   * <p>Creates a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   CreateSemanticGovernancePolicyRequest request =
   *       CreateSemanticGovernancePolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setSemanticGovernancePolicyId("semanticGovernancePolicyId1855395413")
   *           .setIgnoreConflicts(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       semanticGovernancePolicyServiceClient
   *           .createSemanticGovernancePolicyCallable()
   *           .futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicyCallable() {
    return stub.createSemanticGovernancePolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   SemanticGovernancePolicyName name =
   *       SemanticGovernancePolicyName.of(
   *           "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient.getSemanticGovernancePolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the SemanticGovernancePolicy resource. Format:
   *     `projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SemanticGovernancePolicy getSemanticGovernancePolicy(
      @Nullable SemanticGovernancePolicyName name) {
    GetSemanticGovernancePolicyRequest request =
        GetSemanticGovernancePolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getSemanticGovernancePolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   String name =
   *       SemanticGovernancePolicyName.of("[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *           .toString();
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient.getSemanticGovernancePolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the SemanticGovernancePolicy resource. Format:
   *     `projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SemanticGovernancePolicy getSemanticGovernancePolicy(String name) {
    GetSemanticGovernancePolicyRequest request =
        GetSemanticGovernancePolicyRequest.newBuilder().setName(name).build();
    return getSemanticGovernancePolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetSemanticGovernancePolicyRequest request =
   *       GetSemanticGovernancePolicyRequest.newBuilder()
   *           .setName(
   *               SemanticGovernancePolicyName.of(
   *                       "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *                   .toString())
   *           .build();
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient.getSemanticGovernancePolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SemanticGovernancePolicy getSemanticGovernancePolicy(
      GetSemanticGovernancePolicyRequest request) {
    return getSemanticGovernancePolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getSemanticGovernancePolicy(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SemanticGovernancePolicyServiceSettings}.
   *
   * <p>Gets a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetSemanticGovernancePolicyRequest request =
   *       GetSemanticGovernancePolicyRequest.newBuilder()
   *           .setName(
   *               SemanticGovernancePolicyName.of(
   *                       "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *                   .toString())
   *           .build();
   *   ApiFuture<SemanticGovernancePolicy> future =
   *       semanticGovernancePolicyServiceClient
   *           .getSemanticGovernancePolicyCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SemanticGovernancePolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicyCallable() {
    return stub.getSemanticGovernancePolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists SemanticGovernancePolicies in a given location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (SemanticGovernancePolicy element :
   *       semanticGovernancePolicyServiceClient
   *           .listSemanticGovernancePolicies(parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the Location from which to list the
   *     SemanticGovernancePolicies. Format: `projects/{project}/locations/{location}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSemanticGovernancePoliciesPagedResponse listSemanticGovernancePolicies(
      @Nullable LocationName parent) {
    ListSemanticGovernancePoliciesRequest request =
        ListSemanticGovernancePoliciesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSemanticGovernancePolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists SemanticGovernancePolicies in a given location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (SemanticGovernancePolicy element :
   *       semanticGovernancePolicyServiceClient
   *           .listSemanticGovernancePolicies(parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the Location from which to list the
   *     SemanticGovernancePolicies. Format: `projects/{project}/locations/{location}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSemanticGovernancePoliciesPagedResponse listSemanticGovernancePolicies(
      String parent) {
    ListSemanticGovernancePoliciesRequest request =
        ListSemanticGovernancePoliciesRequest.newBuilder().setParent(parent).build();
    return listSemanticGovernancePolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists SemanticGovernancePolicies in a given location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListSemanticGovernancePoliciesRequest request =
   *       ListSemanticGovernancePoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (SemanticGovernancePolicy element :
   *       semanticGovernancePolicyServiceClient
   *           .listSemanticGovernancePolicies(request)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSemanticGovernancePoliciesPagedResponse listSemanticGovernancePolicies(
      ListSemanticGovernancePoliciesRequest request) {
    return listSemanticGovernancePoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists SemanticGovernancePolicies in a given location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListSemanticGovernancePoliciesRequest request =
   *       ListSemanticGovernancePoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<SemanticGovernancePolicy> future =
   *       semanticGovernancePolicyServiceClient
   *           .listSemanticGovernancePoliciesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (SemanticGovernancePolicy element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesPagedCallable() {
    return stub.listSemanticGovernancePoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSemanticGovernancePolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SemanticGovernancePolicyServiceSettings}.
   *
   * <p>Lists SemanticGovernancePolicies in a given location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListSemanticGovernancePoliciesRequest request =
   *       ListSemanticGovernancePoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListSemanticGovernancePoliciesResponse response =
   *         semanticGovernancePolicyServiceClient
   *             .listSemanticGovernancePoliciesCallable()
   *             .call(request);
   *     for (SemanticGovernancePolicy element : response.getSemanticGovernancePoliciesList()) {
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
  public final UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
      listSemanticGovernancePoliciesCallable() {
    return stub.listSemanticGovernancePoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   SemanticGovernancePolicy semanticGovernancePolicy =
   *       SemanticGovernancePolicy.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient
   *           .updateSemanticGovernancePolicyAsync(semanticGovernancePolicy, updateMask)
   *           .get();
   * }
   * }</pre>
   *
   * @param semanticGovernancePolicy Required. The SemanticGovernancePolicy to update.
   *     <p>The SemanticGovernancePolicy's `name` field is used to identify the
   *     SemanticGovernancePolicy to update. Format:
   *     `projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}`
   * @param updateMask Optional. `update_mask` is used to specify the fields to be overwritten in
   *     the SemanticGovernancePolicy resource by the update. The fields specified in the
   *     `update_mask` are relative to the resource, not the full request. A field will be
   *     overwritten if it is in the mask. If the mask is not present, then all fields that are
   *     populated in the request message will be overwritten. Set the `update_mask` to `&#42;` to
   *     override all fields.
   */
  public final OperationFuture<
          SemanticGovernancePolicy, UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyAsync(
          SemanticGovernancePolicy semanticGovernancePolicy, FieldMask updateMask) {
    UpdateSemanticGovernancePolicyRequest request =
        UpdateSemanticGovernancePolicyRequest.newBuilder()
            .setSemanticGovernancePolicy(semanticGovernancePolicy)
            .setUpdateMask(updateMask)
            .build();
    return updateSemanticGovernancePolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   UpdateSemanticGovernancePolicyRequest request =
   *       UpdateSemanticGovernancePolicyRequest.newBuilder()
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setIgnoreConflicts(true)
   *           .build();
   *   SemanticGovernancePolicy response =
   *       semanticGovernancePolicyServiceClient.updateSemanticGovernancePolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<
          SemanticGovernancePolicy, UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyAsync(UpdateSemanticGovernancePolicyRequest request) {
    return updateSemanticGovernancePolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateSemanticGovernancePolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}, and keep this client open until the operation
   * completes.
   *
   * <p>Updates a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   UpdateSemanticGovernancePolicyRequest request =
   *       UpdateSemanticGovernancePolicyRequest.newBuilder()
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setIgnoreConflicts(true)
   *           .build();
   *   OperationFuture<SemanticGovernancePolicy, UpdateSemanticGovernancePolicyOperationMetadata>
   *       future =
   *           semanticGovernancePolicyServiceClient
   *               .updateSemanticGovernancePolicyOperationCallable()
   *               .futureCall(request);
   *   // Do something.
   *   SemanticGovernancePolicy response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationCallable() {
    return stub.updateSemanticGovernancePolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateSemanticGovernancePolicyAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}.
   *
   * <p>Updates a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   UpdateSemanticGovernancePolicyRequest request =
   *       UpdateSemanticGovernancePolicyRequest.newBuilder()
   *           .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setIgnoreConflicts(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       semanticGovernancePolicyServiceClient
   *           .updateSemanticGovernancePolicyCallable()
   *           .futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicyCallable() {
    return stub.updateSemanticGovernancePolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   SemanticGovernancePolicyName name =
   *       SemanticGovernancePolicyName.of(
   *           "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]");
   *   semanticGovernancePolicyServiceClient.deleteSemanticGovernancePolicyAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the SemanticGovernancePolicy resource to be deleted. Format:
   *     `projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}`
   */
  public final OperationFuture<Empty, DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyAsync(@Nullable SemanticGovernancePolicyName name) {
    DeleteSemanticGovernancePolicyRequest request =
        DeleteSemanticGovernancePolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteSemanticGovernancePolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   String name =
   *       SemanticGovernancePolicyName.of("[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *           .toString();
   *   semanticGovernancePolicyServiceClient.deleteSemanticGovernancePolicyAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the SemanticGovernancePolicy resource to be deleted. Format:
   *     `projects/{project}/locations/{location}/semanticGovernancePolicies/{semantic_governance_policy}`
   */
  public final OperationFuture<Empty, DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyAsync(String name) {
    DeleteSemanticGovernancePolicyRequest request =
        DeleteSemanticGovernancePolicyRequest.newBuilder().setName(name).build();
    return deleteSemanticGovernancePolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a SemanticGovernancePolicy.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   DeleteSemanticGovernancePolicyRequest request =
   *       DeleteSemanticGovernancePolicyRequest.newBuilder()
   *           .setName(
   *               SemanticGovernancePolicyName.of(
   *                       "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .build();
   *   semanticGovernancePolicyServiceClient.deleteSemanticGovernancePolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyAsync(DeleteSemanticGovernancePolicyRequest request) {
    return deleteSemanticGovernancePolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteSemanticGovernancePolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}, and keep this client open until the operation
   * completes.
   *
   * <p>Deletes a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   DeleteSemanticGovernancePolicyRequest request =
   *       DeleteSemanticGovernancePolicyRequest.newBuilder()
   *           .setName(
   *               SemanticGovernancePolicyName.of(
   *                       "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, DeleteSemanticGovernancePolicyOperationMetadata> future =
   *       semanticGovernancePolicyServiceClient
   *           .deleteSemanticGovernancePolicyOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationCallable() {
    return stub.deleteSemanticGovernancePolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteSemanticGovernancePolicyAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SemanticGovernancePolicyServiceSettings}.
   *
   * <p>Deletes a SemanticGovernancePolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   DeleteSemanticGovernancePolicyRequest request =
   *       DeleteSemanticGovernancePolicyRequest.newBuilder()
   *           .setName(
   *               SemanticGovernancePolicyName.of(
   *                       "[PROJECT]", "[LOCATION]", "[SEMANTIC_GOVERNANCE_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future =
   *       semanticGovernancePolicyServiceClient
   *           .deleteSemanticGovernancePolicyCallable()
   *           .futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicyCallable() {
    return stub.deleteSemanticGovernancePolicyCallable();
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Location element :
   *       semanticGovernancePolicyServiceClient.listLocations(request).iterateAll()) {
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Location> future =
   *       semanticGovernancePolicyServiceClient.listLocationsPagedCallable().futureCall(request);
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
   * {@link SemanticGovernancePolicyServiceSettings}.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLocationsResponse response =
   *         semanticGovernancePolicyServiceClient.listLocationsCallable().call(request);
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   Location response = semanticGovernancePolicyServiceClient.getLocation(request);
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
   * or timeouts</a> through {@link SemanticGovernancePolicyServiceSettings}.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Location> future =
   *       semanticGovernancePolicyServiceClient.getLocationCallable().futureCall(request);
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = semanticGovernancePolicyServiceClient.setIamPolicy(request);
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
   * or timeouts</a> through {@link SemanticGovernancePolicyServiceSettings}.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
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
   *       semanticGovernancePolicyServiceClient.setIamPolicyCallable().futureCall(request);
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = semanticGovernancePolicyServiceClient.getIamPolicy(request);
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
   * or timeouts</a> through {@link SemanticGovernancePolicyServiceSettings}.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future =
   *       semanticGovernancePolicyServiceClient.getIamPolicyCallable().futureCall(request);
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response =
   *       semanticGovernancePolicyServiceClient.testIamPermissions(request);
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
   * {@link SemanticGovernancePolicyServiceSettings}.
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
   * try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
   *     SemanticGovernancePolicyServiceClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               EndpointName.ofProjectLocationEndpointName(
   *                       "[PROJECT]", "[LOCATION]", "[ENDPOINT]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       semanticGovernancePolicyServiceClient.testIamPermissionsCallable().futureCall(request);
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

  public static class ListSemanticGovernancePoliciesPagedResponse
      extends AbstractPagedListResponse<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          SemanticGovernancePolicy,
          ListSemanticGovernancePoliciesPage,
          ListSemanticGovernancePoliciesFixedSizeCollection> {

    public static ApiFuture<ListSemanticGovernancePoliciesPagedResponse> createAsync(
        PageContext<
                ListSemanticGovernancePoliciesRequest,
                ListSemanticGovernancePoliciesResponse,
                SemanticGovernancePolicy>
            context,
        ApiFuture<ListSemanticGovernancePoliciesResponse> futureResponse) {
      ApiFuture<ListSemanticGovernancePoliciesPage> futurePage =
          ListSemanticGovernancePoliciesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSemanticGovernancePoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSemanticGovernancePoliciesPagedResponse(ListSemanticGovernancePoliciesPage page) {
      super(page, ListSemanticGovernancePoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSemanticGovernancePoliciesPage
      extends AbstractPage<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          SemanticGovernancePolicy,
          ListSemanticGovernancePoliciesPage> {

    private ListSemanticGovernancePoliciesPage(
        @Nullable
            PageContext<
                ListSemanticGovernancePoliciesRequest,
                ListSemanticGovernancePoliciesResponse,
                SemanticGovernancePolicy>
            context,
        @Nullable ListSemanticGovernancePoliciesResponse response) {
      super(context, response);
    }

    private static ListSemanticGovernancePoliciesPage createEmptyPage() {
      return new ListSemanticGovernancePoliciesPage(null, null);
    }

    @Override
    protected ListSemanticGovernancePoliciesPage createPage(
        @Nullable
            PageContext<
                ListSemanticGovernancePoliciesRequest,
                ListSemanticGovernancePoliciesResponse,
                SemanticGovernancePolicy>
            context,
        @Nullable ListSemanticGovernancePoliciesResponse response) {
      return new ListSemanticGovernancePoliciesPage(context, response);
    }

    @Override
    public ApiFuture<ListSemanticGovernancePoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                ListSemanticGovernancePoliciesRequest,
                ListSemanticGovernancePoliciesResponse,
                SemanticGovernancePolicy>
            context,
        ApiFuture<ListSemanticGovernancePoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSemanticGovernancePoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSemanticGovernancePoliciesRequest,
          ListSemanticGovernancePoliciesResponse,
          SemanticGovernancePolicy,
          ListSemanticGovernancePoliciesPage,
          ListSemanticGovernancePoliciesFixedSizeCollection> {

    private ListSemanticGovernancePoliciesFixedSizeCollection(
        @Nullable List<ListSemanticGovernancePoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSemanticGovernancePoliciesFixedSizeCollection createEmptyCollection() {
      return new ListSemanticGovernancePoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSemanticGovernancePoliciesFixedSizeCollection createCollection(
        @Nullable List<ListSemanticGovernancePoliciesPage> pages, int collectionSize) {
      return new ListSemanticGovernancePoliciesFixedSizeCollection(pages, collectionSize);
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

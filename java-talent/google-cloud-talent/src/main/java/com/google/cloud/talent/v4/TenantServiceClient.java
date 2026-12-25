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

package com.google.cloud.talent.v4;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.talent.v4.stub.TenantServiceStub;
import com.google.cloud.talent.v4.stub.TenantServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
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
 * Service Description: A service that handles tenant management, including CRUD and enumeration.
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
 * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
 *   ProjectName parent = ProjectName.of("[PROJECT]");
 *   Tenant tenant = Tenant.newBuilder().build();
 *   Tenant response = tenantServiceClient.createTenant(parent, tenant);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the TenantServiceClient object to clean up resources such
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
 *      <td><p> CreateTenant</td>
 *      <td><p> Creates a new tenant entity.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createTenant(CreateTenantRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createTenant(ProjectName parent, Tenant tenant)
 *           <li><p> createTenant(String parent, Tenant tenant)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createTenantCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetTenant</td>
 *      <td><p> Retrieves specified tenant.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getTenant(GetTenantRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getTenant(TenantName name)
 *           <li><p> getTenant(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getTenantCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateTenant</td>
 *      <td><p> Updates specified tenant.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateTenant(UpdateTenantRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateTenant(Tenant tenant, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateTenantCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteTenant</td>
 *      <td><p> Deletes specified tenant.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteTenant(DeleteTenantRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteTenant(TenantName name)
 *           <li><p> deleteTenant(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteTenantCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListTenants</td>
 *      <td><p> Lists all tenants associated with the project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listTenants(ListTenantsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listTenants(ProjectName parent)
 *           <li><p> listTenants(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listTenantsPagedCallable()
 *           <li><p> listTenantsCallable()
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
 * <p>This class can be customized by passing in a custom instance of TenantServiceSettings to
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
 * TenantServiceSettings tenantServiceSettings =
 *     TenantServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * TenantServiceClient tenantServiceClient = TenantServiceClient.create(tenantServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * tenantServiceClient.close();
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
 * TenantServiceSettings tenantServiceSettings =
 *     TenantServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * TenantServiceClient tenantServiceClient = TenantServiceClient.create(tenantServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * tenantServiceClient.close();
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
 * TenantServiceSettings tenantServiceSettings =
 *     TenantServiceSettings.newHttpJsonBuilder().build();
 * TenantServiceClient tenantServiceClient = TenantServiceClient.create(tenantServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * tenantServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class TenantServiceClient implements BackgroundResource {
  private final @Nullable TenantServiceSettings settings;
  private final TenantServiceStub stub;

  /** Constructs an instance of TenantServiceClient with default settings. */
  public static final TenantServiceClient create() throws IOException {
    return create(TenantServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of TenantServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final TenantServiceClient create(TenantServiceSettings settings)
      throws IOException {
    return new TenantServiceClient(settings);
  }

  /**
   * Constructs an instance of TenantServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(TenantServiceSettings).
   */
  public static final TenantServiceClient create(TenantServiceStub stub) {
    return new TenantServiceClient(stub);
  }

  /**
   * Constructs an instance of TenantServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected TenantServiceClient(TenantServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((TenantServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected TenantServiceClient(TenantServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable TenantServiceSettings getSettings() {
    return settings;
  }

  public TenantServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new tenant entity.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   Tenant tenant = Tenant.newBuilder().build();
   *   Tenant response = tenantServiceClient.createTenant(parent, tenant);
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the project under which the tenant is created.
   *     <p>The format is "projects/{project_id}", for example, "projects/foo".
   * @param tenant Required. The tenant to be created.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant createTenant(@Nullable ProjectName parent, Tenant tenant) {
    CreateTenantRequest request =
        CreateTenantRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setTenant(tenant)
            .build();
    return createTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new tenant entity.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   Tenant tenant = Tenant.newBuilder().build();
   *   Tenant response = tenantServiceClient.createTenant(parent, tenant);
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the project under which the tenant is created.
   *     <p>The format is "projects/{project_id}", for example, "projects/foo".
   * @param tenant Required. The tenant to be created.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant createTenant(String parent, Tenant tenant) {
    CreateTenantRequest request =
        CreateTenantRequest.newBuilder().setParent(parent).setTenant(tenant).build();
    return createTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new tenant entity.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   CreateTenantRequest request =
   *       CreateTenantRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setTenant(Tenant.newBuilder().build())
   *           .build();
   *   Tenant response = tenantServiceClient.createTenant(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant createTenant(CreateTenantRequest request) {
    return createTenantCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createTenant(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link TenantServiceSettings}.
   *
   * <p>Creates a new tenant entity.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   CreateTenantRequest request =
   *       CreateTenantRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setTenant(Tenant.newBuilder().build())
   *           .build();
   *   ApiFuture<Tenant> future = tenantServiceClient.createTenantCallable().futureCall(request);
   *   // Do something.
   *   Tenant response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateTenantRequest, Tenant> createTenantCallable() {
    return stub.createTenantCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   TenantName name = TenantName.of("[PROJECT]", "[TENANT]");
   *   Tenant response = tenantServiceClient.getTenant(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the tenant to be retrieved.
   *     <p>The format is "projects/{project_id}/tenants/{tenant_id}", for example,
   *     "projects/foo/tenants/bar".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant getTenant(@Nullable TenantName name) {
    GetTenantRequest request =
        GetTenantRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   String name = TenantName.of("[PROJECT]", "[TENANT]").toString();
   *   Tenant response = tenantServiceClient.getTenant(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the tenant to be retrieved.
   *     <p>The format is "projects/{project_id}/tenants/{tenant_id}", for example,
   *     "projects/foo/tenants/bar".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant getTenant(String name) {
    GetTenantRequest request = GetTenantRequest.newBuilder().setName(name).build();
    return getTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   GetTenantRequest request =
   *       GetTenantRequest.newBuilder()
   *           .setName(TenantName.of("[PROJECT]", "[TENANT]").toString())
   *           .build();
   *   Tenant response = tenantServiceClient.getTenant(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant getTenant(GetTenantRequest request) {
    return getTenantCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getTenant(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link TenantServiceSettings}.
   *
   * <p>Retrieves specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   GetTenantRequest request =
   *       GetTenantRequest.newBuilder()
   *           .setName(TenantName.of("[PROJECT]", "[TENANT]").toString())
   *           .build();
   *   ApiFuture<Tenant> future = tenantServiceClient.getTenantCallable().futureCall(request);
   *   // Do something.
   *   Tenant response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetTenantRequest, Tenant> getTenantCallable() {
    return stub.getTenantCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   Tenant tenant = Tenant.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Tenant response = tenantServiceClient.updateTenant(tenant, updateMask);
   * }
   * }</pre>
   *
   * @param tenant Required. The tenant resource to replace the current resource in the system.
   * @param updateMask Strongly recommended for the best service experience.
   *     <p>If [update_mask][google.cloud.talent.v4.UpdateTenantRequest.update_mask] is provided,
   *     only the specified fields in [tenant][google.cloud.talent.v4.UpdateTenantRequest.tenant]
   *     are updated. Otherwise all the fields are updated.
   *     <p>A field mask to specify the tenant fields to be updated. Only top level fields of
   *     [Tenant][google.cloud.talent.v4.Tenant] are supported.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant updateTenant(Tenant tenant, FieldMask updateMask) {
    UpdateTenantRequest request =
        UpdateTenantRequest.newBuilder().setTenant(tenant).setUpdateMask(updateMask).build();
    return updateTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   UpdateTenantRequest request =
   *       UpdateTenantRequest.newBuilder()
   *           .setTenant(Tenant.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Tenant response = tenantServiceClient.updateTenant(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Tenant updateTenant(UpdateTenantRequest request) {
    return updateTenantCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateTenant(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link TenantServiceSettings}.
   *
   * <p>Updates specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   UpdateTenantRequest request =
   *       UpdateTenantRequest.newBuilder()
   *           .setTenant(Tenant.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Tenant> future = tenantServiceClient.updateTenantCallable().futureCall(request);
   *   // Do something.
   *   Tenant response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateTenantRequest, Tenant> updateTenantCallable() {
    return stub.updateTenantCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   TenantName name = TenantName.of("[PROJECT]", "[TENANT]");
   *   tenantServiceClient.deleteTenant(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the tenant to be deleted.
   *     <p>The format is "projects/{project_id}/tenants/{tenant_id}", for example,
   *     "projects/foo/tenants/bar".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteTenant(@Nullable TenantName name) {
    DeleteTenantRequest request =
        DeleteTenantRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   String name = TenantName.of("[PROJECT]", "[TENANT]").toString();
   *   tenantServiceClient.deleteTenant(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the tenant to be deleted.
   *     <p>The format is "projects/{project_id}/tenants/{tenant_id}", for example,
   *     "projects/foo/tenants/bar".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteTenant(String name) {
    DeleteTenantRequest request = DeleteTenantRequest.newBuilder().setName(name).build();
    deleteTenant(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   DeleteTenantRequest request =
   *       DeleteTenantRequest.newBuilder()
   *           .setName(TenantName.of("[PROJECT]", "[TENANT]").toString())
   *           .build();
   *   tenantServiceClient.deleteTenant(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteTenant(DeleteTenantRequest request) {
    deleteTenantCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteTenant(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link TenantServiceSettings}.
   *
   * <p>Deletes specified tenant.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   DeleteTenantRequest request =
   *       DeleteTenantRequest.newBuilder()
   *           .setName(TenantName.of("[PROJECT]", "[TENANT]").toString())
   *           .build();
   *   ApiFuture<Empty> future = tenantServiceClient.deleteTenantCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteTenantRequest, Empty> deleteTenantCallable() {
    return stub.deleteTenantCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all tenants associated with the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   for (Tenant element : tenantServiceClient.listTenants(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the project under which the tenant is created.
   *     <p>The format is "projects/{project_id}", for example, "projects/foo".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListTenantsPagedResponse listTenants(@Nullable ProjectName parent) {
    ListTenantsRequest request =
        ListTenantsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listTenants(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all tenants associated with the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   for (Tenant element : tenantServiceClient.listTenants(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Resource name of the project under which the tenant is created.
   *     <p>The format is "projects/{project_id}", for example, "projects/foo".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListTenantsPagedResponse listTenants(String parent) {
    ListTenantsRequest request = ListTenantsRequest.newBuilder().setParent(parent).build();
    return listTenants(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all tenants associated with the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   ListTenantsRequest request =
   *       ListTenantsRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   for (Tenant element : tenantServiceClient.listTenants(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListTenantsPagedResponse listTenants(ListTenantsRequest request) {
    return listTenantsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all tenants associated with the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   ListTenantsRequest request =
   *       ListTenantsRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   ApiFuture<Tenant> future = tenantServiceClient.listTenantsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Tenant element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListTenantsRequest, ListTenantsPagedResponse>
      listTenantsPagedCallable() {
    return stub.listTenantsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listTenants(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link TenantServiceSettings}.
   *
   * <p>Lists all tenants associated with the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (TenantServiceClient tenantServiceClient = TenantServiceClient.create()) {
   *   ListTenantsRequest request =
   *       ListTenantsRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   while (true) {
   *     ListTenantsResponse response = tenantServiceClient.listTenantsCallable().call(request);
   *     for (Tenant element : response.getTenantsList()) {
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
  public final UnaryCallable<ListTenantsRequest, ListTenantsResponse> listTenantsCallable() {
    return stub.listTenantsCallable();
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

  public static class ListTenantsPagedResponse
      extends AbstractPagedListResponse<
          ListTenantsRequest,
          ListTenantsResponse,
          Tenant,
          ListTenantsPage,
          ListTenantsFixedSizeCollection> {

    public static ApiFuture<ListTenantsPagedResponse> createAsync(
        PageContext<ListTenantsRequest, ListTenantsResponse, Tenant> context,
        ApiFuture<ListTenantsResponse> futureResponse) {
      ApiFuture<ListTenantsPage> futurePage =
          ListTenantsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListTenantsPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListTenantsPagedResponse(ListTenantsPage page) {
      super(page, ListTenantsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListTenantsPage
      extends AbstractPage<ListTenantsRequest, ListTenantsResponse, Tenant, ListTenantsPage> {

    private ListTenantsPage(
        @Nullable PageContext<ListTenantsRequest, ListTenantsResponse, Tenant> context,
        @Nullable ListTenantsResponse response) {
      super(context, response);
    }

    private static ListTenantsPage createEmptyPage() {
      return new ListTenantsPage(null, null);
    }

    @Override
    protected ListTenantsPage createPage(
        @Nullable PageContext<ListTenantsRequest, ListTenantsResponse, Tenant> context,
        @Nullable ListTenantsResponse response) {
      return new ListTenantsPage(context, response);
    }

    @Override
    public ApiFuture<ListTenantsPage> createPageAsync(
        @Nullable PageContext<ListTenantsRequest, ListTenantsResponse, Tenant> context,
        ApiFuture<ListTenantsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListTenantsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListTenantsRequest,
          ListTenantsResponse,
          Tenant,
          ListTenantsPage,
          ListTenantsFixedSizeCollection> {

    private ListTenantsFixedSizeCollection(
        @Nullable List<ListTenantsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListTenantsFixedSizeCollection createEmptyCollection() {
      return new ListTenantsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListTenantsFixedSizeCollection createCollection(
        @Nullable List<ListTenantsPage> pages, int collectionSize) {
      return new ListTenantsFixedSizeCollection(pages, collectionSize);
    }
  }
}

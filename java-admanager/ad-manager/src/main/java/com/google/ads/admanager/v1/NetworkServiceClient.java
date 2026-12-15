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

import com.google.ads.admanager.v1.stub.NetworkServiceStub;
import com.google.ads.admanager.v1.stub.NetworkServiceStubSettings;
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
 * Service Description: Provides methods for handling `Network` objects.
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
 * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
 *   NetworkName name = NetworkName.of("[NETWORK_CODE]");
 *   Network response = networkServiceClient.getNetwork(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the NetworkServiceClient object to clean up resources such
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
 *      <td><p> GetNetwork</td>
 *      <td><p> Retrieves a `Network` object.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getNetwork(GetNetworkRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getNetwork(NetworkName name)
 *           <li><p> getNetwork(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getNetworkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListNetworks</td>
 *      <td><p> Retrieves all the networks the current user has access to.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listNetworks(ListNetworksRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listNetworksPagedCallable()
 *           <li><p> listNetworksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateNetwork</td>
 *      <td><p> Updates a `Network` object. Currently, only the network display name can be updated.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateNetwork(UpdateNetworkRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateNetwork(Network network, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateNetworkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ProvisionTestNetwork</td>
 *      <td><p> Provisions a test network associated with the current user. Only one test network can be provisioned per user.
 * <p>  Before the test network can be used, you must complete setup in the Ad Manager UI. If the test network's owner is a service account, you must add a non-service account user by calling UserService.CreateUser.
 * <p>  Test networks are limited in the following ways:
 * <p>    &#42; Test networks have a maximum of 10,000 objects per entity type.   &#42; Test networks cannot serve ads.   &#42; Reports on serving data have zero rows.   &#42; Forecast service results contain mock data.   &#42; Test networks do not have Ad Manager 360 or premium features enabled.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> provisionTestNetwork(ProvisionTestNetworkRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> provisionTestNetworkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetDefaultThirdPartyDataDeclaration</td>
 *      <td><p> Returns the [DefaultThirdPartyDataDeclaration][google.ads.admanager.v1.DefaultThirdPartyDataDeclaration] for this network.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getDefaultThirdPartyDataDeclaration(GetDefaultThirdPartyDataDeclarationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getDefaultThirdPartyDataDeclaration(DefaultThirdPartyDataDeclarationName name)
 *           <li><p> getDefaultThirdPartyDataDeclaration(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getDefaultThirdPartyDataDeclarationCallable()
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
 * <p>This class can be customized by passing in a custom instance of NetworkServiceSettings to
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
 * NetworkServiceSettings networkServiceSettings =
 *     NetworkServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * NetworkServiceClient networkServiceClient = NetworkServiceClient.create(networkServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * networkServiceClient.close();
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
 * NetworkServiceSettings networkServiceSettings =
 *     NetworkServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * NetworkServiceClient networkServiceClient = NetworkServiceClient.create(networkServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * networkServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class NetworkServiceClient implements BackgroundResource {
  private final @Nullable NetworkServiceSettings settings;
  private final NetworkServiceStub stub;

  /** Constructs an instance of NetworkServiceClient with default settings. */
  public static final NetworkServiceClient create() throws IOException {
    return create(NetworkServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of NetworkServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final NetworkServiceClient create(NetworkServiceSettings settings)
      throws IOException {
    return new NetworkServiceClient(settings);
  }

  /**
   * Constructs an instance of NetworkServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(NetworkServiceSettings).
   */
  public static final NetworkServiceClient create(NetworkServiceStub stub) {
    return new NetworkServiceClient(stub);
  }

  /**
   * Constructs an instance of NetworkServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected NetworkServiceClient(NetworkServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((NetworkServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected NetworkServiceClient(NetworkServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable NetworkServiceSettings getSettings() {
    return settings;
  }

  public NetworkServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Network` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   NetworkName name = NetworkName.of("[NETWORK_CODE]");
   *   Network response = networkServiceClient.getNetwork(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of Network. Format: networks/{network_code}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network getNetwork(@Nullable NetworkName name) {
    GetNetworkRequest request =
        GetNetworkRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getNetwork(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Network` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   String name = NetworkName.of("[NETWORK_CODE]").toString();
   *   Network response = networkServiceClient.getNetwork(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of Network. Format: networks/{network_code}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network getNetwork(String name) {
    GetNetworkRequest request = GetNetworkRequest.newBuilder().setName(name).build();
    return getNetwork(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `Network` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   GetNetworkRequest request =
   *       GetNetworkRequest.newBuilder()
   *           .setName(NetworkName.of("[NETWORK_CODE]").toString())
   *           .build();
   *   Network response = networkServiceClient.getNetwork(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network getNetwork(GetNetworkRequest request) {
    return getNetworkCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getNetwork(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link NetworkServiceSettings}.
   *
   * <p>Retrieves a `Network` object.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   GetNetworkRequest request =
   *       GetNetworkRequest.newBuilder()
   *           .setName(NetworkName.of("[NETWORK_CODE]").toString())
   *           .build();
   *   ApiFuture<Network> future = networkServiceClient.getNetworkCallable().futureCall(request);
   *   // Do something.
   *   Network response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetNetworkRequest, Network> getNetworkCallable() {
    return stub.getNetworkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves all the networks the current user has access to.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   ListNetworksRequest request =
   *       ListNetworksRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSkip(3532159)
   *           .build();
   *   for (Network element : networkServiceClient.listNetworks(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListNetworksPagedResponse listNetworks(ListNetworksRequest request) {
    return listNetworksPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves all the networks the current user has access to.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   ListNetworksRequest request =
   *       ListNetworksRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSkip(3532159)
   *           .build();
   *   ApiFuture<Network> future =
   *       networkServiceClient.listNetworksPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Network element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListNetworksRequest, ListNetworksPagedResponse>
      listNetworksPagedCallable() {
    return stub.listNetworksPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listNetworks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link NetworkServiceSettings}.
   *
   * <p>Retrieves all the networks the current user has access to.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   ListNetworksRequest request =
   *       ListNetworksRequest.newBuilder()
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSkip(3532159)
   *           .build();
   *   while (true) {
   *     ListNetworksResponse response = networkServiceClient.listNetworksCallable().call(request);
   *     for (Network element : response.getNetworksList()) {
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
  public final UnaryCallable<ListNetworksRequest, ListNetworksResponse> listNetworksCallable() {
    return stub.listNetworksCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a `Network` object. Currently, only the network display name can be updated.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   Network network = Network.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Network response = networkServiceClient.updateNetwork(network, updateMask);
   * }
   * }</pre>
   *
   * @param network Required. The `Network` to update.
   *     <p>The `Network`'s `name` is used to identify the `Network` to update.
   * @param updateMask Optional. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network updateNetwork(Network network, FieldMask updateMask) {
    UpdateNetworkRequest request =
        UpdateNetworkRequest.newBuilder().setNetwork(network).setUpdateMask(updateMask).build();
    return updateNetwork(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a `Network` object. Currently, only the network display name can be updated.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   UpdateNetworkRequest request =
   *       UpdateNetworkRequest.newBuilder()
   *           .setNetwork(Network.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Network response = networkServiceClient.updateNetwork(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network updateNetwork(UpdateNetworkRequest request) {
    return updateNetworkCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateNetwork(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link NetworkServiceSettings}.
   *
   * <p>Updates a `Network` object. Currently, only the network display name can be updated.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   UpdateNetworkRequest request =
   *       UpdateNetworkRequest.newBuilder()
   *           .setNetwork(Network.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Network> future = networkServiceClient.updateNetworkCallable().futureCall(request);
   *   // Do something.
   *   Network response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateNetworkRequest, Network> updateNetworkCallable() {
    return stub.updateNetworkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Provisions a test network associated with the current user. Only one test network can be
   * provisioned per user.
   *
   * <p>Before the test network can be used, you must complete setup in the Ad Manager UI. If the
   * test network's owner is a service account, you must add a non-service account user by calling
   * UserService.CreateUser.
   *
   * <p>Test networks are limited in the following ways:
   *
   * <p>&#42; Test networks have a maximum of 10,000 objects per entity type. &#42; Test networks
   * cannot serve ads. &#42; Reports on serving data have zero rows. &#42; Forecast service results
   * contain mock data. &#42; Test networks do not have Ad Manager 360 or premium features enabled.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   ProvisionTestNetworkRequest request = ProvisionTestNetworkRequest.newBuilder().build();
   *   Network response = networkServiceClient.provisionTestNetwork(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Network provisionTestNetwork(ProvisionTestNetworkRequest request) {
    return provisionTestNetworkCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code provisionTestNetwork(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link NetworkServiceSettings}.
   *
   * <p>Provisions a test network associated with the current user. Only one test network can be
   * provisioned per user.
   *
   * <p>Before the test network can be used, you must complete setup in the Ad Manager UI. If the
   * test network's owner is a service account, you must add a non-service account user by calling
   * UserService.CreateUser.
   *
   * <p>Test networks are limited in the following ways:
   *
   * <p>&#42; Test networks have a maximum of 10,000 objects per entity type. &#42; Test networks
   * cannot serve ads. &#42; Reports on serving data have zero rows. &#42; Forecast service results
   * contain mock data. &#42; Test networks do not have Ad Manager 360 or premium features enabled.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   ProvisionTestNetworkRequest request = ProvisionTestNetworkRequest.newBuilder().build();
   *   ApiFuture<Network> future =
   *       networkServiceClient.provisionTestNetworkCallable().futureCall(request);
   *   // Do something.
   *   Network response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ProvisionTestNetworkRequest, Network> provisionTestNetworkCallable() {
    return stub.provisionTestNetworkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the
   * [DefaultThirdPartyDataDeclaration][google.ads.admanager.v1.DefaultThirdPartyDataDeclaration]
   * for this network.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   DefaultThirdPartyDataDeclarationName name =
   *       DefaultThirdPartyDataDeclarationName.of("[NETWORK_CODE]");
   *   DefaultThirdPartyDataDeclaration response =
   *       networkServiceClient.getDefaultThirdPartyDataDeclaration(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of DefaultThirdPartyDataDeclaration. Format:
   *     networks/{network_code}/defaultThirdPartyDataDeclaration
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DefaultThirdPartyDataDeclaration getDefaultThirdPartyDataDeclaration(
      @Nullable DefaultThirdPartyDataDeclarationName name) {
    GetDefaultThirdPartyDataDeclarationRequest request =
        GetDefaultThirdPartyDataDeclarationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getDefaultThirdPartyDataDeclaration(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the
   * [DefaultThirdPartyDataDeclaration][google.ads.admanager.v1.DefaultThirdPartyDataDeclaration]
   * for this network.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   String name = DefaultThirdPartyDataDeclarationName.of("[NETWORK_CODE]").toString();
   *   DefaultThirdPartyDataDeclaration response =
   *       networkServiceClient.getDefaultThirdPartyDataDeclaration(name);
   * }
   * }</pre>
   *
   * @param name Required. Resource name of DefaultThirdPartyDataDeclaration. Format:
   *     networks/{network_code}/defaultThirdPartyDataDeclaration
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DefaultThirdPartyDataDeclaration getDefaultThirdPartyDataDeclaration(String name) {
    GetDefaultThirdPartyDataDeclarationRequest request =
        GetDefaultThirdPartyDataDeclarationRequest.newBuilder().setName(name).build();
    return getDefaultThirdPartyDataDeclaration(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the
   * [DefaultThirdPartyDataDeclaration][google.ads.admanager.v1.DefaultThirdPartyDataDeclaration]
   * for this network.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   GetDefaultThirdPartyDataDeclarationRequest request =
   *       GetDefaultThirdPartyDataDeclarationRequest.newBuilder()
   *           .setName(DefaultThirdPartyDataDeclarationName.of("[NETWORK_CODE]").toString())
   *           .build();
   *   DefaultThirdPartyDataDeclaration response =
   *       networkServiceClient.getDefaultThirdPartyDataDeclaration(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DefaultThirdPartyDataDeclaration getDefaultThirdPartyDataDeclaration(
      GetDefaultThirdPartyDataDeclarationRequest request) {
    return getDefaultThirdPartyDataDeclarationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getDefaultThirdPartyDataDeclaration(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link NetworkServiceSettings}.
   *
   * <p>Returns the
   * [DefaultThirdPartyDataDeclaration][google.ads.admanager.v1.DefaultThirdPartyDataDeclaration]
   * for this network.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
   *   GetDefaultThirdPartyDataDeclarationRequest request =
   *       GetDefaultThirdPartyDataDeclarationRequest.newBuilder()
   *           .setName(DefaultThirdPartyDataDeclarationName.of("[NETWORK_CODE]").toString())
   *           .build();
   *   ApiFuture<DefaultThirdPartyDataDeclaration> future =
   *       networkServiceClient.getDefaultThirdPartyDataDeclarationCallable().futureCall(request);
   *   // Do something.
   *   DefaultThirdPartyDataDeclaration response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          GetDefaultThirdPartyDataDeclarationRequest, DefaultThirdPartyDataDeclaration>
      getDefaultThirdPartyDataDeclarationCallable() {
    return stub.getDefaultThirdPartyDataDeclarationCallable();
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

  public static class ListNetworksPagedResponse
      extends AbstractPagedListResponse<
          ListNetworksRequest,
          ListNetworksResponse,
          Network,
          ListNetworksPage,
          ListNetworksFixedSizeCollection> {

    public static ApiFuture<ListNetworksPagedResponse> createAsync(
        PageContext<ListNetworksRequest, ListNetworksResponse, Network> context,
        ApiFuture<ListNetworksResponse> futureResponse) {
      ApiFuture<ListNetworksPage> futurePage =
          ListNetworksPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListNetworksPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListNetworksPagedResponse(ListNetworksPage page) {
      super(page, ListNetworksFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListNetworksPage
      extends AbstractPage<ListNetworksRequest, ListNetworksResponse, Network, ListNetworksPage> {

    private ListNetworksPage(
        @Nullable PageContext<ListNetworksRequest, ListNetworksResponse, Network> context,
        @Nullable ListNetworksResponse response) {
      super(context, response);
    }

    private static ListNetworksPage createEmptyPage() {
      return new ListNetworksPage(null, null);
    }

    @Override
    protected ListNetworksPage createPage(
        @Nullable PageContext<ListNetworksRequest, ListNetworksResponse, Network> context,
        @Nullable ListNetworksResponse response) {
      return new ListNetworksPage(context, response);
    }

    @Override
    public ApiFuture<ListNetworksPage> createPageAsync(
        @Nullable PageContext<ListNetworksRequest, ListNetworksResponse, Network> context,
        ApiFuture<ListNetworksResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListNetworksFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListNetworksRequest,
          ListNetworksResponse,
          Network,
          ListNetworksPage,
          ListNetworksFixedSizeCollection> {

    private ListNetworksFixedSizeCollection(
        @Nullable List<ListNetworksPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListNetworksFixedSizeCollection createEmptyCollection() {
      return new ListNetworksFixedSizeCollection(null, 0);
    }

    @Override
    protected ListNetworksFixedSizeCollection createCollection(
        @Nullable List<ListNetworksPage> pages, int collectionSize) {
      return new ListNetworksFixedSizeCollection(pages, collectionSize);
    }
  }
}

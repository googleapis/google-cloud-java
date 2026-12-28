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

package com.google.cloud.gkemulticloud.v1;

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
import com.google.cloud.gkemulticloud.v1.stub.AwsClustersStub;
import com.google.cloud.gkemulticloud.v1.stub.AwsClustersStubSettings;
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
 * Service Description: The AwsClusters API provides a single centrally managed service to create
 * and manage Anthos clusters that run on AWS infrastructure.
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
 * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
 *   AwsClusterName name = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]");
 *   AwsCluster response = awsClustersClient.getAwsCluster(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AwsClustersClient object to clean up resources such as
 * threads. In the example above, try-with-resources is used, which automatically calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAwsCluster</td>
 *      <td><p> Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given Google Cloud Platform project and region.
 * <p>  If successful, the response contains a newly created [Operation][google.longrunning.Operation] resource that can be described to track the status of the operation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAwsClusterAsync(CreateAwsClusterRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createAwsClusterAsync(LocationName parent, AwsCluster awsCluster, String awsClusterId)
 *           <li><p> createAwsClusterAsync(String parent, AwsCluster awsCluster, String awsClusterId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAwsClusterOperationCallable()
 *           <li><p> createAwsClusterCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAwsCluster</td>
 *      <td><p> Updates an [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAwsClusterAsync(UpdateAwsClusterRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateAwsClusterAsync(AwsCluster awsCluster, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAwsClusterOperationCallable()
 *           <li><p> updateAwsClusterCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAwsCluster</td>
 *      <td><p> Describes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAwsCluster(GetAwsClusterRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAwsCluster(AwsClusterName name)
 *           <li><p> getAwsCluster(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAwsClusterCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAwsClusters</td>
 *      <td><p> Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google Cloud project and region.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAwsClusters(ListAwsClustersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAwsClusters(LocationName parent)
 *           <li><p> listAwsClusters(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAwsClustersPagedCallable()
 *           <li><p> listAwsClustersCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteAwsCluster</td>
 *      <td><p> Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
 * <p>  Fails if the cluster has one or more associated [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
 * <p>  If successful, the response contains a newly created [Operation][google.longrunning.Operation] resource that can be described to track the status of the operation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteAwsClusterAsync(DeleteAwsClusterRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteAwsClusterAsync(AwsClusterName name)
 *           <li><p> deleteAwsClusterAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteAwsClusterOperationCallable()
 *           <li><p> deleteAwsClusterCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GenerateAwsClusterAgentToken</td>
 *      <td><p> Generates an access token for a cluster agent.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> generateAwsClusterAgentToken(GenerateAwsClusterAgentTokenRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> generateAwsClusterAgentTokenCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GenerateAwsAccessToken</td>
 *      <td><p> Generates a short-lived access token to authenticate to a given [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> generateAwsAccessToken(GenerateAwsAccessTokenRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> generateAwsAccessTokenCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAwsNodePool</td>
 *      <td><p> Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
 * <p>  If successful, the response contains a newly created [Operation][google.longrunning.Operation] resource that can be described to track the status of the operation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAwsNodePoolAsync(CreateAwsNodePoolRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createAwsNodePoolAsync(AwsClusterName parent, AwsNodePool awsNodePool, String awsNodePoolId)
 *           <li><p> createAwsNodePoolAsync(String parent, AwsNodePool awsNodePool, String awsNodePoolId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAwsNodePoolOperationCallable()
 *           <li><p> createAwsNodePoolCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAwsNodePool</td>
 *      <td><p> Updates an [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool].</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAwsNodePoolAsync(UpdateAwsNodePoolRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateAwsNodePoolAsync(AwsNodePool awsNodePool, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAwsNodePoolOperationCallable()
 *           <li><p> updateAwsNodePoolCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> RollbackAwsNodePoolUpdate</td>
 *      <td><p> Rolls back a previously aborted or failed [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if the last update request successfully finished. If an update request is in progress, you cannot rollback the update. You must first cancel or let it finish unsuccessfully before you can rollback.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> rollbackAwsNodePoolUpdateAsync(RollbackAwsNodePoolUpdateRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> rollbackAwsNodePoolUpdateAsync(AwsNodePoolName name)
 *           <li><p> rollbackAwsNodePoolUpdateAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> rollbackAwsNodePoolUpdateOperationCallable()
 *           <li><p> rollbackAwsNodePoolUpdateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAwsNodePool</td>
 *      <td><p> Describes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAwsNodePool(GetAwsNodePoolRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAwsNodePool(AwsNodePoolName name)
 *           <li><p> getAwsNodePool(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAwsNodePoolCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAwsNodePools</td>
 *      <td><p> Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAwsNodePools(ListAwsNodePoolsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAwsNodePools(AwsClusterName parent)
 *           <li><p> listAwsNodePools(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAwsNodePoolsPagedCallable()
 *           <li><p> listAwsNodePoolsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteAwsNodePool</td>
 *      <td><p> Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
 * <p>  If successful, the response contains a newly created [Operation][google.longrunning.Operation] resource that can be described to track the status of the operation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteAwsNodePoolAsync(DeleteAwsNodePoolRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteAwsNodePoolAsync(AwsNodePoolName name)
 *           <li><p> deleteAwsNodePoolAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteAwsNodePoolOperationCallable()
 *           <li><p> deleteAwsNodePoolCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAwsOpenIdConfig</td>
 *      <td><p> Gets the OIDC discovery document for the cluster. See the [OpenID Connect Discovery 1.0 specification](https://openid.net/specs/openid-connect-discovery-1_0.html) for details.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAwsOpenIdConfig(GetAwsOpenIdConfigRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAwsOpenIdConfigCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAwsJsonWebKeys</td>
 *      <td><p> Gets the public component of the cluster signing keys in JSON Web Key format.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAwsJsonWebKeys(GetAwsJsonWebKeysRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAwsJsonWebKeysCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAwsServerConfig</td>
 *      <td><p> Returns information, such as supported AWS regions and Kubernetes versions, on a given Google Cloud location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAwsServerConfig(GetAwsServerConfigRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAwsServerConfig(AwsServerConfigName name)
 *           <li><p> getAwsServerConfig(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAwsServerConfigCallable()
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
 * <p>This class can be customized by passing in a custom instance of AwsClustersSettings to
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
 * AwsClustersSettings awsClustersSettings =
 *     AwsClustersSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AwsClustersClient awsClustersClient = AwsClustersClient.create(awsClustersSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * awsClustersClient.close();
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
 * AwsClustersSettings awsClustersSettings =
 *     AwsClustersSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AwsClustersClient awsClustersClient = AwsClustersClient.create(awsClustersSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * awsClustersClient.close();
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
 * AwsClustersSettings awsClustersSettings = AwsClustersSettings.newHttpJsonBuilder().build();
 * AwsClustersClient awsClustersClient = AwsClustersClient.create(awsClustersSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * awsClustersClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 *
 * @deprecated This class is deprecated and will be removed in the next major version update.
 */
@NullMarked
@Deprecated
@Generated("by gapic-generator-java")
public class AwsClustersClient implements BackgroundResource {
  private final @Nullable AwsClustersSettings settings;
  private final AwsClustersStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of AwsClustersClient with default settings. */
  public static final AwsClustersClient create() throws IOException {
    return create(AwsClustersSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AwsClustersClient, using the given settings. The channels are created
   * based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AwsClustersClient create(AwsClustersSettings settings) throws IOException {
    return new AwsClustersClient(settings);
  }

  /**
   * Constructs an instance of AwsClustersClient, using the given stub for making calls. This is for
   * advanced usage - prefer using create(AwsClustersSettings).
   */
  public static final AwsClustersClient create(AwsClustersStub stub) {
    return new AwsClustersClient(stub);
  }

  /**
   * Constructs an instance of AwsClustersClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected AwsClustersClient(AwsClustersSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AwsClustersStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected AwsClustersClient(AwsClustersStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable AwsClustersSettings getSettings() {
    return settings;
  }

  public AwsClustersStub getStub() {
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
   * Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given Google
   * Cloud Platform project and region.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   AwsCluster awsCluster = AwsCluster.newBuilder().build();
   *   String awsClusterId = "awsClusterId1988965944";
   *   AwsCluster response =
   *       awsClustersClient.createAwsClusterAsync(parent, awsCluster, awsClusterId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent location where this
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource will be created.
   *     <p>Location names are formatted as `projects/&lt;project-id&gt;/locations/&lt;region&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @param awsCluster Required. The specification of the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] to create.
   * @param awsClusterId Required. A client provided ID the resource. Must be unique within the
   *     parent resource.
   *     <p>The provided ID will be part of the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource name formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>Valid characters are `/[a-z][0-9]-/`. Cannot be longer than 63 characters.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsCluster, OperationMetadata> createAwsClusterAsync(
      @Nullable LocationName parent, AwsCluster awsCluster, String awsClusterId) {
    CreateAwsClusterRequest request =
        CreateAwsClusterRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAwsCluster(awsCluster)
            .setAwsClusterId(awsClusterId)
            .build();
    return createAwsClusterAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given Google
   * Cloud Platform project and region.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   AwsCluster awsCluster = AwsCluster.newBuilder().build();
   *   String awsClusterId = "awsClusterId1988965944";
   *   AwsCluster response =
   *       awsClustersClient.createAwsClusterAsync(parent, awsCluster, awsClusterId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent location where this
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource will be created.
   *     <p>Location names are formatted as `projects/&lt;project-id&gt;/locations/&lt;region&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @param awsCluster Required. The specification of the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] to create.
   * @param awsClusterId Required. A client provided ID the resource. Must be unique within the
   *     parent resource.
   *     <p>The provided ID will be part of the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource name formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>Valid characters are `/[a-z][0-9]-/`. Cannot be longer than 63 characters.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsCluster, OperationMetadata> createAwsClusterAsync(
      String parent, AwsCluster awsCluster, String awsClusterId) {
    CreateAwsClusterRequest request =
        CreateAwsClusterRequest.newBuilder()
            .setParent(parent)
            .setAwsCluster(awsCluster)
            .setAwsClusterId(awsClusterId)
            .build();
    return createAwsClusterAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given Google
   * Cloud Platform project and region.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsClusterRequest request =
   *       CreateAwsClusterRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setAwsClusterId("awsClusterId1988965944")
   *           .setValidateOnly(true)
   *           .build();
   *   AwsCluster response = awsClustersClient.createAwsClusterAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsCluster, OperationMetadata> createAwsClusterAsync(
      CreateAwsClusterRequest request) {
    return createAwsClusterOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createAwsClusterAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given
   * Google Cloud Platform project and region.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsClusterRequest request =
   *       CreateAwsClusterRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setAwsClusterId("awsClusterId1988965944")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<AwsCluster, OperationMetadata> future =
   *       awsClustersClient.createAwsClusterOperationCallable().futureCall(request);
   *   // Do something.
   *   AwsCluster response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<CreateAwsClusterRequest, AwsCluster, OperationMetadata>
      createAwsClusterOperationCallable() {
    return stub.createAwsClusterOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createAwsClusterAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Creates a new [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource on a given
   * Google Cloud Platform project and region.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsClusterRequest request =
   *       CreateAwsClusterRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setAwsClusterId("awsClusterId1988965944")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.createAwsClusterCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<CreateAwsClusterRequest, Operation> createAwsClusterCallable() {
    return stub.createAwsClusterCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsCluster awsCluster = AwsCluster.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AwsCluster response = awsClustersClient.updateAwsClusterAsync(awsCluster, updateMask).get();
   * }
   * }</pre>
   *
   * @param awsCluster Required. The [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource
   *     to update.
   * @param updateMask Required. Mask of fields to update. At least one path must be supplied in
   *     this field. The elements of the repeated paths field can only include these fields from
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster]:
   *     <p>&#42; `description`. &#42; `annotations`. &#42; `control_plane.version`. &#42;
   *     `authorization.admin_users`. &#42; `authorization.admin_groups`. &#42;
   *     `binary_authorization.evaluation_mode`. &#42;
   *     `control_plane.aws_services_authentication.role_arn`. &#42;
   *     `control_plane.aws_services_authentication.role_session_name`. &#42;
   *     `control_plane.config_encryption.kms_key_arn`. &#42; `control_plane.instance_type`. &#42;
   *     `control_plane.security_group_ids`. &#42; `control_plane.proxy_config`. &#42;
   *     `control_plane.proxy_config.secret_arn`. &#42; `control_plane.proxy_config.secret_version`.
   *     &#42; `control_plane.root_volume.size_gib`. &#42; `control_plane.root_volume.volume_type`.
   *     &#42; `control_plane.root_volume.iops`. &#42; `control_plane.root_volume.throughput`. &#42;
   *     `control_plane.root_volume.kms_key_arn`. &#42; `control_plane.ssh_config`. &#42;
   *     `control_plane.ssh_config.ec2_key_pair`. &#42; `control_plane.instance_placement.tenancy`.
   *     &#42; `control_plane.iam_instance_profile`. &#42;
   *     `logging_config.component_config.enable_components`. &#42; `control_plane.tags`. &#42;
   *     `monitoring_config.managed_prometheus_config.enabled`. &#42;
   *     `networking.per_node_pool_sg_rules_disabled`.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsCluster, OperationMetadata> updateAwsClusterAsync(
      AwsCluster awsCluster, FieldMask updateMask) {
    UpdateAwsClusterRequest request =
        UpdateAwsClusterRequest.newBuilder()
            .setAwsCluster(awsCluster)
            .setUpdateMask(updateMask)
            .build();
    return updateAwsClusterAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsClusterRequest request =
   *       UpdateAwsClusterRequest.newBuilder()
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   AwsCluster response = awsClustersClient.updateAwsClusterAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsCluster, OperationMetadata> updateAwsClusterAsync(
      UpdateAwsClusterRequest request) {
    return updateAwsClusterOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateAwsClusterAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates an [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsClusterRequest request =
   *       UpdateAwsClusterRequest.newBuilder()
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   OperationFuture<AwsCluster, OperationMetadata> future =
   *       awsClustersClient.updateAwsClusterOperationCallable().futureCall(request);
   *   // Do something.
   *   AwsCluster response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<UpdateAwsClusterRequest, AwsCluster, OperationMetadata>
      updateAwsClusterOperationCallable() {
    return stub.updateAwsClusterOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateAwsClusterAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Updates an [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsClusterRequest request =
   *       UpdateAwsClusterRequest.newBuilder()
   *           .setAwsCluster(AwsCluster.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.updateAwsClusterCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<UpdateAwsClusterRequest, Operation> updateAwsClusterCallable() {
    return stub.updateAwsClusterCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsClusterName name = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]");
   *   AwsCluster response = awsClustersClient.getAwsCluster(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster]
   *     resource to describe.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsCluster getAwsCluster(@Nullable AwsClusterName name) {
    GetAwsClusterRequest request =
        GetAwsClusterRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAwsCluster(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString();
   *   AwsCluster response = awsClustersClient.getAwsCluster(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster]
   *     resource to describe.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsCluster getAwsCluster(String name) {
    GetAwsClusterRequest request = GetAwsClusterRequest.newBuilder().setName(name).build();
    return getAwsCluster(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsClusterRequest request =
   *       GetAwsClusterRequest.newBuilder()
   *           .setName(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   AwsCluster response = awsClustersClient.getAwsCluster(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsCluster getAwsCluster(GetAwsClusterRequest request) {
    return getAwsClusterCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAwsCluster(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AwsClustersSettings}.
   *
   * <p>Describes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsClusterRequest request =
   *       GetAwsClusterRequest.newBuilder()
   *           .setName(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   ApiFuture<AwsCluster> future = awsClustersClient.getAwsClusterCallable().futureCall(request);
   *   // Do something.
   *   AwsCluster response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GetAwsClusterRequest, AwsCluster> getAwsClusterCallable() {
    return stub.getAwsClusterCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google
   * Cloud project and region.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AwsCluster element : awsClustersClient.listAwsClusters(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent location which owns this collection of
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources.
   *     <p>Location names are formatted as `projects/&lt;project-id&gt;/locations/&lt;region&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final ListAwsClustersPagedResponse listAwsClusters(@Nullable LocationName parent) {
    ListAwsClustersRequest request =
        ListAwsClustersRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAwsClusters(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google
   * Cloud project and region.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AwsCluster element : awsClustersClient.listAwsClusters(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent location which owns this collection of
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources.
   *     <p>Location names are formatted as `projects/&lt;project-id&gt;/locations/&lt;region&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final ListAwsClustersPagedResponse listAwsClusters(String parent) {
    ListAwsClustersRequest request = ListAwsClustersRequest.newBuilder().setParent(parent).build();
    return listAwsClusters(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google
   * Cloud project and region.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsClustersRequest request =
   *       ListAwsClustersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AwsCluster element : awsClustersClient.listAwsClusters(request).iterateAll()) {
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
  public final ListAwsClustersPagedResponse listAwsClusters(ListAwsClustersRequest request) {
    return listAwsClustersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google
   * Cloud project and region.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsClustersRequest request =
   *       ListAwsClustersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AwsCluster> future =
   *       awsClustersClient.listAwsClustersPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AwsCluster element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<ListAwsClustersRequest, ListAwsClustersPagedResponse>
      listAwsClustersPagedCallable() {
    return stub.listAwsClustersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAwsClusters(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Lists all [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resources on a given Google
   * Cloud project and region.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsClustersRequest request =
   *       ListAwsClustersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAwsClustersResponse response =
   *         awsClustersClient.listAwsClustersCallable().call(request);
   *     for (AwsCluster element : response.getAwsClustersList()) {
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
  public final UnaryCallable<ListAwsClustersRequest, ListAwsClustersResponse>
      listAwsClustersCallable() {
    return stub.listAwsClustersCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Fails if the cluster has one or more associated
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsClusterName name = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]");
   *   awsClustersClient.deleteAwsClusterAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] to delete.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsClusterAsync(
      @Nullable AwsClusterName name) {
    DeleteAwsClusterRequest request =
        DeleteAwsClusterRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteAwsClusterAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Fails if the cluster has one or more associated
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString();
   *   awsClustersClient.deleteAwsClusterAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name the
   *     [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] to delete.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud Platform resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsClusterAsync(String name) {
    DeleteAwsClusterRequest request = DeleteAwsClusterRequest.newBuilder().setName(name).build();
    return deleteAwsClusterAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Fails if the cluster has one or more associated
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsClusterRequest request =
   *       DeleteAwsClusterRequest.newBuilder()
   *           .setName(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   awsClustersClient.deleteAwsClusterAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsClusterAsync(
      DeleteAwsClusterRequest request) {
    return deleteAwsClusterOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteAwsClusterAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Fails if the cluster has one or more associated
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsClusterRequest request =
   *       DeleteAwsClusterRequest.newBuilder()
   *           .setName(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       awsClustersClient.deleteAwsClusterOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<DeleteAwsClusterRequest, Empty, OperationMetadata>
      deleteAwsClusterOperationCallable() {
    return stub.deleteAwsClusterOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteAwsClusterAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Deletes a specific [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Fails if the cluster has one or more associated
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsClusterRequest request =
   *       DeleteAwsClusterRequest.newBuilder()
   *           .setName(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.deleteAwsClusterCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<DeleteAwsClusterRequest, Operation> deleteAwsClusterCallable() {
    return stub.deleteAwsClusterCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Generates an access token for a cluster agent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GenerateAwsClusterAgentTokenRequest request =
   *       GenerateAwsClusterAgentTokenRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setSubjectToken("subjectToken-1519661011")
   *           .setSubjectTokenType("subjectTokenType1839592711")
   *           .setVersion("version351608024")
   *           .setNodePoolId("nodePoolId1121557241")
   *           .setGrantType("grantType-1219832202")
   *           .setAudience("audience975628804")
   *           .setScope("scope109264468")
   *           .setRequestedTokenType("requestedTokenType1733106949")
   *           .setOptions("options-1249474914")
   *           .build();
   *   GenerateAwsClusterAgentTokenResponse response =
   *       awsClustersClient.generateAwsClusterAgentToken(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final GenerateAwsClusterAgentTokenResponse generateAwsClusterAgentToken(
      GenerateAwsClusterAgentTokenRequest request) {
    return generateAwsClusterAgentTokenCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * generateAwsClusterAgentToken(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Generates an access token for a cluster agent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GenerateAwsClusterAgentTokenRequest request =
   *       GenerateAwsClusterAgentTokenRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setSubjectToken("subjectToken-1519661011")
   *           .setSubjectTokenType("subjectTokenType1839592711")
   *           .setVersion("version351608024")
   *           .setNodePoolId("nodePoolId1121557241")
   *           .setGrantType("grantType-1219832202")
   *           .setAudience("audience975628804")
   *           .setScope("scope109264468")
   *           .setRequestedTokenType("requestedTokenType1733106949")
   *           .setOptions("options-1249474914")
   *           .build();
   *   ApiFuture<GenerateAwsClusterAgentTokenResponse> future =
   *       awsClustersClient.generateAwsClusterAgentTokenCallable().futureCall(request);
   *   // Do something.
   *   GenerateAwsClusterAgentTokenResponse response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<
          GenerateAwsClusterAgentTokenRequest, GenerateAwsClusterAgentTokenResponse>
      generateAwsClusterAgentTokenCallable() {
    return stub.generateAwsClusterAgentTokenCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Generates a short-lived access token to authenticate to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GenerateAwsAccessTokenRequest request =
   *       GenerateAwsAccessTokenRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   GenerateAwsAccessTokenResponse response = awsClustersClient.generateAwsAccessToken(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final GenerateAwsAccessTokenResponse generateAwsAccessToken(
      GenerateAwsAccessTokenRequest request) {
    return generateAwsAccessTokenCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code generateAwsAccessToken(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Generates a short-lived access token to authenticate to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GenerateAwsAccessTokenRequest request =
   *       GenerateAwsAccessTokenRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   ApiFuture<GenerateAwsAccessTokenResponse> future =
   *       awsClustersClient.generateAwsAccessTokenCallable().futureCall(request);
   *   // Do something.
   *   GenerateAwsAccessTokenResponse response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GenerateAwsAccessTokenRequest, GenerateAwsAccessTokenResponse>
      generateAwsAccessTokenCallable() {
    return stub.generateAwsAccessTokenCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsClusterName parent = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]");
   *   AwsNodePool awsNodePool = AwsNodePool.newBuilder().build();
   *   String awsNodePoolId = "awsNodePoolId-1885267498";
   *   AwsNodePool response =
   *       awsClustersClient.createAwsNodePoolAsync(parent, awsNodePool, awsNodePoolId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource
   *     where this node pool will be created.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @param awsNodePool Required. The specification of the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] to create.
   * @param awsNodePoolId Required. A client provided ID the resource. Must be unique within the
   *     parent resource.
   *     <p>The provided ID will be part of the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource name formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>Valid characters are `/[a-z][0-9]-/`. Cannot be longer than 63 characters.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> createAwsNodePoolAsync(
      @Nullable AwsClusterName parent, AwsNodePool awsNodePool, String awsNodePoolId) {
    CreateAwsNodePoolRequest request =
        CreateAwsNodePoolRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAwsNodePool(awsNodePool)
            .setAwsNodePoolId(awsNodePoolId)
            .build();
    return createAwsNodePoolAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String parent = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString();
   *   AwsNodePool awsNodePool = AwsNodePool.newBuilder().build();
   *   String awsNodePoolId = "awsNodePoolId-1885267498";
   *   AwsNodePool response =
   *       awsClustersClient.createAwsNodePoolAsync(parent, awsNodePool, awsNodePoolId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster] resource
   *     where this node pool will be created.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @param awsNodePool Required. The specification of the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] to create.
   * @param awsNodePoolId Required. A client provided ID the resource. Must be unique within the
   *     parent resource.
   *     <p>The provided ID will be part of the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource name formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>Valid characters are `/[a-z][0-9]-/`. Cannot be longer than 63 characters.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> createAwsNodePoolAsync(
      String parent, AwsNodePool awsNodePool, String awsNodePoolId) {
    CreateAwsNodePoolRequest request =
        CreateAwsNodePoolRequest.newBuilder()
            .setParent(parent)
            .setAwsNodePool(awsNodePool)
            .setAwsNodePoolId(awsNodePoolId)
            .build();
    return createAwsNodePoolAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsNodePoolRequest request =
   *       CreateAwsNodePoolRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setAwsNodePoolId("awsNodePoolId-1885267498")
   *           .setValidateOnly(true)
   *           .build();
   *   AwsNodePool response = awsClustersClient.createAwsNodePoolAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> createAwsNodePoolAsync(
      CreateAwsNodePoolRequest request) {
    return createAwsNodePoolOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createAwsNodePoolAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsNodePoolRequest request =
   *       CreateAwsNodePoolRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setAwsNodePoolId("awsNodePoolId-1885267498")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<AwsNodePool, OperationMetadata> future =
   *       awsClustersClient.createAwsNodePoolOperationCallable().futureCall(request);
   *   // Do something.
   *   AwsNodePool response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<CreateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
      createAwsNodePoolOperationCallable() {
    return stub.createAwsNodePoolOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createAwsNodePoolAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Creates a new [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool], attached to a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   CreateAwsNodePoolRequest request =
   *       CreateAwsNodePoolRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setAwsNodePoolId("awsNodePoolId-1885267498")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.createAwsNodePoolCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<CreateAwsNodePoolRequest, Operation> createAwsNodePoolCallable() {
    return stub.createAwsNodePoolCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool].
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsNodePool awsNodePool = AwsNodePool.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AwsNodePool response =
   *       awsClustersClient.updateAwsNodePoolAsync(awsNodePool, updateMask).get();
   * }
   * }</pre>
   *
   * @param awsNodePool Required. The [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]
   *     resource to update.
   * @param updateMask Required. Mask of fields to update. At least one path must be supplied in
   *     this field. The elements of the repeated paths field can only include these fields from
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]:
   *     <p>&#42; `annotations`. &#42; `version`. &#42; `autoscaling.min_node_count`. &#42;
   *     `autoscaling.max_node_count`. &#42; `config.config_encryption.kms_key_arn`. &#42;
   *     `config.security_group_ids`. &#42; `config.root_volume.iops`. &#42;
   *     `config.root_volume.throughput`. &#42; `config.root_volume.kms_key_arn`. &#42;
   *     `config.root_volume.volume_type`. &#42; `config.root_volume.size_gib`. &#42;
   *     `config.proxy_config`. &#42; `config.proxy_config.secret_arn`. &#42;
   *     `config.proxy_config.secret_version`. &#42; `config.ssh_config`. &#42;
   *     `config.ssh_config.ec2_key_pair`. &#42; `config.instance_placement.tenancy`. &#42;
   *     `config.iam_instance_profile`. &#42; `config.labels`. &#42; `config.tags`. &#42;
   *     `config.autoscaling_metrics_collection`. &#42;
   *     `config.autoscaling_metrics_collection.granularity`. &#42;
   *     `config.autoscaling_metrics_collection.metrics`. &#42; `config.instance_type`. &#42;
   *     `management.auto_repair`. &#42; `management`. &#42; `update_settings`. &#42;
   *     `update_settings.surge_settings`. &#42; `update_settings.surge_settings.max_surge`. &#42;
   *     `update_settings.surge_settings.max_unavailable`.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> updateAwsNodePoolAsync(
      AwsNodePool awsNodePool, FieldMask updateMask) {
    UpdateAwsNodePoolRequest request =
        UpdateAwsNodePoolRequest.newBuilder()
            .setAwsNodePool(awsNodePool)
            .setUpdateMask(updateMask)
            .build();
    return updateAwsNodePoolAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool].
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsNodePoolRequest request =
   *       UpdateAwsNodePoolRequest.newBuilder()
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   AwsNodePool response = awsClustersClient.updateAwsNodePoolAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> updateAwsNodePoolAsync(
      UpdateAwsNodePoolRequest request) {
    return updateAwsNodePoolOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateAwsNodePoolAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates an [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsNodePoolRequest request =
   *       UpdateAwsNodePoolRequest.newBuilder()
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   OperationFuture<AwsNodePool, OperationMetadata> future =
   *       awsClustersClient.updateAwsNodePoolOperationCallable().futureCall(request);
   *   // Do something.
   *   AwsNodePool response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<UpdateAwsNodePoolRequest, AwsNodePool, OperationMetadata>
      updateAwsNodePoolOperationCallable() {
    return stub.updateAwsNodePoolOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateAwsNodePoolAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Updates an [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   UpdateAwsNodePoolRequest request =
   *       UpdateAwsNodePoolRequest.newBuilder()
   *           .setAwsNodePool(AwsNodePool.newBuilder().build())
   *           .setValidateOnly(true)
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.updateAwsNodePoolCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<UpdateAwsNodePoolRequest, Operation> updateAwsNodePoolCallable() {
    return stub.updateAwsNodePoolCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rolls back a previously aborted or failed
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if
   * the last update request successfully finished. If an update request is in progress, you cannot
   * rollback the update. You must first cancel or let it finish unsuccessfully before you can
   * rollback.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsNodePoolName name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]");
   *   AwsNodePool response = awsClustersClient.rollbackAwsNodePoolUpdateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]
   *     resource to rollback.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> rollbackAwsNodePoolUpdateAsync(
      @Nullable AwsNodePoolName name) {
    RollbackAwsNodePoolUpdateRequest request =
        RollbackAwsNodePoolUpdateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return rollbackAwsNodePoolUpdateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rolls back a previously aborted or failed
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if
   * the last update request successfully finished. If an update request is in progress, you cannot
   * rollback the update. You must first cancel or let it finish unsuccessfully before you can
   * rollback.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *           .toString();
   *   AwsNodePool response = awsClustersClient.rollbackAwsNodePoolUpdateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]
   *     resource to rollback.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> rollbackAwsNodePoolUpdateAsync(
      String name) {
    RollbackAwsNodePoolUpdateRequest request =
        RollbackAwsNodePoolUpdateRequest.newBuilder().setName(name).build();
    return rollbackAwsNodePoolUpdateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Rolls back a previously aborted or failed
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if
   * the last update request successfully finished. If an update request is in progress, you cannot
   * rollback the update. You must first cancel or let it finish unsuccessfully before you can
   * rollback.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   RollbackAwsNodePoolUpdateRequest request =
   *       RollbackAwsNodePoolUpdateRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setRespectPdb(true)
   *           .build();
   *   AwsNodePool response = awsClustersClient.rollbackAwsNodePoolUpdateAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<AwsNodePool, OperationMetadata> rollbackAwsNodePoolUpdateAsync(
      RollbackAwsNodePoolUpdateRequest request) {
    return rollbackAwsNodePoolUpdateOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code rollbackAwsNodePoolUpdateAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Rolls back a previously aborted or failed
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if
   * the last update request successfully finished. If an update request is in progress, you cannot
   * rollback the update. You must first cancel or let it finish unsuccessfully before you can
   * rollback.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   RollbackAwsNodePoolUpdateRequest request =
   *       RollbackAwsNodePoolUpdateRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setRespectPdb(true)
   *           .build();
   *   OperationFuture<AwsNodePool, OperationMetadata> future =
   *       awsClustersClient.rollbackAwsNodePoolUpdateOperationCallable().futureCall(request);
   *   // Do something.
   *   AwsNodePool response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<RollbackAwsNodePoolUpdateRequest, AwsNodePool, OperationMetadata>
      rollbackAwsNodePoolUpdateOperationCallable() {
    return stub.rollbackAwsNodePoolUpdateOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code rollbackAwsNodePoolUpdateAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Rolls back a previously aborted or failed
   * [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] update request. Makes no changes if
   * the last update request successfully finished. If an update request is in progress, you cannot
   * rollback the update. You must first cancel or let it finish unsuccessfully before you can
   * rollback.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   RollbackAwsNodePoolUpdateRequest request =
   *       RollbackAwsNodePoolUpdateRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setRespectPdb(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.rollbackAwsNodePoolUpdateCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<RollbackAwsNodePoolUpdateRequest, Operation>
      rollbackAwsNodePoolUpdateCallable() {
    return stub.rollbackAwsNodePoolUpdateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsNodePoolName name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]");
   *   AwsNodePool response = awsClustersClient.getAwsNodePool(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]
   *     resource to describe.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsNodePool getAwsNodePool(@Nullable AwsNodePoolName name) {
    GetAwsNodePoolRequest request =
        GetAwsNodePoolRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAwsNodePool(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *           .toString();
   *   AwsNodePool response = awsClustersClient.getAwsNodePool(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool]
   *     resource to describe.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsNodePool getAwsNodePool(String name) {
    GetAwsNodePoolRequest request = GetAwsNodePoolRequest.newBuilder().setName(name).build();
    return getAwsNodePool(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Describes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsNodePoolRequest request =
   *       GetAwsNodePoolRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .build();
   *   AwsNodePool response = awsClustersClient.getAwsNodePool(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsNodePool getAwsNodePool(GetAwsNodePoolRequest request) {
    return getAwsNodePoolCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAwsNodePool(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AwsClustersSettings}.
   *
   * <p>Describes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsNodePoolRequest request =
   *       GetAwsNodePoolRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AwsNodePool> future =
   *       awsClustersClient.getAwsNodePoolCallable().futureCall(request);
   *   // Do something.
   *   AwsNodePool response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GetAwsNodePoolRequest, AwsNodePool> getAwsNodePoolCallable() {
    return stub.getAwsNodePoolCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsClusterName parent = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]");
   *   for (AwsNodePool element : awsClustersClient.listAwsNodePools(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent `AwsCluster` which owns this collection of
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final ListAwsNodePoolsPagedResponse listAwsNodePools(@Nullable AwsClusterName parent) {
    ListAwsNodePoolsRequest request =
        ListAwsNodePoolsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAwsNodePools(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String parent = AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString();
   *   for (AwsNodePool element : awsClustersClient.listAwsNodePools(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent `AwsCluster` which owns this collection of
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources.
   *     <p>`AwsCluster` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final ListAwsNodePoolsPagedResponse listAwsNodePools(String parent) {
    ListAwsNodePoolsRequest request =
        ListAwsNodePoolsRequest.newBuilder().setParent(parent).build();
    return listAwsNodePools(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsNodePoolsRequest request =
   *       ListAwsNodePoolsRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AwsNodePool element : awsClustersClient.listAwsNodePools(request).iterateAll()) {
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
  public final ListAwsNodePoolsPagedResponse listAwsNodePools(ListAwsNodePoolsRequest request) {
    return listAwsNodePoolsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsNodePoolsRequest request =
   *       ListAwsNodePoolsRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AwsNodePool> future =
   *       awsClustersClient.listAwsNodePoolsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AwsNodePool element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<ListAwsNodePoolsRequest, ListAwsNodePoolsPagedResponse>
      listAwsNodePoolsPagedCallable() {
    return stub.listAwsNodePoolsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAwsNodePools(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Lists all [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resources on a given
   * [AwsCluster][google.cloud.gkemulticloud.v1.AwsCluster].
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   ListAwsNodePoolsRequest request =
   *       ListAwsNodePoolsRequest.newBuilder()
   *           .setParent(AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAwsNodePoolsResponse response =
   *         awsClustersClient.listAwsNodePoolsCallable().call(request);
   *     for (AwsNodePool element : response.getAwsNodePoolsList()) {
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
  public final UnaryCallable<ListAwsNodePoolsRequest, ListAwsNodePoolsResponse>
      listAwsNodePoolsCallable() {
    return stub.listAwsNodePoolsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsNodePoolName name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]");
   *   awsClustersClient.deleteAwsNodePoolAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] to delete.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsNodePoolAsync(
      @Nullable AwsNodePoolName name) {
    DeleteAwsNodePoolRequest request =
        DeleteAwsNodePoolRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteAwsNodePoolAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name =
   *       AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *           .toString();
   *   awsClustersClient.deleteAwsNodePoolAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name the
   *     [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] to delete.
   *     <p>`AwsNodePool` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsClusters/&lt;cluster-id&gt;/awsNodePools/&lt;node-pool-id&gt;`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsNodePoolAsync(String name) {
    DeleteAwsNodePoolRequest request = DeleteAwsNodePoolRequest.newBuilder().setName(name).build();
    return deleteAwsNodePoolAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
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
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsNodePoolRequest request =
   *       DeleteAwsNodePoolRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   awsClustersClient.deleteAwsNodePoolAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationFuture<Empty, OperationMetadata> deleteAwsNodePoolAsync(
      DeleteAwsNodePoolRequest request) {
    return deleteAwsNodePoolOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteAwsNodePoolAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsNodePoolRequest request =
   *       DeleteAwsNodePoolRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       awsClustersClient.deleteAwsNodePoolOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final OperationCallable<DeleteAwsNodePoolRequest, Empty, OperationMetadata>
      deleteAwsNodePoolOperationCallable() {
    return stub.deleteAwsNodePoolOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteAwsNodePoolAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AwsClustersSettings}.
   *
   * <p>Deletes a specific [AwsNodePool][google.cloud.gkemulticloud.v1.AwsNodePool] resource.
   *
   * <p>If successful, the response contains a newly created
   * [Operation][google.longrunning.Operation] resource that can be described to track the status of
   * the operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   DeleteAwsNodePoolRequest request =
   *       DeleteAwsNodePoolRequest.newBuilder()
   *           .setName(
   *               AwsNodePoolName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]", "[AWS_NODE_POOL]")
   *                   .toString())
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreErrors(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future =
   *       awsClustersClient.deleteAwsNodePoolCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<DeleteAwsNodePoolRequest, Operation> deleteAwsNodePoolCallable() {
    return stub.deleteAwsNodePoolCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the OIDC discovery document for the cluster. See the [OpenID Connect Discovery 1.0
   * specification](https://openid.net/specs/openid-connect-discovery-1_0.html) for details.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsOpenIdConfigRequest request =
   *       GetAwsOpenIdConfigRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   AwsOpenIdConfig response = awsClustersClient.getAwsOpenIdConfig(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsOpenIdConfig getAwsOpenIdConfig(GetAwsOpenIdConfigRequest request) {
    return getAwsOpenIdConfigCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAwsOpenIdConfig(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Gets the OIDC discovery document for the cluster. See the [OpenID Connect Discovery 1.0
   * specification](https://openid.net/specs/openid-connect-discovery-1_0.html) for details.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsOpenIdConfigRequest request =
   *       GetAwsOpenIdConfigRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   ApiFuture<AwsOpenIdConfig> future =
   *       awsClustersClient.getAwsOpenIdConfigCallable().futureCall(request);
   *   // Do something.
   *   AwsOpenIdConfig response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GetAwsOpenIdConfigRequest, AwsOpenIdConfig>
      getAwsOpenIdConfigCallable() {
    return stub.getAwsOpenIdConfigCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the public component of the cluster signing keys in JSON Web Key format.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsJsonWebKeysRequest request =
   *       GetAwsJsonWebKeysRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   AwsJsonWebKeys response = awsClustersClient.getAwsJsonWebKeys(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsJsonWebKeys getAwsJsonWebKeys(GetAwsJsonWebKeysRequest request) {
    return getAwsJsonWebKeysCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAwsJsonWebKeys(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Gets the public component of the cluster signing keys in JSON Web Key format.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsJsonWebKeysRequest request =
   *       GetAwsJsonWebKeysRequest.newBuilder()
   *           .setAwsCluster(
   *               AwsClusterName.of("[PROJECT]", "[LOCATION]", "[AWS_CLUSTER]").toString())
   *           .build();
   *   ApiFuture<AwsJsonWebKeys> future =
   *       awsClustersClient.getAwsJsonWebKeysCallable().futureCall(request);
   *   // Do something.
   *   AwsJsonWebKeys response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GetAwsJsonWebKeysRequest, AwsJsonWebKeys> getAwsJsonWebKeysCallable() {
    return stub.getAwsJsonWebKeysCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns information, such as supported AWS regions and Kubernetes versions, on a given Google
   * Cloud location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   AwsServerConfigName name = AwsServerConfigName.of("[PROJECT]", "[LOCATION]");
   *   AwsServerConfig response = awsClustersClient.getAwsServerConfig(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the
   *     [AwsServerConfig][google.cloud.gkemulticloud.v1.AwsServerConfig] resource to describe.
   *     <p>`AwsServerConfig` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsServerConfig`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsServerConfig getAwsServerConfig(@Nullable AwsServerConfigName name) {
    GetAwsServerConfigRequest request =
        GetAwsServerConfigRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getAwsServerConfig(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns information, such as supported AWS regions and Kubernetes versions, on a given Google
   * Cloud location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   String name = AwsServerConfigName.of("[PROJECT]", "[LOCATION]").toString();
   *   AwsServerConfig response = awsClustersClient.getAwsServerConfig(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the
   *     [AwsServerConfig][google.cloud.gkemulticloud.v1.AwsServerConfig] resource to describe.
   *     <p>`AwsServerConfig` names are formatted as
   *     `projects/&lt;project-id&gt;/locations/&lt;region&gt;/awsServerConfig`.
   *     <p>See [Resource Names](https://cloud.google.com/apis/design/resource_names) for more
   *     details on Google Cloud resource names.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsServerConfig getAwsServerConfig(String name) {
    GetAwsServerConfigRequest request =
        GetAwsServerConfigRequest.newBuilder().setName(name).build();
    return getAwsServerConfig(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns information, such as supported AWS regions and Kubernetes versions, on a given Google
   * Cloud location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsServerConfigRequest request =
   *       GetAwsServerConfigRequest.newBuilder()
   *           .setName(AwsServerConfigName.of("[PROJECT]", "[LOCATION]").toString())
   *           .build();
   *   AwsServerConfig response = awsClustersClient.getAwsServerConfig(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final AwsServerConfig getAwsServerConfig(GetAwsServerConfigRequest request) {
    return getAwsServerConfigCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAwsServerConfig(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AwsClustersSettings}.
   *
   * <p>Returns information, such as supported AWS regions and Kubernetes versions, on a given
   * Google Cloud location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AwsClustersClient awsClustersClient = AwsClustersClient.create()) {
   *   GetAwsServerConfigRequest request =
   *       GetAwsServerConfigRequest.newBuilder()
   *           .setName(AwsServerConfigName.of("[PROJECT]", "[LOCATION]").toString())
   *           .build();
   *   ApiFuture<AwsServerConfig> future =
   *       awsClustersClient.getAwsServerConfigCallable().futureCall(request);
   *   // Do something.
   *   AwsServerConfig response = future.get();
   * }
   * }</pre>
   *
   * @deprecated This method is deprecated and will be removed in the next major version update.
   */
  @Deprecated
  public final UnaryCallable<GetAwsServerConfigRequest, AwsServerConfig>
      getAwsServerConfigCallable() {
    return stub.getAwsServerConfigCallable();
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

  public static class ListAwsClustersPagedResponse
      extends AbstractPagedListResponse<
          ListAwsClustersRequest,
          ListAwsClustersResponse,
          AwsCluster,
          ListAwsClustersPage,
          ListAwsClustersFixedSizeCollection> {

    public static ApiFuture<ListAwsClustersPagedResponse> createAsync(
        PageContext<ListAwsClustersRequest, ListAwsClustersResponse, AwsCluster> context,
        ApiFuture<ListAwsClustersResponse> futureResponse) {
      ApiFuture<ListAwsClustersPage> futurePage =
          ListAwsClustersPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAwsClustersPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAwsClustersPagedResponse(ListAwsClustersPage page) {
      super(page, ListAwsClustersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAwsClustersPage
      extends AbstractPage<
          ListAwsClustersRequest, ListAwsClustersResponse, AwsCluster, ListAwsClustersPage> {

    private ListAwsClustersPage(
        @Nullable PageContext<ListAwsClustersRequest, ListAwsClustersResponse, AwsCluster> context,
        @Nullable ListAwsClustersResponse response) {
      super(context, response);
    }

    private static ListAwsClustersPage createEmptyPage() {
      return new ListAwsClustersPage(null, null);
    }

    @Override
    protected ListAwsClustersPage createPage(
        @Nullable PageContext<ListAwsClustersRequest, ListAwsClustersResponse, AwsCluster> context,
        @Nullable ListAwsClustersResponse response) {
      return new ListAwsClustersPage(context, response);
    }

    @Override
    public ApiFuture<ListAwsClustersPage> createPageAsync(
        @Nullable PageContext<ListAwsClustersRequest, ListAwsClustersResponse, AwsCluster> context,
        ApiFuture<ListAwsClustersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAwsClustersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAwsClustersRequest,
          ListAwsClustersResponse,
          AwsCluster,
          ListAwsClustersPage,
          ListAwsClustersFixedSizeCollection> {

    private ListAwsClustersFixedSizeCollection(
        @Nullable List<ListAwsClustersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAwsClustersFixedSizeCollection createEmptyCollection() {
      return new ListAwsClustersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAwsClustersFixedSizeCollection createCollection(
        @Nullable List<ListAwsClustersPage> pages, int collectionSize) {
      return new ListAwsClustersFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAwsNodePoolsPagedResponse
      extends AbstractPagedListResponse<
          ListAwsNodePoolsRequest,
          ListAwsNodePoolsResponse,
          AwsNodePool,
          ListAwsNodePoolsPage,
          ListAwsNodePoolsFixedSizeCollection> {

    public static ApiFuture<ListAwsNodePoolsPagedResponse> createAsync(
        PageContext<ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, AwsNodePool> context,
        ApiFuture<ListAwsNodePoolsResponse> futureResponse) {
      ApiFuture<ListAwsNodePoolsPage> futurePage =
          ListAwsNodePoolsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAwsNodePoolsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAwsNodePoolsPagedResponse(ListAwsNodePoolsPage page) {
      super(page, ListAwsNodePoolsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAwsNodePoolsPage
      extends AbstractPage<
          ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, AwsNodePool, ListAwsNodePoolsPage> {

    private ListAwsNodePoolsPage(
        @Nullable PageContext<ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, AwsNodePool>
            context,
        @Nullable ListAwsNodePoolsResponse response) {
      super(context, response);
    }

    private static ListAwsNodePoolsPage createEmptyPage() {
      return new ListAwsNodePoolsPage(null, null);
    }

    @Override
    protected ListAwsNodePoolsPage createPage(
        @Nullable PageContext<ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, AwsNodePool>
            context,
        @Nullable ListAwsNodePoolsResponse response) {
      return new ListAwsNodePoolsPage(context, response);
    }

    @Override
    public ApiFuture<ListAwsNodePoolsPage> createPageAsync(
        @Nullable PageContext<ListAwsNodePoolsRequest, ListAwsNodePoolsResponse, AwsNodePool>
            context,
        ApiFuture<ListAwsNodePoolsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAwsNodePoolsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAwsNodePoolsRequest,
          ListAwsNodePoolsResponse,
          AwsNodePool,
          ListAwsNodePoolsPage,
          ListAwsNodePoolsFixedSizeCollection> {

    private ListAwsNodePoolsFixedSizeCollection(
        @Nullable List<ListAwsNodePoolsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAwsNodePoolsFixedSizeCollection createEmptyCollection() {
      return new ListAwsNodePoolsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAwsNodePoolsFixedSizeCollection createCollection(
        @Nullable List<ListAwsNodePoolsPage> pages, int collectionSize) {
      return new ListAwsNodePoolsFixedSizeCollection(pages, collectionSize);
    }
  }
}

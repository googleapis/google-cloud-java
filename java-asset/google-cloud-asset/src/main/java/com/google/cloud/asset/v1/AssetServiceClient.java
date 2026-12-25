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

package com.google.cloud.asset.v1;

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
import com.google.api.resourcenames.ResourceName;
import com.google.cloud.asset.v1.stub.AssetServiceStub;
import com.google.cloud.asset.v1.stub.AssetServiceStubSettings;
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
 * Service Description: Asset service definition.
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
 * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
 *   BatchGetAssetsHistoryRequest request =
 *       BatchGetAssetsHistoryRequest.newBuilder()
 *           .setParent(FolderName.of("[FOLDER]").toString())
 *           .addAllAssetNames(new ArrayList<String>())
 *           .setContentType(ContentType.forNumber(0))
 *           .setReadTimeWindow(TimeWindow.newBuilder().build())
 *           .addAllRelationshipTypes(new ArrayList<String>())
 *           .build();
 *   BatchGetAssetsHistoryResponse response = assetServiceClient.batchGetAssetsHistory(request);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AssetServiceClient object to clean up resources such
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
 *      <td><p> ExportAssets</td>
 *      <td><p> Exports assets with time and resource types to a given Cloud Storage location/BigQuery table. For Cloud Storage location destinations, the output format is newline-delimited JSON. Each line represents a [google.cloud.asset.v1.Asset][google.cloud.asset.v1.Asset] in the JSON format; for BigQuery table destinations, the output table stores the fields in asset Protobuf as columns. This API implements the [google.longrunning.Operation][google.longrunning.Operation] API, which allows you to keep track of the export. We recommend intervals of at least 2 seconds with exponential retry to poll the export operation result. For regular-size resource parent, the export operation usually finishes within 5 minutes.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> exportAssetsAsync(ExportAssetsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> exportAssetsOperationCallable()
 *           <li><p> exportAssetsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAssets</td>
 *      <td><p> Lists assets with time and resource types and returns paged results in response.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAssets(ListAssetsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAssets(ResourceName parent)
 *           <li><p> listAssets(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAssetsPagedCallable()
 *           <li><p> listAssetsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchGetAssetsHistory</td>
 *      <td><p> Batch gets the update history of assets that overlap a time window. For IAM_POLICY content, this API outputs history when the asset and its attached IAM POLICY both exist. This can create gaps in the output history. Otherwise, this API outputs history with asset in both non-delete or deleted status. If a specified asset does not exist, this API returns an INVALID_ARGUMENT error.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchGetAssetsHistory(BatchGetAssetsHistoryRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchGetAssetsHistoryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateFeed</td>
 *      <td><p> Creates a feed in a parent project/folder/organization to listen to its asset updates.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createFeed(CreateFeedRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createFeed(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createFeedCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetFeed</td>
 *      <td><p> Gets details about an asset feed.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getFeed(GetFeedRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getFeed(FeedName name)
 *           <li><p> getFeed(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getFeedCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListFeeds</td>
 *      <td><p> Lists all asset feeds in a parent project/folder/organization.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listFeeds(ListFeedsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listFeeds(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listFeedsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateFeed</td>
 *      <td><p> Updates an asset feed configuration.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateFeed(UpdateFeedRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateFeed(Feed feed)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateFeedCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteFeed</td>
 *      <td><p> Deletes an asset feed.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteFeed(DeleteFeedRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteFeed(FeedName name)
 *           <li><p> deleteFeed(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteFeedCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchAllResources</td>
 *      <td><p> Searches all Google Cloud resources within the specified scope, such as a project, folder, or organization. The caller must be granted the `cloudasset.assets.searchAllResources` permission on the desired scope, otherwise the request will be rejected.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchAllResources(SearchAllResourcesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchAllResources(String scope, String query, List&lt;String&gt; assetTypes)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchAllResourcesPagedCallable()
 *           <li><p> searchAllResourcesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchAllIamPolicies</td>
 *      <td><p> Searches all IAM policies within the specified scope, such as a project, folder, or organization. The caller must be granted the `cloudasset.assets.searchAllIamPolicies` permission on the desired scope, otherwise the request will be rejected.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchAllIamPolicies(SearchAllIamPoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchAllIamPolicies(String scope, String query)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchAllIamPoliciesPagedCallable()
 *           <li><p> searchAllIamPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeIamPolicy</td>
 *      <td><p> Analyzes IAM policies to answer which identities have what accesses on which resources.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeIamPolicy(AnalyzeIamPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeIamPolicyLongrunning</td>
 *      <td><p> Analyzes IAM policies asynchronously to answer which identities have what accesses on which resources, and writes the analysis results to a Google Cloud Storage or a BigQuery destination. For Cloud Storage destination, the output format is the JSON format that represents a [AnalyzeIamPolicyResponse][google.cloud.asset.v1.AnalyzeIamPolicyResponse]. This method implements the [google.longrunning.Operation][google.longrunning.Operation], which allows you to track the operation status. We recommend intervals of at least 2 seconds with exponential backoff retry to poll the operation result. The metadata contains the metadata for the long-running operation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeIamPolicyLongrunningAsync(AnalyzeIamPolicyLongrunningRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeIamPolicyLongrunningOperationCallable()
 *           <li><p> analyzeIamPolicyLongrunningCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeMove</td>
 *      <td><p> Analyze moving a resource to a specified destination without kicking off the actual move. The analysis is best effort depending on the user's permissions of viewing different hierarchical policies and configurations. The policies and configuration are subject to change before the actual resource migration takes place.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeMove(AnalyzeMoveRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeMoveCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> QueryAssets</td>
 *      <td><p> Issue a job that queries assets using a SQL statement compatible with [BigQuery SQL](https://cloud.google.com/bigquery/docs/introduction-sql).
 * <p>  If the query execution finishes within timeout and there's no pagination, the full query results will be returned in the `QueryAssetsResponse`.
 * <p>  Otherwise, full query results can be obtained by issuing extra requests with the `job_reference` from the a previous `QueryAssets` call.
 * <p>  Note, the query result has approximately 10 GB limitation enforced by [BigQuery](https://cloud.google.com/bigquery/docs/best-practices-performance-output). Queries return larger results will result in errors.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> queryAssets(QueryAssetsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> queryAssetsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateSavedQuery</td>
 *      <td><p> Creates a saved query in a parent project/folder/organization.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createSavedQuery(CreateSavedQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createSavedQuery(FolderName parent, SavedQuery savedQuery, String savedQueryId)
 *           <li><p> createSavedQuery(OrganizationName parent, SavedQuery savedQuery, String savedQueryId)
 *           <li><p> createSavedQuery(ProjectName parent, SavedQuery savedQuery, String savedQueryId)
 *           <li><p> createSavedQuery(String parent, SavedQuery savedQuery, String savedQueryId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createSavedQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSavedQuery</td>
 *      <td><p> Gets details about a saved query.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSavedQuery(GetSavedQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSavedQuery(SavedQueryName name)
 *           <li><p> getSavedQuery(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSavedQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSavedQueries</td>
 *      <td><p> Lists all saved queries in a parent project/folder/organization.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSavedQueries(ListSavedQueriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSavedQueries(FolderName parent)
 *           <li><p> listSavedQueries(OrganizationName parent)
 *           <li><p> listSavedQueries(ProjectName parent)
 *           <li><p> listSavedQueries(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSavedQueriesPagedCallable()
 *           <li><p> listSavedQueriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateSavedQuery</td>
 *      <td><p> Updates a saved query.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateSavedQuery(UpdateSavedQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateSavedQuery(SavedQuery savedQuery, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateSavedQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSavedQuery</td>
 *      <td><p> Deletes a saved query.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSavedQuery(DeleteSavedQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteSavedQuery(SavedQueryName name)
 *           <li><p> deleteSavedQuery(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSavedQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> BatchGetEffectiveIamPolicies</td>
 *      <td><p> Gets effective IAM policies for a batch of resources.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> batchGetEffectiveIamPolicies(BatchGetEffectiveIamPoliciesRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> batchGetEffectiveIamPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeOrgPolicies</td>
 *      <td><p> Analyzes organization policies under a scope.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicies(AnalyzeOrgPoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicies(String scope, String constraint, String filter)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeOrgPoliciesPagedCallable()
 *           <li><p> analyzeOrgPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeOrgPolicyGovernedContainers</td>
 *      <td><p> Analyzes organization policies governed containers (projects, folders or organization) under a scope.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedContainers(AnalyzeOrgPolicyGovernedContainersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedContainers(String scope, String constraint, String filter)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedContainersPagedCallable()
 *           <li><p> analyzeOrgPolicyGovernedContainersCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AnalyzeOrgPolicyGovernedAssets</td>
 *      <td><p> Analyzes organization policies governed assets (Google Cloud resources or policies) under a scope. This RPC supports custom constraints and the following canned constraints:
 * <ul>
 * <li>  constraints/ainotebooks.accessMode
 * <li>  constraints/ainotebooks.disableFileDownloads
 * <li>  constraints/ainotebooks.disableRootAccess
 * <li>  constraints/ainotebooks.disableTerminal
 * <li>  constraints/ainotebooks.environmentOptions
 * <li>  constraints/ainotebooks.requireAutoUpgradeSchedule
 * <li>  constraints/ainotebooks.restrictVpcNetworks
 * <li>  constraints/compute.disableGuestAttributesAccess
 * <li>  constraints/compute.disableInstanceDataAccessApis
 * <li>  constraints/compute.disableNestedVirtualization
 * <li>  constraints/compute.disableSerialPortAccess
 * <li>  constraints/compute.disableSerialPortLogging
 * <li>  constraints/compute.disableVpcExternalIpv6
 * <li>  constraints/compute.requireOsLogin
 * <li>  constraints/compute.requireShieldedVm
 * <li>  constraints/compute.restrictLoadBalancerCreationForTypes
 * <li>  constraints/compute.restrictProtocolForwardingCreationForTypes
 * <li>  constraints/compute.restrictXpnProjectLienRemoval
 * <li>  constraints/compute.setNewProjectDefaultToZonalDNSOnly
 * <li>  constraints/compute.skipDefaultNetworkCreation
 * <li>  constraints/compute.trustedImageProjects
 * <li>  constraints/compute.vmCanIpForward
 * <li>  constraints/compute.vmExternalIpAccess
 * <li>  constraints/gcp.detailedAuditLoggingMode
 * <li>  constraints/gcp.resourceLocations
 * <li>  constraints/iam.allowedPolicyMemberDomains
 * <li>  constraints/iam.automaticIamGrantsForDefaultServiceAccounts
 * <li>  constraints/iam.disableServiceAccountCreation
 * <li>  constraints/iam.disableServiceAccountKeyCreation
 * <li>  constraints/iam.disableServiceAccountKeyUpload
 * <li>  constraints/iam.restrictCrossProjectServiceAccountLienRemoval
 * <li>  constraints/iam.serviceAccountKeyExpiryHours
 * <li>  constraints/resourcemanager.accessBoundaries
 * <li>  constraints/resourcemanager.allowedExportDestinations
 * <li>  constraints/sql.restrictAuthorizedNetworks
 * <li>  constraints/sql.restrictNoncompliantDiagnosticDataAccess
 * <li>  constraints/sql.restrictNoncompliantResourceCreation
 * <li>  constraints/sql.restrictPublicIp
 * <li>  constraints/storage.publicAccessPrevention
 * <li>  constraints/storage.restrictAuthTypes
 * <li>  constraints/storage.uniformBucketLevelAccess
 * </ul>
 * <p>  This RPC only returns either resources of types [supported by search APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types) or IAM policies.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedAssets(AnalyzeOrgPolicyGovernedAssetsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedAssets(String scope, String constraint, String filter)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> analyzeOrgPolicyGovernedAssetsPagedCallable()
 *           <li><p> analyzeOrgPolicyGovernedAssetsCallable()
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
 * <p>This class can be customized by passing in a custom instance of AssetServiceSettings to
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
 * AssetServiceSettings assetServiceSettings =
 *     AssetServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AssetServiceClient assetServiceClient = AssetServiceClient.create(assetServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assetServiceClient.close();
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
 * AssetServiceSettings assetServiceSettings =
 *     AssetServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AssetServiceClient assetServiceClient = AssetServiceClient.create(assetServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assetServiceClient.close();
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
 * AssetServiceSettings assetServiceSettings = AssetServiceSettings.newHttpJsonBuilder().build();
 * AssetServiceClient assetServiceClient = AssetServiceClient.create(assetServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * assetServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AssetServiceClient implements BackgroundResource {
  private final @Nullable AssetServiceSettings settings;
  private final AssetServiceStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of AssetServiceClient with default settings. */
  public static final AssetServiceClient create() throws IOException {
    return create(AssetServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AssetServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AssetServiceClient create(AssetServiceSettings settings) throws IOException {
    return new AssetServiceClient(settings);
  }

  /**
   * Constructs an instance of AssetServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(AssetServiceSettings).
   */
  public static final AssetServiceClient create(AssetServiceStub stub) {
    return new AssetServiceClient(stub);
  }

  /**
   * Constructs an instance of AssetServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected AssetServiceClient(AssetServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AssetServiceStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected AssetServiceClient(AssetServiceStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable AssetServiceSettings getSettings() {
    return settings;
  }

  public AssetServiceStub getStub() {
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
   * Exports assets with time and resource types to a given Cloud Storage location/BigQuery table.
   * For Cloud Storage location destinations, the output format is newline-delimited JSON. Each line
   * represents a [google.cloud.asset.v1.Asset][google.cloud.asset.v1.Asset] in the JSON format; for
   * BigQuery table destinations, the output table stores the fields in asset Protobuf as columns.
   * This API implements the [google.longrunning.Operation][google.longrunning.Operation] API, which
   * allows you to keep track of the export. We recommend intervals of at least 2 seconds with
   * exponential retry to poll the export operation result. For regular-size resource parent, the
   * export operation usually finishes within 5 minutes.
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
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ExportAssetsRequest request =
   *       ExportAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setOutputConfig(OutputConfig.newBuilder().build())
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   ExportAssetsResponse response = assetServiceClient.exportAssetsAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<ExportAssetsResponse, ExportAssetsRequest> exportAssetsAsync(
      ExportAssetsRequest request) {
    return exportAssetsOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code exportAssetsAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssetServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Exports assets with time and resource types to a given Cloud Storage location/BigQuery
   * table. For Cloud Storage location destinations, the output format is newline-delimited JSON.
   * Each line represents a [google.cloud.asset.v1.Asset][google.cloud.asset.v1.Asset] in the JSON
   * format; for BigQuery table destinations, the output table stores the fields in asset Protobuf
   * as columns. This API implements the
   * [google.longrunning.Operation][google.longrunning.Operation] API, which allows you to keep
   * track of the export. We recommend intervals of at least 2 seconds with exponential retry to
   * poll the export operation result. For regular-size resource parent, the export operation
   * usually finishes within 5 minutes.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ExportAssetsRequest request =
   *       ExportAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setOutputConfig(OutputConfig.newBuilder().build())
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   OperationFuture<ExportAssetsResponse, ExportAssetsRequest> future =
   *       assetServiceClient.exportAssetsOperationCallable().futureCall(request);
   *   // Do something.
   *   ExportAssetsResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<ExportAssetsRequest, ExportAssetsResponse, ExportAssetsRequest>
      exportAssetsOperationCallable() {
    return stub.exportAssetsOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code exportAssetsAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssetServiceSettings}.
   *
   * <p>Exports assets with time and resource types to a given Cloud Storage location/BigQuery
   * table. For Cloud Storage location destinations, the output format is newline-delimited JSON.
   * Each line represents a [google.cloud.asset.v1.Asset][google.cloud.asset.v1.Asset] in the JSON
   * format; for BigQuery table destinations, the output table stores the fields in asset Protobuf
   * as columns. This API implements the
   * [google.longrunning.Operation][google.longrunning.Operation] API, which allows you to keep
   * track of the export. We recommend intervals of at least 2 seconds with exponential retry to
   * poll the export operation result. For regular-size resource parent, the export operation
   * usually finishes within 5 minutes.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ExportAssetsRequest request =
   *       ExportAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setOutputConfig(OutputConfig.newBuilder().build())
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   ApiFuture<Operation> future = assetServiceClient.exportAssetsCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ExportAssetsRequest, Operation> exportAssetsCallable() {
    return stub.exportAssetsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists assets with time and resource types and returns paged results in response.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ResourceName parent = FolderName.of("[FOLDER]");
   *   for (Asset element : assetServiceClient.listAssets(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Name of the organization, folder, or project the assets belong to.
   *     Format: "organizations/[organization-number]" (such as "organizations/123"),
   *     "projects/[project-id]" (such as "projects/my-project-id"), "projects/[project-number]"
   *     (such as "projects/12345"), or "folders/[folder-number]" (such as "folders/12345").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAssetsPagedResponse listAssets(@Nullable ResourceName parent) {
    ListAssetsRequest request =
        ListAssetsRequest.newBuilder().setParent(parent == null ? null : parent.toString()).build();
    return listAssets(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists assets with time and resource types and returns paged results in response.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String parent = FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString();
   *   for (Asset element : assetServiceClient.listAssets(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Name of the organization, folder, or project the assets belong to.
   *     Format: "organizations/[organization-number]" (such as "organizations/123"),
   *     "projects/[project-id]" (such as "projects/my-project-id"), "projects/[project-number]"
   *     (such as "projects/12345"), or "folders/[folder-number]" (such as "folders/12345").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAssetsPagedResponse listAssets(String parent) {
    ListAssetsRequest request = ListAssetsRequest.newBuilder().setParent(parent).build();
    return listAssets(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists assets with time and resource types and returns paged results in response.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListAssetsRequest request =
   *       ListAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   for (Asset element : assetServiceClient.listAssets(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAssetsPagedResponse listAssets(ListAssetsRequest request) {
    return listAssetsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists assets with time and resource types and returns paged results in response.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListAssetsRequest request =
   *       ListAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   ApiFuture<Asset> future = assetServiceClient.listAssetsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Asset element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAssetsRequest, ListAssetsPagedResponse> listAssetsPagedCallable() {
    return stub.listAssetsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAssets(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Lists assets with time and resource types and returns paged results in response.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListAssetsRequest request =
   *       ListAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setReadTime(Timestamp.newBuilder().build())
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   while (true) {
   *     ListAssetsResponse response = assetServiceClient.listAssetsCallable().call(request);
   *     for (Asset element : response.getAssetsList()) {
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
  public final UnaryCallable<ListAssetsRequest, ListAssetsResponse> listAssetsCallable() {
    return stub.listAssetsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Batch gets the update history of assets that overlap a time window. For IAM_POLICY content,
   * this API outputs history when the asset and its attached IAM POLICY both exist. This can create
   * gaps in the output history. Otherwise, this API outputs history with asset in both non-delete
   * or deleted status. If a specified asset does not exist, this API returns an INVALID_ARGUMENT
   * error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   BatchGetAssetsHistoryRequest request =
   *       BatchGetAssetsHistoryRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .addAllAssetNames(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setReadTimeWindow(TimeWindow.newBuilder().build())
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   BatchGetAssetsHistoryResponse response = assetServiceClient.batchGetAssetsHistory(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchGetAssetsHistoryResponse batchGetAssetsHistory(
      BatchGetAssetsHistoryRequest request) {
    return batchGetAssetsHistoryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code batchGetAssetsHistory(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Batch gets the update history of assets that overlap a time window. For IAM_POLICY content,
   * this API outputs history when the asset and its attached IAM POLICY both exist. This can create
   * gaps in the output history. Otherwise, this API outputs history with asset in both non-delete
   * or deleted status. If a specified asset does not exist, this API returns an INVALID_ARGUMENT
   * error.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   BatchGetAssetsHistoryRequest request =
   *       BatchGetAssetsHistoryRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .addAllAssetNames(new ArrayList<String>())
   *           .setContentType(ContentType.forNumber(0))
   *           .setReadTimeWindow(TimeWindow.newBuilder().build())
   *           .addAllRelationshipTypes(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchGetAssetsHistoryResponse> future =
   *       assetServiceClient.batchGetAssetsHistoryCallable().futureCall(request);
   *   // Do something.
   *   BatchGetAssetsHistoryResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<BatchGetAssetsHistoryRequest, BatchGetAssetsHistoryResponse>
      batchGetAssetsHistoryCallable() {
    return stub.batchGetAssetsHistoryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a feed in a parent project/folder/organization to listen to its asset updates.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String parent = "parent-995424086";
   *   Feed response = assetServiceClient.createFeed(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The name of the project/folder/organization where this feed should be
   *     created in. It can only be an organization number (such as "organizations/123"), a folder
   *     number (such as "folders/123"), a project ID (such as "projects/my-project-id"), or a
   *     project number (such as "projects/12345").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed createFeed(String parent) {
    CreateFeedRequest request = CreateFeedRequest.newBuilder().setParent(parent).build();
    return createFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a feed in a parent project/folder/organization to listen to its asset updates.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   CreateFeedRequest request =
   *       CreateFeedRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setFeedId("feedId-1278410919")
   *           .setFeed(Feed.newBuilder().build())
   *           .build();
   *   Feed response = assetServiceClient.createFeed(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed createFeed(CreateFeedRequest request) {
    return createFeedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createFeed(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Creates a feed in a parent project/folder/organization to listen to its asset updates.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   CreateFeedRequest request =
   *       CreateFeedRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setFeedId("feedId-1278410919")
   *           .setFeed(Feed.newBuilder().build())
   *           .build();
   *   ApiFuture<Feed> future = assetServiceClient.createFeedCallable().futureCall(request);
   *   // Do something.
   *   Feed response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateFeedRequest, Feed> createFeedCallable() {
    return stub.createFeedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   FeedName name = FeedName.ofProjectFeedName("[PROJECT]", "[FEED]");
   *   Feed response = assetServiceClient.getFeed(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the Feed and it must be in the format of:
   *     projects/project_number/feeds/feed_id folders/folder_number/feeds/feed_id
   *     organizations/organization_number/feeds/feed_id
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed getFeed(@Nullable FeedName name) {
    GetFeedRequest request =
        GetFeedRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String name = FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString();
   *   Feed response = assetServiceClient.getFeed(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the Feed and it must be in the format of:
   *     projects/project_number/feeds/feed_id folders/folder_number/feeds/feed_id
   *     organizations/organization_number/feeds/feed_id
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed getFeed(String name) {
    GetFeedRequest request = GetFeedRequest.newBuilder().setName(name).build();
    return getFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   GetFeedRequest request =
   *       GetFeedRequest.newBuilder()
   *           .setName(FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString())
   *           .build();
   *   Feed response = assetServiceClient.getFeed(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed getFeed(GetFeedRequest request) {
    return getFeedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getFeed(...)} on this client
   * and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries or
   * timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Gets details about an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   GetFeedRequest request =
   *       GetFeedRequest.newBuilder()
   *           .setName(FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString())
   *           .build();
   *   ApiFuture<Feed> future = assetServiceClient.getFeedCallable().futureCall(request);
   *   // Do something.
   *   Feed response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetFeedRequest, Feed> getFeedCallable() {
    return stub.getFeedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all asset feeds in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String parent = "parent-995424086";
   *   ListFeedsResponse response = assetServiceClient.listFeeds(parent);
   * }
   * }</pre>
   *
   * @param parent Required. The parent project/folder/organization whose feeds are to be listed. It
   *     can only be using project/folder/organization number (such as "folders/12345")", or a
   *     project ID (such as "projects/my-project-id").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListFeedsResponse listFeeds(String parent) {
    ListFeedsRequest request = ListFeedsRequest.newBuilder().setParent(parent).build();
    return listFeeds(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all asset feeds in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListFeedsRequest request =
   *       ListFeedsRequest.newBuilder().setParent("parent-995424086").build();
   *   ListFeedsResponse response = assetServiceClient.listFeeds(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListFeedsResponse listFeeds(ListFeedsRequest request) {
    return listFeedsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code listFeeds(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Lists all asset feeds in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListFeedsRequest request =
   *       ListFeedsRequest.newBuilder().setParent("parent-995424086").build();
   *   ApiFuture<ListFeedsResponse> future =
   *       assetServiceClient.listFeedsCallable().futureCall(request);
   *   // Do something.
   *   ListFeedsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ListFeedsRequest, ListFeedsResponse> listFeedsCallable() {
    return stub.listFeedsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an asset feed configuration.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   Feed feed = Feed.newBuilder().build();
   *   Feed response = assetServiceClient.updateFeed(feed);
   * }
   * }</pre>
   *
   * @param feed Required. The new values of feed details. It must match an existing feed and the
   *     field `name` must be in the format of: projects/project_number/feeds/feed_id or
   *     folders/folder_number/feeds/feed_id or organizations/organization_number/feeds/feed_id.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed updateFeed(Feed feed) {
    UpdateFeedRequest request = UpdateFeedRequest.newBuilder().setFeed(feed).build();
    return updateFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an asset feed configuration.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   UpdateFeedRequest request =
   *       UpdateFeedRequest.newBuilder()
   *           .setFeed(Feed.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Feed response = assetServiceClient.updateFeed(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Feed updateFeed(UpdateFeedRequest request) {
    return updateFeedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateFeed(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Updates an asset feed configuration.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   UpdateFeedRequest request =
   *       UpdateFeedRequest.newBuilder()
   *           .setFeed(Feed.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Feed> future = assetServiceClient.updateFeedCallable().futureCall(request);
   *   // Do something.
   *   Feed response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateFeedRequest, Feed> updateFeedCallable() {
    return stub.updateFeedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   FeedName name = FeedName.ofProjectFeedName("[PROJECT]", "[FEED]");
   *   assetServiceClient.deleteFeed(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the feed and it must be in the format of:
   *     projects/project_number/feeds/feed_id folders/folder_number/feeds/feed_id
   *     organizations/organization_number/feeds/feed_id
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteFeed(@Nullable FeedName name) {
    DeleteFeedRequest request =
        DeleteFeedRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String name = FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString();
   *   assetServiceClient.deleteFeed(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the feed and it must be in the format of:
   *     projects/project_number/feeds/feed_id folders/folder_number/feeds/feed_id
   *     organizations/organization_number/feeds/feed_id
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteFeed(String name) {
    DeleteFeedRequest request = DeleteFeedRequest.newBuilder().setName(name).build();
    deleteFeed(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   DeleteFeedRequest request =
   *       DeleteFeedRequest.newBuilder()
   *           .setName(FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString())
   *           .build();
   *   assetServiceClient.deleteFeed(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteFeed(DeleteFeedRequest request) {
    deleteFeedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteFeed(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Deletes an asset feed.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   DeleteFeedRequest request =
   *       DeleteFeedRequest.newBuilder()
   *           .setName(FeedName.ofProjectFeedName("[PROJECT]", "[FEED]").toString())
   *           .build();
   *   ApiFuture<Empty> future = assetServiceClient.deleteFeedCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteFeedRequest, Empty> deleteFeedCallable() {
    return stub.deleteFeedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all Google Cloud resources within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllResources` permission
   * on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String scope = "scope109264468";
   *   String query = "query107944136";
   *   List<String> assetTypes = new ArrayList<>();
   *   for (ResourceSearchResult element :
   *       assetServiceClient.searchAllResources(scope, query, assetTypes).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param scope Required. A scope can be a project, a folder, or an organization. The search is
   *     limited to the resources within the `scope`. The caller must be granted the
   *     [`cloudasset.assets.searchAllResources`](https://cloud.google.com/asset-inventory/docs/access-control#required_permissions)
   *     permission on the desired scope.
   *     <p>The allowed values are:
   *     <ul>
   *       <li>projects/{PROJECT_ID} (e.g., "projects/foo-bar")
   *       <li>projects/{PROJECT_NUMBER} (e.g., "projects/12345678")
   *       <li>folders/{FOLDER_NUMBER} (e.g., "folders/1234567")
   *       <li>organizations/{ORGANIZATION_NUMBER} (e.g., "organizations/123456")
   *     </ul>
   *
   * @param query Optional. The query statement. See [how to construct a
   *     query](https://cloud.google.com/asset-inventory/docs/searching-resources#how_to_construct_a_query)
   *     for more information. If not specified or empty, it will search all the resources within
   *     the specified `scope`.
   *     <p>Examples:
   *     <ul>
   *       <li>`name:Important` to find Google Cloud resources whose name contains `Important` as a
   *           word.
   *       <li>`name=Important` to find the Google Cloud resource whose name is exactly `Important`.
   *       <li>`displayName:Impor&#42;` to find Google Cloud resources whose display name contains
   *           `Impor` as a prefix of any word in the field.
   *       <li>`location:us-west&#42;` to find Google Cloud resources whose location contains both
   *           `us` and `west` as prefixes.
   *       <li>`labels:prod` to find Google Cloud resources whose labels contain `prod` as a key or
   *           value.
   *       <li>`labels.env:prod` to find Google Cloud resources that have a label `env` and its
   *           value is `prod`.
   *       <li>`labels.env:&#42;` to find Google Cloud resources that have a label `env`.
   *       <li>`tagKeys:env` to find Google Cloud resources that have directly attached tags where
   *           the
   *           [`TagKey.namespacedName`](https://cloud.google.com/resource-manager/reference/rest/v3/tagKeys#resource:-tagkey)
   *           contains `env`.
   *       <li>`tagValues:prod&#42;` to find Google Cloud resources that have directly attached tags
   *           where the
   *           [`TagValue.namespacedName`](https://cloud.google.com/resource-manager/reference/rest/v3/tagValues#resource:-tagvalue)
   *           contains a word prefixed by `prod`.
   *       <li>`tagValueIds=tagValues/123` to find Google Cloud resources that have directly
   *           attached tags where the
   *           [`TagValue.name`](https://cloud.google.com/resource-manager/reference/rest/v3/tagValues#resource:-tagvalue)
   *           is exactly `tagValues/123`.
   *       <li>`effectiveTagKeys:env` to find Google Cloud resources that have directly attached or
   *           inherited tags where the
   *           [`TagKey.namespacedName`](https://cloud.google.com/resource-manager/reference/rest/v3/tagKeys#resource:-tagkey)
   *           contains `env`.
   *       <li>`effectiveTagValues:prod&#42;` to find Google Cloud resources that have directly
   *           attached or inherited tags where the
   *           [`TagValue.namespacedName`](https://cloud.google.com/resource-manager/reference/rest/v3/tagValues#resource:-tagvalue)
   *           contains a word prefixed by `prod`.
   *       <li>`effectiveTagValueIds=tagValues/123` to find Google Cloud resources that have
   *           directly attached or inherited tags where the
   *           [`TagValue.name`](https://cloud.google.com/resource-manager/reference/rest/v3/tagValues#resource:-tagvalue)
   *           is exactly `tagValues/123`.
   *       <li>`kmsKey:key` to find Google Cloud resources encrypted with a customer-managed
   *           encryption key whose name contains `key` as a word. This field is deprecated. Use the
   *           `kmsKeys` field to retrieve Cloud KMS key information.
   *       <li>`kmsKeys:key` to find Google Cloud resources encrypted with customer-managed
   *           encryption keys whose name contains the word `key`.
   *       <li>`relationships:instance-group-1` to find Google Cloud resources that have
   *           relationships with `instance-group-1` in the related resource name.
   *       <li>`relationships:INSTANCE_TO_INSTANCEGROUP` to find Compute Engine instances that have
   *           relationships of type `INSTANCE_TO_INSTANCEGROUP`.
   *       <li>`relationships.INSTANCE_TO_INSTANCEGROUP:instance-group-1` to find Compute Engine
   *           instances that have relationships with `instance-group-1` in the Compute Engine
   *           instance group resource name, for relationship type `INSTANCE_TO_INSTANCEGROUP`.
   *       <li>`sccSecurityMarks.key=value` to find Cloud resources that are attached with security
   *           marks whose key is `key` and value is `value`.
   *       <li>`sccSecurityMarks.key:&#42;` to find Cloud resources that are attached with security
   *           marks whose key is `key`.
   *       <li>`state:ACTIVE` to find Google Cloud resources whose state contains `ACTIVE` as a
   *           word.
   *       <li>`NOT state:ACTIVE` to find Google Cloud resources whose state doesn't contain
   *           `ACTIVE` as a word.
   *       <li>`createTime&lt;1609459200` to find Google Cloud resources that were created before
   *           `2021-01-01 00:00:00 UTC`. `1609459200` is the epoch timestamp of `2021-01-01
   *           00:00:00 UTC` in seconds.
   *       <li>`updateTime&gt;1609459200` to find Google Cloud resources that were updated after
   *           `2021-01-01 00:00:00 UTC`. `1609459200` is the epoch timestamp of `2021-01-01
   *           00:00:00 UTC` in seconds.
   *       <li>`Important` to find Google Cloud resources that contain `Important` as a word in any
   *           of the searchable fields.
   *       <li>`Impor&#42;` to find Google Cloud resources that contain `Impor` as a prefix of any
   *           word in any of the searchable fields.
   *       <li>`Important location:(us-west1 OR global)` to find Google Cloud resources that contain
   *           `Important` as a word in any of the searchable fields and are also located in the
   *           `us-west1` region or the `global` location.
   *     </ul>
   *
   * @param assetTypes Optional. A list of asset types that this request searches for. If empty, it
   *     will search all the asset types [supported by search
   *     APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types).
   *     <p>Regular expressions are also supported. For example:
   *     <ul>
   *       <li>"compute.googleapis.com.&#42;" snapshots resources whose asset type starts with
   *           "compute.googleapis.com".
   *       <li>".&#42;Instance" snapshots resources whose asset type ends with "Instance".
   *       <li>".&#42;Instance.&#42;" snapshots resources whose asset type contains "Instance".
   *     </ul>
   *     <p>See [RE2](https://github.com/google/re2/wiki/Syntax) for all supported regular
   *     expression syntax. If the regular expression does not match any supported asset type, an
   *     INVALID_ARGUMENT error will be returned.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAllResourcesPagedResponse searchAllResources(
      String scope, String query, List<String> assetTypes) {
    SearchAllResourcesRequest request =
        SearchAllResourcesRequest.newBuilder()
            .setScope(scope)
            .setQuery(query)
            .addAllAssetTypes(assetTypes)
            .build();
    return searchAllResources(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all Google Cloud resources within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllResources` permission
   * on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllResourcesRequest request =
   *       SearchAllResourcesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setReadMask(FieldMask.newBuilder().build())
   *           .build();
   *   for (ResourceSearchResult element :
   *       assetServiceClient.searchAllResources(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAllResourcesPagedResponse searchAllResources(
      SearchAllResourcesRequest request) {
    return searchAllResourcesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all Google Cloud resources within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllResources` permission
   * on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllResourcesRequest request =
   *       SearchAllResourcesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setReadMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<ResourceSearchResult> future =
   *       assetServiceClient.searchAllResourcesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ResourceSearchResult element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchAllResourcesRequest, SearchAllResourcesPagedResponse>
      searchAllResourcesPagedCallable() {
    return stub.searchAllResourcesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchAllResources(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Searches all Google Cloud resources within the specified scope, such as a project, folder,
   * or organization. The caller must be granted the `cloudasset.assets.searchAllResources`
   * permission on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllResourcesRequest request =
   *       SearchAllResourcesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setOrderBy("orderBy-1207110587")
   *           .setReadMask(FieldMask.newBuilder().build())
   *           .build();
   *   while (true) {
   *     SearchAllResourcesResponse response =
   *         assetServiceClient.searchAllResourcesCallable().call(request);
   *     for (ResourceSearchResult element : response.getResultsList()) {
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
  public final UnaryCallable<SearchAllResourcesRequest, SearchAllResourcesResponse>
      searchAllResourcesCallable() {
    return stub.searchAllResourcesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all IAM policies within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllIamPolicies`
   * permission on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String scope = "scope109264468";
   *   String query = "query107944136";
   *   for (IamPolicySearchResult element :
   *       assetServiceClient.searchAllIamPolicies(scope, query).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param scope Required. A scope can be a project, a folder, or an organization. The search is
   *     limited to the IAM policies within the `scope`. The caller must be granted the
   *     [`cloudasset.assets.searchAllIamPolicies`](https://cloud.google.com/asset-inventory/docs/access-control#required_permissions)
   *     permission on the desired scope.
   *     <p>The allowed values are:
   *     <ul>
   *       <li>projects/{PROJECT_ID} (e.g., "projects/foo-bar")
   *       <li>projects/{PROJECT_NUMBER} (e.g., "projects/12345678")
   *       <li>folders/{FOLDER_NUMBER} (e.g., "folders/1234567")
   *       <li>organizations/{ORGANIZATION_NUMBER} (e.g., "organizations/123456")
   *     </ul>
   *
   * @param query Optional. The query statement. See [how to construct a
   *     query](https://cloud.google.com/asset-inventory/docs/searching-iam-policies#how_to_construct_a_query)
   *     for more information. If not specified or empty, it will search all the IAM policies within
   *     the specified `scope`. Note that the query string is compared against each IAM policy
   *     binding, including its principals, roles, and IAM conditions. The returned IAM policies
   *     will only contain the bindings that match your query. To learn more about the IAM policy
   *     structure, see the [IAM policy
   *     documentation](https://cloud.google.com/iam/help/allow-policies/structure).
   *     <p>Examples:
   *     <ul>
   *       <li>`policy:amy{@literal @}gmail.com` to find IAM policy bindings that specify user
   *           "amy{@literal @}gmail.com".
   *       <li>`policy:roles/compute.admin` to find IAM policy bindings that specify the Compute
   *           Admin role.
   *       <li>`policy:comp&#42;` to find IAM policy bindings that contain "comp" as a prefix of any
   *           word in the binding.
   *       <li>`policy.role.permissions:storage.buckets.update` to find IAM policy bindings that
   *           specify a role containing "storage.buckets.update" permission. Note that if callers
   *           don't have `iam.roles.get` access to a role's included permissions, policy bindings
   *           that specify this role will be dropped from the search results.
   *       <li>`policy.role.permissions:upd&#42;` to find IAM policy bindings that specify a role
   *           containing "upd" as a prefix of any word in the role permission. Note that if callers
   *           don't have `iam.roles.get` access to a role's included permissions, policy bindings
   *           that specify this role will be dropped from the search results.
   *       <li>`resource:organizations/123456` to find IAM policy bindings that are set on
   *           "organizations/123456".
   *       <li>`resource=//cloudresourcemanager.googleapis.com/projects/myproject` to find IAM
   *           policy bindings that are set on the project named "myproject".
   *       <li>`Important` to find IAM policy bindings that contain "Important" as a word in any of
   *           the searchable fields (except for the included permissions).
   *       <li>`resource:(instance1 OR instance2) policy:amy` to find IAM policy bindings that are
   *           set on resources "instance1" or "instance2" and also specify user "amy".
   *       <li>`roles:roles/compute.admin` to find IAM policy bindings that specify the Compute
   *           Admin role.
   *       <li>`memberTypes:user` to find IAM policy bindings that contain the principal type
   *           "user".
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAllIamPoliciesPagedResponse searchAllIamPolicies(String scope, String query) {
    SearchAllIamPoliciesRequest request =
        SearchAllIamPoliciesRequest.newBuilder().setScope(scope).setQuery(query).build();
    return searchAllIamPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all IAM policies within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllIamPolicies`
   * permission on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllIamPoliciesRequest request =
   *       SearchAllIamPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (IamPolicySearchResult element :
   *       assetServiceClient.searchAllIamPolicies(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchAllIamPoliciesPagedResponse searchAllIamPolicies(
      SearchAllIamPoliciesRequest request) {
    return searchAllIamPoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Searches all IAM policies within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllIamPolicies`
   * permission on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllIamPoliciesRequest request =
   *       SearchAllIamPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<IamPolicySearchResult> future =
   *       assetServiceClient.searchAllIamPoliciesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (IamPolicySearchResult element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchAllIamPoliciesRequest, SearchAllIamPoliciesPagedResponse>
      searchAllIamPoliciesPagedCallable() {
    return stub.searchAllIamPoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchAllIamPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Searches all IAM policies within the specified scope, such as a project, folder, or
   * organization. The caller must be granted the `cloudasset.assets.searchAllIamPolicies`
   * permission on the desired scope, otherwise the request will be rejected.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SearchAllIamPoliciesRequest request =
   *       SearchAllIamPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setQuery("query107944136")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllAssetTypes(new ArrayList<String>())
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     SearchAllIamPoliciesResponse response =
   *         assetServiceClient.searchAllIamPoliciesCallable().call(request);
   *     for (IamPolicySearchResult element : response.getResultsList()) {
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
  public final UnaryCallable<SearchAllIamPoliciesRequest, SearchAllIamPoliciesResponse>
      searchAllIamPoliciesCallable() {
    return stub.searchAllIamPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes IAM policies to answer which identities have what accesses on which resources.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeIamPolicyRequest request =
   *       AnalyzeIamPolicyRequest.newBuilder()
   *           .setAnalysisQuery(IamPolicyAnalysisQuery.newBuilder().build())
   *           .setSavedAnalysisQuery("savedAnalysisQuery376058885")
   *           .setExecutionTimeout(Duration.newBuilder().build())
   *           .build();
   *   AnalyzeIamPolicyResponse response = assetServiceClient.analyzeIamPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeIamPolicyResponse analyzeIamPolicy(AnalyzeIamPolicyRequest request) {
    return analyzeIamPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code analyzeIamPolicy(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Analyzes IAM policies to answer which identities have what accesses on which resources.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeIamPolicyRequest request =
   *       AnalyzeIamPolicyRequest.newBuilder()
   *           .setAnalysisQuery(IamPolicyAnalysisQuery.newBuilder().build())
   *           .setSavedAnalysisQuery("savedAnalysisQuery376058885")
   *           .setExecutionTimeout(Duration.newBuilder().build())
   *           .build();
   *   ApiFuture<AnalyzeIamPolicyResponse> future =
   *       assetServiceClient.analyzeIamPolicyCallable().futureCall(request);
   *   // Do something.
   *   AnalyzeIamPolicyResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AnalyzeIamPolicyRequest, AnalyzeIamPolicyResponse>
      analyzeIamPolicyCallable() {
    return stub.analyzeIamPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes IAM policies asynchronously to answer which identities have what accesses on which
   * resources, and writes the analysis results to a Google Cloud Storage or a BigQuery destination.
   * For Cloud Storage destination, the output format is the JSON format that represents a
   * [AnalyzeIamPolicyResponse][google.cloud.asset.v1.AnalyzeIamPolicyResponse]. This method
   * implements the [google.longrunning.Operation][google.longrunning.Operation], which allows you
   * to track the operation status. We recommend intervals of at least 2 seconds with exponential
   * backoff retry to poll the operation result. The metadata contains the metadata for the
   * long-running operation.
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
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeIamPolicyLongrunningRequest request =
   *       AnalyzeIamPolicyLongrunningRequest.newBuilder()
   *           .setAnalysisQuery(IamPolicyAnalysisQuery.newBuilder().build())
   *           .setSavedAnalysisQuery("savedAnalysisQuery376058885")
   *           .setOutputConfig(IamPolicyAnalysisOutputConfig.newBuilder().build())
   *           .build();
   *   AnalyzeIamPolicyLongrunningResponse response =
   *       assetServiceClient.analyzeIamPolicyLongrunningAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<
          AnalyzeIamPolicyLongrunningResponse, AnalyzeIamPolicyLongrunningMetadata>
      analyzeIamPolicyLongrunningAsync(AnalyzeIamPolicyLongrunningRequest request) {
    return analyzeIamPolicyLongrunningOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code analyzeIamPolicyLongrunningAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssetServiceSettings}, and keep this client open until the operation completes.
   *
   * <p>Analyzes IAM policies asynchronously to answer which identities have what accesses on which
   * resources, and writes the analysis results to a Google Cloud Storage or a BigQuery destination.
   * For Cloud Storage destination, the output format is the JSON format that represents a
   * [AnalyzeIamPolicyResponse][google.cloud.asset.v1.AnalyzeIamPolicyResponse]. This method
   * implements the [google.longrunning.Operation][google.longrunning.Operation], which allows you
   * to track the operation status. We recommend intervals of at least 2 seconds with exponential
   * backoff retry to poll the operation result. The metadata contains the metadata for the
   * long-running operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeIamPolicyLongrunningRequest request =
   *       AnalyzeIamPolicyLongrunningRequest.newBuilder()
   *           .setAnalysisQuery(IamPolicyAnalysisQuery.newBuilder().build())
   *           .setSavedAnalysisQuery("savedAnalysisQuery376058885")
   *           .setOutputConfig(IamPolicyAnalysisOutputConfig.newBuilder().build())
   *           .build();
   *   OperationFuture<AnalyzeIamPolicyLongrunningResponse, AnalyzeIamPolicyLongrunningMetadata>
   *       future =
   *           assetServiceClient.analyzeIamPolicyLongrunningOperationCallable().futureCall(request);
   *   // Do something.
   *   AnalyzeIamPolicyLongrunningResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          AnalyzeIamPolicyLongrunningRequest,
          AnalyzeIamPolicyLongrunningResponse,
          AnalyzeIamPolicyLongrunningMetadata>
      analyzeIamPolicyLongrunningOperationCallable() {
    return stub.analyzeIamPolicyLongrunningOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code analyzeIamPolicyLongrunningAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AssetServiceSettings}.
   *
   * <p>Analyzes IAM policies asynchronously to answer which identities have what accesses on which
   * resources, and writes the analysis results to a Google Cloud Storage or a BigQuery destination.
   * For Cloud Storage destination, the output format is the JSON format that represents a
   * [AnalyzeIamPolicyResponse][google.cloud.asset.v1.AnalyzeIamPolicyResponse]. This method
   * implements the [google.longrunning.Operation][google.longrunning.Operation], which allows you
   * to track the operation status. We recommend intervals of at least 2 seconds with exponential
   * backoff retry to poll the operation result. The metadata contains the metadata for the
   * long-running operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeIamPolicyLongrunningRequest request =
   *       AnalyzeIamPolicyLongrunningRequest.newBuilder()
   *           .setAnalysisQuery(IamPolicyAnalysisQuery.newBuilder().build())
   *           .setSavedAnalysisQuery("savedAnalysisQuery376058885")
   *           .setOutputConfig(IamPolicyAnalysisOutputConfig.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future =
   *       assetServiceClient.analyzeIamPolicyLongrunningCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AnalyzeIamPolicyLongrunningRequest, Operation>
      analyzeIamPolicyLongrunningCallable() {
    return stub.analyzeIamPolicyLongrunningCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyze moving a resource to a specified destination without kicking off the actual move. The
   * analysis is best effort depending on the user's permissions of viewing different hierarchical
   * policies and configurations. The policies and configuration are subject to change before the
   * actual resource migration takes place.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeMoveRequest request =
   *       AnalyzeMoveRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setDestinationParent(FolderName.of("[FOLDER]").toString())
   *           .build();
   *   AnalyzeMoveResponse response = assetServiceClient.analyzeMove(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeMoveResponse analyzeMove(AnalyzeMoveRequest request) {
    return analyzeMoveCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code analyzeMove(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Analyze moving a resource to a specified destination without kicking off the actual move.
   * The analysis is best effort depending on the user's permissions of viewing different
   * hierarchical policies and configurations. The policies and configuration are subject to change
   * before the actual resource migration takes place.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeMoveRequest request =
   *       AnalyzeMoveRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setDestinationParent(FolderName.of("[FOLDER]").toString())
   *           .build();
   *   ApiFuture<AnalyzeMoveResponse> future =
   *       assetServiceClient.analyzeMoveCallable().futureCall(request);
   *   // Do something.
   *   AnalyzeMoveResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AnalyzeMoveRequest, AnalyzeMoveResponse> analyzeMoveCallable() {
    return stub.analyzeMoveCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Issue a job that queries assets using a SQL statement compatible with [BigQuery
   * SQL](https://cloud.google.com/bigquery/docs/introduction-sql).
   *
   * <p>If the query execution finishes within timeout and there's no pagination, the full query
   * results will be returned in the `QueryAssetsResponse`.
   *
   * <p>Otherwise, full query results can be obtained by issuing extra requests with the
   * `job_reference` from the a previous `QueryAssets` call.
   *
   * <p>Note, the query result has approximately 10 GB limitation enforced by
   * [BigQuery](https://cloud.google.com/bigquery/docs/best-practices-performance-output). Queries
   * return larger results will result in errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   QueryAssetsRequest request =
   *       QueryAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setTimeout(Duration.newBuilder().build())
   *           .setOutputConfig(QueryAssetsOutputConfig.newBuilder().build())
   *           .build();
   *   QueryAssetsResponse response = assetServiceClient.queryAssets(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final QueryAssetsResponse queryAssets(QueryAssetsRequest request) {
    return queryAssetsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code queryAssets(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Issue a job that queries assets using a SQL statement compatible with [BigQuery
   * SQL](https://cloud.google.com/bigquery/docs/introduction-sql).
   *
   * <p>If the query execution finishes within timeout and there's no pagination, the full query
   * results will be returned in the `QueryAssetsResponse`.
   *
   * <p>Otherwise, full query results can be obtained by issuing extra requests with the
   * `job_reference` from the a previous `QueryAssets` call.
   *
   * <p>Note, the query result has approximately 10 GB limitation enforced by
   * [BigQuery](https://cloud.google.com/bigquery/docs/best-practices-performance-output). Queries
   * return larger results will result in errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   QueryAssetsRequest request =
   *       QueryAssetsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setTimeout(Duration.newBuilder().build())
   *           .setOutputConfig(QueryAssetsOutputConfig.newBuilder().build())
   *           .build();
   *   ApiFuture<QueryAssetsResponse> future =
   *       assetServiceClient.queryAssetsCallable().futureCall(request);
   *   // Do something.
   *   QueryAssetsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<QueryAssetsRequest, QueryAssetsResponse> queryAssetsCallable() {
    return stub.queryAssetsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   FolderName parent = FolderName.of("[FOLDER]");
   *   SavedQuery savedQuery = SavedQuery.newBuilder().build();
   *   String savedQueryId = "savedQueryId378086268";
   *   SavedQuery response = assetServiceClient.createSavedQuery(parent, savedQuery, savedQueryId);
   * }
   * }</pre>
   *
   * @param parent Required. The name of the project/folder/organization where this saved_query
   *     should be created in. It can only be an organization number (such as "organizations/123"),
   *     a folder number (such as "folders/123"), a project ID (such as "projects/my-project-id"),
   *     or a project number (such as "projects/12345").
   * @param savedQuery Required. The saved_query details. The `name` field must be empty as it will
   *     be generated based on the parent and saved_query_id.
   * @param savedQueryId Required. The ID to use for the saved query, which must be unique in the
   *     specified parent. It will become the final component of the saved query's resource name.
   *     <p>This value should be 4-63 characters, and valid characters are `[a-z][0-9]-`.
   *     <p>Notice that this field is required in the saved query creation, and the `name` field of
   *     the `saved_query` will be ignored.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery createSavedQuery(
      @Nullable FolderName parent, SavedQuery savedQuery, String savedQueryId) {
    CreateSavedQueryRequest request =
        CreateSavedQueryRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSavedQuery(savedQuery)
            .setSavedQueryId(savedQueryId)
            .build();
    return createSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   OrganizationName parent = OrganizationName.of("[ORGANIZATION]");
   *   SavedQuery savedQuery = SavedQuery.newBuilder().build();
   *   String savedQueryId = "savedQueryId378086268";
   *   SavedQuery response = assetServiceClient.createSavedQuery(parent, savedQuery, savedQueryId);
   * }
   * }</pre>
   *
   * @param parent Required. The name of the project/folder/organization where this saved_query
   *     should be created in. It can only be an organization number (such as "organizations/123"),
   *     a folder number (such as "folders/123"), a project ID (such as "projects/my-project-id"),
   *     or a project number (such as "projects/12345").
   * @param savedQuery Required. The saved_query details. The `name` field must be empty as it will
   *     be generated based on the parent and saved_query_id.
   * @param savedQueryId Required. The ID to use for the saved query, which must be unique in the
   *     specified parent. It will become the final component of the saved query's resource name.
   *     <p>This value should be 4-63 characters, and valid characters are `[a-z][0-9]-`.
   *     <p>Notice that this field is required in the saved query creation, and the `name` field of
   *     the `saved_query` will be ignored.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery createSavedQuery(
      @Nullable OrganizationName parent, SavedQuery savedQuery, String savedQueryId) {
    CreateSavedQueryRequest request =
        CreateSavedQueryRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSavedQuery(savedQuery)
            .setSavedQueryId(savedQueryId)
            .build();
    return createSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   SavedQuery savedQuery = SavedQuery.newBuilder().build();
   *   String savedQueryId = "savedQueryId378086268";
   *   SavedQuery response = assetServiceClient.createSavedQuery(parent, savedQuery, savedQueryId);
   * }
   * }</pre>
   *
   * @param parent Required. The name of the project/folder/organization where this saved_query
   *     should be created in. It can only be an organization number (such as "organizations/123"),
   *     a folder number (such as "folders/123"), a project ID (such as "projects/my-project-id"),
   *     or a project number (such as "projects/12345").
   * @param savedQuery Required. The saved_query details. The `name` field must be empty as it will
   *     be generated based on the parent and saved_query_id.
   * @param savedQueryId Required. The ID to use for the saved query, which must be unique in the
   *     specified parent. It will become the final component of the saved query's resource name.
   *     <p>This value should be 4-63 characters, and valid characters are `[a-z][0-9]-`.
   *     <p>Notice that this field is required in the saved query creation, and the `name` field of
   *     the `saved_query` will be ignored.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery createSavedQuery(
      @Nullable ProjectName parent, SavedQuery savedQuery, String savedQueryId) {
    CreateSavedQueryRequest request =
        CreateSavedQueryRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSavedQuery(savedQuery)
            .setSavedQueryId(savedQueryId)
            .build();
    return createSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   SavedQuery savedQuery = SavedQuery.newBuilder().build();
   *   String savedQueryId = "savedQueryId378086268";
   *   SavedQuery response = assetServiceClient.createSavedQuery(parent, savedQuery, savedQueryId);
   * }
   * }</pre>
   *
   * @param parent Required. The name of the project/folder/organization where this saved_query
   *     should be created in. It can only be an organization number (such as "organizations/123"),
   *     a folder number (such as "folders/123"), a project ID (such as "projects/my-project-id"),
   *     or a project number (such as "projects/12345").
   * @param savedQuery Required. The saved_query details. The `name` field must be empty as it will
   *     be generated based on the parent and saved_query_id.
   * @param savedQueryId Required. The ID to use for the saved query, which must be unique in the
   *     specified parent. It will become the final component of the saved query's resource name.
   *     <p>This value should be 4-63 characters, and valid characters are `[a-z][0-9]-`.
   *     <p>Notice that this field is required in the saved query creation, and the `name` field of
   *     the `saved_query` will be ignored.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery createSavedQuery(
      String parent, SavedQuery savedQuery, String savedQueryId) {
    CreateSavedQueryRequest request =
        CreateSavedQueryRequest.newBuilder()
            .setParent(parent)
            .setSavedQuery(savedQuery)
            .setSavedQueryId(savedQueryId)
            .build();
    return createSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   CreateSavedQueryRequest request =
   *       CreateSavedQueryRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setSavedQuery(SavedQuery.newBuilder().build())
   *           .setSavedQueryId("savedQueryId378086268")
   *           .build();
   *   SavedQuery response = assetServiceClient.createSavedQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery createSavedQuery(CreateSavedQueryRequest request) {
    return createSavedQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createSavedQuery(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Creates a saved query in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   CreateSavedQueryRequest request =
   *       CreateSavedQueryRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setSavedQuery(SavedQuery.newBuilder().build())
   *           .setSavedQueryId("savedQueryId378086268")
   *           .build();
   *   ApiFuture<SavedQuery> future =
   *       assetServiceClient.createSavedQueryCallable().futureCall(request);
   *   // Do something.
   *   SavedQuery response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateSavedQueryRequest, SavedQuery> createSavedQueryCallable() {
    return stub.createSavedQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SavedQueryName name = SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]");
   *   SavedQuery response = assetServiceClient.getSavedQuery(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the saved query and it must be in the format of:
   *     <ul>
   *       <li>projects/project_number/savedQueries/saved_query_id
   *       <li>folders/folder_number/savedQueries/saved_query_id
   *       <li>organizations/organization_number/savedQueries/saved_query_id
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery getSavedQuery(@Nullable SavedQueryName name) {
    GetSavedQueryRequest request =
        GetSavedQueryRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String name = SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString();
   *   SavedQuery response = assetServiceClient.getSavedQuery(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the saved query and it must be in the format of:
   *     <ul>
   *       <li>projects/project_number/savedQueries/saved_query_id
   *       <li>folders/folder_number/savedQueries/saved_query_id
   *       <li>organizations/organization_number/savedQueries/saved_query_id
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery getSavedQuery(String name) {
    GetSavedQueryRequest request = GetSavedQueryRequest.newBuilder().setName(name).build();
    return getSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details about a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   GetSavedQueryRequest request =
   *       GetSavedQueryRequest.newBuilder()
   *           .setName(
   *               SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString())
   *           .build();
   *   SavedQuery response = assetServiceClient.getSavedQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery getSavedQuery(GetSavedQueryRequest request) {
    return getSavedQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getSavedQuery(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AssetServiceSettings}.
   *
   * <p>Gets details about a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   GetSavedQueryRequest request =
   *       GetSavedQueryRequest.newBuilder()
   *           .setName(
   *               SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString())
   *           .build();
   *   ApiFuture<SavedQuery> future = assetServiceClient.getSavedQueryCallable().futureCall(request);
   *   // Do something.
   *   SavedQuery response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSavedQueryRequest, SavedQuery> getSavedQueryCallable() {
    return stub.getSavedQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   FolderName parent = FolderName.of("[FOLDER]");
   *   for (SavedQuery element : assetServiceClient.listSavedQueries(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent project/folder/organization whose savedQueries are to be
   *     listed. It can only be using project/folder/organization number (such as "folders/12345")",
   *     or a project ID (such as "projects/my-project-id").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSavedQueriesPagedResponse listSavedQueries(@Nullable FolderName parent) {
    ListSavedQueriesRequest request =
        ListSavedQueriesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSavedQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   OrganizationName parent = OrganizationName.of("[ORGANIZATION]");
   *   for (SavedQuery element : assetServiceClient.listSavedQueries(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent project/folder/organization whose savedQueries are to be
   *     listed. It can only be using project/folder/organization number (such as "folders/12345")",
   *     or a project ID (such as "projects/my-project-id").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSavedQueriesPagedResponse listSavedQueries(@Nullable OrganizationName parent) {
    ListSavedQueriesRequest request =
        ListSavedQueriesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSavedQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   for (SavedQuery element : assetServiceClient.listSavedQueries(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent project/folder/organization whose savedQueries are to be
   *     listed. It can only be using project/folder/organization number (such as "folders/12345")",
   *     or a project ID (such as "projects/my-project-id").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSavedQueriesPagedResponse listSavedQueries(@Nullable ProjectName parent) {
    ListSavedQueriesRequest request =
        ListSavedQueriesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSavedQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   for (SavedQuery element : assetServiceClient.listSavedQueries(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent project/folder/organization whose savedQueries are to be
   *     listed. It can only be using project/folder/organization number (such as "folders/12345")",
   *     or a project ID (such as "projects/my-project-id").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSavedQueriesPagedResponse listSavedQueries(String parent) {
    ListSavedQueriesRequest request =
        ListSavedQueriesRequest.newBuilder().setParent(parent).build();
    return listSavedQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListSavedQueriesRequest request =
   *       ListSavedQueriesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (SavedQuery element : assetServiceClient.listSavedQueries(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSavedQueriesPagedResponse listSavedQueries(ListSavedQueriesRequest request) {
    return listSavedQueriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListSavedQueriesRequest request =
   *       ListSavedQueriesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<SavedQuery> future =
   *       assetServiceClient.listSavedQueriesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SavedQuery element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSavedQueriesRequest, ListSavedQueriesPagedResponse>
      listSavedQueriesPagedCallable() {
    return stub.listSavedQueriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSavedQueries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Lists all saved queries in a parent project/folder/organization.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   ListSavedQueriesRequest request =
   *       ListSavedQueriesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListSavedQueriesResponse response =
   *         assetServiceClient.listSavedQueriesCallable().call(request);
   *     for (SavedQuery element : response.getSavedQueriesList()) {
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
  public final UnaryCallable<ListSavedQueriesRequest, ListSavedQueriesResponse>
      listSavedQueriesCallable() {
    return stub.listSavedQueriesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SavedQuery savedQuery = SavedQuery.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   SavedQuery response = assetServiceClient.updateSavedQuery(savedQuery, updateMask);
   * }
   * }</pre>
   *
   * @param savedQuery Required. The saved query to update.
   *     <p>The saved query's `name` field is used to identify the one to update, which has format
   *     as below:
   *     <ul>
   *       <li>projects/project_number/savedQueries/saved_query_id
   *       <li>folders/folder_number/savedQueries/saved_query_id
   *       <li>organizations/organization_number/savedQueries/saved_query_id
   *     </ul>
   *
   * @param updateMask Required. The list of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery updateSavedQuery(SavedQuery savedQuery, FieldMask updateMask) {
    UpdateSavedQueryRequest request =
        UpdateSavedQueryRequest.newBuilder()
            .setSavedQuery(savedQuery)
            .setUpdateMask(updateMask)
            .build();
    return updateSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   UpdateSavedQueryRequest request =
   *       UpdateSavedQueryRequest.newBuilder()
   *           .setSavedQuery(SavedQuery.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   SavedQuery response = assetServiceClient.updateSavedQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SavedQuery updateSavedQuery(UpdateSavedQueryRequest request) {
    return updateSavedQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateSavedQuery(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Updates a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   UpdateSavedQueryRequest request =
   *       UpdateSavedQueryRequest.newBuilder()
   *           .setSavedQuery(SavedQuery.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<SavedQuery> future =
   *       assetServiceClient.updateSavedQueryCallable().futureCall(request);
   *   // Do something.
   *   SavedQuery response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateSavedQueryRequest, SavedQuery> updateSavedQueryCallable() {
    return stub.updateSavedQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   SavedQueryName name = SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]");
   *   assetServiceClient.deleteSavedQuery(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the saved query to delete. It must be in the format of:
   *     <ul>
   *       <li>projects/project_number/savedQueries/saved_query_id
   *       <li>folders/folder_number/savedQueries/saved_query_id
   *       <li>organizations/organization_number/savedQueries/saved_query_id
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSavedQuery(@Nullable SavedQueryName name) {
    DeleteSavedQueryRequest request =
        DeleteSavedQueryRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String name = SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString();
   *   assetServiceClient.deleteSavedQuery(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the saved query to delete. It must be in the format of:
   *     <ul>
   *       <li>projects/project_number/savedQueries/saved_query_id
   *       <li>folders/folder_number/savedQueries/saved_query_id
   *       <li>organizations/organization_number/savedQueries/saved_query_id
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSavedQuery(String name) {
    DeleteSavedQueryRequest request = DeleteSavedQueryRequest.newBuilder().setName(name).build();
    deleteSavedQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   DeleteSavedQueryRequest request =
   *       DeleteSavedQueryRequest.newBuilder()
   *           .setName(
   *               SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString())
   *           .build();
   *   assetServiceClient.deleteSavedQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteSavedQuery(DeleteSavedQueryRequest request) {
    deleteSavedQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteSavedQuery(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Deletes a saved query.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   DeleteSavedQueryRequest request =
   *       DeleteSavedQueryRequest.newBuilder()
   *           .setName(
   *               SavedQueryName.ofProjectSavedQueryName("[PROJECT]", "[SAVED_QUERY]").toString())
   *           .build();
   *   ApiFuture<Empty> future = assetServiceClient.deleteSavedQueryCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSavedQueryRequest, Empty> deleteSavedQueryCallable() {
    return stub.deleteSavedQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets effective IAM policies for a batch of resources.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   BatchGetEffectiveIamPoliciesRequest request =
   *       BatchGetEffectiveIamPoliciesRequest.newBuilder()
   *           .setScope(FolderName.of("[FOLDER]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   BatchGetEffectiveIamPoliciesResponse response =
   *       assetServiceClient.batchGetEffectiveIamPolicies(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BatchGetEffectiveIamPoliciesResponse batchGetEffectiveIamPolicies(
      BatchGetEffectiveIamPoliciesRequest request) {
    return batchGetEffectiveIamPoliciesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * batchGetEffectiveIamPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Gets effective IAM policies for a batch of resources.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   BatchGetEffectiveIamPoliciesRequest request =
   *       BatchGetEffectiveIamPoliciesRequest.newBuilder()
   *           .setScope(FolderName.of("[FOLDER]").toString())
   *           .addAllNames(new ArrayList<String>())
   *           .build();
   *   ApiFuture<BatchGetEffectiveIamPoliciesResponse> future =
   *       assetServiceClient.batchGetEffectiveIamPoliciesCallable().futureCall(request);
   *   // Do something.
   *   BatchGetEffectiveIamPoliciesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          BatchGetEffectiveIamPoliciesRequest, BatchGetEffectiveIamPoliciesResponse>
      batchGetEffectiveIamPoliciesCallable() {
    return stub.batchGetEffectiveIamPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies under a scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String scope = "scope109264468";
   *   String constraint = "constraint-190376483";
   *   String filter = "filter-1274492040";
   *   for (AnalyzeOrgPoliciesResponse.OrgPolicyResult element :
   *       assetServiceClient.analyzeOrgPolicies(scope, constraint, filter).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param scope Required. The organization to scope the request. Only organization policies within
   *     the scope will be analyzed.
   *     <ul>
   *       <li>organizations/{ORGANIZATION_NUMBER} (e.g., "organizations/123456")
   *     </ul>
   *
   * @param constraint Required. The name of the constraint to analyze organization policies for.
   *     The response only contains analyzed organization policies for the provided constraint.
   * @param filter The expression to filter
   *     [AnalyzeOrgPoliciesResponse.org_policy_results][google.cloud.asset.v1.AnalyzeOrgPoliciesResponse.org_policy_results].
   *     Filtering is currently available for bare literal values and the following fields:
   *     <ul>
   *       <li>consolidated_policy.attached_resource
   *       <li>consolidated_policy.rules.enforce
   *     </ul>
   *     <p>When filtering by a specific field, the only supported operator is `=`. For example,
   *     filtering by
   *     consolidated_policy.attached_resource="//cloudresourcemanager.googleapis.com/folders/001"
   *     will return all the Organization Policy results attached to "folders/001".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPoliciesPagedResponse analyzeOrgPolicies(
      String scope, String constraint, String filter) {
    AnalyzeOrgPoliciesRequest request =
        AnalyzeOrgPoliciesRequest.newBuilder()
            .setScope(scope)
            .setConstraint(constraint)
            .setFilter(filter)
            .build();
    return analyzeOrgPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies under a scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPoliciesRequest request =
   *       AnalyzeOrgPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AnalyzeOrgPoliciesResponse.OrgPolicyResult element :
   *       assetServiceClient.analyzeOrgPolicies(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPoliciesPagedResponse analyzeOrgPolicies(
      AnalyzeOrgPoliciesRequest request) {
    return analyzeOrgPoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies under a scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPoliciesRequest request =
   *       AnalyzeOrgPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AnalyzeOrgPoliciesResponse.OrgPolicyResult> future =
   *       assetServiceClient.analyzeOrgPoliciesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AnalyzeOrgPoliciesResponse.OrgPolicyResult element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<AnalyzeOrgPoliciesRequest, AnalyzeOrgPoliciesPagedResponse>
      analyzeOrgPoliciesPagedCallable() {
    return stub.analyzeOrgPoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code analyzeOrgPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Analyzes organization policies under a scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPoliciesRequest request =
   *       AnalyzeOrgPoliciesRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     AnalyzeOrgPoliciesResponse response =
   *         assetServiceClient.analyzeOrgPoliciesCallable().call(request);
   *     for (AnalyzeOrgPoliciesResponse.OrgPolicyResult element :
   *         response.getOrgPolicyResultsList()) {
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
  public final UnaryCallable<AnalyzeOrgPoliciesRequest, AnalyzeOrgPoliciesResponse>
      analyzeOrgPoliciesCallable() {
    return stub.analyzeOrgPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed containers (projects, folders or organization) under a
   * scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String scope = "scope109264468";
   *   String constraint = "constraint-190376483";
   *   String filter = "filter-1274492040";
   *   for (AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer element :
   *       assetServiceClient
   *           .analyzeOrgPolicyGovernedContainers(scope, constraint, filter)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param scope Required. The organization to scope the request. Only organization policies within
   *     the scope will be analyzed. The output containers will also be limited to the ones governed
   *     by those in-scope organization policies.
   *     <ul>
   *       <li>organizations/{ORGANIZATION_NUMBER} (e.g., "organizations/123456")
   *     </ul>
   *
   * @param constraint Required. The name of the constraint to analyze governed containers for. The
   *     analysis only contains organization policies for the provided constraint.
   * @param filter The expression to filter
   *     [AnalyzeOrgPolicyGovernedContainersResponse.governed_containers][google.cloud.asset.v1.AnalyzeOrgPolicyGovernedContainersResponse.governed_containers].
   *     Filtering is currently available for bare literal values and the following fields:
   *     <ul>
   *       <li>parent
   *       <li>consolidated_policy.rules.enforce
   *     </ul>
   *     <p>When filtering by a specific field, the only supported operator is `=`. For example,
   *     filtering by parent="//cloudresourcemanager.googleapis.com/folders/001" will return all the
   *     containers under "folders/001".
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPolicyGovernedContainersPagedResponse analyzeOrgPolicyGovernedContainers(
      String scope, String constraint, String filter) {
    AnalyzeOrgPolicyGovernedContainersRequest request =
        AnalyzeOrgPolicyGovernedContainersRequest.newBuilder()
            .setScope(scope)
            .setConstraint(constraint)
            .setFilter(filter)
            .build();
    return analyzeOrgPolicyGovernedContainers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed containers (projects, folders or organization) under a
   * scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedContainersRequest request =
   *       AnalyzeOrgPolicyGovernedContainersRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer element :
   *       assetServiceClient.analyzeOrgPolicyGovernedContainers(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPolicyGovernedContainersPagedResponse analyzeOrgPolicyGovernedContainers(
      AnalyzeOrgPolicyGovernedContainersRequest request) {
    return analyzeOrgPolicyGovernedContainersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed containers (projects, folders or organization) under a
   * scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedContainersRequest request =
   *       AnalyzeOrgPolicyGovernedContainersRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer> future =
   *       assetServiceClient.analyzeOrgPolicyGovernedContainersPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer element :
   *       future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AnalyzeOrgPolicyGovernedContainersRequest,
          AnalyzeOrgPolicyGovernedContainersPagedResponse>
      analyzeOrgPolicyGovernedContainersPagedCallable() {
    return stub.analyzeOrgPolicyGovernedContainersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code analyzeOrgPolicyGovernedContainers(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Analyzes organization policies governed containers (projects, folders or organization) under
   * a scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedContainersRequest request =
   *       AnalyzeOrgPolicyGovernedContainersRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     AnalyzeOrgPolicyGovernedContainersResponse response =
   *         assetServiceClient.analyzeOrgPolicyGovernedContainersCallable().call(request);
   *     for (AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer element :
   *         response.getGovernedContainersList()) {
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
          AnalyzeOrgPolicyGovernedContainersRequest, AnalyzeOrgPolicyGovernedContainersResponse>
      analyzeOrgPolicyGovernedContainersCallable() {
    return stub.analyzeOrgPolicyGovernedContainersCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed assets (Google Cloud resources or policies) under a
   * scope. This RPC supports custom constraints and the following canned constraints:
   *
   * <ul>
   *   <li>constraints/ainotebooks.accessMode
   *   <li>constraints/ainotebooks.disableFileDownloads
   *   <li>constraints/ainotebooks.disableRootAccess
   *   <li>constraints/ainotebooks.disableTerminal
   *   <li>constraints/ainotebooks.environmentOptions
   *   <li>constraints/ainotebooks.requireAutoUpgradeSchedule
   *   <li>constraints/ainotebooks.restrictVpcNetworks
   *   <li>constraints/compute.disableGuestAttributesAccess
   *   <li>constraints/compute.disableInstanceDataAccessApis
   *   <li>constraints/compute.disableNestedVirtualization
   *   <li>constraints/compute.disableSerialPortAccess
   *   <li>constraints/compute.disableSerialPortLogging
   *   <li>constraints/compute.disableVpcExternalIpv6
   *   <li>constraints/compute.requireOsLogin
   *   <li>constraints/compute.requireShieldedVm
   *   <li>constraints/compute.restrictLoadBalancerCreationForTypes
   *   <li>constraints/compute.restrictProtocolForwardingCreationForTypes
   *   <li>constraints/compute.restrictXpnProjectLienRemoval
   *   <li>constraints/compute.setNewProjectDefaultToZonalDNSOnly
   *   <li>constraints/compute.skipDefaultNetworkCreation
   *   <li>constraints/compute.trustedImageProjects
   *   <li>constraints/compute.vmCanIpForward
   *   <li>constraints/compute.vmExternalIpAccess
   *   <li>constraints/gcp.detailedAuditLoggingMode
   *   <li>constraints/gcp.resourceLocations
   *   <li>constraints/iam.allowedPolicyMemberDomains
   *   <li>constraints/iam.automaticIamGrantsForDefaultServiceAccounts
   *   <li>constraints/iam.disableServiceAccountCreation
   *   <li>constraints/iam.disableServiceAccountKeyCreation
   *   <li>constraints/iam.disableServiceAccountKeyUpload
   *   <li>constraints/iam.restrictCrossProjectServiceAccountLienRemoval
   *   <li>constraints/iam.serviceAccountKeyExpiryHours
   *   <li>constraints/resourcemanager.accessBoundaries
   *   <li>constraints/resourcemanager.allowedExportDestinations
   *   <li>constraints/sql.restrictAuthorizedNetworks
   *   <li>constraints/sql.restrictNoncompliantDiagnosticDataAccess
   *   <li>constraints/sql.restrictNoncompliantResourceCreation
   *   <li>constraints/sql.restrictPublicIp
   *   <li>constraints/storage.publicAccessPrevention
   *   <li>constraints/storage.restrictAuthTypes
   *   <li>constraints/storage.uniformBucketLevelAccess
   * </ul>
   *
   * <p>This RPC only returns either resources of types [supported by search
   * APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types) or IAM policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   String scope = "scope109264468";
   *   String constraint = "constraint-190376483";
   *   String filter = "filter-1274492040";
   *   for (AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset element :
   *       assetServiceClient
   *           .analyzeOrgPolicyGovernedAssets(scope, constraint, filter)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param scope Required. The organization to scope the request. Only organization policies within
   *     the scope will be analyzed. The output assets will also be limited to the ones governed by
   *     those in-scope organization policies.
   *     <ul>
   *       <li>organizations/{ORGANIZATION_NUMBER} (e.g., "organizations/123456")
   *     </ul>
   *
   * @param constraint Required. The name of the constraint to analyze governed assets for. The
   *     analysis only contains analyzed organization policies for the provided constraint.
   * @param filter The expression to filter
   *     [AnalyzeOrgPolicyGovernedAssetsResponse.governed_assets][google.cloud.asset.v1.AnalyzeOrgPolicyGovernedAssetsResponse.governed_assets].
   *     <p>For governed resources, filtering is currently available for bare literal values and the
   *     following fields:
   *     <ul>
   *       <li>governed_resource.project
   *       <li>governed_resource.folders
   *       <li>consolidated_policy.rules.enforce When filtering by `governed_resource.project` or
   *           `consolidated_policy.rules.enforce`, the only supported operator is `=`. When
   *           filtering by `governed_resource.folders`, the supported operators are `=` and `:`.
   *           For example, filtering by `governed_resource.project="projects/12345678"` will return
   *           all the governed resources under "projects/12345678", including the project itself if
   *           applicable.
   *     </ul>
   *     <p>For governed IAM policies, filtering is currently available for bare literal values and
   *     the following fields:
   *     <ul>
   *       <li>governed_iam_policy.project
   *       <li>governed_iam_policy.folders
   *       <li>consolidated_policy.rules.enforce When filtering by `governed_iam_policy.project` or
   *           `consolidated_policy.rules.enforce`, the only supported operator is `=`. When
   *           filtering by `governed_iam_policy.folders`, the supported operators are `=` and `:`.
   *           For example, filtering by `governed_iam_policy.folders:"folders/12345678"` will
   *           return all the governed IAM policies under "folders/001".
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPolicyGovernedAssetsPagedResponse analyzeOrgPolicyGovernedAssets(
      String scope, String constraint, String filter) {
    AnalyzeOrgPolicyGovernedAssetsRequest request =
        AnalyzeOrgPolicyGovernedAssetsRequest.newBuilder()
            .setScope(scope)
            .setConstraint(constraint)
            .setFilter(filter)
            .build();
    return analyzeOrgPolicyGovernedAssets(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed assets (Google Cloud resources or policies) under a
   * scope. This RPC supports custom constraints and the following canned constraints:
   *
   * <ul>
   *   <li>constraints/ainotebooks.accessMode
   *   <li>constraints/ainotebooks.disableFileDownloads
   *   <li>constraints/ainotebooks.disableRootAccess
   *   <li>constraints/ainotebooks.disableTerminal
   *   <li>constraints/ainotebooks.environmentOptions
   *   <li>constraints/ainotebooks.requireAutoUpgradeSchedule
   *   <li>constraints/ainotebooks.restrictVpcNetworks
   *   <li>constraints/compute.disableGuestAttributesAccess
   *   <li>constraints/compute.disableInstanceDataAccessApis
   *   <li>constraints/compute.disableNestedVirtualization
   *   <li>constraints/compute.disableSerialPortAccess
   *   <li>constraints/compute.disableSerialPortLogging
   *   <li>constraints/compute.disableVpcExternalIpv6
   *   <li>constraints/compute.requireOsLogin
   *   <li>constraints/compute.requireShieldedVm
   *   <li>constraints/compute.restrictLoadBalancerCreationForTypes
   *   <li>constraints/compute.restrictProtocolForwardingCreationForTypes
   *   <li>constraints/compute.restrictXpnProjectLienRemoval
   *   <li>constraints/compute.setNewProjectDefaultToZonalDNSOnly
   *   <li>constraints/compute.skipDefaultNetworkCreation
   *   <li>constraints/compute.trustedImageProjects
   *   <li>constraints/compute.vmCanIpForward
   *   <li>constraints/compute.vmExternalIpAccess
   *   <li>constraints/gcp.detailedAuditLoggingMode
   *   <li>constraints/gcp.resourceLocations
   *   <li>constraints/iam.allowedPolicyMemberDomains
   *   <li>constraints/iam.automaticIamGrantsForDefaultServiceAccounts
   *   <li>constraints/iam.disableServiceAccountCreation
   *   <li>constraints/iam.disableServiceAccountKeyCreation
   *   <li>constraints/iam.disableServiceAccountKeyUpload
   *   <li>constraints/iam.restrictCrossProjectServiceAccountLienRemoval
   *   <li>constraints/iam.serviceAccountKeyExpiryHours
   *   <li>constraints/resourcemanager.accessBoundaries
   *   <li>constraints/resourcemanager.allowedExportDestinations
   *   <li>constraints/sql.restrictAuthorizedNetworks
   *   <li>constraints/sql.restrictNoncompliantDiagnosticDataAccess
   *   <li>constraints/sql.restrictNoncompliantResourceCreation
   *   <li>constraints/sql.restrictPublicIp
   *   <li>constraints/storage.publicAccessPrevention
   *   <li>constraints/storage.restrictAuthTypes
   *   <li>constraints/storage.uniformBucketLevelAccess
   * </ul>
   *
   * <p>This RPC only returns either resources of types [supported by search
   * APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types) or IAM policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedAssetsRequest request =
   *       AnalyzeOrgPolicyGovernedAssetsRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset element :
   *       assetServiceClient.analyzeOrgPolicyGovernedAssets(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AnalyzeOrgPolicyGovernedAssetsPagedResponse analyzeOrgPolicyGovernedAssets(
      AnalyzeOrgPolicyGovernedAssetsRequest request) {
    return analyzeOrgPolicyGovernedAssetsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Analyzes organization policies governed assets (Google Cloud resources or policies) under a
   * scope. This RPC supports custom constraints and the following canned constraints:
   *
   * <ul>
   *   <li>constraints/ainotebooks.accessMode
   *   <li>constraints/ainotebooks.disableFileDownloads
   *   <li>constraints/ainotebooks.disableRootAccess
   *   <li>constraints/ainotebooks.disableTerminal
   *   <li>constraints/ainotebooks.environmentOptions
   *   <li>constraints/ainotebooks.requireAutoUpgradeSchedule
   *   <li>constraints/ainotebooks.restrictVpcNetworks
   *   <li>constraints/compute.disableGuestAttributesAccess
   *   <li>constraints/compute.disableInstanceDataAccessApis
   *   <li>constraints/compute.disableNestedVirtualization
   *   <li>constraints/compute.disableSerialPortAccess
   *   <li>constraints/compute.disableSerialPortLogging
   *   <li>constraints/compute.disableVpcExternalIpv6
   *   <li>constraints/compute.requireOsLogin
   *   <li>constraints/compute.requireShieldedVm
   *   <li>constraints/compute.restrictLoadBalancerCreationForTypes
   *   <li>constraints/compute.restrictProtocolForwardingCreationForTypes
   *   <li>constraints/compute.restrictXpnProjectLienRemoval
   *   <li>constraints/compute.setNewProjectDefaultToZonalDNSOnly
   *   <li>constraints/compute.skipDefaultNetworkCreation
   *   <li>constraints/compute.trustedImageProjects
   *   <li>constraints/compute.vmCanIpForward
   *   <li>constraints/compute.vmExternalIpAccess
   *   <li>constraints/gcp.detailedAuditLoggingMode
   *   <li>constraints/gcp.resourceLocations
   *   <li>constraints/iam.allowedPolicyMemberDomains
   *   <li>constraints/iam.automaticIamGrantsForDefaultServiceAccounts
   *   <li>constraints/iam.disableServiceAccountCreation
   *   <li>constraints/iam.disableServiceAccountKeyCreation
   *   <li>constraints/iam.disableServiceAccountKeyUpload
   *   <li>constraints/iam.restrictCrossProjectServiceAccountLienRemoval
   *   <li>constraints/iam.serviceAccountKeyExpiryHours
   *   <li>constraints/resourcemanager.accessBoundaries
   *   <li>constraints/resourcemanager.allowedExportDestinations
   *   <li>constraints/sql.restrictAuthorizedNetworks
   *   <li>constraints/sql.restrictNoncompliantDiagnosticDataAccess
   *   <li>constraints/sql.restrictNoncompliantResourceCreation
   *   <li>constraints/sql.restrictPublicIp
   *   <li>constraints/storage.publicAccessPrevention
   *   <li>constraints/storage.restrictAuthTypes
   *   <li>constraints/storage.uniformBucketLevelAccess
   * </ul>
   *
   * <p>This RPC only returns either resources of types [supported by search
   * APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types) or IAM policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedAssetsRequest request =
   *       AnalyzeOrgPolicyGovernedAssetsRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset> future =
   *       assetServiceClient.analyzeOrgPolicyGovernedAssetsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset element :
   *       future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AnalyzeOrgPolicyGovernedAssetsRequest, AnalyzeOrgPolicyGovernedAssetsPagedResponse>
      analyzeOrgPolicyGovernedAssetsPagedCallable() {
    return stub.analyzeOrgPolicyGovernedAssetsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code analyzeOrgPolicyGovernedAssets(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AssetServiceSettings}.
   *
   * <p>Analyzes organization policies governed assets (Google Cloud resources or policies) under a
   * scope. This RPC supports custom constraints and the following canned constraints:
   *
   * <ul>
   *   <li>constraints/ainotebooks.accessMode
   *   <li>constraints/ainotebooks.disableFileDownloads
   *   <li>constraints/ainotebooks.disableRootAccess
   *   <li>constraints/ainotebooks.disableTerminal
   *   <li>constraints/ainotebooks.environmentOptions
   *   <li>constraints/ainotebooks.requireAutoUpgradeSchedule
   *   <li>constraints/ainotebooks.restrictVpcNetworks
   *   <li>constraints/compute.disableGuestAttributesAccess
   *   <li>constraints/compute.disableInstanceDataAccessApis
   *   <li>constraints/compute.disableNestedVirtualization
   *   <li>constraints/compute.disableSerialPortAccess
   *   <li>constraints/compute.disableSerialPortLogging
   *   <li>constraints/compute.disableVpcExternalIpv6
   *   <li>constraints/compute.requireOsLogin
   *   <li>constraints/compute.requireShieldedVm
   *   <li>constraints/compute.restrictLoadBalancerCreationForTypes
   *   <li>constraints/compute.restrictProtocolForwardingCreationForTypes
   *   <li>constraints/compute.restrictXpnProjectLienRemoval
   *   <li>constraints/compute.setNewProjectDefaultToZonalDNSOnly
   *   <li>constraints/compute.skipDefaultNetworkCreation
   *   <li>constraints/compute.trustedImageProjects
   *   <li>constraints/compute.vmCanIpForward
   *   <li>constraints/compute.vmExternalIpAccess
   *   <li>constraints/gcp.detailedAuditLoggingMode
   *   <li>constraints/gcp.resourceLocations
   *   <li>constraints/iam.allowedPolicyMemberDomains
   *   <li>constraints/iam.automaticIamGrantsForDefaultServiceAccounts
   *   <li>constraints/iam.disableServiceAccountCreation
   *   <li>constraints/iam.disableServiceAccountKeyCreation
   *   <li>constraints/iam.disableServiceAccountKeyUpload
   *   <li>constraints/iam.restrictCrossProjectServiceAccountLienRemoval
   *   <li>constraints/iam.serviceAccountKeyExpiryHours
   *   <li>constraints/resourcemanager.accessBoundaries
   *   <li>constraints/resourcemanager.allowedExportDestinations
   *   <li>constraints/sql.restrictAuthorizedNetworks
   *   <li>constraints/sql.restrictNoncompliantDiagnosticDataAccess
   *   <li>constraints/sql.restrictNoncompliantResourceCreation
   *   <li>constraints/sql.restrictPublicIp
   *   <li>constraints/storage.publicAccessPrevention
   *   <li>constraints/storage.restrictAuthTypes
   *   <li>constraints/storage.uniformBucketLevelAccess
   * </ul>
   *
   * <p>This RPC only returns either resources of types [supported by search
   * APIs](https://cloud.google.com/asset-inventory/docs/supported-asset-types) or IAM policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AssetServiceClient assetServiceClient = AssetServiceClient.create()) {
   *   AnalyzeOrgPolicyGovernedAssetsRequest request =
   *       AnalyzeOrgPolicyGovernedAssetsRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setConstraint("constraint-190376483")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     AnalyzeOrgPolicyGovernedAssetsResponse response =
   *         assetServiceClient.analyzeOrgPolicyGovernedAssetsCallable().call(request);
   *     for (AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset element :
   *         response.getGovernedAssetsList()) {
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
          AnalyzeOrgPolicyGovernedAssetsRequest, AnalyzeOrgPolicyGovernedAssetsResponse>
      analyzeOrgPolicyGovernedAssetsCallable() {
    return stub.analyzeOrgPolicyGovernedAssetsCallable();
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

  public static class ListAssetsPagedResponse
      extends AbstractPagedListResponse<
          ListAssetsRequest,
          ListAssetsResponse,
          Asset,
          ListAssetsPage,
          ListAssetsFixedSizeCollection> {

    public static ApiFuture<ListAssetsPagedResponse> createAsync(
        PageContext<ListAssetsRequest, ListAssetsResponse, Asset> context,
        ApiFuture<ListAssetsResponse> futureResponse) {
      ApiFuture<ListAssetsPage> futurePage =
          ListAssetsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListAssetsPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListAssetsPagedResponse(ListAssetsPage page) {
      super(page, ListAssetsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAssetsPage
      extends AbstractPage<ListAssetsRequest, ListAssetsResponse, Asset, ListAssetsPage> {

    private ListAssetsPage(
        @Nullable PageContext<ListAssetsRequest, ListAssetsResponse, Asset> context,
        @Nullable ListAssetsResponse response) {
      super(context, response);
    }

    private static ListAssetsPage createEmptyPage() {
      return new ListAssetsPage(null, null);
    }

    @Override
    protected ListAssetsPage createPage(
        @Nullable PageContext<ListAssetsRequest, ListAssetsResponse, Asset> context,
        @Nullable ListAssetsResponse response) {
      return new ListAssetsPage(context, response);
    }

    @Override
    public ApiFuture<ListAssetsPage> createPageAsync(
        @Nullable PageContext<ListAssetsRequest, ListAssetsResponse, Asset> context,
        ApiFuture<ListAssetsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAssetsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAssetsRequest,
          ListAssetsResponse,
          Asset,
          ListAssetsPage,
          ListAssetsFixedSizeCollection> {

    private ListAssetsFixedSizeCollection(
        @Nullable List<ListAssetsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAssetsFixedSizeCollection createEmptyCollection() {
      return new ListAssetsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAssetsFixedSizeCollection createCollection(
        @Nullable List<ListAssetsPage> pages, int collectionSize) {
      return new ListAssetsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchAllResourcesPagedResponse
      extends AbstractPagedListResponse<
          SearchAllResourcesRequest,
          SearchAllResourcesResponse,
          ResourceSearchResult,
          SearchAllResourcesPage,
          SearchAllResourcesFixedSizeCollection> {

    public static ApiFuture<SearchAllResourcesPagedResponse> createAsync(
        PageContext<SearchAllResourcesRequest, SearchAllResourcesResponse, ResourceSearchResult>
            context,
        ApiFuture<SearchAllResourcesResponse> futureResponse) {
      ApiFuture<SearchAllResourcesPage> futurePage =
          SearchAllResourcesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchAllResourcesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchAllResourcesPagedResponse(SearchAllResourcesPage page) {
      super(page, SearchAllResourcesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchAllResourcesPage
      extends AbstractPage<
          SearchAllResourcesRequest,
          SearchAllResourcesResponse,
          ResourceSearchResult,
          SearchAllResourcesPage> {

    private SearchAllResourcesPage(
        @Nullable
            PageContext<SearchAllResourcesRequest, SearchAllResourcesResponse, ResourceSearchResult>
            context,
        @Nullable SearchAllResourcesResponse response) {
      super(context, response);
    }

    private static SearchAllResourcesPage createEmptyPage() {
      return new SearchAllResourcesPage(null, null);
    }

    @Override
    protected SearchAllResourcesPage createPage(
        @Nullable
            PageContext<SearchAllResourcesRequest, SearchAllResourcesResponse, ResourceSearchResult>
            context,
        @Nullable SearchAllResourcesResponse response) {
      return new SearchAllResourcesPage(context, response);
    }

    @Override
    public ApiFuture<SearchAllResourcesPage> createPageAsync(
        @Nullable
            PageContext<SearchAllResourcesRequest, SearchAllResourcesResponse, ResourceSearchResult>
            context,
        ApiFuture<SearchAllResourcesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchAllResourcesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchAllResourcesRequest,
          SearchAllResourcesResponse,
          ResourceSearchResult,
          SearchAllResourcesPage,
          SearchAllResourcesFixedSizeCollection> {

    private SearchAllResourcesFixedSizeCollection(
        @Nullable List<SearchAllResourcesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchAllResourcesFixedSizeCollection createEmptyCollection() {
      return new SearchAllResourcesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchAllResourcesFixedSizeCollection createCollection(
        @Nullable List<SearchAllResourcesPage> pages, int collectionSize) {
      return new SearchAllResourcesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchAllIamPoliciesPagedResponse
      extends AbstractPagedListResponse<
          SearchAllIamPoliciesRequest,
          SearchAllIamPoliciesResponse,
          IamPolicySearchResult,
          SearchAllIamPoliciesPage,
          SearchAllIamPoliciesFixedSizeCollection> {

    public static ApiFuture<SearchAllIamPoliciesPagedResponse> createAsync(
        PageContext<
                SearchAllIamPoliciesRequest, SearchAllIamPoliciesResponse, IamPolicySearchResult>
            context,
        ApiFuture<SearchAllIamPoliciesResponse> futureResponse) {
      ApiFuture<SearchAllIamPoliciesPage> futurePage =
          SearchAllIamPoliciesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchAllIamPoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchAllIamPoliciesPagedResponse(SearchAllIamPoliciesPage page) {
      super(page, SearchAllIamPoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchAllIamPoliciesPage
      extends AbstractPage<
          SearchAllIamPoliciesRequest,
          SearchAllIamPoliciesResponse,
          IamPolicySearchResult,
          SearchAllIamPoliciesPage> {

    private SearchAllIamPoliciesPage(
        @Nullable
            PageContext<
                SearchAllIamPoliciesRequest, SearchAllIamPoliciesResponse, IamPolicySearchResult>
            context,
        @Nullable SearchAllIamPoliciesResponse response) {
      super(context, response);
    }

    private static SearchAllIamPoliciesPage createEmptyPage() {
      return new SearchAllIamPoliciesPage(null, null);
    }

    @Override
    protected SearchAllIamPoliciesPage createPage(
        @Nullable
            PageContext<
                SearchAllIamPoliciesRequest, SearchAllIamPoliciesResponse, IamPolicySearchResult>
            context,
        @Nullable SearchAllIamPoliciesResponse response) {
      return new SearchAllIamPoliciesPage(context, response);
    }

    @Override
    public ApiFuture<SearchAllIamPoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchAllIamPoliciesRequest, SearchAllIamPoliciesResponse, IamPolicySearchResult>
            context,
        ApiFuture<SearchAllIamPoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchAllIamPoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchAllIamPoliciesRequest,
          SearchAllIamPoliciesResponse,
          IamPolicySearchResult,
          SearchAllIamPoliciesPage,
          SearchAllIamPoliciesFixedSizeCollection> {

    private SearchAllIamPoliciesFixedSizeCollection(
        @Nullable List<SearchAllIamPoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchAllIamPoliciesFixedSizeCollection createEmptyCollection() {
      return new SearchAllIamPoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchAllIamPoliciesFixedSizeCollection createCollection(
        @Nullable List<SearchAllIamPoliciesPage> pages, int collectionSize) {
      return new SearchAllIamPoliciesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListSavedQueriesPagedResponse
      extends AbstractPagedListResponse<
          ListSavedQueriesRequest,
          ListSavedQueriesResponse,
          SavedQuery,
          ListSavedQueriesPage,
          ListSavedQueriesFixedSizeCollection> {

    public static ApiFuture<ListSavedQueriesPagedResponse> createAsync(
        PageContext<ListSavedQueriesRequest, ListSavedQueriesResponse, SavedQuery> context,
        ApiFuture<ListSavedQueriesResponse> futureResponse) {
      ApiFuture<ListSavedQueriesPage> futurePage =
          ListSavedQueriesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSavedQueriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSavedQueriesPagedResponse(ListSavedQueriesPage page) {
      super(page, ListSavedQueriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSavedQueriesPage
      extends AbstractPage<
          ListSavedQueriesRequest, ListSavedQueriesResponse, SavedQuery, ListSavedQueriesPage> {

    private ListSavedQueriesPage(
        @Nullable PageContext<ListSavedQueriesRequest, ListSavedQueriesResponse, SavedQuery>
            context,
        @Nullable ListSavedQueriesResponse response) {
      super(context, response);
    }

    private static ListSavedQueriesPage createEmptyPage() {
      return new ListSavedQueriesPage(null, null);
    }

    @Override
    protected ListSavedQueriesPage createPage(
        @Nullable PageContext<ListSavedQueriesRequest, ListSavedQueriesResponse, SavedQuery>
            context,
        @Nullable ListSavedQueriesResponse response) {
      return new ListSavedQueriesPage(context, response);
    }

    @Override
    public ApiFuture<ListSavedQueriesPage> createPageAsync(
        @Nullable PageContext<ListSavedQueriesRequest, ListSavedQueriesResponse, SavedQuery>
            context,
        ApiFuture<ListSavedQueriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSavedQueriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSavedQueriesRequest,
          ListSavedQueriesResponse,
          SavedQuery,
          ListSavedQueriesPage,
          ListSavedQueriesFixedSizeCollection> {

    private ListSavedQueriesFixedSizeCollection(
        @Nullable List<ListSavedQueriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSavedQueriesFixedSizeCollection createEmptyCollection() {
      return new ListSavedQueriesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSavedQueriesFixedSizeCollection createCollection(
        @Nullable List<ListSavedQueriesPage> pages, int collectionSize) {
      return new ListSavedQueriesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class AnalyzeOrgPoliciesPagedResponse
      extends AbstractPagedListResponse<
          AnalyzeOrgPoliciesRequest,
          AnalyzeOrgPoliciesResponse,
          AnalyzeOrgPoliciesResponse.OrgPolicyResult,
          AnalyzeOrgPoliciesPage,
          AnalyzeOrgPoliciesFixedSizeCollection> {

    public static ApiFuture<AnalyzeOrgPoliciesPagedResponse> createAsync(
        PageContext<
                AnalyzeOrgPoliciesRequest,
                AnalyzeOrgPoliciesResponse,
                AnalyzeOrgPoliciesResponse.OrgPolicyResult>
            context,
        ApiFuture<AnalyzeOrgPoliciesResponse> futureResponse) {
      ApiFuture<AnalyzeOrgPoliciesPage> futurePage =
          AnalyzeOrgPoliciesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new AnalyzeOrgPoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private AnalyzeOrgPoliciesPagedResponse(AnalyzeOrgPoliciesPage page) {
      super(page, AnalyzeOrgPoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class AnalyzeOrgPoliciesPage
      extends AbstractPage<
          AnalyzeOrgPoliciesRequest,
          AnalyzeOrgPoliciesResponse,
          AnalyzeOrgPoliciesResponse.OrgPolicyResult,
          AnalyzeOrgPoliciesPage> {

    private AnalyzeOrgPoliciesPage(
        @Nullable
            PageContext<
                AnalyzeOrgPoliciesRequest,
                AnalyzeOrgPoliciesResponse,
                AnalyzeOrgPoliciesResponse.OrgPolicyResult>
            context,
        @Nullable AnalyzeOrgPoliciesResponse response) {
      super(context, response);
    }

    private static AnalyzeOrgPoliciesPage createEmptyPage() {
      return new AnalyzeOrgPoliciesPage(null, null);
    }

    @Override
    protected AnalyzeOrgPoliciesPage createPage(
        @Nullable
            PageContext<
                AnalyzeOrgPoliciesRequest,
                AnalyzeOrgPoliciesResponse,
                AnalyzeOrgPoliciesResponse.OrgPolicyResult>
            context,
        @Nullable AnalyzeOrgPoliciesResponse response) {
      return new AnalyzeOrgPoliciesPage(context, response);
    }

    @Override
    public ApiFuture<AnalyzeOrgPoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                AnalyzeOrgPoliciesRequest,
                AnalyzeOrgPoliciesResponse,
                AnalyzeOrgPoliciesResponse.OrgPolicyResult>
            context,
        ApiFuture<AnalyzeOrgPoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class AnalyzeOrgPoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          AnalyzeOrgPoliciesRequest,
          AnalyzeOrgPoliciesResponse,
          AnalyzeOrgPoliciesResponse.OrgPolicyResult,
          AnalyzeOrgPoliciesPage,
          AnalyzeOrgPoliciesFixedSizeCollection> {

    private AnalyzeOrgPoliciesFixedSizeCollection(
        @Nullable List<AnalyzeOrgPoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static AnalyzeOrgPoliciesFixedSizeCollection createEmptyCollection() {
      return new AnalyzeOrgPoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected AnalyzeOrgPoliciesFixedSizeCollection createCollection(
        @Nullable List<AnalyzeOrgPoliciesPage> pages, int collectionSize) {
      return new AnalyzeOrgPoliciesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class AnalyzeOrgPolicyGovernedContainersPagedResponse
      extends AbstractPagedListResponse<
          AnalyzeOrgPolicyGovernedContainersRequest,
          AnalyzeOrgPolicyGovernedContainersResponse,
          AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer,
          AnalyzeOrgPolicyGovernedContainersPage,
          AnalyzeOrgPolicyGovernedContainersFixedSizeCollection> {

    public static ApiFuture<AnalyzeOrgPolicyGovernedContainersPagedResponse> createAsync(
        PageContext<
                AnalyzeOrgPolicyGovernedContainersRequest,
                AnalyzeOrgPolicyGovernedContainersResponse,
                AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer>
            context,
        ApiFuture<AnalyzeOrgPolicyGovernedContainersResponse> futureResponse) {
      ApiFuture<AnalyzeOrgPolicyGovernedContainersPage> futurePage =
          AnalyzeOrgPolicyGovernedContainersPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new AnalyzeOrgPolicyGovernedContainersPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private AnalyzeOrgPolicyGovernedContainersPagedResponse(
        AnalyzeOrgPolicyGovernedContainersPage page) {
      super(page, AnalyzeOrgPolicyGovernedContainersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class AnalyzeOrgPolicyGovernedContainersPage
      extends AbstractPage<
          AnalyzeOrgPolicyGovernedContainersRequest,
          AnalyzeOrgPolicyGovernedContainersResponse,
          AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer,
          AnalyzeOrgPolicyGovernedContainersPage> {

    private AnalyzeOrgPolicyGovernedContainersPage(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedContainersRequest,
                AnalyzeOrgPolicyGovernedContainersResponse,
                AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer>
            context,
        @Nullable AnalyzeOrgPolicyGovernedContainersResponse response) {
      super(context, response);
    }

    private static AnalyzeOrgPolicyGovernedContainersPage createEmptyPage() {
      return new AnalyzeOrgPolicyGovernedContainersPage(null, null);
    }

    @Override
    protected AnalyzeOrgPolicyGovernedContainersPage createPage(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedContainersRequest,
                AnalyzeOrgPolicyGovernedContainersResponse,
                AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer>
            context,
        @Nullable AnalyzeOrgPolicyGovernedContainersResponse response) {
      return new AnalyzeOrgPolicyGovernedContainersPage(context, response);
    }

    @Override
    public ApiFuture<AnalyzeOrgPolicyGovernedContainersPage> createPageAsync(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedContainersRequest,
                AnalyzeOrgPolicyGovernedContainersResponse,
                AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer>
            context,
        ApiFuture<AnalyzeOrgPolicyGovernedContainersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class AnalyzeOrgPolicyGovernedContainersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          AnalyzeOrgPolicyGovernedContainersRequest,
          AnalyzeOrgPolicyGovernedContainersResponse,
          AnalyzeOrgPolicyGovernedContainersResponse.GovernedContainer,
          AnalyzeOrgPolicyGovernedContainersPage,
          AnalyzeOrgPolicyGovernedContainersFixedSizeCollection> {

    private AnalyzeOrgPolicyGovernedContainersFixedSizeCollection(
        @Nullable List<AnalyzeOrgPolicyGovernedContainersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static AnalyzeOrgPolicyGovernedContainersFixedSizeCollection createEmptyCollection() {
      return new AnalyzeOrgPolicyGovernedContainersFixedSizeCollection(null, 0);
    }

    @Override
    protected AnalyzeOrgPolicyGovernedContainersFixedSizeCollection createCollection(
        @Nullable List<AnalyzeOrgPolicyGovernedContainersPage> pages, int collectionSize) {
      return new AnalyzeOrgPolicyGovernedContainersFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class AnalyzeOrgPolicyGovernedAssetsPagedResponse
      extends AbstractPagedListResponse<
          AnalyzeOrgPolicyGovernedAssetsRequest,
          AnalyzeOrgPolicyGovernedAssetsResponse,
          AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset,
          AnalyzeOrgPolicyGovernedAssetsPage,
          AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection> {

    public static ApiFuture<AnalyzeOrgPolicyGovernedAssetsPagedResponse> createAsync(
        PageContext<
                AnalyzeOrgPolicyGovernedAssetsRequest,
                AnalyzeOrgPolicyGovernedAssetsResponse,
                AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset>
            context,
        ApiFuture<AnalyzeOrgPolicyGovernedAssetsResponse> futureResponse) {
      ApiFuture<AnalyzeOrgPolicyGovernedAssetsPage> futurePage =
          AnalyzeOrgPolicyGovernedAssetsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new AnalyzeOrgPolicyGovernedAssetsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private AnalyzeOrgPolicyGovernedAssetsPagedResponse(AnalyzeOrgPolicyGovernedAssetsPage page) {
      super(page, AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class AnalyzeOrgPolicyGovernedAssetsPage
      extends AbstractPage<
          AnalyzeOrgPolicyGovernedAssetsRequest,
          AnalyzeOrgPolicyGovernedAssetsResponse,
          AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset,
          AnalyzeOrgPolicyGovernedAssetsPage> {

    private AnalyzeOrgPolicyGovernedAssetsPage(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedAssetsRequest,
                AnalyzeOrgPolicyGovernedAssetsResponse,
                AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset>
            context,
        @Nullable AnalyzeOrgPolicyGovernedAssetsResponse response) {
      super(context, response);
    }

    private static AnalyzeOrgPolicyGovernedAssetsPage createEmptyPage() {
      return new AnalyzeOrgPolicyGovernedAssetsPage(null, null);
    }

    @Override
    protected AnalyzeOrgPolicyGovernedAssetsPage createPage(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedAssetsRequest,
                AnalyzeOrgPolicyGovernedAssetsResponse,
                AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset>
            context,
        @Nullable AnalyzeOrgPolicyGovernedAssetsResponse response) {
      return new AnalyzeOrgPolicyGovernedAssetsPage(context, response);
    }

    @Override
    public ApiFuture<AnalyzeOrgPolicyGovernedAssetsPage> createPageAsync(
        @Nullable
            PageContext<
                AnalyzeOrgPolicyGovernedAssetsRequest,
                AnalyzeOrgPolicyGovernedAssetsResponse,
                AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset>
            context,
        ApiFuture<AnalyzeOrgPolicyGovernedAssetsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          AnalyzeOrgPolicyGovernedAssetsRequest,
          AnalyzeOrgPolicyGovernedAssetsResponse,
          AnalyzeOrgPolicyGovernedAssetsResponse.GovernedAsset,
          AnalyzeOrgPolicyGovernedAssetsPage,
          AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection> {

    private AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection(
        @Nullable List<AnalyzeOrgPolicyGovernedAssetsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection createEmptyCollection() {
      return new AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection(null, 0);
    }

    @Override
    protected AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection createCollection(
        @Nullable List<AnalyzeOrgPolicyGovernedAssetsPage> pages, int collectionSize) {
      return new AnalyzeOrgPolicyGovernedAssetsFixedSizeCollection(pages, collectionSize);
    }
  }
}

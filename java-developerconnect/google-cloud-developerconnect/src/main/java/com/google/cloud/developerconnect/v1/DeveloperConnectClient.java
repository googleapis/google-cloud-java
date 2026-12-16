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

package com.google.cloud.developerconnect.v1;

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
import com.google.cloud.developerconnect.v1.stub.DeveloperConnectStub;
import com.google.cloud.developerconnect.v1.stub.DeveloperConnectStubSettings;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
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
 * Service Description: Service describing handlers for resources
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
 * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
 *   ConnectionName name = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
 *   Connection response = developerConnectClient.getConnection(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the DeveloperConnectClient object to clean up resources
 * such as threads. In the example above, try-with-resources is used, which automatically calls
 * close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> ListConnections</td>
 *      <td><p> Lists Connections in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listConnections(ListConnectionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listConnections(LocationName parent)
 *           <li><p> listConnections(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listConnectionsPagedCallable()
 *           <li><p> listConnectionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetConnection</td>
 *      <td><p> Gets details of a single Connection.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getConnection(GetConnectionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getConnection(ConnectionName name)
 *           <li><p> getConnection(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getConnectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateConnection</td>
 *      <td><p> Creates a new Connection in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createConnectionAsync(CreateConnectionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createConnectionAsync(LocationName parent, Connection connection, String connectionId)
 *           <li><p> createConnectionAsync(String parent, Connection connection, String connectionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createConnectionOperationCallable()
 *           <li><p> createConnectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateConnection</td>
 *      <td><p> Updates the parameters of a single Connection.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateConnectionAsync(UpdateConnectionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateConnectionAsync(Connection connection, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateConnectionOperationCallable()
 *           <li><p> updateConnectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteConnection</td>
 *      <td><p> Deletes a single Connection.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteConnectionAsync(DeleteConnectionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteConnectionAsync(ConnectionName name)
 *           <li><p> deleteConnectionAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteConnectionOperationCallable()
 *           <li><p> deleteConnectionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateGitRepositoryLink</td>
 *      <td><p> Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure the Git Repository to send webhook events to Developer Connect. Connections that use Firebase GitHub Application will have events forwarded to the Firebase service. Connections that use Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other Connections will have events forwarded to Cloud Build.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createGitRepositoryLinkAsync(CreateGitRepositoryLinkRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createGitRepositoryLinkAsync(ConnectionName parent, GitRepositoryLink gitRepositoryLink, String gitRepositoryLinkId)
 *           <li><p> createGitRepositoryLinkAsync(String parent, GitRepositoryLink gitRepositoryLink, String gitRepositoryLinkId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createGitRepositoryLinkOperationCallable()
 *           <li><p> createGitRepositoryLinkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteGitRepositoryLink</td>
 *      <td><p> Deletes a single GitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteGitRepositoryLinkAsync(DeleteGitRepositoryLinkRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteGitRepositoryLinkAsync(GitRepositoryLinkName name)
 *           <li><p> deleteGitRepositoryLinkAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteGitRepositoryLinkOperationCallable()
 *           <li><p> deleteGitRepositoryLinkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListGitRepositoryLinks</td>
 *      <td><p> Lists GitRepositoryLinks in a given project, location, and connection.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listGitRepositoryLinks(ListGitRepositoryLinksRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listGitRepositoryLinks(ConnectionName parent)
 *           <li><p> listGitRepositoryLinks(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listGitRepositoryLinksPagedCallable()
 *           <li><p> listGitRepositoryLinksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetGitRepositoryLink</td>
 *      <td><p> Gets details of a single GitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getGitRepositoryLink(GetGitRepositoryLinkRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getGitRepositoryLink(GitRepositoryLinkName name)
 *           <li><p> getGitRepositoryLink(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getGitRepositoryLinkCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchReadWriteToken</td>
 *      <td><p> Fetches read/write token of a given gitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchReadWriteToken(FetchReadWriteTokenRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchReadWriteToken(GitRepositoryLinkName gitRepositoryLink)
 *           <li><p> fetchReadWriteToken(String gitRepositoryLink)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchReadWriteTokenCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchReadToken</td>
 *      <td><p> Fetches read token of a given gitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchReadToken(FetchReadTokenRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchReadToken(GitRepositoryLinkName gitRepositoryLink)
 *           <li><p> fetchReadToken(String gitRepositoryLink)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchReadTokenCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> OpenGitRepositoryLinkPullRequest</td>
 *      <td><p> Opens a Pull Request in the remote SCM repository associated with a GitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> openGitRepositoryLinkPullRequest(OpenGitRepositoryLinkPullRequestRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> openGitRepositoryLinkPullRequest(GitRepositoryLinkName name, PullRequest pullRequest)
 *           <li><p> openGitRepositoryLinkPullRequest(String name, PullRequest pullRequest)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> openGitRepositoryLinkPullRequestCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchLinkableGitRepositories</td>
 *      <td><p> FetchLinkableGitRepositories returns a list of git repositories from an SCM that are available to be added to a Connection.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchLinkableGitRepositories(FetchLinkableGitRepositoriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchLinkableGitRepositories(ConnectionName connection)
 *           <li><p> fetchLinkableGitRepositories(String connection)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchLinkableGitRepositoriesPagedCallable()
 *           <li><p> fetchLinkableGitRepositoriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitHubInstallations</td>
 *      <td><p> FetchGitHubInstallations returns the list of GitHub Installations that are available to be added to a Connection. For github.com, only installations accessible to the authorizer token are returned. For GitHub Enterprise, all installations are returned.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitHubInstallations(FetchGitHubInstallationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitHubInstallations(ConnectionName connection)
 *           <li><p> fetchGitHubInstallations(String connection)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitHubInstallationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRefs</td>
 *      <td><p> Fetch the list of branches or tags for a given repository.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRefs(FetchGitRefsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRefs(GitRepositoryLinkName gitRepositoryLink, FetchGitRefsRequest.RefType refType)
 *           <li><p> fetchGitRefs(String gitRepositoryLink, FetchGitRefsRequest.RefType refType)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRefsPagedCallable()
 *           <li><p> fetchGitRefsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DiffGitRepositoryLinkCommit</td>
 *      <td><p> Diff commits for a GitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> diffGitRepositoryLinkCommit(DiffGitRepositoryLinkCommitRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> diffGitRepositoryLinkCommit(GitRepositoryLinkName name, String baseSha, String headSha)
 *           <li><p> diffGitRepositoryLinkCommit(String name, String baseSha, String headSha)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> diffGitRepositoryLinkCommitCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRepositoryLinkCommit</td>
 *      <td><p> Fetch Commit details from a Git repository link.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommit(FetchGitRepositoryLinkCommitRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommit(GitRepositoryLinkName name, String commitSha)
 *           <li><p> fetchGitRepositoryLinkCommit(String name, String commitSha)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommitCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRepositoryLinkCommitList</td>
 *      <td><p> Fetch a list of Commits from a Git repository link.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommitList(FetchGitRepositoryLinkCommitListRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommitList(GitRepositoryLinkName name, String ref)
 *           <li><p> fetchGitRepositoryLinkCommitList(String name, String ref)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkCommitListPagedCallable()
 *           <li><p> fetchGitRepositoryLinkCommitListCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRepositoryLinkFileBlame</td>
 *      <td><p> Fetches blame information for a file or line range in a file.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkFileBlame(FetchGitRepositoryLinkFileBlameRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkFileBlame(GitRepositoryLinkName name, String ref, String path)
 *           <li><p> fetchGitRepositoryLinkFileBlame(String name, String ref, String path)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkFileBlameCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRepositoryLinkPullRequest</td>
 *      <td><p> Fetch Pull Request details from a Git repository link.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequest(FetchGitRepositoryLinkPullRequestRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequest(GitRepositoryLinkName name, String pullRequestId)
 *           <li><p> fetchGitRepositoryLinkPullRequest(String name, String pullRequestId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequestCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AddGitRepositoryLinkPullRequestComment</td>
 *      <td><p> Add a comment to a Pull Request.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestComment(AddGitRepositoryLinkPullRequestCommentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestComment(GitRepositoryLinkName name, String pullRequestId, PullRequestComment comment)
 *           <li><p> addGitRepositoryLinkPullRequestComment(String name, String pullRequestId, PullRequestComment comment)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestCommentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AddGitRepositoryLinkPullRequestReviewComment</td>
 *      <td><p> Add a review comment (inline on diff) to a Pull Request.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestReviewComment(AddGitRepositoryLinkPullRequestReviewCommentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestReviewComment(GitRepositoryLinkName name, String pullRequestId, PullRequestReviewComment comment)
 *           <li><p> addGitRepositoryLinkPullRequestReviewComment(String name, String pullRequestId, PullRequestReviewComment comment)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> addGitRepositoryLinkPullRequestReviewCommentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ModifyGitRepositoryLinkPullRequest</td>
 *      <td><p> Modifies a Pull Request in the remote SCM repository associated with a GitRepositoryLink.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> modifyGitRepositoryLinkPullRequest(ModifyGitRepositoryLinkPullRequestRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> modifyGitRepositoryLinkPullRequest(GitRepositoryLinkName name, String pullRequestId)
 *           <li><p> modifyGitRepositoryLinkPullRequest(String name, String pullRequestId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> modifyGitRepositoryLinkPullRequestCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchGitRepositoryLinkPullRequestList</td>
 *      <td><p> Fetches a list of Pull Requests from the remote repository.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequestList(FetchGitRepositoryLinkPullRequestListRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequestList(GitRepositoryLinkName name)
 *           <li><p> fetchGitRepositoryLinkPullRequestList(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchGitRepositoryLinkPullRequestListPagedCallable()
 *           <li><p> fetchGitRepositoryLinkPullRequestListCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAccountConnectors</td>
 *      <td><p> Lists AccountConnectors in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAccountConnectors(ListAccountConnectorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAccountConnectors(LocationName parent)
 *           <li><p> listAccountConnectors(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAccountConnectorsPagedCallable()
 *           <li><p> listAccountConnectorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAccountConnector</td>
 *      <td><p> Gets details of a single AccountConnector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAccountConnector(GetAccountConnectorRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAccountConnector(AccountConnectorName name)
 *           <li><p> getAccountConnector(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAccountConnectorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAccountConnector</td>
 *      <td><p> Creates a new AccountConnector in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAccountConnectorAsync(CreateAccountConnectorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createAccountConnectorAsync(LocationName parent, AccountConnector accountConnector, String accountConnectorId)
 *           <li><p> createAccountConnectorAsync(String parent, AccountConnector accountConnector, String accountConnectorId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAccountConnectorOperationCallable()
 *           <li><p> createAccountConnectorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAccountConnector</td>
 *      <td><p> Updates the parameters of a single AccountConnector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAccountConnectorAsync(UpdateAccountConnectorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateAccountConnectorAsync(AccountConnector accountConnector, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAccountConnectorOperationCallable()
 *           <li><p> updateAccountConnectorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteAccountConnector</td>
 *      <td><p> Deletes a single AccountConnector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteAccountConnectorAsync(DeleteAccountConnectorRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteAccountConnectorAsync(AccountConnectorName name)
 *           <li><p> deleteAccountConnectorAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteAccountConnectorOperationCallable()
 *           <li><p> deleteAccountConnectorCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchAccessToken</td>
 *      <td><p> Fetches OAuth access token based on end user credentials.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchAccessToken(FetchAccessTokenRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchAccessToken(AccountConnectorName accountConnector)
 *           <li><p> fetchAccessToken(String accountConnector)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchAccessTokenCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListUsers</td>
 *      <td><p> Lists Users in a given project, location, and account_connector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listUsers(ListUsersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listUsers(AccountConnectorName parent)
 *           <li><p> listUsers(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listUsersPagedCallable()
 *           <li><p> listUsersCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteUser</td>
 *      <td><p> Deletes a single User.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteUserAsync(DeleteUserRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteUserAsync(UserName name)
 *           <li><p> deleteUserAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteUserOperationCallable()
 *           <li><p> deleteUserCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchSelf</td>
 *      <td><p> Fetch the User based on the user credentials.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchSelf(FetchSelfRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchSelf(AccountConnectorName name)
 *           <li><p> fetchSelf(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchSelfCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSelf</td>
 *      <td><p> Delete the User based on the user credentials.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSelfAsync(DeleteSelfRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteSelfAsync(AccountConnectorName name)
 *           <li><p> deleteSelfAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSelfOperationCallable()
 *           <li><p> deleteSelfCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> StartOAuth</td>
 *      <td><p> Starts OAuth flow for an account connector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> startOAuth(StartOAuthRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> startOAuth(AccountConnectorName accountConnector)
 *           <li><p> startOAuth(String accountConnector)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> startOAuthCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FinishOAuth</td>
 *      <td><p> Finishes OAuth flow for an account connector.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> finishOAuth(FinishOAuthRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> finishOAuth(AccountConnectorName accountConnector)
 *           <li><p> finishOAuth(String accountConnector)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> finishOAuthCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListLocations</td>
 *      <td><p> Lists information about the supported locations for this service.This method can be called in two ways:
 * <p> &#42;   &#42;&#42;List all public locations:&#42;&#42; Use the path `GET /v1/locations`.&#42;   &#42;&#42;List project-visible locations:&#42;&#42; Use the path`GET /v1/projects/{project_id}/locations`. This may include publiclocations as well as private or other locations specifically visibleto the project.</td>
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
 *  </table>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. To assist with
 * these names, generated resource name classes (ending in {@code Name}) provide static {@code of},
 * {@code format}, {@code parse}, and {@code isParsableFrom} methods to construct, validate, and
 * extract individual identifiers from resource names.
 *
 * <p>This class can be customized by passing in a custom instance of DeveloperConnectSettings to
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
 * DeveloperConnectSettings developerConnectSettings =
 *     DeveloperConnectSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * DeveloperConnectClient developerConnectClient =
 *     DeveloperConnectClient.create(developerConnectSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * developerConnectClient.close();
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
 * DeveloperConnectSettings developerConnectSettings =
 *     DeveloperConnectSettings.newBuilder().setEndpoint(myEndpoint).build();
 * DeveloperConnectClient developerConnectClient =
 *     DeveloperConnectClient.create(developerConnectSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * developerConnectClient.close();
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
 * DeveloperConnectSettings developerConnectSettings =
 *     DeveloperConnectSettings.newHttpJsonBuilder().build();
 * DeveloperConnectClient developerConnectClient =
 *     DeveloperConnectClient.create(developerConnectSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * developerConnectClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class DeveloperConnectClient implements BackgroundResource {
  private final @Nullable DeveloperConnectSettings settings;
  private final DeveloperConnectStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of DeveloperConnectClient with default settings. */
  public static final DeveloperConnectClient create() throws IOException {
    return create(DeveloperConnectSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of DeveloperConnectClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final DeveloperConnectClient create(DeveloperConnectSettings settings)
      throws IOException {
    return new DeveloperConnectClient(settings);
  }

  /**
   * Constructs an instance of DeveloperConnectClient, using the given stub for making calls. This
   * is for advanced usage - prefer using create(DeveloperConnectSettings).
   */
  public static final DeveloperConnectClient create(DeveloperConnectStub stub) {
    return new DeveloperConnectClient(stub);
  }

  /**
   * Constructs an instance of DeveloperConnectClient, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected DeveloperConnectClient(DeveloperConnectSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((DeveloperConnectStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected DeveloperConnectClient(DeveloperConnectStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable DeveloperConnectSettings getSettings() {
    return settings;
  }

  public DeveloperConnectStub getStub() {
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
   * Lists Connections in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (Connection element : developerConnectClient.listConnections(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListConnectionsRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListConnectionsPagedResponse listConnections(@Nullable LocationName parent) {
    ListConnectionsRequest request =
        ListConnectionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listConnections(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Connections in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (Connection element : developerConnectClient.listConnections(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListConnectionsRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListConnectionsPagedResponse listConnections(String parent) {
    ListConnectionsRequest request = ListConnectionsRequest.newBuilder().setParent(parent).build();
    return listConnections(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Connections in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListConnectionsRequest request =
   *       ListConnectionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (Connection element : developerConnectClient.listConnections(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListConnectionsPagedResponse listConnections(ListConnectionsRequest request) {
    return listConnectionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Connections in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListConnectionsRequest request =
   *       ListConnectionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<Connection> future =
   *       developerConnectClient.listConnectionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Connection element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListConnectionsRequest, ListConnectionsPagedResponse>
      listConnectionsPagedCallable() {
    return stub.listConnectionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listConnections(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Lists Connections in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListConnectionsRequest request =
   *       ListConnectionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListConnectionsResponse response =
   *         developerConnectClient.listConnectionsCallable().call(request);
   *     for (Connection element : response.getConnectionsList()) {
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
  public final UnaryCallable<ListConnectionsRequest, ListConnectionsResponse>
      listConnectionsCallable() {
    return stub.listConnectionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName name = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   Connection response = developerConnectClient.getConnection(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Connection getConnection(@Nullable ConnectionName name) {
    GetConnectionRequest request =
        GetConnectionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getConnection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   Connection response = developerConnectClient.getConnection(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Connection getConnection(String name) {
    GetConnectionRequest request = GetConnectionRequest.newBuilder().setName(name).build();
    return getConnection(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetConnectionRequest request =
   *       GetConnectionRequest.newBuilder()
   *           .setName(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .build();
   *   Connection response = developerConnectClient.getConnection(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Connection getConnection(GetConnectionRequest request) {
    return getConnectionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getConnection(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link DeveloperConnectSettings}.
   *
   * <p>Gets details of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetConnectionRequest request =
   *       GetConnectionRequest.newBuilder()
   *           .setName(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .build();
   *   ApiFuture<Connection> future =
   *       developerConnectClient.getConnectionCallable().futureCall(request);
   *   // Do something.
   *   Connection response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetConnectionRequest, Connection> getConnectionCallable() {
    return stub.getConnectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new Connection in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   Connection connection = Connection.newBuilder().build();
   *   String connectionId = "connectionId1923106969";
   *   Connection response =
   *       developerConnectClient.createConnectionAsync(parent, connection, connectionId).get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param connection Required. The resource being created
   * @param connectionId Required. Id of the requesting object If auto-generating Id server-side,
   *     remove this field and connection_id from the method_signature of Create RPC
   */
  public final OperationFuture<Connection, OperationMetadata> createConnectionAsync(
      @Nullable LocationName parent, Connection connection, String connectionId) {
    CreateConnectionRequest request =
        CreateConnectionRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setConnection(connection)
            .setConnectionId(connectionId)
            .build();
    return createConnectionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new Connection in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   Connection connection = Connection.newBuilder().build();
   *   String connectionId = "connectionId1923106969";
   *   Connection response =
   *       developerConnectClient.createConnectionAsync(parent, connection, connectionId).get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param connection Required. The resource being created
   * @param connectionId Required. Id of the requesting object If auto-generating Id server-side,
   *     remove this field and connection_id from the method_signature of Create RPC
   */
  public final OperationFuture<Connection, OperationMetadata> createConnectionAsync(
      String parent, Connection connection, String connectionId) {
    CreateConnectionRequest request =
        CreateConnectionRequest.newBuilder()
            .setParent(parent)
            .setConnection(connection)
            .setConnectionId(connectionId)
            .build();
    return createConnectionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new Connection in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateConnectionRequest request =
   *       CreateConnectionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setConnectionId("connectionId1923106969")
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   Connection response = developerConnectClient.createConnectionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Connection, OperationMetadata> createConnectionAsync(
      CreateConnectionRequest request) {
    return createConnectionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createConnectionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new Connection in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateConnectionRequest request =
   *       CreateConnectionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setConnectionId("connectionId1923106969")
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<Connection, OperationMetadata> future =
   *       developerConnectClient.createConnectionOperationCallable().futureCall(request);
   *   // Do something.
   *   Connection response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateConnectionRequest, Connection, OperationMetadata>
      createConnectionOperationCallable() {
    return stub.createConnectionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createConnectionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Creates a new Connection in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateConnectionRequest request =
   *       CreateConnectionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setConnectionId("connectionId1923106969")
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.createConnectionCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateConnectionRequest, Operation> createConnectionCallable() {
    return stub.createConnectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single Connection.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   Connection connection = Connection.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Connection response =
   *       developerConnectClient.updateConnectionAsync(connection, updateMask).get();
   * }
   * }</pre>
   *
   * @param connection Required. The resource being updated
   * @param updateMask Required. Field mask is used to specify the fields to be overwritten in the
   *     Connection resource by the update. The fields specified in the update_mask are relative to
   *     the resource, not the full request. A field will be overwritten if it is in the mask. If
   *     the user does not provide a mask then all fields will be overwritten.
   */
  public final OperationFuture<Connection, OperationMetadata> updateConnectionAsync(
      Connection connection, FieldMask updateMask) {
    UpdateConnectionRequest request =
        UpdateConnectionRequest.newBuilder()
            .setConnection(connection)
            .setUpdateMask(updateMask)
            .build();
    return updateConnectionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single Connection.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateConnectionRequest request =
   *       UpdateConnectionRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   Connection response = developerConnectClient.updateConnectionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Connection, OperationMetadata> updateConnectionAsync(
      UpdateConnectionRequest request) {
    return updateConnectionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateConnectionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the parameters of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateConnectionRequest request =
   *       UpdateConnectionRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<Connection, OperationMetadata> future =
   *       developerConnectClient.updateConnectionOperationCallable().futureCall(request);
   *   // Do something.
   *   Connection response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateConnectionRequest, Connection, OperationMetadata>
      updateConnectionOperationCallable() {
    return stub.updateConnectionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateConnectionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Updates the parameters of a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateConnectionRequest request =
   *       UpdateConnectionRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setConnection(Connection.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.updateConnectionCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateConnectionRequest, Operation> updateConnectionCallable() {
    return stub.updateConnectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single Connection.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName name = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   developerConnectClient.deleteConnectionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteConnectionAsync(
      @Nullable ConnectionName name) {
    DeleteConnectionRequest request =
        DeleteConnectionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteConnectionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single Connection.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   developerConnectClient.deleteConnectionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteConnectionAsync(String name) {
    DeleteConnectionRequest request = DeleteConnectionRequest.newBuilder().setName(name).build();
    return deleteConnectionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single Connection.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteConnectionRequest request =
   *       DeleteConnectionRequest.newBuilder()
   *           .setName(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   developerConnectClient.deleteConnectionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteConnectionAsync(
      DeleteConnectionRequest request) {
    return deleteConnectionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteConnectionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteConnectionRequest request =
   *       DeleteConnectionRequest.newBuilder()
   *           .setName(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       developerConnectClient.deleteConnectionOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteConnectionRequest, Empty, OperationMetadata>
      deleteConnectionOperationCallable() {
    return stub.deleteConnectionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteConnectionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Deletes a single Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteConnectionRequest request =
   *       DeleteConnectionRequest.newBuilder()
   *           .setName(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.deleteConnectionCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteConnectionRequest, Operation> deleteConnectionCallable() {
    return stub.deleteConnectionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure
   * the Git Repository to send webhook events to Developer Connect. Connections that use Firebase
   * GitHub Application will have events forwarded to the Firebase service. Connections that use
   * Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other
   * Connections will have events forwarded to Cloud Build.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName parent = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   GitRepositoryLink gitRepositoryLink = GitRepositoryLink.newBuilder().build();
   *   String gitRepositoryLinkId = "gitRepositoryLinkId684669585";
   *   GitRepositoryLink response =
   *       developerConnectClient
   *           .createGitRepositoryLinkAsync(parent, gitRepositoryLink, gitRepositoryLinkId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param gitRepositoryLink Required. The resource being created
   * @param gitRepositoryLinkId Required. The ID to use for the repository, which will become the
   *     final component of the repository's resource name. This ID should be unique in the
   *     connection. Allows alphanumeric characters and any of -._~%!$&amp;'()&#42;+,;={@literal @}.
   */
  public final OperationFuture<GitRepositoryLink, OperationMetadata> createGitRepositoryLinkAsync(
      @Nullable ConnectionName parent,
      GitRepositoryLink gitRepositoryLink,
      String gitRepositoryLinkId) {
    CreateGitRepositoryLinkRequest request =
        CreateGitRepositoryLinkRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setGitRepositoryLink(gitRepositoryLink)
            .setGitRepositoryLinkId(gitRepositoryLinkId)
            .build();
    return createGitRepositoryLinkAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure
   * the Git Repository to send webhook events to Developer Connect. Connections that use Firebase
   * GitHub Application will have events forwarded to the Firebase service. Connections that use
   * Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other
   * Connections will have events forwarded to Cloud Build.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   GitRepositoryLink gitRepositoryLink = GitRepositoryLink.newBuilder().build();
   *   String gitRepositoryLinkId = "gitRepositoryLinkId684669585";
   *   GitRepositoryLink response =
   *       developerConnectClient
   *           .createGitRepositoryLinkAsync(parent, gitRepositoryLink, gitRepositoryLinkId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param gitRepositoryLink Required. The resource being created
   * @param gitRepositoryLinkId Required. The ID to use for the repository, which will become the
   *     final component of the repository's resource name. This ID should be unique in the
   *     connection. Allows alphanumeric characters and any of -._~%!$&amp;'()&#42;+,;={@literal @}.
   */
  public final OperationFuture<GitRepositoryLink, OperationMetadata> createGitRepositoryLinkAsync(
      String parent, GitRepositoryLink gitRepositoryLink, String gitRepositoryLinkId) {
    CreateGitRepositoryLinkRequest request =
        CreateGitRepositoryLinkRequest.newBuilder()
            .setParent(parent)
            .setGitRepositoryLink(gitRepositoryLink)
            .setGitRepositoryLinkId(gitRepositoryLinkId)
            .build();
    return createGitRepositoryLinkAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure
   * the Git Repository to send webhook events to Developer Connect. Connections that use Firebase
   * GitHub Application will have events forwarded to the Firebase service. Connections that use
   * Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other
   * Connections will have events forwarded to Cloud Build.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateGitRepositoryLinkRequest request =
   *       CreateGitRepositoryLinkRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setGitRepositoryLink(GitRepositoryLink.newBuilder().build())
   *           .setGitRepositoryLinkId("gitRepositoryLinkId684669585")
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   GitRepositoryLink response =
   *       developerConnectClient.createGitRepositoryLinkAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<GitRepositoryLink, OperationMetadata> createGitRepositoryLinkAsync(
      CreateGitRepositoryLinkRequest request) {
    return createGitRepositoryLinkOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createGitRepositoryLinkAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure
   * the Git Repository to send webhook events to Developer Connect. Connections that use Firebase
   * GitHub Application will have events forwarded to the Firebase service. Connections that use
   * Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other
   * Connections will have events forwarded to Cloud Build.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateGitRepositoryLinkRequest request =
   *       CreateGitRepositoryLinkRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setGitRepositoryLink(GitRepositoryLink.newBuilder().build())
   *           .setGitRepositoryLinkId("gitRepositoryLinkId684669585")
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<GitRepositoryLink, OperationMetadata> future =
   *       developerConnectClient.createGitRepositoryLinkOperationCallable().futureCall(request);
   *   // Do something.
   *   GitRepositoryLink response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateGitRepositoryLinkRequest, GitRepositoryLink, OperationMetadata>
      createGitRepositoryLinkOperationCallable() {
    return stub.createGitRepositoryLinkOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createGitRepositoryLinkAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Creates a GitRepositoryLink. Upon linking a Git Repository, Developer Connect will configure
   * the Git Repository to send webhook events to Developer Connect. Connections that use Firebase
   * GitHub Application will have events forwarded to the Firebase service. Connections that use
   * Gemini Code Assist will have events forwarded to Gemini Code Assist service. All other
   * Connections will have events forwarded to Cloud Build.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateGitRepositoryLinkRequest request =
   *       CreateGitRepositoryLinkRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setGitRepositoryLink(GitRepositoryLink.newBuilder().build())
   *           .setGitRepositoryLinkId("gitRepositoryLinkId684669585")
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.createGitRepositoryLinkCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateGitRepositoryLinkRequest, Operation>
      createGitRepositoryLinkCallable() {
    return stub.createGitRepositoryLinkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single GitRepositoryLink.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   developerConnectClient.deleteGitRepositoryLinkAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteGitRepositoryLinkAsync(
      @Nullable GitRepositoryLinkName name) {
    DeleteGitRepositoryLinkRequest request =
        DeleteGitRepositoryLinkRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteGitRepositoryLinkAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single GitRepositoryLink.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   developerConnectClient.deleteGitRepositoryLinkAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteGitRepositoryLinkAsync(String name) {
    DeleteGitRepositoryLinkRequest request =
        DeleteGitRepositoryLinkRequest.newBuilder().setName(name).build();
    return deleteGitRepositoryLinkAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single GitRepositoryLink.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteGitRepositoryLinkRequest request =
   *       DeleteGitRepositoryLinkRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   developerConnectClient.deleteGitRepositoryLinkAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteGitRepositoryLinkAsync(
      DeleteGitRepositoryLinkRequest request) {
    return deleteGitRepositoryLinkOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteGitRepositoryLinkAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteGitRepositoryLinkRequest request =
   *       DeleteGitRepositoryLinkRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       developerConnectClient.deleteGitRepositoryLinkOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteGitRepositoryLinkRequest, Empty, OperationMetadata>
      deleteGitRepositoryLinkOperationCallable() {
    return stub.deleteGitRepositoryLinkOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteGitRepositoryLinkAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Deletes a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteGitRepositoryLinkRequest request =
   *       DeleteGitRepositoryLinkRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.deleteGitRepositoryLinkCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteGitRepositoryLinkRequest, Operation>
      deleteGitRepositoryLinkCallable() {
    return stub.deleteGitRepositoryLinkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists GitRepositoryLinks in a given project, location, and connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName parent = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   for (GitRepositoryLink element :
   *       developerConnectClient.listGitRepositoryLinks(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListGitRepositoryLinksRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGitRepositoryLinksPagedResponse listGitRepositoryLinks(
      @Nullable ConnectionName parent) {
    ListGitRepositoryLinksRequest request =
        ListGitRepositoryLinksRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listGitRepositoryLinks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists GitRepositoryLinks in a given project, location, and connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   for (GitRepositoryLink element :
   *       developerConnectClient.listGitRepositoryLinks(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListGitRepositoryLinksRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGitRepositoryLinksPagedResponse listGitRepositoryLinks(String parent) {
    ListGitRepositoryLinksRequest request =
        ListGitRepositoryLinksRequest.newBuilder().setParent(parent).build();
    return listGitRepositoryLinks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists GitRepositoryLinks in a given project, location, and connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListGitRepositoryLinksRequest request =
   *       ListGitRepositoryLinksRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (GitRepositoryLink element :
   *       developerConnectClient.listGitRepositoryLinks(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGitRepositoryLinksPagedResponse listGitRepositoryLinks(
      ListGitRepositoryLinksRequest request) {
    return listGitRepositoryLinksPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists GitRepositoryLinks in a given project, location, and connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListGitRepositoryLinksRequest request =
   *       ListGitRepositoryLinksRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<GitRepositoryLink> future =
   *       developerConnectClient.listGitRepositoryLinksPagedCallable().futureCall(request);
   *   // Do something.
   *   for (GitRepositoryLink element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListGitRepositoryLinksRequest, ListGitRepositoryLinksPagedResponse>
      listGitRepositoryLinksPagedCallable() {
    return stub.listGitRepositoryLinksPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listGitRepositoryLinks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Lists GitRepositoryLinks in a given project, location, and connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListGitRepositoryLinksRequest request =
   *       ListGitRepositoryLinksRequest.newBuilder()
   *           .setParent(ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListGitRepositoryLinksResponse response =
   *         developerConnectClient.listGitRepositoryLinksCallable().call(request);
   *     for (GitRepositoryLink element : response.getGitRepositoryLinksList()) {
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
  public final UnaryCallable<ListGitRepositoryLinksRequest, ListGitRepositoryLinksResponse>
      listGitRepositoryLinksCallable() {
    return stub.listGitRepositoryLinksCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   GitRepositoryLink response = developerConnectClient.getGitRepositoryLink(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GitRepositoryLink getGitRepositoryLink(@Nullable GitRepositoryLinkName name) {
    GetGitRepositoryLinkRequest request =
        GetGitRepositoryLinkRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getGitRepositoryLink(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   GitRepositoryLink response = developerConnectClient.getGitRepositoryLink(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GitRepositoryLink getGitRepositoryLink(String name) {
    GetGitRepositoryLinkRequest request =
        GetGitRepositoryLinkRequest.newBuilder().setName(name).build();
    return getGitRepositoryLink(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetGitRepositoryLinkRequest request =
   *       GetGitRepositoryLinkRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   GitRepositoryLink response = developerConnectClient.getGitRepositoryLink(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GitRepositoryLink getGitRepositoryLink(GetGitRepositoryLinkRequest request) {
    return getGitRepositoryLinkCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getGitRepositoryLink(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Gets details of a single GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetGitRepositoryLinkRequest request =
   *       GetGitRepositoryLinkRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   ApiFuture<GitRepositoryLink> future =
   *       developerConnectClient.getGitRepositoryLinkCallable().futureCall(request);
   *   // Do something.
   *   GitRepositoryLink response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetGitRepositoryLinkRequest, GitRepositoryLink>
      getGitRepositoryLinkCallable() {
    return stub.getGitRepositoryLinkCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read/write token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   FetchReadWriteTokenResponse response =
   *       developerConnectClient.fetchReadWriteToken(gitRepositoryLink);
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of the gitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadWriteTokenResponse fetchReadWriteToken(
      @Nullable GitRepositoryLinkName gitRepositoryLink) {
    FetchReadWriteTokenRequest request =
        FetchReadWriteTokenRequest.newBuilder()
            .setGitRepositoryLink(gitRepositoryLink == null ? null : gitRepositoryLink.toString())
            .build();
    return fetchReadWriteToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read/write token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   FetchReadWriteTokenResponse response =
   *       developerConnectClient.fetchReadWriteToken(gitRepositoryLink);
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of the gitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadWriteTokenResponse fetchReadWriteToken(String gitRepositoryLink) {
    FetchReadWriteTokenRequest request =
        FetchReadWriteTokenRequest.newBuilder().setGitRepositoryLink(gitRepositoryLink).build();
    return fetchReadWriteToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read/write token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchReadWriteTokenRequest request =
   *       FetchReadWriteTokenRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   FetchReadWriteTokenResponse response = developerConnectClient.fetchReadWriteToken(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadWriteTokenResponse fetchReadWriteToken(FetchReadWriteTokenRequest request) {
    return fetchReadWriteTokenCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code fetchReadWriteToken(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetches read/write token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchReadWriteTokenRequest request =
   *       FetchReadWriteTokenRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   ApiFuture<FetchReadWriteTokenResponse> future =
   *       developerConnectClient.fetchReadWriteTokenCallable().futureCall(request);
   *   // Do something.
   *   FetchReadWriteTokenResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchReadWriteTokenRequest, FetchReadWriteTokenResponse>
      fetchReadWriteTokenCallable() {
    return stub.fetchReadWriteTokenCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   FetchReadTokenResponse response = developerConnectClient.fetchReadToken(gitRepositoryLink);
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of the gitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadTokenResponse fetchReadToken(
      @Nullable GitRepositoryLinkName gitRepositoryLink) {
    FetchReadTokenRequest request =
        FetchReadTokenRequest.newBuilder()
            .setGitRepositoryLink(gitRepositoryLink == null ? null : gitRepositoryLink.toString())
            .build();
    return fetchReadToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   FetchReadTokenResponse response = developerConnectClient.fetchReadToken(gitRepositoryLink);
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of the gitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadTokenResponse fetchReadToken(String gitRepositoryLink) {
    FetchReadTokenRequest request =
        FetchReadTokenRequest.newBuilder().setGitRepositoryLink(gitRepositoryLink).build();
    return fetchReadToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches read token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchReadTokenRequest request =
   *       FetchReadTokenRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   FetchReadTokenResponse response = developerConnectClient.fetchReadToken(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchReadTokenResponse fetchReadToken(FetchReadTokenRequest request) {
    return fetchReadTokenCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code fetchReadToken(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link DeveloperConnectSettings}.
   *
   * <p>Fetches read token of a given gitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchReadTokenRequest request =
   *       FetchReadTokenRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .build();
   *   ApiFuture<FetchReadTokenResponse> future =
   *       developerConnectClient.fetchReadTokenCallable().futureCall(request);
   *   // Do something.
   *   FetchReadTokenResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchReadTokenRequest, FetchReadTokenResponse>
      fetchReadTokenCallable() {
    return stub.fetchReadTokenCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Opens a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   PullRequest pullRequest = PullRequest.newBuilder().build();
   *   PullRequest response =
   *       developerConnectClient.openGitRepositoryLinkPullRequest(name, pullRequest);
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequest Required. The Pull Request details to open. Input fields used: title, body,
   *     head_ref, base_ref.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest openGitRepositoryLinkPullRequest(
      @Nullable GitRepositoryLinkName name, PullRequest pullRequest) {
    OpenGitRepositoryLinkPullRequestRequest request =
        OpenGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setPullRequest(pullRequest)
            .build();
    return openGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Opens a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   PullRequest pullRequest = PullRequest.newBuilder().build();
   *   PullRequest response =
   *       developerConnectClient.openGitRepositoryLinkPullRequest(name, pullRequest);
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequest Required. The Pull Request details to open. Input fields used: title, body,
   *     head_ref, base_ref.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest openGitRepositoryLinkPullRequest(String name, PullRequest pullRequest) {
    OpenGitRepositoryLinkPullRequestRequest request =
        OpenGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name)
            .setPullRequest(pullRequest)
            .build();
    return openGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Opens a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   OpenGitRepositoryLinkPullRequestRequest request =
   *       OpenGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequest(PullRequest.newBuilder().build())
   *           .build();
   *   PullRequest response = developerConnectClient.openGitRepositoryLinkPullRequest(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest openGitRepositoryLinkPullRequest(
      OpenGitRepositoryLinkPullRequestRequest request) {
    return openGitRepositoryLinkPullRequestCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * openGitRepositoryLinkPullRequest(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Opens a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   OpenGitRepositoryLinkPullRequestRequest request =
   *       OpenGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequest(PullRequest.newBuilder().build())
   *           .build();
   *   ApiFuture<PullRequest> future =
   *       developerConnectClient.openGitRepositoryLinkPullRequestCallable().futureCall(request);
   *   // Do something.
   *   PullRequest response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<OpenGitRepositoryLinkPullRequestRequest, PullRequest>
      openGitRepositoryLinkPullRequestCallable() {
    return stub.openGitRepositoryLinkPullRequestCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchLinkableGitRepositories returns a list of git repositories from an SCM that are available
   * to be added to a Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName connection = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   for (LinkableGitRepository element :
   *       developerConnectClient.fetchLinkableGitRepositories(connection).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param connection Required. The name of the Connection. Format:
   *     `projects/&#42;/locations/&#42;/connections/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchLinkableGitRepositoriesPagedResponse fetchLinkableGitRepositories(
      @Nullable ConnectionName connection) {
    FetchLinkableGitRepositoriesRequest request =
        FetchLinkableGitRepositoriesRequest.newBuilder()
            .setConnection(connection == null ? null : connection.toString())
            .build();
    return fetchLinkableGitRepositories(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchLinkableGitRepositories returns a list of git repositories from an SCM that are available
   * to be added to a Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String connection = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   for (LinkableGitRepository element :
   *       developerConnectClient.fetchLinkableGitRepositories(connection).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param connection Required. The name of the Connection. Format:
   *     `projects/&#42;/locations/&#42;/connections/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchLinkableGitRepositoriesPagedResponse fetchLinkableGitRepositories(
      String connection) {
    FetchLinkableGitRepositoriesRequest request =
        FetchLinkableGitRepositoriesRequest.newBuilder().setConnection(connection).build();
    return fetchLinkableGitRepositories(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchLinkableGitRepositories returns a list of git repositories from an SCM that are available
   * to be added to a Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchLinkableGitRepositoriesRequest request =
   *       FetchLinkableGitRepositoriesRequest.newBuilder()
   *           .setConnection(
   *               ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (LinkableGitRepository element :
   *       developerConnectClient.fetchLinkableGitRepositories(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchLinkableGitRepositoriesPagedResponse fetchLinkableGitRepositories(
      FetchLinkableGitRepositoriesRequest request) {
    return fetchLinkableGitRepositoriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchLinkableGitRepositories returns a list of git repositories from an SCM that are available
   * to be added to a Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchLinkableGitRepositoriesRequest request =
   *       FetchLinkableGitRepositoriesRequest.newBuilder()
   *           .setConnection(
   *               ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<LinkableGitRepository> future =
   *       developerConnectClient.fetchLinkableGitRepositoriesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (LinkableGitRepository element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchLinkableGitRepositoriesRequest, FetchLinkableGitRepositoriesPagedResponse>
      fetchLinkableGitRepositoriesPagedCallable() {
    return stub.fetchLinkableGitRepositoriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchLinkableGitRepositories(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>FetchLinkableGitRepositories returns a list of git repositories from an SCM that are
   * available to be added to a Connection.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchLinkableGitRepositoriesRequest request =
   *       FetchLinkableGitRepositoriesRequest.newBuilder()
   *           .setConnection(
   *               ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     FetchLinkableGitRepositoriesResponse response =
   *         developerConnectClient.fetchLinkableGitRepositoriesCallable().call(request);
   *     for (LinkableGitRepository element : response.getLinkableGitRepositoriesList()) {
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
          FetchLinkableGitRepositoriesRequest, FetchLinkableGitRepositoriesResponse>
      fetchLinkableGitRepositoriesCallable() {
    return stub.fetchLinkableGitRepositoriesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchGitHubInstallations returns the list of GitHub Installations that are available to be
   * added to a Connection. For github.com, only installations accessible to the authorizer token
   * are returned. For GitHub Enterprise, all installations are returned.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ConnectionName connection = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]");
   *   FetchGitHubInstallationsResponse response =
   *       developerConnectClient.fetchGitHubInstallations(connection);
   * }
   * }</pre>
   *
   * @param connection Required. The resource name of the connection in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitHubInstallationsResponse fetchGitHubInstallations(
      @Nullable ConnectionName connection) {
    FetchGitHubInstallationsRequest request =
        FetchGitHubInstallationsRequest.newBuilder()
            .setConnection(connection == null ? null : connection.toString())
            .build();
    return fetchGitHubInstallations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchGitHubInstallations returns the list of GitHub Installations that are available to be
   * added to a Connection. For github.com, only installations accessible to the authorizer token
   * are returned. For GitHub Enterprise, all installations are returned.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String connection = ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString();
   *   FetchGitHubInstallationsResponse response =
   *       developerConnectClient.fetchGitHubInstallations(connection);
   * }
   * }</pre>
   *
   * @param connection Required. The resource name of the connection in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitHubInstallationsResponse fetchGitHubInstallations(String connection) {
    FetchGitHubInstallationsRequest request =
        FetchGitHubInstallationsRequest.newBuilder().setConnection(connection).build();
    return fetchGitHubInstallations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchGitHubInstallations returns the list of GitHub Installations that are available to be
   * added to a Connection. For github.com, only installations accessible to the authorizer token
   * are returned. For GitHub Enterprise, all installations are returned.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitHubInstallationsRequest request =
   *       FetchGitHubInstallationsRequest.newBuilder()
   *           .setConnection(
   *               ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .build();
   *   FetchGitHubInstallationsResponse response =
   *       developerConnectClient.fetchGitHubInstallations(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitHubInstallationsResponse fetchGitHubInstallations(
      FetchGitHubInstallationsRequest request) {
    return fetchGitHubInstallationsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * fetchGitHubInstallations(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>FetchGitHubInstallations returns the list of GitHub Installations that are available to be
   * added to a Connection. For github.com, only installations accessible to the authorizer token
   * are returned. For GitHub Enterprise, all installations are returned.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitHubInstallationsRequest request =
   *       FetchGitHubInstallationsRequest.newBuilder()
   *           .setConnection(
   *               ConnectionName.of("[PROJECT]", "[LOCATION]", "[CONNECTION]").toString())
   *           .build();
   *   ApiFuture<FetchGitHubInstallationsResponse> future =
   *       developerConnectClient.fetchGitHubInstallationsCallable().futureCall(request);
   *   // Do something.
   *   FetchGitHubInstallationsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchGitHubInstallationsRequest, FetchGitHubInstallationsResponse>
      fetchGitHubInstallationsCallable() {
    return stub.fetchGitHubInstallationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the list of branches or tags for a given repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   FetchGitRefsRequest.RefType refType = FetchGitRefsRequest.RefType.forNumber(0);
   *   for (String element :
   *       developerConnectClient.fetchGitRefs(gitRepositoryLink, refType).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param refType Required. Type of refs to fetch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRefsPagedResponse fetchGitRefs(
      @Nullable GitRepositoryLinkName gitRepositoryLink, FetchGitRefsRequest.RefType refType) {
    FetchGitRefsRequest request =
        FetchGitRefsRequest.newBuilder()
            .setGitRepositoryLink(gitRepositoryLink == null ? null : gitRepositoryLink.toString())
            .setRefType(refType)
            .build();
    return fetchGitRefs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the list of branches or tags for a given repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String gitRepositoryLink =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   FetchGitRefsRequest.RefType refType = FetchGitRefsRequest.RefType.forNumber(0);
   *   for (String element :
   *       developerConnectClient.fetchGitRefs(gitRepositoryLink, refType).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param gitRepositoryLink Required. The resource name of GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param refType Required. Type of refs to fetch.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRefsPagedResponse fetchGitRefs(
      String gitRepositoryLink, FetchGitRefsRequest.RefType refType) {
    FetchGitRefsRequest request =
        FetchGitRefsRequest.newBuilder()
            .setGitRepositoryLink(gitRepositoryLink)
            .setRefType(refType)
            .build();
    return fetchGitRefs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the list of branches or tags for a given repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRefsRequest request =
   *       FetchGitRefsRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (String element : developerConnectClient.fetchGitRefs(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRefsPagedResponse fetchGitRefs(FetchGitRefsRequest request) {
    return fetchGitRefsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the list of branches or tags for a given repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRefsRequest request =
   *       FetchGitRefsRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<String> future =
   *       developerConnectClient.fetchGitRefsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (String element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchGitRefsRequest, FetchGitRefsPagedResponse>
      fetchGitRefsPagedCallable() {
    return stub.fetchGitRefsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchGitRefs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetch the list of branches or tags for a given repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRefsRequest request =
   *       FetchGitRefsRequest.newBuilder()
   *           .setGitRepositoryLink(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     FetchGitRefsResponse response = developerConnectClient.fetchGitRefsCallable().call(request);
   *     for (String element : response.getRefNamesList()) {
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
  public final UnaryCallable<FetchGitRefsRequest, FetchGitRefsResponse> fetchGitRefsCallable() {
    return stub.fetchGitRefsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Diff commits for a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String baseSha = "baseSha-332627941";
   *   String headSha = "headSha795290284";
   *   DiffGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.diffGitRepositoryLinkCommit(name, baseSha, headSha);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink.
   * @param baseSha Required. The base commit SHA or ref.
   * @param headSha Required. The head commit SHA or ref.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DiffGitRepositoryLinkCommitResponse diffGitRepositoryLinkCommit(
      @Nullable GitRepositoryLinkName name, String baseSha, String headSha) {
    DiffGitRepositoryLinkCommitRequest request =
        DiffGitRepositoryLinkCommitRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setBaseSha(baseSha)
            .setHeadSha(headSha)
            .build();
    return diffGitRepositoryLinkCommit(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Diff commits for a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String baseSha = "baseSha-332627941";
   *   String headSha = "headSha795290284";
   *   DiffGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.diffGitRepositoryLinkCommit(name, baseSha, headSha);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink.
   * @param baseSha Required. The base commit SHA or ref.
   * @param headSha Required. The head commit SHA or ref.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DiffGitRepositoryLinkCommitResponse diffGitRepositoryLinkCommit(
      String name, String baseSha, String headSha) {
    DiffGitRepositoryLinkCommitRequest request =
        DiffGitRepositoryLinkCommitRequest.newBuilder()
            .setName(name)
            .setBaseSha(baseSha)
            .setHeadSha(headSha)
            .build();
    return diffGitRepositoryLinkCommit(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Diff commits for a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DiffGitRepositoryLinkCommitRequest request =
   *       DiffGitRepositoryLinkCommitRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setBaseSha("baseSha-332627941")
   *           .setHeadSha("headSha795290284")
   *           .addAllPathFilters(new ArrayList<String>())
   *           .build();
   *   DiffGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.diffGitRepositoryLinkCommit(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DiffGitRepositoryLinkCommitResponse diffGitRepositoryLinkCommit(
      DiffGitRepositoryLinkCommitRequest request) {
    return diffGitRepositoryLinkCommitCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * diffGitRepositoryLinkCommit(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Diff commits for a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DiffGitRepositoryLinkCommitRequest request =
   *       DiffGitRepositoryLinkCommitRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setBaseSha("baseSha-332627941")
   *           .setHeadSha("headSha795290284")
   *           .addAllPathFilters(new ArrayList<String>())
   *           .build();
   *   ApiFuture<DiffGitRepositoryLinkCommitResponse> future =
   *       developerConnectClient.diffGitRepositoryLinkCommitCallable().futureCall(request);
   *   // Do something.
   *   DiffGitRepositoryLinkCommitResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          DiffGitRepositoryLinkCommitRequest, DiffGitRepositoryLinkCommitResponse>
      diffGitRepositoryLinkCommitCallable() {
    return stub.diffGitRepositoryLinkCommitCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Commit details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String commitSha = "commitSha-1491174411";
   *   FetchGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkCommit(name, commitSha);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param commitSha Required. The commit SHA, or symbolic revision (e.g., branch name, tag, or Git
   *     reference).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitResponse fetchGitRepositoryLinkCommit(
      @Nullable GitRepositoryLinkName name, String commitSha) {
    FetchGitRepositoryLinkCommitRequest request =
        FetchGitRepositoryLinkCommitRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setCommitSha(commitSha)
            .build();
    return fetchGitRepositoryLinkCommit(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Commit details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String commitSha = "commitSha-1491174411";
   *   FetchGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkCommit(name, commitSha);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param commitSha Required. The commit SHA, or symbolic revision (e.g., branch name, tag, or Git
   *     reference).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitResponse fetchGitRepositoryLinkCommit(
      String name, String commitSha) {
    FetchGitRepositoryLinkCommitRequest request =
        FetchGitRepositoryLinkCommitRequest.newBuilder()
            .setName(name)
            .setCommitSha(commitSha)
            .build();
    return fetchGitRepositoryLinkCommit(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Commit details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkCommitRequest request =
   *       FetchGitRepositoryLinkCommitRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setCommitSha("commitSha-1491174411")
   *           .setView(CommitView.forNumber(0))
   *           .addAllPathFilters(new ArrayList<String>())
   *           .build();
   *   FetchGitRepositoryLinkCommitResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkCommit(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitResponse fetchGitRepositoryLinkCommit(
      FetchGitRepositoryLinkCommitRequest request) {
    return fetchGitRepositoryLinkCommitCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * fetchGitRepositoryLinkCommit(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetch Commit details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkCommitRequest request =
   *       FetchGitRepositoryLinkCommitRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setCommitSha("commitSha-1491174411")
   *           .setView(CommitView.forNumber(0))
   *           .addAllPathFilters(new ArrayList<String>())
   *           .build();
   *   ApiFuture<FetchGitRepositoryLinkCommitResponse> future =
   *       developerConnectClient.fetchGitRepositoryLinkCommitCallable().futureCall(request);
   *   // Do something.
   *   FetchGitRepositoryLinkCommitResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchGitRepositoryLinkCommitRequest, FetchGitRepositoryLinkCommitResponse>
      fetchGitRepositoryLinkCommitCallable() {
    return stub.fetchGitRepositoryLinkCommitCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch a list of Commits from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String ref = "ref112787";
   *   for (SCMCommit element :
   *       developerConnectClient.fetchGitRepositoryLinkCommitList(name, ref).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param ref Optional. The commit SHA, or symbolic revision (e.g., branch name, tag, or Git
   *     reference) from which to start listing commits.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitListPagedResponse fetchGitRepositoryLinkCommitList(
      @Nullable GitRepositoryLinkName name, String ref) {
    FetchGitRepositoryLinkCommitListRequest request =
        FetchGitRepositoryLinkCommitListRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setRef(ref)
            .build();
    return fetchGitRepositoryLinkCommitList(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch a list of Commits from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String ref = "ref112787";
   *   for (SCMCommit element :
   *       developerConnectClient.fetchGitRepositoryLinkCommitList(name, ref).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param ref Optional. The commit SHA, or symbolic revision (e.g., branch name, tag, or Git
   *     reference) from which to start listing commits.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitListPagedResponse fetchGitRepositoryLinkCommitList(
      String name, String ref) {
    FetchGitRepositoryLinkCommitListRequest request =
        FetchGitRepositoryLinkCommitListRequest.newBuilder().setName(name).setRef(ref).build();
    return fetchGitRepositoryLinkCommitList(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch a list of Commits from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkCommitListRequest request =
   *       FetchGitRepositoryLinkCommitListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRef("ref112787")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setView(CommitView.forNumber(0))
   *           .build();
   *   for (SCMCommit element :
   *       developerConnectClient.fetchGitRepositoryLinkCommitList(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkCommitListPagedResponse fetchGitRepositoryLinkCommitList(
      FetchGitRepositoryLinkCommitListRequest request) {
    return fetchGitRepositoryLinkCommitListPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch a list of Commits from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkCommitListRequest request =
   *       FetchGitRepositoryLinkCommitListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRef("ref112787")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setView(CommitView.forNumber(0))
   *           .build();
   *   ApiFuture<SCMCommit> future =
   *       developerConnectClient
   *           .fetchGitRepositoryLinkCommitListPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (SCMCommit element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchGitRepositoryLinkCommitListRequest, FetchGitRepositoryLinkCommitListPagedResponse>
      fetchGitRepositoryLinkCommitListPagedCallable() {
    return stub.fetchGitRepositoryLinkCommitListPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchGitRepositoryLinkCommitList(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetch a list of Commits from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkCommitListRequest request =
   *       FetchGitRepositoryLinkCommitListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRef("ref112787")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setView(CommitView.forNumber(0))
   *           .build();
   *   while (true) {
   *     FetchGitRepositoryLinkCommitListResponse response =
   *         developerConnectClient.fetchGitRepositoryLinkCommitListCallable().call(request);
   *     for (SCMCommit element : response.getCommitsList()) {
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
          FetchGitRepositoryLinkCommitListRequest, FetchGitRepositoryLinkCommitListResponse>
      fetchGitRepositoryLinkCommitListCallable() {
    return stub.fetchGitRepositoryLinkCommitListCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches blame information for a file or line range in a file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String ref = "ref112787";
   *   String path = "path3433509";
   *   FetchGitRepositoryLinkFileBlameResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkFileBlame(name, ref, path);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param ref Required. The SCM commit SHA, or symbolic revision (e.g., branch name, tag) from
   *     which to fetch the blame.
   * @param path Required. The file path within the repository.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkFileBlameResponse fetchGitRepositoryLinkFileBlame(
      @Nullable GitRepositoryLinkName name, String ref, String path) {
    FetchGitRepositoryLinkFileBlameRequest request =
        FetchGitRepositoryLinkFileBlameRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setRef(ref)
            .setPath(path)
            .build();
    return fetchGitRepositoryLinkFileBlame(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches blame information for a file or line range in a file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String ref = "ref112787";
   *   String path = "path3433509";
   *   FetchGitRepositoryLinkFileBlameResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkFileBlame(name, ref, path);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param ref Required. The SCM commit SHA, or symbolic revision (e.g., branch name, tag) from
   *     which to fetch the blame.
   * @param path Required. The file path within the repository.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkFileBlameResponse fetchGitRepositoryLinkFileBlame(
      String name, String ref, String path) {
    FetchGitRepositoryLinkFileBlameRequest request =
        FetchGitRepositoryLinkFileBlameRequest.newBuilder()
            .setName(name)
            .setRef(ref)
            .setPath(path)
            .build();
    return fetchGitRepositoryLinkFileBlame(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches blame information for a file or line range in a file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkFileBlameRequest request =
   *       FetchGitRepositoryLinkFileBlameRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRef("ref112787")
   *           .setPath("path3433509")
   *           .setFirstLine(-161037277)
   *           .setLastLine(2013070333)
   *           .build();
   *   FetchGitRepositoryLinkFileBlameResponse response =
   *       developerConnectClient.fetchGitRepositoryLinkFileBlame(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkFileBlameResponse fetchGitRepositoryLinkFileBlame(
      FetchGitRepositoryLinkFileBlameRequest request) {
    return fetchGitRepositoryLinkFileBlameCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * fetchGitRepositoryLinkFileBlame(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetches blame information for a file or line range in a file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkFileBlameRequest request =
   *       FetchGitRepositoryLinkFileBlameRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setRef("ref112787")
   *           .setPath("path3433509")
   *           .setFirstLine(-161037277)
   *           .setLastLine(2013070333)
   *           .build();
   *   ApiFuture<FetchGitRepositoryLinkFileBlameResponse> future =
   *       developerConnectClient.fetchGitRepositoryLinkFileBlameCallable().futureCall(request);
   *   // Do something.
   *   FetchGitRepositoryLinkFileBlameResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchGitRepositoryLinkFileBlameRequest, FetchGitRepositoryLinkFileBlameResponse>
      fetchGitRepositoryLinkFileBlameCallable() {
    return stub.fetchGitRepositoryLinkFileBlameCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Pull Request details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequest response =
   *       developerConnectClient.fetchGitRepositoryLinkPullRequest(name, pullRequestId);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest fetchGitRepositoryLinkPullRequest(
      @Nullable GitRepositoryLinkName name, String pullRequestId) {
    FetchGitRepositoryLinkPullRequestRequest request =
        FetchGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setPullRequestId(pullRequestId)
            .build();
    return fetchGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Pull Request details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequest response =
   *       developerConnectClient.fetchGitRepositoryLinkPullRequest(name, pullRequestId);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest fetchGitRepositoryLinkPullRequest(String name, String pullRequestId) {
    FetchGitRepositoryLinkPullRequestRequest request =
        FetchGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name)
            .setPullRequestId(pullRequestId)
            .build();
    return fetchGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Pull Request details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkPullRequestRequest request =
   *       FetchGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .build();
   *   PullRequest response = developerConnectClient.fetchGitRepositoryLinkPullRequest(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest fetchGitRepositoryLinkPullRequest(
      FetchGitRepositoryLinkPullRequestRequest request) {
    return fetchGitRepositoryLinkPullRequestCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * fetchGitRepositoryLinkPullRequest(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetch Pull Request details from a Git repository link.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkPullRequestRequest request =
   *       FetchGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .build();
   *   ApiFuture<PullRequest> future =
   *       developerConnectClient.fetchGitRepositoryLinkPullRequestCallable().futureCall(request);
   *   // Do something.
   *   PullRequest response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchGitRepositoryLinkPullRequestRequest, PullRequest>
      fetchGitRepositoryLinkPullRequestCallable() {
    return stub.fetchGitRepositoryLinkPullRequestCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a comment to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequestComment comment = PullRequestComment.newBuilder().build();
   *   PullRequestComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestComment(
   *           name, pullRequestId, comment);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @param comment Required. The comment to add.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestComment addGitRepositoryLinkPullRequestComment(
      @Nullable GitRepositoryLinkName name, String pullRequestId, PullRequestComment comment) {
    AddGitRepositoryLinkPullRequestCommentRequest request =
        AddGitRepositoryLinkPullRequestCommentRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setPullRequestId(pullRequestId)
            .setComment(comment)
            .build();
    return addGitRepositoryLinkPullRequestComment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a comment to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequestComment comment = PullRequestComment.newBuilder().build();
   *   PullRequestComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestComment(
   *           name, pullRequestId, comment);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @param comment Required. The comment to add.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestComment addGitRepositoryLinkPullRequestComment(
      String name, String pullRequestId, PullRequestComment comment) {
    AddGitRepositoryLinkPullRequestCommentRequest request =
        AddGitRepositoryLinkPullRequestCommentRequest.newBuilder()
            .setName(name)
            .setPullRequestId(pullRequestId)
            .setComment(comment)
            .build();
    return addGitRepositoryLinkPullRequestComment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a comment to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AddGitRepositoryLinkPullRequestCommentRequest request =
   *       AddGitRepositoryLinkPullRequestCommentRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setComment(PullRequestComment.newBuilder().build())
   *           .build();
   *   PullRequestComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestComment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestComment addGitRepositoryLinkPullRequestComment(
      AddGitRepositoryLinkPullRequestCommentRequest request) {
    return addGitRepositoryLinkPullRequestCommentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * addGitRepositoryLinkPullRequestComment(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Add a comment to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AddGitRepositoryLinkPullRequestCommentRequest request =
   *       AddGitRepositoryLinkPullRequestCommentRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setComment(PullRequestComment.newBuilder().build())
   *           .build();
   *   ApiFuture<PullRequestComment> future =
   *       developerConnectClient
   *           .addGitRepositoryLinkPullRequestCommentCallable()
   *           .futureCall(request);
   *   // Do something.
   *   PullRequestComment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AddGitRepositoryLinkPullRequestCommentRequest, PullRequestComment>
      addGitRepositoryLinkPullRequestCommentCallable() {
    return stub.addGitRepositoryLinkPullRequestCommentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a review comment (inline on diff) to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequestReviewComment comment = PullRequestReviewComment.newBuilder().build();
   *   PullRequestReviewComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestReviewComment(
   *           name, pullRequestId, comment);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @param comment Required. The review comment to add.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestReviewComment addGitRepositoryLinkPullRequestReviewComment(
      @Nullable GitRepositoryLinkName name,
      String pullRequestId,
      PullRequestReviewComment comment) {
    AddGitRepositoryLinkPullRequestReviewCommentRequest request =
        AddGitRepositoryLinkPullRequestReviewCommentRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setPullRequestId(pullRequestId)
            .setComment(comment)
            .build();
    return addGitRepositoryLinkPullRequestReviewComment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a review comment (inline on diff) to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequestReviewComment comment = PullRequestReviewComment.newBuilder().build();
   *   PullRequestReviewComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestReviewComment(
   *           name, pullRequestId, comment);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the GitRepositoryLink in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The ID of the Pull Request.
   * @param comment Required. The review comment to add.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestReviewComment addGitRepositoryLinkPullRequestReviewComment(
      String name, String pullRequestId, PullRequestReviewComment comment) {
    AddGitRepositoryLinkPullRequestReviewCommentRequest request =
        AddGitRepositoryLinkPullRequestReviewCommentRequest.newBuilder()
            .setName(name)
            .setPullRequestId(pullRequestId)
            .setComment(comment)
            .build();
    return addGitRepositoryLinkPullRequestReviewComment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Add a review comment (inline on diff) to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AddGitRepositoryLinkPullRequestReviewCommentRequest request =
   *       AddGitRepositoryLinkPullRequestReviewCommentRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setComment(PullRequestReviewComment.newBuilder().build())
   *           .setCommitId("commitId-602292046")
   *           .build();
   *   PullRequestReviewComment response =
   *       developerConnectClient.addGitRepositoryLinkPullRequestReviewComment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequestReviewComment addGitRepositoryLinkPullRequestReviewComment(
      AddGitRepositoryLinkPullRequestReviewCommentRequest request) {
    return addGitRepositoryLinkPullRequestReviewCommentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * addGitRepositoryLinkPullRequestReviewComment(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Add a review comment (inline on diff) to a Pull Request.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AddGitRepositoryLinkPullRequestReviewCommentRequest request =
   *       AddGitRepositoryLinkPullRequestReviewCommentRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setComment(PullRequestReviewComment.newBuilder().build())
   *           .setCommitId("commitId-602292046")
   *           .build();
   *   ApiFuture<PullRequestReviewComment> future =
   *       developerConnectClient
   *           .addGitRepositoryLinkPullRequestReviewCommentCallable()
   *           .futureCall(request);
   *   // Do something.
   *   PullRequestReviewComment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AddGitRepositoryLinkPullRequestReviewCommentRequest, PullRequestReviewComment>
      addGitRepositoryLinkPullRequestReviewCommentCallable() {
    return stub.addGitRepositoryLinkPullRequestReviewCommentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Modifies a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequest response =
   *       developerConnectClient.modifyGitRepositoryLinkPullRequest(name, pullRequestId);
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The SCM-specific Pull Request identifier (e.g., "45").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest modifyGitRepositoryLinkPullRequest(
      @Nullable GitRepositoryLinkName name, String pullRequestId) {
    ModifyGitRepositoryLinkPullRequestRequest request =
        ModifyGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setPullRequestId(pullRequestId)
            .build();
    return modifyGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Modifies a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   String pullRequestId = "pullRequestId1573471045";
   *   PullRequest response =
   *       developerConnectClient.modifyGitRepositoryLinkPullRequest(name, pullRequestId);
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @param pullRequestId Required. The SCM-specific Pull Request identifier (e.g., "45").
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest modifyGitRepositoryLinkPullRequest(String name, String pullRequestId) {
    ModifyGitRepositoryLinkPullRequestRequest request =
        ModifyGitRepositoryLinkPullRequestRequest.newBuilder()
            .setName(name)
            .setPullRequestId(pullRequestId)
            .build();
    return modifyGitRepositoryLinkPullRequest(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Modifies a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ModifyGitRepositoryLinkPullRequestRequest request =
   *       ModifyGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setTitle("title110371416")
   *           .setBody("body3029410")
   *           .setBaseRef("baseRef-332628990")
   *           .build();
   *   PullRequest response = developerConnectClient.modifyGitRepositoryLinkPullRequest(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PullRequest modifyGitRepositoryLinkPullRequest(
      ModifyGitRepositoryLinkPullRequestRequest request) {
    return modifyGitRepositoryLinkPullRequestCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * modifyGitRepositoryLinkPullRequest(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Modifies a Pull Request in the remote SCM repository associated with a GitRepositoryLink.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ModifyGitRepositoryLinkPullRequestRequest request =
   *       ModifyGitRepositoryLinkPullRequestRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setPullRequestId("pullRequestId1573471045")
   *           .setTitle("title110371416")
   *           .setBody("body3029410")
   *           .setBaseRef("baseRef-332628990")
   *           .build();
   *   ApiFuture<PullRequest> future =
   *       developerConnectClient.modifyGitRepositoryLinkPullRequestCallable().futureCall(request);
   *   // Do something.
   *   PullRequest response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<ModifyGitRepositoryLinkPullRequestRequest, PullRequest>
      modifyGitRepositoryLinkPullRequestCallable() {
    return stub.modifyGitRepositoryLinkPullRequestCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches a list of Pull Requests from the remote repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GitRepositoryLinkName name =
   *       GitRepositoryLinkName.of(
   *           "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]");
   *   for (PullRequest element :
   *       developerConnectClient.fetchGitRepositoryLinkPullRequestList(name).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkPullRequestListPagedResponse
      fetchGitRepositoryLinkPullRequestList(@Nullable GitRepositoryLinkName name) {
    FetchGitRepositoryLinkPullRequestListRequest request =
        FetchGitRepositoryLinkPullRequestListRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return fetchGitRepositoryLinkPullRequestList(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches a list of Pull Requests from the remote repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       GitRepositoryLinkName.of(
   *               "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *           .toString();
   *   for (PullRequest element :
   *       developerConnectClient.fetchGitRepositoryLinkPullRequestList(name).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The GitRepositoryLink resource name in the format
   *     `projects/&#42;/locations/&#42;/connections/&#42;/gitRepositoryLinks/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkPullRequestListPagedResponse
      fetchGitRepositoryLinkPullRequestList(String name) {
    FetchGitRepositoryLinkPullRequestListRequest request =
        FetchGitRepositoryLinkPullRequestListRequest.newBuilder().setName(name).build();
    return fetchGitRepositoryLinkPullRequestList(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches a list of Pull Requests from the remote repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkPullRequestListRequest request =
   *       FetchGitRepositoryLinkPullRequestListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (PullRequest element :
   *       developerConnectClient.fetchGitRepositoryLinkPullRequestList(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchGitRepositoryLinkPullRequestListPagedResponse
      fetchGitRepositoryLinkPullRequestList(FetchGitRepositoryLinkPullRequestListRequest request) {
    return fetchGitRepositoryLinkPullRequestListPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches a list of Pull Requests from the remote repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkPullRequestListRequest request =
   *       FetchGitRepositoryLinkPullRequestListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<PullRequest> future =
   *       developerConnectClient
   *           .fetchGitRepositoryLinkPullRequestListPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (PullRequest element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchGitRepositoryLinkPullRequestListRequest,
          FetchGitRepositoryLinkPullRequestListPagedResponse>
      fetchGitRepositoryLinkPullRequestListPagedCallable() {
    return stub.fetchGitRepositoryLinkPullRequestListPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchGitRepositoryLinkPullRequestList(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetches a list of Pull Requests from the remote repository.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchGitRepositoryLinkPullRequestListRequest request =
   *       FetchGitRepositoryLinkPullRequestListRequest.newBuilder()
   *           .setName(
   *               GitRepositoryLinkName.of(
   *                       "[PROJECT]", "[LOCATION]", "[CONNECTION]", "[GIT_REPOSITORY_LINK]")
   *                   .toString())
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     FetchGitRepositoryLinkPullRequestListResponse response =
   *         developerConnectClient.fetchGitRepositoryLinkPullRequestListCallable().call(request);
   *     for (PullRequest element : response.getPullRequestsList()) {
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
          FetchGitRepositoryLinkPullRequestListRequest,
          FetchGitRepositoryLinkPullRequestListResponse>
      fetchGitRepositoryLinkPullRequestListCallable() {
    return stub.fetchGitRepositoryLinkPullRequestListCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AccountConnectors in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AccountConnector element :
   *       developerConnectClient.listAccountConnectors(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListAccountConnectorsRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAccountConnectorsPagedResponse listAccountConnectors(
      @Nullable LocationName parent) {
    ListAccountConnectorsRequest request =
        ListAccountConnectorsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAccountConnectors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AccountConnectors in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AccountConnector element :
   *       developerConnectClient.listAccountConnectors(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListAccountConnectorsRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAccountConnectorsPagedResponse listAccountConnectors(String parent) {
    ListAccountConnectorsRequest request =
        ListAccountConnectorsRequest.newBuilder().setParent(parent).build();
    return listAccountConnectors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AccountConnectors in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListAccountConnectorsRequest request =
   *       ListAccountConnectorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (AccountConnector element :
   *       developerConnectClient.listAccountConnectors(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAccountConnectorsPagedResponse listAccountConnectors(
      ListAccountConnectorsRequest request) {
    return listAccountConnectorsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AccountConnectors in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListAccountConnectorsRequest request =
   *       ListAccountConnectorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<AccountConnector> future =
   *       developerConnectClient.listAccountConnectorsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AccountConnector element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAccountConnectorsRequest, ListAccountConnectorsPagedResponse>
      listAccountConnectorsPagedCallable() {
    return stub.listAccountConnectorsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAccountConnectors(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Lists AccountConnectors in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListAccountConnectorsRequest request =
   *       ListAccountConnectorsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListAccountConnectorsResponse response =
   *         developerConnectClient.listAccountConnectorsCallable().call(request);
   *     for (AccountConnector element : response.getAccountConnectorsList()) {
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
  public final UnaryCallable<ListAccountConnectorsRequest, ListAccountConnectorsResponse>
      listAccountConnectorsCallable() {
    return stub.listAccountConnectorsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   AccountConnector response = developerConnectClient.getAccountConnector(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccountConnector getAccountConnector(@Nullable AccountConnectorName name) {
    GetAccountConnectorRequest request =
        GetAccountConnectorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getAccountConnector(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   AccountConnector response = developerConnectClient.getAccountConnector(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccountConnector getAccountConnector(String name) {
    GetAccountConnectorRequest request =
        GetAccountConnectorRequest.newBuilder().setName(name).build();
    return getAccountConnector(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetAccountConnectorRequest request =
   *       GetAccountConnectorRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   AccountConnector response = developerConnectClient.getAccountConnector(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccountConnector getAccountConnector(GetAccountConnectorRequest request) {
    return getAccountConnectorCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAccountConnector(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Gets details of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetAccountConnectorRequest request =
   *       GetAccountConnectorRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AccountConnector> future =
   *       developerConnectClient.getAccountConnectorCallable().futureCall(request);
   *   // Do something.
   *   AccountConnector response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAccountConnectorRequest, AccountConnector>
      getAccountConnectorCallable() {
    return stub.getAccountConnectorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AccountConnector in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   AccountConnector accountConnector = AccountConnector.newBuilder().build();
   *   String accountConnectorId = "accountConnectorId-605811237";
   *   AccountConnector response =
   *       developerConnectClient
   *           .createAccountConnectorAsync(parent, accountConnector, accountConnectorId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. Location resource name as the account_connector’s parent.
   * @param accountConnector Required. The AccountConnector to create.
   * @param accountConnectorId Required. The ID to use for the AccountConnector, which will become
   *     the final component of the AccountConnector's resource name. Its format should adhere to
   *     https://google.aip.dev/122#resource-id-segments Names must be unique per-project
   *     per-location.
   */
  public final OperationFuture<AccountConnector, OperationMetadata> createAccountConnectorAsync(
      @Nullable LocationName parent, AccountConnector accountConnector, String accountConnectorId) {
    CreateAccountConnectorRequest request =
        CreateAccountConnectorRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAccountConnector(accountConnector)
            .setAccountConnectorId(accountConnectorId)
            .build();
    return createAccountConnectorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AccountConnector in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   AccountConnector accountConnector = AccountConnector.newBuilder().build();
   *   String accountConnectorId = "accountConnectorId-605811237";
   *   AccountConnector response =
   *       developerConnectClient
   *           .createAccountConnectorAsync(parent, accountConnector, accountConnectorId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. Location resource name as the account_connector’s parent.
   * @param accountConnector Required. The AccountConnector to create.
   * @param accountConnectorId Required. The ID to use for the AccountConnector, which will become
   *     the final component of the AccountConnector's resource name. Its format should adhere to
   *     https://google.aip.dev/122#resource-id-segments Names must be unique per-project
   *     per-location.
   */
  public final OperationFuture<AccountConnector, OperationMetadata> createAccountConnectorAsync(
      String parent, AccountConnector accountConnector, String accountConnectorId) {
    CreateAccountConnectorRequest request =
        CreateAccountConnectorRequest.newBuilder()
            .setParent(parent)
            .setAccountConnector(accountConnector)
            .setAccountConnectorId(accountConnectorId)
            .build();
    return createAccountConnectorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AccountConnector in a given project and location.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateAccountConnectorRequest request =
   *       CreateAccountConnectorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAccountConnectorId("accountConnectorId-605811237")
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   AccountConnector response = developerConnectClient.createAccountConnectorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AccountConnector, OperationMetadata> createAccountConnectorAsync(
      CreateAccountConnectorRequest request) {
    return createAccountConnectorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createAccountConnectorAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new AccountConnector in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateAccountConnectorRequest request =
   *       CreateAccountConnectorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAccountConnectorId("accountConnectorId-605811237")
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<AccountConnector, OperationMetadata> future =
   *       developerConnectClient.createAccountConnectorOperationCallable().futureCall(request);
   *   // Do something.
   *   AccountConnector response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateAccountConnectorRequest, AccountConnector, OperationMetadata>
      createAccountConnectorOperationCallable() {
    return stub.createAccountConnectorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createAccountConnectorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Creates a new AccountConnector in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   CreateAccountConnectorRequest request =
   *       CreateAccountConnectorRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAccountConnectorId("accountConnectorId-605811237")
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.createAccountConnectorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAccountConnectorRequest, Operation>
      createAccountConnectorCallable() {
    return stub.createAccountConnectorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single AccountConnector.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnector accountConnector = AccountConnector.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AccountConnector response =
   *       developerConnectClient.updateAccountConnectorAsync(accountConnector, updateMask).get();
   * }
   * }</pre>
   *
   * @param accountConnector Required. The AccountConnector to update.
   * @param updateMask Optional. The list of fields to be updated.
   */
  public final OperationFuture<AccountConnector, OperationMetadata> updateAccountConnectorAsync(
      AccountConnector accountConnector, FieldMask updateMask) {
    UpdateAccountConnectorRequest request =
        UpdateAccountConnectorRequest.newBuilder()
            .setAccountConnector(accountConnector)
            .setUpdateMask(updateMask)
            .build();
    return updateAccountConnectorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single AccountConnector.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateAccountConnectorRequest request =
   *       UpdateAccountConnectorRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   AccountConnector response = developerConnectClient.updateAccountConnectorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AccountConnector, OperationMetadata> updateAccountConnectorAsync(
      UpdateAccountConnectorRequest request) {
    return updateAccountConnectorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateAccountConnectorAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the parameters of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateAccountConnectorRequest request =
   *       UpdateAccountConnectorRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<AccountConnector, OperationMetadata> future =
   *       developerConnectClient.updateAccountConnectorOperationCallable().futureCall(request);
   *   // Do something.
   *   AccountConnector response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateAccountConnectorRequest, AccountConnector, OperationMetadata>
      updateAccountConnectorOperationCallable() {
    return stub.updateAccountConnectorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateAccountConnectorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Updates the parameters of a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UpdateAccountConnectorRequest request =
   *       UpdateAccountConnectorRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setAccountConnector(AccountConnector.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.updateAccountConnectorCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAccountConnectorRequest, Operation>
      updateAccountConnectorCallable() {
    return stub.updateAccountConnectorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AccountConnector.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   developerConnectClient.deleteAccountConnectorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAccountConnectorAsync(
      @Nullable AccountConnectorName name) {
    DeleteAccountConnectorRequest request =
        DeleteAccountConnectorRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteAccountConnectorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AccountConnector.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   developerConnectClient.deleteAccountConnectorAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAccountConnectorAsync(String name) {
    DeleteAccountConnectorRequest request =
        DeleteAccountConnectorRequest.newBuilder().setName(name).build();
    return deleteAccountConnectorAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AccountConnector.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteAccountConnectorRequest request =
   *       DeleteAccountConnectorRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .setForce(true)
   *           .build();
   *   developerConnectClient.deleteAccountConnectorAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAccountConnectorAsync(
      DeleteAccountConnectorRequest request) {
    return deleteAccountConnectorOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteAccountConnectorAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteAccountConnectorRequest request =
   *       DeleteAccountConnectorRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .setForce(true)
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       developerConnectClient.deleteAccountConnectorOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteAccountConnectorRequest, Empty, OperationMetadata>
      deleteAccountConnectorOperationCallable() {
    return stub.deleteAccountConnectorOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteAccountConnectorAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Deletes a single AccountConnector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteAccountConnectorRequest request =
   *       DeleteAccountConnectorRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .setForce(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       developerConnectClient.deleteAccountConnectorCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteAccountConnectorRequest, Operation>
      deleteAccountConnectorCallable() {
    return stub.deleteAccountConnectorCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches OAuth access token based on end user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   FetchAccessTokenResponse response = developerConnectClient.fetchAccessToken(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAccessTokenResponse fetchAccessToken(
      @Nullable AccountConnectorName accountConnector) {
    FetchAccessTokenRequest request =
        FetchAccessTokenRequest.newBuilder()
            .setAccountConnector(accountConnector == null ? null : accountConnector.toString())
            .build();
    return fetchAccessToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches OAuth access token based on end user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   FetchAccessTokenResponse response = developerConnectClient.fetchAccessToken(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAccessTokenResponse fetchAccessToken(String accountConnector) {
    FetchAccessTokenRequest request =
        FetchAccessTokenRequest.newBuilder().setAccountConnector(accountConnector).build();
    return fetchAccessToken(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetches OAuth access token based on end user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchAccessTokenRequest request =
   *       FetchAccessTokenRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   FetchAccessTokenResponse response = developerConnectClient.fetchAccessToken(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchAccessTokenResponse fetchAccessToken(FetchAccessTokenRequest request) {
    return fetchAccessTokenCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code fetchAccessToken(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Fetches OAuth access token based on end user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchAccessTokenRequest request =
   *       FetchAccessTokenRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<FetchAccessTokenResponse> future =
   *       developerConnectClient.fetchAccessTokenCallable().futureCall(request);
   *   // Do something.
   *   FetchAccessTokenResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchAccessTokenRequest, FetchAccessTokenResponse>
      fetchAccessTokenCallable() {
    return stub.fetchAccessTokenCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Users in a given project, location, and account_connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName parent =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   for (User element : developerConnectClient.listUsers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListUsersRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListUsersPagedResponse listUsers(@Nullable AccountConnectorName parent) {
    ListUsersRequest request =
        ListUsersRequest.newBuilder().setParent(parent == null ? null : parent.toString()).build();
    return listUsers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Users in a given project, location, and account_connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String parent =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   for (User element : developerConnectClient.listUsers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent value for ListUsersRequest
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListUsersPagedResponse listUsers(String parent) {
    ListUsersRequest request = ListUsersRequest.newBuilder().setParent(parent).build();
    return listUsers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Users in a given project, location, and account_connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListUsersRequest request =
   *       ListUsersRequest.newBuilder()
   *           .setParent(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (User element : developerConnectClient.listUsers(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListUsersPagedResponse listUsers(ListUsersRequest request) {
    return listUsersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Users in a given project, location, and account_connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListUsersRequest request =
   *       ListUsersRequest.newBuilder()
   *           .setParent(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<User> future = developerConnectClient.listUsersPagedCallable().futureCall(request);
   *   // Do something.
   *   for (User element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListUsersRequest, ListUsersPagedResponse> listUsersPagedCallable() {
    return stub.listUsersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listUsers(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link DeveloperConnectSettings}.
   *
   * <p>Lists Users in a given project, location, and account_connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListUsersRequest request =
   *       ListUsersRequest.newBuilder()
   *           .setParent(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListUsersResponse response = developerConnectClient.listUsersCallable().call(request);
   *     for (User element : response.getUsersList()) {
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
  public final UnaryCallable<ListUsersRequest, ListUsersResponse> listUsersCallable() {
    return stub.listUsersCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single User.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   UserName name = UserName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]", "[USER]");
   *   developerConnectClient.deleteUserAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteUserAsync(@Nullable UserName name) {
    DeleteUserRequest request =
        DeleteUserRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteUserAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single User.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       UserName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]", "[USER]").toString();
   *   developerConnectClient.deleteUserAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteUserAsync(String name) {
    DeleteUserRequest request = DeleteUserRequest.newBuilder().setName(name).build();
    return deleteUserAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single User.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteUserRequest request =
   *       DeleteUserRequest.newBuilder()
   *           .setName(
   *               UserName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]", "[USER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   developerConnectClient.deleteUserAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteUserAsync(
      DeleteUserRequest request) {
    return deleteUserOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteUserAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single User.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteUserRequest request =
   *       DeleteUserRequest.newBuilder()
   *           .setName(
   *               UserName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]", "[USER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       developerConnectClient.deleteUserOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteUserRequest, Empty, OperationMetadata>
      deleteUserOperationCallable() {
    return stub.deleteUserOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteUserAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Deletes a single User.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteUserRequest request =
   *       DeleteUserRequest.newBuilder()
   *           .setName(
   *               UserName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]", "[USER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setEtag("etag3123477")
   *           .build();
   *   ApiFuture<Operation> future = developerConnectClient.deleteUserCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteUserRequest, Operation> deleteUserCallable() {
    return stub.deleteUserCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   User response = developerConnectClient.fetchSelf(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the AccountConnector resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final User fetchSelf(@Nullable AccountConnectorName name) {
    FetchSelfRequest request =
        FetchSelfRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return fetchSelf(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   User response = developerConnectClient.fetchSelf(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the AccountConnector resource
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final User fetchSelf(String name) {
    FetchSelfRequest request = FetchSelfRequest.newBuilder().setName(name).build();
    return fetchSelf(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchSelfRequest request =
   *       FetchSelfRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   User response = developerConnectClient.fetchSelf(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final User fetchSelf(FetchSelfRequest request) {
    return fetchSelfCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code fetchSelf(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link DeveloperConnectSettings}.
   *
   * <p>Fetch the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FetchSelfRequest request =
   *       FetchSelfRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<User> future = developerConnectClient.fetchSelfCallable().futureCall(request);
   *   // Do something.
   *   User response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchSelfRequest, User> fetchSelfCallable() {
    return stub.fetchSelfCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete the User based on the user credentials.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   developerConnectClient.deleteSelfAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the AccountConnector resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteSelfAsync(
      @Nullable AccountConnectorName name) {
    DeleteSelfRequest request =
        DeleteSelfRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteSelfAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete the User based on the user credentials.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String name =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   developerConnectClient.deleteSelfAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the AccountConnector resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteSelfAsync(String name) {
    DeleteSelfRequest request = DeleteSelfRequest.newBuilder().setName(name).build();
    return deleteSelfAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete the User based on the user credentials.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteSelfRequest request =
   *       DeleteSelfRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   developerConnectClient.deleteSelfAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteSelfAsync(
      DeleteSelfRequest request) {
    return deleteSelfOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteSelfAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}, and keep this client open until the operation completes.
   *
   * <p>Delete the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteSelfRequest request =
   *       DeleteSelfRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       developerConnectClient.deleteSelfOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteSelfRequest, Empty, OperationMetadata>
      deleteSelfOperationCallable() {
    return stub.deleteSelfOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteSelfAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * DeveloperConnectSettings}.
   *
   * <p>Delete the User based on the user credentials.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   DeleteSelfRequest request =
   *       DeleteSelfRequest.newBuilder()
   *           .setName(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Operation> future = developerConnectClient.deleteSelfCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSelfRequest, Operation> deleteSelfCallable() {
    return stub.deleteSelfCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Starts OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   StartOAuthResponse response = developerConnectClient.startOAuth(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StartOAuthResponse startOAuth(@Nullable AccountConnectorName accountConnector) {
    StartOAuthRequest request =
        StartOAuthRequest.newBuilder()
            .setAccountConnector(accountConnector == null ? null : accountConnector.toString())
            .build();
    return startOAuth(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Starts OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   StartOAuthResponse response = developerConnectClient.startOAuth(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StartOAuthResponse startOAuth(String accountConnector) {
    StartOAuthRequest request =
        StartOAuthRequest.newBuilder().setAccountConnector(accountConnector).build();
    return startOAuth(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Starts OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   StartOAuthRequest request =
   *       StartOAuthRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   StartOAuthResponse response = developerConnectClient.startOAuth(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final StartOAuthResponse startOAuth(StartOAuthRequest request) {
    return startOAuthCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code startOAuth(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link DeveloperConnectSettings}.
   *
   * <p>Starts OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   StartOAuthRequest request =
   *       StartOAuthRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<StartOAuthResponse> future =
   *       developerConnectClient.startOAuthCallable().futureCall(request);
   *   // Do something.
   *   StartOAuthResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<StartOAuthRequest, StartOAuthResponse> startOAuthCallable() {
    return stub.startOAuthCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Finishes OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   AccountConnectorName accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]");
   *   FinishOAuthResponse response = developerConnectClient.finishOAuth(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FinishOAuthResponse finishOAuth(@Nullable AccountConnectorName accountConnector) {
    FinishOAuthRequest request =
        FinishOAuthRequest.newBuilder()
            .setAccountConnector(accountConnector == null ? null : accountConnector.toString())
            .build();
    return finishOAuth(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Finishes OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   String accountConnector =
   *       AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]").toString();
   *   FinishOAuthResponse response = developerConnectClient.finishOAuth(accountConnector);
   * }
   * }</pre>
   *
   * @param accountConnector Required. The resource name of the AccountConnector in the format
   *     `projects/&#42;/locations/&#42;/accountConnectors/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FinishOAuthResponse finishOAuth(String accountConnector) {
    FinishOAuthRequest request =
        FinishOAuthRequest.newBuilder().setAccountConnector(accountConnector).build();
    return finishOAuth(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Finishes OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FinishOAuthRequest request =
   *       FinishOAuthRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   FinishOAuthResponse response = developerConnectClient.finishOAuth(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FinishOAuthResponse finishOAuth(FinishOAuthRequest request) {
    return finishOAuthCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code finishOAuth(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link DeveloperConnectSettings}.
   *
   * <p>Finishes OAuth flow for an account connector.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   FinishOAuthRequest request =
   *       FinishOAuthRequest.newBuilder()
   *           .setAccountConnector(
   *               AccountConnectorName.of("[PROJECT]", "[LOCATION]", "[ACCOUNT_CONNECTOR]")
   *                   .toString())
   *           .build();
   *   ApiFuture<FinishOAuthResponse> future =
   *       developerConnectClient.finishOAuthCallable().futureCall(request);
   *   // Do something.
   *   FinishOAuthResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<FinishOAuthRequest, FinishOAuthResponse> finishOAuthCallable() {
    return stub.finishOAuthCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists information about the supported locations for this service.This method can be called in
   * two ways:
   *
   * <p>&#42; &#42;&#42;List all public locations:&#42;&#42; Use the path `GET /v1/locations`.&#42;
   * &#42;&#42;List project-visible locations:&#42;&#42; Use the path`GET
   * /v1/projects/{project_id}/locations`. This may include publiclocations as well as private or
   * other locations specifically visibleto the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Location element : developerConnectClient.listLocations(request).iterateAll()) {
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
   * Lists information about the supported locations for this service.This method can be called in
   * two ways:
   *
   * <p>&#42; &#42;&#42;List all public locations:&#42;&#42; Use the path `GET /v1/locations`.&#42;
   * &#42;&#42;List project-visible locations:&#42;&#42; Use the path`GET
   * /v1/projects/{project_id}/locations`. This may include publiclocations as well as private or
   * other locations specifically visibleto the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Location> future =
   *       developerConnectClient.listLocationsPagedCallable().futureCall(request);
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
   * {@link DeveloperConnectSettings}.
   *
   * <p>Lists information about the supported locations for this service.This method can be called
   * in two ways:
   *
   * <p>&#42; &#42;&#42;List all public locations:&#42;&#42; Use the path `GET /v1/locations`.&#42;
   * &#42;&#42;List project-visible locations:&#42;&#42; Use the path`GET
   * /v1/projects/{project_id}/locations`. This may include publiclocations as well as private or
   * other locations specifically visibleto the project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLocationsResponse response =
   *         developerConnectClient.listLocationsCallable().call(request);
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   Location response = developerConnectClient.getLocation(request);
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
   * or timeouts</a> through {@link DeveloperConnectSettings}.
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
   * try (DeveloperConnectClient developerConnectClient = DeveloperConnectClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Location> future = developerConnectClient.getLocationCallable().futureCall(request);
   *   // Do something.
   *   Location response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetLocationRequest, Location> getLocationCallable() {
    return stub.getLocationCallable();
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

  public static class ListConnectionsPagedResponse
      extends AbstractPagedListResponse<
          ListConnectionsRequest,
          ListConnectionsResponse,
          Connection,
          ListConnectionsPage,
          ListConnectionsFixedSizeCollection> {

    public static ApiFuture<ListConnectionsPagedResponse> createAsync(
        PageContext<ListConnectionsRequest, ListConnectionsResponse, Connection> context,
        ApiFuture<ListConnectionsResponse> futureResponse) {
      ApiFuture<ListConnectionsPage> futurePage =
          ListConnectionsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListConnectionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListConnectionsPagedResponse(ListConnectionsPage page) {
      super(page, ListConnectionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListConnectionsPage
      extends AbstractPage<
          ListConnectionsRequest, ListConnectionsResponse, Connection, ListConnectionsPage> {

    private ListConnectionsPage(
        @Nullable PageContext<ListConnectionsRequest, ListConnectionsResponse, Connection> context,
        @Nullable ListConnectionsResponse response) {
      super(context, response);
    }

    private static ListConnectionsPage createEmptyPage() {
      return new ListConnectionsPage(null, null);
    }

    @Override
    protected ListConnectionsPage createPage(
        @Nullable PageContext<ListConnectionsRequest, ListConnectionsResponse, Connection> context,
        @Nullable ListConnectionsResponse response) {
      return new ListConnectionsPage(context, response);
    }

    @Override
    public ApiFuture<ListConnectionsPage> createPageAsync(
        @Nullable PageContext<ListConnectionsRequest, ListConnectionsResponse, Connection> context,
        ApiFuture<ListConnectionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListConnectionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListConnectionsRequest,
          ListConnectionsResponse,
          Connection,
          ListConnectionsPage,
          ListConnectionsFixedSizeCollection> {

    private ListConnectionsFixedSizeCollection(
        @Nullable List<ListConnectionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListConnectionsFixedSizeCollection createEmptyCollection() {
      return new ListConnectionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListConnectionsFixedSizeCollection createCollection(
        @Nullable List<ListConnectionsPage> pages, int collectionSize) {
      return new ListConnectionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListGitRepositoryLinksPagedResponse
      extends AbstractPagedListResponse<
          ListGitRepositoryLinksRequest,
          ListGitRepositoryLinksResponse,
          GitRepositoryLink,
          ListGitRepositoryLinksPage,
          ListGitRepositoryLinksFixedSizeCollection> {

    public static ApiFuture<ListGitRepositoryLinksPagedResponse> createAsync(
        PageContext<
                ListGitRepositoryLinksRequest, ListGitRepositoryLinksResponse, GitRepositoryLink>
            context,
        ApiFuture<ListGitRepositoryLinksResponse> futureResponse) {
      ApiFuture<ListGitRepositoryLinksPage> futurePage =
          ListGitRepositoryLinksPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListGitRepositoryLinksPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListGitRepositoryLinksPagedResponse(ListGitRepositoryLinksPage page) {
      super(page, ListGitRepositoryLinksFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListGitRepositoryLinksPage
      extends AbstractPage<
          ListGitRepositoryLinksRequest,
          ListGitRepositoryLinksResponse,
          GitRepositoryLink,
          ListGitRepositoryLinksPage> {

    private ListGitRepositoryLinksPage(
        @Nullable
            PageContext<
                ListGitRepositoryLinksRequest, ListGitRepositoryLinksResponse, GitRepositoryLink>
            context,
        @Nullable ListGitRepositoryLinksResponse response) {
      super(context, response);
    }

    private static ListGitRepositoryLinksPage createEmptyPage() {
      return new ListGitRepositoryLinksPage(null, null);
    }

    @Override
    protected ListGitRepositoryLinksPage createPage(
        @Nullable
            PageContext<
                ListGitRepositoryLinksRequest, ListGitRepositoryLinksResponse, GitRepositoryLink>
            context,
        @Nullable ListGitRepositoryLinksResponse response) {
      return new ListGitRepositoryLinksPage(context, response);
    }

    @Override
    public ApiFuture<ListGitRepositoryLinksPage> createPageAsync(
        @Nullable
            PageContext<
                ListGitRepositoryLinksRequest, ListGitRepositoryLinksResponse, GitRepositoryLink>
            context,
        ApiFuture<ListGitRepositoryLinksResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListGitRepositoryLinksFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListGitRepositoryLinksRequest,
          ListGitRepositoryLinksResponse,
          GitRepositoryLink,
          ListGitRepositoryLinksPage,
          ListGitRepositoryLinksFixedSizeCollection> {

    private ListGitRepositoryLinksFixedSizeCollection(
        @Nullable List<ListGitRepositoryLinksPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListGitRepositoryLinksFixedSizeCollection createEmptyCollection() {
      return new ListGitRepositoryLinksFixedSizeCollection(null, 0);
    }

    @Override
    protected ListGitRepositoryLinksFixedSizeCollection createCollection(
        @Nullable List<ListGitRepositoryLinksPage> pages, int collectionSize) {
      return new ListGitRepositoryLinksFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchLinkableGitRepositoriesPagedResponse
      extends AbstractPagedListResponse<
          FetchLinkableGitRepositoriesRequest,
          FetchLinkableGitRepositoriesResponse,
          LinkableGitRepository,
          FetchLinkableGitRepositoriesPage,
          FetchLinkableGitRepositoriesFixedSizeCollection> {

    public static ApiFuture<FetchLinkableGitRepositoriesPagedResponse> createAsync(
        PageContext<
                FetchLinkableGitRepositoriesRequest,
                FetchLinkableGitRepositoriesResponse,
                LinkableGitRepository>
            context,
        ApiFuture<FetchLinkableGitRepositoriesResponse> futureResponse) {
      ApiFuture<FetchLinkableGitRepositoriesPage> futurePage =
          FetchLinkableGitRepositoriesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchLinkableGitRepositoriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchLinkableGitRepositoriesPagedResponse(FetchLinkableGitRepositoriesPage page) {
      super(page, FetchLinkableGitRepositoriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchLinkableGitRepositoriesPage
      extends AbstractPage<
          FetchLinkableGitRepositoriesRequest,
          FetchLinkableGitRepositoriesResponse,
          LinkableGitRepository,
          FetchLinkableGitRepositoriesPage> {

    private FetchLinkableGitRepositoriesPage(
        @Nullable
            PageContext<
                FetchLinkableGitRepositoriesRequest,
                FetchLinkableGitRepositoriesResponse,
                LinkableGitRepository>
            context,
        @Nullable FetchLinkableGitRepositoriesResponse response) {
      super(context, response);
    }

    private static FetchLinkableGitRepositoriesPage createEmptyPage() {
      return new FetchLinkableGitRepositoriesPage(null, null);
    }

    @Override
    protected FetchLinkableGitRepositoriesPage createPage(
        @Nullable
            PageContext<
                FetchLinkableGitRepositoriesRequest,
                FetchLinkableGitRepositoriesResponse,
                LinkableGitRepository>
            context,
        @Nullable FetchLinkableGitRepositoriesResponse response) {
      return new FetchLinkableGitRepositoriesPage(context, response);
    }

    @Override
    public ApiFuture<FetchLinkableGitRepositoriesPage> createPageAsync(
        @Nullable
            PageContext<
                FetchLinkableGitRepositoriesRequest,
                FetchLinkableGitRepositoriesResponse,
                LinkableGitRepository>
            context,
        ApiFuture<FetchLinkableGitRepositoriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchLinkableGitRepositoriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchLinkableGitRepositoriesRequest,
          FetchLinkableGitRepositoriesResponse,
          LinkableGitRepository,
          FetchLinkableGitRepositoriesPage,
          FetchLinkableGitRepositoriesFixedSizeCollection> {

    private FetchLinkableGitRepositoriesFixedSizeCollection(
        @Nullable List<FetchLinkableGitRepositoriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchLinkableGitRepositoriesFixedSizeCollection createEmptyCollection() {
      return new FetchLinkableGitRepositoriesFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchLinkableGitRepositoriesFixedSizeCollection createCollection(
        @Nullable List<FetchLinkableGitRepositoriesPage> pages, int collectionSize) {
      return new FetchLinkableGitRepositoriesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchGitRefsPagedResponse
      extends AbstractPagedListResponse<
          FetchGitRefsRequest,
          FetchGitRefsResponse,
          String,
          FetchGitRefsPage,
          FetchGitRefsFixedSizeCollection> {

    public static ApiFuture<FetchGitRefsPagedResponse> createAsync(
        PageContext<FetchGitRefsRequest, FetchGitRefsResponse, String> context,
        ApiFuture<FetchGitRefsResponse> futureResponse) {
      ApiFuture<FetchGitRefsPage> futurePage =
          FetchGitRefsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchGitRefsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchGitRefsPagedResponse(FetchGitRefsPage page) {
      super(page, FetchGitRefsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchGitRefsPage
      extends AbstractPage<FetchGitRefsRequest, FetchGitRefsResponse, String, FetchGitRefsPage> {

    private FetchGitRefsPage(
        @Nullable PageContext<FetchGitRefsRequest, FetchGitRefsResponse, String> context,
        @Nullable FetchGitRefsResponse response) {
      super(context, response);
    }

    private static FetchGitRefsPage createEmptyPage() {
      return new FetchGitRefsPage(null, null);
    }

    @Override
    protected FetchGitRefsPage createPage(
        @Nullable PageContext<FetchGitRefsRequest, FetchGitRefsResponse, String> context,
        @Nullable FetchGitRefsResponse response) {
      return new FetchGitRefsPage(context, response);
    }

    @Override
    public ApiFuture<FetchGitRefsPage> createPageAsync(
        @Nullable PageContext<FetchGitRefsRequest, FetchGitRefsResponse, String> context,
        ApiFuture<FetchGitRefsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchGitRefsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchGitRefsRequest,
          FetchGitRefsResponse,
          String,
          FetchGitRefsPage,
          FetchGitRefsFixedSizeCollection> {

    private FetchGitRefsFixedSizeCollection(
        @Nullable List<FetchGitRefsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchGitRefsFixedSizeCollection createEmptyCollection() {
      return new FetchGitRefsFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchGitRefsFixedSizeCollection createCollection(
        @Nullable List<FetchGitRefsPage> pages, int collectionSize) {
      return new FetchGitRefsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchGitRepositoryLinkCommitListPagedResponse
      extends AbstractPagedListResponse<
          FetchGitRepositoryLinkCommitListRequest,
          FetchGitRepositoryLinkCommitListResponse,
          SCMCommit,
          FetchGitRepositoryLinkCommitListPage,
          FetchGitRepositoryLinkCommitListFixedSizeCollection> {

    public static ApiFuture<FetchGitRepositoryLinkCommitListPagedResponse> createAsync(
        PageContext<
                FetchGitRepositoryLinkCommitListRequest,
                FetchGitRepositoryLinkCommitListResponse,
                SCMCommit>
            context,
        ApiFuture<FetchGitRepositoryLinkCommitListResponse> futureResponse) {
      ApiFuture<FetchGitRepositoryLinkCommitListPage> futurePage =
          FetchGitRepositoryLinkCommitListPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchGitRepositoryLinkCommitListPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchGitRepositoryLinkCommitListPagedResponse(
        FetchGitRepositoryLinkCommitListPage page) {
      super(page, FetchGitRepositoryLinkCommitListFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchGitRepositoryLinkCommitListPage
      extends AbstractPage<
          FetchGitRepositoryLinkCommitListRequest,
          FetchGitRepositoryLinkCommitListResponse,
          SCMCommit,
          FetchGitRepositoryLinkCommitListPage> {

    private FetchGitRepositoryLinkCommitListPage(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkCommitListRequest,
                FetchGitRepositoryLinkCommitListResponse,
                SCMCommit>
            context,
        @Nullable FetchGitRepositoryLinkCommitListResponse response) {
      super(context, response);
    }

    private static FetchGitRepositoryLinkCommitListPage createEmptyPage() {
      return new FetchGitRepositoryLinkCommitListPage(null, null);
    }

    @Override
    protected FetchGitRepositoryLinkCommitListPage createPage(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkCommitListRequest,
                FetchGitRepositoryLinkCommitListResponse,
                SCMCommit>
            context,
        @Nullable FetchGitRepositoryLinkCommitListResponse response) {
      return new FetchGitRepositoryLinkCommitListPage(context, response);
    }

    @Override
    public ApiFuture<FetchGitRepositoryLinkCommitListPage> createPageAsync(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkCommitListRequest,
                FetchGitRepositoryLinkCommitListResponse,
                SCMCommit>
            context,
        ApiFuture<FetchGitRepositoryLinkCommitListResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchGitRepositoryLinkCommitListFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchGitRepositoryLinkCommitListRequest,
          FetchGitRepositoryLinkCommitListResponse,
          SCMCommit,
          FetchGitRepositoryLinkCommitListPage,
          FetchGitRepositoryLinkCommitListFixedSizeCollection> {

    private FetchGitRepositoryLinkCommitListFixedSizeCollection(
        @Nullable List<FetchGitRepositoryLinkCommitListPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchGitRepositoryLinkCommitListFixedSizeCollection createEmptyCollection() {
      return new FetchGitRepositoryLinkCommitListFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchGitRepositoryLinkCommitListFixedSizeCollection createCollection(
        @Nullable List<FetchGitRepositoryLinkCommitListPage> pages, int collectionSize) {
      return new FetchGitRepositoryLinkCommitListFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchGitRepositoryLinkPullRequestListPagedResponse
      extends AbstractPagedListResponse<
          FetchGitRepositoryLinkPullRequestListRequest,
          FetchGitRepositoryLinkPullRequestListResponse,
          PullRequest,
          FetchGitRepositoryLinkPullRequestListPage,
          FetchGitRepositoryLinkPullRequestListFixedSizeCollection> {

    public static ApiFuture<FetchGitRepositoryLinkPullRequestListPagedResponse> createAsync(
        PageContext<
                FetchGitRepositoryLinkPullRequestListRequest,
                FetchGitRepositoryLinkPullRequestListResponse,
                PullRequest>
            context,
        ApiFuture<FetchGitRepositoryLinkPullRequestListResponse> futureResponse) {
      ApiFuture<FetchGitRepositoryLinkPullRequestListPage> futurePage =
          FetchGitRepositoryLinkPullRequestListPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchGitRepositoryLinkPullRequestListPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchGitRepositoryLinkPullRequestListPagedResponse(
        FetchGitRepositoryLinkPullRequestListPage page) {
      super(page, FetchGitRepositoryLinkPullRequestListFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchGitRepositoryLinkPullRequestListPage
      extends AbstractPage<
          FetchGitRepositoryLinkPullRequestListRequest,
          FetchGitRepositoryLinkPullRequestListResponse,
          PullRequest,
          FetchGitRepositoryLinkPullRequestListPage> {

    private FetchGitRepositoryLinkPullRequestListPage(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkPullRequestListRequest,
                FetchGitRepositoryLinkPullRequestListResponse,
                PullRequest>
            context,
        @Nullable FetchGitRepositoryLinkPullRequestListResponse response) {
      super(context, response);
    }

    private static FetchGitRepositoryLinkPullRequestListPage createEmptyPage() {
      return new FetchGitRepositoryLinkPullRequestListPage(null, null);
    }

    @Override
    protected FetchGitRepositoryLinkPullRequestListPage createPage(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkPullRequestListRequest,
                FetchGitRepositoryLinkPullRequestListResponse,
                PullRequest>
            context,
        @Nullable FetchGitRepositoryLinkPullRequestListResponse response) {
      return new FetchGitRepositoryLinkPullRequestListPage(context, response);
    }

    @Override
    public ApiFuture<FetchGitRepositoryLinkPullRequestListPage> createPageAsync(
        @Nullable
            PageContext<
                FetchGitRepositoryLinkPullRequestListRequest,
                FetchGitRepositoryLinkPullRequestListResponse,
                PullRequest>
            context,
        ApiFuture<FetchGitRepositoryLinkPullRequestListResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchGitRepositoryLinkPullRequestListFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchGitRepositoryLinkPullRequestListRequest,
          FetchGitRepositoryLinkPullRequestListResponse,
          PullRequest,
          FetchGitRepositoryLinkPullRequestListPage,
          FetchGitRepositoryLinkPullRequestListFixedSizeCollection> {

    private FetchGitRepositoryLinkPullRequestListFixedSizeCollection(
        @Nullable List<FetchGitRepositoryLinkPullRequestListPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchGitRepositoryLinkPullRequestListFixedSizeCollection
        createEmptyCollection() {
      return new FetchGitRepositoryLinkPullRequestListFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchGitRepositoryLinkPullRequestListFixedSizeCollection createCollection(
        @Nullable List<FetchGitRepositoryLinkPullRequestListPage> pages, int collectionSize) {
      return new FetchGitRepositoryLinkPullRequestListFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAccountConnectorsPagedResponse
      extends AbstractPagedListResponse<
          ListAccountConnectorsRequest,
          ListAccountConnectorsResponse,
          AccountConnector,
          ListAccountConnectorsPage,
          ListAccountConnectorsFixedSizeCollection> {

    public static ApiFuture<ListAccountConnectorsPagedResponse> createAsync(
        PageContext<ListAccountConnectorsRequest, ListAccountConnectorsResponse, AccountConnector>
            context,
        ApiFuture<ListAccountConnectorsResponse> futureResponse) {
      ApiFuture<ListAccountConnectorsPage> futurePage =
          ListAccountConnectorsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAccountConnectorsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAccountConnectorsPagedResponse(ListAccountConnectorsPage page) {
      super(page, ListAccountConnectorsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAccountConnectorsPage
      extends AbstractPage<
          ListAccountConnectorsRequest,
          ListAccountConnectorsResponse,
          AccountConnector,
          ListAccountConnectorsPage> {

    private ListAccountConnectorsPage(
        @Nullable
            PageContext<
                ListAccountConnectorsRequest, ListAccountConnectorsResponse, AccountConnector>
            context,
        @Nullable ListAccountConnectorsResponse response) {
      super(context, response);
    }

    private static ListAccountConnectorsPage createEmptyPage() {
      return new ListAccountConnectorsPage(null, null);
    }

    @Override
    protected ListAccountConnectorsPage createPage(
        @Nullable
            PageContext<
                ListAccountConnectorsRequest, ListAccountConnectorsResponse, AccountConnector>
            context,
        @Nullable ListAccountConnectorsResponse response) {
      return new ListAccountConnectorsPage(context, response);
    }

    @Override
    public ApiFuture<ListAccountConnectorsPage> createPageAsync(
        @Nullable
            PageContext<
                ListAccountConnectorsRequest, ListAccountConnectorsResponse, AccountConnector>
            context,
        ApiFuture<ListAccountConnectorsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAccountConnectorsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAccountConnectorsRequest,
          ListAccountConnectorsResponse,
          AccountConnector,
          ListAccountConnectorsPage,
          ListAccountConnectorsFixedSizeCollection> {

    private ListAccountConnectorsFixedSizeCollection(
        @Nullable List<ListAccountConnectorsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAccountConnectorsFixedSizeCollection createEmptyCollection() {
      return new ListAccountConnectorsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAccountConnectorsFixedSizeCollection createCollection(
        @Nullable List<ListAccountConnectorsPage> pages, int collectionSize) {
      return new ListAccountConnectorsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListUsersPagedResponse
      extends AbstractPagedListResponse<
          ListUsersRequest, ListUsersResponse, User, ListUsersPage, ListUsersFixedSizeCollection> {

    public static ApiFuture<ListUsersPagedResponse> createAsync(
        PageContext<ListUsersRequest, ListUsersResponse, User> context,
        ApiFuture<ListUsersResponse> futureResponse) {
      ApiFuture<ListUsersPage> futurePage =
          ListUsersPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListUsersPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListUsersPagedResponse(ListUsersPage page) {
      super(page, ListUsersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListUsersPage
      extends AbstractPage<ListUsersRequest, ListUsersResponse, User, ListUsersPage> {

    private ListUsersPage(
        @Nullable PageContext<ListUsersRequest, ListUsersResponse, User> context,
        @Nullable ListUsersResponse response) {
      super(context, response);
    }

    private static ListUsersPage createEmptyPage() {
      return new ListUsersPage(null, null);
    }

    @Override
    protected ListUsersPage createPage(
        @Nullable PageContext<ListUsersRequest, ListUsersResponse, User> context,
        @Nullable ListUsersResponse response) {
      return new ListUsersPage(context, response);
    }

    @Override
    public ApiFuture<ListUsersPage> createPageAsync(
        @Nullable PageContext<ListUsersRequest, ListUsersResponse, User> context,
        ApiFuture<ListUsersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListUsersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListUsersRequest, ListUsersResponse, User, ListUsersPage, ListUsersFixedSizeCollection> {

    private ListUsersFixedSizeCollection(@Nullable List<ListUsersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListUsersFixedSizeCollection createEmptyCollection() {
      return new ListUsersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListUsersFixedSizeCollection createCollection(
        @Nullable List<ListUsersPage> pages, int collectionSize) {
      return new ListUsersFixedSizeCollection(pages, collectionSize);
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

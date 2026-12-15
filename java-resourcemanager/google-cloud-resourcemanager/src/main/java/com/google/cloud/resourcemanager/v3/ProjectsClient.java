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

package com.google.cloud.resourcemanager.v3;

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
import com.google.cloud.resourcemanager.v3.stub.ProjectsStub;
import com.google.cloud.resourcemanager.v3.stub.ProjectsStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.FieldMask;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Manages Google Cloud Projects.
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
 * try (ProjectsClient projectsClient = ProjectsClient.create()) {
 *   ProjectName name = ProjectName.of("[PROJECT]");
 *   Project response = projectsClient.getProject(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the ProjectsClient object to clean up resources such as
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
 *      <td><p> GetProject</td>
 *      <td><p> Retrieves the project identified by the specified `name` (for example, `projects/415104041262`).
 * <p>  The caller must have `resourcemanager.projects.get` permission for this project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getProject(GetProjectRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getProject(ProjectName name)
 *           <li><p> getProject(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListProjects</td>
 *      <td><p> Lists projects that are direct children of the specified folder or organization resource. `list()` provides a strongly consistent view of the projects underneath the specified parent resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their `display_name`. The caller must have `resourcemanager.projects.list` permission on the identified parent.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listProjects(ListProjectsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listProjects(ResourceName parent)
 *           <li><p> listProjects(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listProjectsPagedCallable()
 *           <li><p> listProjectsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchProjects</td>
 *      <td><p> Search for projects that the caller has both `resourcemanager.projects.get` permission on, and also satisfy the specified query.
 * <p>  This method returns projects in an unspecified order.
 * <p>  This method is eventually consistent with project mutations; this means that a newly created project may not appear in the results or recent updates to an existing project may not be reflected in the results. To retrieve the latest state of a project, use the [GetProject][google.cloud.resourcemanager.v3.Projects.GetProject] method.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchProjects(SearchProjectsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchProjects(String query)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchProjectsPagedCallable()
 *           <li><p> searchProjectsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateProject</td>
 *      <td><p> Request that a new project be created. The result is an `Operation` which can be used to track the creation process. This process usually takes a few seconds, but can sometimes take much longer. The tracking `Operation` is automatically deleted after a few hours, so there is no need to call `DeleteOperation`.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createProjectAsync(CreateProjectRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createProjectAsync(Project project)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createProjectOperationCallable()
 *           <li><p> createProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateProject</td>
 *      <td><p> Updates the `display_name` and labels of the project identified by the specified `name` (for example, `projects/415104041262`). Deleting all labels requires an update mask for labels field.
 * <p>  The caller must have `resourcemanager.projects.update` permission for this project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateProjectAsync(UpdateProjectRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateProjectAsync(Project project, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateProjectOperationCallable()
 *           <li><p> updateProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> MoveProject</td>
 *      <td><p> Move a project to another place in your resource hierarchy, under a new resource parent.
 * <p>  Returns an operation which can be used to track the process of the project move workflow. Upon success, the `Operation.response` field will be populated with the moved project.
 * <p>  The caller must have `resourcemanager.projects.move` permission on the project, on the project's current and proposed new parent.
 * <p>  If project has no current parent, or it currently does not have an associated organization resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> moveProjectAsync(MoveProjectRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> moveProjectAsync(ProjectName name, ResourceName destinationParent)
 *           <li><p> moveProjectAsync(ProjectName name, String destinationParent)
 *           <li><p> moveProjectAsync(String name, ResourceName destinationParent)
 *           <li><p> moveProjectAsync(String name, String destinationParent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> moveProjectOperationCallable()
 *           <li><p> moveProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteProject</td>
 *      <td><p> Marks the project identified by the specified `name` (for example, `projects/415104041262`) for deletion.
 * <p>  This method will only affect the project if it has a lifecycle state of [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
 * <p>  This method changes the Project's lifecycle state from [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The deletion starts at an unspecified time, at which point the Project is no longer accessible.
 * <p>  Until the deletion completes, you can check the lifecycle state checked by retrieving the project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the project remains visible to [ListProjects] [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the project.
 * <p>  After the deletion completes, the project is not retrievable by the  [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects] [google.cloud.resourcemanager.v3.Projects.ListProjects], and [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
 * <p>  This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not cause an error, but also won't do anything.
 * <p>  The caller must have `resourcemanager.projects.delete` permissions for this project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteProjectAsync(DeleteProjectRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteProjectAsync(ProjectName name)
 *           <li><p> deleteProjectAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteProjectOperationCallable()
 *           <li><p> deleteProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UndeleteProject</td>
 *      <td><p> Restores the project identified by the specified `name` (for example, `projects/415104041262`). You can only use this method for a project that has a lifecycle state of [DELETE_REQUESTED] [Projects.State.DELETE_REQUESTED]. After deletion starts, the project cannot be restored.
 * <p>  The caller must have `resourcemanager.projects.undelete` permission for this project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> undeleteProjectAsync(UndeleteProjectRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> undeleteProjectAsync(ProjectName name)
 *           <li><p> undeleteProjectAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> undeleteProjectOperationCallable()
 *           <li><p> undeleteProjectCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetIamPolicy</td>
 *      <td><p> Returns the IAM access control policy for the specified project, in the format `projects/{ProjectIdOrNumber}` e.g. projects/123. Permission is denied if the policy or the resource do not exist.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getIamPolicy(GetIamPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getIamPolicy(ResourceName resource)
 *           <li><p> getIamPolicy(String resource)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SetIamPolicy</td>
 *      <td><p> Sets the IAM access control policy for the specified project, in the format `projects/{ProjectIdOrNumber}` e.g. projects/123.
 * <p>  CAUTION: This method will replace the existing policy, and cannot be used to append additional IAM settings.
 * <p>  Note: Removing service accounts from policies or changing their roles can render services completely inoperable. It is important to understand how the service account is being used before removing or updating its roles.
 * <p>  The following constraints apply when using `setIamPolicy()`:
 * <p>  + Project does not support `allUsers` and `allAuthenticatedUsers` as `members` in a `Binding` of a `Policy`.
 * <p>  + The owner role can be granted to a `user`, `serviceAccount`, or a group that is part of an organization. For example, group{@literal @}myownpersonaldomain.com could be added as an owner to a project in the myownpersonaldomain.com organization, but not the examplepetstore.com organization.
 * <p>  + Service accounts can be made owners of a project directly without any restrictions. However, to be added as an owner, a user must be invited using the Cloud Platform console and must accept the invitation.
 * <p>  + A user cannot be granted the owner role using `setIamPolicy()`. The user must be granted the owner role using the Cloud Platform Console and must explicitly accept the invitation.
 * <p>  + Invitations to grant the owner role cannot be sent using `setIamPolicy()`; they must be sent only using the Cloud Platform Console.
 * <p>  + If the project is not part of an organization, there must be at least one owner who has accepted the Terms of Service (ToS) agreement in the policy. Calling `setIamPolicy()` to remove the last ToS-accepted owner from the policy will fail. This restriction also applies to legacy projects that no longer have owners who have accepted the ToS. Edits to IAM policies will be rejected until the lack of a ToS-accepting owner is rectified. If the project is part of an organization, you can remove all owners, potentially making the organization inaccessible.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> setIamPolicy(SetIamPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> setIamPolicy(ResourceName resource, Policy policy)
 *           <li><p> setIamPolicy(String resource, Policy policy)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> setIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TestIamPermissions</td>
 *      <td><p> Returns permissions that a caller has on the specified project, in the format `projects/{ProjectIdOrNumber}` e.g. projects/123..</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> testIamPermissions(TestIamPermissionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> testIamPermissions(ResourceName resource, List&lt;String&gt; permissions)
 *           <li><p> testIamPermissions(String resource, List&lt;String&gt; permissions)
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
 * <p>This class can be customized by passing in a custom instance of ProjectsSettings to create().
 * For example:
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
 * ProjectsSettings projectsSettings =
 *     ProjectsSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * ProjectsClient projectsClient = ProjectsClient.create(projectsSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * projectsClient.close();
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
 * ProjectsSettings projectsSettings =
 *     ProjectsSettings.newBuilder().setEndpoint(myEndpoint).build();
 * ProjectsClient projectsClient = ProjectsClient.create(projectsSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * projectsClient.close();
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
 * ProjectsSettings projectsSettings = ProjectsSettings.newHttpJsonBuilder().build();
 * ProjectsClient projectsClient = ProjectsClient.create(projectsSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * projectsClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class ProjectsClient implements BackgroundResource {
  private final @Nullable ProjectsSettings settings;
  private final ProjectsStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of ProjectsClient with default settings. */
  public static final ProjectsClient create() throws IOException {
    return create(ProjectsSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of ProjectsClient, using the given settings. The channels are created
   * based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final ProjectsClient create(ProjectsSettings settings) throws IOException {
    return new ProjectsClient(settings);
  }

  /**
   * Constructs an instance of ProjectsClient, using the given stub for making calls. This is for
   * advanced usage - prefer using create(ProjectsSettings).
   */
  public static final ProjectsClient create(ProjectsStub stub) {
    return new ProjectsClient(stub);
  }

  /**
   * Constructs an instance of ProjectsClient, using the given settings. This is protected so that
   * it is easy to make a subclass, but otherwise, the static factory methods should be preferred.
   */
  protected ProjectsClient(ProjectsSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((ProjectsStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected ProjectsClient(ProjectsStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable ProjectsSettings getSettings() {
    return settings;
  }

  public ProjectsStub getStub() {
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
   * Retrieves the project identified by the specified `name` (for example,
   * `projects/415104041262`).
   *
   * <p>The caller must have `resourcemanager.projects.get` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ProjectName name = ProjectName.of("[PROJECT]");
   *   Project response = projectsClient.getProject(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the project (for example, `projects/415104041262`).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Project getProject(@Nullable ProjectName name) {
    GetProjectRequest request =
        GetProjectRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getProject(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves the project identified by the specified `name` (for example,
   * `projects/415104041262`).
   *
   * <p>The caller must have `resourcemanager.projects.get` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String name = ProjectName.of("[PROJECT]").toString();
   *   Project response = projectsClient.getProject(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the project (for example, `projects/415104041262`).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Project getProject(String name) {
    GetProjectRequest request = GetProjectRequest.newBuilder().setName(name).build();
    return getProject(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves the project identified by the specified `name` (for example,
   * `projects/415104041262`).
   *
   * <p>The caller must have `resourcemanager.projects.get` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   GetProjectRequest request =
   *       GetProjectRequest.newBuilder().setName(ProjectName.of("[PROJECT]").toString()).build();
   *   Project response = projectsClient.getProject(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Project getProject(GetProjectRequest request) {
    return getProjectCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getProject(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link ProjectsSettings}.
   *
   * <p>Retrieves the project identified by the specified `name` (for example,
   * `projects/415104041262`).
   *
   * <p>The caller must have `resourcemanager.projects.get` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   GetProjectRequest request =
   *       GetProjectRequest.newBuilder().setName(ProjectName.of("[PROJECT]").toString()).build();
   *   ApiFuture<Project> future = projectsClient.getProjectCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetProjectRequest, Project> getProjectCallable() {
    return stub.getProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists projects that are direct children of the specified folder or organization resource.
   * `list()` provides a strongly consistent view of the projects underneath the specified parent
   * resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their
   * `display_name`. The caller must have `resourcemanager.projects.list` permission on the
   * identified parent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ResourceName parent = FolderName.of("[FOLDER]");
   *   for (Project element : projectsClient.listProjects(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The name of the parent resource whose projects are being listed. Only
   *     children of this parent resource are listed; descendants are not listed.
   *     <p>If the parent is a folder, use the value `folders/{folder_id}`. If the parent is an
   *     organization, use the value `organizations/{org_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProjectsPagedResponse listProjects(@Nullable ResourceName parent) {
    ListProjectsRequest request =
        ListProjectsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listProjects(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists projects that are direct children of the specified folder or organization resource.
   * `list()` provides a strongly consistent view of the projects underneath the specified parent
   * resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their
   * `display_name`. The caller must have `resourcemanager.projects.list` permission on the
   * identified parent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String parent = FolderName.of("[FOLDER]").toString();
   *   for (Project element : projectsClient.listProjects(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The name of the parent resource whose projects are being listed. Only
   *     children of this parent resource are listed; descendants are not listed.
   *     <p>If the parent is a folder, use the value `folders/{folder_id}`. If the parent is an
   *     organization, use the value `organizations/{org_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProjectsPagedResponse listProjects(String parent) {
    ListProjectsRequest request = ListProjectsRequest.newBuilder().setParent(parent).build();
    return listProjects(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists projects that are direct children of the specified folder or organization resource.
   * `list()` provides a strongly consistent view of the projects underneath the specified parent
   * resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their
   * `display_name`. The caller must have `resourcemanager.projects.list` permission on the
   * identified parent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ListProjectsRequest request =
   *       ListProjectsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .setShowDeleted(true)
   *           .build();
   *   for (Project element : projectsClient.listProjects(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListProjectsPagedResponse listProjects(ListProjectsRequest request) {
    return listProjectsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists projects that are direct children of the specified folder or organization resource.
   * `list()` provides a strongly consistent view of the projects underneath the specified parent
   * resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their
   * `display_name`. The caller must have `resourcemanager.projects.list` permission on the
   * identified parent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ListProjectsRequest request =
   *       ListProjectsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .setShowDeleted(true)
   *           .build();
   *   ApiFuture<Project> future = projectsClient.listProjectsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Project element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListProjectsRequest, ListProjectsPagedResponse>
      listProjectsPagedCallable() {
    return stub.listProjectsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listProjects(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProjectsSettings}.
   *
   * <p>Lists projects that are direct children of the specified folder or organization resource.
   * `list()` provides a strongly consistent view of the projects underneath the specified parent
   * resource. `list()` returns projects sorted based upon the (ascending) lexical ordering of their
   * `display_name`. The caller must have `resourcemanager.projects.list` permission on the
   * identified parent.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ListProjectsRequest request =
   *       ListProjectsRequest.newBuilder()
   *           .setParent(FolderName.of("[FOLDER]").toString())
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .setShowDeleted(true)
   *           .build();
   *   while (true) {
   *     ListProjectsResponse response = projectsClient.listProjectsCallable().call(request);
   *     for (Project element : response.getProjectsList()) {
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
  public final UnaryCallable<ListProjectsRequest, ListProjectsResponse> listProjectsCallable() {
    return stub.listProjectsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Search for projects that the caller has both `resourcemanager.projects.get` permission on, and
   * also satisfy the specified query.
   *
   * <p>This method returns projects in an unspecified order.
   *
   * <p>This method is eventually consistent with project mutations; this means that a newly created
   * project may not appear in the results or recent updates to an existing project may not be
   * reflected in the results. To retrieve the latest state of a project, use the
   * [GetProject][google.cloud.resourcemanager.v3.Projects.GetProject] method.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String query = "query107944136";
   *   for (Project element : projectsClient.searchProjects(query).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param query Optional. A query string for searching for projects that the caller has
   *     `resourcemanager.projects.get` permission to. If multiple fields are included in the query,
   *     then it will return results that match any of the fields. Some eligible fields are:
   *     <p>- &#42;&#42;`displayName`, `name`&#42;&#42;: Filters by displayName. -
   *     &#42;&#42;`parent`&#42;&#42;: Project's parent (for example: `folders/123`,
   *     `organizations/&#42;`). Prefer `parent` field over `parent.type` and `parent.id`. -
   *     &#42;&#42;`parent.type`&#42;&#42;: Parent's type: `folder` or `organization`. -
   *     &#42;&#42;`parent.id`&#42;&#42;: Parent's id number (for example: `123`). - &#42;&#42;`id`,
   *     `projectId`&#42;&#42;: Filters by projectId. - &#42;&#42;`state`,
   *     `lifecycleState`&#42;&#42;: Filters by state. - &#42;&#42;`labels`&#42;&#42;: Filters by
   *     label name or value. - &#42;&#42;`labels.&lt;key&gt;` (where `&lt;key&gt;` is the name of a
   *     label)&#42;&#42;: Filters by label name.
   *     <p>Search expressions are case insensitive.
   *     <p>Some examples queries:
   *     <p>- &#42;&#42;`name:how&#42;`&#42;&#42;: The project's name starts with "how". -
   *     &#42;&#42;`name:Howl`&#42;&#42;: The project's name is `Howl` or `howl`. -
   *     &#42;&#42;`name:HOWL`&#42;&#42;: Equivalent to above. - &#42;&#42;`NAME:howl`&#42;&#42;:
   *     Equivalent to above. - &#42;&#42;`labels.color:&#42;`&#42;&#42;: The project has the label
   *     `color`. - &#42;&#42;`labels.color:red`&#42;&#42;: The project's label `color` has the
   *     value `red`. - &#42;&#42;`labels.color:red labels.size:big`&#42;&#42;: The project's label
   *     `color` has the value `red` or its label `size` has the value `big`.
   *     <p>If no query is specified, the call will return projects for which the user has the
   *     `resourcemanager.projects.get` permission.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchProjectsPagedResponse searchProjects(String query) {
    SearchProjectsRequest request = SearchProjectsRequest.newBuilder().setQuery(query).build();
    return searchProjects(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Search for projects that the caller has both `resourcemanager.projects.get` permission on, and
   * also satisfy the specified query.
   *
   * <p>This method returns projects in an unspecified order.
   *
   * <p>This method is eventually consistent with project mutations; this means that a newly created
   * project may not appear in the results or recent updates to an existing project may not be
   * reflected in the results. To retrieve the latest state of a project, use the
   * [GetProject][google.cloud.resourcemanager.v3.Projects.GetProject] method.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   SearchProjectsRequest request =
   *       SearchProjectsRequest.newBuilder()
   *           .setQuery("query107944136")
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   for (Project element : projectsClient.searchProjects(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchProjectsPagedResponse searchProjects(SearchProjectsRequest request) {
    return searchProjectsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Search for projects that the caller has both `resourcemanager.projects.get` permission on, and
   * also satisfy the specified query.
   *
   * <p>This method returns projects in an unspecified order.
   *
   * <p>This method is eventually consistent with project mutations; this means that a newly created
   * project may not appear in the results or recent updates to an existing project may not be
   * reflected in the results. To retrieve the latest state of a project, use the
   * [GetProject][google.cloud.resourcemanager.v3.Projects.GetProject] method.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   SearchProjectsRequest request =
   *       SearchProjectsRequest.newBuilder()
   *           .setQuery("query107944136")
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   ApiFuture<Project> future = projectsClient.searchProjectsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Project element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchProjectsRequest, SearchProjectsPagedResponse>
      searchProjectsPagedCallable() {
    return stub.searchProjectsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchProjects(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link ProjectsSettings}.
   *
   * <p>Search for projects that the caller has both `resourcemanager.projects.get` permission on,
   * and also satisfy the specified query.
   *
   * <p>This method returns projects in an unspecified order.
   *
   * <p>This method is eventually consistent with project mutations; this means that a newly created
   * project may not appear in the results or recent updates to an existing project may not be
   * reflected in the results. To retrieve the latest state of a project, use the
   * [GetProject][google.cloud.resourcemanager.v3.Projects.GetProject] method.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   SearchProjectsRequest request =
   *       SearchProjectsRequest.newBuilder()
   *           .setQuery("query107944136")
   *           .setPageToken("pageToken873572522")
   *           .setPageSize(883849137)
   *           .build();
   *   while (true) {
   *     SearchProjectsResponse response = projectsClient.searchProjectsCallable().call(request);
   *     for (Project element : response.getProjectsList()) {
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
  public final UnaryCallable<SearchProjectsRequest, SearchProjectsResponse>
      searchProjectsCallable() {
    return stub.searchProjectsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Request that a new project be created. The result is an `Operation` which can be used to track
   * the creation process. This process usually takes a few seconds, but can sometimes take much
   * longer. The tracking `Operation` is automatically deleted after a few hours, so there is no
   * need to call `DeleteOperation`.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   Project project = Project.newBuilder().build();
   *   Project response = projectsClient.createProjectAsync(project).get();
   * }
   * }</pre>
   *
   * @param project Required. The Project to create.
   *     <p>Project ID is required. If the requested ID is unavailable, the request fails.
   *     <p>If the `parent` field is set, the `resourcemanager.projects.create` permission is
   *     checked on the parent resource. If no parent is set and the authorization credentials
   *     belong to an Organization, the parent will be set to that Organization.
   */
  public final OperationFuture<Project, CreateProjectMetadata> createProjectAsync(Project project) {
    CreateProjectRequest request = CreateProjectRequest.newBuilder().setProject(project).build();
    return createProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Request that a new project be created. The result is an `Operation` which can be used to track
   * the creation process. This process usually takes a few seconds, but can sometimes take much
   * longer. The tracking `Operation` is automatically deleted after a few hours, so there is no
   * need to call `DeleteOperation`.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   CreateProjectRequest request =
   *       CreateProjectRequest.newBuilder().setProject(Project.newBuilder().build()).build();
   *   Project response = projectsClient.createProjectAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Project, CreateProjectMetadata> createProjectAsync(
      CreateProjectRequest request) {
    return createProjectOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createProjectAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}, and keep this client open until the operation completes.
   *
   * <p>Request that a new project be created. The result is an `Operation` which can be used to
   * track the creation process. This process usually takes a few seconds, but can sometimes take
   * much longer. The tracking `Operation` is automatically deleted after a few hours, so there is
   * no need to call `DeleteOperation`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   CreateProjectRequest request =
   *       CreateProjectRequest.newBuilder().setProject(Project.newBuilder().build()).build();
   *   OperationFuture<Project, CreateProjectMetadata> future =
   *       projectsClient.createProjectOperationCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateProjectRequest, Project, CreateProjectMetadata>
      createProjectOperationCallable() {
    return stub.createProjectOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createProjectAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}.
   *
   * <p>Request that a new project be created. The result is an `Operation` which can be used to
   * track the creation process. This process usually takes a few seconds, but can sometimes take
   * much longer. The tracking `Operation` is automatically deleted after a few hours, so there is
   * no need to call `DeleteOperation`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   CreateProjectRequest request =
   *       CreateProjectRequest.newBuilder().setProject(Project.newBuilder().build()).build();
   *   ApiFuture<Operation> future = projectsClient.createProjectCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateProjectRequest, Operation> createProjectCallable() {
    return stub.createProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the `display_name` and labels of the project identified by the specified `name` (for
   * example, `projects/415104041262`). Deleting all labels requires an update mask for labels
   * field.
   *
   * <p>The caller must have `resourcemanager.projects.update` permission for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   Project project = Project.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Project response = projectsClient.updateProjectAsync(project, updateMask).get();
   * }
   * }</pre>
   *
   * @param project Required. The new definition of the project.
   * @param updateMask Optional. An update mask to selectively update fields.
   */
  public final OperationFuture<Project, UpdateProjectMetadata> updateProjectAsync(
      Project project, FieldMask updateMask) {
    UpdateProjectRequest request =
        UpdateProjectRequest.newBuilder().setProject(project).setUpdateMask(updateMask).build();
    return updateProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the `display_name` and labels of the project identified by the specified `name` (for
   * example, `projects/415104041262`). Deleting all labels requires an update mask for labels
   * field.
   *
   * <p>The caller must have `resourcemanager.projects.update` permission for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UpdateProjectRequest request =
   *       UpdateProjectRequest.newBuilder()
   *           .setProject(Project.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Project response = projectsClient.updateProjectAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Project, UpdateProjectMetadata> updateProjectAsync(
      UpdateProjectRequest request) {
    return updateProjectOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateProjectAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the `display_name` and labels of the project identified by the specified `name` (for
   * example, `projects/415104041262`). Deleting all labels requires an update mask for labels
   * field.
   *
   * <p>The caller must have `resourcemanager.projects.update` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UpdateProjectRequest request =
   *       UpdateProjectRequest.newBuilder()
   *           .setProject(Project.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   OperationFuture<Project, UpdateProjectMetadata> future =
   *       projectsClient.updateProjectOperationCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateProjectRequest, Project, UpdateProjectMetadata>
      updateProjectOperationCallable() {
    return stub.updateProjectOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateProjectAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}.
   *
   * <p>Updates the `display_name` and labels of the project identified by the specified `name` (for
   * example, `projects/415104041262`). Deleting all labels requires an update mask for labels
   * field.
   *
   * <p>The caller must have `resourcemanager.projects.update` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UpdateProjectRequest request =
   *       UpdateProjectRequest.newBuilder()
   *           .setProject(Project.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future = projectsClient.updateProjectCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateProjectRequest, Operation> updateProjectCallable() {
    return stub.updateProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ProjectName name = ProjectName.of("[PROJECT]");
   *   ResourceName destinationParent = ProjectName.of("[PROJECT]");
   *   Project response = projectsClient.moveProjectAsync(name, destinationParent).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project to move.
   * @param destinationParent Required. The new parent to move the Project under.
   */
  public final OperationFuture<Project, MoveProjectMetadata> moveProjectAsync(
      @Nullable ProjectName name, @Nullable ResourceName destinationParent) {
    MoveProjectRequest request =
        MoveProjectRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setDestinationParent(destinationParent == null ? null : destinationParent.toString())
            .build();
    return moveProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ProjectName name = ProjectName.of("[PROJECT]");
   *   String destinationParent = FolderName.of("[FOLDER]").toString();
   *   Project response = projectsClient.moveProjectAsync(name, destinationParent).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project to move.
   * @param destinationParent Required. The new parent to move the Project under.
   */
  public final OperationFuture<Project, MoveProjectMetadata> moveProjectAsync(
      @Nullable ProjectName name, String destinationParent) {
    MoveProjectRequest request =
        MoveProjectRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setDestinationParent(destinationParent)
            .build();
    return moveProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String name = ProjectName.of("[PROJECT]").toString();
   *   ResourceName destinationParent = ProjectName.of("[PROJECT]");
   *   Project response = projectsClient.moveProjectAsync(name, destinationParent).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project to move.
   * @param destinationParent Required. The new parent to move the Project under.
   */
  public final OperationFuture<Project, MoveProjectMetadata> moveProjectAsync(
      String name, @Nullable ResourceName destinationParent) {
    MoveProjectRequest request =
        MoveProjectRequest.newBuilder()
            .setName(name)
            .setDestinationParent(destinationParent == null ? null : destinationParent.toString())
            .build();
    return moveProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String name = ProjectName.of("[PROJECT]").toString();
   *   String destinationParent = FolderName.of("[FOLDER]").toString();
   *   Project response = projectsClient.moveProjectAsync(name, destinationParent).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project to move.
   * @param destinationParent Required. The new parent to move the Project under.
   */
  public final OperationFuture<Project, MoveProjectMetadata> moveProjectAsync(
      String name, String destinationParent) {
    MoveProjectRequest request =
        MoveProjectRequest.newBuilder()
            .setName(name)
            .setDestinationParent(destinationParent)
            .build();
    return moveProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   MoveProjectRequest request =
   *       MoveProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .setDestinationParent(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   Project response = projectsClient.moveProjectAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Project, MoveProjectMetadata> moveProjectAsync(
      MoveProjectRequest request) {
    return moveProjectOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code moveProjectAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}, and keep this client open until the operation completes.
   *
   * <p>Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   MoveProjectRequest request =
   *       MoveProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .setDestinationParent(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   OperationFuture<Project, MoveProjectMetadata> future =
   *       projectsClient.moveProjectOperationCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<MoveProjectRequest, Project, MoveProjectMetadata>
      moveProjectOperationCallable() {
    return stub.moveProjectOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code moveProjectAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}.
   *
   * <p>Move a project to another place in your resource hierarchy, under a new resource parent.
   *
   * <p>Returns an operation which can be used to track the process of the project move workflow.
   * Upon success, the `Operation.response` field will be populated with the moved project.
   *
   * <p>The caller must have `resourcemanager.projects.move` permission on the project, on the
   * project's current and proposed new parent.
   *
   * <p>If project has no current parent, or it currently does not have an associated organization
   * resource, you will also need the `resourcemanager.projects.setIamPolicy` permission in the
   * project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   MoveProjectRequest request =
   *       MoveProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .setDestinationParent(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   ApiFuture<Operation> future = projectsClient.moveProjectCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<MoveProjectRequest, Operation> moveProjectCallable() {
    return stub.moveProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks the project identified by the specified `name` (for example, `projects/415104041262`) for
   * deletion.
   *
   * <p>This method will only affect the project if it has a lifecycle state of
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
   *
   * <p>This method changes the Project's lifecycle state from
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to
   * [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The
   * deletion starts at an unspecified time, at which point the Project is no longer accessible.
   *
   * <p>Until the deletion completes, you can check the lifecycle state checked by retrieving the
   * project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the
   * project remains visible to [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the
   * project.
   *
   * <p>After the deletion completes, the project is not retrievable by the [GetProject]
   * [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects], and
   * [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
   *
   * <p>This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not
   * cause an error, but also won't do anything.
   *
   * <p>The caller must have `resourcemanager.projects.delete` permissions for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ProjectName name = ProjectName.of("[PROJECT]");
   *   Project response = projectsClient.deleteProjectAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the Project (for example, `projects/415104041262`).
   */
  public final OperationFuture<Project, DeleteProjectMetadata> deleteProjectAsync(
      @Nullable ProjectName name) {
    DeleteProjectRequest request =
        DeleteProjectRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks the project identified by the specified `name` (for example, `projects/415104041262`) for
   * deletion.
   *
   * <p>This method will only affect the project if it has a lifecycle state of
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
   *
   * <p>This method changes the Project's lifecycle state from
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to
   * [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The
   * deletion starts at an unspecified time, at which point the Project is no longer accessible.
   *
   * <p>Until the deletion completes, you can check the lifecycle state checked by retrieving the
   * project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the
   * project remains visible to [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the
   * project.
   *
   * <p>After the deletion completes, the project is not retrievable by the [GetProject]
   * [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects], and
   * [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
   *
   * <p>This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not
   * cause an error, but also won't do anything.
   *
   * <p>The caller must have `resourcemanager.projects.delete` permissions for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String name = ProjectName.of("[PROJECT]").toString();
   *   Project response = projectsClient.deleteProjectAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the Project (for example, `projects/415104041262`).
   */
  public final OperationFuture<Project, DeleteProjectMetadata> deleteProjectAsync(String name) {
    DeleteProjectRequest request = DeleteProjectRequest.newBuilder().setName(name).build();
    return deleteProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Marks the project identified by the specified `name` (for example, `projects/415104041262`) for
   * deletion.
   *
   * <p>This method will only affect the project if it has a lifecycle state of
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
   *
   * <p>This method changes the Project's lifecycle state from
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to
   * [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The
   * deletion starts at an unspecified time, at which point the Project is no longer accessible.
   *
   * <p>Until the deletion completes, you can check the lifecycle state checked by retrieving the
   * project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the
   * project remains visible to [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the
   * project.
   *
   * <p>After the deletion completes, the project is not retrievable by the [GetProject]
   * [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects], and
   * [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
   *
   * <p>This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not
   * cause an error, but also won't do anything.
   *
   * <p>The caller must have `resourcemanager.projects.delete` permissions for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   DeleteProjectRequest request =
   *       DeleteProjectRequest.newBuilder().setName(ProjectName.of("[PROJECT]").toString()).build();
   *   Project response = projectsClient.deleteProjectAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Project, DeleteProjectMetadata> deleteProjectAsync(
      DeleteProjectRequest request) {
    return deleteProjectOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteProjectAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}, and keep this client open until the operation completes.
   *
   * <p>Marks the project identified by the specified `name` (for example, `projects/415104041262`)
   * for deletion.
   *
   * <p>This method will only affect the project if it has a lifecycle state of
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
   *
   * <p>This method changes the Project's lifecycle state from
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to
   * [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The
   * deletion starts at an unspecified time, at which point the Project is no longer accessible.
   *
   * <p>Until the deletion completes, you can check the lifecycle state checked by retrieving the
   * project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the
   * project remains visible to [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the
   * project.
   *
   * <p>After the deletion completes, the project is not retrievable by the [GetProject]
   * [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects], and
   * [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
   *
   * <p>This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not
   * cause an error, but also won't do anything.
   *
   * <p>The caller must have `resourcemanager.projects.delete` permissions for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   DeleteProjectRequest request =
   *       DeleteProjectRequest.newBuilder().setName(ProjectName.of("[PROJECT]").toString()).build();
   *   OperationFuture<Project, DeleteProjectMetadata> future =
   *       projectsClient.deleteProjectOperationCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteProjectRequest, Project, DeleteProjectMetadata>
      deleteProjectOperationCallable() {
    return stub.deleteProjectOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteProjectAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}.
   *
   * <p>Marks the project identified by the specified `name` (for example, `projects/415104041262`)
   * for deletion.
   *
   * <p>This method will only affect the project if it has a lifecycle state of
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE].
   *
   * <p>This method changes the Project's lifecycle state from
   * [ACTIVE][google.cloud.resourcemanager.v3.Project.State.ACTIVE] to
   * [DELETE_REQUESTED][google.cloud.resourcemanager.v3.Project.State.DELETE_REQUESTED]. The
   * deletion starts at an unspecified time, at which point the Project is no longer accessible.
   *
   * <p>Until the deletion completes, you can check the lifecycle state checked by retrieving the
   * project with [GetProject] [google.cloud.resourcemanager.v3.Projects.GetProject], and the
   * project remains visible to [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects]. However, you cannot update the
   * project.
   *
   * <p>After the deletion completes, the project is not retrievable by the [GetProject]
   * [google.cloud.resourcemanager.v3.Projects.GetProject], [ListProjects]
   * [google.cloud.resourcemanager.v3.Projects.ListProjects], and
   * [SearchProjects][google.cloud.resourcemanager.v3.Projects.SearchProjects] methods.
   *
   * <p>This method behaves idempotently, such that deleting a `DELETE_REQUESTED` project will not
   * cause an error, but also won't do anything.
   *
   * <p>The caller must have `resourcemanager.projects.delete` permissions for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   DeleteProjectRequest request =
   *       DeleteProjectRequest.newBuilder().setName(ProjectName.of("[PROJECT]").toString()).build();
   *   ApiFuture<Operation> future = projectsClient.deleteProjectCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteProjectRequest, Operation> deleteProjectCallable() {
    return stub.deleteProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restores the project identified by the specified `name` (for example, `projects/415104041262`).
   * You can only use this method for a project that has a lifecycle state of [DELETE_REQUESTED]
   * [Projects.State.DELETE_REQUESTED]. After deletion starts, the project cannot be restored.
   *
   * <p>The caller must have `resourcemanager.projects.undelete` permission for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ProjectName name = ProjectName.of("[PROJECT]");
   *   Project response = projectsClient.undeleteProjectAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project (for example, `projects/415104041262`).
   *     <p>Required.
   */
  public final OperationFuture<Project, UndeleteProjectMetadata> undeleteProjectAsync(
      @Nullable ProjectName name) {
    UndeleteProjectRequest request =
        UndeleteProjectRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return undeleteProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restores the project identified by the specified `name` (for example, `projects/415104041262`).
   * You can only use this method for a project that has a lifecycle state of [DELETE_REQUESTED]
   * [Projects.State.DELETE_REQUESTED]. After deletion starts, the project cannot be restored.
   *
   * <p>The caller must have `resourcemanager.projects.undelete` permission for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String name = ProjectName.of("[PROJECT]").toString();
   *   Project response = projectsClient.undeleteProjectAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the project (for example, `projects/415104041262`).
   *     <p>Required.
   */
  public final OperationFuture<Project, UndeleteProjectMetadata> undeleteProjectAsync(String name) {
    UndeleteProjectRequest request = UndeleteProjectRequest.newBuilder().setName(name).build();
    return undeleteProjectAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restores the project identified by the specified `name` (for example, `projects/415104041262`).
   * You can only use this method for a project that has a lifecycle state of [DELETE_REQUESTED]
   * [Projects.State.DELETE_REQUESTED]. After deletion starts, the project cannot be restored.
   *
   * <p>The caller must have `resourcemanager.projects.undelete` permission for this project.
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
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UndeleteProjectRequest request =
   *       UndeleteProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   Project response = projectsClient.undeleteProjectAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Project, UndeleteProjectMetadata> undeleteProjectAsync(
      UndeleteProjectRequest request) {
    return undeleteProjectOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code undeleteProjectAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}, and keep this client open until the operation completes.
   *
   * <p>Restores the project identified by the specified `name` (for example,
   * `projects/415104041262`). You can only use this method for a project that has a lifecycle state
   * of [DELETE_REQUESTED] [Projects.State.DELETE_REQUESTED]. After deletion starts, the project
   * cannot be restored.
   *
   * <p>The caller must have `resourcemanager.projects.undelete` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UndeleteProjectRequest request =
   *       UndeleteProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   OperationFuture<Project, UndeleteProjectMetadata> future =
   *       projectsClient.undeleteProjectOperationCallable().futureCall(request);
   *   // Do something.
   *   Project response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UndeleteProjectRequest, Project, UndeleteProjectMetadata>
      undeleteProjectOperationCallable() {
    return stub.undeleteProjectOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code undeleteProjectAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * ProjectsSettings}.
   *
   * <p>Restores the project identified by the specified `name` (for example,
   * `projects/415104041262`). You can only use this method for a project that has a lifecycle state
   * of [DELETE_REQUESTED] [Projects.State.DELETE_REQUESTED]. After deletion starts, the project
   * cannot be restored.
   *
   * <p>The caller must have `resourcemanager.projects.undelete` permission for this project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   UndeleteProjectRequest request =
   *       UndeleteProjectRequest.newBuilder()
   *           .setName(ProjectName.of("[PROJECT]").toString())
   *           .build();
   *   ApiFuture<Operation> future = projectsClient.undeleteProjectCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UndeleteProjectRequest, Operation> undeleteProjectCallable() {
    return stub.undeleteProjectCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123. Permission is denied if the policy or the
   * resource do not exist.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ResourceName resource = ProjectName.of("[PROJECT]");
   *   Policy response = projectsClient.getIamPolicy(resource);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy is being requested. See the
   *     operation documentation for the appropriate value for this field.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy getIamPolicy(@Nullable ResourceName resource) {
    GetIamPolicyRequest request =
        GetIamPolicyRequest.newBuilder()
            .setResource(resource == null ? null : resource.toString())
            .build();
    return getIamPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123. Permission is denied if the policy or the
   * resource do not exist.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String resource = FolderName.of("[FOLDER]").toString();
   *   Policy response = projectsClient.getIamPolicy(resource);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy is being requested. See the
   *     operation documentation for the appropriate value for this field.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy getIamPolicy(String resource) {
    GetIamPolicyRequest request = GetIamPolicyRequest.newBuilder().setResource(resource).build();
    return getIamPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123. Permission is denied if the policy or the
   * resource do not exist.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = projectsClient.getIamPolicy(request);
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
   * or timeouts</a> through {@link ProjectsSettings}.
   *
   * <p>Returns the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123. Permission is denied if the policy or the
   * resource do not exist.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = projectsClient.getIamPolicyCallable().futureCall(request);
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
   * Sets the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123.
   *
   * <p>CAUTION: This method will replace the existing policy, and cannot be used to append
   * additional IAM settings.
   *
   * <p>Note: Removing service accounts from policies or changing their roles can render services
   * completely inoperable. It is important to understand how the service account is being used
   * before removing or updating its roles.
   *
   * <p>The following constraints apply when using `setIamPolicy()`:
   *
   * <p>+ Project does not support `allUsers` and `allAuthenticatedUsers` as `members` in a
   * `Binding` of a `Policy`.
   *
   * <p>+ The owner role can be granted to a `user`, `serviceAccount`, or a group that is part of an
   * organization. For example, group{@literal @}myownpersonaldomain.com could be added as an owner
   * to a project in the myownpersonaldomain.com organization, but not the examplepetstore.com
   * organization.
   *
   * <p>+ Service accounts can be made owners of a project directly without any restrictions.
   * However, to be added as an owner, a user must be invited using the Cloud Platform console and
   * must accept the invitation.
   *
   * <p>+ A user cannot be granted the owner role using `setIamPolicy()`. The user must be granted
   * the owner role using the Cloud Platform Console and must explicitly accept the invitation.
   *
   * <p>+ Invitations to grant the owner role cannot be sent using `setIamPolicy()`; they must be
   * sent only using the Cloud Platform Console.
   *
   * <p>+ If the project is not part of an organization, there must be at least one owner who has
   * accepted the Terms of Service (ToS) agreement in the policy. Calling `setIamPolicy()` to remove
   * the last ToS-accepted owner from the policy will fail. This restriction also applies to legacy
   * projects that no longer have owners who have accepted the ToS. Edits to IAM policies will be
   * rejected until the lack of a ToS-accepting owner is rectified. If the project is part of an
   * organization, you can remove all owners, potentially making the organization inaccessible.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ResourceName resource = ProjectName.of("[PROJECT]");
   *   Policy policy = Policy.newBuilder().build();
   *   Policy response = projectsClient.setIamPolicy(resource, policy);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy is being specified. See the
   *     operation documentation for the appropriate value for this field.
   * @param policy REQUIRED: The complete policy to be applied to the `resource`. The size of the
   *     policy is limited to a few 10s of KB. An empty policy is a valid policy but certain Cloud
   *     Platform services (such as Projects) might reject them.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy setIamPolicy(@Nullable ResourceName resource, Policy policy) {
    SetIamPolicyRequest request =
        SetIamPolicyRequest.newBuilder()
            .setResource(resource == null ? null : resource.toString())
            .setPolicy(policy)
            .build();
    return setIamPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Sets the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123.
   *
   * <p>CAUTION: This method will replace the existing policy, and cannot be used to append
   * additional IAM settings.
   *
   * <p>Note: Removing service accounts from policies or changing their roles can render services
   * completely inoperable. It is important to understand how the service account is being used
   * before removing or updating its roles.
   *
   * <p>The following constraints apply when using `setIamPolicy()`:
   *
   * <p>+ Project does not support `allUsers` and `allAuthenticatedUsers` as `members` in a
   * `Binding` of a `Policy`.
   *
   * <p>+ The owner role can be granted to a `user`, `serviceAccount`, or a group that is part of an
   * organization. For example, group{@literal @}myownpersonaldomain.com could be added as an owner
   * to a project in the myownpersonaldomain.com organization, but not the examplepetstore.com
   * organization.
   *
   * <p>+ Service accounts can be made owners of a project directly without any restrictions.
   * However, to be added as an owner, a user must be invited using the Cloud Platform console and
   * must accept the invitation.
   *
   * <p>+ A user cannot be granted the owner role using `setIamPolicy()`. The user must be granted
   * the owner role using the Cloud Platform Console and must explicitly accept the invitation.
   *
   * <p>+ Invitations to grant the owner role cannot be sent using `setIamPolicy()`; they must be
   * sent only using the Cloud Platform Console.
   *
   * <p>+ If the project is not part of an organization, there must be at least one owner who has
   * accepted the Terms of Service (ToS) agreement in the policy. Calling `setIamPolicy()` to remove
   * the last ToS-accepted owner from the policy will fail. This restriction also applies to legacy
   * projects that no longer have owners who have accepted the ToS. Edits to IAM policies will be
   * rejected until the lack of a ToS-accepting owner is rectified. If the project is part of an
   * organization, you can remove all owners, potentially making the organization inaccessible.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String resource = FolderName.of("[FOLDER]").toString();
   *   Policy policy = Policy.newBuilder().build();
   *   Policy response = projectsClient.setIamPolicy(resource, policy);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy is being specified. See the
   *     operation documentation for the appropriate value for this field.
   * @param policy REQUIRED: The complete policy to be applied to the `resource`. The size of the
   *     policy is limited to a few 10s of KB. An empty policy is a valid policy but certain Cloud
   *     Platform services (such as Projects) might reject them.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy setIamPolicy(String resource, Policy policy) {
    SetIamPolicyRequest request =
        SetIamPolicyRequest.newBuilder().setResource(resource).setPolicy(policy).build();
    return setIamPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Sets the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123.
   *
   * <p>CAUTION: This method will replace the existing policy, and cannot be used to append
   * additional IAM settings.
   *
   * <p>Note: Removing service accounts from policies or changing their roles can render services
   * completely inoperable. It is important to understand how the service account is being used
   * before removing or updating its roles.
   *
   * <p>The following constraints apply when using `setIamPolicy()`:
   *
   * <p>+ Project does not support `allUsers` and `allAuthenticatedUsers` as `members` in a
   * `Binding` of a `Policy`.
   *
   * <p>+ The owner role can be granted to a `user`, `serviceAccount`, or a group that is part of an
   * organization. For example, group{@literal @}myownpersonaldomain.com could be added as an owner
   * to a project in the myownpersonaldomain.com organization, but not the examplepetstore.com
   * organization.
   *
   * <p>+ Service accounts can be made owners of a project directly without any restrictions.
   * However, to be added as an owner, a user must be invited using the Cloud Platform console and
   * must accept the invitation.
   *
   * <p>+ A user cannot be granted the owner role using `setIamPolicy()`. The user must be granted
   * the owner role using the Cloud Platform Console and must explicitly accept the invitation.
   *
   * <p>+ Invitations to grant the owner role cannot be sent using `setIamPolicy()`; they must be
   * sent only using the Cloud Platform Console.
   *
   * <p>+ If the project is not part of an organization, there must be at least one owner who has
   * accepted the Terms of Service (ToS) agreement in the policy. Calling `setIamPolicy()` to remove
   * the last ToS-accepted owner from the policy will fail. This restriction also applies to legacy
   * projects that no longer have owners who have accepted the ToS. Edits to IAM policies will be
   * rejected until the lack of a ToS-accepting owner is rectified. If the project is part of an
   * organization, you can remove all owners, potentially making the organization inaccessible.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = projectsClient.setIamPolicy(request);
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
   * or timeouts</a> through {@link ProjectsSettings}.
   *
   * <p>Sets the IAM access control policy for the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123.
   *
   * <p>CAUTION: This method will replace the existing policy, and cannot be used to append
   * additional IAM settings.
   *
   * <p>Note: Removing service accounts from policies or changing their roles can render services
   * completely inoperable. It is important to understand how the service account is being used
   * before removing or updating its roles.
   *
   * <p>The following constraints apply when using `setIamPolicy()`:
   *
   * <p>+ Project does not support `allUsers` and `allAuthenticatedUsers` as `members` in a
   * `Binding` of a `Policy`.
   *
   * <p>+ The owner role can be granted to a `user`, `serviceAccount`, or a group that is part of an
   * organization. For example, group{@literal @}myownpersonaldomain.com could be added as an owner
   * to a project in the myownpersonaldomain.com organization, but not the examplepetstore.com
   * organization.
   *
   * <p>+ Service accounts can be made owners of a project directly without any restrictions.
   * However, to be added as an owner, a user must be invited using the Cloud Platform console and
   * must accept the invitation.
   *
   * <p>+ A user cannot be granted the owner role using `setIamPolicy()`. The user must be granted
   * the owner role using the Cloud Platform Console and must explicitly accept the invitation.
   *
   * <p>+ Invitations to grant the owner role cannot be sent using `setIamPolicy()`; they must be
   * sent only using the Cloud Platform Console.
   *
   * <p>+ If the project is not part of an organization, there must be at least one owner who has
   * accepted the Terms of Service (ToS) agreement in the policy. Calling `setIamPolicy()` to remove
   * the last ToS-accepted owner from the policy will fail. This restriction also applies to legacy
   * projects that no longer have owners who have accepted the ToS. Edits to IAM policies will be
   * rejected until the lack of a ToS-accepting owner is rectified. If the project is part of an
   * organization, you can remove all owners, potentially making the organization inaccessible.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = projectsClient.setIamPolicyCallable().futureCall(request);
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
   * Returns permissions that a caller has on the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123..
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   ResourceName resource = ProjectName.of("[PROJECT]");
   *   List<String> permissions = new ArrayList<>();
   *   TestIamPermissionsResponse response =
   *       projectsClient.testIamPermissions(resource, permissions);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy detail is being requested. See the
   *     operation documentation for the appropriate value for this field.
   * @param permissions The set of permissions to check for the `resource`. Permissions with
   *     wildcards (such as '&#42;' or 'storage.&#42;') are not allowed. For more information see
   *     [IAM Overview](https://cloud.google.com/iam/docs/overview#permissions).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final TestIamPermissionsResponse testIamPermissions(
      @Nullable ResourceName resource, List<String> permissions) {
    TestIamPermissionsRequest request =
        TestIamPermissionsRequest.newBuilder()
            .setResource(resource == null ? null : resource.toString())
            .addAllPermissions(permissions)
            .build();
    return testIamPermissions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns permissions that a caller has on the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123..
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   String resource = FolderName.of("[FOLDER]").toString();
   *   List<String> permissions = new ArrayList<>();
   *   TestIamPermissionsResponse response =
   *       projectsClient.testIamPermissions(resource, permissions);
   * }
   * }</pre>
   *
   * @param resource REQUIRED: The resource for which the policy detail is being requested. See the
   *     operation documentation for the appropriate value for this field.
   * @param permissions The set of permissions to check for the `resource`. Permissions with
   *     wildcards (such as '&#42;' or 'storage.&#42;') are not allowed. For more information see
   *     [IAM Overview](https://cloud.google.com/iam/docs/overview#permissions).
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final TestIamPermissionsResponse testIamPermissions(
      String resource, List<String> permissions) {
    TestIamPermissionsRequest request =
        TestIamPermissionsRequest.newBuilder()
            .setResource(resource)
            .addAllPermissions(permissions)
            .build();
    return testIamPermissions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns permissions that a caller has on the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123..
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response = projectsClient.testIamPermissions(request);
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
   * {@link ProjectsSettings}.
   *
   * <p>Returns permissions that a caller has on the specified project, in the format
   * `projects/{ProjectIdOrNumber}` e.g. projects/123..
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (ProjectsClient projectsClient = ProjectsClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(ProjectName.of("[PROJECT]").toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       projectsClient.testIamPermissionsCallable().futureCall(request);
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

  public static class ListProjectsPagedResponse
      extends AbstractPagedListResponse<
          ListProjectsRequest,
          ListProjectsResponse,
          Project,
          ListProjectsPage,
          ListProjectsFixedSizeCollection> {

    public static ApiFuture<ListProjectsPagedResponse> createAsync(
        PageContext<ListProjectsRequest, ListProjectsResponse, Project> context,
        ApiFuture<ListProjectsResponse> futureResponse) {
      ApiFuture<ListProjectsPage> futurePage =
          ListProjectsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListProjectsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListProjectsPagedResponse(ListProjectsPage page) {
      super(page, ListProjectsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListProjectsPage
      extends AbstractPage<ListProjectsRequest, ListProjectsResponse, Project, ListProjectsPage> {

    private ListProjectsPage(
        @Nullable PageContext<ListProjectsRequest, ListProjectsResponse, Project> context,
        @Nullable ListProjectsResponse response) {
      super(context, response);
    }

    private static ListProjectsPage createEmptyPage() {
      return new ListProjectsPage(null, null);
    }

    @Override
    protected ListProjectsPage createPage(
        @Nullable PageContext<ListProjectsRequest, ListProjectsResponse, Project> context,
        @Nullable ListProjectsResponse response) {
      return new ListProjectsPage(context, response);
    }

    @Override
    public ApiFuture<ListProjectsPage> createPageAsync(
        @Nullable PageContext<ListProjectsRequest, ListProjectsResponse, Project> context,
        ApiFuture<ListProjectsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListProjectsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListProjectsRequest,
          ListProjectsResponse,
          Project,
          ListProjectsPage,
          ListProjectsFixedSizeCollection> {

    private ListProjectsFixedSizeCollection(
        @Nullable List<ListProjectsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListProjectsFixedSizeCollection createEmptyCollection() {
      return new ListProjectsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListProjectsFixedSizeCollection createCollection(
        @Nullable List<ListProjectsPage> pages, int collectionSize) {
      return new ListProjectsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchProjectsPagedResponse
      extends AbstractPagedListResponse<
          SearchProjectsRequest,
          SearchProjectsResponse,
          Project,
          SearchProjectsPage,
          SearchProjectsFixedSizeCollection> {

    public static ApiFuture<SearchProjectsPagedResponse> createAsync(
        PageContext<SearchProjectsRequest, SearchProjectsResponse, Project> context,
        ApiFuture<SearchProjectsResponse> futureResponse) {
      ApiFuture<SearchProjectsPage> futurePage =
          SearchProjectsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchProjectsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchProjectsPagedResponse(SearchProjectsPage page) {
      super(page, SearchProjectsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchProjectsPage
      extends AbstractPage<
          SearchProjectsRequest, SearchProjectsResponse, Project, SearchProjectsPage> {

    private SearchProjectsPage(
        @Nullable PageContext<SearchProjectsRequest, SearchProjectsResponse, Project> context,
        @Nullable SearchProjectsResponse response) {
      super(context, response);
    }

    private static SearchProjectsPage createEmptyPage() {
      return new SearchProjectsPage(null, null);
    }

    @Override
    protected SearchProjectsPage createPage(
        @Nullable PageContext<SearchProjectsRequest, SearchProjectsResponse, Project> context,
        @Nullable SearchProjectsResponse response) {
      return new SearchProjectsPage(context, response);
    }

    @Override
    public ApiFuture<SearchProjectsPage> createPageAsync(
        @Nullable PageContext<SearchProjectsRequest, SearchProjectsResponse, Project> context,
        ApiFuture<SearchProjectsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchProjectsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchProjectsRequest,
          SearchProjectsResponse,
          Project,
          SearchProjectsPage,
          SearchProjectsFixedSizeCollection> {

    private SearchProjectsFixedSizeCollection(
        @Nullable List<SearchProjectsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchProjectsFixedSizeCollection createEmptyCollection() {
      return new SearchProjectsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchProjectsFixedSizeCollection createCollection(
        @Nullable List<SearchProjectsPage> pages, int collectionSize) {
      return new SearchProjectsFixedSizeCollection(pages, collectionSize);
    }
  }
}

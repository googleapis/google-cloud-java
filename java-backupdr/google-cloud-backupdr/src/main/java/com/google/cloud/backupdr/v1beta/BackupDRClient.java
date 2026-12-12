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

package com.google.cloud.backupdr.v1beta;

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
import com.google.cloud.backupdr.v1beta.stub.BackupDRStub;
import com.google.cloud.backupdr.v1beta.stub.BackupDRStubSettings;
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
 * Service Description: The BackupDR Service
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
 * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
 *   ManagementServerName name =
 *       ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]");
 *   ManagementServer response = backupDRClient.getManagementServer(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the BackupDRClient object to clean up resources such as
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
 *      <td><p> ListManagementServers</td>
 *      <td><p> Lists ManagementServers in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listManagementServers(ListManagementServersRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listManagementServers(LocationName parent)
 *           <li><p> listManagementServers(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listManagementServersPagedCallable()
 *           <li><p> listManagementServersCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetManagementServer</td>
 *      <td><p> Gets details of a single ManagementServer.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getManagementServer(GetManagementServerRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getManagementServer(ManagementServerName name)
 *           <li><p> getManagementServer(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getManagementServerCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateManagementServer</td>
 *      <td><p> Creates a new ManagementServer in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createManagementServerAsync(CreateManagementServerRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createManagementServerAsync(LocationName parent, ManagementServer managementServer, String managementServerId)
 *           <li><p> createManagementServerAsync(String parent, ManagementServer managementServer, String managementServerId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createManagementServerOperationCallable()
 *           <li><p> createManagementServerCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteManagementServer</td>
 *      <td><p> Deletes a single ManagementServer.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteManagementServerAsync(DeleteManagementServerRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteManagementServerAsync(ManagementServerName name)
 *           <li><p> deleteManagementServerAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteManagementServerOperationCallable()
 *           <li><p> deleteManagementServerCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateRestoreTemplate</td>
 *      <td><p> Creates a new RestoreTemplate in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createRestoreTemplateAsync(CreateRestoreTemplateRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createRestoreTemplateAsync(LocationName parent, RestoreTemplate restoreTemplate, String restoreTemplateId)
 *           <li><p> createRestoreTemplateAsync(String parent, RestoreTemplate restoreTemplate, String restoreTemplateId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createRestoreTemplateOperationCallable()
 *           <li><p> createRestoreTemplateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetRestoreTemplate</td>
 *      <td><p> Gets details of a RestoreTemplate.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getRestoreTemplate(GetRestoreTemplateRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getRestoreTemplate(RestoreTemplateName name)
 *           <li><p> getRestoreTemplate(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getRestoreTemplateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListRestoreTemplates</td>
 *      <td><p> Lists RestoreTemplates in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listRestoreTemplates(ListRestoreTemplatesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listRestoreTemplates(LocationName parent)
 *           <li><p> listRestoreTemplates(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listRestoreTemplatesPagedCallable()
 *           <li><p> listRestoreTemplatesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateRestoreTemplate</td>
 *      <td><p> Updates the settings of a RestoreTemplate.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateRestoreTemplateAsync(UpdateRestoreTemplateRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateRestoreTemplateAsync(RestoreTemplate restoreTemplate, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateRestoreTemplateOperationCallable()
 *           <li><p> updateRestoreTemplateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteRestoreTemplate</td>
 *      <td><p> Deletes a RestoreTemplate.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteRestoreTemplateAsync(DeleteRestoreTemplateRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreTemplateAsync(RestoreTemplateName name)
 *           <li><p> deleteRestoreTemplateAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreTemplateOperationCallable()
 *           <li><p> deleteRestoreTemplateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> RunRestoreTemplate</td>
 *      <td><p> Runs a RestoreTemplate.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> runRestoreTemplateAsync(RunRestoreTemplateRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> runRestoreTemplateAsync(RestoreTemplateName name)
 *           <li><p> runRestoreTemplateAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> runRestoreTemplateOperationCallable()
 *           <li><p> runRestoreTemplateCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetRestoreTemplateExecution</td>
 *      <td><p> Gets details of a RestoreTemplateExecution.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getRestoreTemplateExecution(GetRestoreTemplateExecutionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getRestoreTemplateExecution(RestoreTemplateExecutionName name)
 *           <li><p> getRestoreTemplateExecution(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getRestoreTemplateExecutionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListRestoreTemplateExecutions</td>
 *      <td><p> Lists RestoreTemplateExecutions in a given project, location and restore template.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listRestoreTemplateExecutions(ListRestoreTemplateExecutionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listRestoreTemplateExecutions(RestoreTemplateName parent)
 *           <li><p> listRestoreTemplateExecutions(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listRestoreTemplateExecutionsPagedCallable()
 *           <li><p> listRestoreTemplateExecutionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TriggerRestoreCleanup</td>
 *      <td><p> Triggers cleanup of restored resources created during execution.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> triggerRestoreCleanupAsync(TriggerRestoreCleanupRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> triggerRestoreCleanupAsync(RestoreTemplateExecutionName name)
 *           <li><p> triggerRestoreCleanupAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> triggerRestoreCleanupOperationCallable()
 *           <li><p> triggerRestoreCleanupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateRestoreVerificationPlan</td>
 *      <td><p> Creates a new RestoreVerificationPlan in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanAsync(CreateRestoreVerificationPlanRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanAsync(LocationName parent, RestoreVerificationPlan restoreVerificationPlan, String restoreVerificationPlanId)
 *           <li><p> createRestoreVerificationPlanAsync(String parent, RestoreVerificationPlan restoreVerificationPlan, String restoreVerificationPlanId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanOperationCallable()
 *           <li><p> createRestoreVerificationPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateRestoreVerificationPlanAssociation</td>
 *      <td><p> Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanAssociationAsync(CreateRestoreVerificationPlanAssociationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanAssociationAsync(RestoreVerificationPlanName parent, RestoreVerificationPlanAssociation restoreVerificationPlanAssociation, String restoreVerificationPlanAssociationId)
 *           <li><p> createRestoreVerificationPlanAssociationAsync(String parent, RestoreVerificationPlanAssociation restoreVerificationPlanAssociation, String restoreVerificationPlanAssociationId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createRestoreVerificationPlanAssociationOperationCallable()
 *           <li><p> createRestoreVerificationPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetRestoreVerificationPlanAssociation</td>
 *      <td><p> Gets details of a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlanAssociation(GetRestoreVerificationPlanAssociationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlanAssociation(RestoreVerificationPlanAssociationName name)
 *           <li><p> getRestoreVerificationPlanAssociation(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListRestoreVerificationPlanAssociations</td>
 *      <td><p> Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlanAssociations(ListRestoreVerificationPlanAssociationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlanAssociations(RestoreVerificationPlanName parent)
 *           <li><p> listRestoreVerificationPlanAssociations(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlanAssociationsPagedCallable()
 *           <li><p> listRestoreVerificationPlanAssociationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteRestoreVerificationPlanAssociation</td>
 *      <td><p> Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanAssociationAsync(DeleteRestoreVerificationPlanAssociationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanAssociationAsync(RestoreVerificationPlanAssociationName name)
 *           <li><p> deleteRestoreVerificationPlanAssociationAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanAssociationOperationCallable()
 *           <li><p> deleteRestoreVerificationPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TriggerRestoreVerification</td>
 *      <td><p> Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> triggerRestoreVerificationAsync(TriggerRestoreVerificationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> triggerRestoreVerificationAsync(RestoreVerificationPlanAssociationName name)
 *           <li><p> triggerRestoreVerificationAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> triggerRestoreVerificationOperationCallable()
 *           <li><p> triggerRestoreVerificationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetRestoreVerificationPlan</td>
 *      <td><p> Gets details of a single RestoreVerificationPlan. Returns the requested RestoreVerificationPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlan(GetRestoreVerificationPlanRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlan(RestoreVerificationPlanName name)
 *           <li><p> getRestoreVerificationPlan(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getRestoreVerificationPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListRestoreVerificationPlans</td>
 *      <td><p> Lists RestoreVerificationPlans in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlans(ListRestoreVerificationPlansRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlans(LocationName parent)
 *           <li><p> listRestoreVerificationPlans(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listRestoreVerificationPlansPagedCallable()
 *           <li><p> listRestoreVerificationPlansCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteRestoreVerificationPlan</td>
 *      <td><p> Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be deleted.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanAsync(DeleteRestoreVerificationPlanRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanAsync(RestoreVerificationPlanName name)
 *           <li><p> deleteRestoreVerificationPlanAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteRestoreVerificationPlanOperationCallable()
 *           <li><p> deleteRestoreVerificationPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateBackupVault</td>
 *      <td><p> Creates a new BackupVault in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createBackupVaultAsync(CreateBackupVaultRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createBackupVaultAsync(LocationName parent, BackupVault backupVault, String backupVaultId)
 *           <li><p> createBackupVaultAsync(String parent, BackupVault backupVault, String backupVaultId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createBackupVaultOperationCallable()
 *           <li><p> createBackupVaultCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBackupVaults</td>
 *      <td><p> Lists BackupVaults in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBackupVaults(ListBackupVaultsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBackupVaults(LocationName parent)
 *           <li><p> listBackupVaults(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBackupVaultsPagedCallable()
 *           <li><p> listBackupVaultsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchUsableBackupVaults</td>
 *      <td><p> FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable BackupVault are the ones that user has backupdr.backupVaults.get permission.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchUsableBackupVaults(FetchUsableBackupVaultsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchUsableBackupVaults(LocationName parent)
 *           <li><p> fetchUsableBackupVaults(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchUsableBackupVaultsPagedCallable()
 *           <li><p> fetchUsableBackupVaultsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBackupVault</td>
 *      <td><p> Gets details of a BackupVault.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBackupVault(GetBackupVaultRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBackupVault(BackupVaultName name)
 *           <li><p> getBackupVault(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBackupVaultCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateBackupVault</td>
 *      <td><p> Updates the settings of a BackupVault.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateBackupVaultAsync(UpdateBackupVaultRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateBackupVaultAsync(BackupVault backupVault, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateBackupVaultOperationCallable()
 *           <li><p> updateBackupVaultCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteBackupVault</td>
 *      <td><p> Deletes a BackupVault.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteBackupVaultAsync(DeleteBackupVaultRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteBackupVaultAsync(BackupVaultName name)
 *           <li><p> deleteBackupVaultAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteBackupVaultOperationCallable()
 *           <li><p> deleteBackupVaultCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListDataSources</td>
 *      <td><p> Lists DataSources in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listDataSources(ListDataSourcesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listDataSources(BackupVaultName parent)
 *           <li><p> listDataSources(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listDataSourcesPagedCallable()
 *           <li><p> listDataSourcesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetDataSource</td>
 *      <td><p> Gets details of a DataSource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getDataSource(GetDataSourceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getDataSource(DataSourceName name)
 *           <li><p> getDataSource(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getDataSourceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateDataSource</td>
 *      <td><p> Updates the settings of a DataSource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateDataSourceAsync(UpdateDataSourceRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateDataSourceAsync(DataSource dataSource, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateDataSourceOperationCallable()
 *           <li><p> updateDataSourceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBackups</td>
 *      <td><p> Lists Backups in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBackups(ListBackupsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBackups(DataSourceName parent)
 *           <li><p> listBackups(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBackupsPagedCallable()
 *           <li><p> listBackupsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchBackupsForResourceType</td>
 *      <td><p> Fetch Backups for a given resource type.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchBackupsForResourceType(FetchBackupsForResourceTypeRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchBackupsForResourceType(DataSourceName parent, String resourceType)
 *           <li><p> fetchBackupsForResourceType(String parent, String resourceType)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchBackupsForResourceTypePagedCallable()
 *           <li><p> fetchBackupsForResourceTypeCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBackup</td>
 *      <td><p> Gets details of a Backup.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBackup(GetBackupRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBackup(BackupName name)
 *           <li><p> getBackup(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBackupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateBackup</td>
 *      <td><p> Updates the settings of a Backup.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateBackupAsync(UpdateBackupRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateBackupAsync(Backup backup, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateBackupOperationCallable()
 *           <li><p> updateBackupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteBackup</td>
 *      <td><p> Deletes a Backup.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteBackupAsync(DeleteBackupRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteBackupAsync(BackupName name)
 *           <li><p> deleteBackupAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteBackupOperationCallable()
 *           <li><p> deleteBackupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> RestoreBackup</td>
 *      <td><p> Restore from a Backup</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> restoreBackupAsync(RestoreBackupRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> restoreBackupAsync(BackupName name)
 *           <li><p> restoreBackupAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> restoreBackupOperationCallable()
 *           <li><p> restoreBackupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateBackupPlan</td>
 *      <td><p> Create a BackupPlan</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createBackupPlanAsync(CreateBackupPlanRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createBackupPlanAsync(LocationName parent, BackupPlan backupPlan, String backupPlanId)
 *           <li><p> createBackupPlanAsync(String parent, BackupPlan backupPlan, String backupPlanId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createBackupPlanOperationCallable()
 *           <li><p> createBackupPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateBackupPlan</td>
 *      <td><p> Update a BackupPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateBackupPlanAsync(UpdateBackupPlanRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateBackupPlanAsync(BackupPlan backupPlan, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateBackupPlanOperationCallable()
 *           <li><p> updateBackupPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBackupPlan</td>
 *      <td><p> Gets details of a single BackupPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBackupPlan(GetBackupPlanRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBackupPlan(BackupPlanName name)
 *           <li><p> getBackupPlan(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBackupPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBackupPlans</td>
 *      <td><p> Lists BackupPlans in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBackupPlans(ListBackupPlansRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBackupPlans(LocationName parent)
 *           <li><p> listBackupPlans(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBackupPlansPagedCallable()
 *           <li><p> listBackupPlansCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteBackupPlan</td>
 *      <td><p> Deletes a single BackupPlan.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanAsync(DeleteBackupPlanRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanAsync(BackupPlanName name)
 *           <li><p> deleteBackupPlanAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanOperationCallable()
 *           <li><p> deleteBackupPlanCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBackupPlanRevision</td>
 *      <td><p> Gets details of a single BackupPlanRevision.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBackupPlanRevision(GetBackupPlanRevisionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBackupPlanRevision(BackupPlanRevisionName name)
 *           <li><p> getBackupPlanRevision(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBackupPlanRevisionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBackupPlanRevisions</td>
 *      <td><p> Lists BackupPlanRevisions in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBackupPlanRevisions(ListBackupPlanRevisionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBackupPlanRevisions(BackupPlanName parent)
 *           <li><p> listBackupPlanRevisions(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBackupPlanRevisionsPagedCallable()
 *           <li><p> listBackupPlanRevisionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateBackupPlanAssociation</td>
 *      <td><p> Create a BackupPlanAssociation</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createBackupPlanAssociationAsync(CreateBackupPlanAssociationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createBackupPlanAssociationAsync(LocationName parent, BackupPlanAssociation backupPlanAssociation, String backupPlanAssociationId)
 *           <li><p> createBackupPlanAssociationAsync(String parent, BackupPlanAssociation backupPlanAssociation, String backupPlanAssociationId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createBackupPlanAssociationOperationCallable()
 *           <li><p> createBackupPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateBackupPlanAssociation</td>
 *      <td><p> Update a BackupPlanAssociation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateBackupPlanAssociationAsync(UpdateBackupPlanAssociationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateBackupPlanAssociationAsync(BackupPlanAssociation backupPlanAssociation, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateBackupPlanAssociationOperationCallable()
 *           <li><p> updateBackupPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBackupPlanAssociation</td>
 *      <td><p> Gets details of a single BackupPlanAssociation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBackupPlanAssociation(GetBackupPlanAssociationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBackupPlanAssociation(BackupPlanAssociationName name)
 *           <li><p> getBackupPlanAssociation(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBackupPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBackupPlanAssociations</td>
 *      <td><p> Lists BackupPlanAssociations in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBackupPlanAssociations(ListBackupPlanAssociationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBackupPlanAssociations(LocationName parent)
 *           <li><p> listBackupPlanAssociations(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBackupPlanAssociationsPagedCallable()
 *           <li><p> listBackupPlanAssociationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchBackupPlanAssociationsForResourceType</td>
 *      <td><p> List BackupPlanAssociations for a given resource type.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchBackupPlanAssociationsForResourceType(FetchBackupPlanAssociationsForResourceTypeRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchBackupPlanAssociationsForResourceType(LocationName parent, String resourceType)
 *           <li><p> fetchBackupPlanAssociationsForResourceType(String parent, String resourceType)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchBackupPlanAssociationsForResourceTypePagedCallable()
 *           <li><p> fetchBackupPlanAssociationsForResourceTypeCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteBackupPlanAssociation</td>
 *      <td><p> Deletes a single BackupPlanAssociation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanAssociationAsync(DeleteBackupPlanAssociationRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanAssociationAsync(BackupPlanAssociationName name)
 *           <li><p> deleteBackupPlanAssociationAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteBackupPlanAssociationOperationCallable()
 *           <li><p> deleteBackupPlanAssociationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TriggerBackup</td>
 *      <td><p> Triggers a new Backup.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> triggerBackupAsync(TriggerBackupRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> triggerBackupAsync(BackupPlanAssociationName name, String ruleId)
 *           <li><p> triggerBackupAsync(String name, String ruleId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> triggerBackupOperationCallable()
 *           <li><p> triggerBackupCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetDataSourceReference</td>
 *      <td><p> Gets details of a single DataSourceReference.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getDataSourceReference(GetDataSourceReferenceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getDataSourceReference(DataSourceReferenceName name)
 *           <li><p> getDataSourceReference(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getDataSourceReferenceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListDataSourceReferences</td>
 *      <td><p> Lists DataSourceReferences for a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listDataSourceReferences(ListDataSourceReferencesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listDataSourceReferences(LocationName parent)
 *           <li><p> listDataSourceReferences(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listDataSourceReferencesPagedCallable()
 *           <li><p> listDataSourceReferencesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> FetchDataSourceReferencesForResourceType</td>
 *      <td><p> Fetch DataSourceReferences for a given project, location and resource type.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> fetchDataSourceReferencesForResourceType(FetchDataSourceReferencesForResourceTypeRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> fetchDataSourceReferencesForResourceType(LocationName parent, String resourceType)
 *           <li><p> fetchDataSourceReferencesForResourceType(String parent, String resourceType)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> fetchDataSourceReferencesForResourceTypePagedCallable()
 *           <li><p> fetchDataSourceReferencesForResourceTypeCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> InitializeService</td>
 *      <td><p> Initializes the service related config for a project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> initializeServiceAsync(InitializeServiceRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> initializeServiceOperationCallable()
 *           <li><p> initializeServiceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAutoProtectionPolicy</td>
 *      <td><p> Creates a new AutoProtectionPolicy in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyAsync(CreateAutoProtectionPolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyAsync(LocationName parent, AutoProtectionPolicy autoProtectionPolicy, String autoProtectionPolicyId)
 *           <li><p> createAutoProtectionPolicyAsync(String parent, AutoProtectionPolicy autoProtectionPolicy, String autoProtectionPolicyId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyOperationCallable()
 *           <li><p> createAutoProtectionPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAutoProtectionPolicies</td>
 *      <td><p> Lists AutoProtectionPolicies for a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPolicies(ListAutoProtectionPoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPolicies(LocationName parent)
 *           <li><p> listAutoProtectionPolicies(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPoliciesPagedCallable()
 *           <li><p> listAutoProtectionPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAutoProtectionPolicy</td>
 *      <td><p> Gets details of a single AutoProtectionPolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicy(GetAutoProtectionPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicy(AutoProtectionPolicyName name)
 *           <li><p> getAutoProtectionPolicy(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAutoProtectionPolicy</td>
 *      <td><p> Updates the parameters of a single AutoProtectionPolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAutoProtectionPolicyAsync(UpdateAutoProtectionPolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> updateAutoProtectionPolicyAsync(AutoProtectionPolicy autoProtectionPolicy, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAutoProtectionPolicyOperationCallable()
 *           <li><p> updateAutoProtectionPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteAutoProtectionPolicy</td>
 *      <td><p> Deletes a single AutoProtectionPolicy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteAutoProtectionPolicyAsync(DeleteAutoProtectionPolicyRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteAutoProtectionPolicyAsync(AutoProtectionPolicyName name)
 *           <li><p> deleteAutoProtectionPolicyAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteAutoProtectionPolicyOperationCallable()
 *           <li><p> deleteAutoProtectionPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateAutoProtectionPolicyBinding</td>
 *      <td><p> Creates a new AutoProtectionPolicyBinding in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyBindingAsync(CreateAutoProtectionPolicyBindingRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyBindingAsync(AutoProtectionPolicyName parent, AutoProtectionPolicyBinding autoProtectionPolicyBinding, String autoProtectionPolicyBindingId)
 *           <li><p> createAutoProtectionPolicyBindingAsync(String parent, AutoProtectionPolicyBinding autoProtectionPolicyBinding, String autoProtectionPolicyBindingId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAutoProtectionPolicyBindingOperationCallable()
 *           <li><p> createAutoProtectionPolicyBindingCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAutoProtectionPolicyBinding</td>
 *      <td><p> Returns the auto protection policy binding read from the CCFE tables.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicyBinding(GetAutoProtectionPolicyBindingRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicyBinding(AutoProtectionPolicyBindingName name)
 *           <li><p> getAutoProtectionPolicyBinding(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAutoProtectionPolicyBindingCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAutoProtectionPolicyBindings</td>
 *      <td><p> Returns the auto protection policy bindings read from the CCFE tables.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPolicyBindings(ListAutoProtectionPolicyBindingsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPolicyBindings(AutoProtectionPolicyName parent)
 *           <li><p> listAutoProtectionPolicyBindings(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAutoProtectionPolicyBindingsPagedCallable()
 *           <li><p> listAutoProtectionPolicyBindingsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAppliedAutoProtectionPolicies</td>
 *      <td><p> Lists AppliedAutoProtectionPolicies in a given project and location.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAppliedAutoProtectionPolicies(ListAppliedAutoProtectionPoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAppliedAutoProtectionPolicies(LocationName parent)
 *           <li><p> listAppliedAutoProtectionPolicies(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAppliedAutoProtectionPoliciesPagedCallable()
 *           <li><p> listAppliedAutoProtectionPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> InitiateDeleteAutoProtectionPolicyBinding</td>
 *      <td><p> InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> initiateDeleteAutoProtectionPolicyBindingAsync(InitiateDeleteAutoProtectionPolicyBindingRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> initiateDeleteAutoProtectionPolicyBindingAsync(AutoProtectionPolicyBindingName name)
 *           <li><p> initiateDeleteAutoProtectionPolicyBindingAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> initiateDeleteAutoProtectionPolicyBindingOperationCallable()
 *           <li><p> initiateDeleteAutoProtectionPolicyBindingCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBindingMatchingResource</td>
 *      <td><p> Gets details of a single Binding Matching Resource.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBindingMatchingResource(GetBindingMatchingResourceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBindingMatchingResource(BindingMatchingResourceName name)
 *           <li><p> getBindingMatchingResource(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBindingMatchingResourceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBindingMatchingResources</td>
 *      <td><p> Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBindingMatchingResources(ListBindingMatchingResourcesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBindingMatchingResources(AutoProtectionPolicyBindingName parent)
 *           <li><p> listBindingMatchingResources(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBindingMatchingResourcesPagedCallable()
 *           <li><p> listBindingMatchingResourcesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListLocations</td>
 *      <td><p> Lists information about the supported locations for this service.
 * <p> This method lists locations based on the resource scope provided inthe [ListLocationsRequest.name][google.cloud.location.ListLocationsRequest.name] field: &#42;&#42;&#42;Global locations&#42;&#42;: If `name` is empty, the method lists thepublic locations available to all projects. &#42; &#42;&#42;Project-specificlocations&#42;&#42;: If `name` follows the format`projects/{project}`, the method lists locations visible to thatspecific project. This includes public, private, or otherproject-specific locations enabled for the project.
 * <p> For gRPC and client library implementations, the resource name ispassed as the `name` field. For direct service calls, the resourcename isincorporated into the request path based on the specific serviceimplementation and version.</td>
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
 * <p>This class can be customized by passing in a custom instance of BackupDRSettings to create().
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
 * BackupDRSettings backupDRSettings =
 *     BackupDRSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * BackupDRClient backupDRClient = BackupDRClient.create(backupDRSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * backupDRClient.close();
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
 * BackupDRSettings backupDRSettings =
 *     BackupDRSettings.newBuilder().setEndpoint(myEndpoint).build();
 * BackupDRClient backupDRClient = BackupDRClient.create(backupDRSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * backupDRClient.close();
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
 * BackupDRSettings backupDRSettings = BackupDRSettings.newHttpJsonBuilder().build();
 * BackupDRClient backupDRClient = BackupDRClient.create(backupDRSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * backupDRClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class BackupDRClient implements BackgroundResource {
  private final @Nullable BackupDRSettings settings;
  private final BackupDRStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of BackupDRClient with default settings. */
  public static final BackupDRClient create() throws IOException {
    return create(BackupDRSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of BackupDRClient, using the given settings. The channels are created
   * based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final BackupDRClient create(BackupDRSettings settings) throws IOException {
    return new BackupDRClient(settings);
  }

  /**
   * Constructs an instance of BackupDRClient, using the given stub for making calls. This is for
   * advanced usage - prefer using create(BackupDRSettings).
   */
  public static final BackupDRClient create(BackupDRStub stub) {
    return new BackupDRClient(stub);
  }

  /**
   * Constructs an instance of BackupDRClient, using the given settings. This is protected so that
   * it is easy to make a subclass, but otherwise, the static factory methods should be preferred.
   */
  protected BackupDRClient(BackupDRSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((BackupDRStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected BackupDRClient(BackupDRStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable BackupDRSettings getSettings() {
    return settings;
  }

  public BackupDRStub getStub() {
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
   * Lists ManagementServers in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (ManagementServer element : backupDRClient.listManagementServers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve management servers
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve management servers for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListManagementServersPagedResponse listManagementServers(
      @Nullable LocationName parent) {
    ListManagementServersRequest request =
        ListManagementServersRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listManagementServers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists ManagementServers in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (ManagementServer element : backupDRClient.listManagementServers(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve management servers
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve management servers for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListManagementServersPagedResponse listManagementServers(String parent) {
    ListManagementServersRequest request =
        ListManagementServersRequest.newBuilder().setParent(parent).build();
    return listManagementServers(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists ManagementServers in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListManagementServersRequest request =
   *       ListManagementServersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (ManagementServer element : backupDRClient.listManagementServers(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListManagementServersPagedResponse listManagementServers(
      ListManagementServersRequest request) {
    return listManagementServersPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists ManagementServers in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListManagementServersRequest request =
   *       ListManagementServersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<ManagementServer> future =
   *       backupDRClient.listManagementServersPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ManagementServer element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListManagementServersRequest, ListManagementServersPagedResponse>
      listManagementServersPagedCallable() {
    return stub.listManagementServersPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listManagementServers(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists ManagementServers in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListManagementServersRequest request =
   *       ListManagementServersRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListManagementServersResponse response =
   *         backupDRClient.listManagementServersCallable().call(request);
   *     for (ManagementServer element : response.getManagementServersList()) {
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
  public final UnaryCallable<ListManagementServersRequest, ListManagementServersResponse>
      listManagementServersCallable() {
    return stub.listManagementServersCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ManagementServerName name =
   *       ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]");
   *   ManagementServer response = backupDRClient.getManagementServer(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the management server resource name, in the format
   *     'projects/{project_id}/locations/{location}/managementServers/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ManagementServer getManagementServer(@Nullable ManagementServerName name) {
    GetManagementServerRequest request =
        GetManagementServerRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getManagementServer(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]").toString();
   *   ManagementServer response = backupDRClient.getManagementServer(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the management server resource name, in the format
   *     'projects/{project_id}/locations/{location}/managementServers/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ManagementServer getManagementServer(String name) {
    GetManagementServerRequest request =
        GetManagementServerRequest.newBuilder().setName(name).build();
    return getManagementServer(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetManagementServerRequest request =
   *       GetManagementServerRequest.newBuilder()
   *           .setName(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .build();
   *   ManagementServer response = backupDRClient.getManagementServer(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ManagementServer getManagementServer(GetManagementServerRequest request) {
    return getManagementServerCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getManagementServer(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetManagementServerRequest request =
   *       GetManagementServerRequest.newBuilder()
   *           .setName(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .build();
   *   ApiFuture<ManagementServer> future =
   *       backupDRClient.getManagementServerCallable().futureCall(request);
   *   // Do something.
   *   ManagementServer response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetManagementServerRequest, ManagementServer>
      getManagementServerCallable() {
    return stub.getManagementServerCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new ManagementServer in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   ManagementServer managementServer = ManagementServer.newBuilder().build();
   *   String managementServerId = "managementServerId-1229628127";
   *   ManagementServer response =
   *       backupDRClient
   *           .createManagementServerAsync(parent, managementServer, managementServerId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The management server project and location in the format
   *     'projects/{project_id}/locations/{location}'. In Google Cloud Backup and DR locations map
   *     to Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param managementServer Required. A [management server
   *     resource][google.cloud.backupdr.v1.ManagementServer]
   * @param managementServerId Required. The name of the management server to create. The name must
   *     be unique for the specified project and location.
   */
  public final OperationFuture<ManagementServer, OperationMetadata> createManagementServerAsync(
      @Nullable LocationName parent, ManagementServer managementServer, String managementServerId) {
    CreateManagementServerRequest request =
        CreateManagementServerRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setManagementServer(managementServer)
            .setManagementServerId(managementServerId)
            .build();
    return createManagementServerAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new ManagementServer in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   ManagementServer managementServer = ManagementServer.newBuilder().build();
   *   String managementServerId = "managementServerId-1229628127";
   *   ManagementServer response =
   *       backupDRClient
   *           .createManagementServerAsync(parent, managementServer, managementServerId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The management server project and location in the format
   *     'projects/{project_id}/locations/{location}'. In Google Cloud Backup and DR locations map
   *     to Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param managementServer Required. A [management server
   *     resource][google.cloud.backupdr.v1.ManagementServer]
   * @param managementServerId Required. The name of the management server to create. The name must
   *     be unique for the specified project and location.
   */
  public final OperationFuture<ManagementServer, OperationMetadata> createManagementServerAsync(
      String parent, ManagementServer managementServer, String managementServerId) {
    CreateManagementServerRequest request =
        CreateManagementServerRequest.newBuilder()
            .setParent(parent)
            .setManagementServer(managementServer)
            .setManagementServerId(managementServerId)
            .build();
    return createManagementServerAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new ManagementServer in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateManagementServerRequest request =
   *       CreateManagementServerRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setManagementServerId("managementServerId-1229628127")
   *           .setManagementServer(ManagementServer.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ManagementServer response = backupDRClient.createManagementServerAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<ManagementServer, OperationMetadata> createManagementServerAsync(
      CreateManagementServerRequest request) {
    return createManagementServerOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createManagementServerAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new ManagementServer in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateManagementServerRequest request =
   *       CreateManagementServerRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setManagementServerId("managementServerId-1229628127")
   *           .setManagementServer(ManagementServer.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<ManagementServer, OperationMetadata> future =
   *       backupDRClient.createManagementServerOperationCallable().futureCall(request);
   *   // Do something.
   *   ManagementServer response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateManagementServerRequest, ManagementServer, OperationMetadata>
      createManagementServerOperationCallable() {
    return stub.createManagementServerOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createManagementServerAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new ManagementServer in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateManagementServerRequest request =
   *       CreateManagementServerRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setManagementServerId("managementServerId-1229628127")
   *           .setManagementServer(ManagementServer.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createManagementServerCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateManagementServerRequest, Operation>
      createManagementServerCallable() {
    return stub.createManagementServerCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single ManagementServer.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ManagementServerName name =
   *       ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]");
   *   backupDRClient.deleteManagementServerAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteManagementServerAsync(
      @Nullable ManagementServerName name) {
    DeleteManagementServerRequest request =
        DeleteManagementServerRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteManagementServerAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single ManagementServer.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]").toString();
   *   backupDRClient.deleteManagementServerAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource
   */
  public final OperationFuture<Empty, OperationMetadata> deleteManagementServerAsync(String name) {
    DeleteManagementServerRequest request =
        DeleteManagementServerRequest.newBuilder().setName(name).build();
    return deleteManagementServerAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single ManagementServer.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteManagementServerRequest request =
   *       DeleteManagementServerRequest.newBuilder()
   *           .setName(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   backupDRClient.deleteManagementServerAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteManagementServerAsync(
      DeleteManagementServerRequest request) {
    return deleteManagementServerOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteManagementServerAsync(...)} on this client, configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteManagementServerRequest request =
   *       DeleteManagementServerRequest.newBuilder()
   *           .setName(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteManagementServerOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteManagementServerRequest, Empty, OperationMetadata>
      deleteManagementServerOperationCallable() {
    return stub.deleteManagementServerOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteManagementServerAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single ManagementServer.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteManagementServerRequest request =
   *       DeleteManagementServerRequest.newBuilder()
   *           .setName(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteManagementServerCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteManagementServerRequest, Operation>
      deleteManagementServerCallable() {
    return stub.deleteManagementServerCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreTemplate in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   RestoreTemplate restoreTemplate = RestoreTemplate.newBuilder().build();
   *   String restoreTemplateId = "restoreTemplateId-84741021";
   *   RestoreTemplate response =
   *       backupDRClient
   *           .createRestoreTemplateAsync(parent, restoreTemplate, restoreTemplateId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The restore template project and location in the format
   *     'projects/{project_id}/locations/{location}'.
   * @param restoreTemplate Required. A RestoreTemplate resource.
   * @param restoreTemplateId Required. The ID of the restore template to create. The ID must be
   *     unique for the specified project and location.
   */
  public final OperationFuture<RestoreTemplate, OperationMetadata> createRestoreTemplateAsync(
      @Nullable LocationName parent, RestoreTemplate restoreTemplate, String restoreTemplateId) {
    CreateRestoreTemplateRequest request =
        CreateRestoreTemplateRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setRestoreTemplate(restoreTemplate)
            .setRestoreTemplateId(restoreTemplateId)
            .build();
    return createRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreTemplate in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   RestoreTemplate restoreTemplate = RestoreTemplate.newBuilder().build();
   *   String restoreTemplateId = "restoreTemplateId-84741021";
   *   RestoreTemplate response =
   *       backupDRClient
   *           .createRestoreTemplateAsync(parent, restoreTemplate, restoreTemplateId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The restore template project and location in the format
   *     'projects/{project_id}/locations/{location}'.
   * @param restoreTemplate Required. A RestoreTemplate resource.
   * @param restoreTemplateId Required. The ID of the restore template to create. The ID must be
   *     unique for the specified project and location.
   */
  public final OperationFuture<RestoreTemplate, OperationMetadata> createRestoreTemplateAsync(
      String parent, RestoreTemplate restoreTemplate, String restoreTemplateId) {
    CreateRestoreTemplateRequest request =
        CreateRestoreTemplateRequest.newBuilder()
            .setParent(parent)
            .setRestoreTemplate(restoreTemplate)
            .setRestoreTemplateId(restoreTemplateId)
            .build();
    return createRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreTemplate in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreTemplateRequest request =
   *       CreateRestoreTemplateRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreTemplateId("restoreTemplateId-84741021")
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   RestoreTemplate response = backupDRClient.createRestoreTemplateAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreTemplate, OperationMetadata> createRestoreTemplateAsync(
      CreateRestoreTemplateRequest request) {
    return createRestoreTemplateOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createRestoreTemplateAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new RestoreTemplate in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreTemplateRequest request =
   *       CreateRestoreTemplateRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreTemplateId("restoreTemplateId-84741021")
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<RestoreTemplate, OperationMetadata> future =
   *       backupDRClient.createRestoreTemplateOperationCallable().futureCall(request);
   *   // Do something.
   *   RestoreTemplate response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      createRestoreTemplateOperationCallable() {
    return stub.createRestoreTemplateOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createRestoreTemplateAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new RestoreTemplate in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreTemplateRequest request =
   *       CreateRestoreTemplateRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreTemplateId("restoreTemplateId-84741021")
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createRestoreTemplateCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateRestoreTemplateRequest, Operation>
      createRestoreTemplateCallable() {
    return stub.createRestoreTemplateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateName name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]");
   *   RestoreTemplate response = backupDRClient.getRestoreTemplate(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to retrieve. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplate getRestoreTemplate(@Nullable RestoreTemplateName name) {
    GetRestoreTemplateRequest request =
        GetRestoreTemplateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getRestoreTemplate(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]").toString();
   *   RestoreTemplate response = backupDRClient.getRestoreTemplate(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to retrieve. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplate getRestoreTemplate(String name) {
    GetRestoreTemplateRequest request =
        GetRestoreTemplateRequest.newBuilder().setName(name).build();
    return getRestoreTemplate(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreTemplateRequest request =
   *       GetRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .build();
   *   RestoreTemplate response = backupDRClient.getRestoreTemplate(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplate getRestoreTemplate(GetRestoreTemplateRequest request) {
    return getRestoreTemplateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getRestoreTemplate(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreTemplateRequest request =
   *       GetRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .build();
   *   ApiFuture<RestoreTemplate> future =
   *       backupDRClient.getRestoreTemplateCallable().futureCall(request);
   *   // Do something.
   *   RestoreTemplate response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetRestoreTemplateRequest, RestoreTemplate>
      getRestoreTemplateCallable() {
    return stub.getRestoreTemplateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplates in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (RestoreTemplate element : backupDRClient.listRestoreTemplates(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location from which to list the restore templates.
   *     Format: `projects/{project}/locations/{location}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplatesPagedResponse listRestoreTemplates(
      @Nullable LocationName parent) {
    ListRestoreTemplatesRequest request =
        ListRestoreTemplatesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listRestoreTemplates(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplates in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (RestoreTemplate element : backupDRClient.listRestoreTemplates(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location from which to list the restore templates.
   *     Format: `projects/{project}/locations/{location}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplatesPagedResponse listRestoreTemplates(String parent) {
    ListRestoreTemplatesRequest request =
        ListRestoreTemplatesRequest.newBuilder().setParent(parent).build();
    return listRestoreTemplates(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplates in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplatesRequest request =
   *       ListRestoreTemplatesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (RestoreTemplate element : backupDRClient.listRestoreTemplates(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplatesPagedResponse listRestoreTemplates(
      ListRestoreTemplatesRequest request) {
    return listRestoreTemplatesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplates in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplatesRequest request =
   *       ListRestoreTemplatesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<RestoreTemplate> future =
   *       backupDRClient.listRestoreTemplatesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (RestoreTemplate element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListRestoreTemplatesRequest, ListRestoreTemplatesPagedResponse>
      listRestoreTemplatesPagedCallable() {
    return stub.listRestoreTemplatesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listRestoreTemplates(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists RestoreTemplates in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplatesRequest request =
   *       ListRestoreTemplatesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListRestoreTemplatesResponse response =
   *         backupDRClient.listRestoreTemplatesCallable().call(request);
   *     for (RestoreTemplate element : response.getRestoreTemplatesList()) {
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
  public final UnaryCallable<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse>
      listRestoreTemplatesCallable() {
    return stub.listRestoreTemplatesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplate restoreTemplate = RestoreTemplate.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   RestoreTemplate response =
   *       backupDRClient.updateRestoreTemplateAsync(restoreTemplate, updateMask).get();
   * }
   * }</pre>
   *
   * @param restoreTemplate Required. The restore template to update.
   * @param updateMask Optional. The list of fields to update. Field mask is used to specify the
   *     fields to be overwritten in the RestoreTemplate resource by the update. The fields
   *     specified in the update_mask are relative to the resource, not the full request. A field
   *     will be overwritten if it is in the mask.
   */
  public final OperationFuture<RestoreTemplate, OperationMetadata> updateRestoreTemplateAsync(
      RestoreTemplate restoreTemplate, FieldMask updateMask) {
    UpdateRestoreTemplateRequest request =
        UpdateRestoreTemplateRequest.newBuilder()
            .setRestoreTemplate(restoreTemplate)
            .setUpdateMask(updateMask)
            .build();
    return updateRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateRestoreTemplateRequest request =
   *       UpdateRestoreTemplateRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   RestoreTemplate response = backupDRClient.updateRestoreTemplateAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreTemplate, OperationMetadata> updateRestoreTemplateAsync(
      UpdateRestoreTemplateRequest request) {
    return updateRestoreTemplateOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateRestoreTemplateAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the settings of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateRestoreTemplateRequest request =
   *       UpdateRestoreTemplateRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<RestoreTemplate, OperationMetadata> future =
   *       backupDRClient.updateRestoreTemplateOperationCallable().futureCall(request);
   *   // Do something.
   *   RestoreTemplate response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateRestoreTemplateRequest, RestoreTemplate, OperationMetadata>
      updateRestoreTemplateOperationCallable() {
    return stub.updateRestoreTemplateOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateRestoreTemplateAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Updates the settings of a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateRestoreTemplateRequest request =
   *       UpdateRestoreTemplateRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRestoreTemplate(RestoreTemplate.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.updateRestoreTemplateCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateRestoreTemplateRequest, Operation>
      updateRestoreTemplateCallable() {
    return stub.updateRestoreTemplateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateName name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]");
   *   backupDRClient.deleteRestoreTemplateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to delete. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreTemplateAsync(
      @Nullable RestoreTemplateName name) {
    DeleteRestoreTemplateRequest request =
        DeleteRestoreTemplateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]").toString();
   *   backupDRClient.deleteRestoreTemplateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to delete. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreTemplateAsync(String name) {
    DeleteRestoreTemplateRequest request =
        DeleteRestoreTemplateRequest.newBuilder().setName(name).build();
    return deleteRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreTemplateRequest request =
   *       DeleteRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   backupDRClient.deleteRestoreTemplateAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreTemplateAsync(
      DeleteRestoreTemplateRequest request) {
    return deleteRestoreTemplateOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteRestoreTemplateAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreTemplateRequest request =
   *       DeleteRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteRestoreTemplateOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteRestoreTemplateRequest, Empty, OperationMetadata>
      deleteRestoreTemplateOperationCallable() {
    return stub.deleteRestoreTemplateOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteRestoreTemplateAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreTemplateRequest request =
   *       DeleteRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteRestoreTemplateCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteRestoreTemplateRequest, Operation>
      deleteRestoreTemplateCallable() {
    return stub.deleteRestoreTemplateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Runs a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateName name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]");
   *   RunRestoreTemplateResponse response = backupDRClient.runRestoreTemplateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to run. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   */
  public final OperationFuture<RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateAsync(@Nullable RestoreTemplateName name) {
    RunRestoreTemplateRequest request =
        RunRestoreTemplateRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return runRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Runs a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]").toString();
   *   RunRestoreTemplateResponse response = backupDRClient.runRestoreTemplateAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template to run. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}'
   */
  public final OperationFuture<RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateAsync(String name) {
    RunRestoreTemplateRequest request =
        RunRestoreTemplateRequest.newBuilder().setName(name).build();
    return runRestoreTemplateAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Runs a RestoreTemplate.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RunRestoreTemplateRequest request =
   *       RunRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setBackup(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   RunRestoreTemplateResponse response = backupDRClient.runRestoreTemplateAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateAsync(RunRestoreTemplateRequest request) {
    return runRestoreTemplateOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code runRestoreTemplateAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Runs a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RunRestoreTemplateRequest request =
   *       RunRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setBackup(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<RunRestoreTemplateResponse, OperationMetadata> future =
   *       backupDRClient.runRestoreTemplateOperationCallable().futureCall(request);
   *   // Do something.
   *   RunRestoreTemplateResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          RunRestoreTemplateRequest, RunRestoreTemplateResponse, OperationMetadata>
      runRestoreTemplateOperationCallable() {
    return stub.runRestoreTemplateOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code runRestoreTemplateAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Runs a RestoreTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RunRestoreTemplateRequest request =
   *       RunRestoreTemplateRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setBackup(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.runRestoreTemplateCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<RunRestoreTemplateRequest, Operation> runRestoreTemplateCallable() {
    return stub.runRestoreTemplateCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplateExecution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateExecutionName name =
   *       RestoreTemplateExecutionName.of(
   *           "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]");
   *   RestoreTemplateExecution response = backupDRClient.getRestoreTemplateExecution(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template execution to retrieve. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}/executions/{execution_id}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplateExecution getRestoreTemplateExecution(
      @Nullable RestoreTemplateExecutionName name) {
    GetRestoreTemplateExecutionRequest request =
        GetRestoreTemplateExecutionRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getRestoreTemplateExecution(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplateExecution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreTemplateExecutionName.of(
   *               "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *           .toString();
   *   RestoreTemplateExecution response = backupDRClient.getRestoreTemplateExecution(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the restore template execution to retrieve. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}/executions/{execution_id}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplateExecution getRestoreTemplateExecution(String name) {
    GetRestoreTemplateExecutionRequest request =
        GetRestoreTemplateExecutionRequest.newBuilder().setName(name).build();
    return getRestoreTemplateExecution(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a RestoreTemplateExecution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreTemplateExecutionRequest request =
   *       GetRestoreTemplateExecutionRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateExecutionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *                   .toString())
   *           .build();
   *   RestoreTemplateExecution response = backupDRClient.getRestoreTemplateExecution(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreTemplateExecution getRestoreTemplateExecution(
      GetRestoreTemplateExecutionRequest request) {
    return getRestoreTemplateExecutionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getRestoreTemplateExecution(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a RestoreTemplateExecution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreTemplateExecutionRequest request =
   *       GetRestoreTemplateExecutionRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateExecutionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *                   .toString())
   *           .build();
   *   ApiFuture<RestoreTemplateExecution> future =
   *       backupDRClient.getRestoreTemplateExecutionCallable().futureCall(request);
   *   // Do something.
   *   RestoreTemplateExecution response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetRestoreTemplateExecutionRequest, RestoreTemplateExecution>
      getRestoreTemplateExecutionCallable() {
    return stub.getRestoreTemplateExecutionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplateExecutions in a given project, location and restore template.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateName parent =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]");
   *   for (RestoreTemplateExecution element :
   *       backupDRClient.listRestoreTemplateExecutions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project, location, and restore template for which to retrieve
   *     executions information. Format:
   *     `projects/{project}/locations/{location}/restoreTemplates/{restore_template}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplateExecutionsPagedResponse listRestoreTemplateExecutions(
      @Nullable RestoreTemplateName parent) {
    ListRestoreTemplateExecutionsRequest request =
        ListRestoreTemplateExecutionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listRestoreTemplateExecutions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplateExecutions in a given project, location and restore template.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]").toString();
   *   for (RestoreTemplateExecution element :
   *       backupDRClient.listRestoreTemplateExecutions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project, location, and restore template for which to retrieve
   *     executions information. Format:
   *     `projects/{project}/locations/{location}/restoreTemplates/{restore_template}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplateExecutionsPagedResponse listRestoreTemplateExecutions(
      String parent) {
    ListRestoreTemplateExecutionsRequest request =
        ListRestoreTemplateExecutionsRequest.newBuilder().setParent(parent).build();
    return listRestoreTemplateExecutions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplateExecutions in a given project, location and restore template.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplateExecutionsRequest request =
   *       ListRestoreTemplateExecutionsRequest.newBuilder()
   *           .setParent(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (RestoreTemplateExecution element :
   *       backupDRClient.listRestoreTemplateExecutions(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreTemplateExecutionsPagedResponse listRestoreTemplateExecutions(
      ListRestoreTemplateExecutionsRequest request) {
    return listRestoreTemplateExecutionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreTemplateExecutions in a given project, location and restore template.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplateExecutionsRequest request =
   *       ListRestoreTemplateExecutionsRequest.newBuilder()
   *           .setParent(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<RestoreTemplateExecution> future =
   *       backupDRClient.listRestoreTemplateExecutionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (RestoreTemplateExecution element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListRestoreTemplateExecutionsRequest, ListRestoreTemplateExecutionsPagedResponse>
      listRestoreTemplateExecutionsPagedCallable() {
    return stub.listRestoreTemplateExecutionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listRestoreTemplateExecutions(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists RestoreTemplateExecutions in a given project, location and restore template.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreTemplateExecutionsRequest request =
   *       ListRestoreTemplateExecutionsRequest.newBuilder()
   *           .setParent(
   *               RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListRestoreTemplateExecutionsResponse response =
   *         backupDRClient.listRestoreTemplateExecutionsCallable().call(request);
   *     for (RestoreTemplateExecution element : response.getRestoreTemplateExecutionsList()) {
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
          ListRestoreTemplateExecutionsRequest, ListRestoreTemplateExecutionsResponse>
      listRestoreTemplateExecutionsCallable() {
    return stub.listRestoreTemplateExecutionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers cleanup of restored resources created during execution.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreTemplateExecutionName name =
   *       RestoreTemplateExecutionName.of(
   *           "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]");
   *   RestoreTemplateExecution response = backupDRClient.triggerRestoreCleanupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the restore template execution. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}/executions/{execution_id}'
   */
  public final OperationFuture<RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupAsync(@Nullable RestoreTemplateExecutionName name) {
    TriggerRestoreCleanupRequest request =
        TriggerRestoreCleanupRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return triggerRestoreCleanupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers cleanup of restored resources created during execution.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreTemplateExecutionName.of(
   *               "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *           .toString();
   *   RestoreTemplateExecution response = backupDRClient.triggerRestoreCleanupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the restore template execution. Format:
   *     'projects/{project_id}/locations/{location}/restoreTemplates/{restore_template_id}/executions/{execution_id}'
   */
  public final OperationFuture<RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupAsync(String name) {
    TriggerRestoreCleanupRequest request =
        TriggerRestoreCleanupRequest.newBuilder().setName(name).build();
    return triggerRestoreCleanupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers cleanup of restored resources created during execution.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreCleanupRequest request =
   *       TriggerRestoreCleanupRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateExecutionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   RestoreTemplateExecution response = backupDRClient.triggerRestoreCleanupAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupAsync(TriggerRestoreCleanupRequest request) {
    return triggerRestoreCleanupOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code triggerRestoreCleanupAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Triggers cleanup of restored resources created during execution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreCleanupRequest request =
   *       TriggerRestoreCleanupRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateExecutionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<RestoreTemplateExecution, OperationMetadata> future =
   *       backupDRClient.triggerRestoreCleanupOperationCallable().futureCall(request);
   *   // Do something.
   *   RestoreTemplateExecution response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          TriggerRestoreCleanupRequest, RestoreTemplateExecution, OperationMetadata>
      triggerRestoreCleanupOperationCallable() {
    return stub.triggerRestoreCleanupOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code triggerRestoreCleanupAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Triggers cleanup of restored resources created during execution.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreCleanupRequest request =
   *       TriggerRestoreCleanupRequest.newBuilder()
   *           .setName(
   *               RestoreTemplateExecutionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]", "[EXECUTION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.triggerRestoreCleanupCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TriggerRestoreCleanupRequest, Operation>
      triggerRestoreCleanupCallable() {
    return stub.triggerRestoreCleanupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlan in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   RestoreVerificationPlan restoreVerificationPlan =
   *       RestoreVerificationPlan.newBuilder().build();
   *   String restoreVerificationPlanId = "restoreVerificationPlanId-1986447539";
   *   RestoreVerificationPlan response =
   *       backupDRClient
   *           .createRestoreVerificationPlanAsync(
   *               parent, restoreVerificationPlan, restoreVerificationPlanId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The `RestoreVerificationPlan` project and location in the format
   *     `projects/{project}/locations/{location}`. In Google Cloud Backup and DR locations map to
   *     Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param restoreVerificationPlan Required. The `RestoreVerificationPlan` resource object to
   *     create.
   * @param restoreVerificationPlanId Required. The name of the `RestoreVerificationPlan` to create.
   *     The name must be unique for the specified project and location. The name must start with a
   *     lowercase letter followed by up to 62 lowercase letters, numbers, or hyphens. Pattern,
   *     `^[a-z]([-a-z0-9]&#42;[a-z0-9])?$`.
   */
  public final OperationFuture<RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanAsync(
          @Nullable LocationName parent,
          RestoreVerificationPlan restoreVerificationPlan,
          String restoreVerificationPlanId) {
    CreateRestoreVerificationPlanRequest request =
        CreateRestoreVerificationPlanRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setRestoreVerificationPlan(restoreVerificationPlan)
            .setRestoreVerificationPlanId(restoreVerificationPlanId)
            .build();
    return createRestoreVerificationPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlan in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   RestoreVerificationPlan restoreVerificationPlan =
   *       RestoreVerificationPlan.newBuilder().build();
   *   String restoreVerificationPlanId = "restoreVerificationPlanId-1986447539";
   *   RestoreVerificationPlan response =
   *       backupDRClient
   *           .createRestoreVerificationPlanAsync(
   *               parent, restoreVerificationPlan, restoreVerificationPlanId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The `RestoreVerificationPlan` project and location in the format
   *     `projects/{project}/locations/{location}`. In Google Cloud Backup and DR locations map to
   *     Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param restoreVerificationPlan Required. The `RestoreVerificationPlan` resource object to
   *     create.
   * @param restoreVerificationPlanId Required. The name of the `RestoreVerificationPlan` to create.
   *     The name must be unique for the specified project and location. The name must start with a
   *     lowercase letter followed by up to 62 lowercase letters, numbers, or hyphens. Pattern,
   *     `^[a-z]([-a-z0-9]&#42;[a-z0-9])?$`.
   */
  public final OperationFuture<RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanAsync(
          String parent,
          RestoreVerificationPlan restoreVerificationPlan,
          String restoreVerificationPlanId) {
    CreateRestoreVerificationPlanRequest request =
        CreateRestoreVerificationPlanRequest.newBuilder()
            .setParent(parent)
            .setRestoreVerificationPlan(restoreVerificationPlan)
            .setRestoreVerificationPlanId(restoreVerificationPlanId)
            .build();
    return createRestoreVerificationPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlan in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanRequest request =
   *       CreateRestoreVerificationPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreVerificationPlanId("restoreVerificationPlanId-1986447539")
   *           .setRestoreVerificationPlan(RestoreVerificationPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   RestoreVerificationPlan response =
   *       backupDRClient.createRestoreVerificationPlanAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanAsync(CreateRestoreVerificationPlanRequest request) {
    return createRestoreVerificationPlanOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createRestoreVerificationPlanAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new RestoreVerificationPlan in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanRequest request =
   *       CreateRestoreVerificationPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreVerificationPlanId("restoreVerificationPlanId-1986447539")
   *           .setRestoreVerificationPlan(RestoreVerificationPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<RestoreVerificationPlan, OperationMetadata> future =
   *       backupDRClient.createRestoreVerificationPlanOperationCallable().futureCall(request);
   *   // Do something.
   *   RestoreVerificationPlan response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateRestoreVerificationPlanRequest, RestoreVerificationPlan, OperationMetadata>
      createRestoreVerificationPlanOperationCallable() {
    return stub.createRestoreVerificationPlanOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createRestoreVerificationPlanAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new RestoreVerificationPlan in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanRequest request =
   *       CreateRestoreVerificationPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setRestoreVerificationPlanId("restoreVerificationPlanId-1986447539")
   *           .setRestoreVerificationPlan(RestoreVerificationPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createRestoreVerificationPlanCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateRestoreVerificationPlanRequest, Operation>
      createRestoreVerificationPlanCallable() {
    return stub.createRestoreVerificationPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanName parent =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]");
   *   RestoreVerificationPlanAssociation restoreVerificationPlanAssociation =
   *       RestoreVerificationPlanAssociation.newBuilder().build();
   *   String restoreVerificationPlanAssociationId =
   *       "restoreVerificationPlanAssociationId-1096897526";
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient
   *           .createRestoreVerificationPlanAssociationAsync(
   *               parent, restoreVerificationPlanAssociation, restoreVerificationPlanAssociationId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this association will be created. Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}`
   * @param restoreVerificationPlanAssociation Required. The RestoreVerificationPlanAssociation
   *     resource to create.
   * @param restoreVerificationPlanAssociationId Required. The ID to use for the association, which
   *     will become the final component of the association's resource name.
   *     <p>This value should be 1-63 characters, and valid characters are /[a-z0-9_-]/.
   */
  public final OperationFuture<RestoreVerificationPlanAssociation, OperationMetadata>
      createRestoreVerificationPlanAssociationAsync(
          @Nullable RestoreVerificationPlanName parent,
          RestoreVerificationPlanAssociation restoreVerificationPlanAssociation,
          String restoreVerificationPlanAssociationId) {
    CreateRestoreVerificationPlanAssociationRequest request =
        CreateRestoreVerificationPlanAssociationRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setRestoreVerificationPlanAssociation(restoreVerificationPlanAssociation)
            .setRestoreVerificationPlanAssociationId(restoreVerificationPlanAssociationId)
            .build();
    return createRestoreVerificationPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *           .toString();
   *   RestoreVerificationPlanAssociation restoreVerificationPlanAssociation =
   *       RestoreVerificationPlanAssociation.newBuilder().build();
   *   String restoreVerificationPlanAssociationId =
   *       "restoreVerificationPlanAssociationId-1096897526";
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient
   *           .createRestoreVerificationPlanAssociationAsync(
   *               parent, restoreVerificationPlanAssociation, restoreVerificationPlanAssociationId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this association will be created. Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}`
   * @param restoreVerificationPlanAssociation Required. The RestoreVerificationPlanAssociation
   *     resource to create.
   * @param restoreVerificationPlanAssociationId Required. The ID to use for the association, which
   *     will become the final component of the association's resource name.
   *     <p>This value should be 1-63 characters, and valid characters are /[a-z0-9_-]/.
   */
  public final OperationFuture<RestoreVerificationPlanAssociation, OperationMetadata>
      createRestoreVerificationPlanAssociationAsync(
          String parent,
          RestoreVerificationPlanAssociation restoreVerificationPlanAssociation,
          String restoreVerificationPlanAssociationId) {
    CreateRestoreVerificationPlanAssociationRequest request =
        CreateRestoreVerificationPlanAssociationRequest.newBuilder()
            .setParent(parent)
            .setRestoreVerificationPlanAssociation(restoreVerificationPlanAssociation)
            .setRestoreVerificationPlanAssociationId(restoreVerificationPlanAssociationId)
            .build();
    return createRestoreVerificationPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanAssociationRequest request =
   *       CreateRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRestoreVerificationPlanAssociationId(
   *               "restoreVerificationPlanAssociationId-1096897526")
   *           .setRestoreVerificationPlanAssociation(
   *               RestoreVerificationPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient.createRestoreVerificationPlanAssociationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreVerificationPlanAssociation, OperationMetadata>
      createRestoreVerificationPlanAssociationAsync(
          CreateRestoreVerificationPlanAssociationRequest request) {
    return createRestoreVerificationPlanAssociationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createRestoreVerificationPlanAssociationAsync(...)} on this
   * client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanAssociationRequest request =
   *       CreateRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRestoreVerificationPlanAssociationId(
   *               "restoreVerificationPlanAssociationId-1096897526")
   *           .setRestoreVerificationPlanAssociation(
   *               RestoreVerificationPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<RestoreVerificationPlanAssociation, OperationMetadata> future =
   *       backupDRClient
   *           .createRestoreVerificationPlanAssociationOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   RestoreVerificationPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateRestoreVerificationPlanAssociationRequest,
          RestoreVerificationPlanAssociation,
          OperationMetadata>
      createRestoreVerificationPlanAssociationOperationCallable() {
    return stub.createRestoreVerificationPlanAssociationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createRestoreVerificationPlanAssociationAsync(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateRestoreVerificationPlanAssociationRequest request =
   *       CreateRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRestoreVerificationPlanAssociationId(
   *               "restoreVerificationPlanAssociationId-1096897526")
   *           .setRestoreVerificationPlanAssociation(
   *               RestoreVerificationPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createRestoreVerificationPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateRestoreVerificationPlanAssociationRequest, Operation>
      createRestoreVerificationPlanAssociationCallable() {
    return stub.createRestoreVerificationPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanAssociationName name =
   *       RestoreVerificationPlanAssociationName.of(
   *           "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]");
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient.getRestoreVerificationPlanAssociation(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to retrieve.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlanAssociation getRestoreVerificationPlanAssociation(
      @Nullable RestoreVerificationPlanAssociationName name) {
    GetRestoreVerificationPlanAssociationRequest request =
        GetRestoreVerificationPlanAssociationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getRestoreVerificationPlanAssociation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreVerificationPlanAssociationName.of(
   *               "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *           .toString();
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient.getRestoreVerificationPlanAssociation(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to retrieve.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlanAssociation getRestoreVerificationPlanAssociation(
      String name) {
    GetRestoreVerificationPlanAssociationRequest request =
        GetRestoreVerificationPlanAssociationRequest.newBuilder().setName(name).build();
    return getRestoreVerificationPlanAssociation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreVerificationPlanAssociationRequest request =
   *       GetRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .build();
   *   RestoreVerificationPlanAssociation response =
   *       backupDRClient.getRestoreVerificationPlanAssociation(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlanAssociation getRestoreVerificationPlanAssociation(
      GetRestoreVerificationPlanAssociationRequest request) {
    return getRestoreVerificationPlanAssociationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getRestoreVerificationPlanAssociation(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single RestoreVerificationPlanAssociation in a given
   * RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreVerificationPlanAssociationRequest request =
   *       GetRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .build();
   *   ApiFuture<RestoreVerificationPlanAssociation> future =
   *       backupDRClient.getRestoreVerificationPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   RestoreVerificationPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          GetRestoreVerificationPlanAssociationRequest, RestoreVerificationPlanAssociation>
      getRestoreVerificationPlanAssociationCallable() {
    return stub.getRestoreVerificationPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanName parent =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]");
   *   for (RestoreVerificationPlanAssociation element :
   *       backupDRClient.listRestoreVerificationPlanAssociations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent RestoreVerificationPlan name. Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlanAssociationsPagedResponse
      listRestoreVerificationPlanAssociations(@Nullable RestoreVerificationPlanName parent) {
    ListRestoreVerificationPlanAssociationsRequest request =
        ListRestoreVerificationPlanAssociationsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listRestoreVerificationPlanAssociations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *           .toString();
   *   for (RestoreVerificationPlanAssociation element :
   *       backupDRClient.listRestoreVerificationPlanAssociations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent RestoreVerificationPlan name. Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlanAssociationsPagedResponse
      listRestoreVerificationPlanAssociations(String parent) {
    ListRestoreVerificationPlanAssociationsRequest request =
        ListRestoreVerificationPlanAssociationsRequest.newBuilder().setParent(parent).build();
    return listRestoreVerificationPlanAssociations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlanAssociationsRequest request =
   *       ListRestoreVerificationPlanAssociationsRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (RestoreVerificationPlanAssociation element :
   *       backupDRClient.listRestoreVerificationPlanAssociations(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlanAssociationsPagedResponse
      listRestoreVerificationPlanAssociations(
          ListRestoreVerificationPlanAssociationsRequest request) {
    return listRestoreVerificationPlanAssociationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlanAssociationsRequest request =
   *       ListRestoreVerificationPlanAssociationsRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<RestoreVerificationPlanAssociation> future =
   *       backupDRClient.listRestoreVerificationPlanAssociationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (RestoreVerificationPlanAssociation element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsPagedResponse>
      listRestoreVerificationPlanAssociationsPagedCallable() {
    return stub.listRestoreVerificationPlanAssociationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listRestoreVerificationPlanAssociations(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists RestoreVerificationPlanAssociations in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlanAssociationsRequest request =
   *       ListRestoreVerificationPlanAssociationsRequest.newBuilder()
   *           .setParent(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListRestoreVerificationPlanAssociationsResponse response =
   *         backupDRClient.listRestoreVerificationPlanAssociationsCallable().call(request);
   *     for (RestoreVerificationPlanAssociation element :
   *         response.getRestoreVerificationPlanAssociationsList()) {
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
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse>
      listRestoreVerificationPlanAssociationsCallable() {
    return stub.listRestoreVerificationPlanAssociationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanAssociationName name =
   *       RestoreVerificationPlanAssociationName.of(
   *           "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]");
   *   backupDRClient.deleteRestoreVerificationPlanAssociationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to delete.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   */
  public final OperationFuture<Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationAsync(
          @Nullable RestoreVerificationPlanAssociationName name) {
    DeleteRestoreVerificationPlanAssociationRequest request =
        DeleteRestoreVerificationPlanAssociationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteRestoreVerificationPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreVerificationPlanAssociationName.of(
   *               "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *           .toString();
   *   backupDRClient.deleteRestoreVerificationPlanAssociationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to delete.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   */
  public final OperationFuture<Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationAsync(String name) {
    DeleteRestoreVerificationPlanAssociationRequest request =
        DeleteRestoreVerificationPlanAssociationRequest.newBuilder().setName(name).build();
    return deleteRestoreVerificationPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanAssociationRequest request =
   *       DeleteRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   backupDRClient.deleteRestoreVerificationPlanAssociationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationAsync(
          DeleteRestoreVerificationPlanAssociationRequest request) {
    return deleteRestoreVerificationPlanAssociationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteRestoreVerificationPlanAssociationAsync(...)} on this
   * client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanAssociationRequest request =
   *       DeleteRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient
   *           .deleteRestoreVerificationPlanAssociationOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          DeleteRestoreVerificationPlanAssociationRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanAssociationOperationCallable() {
    return stub.deleteRestoreVerificationPlanAssociationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteRestoreVerificationPlanAssociationAsync(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single RestoreVerificationPlanAssociation in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanAssociationRequest request =
   *       DeleteRestoreVerificationPlanAssociationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteRestoreVerificationPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteRestoreVerificationPlanAssociationRequest, Operation>
      deleteRestoreVerificationPlanAssociationCallable() {
    return stub.deleteRestoreVerificationPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanAssociationName name =
   *       RestoreVerificationPlanAssociationName.of(
   *           "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]");
   *   TriggerRestoreVerificationResponse response =
   *       backupDRClient.triggerRestoreVerificationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to trigger.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   */
  public final OperationFuture<TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationAsync(@Nullable RestoreVerificationPlanAssociationName name) {
    TriggerRestoreVerificationRequest request =
        TriggerRestoreVerificationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return triggerRestoreVerificationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreVerificationPlanAssociationName.of(
   *               "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *           .toString();
   *   TriggerRestoreVerificationResponse response =
   *       backupDRClient.triggerRestoreVerificationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the RestoreVerificationPlanAssociation to trigger.
   *     Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restore_verification_plan}/associations/{association}`
   */
  public final OperationFuture<TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationAsync(String name) {
    TriggerRestoreVerificationRequest request =
        TriggerRestoreVerificationRequest.newBuilder().setName(name).build();
    return triggerRestoreVerificationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreVerificationRequest request =
   *       TriggerRestoreVerificationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   TriggerRestoreVerificationResponse response =
   *       backupDRClient.triggerRestoreVerificationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationAsync(TriggerRestoreVerificationRequest request) {
    return triggerRestoreVerificationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code triggerRestoreVerificationAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreVerificationRequest request =
   *       TriggerRestoreVerificationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<TriggerRestoreVerificationResponse, OperationMetadata> future =
   *       backupDRClient.triggerRestoreVerificationOperationCallable().futureCall(request);
   *   // Do something.
   *   TriggerRestoreVerificationResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          TriggerRestoreVerificationRequest, TriggerRestoreVerificationResponse, OperationMetadata>
      triggerRestoreVerificationOperationCallable() {
    return stub.triggerRestoreVerificationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code triggerRestoreVerificationAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Triggers a new Restore Verification for the association in a given RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerRestoreVerificationRequest request =
   *       TriggerRestoreVerificationRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTORE_VERIFICATION_PLAN]", "[ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.triggerRestoreVerificationCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TriggerRestoreVerificationRequest, Operation>
      triggerRestoreVerificationCallable() {
    return stub.triggerRestoreVerificationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlan. Returns the requested
   * RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanName name =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]");
   *   RestoreVerificationPlan response = backupDRClient.getRestoreVerificationPlan(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `RestoreVerificationPlan` to retrieve.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restoreVerificationPlan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlan getRestoreVerificationPlan(
      @Nullable RestoreVerificationPlanName name) {
    GetRestoreVerificationPlanRequest request =
        GetRestoreVerificationPlanRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getRestoreVerificationPlan(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlan. Returns the requested
   * RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *           .toString();
   *   RestoreVerificationPlan response = backupDRClient.getRestoreVerificationPlan(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `RestoreVerificationPlan` to retrieve.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restoreVerificationPlan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlan getRestoreVerificationPlan(String name) {
    GetRestoreVerificationPlanRequest request =
        GetRestoreVerificationPlanRequest.newBuilder().setName(name).build();
    return getRestoreVerificationPlan(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single RestoreVerificationPlan. Returns the requested
   * RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreVerificationPlanRequest request =
   *       GetRestoreVerificationPlanRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .build();
   *   RestoreVerificationPlan response = backupDRClient.getRestoreVerificationPlan(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final RestoreVerificationPlan getRestoreVerificationPlan(
      GetRestoreVerificationPlanRequest request) {
    return getRestoreVerificationPlanCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getRestoreVerificationPlan(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single RestoreVerificationPlan. Returns the requested
   * RestoreVerificationPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetRestoreVerificationPlanRequest request =
   *       GetRestoreVerificationPlanRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .build();
   *   ApiFuture<RestoreVerificationPlan> future =
   *       backupDRClient.getRestoreVerificationPlanCallable().futureCall(request);
   *   // Do something.
   *   RestoreVerificationPlan response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetRestoreVerificationPlanRequest, RestoreVerificationPlan>
      getRestoreVerificationPlanCallable() {
    return stub.getRestoreVerificationPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (RestoreVerificationPlan element :
   *       backupDRClient.listRestoreVerificationPlans(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve
   *     `RestoreVerificationPlans` information. Format: `projects/{project}/locations/{location}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for example
   *     &#42;&#42;us-central1&#42;&#42;. To retrieve restore verification plans for all locations,
   *     use "-" for the `{location}` value.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlansPagedResponse listRestoreVerificationPlans(
      @Nullable LocationName parent) {
    ListRestoreVerificationPlansRequest request =
        ListRestoreVerificationPlansRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listRestoreVerificationPlans(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (RestoreVerificationPlan element :
   *       backupDRClient.listRestoreVerificationPlans(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve
   *     `RestoreVerificationPlans` information. Format: `projects/{project}/locations/{location}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for example
   *     &#42;&#42;us-central1&#42;&#42;. To retrieve restore verification plans for all locations,
   *     use "-" for the `{location}` value.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlansPagedResponse listRestoreVerificationPlans(
      String parent) {
    ListRestoreVerificationPlansRequest request =
        ListRestoreVerificationPlansRequest.newBuilder().setParent(parent).build();
    return listRestoreVerificationPlans(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlansRequest request =
   *       ListRestoreVerificationPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (RestoreVerificationPlan element :
   *       backupDRClient.listRestoreVerificationPlans(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListRestoreVerificationPlansPagedResponse listRestoreVerificationPlans(
      ListRestoreVerificationPlansRequest request) {
    return listRestoreVerificationPlansPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists RestoreVerificationPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlansRequest request =
   *       ListRestoreVerificationPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<RestoreVerificationPlan> future =
   *       backupDRClient.listRestoreVerificationPlansPagedCallable().futureCall(request);
   *   // Do something.
   *   for (RestoreVerificationPlan element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListRestoreVerificationPlansRequest, ListRestoreVerificationPlansPagedResponse>
      listRestoreVerificationPlansPagedCallable() {
    return stub.listRestoreVerificationPlansPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listRestoreVerificationPlans(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists RestoreVerificationPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListRestoreVerificationPlansRequest request =
   *       ListRestoreVerificationPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListRestoreVerificationPlansResponse response =
   *         backupDRClient.listRestoreVerificationPlansCallable().call(request);
   *     for (RestoreVerificationPlan element : response.getRestoreVerificationPlansList()) {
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
          ListRestoreVerificationPlansRequest, ListRestoreVerificationPlansResponse>
      listRestoreVerificationPlansCallable() {
    return stub.listRestoreVerificationPlansCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any
   * RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be
   * deleted.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreVerificationPlanName name =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]");
   *   backupDRClient.deleteRestoreVerificationPlanAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `RestoreVerificationPlan` to delete.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restoreVerificationPlan}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreVerificationPlanAsync(
      @Nullable RestoreVerificationPlanName name) {
    DeleteRestoreVerificationPlanRequest request =
        DeleteRestoreVerificationPlanRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteRestoreVerificationPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any
   * RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be
   * deleted.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       RestoreVerificationPlanName.of("[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *           .toString();
   *   backupDRClient.deleteRestoreVerificationPlanAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `RestoreVerificationPlan` to delete.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/restoreVerificationPlans/{restoreVerificationPlan}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreVerificationPlanAsync(
      String name) {
    DeleteRestoreVerificationPlanRequest request =
        DeleteRestoreVerificationPlanRequest.newBuilder().setName(name).build();
    return deleteRestoreVerificationPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any
   * RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be
   * deleted.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanRequest request =
   *       DeleteRestoreVerificationPlanRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   backupDRClient.deleteRestoreVerificationPlanAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteRestoreVerificationPlanAsync(
      DeleteRestoreVerificationPlanRequest request) {
    return deleteRestoreVerificationPlanOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteRestoreVerificationPlanAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any
   * RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be
   * deleted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanRequest request =
   *       DeleteRestoreVerificationPlanRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteRestoreVerificationPlanOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteRestoreVerificationPlanRequest, Empty, OperationMetadata>
      deleteRestoreVerificationPlanOperationCallable() {
    return stub.deleteRestoreVerificationPlanOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteRestoreVerificationPlanAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single RestoreVerificationPlan. If the `force` flag is set to `true`, any
   * RestoreVerificationPlanAssociations linked to this RestoreVerificationPlan will also be
   * deleted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteRestoreVerificationPlanRequest request =
   *       DeleteRestoreVerificationPlanRequest.newBuilder()
   *           .setName(
   *               RestoreVerificationPlanName.of(
   *                       "[PROJECT]", "[LOCATION]", "[RESTOREVERIFICATIONPLAN]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteRestoreVerificationPlanCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteRestoreVerificationPlanRequest, Operation>
      deleteRestoreVerificationPlanCallable() {
    return stub.deleteRestoreVerificationPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new BackupVault in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   BackupVault backupVault = BackupVault.newBuilder().build();
   *   String backupVaultId = "backupVaultId-1897432373";
   *   BackupVault response =
   *       backupDRClient.createBackupVaultAsync(parent, backupVault, backupVaultId).get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param backupVault Required. The resource being created
   * @param backupVaultId Required. ID of the requesting object If auto-generating ID server-side,
   *     remove this field and backup_vault_id from the method_signature of Create RPC
   */
  public final OperationFuture<BackupVault, OperationMetadata> createBackupVaultAsync(
      @Nullable LocationName parent, BackupVault backupVault, String backupVaultId) {
    CreateBackupVaultRequest request =
        CreateBackupVaultRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setBackupVault(backupVault)
            .setBackupVaultId(backupVaultId)
            .build();
    return createBackupVaultAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new BackupVault in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   BackupVault backupVault = BackupVault.newBuilder().build();
   *   String backupVaultId = "backupVaultId-1897432373";
   *   BackupVault response =
   *       backupDRClient.createBackupVaultAsync(parent, backupVault, backupVaultId).get();
   * }
   * }</pre>
   *
   * @param parent Required. Value for parent.
   * @param backupVault Required. The resource being created
   * @param backupVaultId Required. ID of the requesting object If auto-generating ID server-side,
   *     remove this field and backup_vault_id from the method_signature of Create RPC
   */
  public final OperationFuture<BackupVault, OperationMetadata> createBackupVaultAsync(
      String parent, BackupVault backupVault, String backupVaultId) {
    CreateBackupVaultRequest request =
        CreateBackupVaultRequest.newBuilder()
            .setParent(parent)
            .setBackupVault(backupVault)
            .setBackupVaultId(backupVaultId)
            .build();
    return createBackupVaultAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new BackupVault in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupVaultRequest request =
   *       CreateBackupVaultRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupVaultId("backupVaultId-1897432373")
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   BackupVault response = backupDRClient.createBackupVaultAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupVault, OperationMetadata> createBackupVaultAsync(
      CreateBackupVaultRequest request) {
    return createBackupVaultOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createBackupVaultAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new BackupVault in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupVaultRequest request =
   *       CreateBackupVaultRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupVaultId("backupVaultId-1897432373")
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<BackupVault, OperationMetadata> future =
   *       backupDRClient.createBackupVaultOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupVault response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateBackupVaultRequest, BackupVault, OperationMetadata>
      createBackupVaultOperationCallable() {
    return stub.createBackupVaultOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createBackupVaultAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new BackupVault in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupVaultRequest request =
   *       CreateBackupVaultRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupVaultId("backupVaultId-1897432373")
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.createBackupVaultCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateBackupVaultRequest, Operation> createBackupVaultCallable() {
    return stub.createBackupVaultCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupVaults in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (BackupVault element : backupDRClient.listBackupVaults(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backupvault stores
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backupvault stores for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupVaultsPagedResponse listBackupVaults(@Nullable LocationName parent) {
    ListBackupVaultsRequest request =
        ListBackupVaultsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBackupVaults(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupVaults in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (BackupVault element : backupDRClient.listBackupVaults(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backupvault stores
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backupvault stores for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupVaultsPagedResponse listBackupVaults(String parent) {
    ListBackupVaultsRequest request =
        ListBackupVaultsRequest.newBuilder().setParent(parent).build();
    return listBackupVaults(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupVaults in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupVaultsRequest request =
   *       ListBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupVaultView.forNumber(0))
   *           .build();
   *   for (BackupVault element : backupDRClient.listBackupVaults(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupVaultsPagedResponse listBackupVaults(ListBackupVaultsRequest request) {
    return listBackupVaultsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupVaults in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupVaultsRequest request =
   *       ListBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupVaultView.forNumber(0))
   *           .build();
   *   ApiFuture<BackupVault> future =
   *       backupDRClient.listBackupVaultsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BackupVault element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBackupVaultsRequest, ListBackupVaultsPagedResponse>
      listBackupVaultsPagedCallable() {
    return stub.listBackupVaultsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBackupVaults(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists BackupVaults in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupVaultsRequest request =
   *       ListBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupVaultView.forNumber(0))
   *           .build();
   *   while (true) {
   *     ListBackupVaultsResponse response = backupDRClient.listBackupVaultsCallable().call(request);
   *     for (BackupVault element : response.getBackupVaultsList()) {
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
  public final UnaryCallable<ListBackupVaultsRequest, ListBackupVaultsResponse>
      listBackupVaultsCallable() {
    return stub.listBackupVaultsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable
   * BackupVault are the ones that user has backupdr.backupVaults.get permission.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (BackupVault element : backupDRClient.fetchUsableBackupVaults(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backupvault stores
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backupvault stores for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchUsableBackupVaultsPagedResponse fetchUsableBackupVaults(
      @Nullable LocationName parent) {
    FetchUsableBackupVaultsRequest request =
        FetchUsableBackupVaultsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return fetchUsableBackupVaults(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable
   * BackupVault are the ones that user has backupdr.backupVaults.get permission.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (BackupVault element : backupDRClient.fetchUsableBackupVaults(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backupvault stores
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backupvault stores for all locations, use "-"
   *           for the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchUsableBackupVaultsPagedResponse fetchUsableBackupVaults(String parent) {
    FetchUsableBackupVaultsRequest request =
        FetchUsableBackupVaultsRequest.newBuilder().setParent(parent).build();
    return fetchUsableBackupVaults(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable
   * BackupVault are the ones that user has backupdr.backupVaults.get permission.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchUsableBackupVaultsRequest request =
   *       FetchUsableBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (BackupVault element : backupDRClient.fetchUsableBackupVaults(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchUsableBackupVaultsPagedResponse fetchUsableBackupVaults(
      FetchUsableBackupVaultsRequest request) {
    return fetchUsableBackupVaultsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable
   * BackupVault are the ones that user has backupdr.backupVaults.get permission.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchUsableBackupVaultsRequest request =
   *       FetchUsableBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<BackupVault> future =
   *       backupDRClient.fetchUsableBackupVaultsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BackupVault element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsPagedResponse>
      fetchUsableBackupVaultsPagedCallable() {
    return stub.fetchUsableBackupVaultsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchUsableBackupVaults(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>FetchUsableBackupVaults lists usable BackupVaults in a given project and location. Usable
   * BackupVault are the ones that user has backupdr.backupVaults.get permission.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchUsableBackupVaultsRequest request =
   *       FetchUsableBackupVaultsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     FetchUsableBackupVaultsResponse response =
   *         backupDRClient.fetchUsableBackupVaultsCallable().call(request);
   *     for (BackupVault element : response.getBackupVaultsList()) {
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
  public final UnaryCallable<FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse>
      fetchUsableBackupVaultsCallable() {
    return stub.fetchUsableBackupVaultsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupVaultName name = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]");
   *   BackupVault response = backupDRClient.getBackupVault(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the backupvault store resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupVault getBackupVault(@Nullable BackupVaultName name) {
    GetBackupVaultRequest request =
        GetBackupVaultRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getBackupVault(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString();
   *   BackupVault response = backupDRClient.getBackupVault(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the backupvault store resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupVault getBackupVault(String name) {
    GetBackupVaultRequest request = GetBackupVaultRequest.newBuilder().setName(name).build();
    return getBackupVault(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupVaultRequest request =
   *       GetBackupVaultRequest.newBuilder()
   *           .setName(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setView(BackupVaultView.forNumber(0))
   *           .build();
   *   BackupVault response = backupDRClient.getBackupVault(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupVault getBackupVault(GetBackupVaultRequest request) {
    return getBackupVaultCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBackupVault(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BackupDRSettings}.
   *
   * <p>Gets details of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupVaultRequest request =
   *       GetBackupVaultRequest.newBuilder()
   *           .setName(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setView(BackupVaultView.forNumber(0))
   *           .build();
   *   ApiFuture<BackupVault> future = backupDRClient.getBackupVaultCallable().futureCall(request);
   *   // Do something.
   *   BackupVault response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBackupVaultRequest, BackupVault> getBackupVaultCallable() {
    return stub.getBackupVaultCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a BackupVault.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupVault backupVault = BackupVault.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   BackupVault response = backupDRClient.updateBackupVaultAsync(backupVault, updateMask).get();
   * }
   * }</pre>
   *
   * @param backupVault Required. The resource being updated
   * @param updateMask Required. Field mask is used to specify the fields to be overwritten in the
   *     BackupVault resource by the update. The fields specified in the update_mask are relative to
   *     the resource, not the full request. A field will be overwritten if it is in the mask. If
   *     the user does not provide a mask then the request will fail.
   */
  public final OperationFuture<BackupVault, OperationMetadata> updateBackupVaultAsync(
      BackupVault backupVault, FieldMask updateMask) {
    UpdateBackupVaultRequest request =
        UpdateBackupVaultRequest.newBuilder()
            .setBackupVault(backupVault)
            .setUpdateMask(updateMask)
            .build();
    return updateBackupVaultAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a BackupVault.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupVaultRequest request =
   *       UpdateBackupVaultRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setForce(true)
   *           .setForceUpdateAccessRestriction(true)
   *           .build();
   *   BackupVault response = backupDRClient.updateBackupVaultAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupVault, OperationMetadata> updateBackupVaultAsync(
      UpdateBackupVaultRequest request) {
    return updateBackupVaultOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateBackupVaultAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the settings of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupVaultRequest request =
   *       UpdateBackupVaultRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setForce(true)
   *           .setForceUpdateAccessRestriction(true)
   *           .build();
   *   OperationFuture<BackupVault, OperationMetadata> future =
   *       backupDRClient.updateBackupVaultOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupVault response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateBackupVaultRequest, BackupVault, OperationMetadata>
      updateBackupVaultOperationCallable() {
    return stub.updateBackupVaultOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateBackupVaultAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Updates the settings of a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupVaultRequest request =
   *       UpdateBackupVaultRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackupVault(BackupVault.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setValidateOnly(true)
   *           .setForce(true)
   *           .setForceUpdateAccessRestriction(true)
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.updateBackupVaultCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateBackupVaultRequest, Operation> updateBackupVaultCallable() {
    return stub.updateBackupVaultCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a BackupVault.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupVaultName name = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]");
   *   backupDRClient.deleteBackupVaultAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupVaultAsync(
      @Nullable BackupVaultName name) {
    DeleteBackupVaultRequest request =
        DeleteBackupVaultRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteBackupVaultAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a BackupVault.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString();
   *   backupDRClient.deleteBackupVaultAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupVaultAsync(String name) {
    DeleteBackupVaultRequest request = DeleteBackupVaultRequest.newBuilder().setName(name).build();
    return deleteBackupVaultAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a BackupVault.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupVaultRequest request =
   *       DeleteBackupVaultRequest.newBuilder()
   *           .setName(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .setEtag("etag3123477")
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreBackupPlanReferences(true)
   *           .build();
   *   backupDRClient.deleteBackupVaultAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupVaultAsync(
      DeleteBackupVaultRequest request) {
    return deleteBackupVaultOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteBackupVaultAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupVaultRequest request =
   *       DeleteBackupVaultRequest.newBuilder()
   *           .setName(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .setEtag("etag3123477")
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreBackupPlanReferences(true)
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteBackupVaultOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteBackupVaultRequest, Empty, OperationMetadata>
      deleteBackupVaultOperationCallable() {
    return stub.deleteBackupVaultOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteBackupVaultAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a BackupVault.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupVaultRequest request =
   *       DeleteBackupVaultRequest.newBuilder()
   *           .setName(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setRequestId("requestId693933066")
   *           .setForce(true)
   *           .setEtag("etag3123477")
   *           .setValidateOnly(true)
   *           .setAllowMissing(true)
   *           .setIgnoreBackupPlanReferences(true)
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.deleteBackupVaultCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteBackupVaultRequest, Operation> deleteBackupVaultCallable() {
    return stub.deleteBackupVaultCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSources in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupVaultName parent = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]");
   *   for (DataSource element : backupDRClient.listDataSources(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve data sources
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve data sources for all locations, use "-" for
   *           the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourcesPagedResponse listDataSources(@Nullable BackupVaultName parent) {
    ListDataSourcesRequest request =
        ListDataSourcesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listDataSources(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSources in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString();
   *   for (DataSource element : backupDRClient.listDataSources(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve data sources
   *     information, in the format 'projects/{project_id}/locations/{location}'. In Google Cloud
   *     Backup and DR, locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve data sources for all locations, use "-" for
   *           the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourcesPagedResponse listDataSources(String parent) {
    ListDataSourcesRequest request = ListDataSourcesRequest.newBuilder().setParent(parent).build();
    return listDataSources(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSources in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourcesRequest request =
   *       ListDataSourcesRequest.newBuilder()
   *           .setParent(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (DataSource element : backupDRClient.listDataSources(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourcesPagedResponse listDataSources(ListDataSourcesRequest request) {
    return listDataSourcesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSources in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourcesRequest request =
   *       ListDataSourcesRequest.newBuilder()
   *           .setParent(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<DataSource> future =
   *       backupDRClient.listDataSourcesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (DataSource element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListDataSourcesRequest, ListDataSourcesPagedResponse>
      listDataSourcesPagedCallable() {
    return stub.listDataSourcesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listDataSources(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists DataSources in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourcesRequest request =
   *       ListDataSourcesRequest.newBuilder()
   *           .setParent(BackupVaultName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListDataSourcesResponse response = backupDRClient.listDataSourcesCallable().call(request);
   *     for (DataSource element : response.getDataSourcesList()) {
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
  public final UnaryCallable<ListDataSourcesRequest, ListDataSourcesResponse>
      listDataSourcesCallable() {
    return stub.listDataSourcesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DataSourceName name =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]");
   *   DataSource response = backupDRClient.getDataSource(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the data source resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{resource_name}/dataSource/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSource getDataSource(@Nullable DataSourceName name) {
    GetDataSourceRequest request =
        GetDataSourceRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getDataSource(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]").toString();
   *   DataSource response = backupDRClient.getDataSource(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the data source resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{resource_name}/dataSource/{resource_name}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSource getDataSource(String name) {
    GetDataSourceRequest request = GetDataSourceRequest.newBuilder().setName(name).build();
    return getDataSource(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetDataSourceRequest request =
   *       GetDataSourceRequest.newBuilder()
   *           .setName(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .build();
   *   DataSource response = backupDRClient.getDataSource(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSource getDataSource(GetDataSourceRequest request) {
    return getDataSourceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getDataSource(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BackupDRSettings}.
   *
   * <p>Gets details of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetDataSourceRequest request =
   *       GetDataSourceRequest.newBuilder()
   *           .setName(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .build();
   *   ApiFuture<DataSource> future = backupDRClient.getDataSourceCallable().futureCall(request);
   *   // Do something.
   *   DataSource response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetDataSourceRequest, DataSource> getDataSourceCallable() {
    return stub.getDataSourceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a DataSource.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DataSource dataSource = DataSource.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   DataSource response = backupDRClient.updateDataSourceAsync(dataSource, updateMask).get();
   * }
   * }</pre>
   *
   * @param dataSource Required. The resource being updated
   * @param updateMask Required. Field mask is used to specify the fields to be overwritten in the
   *     DataSource resource by the update. The fields specified in the update_mask are relative to
   *     the resource, not the full request. A field will be overwritten if it is in the mask. If
   *     the user does not provide a mask then the request will fail.
   */
  public final OperationFuture<DataSource, OperationMetadata> updateDataSourceAsync(
      DataSource dataSource, FieldMask updateMask) {
    UpdateDataSourceRequest request =
        UpdateDataSourceRequest.newBuilder()
            .setDataSource(dataSource)
            .setUpdateMask(updateMask)
            .build();
    return updateDataSourceAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a DataSource.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateDataSourceRequest request =
   *       UpdateDataSourceRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setDataSource(DataSource.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .build();
   *   DataSource response = backupDRClient.updateDataSourceAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<DataSource, OperationMetadata> updateDataSourceAsync(
      UpdateDataSourceRequest request) {
    return updateDataSourceOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateDataSourceAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the settings of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateDataSourceRequest request =
   *       UpdateDataSourceRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setDataSource(DataSource.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .build();
   *   OperationFuture<DataSource, OperationMetadata> future =
   *       backupDRClient.updateDataSourceOperationCallable().futureCall(request);
   *   // Do something.
   *   DataSource response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateDataSourceRequest, DataSource, OperationMetadata>
      updateDataSourceOperationCallable() {
    return stub.updateDataSourceOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateDataSourceAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Updates the settings of a DataSource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateDataSourceRequest request =
   *       UpdateDataSourceRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setDataSource(DataSource.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .setAllowMissing(true)
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.updateDataSourceCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateDataSourceRequest, Operation> updateDataSourceCallable() {
    return stub.updateDataSourceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Backups in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DataSourceName parent =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]");
   *   for (Backup element : backupDRClient.listBackups(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backup information, in
   *     the format 'projects/{project_id}/locations/{location}'. In Google Cloud Backup and DR,
   *     locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve data sources for all locations, use "-" for
   *           the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupsPagedResponse listBackups(@Nullable DataSourceName parent) {
    ListBackupsRequest request =
        ListBackupsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBackups(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Backups in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]").toString();
   *   for (Backup element : backupDRClient.listBackups(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backup information, in
   *     the format 'projects/{project_id}/locations/{location}'. In Google Cloud Backup and DR,
   *     locations map to Google Cloud regions, for example
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve data sources for all locations, use "-" for
   *           the '{location}' value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupsPagedResponse listBackups(String parent) {
    ListBackupsRequest request = ListBackupsRequest.newBuilder().setParent(parent).build();
    return listBackups(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Backups in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupsRequest request =
   *       ListBackupsRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   for (Backup element : backupDRClient.listBackups(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupsPagedResponse listBackups(ListBackupsRequest request) {
    return listBackupsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Backups in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupsRequest request =
   *       ListBackupsRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   ApiFuture<Backup> future = backupDRClient.listBackupsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Backup element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBackupsRequest, ListBackupsPagedResponse>
      listBackupsPagedCallable() {
    return stub.listBackupsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBackups(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists Backups in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupsRequest request =
   *       ListBackupsRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   while (true) {
   *     ListBackupsResponse response = backupDRClient.listBackupsCallable().call(request);
   *     for (Backup element : response.getBackupsList()) {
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
  public final UnaryCallable<ListBackupsRequest, ListBackupsResponse> listBackupsCallable() {
    return stub.listBackupsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Backups for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DataSourceName parent =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]");
   *   String resourceType = "resourceType-384364440";
   *   for (Backup element :
   *       backupDRClient.fetchBackupsForResourceType(parent, resourceType).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Datasources are the parent resource for the backups. Format:
   *     projects/{project}/locations/{location}/backupVaults/{backupVaultId}/dataSources/{datasourceId}
   * @param resourceType Required. The type of the GCP resource. Ex:
   *     sqladmin.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupsForResourceTypePagedResponse fetchBackupsForResourceType(
      @Nullable DataSourceName parent, String resourceType) {
    FetchBackupsForResourceTypeRequest request =
        FetchBackupsForResourceTypeRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setResourceType(resourceType)
            .build();
    return fetchBackupsForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Backups for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]").toString();
   *   String resourceType = "resourceType-384364440";
   *   for (Backup element :
   *       backupDRClient.fetchBackupsForResourceType(parent, resourceType).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Datasources are the parent resource for the backups. Format:
   *     projects/{project}/locations/{location}/backupVaults/{backupVaultId}/dataSources/{datasourceId}
   * @param resourceType Required. The type of the GCP resource. Ex:
   *     sqladmin.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupsForResourceTypePagedResponse fetchBackupsForResourceType(
      String parent, String resourceType) {
    FetchBackupsForResourceTypeRequest request =
        FetchBackupsForResourceTypeRequest.newBuilder()
            .setParent(parent)
            .setResourceType(resourceType)
            .build();
    return fetchBackupsForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Backups for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupsForResourceTypeRequest request =
   *       FetchBackupsForResourceTypeRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   for (Backup element : backupDRClient.fetchBackupsForResourceType(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupsForResourceTypePagedResponse fetchBackupsForResourceType(
      FetchBackupsForResourceTypeRequest request) {
    return fetchBackupsForResourceTypePagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch Backups for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupsForResourceTypeRequest request =
   *       FetchBackupsForResourceTypeRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   ApiFuture<Backup> future =
   *       backupDRClient.fetchBackupsForResourceTypePagedCallable().futureCall(request);
   *   // Do something.
   *   for (Backup element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypePagedResponse>
      fetchBackupsForResourceTypePagedCallable() {
    return stub.fetchBackupsForResourceTypePagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchBackupsForResourceType(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Fetch Backups for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupsForResourceTypeRequest request =
   *       FetchBackupsForResourceTypeRequest.newBuilder()
   *           .setParent(
   *               DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
   *                   .toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   while (true) {
   *     FetchBackupsForResourceTypeResponse response =
   *         backupDRClient.fetchBackupsForResourceTypeCallable().call(request);
   *     for (Backup element : response.getBackupsList()) {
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
          FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse>
      fetchBackupsForResourceTypeCallable() {
    return stub.fetchBackupsForResourceTypeCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupName name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]");
   *   Backup response = backupDRClient.getBackup(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the data source resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{backupVault}/dataSources/{datasource}/backups/{backup}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Backup getBackup(@Nullable BackupName name) {
    GetBackupRequest request =
        GetBackupRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getBackup(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *           .toString();
   *   Backup response = backupDRClient.getBackup(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the data source resource name, in the format
   *     'projects/{project_id}/locations/{location}/backupVaults/{backupVault}/dataSources/{datasource}/backups/{backup}'
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Backup getBackup(String name) {
    GetBackupRequest request = GetBackupRequest.newBuilder().setName(name).build();
    return getBackup(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupRequest request =
   *       GetBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   Backup response = backupDRClient.getBackup(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Backup getBackup(GetBackupRequest request) {
    return getBackupCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBackup(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BackupDRSettings}.
   *
   * <p>Gets details of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupRequest request =
   *       GetBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setView(BackupView.forNumber(0))
   *           .build();
   *   ApiFuture<Backup> future = backupDRClient.getBackupCallable().futureCall(request);
   *   // Do something.
   *   Backup response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBackupRequest, Backup> getBackupCallable() {
    return stub.getBackupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   Backup backup = Backup.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   Backup response = backupDRClient.updateBackupAsync(backup, updateMask).get();
   * }
   * }</pre>
   *
   * @param backup Required. The resource being updated
   * @param updateMask Required. Field mask is used to specify the fields to be overwritten in the
   *     Backup resource by the update. The fields specified in the update_mask are relative to the
   *     resource, not the full request. A field will be overwritten if it is in the mask. If the
   *     user does not provide a mask then the request will fail.
   */
  public final OperationFuture<Backup, OperationMetadata> updateBackupAsync(
      Backup backup, FieldMask updateMask) {
    UpdateBackupRequest request =
        UpdateBackupRequest.newBuilder().setBackup(backup).setUpdateMask(updateMask).build();
    return updateBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the settings of a Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupRequest request =
   *       UpdateBackupRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackup(Backup.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Backup response = backupDRClient.updateBackupAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Backup, OperationMetadata> updateBackupAsync(
      UpdateBackupRequest request) {
    return updateBackupOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateBackupAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the settings of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupRequest request =
   *       UpdateBackupRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackup(Backup.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Backup, OperationMetadata> future =
   *       backupDRClient.updateBackupOperationCallable().futureCall(request);
   *   // Do something.
   *   Backup response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateBackupRequest, Backup, OperationMetadata>
      updateBackupOperationCallable() {
    return stub.updateBackupOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateBackupAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Updates the settings of a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupRequest request =
   *       UpdateBackupRequest.newBuilder()
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setBackup(Backup.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.updateBackupCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateBackupRequest, Operation> updateBackupCallable() {
    return stub.updateBackupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupName name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]");
   *   Backup response = backupDRClient.deleteBackupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource.
   */
  public final OperationFuture<Backup, OperationMetadata> deleteBackupAsync(
      @Nullable BackupName name) {
    DeleteBackupRequest request =
        DeleteBackupRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *           .toString();
   *   Backup response = backupDRClient.deleteBackupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource.
   */
  public final OperationFuture<Backup, OperationMetadata> deleteBackupAsync(String name) {
    DeleteBackupRequest request = DeleteBackupRequest.newBuilder().setName(name).build();
    return deleteBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupRequest request =
   *       DeleteBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Backup response = backupDRClient.deleteBackupAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Backup, OperationMetadata> deleteBackupAsync(
      DeleteBackupRequest request) {
    return deleteBackupOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteBackupAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupRequest request =
   *       DeleteBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Backup, OperationMetadata> future =
   *       backupDRClient.deleteBackupOperationCallable().futureCall(request);
   *   // Do something.
   *   Backup response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteBackupRequest, Backup, OperationMetadata>
      deleteBackupOperationCallable() {
    return stub.deleteBackupOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteBackupAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupRequest request =
   *       DeleteBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.deleteBackupCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteBackupRequest, Operation> deleteBackupCallable() {
    return stub.deleteBackupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restore from a Backup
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupName name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]");
   *   RestoreBackupResponse response = backupDRClient.restoreBackupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Backup instance, in the format
   *     'projects/&#42;/locations/&#42;/backupVaults/&#42;/dataSources/&#42;/backups/'.
   */
  public final OperationFuture<RestoreBackupResponse, OperationMetadata> restoreBackupAsync(
      @Nullable BackupName name) {
    RestoreBackupRequest request =
        RestoreBackupRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return restoreBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restore from a Backup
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *           .toString();
   *   RestoreBackupResponse response = backupDRClient.restoreBackupAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the Backup instance, in the format
   *     'projects/&#42;/locations/&#42;/backupVaults/&#42;/dataSources/&#42;/backups/'.
   */
  public final OperationFuture<RestoreBackupResponse, OperationMetadata> restoreBackupAsync(
      String name) {
    RestoreBackupRequest request = RestoreBackupRequest.newBuilder().setName(name).build();
    return restoreBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Restore from a Backup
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreBackupRequest request =
   *       RestoreBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setClearOverridesFieldMask(FieldMask.newBuilder().build())
   *           .build();
   *   RestoreBackupResponse response = backupDRClient.restoreBackupAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<RestoreBackupResponse, OperationMetadata> restoreBackupAsync(
      RestoreBackupRequest request) {
    return restoreBackupOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code restoreBackupAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Restore from a Backup
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreBackupRequest request =
   *       RestoreBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setClearOverridesFieldMask(FieldMask.newBuilder().build())
   *           .build();
   *   OperationFuture<RestoreBackupResponse, OperationMetadata> future =
   *       backupDRClient.restoreBackupOperationCallable().futureCall(request);
   *   // Do something.
   *   RestoreBackupResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<RestoreBackupRequest, RestoreBackupResponse, OperationMetadata>
      restoreBackupOperationCallable() {
    return stub.restoreBackupOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code restoreBackupAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Restore from a Backup
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   RestoreBackupRequest request =
   *       RestoreBackupRequest.newBuilder()
   *           .setName(
   *               BackupName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setClearOverridesFieldMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.restoreBackupCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<RestoreBackupRequest, Operation> restoreBackupCallable() {
    return stub.restoreBackupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlan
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   BackupPlan backupPlan = BackupPlan.newBuilder().build();
   *   String backupPlanId = "backupPlanId-84871546";
   *   BackupPlan response =
   *       backupDRClient.createBackupPlanAsync(parent, backupPlan, backupPlanId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The `BackupPlan` project and location in the format
   *     `projects/{project}/locations/{location}`. In Google Cloud Backup and DR locations map to
   *     Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param backupPlan Required. The `BackupPlan` resource object to create.
   * @param backupPlanId Required. The name of the `BackupPlan` to create. The name must be unique
   *     for the specified project and location.The name must start with a lowercase letter followed
   *     by up to 62 lowercase letters, numbers, or hyphens. Pattern, /[a-z][a-z0-9-]{,62}/.
   */
  public final OperationFuture<BackupPlan, OperationMetadata> createBackupPlanAsync(
      @Nullable LocationName parent, BackupPlan backupPlan, String backupPlanId) {
    CreateBackupPlanRequest request =
        CreateBackupPlanRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setBackupPlan(backupPlan)
            .setBackupPlanId(backupPlanId)
            .build();
    return createBackupPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlan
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   BackupPlan backupPlan = BackupPlan.newBuilder().build();
   *   String backupPlanId = "backupPlanId-84871546";
   *   BackupPlan response =
   *       backupDRClient.createBackupPlanAsync(parent, backupPlan, backupPlanId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The `BackupPlan` project and location in the format
   *     `projects/{project}/locations/{location}`. In Google Cloud Backup and DR locations map to
   *     Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param backupPlan Required. The `BackupPlan` resource object to create.
   * @param backupPlanId Required. The name of the `BackupPlan` to create. The name must be unique
   *     for the specified project and location.The name must start with a lowercase letter followed
   *     by up to 62 lowercase letters, numbers, or hyphens. Pattern, /[a-z][a-z0-9-]{,62}/.
   */
  public final OperationFuture<BackupPlan, OperationMetadata> createBackupPlanAsync(
      String parent, BackupPlan backupPlan, String backupPlanId) {
    CreateBackupPlanRequest request =
        CreateBackupPlanRequest.newBuilder()
            .setParent(parent)
            .setBackupPlan(backupPlan)
            .setBackupPlanId(backupPlanId)
            .build();
    return createBackupPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlan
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanRequest request =
   *       CreateBackupPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanId("backupPlanId-84871546")
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   BackupPlan response = backupDRClient.createBackupPlanAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupPlan, OperationMetadata> createBackupPlanAsync(
      CreateBackupPlanRequest request) {
    return createBackupPlanOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createBackupPlanAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Create a BackupPlan
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanRequest request =
   *       CreateBackupPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanId("backupPlanId-84871546")
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<BackupPlan, OperationMetadata> future =
   *       backupDRClient.createBackupPlanOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlan response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateBackupPlanRequest, BackupPlan, OperationMetadata>
      createBackupPlanOperationCallable() {
    return stub.createBackupPlanOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createBackupPlanAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Create a BackupPlan
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanRequest request =
   *       CreateBackupPlanRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanId("backupPlanId-84871546")
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.createBackupPlanCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateBackupPlanRequest, Operation> createBackupPlanCallable() {
    return stub.createBackupPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update a BackupPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlan backupPlan = BackupPlan.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   BackupPlan response = backupDRClient.updateBackupPlanAsync(backupPlan, updateMask).get();
   * }
   * }</pre>
   *
   * @param backupPlan Required. The resource being updated
   * @param updateMask Required. The list of fields to update. Field mask is used to specify the
   *     fields to be overwritten in the BackupPlan resource by the update. The fields specified in
   *     the update_mask are relative to the resource, not the full request. A field will be
   *     overwritten if it is in the mask. If the user does not provide a mask then the request will
   *     fail. Currently, these fields are supported in update: description, schedules, retention
   *     period, adding and removing Backup Rules.
   */
  public final OperationFuture<BackupPlan, OperationMetadata> updateBackupPlanAsync(
      BackupPlan backupPlan, FieldMask updateMask) {
    UpdateBackupPlanRequest request =
        UpdateBackupPlanRequest.newBuilder()
            .setBackupPlan(backupPlan)
            .setUpdateMask(updateMask)
            .build();
    return updateBackupPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update a BackupPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanRequest request =
   *       UpdateBackupPlanRequest.newBuilder()
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   BackupPlan response = backupDRClient.updateBackupPlanAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupPlan, OperationMetadata> updateBackupPlanAsync(
      UpdateBackupPlanRequest request) {
    return updateBackupPlanOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateBackupPlanAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Update a BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanRequest request =
   *       UpdateBackupPlanRequest.newBuilder()
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<BackupPlan, OperationMetadata> future =
   *       backupDRClient.updateBackupPlanOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlan response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<UpdateBackupPlanRequest, BackupPlan, OperationMetadata>
      updateBackupPlanOperationCallable() {
    return stub.updateBackupPlanOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateBackupPlanAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Update a BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanRequest request =
   *       UpdateBackupPlanRequest.newBuilder()
   *           .setBackupPlan(BackupPlan.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.updateBackupPlanCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateBackupPlanRequest, Operation> updateBackupPlanCallable() {
    return stub.updateBackupPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanName name = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]");
   *   BackupPlan response = backupDRClient.getBackupPlan(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlan` to retrieve.
   *     <p>Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlan getBackupPlan(@Nullable BackupPlanName name) {
    GetBackupPlanRequest request =
        GetBackupPlanRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getBackupPlan(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString();
   *   BackupPlan response = backupDRClient.getBackupPlan(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlan` to retrieve.
   *     <p>Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlan getBackupPlan(String name) {
    GetBackupPlanRequest request = GetBackupPlanRequest.newBuilder().setName(name).build();
    return getBackupPlan(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanRequest request =
   *       GetBackupPlanRequest.newBuilder()
   *           .setName(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .build();
   *   BackupPlan response = backupDRClient.getBackupPlan(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlan getBackupPlan(GetBackupPlanRequest request) {
    return getBackupPlanCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBackupPlan(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BackupDRSettings}.
   *
   * <p>Gets details of a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanRequest request =
   *       GetBackupPlanRequest.newBuilder()
   *           .setName(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .build();
   *   ApiFuture<BackupPlan> future = backupDRClient.getBackupPlanCallable().futureCall(request);
   *   // Do something.
   *   BackupPlan response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBackupPlanRequest, BackupPlan> getBackupPlanCallable() {
    return stub.getBackupPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (BackupPlan element : backupDRClient.listBackupPlans(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve `BackupPlans`
   *     information. Format: `projects/{project}/locations/{location}`. In Google Cloud Backup and
   *     DR, locations map to Google Cloud regions, for e.g.
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backup plans for all locations, use "-" for
   *           the `{location}` value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlansPagedResponse listBackupPlans(@Nullable LocationName parent) {
    ListBackupPlansRequest request =
        ListBackupPlansRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBackupPlans(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (BackupPlan element : backupDRClient.listBackupPlans(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve `BackupPlans`
   *     information. Format: `projects/{project}/locations/{location}`. In Google Cloud Backup and
   *     DR, locations map to Google Cloud regions, for e.g.
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;. To retrieve backup plans for all locations, use "-" for
   *           the `{location}` value.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlansPagedResponse listBackupPlans(String parent) {
    ListBackupPlansRequest request = ListBackupPlansRequest.newBuilder().setParent(parent).build();
    return listBackupPlans(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlansRequest request =
   *       ListBackupPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (BackupPlan element : backupDRClient.listBackupPlans(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlansPagedResponse listBackupPlans(ListBackupPlansRequest request) {
    return listBackupPlansPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlansRequest request =
   *       ListBackupPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<BackupPlan> future =
   *       backupDRClient.listBackupPlansPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BackupPlan element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBackupPlansRequest, ListBackupPlansPagedResponse>
      listBackupPlansPagedCallable() {
    return stub.listBackupPlansPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBackupPlans(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists BackupPlans in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlansRequest request =
   *       ListBackupPlansRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListBackupPlansResponse response = backupDRClient.listBackupPlansCallable().call(request);
   *     for (BackupPlan element : response.getBackupPlansList()) {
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
  public final UnaryCallable<ListBackupPlansRequest, ListBackupPlansResponse>
      listBackupPlansCallable() {
    return stub.listBackupPlansCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanName name = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]");
   *   backupDRClient.deleteBackupPlanAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlan` to delete.
   *     <p>Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAsync(
      @Nullable BackupPlanName name) {
    DeleteBackupPlanRequest request =
        DeleteBackupPlanRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteBackupPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString();
   *   backupDRClient.deleteBackupPlanAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlan` to delete.
   *     <p>Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAsync(String name) {
    DeleteBackupPlanRequest request = DeleteBackupPlanRequest.newBuilder().setName(name).build();
    return deleteBackupPlanAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlan.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanRequest request =
   *       DeleteBackupPlanRequest.newBuilder()
   *           .setName(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   backupDRClient.deleteBackupPlanAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAsync(
      DeleteBackupPlanRequest request) {
    return deleteBackupPlanOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteBackupPlanAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanRequest request =
   *       DeleteBackupPlanRequest.newBuilder()
   *           .setName(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteBackupPlanOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteBackupPlanRequest, Empty, OperationMetadata>
      deleteBackupPlanOperationCallable() {
    return stub.deleteBackupPlanOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteBackupPlanAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single BackupPlan.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanRequest request =
   *       DeleteBackupPlanRequest.newBuilder()
   *           .setName(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.deleteBackupPlanCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteBackupPlanRequest, Operation> deleteBackupPlanCallable() {
    return stub.deleteBackupPlanCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanRevision.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanRevisionName name =
   *       BackupPlanRevisionName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]", "[REVISION]");
   *   BackupPlanRevision response = backupDRClient.getBackupPlanRevision(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlanRevision` to retrieve.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/backupPlans/{backup_plan}/revisions/{revision}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanRevision getBackupPlanRevision(@Nullable BackupPlanRevisionName name) {
    GetBackupPlanRevisionRequest request =
        GetBackupPlanRevisionRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getBackupPlanRevision(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanRevision.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupPlanRevisionName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]", "[REVISION]")
   *           .toString();
   *   BackupPlanRevision response = backupDRClient.getBackupPlanRevision(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the `BackupPlanRevision` to retrieve.
   *     <p>Format:
   *     `projects/{project}/locations/{location}/backupPlans/{backup_plan}/revisions/{revision}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanRevision getBackupPlanRevision(String name) {
    GetBackupPlanRevisionRequest request =
        GetBackupPlanRevisionRequest.newBuilder().setName(name).build();
    return getBackupPlanRevision(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanRevision.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanRevisionRequest request =
   *       GetBackupPlanRevisionRequest.newBuilder()
   *           .setName(
   *               BackupPlanRevisionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]", "[REVISION]")
   *                   .toString())
   *           .build();
   *   BackupPlanRevision response = backupDRClient.getBackupPlanRevision(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanRevision getBackupPlanRevision(GetBackupPlanRevisionRequest request) {
    return getBackupPlanRevisionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBackupPlanRevision(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single BackupPlanRevision.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanRevisionRequest request =
   *       GetBackupPlanRevisionRequest.newBuilder()
   *           .setName(
   *               BackupPlanRevisionName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]", "[REVISION]")
   *                   .toString())
   *           .build();
   *   ApiFuture<BackupPlanRevision> future =
   *       backupDRClient.getBackupPlanRevisionCallable().futureCall(request);
   *   // Do something.
   *   BackupPlanRevision response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBackupPlanRevisionRequest, BackupPlanRevision>
      getBackupPlanRevisionCallable() {
    return stub.getBackupPlanRevisionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanRevisions in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanName parent = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]");
   *   for (BackupPlanRevision element :
   *       backupDRClient.listBackupPlanRevisions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve `BackupPlanRevisions`
   *     information. Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for e.g.
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanRevisionsPagedResponse listBackupPlanRevisions(
      @Nullable BackupPlanName parent) {
    ListBackupPlanRevisionsRequest request =
        ListBackupPlanRevisionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBackupPlanRevisions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanRevisions in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString();
   *   for (BackupPlanRevision element :
   *       backupDRClient.listBackupPlanRevisions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve `BackupPlanRevisions`
   *     information. Format: `projects/{project}/locations/{location}/backupPlans/{backup_plan}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for e.g.
   *     <ul>
   *       <li>&#42;us-central1&#42;&#42;.
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanRevisionsPagedResponse listBackupPlanRevisions(String parent) {
    ListBackupPlanRevisionsRequest request =
        ListBackupPlanRevisionsRequest.newBuilder().setParent(parent).build();
    return listBackupPlanRevisions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanRevisions in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanRevisionsRequest request =
   *       ListBackupPlanRevisionsRequest.newBuilder()
   *           .setParent(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (BackupPlanRevision element :
   *       backupDRClient.listBackupPlanRevisions(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanRevisionsPagedResponse listBackupPlanRevisions(
      ListBackupPlanRevisionsRequest request) {
    return listBackupPlanRevisionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanRevisions in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanRevisionsRequest request =
   *       ListBackupPlanRevisionsRequest.newBuilder()
   *           .setParent(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<BackupPlanRevision> future =
   *       backupDRClient.listBackupPlanRevisionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BackupPlanRevision element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsPagedResponse>
      listBackupPlanRevisionsPagedCallable() {
    return stub.listBackupPlanRevisionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBackupPlanRevisions(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists BackupPlanRevisions in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanRevisionsRequest request =
   *       ListBackupPlanRevisionsRequest.newBuilder()
   *           .setParent(BackupPlanName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListBackupPlanRevisionsResponse response =
   *         backupDRClient.listBackupPlanRevisionsCallable().call(request);
   *     for (BackupPlanRevision element : response.getBackupPlanRevisionsList()) {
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
  public final UnaryCallable<ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse>
      listBackupPlanRevisionsCallable() {
    return stub.listBackupPlanRevisionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlanAssociation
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   BackupPlanAssociation backupPlanAssociation = BackupPlanAssociation.newBuilder().build();
   *   String backupPlanAssociationId = "backupPlanAssociationId567762737";
   *   BackupPlanAssociation response =
   *       backupDRClient
   *           .createBackupPlanAssociationAsync(
   *               parent, backupPlanAssociation, backupPlanAssociationId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The backup plan association project and location in the format
   *     `projects/{project_id}/locations/{location}`. In Backup and DR locations map to Google
   *     Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param backupPlanAssociation Required. The resource being created
   * @param backupPlanAssociationId Required. The name of the backup plan association to create. The
   *     name must be unique for the specified project and location.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationAsync(
          @Nullable LocationName parent,
          BackupPlanAssociation backupPlanAssociation,
          String backupPlanAssociationId) {
    CreateBackupPlanAssociationRequest request =
        CreateBackupPlanAssociationRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setBackupPlanAssociation(backupPlanAssociation)
            .setBackupPlanAssociationId(backupPlanAssociationId)
            .build();
    return createBackupPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlanAssociation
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   BackupPlanAssociation backupPlanAssociation = BackupPlanAssociation.newBuilder().build();
   *   String backupPlanAssociationId = "backupPlanAssociationId567762737";
   *   BackupPlanAssociation response =
   *       backupDRClient
   *           .createBackupPlanAssociationAsync(
   *               parent, backupPlanAssociation, backupPlanAssociationId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The backup plan association project and location in the format
   *     `projects/{project_id}/locations/{location}`. In Backup and DR locations map to Google
   *     Cloud regions, for example &#42;&#42;us-central1&#42;&#42;.
   * @param backupPlanAssociation Required. The resource being created
   * @param backupPlanAssociationId Required. The name of the backup plan association to create. The
   *     name must be unique for the specified project and location.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationAsync(
          String parent,
          BackupPlanAssociation backupPlanAssociation,
          String backupPlanAssociationId) {
    CreateBackupPlanAssociationRequest request =
        CreateBackupPlanAssociationRequest.newBuilder()
            .setParent(parent)
            .setBackupPlanAssociation(backupPlanAssociation)
            .setBackupPlanAssociationId(backupPlanAssociationId)
            .build();
    return createBackupPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create a BackupPlanAssociation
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanAssociationRequest request =
   *       CreateBackupPlanAssociationRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanAssociationId("backupPlanAssociationId567762737")
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   BackupPlanAssociation response =
   *       backupDRClient.createBackupPlanAssociationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationAsync(CreateBackupPlanAssociationRequest request) {
    return createBackupPlanAssociationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createBackupPlanAssociationAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Create a BackupPlanAssociation
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanAssociationRequest request =
   *       CreateBackupPlanAssociationRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanAssociationId("backupPlanAssociationId567762737")
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<BackupPlanAssociation, OperationMetadata> future =
   *       backupDRClient.createBackupPlanAssociationOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      createBackupPlanAssociationOperationCallable() {
    return stub.createBackupPlanAssociationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createBackupPlanAssociationAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Create a BackupPlanAssociation
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateBackupPlanAssociationRequest request =
   *       CreateBackupPlanAssociationRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBackupPlanAssociationId("backupPlanAssociationId567762737")
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createBackupPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateBackupPlanAssociationRequest, Operation>
      createBackupPlanAssociationCallable() {
    return stub.createBackupPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update a BackupPlanAssociation.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanAssociation backupPlanAssociation = BackupPlanAssociation.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   BackupPlanAssociation response =
   *       backupDRClient.updateBackupPlanAssociationAsync(backupPlanAssociation, updateMask).get();
   * }
   * }</pre>
   *
   * @param backupPlanAssociation Required. The resource being updated
   * @param updateMask Required. The list of fields to update. Field mask is used to specify the
   *     fields to be overwritten in the BackupPlanAssociation resource by the update. The fields
   *     specified in the update_mask are relative to the resource, not the full request. A field
   *     will be overwritten if it is in the mask. If the user does not provide a mask then the
   *     request will fail. Currently backup_plan_association.backup_plan is the only supported
   *     field.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata>
      updateBackupPlanAssociationAsync(
          BackupPlanAssociation backupPlanAssociation, FieldMask updateMask) {
    UpdateBackupPlanAssociationRequest request =
        UpdateBackupPlanAssociationRequest.newBuilder()
            .setBackupPlanAssociation(backupPlanAssociation)
            .setUpdateMask(updateMask)
            .build();
    return updateBackupPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update a BackupPlanAssociation.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanAssociationRequest request =
   *       UpdateBackupPlanAssociationRequest.newBuilder()
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   BackupPlanAssociation response =
   *       backupDRClient.updateBackupPlanAssociationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata>
      updateBackupPlanAssociationAsync(UpdateBackupPlanAssociationRequest request) {
    return updateBackupPlanAssociationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateBackupPlanAssociationAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Update a BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanAssociationRequest request =
   *       UpdateBackupPlanAssociationRequest.newBuilder()
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<BackupPlanAssociation, OperationMetadata> future =
   *       backupDRClient.updateBackupPlanAssociationOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          UpdateBackupPlanAssociationRequest, BackupPlanAssociation, OperationMetadata>
      updateBackupPlanAssociationOperationCallable() {
    return stub.updateBackupPlanAssociationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateBackupPlanAssociationAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Update a BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateBackupPlanAssociationRequest request =
   *       UpdateBackupPlanAssociationRequest.newBuilder()
   *           .setBackupPlanAssociation(BackupPlanAssociation.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.updateBackupPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateBackupPlanAssociationRequest, Operation>
      updateBackupPlanAssociationCallable() {
    return stub.updateBackupPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanAssociationName name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]");
   *   BackupPlanAssociation response = backupDRClient.getBackupPlanAssociation(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanAssociation getBackupPlanAssociation(
      @Nullable BackupPlanAssociationName name) {
    GetBackupPlanAssociationRequest request =
        GetBackupPlanAssociationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getBackupPlanAssociation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *           .toString();
   *   BackupPlanAssociation response = backupDRClient.getBackupPlanAssociation(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanAssociation getBackupPlanAssociation(String name) {
    GetBackupPlanAssociationRequest request =
        GetBackupPlanAssociationRequest.newBuilder().setName(name).build();
    return getBackupPlanAssociation(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanAssociationRequest request =
   *       GetBackupPlanAssociationRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .build();
   *   BackupPlanAssociation response = backupDRClient.getBackupPlanAssociation(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BackupPlanAssociation getBackupPlanAssociation(
      GetBackupPlanAssociationRequest request) {
    return getBackupPlanAssociationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getBackupPlanAssociation(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBackupPlanAssociationRequest request =
   *       GetBackupPlanAssociationRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .build();
   *   ApiFuture<BackupPlanAssociation> future =
   *       backupDRClient.getBackupPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBackupPlanAssociationRequest, BackupPlanAssociation>
      getBackupPlanAssociationCallable() {
    return stub.getBackupPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanAssociations in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (BackupPlanAssociation element :
   *       backupDRClient.listBackupPlanAssociations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backup Plan Associations
   *     information, in the format `projects/{project_id}/locations/{location}`. In Backup and DR,
   *     locations map to Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;. To
   *     retrieve backup plan associations for all locations, use "-" for the `{location}` value.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanAssociationsPagedResponse listBackupPlanAssociations(
      @Nullable LocationName parent) {
    ListBackupPlanAssociationsRequest request =
        ListBackupPlanAssociationsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBackupPlanAssociations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanAssociations in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (BackupPlanAssociation element :
   *       backupDRClient.listBackupPlanAssociations(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve backup Plan Associations
   *     information, in the format `projects/{project_id}/locations/{location}`. In Backup and DR,
   *     locations map to Google Cloud regions, for example &#42;&#42;us-central1&#42;&#42;. To
   *     retrieve backup plan associations for all locations, use "-" for the `{location}` value.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanAssociationsPagedResponse listBackupPlanAssociations(String parent) {
    ListBackupPlanAssociationsRequest request =
        ListBackupPlanAssociationsRequest.newBuilder().setParent(parent).build();
    return listBackupPlanAssociations(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanAssociations in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanAssociationsRequest request =
   *       ListBackupPlanAssociationsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (BackupPlanAssociation element :
   *       backupDRClient.listBackupPlanAssociations(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBackupPlanAssociationsPagedResponse listBackupPlanAssociations(
      ListBackupPlanAssociationsRequest request) {
    return listBackupPlanAssociationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists BackupPlanAssociations in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanAssociationsRequest request =
   *       ListBackupPlanAssociationsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<BackupPlanAssociation> future =
   *       backupDRClient.listBackupPlanAssociationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BackupPlanAssociation element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListBackupPlanAssociationsRequest, ListBackupPlanAssociationsPagedResponse>
      listBackupPlanAssociationsPagedCallable() {
    return stub.listBackupPlanAssociationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBackupPlanAssociations(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists BackupPlanAssociations in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBackupPlanAssociationsRequest request =
   *       ListBackupPlanAssociationsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListBackupPlanAssociationsResponse response =
   *         backupDRClient.listBackupPlanAssociationsCallable().call(request);
   *     for (BackupPlanAssociation element : response.getBackupPlanAssociationsList()) {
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
  public final UnaryCallable<ListBackupPlanAssociationsRequest, ListBackupPlanAssociationsResponse>
      listBackupPlanAssociationsCallable() {
    return stub.listBackupPlanAssociationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List BackupPlanAssociations for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   String resourceType = "resourceType-384364440";
   *   for (BackupPlanAssociation element :
   *       backupDRClient
   *           .fetchBackupPlanAssociationsForResourceType(parent, resourceType)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @param resourceType Required. The type of the Google Cloud resource. Ex:
   *     sql.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupPlanAssociationsForResourceTypePagedResponse
      fetchBackupPlanAssociationsForResourceType(
          @Nullable LocationName parent, String resourceType) {
    FetchBackupPlanAssociationsForResourceTypeRequest request =
        FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setResourceType(resourceType)
            .build();
    return fetchBackupPlanAssociationsForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List BackupPlanAssociations for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   String resourceType = "resourceType-384364440";
   *   for (BackupPlanAssociation element :
   *       backupDRClient
   *           .fetchBackupPlanAssociationsForResourceType(parent, resourceType)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @param resourceType Required. The type of the Google Cloud resource. Ex:
   *     sql.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupPlanAssociationsForResourceTypePagedResponse
      fetchBackupPlanAssociationsForResourceType(String parent, String resourceType) {
    FetchBackupPlanAssociationsForResourceTypeRequest request =
        FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder()
            .setParent(parent)
            .setResourceType(resourceType)
            .build();
    return fetchBackupPlanAssociationsForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List BackupPlanAssociations for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupPlanAssociationsForResourceTypeRequest request =
   *       FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (BackupPlanAssociation element :
   *       backupDRClient.fetchBackupPlanAssociationsForResourceType(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchBackupPlanAssociationsForResourceTypePagedResponse
      fetchBackupPlanAssociationsForResourceType(
          FetchBackupPlanAssociationsForResourceTypeRequest request) {
    return fetchBackupPlanAssociationsForResourceTypePagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List BackupPlanAssociations for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupPlanAssociationsForResourceTypeRequest request =
   *       FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<BackupPlanAssociation> future =
   *       backupDRClient
   *           .fetchBackupPlanAssociationsForResourceTypePagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (BackupPlanAssociation element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypePagedResponse>
      fetchBackupPlanAssociationsForResourceTypePagedCallable() {
    return stub.fetchBackupPlanAssociationsForResourceTypePagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchBackupPlanAssociationsForResourceType(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>List BackupPlanAssociations for a given resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchBackupPlanAssociationsForResourceTypeRequest request =
   *       FetchBackupPlanAssociationsForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     FetchBackupPlanAssociationsForResourceTypeResponse response =
   *         backupDRClient.fetchBackupPlanAssociationsForResourceTypeCallable().call(request);
   *     for (BackupPlanAssociation element : response.getBackupPlanAssociationsList()) {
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
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse>
      fetchBackupPlanAssociationsForResourceTypeCallable() {
    return stub.fetchBackupPlanAssociationsForResourceTypeCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlanAssociation.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanAssociationName name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]");
   *   backupDRClient.deleteBackupPlanAssociationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAssociationAsync(
      @Nullable BackupPlanAssociationName name) {
    DeleteBackupPlanAssociationRequest request =
        DeleteBackupPlanAssociationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteBackupPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlanAssociation.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *           .toString();
   *   backupDRClient.deleteBackupPlanAssociationAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAssociationAsync(
      String name) {
    DeleteBackupPlanAssociationRequest request =
        DeleteBackupPlanAssociationRequest.newBuilder().setName(name).build();
    return deleteBackupPlanAssociationAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single BackupPlanAssociation.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanAssociationRequest request =
   *       DeleteBackupPlanAssociationRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setAutoProtectionPolicyBinding(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .build();
   *   backupDRClient.deleteBackupPlanAssociationAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteBackupPlanAssociationAsync(
      DeleteBackupPlanAssociationRequest request) {
    return deleteBackupPlanAssociationOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteBackupPlanAssociationAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanAssociationRequest request =
   *       DeleteBackupPlanAssociationRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setAutoProtectionPolicyBinding(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteBackupPlanAssociationOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteBackupPlanAssociationRequest, Empty, OperationMetadata>
      deleteBackupPlanAssociationOperationCallable() {
    return stub.deleteBackupPlanAssociationOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteBackupPlanAssociationAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single BackupPlanAssociation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteBackupPlanAssociationRequest request =
   *       DeleteBackupPlanAssociationRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRequestId("requestId693933066")
   *           .setAutoProtectionPolicyBinding(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteBackupPlanAssociationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteBackupPlanAssociationRequest, Operation>
      deleteBackupPlanAssociationCallable() {
    return stub.deleteBackupPlanAssociationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BackupPlanAssociationName name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]");
   *   String ruleId = "ruleId-919875273";
   *   BackupPlanAssociation response = backupDRClient.triggerBackupAsync(name, ruleId).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   * @param ruleId Optional. backup rule_id for which a backup needs to be triggered. If not
   *     specified, on-demand backup with custom retention will be triggered.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata> triggerBackupAsync(
      @Nullable BackupPlanAssociationName name, String ruleId) {
    TriggerBackupRequest request =
        TriggerBackupRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setRuleId(ruleId)
            .build();
    return triggerBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BackupPlanAssociationName.of("[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *           .toString();
   *   String ruleId = "ruleId-919875273";
   *   BackupPlanAssociation response = backupDRClient.triggerBackupAsync(name, ruleId).get();
   * }
   * }</pre>
   *
   * @param name Required. Name of the backup plan association resource, in the format
   *     `projects/{project}/locations/{location}/backupPlanAssociations/{backupPlanAssociationId}`
   * @param ruleId Optional. backup rule_id for which a backup needs to be triggered. If not
   *     specified, on-demand backup with custom retention will be triggered.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata> triggerBackupAsync(
      String name, String ruleId) {
    TriggerBackupRequest request =
        TriggerBackupRequest.newBuilder().setName(name).setRuleId(ruleId).build();
    return triggerBackupAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Triggers a new Backup.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerBackupRequest request =
   *       TriggerBackupRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRuleId("ruleId-919875273")
   *           .setRequestId("requestId693933066")
   *           .setCustomRetentionDays(-352387226)
   *           .putAllLabels(new HashMap<String, String>())
   *           .build();
   *   BackupPlanAssociation response = backupDRClient.triggerBackupAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<BackupPlanAssociation, OperationMetadata> triggerBackupAsync(
      TriggerBackupRequest request) {
    return triggerBackupOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code triggerBackupAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Triggers a new Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerBackupRequest request =
   *       TriggerBackupRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRuleId("ruleId-919875273")
   *           .setRequestId("requestId693933066")
   *           .setCustomRetentionDays(-352387226)
   *           .putAllLabels(new HashMap<String, String>())
   *           .build();
   *   OperationFuture<BackupPlanAssociation, OperationMetadata> future =
   *       backupDRClient.triggerBackupOperationCallable().futureCall(request);
   *   // Do something.
   *   BackupPlanAssociation response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<TriggerBackupRequest, BackupPlanAssociation, OperationMetadata>
      triggerBackupOperationCallable() {
    return stub.triggerBackupOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code triggerBackupAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Triggers a new Backup.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TriggerBackupRequest request =
   *       TriggerBackupRequest.newBuilder()
   *           .setName(
   *               BackupPlanAssociationName.of(
   *                       "[PROJECT]", "[LOCATION]", "[BACKUP_PLAN_ASSOCIATION]")
   *                   .toString())
   *           .setRuleId("ruleId-919875273")
   *           .setRequestId("requestId693933066")
   *           .setCustomRetentionDays(-352387226)
   *           .putAllLabels(new HashMap<String, String>())
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.triggerBackupCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TriggerBackupRequest, Operation> triggerBackupCallable() {
    return stub.triggerBackupCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single DataSourceReference.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DataSourceReferenceName name =
   *       DataSourceReferenceName.of("[PROJECT]", "[LOCATION]", "[DATA_SOURCE_REFERENCE]");
   *   DataSourceReference response = backupDRClient.getDataSourceReference(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the DataSourceReference to retrieve. Format:
   *     projects/{project}/locations/{location}/dataSourceReferences/{data_source_reference}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSourceReference getDataSourceReference(@Nullable DataSourceReferenceName name) {
    GetDataSourceReferenceRequest request =
        GetDataSourceReferenceRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getDataSourceReference(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single DataSourceReference.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       DataSourceReferenceName.of("[PROJECT]", "[LOCATION]", "[DATA_SOURCE_REFERENCE]")
   *           .toString();
   *   DataSourceReference response = backupDRClient.getDataSourceReference(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the DataSourceReference to retrieve. Format:
   *     projects/{project}/locations/{location}/dataSourceReferences/{data_source_reference}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSourceReference getDataSourceReference(String name) {
    GetDataSourceReferenceRequest request =
        GetDataSourceReferenceRequest.newBuilder().setName(name).build();
    return getDataSourceReference(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single DataSourceReference.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetDataSourceReferenceRequest request =
   *       GetDataSourceReferenceRequest.newBuilder()
   *           .setName(
   *               DataSourceReferenceName.of("[PROJECT]", "[LOCATION]", "[DATA_SOURCE_REFERENCE]")
   *                   .toString())
   *           .build();
   *   DataSourceReference response = backupDRClient.getDataSourceReference(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DataSourceReference getDataSourceReference(GetDataSourceReferenceRequest request) {
    return getDataSourceReferenceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getDataSourceReference(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single DataSourceReference.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetDataSourceReferenceRequest request =
   *       GetDataSourceReferenceRequest.newBuilder()
   *           .setName(
   *               DataSourceReferenceName.of("[PROJECT]", "[LOCATION]", "[DATA_SOURCE_REFERENCE]")
   *                   .toString())
   *           .build();
   *   ApiFuture<DataSourceReference> future =
   *       backupDRClient.getDataSourceReferenceCallable().futureCall(request);
   *   // Do something.
   *   DataSourceReference response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetDataSourceReferenceRequest, DataSourceReference>
      getDataSourceReferenceCallable() {
    return stub.getDataSourceReferenceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSourceReferences for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (DataSourceReference element :
   *       backupDRClient.listDataSourceReferences(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourceReferencesPagedResponse listDataSourceReferences(
      @Nullable LocationName parent) {
    ListDataSourceReferencesRequest request =
        ListDataSourceReferencesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listDataSourceReferences(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSourceReferences for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (DataSourceReference element :
   *       backupDRClient.listDataSourceReferences(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourceReferencesPagedResponse listDataSourceReferences(String parent) {
    ListDataSourceReferencesRequest request =
        ListDataSourceReferencesRequest.newBuilder().setParent(parent).build();
    return listDataSourceReferences(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSourceReferences for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourceReferencesRequest request =
   *       ListDataSourceReferencesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (DataSourceReference element :
   *       backupDRClient.listDataSourceReferences(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListDataSourceReferencesPagedResponse listDataSourceReferences(
      ListDataSourceReferencesRequest request) {
    return listDataSourceReferencesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists DataSourceReferences for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourceReferencesRequest request =
   *       ListDataSourceReferencesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<DataSourceReference> future =
   *       backupDRClient.listDataSourceReferencesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (DataSourceReference element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListDataSourceReferencesRequest, ListDataSourceReferencesPagedResponse>
      listDataSourceReferencesPagedCallable() {
    return stub.listDataSourceReferencesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listDataSourceReferences(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists DataSourceReferences for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListDataSourceReferencesRequest request =
   *       ListDataSourceReferencesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListDataSourceReferencesResponse response =
   *         backupDRClient.listDataSourceReferencesCallable().call(request);
   *     for (DataSourceReference element : response.getDataSourceReferencesList()) {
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
  public final UnaryCallable<ListDataSourceReferencesRequest, ListDataSourceReferencesResponse>
      listDataSourceReferencesCallable() {
    return stub.listDataSourceReferencesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch DataSourceReferences for a given project, location and resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   String resourceType = "resourceType-384364440";
   *   for (DataSourceReference element :
   *       backupDRClient
   *           .fetchDataSourceReferencesForResourceType(parent, resourceType)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @param resourceType Required. The type of the Google Cloud resource. Ex:
   *     sql.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchDataSourceReferencesForResourceTypePagedResponse
      fetchDataSourceReferencesForResourceType(@Nullable LocationName parent, String resourceType) {
    FetchDataSourceReferencesForResourceTypeRequest request =
        FetchDataSourceReferencesForResourceTypeRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setResourceType(resourceType)
            .build();
    return fetchDataSourceReferencesForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch DataSourceReferences for a given project, location and resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   String resourceType = "resourceType-384364440";
   *   for (DataSourceReference element :
   *       backupDRClient
   *           .fetchDataSourceReferencesForResourceType(parent, resourceType)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource name. Format:
   *     projects/{project}/locations/{location}
   * @param resourceType Required. The type of the Google Cloud resource. Ex:
   *     sql.googleapis.com/Instance
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchDataSourceReferencesForResourceTypePagedResponse
      fetchDataSourceReferencesForResourceType(String parent, String resourceType) {
    FetchDataSourceReferencesForResourceTypeRequest request =
        FetchDataSourceReferencesForResourceTypeRequest.newBuilder()
            .setParent(parent)
            .setResourceType(resourceType)
            .build();
    return fetchDataSourceReferencesForResourceType(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch DataSourceReferences for a given project, location and resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchDataSourceReferencesForResourceTypeRequest request =
   *       FetchDataSourceReferencesForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (DataSourceReference element :
   *       backupDRClient.fetchDataSourceReferencesForResourceType(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final FetchDataSourceReferencesForResourceTypePagedResponse
      fetchDataSourceReferencesForResourceType(
          FetchDataSourceReferencesForResourceTypeRequest request) {
    return fetchDataSourceReferencesForResourceTypePagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Fetch DataSourceReferences for a given project, location and resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchDataSourceReferencesForResourceTypeRequest request =
   *       FetchDataSourceReferencesForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<DataSourceReference> future =
   *       backupDRClient
   *           .fetchDataSourceReferencesForResourceTypePagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (DataSourceReference element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypePagedResponse>
      fetchDataSourceReferencesForResourceTypePagedCallable() {
    return stub.fetchDataSourceReferencesForResourceTypePagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code fetchDataSourceReferencesForResourceType(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Fetch DataSourceReferences for a given project, location and resource type.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   FetchDataSourceReferencesForResourceTypeRequest request =
   *       FetchDataSourceReferencesForResourceTypeRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setResourceType("resourceType-384364440")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     FetchDataSourceReferencesForResourceTypeResponse response =
   *         backupDRClient.fetchDataSourceReferencesForResourceTypeCallable().call(request);
   *     for (DataSourceReference element : response.getDataSourceReferencesList()) {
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
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse>
      fetchDataSourceReferencesForResourceTypeCallable() {
    return stub.fetchDataSourceReferencesForResourceTypeCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Initializes the service related config for a project.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitializeServiceRequest request =
   *       InitializeServiceRequest.newBuilder()
   *           .setName("name3373707")
   *           .setResourceType("resourceType-384364440")
   *           .setRequestId("requestId693933066")
   *           .setBackupPlanLocation("backupPlanLocation543722720")
   *           .setValidateOnly(true)
   *           .build();
   *   InitializeServiceResponse response = backupDRClient.initializeServiceAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<InitializeServiceResponse, OperationMetadata> initializeServiceAsync(
      InitializeServiceRequest request) {
    return initializeServiceOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code initializeServiceAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Initializes the service related config for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitializeServiceRequest request =
   *       InitializeServiceRequest.newBuilder()
   *           .setName("name3373707")
   *           .setResourceType("resourceType-384364440")
   *           .setRequestId("requestId693933066")
   *           .setBackupPlanLocation("backupPlanLocation543722720")
   *           .setValidateOnly(true)
   *           .build();
   *   OperationFuture<InitializeServiceResponse, OperationMetadata> future =
   *       backupDRClient.initializeServiceOperationCallable().futureCall(request);
   *   // Do something.
   *   InitializeServiceResponse response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          InitializeServiceRequest, InitializeServiceResponse, OperationMetadata>
      initializeServiceOperationCallable() {
    return stub.initializeServiceOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code initializeServiceAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Initializes the service related config for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitializeServiceRequest request =
   *       InitializeServiceRequest.newBuilder()
   *           .setName("name3373707")
   *           .setResourceType("resourceType-384364440")
   *           .setRequestId("requestId693933066")
   *           .setBackupPlanLocation("backupPlanLocation543722720")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Operation> future = backupDRClient.initializeServiceCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<InitializeServiceRequest, Operation> initializeServiceCallable() {
    return stub.initializeServiceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicy in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   AutoProtectionPolicy autoProtectionPolicy = AutoProtectionPolicy.newBuilder().build();
   *   String autoProtectionPolicyId = "autoProtectionPolicyId1759243253";
   *   AutoProtectionPolicy response =
   *       backupDRClient
   *           .createAutoProtectionPolicyAsync(parent, autoProtectionPolicy, autoProtectionPolicyId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this policy will be created. Format:
   *     projects/{project}/locations/{location}
   * @param autoProtectionPolicy Required. The AutoProtectionPolicy resource to create.
   * @param autoProtectionPolicyId Required. The ID to use for the policy. This will become the
   *     final component of the policy's resource name.
   *     <p>This value must start with a lowercase letter followed by up to 62 lowercase letters,
   *     numbers, or hyphens, and cannot end with a hyphen.
   */
  public final OperationFuture<AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyAsync(
          @Nullable LocationName parent,
          AutoProtectionPolicy autoProtectionPolicy,
          String autoProtectionPolicyId) {
    CreateAutoProtectionPolicyRequest request =
        CreateAutoProtectionPolicyRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAutoProtectionPolicy(autoProtectionPolicy)
            .setAutoProtectionPolicyId(autoProtectionPolicyId)
            .build();
    return createAutoProtectionPolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicy in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   AutoProtectionPolicy autoProtectionPolicy = AutoProtectionPolicy.newBuilder().build();
   *   String autoProtectionPolicyId = "autoProtectionPolicyId1759243253";
   *   AutoProtectionPolicy response =
   *       backupDRClient
   *           .createAutoProtectionPolicyAsync(parent, autoProtectionPolicy, autoProtectionPolicyId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this policy will be created. Format:
   *     projects/{project}/locations/{location}
   * @param autoProtectionPolicy Required. The AutoProtectionPolicy resource to create.
   * @param autoProtectionPolicyId Required. The ID to use for the policy. This will become the
   *     final component of the policy's resource name.
   *     <p>This value must start with a lowercase letter followed by up to 62 lowercase letters,
   *     numbers, or hyphens, and cannot end with a hyphen.
   */
  public final OperationFuture<AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyAsync(
          String parent, AutoProtectionPolicy autoProtectionPolicy, String autoProtectionPolicyId) {
    CreateAutoProtectionPolicyRequest request =
        CreateAutoProtectionPolicyRequest.newBuilder()
            .setParent(parent)
            .setAutoProtectionPolicy(autoProtectionPolicy)
            .setAutoProtectionPolicyId(autoProtectionPolicyId)
            .build();
    return createAutoProtectionPolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicy in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyRequest request =
   *       CreateAutoProtectionPolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAutoProtectionPolicyId("autoProtectionPolicyId1759243253")
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   AutoProtectionPolicy response = backupDRClient.createAutoProtectionPolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyAsync(CreateAutoProtectionPolicyRequest request) {
    return createAutoProtectionPolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createAutoProtectionPolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new AutoProtectionPolicy in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyRequest request =
   *       CreateAutoProtectionPolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAutoProtectionPolicyId("autoProtectionPolicyId1759243253")
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<AutoProtectionPolicy, OperationMetadata> future =
   *       backupDRClient.createAutoProtectionPolicyOperationCallable().futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicy response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      createAutoProtectionPolicyOperationCallable() {
    return stub.createAutoProtectionPolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createAutoProtectionPolicyAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new AutoProtectionPolicy in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyRequest request =
   *       CreateAutoProtectionPolicyRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAutoProtectionPolicyId("autoProtectionPolicyId1759243253")
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createAutoProtectionPolicyCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAutoProtectionPolicyRequest, Operation>
      createAutoProtectionPolicyCallable() {
    return stub.createAutoProtectionPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AutoProtectionPolicies for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AutoProtectionPolicy element :
   *       backupDRClient.listAutoProtectionPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of policies.
   *     Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPoliciesPagedResponse listAutoProtectionPolicies(
      @Nullable LocationName parent) {
    ListAutoProtectionPoliciesRequest request =
        ListAutoProtectionPoliciesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAutoProtectionPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AutoProtectionPolicies for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AutoProtectionPolicy element :
   *       backupDRClient.listAutoProtectionPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of policies.
   *     Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPoliciesPagedResponse listAutoProtectionPolicies(String parent) {
    ListAutoProtectionPoliciesRequest request =
        ListAutoProtectionPoliciesRequest.newBuilder().setParent(parent).build();
    return listAutoProtectionPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AutoProtectionPolicies for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPoliciesRequest request =
   *       ListAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (AutoProtectionPolicy element :
   *       backupDRClient.listAutoProtectionPolicies(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPoliciesPagedResponse listAutoProtectionPolicies(
      ListAutoProtectionPoliciesRequest request) {
    return listAutoProtectionPoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AutoProtectionPolicies for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPoliciesRequest request =
   *       ListAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<AutoProtectionPolicy> future =
   *       backupDRClient.listAutoProtectionPoliciesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AutoProtectionPolicy element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAutoProtectionPoliciesRequest, ListAutoProtectionPoliciesPagedResponse>
      listAutoProtectionPoliciesPagedCallable() {
    return stub.listAutoProtectionPoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAutoProtectionPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists AutoProtectionPolicies for a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPoliciesRequest request =
   *       ListAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListAutoProtectionPoliciesResponse response =
   *         backupDRClient.listAutoProtectionPoliciesCallable().call(request);
   *     for (AutoProtectionPolicy element : response.getAutoProtectionPoliciesList()) {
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
  public final UnaryCallable<ListAutoProtectionPoliciesRequest, ListAutoProtectionPoliciesResponse>
      listAutoProtectionPoliciesCallable() {
    return stub.listAutoProtectionPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyName name =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]");
   *   AutoProtectionPolicy response = backupDRClient.getAutoProtectionPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the policy to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicy getAutoProtectionPolicy(
      @Nullable AutoProtectionPolicyName name) {
    GetAutoProtectionPolicyRequest request =
        GetAutoProtectionPolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getAutoProtectionPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *           .toString();
   *   AutoProtectionPolicy response = backupDRClient.getAutoProtectionPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the policy to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicy getAutoProtectionPolicy(String name) {
    GetAutoProtectionPolicyRequest request =
        GetAutoProtectionPolicyRequest.newBuilder().setName(name).build();
    return getAutoProtectionPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetAutoProtectionPolicyRequest request =
   *       GetAutoProtectionPolicyRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .build();
   *   AutoProtectionPolicy response = backupDRClient.getAutoProtectionPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicy getAutoProtectionPolicy(
      GetAutoProtectionPolicyRequest request) {
    return getAutoProtectionPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAutoProtectionPolicy(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetAutoProtectionPolicyRequest request =
   *       GetAutoProtectionPolicyRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AutoProtectionPolicy> future =
   *       backupDRClient.getAutoProtectionPolicyCallable().futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAutoProtectionPolicyRequest, AutoProtectionPolicy>
      getAutoProtectionPolicyCallable() {
    return stub.getAutoProtectionPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single AutoProtectionPolicy.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicy autoProtectionPolicy = AutoProtectionPolicy.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AutoProtectionPolicy response =
   *       backupDRClient.updateAutoProtectionPolicyAsync(autoProtectionPolicy, updateMask).get();
   * }
   * }</pre>
   *
   * @param autoProtectionPolicy Required. The policy to update.
   * @param updateMask Optional. Field mask is used to specify the fields to be overwritten in the
   *     AutoProtectionPolicy resource by the update. The fields specified in the update_mask are
   *     relative to the resource, not the full request. A field will be overwritten if it is in the
   *     mask. If the user does not provide a mask then all fields will be overwritten.
   */
  public final OperationFuture<AutoProtectionPolicy, OperationMetadata>
      updateAutoProtectionPolicyAsync(
          AutoProtectionPolicy autoProtectionPolicy, FieldMask updateMask) {
    UpdateAutoProtectionPolicyRequest request =
        UpdateAutoProtectionPolicyRequest.newBuilder()
            .setAutoProtectionPolicy(autoProtectionPolicy)
            .setUpdateMask(updateMask)
            .build();
    return updateAutoProtectionPolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the parameters of a single AutoProtectionPolicy.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateAutoProtectionPolicyRequest request =
   *       UpdateAutoProtectionPolicyRequest.newBuilder()
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   AutoProtectionPolicy response = backupDRClient.updateAutoProtectionPolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AutoProtectionPolicy, OperationMetadata>
      updateAutoProtectionPolicyAsync(UpdateAutoProtectionPolicyRequest request) {
    return updateAutoProtectionPolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code updateAutoProtectionPolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Updates the parameters of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateAutoProtectionPolicyRequest request =
   *       UpdateAutoProtectionPolicyRequest.newBuilder()
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<AutoProtectionPolicy, OperationMetadata> future =
   *       backupDRClient.updateAutoProtectionPolicyOperationCallable().futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicy response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          UpdateAutoProtectionPolicyRequest, AutoProtectionPolicy, OperationMetadata>
      updateAutoProtectionPolicyOperationCallable() {
    return stub.updateAutoProtectionPolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code updateAutoProtectionPolicyAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Updates the parameters of a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   UpdateAutoProtectionPolicyRequest request =
   *       UpdateAutoProtectionPolicyRequest.newBuilder()
   *           .setAutoProtectionPolicy(AutoProtectionPolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.updateAutoProtectionPolicyCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAutoProtectionPolicyRequest, Operation>
      updateAutoProtectionPolicyCallable() {
    return stub.updateAutoProtectionPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AutoProtectionPolicy.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyName name =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]");
   *   backupDRClient.deleteAutoProtectionPolicyAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the policy to delete. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAutoProtectionPolicyAsync(
      @Nullable AutoProtectionPolicyName name) {
    DeleteAutoProtectionPolicyRequest request =
        DeleteAutoProtectionPolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return deleteAutoProtectionPolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AutoProtectionPolicy.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *           .toString();
   *   backupDRClient.deleteAutoProtectionPolicyAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the policy to delete. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAutoProtectionPolicyAsync(
      String name) {
    DeleteAutoProtectionPolicyRequest request =
        DeleteAutoProtectionPolicyRequest.newBuilder().setName(name).build();
    return deleteAutoProtectionPolicyAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes a single AutoProtectionPolicy.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteAutoProtectionPolicyRequest request =
   *       DeleteAutoProtectionPolicyRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   backupDRClient.deleteAutoProtectionPolicyAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Empty, OperationMetadata> deleteAutoProtectionPolicyAsync(
      DeleteAutoProtectionPolicyRequest request) {
    return deleteAutoProtectionPolicyOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteAutoProtectionPolicyAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteAutoProtectionPolicyRequest request =
   *       DeleteAutoProtectionPolicyRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Empty, OperationMetadata> future =
   *       backupDRClient.deleteAutoProtectionPolicyOperationCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteAutoProtectionPolicyRequest, Empty, OperationMetadata>
      deleteAutoProtectionPolicyOperationCallable() {
    return stub.deleteAutoProtectionPolicyOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteAutoProtectionPolicyAsync(...)} on this client
   * and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Deletes a single AutoProtectionPolicy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   DeleteAutoProtectionPolicyRequest request =
   *       DeleteAutoProtectionPolicyRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.deleteAutoProtectionPolicyCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteAutoProtectionPolicyRequest, Operation>
      deleteAutoProtectionPolicyCallable() {
    return stub.deleteAutoProtectionPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicyBinding in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyName parent =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]");
   *   AutoProtectionPolicyBinding autoProtectionPolicyBinding =
   *       AutoProtectionPolicyBinding.newBuilder().build();
   *   String autoProtectionPolicyBindingId = "autoProtectionPolicyBindingId2122957414";
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient
   *           .createAutoProtectionPolicyBindingAsync(
   *               parent, autoProtectionPolicyBinding, autoProtectionPolicyBindingId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this binding will be created. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   * @param autoProtectionPolicyBinding Required. The AutoProtectionPolicyBinding resource to
   *     create.
   * @param autoProtectionPolicyBindingId Required. The ID to use for the binding. This will become
   *     the final component of the binding's resource name.
   *     <p>This value must start with a lowercase letter followed by up to 62 lowercase letters,
   *     numbers, or hyphens, and cannot end with a hyphen.
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingAsync(
          @Nullable AutoProtectionPolicyName parent,
          AutoProtectionPolicyBinding autoProtectionPolicyBinding,
          String autoProtectionPolicyBindingId) {
    CreateAutoProtectionPolicyBindingRequest request =
        CreateAutoProtectionPolicyBindingRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAutoProtectionPolicyBinding(autoProtectionPolicyBinding)
            .setAutoProtectionPolicyBindingId(autoProtectionPolicyBindingId)
            .build();
    return createAutoProtectionPolicyBindingAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicyBinding in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *           .toString();
   *   AutoProtectionPolicyBinding autoProtectionPolicyBinding =
   *       AutoProtectionPolicyBinding.newBuilder().build();
   *   String autoProtectionPolicyBindingId = "autoProtectionPolicyBindingId2122957414";
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient
   *           .createAutoProtectionPolicyBindingAsync(
   *               parent, autoProtectionPolicyBinding, autoProtectionPolicyBindingId)
   *           .get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this binding will be created. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}
   * @param autoProtectionPolicyBinding Required. The AutoProtectionPolicyBinding resource to
   *     create.
   * @param autoProtectionPolicyBindingId Required. The ID to use for the binding. This will become
   *     the final component of the binding's resource name.
   *     <p>This value must start with a lowercase letter followed by up to 62 lowercase letters,
   *     numbers, or hyphens, and cannot end with a hyphen.
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingAsync(
          String parent,
          AutoProtectionPolicyBinding autoProtectionPolicyBinding,
          String autoProtectionPolicyBindingId) {
    CreateAutoProtectionPolicyBindingRequest request =
        CreateAutoProtectionPolicyBindingRequest.newBuilder()
            .setParent(parent)
            .setAutoProtectionPolicyBinding(autoProtectionPolicyBinding)
            .setAutoProtectionPolicyBindingId(autoProtectionPolicyBindingId)
            .build();
    return createAutoProtectionPolicyBindingAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new AutoProtectionPolicyBinding in a given project and location.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyBindingRequest request =
   *       CreateAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setAutoProtectionPolicyBindingId("autoProtectionPolicyBindingId2122957414")
   *           .setAutoProtectionPolicyBinding(AutoProtectionPolicyBinding.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient.createAutoProtectionPolicyBindingAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingAsync(CreateAutoProtectionPolicyBindingRequest request) {
    return createAutoProtectionPolicyBindingOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createAutoProtectionPolicyBindingAsync(...)} on this client,
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a new AutoProtectionPolicyBinding in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyBindingRequest request =
   *       CreateAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setAutoProtectionPolicyBindingId("autoProtectionPolicyBindingId2122957414")
   *           .setAutoProtectionPolicyBinding(AutoProtectionPolicyBinding.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<AutoProtectionPolicyBinding, OperationMetadata> future =
   *       backupDRClient.createAutoProtectionPolicyBindingOperationCallable().futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicyBinding response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          CreateAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding, OperationMetadata>
      createAutoProtectionPolicyBindingOperationCallable() {
    return stub.createAutoProtectionPolicyBindingOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createAutoProtectionPolicyBindingAsync(...)} on this
   * client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>Creates a new AutoProtectionPolicyBinding in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   CreateAutoProtectionPolicyBindingRequest request =
   *       CreateAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setAutoProtectionPolicyBindingId("autoProtectionPolicyBindingId2122957414")
   *           .setAutoProtectionPolicyBinding(AutoProtectionPolicyBinding.newBuilder().build())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.createAutoProtectionPolicyBindingCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAutoProtectionPolicyBindingRequest, Operation>
      createAutoProtectionPolicyBindingCallable() {
    return stub.createAutoProtectionPolicyBindingCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy binding read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyBindingName name =
   *       AutoProtectionPolicyBindingName.of(
   *           "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]");
   *   AutoProtectionPolicyBinding response = backupDRClient.getAutoProtectionPolicyBinding(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the binding to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicyBinding getAutoProtectionPolicyBinding(
      @Nullable AutoProtectionPolicyBindingName name) {
    GetAutoProtectionPolicyBindingRequest request =
        GetAutoProtectionPolicyBindingRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getAutoProtectionPolicyBinding(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy binding read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       AutoProtectionPolicyBindingName.of(
   *               "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *           .toString();
   *   AutoProtectionPolicyBinding response = backupDRClient.getAutoProtectionPolicyBinding(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the binding to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicyBinding getAutoProtectionPolicyBinding(String name) {
    GetAutoProtectionPolicyBindingRequest request =
        GetAutoProtectionPolicyBindingRequest.newBuilder().setName(name).build();
    return getAutoProtectionPolicyBinding(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy binding read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetAutoProtectionPolicyBindingRequest request =
   *       GetAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .build();
   *   AutoProtectionPolicyBinding response = backupDRClient.getAutoProtectionPolicyBinding(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AutoProtectionPolicyBinding getAutoProtectionPolicyBinding(
      GetAutoProtectionPolicyBindingRequest request) {
    return getAutoProtectionPolicyBindingCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getAutoProtectionPolicyBinding(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Returns the auto protection policy binding read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetAutoProtectionPolicyBindingRequest request =
   *       GetAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AutoProtectionPolicyBinding> future =
   *       backupDRClient.getAutoProtectionPolicyBindingCallable().futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicyBinding response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAutoProtectionPolicyBindingRequest, AutoProtectionPolicyBinding>
      getAutoProtectionPolicyBindingCallable() {
    return stub.getAutoProtectionPolicyBindingCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy bindings read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyName parent =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]");
   *   for (AutoProtectionPolicyBinding element :
   *       backupDRClient.listAutoProtectionPolicyBindings(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of policies.
   *     Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPolicyBindingsPagedResponse listAutoProtectionPolicyBindings(
      @Nullable AutoProtectionPolicyName parent) {
    ListAutoProtectionPolicyBindingsRequest request =
        ListAutoProtectionPolicyBindingsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAutoProtectionPolicyBindings(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy bindings read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *           .toString();
   *   for (AutoProtectionPolicyBinding element :
   *       backupDRClient.listAutoProtectionPolicyBindings(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of policies.
   *     Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPolicyBindingsPagedResponse listAutoProtectionPolicyBindings(
      String parent) {
    ListAutoProtectionPolicyBindingsRequest request =
        ListAutoProtectionPolicyBindingsRequest.newBuilder().setParent(parent).build();
    return listAutoProtectionPolicyBindings(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy bindings read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPolicyBindingsRequest request =
   *       ListAutoProtectionPolicyBindingsRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (AutoProtectionPolicyBinding element :
   *       backupDRClient.listAutoProtectionPolicyBindings(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAutoProtectionPolicyBindingsPagedResponse listAutoProtectionPolicyBindings(
      ListAutoProtectionPolicyBindingsRequest request) {
    return listAutoProtectionPolicyBindingsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns the auto protection policy bindings read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPolicyBindingsRequest request =
   *       ListAutoProtectionPolicyBindingsRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<AutoProtectionPolicyBinding> future =
   *       backupDRClient.listAutoProtectionPolicyBindingsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AutoProtectionPolicyBinding element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAutoProtectionPolicyBindingsRequest, ListAutoProtectionPolicyBindingsPagedResponse>
      listAutoProtectionPolicyBindingsPagedCallable() {
    return stub.listAutoProtectionPolicyBindingsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAutoProtectionPolicyBindings(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Returns the auto protection policy bindings read from the CCFE tables.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAutoProtectionPolicyBindingsRequest request =
   *       ListAutoProtectionPolicyBindingsRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyName.of("[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListAutoProtectionPolicyBindingsResponse response =
   *         backupDRClient.listAutoProtectionPolicyBindingsCallable().call(request);
   *     for (AutoProtectionPolicyBinding element : response.getAutoProtectionPolicyBindingsList()) {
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
          ListAutoProtectionPolicyBindingsRequest, ListAutoProtectionPolicyBindingsResponse>
      listAutoProtectionPolicyBindingsCallable() {
    return stub.listAutoProtectionPolicyBindingsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AppliedAutoProtectionPolicies in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AppliedAutoProtectionPolicy element :
   *       backupDRClient.listAppliedAutoProtectionPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of applied
   *     policies. Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAppliedAutoProtectionPoliciesPagedResponse listAppliedAutoProtectionPolicies(
      @Nullable LocationName parent) {
    ListAppliedAutoProtectionPoliciesRequest request =
        ListAppliedAutoProtectionPoliciesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAppliedAutoProtectionPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AppliedAutoProtectionPolicies in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AppliedAutoProtectionPolicy element :
   *       backupDRClient.listAppliedAutoProtectionPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project and location for which to retrieve the list of applied
   *     policies. Format: projects/{project}/locations/{location}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAppliedAutoProtectionPoliciesPagedResponse listAppliedAutoProtectionPolicies(
      String parent) {
    ListAppliedAutoProtectionPoliciesRequest request =
        ListAppliedAutoProtectionPoliciesRequest.newBuilder().setParent(parent).build();
    return listAppliedAutoProtectionPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AppliedAutoProtectionPolicies in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAppliedAutoProtectionPoliciesRequest request =
   *       ListAppliedAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (AppliedAutoProtectionPolicy element :
   *       backupDRClient.listAppliedAutoProtectionPolicies(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAppliedAutoProtectionPoliciesPagedResponse listAppliedAutoProtectionPolicies(
      ListAppliedAutoProtectionPoliciesRequest request) {
    return listAppliedAutoProtectionPoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists AppliedAutoProtectionPolicies in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAppliedAutoProtectionPoliciesRequest request =
   *       ListAppliedAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<AppliedAutoProtectionPolicy> future =
   *       backupDRClient.listAppliedAutoProtectionPoliciesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AppliedAutoProtectionPolicy element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListAppliedAutoProtectionPoliciesRequest, ListAppliedAutoProtectionPoliciesPagedResponse>
      listAppliedAutoProtectionPoliciesPagedCallable() {
    return stub.listAppliedAutoProtectionPoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAppliedAutoProtectionPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists AppliedAutoProtectionPolicies in a given project and location.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListAppliedAutoProtectionPoliciesRequest request =
   *       ListAppliedAutoProtectionPoliciesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListAppliedAutoProtectionPoliciesResponse response =
   *         backupDRClient.listAppliedAutoProtectionPoliciesCallable().call(request);
   *     for (AppliedAutoProtectionPolicy element :
   *         response.getAppliedAutoProtectionPoliciesList()) {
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
          ListAppliedAutoProtectionPoliciesRequest, ListAppliedAutoProtectionPoliciesResponse>
      listAppliedAutoProtectionPoliciesCallable() {
    return stub.listAppliedAutoProtectionPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyBindingName name =
   *       AutoProtectionPolicyBindingName.of(
   *           "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]");
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient.initiateDeleteAutoProtectionPolicyBindingAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the binding to delete. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingAsync(
          @Nullable AutoProtectionPolicyBindingName name) {
    InitiateDeleteAutoProtectionPolicyBindingRequest request =
        InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return initiateDeleteAutoProtectionPolicyBindingAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       AutoProtectionPolicyBindingName.of(
   *               "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *           .toString();
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient.initiateDeleteAutoProtectionPolicyBindingAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the binding to delete. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingAsync(String name) {
    InitiateDeleteAutoProtectionPolicyBindingRequest request =
        InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder().setName(name).build();
    return initiateDeleteAutoProtectionPolicyBindingAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitiateDeleteAutoProtectionPolicyBindingRequest request =
   *       InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   AutoProtectionPolicyBinding response =
   *       backupDRClient.initiateDeleteAutoProtectionPolicyBindingAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AutoProtectionPolicyBinding, OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingAsync(
          InitiateDeleteAutoProtectionPolicyBindingRequest request) {
    return initiateDeleteAutoProtectionPolicyBindingOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code initiateDeleteAutoProtectionPolicyBindingAsync(...)} on this
   * client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}, and keep this client open until the operation completes.
   *
   * <p>InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitiateDeleteAutoProtectionPolicyBindingRequest request =
   *       InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<AutoProtectionPolicyBinding, OperationMetadata> future =
   *       backupDRClient
   *           .initiateDeleteAutoProtectionPolicyBindingOperationCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AutoProtectionPolicyBinding response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<
          InitiateDeleteAutoProtectionPolicyBindingRequest,
          AutoProtectionPolicyBinding,
          OperationMetadata>
      initiateDeleteAutoProtectionPolicyBindingOperationCallable() {
    return stub.initiateDeleteAutoProtectionPolicyBindingOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code initiateDeleteAutoProtectionPolicyBindingAsync(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BackupDRSettings}.
   *
   * <p>InitiateDeleteAutoProtectionPolicyBinding initiates delete for AutoProtectionPolicy Binding
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   InitiateDeleteAutoProtectionPolicyBindingRequest request =
   *       InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder()
   *           .setName(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setEtag("etag3123477")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       backupDRClient.initiateDeleteAutoProtectionPolicyBindingCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<InitiateDeleteAutoProtectionPolicyBindingRequest, Operation>
      initiateDeleteAutoProtectionPolicyBindingCallable() {
    return stub.initiateDeleteAutoProtectionPolicyBindingCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Binding Matching Resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   BindingMatchingResourceName name =
   *       BindingMatchingResourceName.of(
   *           "[PROJECT]",
   *           "[LOCATION]",
   *           "[AUTO_PROTECTION_POLICY]",
   *           "[BINDING]",
   *           "[MATCHING_RESOURCE]");
   *   BindingMatchingResource response = backupDRClient.getBindingMatchingResource(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the matching resource to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}/matchingResources/{matching_resource}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BindingMatchingResource getBindingMatchingResource(
      @Nullable BindingMatchingResourceName name) {
    GetBindingMatchingResourceRequest request =
        GetBindingMatchingResourceRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getBindingMatchingResource(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Binding Matching Resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String name =
   *       BindingMatchingResourceName.of(
   *               "[PROJECT]",
   *               "[LOCATION]",
   *               "[AUTO_PROTECTION_POLICY]",
   *               "[BINDING]",
   *               "[MATCHING_RESOURCE]")
   *           .toString();
   *   BindingMatchingResource response = backupDRClient.getBindingMatchingResource(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the matching resource to retrieve. Format:
   *     projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}/matchingResources/{matching_resource}
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BindingMatchingResource getBindingMatchingResource(String name) {
    GetBindingMatchingResourceRequest request =
        GetBindingMatchingResourceRequest.newBuilder().setName(name).build();
    return getBindingMatchingResource(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single Binding Matching Resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBindingMatchingResourceRequest request =
   *       GetBindingMatchingResourceRequest.newBuilder()
   *           .setName(
   *               BindingMatchingResourceName.of(
   *                       "[PROJECT]",
   *                       "[LOCATION]",
   *                       "[AUTO_PROTECTION_POLICY]",
   *                       "[BINDING]",
   *                       "[MATCHING_RESOURCE]")
   *                   .toString())
   *           .build();
   *   BindingMatchingResource response = backupDRClient.getBindingMatchingResource(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final BindingMatchingResource getBindingMatchingResource(
      GetBindingMatchingResourceRequest request) {
    return getBindingMatchingResourceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getBindingMatchingResource(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Gets details of a single Binding Matching Resource.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetBindingMatchingResourceRequest request =
   *       GetBindingMatchingResourceRequest.newBuilder()
   *           .setName(
   *               BindingMatchingResourceName.of(
   *                       "[PROJECT]",
   *                       "[LOCATION]",
   *                       "[AUTO_PROTECTION_POLICY]",
   *                       "[BINDING]",
   *                       "[MATCHING_RESOURCE]")
   *                   .toString())
   *           .build();
   *   ApiFuture<BindingMatchingResource> future =
   *       backupDRClient.getBindingMatchingResourceCallable().futureCall(request);
   *   // Do something.
   *   BindingMatchingResource response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBindingMatchingResourceRequest, BindingMatchingResource>
      getBindingMatchingResourceCallable() {
    return stub.getBindingMatchingResourceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   AutoProtectionPolicyBindingName parent =
   *       AutoProtectionPolicyBindingName.of(
   *           "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]");
   *   for (BindingMatchingResource element :
   *       backupDRClient.listBindingMatchingResources(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project, location, auto protection policy and binding for which to
   *     retrieve `BindingMatchingResources` information. Format:
   *     `projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for example
   *     &#42;&#42;us-central1&#42;&#42;.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBindingMatchingResourcesPagedResponse listBindingMatchingResources(
      @Nullable AutoProtectionPolicyBindingName parent) {
    ListBindingMatchingResourcesRequest request =
        ListBindingMatchingResourcesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBindingMatchingResources(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   String parent =
   *       AutoProtectionPolicyBindingName.of(
   *               "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *           .toString();
   *   for (BindingMatchingResource element :
   *       backupDRClient.listBindingMatchingResources(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The project, location, auto protection policy and binding for which to
   *     retrieve `BindingMatchingResources` information. Format:
   *     `projects/{project}/locations/{location}/autoProtectionPolicies/{auto_protection_policy}/bindings/{binding}`.
   *     In Google Cloud Backup and DR, locations map to Google Cloud regions, for example
   *     &#42;&#42;us-central1&#42;&#42;.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBindingMatchingResourcesPagedResponse listBindingMatchingResources(
      String parent) {
    ListBindingMatchingResourcesRequest request =
        ListBindingMatchingResourcesRequest.newBuilder().setParent(parent).build();
    return listBindingMatchingResources(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBindingMatchingResourcesRequest request =
   *       ListBindingMatchingResourcesRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (BindingMatchingResource element :
   *       backupDRClient.listBindingMatchingResources(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBindingMatchingResourcesPagedResponse listBindingMatchingResources(
      ListBindingMatchingResourcesRequest request) {
    return listBindingMatchingResourcesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBindingMatchingResourcesRequest request =
   *       ListBindingMatchingResourcesRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<BindingMatchingResource> future =
   *       backupDRClient.listBindingMatchingResourcesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (BindingMatchingResource element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListBindingMatchingResourcesRequest, ListBindingMatchingResourcesPagedResponse>
      listBindingMatchingResourcesPagedCallable() {
    return stub.listBindingMatchingResourcesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBindingMatchingResources(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BackupDRSettings}.
   *
   * <p>Lists Binding Matching Resources for a given AutoProtectionPolicyBinding.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListBindingMatchingResourcesRequest request =
   *       ListBindingMatchingResourcesRequest.newBuilder()
   *           .setParent(
   *               AutoProtectionPolicyBindingName.of(
   *                       "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListBindingMatchingResourcesResponse response =
   *         backupDRClient.listBindingMatchingResourcesCallable().call(request);
   *     for (BindingMatchingResource element : response.getMatchingResourcesList()) {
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
          ListBindingMatchingResourcesRequest, ListBindingMatchingResourcesResponse>
      listBindingMatchingResourcesCallable() {
    return stub.listBindingMatchingResourcesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists information about the supported locations for this service.
   *
   * <p>This method lists locations based on the resource scope provided inthe
   * [ListLocationsRequest.name][google.cloud.location.ListLocationsRequest.name] field:
   * &#42;&#42;&#42;Global locations&#42;&#42;: If `name` is empty, the method lists thepublic
   * locations available to all projects. &#42; &#42;&#42;Project-specificlocations&#42;&#42;: If
   * `name` follows the format`projects/{project}`, the method lists locations visible to
   * thatspecific project. This includes public, private, or otherproject-specific locations enabled
   * for the project.
   *
   * <p>For gRPC and client library implementations, the resource name ispassed as the `name` field.
   * For direct service calls, the resourcename isincorporated into the request path based on the
   * specific serviceimplementation and version.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Location element : backupDRClient.listLocations(request).iterateAll()) {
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
   * <p>This method lists locations based on the resource scope provided inthe
   * [ListLocationsRequest.name][google.cloud.location.ListLocationsRequest.name] field:
   * &#42;&#42;&#42;Global locations&#42;&#42;: If `name` is empty, the method lists thepublic
   * locations available to all projects. &#42; &#42;&#42;Project-specificlocations&#42;&#42;: If
   * `name` follows the format`projects/{project}`, the method lists locations visible to
   * thatspecific project. This includes public, private, or otherproject-specific locations enabled
   * for the project.
   *
   * <p>For gRPC and client library implementations, the resource name ispassed as the `name` field.
   * For direct service calls, the resourcename isincorporated into the request path based on the
   * specific serviceimplementation and version.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Location> future = backupDRClient.listLocationsPagedCallable().futureCall(request);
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
   * {@link BackupDRSettings}.
   *
   * <p>Lists information about the supported locations for this service.
   *
   * <p>This method lists locations based on the resource scope provided inthe
   * [ListLocationsRequest.name][google.cloud.location.ListLocationsRequest.name] field:
   * &#42;&#42;&#42;Global locations&#42;&#42;: If `name` is empty, the method lists thepublic
   * locations available to all projects. &#42; &#42;&#42;Project-specificlocations&#42;&#42;: If
   * `name` follows the format`projects/{project}`, the method lists locations visible to
   * thatspecific project. This includes public, private, or otherproject-specific locations enabled
   * for the project.
   *
   * <p>For gRPC and client library implementations, the resource name ispassed as the `name` field.
   * For direct service calls, the resourcename isincorporated into the request path based on the
   * specific serviceimplementation and version.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLocationsResponse response = backupDRClient.listLocationsCallable().call(request);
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   Location response = backupDRClient.getLocation(request);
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
   * or timeouts</a> through {@link BackupDRSettings}.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Location> future = backupDRClient.getLocationCallable().futureCall(request);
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = backupDRClient.setIamPolicy(request);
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
   * or timeouts</a> through {@link BackupDRSettings}.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = backupDRClient.setIamPolicyCallable().futureCall(request);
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = backupDRClient.getIamPolicy(request);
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
   * or timeouts</a> through {@link BackupDRSettings}.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = backupDRClient.getIamPolicyCallable().futureCall(request);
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response = backupDRClient.testIamPermissions(request);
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
   * {@link BackupDRSettings}.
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
   * try (BackupDRClient backupDRClient = BackupDRClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               ManagementServerName.of("[PROJECT]", "[LOCATION]", "[MANAGEMENTSERVER]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       backupDRClient.testIamPermissionsCallable().futureCall(request);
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

  public static class ListManagementServersPagedResponse
      extends AbstractPagedListResponse<
          ListManagementServersRequest,
          ListManagementServersResponse,
          ManagementServer,
          ListManagementServersPage,
          ListManagementServersFixedSizeCollection> {

    public static ApiFuture<ListManagementServersPagedResponse> createAsync(
        PageContext<ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
            context,
        ApiFuture<ListManagementServersResponse> futureResponse) {
      ApiFuture<ListManagementServersPage> futurePage =
          ListManagementServersPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListManagementServersPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListManagementServersPagedResponse(ListManagementServersPage page) {
      super(page, ListManagementServersFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListManagementServersPage
      extends AbstractPage<
          ListManagementServersRequest,
          ListManagementServersResponse,
          ManagementServer,
          ListManagementServersPage> {

    private ListManagementServersPage(
        @Nullable
            PageContext<
                ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
            context,
        @Nullable ListManagementServersResponse response) {
      super(context, response);
    }

    private static ListManagementServersPage createEmptyPage() {
      return new ListManagementServersPage(null, null);
    }

    @Override
    protected ListManagementServersPage createPage(
        @Nullable
            PageContext<
                ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
            context,
        @Nullable ListManagementServersResponse response) {
      return new ListManagementServersPage(context, response);
    }

    @Override
    public ApiFuture<ListManagementServersPage> createPageAsync(
        @Nullable
            PageContext<
                ListManagementServersRequest, ListManagementServersResponse, ManagementServer>
            context,
        ApiFuture<ListManagementServersResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListManagementServersFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListManagementServersRequest,
          ListManagementServersResponse,
          ManagementServer,
          ListManagementServersPage,
          ListManagementServersFixedSizeCollection> {

    private ListManagementServersFixedSizeCollection(
        @Nullable List<ListManagementServersPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListManagementServersFixedSizeCollection createEmptyCollection() {
      return new ListManagementServersFixedSizeCollection(null, 0);
    }

    @Override
    protected ListManagementServersFixedSizeCollection createCollection(
        @Nullable List<ListManagementServersPage> pages, int collectionSize) {
      return new ListManagementServersFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListRestoreTemplatesPagedResponse
      extends AbstractPagedListResponse<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          RestoreTemplate,
          ListRestoreTemplatesPage,
          ListRestoreTemplatesFixedSizeCollection> {

    public static ApiFuture<ListRestoreTemplatesPagedResponse> createAsync(
        PageContext<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
            context,
        ApiFuture<ListRestoreTemplatesResponse> futureResponse) {
      ApiFuture<ListRestoreTemplatesPage> futurePage =
          ListRestoreTemplatesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListRestoreTemplatesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListRestoreTemplatesPagedResponse(ListRestoreTemplatesPage page) {
      super(page, ListRestoreTemplatesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListRestoreTemplatesPage
      extends AbstractPage<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          RestoreTemplate,
          ListRestoreTemplatesPage> {

    private ListRestoreTemplatesPage(
        @Nullable
            PageContext<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
            context,
        @Nullable ListRestoreTemplatesResponse response) {
      super(context, response);
    }

    private static ListRestoreTemplatesPage createEmptyPage() {
      return new ListRestoreTemplatesPage(null, null);
    }

    @Override
    protected ListRestoreTemplatesPage createPage(
        @Nullable
            PageContext<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
            context,
        @Nullable ListRestoreTemplatesResponse response) {
      return new ListRestoreTemplatesPage(context, response);
    }

    @Override
    public ApiFuture<ListRestoreTemplatesPage> createPageAsync(
        @Nullable
            PageContext<ListRestoreTemplatesRequest, ListRestoreTemplatesResponse, RestoreTemplate>
            context,
        ApiFuture<ListRestoreTemplatesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListRestoreTemplatesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListRestoreTemplatesRequest,
          ListRestoreTemplatesResponse,
          RestoreTemplate,
          ListRestoreTemplatesPage,
          ListRestoreTemplatesFixedSizeCollection> {

    private ListRestoreTemplatesFixedSizeCollection(
        @Nullable List<ListRestoreTemplatesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListRestoreTemplatesFixedSizeCollection createEmptyCollection() {
      return new ListRestoreTemplatesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListRestoreTemplatesFixedSizeCollection createCollection(
        @Nullable List<ListRestoreTemplatesPage> pages, int collectionSize) {
      return new ListRestoreTemplatesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListRestoreTemplateExecutionsPagedResponse
      extends AbstractPagedListResponse<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          RestoreTemplateExecution,
          ListRestoreTemplateExecutionsPage,
          ListRestoreTemplateExecutionsFixedSizeCollection> {

    public static ApiFuture<ListRestoreTemplateExecutionsPagedResponse> createAsync(
        PageContext<
                ListRestoreTemplateExecutionsRequest,
                ListRestoreTemplateExecutionsResponse,
                RestoreTemplateExecution>
            context,
        ApiFuture<ListRestoreTemplateExecutionsResponse> futureResponse) {
      ApiFuture<ListRestoreTemplateExecutionsPage> futurePage =
          ListRestoreTemplateExecutionsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListRestoreTemplateExecutionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListRestoreTemplateExecutionsPagedResponse(ListRestoreTemplateExecutionsPage page) {
      super(page, ListRestoreTemplateExecutionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListRestoreTemplateExecutionsPage
      extends AbstractPage<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          RestoreTemplateExecution,
          ListRestoreTemplateExecutionsPage> {

    private ListRestoreTemplateExecutionsPage(
        @Nullable
            PageContext<
                ListRestoreTemplateExecutionsRequest,
                ListRestoreTemplateExecutionsResponse,
                RestoreTemplateExecution>
            context,
        @Nullable ListRestoreTemplateExecutionsResponse response) {
      super(context, response);
    }

    private static ListRestoreTemplateExecutionsPage createEmptyPage() {
      return new ListRestoreTemplateExecutionsPage(null, null);
    }

    @Override
    protected ListRestoreTemplateExecutionsPage createPage(
        @Nullable
            PageContext<
                ListRestoreTemplateExecutionsRequest,
                ListRestoreTemplateExecutionsResponse,
                RestoreTemplateExecution>
            context,
        @Nullable ListRestoreTemplateExecutionsResponse response) {
      return new ListRestoreTemplateExecutionsPage(context, response);
    }

    @Override
    public ApiFuture<ListRestoreTemplateExecutionsPage> createPageAsync(
        @Nullable
            PageContext<
                ListRestoreTemplateExecutionsRequest,
                ListRestoreTemplateExecutionsResponse,
                RestoreTemplateExecution>
            context,
        ApiFuture<ListRestoreTemplateExecutionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListRestoreTemplateExecutionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListRestoreTemplateExecutionsRequest,
          ListRestoreTemplateExecutionsResponse,
          RestoreTemplateExecution,
          ListRestoreTemplateExecutionsPage,
          ListRestoreTemplateExecutionsFixedSizeCollection> {

    private ListRestoreTemplateExecutionsFixedSizeCollection(
        @Nullable List<ListRestoreTemplateExecutionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListRestoreTemplateExecutionsFixedSizeCollection createEmptyCollection() {
      return new ListRestoreTemplateExecutionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListRestoreTemplateExecutionsFixedSizeCollection createCollection(
        @Nullable List<ListRestoreTemplateExecutionsPage> pages, int collectionSize) {
      return new ListRestoreTemplateExecutionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListRestoreVerificationPlanAssociationsPagedResponse
      extends AbstractPagedListResponse<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          RestoreVerificationPlanAssociation,
          ListRestoreVerificationPlanAssociationsPage,
          ListRestoreVerificationPlanAssociationsFixedSizeCollection> {

    public static ApiFuture<ListRestoreVerificationPlanAssociationsPagedResponse> createAsync(
        PageContext<
                ListRestoreVerificationPlanAssociationsRequest,
                ListRestoreVerificationPlanAssociationsResponse,
                RestoreVerificationPlanAssociation>
            context,
        ApiFuture<ListRestoreVerificationPlanAssociationsResponse> futureResponse) {
      ApiFuture<ListRestoreVerificationPlanAssociationsPage> futurePage =
          ListRestoreVerificationPlanAssociationsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListRestoreVerificationPlanAssociationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListRestoreVerificationPlanAssociationsPagedResponse(
        ListRestoreVerificationPlanAssociationsPage page) {
      super(
          page, ListRestoreVerificationPlanAssociationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListRestoreVerificationPlanAssociationsPage
      extends AbstractPage<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          RestoreVerificationPlanAssociation,
          ListRestoreVerificationPlanAssociationsPage> {

    private ListRestoreVerificationPlanAssociationsPage(
        @Nullable
            PageContext<
                ListRestoreVerificationPlanAssociationsRequest,
                ListRestoreVerificationPlanAssociationsResponse,
                RestoreVerificationPlanAssociation>
            context,
        @Nullable ListRestoreVerificationPlanAssociationsResponse response) {
      super(context, response);
    }

    private static ListRestoreVerificationPlanAssociationsPage createEmptyPage() {
      return new ListRestoreVerificationPlanAssociationsPage(null, null);
    }

    @Override
    protected ListRestoreVerificationPlanAssociationsPage createPage(
        @Nullable
            PageContext<
                ListRestoreVerificationPlanAssociationsRequest,
                ListRestoreVerificationPlanAssociationsResponse,
                RestoreVerificationPlanAssociation>
            context,
        @Nullable ListRestoreVerificationPlanAssociationsResponse response) {
      return new ListRestoreVerificationPlanAssociationsPage(context, response);
    }

    @Override
    public ApiFuture<ListRestoreVerificationPlanAssociationsPage> createPageAsync(
        @Nullable
            PageContext<
                ListRestoreVerificationPlanAssociationsRequest,
                ListRestoreVerificationPlanAssociationsResponse,
                RestoreVerificationPlanAssociation>
            context,
        ApiFuture<ListRestoreVerificationPlanAssociationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListRestoreVerificationPlanAssociationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListRestoreVerificationPlanAssociationsRequest,
          ListRestoreVerificationPlanAssociationsResponse,
          RestoreVerificationPlanAssociation,
          ListRestoreVerificationPlanAssociationsPage,
          ListRestoreVerificationPlanAssociationsFixedSizeCollection> {

    private ListRestoreVerificationPlanAssociationsFixedSizeCollection(
        @Nullable List<ListRestoreVerificationPlanAssociationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListRestoreVerificationPlanAssociationsFixedSizeCollection
        createEmptyCollection() {
      return new ListRestoreVerificationPlanAssociationsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListRestoreVerificationPlanAssociationsFixedSizeCollection createCollection(
        @Nullable List<ListRestoreVerificationPlanAssociationsPage> pages, int collectionSize) {
      return new ListRestoreVerificationPlanAssociationsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListRestoreVerificationPlansPagedResponse
      extends AbstractPagedListResponse<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          RestoreVerificationPlan,
          ListRestoreVerificationPlansPage,
          ListRestoreVerificationPlansFixedSizeCollection> {

    public static ApiFuture<ListRestoreVerificationPlansPagedResponse> createAsync(
        PageContext<
                ListRestoreVerificationPlansRequest,
                ListRestoreVerificationPlansResponse,
                RestoreVerificationPlan>
            context,
        ApiFuture<ListRestoreVerificationPlansResponse> futureResponse) {
      ApiFuture<ListRestoreVerificationPlansPage> futurePage =
          ListRestoreVerificationPlansPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListRestoreVerificationPlansPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListRestoreVerificationPlansPagedResponse(ListRestoreVerificationPlansPage page) {
      super(page, ListRestoreVerificationPlansFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListRestoreVerificationPlansPage
      extends AbstractPage<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          RestoreVerificationPlan,
          ListRestoreVerificationPlansPage> {

    private ListRestoreVerificationPlansPage(
        @Nullable
            PageContext<
                ListRestoreVerificationPlansRequest,
                ListRestoreVerificationPlansResponse,
                RestoreVerificationPlan>
            context,
        @Nullable ListRestoreVerificationPlansResponse response) {
      super(context, response);
    }

    private static ListRestoreVerificationPlansPage createEmptyPage() {
      return new ListRestoreVerificationPlansPage(null, null);
    }

    @Override
    protected ListRestoreVerificationPlansPage createPage(
        @Nullable
            PageContext<
                ListRestoreVerificationPlansRequest,
                ListRestoreVerificationPlansResponse,
                RestoreVerificationPlan>
            context,
        @Nullable ListRestoreVerificationPlansResponse response) {
      return new ListRestoreVerificationPlansPage(context, response);
    }

    @Override
    public ApiFuture<ListRestoreVerificationPlansPage> createPageAsync(
        @Nullable
            PageContext<
                ListRestoreVerificationPlansRequest,
                ListRestoreVerificationPlansResponse,
                RestoreVerificationPlan>
            context,
        ApiFuture<ListRestoreVerificationPlansResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListRestoreVerificationPlansFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListRestoreVerificationPlansRequest,
          ListRestoreVerificationPlansResponse,
          RestoreVerificationPlan,
          ListRestoreVerificationPlansPage,
          ListRestoreVerificationPlansFixedSizeCollection> {

    private ListRestoreVerificationPlansFixedSizeCollection(
        @Nullable List<ListRestoreVerificationPlansPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListRestoreVerificationPlansFixedSizeCollection createEmptyCollection() {
      return new ListRestoreVerificationPlansFixedSizeCollection(null, 0);
    }

    @Override
    protected ListRestoreVerificationPlansFixedSizeCollection createCollection(
        @Nullable List<ListRestoreVerificationPlansPage> pages, int collectionSize) {
      return new ListRestoreVerificationPlansFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBackupVaultsPagedResponse
      extends AbstractPagedListResponse<
          ListBackupVaultsRequest,
          ListBackupVaultsResponse,
          BackupVault,
          ListBackupVaultsPage,
          ListBackupVaultsFixedSizeCollection> {

    public static ApiFuture<ListBackupVaultsPagedResponse> createAsync(
        PageContext<ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault> context,
        ApiFuture<ListBackupVaultsResponse> futureResponse) {
      ApiFuture<ListBackupVaultsPage> futurePage =
          ListBackupVaultsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListBackupVaultsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListBackupVaultsPagedResponse(ListBackupVaultsPage page) {
      super(page, ListBackupVaultsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBackupVaultsPage
      extends AbstractPage<
          ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault, ListBackupVaultsPage> {

    private ListBackupVaultsPage(
        @Nullable PageContext<ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>
            context,
        @Nullable ListBackupVaultsResponse response) {
      super(context, response);
    }

    private static ListBackupVaultsPage createEmptyPage() {
      return new ListBackupVaultsPage(null, null);
    }

    @Override
    protected ListBackupVaultsPage createPage(
        @Nullable PageContext<ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>
            context,
        @Nullable ListBackupVaultsResponse response) {
      return new ListBackupVaultsPage(context, response);
    }

    @Override
    public ApiFuture<ListBackupVaultsPage> createPageAsync(
        @Nullable PageContext<ListBackupVaultsRequest, ListBackupVaultsResponse, BackupVault>
            context,
        ApiFuture<ListBackupVaultsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBackupVaultsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBackupVaultsRequest,
          ListBackupVaultsResponse,
          BackupVault,
          ListBackupVaultsPage,
          ListBackupVaultsFixedSizeCollection> {

    private ListBackupVaultsFixedSizeCollection(
        @Nullable List<ListBackupVaultsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBackupVaultsFixedSizeCollection createEmptyCollection() {
      return new ListBackupVaultsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBackupVaultsFixedSizeCollection createCollection(
        @Nullable List<ListBackupVaultsPage> pages, int collectionSize) {
      return new ListBackupVaultsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchUsableBackupVaultsPagedResponse
      extends AbstractPagedListResponse<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          BackupVault,
          FetchUsableBackupVaultsPage,
          FetchUsableBackupVaultsFixedSizeCollection> {

    public static ApiFuture<FetchUsableBackupVaultsPagedResponse> createAsync(
        PageContext<FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
            context,
        ApiFuture<FetchUsableBackupVaultsResponse> futureResponse) {
      ApiFuture<FetchUsableBackupVaultsPage> futurePage =
          FetchUsableBackupVaultsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchUsableBackupVaultsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchUsableBackupVaultsPagedResponse(FetchUsableBackupVaultsPage page) {
      super(page, FetchUsableBackupVaultsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchUsableBackupVaultsPage
      extends AbstractPage<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          BackupVault,
          FetchUsableBackupVaultsPage> {

    private FetchUsableBackupVaultsPage(
        @Nullable
            PageContext<
                FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
            context,
        @Nullable FetchUsableBackupVaultsResponse response) {
      super(context, response);
    }

    private static FetchUsableBackupVaultsPage createEmptyPage() {
      return new FetchUsableBackupVaultsPage(null, null);
    }

    @Override
    protected FetchUsableBackupVaultsPage createPage(
        @Nullable
            PageContext<
                FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
            context,
        @Nullable FetchUsableBackupVaultsResponse response) {
      return new FetchUsableBackupVaultsPage(context, response);
    }

    @Override
    public ApiFuture<FetchUsableBackupVaultsPage> createPageAsync(
        @Nullable
            PageContext<
                FetchUsableBackupVaultsRequest, FetchUsableBackupVaultsResponse, BackupVault>
            context,
        ApiFuture<FetchUsableBackupVaultsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchUsableBackupVaultsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchUsableBackupVaultsRequest,
          FetchUsableBackupVaultsResponse,
          BackupVault,
          FetchUsableBackupVaultsPage,
          FetchUsableBackupVaultsFixedSizeCollection> {

    private FetchUsableBackupVaultsFixedSizeCollection(
        @Nullable List<FetchUsableBackupVaultsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchUsableBackupVaultsFixedSizeCollection createEmptyCollection() {
      return new FetchUsableBackupVaultsFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchUsableBackupVaultsFixedSizeCollection createCollection(
        @Nullable List<FetchUsableBackupVaultsPage> pages, int collectionSize) {
      return new FetchUsableBackupVaultsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListDataSourcesPagedResponse
      extends AbstractPagedListResponse<
          ListDataSourcesRequest,
          ListDataSourcesResponse,
          DataSource,
          ListDataSourcesPage,
          ListDataSourcesFixedSizeCollection> {

    public static ApiFuture<ListDataSourcesPagedResponse> createAsync(
        PageContext<ListDataSourcesRequest, ListDataSourcesResponse, DataSource> context,
        ApiFuture<ListDataSourcesResponse> futureResponse) {
      ApiFuture<ListDataSourcesPage> futurePage =
          ListDataSourcesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListDataSourcesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListDataSourcesPagedResponse(ListDataSourcesPage page) {
      super(page, ListDataSourcesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListDataSourcesPage
      extends AbstractPage<
          ListDataSourcesRequest, ListDataSourcesResponse, DataSource, ListDataSourcesPage> {

    private ListDataSourcesPage(
        @Nullable PageContext<ListDataSourcesRequest, ListDataSourcesResponse, DataSource> context,
        @Nullable ListDataSourcesResponse response) {
      super(context, response);
    }

    private static ListDataSourcesPage createEmptyPage() {
      return new ListDataSourcesPage(null, null);
    }

    @Override
    protected ListDataSourcesPage createPage(
        @Nullable PageContext<ListDataSourcesRequest, ListDataSourcesResponse, DataSource> context,
        @Nullable ListDataSourcesResponse response) {
      return new ListDataSourcesPage(context, response);
    }

    @Override
    public ApiFuture<ListDataSourcesPage> createPageAsync(
        @Nullable PageContext<ListDataSourcesRequest, ListDataSourcesResponse, DataSource> context,
        ApiFuture<ListDataSourcesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListDataSourcesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListDataSourcesRequest,
          ListDataSourcesResponse,
          DataSource,
          ListDataSourcesPage,
          ListDataSourcesFixedSizeCollection> {

    private ListDataSourcesFixedSizeCollection(
        @Nullable List<ListDataSourcesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListDataSourcesFixedSizeCollection createEmptyCollection() {
      return new ListDataSourcesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListDataSourcesFixedSizeCollection createCollection(
        @Nullable List<ListDataSourcesPage> pages, int collectionSize) {
      return new ListDataSourcesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBackupsPagedResponse
      extends AbstractPagedListResponse<
          ListBackupsRequest,
          ListBackupsResponse,
          Backup,
          ListBackupsPage,
          ListBackupsFixedSizeCollection> {

    public static ApiFuture<ListBackupsPagedResponse> createAsync(
        PageContext<ListBackupsRequest, ListBackupsResponse, Backup> context,
        ApiFuture<ListBackupsResponse> futureResponse) {
      ApiFuture<ListBackupsPage> futurePage =
          ListBackupsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListBackupsPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListBackupsPagedResponse(ListBackupsPage page) {
      super(page, ListBackupsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBackupsPage
      extends AbstractPage<ListBackupsRequest, ListBackupsResponse, Backup, ListBackupsPage> {

    private ListBackupsPage(
        @Nullable PageContext<ListBackupsRequest, ListBackupsResponse, Backup> context,
        @Nullable ListBackupsResponse response) {
      super(context, response);
    }

    private static ListBackupsPage createEmptyPage() {
      return new ListBackupsPage(null, null);
    }

    @Override
    protected ListBackupsPage createPage(
        @Nullable PageContext<ListBackupsRequest, ListBackupsResponse, Backup> context,
        @Nullable ListBackupsResponse response) {
      return new ListBackupsPage(context, response);
    }

    @Override
    public ApiFuture<ListBackupsPage> createPageAsync(
        @Nullable PageContext<ListBackupsRequest, ListBackupsResponse, Backup> context,
        ApiFuture<ListBackupsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBackupsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBackupsRequest,
          ListBackupsResponse,
          Backup,
          ListBackupsPage,
          ListBackupsFixedSizeCollection> {

    private ListBackupsFixedSizeCollection(
        @Nullable List<ListBackupsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBackupsFixedSizeCollection createEmptyCollection() {
      return new ListBackupsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBackupsFixedSizeCollection createCollection(
        @Nullable List<ListBackupsPage> pages, int collectionSize) {
      return new ListBackupsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchBackupsForResourceTypePagedResponse
      extends AbstractPagedListResponse<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          Backup,
          FetchBackupsForResourceTypePage,
          FetchBackupsForResourceTypeFixedSizeCollection> {

    public static ApiFuture<FetchBackupsForResourceTypePagedResponse> createAsync(
        PageContext<FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>
            context,
        ApiFuture<FetchBackupsForResourceTypeResponse> futureResponse) {
      ApiFuture<FetchBackupsForResourceTypePage> futurePage =
          FetchBackupsForResourceTypePage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchBackupsForResourceTypePagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchBackupsForResourceTypePagedResponse(FetchBackupsForResourceTypePage page) {
      super(page, FetchBackupsForResourceTypeFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchBackupsForResourceTypePage
      extends AbstractPage<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          Backup,
          FetchBackupsForResourceTypePage> {

    private FetchBackupsForResourceTypePage(
        @Nullable
            PageContext<
                FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>
            context,
        @Nullable FetchBackupsForResourceTypeResponse response) {
      super(context, response);
    }

    private static FetchBackupsForResourceTypePage createEmptyPage() {
      return new FetchBackupsForResourceTypePage(null, null);
    }

    @Override
    protected FetchBackupsForResourceTypePage createPage(
        @Nullable
            PageContext<
                FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>
            context,
        @Nullable FetchBackupsForResourceTypeResponse response) {
      return new FetchBackupsForResourceTypePage(context, response);
    }

    @Override
    public ApiFuture<FetchBackupsForResourceTypePage> createPageAsync(
        @Nullable
            PageContext<
                FetchBackupsForResourceTypeRequest, FetchBackupsForResourceTypeResponse, Backup>
            context,
        ApiFuture<FetchBackupsForResourceTypeResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchBackupsForResourceTypeFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchBackupsForResourceTypeRequest,
          FetchBackupsForResourceTypeResponse,
          Backup,
          FetchBackupsForResourceTypePage,
          FetchBackupsForResourceTypeFixedSizeCollection> {

    private FetchBackupsForResourceTypeFixedSizeCollection(
        @Nullable List<FetchBackupsForResourceTypePage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchBackupsForResourceTypeFixedSizeCollection createEmptyCollection() {
      return new FetchBackupsForResourceTypeFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchBackupsForResourceTypeFixedSizeCollection createCollection(
        @Nullable List<FetchBackupsForResourceTypePage> pages, int collectionSize) {
      return new FetchBackupsForResourceTypeFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBackupPlansPagedResponse
      extends AbstractPagedListResponse<
          ListBackupPlansRequest,
          ListBackupPlansResponse,
          BackupPlan,
          ListBackupPlansPage,
          ListBackupPlansFixedSizeCollection> {

    public static ApiFuture<ListBackupPlansPagedResponse> createAsync(
        PageContext<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan> context,
        ApiFuture<ListBackupPlansResponse> futureResponse) {
      ApiFuture<ListBackupPlansPage> futurePage =
          ListBackupPlansPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListBackupPlansPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListBackupPlansPagedResponse(ListBackupPlansPage page) {
      super(page, ListBackupPlansFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBackupPlansPage
      extends AbstractPage<
          ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan, ListBackupPlansPage> {

    private ListBackupPlansPage(
        @Nullable PageContext<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan> context,
        @Nullable ListBackupPlansResponse response) {
      super(context, response);
    }

    private static ListBackupPlansPage createEmptyPage() {
      return new ListBackupPlansPage(null, null);
    }

    @Override
    protected ListBackupPlansPage createPage(
        @Nullable PageContext<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan> context,
        @Nullable ListBackupPlansResponse response) {
      return new ListBackupPlansPage(context, response);
    }

    @Override
    public ApiFuture<ListBackupPlansPage> createPageAsync(
        @Nullable PageContext<ListBackupPlansRequest, ListBackupPlansResponse, BackupPlan> context,
        ApiFuture<ListBackupPlansResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBackupPlansFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBackupPlansRequest,
          ListBackupPlansResponse,
          BackupPlan,
          ListBackupPlansPage,
          ListBackupPlansFixedSizeCollection> {

    private ListBackupPlansFixedSizeCollection(
        @Nullable List<ListBackupPlansPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBackupPlansFixedSizeCollection createEmptyCollection() {
      return new ListBackupPlansFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBackupPlansFixedSizeCollection createCollection(
        @Nullable List<ListBackupPlansPage> pages, int collectionSize) {
      return new ListBackupPlansFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBackupPlanRevisionsPagedResponse
      extends AbstractPagedListResponse<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          BackupPlanRevision,
          ListBackupPlanRevisionsPage,
          ListBackupPlanRevisionsFixedSizeCollection> {

    public static ApiFuture<ListBackupPlanRevisionsPagedResponse> createAsync(
        PageContext<
                ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse, BackupPlanRevision>
            context,
        ApiFuture<ListBackupPlanRevisionsResponse> futureResponse) {
      ApiFuture<ListBackupPlanRevisionsPage> futurePage =
          ListBackupPlanRevisionsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListBackupPlanRevisionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListBackupPlanRevisionsPagedResponse(ListBackupPlanRevisionsPage page) {
      super(page, ListBackupPlanRevisionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBackupPlanRevisionsPage
      extends AbstractPage<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          BackupPlanRevision,
          ListBackupPlanRevisionsPage> {

    private ListBackupPlanRevisionsPage(
        @Nullable
            PageContext<
                ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse, BackupPlanRevision>
            context,
        @Nullable ListBackupPlanRevisionsResponse response) {
      super(context, response);
    }

    private static ListBackupPlanRevisionsPage createEmptyPage() {
      return new ListBackupPlanRevisionsPage(null, null);
    }

    @Override
    protected ListBackupPlanRevisionsPage createPage(
        @Nullable
            PageContext<
                ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse, BackupPlanRevision>
            context,
        @Nullable ListBackupPlanRevisionsResponse response) {
      return new ListBackupPlanRevisionsPage(context, response);
    }

    @Override
    public ApiFuture<ListBackupPlanRevisionsPage> createPageAsync(
        @Nullable
            PageContext<
                ListBackupPlanRevisionsRequest, ListBackupPlanRevisionsResponse, BackupPlanRevision>
            context,
        ApiFuture<ListBackupPlanRevisionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBackupPlanRevisionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBackupPlanRevisionsRequest,
          ListBackupPlanRevisionsResponse,
          BackupPlanRevision,
          ListBackupPlanRevisionsPage,
          ListBackupPlanRevisionsFixedSizeCollection> {

    private ListBackupPlanRevisionsFixedSizeCollection(
        @Nullable List<ListBackupPlanRevisionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBackupPlanRevisionsFixedSizeCollection createEmptyCollection() {
      return new ListBackupPlanRevisionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBackupPlanRevisionsFixedSizeCollection createCollection(
        @Nullable List<ListBackupPlanRevisionsPage> pages, int collectionSize) {
      return new ListBackupPlanRevisionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBackupPlanAssociationsPagedResponse
      extends AbstractPagedListResponse<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          BackupPlanAssociation,
          ListBackupPlanAssociationsPage,
          ListBackupPlanAssociationsFixedSizeCollection> {

    public static ApiFuture<ListBackupPlanAssociationsPagedResponse> createAsync(
        PageContext<
                ListBackupPlanAssociationsRequest,
                ListBackupPlanAssociationsResponse,
                BackupPlanAssociation>
            context,
        ApiFuture<ListBackupPlanAssociationsResponse> futureResponse) {
      ApiFuture<ListBackupPlanAssociationsPage> futurePage =
          ListBackupPlanAssociationsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListBackupPlanAssociationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListBackupPlanAssociationsPagedResponse(ListBackupPlanAssociationsPage page) {
      super(page, ListBackupPlanAssociationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBackupPlanAssociationsPage
      extends AbstractPage<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          BackupPlanAssociation,
          ListBackupPlanAssociationsPage> {

    private ListBackupPlanAssociationsPage(
        @Nullable
            PageContext<
                ListBackupPlanAssociationsRequest,
                ListBackupPlanAssociationsResponse,
                BackupPlanAssociation>
            context,
        @Nullable ListBackupPlanAssociationsResponse response) {
      super(context, response);
    }

    private static ListBackupPlanAssociationsPage createEmptyPage() {
      return new ListBackupPlanAssociationsPage(null, null);
    }

    @Override
    protected ListBackupPlanAssociationsPage createPage(
        @Nullable
            PageContext<
                ListBackupPlanAssociationsRequest,
                ListBackupPlanAssociationsResponse,
                BackupPlanAssociation>
            context,
        @Nullable ListBackupPlanAssociationsResponse response) {
      return new ListBackupPlanAssociationsPage(context, response);
    }

    @Override
    public ApiFuture<ListBackupPlanAssociationsPage> createPageAsync(
        @Nullable
            PageContext<
                ListBackupPlanAssociationsRequest,
                ListBackupPlanAssociationsResponse,
                BackupPlanAssociation>
            context,
        ApiFuture<ListBackupPlanAssociationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBackupPlanAssociationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBackupPlanAssociationsRequest,
          ListBackupPlanAssociationsResponse,
          BackupPlanAssociation,
          ListBackupPlanAssociationsPage,
          ListBackupPlanAssociationsFixedSizeCollection> {

    private ListBackupPlanAssociationsFixedSizeCollection(
        @Nullable List<ListBackupPlanAssociationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBackupPlanAssociationsFixedSizeCollection createEmptyCollection() {
      return new ListBackupPlanAssociationsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBackupPlanAssociationsFixedSizeCollection createCollection(
        @Nullable List<ListBackupPlanAssociationsPage> pages, int collectionSize) {
      return new ListBackupPlanAssociationsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchBackupPlanAssociationsForResourceTypePagedResponse
      extends AbstractPagedListResponse<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          BackupPlanAssociation,
          FetchBackupPlanAssociationsForResourceTypePage,
          FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection> {

    public static ApiFuture<FetchBackupPlanAssociationsForResourceTypePagedResponse> createAsync(
        PageContext<
                FetchBackupPlanAssociationsForResourceTypeRequest,
                FetchBackupPlanAssociationsForResourceTypeResponse,
                BackupPlanAssociation>
            context,
        ApiFuture<FetchBackupPlanAssociationsForResourceTypeResponse> futureResponse) {
      ApiFuture<FetchBackupPlanAssociationsForResourceTypePage> futurePage =
          FetchBackupPlanAssociationsForResourceTypePage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchBackupPlanAssociationsForResourceTypePagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchBackupPlanAssociationsForResourceTypePagedResponse(
        FetchBackupPlanAssociationsForResourceTypePage page) {
      super(
          page,
          FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchBackupPlanAssociationsForResourceTypePage
      extends AbstractPage<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          BackupPlanAssociation,
          FetchBackupPlanAssociationsForResourceTypePage> {

    private FetchBackupPlanAssociationsForResourceTypePage(
        @Nullable
            PageContext<
                FetchBackupPlanAssociationsForResourceTypeRequest,
                FetchBackupPlanAssociationsForResourceTypeResponse,
                BackupPlanAssociation>
            context,
        @Nullable FetchBackupPlanAssociationsForResourceTypeResponse response) {
      super(context, response);
    }

    private static FetchBackupPlanAssociationsForResourceTypePage createEmptyPage() {
      return new FetchBackupPlanAssociationsForResourceTypePage(null, null);
    }

    @Override
    protected FetchBackupPlanAssociationsForResourceTypePage createPage(
        @Nullable
            PageContext<
                FetchBackupPlanAssociationsForResourceTypeRequest,
                FetchBackupPlanAssociationsForResourceTypeResponse,
                BackupPlanAssociation>
            context,
        @Nullable FetchBackupPlanAssociationsForResourceTypeResponse response) {
      return new FetchBackupPlanAssociationsForResourceTypePage(context, response);
    }

    @Override
    public ApiFuture<FetchBackupPlanAssociationsForResourceTypePage> createPageAsync(
        @Nullable
            PageContext<
                FetchBackupPlanAssociationsForResourceTypeRequest,
                FetchBackupPlanAssociationsForResourceTypeResponse,
                BackupPlanAssociation>
            context,
        ApiFuture<FetchBackupPlanAssociationsForResourceTypeResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchBackupPlanAssociationsForResourceTypeRequest,
          FetchBackupPlanAssociationsForResourceTypeResponse,
          BackupPlanAssociation,
          FetchBackupPlanAssociationsForResourceTypePage,
          FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection> {

    private FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection(
        @Nullable List<FetchBackupPlanAssociationsForResourceTypePage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection
        createEmptyCollection() {
      return new FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection createCollection(
        @Nullable List<FetchBackupPlanAssociationsForResourceTypePage> pages, int collectionSize) {
      return new FetchBackupPlanAssociationsForResourceTypeFixedSizeCollection(
          pages, collectionSize);
    }
  }

  public static class ListDataSourceReferencesPagedResponse
      extends AbstractPagedListResponse<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          DataSourceReference,
          ListDataSourceReferencesPage,
          ListDataSourceReferencesFixedSizeCollection> {

    public static ApiFuture<ListDataSourceReferencesPagedResponse> createAsync(
        PageContext<
                ListDataSourceReferencesRequest,
                ListDataSourceReferencesResponse,
                DataSourceReference>
            context,
        ApiFuture<ListDataSourceReferencesResponse> futureResponse) {
      ApiFuture<ListDataSourceReferencesPage> futurePage =
          ListDataSourceReferencesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListDataSourceReferencesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListDataSourceReferencesPagedResponse(ListDataSourceReferencesPage page) {
      super(page, ListDataSourceReferencesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListDataSourceReferencesPage
      extends AbstractPage<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          DataSourceReference,
          ListDataSourceReferencesPage> {

    private ListDataSourceReferencesPage(
        @Nullable
            PageContext<
                ListDataSourceReferencesRequest,
                ListDataSourceReferencesResponse,
                DataSourceReference>
            context,
        @Nullable ListDataSourceReferencesResponse response) {
      super(context, response);
    }

    private static ListDataSourceReferencesPage createEmptyPage() {
      return new ListDataSourceReferencesPage(null, null);
    }

    @Override
    protected ListDataSourceReferencesPage createPage(
        @Nullable
            PageContext<
                ListDataSourceReferencesRequest,
                ListDataSourceReferencesResponse,
                DataSourceReference>
            context,
        @Nullable ListDataSourceReferencesResponse response) {
      return new ListDataSourceReferencesPage(context, response);
    }

    @Override
    public ApiFuture<ListDataSourceReferencesPage> createPageAsync(
        @Nullable
            PageContext<
                ListDataSourceReferencesRequest,
                ListDataSourceReferencesResponse,
                DataSourceReference>
            context,
        ApiFuture<ListDataSourceReferencesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListDataSourceReferencesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListDataSourceReferencesRequest,
          ListDataSourceReferencesResponse,
          DataSourceReference,
          ListDataSourceReferencesPage,
          ListDataSourceReferencesFixedSizeCollection> {

    private ListDataSourceReferencesFixedSizeCollection(
        @Nullable List<ListDataSourceReferencesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListDataSourceReferencesFixedSizeCollection createEmptyCollection() {
      return new ListDataSourceReferencesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListDataSourceReferencesFixedSizeCollection createCollection(
        @Nullable List<ListDataSourceReferencesPage> pages, int collectionSize) {
      return new ListDataSourceReferencesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class FetchDataSourceReferencesForResourceTypePagedResponse
      extends AbstractPagedListResponse<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          DataSourceReference,
          FetchDataSourceReferencesForResourceTypePage,
          FetchDataSourceReferencesForResourceTypeFixedSizeCollection> {

    public static ApiFuture<FetchDataSourceReferencesForResourceTypePagedResponse> createAsync(
        PageContext<
                FetchDataSourceReferencesForResourceTypeRequest,
                FetchDataSourceReferencesForResourceTypeResponse,
                DataSourceReference>
            context,
        ApiFuture<FetchDataSourceReferencesForResourceTypeResponse> futureResponse) {
      ApiFuture<FetchDataSourceReferencesForResourceTypePage> futurePage =
          FetchDataSourceReferencesForResourceTypePage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new FetchDataSourceReferencesForResourceTypePagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private FetchDataSourceReferencesForResourceTypePagedResponse(
        FetchDataSourceReferencesForResourceTypePage page) {
      super(
          page,
          FetchDataSourceReferencesForResourceTypeFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class FetchDataSourceReferencesForResourceTypePage
      extends AbstractPage<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          DataSourceReference,
          FetchDataSourceReferencesForResourceTypePage> {

    private FetchDataSourceReferencesForResourceTypePage(
        @Nullable
            PageContext<
                FetchDataSourceReferencesForResourceTypeRequest,
                FetchDataSourceReferencesForResourceTypeResponse,
                DataSourceReference>
            context,
        @Nullable FetchDataSourceReferencesForResourceTypeResponse response) {
      super(context, response);
    }

    private static FetchDataSourceReferencesForResourceTypePage createEmptyPage() {
      return new FetchDataSourceReferencesForResourceTypePage(null, null);
    }

    @Override
    protected FetchDataSourceReferencesForResourceTypePage createPage(
        @Nullable
            PageContext<
                FetchDataSourceReferencesForResourceTypeRequest,
                FetchDataSourceReferencesForResourceTypeResponse,
                DataSourceReference>
            context,
        @Nullable FetchDataSourceReferencesForResourceTypeResponse response) {
      return new FetchDataSourceReferencesForResourceTypePage(context, response);
    }

    @Override
    public ApiFuture<FetchDataSourceReferencesForResourceTypePage> createPageAsync(
        @Nullable
            PageContext<
                FetchDataSourceReferencesForResourceTypeRequest,
                FetchDataSourceReferencesForResourceTypeResponse,
                DataSourceReference>
            context,
        ApiFuture<FetchDataSourceReferencesForResourceTypeResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class FetchDataSourceReferencesForResourceTypeFixedSizeCollection
      extends AbstractFixedSizeCollection<
          FetchDataSourceReferencesForResourceTypeRequest,
          FetchDataSourceReferencesForResourceTypeResponse,
          DataSourceReference,
          FetchDataSourceReferencesForResourceTypePage,
          FetchDataSourceReferencesForResourceTypeFixedSizeCollection> {

    private FetchDataSourceReferencesForResourceTypeFixedSizeCollection(
        @Nullable List<FetchDataSourceReferencesForResourceTypePage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static FetchDataSourceReferencesForResourceTypeFixedSizeCollection
        createEmptyCollection() {
      return new FetchDataSourceReferencesForResourceTypeFixedSizeCollection(null, 0);
    }

    @Override
    protected FetchDataSourceReferencesForResourceTypeFixedSizeCollection createCollection(
        @Nullable List<FetchDataSourceReferencesForResourceTypePage> pages, int collectionSize) {
      return new FetchDataSourceReferencesForResourceTypeFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAutoProtectionPoliciesPagedResponse
      extends AbstractPagedListResponse<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          AutoProtectionPolicy,
          ListAutoProtectionPoliciesPage,
          ListAutoProtectionPoliciesFixedSizeCollection> {

    public static ApiFuture<ListAutoProtectionPoliciesPagedResponse> createAsync(
        PageContext<
                ListAutoProtectionPoliciesRequest,
                ListAutoProtectionPoliciesResponse,
                AutoProtectionPolicy>
            context,
        ApiFuture<ListAutoProtectionPoliciesResponse> futureResponse) {
      ApiFuture<ListAutoProtectionPoliciesPage> futurePage =
          ListAutoProtectionPoliciesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAutoProtectionPoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAutoProtectionPoliciesPagedResponse(ListAutoProtectionPoliciesPage page) {
      super(page, ListAutoProtectionPoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAutoProtectionPoliciesPage
      extends AbstractPage<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          AutoProtectionPolicy,
          ListAutoProtectionPoliciesPage> {

    private ListAutoProtectionPoliciesPage(
        @Nullable
            PageContext<
                ListAutoProtectionPoliciesRequest,
                ListAutoProtectionPoliciesResponse,
                AutoProtectionPolicy>
            context,
        @Nullable ListAutoProtectionPoliciesResponse response) {
      super(context, response);
    }

    private static ListAutoProtectionPoliciesPage createEmptyPage() {
      return new ListAutoProtectionPoliciesPage(null, null);
    }

    @Override
    protected ListAutoProtectionPoliciesPage createPage(
        @Nullable
            PageContext<
                ListAutoProtectionPoliciesRequest,
                ListAutoProtectionPoliciesResponse,
                AutoProtectionPolicy>
            context,
        @Nullable ListAutoProtectionPoliciesResponse response) {
      return new ListAutoProtectionPoliciesPage(context, response);
    }

    @Override
    public ApiFuture<ListAutoProtectionPoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                ListAutoProtectionPoliciesRequest,
                ListAutoProtectionPoliciesResponse,
                AutoProtectionPolicy>
            context,
        ApiFuture<ListAutoProtectionPoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAutoProtectionPoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAutoProtectionPoliciesRequest,
          ListAutoProtectionPoliciesResponse,
          AutoProtectionPolicy,
          ListAutoProtectionPoliciesPage,
          ListAutoProtectionPoliciesFixedSizeCollection> {

    private ListAutoProtectionPoliciesFixedSizeCollection(
        @Nullable List<ListAutoProtectionPoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAutoProtectionPoliciesFixedSizeCollection createEmptyCollection() {
      return new ListAutoProtectionPoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAutoProtectionPoliciesFixedSizeCollection createCollection(
        @Nullable List<ListAutoProtectionPoliciesPage> pages, int collectionSize) {
      return new ListAutoProtectionPoliciesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAutoProtectionPolicyBindingsPagedResponse
      extends AbstractPagedListResponse<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          AutoProtectionPolicyBinding,
          ListAutoProtectionPolicyBindingsPage,
          ListAutoProtectionPolicyBindingsFixedSizeCollection> {

    public static ApiFuture<ListAutoProtectionPolicyBindingsPagedResponse> createAsync(
        PageContext<
                ListAutoProtectionPolicyBindingsRequest,
                ListAutoProtectionPolicyBindingsResponse,
                AutoProtectionPolicyBinding>
            context,
        ApiFuture<ListAutoProtectionPolicyBindingsResponse> futureResponse) {
      ApiFuture<ListAutoProtectionPolicyBindingsPage> futurePage =
          ListAutoProtectionPolicyBindingsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAutoProtectionPolicyBindingsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAutoProtectionPolicyBindingsPagedResponse(
        ListAutoProtectionPolicyBindingsPage page) {
      super(page, ListAutoProtectionPolicyBindingsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAutoProtectionPolicyBindingsPage
      extends AbstractPage<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          AutoProtectionPolicyBinding,
          ListAutoProtectionPolicyBindingsPage> {

    private ListAutoProtectionPolicyBindingsPage(
        @Nullable
            PageContext<
                ListAutoProtectionPolicyBindingsRequest,
                ListAutoProtectionPolicyBindingsResponse,
                AutoProtectionPolicyBinding>
            context,
        @Nullable ListAutoProtectionPolicyBindingsResponse response) {
      super(context, response);
    }

    private static ListAutoProtectionPolicyBindingsPage createEmptyPage() {
      return new ListAutoProtectionPolicyBindingsPage(null, null);
    }

    @Override
    protected ListAutoProtectionPolicyBindingsPage createPage(
        @Nullable
            PageContext<
                ListAutoProtectionPolicyBindingsRequest,
                ListAutoProtectionPolicyBindingsResponse,
                AutoProtectionPolicyBinding>
            context,
        @Nullable ListAutoProtectionPolicyBindingsResponse response) {
      return new ListAutoProtectionPolicyBindingsPage(context, response);
    }

    @Override
    public ApiFuture<ListAutoProtectionPolicyBindingsPage> createPageAsync(
        @Nullable
            PageContext<
                ListAutoProtectionPolicyBindingsRequest,
                ListAutoProtectionPolicyBindingsResponse,
                AutoProtectionPolicyBinding>
            context,
        ApiFuture<ListAutoProtectionPolicyBindingsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAutoProtectionPolicyBindingsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAutoProtectionPolicyBindingsRequest,
          ListAutoProtectionPolicyBindingsResponse,
          AutoProtectionPolicyBinding,
          ListAutoProtectionPolicyBindingsPage,
          ListAutoProtectionPolicyBindingsFixedSizeCollection> {

    private ListAutoProtectionPolicyBindingsFixedSizeCollection(
        @Nullable List<ListAutoProtectionPolicyBindingsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAutoProtectionPolicyBindingsFixedSizeCollection createEmptyCollection() {
      return new ListAutoProtectionPolicyBindingsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAutoProtectionPolicyBindingsFixedSizeCollection createCollection(
        @Nullable List<ListAutoProtectionPolicyBindingsPage> pages, int collectionSize) {
      return new ListAutoProtectionPolicyBindingsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAppliedAutoProtectionPoliciesPagedResponse
      extends AbstractPagedListResponse<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          AppliedAutoProtectionPolicy,
          ListAppliedAutoProtectionPoliciesPage,
          ListAppliedAutoProtectionPoliciesFixedSizeCollection> {

    public static ApiFuture<ListAppliedAutoProtectionPoliciesPagedResponse> createAsync(
        PageContext<
                ListAppliedAutoProtectionPoliciesRequest,
                ListAppliedAutoProtectionPoliciesResponse,
                AppliedAutoProtectionPolicy>
            context,
        ApiFuture<ListAppliedAutoProtectionPoliciesResponse> futureResponse) {
      ApiFuture<ListAppliedAutoProtectionPoliciesPage> futurePage =
          ListAppliedAutoProtectionPoliciesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAppliedAutoProtectionPoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAppliedAutoProtectionPoliciesPagedResponse(
        ListAppliedAutoProtectionPoliciesPage page) {
      super(page, ListAppliedAutoProtectionPoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAppliedAutoProtectionPoliciesPage
      extends AbstractPage<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          AppliedAutoProtectionPolicy,
          ListAppliedAutoProtectionPoliciesPage> {

    private ListAppliedAutoProtectionPoliciesPage(
        @Nullable
            PageContext<
                ListAppliedAutoProtectionPoliciesRequest,
                ListAppliedAutoProtectionPoliciesResponse,
                AppliedAutoProtectionPolicy>
            context,
        @Nullable ListAppliedAutoProtectionPoliciesResponse response) {
      super(context, response);
    }

    private static ListAppliedAutoProtectionPoliciesPage createEmptyPage() {
      return new ListAppliedAutoProtectionPoliciesPage(null, null);
    }

    @Override
    protected ListAppliedAutoProtectionPoliciesPage createPage(
        @Nullable
            PageContext<
                ListAppliedAutoProtectionPoliciesRequest,
                ListAppliedAutoProtectionPoliciesResponse,
                AppliedAutoProtectionPolicy>
            context,
        @Nullable ListAppliedAutoProtectionPoliciesResponse response) {
      return new ListAppliedAutoProtectionPoliciesPage(context, response);
    }

    @Override
    public ApiFuture<ListAppliedAutoProtectionPoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                ListAppliedAutoProtectionPoliciesRequest,
                ListAppliedAutoProtectionPoliciesResponse,
                AppliedAutoProtectionPolicy>
            context,
        ApiFuture<ListAppliedAutoProtectionPoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAppliedAutoProtectionPoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAppliedAutoProtectionPoliciesRequest,
          ListAppliedAutoProtectionPoliciesResponse,
          AppliedAutoProtectionPolicy,
          ListAppliedAutoProtectionPoliciesPage,
          ListAppliedAutoProtectionPoliciesFixedSizeCollection> {

    private ListAppliedAutoProtectionPoliciesFixedSizeCollection(
        @Nullable List<ListAppliedAutoProtectionPoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAppliedAutoProtectionPoliciesFixedSizeCollection createEmptyCollection() {
      return new ListAppliedAutoProtectionPoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAppliedAutoProtectionPoliciesFixedSizeCollection createCollection(
        @Nullable List<ListAppliedAutoProtectionPoliciesPage> pages, int collectionSize) {
      return new ListAppliedAutoProtectionPoliciesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListBindingMatchingResourcesPagedResponse
      extends AbstractPagedListResponse<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          BindingMatchingResource,
          ListBindingMatchingResourcesPage,
          ListBindingMatchingResourcesFixedSizeCollection> {

    public static ApiFuture<ListBindingMatchingResourcesPagedResponse> createAsync(
        PageContext<
                ListBindingMatchingResourcesRequest,
                ListBindingMatchingResourcesResponse,
                BindingMatchingResource>
            context,
        ApiFuture<ListBindingMatchingResourcesResponse> futureResponse) {
      ApiFuture<ListBindingMatchingResourcesPage> futurePage =
          ListBindingMatchingResourcesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListBindingMatchingResourcesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListBindingMatchingResourcesPagedResponse(ListBindingMatchingResourcesPage page) {
      super(page, ListBindingMatchingResourcesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBindingMatchingResourcesPage
      extends AbstractPage<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          BindingMatchingResource,
          ListBindingMatchingResourcesPage> {

    private ListBindingMatchingResourcesPage(
        @Nullable
            PageContext<
                ListBindingMatchingResourcesRequest,
                ListBindingMatchingResourcesResponse,
                BindingMatchingResource>
            context,
        @Nullable ListBindingMatchingResourcesResponse response) {
      super(context, response);
    }

    private static ListBindingMatchingResourcesPage createEmptyPage() {
      return new ListBindingMatchingResourcesPage(null, null);
    }

    @Override
    protected ListBindingMatchingResourcesPage createPage(
        @Nullable
            PageContext<
                ListBindingMatchingResourcesRequest,
                ListBindingMatchingResourcesResponse,
                BindingMatchingResource>
            context,
        @Nullable ListBindingMatchingResourcesResponse response) {
      return new ListBindingMatchingResourcesPage(context, response);
    }

    @Override
    public ApiFuture<ListBindingMatchingResourcesPage> createPageAsync(
        @Nullable
            PageContext<
                ListBindingMatchingResourcesRequest,
                ListBindingMatchingResourcesResponse,
                BindingMatchingResource>
            context,
        ApiFuture<ListBindingMatchingResourcesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBindingMatchingResourcesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBindingMatchingResourcesRequest,
          ListBindingMatchingResourcesResponse,
          BindingMatchingResource,
          ListBindingMatchingResourcesPage,
          ListBindingMatchingResourcesFixedSizeCollection> {

    private ListBindingMatchingResourcesFixedSizeCollection(
        @Nullable List<ListBindingMatchingResourcesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBindingMatchingResourcesFixedSizeCollection createEmptyCollection() {
      return new ListBindingMatchingResourcesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBindingMatchingResourcesFixedSizeCollection createCollection(
        @Nullable List<ListBindingMatchingResourcesPage> pages, int collectionSize) {
      return new ListBindingMatchingResourcesFixedSizeCollection(pages, collectionSize);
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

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

package com.google.cloud.auditmanager.v1;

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
import com.google.cloud.auditmanager.v1.stub.AuditManagerStub;
import com.google.cloud.auditmanager.v1.stub.AuditManagerStubSettings;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.common.util.concurrent.MoreExecutors;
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
 * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
 *   EnrollmentStatusScopeName parent =
 *       EnrollmentStatusScopeName.ofFolderLocationName("[FOLDER]", "[LOCATION]");
 *   AuditSchedule auditSchedule = AuditSchedule.newBuilder().build();
 *   String auditScheduleId = "auditScheduleId1594553421";
 *   AuditSchedule response =
 *       auditManagerClient.createAuditSchedule(parent, auditSchedule, auditScheduleId);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the AuditManagerClient object to clean up resources such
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
 *      <td><p> CreateAuditSchedule</td>
 *      <td><p> Creates a new audit schedule in a given location for an organization, folder, or project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createAuditSchedule(CreateAuditScheduleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createAuditSchedule(EnrollmentStatusScopeName parent, AuditSchedule auditSchedule, String auditScheduleId)
 *           <li><p> createAuditSchedule(LocationName parent, AuditSchedule auditSchedule, String auditScheduleId)
 *           <li><p> createAuditSchedule(String parent, AuditSchedule auditSchedule, String auditScheduleId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createAuditScheduleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateAuditSchedule</td>
 *      <td><p> Updates an existing audit schedule.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateAuditSchedule(UpdateAuditScheduleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateAuditSchedule(AuditSchedule auditSchedule, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateAuditScheduleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAuditSchedule</td>
 *      <td><p> Gets details of a single audit schedule.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAuditSchedule(GetAuditScheduleRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAuditSchedule(AuditScheduleName name)
 *           <li><p> getAuditSchedule(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAuditScheduleCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAuditSchedules</td>
 *      <td><p> Lists audit schedules in a given location for an organization, folder, or project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAuditSchedules(ListAuditSchedulesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAuditSchedules(EnrollmentStatusScopeName parent)
 *           <li><p> listAuditSchedules(LocationName parent)
 *           <li><p> listAuditSchedules(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAuditSchedulesPagedCallable()
 *           <li><p> listAuditSchedulesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> EnrollResource</td>
 *      <td><p> Adds your project, folder, or organization to Audit Manager. This method creates the Audit Manager service agent in your workload and grants required permissions to the service agent. If you make this request on a workload that's already enrolled, then this method overrides the existing set of destinations.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> enrollResource(EnrollResourceRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> enrollResource(String scope, List&lt;EnrollResourceRequest.EligibleDestination&gt; destinations)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> enrollResourceCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GenerateAuditScopeReport</td>
 *      <td><p> Generates an audit scope report for the given standard.
 * <p>  The report includes the following:
 * <ul>
 * <li>  The technical attributes and constraints that Audit Manager uses to   verify your compliance with a framework.
 * <li>  A list of Google Cloud services and resources that are within the   scope of the framework.
 * </ul></td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> generateAuditScopeReport(GenerateAuditScopeReportRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> generateAuditScopeReport(String scope, String complianceStandard, GenerateAuditScopeReportRequest.AuditScopeReportFormat reportFormat)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> generateAuditScopeReportCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GenerateAuditReport</td>
 *      <td><p> Registers audit report generation requests. This method returns the operation identifier that you can use to track the report generation progress.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> generateAuditReportAsync(GenerateAuditReportRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> generateAuditReportAsync(String scope, String gcsUri, String complianceStandard, GenerateAuditReportRequest.AuditReportFormat reportFormat)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> generateAuditReportOperationCallable()
 *           <li><p> generateAuditReportCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListAuditReports</td>
 *      <td><p> Lists the audit reports for the organization, folder, or project that you specify as the parent scope.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAuditReports(ListAuditReportsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAuditReports(EnrollmentStatusScopeName parent)
 *           <li><p> listAuditReports(LocationName parent)
 *           <li><p> listAuditReports(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAuditReportsPagedCallable()
 *           <li><p> listAuditReportsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAuditReport</td>
 *      <td><p> Gets the full metadata and findings for an audit report.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAuditReport(GetAuditReportRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAuditReport(AuditReportName name)
 *           <li><p> getAuditReport(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAuditReportCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetResourceEnrollmentStatus</td>
 *      <td><p> Gets a resource and its enrollment status.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getResourceEnrollmentStatus(GetResourceEnrollmentStatusRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getResourceEnrollmentStatus(ResourceEnrollmentStatusName name)
 *           <li><p> getResourceEnrollmentStatus(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getResourceEnrollmentStatusCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListResourceEnrollmentStatuses</td>
 *      <td><p> Lists all the folders and projects in an organization or folder, along with their enrollments.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listResourceEnrollmentStatuses(ListResourceEnrollmentStatusesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listResourceEnrollmentStatuses(EnrollmentStatusScopeName parent)
 *           <li><p> listResourceEnrollmentStatuses(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listResourceEnrollmentStatusesPagedCallable()
 *           <li><p> listResourceEnrollmentStatusesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListControls</td>
 *      <td><p> Lists the controls that you must implement to become compliant to a regulatory standard.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listControls(ListControlsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listControls(StandardName parent)
 *           <li><p> listControls(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listControlsPagedCallable()
 *           <li><p> listControlsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DownloadCertifications</td>
 *      <td><p> Download multiple compliance documents in a single zip file.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> downloadCertifications(DownloadCertificationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> downloadCertifications(String name, String certificationFramework)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> downloadCertificationsCallable()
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
 *  </table>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. To assist with
 * these names, generated resource name classes (ending in {@code Name}) provide static {@code of},
 * {@code format}, {@code parse}, and {@code isParsableFrom} methods to construct, validate, and
 * extract individual identifiers from resource names.
 *
 * <p>This class can be customized by passing in a custom instance of AuditManagerSettings to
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
 * AuditManagerSettings auditManagerSettings =
 *     AuditManagerSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * AuditManagerClient auditManagerClient = AuditManagerClient.create(auditManagerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * auditManagerClient.close();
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
 * AuditManagerSettings auditManagerSettings =
 *     AuditManagerSettings.newBuilder().setEndpoint(myEndpoint).build();
 * AuditManagerClient auditManagerClient = AuditManagerClient.create(auditManagerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * auditManagerClient.close();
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
 * AuditManagerSettings auditManagerSettings = AuditManagerSettings.newHttpJsonBuilder().build();
 * AuditManagerClient auditManagerClient = AuditManagerClient.create(auditManagerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * auditManagerClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class AuditManagerClient implements BackgroundResource {
  private final @Nullable AuditManagerSettings settings;
  private final AuditManagerStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of AuditManagerClient with default settings. */
  public static final AuditManagerClient create() throws IOException {
    return create(AuditManagerSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of AuditManagerClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final AuditManagerClient create(AuditManagerSettings settings) throws IOException {
    return new AuditManagerClient(settings);
  }

  /**
   * Constructs an instance of AuditManagerClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(AuditManagerSettings).
   */
  public static final AuditManagerClient create(AuditManagerStub stub) {
    return new AuditManagerClient(stub);
  }

  /**
   * Constructs an instance of AuditManagerClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected AuditManagerClient(AuditManagerSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((AuditManagerStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected AuditManagerClient(AuditManagerStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable AuditManagerSettings getSettings() {
    return settings;
  }

  public AuditManagerStub getStub() {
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
   * Creates a new audit schedule in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollmentStatusScopeName parent =
   *       EnrollmentStatusScopeName.ofFolderLocationName("[FOLDER]", "[LOCATION]");
   *   AuditSchedule auditSchedule = AuditSchedule.newBuilder().build();
   *   String auditScheduleId = "auditScheduleId1594553421";
   *   AuditSchedule response =
   *       auditManagerClient.createAuditSchedule(parent, auditSchedule, auditScheduleId);
   * }
   * }</pre>
   *
   * @param parent Required. Project, folder, or organization that this audit schedule is for, in
   *     one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param auditSchedule Required. Audit schedule to create.
   * @param auditScheduleId Required. ID to use for the audit schedule, which becomes the final
   *     component of the audit schedule's resource name.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule createAuditSchedule(
      @Nullable EnrollmentStatusScopeName parent,
      AuditSchedule auditSchedule,
      String auditScheduleId) {
    CreateAuditScheduleRequest request =
        CreateAuditScheduleRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAuditSchedule(auditSchedule)
            .setAuditScheduleId(auditScheduleId)
            .build();
    return createAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new audit schedule in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   AuditSchedule auditSchedule = AuditSchedule.newBuilder().build();
   *   String auditScheduleId = "auditScheduleId1594553421";
   *   AuditSchedule response =
   *       auditManagerClient.createAuditSchedule(parent, auditSchedule, auditScheduleId);
   * }
   * }</pre>
   *
   * @param parent Required. Project, folder, or organization that this audit schedule is for, in
   *     one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param auditSchedule Required. Audit schedule to create.
   * @param auditScheduleId Required. ID to use for the audit schedule, which becomes the final
   *     component of the audit schedule's resource name.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule createAuditSchedule(
      @Nullable LocationName parent, AuditSchedule auditSchedule, String auditScheduleId) {
    CreateAuditScheduleRequest request =
        CreateAuditScheduleRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setAuditSchedule(auditSchedule)
            .setAuditScheduleId(auditScheduleId)
            .build();
    return createAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new audit schedule in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   AuditSchedule auditSchedule = AuditSchedule.newBuilder().build();
   *   String auditScheduleId = "auditScheduleId1594553421";
   *   AuditSchedule response =
   *       auditManagerClient.createAuditSchedule(parent, auditSchedule, auditScheduleId);
   * }
   * }</pre>
   *
   * @param parent Required. Project, folder, or organization that this audit schedule is for, in
   *     one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param auditSchedule Required. Audit schedule to create.
   * @param auditScheduleId Required. ID to use for the audit schedule, which becomes the final
   *     component of the audit schedule's resource name.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule createAuditSchedule(
      String parent, AuditSchedule auditSchedule, String auditScheduleId) {
    CreateAuditScheduleRequest request =
        CreateAuditScheduleRequest.newBuilder()
            .setParent(parent)
            .setAuditSchedule(auditSchedule)
            .setAuditScheduleId(auditScheduleId)
            .build();
    return createAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new audit schedule in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   CreateAuditScheduleRequest request =
   *       CreateAuditScheduleRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAuditSchedule(AuditSchedule.newBuilder().build())
   *           .setAuditScheduleId("auditScheduleId1594553421")
   *           .setValidateOnly(true)
   *           .build();
   *   AuditSchedule response = auditManagerClient.createAuditSchedule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule createAuditSchedule(CreateAuditScheduleRequest request) {
    return createAuditScheduleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createAuditSchedule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Creates a new audit schedule in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   CreateAuditScheduleRequest request =
   *       CreateAuditScheduleRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setAuditSchedule(AuditSchedule.newBuilder().build())
   *           .setAuditScheduleId("auditScheduleId1594553421")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<AuditSchedule> future =
   *       auditManagerClient.createAuditScheduleCallable().futureCall(request);
   *   // Do something.
   *   AuditSchedule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateAuditScheduleRequest, AuditSchedule>
      createAuditScheduleCallable() {
    return stub.createAuditScheduleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an existing audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   AuditSchedule auditSchedule = AuditSchedule.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   AuditSchedule response = auditManagerClient.updateAuditSchedule(auditSchedule, updateMask);
   * }
   * }</pre>
   *
   * @param auditSchedule Required. Audit schedule to update.
   * @param updateMask Optional. List of fields to update.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule updateAuditSchedule(
      AuditSchedule auditSchedule, FieldMask updateMask) {
    UpdateAuditScheduleRequest request =
        UpdateAuditScheduleRequest.newBuilder()
            .setAuditSchedule(auditSchedule)
            .setUpdateMask(updateMask)
            .build();
    return updateAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates an existing audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   UpdateAuditScheduleRequest request =
   *       UpdateAuditScheduleRequest.newBuilder()
   *           .setAuditSchedule(AuditSchedule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setValidateOnly(true)
   *           .build();
   *   AuditSchedule response = auditManagerClient.updateAuditSchedule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule updateAuditSchedule(UpdateAuditScheduleRequest request) {
    return updateAuditScheduleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateAuditSchedule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Updates an existing audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   UpdateAuditScheduleRequest request =
   *       UpdateAuditScheduleRequest.newBuilder()
   *           .setAuditSchedule(AuditSchedule.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<AuditSchedule> future =
   *       auditManagerClient.updateAuditScheduleCallable().futureCall(request);
   *   // Do something.
   *   AuditSchedule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateAuditScheduleRequest, AuditSchedule>
      updateAuditScheduleCallable() {
    return stub.updateAuditScheduleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   AuditScheduleName name =
   *       AuditScheduleName.ofProjectLocationAuditScheduleName(
   *           "[PROJECT]", "[LOCATION]", "[AUDIT_SCHEDULE]");
   *   AuditSchedule response = auditManagerClient.getAuditSchedule(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the audit schedule to retrieve, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/auditSchedules/{audit_schedule}`
   *       <li>`folders/{folder}/locations/{location}/auditSchedules/{audit_schedule}`
   *       <li>`organizations/{organization}/locations/{location}/auditSchedules/{audit_schedule}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule getAuditSchedule(@Nullable AuditScheduleName name) {
    GetAuditScheduleRequest request =
        GetAuditScheduleRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String name =
   *       AuditScheduleName.ofProjectLocationAuditScheduleName(
   *               "[PROJECT]", "[LOCATION]", "[AUDIT_SCHEDULE]")
   *           .toString();
   *   AuditSchedule response = auditManagerClient.getAuditSchedule(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the audit schedule to retrieve, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/auditSchedules/{audit_schedule}`
   *       <li>`folders/{folder}/locations/{location}/auditSchedules/{audit_schedule}`
   *       <li>`organizations/{organization}/locations/{location}/auditSchedules/{audit_schedule}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule getAuditSchedule(String name) {
    GetAuditScheduleRequest request = GetAuditScheduleRequest.newBuilder().setName(name).build();
    return getAuditSchedule(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets details of a single audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetAuditScheduleRequest request =
   *       GetAuditScheduleRequest.newBuilder()
   *           .setName(
   *               AuditScheduleName.ofProjectLocationAuditScheduleName(
   *                       "[PROJECT]", "[LOCATION]", "[AUDIT_SCHEDULE]")
   *                   .toString())
   *           .build();
   *   AuditSchedule response = auditManagerClient.getAuditSchedule(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditSchedule getAuditSchedule(GetAuditScheduleRequest request) {
    return getAuditScheduleCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAuditSchedule(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Gets details of a single audit schedule.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetAuditScheduleRequest request =
   *       GetAuditScheduleRequest.newBuilder()
   *           .setName(
   *               AuditScheduleName.ofProjectLocationAuditScheduleName(
   *                       "[PROJECT]", "[LOCATION]", "[AUDIT_SCHEDULE]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AuditSchedule> future =
   *       auditManagerClient.getAuditScheduleCallable().futureCall(request);
   *   // Do something.
   *   AuditSchedule response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAuditScheduleRequest, AuditSchedule> getAuditScheduleCallable() {
    return stub.getAuditScheduleCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollmentStatusScopeName parent =
   *       EnrollmentStatusScopeName.ofFolderLocationName("[FOLDER]", "[LOCATION]");
   *   for (AuditSchedule element : auditManagerClient.listAuditSchedules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent for the audit schedule, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditSchedulesPagedResponse listAuditSchedules(
      @Nullable EnrollmentStatusScopeName parent) {
    ListAuditSchedulesRequest request =
        ListAuditSchedulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAuditSchedules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AuditSchedule element : auditManagerClient.listAuditSchedules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent for the audit schedule, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditSchedulesPagedResponse listAuditSchedules(@Nullable LocationName parent) {
    ListAuditSchedulesRequest request =
        ListAuditSchedulesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAuditSchedules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AuditSchedule element : auditManagerClient.listAuditSchedules(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent for the audit schedule, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditSchedulesPagedResponse listAuditSchedules(String parent) {
    ListAuditSchedulesRequest request =
        ListAuditSchedulesRequest.newBuilder().setParent(parent).build();
    return listAuditSchedules(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditSchedulesRequest request =
   *       ListAuditSchedulesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AuditSchedule element : auditManagerClient.listAuditSchedules(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditSchedulesPagedResponse listAuditSchedules(
      ListAuditSchedulesRequest request) {
    return listAuditSchedulesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditSchedulesRequest request =
   *       ListAuditSchedulesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AuditSchedule> future =
   *       auditManagerClient.listAuditSchedulesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AuditSchedule element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAuditSchedulesRequest, ListAuditSchedulesPagedResponse>
      listAuditSchedulesPagedCallable() {
    return stub.listAuditSchedulesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAuditSchedules(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Lists audit schedules in a given location for an organization, folder, or project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditSchedulesRequest request =
   *       ListAuditSchedulesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAuditSchedulesResponse response =
   *         auditManagerClient.listAuditSchedulesCallable().call(request);
   *     for (AuditSchedule element : response.getAuditSchedulesList()) {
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
  public final UnaryCallable<ListAuditSchedulesRequest, ListAuditSchedulesResponse>
      listAuditSchedulesCallable() {
    return stub.listAuditSchedulesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Adds your project, folder, or organization to Audit Manager. This method creates the Audit
   * Manager service agent in your workload and grants required permissions to the service agent. If
   * you make this request on a workload that's already enrolled, then this method overrides the
   * existing set of destinations.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String scope = "scope109264468";
   *   List<EnrollResourceRequest.EligibleDestination> destinations = new ArrayList<>();
   *   Enrollment response = auditManagerClient.enrollResource(scope, destinations);
   * }
   * }</pre>
   *
   * @param scope Required. Organization, folder, or project to enroll in Audit Manager, in one of
   *     the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param destinations Required. Cloud Storage buckets that you can upload your audit reports to
   *     during the audit process.
   *     <p>When you enroll an organization or folder, you can choose a Cloud Storage bucket from
   *     any project in the organization or folder. If you run an audit at the project level using
   *     the service agent at the organization or folder level, all the buckets that are associated
   *     with the service agent are available.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Enrollment enrollResource(
      String scope, List<EnrollResourceRequest.EligibleDestination> destinations) {
    EnrollResourceRequest request =
        EnrollResourceRequest.newBuilder().setScope(scope).addAllDestinations(destinations).build();
    return enrollResource(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Adds your project, folder, or organization to Audit Manager. This method creates the Audit
   * Manager service agent in your workload and grants required permissions to the service agent. If
   * you make this request on a workload that's already enrolled, then this method overrides the
   * existing set of destinations.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollResourceRequest request =
   *       EnrollResourceRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .addAllDestinations(new ArrayList<EnrollResourceRequest.EligibleDestination>())
   *           .setValidateOnly(true)
   *           .build();
   *   Enrollment response = auditManagerClient.enrollResource(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Enrollment enrollResource(EnrollResourceRequest request) {
    return enrollResourceCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code enrollResource(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AuditManagerSettings}.
   *
   * <p>Adds your project, folder, or organization to Audit Manager. This method creates the Audit
   * Manager service agent in your workload and grants required permissions to the service agent. If
   * you make this request on a workload that's already enrolled, then this method overrides the
   * existing set of destinations.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollResourceRequest request =
   *       EnrollResourceRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .addAllDestinations(new ArrayList<EnrollResourceRequest.EligibleDestination>())
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<Enrollment> future =
   *       auditManagerClient.enrollResourceCallable().futureCall(request);
   *   // Do something.
   *   Enrollment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<EnrollResourceRequest, Enrollment> enrollResourceCallable() {
    return stub.enrollResourceCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Generates an audit scope report for the given standard.
   *
   * <p>The report includes the following:
   *
   * <ul>
   *   <li>The technical attributes and constraints that Audit Manager uses to verify your
   *       compliance with a framework.
   *   <li>A list of Google Cloud services and resources that are within the scope of the framework.
   * </ul>
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String scope = "scope109264468";
   *   String complianceStandard = "complianceStandard-1534269448";
   *   GenerateAuditScopeReportRequest.AuditScopeReportFormat reportFormat =
   *       GenerateAuditScopeReportRequest.AuditScopeReportFormat.forNumber(0);
   *   AuditScopeReport response =
   *       auditManagerClient.generateAuditScopeReport(scope, complianceStandard, reportFormat);
   * }
   * }</pre>
   *
   * @param scope Required. Project or folder that the audit scope report is generated for, in one
   *     of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param complianceStandard Optional. Deprecated. The standard (industry or regulatory
   *     requirements) that the audit scope report is run against.
   *     <p>Use the `compliance_framework` field instead.
   * @param reportFormat Required. Format for the audit scope report.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditScopeReport generateAuditScopeReport(
      String scope,
      String complianceStandard,
      GenerateAuditScopeReportRequest.AuditScopeReportFormat reportFormat) {
    GenerateAuditScopeReportRequest request =
        GenerateAuditScopeReportRequest.newBuilder()
            .setScope(scope)
            .setComplianceStandard(complianceStandard)
            .setReportFormat(reportFormat)
            .build();
    return generateAuditScopeReport(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Generates an audit scope report for the given standard.
   *
   * <p>The report includes the following:
   *
   * <ul>
   *   <li>The technical attributes and constraints that Audit Manager uses to verify your
   *       compliance with a framework.
   *   <li>A list of Google Cloud services and resources that are within the scope of the framework.
   * </ul>
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GenerateAuditScopeReportRequest request =
   *       GenerateAuditScopeReportRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setComplianceStandard("complianceStandard-1534269448")
   *           .setComplianceFramework("complianceFramework-1808314333")
   *           .setValidateOnly(true)
   *           .putAllParameterOverrides(new HashMap<String, ParameterOverrides>())
   *           .build();
   *   AuditScopeReport response = auditManagerClient.generateAuditScopeReport(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditScopeReport generateAuditScopeReport(GenerateAuditScopeReportRequest request) {
    return generateAuditScopeReportCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * generateAuditScopeReport(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Generates an audit scope report for the given standard.
   *
   * <p>The report includes the following:
   *
   * <ul>
   *   <li>The technical attributes and constraints that Audit Manager uses to verify your
   *       compliance with a framework.
   *   <li>A list of Google Cloud services and resources that are within the scope of the framework.
   * </ul>
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GenerateAuditScopeReportRequest request =
   *       GenerateAuditScopeReportRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setComplianceStandard("complianceStandard-1534269448")
   *           .setComplianceFramework("complianceFramework-1808314333")
   *           .setValidateOnly(true)
   *           .putAllParameterOverrides(new HashMap<String, ParameterOverrides>())
   *           .build();
   *   ApiFuture<AuditScopeReport> future =
   *       auditManagerClient.generateAuditScopeReportCallable().futureCall(request);
   *   // Do something.
   *   AuditScopeReport response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GenerateAuditScopeReportRequest, AuditScopeReport>
      generateAuditScopeReportCallable() {
    return stub.generateAuditScopeReportCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Registers audit report generation requests. This method returns the operation identifier that
   * you can use to track the report generation progress.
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String scope = "scope109264468";
   *   String gcsUri = "gcsUri-1251224875";
   *   String complianceStandard = "complianceStandard-1534269448";
   *   GenerateAuditReportRequest.AuditReportFormat reportFormat =
   *       GenerateAuditReportRequest.AuditReportFormat.forNumber(0);
   *   AuditReport response =
   *       auditManagerClient
   *           .generateAuditReportAsync(scope, gcsUri, complianceStandard, reportFormat)
   *           .get();
   * }
   * }</pre>
   *
   * @param scope Required. Organization, folder, or project that the audit applies to, in one of
   *     the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @param gcsUri URL for the Cloud Storage bucket where the report and evidence is uploaded. You
   *     must select a bucket that was provided during the enrollment process.
   * @param complianceStandard Optional. Deprecated. Compliance standard for the audit report.
   *     <p>Use the `compliance_framework` field instead.
   * @param reportFormat Required. Format for the audit report.
   */
  public final OperationFuture<AuditReport, OperationMetadata> generateAuditReportAsync(
      String scope,
      String gcsUri,
      String complianceStandard,
      GenerateAuditReportRequest.AuditReportFormat reportFormat) {
    GenerateAuditReportRequest request =
        GenerateAuditReportRequest.newBuilder()
            .setScope(scope)
            .setGcsUri(gcsUri)
            .setComplianceStandard(complianceStandard)
            .setReportFormat(reportFormat)
            .build();
    return generateAuditReportAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Registers audit report generation requests. This method returns the operation identifier that
   * you can use to track the report generation progress.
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GenerateAuditReportRequest request =
   *       GenerateAuditReportRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setComplianceStandard("complianceStandard-1534269448")
   *           .setComplianceFramework("complianceFramework-1808314333")
   *           .putAllParameterOverrides(new HashMap<String, ParameterOverrides>())
   *           .setValidateOnly(true)
   *           .addAllReportExportFormats(new ArrayList<ReportExportFormat>())
   *           .build();
   *   AuditReport response = auditManagerClient.generateAuditReportAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<AuditReport, OperationMetadata> generateAuditReportAsync(
      GenerateAuditReportRequest request) {
    return generateAuditReportOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code generateAuditReportAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AuditManagerSettings}, and keep this client open until the operation completes.
   *
   * <p>Registers audit report generation requests. This method returns the operation identifier
   * that you can use to track the report generation progress.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GenerateAuditReportRequest request =
   *       GenerateAuditReportRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setComplianceStandard("complianceStandard-1534269448")
   *           .setComplianceFramework("complianceFramework-1808314333")
   *           .putAllParameterOverrides(new HashMap<String, ParameterOverrides>())
   *           .setValidateOnly(true)
   *           .addAllReportExportFormats(new ArrayList<ReportExportFormat>())
   *           .build();
   *   OperationFuture<AuditReport, OperationMetadata> future =
   *       auditManagerClient.generateAuditReportOperationCallable().futureCall(request);
   *   // Do something.
   *   AuditReport response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<GenerateAuditReportRequest, AuditReport, OperationMetadata>
      generateAuditReportOperationCallable() {
    return stub.generateAuditReportOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code generateAuditReportAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * AuditManagerSettings}.
   *
   * <p>Registers audit report generation requests. This method returns the operation identifier
   * that you can use to track the report generation progress.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GenerateAuditReportRequest request =
   *       GenerateAuditReportRequest.newBuilder()
   *           .setScope("scope109264468")
   *           .setComplianceStandard("complianceStandard-1534269448")
   *           .setComplianceFramework("complianceFramework-1808314333")
   *           .putAllParameterOverrides(new HashMap<String, ParameterOverrides>())
   *           .setValidateOnly(true)
   *           .addAllReportExportFormats(new ArrayList<ReportExportFormat>())
   *           .build();
   *   ApiFuture<Operation> future =
   *       auditManagerClient.generateAuditReportCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GenerateAuditReportRequest, Operation> generateAuditReportCallable() {
    return stub.generateAuditReportCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the audit reports for the organization, folder, or project that you specify as the parent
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollmentStatusScopeName parent =
   *       EnrollmentStatusScopeName.ofOrganizationLocationName("[ORGANIZATION]", "[LOCATION]");
   *   for (AuditReport element : auditManagerClient.listAuditReports(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent organization, folder, or project to list reports for, in one of
   *     the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditReportsPagedResponse listAuditReports(
      @Nullable EnrollmentStatusScopeName parent) {
    ListAuditReportsRequest request =
        ListAuditReportsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAuditReports(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the audit reports for the organization, folder, or project that you specify as the parent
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (AuditReport element : auditManagerClient.listAuditReports(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent organization, folder, or project to list reports for, in one of
   *     the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditReportsPagedResponse listAuditReports(@Nullable LocationName parent) {
    ListAuditReportsRequest request =
        ListAuditReportsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAuditReports(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the audit reports for the organization, folder, or project that you specify as the parent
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (AuditReport element : auditManagerClient.listAuditReports(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent organization, folder, or project to list reports for, in one of
   *     the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}`
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditReportsPagedResponse listAuditReports(String parent) {
    ListAuditReportsRequest request =
        ListAuditReportsRequest.newBuilder().setParent(parent).build();
    return listAuditReports(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the audit reports for the organization, folder, or project that you specify as the parent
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditReportsRequest request =
   *       ListAuditReportsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (AuditReport element : auditManagerClient.listAuditReports(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAuditReportsPagedResponse listAuditReports(ListAuditReportsRequest request) {
    return listAuditReportsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the audit reports for the organization, folder, or project that you specify as the parent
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditReportsRequest request =
   *       ListAuditReportsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<AuditReport> future =
   *       auditManagerClient.listAuditReportsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (AuditReport element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAuditReportsRequest, ListAuditReportsPagedResponse>
      listAuditReportsPagedCallable() {
    return stub.listAuditReportsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAuditReports(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Lists the audit reports for the organization, folder, or project that you specify as the
   * parent scope.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListAuditReportsRequest request =
   *       ListAuditReportsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAuditReportsResponse response =
   *         auditManagerClient.listAuditReportsCallable().call(request);
   *     for (AuditReport element : response.getAuditReportsList()) {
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
  public final UnaryCallable<ListAuditReportsRequest, ListAuditReportsResponse>
      listAuditReportsCallable() {
    return stub.listAuditReportsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the full metadata and findings for an audit report.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   AuditReportName name =
   *       AuditReportName.ofFolderLocationAuditReportName(
   *           "[FOLDER]", "[LOCATION]", "[AUDIT_REPORT]");
   *   AuditReport response = auditManagerClient.getAuditReport(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the audit report, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/auditReports/{audit_report}`
   *       <li>`folders/{folder}/locations/{location}/auditReports/{audit_report}`
   *       <li>`organizations/{organization}/locations/{location}/auditReports/{audit_report}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditReport getAuditReport(@Nullable AuditReportName name) {
    GetAuditReportRequest request =
        GetAuditReportRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAuditReport(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the full metadata and findings for an audit report.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String name =
   *       AuditReportName.ofProjectLocationAuditReportName(
   *               "[PROJECT]", "[LOCATION]", "[AUDIT_REPORT]")
   *           .toString();
   *   AuditReport response = auditManagerClient.getAuditReport(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the audit report, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/auditReports/{audit_report}`
   *       <li>`folders/{folder}/locations/{location}/auditReports/{audit_report}`
   *       <li>`organizations/{organization}/locations/{location}/auditReports/{audit_report}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditReport getAuditReport(String name) {
    GetAuditReportRequest request = GetAuditReportRequest.newBuilder().setName(name).build();
    return getAuditReport(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the full metadata and findings for an audit report.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetAuditReportRequest request =
   *       GetAuditReportRequest.newBuilder()
   *           .setName(
   *               AuditReportName.ofFolderLocationAuditReportName(
   *                       "[FOLDER]", "[LOCATION]", "[AUDIT_REPORT]")
   *                   .toString())
   *           .build();
   *   AuditReport response = auditManagerClient.getAuditReport(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AuditReport getAuditReport(GetAuditReportRequest request) {
    return getAuditReportCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAuditReport(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link AuditManagerSettings}.
   *
   * <p>Gets the full metadata and findings for an audit report.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetAuditReportRequest request =
   *       GetAuditReportRequest.newBuilder()
   *           .setName(
   *               AuditReportName.ofFolderLocationAuditReportName(
   *                       "[FOLDER]", "[LOCATION]", "[AUDIT_REPORT]")
   *                   .toString())
   *           .build();
   *   ApiFuture<AuditReport> future =
   *       auditManagerClient.getAuditReportCallable().futureCall(request);
   *   // Do something.
   *   AuditReport response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAuditReportRequest, AuditReport> getAuditReportCallable() {
    return stub.getAuditReportCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a resource and its enrollment status.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ResourceEnrollmentStatusName name =
   *       ResourceEnrollmentStatusName.ofProjectLocationResourceEnrollmentStatusName(
   *           "[PROJECT]", "[LOCATION]", "[RESOURCE_ENROLLMENT_STATUS]");
   *   ResourceEnrollmentStatus response = auditManagerClient.getResourceEnrollmentStatus(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource enrollment status, in one of the following formats:
   *     <ul>
   *       <li>`folders/{folder}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *       <li>`projects/{project}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *       <li>`organizations/{organization}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ResourceEnrollmentStatus getResourceEnrollmentStatus(
      @Nullable ResourceEnrollmentStatusName name) {
    GetResourceEnrollmentStatusRequest request =
        GetResourceEnrollmentStatusRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getResourceEnrollmentStatus(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a resource and its enrollment status.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String name =
   *       ResourceEnrollmentStatusName.ofFolderLocationResourceEnrollmentStatusName(
   *               "[FOLDER]", "[LOCATION]", "[RESOURCE_ENROLLMENT_STATUS]")
   *           .toString();
   *   ResourceEnrollmentStatus response = auditManagerClient.getResourceEnrollmentStatus(name);
   * }
   * }</pre>
   *
   * @param name Required. Name of the resource enrollment status, in one of the following formats:
   *     <ul>
   *       <li>`folders/{folder}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *       <li>`projects/{project}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *       <li>`organizations/{organization}/locations/{location}/resourceEnrollmentStatuses/{resource_enrollment_status}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ResourceEnrollmentStatus getResourceEnrollmentStatus(String name) {
    GetResourceEnrollmentStatusRequest request =
        GetResourceEnrollmentStatusRequest.newBuilder().setName(name).build();
    return getResourceEnrollmentStatus(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets a resource and its enrollment status.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetResourceEnrollmentStatusRequest request =
   *       GetResourceEnrollmentStatusRequest.newBuilder()
   *           .setName(
   *               ResourceEnrollmentStatusName.ofProjectLocationResourceEnrollmentStatusName(
   *                       "[PROJECT]", "[LOCATION]", "[RESOURCE_ENROLLMENT_STATUS]")
   *                   .toString())
   *           .build();
   *   ResourceEnrollmentStatus response = auditManagerClient.getResourceEnrollmentStatus(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ResourceEnrollmentStatus getResourceEnrollmentStatus(
      GetResourceEnrollmentStatusRequest request) {
    return getResourceEnrollmentStatusCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * getResourceEnrollmentStatus(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Gets a resource and its enrollment status.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetResourceEnrollmentStatusRequest request =
   *       GetResourceEnrollmentStatusRequest.newBuilder()
   *           .setName(
   *               ResourceEnrollmentStatusName.ofProjectLocationResourceEnrollmentStatusName(
   *                       "[PROJECT]", "[LOCATION]", "[RESOURCE_ENROLLMENT_STATUS]")
   *                   .toString())
   *           .build();
   *   ApiFuture<ResourceEnrollmentStatus> future =
   *       auditManagerClient.getResourceEnrollmentStatusCallable().futureCall(request);
   *   // Do something.
   *   ResourceEnrollmentStatus response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetResourceEnrollmentStatusRequest, ResourceEnrollmentStatus>
      getResourceEnrollmentStatusCallable() {
    return stub.getResourceEnrollmentStatusCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all the folders and projects in an organization or folder, along with their enrollments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   EnrollmentStatusScopeName parent =
   *       EnrollmentStatusScopeName.ofOrganizationLocationName("[ORGANIZATION]", "[LOCATION]");
   *   for (ResourceEnrollmentStatus element :
   *       auditManagerClient.listResourceEnrollmentStatuses(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent organization or folder to list enrollment statuses for, in one
   *     of the following formats:
   *     <ul>
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListResourceEnrollmentStatusesPagedResponse listResourceEnrollmentStatuses(
      @Nullable EnrollmentStatusScopeName parent) {
    ListResourceEnrollmentStatusesRequest request =
        ListResourceEnrollmentStatusesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listResourceEnrollmentStatuses(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all the folders and projects in an organization or folder, along with their enrollments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String parent =
   *       EnrollmentStatusScopeName.ofFolderLocationName("[FOLDER]", "[LOCATION]").toString();
   *   for (ResourceEnrollmentStatus element :
   *       auditManagerClient.listResourceEnrollmentStatuses(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Parent organization or folder to list enrollment statuses for, in one
   *     of the following formats:
   *     <ul>
   *       <li>`folders/{folder}/locations/{location}`
   *       <li>`organizations/{organization}/locations/{location}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListResourceEnrollmentStatusesPagedResponse listResourceEnrollmentStatuses(
      String parent) {
    ListResourceEnrollmentStatusesRequest request =
        ListResourceEnrollmentStatusesRequest.newBuilder().setParent(parent).build();
    return listResourceEnrollmentStatuses(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all the folders and projects in an organization or folder, along with their enrollments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListResourceEnrollmentStatusesRequest request =
   *       ListResourceEnrollmentStatusesRequest.newBuilder()
   *           .setParent(
   *               EnrollmentStatusScopeName.ofOrganizationLocationName(
   *                       "[ORGANIZATION]", "[LOCATION]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (ResourceEnrollmentStatus element :
   *       auditManagerClient.listResourceEnrollmentStatuses(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListResourceEnrollmentStatusesPagedResponse listResourceEnrollmentStatuses(
      ListResourceEnrollmentStatusesRequest request) {
    return listResourceEnrollmentStatusesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists all the folders and projects in an organization or folder, along with their enrollments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListResourceEnrollmentStatusesRequest request =
   *       ListResourceEnrollmentStatusesRequest.newBuilder()
   *           .setParent(
   *               EnrollmentStatusScopeName.ofOrganizationLocationName(
   *                       "[ORGANIZATION]", "[LOCATION]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<ResourceEnrollmentStatus> future =
   *       auditManagerClient.listResourceEnrollmentStatusesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ResourceEnrollmentStatus element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          ListResourceEnrollmentStatusesRequest, ListResourceEnrollmentStatusesPagedResponse>
      listResourceEnrollmentStatusesPagedCallable() {
    return stub.listResourceEnrollmentStatusesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listResourceEnrollmentStatuses(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Lists all the folders and projects in an organization or folder, along with their
   * enrollments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListResourceEnrollmentStatusesRequest request =
   *       ListResourceEnrollmentStatusesRequest.newBuilder()
   *           .setParent(
   *               EnrollmentStatusScopeName.ofOrganizationLocationName(
   *                       "[ORGANIZATION]", "[LOCATION]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListResourceEnrollmentStatusesResponse response =
   *         auditManagerClient.listResourceEnrollmentStatusesCallable().call(request);
   *     for (ResourceEnrollmentStatus element : response.getResourceEnrollmentStatusesList()) {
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
          ListResourceEnrollmentStatusesRequest, ListResourceEnrollmentStatusesResponse>
      listResourceEnrollmentStatusesCallable() {
    return stub.listResourceEnrollmentStatusesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the controls that you must implement to become compliant to a regulatory standard.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   StandardName parent =
   *       StandardName.ofOrganizationLocationStandardName(
   *           "[ORGANIZATION]", "[LOCATION]", "[STANDARD]");
   *   for (Control element : auditManagerClient.listControls(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Standard to list controls for, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/standards/{standard}`
   *       <li>`folders/{folder}/locations/{location}/standards/{standard}`
   *       <li>`organizations/{organization}/locations/{location}/standards/{standard}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListControlsPagedResponse listControls(@Nullable StandardName parent) {
    ListControlsRequest request =
        ListControlsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listControls(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the controls that you must implement to become compliant to a regulatory standard.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String parent =
   *       StandardName.ofProjectLocationStandardName("[PROJECT]", "[LOCATION]", "[STANDARD]")
   *           .toString();
   *   for (Control element : auditManagerClient.listControls(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. Standard to list controls for, in one of the following formats:
   *     <ul>
   *       <li>`projects/{project}/locations/{location}/standards/{standard}`
   *       <li>`folders/{folder}/locations/{location}/standards/{standard}`
   *       <li>`organizations/{organization}/locations/{location}/standards/{standard}`
   *     </ul>
   *
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListControlsPagedResponse listControls(String parent) {
    ListControlsRequest request = ListControlsRequest.newBuilder().setParent(parent).build();
    return listControls(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the controls that you must implement to become compliant to a regulatory standard.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListControlsRequest request =
   *       ListControlsRequest.newBuilder()
   *           .setParent(
   *               StandardName.ofOrganizationLocationStandardName(
   *                       "[ORGANIZATION]", "[LOCATION]", "[STANDARD]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Control element : auditManagerClient.listControls(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListControlsPagedResponse listControls(ListControlsRequest request) {
    return listControlsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists the controls that you must implement to become compliant to a regulatory standard.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListControlsRequest request =
   *       ListControlsRequest.newBuilder()
   *           .setParent(
   *               StandardName.ofOrganizationLocationStandardName(
   *                       "[ORGANIZATION]", "[LOCATION]", "[STANDARD]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Control> future =
   *       auditManagerClient.listControlsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Control element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListControlsRequest, ListControlsPagedResponse>
      listControlsPagedCallable() {
    return stub.listControlsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listControls(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Lists the controls that you must implement to become compliant to a regulatory standard.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListControlsRequest request =
   *       ListControlsRequest.newBuilder()
   *           .setParent(
   *               StandardName.ofOrganizationLocationStandardName(
   *                       "[ORGANIZATION]", "[LOCATION]", "[STANDARD]")
   *                   .toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListControlsResponse response = auditManagerClient.listControlsCallable().call(request);
   *     for (Control element : response.getControlsList()) {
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
  public final UnaryCallable<ListControlsRequest, ListControlsResponse> listControlsCallable() {
    return stub.listControlsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Download multiple compliance documents in a single zip file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   String name = "name3373707";
   *   String certificationFramework = "certificationFramework1283812964";
   *   DownloadCertificationsResponse response =
   *       auditManagerClient.downloadCertifications(name, certificationFramework);
   * }
   * }</pre>
   *
   * @param name Required. The name of the organization, folder, or project that you want to
   *     download compliance documents for. Supported formats include:
   *     `organizations/{organization}/locations/global` `folders/{folder}/locations/global`
   *     `projects/{project}/locations/global`
   * @param certificationFramework Required. The certification framework to download. Supported
   *     values:
   *     <ul>
   *       <li>`fedramp-20x-class-b`
   *       <li>`fedramp-cr26-google-services-certification-data`
   *       <li>`fedramp-cr26-workspace-certification-data`
   *       <li>`fedramp-cr26-emergency-test-files`
   *     </ul>
   *     <p>Values are case-insensitive. Unsupported values return an `INVALID_ARGUMENT` error.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DownloadCertificationsResponse downloadCertifications(
      String name, String certificationFramework) {
    DownloadCertificationsRequest request =
        DownloadCertificationsRequest.newBuilder()
            .setName(name)
            .setCertificationFramework(certificationFramework)
            .build();
    return downloadCertifications(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Download multiple compliance documents in a single zip file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   DownloadCertificationsRequest request =
   *       DownloadCertificationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setCertificationFramework("certificationFramework1283812964")
   *           .build();
   *   DownloadCertificationsResponse response = auditManagerClient.downloadCertifications(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final DownloadCertificationsResponse downloadCertifications(
      DownloadCertificationsRequest request) {
    return downloadCertificationsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code downloadCertifications(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link AuditManagerSettings}.
   *
   * <p>Download multiple compliance documents in a single zip file.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   DownloadCertificationsRequest request =
   *       DownloadCertificationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setCertificationFramework("certificationFramework1283812964")
   *           .build();
   *   ApiFuture<DownloadCertificationsResponse> future =
   *       auditManagerClient.downloadCertificationsCallable().futureCall(request);
   *   // Do something.
   *   DownloadCertificationsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DownloadCertificationsRequest, DownloadCertificationsResponse>
      downloadCertificationsCallable() {
    return stub.downloadCertificationsCallable();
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Location element : auditManagerClient.listLocations(request).iterateAll()) {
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Location> future =
   *       auditManagerClient.listLocationsPagedCallable().futureCall(request);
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
   * {@link AuditManagerSettings}.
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   ListLocationsRequest request =
   *       ListLocationsRequest.newBuilder()
   *           .setName("name3373707")
   *           .setFilter("filter-1274492040")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLocationsResponse response = auditManagerClient.listLocationsCallable().call(request);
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   Location response = auditManagerClient.getLocation(request);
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
   * or timeouts</a> through {@link AuditManagerSettings}.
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
   * try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
   *   GetLocationRequest request = GetLocationRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Location> future = auditManagerClient.getLocationCallable().futureCall(request);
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

  public static class ListAuditSchedulesPagedResponse
      extends AbstractPagedListResponse<
          ListAuditSchedulesRequest,
          ListAuditSchedulesResponse,
          AuditSchedule,
          ListAuditSchedulesPage,
          ListAuditSchedulesFixedSizeCollection> {

    public static ApiFuture<ListAuditSchedulesPagedResponse> createAsync(
        PageContext<ListAuditSchedulesRequest, ListAuditSchedulesResponse, AuditSchedule> context,
        ApiFuture<ListAuditSchedulesResponse> futureResponse) {
      ApiFuture<ListAuditSchedulesPage> futurePage =
          ListAuditSchedulesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAuditSchedulesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAuditSchedulesPagedResponse(ListAuditSchedulesPage page) {
      super(page, ListAuditSchedulesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAuditSchedulesPage
      extends AbstractPage<
          ListAuditSchedulesRequest,
          ListAuditSchedulesResponse,
          AuditSchedule,
          ListAuditSchedulesPage> {

    private ListAuditSchedulesPage(
        @Nullable PageContext<ListAuditSchedulesRequest, ListAuditSchedulesResponse, AuditSchedule>
            context,
        @Nullable ListAuditSchedulesResponse response) {
      super(context, response);
    }

    private static ListAuditSchedulesPage createEmptyPage() {
      return new ListAuditSchedulesPage(null, null);
    }

    @Override
    protected ListAuditSchedulesPage createPage(
        @Nullable PageContext<ListAuditSchedulesRequest, ListAuditSchedulesResponse, AuditSchedule>
            context,
        @Nullable ListAuditSchedulesResponse response) {
      return new ListAuditSchedulesPage(context, response);
    }

    @Override
    public ApiFuture<ListAuditSchedulesPage> createPageAsync(
        @Nullable PageContext<ListAuditSchedulesRequest, ListAuditSchedulesResponse, AuditSchedule>
            context,
        ApiFuture<ListAuditSchedulesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAuditSchedulesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAuditSchedulesRequest,
          ListAuditSchedulesResponse,
          AuditSchedule,
          ListAuditSchedulesPage,
          ListAuditSchedulesFixedSizeCollection> {

    private ListAuditSchedulesFixedSizeCollection(
        @Nullable List<ListAuditSchedulesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAuditSchedulesFixedSizeCollection createEmptyCollection() {
      return new ListAuditSchedulesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAuditSchedulesFixedSizeCollection createCollection(
        @Nullable List<ListAuditSchedulesPage> pages, int collectionSize) {
      return new ListAuditSchedulesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListAuditReportsPagedResponse
      extends AbstractPagedListResponse<
          ListAuditReportsRequest,
          ListAuditReportsResponse,
          AuditReport,
          ListAuditReportsPage,
          ListAuditReportsFixedSizeCollection> {

    public static ApiFuture<ListAuditReportsPagedResponse> createAsync(
        PageContext<ListAuditReportsRequest, ListAuditReportsResponse, AuditReport> context,
        ApiFuture<ListAuditReportsResponse> futureResponse) {
      ApiFuture<ListAuditReportsPage> futurePage =
          ListAuditReportsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAuditReportsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAuditReportsPagedResponse(ListAuditReportsPage page) {
      super(page, ListAuditReportsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAuditReportsPage
      extends AbstractPage<
          ListAuditReportsRequest, ListAuditReportsResponse, AuditReport, ListAuditReportsPage> {

    private ListAuditReportsPage(
        @Nullable PageContext<ListAuditReportsRequest, ListAuditReportsResponse, AuditReport>
            context,
        @Nullable ListAuditReportsResponse response) {
      super(context, response);
    }

    private static ListAuditReportsPage createEmptyPage() {
      return new ListAuditReportsPage(null, null);
    }

    @Override
    protected ListAuditReportsPage createPage(
        @Nullable PageContext<ListAuditReportsRequest, ListAuditReportsResponse, AuditReport>
            context,
        @Nullable ListAuditReportsResponse response) {
      return new ListAuditReportsPage(context, response);
    }

    @Override
    public ApiFuture<ListAuditReportsPage> createPageAsync(
        @Nullable PageContext<ListAuditReportsRequest, ListAuditReportsResponse, AuditReport>
            context,
        ApiFuture<ListAuditReportsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAuditReportsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAuditReportsRequest,
          ListAuditReportsResponse,
          AuditReport,
          ListAuditReportsPage,
          ListAuditReportsFixedSizeCollection> {

    private ListAuditReportsFixedSizeCollection(
        @Nullable List<ListAuditReportsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAuditReportsFixedSizeCollection createEmptyCollection() {
      return new ListAuditReportsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAuditReportsFixedSizeCollection createCollection(
        @Nullable List<ListAuditReportsPage> pages, int collectionSize) {
      return new ListAuditReportsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListResourceEnrollmentStatusesPagedResponse
      extends AbstractPagedListResponse<
          ListResourceEnrollmentStatusesRequest,
          ListResourceEnrollmentStatusesResponse,
          ResourceEnrollmentStatus,
          ListResourceEnrollmentStatusesPage,
          ListResourceEnrollmentStatusesFixedSizeCollection> {

    public static ApiFuture<ListResourceEnrollmentStatusesPagedResponse> createAsync(
        PageContext<
                ListResourceEnrollmentStatusesRequest,
                ListResourceEnrollmentStatusesResponse,
                ResourceEnrollmentStatus>
            context,
        ApiFuture<ListResourceEnrollmentStatusesResponse> futureResponse) {
      ApiFuture<ListResourceEnrollmentStatusesPage> futurePage =
          ListResourceEnrollmentStatusesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListResourceEnrollmentStatusesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListResourceEnrollmentStatusesPagedResponse(ListResourceEnrollmentStatusesPage page) {
      super(page, ListResourceEnrollmentStatusesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListResourceEnrollmentStatusesPage
      extends AbstractPage<
          ListResourceEnrollmentStatusesRequest,
          ListResourceEnrollmentStatusesResponse,
          ResourceEnrollmentStatus,
          ListResourceEnrollmentStatusesPage> {

    private ListResourceEnrollmentStatusesPage(
        @Nullable
            PageContext<
                ListResourceEnrollmentStatusesRequest,
                ListResourceEnrollmentStatusesResponse,
                ResourceEnrollmentStatus>
            context,
        @Nullable ListResourceEnrollmentStatusesResponse response) {
      super(context, response);
    }

    private static ListResourceEnrollmentStatusesPage createEmptyPage() {
      return new ListResourceEnrollmentStatusesPage(null, null);
    }

    @Override
    protected ListResourceEnrollmentStatusesPage createPage(
        @Nullable
            PageContext<
                ListResourceEnrollmentStatusesRequest,
                ListResourceEnrollmentStatusesResponse,
                ResourceEnrollmentStatus>
            context,
        @Nullable ListResourceEnrollmentStatusesResponse response) {
      return new ListResourceEnrollmentStatusesPage(context, response);
    }

    @Override
    public ApiFuture<ListResourceEnrollmentStatusesPage> createPageAsync(
        @Nullable
            PageContext<
                ListResourceEnrollmentStatusesRequest,
                ListResourceEnrollmentStatusesResponse,
                ResourceEnrollmentStatus>
            context,
        ApiFuture<ListResourceEnrollmentStatusesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListResourceEnrollmentStatusesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListResourceEnrollmentStatusesRequest,
          ListResourceEnrollmentStatusesResponse,
          ResourceEnrollmentStatus,
          ListResourceEnrollmentStatusesPage,
          ListResourceEnrollmentStatusesFixedSizeCollection> {

    private ListResourceEnrollmentStatusesFixedSizeCollection(
        @Nullable List<ListResourceEnrollmentStatusesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListResourceEnrollmentStatusesFixedSizeCollection createEmptyCollection() {
      return new ListResourceEnrollmentStatusesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListResourceEnrollmentStatusesFixedSizeCollection createCollection(
        @Nullable List<ListResourceEnrollmentStatusesPage> pages, int collectionSize) {
      return new ListResourceEnrollmentStatusesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListControlsPagedResponse
      extends AbstractPagedListResponse<
          ListControlsRequest,
          ListControlsResponse,
          Control,
          ListControlsPage,
          ListControlsFixedSizeCollection> {

    public static ApiFuture<ListControlsPagedResponse> createAsync(
        PageContext<ListControlsRequest, ListControlsResponse, Control> context,
        ApiFuture<ListControlsResponse> futureResponse) {
      ApiFuture<ListControlsPage> futurePage =
          ListControlsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListControlsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListControlsPagedResponse(ListControlsPage page) {
      super(page, ListControlsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListControlsPage
      extends AbstractPage<ListControlsRequest, ListControlsResponse, Control, ListControlsPage> {

    private ListControlsPage(
        @Nullable PageContext<ListControlsRequest, ListControlsResponse, Control> context,
        @Nullable ListControlsResponse response) {
      super(context, response);
    }

    private static ListControlsPage createEmptyPage() {
      return new ListControlsPage(null, null);
    }

    @Override
    protected ListControlsPage createPage(
        @Nullable PageContext<ListControlsRequest, ListControlsResponse, Control> context,
        @Nullable ListControlsResponse response) {
      return new ListControlsPage(context, response);
    }

    @Override
    public ApiFuture<ListControlsPage> createPageAsync(
        @Nullable PageContext<ListControlsRequest, ListControlsResponse, Control> context,
        ApiFuture<ListControlsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListControlsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListControlsRequest,
          ListControlsResponse,
          Control,
          ListControlsPage,
          ListControlsFixedSizeCollection> {

    private ListControlsFixedSizeCollection(
        @Nullable List<ListControlsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListControlsFixedSizeCollection createEmptyCollection() {
      return new ListControlsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListControlsFixedSizeCollection createCollection(
        @Nullable List<ListControlsPage> pages, int collectionSize) {
      return new ListControlsFixedSizeCollection(pages, collectionSize);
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

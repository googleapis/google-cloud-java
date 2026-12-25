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

package com.google.cloud.osconfig.v1beta;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.osconfig.v1beta.stub.OsConfigServiceStub;
import com.google.cloud.osconfig.v1beta.stub.OsConfigServiceStubSettings;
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
 * Service Description: OS Config API
 *
 * <p>The OS Config service is a server-side component that you can use to manage package
 * installations and patch jobs for virtual machine instances.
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
 * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
 *   PatchJobs.ExecutePatchJobRequest request =
 *       PatchJobs.ExecutePatchJobRequest.newBuilder()
 *           .setParent("parent-995424086")
 *           .setDescription("description-1724546052")
 *           .setInstanceFilter(PatchJobs.PatchInstanceFilter.newBuilder().build())
 *           .setPatchConfig(PatchJobs.PatchConfig.newBuilder().build())
 *           .setDuration(Duration.newBuilder().build())
 *           .setDryRun(true)
 *           .setDisplayName("displayName1714148973")
 *           .setRollout(PatchJobs.PatchRollout.newBuilder().build())
 *           .build();
 *   PatchJobs.PatchJob response = osConfigServiceClient.executePatchJob(request);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the OsConfigServiceClient object to clean up resources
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
 *      <td><p> ExecutePatchJob</td>
 *      <td><p> Patch VM instances by creating and running a patch job.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> executePatchJob(PatchJobs.ExecutePatchJobRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> executePatchJobCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetPatchJob</td>
 *      <td><p> Get the patch job. This can be used to track the progress of an ongoing patch job or review the details of completed jobs.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getPatchJob(PatchJobs.GetPatchJobRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getPatchJobCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CancelPatchJob</td>
 *      <td><p> Cancel a patch job. The patch job must be active. Canceled patch jobs cannot be restarted.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> cancelPatchJob(PatchJobs.CancelPatchJobRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> cancelPatchJobCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListPatchJobs</td>
 *      <td><p> Get a list of patch jobs.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listPatchJobs(PatchJobs.ListPatchJobsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listPatchJobsPagedCallable()
 *           <li><p> listPatchJobsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListPatchJobInstanceDetails</td>
 *      <td><p> Get a list of instance details for a given patch job.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listPatchJobInstanceDetails(PatchJobs.ListPatchJobInstanceDetailsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listPatchJobInstanceDetails(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listPatchJobInstanceDetailsPagedCallable()
 *           <li><p> listPatchJobInstanceDetailsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreatePatchDeployment</td>
 *      <td><p> Create an OS Config patch deployment.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createPatchDeployment(PatchDeployments.CreatePatchDeploymentRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createPatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetPatchDeployment</td>
 *      <td><p> Get an OS Config patch deployment.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getPatchDeployment(PatchDeployments.GetPatchDeploymentRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getPatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListPatchDeployments</td>
 *      <td><p> Get a page of OS Config patch deployments.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listPatchDeployments(PatchDeployments.ListPatchDeploymentsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listPatchDeploymentsPagedCallable()
 *           <li><p> listPatchDeploymentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeletePatchDeployment</td>
 *      <td><p> Delete an OS Config patch deployment.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deletePatchDeployment(PatchDeployments.DeletePatchDeploymentRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deletePatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdatePatchDeployment</td>
 *      <td><p> Update an OS Config patch deployment.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updatePatchDeployment(PatchDeployments.UpdatePatchDeploymentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updatePatchDeployment(PatchDeployments.PatchDeployment patchDeployment, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updatePatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> PausePatchDeployment</td>
 *      <td><p> Change state of patch deployment to "PAUSED". Patch deployment in paused state doesn't generate patch jobs.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> pausePatchDeployment(PatchDeployments.PausePatchDeploymentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> pausePatchDeployment(PatchDeploymentName name)
 *           <li><p> pausePatchDeployment(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> pausePatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ResumePatchDeployment</td>
 *      <td><p> Change state of patch deployment back to "ACTIVE". Patch deployment in active state continues to generate patch jobs.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> resumePatchDeployment(PatchDeployments.ResumePatchDeploymentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> resumePatchDeployment(PatchDeploymentName name)
 *           <li><p> resumePatchDeployment(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> resumePatchDeploymentCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> CreateGuestPolicy</td>
 *      <td><p> Create an OS Config guest policy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createGuestPolicy(GuestPolicies.CreateGuestPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createGuestPolicy(ProjectName parent, GuestPolicies.GuestPolicy guestPolicy)
 *           <li><p> createGuestPolicy(String parent, GuestPolicies.GuestPolicy guestPolicy)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createGuestPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetGuestPolicy</td>
 *      <td><p> Get an OS Config guest policy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getGuestPolicy(GuestPolicies.GetGuestPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getGuestPolicy(GuestPolicyName name)
 *           <li><p> getGuestPolicy(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getGuestPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListGuestPolicies</td>
 *      <td><p> Get a page of OS Config guest policies.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listGuestPolicies(GuestPolicies.ListGuestPoliciesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listGuestPolicies(ProjectName parent)
 *           <li><p> listGuestPolicies(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listGuestPoliciesPagedCallable()
 *           <li><p> listGuestPoliciesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateGuestPolicy</td>
 *      <td><p> Update an OS Config guest policy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateGuestPolicy(GuestPolicies.UpdateGuestPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateGuestPolicy(GuestPolicies.GuestPolicy guestPolicy, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateGuestPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteGuestPolicy</td>
 *      <td><p> Delete an OS Config guest policy.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteGuestPolicy(GuestPolicies.DeleteGuestPolicyRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteGuestPolicy(GuestPolicyName name)
 *           <li><p> deleteGuestPolicy(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteGuestPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> LookupEffectiveGuestPolicy</td>
 *      <td><p> Lookup the effective guest policy that applies to a VM instance. This lookup merges all policies that are assigned to the instance ancestry.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> lookupEffectiveGuestPolicy(GuestPolicies.LookupEffectiveGuestPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> lookupEffectiveGuestPolicyCallable()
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
 * <p>This class can be customized by passing in a custom instance of OsConfigServiceSettings to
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
 * OsConfigServiceSettings osConfigServiceSettings =
 *     OsConfigServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * OsConfigServiceClient osConfigServiceClient =
 *     OsConfigServiceClient.create(osConfigServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * osConfigServiceClient.close();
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
 * OsConfigServiceSettings osConfigServiceSettings =
 *     OsConfigServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * OsConfigServiceClient osConfigServiceClient =
 *     OsConfigServiceClient.create(osConfigServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * osConfigServiceClient.close();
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
 * OsConfigServiceSettings osConfigServiceSettings =
 *     OsConfigServiceSettings.newHttpJsonBuilder().build();
 * OsConfigServiceClient osConfigServiceClient =
 *     OsConfigServiceClient.create(osConfigServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * osConfigServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class OsConfigServiceClient implements BackgroundResource {
  private final @Nullable OsConfigServiceSettings settings;
  private final OsConfigServiceStub stub;

  /** Constructs an instance of OsConfigServiceClient with default settings. */
  public static final OsConfigServiceClient create() throws IOException {
    return create(OsConfigServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of OsConfigServiceClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final OsConfigServiceClient create(OsConfigServiceSettings settings)
      throws IOException {
    return new OsConfigServiceClient(settings);
  }

  /**
   * Constructs an instance of OsConfigServiceClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(OsConfigServiceSettings).
   */
  public static final OsConfigServiceClient create(OsConfigServiceStub stub) {
    return new OsConfigServiceClient(stub);
  }

  /**
   * Constructs an instance of OsConfigServiceClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected OsConfigServiceClient(OsConfigServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((OsConfigServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected OsConfigServiceClient(OsConfigServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable OsConfigServiceSettings getSettings() {
    return settings;
  }

  public OsConfigServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Patch VM instances by creating and running a patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ExecutePatchJobRequest request =
   *       PatchJobs.ExecutePatchJobRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setDescription("description-1724546052")
   *           .setInstanceFilter(PatchJobs.PatchInstanceFilter.newBuilder().build())
   *           .setPatchConfig(PatchJobs.PatchConfig.newBuilder().build())
   *           .setDuration(Duration.newBuilder().build())
   *           .setDryRun(true)
   *           .setDisplayName("displayName1714148973")
   *           .setRollout(PatchJobs.PatchRollout.newBuilder().build())
   *           .build();
   *   PatchJobs.PatchJob response = osConfigServiceClient.executePatchJob(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchJobs.PatchJob executePatchJob(PatchJobs.ExecutePatchJobRequest request) {
    return executePatchJobCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code executePatchJob(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OsConfigServiceSettings}.
   *
   * <p>Patch VM instances by creating and running a patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ExecutePatchJobRequest request =
   *       PatchJobs.ExecutePatchJobRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setDescription("description-1724546052")
   *           .setInstanceFilter(PatchJobs.PatchInstanceFilter.newBuilder().build())
   *           .setPatchConfig(PatchJobs.PatchConfig.newBuilder().build())
   *           .setDuration(Duration.newBuilder().build())
   *           .setDryRun(true)
   *           .setDisplayName("displayName1714148973")
   *           .setRollout(PatchJobs.PatchRollout.newBuilder().build())
   *           .build();
   *   ApiFuture<PatchJobs.PatchJob> future =
   *       osConfigServiceClient.executePatchJobCallable().futureCall(request);
   *   // Do something.
   *   PatchJobs.PatchJob response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchJobs.ExecutePatchJobRequest, PatchJobs.PatchJob>
      executePatchJobCallable() {
    return stub.executePatchJobCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get the patch job. This can be used to track the progress of an ongoing patch job or review the
   * details of completed jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.GetPatchJobRequest request =
   *       PatchJobs.GetPatchJobRequest.newBuilder().setName("name3373707").build();
   *   PatchJobs.PatchJob response = osConfigServiceClient.getPatchJob(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchJobs.PatchJob getPatchJob(PatchJobs.GetPatchJobRequest request) {
    return getPatchJobCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getPatchJob(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OsConfigServiceSettings}.
   *
   * <p>Get the patch job. This can be used to track the progress of an ongoing patch job or review
   * the details of completed jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.GetPatchJobRequest request =
   *       PatchJobs.GetPatchJobRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<PatchJobs.PatchJob> future =
   *       osConfigServiceClient.getPatchJobCallable().futureCall(request);
   *   // Do something.
   *   PatchJobs.PatchJob response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchJobs.GetPatchJobRequest, PatchJobs.PatchJob>
      getPatchJobCallable() {
    return stub.getPatchJobCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Cancel a patch job. The patch job must be active. Canceled patch jobs cannot be restarted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.CancelPatchJobRequest request =
   *       PatchJobs.CancelPatchJobRequest.newBuilder().setName("name3373707").build();
   *   PatchJobs.PatchJob response = osConfigServiceClient.cancelPatchJob(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchJobs.PatchJob cancelPatchJob(PatchJobs.CancelPatchJobRequest request) {
    return cancelPatchJobCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code cancelPatchJob(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OsConfigServiceSettings}.
   *
   * <p>Cancel a patch job. The patch job must be active. Canceled patch jobs cannot be restarted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.CancelPatchJobRequest request =
   *       PatchJobs.CancelPatchJobRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<PatchJobs.PatchJob> future =
   *       osConfigServiceClient.cancelPatchJobCallable().futureCall(request);
   *   // Do something.
   *   PatchJobs.PatchJob response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchJobs.CancelPatchJobRequest, PatchJobs.PatchJob>
      cancelPatchJobCallable() {
    return stub.cancelPatchJobCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a list of patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobsRequest request =
   *       PatchJobs.ListPatchJobsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (PatchJobs.PatchJob element : osConfigServiceClient.listPatchJobs(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPatchJobsPagedResponse listPatchJobs(PatchJobs.ListPatchJobsRequest request) {
    return listPatchJobsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a list of patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobsRequest request =
   *       PatchJobs.ListPatchJobsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<PatchJobs.PatchJob> future =
   *       osConfigServiceClient.listPatchJobsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (PatchJobs.PatchJob element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchJobs.ListPatchJobsRequest, ListPatchJobsPagedResponse>
      listPatchJobsPagedCallable() {
    return stub.listPatchJobsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listPatchJobs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Get a list of patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobsRequest request =
   *       PatchJobs.ListPatchJobsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     PatchJobs.ListPatchJobsResponse response =
   *         osConfigServiceClient.listPatchJobsCallable().call(request);
   *     for (PatchJobs.PatchJob element : response.getPatchJobsList()) {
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
  public final UnaryCallable<PatchJobs.ListPatchJobsRequest, PatchJobs.ListPatchJobsResponse>
      listPatchJobsCallable() {
    return stub.listPatchJobsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a list of instance details for a given patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String parent = "parent-995424086";
   *   for (PatchJobs.PatchJobInstanceDetails element :
   *       osConfigServiceClient.listPatchJobInstanceDetails(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent for the instances are in the form of
   *     `projects/&#42;/patchJobs/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPatchJobInstanceDetailsPagedResponse listPatchJobInstanceDetails(String parent) {
    PatchJobs.ListPatchJobInstanceDetailsRequest request =
        PatchJobs.ListPatchJobInstanceDetailsRequest.newBuilder().setParent(parent).build();
    return listPatchJobInstanceDetails(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a list of instance details for a given patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobInstanceDetailsRequest request =
   *       PatchJobs.ListPatchJobInstanceDetailsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (PatchJobs.PatchJobInstanceDetails element :
   *       osConfigServiceClient.listPatchJobInstanceDetails(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPatchJobInstanceDetailsPagedResponse listPatchJobInstanceDetails(
      PatchJobs.ListPatchJobInstanceDetailsRequest request) {
    return listPatchJobInstanceDetailsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a list of instance details for a given patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobInstanceDetailsRequest request =
   *       PatchJobs.ListPatchJobInstanceDetailsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<PatchJobs.PatchJobInstanceDetails> future =
   *       osConfigServiceClient.listPatchJobInstanceDetailsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (PatchJobs.PatchJobInstanceDetails element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchJobs.ListPatchJobInstanceDetailsRequest, ListPatchJobInstanceDetailsPagedResponse>
      listPatchJobInstanceDetailsPagedCallable() {
    return stub.listPatchJobInstanceDetailsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listPatchJobInstanceDetails(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Get a list of instance details for a given patch job.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchJobs.ListPatchJobInstanceDetailsRequest request =
   *       PatchJobs.ListPatchJobInstanceDetailsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     PatchJobs.ListPatchJobInstanceDetailsResponse response =
   *         osConfigServiceClient.listPatchJobInstanceDetailsCallable().call(request);
   *     for (PatchJobs.PatchJobInstanceDetails element :
   *         response.getPatchJobInstanceDetailsList()) {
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
          PatchJobs.ListPatchJobInstanceDetailsRequest,
          PatchJobs.ListPatchJobInstanceDetailsResponse>
      listPatchJobInstanceDetailsCallable() {
    return stub.listPatchJobInstanceDetailsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.CreatePatchDeploymentRequest request =
   *       PatchDeployments.CreatePatchDeploymentRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPatchDeploymentId("patchDeploymentId-1180405976")
   *           .setPatchDeployment(PatchDeployments.PatchDeployment.newBuilder().build())
   *           .build();
   *   PatchDeployments.PatchDeployment response =
   *       osConfigServiceClient.createPatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment createPatchDeployment(
      PatchDeployments.CreatePatchDeploymentRequest request) {
    return createPatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createPatchDeployment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Create an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.CreatePatchDeploymentRequest request =
   *       PatchDeployments.CreatePatchDeploymentRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPatchDeploymentId("patchDeploymentId-1180405976")
   *           .setPatchDeployment(PatchDeployments.PatchDeployment.newBuilder().build())
   *           .build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.createPatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   PatchDeployments.PatchDeployment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.CreatePatchDeploymentRequest, PatchDeployments.PatchDeployment>
      createPatchDeploymentCallable() {
    return stub.createPatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.GetPatchDeploymentRequest request =
   *       PatchDeployments.GetPatchDeploymentRequest.newBuilder().setName("name3373707").build();
   *   PatchDeployments.PatchDeployment response = osConfigServiceClient.getPatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment getPatchDeployment(
      PatchDeployments.GetPatchDeploymentRequest request) {
    return getPatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getPatchDeployment(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Get an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.GetPatchDeploymentRequest request =
   *       PatchDeployments.GetPatchDeploymentRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.getPatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   PatchDeployments.PatchDeployment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.GetPatchDeploymentRequest, PatchDeployments.PatchDeployment>
      getPatchDeploymentCallable() {
    return stub.getPatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config patch deployments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.ListPatchDeploymentsRequest request =
   *       PatchDeployments.ListPatchDeploymentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (PatchDeployments.PatchDeployment element :
   *       osConfigServiceClient.listPatchDeployments(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListPatchDeploymentsPagedResponse listPatchDeployments(
      PatchDeployments.ListPatchDeploymentsRequest request) {
    return listPatchDeploymentsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config patch deployments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.ListPatchDeploymentsRequest request =
   *       PatchDeployments.ListPatchDeploymentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.listPatchDeploymentsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (PatchDeployments.PatchDeployment element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.ListPatchDeploymentsRequest, ListPatchDeploymentsPagedResponse>
      listPatchDeploymentsPagedCallable() {
    return stub.listPatchDeploymentsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listPatchDeployments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Get a page of OS Config patch deployments.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.ListPatchDeploymentsRequest request =
   *       PatchDeployments.ListPatchDeploymentsRequest.newBuilder()
   *           .setParent("parent-995424086")
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     PatchDeployments.ListPatchDeploymentsResponse response =
   *         osConfigServiceClient.listPatchDeploymentsCallable().call(request);
   *     for (PatchDeployments.PatchDeployment element : response.getPatchDeploymentsList()) {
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
          PatchDeployments.ListPatchDeploymentsRequest,
          PatchDeployments.ListPatchDeploymentsResponse>
      listPatchDeploymentsCallable() {
    return stub.listPatchDeploymentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.DeletePatchDeploymentRequest request =
   *       PatchDeployments.DeletePatchDeploymentRequest.newBuilder().setName("name3373707").build();
   *   osConfigServiceClient.deletePatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deletePatchDeployment(PatchDeployments.DeletePatchDeploymentRequest request) {
    deletePatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deletePatchDeployment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Delete an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.DeletePatchDeploymentRequest request =
   *       PatchDeployments.DeletePatchDeploymentRequest.newBuilder().setName("name3373707").build();
   *   ApiFuture<Empty> future =
   *       osConfigServiceClient.deletePatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchDeployments.DeletePatchDeploymentRequest, Empty>
      deletePatchDeploymentCallable() {
    return stub.deletePatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.PatchDeployment patchDeployment =
   *       PatchDeployments.PatchDeployment.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   PatchDeployments.PatchDeployment response =
   *       osConfigServiceClient.updatePatchDeployment(patchDeployment, updateMask);
   * }
   * }</pre>
   *
   * @param patchDeployment Required. The patch deployment to Update.
   * @param updateMask Optional. Field mask that controls which fields of the patch deployment
   *     should be updated.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment updatePatchDeployment(
      PatchDeployments.PatchDeployment patchDeployment, FieldMask updateMask) {
    PatchDeployments.UpdatePatchDeploymentRequest request =
        PatchDeployments.UpdatePatchDeploymentRequest.newBuilder()
            .setPatchDeployment(patchDeployment)
            .setUpdateMask(updateMask)
            .build();
    return updatePatchDeployment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.UpdatePatchDeploymentRequest request =
   *       PatchDeployments.UpdatePatchDeploymentRequest.newBuilder()
   *           .setPatchDeployment(PatchDeployments.PatchDeployment.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   PatchDeployments.PatchDeployment response =
   *       osConfigServiceClient.updatePatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment updatePatchDeployment(
      PatchDeployments.UpdatePatchDeploymentRequest request) {
    return updatePatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updatePatchDeployment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Update an OS Config patch deployment.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.UpdatePatchDeploymentRequest request =
   *       PatchDeployments.UpdatePatchDeploymentRequest.newBuilder()
   *           .setPatchDeployment(PatchDeployments.PatchDeployment.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.updatePatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   PatchDeployments.PatchDeployment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.UpdatePatchDeploymentRequest, PatchDeployments.PatchDeployment>
      updatePatchDeploymentCallable() {
    return stub.updatePatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment to "PAUSED". Patch deployment in paused state doesn't generate
   * patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeploymentName name = PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]");
   *   PatchDeployments.PatchDeployment response = osConfigServiceClient.pausePatchDeployment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the patch deployment in the form
   *     `projects/&#42;/patchDeployments/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment pausePatchDeployment(
      @Nullable PatchDeploymentName name) {
    PatchDeployments.PausePatchDeploymentRequest request =
        PatchDeployments.PausePatchDeploymentRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return pausePatchDeployment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment to "PAUSED". Patch deployment in paused state doesn't generate
   * patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String name = PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString();
   *   PatchDeployments.PatchDeployment response = osConfigServiceClient.pausePatchDeployment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the patch deployment in the form
   *     `projects/&#42;/patchDeployments/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment pausePatchDeployment(String name) {
    PatchDeployments.PausePatchDeploymentRequest request =
        PatchDeployments.PausePatchDeploymentRequest.newBuilder().setName(name).build();
    return pausePatchDeployment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment to "PAUSED". Patch deployment in paused state doesn't generate
   * patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.PausePatchDeploymentRequest request =
   *       PatchDeployments.PausePatchDeploymentRequest.newBuilder()
   *           .setName(PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString())
   *           .build();
   *   PatchDeployments.PatchDeployment response =
   *       osConfigServiceClient.pausePatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment pausePatchDeployment(
      PatchDeployments.PausePatchDeploymentRequest request) {
    return pausePatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code pausePatchDeployment(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Change state of patch deployment to "PAUSED". Patch deployment in paused state doesn't
   * generate patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.PausePatchDeploymentRequest request =
   *       PatchDeployments.PausePatchDeploymentRequest.newBuilder()
   *           .setName(PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString())
   *           .build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.pausePatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   PatchDeployments.PatchDeployment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.PausePatchDeploymentRequest, PatchDeployments.PatchDeployment>
      pausePatchDeploymentCallable() {
    return stub.pausePatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment back to "ACTIVE". Patch deployment in active state continues
   * to generate patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeploymentName name = PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]");
   *   PatchDeployments.PatchDeployment response = osConfigServiceClient.resumePatchDeployment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the patch deployment in the form
   *     `projects/&#42;/patchDeployments/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment resumePatchDeployment(
      @Nullable PatchDeploymentName name) {
    PatchDeployments.ResumePatchDeploymentRequest request =
        PatchDeployments.ResumePatchDeploymentRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return resumePatchDeployment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment back to "ACTIVE". Patch deployment in active state continues
   * to generate patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String name = PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString();
   *   PatchDeployments.PatchDeployment response = osConfigServiceClient.resumePatchDeployment(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the patch deployment in the form
   *     `projects/&#42;/patchDeployments/&#42;`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment resumePatchDeployment(String name) {
    PatchDeployments.ResumePatchDeploymentRequest request =
        PatchDeployments.ResumePatchDeploymentRequest.newBuilder().setName(name).build();
    return resumePatchDeployment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Change state of patch deployment back to "ACTIVE". Patch deployment in active state continues
   * to generate patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.ResumePatchDeploymentRequest request =
   *       PatchDeployments.ResumePatchDeploymentRequest.newBuilder()
   *           .setName(PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString())
   *           .build();
   *   PatchDeployments.PatchDeployment response =
   *       osConfigServiceClient.resumePatchDeployment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final PatchDeployments.PatchDeployment resumePatchDeployment(
      PatchDeployments.ResumePatchDeploymentRequest request) {
    return resumePatchDeploymentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code resumePatchDeployment(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Change state of patch deployment back to "ACTIVE". Patch deployment in active state
   * continues to generate patch jobs.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   PatchDeployments.ResumePatchDeploymentRequest request =
   *       PatchDeployments.ResumePatchDeploymentRequest.newBuilder()
   *           .setName(PatchDeploymentName.of("[PROJECT]", "[PATCH_DEPLOYMENT]").toString())
   *           .build();
   *   ApiFuture<PatchDeployments.PatchDeployment> future =
   *       osConfigServiceClient.resumePatchDeploymentCallable().futureCall(request);
   *   // Do something.
   *   PatchDeployments.PatchDeployment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          PatchDeployments.ResumePatchDeploymentRequest, PatchDeployments.PatchDeployment>
      resumePatchDeploymentCallable() {
    return stub.resumePatchDeploymentCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   GuestPolicies.GuestPolicy guestPolicy = GuestPolicies.GuestPolicy.newBuilder().build();
   *   GuestPolicies.GuestPolicy response =
   *       osConfigServiceClient.createGuestPolicy(parent, guestPolicy);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the parent using one of the following forms:
   *     `projects/{project_number}`.
   * @param guestPolicy Required. The GuestPolicy to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy createGuestPolicy(
      @Nullable ProjectName parent, GuestPolicies.GuestPolicy guestPolicy) {
    GuestPolicies.CreateGuestPolicyRequest request =
        GuestPolicies.CreateGuestPolicyRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setGuestPolicy(guestPolicy)
            .build();
    return createGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   GuestPolicies.GuestPolicy guestPolicy = GuestPolicies.GuestPolicy.newBuilder().build();
   *   GuestPolicies.GuestPolicy response =
   *       osConfigServiceClient.createGuestPolicy(parent, guestPolicy);
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the parent using one of the following forms:
   *     `projects/{project_number}`.
   * @param guestPolicy Required. The GuestPolicy to create.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy createGuestPolicy(
      String parent, GuestPolicies.GuestPolicy guestPolicy) {
    GuestPolicies.CreateGuestPolicyRequest request =
        GuestPolicies.CreateGuestPolicyRequest.newBuilder()
            .setParent(parent)
            .setGuestPolicy(guestPolicy)
            .build();
    return createGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.CreateGuestPolicyRequest request =
   *       GuestPolicies.CreateGuestPolicyRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setGuestPolicyId("guestPolicyId1234592741")
   *           .setGuestPolicy(GuestPolicies.GuestPolicy.newBuilder().build())
   *           .build();
   *   GuestPolicies.GuestPolicy response = osConfigServiceClient.createGuestPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy createGuestPolicy(
      GuestPolicies.CreateGuestPolicyRequest request) {
    return createGuestPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createGuestPolicy(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Create an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.CreateGuestPolicyRequest request =
   *       GuestPolicies.CreateGuestPolicyRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setGuestPolicyId("guestPolicyId1234592741")
   *           .setGuestPolicy(GuestPolicies.GuestPolicy.newBuilder().build())
   *           .build();
   *   ApiFuture<GuestPolicies.GuestPolicy> future =
   *       osConfigServiceClient.createGuestPolicyCallable().futureCall(request);
   *   // Do something.
   *   GuestPolicies.GuestPolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GuestPolicies.CreateGuestPolicyRequest, GuestPolicies.GuestPolicy>
      createGuestPolicyCallable() {
    return stub.createGuestPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicyName name = GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]");
   *   GuestPolicies.GuestPolicy response = osConfigServiceClient.getGuestPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the guest policy using one of the following forms:
   *     `projects/{project_number}/guestPolicies/{guest_policy_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy getGuestPolicy(@Nullable GuestPolicyName name) {
    GuestPolicies.GetGuestPolicyRequest request =
        GuestPolicies.GetGuestPolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String name = GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString();
   *   GuestPolicies.GuestPolicy response = osConfigServiceClient.getGuestPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the guest policy using one of the following forms:
   *     `projects/{project_number}/guestPolicies/{guest_policy_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy getGuestPolicy(String name) {
    GuestPolicies.GetGuestPolicyRequest request =
        GuestPolicies.GetGuestPolicyRequest.newBuilder().setName(name).build();
    return getGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.GetGuestPolicyRequest request =
   *       GuestPolicies.GetGuestPolicyRequest.newBuilder()
   *           .setName(GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString())
   *           .build();
   *   GuestPolicies.GuestPolicy response = osConfigServiceClient.getGuestPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy getGuestPolicy(
      GuestPolicies.GetGuestPolicyRequest request) {
    return getGuestPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getGuestPolicy(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link OsConfigServiceSettings}.
   *
   * <p>Get an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.GetGuestPolicyRequest request =
   *       GuestPolicies.GetGuestPolicyRequest.newBuilder()
   *           .setName(GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString())
   *           .build();
   *   ApiFuture<GuestPolicies.GuestPolicy> future =
   *       osConfigServiceClient.getGuestPolicyCallable().futureCall(request);
   *   // Do something.
   *   GuestPolicies.GuestPolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GuestPolicies.GetGuestPolicyRequest, GuestPolicies.GuestPolicy>
      getGuestPolicyCallable() {
    return stub.getGuestPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config guest policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   ProjectName parent = ProjectName.of("[PROJECT]");
   *   for (GuestPolicies.GuestPolicy element :
   *       osConfigServiceClient.listGuestPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the parent using one of the following forms:
   *     `projects/{project_number}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGuestPoliciesPagedResponse listGuestPolicies(@Nullable ProjectName parent) {
    GuestPolicies.ListGuestPoliciesRequest request =
        GuestPolicies.ListGuestPoliciesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listGuestPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config guest policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String parent = ProjectName.of("[PROJECT]").toString();
   *   for (GuestPolicies.GuestPolicy element :
   *       osConfigServiceClient.listGuestPolicies(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The resource name of the parent using one of the following forms:
   *     `projects/{project_number}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGuestPoliciesPagedResponse listGuestPolicies(String parent) {
    GuestPolicies.ListGuestPoliciesRequest request =
        GuestPolicies.ListGuestPoliciesRequest.newBuilder().setParent(parent).build();
    return listGuestPolicies(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config guest policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.ListGuestPoliciesRequest request =
   *       GuestPolicies.ListGuestPoliciesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (GuestPolicies.GuestPolicy element :
   *       osConfigServiceClient.listGuestPolicies(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListGuestPoliciesPagedResponse listGuestPolicies(
      GuestPolicies.ListGuestPoliciesRequest request) {
    return listGuestPoliciesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Get a page of OS Config guest policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.ListGuestPoliciesRequest request =
   *       GuestPolicies.ListGuestPoliciesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<GuestPolicies.GuestPolicy> future =
   *       osConfigServiceClient.listGuestPoliciesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (GuestPolicies.GuestPolicy element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<GuestPolicies.ListGuestPoliciesRequest, ListGuestPoliciesPagedResponse>
      listGuestPoliciesPagedCallable() {
    return stub.listGuestPoliciesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listGuestPolicies(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Get a page of OS Config guest policies.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.ListGuestPoliciesRequest request =
   *       GuestPolicies.ListGuestPoliciesRequest.newBuilder()
   *           .setParent(ProjectName.of("[PROJECT]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     GuestPolicies.ListGuestPoliciesResponse response =
   *         osConfigServiceClient.listGuestPoliciesCallable().call(request);
   *     for (GuestPolicies.GuestPolicy element : response.getGuestPoliciesList()) {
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
          GuestPolicies.ListGuestPoliciesRequest, GuestPolicies.ListGuestPoliciesResponse>
      listGuestPoliciesCallable() {
    return stub.listGuestPoliciesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.GuestPolicy guestPolicy = GuestPolicies.GuestPolicy.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   GuestPolicies.GuestPolicy response =
   *       osConfigServiceClient.updateGuestPolicy(guestPolicy, updateMask);
   * }
   * }</pre>
   *
   * @param guestPolicy Required. The updated GuestPolicy.
   * @param updateMask Field mask that controls which fields of the guest policy should be updated.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy updateGuestPolicy(
      GuestPolicies.GuestPolicy guestPolicy, FieldMask updateMask) {
    GuestPolicies.UpdateGuestPolicyRequest request =
        GuestPolicies.UpdateGuestPolicyRequest.newBuilder()
            .setGuestPolicy(guestPolicy)
            .setUpdateMask(updateMask)
            .build();
    return updateGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Update an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.UpdateGuestPolicyRequest request =
   *       GuestPolicies.UpdateGuestPolicyRequest.newBuilder()
   *           .setGuestPolicy(GuestPolicies.GuestPolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   GuestPolicies.GuestPolicy response = osConfigServiceClient.updateGuestPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.GuestPolicy updateGuestPolicy(
      GuestPolicies.UpdateGuestPolicyRequest request) {
    return updateGuestPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateGuestPolicy(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Update an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.UpdateGuestPolicyRequest request =
   *       GuestPolicies.UpdateGuestPolicyRequest.newBuilder()
   *           .setGuestPolicy(GuestPolicies.GuestPolicy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<GuestPolicies.GuestPolicy> future =
   *       osConfigServiceClient.updateGuestPolicyCallable().futureCall(request);
   *   // Do something.
   *   GuestPolicies.GuestPolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GuestPolicies.UpdateGuestPolicyRequest, GuestPolicies.GuestPolicy>
      updateGuestPolicyCallable() {
    return stub.updateGuestPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicyName name = GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]");
   *   osConfigServiceClient.deleteGuestPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the guest policy using one of the following forms:
   *     `projects/{project_number}/guestPolicies/{guest_policy_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteGuestPolicy(@Nullable GuestPolicyName name) {
    GuestPolicies.DeleteGuestPolicyRequest request =
        GuestPolicies.DeleteGuestPolicyRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    deleteGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   String name = GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString();
   *   osConfigServiceClient.deleteGuestPolicy(name);
   * }
   * }</pre>
   *
   * @param name Required. The resource name of the guest policy using one of the following forms:
   *     `projects/{project_number}/guestPolicies/{guest_policy_id}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteGuestPolicy(String name) {
    GuestPolicies.DeleteGuestPolicyRequest request =
        GuestPolicies.DeleteGuestPolicyRequest.newBuilder().setName(name).build();
    deleteGuestPolicy(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Delete an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.DeleteGuestPolicyRequest request =
   *       GuestPolicies.DeleteGuestPolicyRequest.newBuilder()
   *           .setName(GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString())
   *           .build();
   *   osConfigServiceClient.deleteGuestPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteGuestPolicy(GuestPolicies.DeleteGuestPolicyRequest request) {
    deleteGuestPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteGuestPolicy(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Delete an OS Config guest policy.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.DeleteGuestPolicyRequest request =
   *       GuestPolicies.DeleteGuestPolicyRequest.newBuilder()
   *           .setName(GuestPolicyName.of("[PROJECT]", "[GUEST_POLICY]").toString())
   *           .build();
   *   ApiFuture<Empty> future =
   *       osConfigServiceClient.deleteGuestPolicyCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GuestPolicies.DeleteGuestPolicyRequest, Empty>
      deleteGuestPolicyCallable() {
    return stub.deleteGuestPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lookup the effective guest policy that applies to a VM instance. This lookup merges all
   * policies that are assigned to the instance ancestry.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.LookupEffectiveGuestPolicyRequest request =
   *       GuestPolicies.LookupEffectiveGuestPolicyRequest.newBuilder()
   *           .setInstance("instance555127957")
   *           .setOsShortName("osShortName1253394339")
   *           .setOsVersion("osVersion1812004436")
   *           .setOsArchitecture("osArchitecture1339954519")
   *           .build();
   *   GuestPolicies.EffectiveGuestPolicy response =
   *       osConfigServiceClient.lookupEffectiveGuestPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GuestPolicies.EffectiveGuestPolicy lookupEffectiveGuestPolicy(
      GuestPolicies.LookupEffectiveGuestPolicyRequest request) {
    return lookupEffectiveGuestPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * lookupEffectiveGuestPolicy(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link OsConfigServiceSettings}.
   *
   * <p>Lookup the effective guest policy that applies to a VM instance. This lookup merges all
   * policies that are assigned to the instance ancestry.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (OsConfigServiceClient osConfigServiceClient = OsConfigServiceClient.create()) {
   *   GuestPolicies.LookupEffectiveGuestPolicyRequest request =
   *       GuestPolicies.LookupEffectiveGuestPolicyRequest.newBuilder()
   *           .setInstance("instance555127957")
   *           .setOsShortName("osShortName1253394339")
   *           .setOsVersion("osVersion1812004436")
   *           .setOsArchitecture("osArchitecture1339954519")
   *           .build();
   *   ApiFuture<GuestPolicies.EffectiveGuestPolicy> future =
   *       osConfigServiceClient.lookupEffectiveGuestPolicyCallable().futureCall(request);
   *   // Do something.
   *   GuestPolicies.EffectiveGuestPolicy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          GuestPolicies.LookupEffectiveGuestPolicyRequest, GuestPolicies.EffectiveGuestPolicy>
      lookupEffectiveGuestPolicyCallable() {
    return stub.lookupEffectiveGuestPolicyCallable();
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

  public static class ListPatchJobsPagedResponse
      extends AbstractPagedListResponse<
          PatchJobs.ListPatchJobsRequest,
          PatchJobs.ListPatchJobsResponse,
          PatchJobs.PatchJob,
          ListPatchJobsPage,
          ListPatchJobsFixedSizeCollection> {

    public static ApiFuture<ListPatchJobsPagedResponse> createAsync(
        PageContext<
                PatchJobs.ListPatchJobsRequest, PatchJobs.ListPatchJobsResponse, PatchJobs.PatchJob>
            context,
        ApiFuture<PatchJobs.ListPatchJobsResponse> futureResponse) {
      ApiFuture<ListPatchJobsPage> futurePage =
          ListPatchJobsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListPatchJobsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListPatchJobsPagedResponse(ListPatchJobsPage page) {
      super(page, ListPatchJobsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListPatchJobsPage
      extends AbstractPage<
          PatchJobs.ListPatchJobsRequest,
          PatchJobs.ListPatchJobsResponse,
          PatchJobs.PatchJob,
          ListPatchJobsPage> {

    private ListPatchJobsPage(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobsRequest, PatchJobs.ListPatchJobsResponse, PatchJobs.PatchJob>
            context,
        PatchJobs.@Nullable ListPatchJobsResponse response) {
      super(context, response);
    }

    private static ListPatchJobsPage createEmptyPage() {
      return new ListPatchJobsPage(null, null);
    }

    @Override
    protected ListPatchJobsPage createPage(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobsRequest, PatchJobs.ListPatchJobsResponse, PatchJobs.PatchJob>
            context,
        PatchJobs.@Nullable ListPatchJobsResponse response) {
      return new ListPatchJobsPage(context, response);
    }

    @Override
    public ApiFuture<ListPatchJobsPage> createPageAsync(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobsRequest, PatchJobs.ListPatchJobsResponse, PatchJobs.PatchJob>
            context,
        ApiFuture<PatchJobs.ListPatchJobsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListPatchJobsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          PatchJobs.ListPatchJobsRequest,
          PatchJobs.ListPatchJobsResponse,
          PatchJobs.PatchJob,
          ListPatchJobsPage,
          ListPatchJobsFixedSizeCollection> {

    private ListPatchJobsFixedSizeCollection(
        @Nullable List<ListPatchJobsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListPatchJobsFixedSizeCollection createEmptyCollection() {
      return new ListPatchJobsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListPatchJobsFixedSizeCollection createCollection(
        @Nullable List<ListPatchJobsPage> pages, int collectionSize) {
      return new ListPatchJobsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListPatchJobInstanceDetailsPagedResponse
      extends AbstractPagedListResponse<
          PatchJobs.ListPatchJobInstanceDetailsRequest,
          PatchJobs.ListPatchJobInstanceDetailsResponse,
          PatchJobs.PatchJobInstanceDetails,
          ListPatchJobInstanceDetailsPage,
          ListPatchJobInstanceDetailsFixedSizeCollection> {

    public static ApiFuture<ListPatchJobInstanceDetailsPagedResponse> createAsync(
        PageContext<
                PatchJobs.ListPatchJobInstanceDetailsRequest,
                PatchJobs.ListPatchJobInstanceDetailsResponse,
                PatchJobs.PatchJobInstanceDetails>
            context,
        ApiFuture<PatchJobs.ListPatchJobInstanceDetailsResponse> futureResponse) {
      ApiFuture<ListPatchJobInstanceDetailsPage> futurePage =
          ListPatchJobInstanceDetailsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListPatchJobInstanceDetailsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListPatchJobInstanceDetailsPagedResponse(ListPatchJobInstanceDetailsPage page) {
      super(page, ListPatchJobInstanceDetailsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListPatchJobInstanceDetailsPage
      extends AbstractPage<
          PatchJobs.ListPatchJobInstanceDetailsRequest,
          PatchJobs.ListPatchJobInstanceDetailsResponse,
          PatchJobs.PatchJobInstanceDetails,
          ListPatchJobInstanceDetailsPage> {

    private ListPatchJobInstanceDetailsPage(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobInstanceDetailsRequest,
                PatchJobs.ListPatchJobInstanceDetailsResponse,
                PatchJobs.PatchJobInstanceDetails>
            context,
        PatchJobs.@Nullable ListPatchJobInstanceDetailsResponse response) {
      super(context, response);
    }

    private static ListPatchJobInstanceDetailsPage createEmptyPage() {
      return new ListPatchJobInstanceDetailsPage(null, null);
    }

    @Override
    protected ListPatchJobInstanceDetailsPage createPage(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobInstanceDetailsRequest,
                PatchJobs.ListPatchJobInstanceDetailsResponse,
                PatchJobs.PatchJobInstanceDetails>
            context,
        PatchJobs.@Nullable ListPatchJobInstanceDetailsResponse response) {
      return new ListPatchJobInstanceDetailsPage(context, response);
    }

    @Override
    public ApiFuture<ListPatchJobInstanceDetailsPage> createPageAsync(
        @Nullable
            PageContext<
                PatchJobs.ListPatchJobInstanceDetailsRequest,
                PatchJobs.ListPatchJobInstanceDetailsResponse,
                PatchJobs.PatchJobInstanceDetails>
            context,
        ApiFuture<PatchJobs.ListPatchJobInstanceDetailsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListPatchJobInstanceDetailsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          PatchJobs.ListPatchJobInstanceDetailsRequest,
          PatchJobs.ListPatchJobInstanceDetailsResponse,
          PatchJobs.PatchJobInstanceDetails,
          ListPatchJobInstanceDetailsPage,
          ListPatchJobInstanceDetailsFixedSizeCollection> {

    private ListPatchJobInstanceDetailsFixedSizeCollection(
        @Nullable List<ListPatchJobInstanceDetailsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListPatchJobInstanceDetailsFixedSizeCollection createEmptyCollection() {
      return new ListPatchJobInstanceDetailsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListPatchJobInstanceDetailsFixedSizeCollection createCollection(
        @Nullable List<ListPatchJobInstanceDetailsPage> pages, int collectionSize) {
      return new ListPatchJobInstanceDetailsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListPatchDeploymentsPagedResponse
      extends AbstractPagedListResponse<
          PatchDeployments.ListPatchDeploymentsRequest,
          PatchDeployments.ListPatchDeploymentsResponse,
          PatchDeployments.PatchDeployment,
          ListPatchDeploymentsPage,
          ListPatchDeploymentsFixedSizeCollection> {

    public static ApiFuture<ListPatchDeploymentsPagedResponse> createAsync(
        PageContext<
                PatchDeployments.ListPatchDeploymentsRequest,
                PatchDeployments.ListPatchDeploymentsResponse,
                PatchDeployments.PatchDeployment>
            context,
        ApiFuture<PatchDeployments.ListPatchDeploymentsResponse> futureResponse) {
      ApiFuture<ListPatchDeploymentsPage> futurePage =
          ListPatchDeploymentsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListPatchDeploymentsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListPatchDeploymentsPagedResponse(ListPatchDeploymentsPage page) {
      super(page, ListPatchDeploymentsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListPatchDeploymentsPage
      extends AbstractPage<
          PatchDeployments.ListPatchDeploymentsRequest,
          PatchDeployments.ListPatchDeploymentsResponse,
          PatchDeployments.PatchDeployment,
          ListPatchDeploymentsPage> {

    private ListPatchDeploymentsPage(
        @Nullable
            PageContext<
                PatchDeployments.ListPatchDeploymentsRequest,
                PatchDeployments.ListPatchDeploymentsResponse,
                PatchDeployments.PatchDeployment>
            context,
        PatchDeployments.@Nullable ListPatchDeploymentsResponse response) {
      super(context, response);
    }

    private static ListPatchDeploymentsPage createEmptyPage() {
      return new ListPatchDeploymentsPage(null, null);
    }

    @Override
    protected ListPatchDeploymentsPage createPage(
        @Nullable
            PageContext<
                PatchDeployments.ListPatchDeploymentsRequest,
                PatchDeployments.ListPatchDeploymentsResponse,
                PatchDeployments.PatchDeployment>
            context,
        PatchDeployments.@Nullable ListPatchDeploymentsResponse response) {
      return new ListPatchDeploymentsPage(context, response);
    }

    @Override
    public ApiFuture<ListPatchDeploymentsPage> createPageAsync(
        @Nullable
            PageContext<
                PatchDeployments.ListPatchDeploymentsRequest,
                PatchDeployments.ListPatchDeploymentsResponse,
                PatchDeployments.PatchDeployment>
            context,
        ApiFuture<PatchDeployments.ListPatchDeploymentsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListPatchDeploymentsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          PatchDeployments.ListPatchDeploymentsRequest,
          PatchDeployments.ListPatchDeploymentsResponse,
          PatchDeployments.PatchDeployment,
          ListPatchDeploymentsPage,
          ListPatchDeploymentsFixedSizeCollection> {

    private ListPatchDeploymentsFixedSizeCollection(
        @Nullable List<ListPatchDeploymentsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListPatchDeploymentsFixedSizeCollection createEmptyCollection() {
      return new ListPatchDeploymentsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListPatchDeploymentsFixedSizeCollection createCollection(
        @Nullable List<ListPatchDeploymentsPage> pages, int collectionSize) {
      return new ListPatchDeploymentsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class ListGuestPoliciesPagedResponse
      extends AbstractPagedListResponse<
          GuestPolicies.ListGuestPoliciesRequest,
          GuestPolicies.ListGuestPoliciesResponse,
          GuestPolicies.GuestPolicy,
          ListGuestPoliciesPage,
          ListGuestPoliciesFixedSizeCollection> {

    public static ApiFuture<ListGuestPoliciesPagedResponse> createAsync(
        PageContext<
                GuestPolicies.ListGuestPoliciesRequest,
                GuestPolicies.ListGuestPoliciesResponse,
                GuestPolicies.GuestPolicy>
            context,
        ApiFuture<GuestPolicies.ListGuestPoliciesResponse> futureResponse) {
      ApiFuture<ListGuestPoliciesPage> futurePage =
          ListGuestPoliciesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListGuestPoliciesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListGuestPoliciesPagedResponse(ListGuestPoliciesPage page) {
      super(page, ListGuestPoliciesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListGuestPoliciesPage
      extends AbstractPage<
          GuestPolicies.ListGuestPoliciesRequest,
          GuestPolicies.ListGuestPoliciesResponse,
          GuestPolicies.GuestPolicy,
          ListGuestPoliciesPage> {

    private ListGuestPoliciesPage(
        @Nullable
            PageContext<
                GuestPolicies.ListGuestPoliciesRequest,
                GuestPolicies.ListGuestPoliciesResponse,
                GuestPolicies.GuestPolicy>
            context,
        GuestPolicies.@Nullable ListGuestPoliciesResponse response) {
      super(context, response);
    }

    private static ListGuestPoliciesPage createEmptyPage() {
      return new ListGuestPoliciesPage(null, null);
    }

    @Override
    protected ListGuestPoliciesPage createPage(
        @Nullable
            PageContext<
                GuestPolicies.ListGuestPoliciesRequest,
                GuestPolicies.ListGuestPoliciesResponse,
                GuestPolicies.GuestPolicy>
            context,
        GuestPolicies.@Nullable ListGuestPoliciesResponse response) {
      return new ListGuestPoliciesPage(context, response);
    }

    @Override
    public ApiFuture<ListGuestPoliciesPage> createPageAsync(
        @Nullable
            PageContext<
                GuestPolicies.ListGuestPoliciesRequest,
                GuestPolicies.ListGuestPoliciesResponse,
                GuestPolicies.GuestPolicy>
            context,
        ApiFuture<GuestPolicies.ListGuestPoliciesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListGuestPoliciesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          GuestPolicies.ListGuestPoliciesRequest,
          GuestPolicies.ListGuestPoliciesResponse,
          GuestPolicies.GuestPolicy,
          ListGuestPoliciesPage,
          ListGuestPoliciesFixedSizeCollection> {

    private ListGuestPoliciesFixedSizeCollection(
        @Nullable List<ListGuestPoliciesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListGuestPoliciesFixedSizeCollection createEmptyCollection() {
      return new ListGuestPoliciesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListGuestPoliciesFixedSizeCollection createCollection(
        @Nullable List<ListGuestPoliciesPage> pages, int collectionSize) {
      return new ListGuestPoliciesFixedSizeCollection(pages, collectionSize);
    }
  }
}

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

package com.google.cloud.compute.v1;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.compute.v1.stub.GlobalFrontendSettingsServiceStub;
import com.google.cloud.compute.v1.stub.GlobalFrontendSettingsServiceStubSettings;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: The GlobalFrontendSettings API.
 *
 * <p>This client uses GlobalFrontendSettingsService version 2026-11-01.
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
 * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
 *     GlobalFrontendSettingsServiceClient.create()) {
 *   String project = "project-309310695";
 *   GlobalFrontendSettings response = globalFrontendSettingsServiceClient.get(project);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the GlobalFrontendSettingsServiceClient object to clean up
 * resources such as threads. In the example above, try-with-resources is used, which automatically
 * calls close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> Get</td>
 *      <td><p> Gets the Global Frontend Billing Bundle Settings for a project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> get(GetGlobalFrontendSettingRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> get(String project)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> Patch</td>
 *      <td><p> Updates the Global Frontend Billing Bundle Settings for a project.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> patch(PatchGlobalFrontendSettingRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> patch(String project, GlobalFrontendSettings globalFrontendSettingsResource)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> patchCallable()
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
 * GlobalFrontendSettingsServiceSettings to create(). For example:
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
 * GlobalFrontendSettingsServiceSettings globalFrontendSettingsServiceSettings =
 *     GlobalFrontendSettingsServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
 *     GlobalFrontendSettingsServiceClient.create(globalFrontendSettingsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * globalFrontendSettingsServiceClient.close();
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
 * GlobalFrontendSettingsServiceSettings globalFrontendSettingsServiceSettings =
 *     GlobalFrontendSettingsServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
 *     GlobalFrontendSettingsServiceClient.create(globalFrontendSettingsServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * globalFrontendSettingsServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GlobalFrontendSettingsServiceClient implements BackgroundResource {
  private final @Nullable GlobalFrontendSettingsServiceSettings settings;
  private final GlobalFrontendSettingsServiceStub stub;

  /** Constructs an instance of GlobalFrontendSettingsServiceClient with default settings. */
  public static final GlobalFrontendSettingsServiceClient create() throws IOException {
    return create(GlobalFrontendSettingsServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of GlobalFrontendSettingsServiceClient, using the given settings. The
   * channels are created based on the settings passed in, or defaults for any settings that are not
   * set.
   */
  public static final GlobalFrontendSettingsServiceClient create(
      GlobalFrontendSettingsServiceSettings settings) throws IOException {
    return new GlobalFrontendSettingsServiceClient(settings);
  }

  /**
   * Constructs an instance of GlobalFrontendSettingsServiceClient, using the given stub for making
   * calls. This is for advanced usage - prefer using create(GlobalFrontendSettingsServiceSettings).
   */
  public static final GlobalFrontendSettingsServiceClient create(
      GlobalFrontendSettingsServiceStub stub) {
    return new GlobalFrontendSettingsServiceClient(stub);
  }

  /**
   * Constructs an instance of GlobalFrontendSettingsServiceClient, using the given settings. This
   * is protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected GlobalFrontendSettingsServiceClient(GlobalFrontendSettingsServiceSettings settings)
      throws IOException {
    this.settings = settings;
    this.stub =
        ((GlobalFrontendSettingsServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected GlobalFrontendSettingsServiceClient(GlobalFrontendSettingsServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable GlobalFrontendSettingsServiceSettings getSettings() {
    return settings;
  }

  public GlobalFrontendSettingsServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   String project = "project-309310695";
   *   GlobalFrontendSettings response = globalFrontendSettingsServiceClient.get(project);
   * }
   * }</pre>
   *
   * @param project Required. Project ID for this request.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GlobalFrontendSettings get(String project) {
    GetGlobalFrontendSettingRequest request =
        GetGlobalFrontendSettingRequest.newBuilder().setProject(project).build();
    return get(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   GetGlobalFrontendSettingRequest request =
   *       GetGlobalFrontendSettingRequest.newBuilder().setProject("project-309310695").build();
   *   GlobalFrontendSettings response = globalFrontendSettingsServiceClient.get(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GlobalFrontendSettings get(GetGlobalFrontendSettingRequest request) {
    return getCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code get(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries or
   * timeouts</a> through {@link GlobalFrontendSettingsServiceSettings}.
   *
   * <p>Gets the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   GetGlobalFrontendSettingRequest request =
   *       GetGlobalFrontendSettingRequest.newBuilder().setProject("project-309310695").build();
   *   ApiFuture<GlobalFrontendSettings> future =
   *       globalFrontendSettingsServiceClient.getCallable().futureCall(request);
   *   // Do something.
   *   GlobalFrontendSettings response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetGlobalFrontendSettingRequest, GlobalFrontendSettings>
      getCallable() {
    return stub.getCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   String project = "project-309310695";
   *   GlobalFrontendSettings globalFrontendSettingsResource =
   *       GlobalFrontendSettings.newBuilder().build();
   *   GlobalFrontendSettingsPatchResponse response =
   *       globalFrontendSettingsServiceClient.patch(project, globalFrontendSettingsResource);
   * }
   * }</pre>
   *
   * @param project Required. Project ID for this request.
   * @param globalFrontendSettingsResource The body resource for this request
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GlobalFrontendSettingsPatchResponse patch(
      String project, GlobalFrontendSettings globalFrontendSettingsResource) {
    PatchGlobalFrontendSettingRequest request =
        PatchGlobalFrontendSettingRequest.newBuilder()
            .setProject(project)
            .setGlobalFrontendSettingsResource(globalFrontendSettingsResource)
            .build();
    return patch(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   PatchGlobalFrontendSettingRequest request =
   *       PatchGlobalFrontendSettingRequest.newBuilder()
   *           .setGlobalFrontendSettingsResource(GlobalFrontendSettings.newBuilder().build())
   *           .setProject("project-309310695")
   *           .setRequestId("requestId693933066")
   *           .setUpdateMask("updateMask-296147115")
   *           .build();
   *   GlobalFrontendSettingsPatchResponse response =
   *       globalFrontendSettingsServiceClient.patch(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final GlobalFrontendSettingsPatchResponse patch(
      PatchGlobalFrontendSettingRequest request) {
    return patchCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code patch(...)} on this client
   * and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries or
   * timeouts</a> through {@link GlobalFrontendSettingsServiceSettings}.
   *
   * <p>Updates the Global Frontend Billing Bundle Settings for a project.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (GlobalFrontendSettingsServiceClient globalFrontendSettingsServiceClient =
   *     GlobalFrontendSettingsServiceClient.create()) {
   *   PatchGlobalFrontendSettingRequest request =
   *       PatchGlobalFrontendSettingRequest.newBuilder()
   *           .setGlobalFrontendSettingsResource(GlobalFrontendSettings.newBuilder().build())
   *           .setProject("project-309310695")
   *           .setRequestId("requestId693933066")
   *           .setUpdateMask("updateMask-296147115")
   *           .build();
   *   ApiFuture<GlobalFrontendSettingsPatchResponse> future =
   *       globalFrontendSettingsServiceClient.patchCallable().futureCall(request);
   *   // Do something.
   *   GlobalFrontendSettingsPatchResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<PatchGlobalFrontendSettingRequest, GlobalFrontendSettingsPatchResponse>
      patchCallable() {
    return stub.patchCallable();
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
}

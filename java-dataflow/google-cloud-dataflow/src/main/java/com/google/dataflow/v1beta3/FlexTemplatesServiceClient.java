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

package com.google.dataflow.v1beta3;

import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.dataflow.v1beta3.stub.FlexTemplatesServiceStub;
import com.google.dataflow.v1beta3.stub.FlexTemplatesServiceStubSettings;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Provides a service for Flex templates.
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
 * try (FlexTemplatesServiceClient flexTemplatesServiceClient =
 *     FlexTemplatesServiceClient.create()) {
 *   LaunchFlexTemplateRequest request =
 *       LaunchFlexTemplateRequest.newBuilder()
 *           .setProjectId("projectId-894832108")
 *           .setLaunchParameter(LaunchFlexTemplateParameter.newBuilder().build())
 *           .setLocation("location1901043637")
 *           .setValidateOnly(true)
 *           .build();
 *   LaunchFlexTemplateResponse response = flexTemplatesServiceClient.launchFlexTemplate(request);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the FlexTemplatesServiceClient object to clean up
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
 *      <td><p> LaunchFlexTemplate</td>
 *      <td><p> Launch a job with a FlexTemplate.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> launchFlexTemplate(LaunchFlexTemplateRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> launchFlexTemplateCallable()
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
 * <p>This class can be customized by passing in a custom instance of FlexTemplatesServiceSettings
 * to create(). For example:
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
 * FlexTemplatesServiceSettings flexTemplatesServiceSettings =
 *     FlexTemplatesServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * FlexTemplatesServiceClient flexTemplatesServiceClient =
 *     FlexTemplatesServiceClient.create(flexTemplatesServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * flexTemplatesServiceClient.close();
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
 * FlexTemplatesServiceSettings flexTemplatesServiceSettings =
 *     FlexTemplatesServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * FlexTemplatesServiceClient flexTemplatesServiceClient =
 *     FlexTemplatesServiceClient.create(flexTemplatesServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * flexTemplatesServiceClient.close();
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
 * FlexTemplatesServiceSettings flexTemplatesServiceSettings =
 *     FlexTemplatesServiceSettings.newHttpJsonBuilder().build();
 * FlexTemplatesServiceClient flexTemplatesServiceClient =
 *     FlexTemplatesServiceClient.create(flexTemplatesServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * flexTemplatesServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@BetaApi
@Generated("by gapic-generator-java")
public class FlexTemplatesServiceClient implements BackgroundResource {
  private final @Nullable FlexTemplatesServiceSettings settings;
  private final FlexTemplatesServiceStub stub;

  /** Constructs an instance of FlexTemplatesServiceClient with default settings. */
  public static final FlexTemplatesServiceClient create() throws IOException {
    return create(FlexTemplatesServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of FlexTemplatesServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final FlexTemplatesServiceClient create(FlexTemplatesServiceSettings settings)
      throws IOException {
    return new FlexTemplatesServiceClient(settings);
  }

  /**
   * Constructs an instance of FlexTemplatesServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(FlexTemplatesServiceSettings).
   */
  public static final FlexTemplatesServiceClient create(FlexTemplatesServiceStub stub) {
    return new FlexTemplatesServiceClient(stub);
  }

  /**
   * Constructs an instance of FlexTemplatesServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected FlexTemplatesServiceClient(FlexTemplatesServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((FlexTemplatesServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected FlexTemplatesServiceClient(FlexTemplatesServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable FlexTemplatesServiceSettings getSettings() {
    return settings;
  }

  public FlexTemplatesServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Launch a job with a FlexTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FlexTemplatesServiceClient flexTemplatesServiceClient =
   *     FlexTemplatesServiceClient.create()) {
   *   LaunchFlexTemplateRequest request =
   *       LaunchFlexTemplateRequest.newBuilder()
   *           .setProjectId("projectId-894832108")
   *           .setLaunchParameter(LaunchFlexTemplateParameter.newBuilder().build())
   *           .setLocation("location1901043637")
   *           .setValidateOnly(true)
   *           .build();
   *   LaunchFlexTemplateResponse response = flexTemplatesServiceClient.launchFlexTemplate(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LaunchFlexTemplateResponse launchFlexTemplate(LaunchFlexTemplateRequest request) {
    return launchFlexTemplateCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code launchFlexTemplate(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link FlexTemplatesServiceSettings}.
   *
   * <p>Launch a job with a FlexTemplate.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (FlexTemplatesServiceClient flexTemplatesServiceClient =
   *     FlexTemplatesServiceClient.create()) {
   *   LaunchFlexTemplateRequest request =
   *       LaunchFlexTemplateRequest.newBuilder()
   *           .setProjectId("projectId-894832108")
   *           .setLaunchParameter(LaunchFlexTemplateParameter.newBuilder().build())
   *           .setLocation("location1901043637")
   *           .setValidateOnly(true)
   *           .build();
   *   ApiFuture<LaunchFlexTemplateResponse> future =
   *       flexTemplatesServiceClient.launchFlexTemplateCallable().futureCall(request);
   *   // Do something.
   *   LaunchFlexTemplateResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<LaunchFlexTemplateRequest, LaunchFlexTemplateResponse>
      launchFlexTemplateCallable() {
    return stub.launchFlexTemplateCallable();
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

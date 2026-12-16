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

package com.google.shopping.merchant.accounts.v1;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.shopping.merchant.accounts.v1.stub.LoyaltyProgramServiceStub;
import com.google.shopping.merchant.accounts.v1.stub.LoyaltyProgramServiceStubSettings;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: Manage and modify only self-created loyalty programs.
 *
 * <p>For more information, see [Manage loyalty
 * programs](https://developers.google.com/merchant/api/guides/loyalty/loyalty-programs).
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
 * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
 *     LoyaltyProgramServiceClient.create()) {
 *   ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
 *   LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
 *   String programLabel = "programLabel1255138000";
 *   LoyaltyProgram response =
 *       loyaltyProgramServiceClient.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the LoyaltyProgramServiceClient object to clean up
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
 *      <td><p> CreateLoyaltyProgram</td>
 *      <td><p> Creates a new `LoyaltyProgram`.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createLoyaltyProgram(CreateLoyaltyProgramRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> createLoyaltyProgram(ProgramName parent, LoyaltyProgram loyaltyProgram, String programLabel)
 *           <li><p> createLoyaltyProgram(String parent, LoyaltyProgram loyaltyProgram, String programLabel)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createLoyaltyProgramCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetLoyaltyProgram</td>
 *      <td><p> Retrieves a `LoyaltyProgram` matching the requested name.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getLoyaltyProgram(GetLoyaltyProgramRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getLoyaltyProgram(LoyaltyProgramName name)
 *           <li><p> getLoyaltyProgram(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getLoyaltyProgramCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListLoyaltyPrograms</td>
 *      <td><p> Retrieves a list of `LoyaltyProgram` for the account.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listLoyaltyPrograms(ListLoyaltyProgramsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listLoyaltyPrograms(ProgramName parent)
 *           <li><p> listLoyaltyPrograms(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listLoyaltyProgramsPagedCallable()
 *           <li><p> listLoyaltyProgramsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> UpdateLoyaltyProgram</td>
 *      <td><p> Updates the `LoyaltyProgram` matching the requested name.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> updateLoyaltyProgram(UpdateLoyaltyProgramRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> updateLoyaltyProgram(LoyaltyProgram loyaltyProgram, FieldMask updateMask)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> updateLoyaltyProgramCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteLoyaltyProgram</td>
 *      <td><p> Deletes the `LoyaltyProgram` matching the requested name.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteLoyaltyProgram(DeleteLoyaltyProgramRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteLoyaltyProgram(LoyaltyProgramName name)
 *           <li><p> deleteLoyaltyProgram(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteLoyaltyProgramCallable()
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
 * <p>This class can be customized by passing in a custom instance of LoyaltyProgramServiceSettings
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
 * LoyaltyProgramServiceSettings loyaltyProgramServiceSettings =
 *     LoyaltyProgramServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * LoyaltyProgramServiceClient loyaltyProgramServiceClient =
 *     LoyaltyProgramServiceClient.create(loyaltyProgramServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * loyaltyProgramServiceClient.close();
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
 * LoyaltyProgramServiceSettings loyaltyProgramServiceSettings =
 *     LoyaltyProgramServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * LoyaltyProgramServiceClient loyaltyProgramServiceClient =
 *     LoyaltyProgramServiceClient.create(loyaltyProgramServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * loyaltyProgramServiceClient.close();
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
 * LoyaltyProgramServiceSettings loyaltyProgramServiceSettings =
 *     LoyaltyProgramServiceSettings.newHttpJsonBuilder().build();
 * LoyaltyProgramServiceClient loyaltyProgramServiceClient =
 *     LoyaltyProgramServiceClient.create(loyaltyProgramServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * loyaltyProgramServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class LoyaltyProgramServiceClient implements BackgroundResource {
  private final @Nullable LoyaltyProgramServiceSettings settings;
  private final LoyaltyProgramServiceStub stub;

  /** Constructs an instance of LoyaltyProgramServiceClient with default settings. */
  public static final LoyaltyProgramServiceClient create() throws IOException {
    return create(LoyaltyProgramServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of LoyaltyProgramServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final LoyaltyProgramServiceClient create(LoyaltyProgramServiceSettings settings)
      throws IOException {
    return new LoyaltyProgramServiceClient(settings);
  }

  /**
   * Constructs an instance of LoyaltyProgramServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(LoyaltyProgramServiceSettings).
   */
  public static final LoyaltyProgramServiceClient create(LoyaltyProgramServiceStub stub) {
    return new LoyaltyProgramServiceClient(stub);
  }

  /**
   * Constructs an instance of LoyaltyProgramServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected LoyaltyProgramServiceClient(LoyaltyProgramServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((LoyaltyProgramServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected LoyaltyProgramServiceClient(LoyaltyProgramServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable LoyaltyProgramServiceSettings getSettings() {
    return settings;
  }

  public LoyaltyProgramServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new `LoyaltyProgram`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
   *   LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
   *   String programLabel = "programLabel1255138000";
   *   LoyaltyProgram response =
   *       loyaltyProgramServiceClient.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
   * }
   * }</pre>
   *
   * @param parent Required. The account and program which owns the `LoyaltyProgram`. Format:
   *     `accounts/{account}/programs/{program}`.
   * @param loyaltyProgram Required. The `LoyaltyProgram` to create.
   * @param programLabel Required. A unique identifier for the `LoyaltyProgram`. This
   *     `program_label` will not be displayed to users. The `program_label` must not contain
   *     spaces. This identifier can have a max length of 25 characters. The `program_label` cannot
   *     be changed once set. This `program_label` will be used to generate `loyalty_program.name`,
   *     which will have the format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{program_label}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram createLoyaltyProgram(
      @Nullable ProgramName parent, LoyaltyProgram loyaltyProgram, String programLabel) {
    CreateLoyaltyProgramRequest request =
        CreateLoyaltyProgramRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setLoyaltyProgram(loyaltyProgram)
            .setProgramLabel(programLabel)
            .build();
    return createLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new `LoyaltyProgram`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   String parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString();
   *   LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
   *   String programLabel = "programLabel1255138000";
   *   LoyaltyProgram response =
   *       loyaltyProgramServiceClient.createLoyaltyProgram(parent, loyaltyProgram, programLabel);
   * }
   * }</pre>
   *
   * @param parent Required. The account and program which owns the `LoyaltyProgram`. Format:
   *     `accounts/{account}/programs/{program}`.
   * @param loyaltyProgram Required. The `LoyaltyProgram` to create.
   * @param programLabel Required. A unique identifier for the `LoyaltyProgram`. This
   *     `program_label` will not be displayed to users. The `program_label` must not contain
   *     spaces. This identifier can have a max length of 25 characters. The `program_label` cannot
   *     be changed once set. This `program_label` will be used to generate `loyalty_program.name`,
   *     which will have the format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{program_label}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram createLoyaltyProgram(
      String parent, LoyaltyProgram loyaltyProgram, String programLabel) {
    CreateLoyaltyProgramRequest request =
        CreateLoyaltyProgramRequest.newBuilder()
            .setParent(parent)
            .setLoyaltyProgram(loyaltyProgram)
            .setProgramLabel(programLabel)
            .build();
    return createLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a new `LoyaltyProgram`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   CreateLoyaltyProgramRequest request =
   *       CreateLoyaltyProgramRequest.newBuilder()
   *           .setParent(ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString())
   *           .setProgramLabel("programLabel1255138000")
   *           .setLoyaltyProgram(LoyaltyProgram.newBuilder().build())
   *           .build();
   *   LoyaltyProgram response = loyaltyProgramServiceClient.createLoyaltyProgram(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram createLoyaltyProgram(CreateLoyaltyProgramRequest request) {
    return createLoyaltyProgramCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code createLoyaltyProgram(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link LoyaltyProgramServiceSettings}.
   *
   * <p>Creates a new `LoyaltyProgram`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   CreateLoyaltyProgramRequest request =
   *       CreateLoyaltyProgramRequest.newBuilder()
   *           .setParent(ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString())
   *           .setProgramLabel("programLabel1255138000")
   *           .setLoyaltyProgram(LoyaltyProgram.newBuilder().build())
   *           .build();
   *   ApiFuture<LoyaltyProgram> future =
   *       loyaltyProgramServiceClient.createLoyaltyProgramCallable().futureCall(request);
   *   // Do something.
   *   LoyaltyProgram response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateLoyaltyProgramRequest, LoyaltyProgram>
      createLoyaltyProgramCallable() {
    return stub.createLoyaltyProgramCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   LoyaltyProgramName name =
   *       LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");
   *   LoyaltyProgram response = loyaltyProgramServiceClient.getLoyaltyProgram(name);
   * }
   * }</pre>
   *
   * @param name Required. The `LoyaltyProgram` to be retrieved. Format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram getLoyaltyProgram(@Nullable LoyaltyProgramName name) {
    GetLoyaltyProgramRequest request =
        GetLoyaltyProgramRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    return getLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   String name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString();
   *   LoyaltyProgram response = loyaltyProgramServiceClient.getLoyaltyProgram(name);
   * }
   * }</pre>
   *
   * @param name Required. The `LoyaltyProgram` to be retrieved. Format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram getLoyaltyProgram(String name) {
    GetLoyaltyProgramRequest request = GetLoyaltyProgramRequest.newBuilder().setName(name).build();
    return getLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   GetLoyaltyProgramRequest request =
   *       GetLoyaltyProgramRequest.newBuilder()
   *           .setName(
   *               LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
   *           .build();
   *   LoyaltyProgram response = loyaltyProgramServiceClient.getLoyaltyProgram(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram getLoyaltyProgram(GetLoyaltyProgramRequest request) {
    return getLoyaltyProgramCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getLoyaltyProgram(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link LoyaltyProgramServiceSettings}.
   *
   * <p>Retrieves a `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   GetLoyaltyProgramRequest request =
   *       GetLoyaltyProgramRequest.newBuilder()
   *           .setName(
   *               LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
   *           .build();
   *   ApiFuture<LoyaltyProgram> future =
   *       loyaltyProgramServiceClient.getLoyaltyProgramCallable().futureCall(request);
   *   // Do something.
   *   LoyaltyProgram response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramCallable() {
    return stub.getLoyaltyProgramCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a list of `LoyaltyProgram` for the account.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   ProgramName parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]");
   *   for (LoyaltyProgram element :
   *       loyaltyProgramServiceClient.listLoyaltyPrograms(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The account and program which owns the list of `LoyaltyProgram`.
   *     Format: `accounts/{account}/programs/{program}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListLoyaltyProgramsPagedResponse listLoyaltyPrograms(@Nullable ProgramName parent) {
    ListLoyaltyProgramsRequest request =
        ListLoyaltyProgramsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listLoyaltyPrograms(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a list of `LoyaltyProgram` for the account.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   String parent = ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString();
   *   for (LoyaltyProgram element :
   *       loyaltyProgramServiceClient.listLoyaltyPrograms(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The account and program which owns the list of `LoyaltyProgram`.
   *     Format: `accounts/{account}/programs/{program}`.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListLoyaltyProgramsPagedResponse listLoyaltyPrograms(String parent) {
    ListLoyaltyProgramsRequest request =
        ListLoyaltyProgramsRequest.newBuilder().setParent(parent).build();
    return listLoyaltyPrograms(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a list of `LoyaltyProgram` for the account.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   ListLoyaltyProgramsRequest request =
   *       ListLoyaltyProgramsRequest.newBuilder()
   *           .setParent(ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (LoyaltyProgram element :
   *       loyaltyProgramServiceClient.listLoyaltyPrograms(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListLoyaltyProgramsPagedResponse listLoyaltyPrograms(
      ListLoyaltyProgramsRequest request) {
    return listLoyaltyProgramsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieves a list of `LoyaltyProgram` for the account.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   ListLoyaltyProgramsRequest request =
   *       ListLoyaltyProgramsRequest.newBuilder()
   *           .setParent(ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<LoyaltyProgram> future =
   *       loyaltyProgramServiceClient.listLoyaltyProgramsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (LoyaltyProgram element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsPagedCallable() {
    return stub.listLoyaltyProgramsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listLoyaltyPrograms(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link LoyaltyProgramServiceSettings}.
   *
   * <p>Retrieves a list of `LoyaltyProgram` for the account.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   ListLoyaltyProgramsRequest request =
   *       ListLoyaltyProgramsRequest.newBuilder()
   *           .setParent(ProgramName.of("[ACCOUNT]", "[PROGRAM]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListLoyaltyProgramsResponse response =
   *         loyaltyProgramServiceClient.listLoyaltyProgramsCallable().call(request);
   *     for (LoyaltyProgram element : response.getLoyaltyProgramsList()) {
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
  public final UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsCallable() {
    return stub.listLoyaltyProgramsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   LoyaltyProgram loyaltyProgram = LoyaltyProgram.newBuilder().build();
   *   FieldMask updateMask = FieldMask.newBuilder().build();
   *   LoyaltyProgram response =
   *       loyaltyProgramServiceClient.updateLoyaltyProgram(loyaltyProgram, updateMask);
   * }
   * }</pre>
   *
   * @param loyaltyProgram Required. The updated `LoyaltyProgram`.
   * @param updateMask Optional. The comma-separated field mask indicating the fields to update. If
   *     unset, a full replacement will be performed. Otherwise, a partial update will be performed.
   *     For example, an `update_mask` of `"program_name,signup_url"` would only update the
   *     `program_name` and `signup_url` fields of the `LoyaltyProgram`. Both snake_case and
   *     camelCase are supported.
   *     <p>For repeated fields that need to be updated, the entire repeated field will be replaced.
   *     It is recommended to do a GET request on the `LoyaltyProgram` first to get the current
   *     values of the repeated fields.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram updateLoyaltyProgram(
      LoyaltyProgram loyaltyProgram, FieldMask updateMask) {
    UpdateLoyaltyProgramRequest request =
        UpdateLoyaltyProgramRequest.newBuilder()
            .setLoyaltyProgram(loyaltyProgram)
            .setUpdateMask(updateMask)
            .build();
    return updateLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Updates the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   UpdateLoyaltyProgramRequest request =
   *       UpdateLoyaltyProgramRequest.newBuilder()
   *           .setLoyaltyProgram(LoyaltyProgram.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   LoyaltyProgram response = loyaltyProgramServiceClient.updateLoyaltyProgram(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final LoyaltyProgram updateLoyaltyProgram(UpdateLoyaltyProgramRequest request) {
    return updateLoyaltyProgramCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code updateLoyaltyProgram(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link LoyaltyProgramServiceSettings}.
   *
   * <p>Updates the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   UpdateLoyaltyProgramRequest request =
   *       UpdateLoyaltyProgramRequest.newBuilder()
   *           .setLoyaltyProgram(LoyaltyProgram.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<LoyaltyProgram> future =
   *       loyaltyProgramServiceClient.updateLoyaltyProgramCallable().futureCall(request);
   *   // Do something.
   *   LoyaltyProgram response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<UpdateLoyaltyProgramRequest, LoyaltyProgram>
      updateLoyaltyProgramCallable() {
    return stub.updateLoyaltyProgramCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   LoyaltyProgramName name =
   *       LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]");
   *   loyaltyProgramServiceClient.deleteLoyaltyProgram(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the `LoyaltyProgram` to delete. Format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteLoyaltyProgram(@Nullable LoyaltyProgramName name) {
    DeleteLoyaltyProgramRequest request =
        DeleteLoyaltyProgramRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .build();
    deleteLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   String name = LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString();
   *   loyaltyProgramServiceClient.deleteLoyaltyProgram(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the `LoyaltyProgram` to delete. Format:
   *     `accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}`
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteLoyaltyProgram(String name) {
    DeleteLoyaltyProgramRequest request =
        DeleteLoyaltyProgramRequest.newBuilder().setName(name).build();
    deleteLoyaltyProgram(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   DeleteLoyaltyProgramRequest request =
   *       DeleteLoyaltyProgramRequest.newBuilder()
   *           .setName(
   *               LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
   *           .build();
   *   loyaltyProgramServiceClient.deleteLoyaltyProgram(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteLoyaltyProgram(DeleteLoyaltyProgramRequest request) {
    deleteLoyaltyProgramCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteLoyaltyProgram(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link LoyaltyProgramServiceSettings}.
   *
   * <p>Deletes the `LoyaltyProgram` matching the requested name.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (LoyaltyProgramServiceClient loyaltyProgramServiceClient =
   *     LoyaltyProgramServiceClient.create()) {
   *   DeleteLoyaltyProgramRequest request =
   *       DeleteLoyaltyProgramRequest.newBuilder()
   *           .setName(
   *               LoyaltyProgramName.of("[ACCOUNT]", "[PROGRAM]", "[LOYALTY_PROGRAM]").toString())
   *           .build();
   *   ApiFuture<Empty> future =
   *       loyaltyProgramServiceClient.deleteLoyaltyProgramCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramCallable() {
    return stub.deleteLoyaltyProgramCallable();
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

  public static class ListLoyaltyProgramsPagedResponse
      extends AbstractPagedListResponse<
          ListLoyaltyProgramsRequest,
          ListLoyaltyProgramsResponse,
          LoyaltyProgram,
          ListLoyaltyProgramsPage,
          ListLoyaltyProgramsFixedSizeCollection> {

    public static ApiFuture<ListLoyaltyProgramsPagedResponse> createAsync(
        PageContext<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
            context,
        ApiFuture<ListLoyaltyProgramsResponse> futureResponse) {
      ApiFuture<ListLoyaltyProgramsPage> futurePage =
          ListLoyaltyProgramsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListLoyaltyProgramsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListLoyaltyProgramsPagedResponse(ListLoyaltyProgramsPage page) {
      super(page, ListLoyaltyProgramsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListLoyaltyProgramsPage
      extends AbstractPage<
          ListLoyaltyProgramsRequest,
          ListLoyaltyProgramsResponse,
          LoyaltyProgram,
          ListLoyaltyProgramsPage> {

    private ListLoyaltyProgramsPage(
        @Nullable
            PageContext<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
            context,
        @Nullable ListLoyaltyProgramsResponse response) {
      super(context, response);
    }

    private static ListLoyaltyProgramsPage createEmptyPage() {
      return new ListLoyaltyProgramsPage(null, null);
    }

    @Override
    protected ListLoyaltyProgramsPage createPage(
        @Nullable
            PageContext<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
            context,
        @Nullable ListLoyaltyProgramsResponse response) {
      return new ListLoyaltyProgramsPage(context, response);
    }

    @Override
    public ApiFuture<ListLoyaltyProgramsPage> createPageAsync(
        @Nullable
            PageContext<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse, LoyaltyProgram>
            context,
        ApiFuture<ListLoyaltyProgramsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListLoyaltyProgramsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListLoyaltyProgramsRequest,
          ListLoyaltyProgramsResponse,
          LoyaltyProgram,
          ListLoyaltyProgramsPage,
          ListLoyaltyProgramsFixedSizeCollection> {

    private ListLoyaltyProgramsFixedSizeCollection(
        @Nullable List<ListLoyaltyProgramsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListLoyaltyProgramsFixedSizeCollection createEmptyCollection() {
      return new ListLoyaltyProgramsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListLoyaltyProgramsFixedSizeCollection createCollection(
        @Nullable List<ListLoyaltyProgramsPage> pages, int collectionSize) {
      return new ListLoyaltyProgramsFixedSizeCollection(pages, collectionSize);
    }
  }
}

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

package com.google.cloud.support.v2;

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.support.v2.stub.CaseAttachmentServiceStub;
import com.google.cloud.support.v2.stub.CaseAttachmentServiceStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: A service to manage file attachments for Google Cloud support cases.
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
 * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
 *     CaseAttachmentServiceClient.create()) {
 *   AttachmentName name =
 *       AttachmentName.ofOrganizationCaseAttachmentIdName(
 *           "[ORGANIZATION]", "[CASE]", "[ATTACHMENT_ID]");
 *   Attachment response = caseAttachmentServiceClient.getAttachment(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the CaseAttachmentServiceClient object to clean up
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
 *      <td><p> ListAttachments</td>
 *      <td><p> List all the attachments associated with a support case.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listAttachments(ListAttachmentsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listAttachments(CaseName parent)
 *           <li><p> listAttachments(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listAttachmentsPagedCallable()
 *           <li><p> listAttachmentsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetAttachment</td>
 *      <td><p> Retrieve an attachment associated with a support case.
 * <p>  EXAMPLES:
 * <p>  cURL:
 * <p>  ```shell attachment="projects/some-project/cases/23598314/attachments/0684M00000P3h1fQAB" curl \\\\   --header "Authorization: Bearer $(gcloud auth print-access-token)" \\\\   "https://cloudsupport.googleapis.com/v2/$attachment" ```
 * <p>  Python:
 * <p>  ```python import googleapiclient.discovery
 * <p>  api_version = "v2" supportApiService = googleapiclient.discovery.build(     serviceName="cloudsupport",     version=api_version,     discoveryServiceUrl=f"https://cloudsupport.googleapis.com/$discovery/rest?version={api_version}", ) request = (     supportApiService.cases()     .attachments()     .get(name="projects/some-project/cases/43595344/attachments/0684M00000P3h1fQAB") ) print(request.execute()) ```</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getAttachment(GetAttachmentRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getAttachment(AttachmentName name)
 *           <li><p> getAttachment(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getAttachmentCallable()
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
 * <p>This class can be customized by passing in a custom instance of CaseAttachmentServiceSettings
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
 * CaseAttachmentServiceSettings caseAttachmentServiceSettings =
 *     CaseAttachmentServiceSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * CaseAttachmentServiceClient caseAttachmentServiceClient =
 *     CaseAttachmentServiceClient.create(caseAttachmentServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * caseAttachmentServiceClient.close();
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
 * CaseAttachmentServiceSettings caseAttachmentServiceSettings =
 *     CaseAttachmentServiceSettings.newBuilder().setEndpoint(myEndpoint).build();
 * CaseAttachmentServiceClient caseAttachmentServiceClient =
 *     CaseAttachmentServiceClient.create(caseAttachmentServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * caseAttachmentServiceClient.close();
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
 * CaseAttachmentServiceSettings caseAttachmentServiceSettings =
 *     CaseAttachmentServiceSettings.newHttpJsonBuilder().build();
 * CaseAttachmentServiceClient caseAttachmentServiceClient =
 *     CaseAttachmentServiceClient.create(caseAttachmentServiceSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * caseAttachmentServiceClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class CaseAttachmentServiceClient implements BackgroundResource {
  private final @Nullable CaseAttachmentServiceSettings settings;
  private final CaseAttachmentServiceStub stub;

  /** Constructs an instance of CaseAttachmentServiceClient with default settings. */
  public static final CaseAttachmentServiceClient create() throws IOException {
    return create(CaseAttachmentServiceSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of CaseAttachmentServiceClient, using the given settings. The channels
   * are created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final CaseAttachmentServiceClient create(CaseAttachmentServiceSettings settings)
      throws IOException {
    return new CaseAttachmentServiceClient(settings);
  }

  /**
   * Constructs an instance of CaseAttachmentServiceClient, using the given stub for making calls.
   * This is for advanced usage - prefer using create(CaseAttachmentServiceSettings).
   */
  public static final CaseAttachmentServiceClient create(CaseAttachmentServiceStub stub) {
    return new CaseAttachmentServiceClient(stub);
  }

  /**
   * Constructs an instance of CaseAttachmentServiceClient, using the given settings. This is
   * protected so that it is easy to make a subclass, but otherwise, the static factory methods
   * should be preferred.
   */
  protected CaseAttachmentServiceClient(CaseAttachmentServiceSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((CaseAttachmentServiceStubSettings) settings.getStubSettings()).createStub();
  }

  protected CaseAttachmentServiceClient(CaseAttachmentServiceStub stub) {
    this.settings = null;
    this.stub = stub;
  }

  public final @Nullable CaseAttachmentServiceSettings getSettings() {
    return settings;
  }

  public CaseAttachmentServiceStub getStub() {
    return stub;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List all the attachments associated with a support case.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   CaseName parent = CaseName.ofProjectCaseName("[PROJECT]", "[CASE]");
   *   for (Attachment element : caseAttachmentServiceClient.listAttachments(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The name of the case for which attachments should be listed.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAttachmentsPagedResponse listAttachments(@Nullable CaseName parent) {
    ListAttachmentsRequest request =
        ListAttachmentsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listAttachments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List all the attachments associated with a support case.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   String parent = CaseName.ofOrganizationCaseName("[ORGANIZATION]", "[CASE]").toString();
   *   for (Attachment element : caseAttachmentServiceClient.listAttachments(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The name of the case for which attachments should be listed.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAttachmentsPagedResponse listAttachments(String parent) {
    ListAttachmentsRequest request = ListAttachmentsRequest.newBuilder().setParent(parent).build();
    return listAttachments(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List all the attachments associated with a support case.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   ListAttachmentsRequest request =
   *       ListAttachmentsRequest.newBuilder()
   *           .setParent(CaseName.ofProjectCaseName("[PROJECT]", "[CASE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (Attachment element : caseAttachmentServiceClient.listAttachments(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListAttachmentsPagedResponse listAttachments(ListAttachmentsRequest request) {
    return listAttachmentsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * List all the attachments associated with a support case.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   ListAttachmentsRequest request =
   *       ListAttachmentsRequest.newBuilder()
   *           .setParent(CaseName.ofProjectCaseName("[PROJECT]", "[CASE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<Attachment> future =
   *       caseAttachmentServiceClient.listAttachmentsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Attachment element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListAttachmentsRequest, ListAttachmentsPagedResponse>
      listAttachmentsPagedCallable() {
    return stub.listAttachmentsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listAttachments(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link CaseAttachmentServiceSettings}.
   *
   * <p>List all the attachments associated with a support case.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   ListAttachmentsRequest request =
   *       ListAttachmentsRequest.newBuilder()
   *           .setParent(CaseName.ofProjectCaseName("[PROJECT]", "[CASE]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     ListAttachmentsResponse response =
   *         caseAttachmentServiceClient.listAttachmentsCallable().call(request);
   *     for (Attachment element : response.getAttachmentsList()) {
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
  public final UnaryCallable<ListAttachmentsRequest, ListAttachmentsResponse>
      listAttachmentsCallable() {
    return stub.listAttachmentsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieve an attachment associated with a support case.
   *
   * <p>EXAMPLES:
   *
   * <p>cURL:
   *
   * <p>```shell attachment="projects/some-project/cases/23598314/attachments/0684M00000P3h1fQAB"
   * curl \\\\ --header "Authorization: Bearer $(gcloud auth print-access-token)" \\\\
   * "https://cloudsupport.googleapis.com/v2/$attachment" ```
   *
   * <p>Python:
   *
   * <p>```python import googleapiclient.discovery
   *
   * <p>api_version = "v2" supportApiService = googleapiclient.discovery.build(
   * serviceName="cloudsupport", version=api_version,
   * discoveryServiceUrl=f"https://cloudsupport.googleapis.com/$discovery/rest?version={api_version}",
   * ) request = ( supportApiService.cases() .attachments()
   * .get(name="projects/some-project/cases/43595344/attachments/0684M00000P3h1fQAB") )
   * print(request.execute()) ```
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   AttachmentName name =
   *       AttachmentName.ofOrganizationCaseAttachmentIdName(
   *           "[ORGANIZATION]", "[CASE]", "[ATTACHMENT_ID]");
   *   Attachment response = caseAttachmentServiceClient.getAttachment(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the attachment to get.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(@Nullable AttachmentName name) {
    GetAttachmentRequest request =
        GetAttachmentRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getAttachment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieve an attachment associated with a support case.
   *
   * <p>EXAMPLES:
   *
   * <p>cURL:
   *
   * <p>```shell attachment="projects/some-project/cases/23598314/attachments/0684M00000P3h1fQAB"
   * curl \\\\ --header "Authorization: Bearer $(gcloud auth print-access-token)" \\\\
   * "https://cloudsupport.googleapis.com/v2/$attachment" ```
   *
   * <p>Python:
   *
   * <p>```python import googleapiclient.discovery
   *
   * <p>api_version = "v2" supportApiService = googleapiclient.discovery.build(
   * serviceName="cloudsupport", version=api_version,
   * discoveryServiceUrl=f"https://cloudsupport.googleapis.com/$discovery/rest?version={api_version}",
   * ) request = ( supportApiService.cases() .attachments()
   * .get(name="projects/some-project/cases/43595344/attachments/0684M00000P3h1fQAB") )
   * print(request.execute()) ```
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   String name =
   *       AttachmentName.ofOrganizationCaseAttachmentIdName(
   *               "[ORGANIZATION]", "[CASE]", "[ATTACHMENT_ID]")
   *           .toString();
   *   Attachment response = caseAttachmentServiceClient.getAttachment(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the attachment to get.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(String name) {
    GetAttachmentRequest request = GetAttachmentRequest.newBuilder().setName(name).build();
    return getAttachment(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Retrieve an attachment associated with a support case.
   *
   * <p>EXAMPLES:
   *
   * <p>cURL:
   *
   * <p>```shell attachment="projects/some-project/cases/23598314/attachments/0684M00000P3h1fQAB"
   * curl \\\\ --header "Authorization: Bearer $(gcloud auth print-access-token)" \\\\
   * "https://cloudsupport.googleapis.com/v2/$attachment" ```
   *
   * <p>Python:
   *
   * <p>```python import googleapiclient.discovery
   *
   * <p>api_version = "v2" supportApiService = googleapiclient.discovery.build(
   * serviceName="cloudsupport", version=api_version,
   * discoveryServiceUrl=f"https://cloudsupport.googleapis.com/$discovery/rest?version={api_version}",
   * ) request = ( supportApiService.cases() .attachments()
   * .get(name="projects/some-project/cases/43595344/attachments/0684M00000P3h1fQAB") )
   * print(request.execute()) ```
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   GetAttachmentRequest request =
   *       GetAttachmentRequest.newBuilder()
   *           .setName(
   *               AttachmentName.ofOrganizationCaseAttachmentIdName(
   *                       "[ORGANIZATION]", "[CASE]", "[ATTACHMENT_ID]")
   *                   .toString())
   *           .build();
   *   Attachment response = caseAttachmentServiceClient.getAttachment(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Attachment getAttachment(GetAttachmentRequest request) {
    return getAttachmentCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getAttachment(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link CaseAttachmentServiceSettings}.
   *
   * <p>Retrieve an attachment associated with a support case.
   *
   * <p>EXAMPLES:
   *
   * <p>cURL:
   *
   * <p>```shell attachment="projects/some-project/cases/23598314/attachments/0684M00000P3h1fQAB"
   * curl \\\\ --header "Authorization: Bearer $(gcloud auth print-access-token)" \\\\
   * "https://cloudsupport.googleapis.com/v2/$attachment" ```
   *
   * <p>Python:
   *
   * <p>```python import googleapiclient.discovery
   *
   * <p>api_version = "v2" supportApiService = googleapiclient.discovery.build(
   * serviceName="cloudsupport", version=api_version,
   * discoveryServiceUrl=f"https://cloudsupport.googleapis.com/$discovery/rest?version={api_version}",
   * ) request = ( supportApiService.cases() .attachments()
   * .get(name="projects/some-project/cases/43595344/attachments/0684M00000P3h1fQAB") )
   * print(request.execute()) ```
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (CaseAttachmentServiceClient caseAttachmentServiceClient =
   *     CaseAttachmentServiceClient.create()) {
   *   GetAttachmentRequest request =
   *       GetAttachmentRequest.newBuilder()
   *           .setName(
   *               AttachmentName.ofOrganizationCaseAttachmentIdName(
   *                       "[ORGANIZATION]", "[CASE]", "[ATTACHMENT_ID]")
   *                   .toString())
   *           .build();
   *   ApiFuture<Attachment> future =
   *       caseAttachmentServiceClient.getAttachmentCallable().futureCall(request);
   *   // Do something.
   *   Attachment response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetAttachmentRequest, Attachment> getAttachmentCallable() {
    return stub.getAttachmentCallable();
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

  public static class ListAttachmentsPagedResponse
      extends AbstractPagedListResponse<
          ListAttachmentsRequest,
          ListAttachmentsResponse,
          Attachment,
          ListAttachmentsPage,
          ListAttachmentsFixedSizeCollection> {

    public static ApiFuture<ListAttachmentsPagedResponse> createAsync(
        PageContext<ListAttachmentsRequest, ListAttachmentsResponse, Attachment> context,
        ApiFuture<ListAttachmentsResponse> futureResponse) {
      ApiFuture<ListAttachmentsPage> futurePage =
          ListAttachmentsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListAttachmentsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListAttachmentsPagedResponse(ListAttachmentsPage page) {
      super(page, ListAttachmentsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListAttachmentsPage
      extends AbstractPage<
          ListAttachmentsRequest, ListAttachmentsResponse, Attachment, ListAttachmentsPage> {

    private ListAttachmentsPage(
        @Nullable PageContext<ListAttachmentsRequest, ListAttachmentsResponse, Attachment> context,
        @Nullable ListAttachmentsResponse response) {
      super(context, response);
    }

    private static ListAttachmentsPage createEmptyPage() {
      return new ListAttachmentsPage(null, null);
    }

    @Override
    protected ListAttachmentsPage createPage(
        @Nullable PageContext<ListAttachmentsRequest, ListAttachmentsResponse, Attachment> context,
        @Nullable ListAttachmentsResponse response) {
      return new ListAttachmentsPage(context, response);
    }

    @Override
    public ApiFuture<ListAttachmentsPage> createPageAsync(
        @Nullable PageContext<ListAttachmentsRequest, ListAttachmentsResponse, Attachment> context,
        ApiFuture<ListAttachmentsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListAttachmentsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListAttachmentsRequest,
          ListAttachmentsResponse,
          Attachment,
          ListAttachmentsPage,
          ListAttachmentsFixedSizeCollection> {

    private ListAttachmentsFixedSizeCollection(
        @Nullable List<ListAttachmentsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListAttachmentsFixedSizeCollection createEmptyCollection() {
      return new ListAttachmentsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListAttachmentsFixedSizeCollection createCollection(
        @Nullable List<ListAttachmentsPage> pages, int collectionSize) {
      return new ListAttachmentsFixedSizeCollection(pages, collectionSize);
    }
  }
}

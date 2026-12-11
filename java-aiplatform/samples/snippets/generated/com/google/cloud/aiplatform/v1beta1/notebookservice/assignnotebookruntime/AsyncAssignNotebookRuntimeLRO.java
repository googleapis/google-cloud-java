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

package com.google.cloud.aiplatform.v1beta1.samples;

// [START aiplatform_v1beta1_generated_NotebookService_AssignNotebookRuntime_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.aiplatform.v1beta1.AssignNotebookRuntimeOperationMetadata;
import com.google.cloud.aiplatform.v1beta1.AssignNotebookRuntimeRequest;
import com.google.cloud.aiplatform.v1beta1.LocationName;
import com.google.cloud.aiplatform.v1beta1.NotebookRuntime;
import com.google.cloud.aiplatform.v1beta1.NotebookRuntimeTemplateName;
import com.google.cloud.aiplatform.v1beta1.NotebookServiceClient;

public class AsyncAssignNotebookRuntimeLRO {

  public static void main(String[] args) throws Exception {
    asyncAssignNotebookRuntimeLRO();
  }

  public static void asyncAssignNotebookRuntimeLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NotebookServiceClient notebookServiceClient = NotebookServiceClient.create()) {
      AssignNotebookRuntimeRequest request =
          AssignNotebookRuntimeRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setNotebookRuntimeTemplate(
                  NotebookRuntimeTemplateName.of(
                          "[PROJECT]", "[LOCATION]", "[NOTEBOOK_RUNTIME_TEMPLATE]")
                      .toString())
              .setNotebookRuntime(NotebookRuntime.newBuilder().build())
              .setNotebookRuntimeId("notebookRuntimeId400795512")
              .build();
      OperationFuture<NotebookRuntime, AssignNotebookRuntimeOperationMetadata> future =
          notebookServiceClient.assignNotebookRuntimeOperationCallable().futureCall(request);
      // Do something.
      NotebookRuntime response = future.get();
    }
  }
}
// [END aiplatform_v1beta1_generated_NotebookService_AssignNotebookRuntime_LRO_async]

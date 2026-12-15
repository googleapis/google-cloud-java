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

package com.google.cloud.apihub.v1.samples;

// [START apihub_v1_generated_RuntimeProjectAttachmentService_DeleteRuntimeProjectAttachment_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.apihub.v1.DeleteRuntimeProjectAttachmentRequest;
import com.google.cloud.apihub.v1.RuntimeProjectAttachmentName;
import com.google.cloud.apihub.v1.RuntimeProjectAttachmentServiceClient;
import com.google.protobuf.Empty;

public class AsyncDeleteRuntimeProjectAttachment {

  public static void main(String[] args) throws Exception {
    asyncDeleteRuntimeProjectAttachment();
  }

  public static void asyncDeleteRuntimeProjectAttachment() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (RuntimeProjectAttachmentServiceClient runtimeProjectAttachmentServiceClient =
        RuntimeProjectAttachmentServiceClient.create()) {
      DeleteRuntimeProjectAttachmentRequest request =
          DeleteRuntimeProjectAttachmentRequest.newBuilder()
              .setName(
                  RuntimeProjectAttachmentName.of(
                          "[PROJECT]", "[LOCATION]", "[RUNTIME_PROJECT_ATTACHMENT]")
                      .toString())
              .build();
      ApiFuture<Empty> future =
          runtimeProjectAttachmentServiceClient
              .deleteRuntimeProjectAttachmentCallable()
              .futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END apihub_v1_generated_RuntimeProjectAttachmentService_DeleteRuntimeProjectAttachment_async]

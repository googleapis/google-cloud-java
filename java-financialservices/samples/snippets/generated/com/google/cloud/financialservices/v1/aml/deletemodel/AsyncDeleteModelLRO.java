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

package com.google.cloud.financialservices.v1.samples;

// [START financialservices_v1_generated_AML_DeleteModel_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.financialservices.v1.AMLClient;
import com.google.cloud.financialservices.v1.DeleteModelRequest;
import com.google.cloud.financialservices.v1.ModelName;
import com.google.cloud.financialservices.v1.OperationMetadata;
import com.google.protobuf.Empty;

public class AsyncDeleteModelLRO {

  public static void main(String[] args) throws Exception {
    asyncDeleteModelLRO();
  }

  public static void asyncDeleteModelLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AMLClient aMLClient = AMLClient.create()) {
      DeleteModelRequest request =
          DeleteModelRequest.newBuilder()
              .setName(
                  ModelName.of("[PROJECT_NUM]", "[LOCATION]", "[INSTANCE]", "[MODEL]").toString())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<Empty, OperationMetadata> future =
          aMLClient.deleteModelOperationCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END financialservices_v1_generated_AML_DeleteModel_LRO_async]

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

package com.google.cloud.compute.v1.samples;

// [START compute_v1_generated_Licenses_Update_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.compute.v1.License;
import com.google.cloud.compute.v1.LicensesClient;
import com.google.cloud.compute.v1.Operation;
import com.google.cloud.compute.v1.UpdateLicenseRequest;

public class AsyncUpdateLRO {

  public static void main(String[] args) throws Exception {
    asyncUpdateLRO();
  }

  public static void asyncUpdateLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LicensesClient licensesClient = LicensesClient.create()) {
      UpdateLicenseRequest request =
          UpdateLicenseRequest.newBuilder()
              .setLicense("license166757441")
              .setLicenseResource(License.newBuilder().build())
              .setProject("project-309310695")
              .setRequestId("requestId693933066")
              .setUpdateMask("updateMask-296147115")
              .build();
      OperationFuture<Operation, Operation> future =
          licensesClient.updateOperationCallable().futureCall(request);
      // Do something.
      Operation response = future.get();
    }
  }
}
// [END compute_v1_generated_Licenses_Update_LRO_async]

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

package com.google.cloud.backupdr.v1beta.samples;

// [START backupdr_v1beta_generated_BackupDR_InitiateDeleteAutoProtectionPolicyBinding_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.backupdr.v1beta.AutoProtectionPolicyBinding;
import com.google.cloud.backupdr.v1beta.AutoProtectionPolicyBindingName;
import com.google.cloud.backupdr.v1beta.BackupDRClient;
import com.google.cloud.backupdr.v1beta.InitiateDeleteAutoProtectionPolicyBindingRequest;
import com.google.cloud.backupdr.v1beta.OperationMetadata;

public class AsyncInitiateDeleteAutoProtectionPolicyBindingLRO {

  public static void main(String[] args) throws Exception {
    asyncInitiateDeleteAutoProtectionPolicyBindingLRO();
  }

  public static void asyncInitiateDeleteAutoProtectionPolicyBindingLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BackupDRClient backupDRClient = BackupDRClient.create()) {
      InitiateDeleteAutoProtectionPolicyBindingRequest request =
          InitiateDeleteAutoProtectionPolicyBindingRequest.newBuilder()
              .setName(
                  AutoProtectionPolicyBindingName.of(
                          "[PROJECT]", "[LOCATION]", "[AUTO_PROTECTION_POLICY]", "[BINDING]")
                      .toString())
              .setEtag("etag3123477")
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<AutoProtectionPolicyBinding, OperationMetadata> future =
          backupDRClient
              .initiateDeleteAutoProtectionPolicyBindingOperationCallable()
              .futureCall(request);
      // Do something.
      AutoProtectionPolicyBinding response = future.get();
    }
  }
}
// [END backupdr_v1beta_generated_BackupDR_InitiateDeleteAutoProtectionPolicyBinding_LRO_async]

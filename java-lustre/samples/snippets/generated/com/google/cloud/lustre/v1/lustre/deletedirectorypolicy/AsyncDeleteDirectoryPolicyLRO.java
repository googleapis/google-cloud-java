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

package com.google.cloud.lustre.v1.samples;

// [START lustre_v1_generated_Lustre_DeleteDirectoryPolicy_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.lustre.v1.DeleteDirectoryPolicyRequest;
import com.google.cloud.lustre.v1.DirectoryPolicyName;
import com.google.cloud.lustre.v1.LustreClient;
import com.google.cloud.lustre.v1.OperationMetadata;
import com.google.protobuf.Empty;

public class AsyncDeleteDirectoryPolicyLRO {

  public static void main(String[] args) throws Exception {
    asyncDeleteDirectoryPolicyLRO();
  }

  public static void asyncDeleteDirectoryPolicyLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LustreClient lustreClient = LustreClient.create()) {
      DeleteDirectoryPolicyRequest request =
          DeleteDirectoryPolicyRequest.newBuilder()
              .setName(
                  DirectoryPolicyName.of(
                          "[PROJECT]", "[LOCATION]", "[INSTANCE]", "[DIRECTORY_POLICY]")
                      .toString())
              .build();
      OperationFuture<Empty, OperationMetadata> future =
          lustreClient.deleteDirectoryPolicyOperationCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END lustre_v1_generated_Lustre_DeleteDirectoryPolicy_LRO_async]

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

// [START backupdr_v1beta_generated_BackupDR_GetDataSourceReference_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.backupdr.v1beta.BackupDRClient;
import com.google.cloud.backupdr.v1beta.DataSourceReference;
import com.google.cloud.backupdr.v1beta.DataSourceReferenceName;
import com.google.cloud.backupdr.v1beta.GetDataSourceReferenceRequest;

public class AsyncGetDataSourceReference {

  public static void main(String[] args) throws Exception {
    asyncGetDataSourceReference();
  }

  public static void asyncGetDataSourceReference() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BackupDRClient backupDRClient = BackupDRClient.create()) {
      GetDataSourceReferenceRequest request =
          GetDataSourceReferenceRequest.newBuilder()
              .setName(
                  DataSourceReferenceName.of("[PROJECT]", "[LOCATION]", "[DATA_SOURCE_REFERENCE]")
                      .toString())
              .build();
      ApiFuture<DataSourceReference> future =
          backupDRClient.getDataSourceReferenceCallable().futureCall(request);
      // Do something.
      DataSourceReference response = future.get();
    }
  }
}
// [END backupdr_v1beta_generated_BackupDR_GetDataSourceReference_async]
